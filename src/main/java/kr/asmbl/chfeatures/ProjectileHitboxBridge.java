package kr.asmbl.chfeatures;

import com.laytonsmith.commandhelper.CommandHelperPlugin;

import org.bukkit.Bukkit;
import org.bukkit.FluidCollisionMode;
import org.bukkit.World;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Projectile;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 몹의 투사체 판정만 넓힌다 — 서버 히트박스(이동 충돌 · 길찾기)는 그대로.
 *
 * 매 틱 등록한 몹이 있는 월드의 투사체마다 «이번 틱 이동 선분»(위치 → 위치 + 속도)을 넓힌 상자들과 맞대 보고,
 * 가까운 상자부터 그 앞에 블록이 없으면 Paper {@code Projectile.hitEntity} 로 맞힌다(피해 · 이벤트 · 관통은 바닐라 처리).
 * 바닐라 판정({@code ProjectileUtil.getEntityHitResult})도 대상의 서버 히트박스와 같은 선분을 맞댄다 — 같은 계산을 등록한 몹 수만큼 더 한다.
 * 스케줄러 작업은 틱 앞에 돈다 — 그 틱의 투사체 이동 전이라 같은 선분을 본다.
 * 투사체는 몹 둘레가 아니라 월드 전체에서 찾는다 — 둘레만 보면 한 틱에 그 거리보다 멀리 나는 투사체가 상자를 건너뛴다(0.15.0 은 8칸 · 약 9.3블록/틱부터 놓쳤다).
 * 무어노테이션 클래스 — json-api 가 로드하지 않는다(Bukkit 참조는 여기에만).
 */
final class ProjectileHitboxBridge {

	private static final Map<UUID, double[]> SCALES = new HashMap<>();
	private static BukkitTask task;

	private record Target(Entity mob, BoundingBox box) {
	}

	private record Hit(Entity mob, Vector at, double dist) {
	}

	private ProjectileHitboxBridge() {
	}

	static void set(Entity entity, double width, double height) {
		UUID id = entity.getUniqueId();
		if(width == 1.0 && height == 1.0) {
			SCALES.remove(id);
			return;
		}
		SCALES.put(id, new double[]{width, height});
		if(task == null) {
			task = Bukkit.getScheduler().runTaskTimer(CommandHelperPlugin.self, ProjectileHitboxBridge::tick, 1L, 1L);
		}
	}

	static void clear(Entity entity) {
		SCALES.remove(entity.getUniqueId());
	}

	static void shutdown() {
		if(task != null) {
			task.cancel();
			task = null;
		}
		SCALES.clear();
	}

	/** 가운데를 두고 너비만 · 발밑부터 높이만 늘린 상자. */
	static BoundingBox scaled(BoundingBox b, double width, double height) {
		double hx = b.getWidthX() * width / 2;
		double hz = b.getWidthZ() * width / 2;
		double cx = b.getCenterX();
		double cz = b.getCenterZ();
		return new BoundingBox(cx - hx, b.getMinY(), cz - hz, cx + hx, b.getMinY() + b.getHeight() * height, cz + hz);
	}

	private static void tick() {
		if(SCALES.isEmpty()) {
			task.cancel();
			task = null;
			return;
		}
		Map<World, List<Target>> byWorld = new HashMap<>();
		Iterator<Map.Entry<UUID, double[]>> it = SCALES.entrySet().iterator();
		while(it.hasNext()) {
			Map.Entry<UUID, double[]> e = it.next();
			Entity mob = Bukkit.getEntity(e.getKey());
			if(mob == null) {
				continue; // 청크가 내려갔다 — 다시 로드되면 같은 UUID 라 그대로 둔다
			}
			if(mob.isDead()) {
				it.remove();
				continue;
			}
			if(!mob.isValid()) {
				continue;
			}
			BoundingBox big = scaled(mob.getBoundingBox(), e.getValue()[0], e.getValue()[1]);
			byWorld.computeIfAbsent(mob.getWorld(), w -> new ArrayList<>()).add(new Target(mob, big));
		}
		for(Map.Entry<World, List<Target>> w : byWorld.entrySet()) {
			for(Projectile p : w.getKey().getEntitiesByClass(Projectile.class)) {
				check(w.getKey(), p, w.getValue());
			}
		}
	}

	private static void check(World world, Projectile p, List<Target> targets) {
		if(!p.isValid()) {
			return;
		}
		if(p instanceof AbstractArrow arrow && arrow.isInBlock()) {
			return;
		}
		Vector v = p.getVelocity();
		double len = v.length();
		if(len < 1.0E-4) {
			return;
		}
		Vector start = p.getLocation().toVector();
		Vector dir = v.clone().multiply(1.0 / len);
		List<Hit> hits = null;
		for(Target t : targets) {
			RayTraceResult r = t.box().rayTrace(start, dir, len);
			if(r == null) {
				continue;
			}
			if(hits == null) {
				hits = new ArrayList<>(2);
			}
			hits.add(new Hit(t.mob(), r.getHitPosition(), r.getHitPosition().distance(start)));
		}
		if(hits == null) {
			return;
		}
		// 선분이 길면 상자 여럿을 지날 수 있다 — 바닐라처럼 가까운 것부터
		hits.sort(Comparator.comparingDouble(Hit::dist));
		for(Hit h : hits) {
			if(!p.isValid()) {
				return;
			}
			if(!h.mob().isValid() || !p.canHitEntity(h.mob())) {
				continue; // 쏜 몹 자신 · 관통 화살이 이미 맞은 몹
			}
			if(h.dist() > 1.0E-4 && world.rayTraceBlocks(p.getLocation(), dir, h.dist(), FluidCollisionMode.NEVER, true) != null) {
				return; // 벽 너머 — 더 먼 상자도 그 벽 뒤다
			}
			p.hitEntity(h.mob(), h.at());
			if(!(p instanceof AbstractArrow arrow) || arrow.getPierceLevel() <= 0) {
				return; // 관통이 아니면 첫 상자에서 멈춘다(튕긴 화살이 뒤 몹까지 맞지 않게)
			}
		}
	}
}

package kr.asmbl.chfeatures;

import com.laytonsmith.commandhelper.CommandHelperPlugin;

import org.bukkit.Bukkit;
import org.bukkit.FluidCollisionMode;
import org.bukkit.entity.AbstractArrow;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Projectile;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.util.BoundingBox;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/**
 * 몹의 투사체 판정만 넓힌다 — 서버 히트박스(이동 충돌 · 길찾기)는 그대로.
 *
 * 등록한 몹마다 매 틱 근처 투사체의 «이번 틱 이동 선분»(위치 → 위치 + 속도)을 넓힌 상자와 맞대 보고,
 * 겹치고 그 앞에 블록이 없으면 Paper {@code Projectile.hitEntity} 로 맞힌다(피해 · 이벤트 · 관통은 바닐라 처리).
 * 바닐라 판정({@code ProjectileUtil.getEntityHitResult})도 대상의 서버 히트박스와 같은 선분을 맞댄다 — 같은 계산을 등록한 몹 수만큼 더 한다.
 * 스케줄러 작업은 틱 앞에 돈다 — 그 틱의 투사체 이동 전이라 같은 선분을 본다.
 * 무어노테이션 클래스 — json-api 가 로드하지 않는다(Bukkit 참조는 여기에만).
 */
final class ProjectileHitboxBridge {

	// 넓힌 상자 둘레에서 투사체를 찾는 거리(블록) — 한 틱에 이보다 빨리 나는 투사체는 바닐라 판정만 받는다
	private static final double REACH = 8.0;

	private static final Map<UUID, double[]> SCALES = new HashMap<>();
	private static BukkitTask task;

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
			BoundingBox big = scaled(mob.getBoundingBox(), e.getValue()[0], e.getValue()[1]);
			for(Entity other : mob.getWorld().getNearbyEntities(big.clone().expand(REACH), x -> x instanceof Projectile)) {
				Projectile p = (Projectile) other;
				if(!p.isValid() || !mob.isValid()) {
					continue;
				}
				if(p instanceof AbstractArrow arrow && arrow.isInBlock()) {
					continue;
				}
				Vector v = p.getVelocity();
				double len = v.length();
				if(len < 1.0E-4) {
					continue;
				}
				Vector start = p.getLocation().toVector();
				Vector dir = v.clone().multiply(1.0 / len);
				RayTraceResult hit = big.rayTrace(start, dir, len);
				if(hit == null || !p.canHitEntity(mob)) {
					continue;
				}
				double dist = hit.getHitPosition().distance(start);
				if(dist > 1.0E-4 && mob.getWorld().rayTraceBlocks(p.getLocation(), dir, dist, FluidCollisionMode.NEVER, true) != null) {
					continue; // 벽 너머
				}
				p.hitEntity(mob, hit.getHitPosition());
			}
		}
	}
}

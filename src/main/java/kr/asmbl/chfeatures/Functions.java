package kr.asmbl.chfeatures;

import com.laytonsmith.PureUtilities.Version;
import com.laytonsmith.annotations.api;
import com.laytonsmith.core.ArgumentValidation;
import com.laytonsmith.core.MSVersion;
import com.laytonsmith.core.Static;
import com.laytonsmith.core.constructs.CArray;
import com.laytonsmith.core.constructs.CBoolean;
import com.laytonsmith.core.constructs.CInt;
import com.laytonsmith.core.constructs.CNull;
import com.laytonsmith.core.constructs.CString;
import com.laytonsmith.core.constructs.CVoid;
import com.laytonsmith.core.constructs.Target;
import com.laytonsmith.core.environments.Environment;
import com.laytonsmith.core.exceptions.CRE.CREBadEntityException;
import com.laytonsmith.core.exceptions.CRE.CRECastException;
import com.laytonsmith.core.exceptions.CRE.CREFormatException;
import com.laytonsmith.core.exceptions.CRE.CREIllegalArgumentException;
import com.laytonsmith.core.exceptions.CRE.CRELengthException;
import com.laytonsmith.core.exceptions.CRE.CREPlayerOfflineException;
import com.laytonsmith.core.exceptions.CRE.CREPluginInternalException;
import com.laytonsmith.core.exceptions.CRE.CREThrowable;
import com.laytonsmith.core.exceptions.ConfigRuntimeException;
import com.laytonsmith.core.functions.AbstractFunction;
import com.laytonsmith.core.natives.interfaces.Mixed;

import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

public class Functions {

	public static String docs() {
		return "CHFeatures functions using the Paper API.";
	}

	@api
	public static class chf_version extends AbstractFunction {

		@Override
		public Class<? extends CREThrowable>[] thrown() {
			return new Class[]{};
		}

		@Override
		public boolean isRestricted() {
			return false;
		}

		@Override
		public Boolean runAsync() {
			return false;
		}

		@Override
		public Mixed exec(Target t, Environment environment, Mixed... args) throws ConfigRuntimeException {
			return new CString("CHFeatures " + new Extension().getVersion() + " on " + Bukkit.getVersion(), t);
		}

		@Override
		public String getName() {
			return "chf_version";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{0};
		}

		@Override
		public String docs() {
			return "string {} Returns the CHFeatures extension version and server version. (환경 구성 검증용 샘플 함수)";
		}

		@Override
		public Version since() {
			return MSVersion.V3_3_5;
		}
	}

	@api
	public static class chf_set_recipe_book_open extends AbstractFunction {

		@Override
		public Class<? extends CREThrowable>[] thrown() {
			return new Class[]{CREPlayerOfflineException.class, CREFormatException.class,
					CRECastException.class, CREPluginInternalException.class};
		}

		@Override
		public boolean isRestricted() {
			return true;
		}

		@Override
		public Boolean runAsync() {
			return false;
		}

		@Override
		public Mixed exec(Target t, Environment environment, Mixed... args) throws ConfigRuntimeException {
			Player player = (Player) Static.GetPlayer(args[0], t).getHandle();
			String type = args[1].val();
			boolean open = ArgumentValidation.getBooleanObject(args[2], t);
			RecipeBookBridge.setOpen(player, type, open, t);
			return CVoid.VOID;
		}

		@Override
		public String getName() {
			return "chf_set_recipe_book_open";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{3};
		}

		@Override
		public String docs() {
			return "void {player, type, is_open} Force-sets the open state of a player's recipe book and syncs"
					+ " it to the client. Type can be one of CRAFTING, FURNACE, BLAST_FURNACE, SMOKER."
					+ " The CRAFTING book is shared between the player inventory and the crafting table."
					+ " If the target GUI is currently open on the client, the change applies the next time"
					+ " it is opened. Does not fire player_recipe_book_toggle.";
		}

		@Override
		public Version since() {
			return MSVersion.V3_3_5;
		}
	}

	@api
	public static class chf_get_recipe_book_open extends AbstractFunction {

		@Override
		public Class<? extends CREThrowable>[] thrown() {
			return new Class[]{CREPlayerOfflineException.class, CREFormatException.class,
					CREPluginInternalException.class};
		}

		@Override
		public boolean isRestricted() {
			return true;
		}

		@Override
		public Boolean runAsync() {
			return false;
		}

		@Override
		public Mixed exec(Target t, Environment environment, Mixed... args) throws ConfigRuntimeException {
			Player player = (Player) Static.GetPlayer(args[0], t).getHandle();
			return CBoolean.get(RecipeBookBridge.isOpen(player, args[1].val(), t));
		}

		@Override
		public String getName() {
			return "chf_get_recipe_book_open";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{2};
		}

		@Override
		public String docs() {
			return "boolean {player, type} Returns whether a player's recipe book is currently open (server-side"
					+ " stored state). Type can be one of CRAFTING, FURNACE, BLAST_FURNACE, SMOKER.";
		}

		@Override
		public Version since() {
			return MSVersion.V3_3_5;
		}
	}

	// ---- 가짜 끈 (시각 전용, 물리 없음) ----
	// 실제 패킷 전송은 LeashBridge 참고

	/** receivers 인자를 플레이어 목록으로 해석한다. null/미지정이면 해당 엔티티를 추적 중인 플레이어 전원. */
	private static List<Player> resolveReceivers(Mixed arg, Entity entity, Target t) {
		if(arg == null || arg instanceof CNull) {
			return new ArrayList<>(entity.getTrackedBy());
		}
		List<Player> receivers = new ArrayList<>();
		if(arg.isInstanceOf(CArray.TYPE)) {
			for(Mixed value : ((CArray) arg).asList()) {
				receivers.add((Player) Static.GetPlayer(value, t).getHandle());
			}
		} else {
			receivers.add((Player) Static.GetPlayer(arg, t).getHandle());
		}
		return receivers;
	}

	@api
	public static class chf_send_fake_leash extends AbstractFunction {

		@Override
		public Class<? extends CREThrowable>[] thrown() {
			return new Class[]{CREBadEntityException.class, CRELengthException.class,
					CREIllegalArgumentException.class, CREPlayerOfflineException.class,
					CREPluginInternalException.class};
		}

		@Override
		public boolean isRestricted() {
			return true;
		}

		@Override
		public Boolean runAsync() {
			return false;
		}

		@Override
		public Mixed exec(Target t, Environment environment, Mixed... args) throws ConfigRuntimeException {
			Entity leashed = (Entity) Static.getEntity(args[0], t).getHandle();
			Entity holder = (Entity) Static.getEntity(args[1], t).getHandle();
			LeashBridge.checkRenderable(leashed, t);
			List<Player> receivers = resolveReceivers(args.length == 3 ? args[2] : null, leashed, t);
			LeashBridge.send(leashed, holder, receivers, t);
			return CVoid.VOID;
		}

		@Override
		public String getName() {
			return "chf_send_fake_leash";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{2, 3};
		}

		@Override
		public String docs() {
			return "void {entityUUID, holderUUID, [receivers]} Makes a leash appear between two entities on"
					+ " clients only, without any server-side leash state: there is no pulling physics, no"
					+ " distance breaking, no lead item drop, and the holder may be ANY entity type"
					+ " (players, armor stands, display entities, other mobs...)."
					+ " The leashed entity, however, must be a mob or a boat — clients only draw leashes for"
					+ " entities they consider leashable, which cannot be changed from the server."
					+ " Receivers may be a player, an array of players, or null/omitted for every player"
					+ " currently tracking the entity. Both entities must be within a receiver's tracking range"
					+ " for them to see the leash."
					+ " This is client state only: it is lost when the entity leaves and re-enters tracking"
					+ " range, or on respawn/dimension change, so re-send it as needed."
					+ " Use chf_clear_fake_leash() to remove it.";
		}

		@Override
		public Version since() {
			return MSVersion.V3_3_5;
		}
	}

	@api
	public static class chf_clear_fake_leash extends AbstractFunction {

		@Override
		public Class<? extends CREThrowable>[] thrown() {
			return new Class[]{CREBadEntityException.class, CRELengthException.class,
					CREPlayerOfflineException.class, CREPluginInternalException.class};
		}

		@Override
		public boolean isRestricted() {
			return true;
		}

		@Override
		public Boolean runAsync() {
			return false;
		}

		@Override
		public Mixed exec(Target t, Environment environment, Mixed... args) throws ConfigRuntimeException {
			Entity leashed = (Entity) Static.getEntity(args[0], t).getHandle();
			List<Player> receivers = resolveReceivers(args.length == 2 ? args[1] : null, leashed, t);
			LeashBridge.send(leashed, null, receivers, t);
			return CVoid.VOID;
		}

		@Override
		public String getName() {
			return "chf_clear_fake_leash";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{1, 2};
		}

		@Override
		public String docs() {
			return "void {entityUUID, [receivers]} Removes a fake leash previously sent with"
					+ " chf_send_fake_leash() from the given entity. Receivers may be a player, an array of"
					+ " players, or null/omitted for every player currently tracking the entity."
					+ " Note that this also clears the client-side view of a real (server-side) leash until"
					+ " the entity is re-sent to the client.";
		}

		@Override
		public Version since() {
			return MSVersion.V3_3_5;
		}
	}

	// ---- 가짜 발광 (시각 전용, 보는 사람별) ----
	// 실제 패킷 전송은 GlowBridge 참고

	@api
	public static class chf_send_fake_glowing extends AbstractFunction {

		@Override
		public Class<? extends CREThrowable>[] thrown() {
			return new Class[]{CREBadEntityException.class, CRELengthException.class,
					CRECastException.class, CREPlayerOfflineException.class,
					CREPluginInternalException.class};
		}

		@Override
		public boolean isRestricted() {
			return true;
		}

		@Override
		public Boolean runAsync() {
			return false;
		}

		@Override
		public Mixed exec(Target t, Environment environment, Mixed... args) throws ConfigRuntimeException {
			Entity entity = (Entity) Static.getEntity(args[0], t).getHandle();
			Boolean glowing = args[1] instanceof CNull
					? null : ArgumentValidation.getBooleanObject(args[1], t);
			List<Player> receivers = resolveReceivers(args.length == 3 ? args[2] : null, entity, t);
			GlowBridge.send(entity, glowing, receivers, t);
			return CVoid.VOID;
		}

		@Override
		public String getName() {
			return "chf_send_fake_glowing";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{2, 3};
		}

		@Override
		public String docs() {
			return "void {entityUUID, glowing, [targets]} Forces the glowing outline of an entity on or off for"
					+ " specific players only, without changing the entity's real state (unlike"
					+ " set_entity_glowing(), which affects everyone). Passing null as glowing resets the given"
					+ " targets back to the entity's actual server-side state."
					+ " Targets may be a player, an array of players, or null/omitted for every player currently"
					+ " tracking the entity."
					+ " The outline color follows the entity's scoreboard team as seen by each viewer."
					+ " Other entity flags (on fire, sneaking, sprinting, swimming, invisible, gliding) are"
					+ " preserved, as the current server-side flags are read and only the glowing bit is changed."
					+ " This is client state only: the server overwrites it whenever it next updates that"
					+ " entity's metadata (e.g. the entity starts sneaking or burning), and it is lost when the"
					+ " entity leaves and re-enters tracking range, so re-send it as needed."
					+ " Use chf_clear_fake_glowing() to reset it.";
		}

		@Override
		public Version since() {
			return MSVersion.V3_3_5;
		}
	}

	@api
	public static class chf_clear_fake_glowing extends AbstractFunction {

		@Override
		public Class<? extends CREThrowable>[] thrown() {
			return new Class[]{CREBadEntityException.class, CRELengthException.class,
					CREPlayerOfflineException.class, CREPluginInternalException.class};
		}

		@Override
		public boolean isRestricted() {
			return true;
		}

		@Override
		public Boolean runAsync() {
			return false;
		}

		@Override
		public Mixed exec(Target t, Environment environment, Mixed... args) throws ConfigRuntimeException {
			Entity entity = (Entity) Static.getEntity(args[0], t).getHandle();
			List<Player> receivers = resolveReceivers(args.length == 2 ? args[1] : null, entity, t);
			GlowBridge.send(entity, null, receivers, t);
			return CVoid.VOID;
		}

		@Override
		public String getName() {
			return "chf_clear_fake_glowing";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{1, 2};
		}

		@Override
		public String docs() {
			return "void {entityUUID, [targets]} Clears a fake glowing state previously sent with"
					+ " chf_send_fake_glowing(), resending the entity's real server-side state."
					+ " Targets may be a player, an array of players, or null/omitted for every player currently"
					+ " tracking the entity (the usual way to fully reset an entity for everyone).";
		}

		@Override
		public Version since() {
			return MSVersion.V3_3_5;
		}
	}

	// 떨어진 아이템의 디스폰까지 남은 시간.
	// 실제 로직은 ItemDespawnBridge 참고 (NMS 리플렉션을 @api 클래스 밖으로 격리)

	@api
	public static class chf_get_item_despawn_ticks extends AbstractFunction {

		@Override
		public Class<? extends CREThrowable>[] thrown() {
			return new Class[]{CREBadEntityException.class, CRECastException.class,
					CREIllegalArgumentException.class, CREFormatException.class,
					CREPluginInternalException.class};
		}

		@Override
		public boolean isRestricted() {
			return true;
		}

		@Override
		public Boolean runAsync() {
			return false;
		}

		@Override
		public Mixed exec(Target t, Environment environment, Mixed... args) throws ConfigRuntimeException {
			Entity entity = (Entity) Static.getEntity(args[0], t).getHandle();
			Integer remaining = ItemDespawnBridge.getRemaining(entity, t);
			if(remaining == null) {
				return CNull.NULL;
			}
			return new CInt(remaining, t);
		}

		@Override
		public String getName() {
			return "chf_get_item_despawn_ticks";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{1};
		}

		@Override
		public String docs() {
			return "int {entityUUID} Returns how many ticks remain before the given dropped item entity"
					+ " despawns, or null if it is set to never despawn. Returns 0 if it has already"
					+ " outlived its despawn time and will be removed on the next tick."
					+ " The despawn time this is measured against is the one actually applied to that item,"
					+ " so the world's item-despawn-rate and any per-item overrides are accounted for."
					+ " Throws IllegalArgumentException if the entity is not a dropped item.";
		}

		@Override
		public Version since() {
			return MSVersion.V3_3_5;
		}
	}

	@api
	public static class chf_set_item_despawn_ticks extends AbstractFunction {

		@Override
		public Class<? extends CREThrowable>[] thrown() {
			return new Class[]{CREBadEntityException.class, CRECastException.class,
					CREIllegalArgumentException.class, CREFormatException.class,
					CREPluginInternalException.class};
		}

		@Override
		public boolean isRestricted() {
			return true;
		}

		@Override
		public Boolean runAsync() {
			return false;
		}

		@Override
		public Mixed exec(Target t, Environment environment, Mixed... args) throws ConfigRuntimeException {
			Entity entity = (Entity) Static.getEntity(args[0], t).getHandle();
			Integer ticks = null;
			if(!(args[1] instanceof CNull)) {
				ticks = ArgumentValidation.getInt32(args[1], t);
			}
			Integer applied = ItemDespawnBridge.setRemaining(entity, ticks, t);
			if(applied == null) {
				return CNull.NULL;
			}
			return new CInt(applied, t);
		}

		@Override
		public String getName() {
			return "chf_set_item_despawn_ticks";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{2};
		}

		@Override
		public String docs() {
			return "int {entityUUID, ticks} Sets how many ticks remain before the given dropped item entity"
					+ " despawns, and returns the value that was actually applied. Passing null for ticks"
					+ " makes the item never despawn, and returns null."
					+ " Note that the item's age is stored as a short when its chunk is saved, so the"
					+ " remaining time is clamped to keep the underlying age within short range;"
					+ " with the default despawn rate of 6000 ticks that allows up to roughly 38700 ticks."
					+ " Use null instead if you need an item to stay indefinitely."
					+ " Throws IllegalArgumentException if the entity is not a dropped item"
					+ " or if ticks is negative.";
		}

		@Override
		public Version since() {
			return MSVersion.V3_3_5;
		}
	}
}

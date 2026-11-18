package kr.asmbl.chfeatures;

import com.laytonsmith.PureUtilities.Version;
import com.laytonsmith.annotations.api;
import com.laytonsmith.core.ArgumentValidation;
import com.laytonsmith.core.MSVersion;
import com.laytonsmith.core.Static;
import com.laytonsmith.core.constructs.CVoid;
import com.laytonsmith.core.constructs.Target;
import com.laytonsmith.core.environments.Environment;
import com.laytonsmith.core.exceptions.CRE.CREBadEntityException;
import com.laytonsmith.core.exceptions.CRE.CRECastException;
import com.laytonsmith.core.exceptions.CRE.CREFormatException;
import com.laytonsmith.core.exceptions.CRE.CREPluginInternalException;
import com.laytonsmith.core.exceptions.CRE.CREThrowable;
import com.laytonsmith.core.exceptions.ConfigRuntimeException;
import com.laytonsmith.core.functions.AbstractFunction;
import com.laytonsmith.core.natives.interfaces.Mixed;

import java.lang.reflect.Method;

public class PathFunctions {

	public static String docs() {
		return "CHFeatures pathfinding functions (NMS reflection).";
	}

	// 지연 생성 — json-api 는 서버 클래스패스 없이 이 클래스를 읽는다(핵심 제약 1)
	private static Class<?> pathTypeClass;
	private static Method setMalus;

	@SuppressWarnings({"unchecked", "rawtypes"})
	static void setPathfindingMalus(Object bukkitMob, String type, float value, Target t) {
		Object pathType;
		try {
			if(pathTypeClass == null) {
				pathTypeClass = Class.forName("net.minecraft.world.level.pathfinder.PathType");
			}
			pathType = Enum.valueOf((Class<? extends Enum>) pathTypeClass, type);
		} catch (ClassNotFoundException e) {
			throw new CREPluginInternalException("PathType class not found: " + e.getMessage(), t);
		} catch (IllegalArgumentException e) {
			throw new CREFormatException("Unknown path type: " + type
					+ ". Use a vanilla PathType name such as DAMAGE_OTHER, DANGER_OTHER, WATER or BLOCKED", t);
		}
		try {
			Object handle = NmsPackets.handle(bukkitMob);
			if(setMalus == null) {
				setMalus = handle.getClass().getMethod("setPathfindingMalus", pathTypeClass, float.class);
			}
			setMalus.invoke(handle, pathType, value);
		} catch (ReflectiveOperationException e) {
			throw new CREPluginInternalException("Could not set pathfinding malus: " + e, t);
		}
	}

	@api
	public static class chf_set_pathfinding_malus extends AbstractFunction {

		@Override
		public Class<? extends CREThrowable>[] thrown() {
			return new Class[]{CREBadEntityException.class, CRECastException.class,
					CREFormatException.class, CREPluginInternalException.class};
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
			Object entity = Static.getEntity(args[0], t).getHandle();
			if(!(entity instanceof org.bukkit.entity.Mob)) {
				throw new CREBadEntityException("Entity is not a mob (it has no pathfinder): " + args[0].val(), t);
			}
			String type = args[1].val().toUpperCase();
			float value = (float) ArgumentValidation.getDouble(args[2], t);
			setPathfindingMalus(entity, type, value, t);
			return CVoid.VOID;
		}

		@Override
		public String getName() {
			return "chf_set_pathfinding_malus";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{3};
		}

		@Override
		public String docs() {
			return "void {entityUUID, pathType, malus} Sets this mob's pathfinding malus (cost) for a vanilla"
					+ " PathType, like Mob.setPathfindingMalus. -1 means the mob never paths through that node,"
					+ " 0 means it is as cheap as open ground, higher values make the mob avoid it."
					+ " Vanilla defaults: DAMAGE_OTHER -1 (sweet berry bush, cactus, stonecutter),"
					+ " DANGER_OTHER 8 (next to those), WATER 8, DAMAGE_FIRE 16, DANGER_FIRE 8, BREACH 4."
					+ " The value is per mob and is NOT saved: set it again after the entity is loaded again"
					+ " (chunk load, server restart).";
		}

		@Override
		public Version since() {
			return MSVersion.V3_3_5;
		}
	}
}

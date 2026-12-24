package kr.asmbl.chfeatures;

import com.laytonsmith.PureUtilities.Version;
import com.laytonsmith.annotations.api;
import com.laytonsmith.core.ArgumentValidation;
import com.laytonsmith.core.MSVersion;
import com.laytonsmith.core.Static;
import com.laytonsmith.core.constructs.CNull;
import com.laytonsmith.core.constructs.CVoid;
import com.laytonsmith.core.constructs.Target;
import com.laytonsmith.core.environments.Environment;
import com.laytonsmith.core.exceptions.CRE.CREBadEntityException;
import com.laytonsmith.core.exceptions.CRE.CRECastException;
import com.laytonsmith.core.exceptions.CRE.CREIllegalArgumentException;
import com.laytonsmith.core.exceptions.CRE.CRERangeException;
import com.laytonsmith.core.exceptions.CRE.CREThrowable;
import com.laytonsmith.core.exceptions.ConfigRuntimeException;
import com.laytonsmith.core.functions.AbstractFunction;
import com.laytonsmith.core.natives.interfaces.Mixed;

public class ProjectileFunctions {

	/** chf_set_firework_fuse 상한(틱) */
	private static final int MAX_FUSE = 12000;

	public static String docs() {
		return "CHFeatures projectile and firework functions.";
	}

	@api
	public static class chf_set_projectile_hitbox extends AbstractFunction {

		@Override
		public Class<? extends CREThrowable>[] thrown() {
			return new Class[]{CREBadEntityException.class, CRECastException.class, CRERangeException.class};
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
			org.bukkit.entity.Entity entity = (org.bukkit.entity.Entity) Static.getEntity(args[0], t).getHandle();
			if(args.length == 2) {
				if(!(args[1] instanceof CNull)) {
					throw new CRECastException("Expected null to clear, or width and height scales", t);
				}
				ProjectileHitboxBridge.clear(entity);
				return CVoid.VOID;
			}
			double width = ArgumentValidation.getDouble(args[1], t);
			double height = ArgumentValidation.getDouble(args[2], t);
			if(width < 1.0 || height < 1.0 || width > 16.0 || height > 16.0) {
				throw new CRERangeException("Scales must be between 1 and 16 (vanilla hits still use the real box)", t);
			}
			ProjectileHitboxBridge.set(entity, width, height);
			return CVoid.VOID;
		}

		@Override
		public String getName() {
			return "chf_set_projectile_hitbox";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{2, 3};
		}

		@Override
		public String docs() {
			return "void {entityUUID, widthScale, heightScale | entityUUID, null} Makes projectiles hit this entity"
					+ " inside a bigger box: the bounding box widened around its center by widthScale and raised from"
					+ " the feet by heightScale. The real bounding box (block collision, pathfinding) is not changed."
					+ " Every tick, projectiles in its world whose movement this tick crosses the bigger box (and no"
					+ " block in between; nearest box first, at any speed) are made to hit it through Paper Projectile#hitEntity, so damage, events and"
					+ " piercing work as vanilla. Scales 1..16; 1 and 1, or null, clears it. All projectile types count"
					+ " (fishing hooks too). Kept in memory only: set it again after a server restart or extension reload."
					+ " An unloaded entity keeps its setting and works again when its chunk loads.";
		}

		@Override
		public Version since() {
			return MSVersion.V3_3_5;
		}
	}

	@api
	public static class chf_set_firework_fuse extends AbstractFunction {

		@Override
		public Class<? extends CREThrowable>[] thrown() {
			return new Class[]{CREBadEntityException.class, CRECastException.class, CRERangeException.class,
					CREIllegalArgumentException.class};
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
			org.bukkit.entity.Entity entity = (org.bukkit.entity.Entity) Static.getEntity(args[0], t).getHandle();
			if(!(entity instanceof org.bukkit.entity.Firework firework)) {
				throw new CREIllegalArgumentException("The given entity is not a firework rocket.", t);
			}
			int ticks = ArgumentValidation.getInt32(args[1], t);
			if(ticks < 0 || ticks > MAX_FUSE) {
				throw new CRERangeException("The fuse must be between 0 and " + MAX_FUSE + " ticks.", t);
			}
			firework.setTicksToDetonate(firework.getTicksFlown() + ticks);
			return CVoid.VOID;
		}

		@Override
		public String getName() {
			return "chf_set_firework_fuse";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{2};
		}

		@Override
		public String docs() {
			return "void {entityUUID, ticks} Sets how many ticks from now the given firework rocket explodes."
					+ " 0 explodes it on its next tick. To make a rocket explode right where it is spawned, call this"
					+ " in the closure of spawn_entity(), after set_entity_spec(): the effects are then sent to clients"
					+ " together with the rocket. (Effects set after spawning, as launch_firework() does, reach clients"
					+ " too late for an immediate explosion, which then shows only white smoke.)"
					+ " set_entity_spec() with strength or effects picks a new random fuse, so call this after it."
					+ " Throws IllegalArgumentException if the entity is not a firework rocket and RangeException"
					+ " if ticks is not between 0 and 12000.";
		}

		@Override
		public Version since() {
			return MSVersion.V3_3_5;
		}
	}
}

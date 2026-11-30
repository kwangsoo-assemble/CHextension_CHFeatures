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
import com.laytonsmith.core.exceptions.CRE.CRERangeException;
import com.laytonsmith.core.exceptions.CRE.CREThrowable;
import com.laytonsmith.core.exceptions.ConfigRuntimeException;
import com.laytonsmith.core.functions.AbstractFunction;
import com.laytonsmith.core.natives.interfaces.Mixed;

public class ProjectileFunctions {

	public static String docs() {
		return "CHFeatures projectile hit functions.";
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
}

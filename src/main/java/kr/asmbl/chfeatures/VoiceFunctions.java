package kr.asmbl.chfeatures;

import com.laytonsmith.PureUtilities.Version;
import com.laytonsmith.annotations.api;
import com.laytonsmith.core.ArgumentValidation;
import com.laytonsmith.core.MSVersion;
import com.laytonsmith.core.Static;
import com.laytonsmith.core.constructs.CArray;
import com.laytonsmith.core.constructs.CBoolean;
import com.laytonsmith.core.constructs.CNull;
import com.laytonsmith.core.constructs.CString;
import com.laytonsmith.core.constructs.Target;
import com.laytonsmith.core.environments.Environment;
import com.laytonsmith.core.exceptions.CRE.CRECastException;
import com.laytonsmith.core.exceptions.CRE.CREFormatException;
import com.laytonsmith.core.exceptions.CRE.CREPlayerOfflineException;
import com.laytonsmith.core.exceptions.CRE.CREThrowable;
import com.laytonsmith.core.exceptions.ConfigRuntimeException;
import com.laytonsmith.core.functions.AbstractFunction;
import com.laytonsmith.core.natives.interfaces.Mixed;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

/**
 * Simple Voice Chat 통화 그룹 함수 — SVC 타입은 VoiceBridge 에만(@api 시그니처 · 몸 모두 참조 0).
 */
public class VoiceFunctions {

	public static String docs() {
		return "Functions for Simple Voice Chat groups (create, join, leave) through its server API.";
	}

	private static boolean svc() {
		return Bukkit.getPluginManager().isPluginEnabled("voicechat");
	}

	private static Player player(Mixed arg, Target t) {
		return (Player) Static.GetPlayer(arg, t).getHandle();
	}

	private abstract static class VoiceFunction extends AbstractFunction {

		@Override
		public boolean isRestricted() {
			return true;
		}

		@Override
		public Boolean runAsync() {
			return false;
		}

		@Override
		public Version since() {
			return MSVersion.V3_3_5;
		}
	}

	@api
	public static class chf_voice_group extends VoiceFunction {

		@Override
		public Class<? extends CREThrowable>[] thrown() {
			return new Class[]{CRECastException.class, CREFormatException.class};
		}

		@Override
		public Mixed exec(Target t, Environment environment, Mixed... args) throws ConfigRuntimeException {
			String name = args[0].val();
			String type = "open";
			boolean persistent = true;
			String password = null;
			if(args.length == 2 && !(args[1] instanceof CNull)) {
				if(!(args[1] instanceof CArray o)) {
					throw new CRECastException("Expecting an options array.", t);
				}
				if(o.containsKey("type")) {
					type = o.get("type", t).val().toLowerCase();
					if(!type.equals("open") && !type.equals("normal") && !type.equals("isolated")) {
						throw new CREFormatException("type must be open, normal or isolated.", t);
					}
				}
				if(o.containsKey("persistent")) {
					persistent = ArgumentValidation.getBooleanObject(o.get("persistent", t), t);
				}
				if(o.containsKey("password") && !(o.get("password", t) instanceof CNull)) {
					password = o.get("password", t).val();
				}
			}
			if(!svc()) {
				return CNull.NULL;
			}
			String id = VoiceBridge.ensureGroup(name, type, persistent, password);
			return id == null ? CNull.NULL : new CString(id, t);
		}

		@Override
		public String getName() {
			return "chf_voice_group";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{1, 2};
		}

		@Override
		public String docs() {
			return "string {name, [options]} Finds the Simple Voice Chat group with this name, or creates it if there is"
					+ " none, and returns its id. Options: type (open, normal or isolated — default open), persistent"
					+ " (stays when empty — default true), password (default none). An existing group is used as it is;"
					+ " if its type, persistence or password differ from the options a warning goes to the console."
					+ " Returns null if Simple Voice Chat is not installed or its voice server is not running.";
		}
	}

	@api
	public static class chf_voice_set_group extends VoiceFunction {

		@Override
		public Class<? extends CREThrowable>[] thrown() {
			return new Class[]{CREPlayerOfflineException.class};
		}

		@Override
		public Mixed exec(Target t, Environment environment, Mixed... args) throws ConfigRuntimeException {
			Player p = player(args[0], t);
			String name = args[1] instanceof CNull ? null : args[1].val();
			if(!svc()) {
				return CBoolean.FALSE;
			}
			return CBoolean.get(VoiceBridge.setGroup(p.getUniqueId(), name));
		}

		@Override
		public String getName() {
			return "chf_voice_set_group";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{2};
		}

		@Override
		public String docs() {
			return "boolean {player, name | player, null} Puts the player into the Simple Voice Chat group with this"
					+ " name (no password needed), or takes them out of their group with null. Returns false if the"
					+ " player does not have the voice chat mod, the group does not exist (create it with"
					+ " chf_voice_group first) or Simple Voice Chat is not installed.";
		}
	}

	@api
	public static class chf_voice_group_of extends VoiceFunction {

		@Override
		public Class<? extends CREThrowable>[] thrown() {
			return new Class[]{CREPlayerOfflineException.class};
		}

		@Override
		public Mixed exec(Target t, Environment environment, Mixed... args) throws ConfigRuntimeException {
			Player p = player(args[0], t);
			if(!svc()) {
				return CNull.NULL;
			}
			String name = VoiceBridge.groupOf(p.getUniqueId());
			return name == null ? CNull.NULL : new CString(name, t);
		}

		@Override
		public String getName() {
			return "chf_voice_group_of";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{1};
		}

		@Override
		public String docs() {
			return "string {player} The name of the Simple Voice Chat group the player is in, or null if none"
					+ " (or if Simple Voice Chat is not installed).";
		}
	}
}

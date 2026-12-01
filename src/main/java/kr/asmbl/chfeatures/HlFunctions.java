package kr.asmbl.chfeatures;

import com.laytonsmith.PureUtilities.Version;
import com.laytonsmith.annotations.api;
import com.laytonsmith.core.MSVersion;
import com.laytonsmith.core.constructs.CBoolean;
import com.laytonsmith.core.constructs.CVoid;
import com.laytonsmith.core.constructs.Target;
import com.laytonsmith.core.environments.Environment;
import com.laytonsmith.core.exceptions.CRE.CREThrowable;
import com.laytonsmith.core.exceptions.ConfigRuntimeException;
import com.laytonsmith.core.functions.AbstractFunction;
import com.laytonsmith.core.natives.interfaces.Mixed;

import org.bukkit.Bukkit;

/**
 * HarnessLink(하네스 로컬 브리지 · 서버 플러그인) 연동 함수 — 콘텐츠가 테이프에 매듭을 남기고 하네스의 물음에 답한다.
 *
 * 중요: 이 파일의 @api 클래스에는 HarnessLink 타입을 직접 참조하지 않는다(시그니처 포함 — provided 의존성).
 * 플러그인 API 호출은 전부 HarnessBridge 에 위임한다 (FcFunctions 와 같은 격리 · CLAUDE.md 핵심 제약 2 · 3).
 * HarnessLink 는 개발 서버에만 있다 — 없으면 예외 없이 조용히 넘어간다(콘텐츠 스크립트가 깨지지 않게).
 */
public class HlFunctions {

	public static String docs() {
		return "Functions for the HarnessLink plugin: the development harness's server tape and requests."
				+ " All of them are no-ops when HarnessLink is not installed.";
	}

	private static boolean present() {
		return Bukkit.getPluginManager().isPluginEnabled("HarnessLink");
	}

	private abstract static class HlFunction extends AbstractFunction {

		@Override
		public boolean isRestricted() {
			return true;
		}

		@Override
		public Boolean runAsync() {
			return null;
		}

		@Override
		public Version since() {
			return MSVersion.V3_3_5;
		}

		@Override
		public Class<? extends CREThrowable>[] thrown() {
			return new Class[]{};
		}
	}

	@api
	public static class hl_linked extends HlFunction {
		@Override
		public Mixed exec(Target t, Environment environment, Mixed... args) throws ConfigRuntimeException {
			return CBoolean.get(present() && HarnessBridge.linked());
		}

		@Override
		public String getName() {
			return "hl_linked";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{0};
		}

		@Override
		public String docs() {
			return "boolean {} Returns whether the HarnessLink plugin is installed and its local bridge is open"
					+ " (the development harness can attach). False on servers without HarnessLink.";
		}
	}

	@api
	public static class hl_tape extends HlFunction {
		@Override
		public Mixed exec(Target t, Environment environment, Mixed... args) throws ConfigRuntimeException {
			if(present()) {
				HarnessBridge.tape(args[0].val(), HlJson.toJson(args[1]).toString());
			}
			return CVoid.VOID;
		}

		@Override
		public String getName() {
			return "hl_tape";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{2};
		}

		@Override
		public String docs() {
			return "void {kind, data} Leaves a line on the HarnessLink server tape (tape kind 'ch', data {kind, data})."
					+ " kind is a string chosen by the script; data is any value (null, boolean, int, double, string or"
					+ " array are kept as JSON, anything else is stored as its string form or a type placeholder such as"
					+ " '<CByteArray>' — it never throws)."
					+ " The line is put into memory and the function returns immediately — no file or network work on"
					+ " the calling thread, so it is safe inside intervals and event handlers."
					+ " Does nothing when HarnessLink is not installed.";
		}
	}

	@api
	public static class hl_reply extends HlFunction {
		@Override
		public Mixed exec(Target t, Environment environment, Mixed... args) throws ConfigRuntimeException {
			return CBoolean.get(present() && HarnessBridge.reply(args[0].val(), HlJson.toJson(args[1]).toString()));
		}

		@Override
		public String getName() {
			return "hl_reply";
		}

		@Override
		public Integer[] numArgs() {
			return new Integer[]{2};
		}

		@Override
		public String docs() {
			return "boolean {id, data} Answers a harness request received through the hl_request event (id is the event's"
					+ " id). data is any value, converted like in hl_tape(). Returns true if the request was still"
					+ " waiting; false if it already timed out, was already answered, or HarnessLink is not installed."
					+ " May be called later than the event handler (for example from set_timeout), as long as the"
					+ " request has not timed out.";
		}
	}
}

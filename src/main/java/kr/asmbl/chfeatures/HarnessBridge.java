package kr.asmbl.chfeatures;

import com.laytonsmith.commandhelper.CommandHelperPlugin;
import com.laytonsmith.core.events.Driver;
import com.laytonsmith.core.events.EventUtils;

import kr.asmbl.harnesslinkserver.api.HarnessLinkApi;
import kr.asmbl.harnesslinkserver.api.HarnessRequestEvent;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

/**
 * HarnessLink 플러그인(하네스 로컬 브리지 · 서버 쪽) API 를 실제로 만지는 유일한 클래스 (FcBridge 와 같은 격리 — CLAUDE.md 핵심 제약 3).
 * 어노테이션 없음 · HlFunctions 는 플러그인이 켜져 있는지 본 뒤 여기로 위임한다.
 * <p>
 * 값은 JSON 글로 주고받는다 — 테이프 넣기는 HarnessLink 가 메모리 링에 넣고 바로 돌아온다(파일은 그쪽 전용 스레드).
 * 서비스는 부를 때마다 찾는다(HarnessLink 가 꺼졌다 켜져도 옛 객체를 잡고 있지 않게) · 없으면 아무것도 안 한다.
 */
final class HarnessBridge {

	private HarnessBridge() {
	}

	private static HarnessLinkApi api() {
		return Bukkit.getServicesManager().load(HarnessLinkApi.class);
	}

	static boolean linked() {
		HarnessLinkApi a = api();
		return a != null && a.linked();
	}

	static void tape(String kind, String dataJson) {
		HarnessLinkApi a = api();
		if(a != null) {
			a.tape(kind, dataJson);
		}
	}

	static boolean reply(String id, String dataJson) {
		HarnessLinkApi a = api();
		return a != null && a.reply(id, dataJson);
	}

	// ── 이벤트 (Bukkit → CH)

	private static Listener listener;

	/** Extension.onStartup — HarnessLink 가 켜져 있을 때만 */
	static void register() {
		if(listener != null || !Bukkit.getPluginManager().isPluginEnabled("HarnessLink")) {
			return;
		}
		listener = new HlListener();
		CommandHelperPlugin.self.registerEvents(listener);
	}

	static void unregister() {
		if(listener != null) {
			HandlerList.unregisterAll(listener);
			listener = null;
		}
	}

	public static final class HlListener implements Listener {
		@EventHandler(priority = EventPriority.MONITOR)
		public void onRequest(HarnessRequestEvent e) {
			EventUtils.TriggerListener(Driver.EXTENSION, "hl_request", new HlRequest(e.getId(), e.getKind(), e.getArgsJson()));
		}
	}
}

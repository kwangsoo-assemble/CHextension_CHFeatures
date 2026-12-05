package kr.asmbl.chfeatures;

import com.laytonsmith.core.Static;

import de.maxhenkel.voicechat.api.Group;
import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatServerApi;

import java.util.UUID;

/**
 * Simple Voice Chat 통화 그룹 — SVC 타입은 이 클래스에만 둔다(VoiceFunctions 는 문자열 · 불만 넘긴다).
 */
final class VoiceBridge {

	private static final String API_IMPL = "de.maxhenkel.voicechat.plugins.impl.VoicechatServerApiImpl";

	private VoiceBridge() {
	}

	// ⚠ BukkitVoicechatService.registerPlugin 으로 받지 않는다 — SVC 는 켜질 때 한 번만 플러그인을 initialize 해서 늦게 뜨는 확장 · /reloadaliases 뒤엔 안 온다
	private static VoicechatServerApi api() {
		try {
			return (VoicechatServerApi) Class.forName(API_IMPL).getMethod("instance").invoke(null);
		} catch(ReflectiveOperationException | ClassCastException | LinkageError ex) {
			return null;
		}
	}

	private static Group find(VoicechatServerApi api, String name) {
		for(Group g : api.getGroups()) {
			if(name.equals(g.getName())) {
				return g;
			}
		}
		return null;
	}

	private static Group.Type type(String type) {
		return switch(type) {
			case "normal" -> Group.Type.NORMAL;
			case "isolated" -> Group.Type.ISOLATED;
			default -> Group.Type.OPEN;
		};
	}

	/** 이름이 같은 그룹 id — 없으면 만든다 · SVC 서버가 안 떠 있으면 null. */
	static String ensureGroup(String name, String type, boolean persistent, String password) {
		VoicechatServerApi api = api();
		if(api == null) {
			return null;
		}
		Group g = find(api, name);
		if(g != null) {
			if(g.getType() != type(type) || g.isPersistent() != persistent || g.hasPassword() != (password != null)) {
				Static.getLogger().warning("[CHFeatures] 통화 그룹 '" + name + "' 이 이미 있어 그대로 쓴다 — 유형 · 유지 · 암호가 요청과 다르다");
			}
			return g.getId().toString();
		}
		try {
			Group.Builder b = api.groupBuilder().setName(name).setType(type(type)).setPersistent(persistent);
			if(password != null) {
				b.setPassword(password);
			}
			return b.build().getId().toString();
		} catch(RuntimeException ex) {
			Static.getLogger().warning("[CHFeatures] 통화 그룹 '" + name + "' 을 만들지 못했다 — " + ex.getMessage());
			return null;
		}
	}

	/** 그룹에 넣는다(name null = 뺀다) · SVC 모드가 없는 사람 · 없는 그룹이면 false. */
	static boolean setGroup(UUID player, String name) {
		VoicechatServerApi api = api();
		if(api == null) {
			return false;
		}
		VoicechatConnection c = api.getConnectionOf(player);
		if(c == null || !c.isInstalled()) {
			return false;
		}
		if(name == null) {
			c.setGroup(null);
			return true;
		}
		Group g = find(api, name);
		if(g == null) {
			return false;
		}
		c.setGroup(g);
		return true;
	}

	/** 지금 그룹 이름 · 없으면 null. */
	static String groupOf(UUID player) {
		VoicechatServerApi api = api();
		if(api == null) {
			return null;
		}
		VoicechatConnection c = api.getConnectionOf(player);
		if(c == null) {
			return null;
		}
		Group g = c.getGroup();
		return g == null ? null : g.getName();
	}
}

package kr.asmbl.chfeatures;

import com.laytonsmith.core.events.BindableEvent;

/** hl_request — 하네스가 서버(CH)에 물었다 · HarnessLink 타입 없이 값만 (DialogClick 과 같은 꼴) */
final class HlRequest implements BindableEvent {
	final String id;
	final String kind;
	/** 인자 — JSON 객체 글 */
	final String argsJson;

	HlRequest(String id, String kind, String argsJson) {
		this.id = id;
		this.kind = kind;
		this.argsJson = argsJson;
	}

	@Override
	public Object _GetObject() {
		return this;
	}
}

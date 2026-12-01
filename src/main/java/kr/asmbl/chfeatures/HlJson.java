package kr.asmbl.chfeatures;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.laytonsmith.core.constructs.CArray;
import com.laytonsmith.core.constructs.CBoolean;
import com.laytonsmith.core.constructs.CDouble;
import com.laytonsmith.core.constructs.CInt;
import com.laytonsmith.core.constructs.CNull;
import com.laytonsmith.core.constructs.CString;
import com.laytonsmith.core.constructs.Target;
import com.laytonsmith.core.natives.interfaces.Mixed;

import java.util.Map;

/**
 * CH 값 ↔ JSON (HarnessLink 다리용). 플러그인 타입을 쓰지 않는다 — HarnessLink · FiguraController 가 없어도 로드된다.
 * <p>
 * {@link #toJson} 은 **던지지 않는다** — 테이프에 남기는 값은 무엇이든 받는다(클로저 · 바이트 배열 같은 것은 글로).
 * FcBridge 의 변환은 못 보내는 타입에 예외를 던지고 FiguraController 타입과 한 클래스에 있어 따로 둔다.
 */
final class HlJson {

	private static final int MAX_DEPTH = 32;

	private HlJson() {
	}

	static JsonElement toJson(Mixed m) {
		return toJson(m, 0);
	}

	private static JsonElement toJson(Mixed m, int depth) {
		if(m == null || m instanceof CNull) {
			return JsonNull.INSTANCE;
		}
		if(m instanceof CBoolean b) {
			return new JsonPrimitive(b.getBoolean());
		}
		if(m instanceof CInt i) {
			return new JsonPrimitive(i.getInt());
		}
		if(m instanceof CDouble d) {
			double v = d.getDouble();
			// JSON 에는 NaN · 무한대가 없다
			return Double.isNaN(v) || Double.isInfinite(v) ? new JsonPrimitive(String.valueOf(v)) : new JsonPrimitive(v);
		}
		if(m instanceof CString) {
			return new JsonPrimitive(m.val());
		}
		try {
			if(m instanceof CArray a && depth < MAX_DEPTH) {
				Target t = Target.UNKNOWN;
				if(a.isAssociative()) {
					JsonObject o = new JsonObject();
					for(Mixed k : a.keySet()) {
						o.add(k.val(), toJson(a.get(k, t), depth + 1));
					}
					return o;
				}
				JsonArray arr = new JsonArray();
				for(Mixed v : a.asList()) {
					arr.add(toJson(v, depth + 1));
				}
				return arr;
			}
			return new JsonPrimitive(m.val());
		} catch(RuntimeException ex) {
			// 바이트 배열처럼 목록으로 못 펴는 배열 · 글로도 못 바꾸는 값
			return new JsonPrimitive("<" + m.getClass().getSimpleName() + ">");
		}
	}

	/** JSON 글 → CH 값 · 못 읽으면 글 그대로 */
	static Mixed parse(String json, Target t) {
		if(json == null) {
			return CNull.NULL;
		}
		try {
			return toMixed(JsonParser.parseString(json), t);
		} catch(RuntimeException ex) {
			return new CString(json, t);
		}
	}

	/** 정수는 int · 소수점이 있으면 double (CH json_decode 는 1.0 을 1 로 바꾼다 — FcBridge 와 같은 까닭으로 직접 한다) */
	static Mixed toMixed(JsonElement e, Target t) {
		if(e == null || e.isJsonNull()) {
			return CNull.NULL;
		}
		if(e.isJsonPrimitive()) {
			JsonPrimitive p = e.getAsJsonPrimitive();
			if(p.isBoolean()) {
				return CBoolean.get(p.getAsBoolean());
			}
			if(p.isString()) {
				return new CString(p.getAsString(), t);
			}
			String s = p.getAsNumber().toString();
			if(s.matches("-?[0-9]+")) {
				try {
					return new CInt(Long.parseLong(s), t);
				} catch(NumberFormatException ex) {
					// long 범위를 넘는 정수
				}
			}
			return new CDouble(p.getAsDouble(), t);
		}
		if(e.isJsonArray()) {
			CArray a = new CArray(t);
			for(JsonElement v : e.getAsJsonArray()) {
				a.push(toMixed(v, t), t);
			}
			return a;
		}
		CArray o = CArray.GetAssociativeArray(t);
		for(Map.Entry<String, JsonElement> en : e.getAsJsonObject().entrySet()) {
			o.set(en.getKey(), toMixed(en.getValue(), t), t);
		}
		return o;
	}
}

# CHextension_CHFeatures

**[한국어](#한국어)** 설명은 아래에 있습니다.

> A **custom CommandHelper (MethodScript) extension** for Purpur 1.21.8 (Paper-based) servers.
> It exposes Paper API · NMS · other plugins (ModelEngine · [FiguraFSB](https://github.com/kwangsoo-assemble/MCplugin_FiguraFSB_quadaFork) ·
> [FiguraController](https://github.com/kwangsoo-assemble/MCplugin_FiguraController) · Simple Voice Chat) as MethodScript functions and events.
> Package `kr.asmbl.chfeatures`.

> This extension was written with an AI coding assistant (Claude Code) and checked by the maintainer on a real server.
> The function and event list is in `CLAUDE.md` («함수 인벤토리»), and per-version changes are in `CHANGELOG.md` (both in Korean).

## Environment

- Java 21+ (locally: Temurin 25)
- Maven Wrapper included (`mvnw.cmd`) — no separate Maven install needed
- CommandHelper 3.3.5-SNAPSHOT (letsbuild.net Jenkins build)
- Paper API 1.21.8-R0.1-SNAPSHOT
- Minecraft 26.4.1: `main` is the 26.4.1 build (see "26.4.1 build (main)" below) · the 1.21.8 build is on the [`1.21.8`](https://github.com/kwangsoo-assemble/CHextension_CHFeatures/tree/1.21.8) branch

## One-time setup: install the CommandHelper jar into the local repository

CommandHelper is not on a public Maven repository, so the full jar from Jenkins has to be installed into the
local Maven repository (put the downloaded jar in `libs/` — it is not committed to this repository).

```
.\mvnw.cmd install:install-file "-Dfile=libs/commandhelper-3.3.5-SNAPSHOT-full.jar" "-DgroupId=com.sk89q" "-DartifactId=commandhelper" "-Dversion=3.3.5-SNAPSHOT" "-Dclassifier=full" "-Dpackaging=jar"
```

When updating the CH snapshot, download it again from the link below and rerun the command:
https://letsbuild.net/jenkins/job/CommandHelper/lastSuccessfulBuild/artifact/target/commandhelper-3.3.5-SNAPSHOT-full.jar

The FiguraFSB jar needs the same local install (copy the FSB project's build output into `libs/`):

```
.\mvnw.cmd install:install-file "-Dfile=libs/figura-fsb-0.1.6-spigot.jar" "-DgroupId=org.figuramc.figura" "-DartifactId=figura-fsb-spigot" "-Dversion=0.1.6" "-Dpackaging=jar"
```

The FiguraController integration (0.9.0+) is installed locally from the plugin repository (`../FiguraController`):

```
cd ../FiguraController && .\mvnw.cmd install
```

The Simple Voice Chat integration (0.17.0+) compiles against the plugin jar installed on the server (`voicechat-bukkit-<version>.jar`) — copy it into `libs/` and install it locally (it is not committed to this repository):

```
.\mvnw.cmd install:install-file "-Dfile=libs/voicechat-bukkit-2.6.21.jar" "-DgroupId=de.maxhenkel.voicechat" "-DartifactId=voicechat-bukkit" "-Dversion=2.6.21" "-Dpackaging=jar"
```

ModelEngine resolves automatically from its public repository (mvn.lumine.io).
Keep the FSB/MEG/Simple Voice Chat versions in line with the versions installed on the server, and bump them in pom.xml when they change.

## 26.4.1 build (main)

Since 2026-12-18, `main` is the Paper **26.4.1** build. The 1.21.8 build moved to the [`1.21.8`](https://github.com/kwangsoo-assemble/CHextension_CHFeatures/tree/1.21.8) branch.
This README is kept identical on both branches (`main` and `1.21.8`). Outside this section it describes the 1.21.8 build; this section lists what differs on 26.4.1.

- General-purpose functions and events from the 1.21.8 build moved into the fork's 3.3.5.3 core and were removed from the 26.4.1 build: `get_heightmap_highest_block_at` → `get_highest_block_at(…, heightmap)`, `chf_pcooldown` / `chf_set_pcooldown` → `pcooldown` / `set_pcooldown`, `chf_get/set_entity_data` → `get/set_entity_data`, `chf_heal` → `heal_entity`, `chf_get_tracked_by` → `get_tracked_by`, `chf_collision_top` → `get_collision_top`, `chf_play_hurt_animation` → `play_entity_effect(…, 'HURT')`, `get/set_trading_inventory`, event `chf_block_destroy` → `block_destroy`.
- ⚠ Pairs with core `3.3.5.3`. It is built against [CommandHelper quadaFork](https://github.com/kwangsoo-assemble/MCplugin_CommandHelper_quadaFork) `3.3.5.3` (Java 25 · `paper-api 26.4.1.build.72-alpha`).
- Dialog text uses the fork's text rules: MiniMessage tags, and `§` codes still work.
- Version `0.18.0+26.4.1` · release `v0.18.0+26.4.1` (2026-12-20) — "Latest" on `main` · 1.21.8 releases use tags without a suffix.
- Building: install the fork's full jar as `com.sk89q:commandhelper:3.3.5.3:full`, then `./mvnw package` with a Java 25 JDK.

## Building

```
.\mvnw.cmd package
```

Output: `target/chfeatures-<version>.jar`
→ put it in the server's `plugins/CommandHelper/extensions/` and run `/reloadaliases` (or restart the server).

## Structure

- `src/main/java/kr/asmbl/chfeatures/Extension.java` — the `@MSExtension` lifecycle class
- `src/main/java/kr/asmbl/chfeatures/Functions.java` — `@api` functions (sample: `chf_version()`)
- At build time `maven-processor-plugin` validates the extension annotations at compile time, and
  `exec-maven-plugin` (CacheAnnotations) bundles the annotation cache used at runtime into the jar.
  Both plugins are required — without them the extension does not load or loads very slowly.

## References

- Official docs: https://methodscript.com/docs/3.3.5/Extension_Development.html
- Reference extensions: [CHPaper](https://github.com/PseudoKnight/CHPaper), [CHNaughty](https://github.com/PseudoKnight/CHNaughty)
- Build server: https://letsbuild.net/jenkins/

## License

**MIT** (`LICENSE`).

---

# 한국어

> Purpur 1.21.8(Paper 기반) 서버용 **커스텀 CommandHelper(MethodScript) 확장**이다.
> Paper API · NMS · 다른 플러그인(ModelEngine · [FiguraFSB](https://github.com/kwangsoo-assemble/MCplugin_FiguraFSB_quadaFork) ·
> [FiguraController](https://github.com/kwangsoo-assemble/MCplugin_FiguraController) · Simple Voice Chat)의 기능을 MethodScript 함수 · 이벤트로 연다.
> 패키지 `kr.asmbl.chfeatures`.

> 이 확장은 AI 코딩 도구(Claude Code)로 작성했고 유지보수자가 실제 서버에서 확인했다.
> 함수 · 이벤트 목록은 `CLAUDE.md` 「함수 인벤토리」, 버전별 변경은 `CHANGELOG.md` 에 있다.

## 환경

- Java 21+ (로컬: Temurin 25)
- Maven Wrapper 내장 (`mvnw.cmd`) — Maven 별도 설치 불필요
- CommandHelper 3.3.5-SNAPSHOT (letsbuild.net Jenkins 빌드)
- Paper API 1.21.8-R0.1-SNAPSHOT
- Minecraft 26.4.1: `main` 이 26.4.1 판이다 (아래 «26.4.1 판 (main)») · 1.21.8 판은 가지 [`1.21.8`](https://github.com/kwangsoo-assemble/CHextension_CHFeatures/tree/1.21.8)

## 최초 1회: CommandHelper jar 로컬 레포 설치

CommandHelper는 공개 메이븐 레포에 없으므로, Jenkins에서 받은 full jar를
로컬 메이븐 레포에 설치해야 한다. (`libs/`에 다운로드된 jar 사용 — 저장소에는 올리지 않는다)

```
.\mvnw.cmd install:install-file "-Dfile=libs/commandhelper-3.3.5-SNAPSHOT-full.jar" "-DgroupId=com.sk89q" "-DartifactId=commandhelper" "-Dversion=3.3.5-SNAPSHOT" "-Dclassifier=full" "-Dpackaging=jar"
```

CH 스냅샷을 갱신할 때는 아래에서 다시 받아 위 명령을 재실행:
https://letsbuild.net/jenkins/job/CommandHelper/lastSuccessfulBuild/artifact/target/commandhelper-3.3.5-SNAPSHOT-full.jar

FiguraFSB 연동용 jar도 동일하게 로컬 설치가 필요하다 (FSB 프로젝트 빌드 산출물을 `libs/`에 복사):

```
.\mvnw.cmd install:install-file "-Dfile=libs/figura-fsb-0.1.6-spigot.jar" "-DgroupId=org.figuramc.figura" "-DartifactId=figura-fsb-spigot" "-Dversion=0.1.6" "-Dpackaging=jar"
```

FiguraController 연동(0.9.0~)은 플러그인 저장소(`../FiguraController`)에서 로컬 설치한다:

```
cd ../FiguraController && .\mvnw.cmd install
```

Simple Voice Chat 연동(0.17.0~)은 서버에 깐 플러그인 jar(`voicechat-bukkit-<판>.jar`)를 `libs/`에 복사해 로컬 설치한다(저장소에는 올리지 않는다):

```
.\mvnw.cmd install:install-file "-Dfile=libs/voicechat-bukkit-2.6.21.jar" "-DgroupId=de.maxhenkel.voicechat" "-DartifactId=voicechat-bukkit" "-Dversion=2.6.21" "-Dpackaging=jar"
```

ModelEngine은 공개 레포(mvn.lumine.io)에서 자동 해석되므로 별도 설치 불필요.
FSB/MEG/Simple Voice Chat 버전은 서버 설치 버전과 일치시키고, 갱신 시 pom.xml의 버전도 같이 올린다.

## 26.4.1 판 (main)

2026-12-18 부터 `main` 이 Paper **26.4.1** 판이다. 1.21.8 판은 가지 [`1.21.8`](https://github.com/kwangsoo-assemble/CHextension_CHFeatures/tree/1.21.8) 로 옮겼다.
이 README 는 두 가지(`main` · `1.21.8`)에 같은 글로 둔다. 이 절 밖의 설명은 1.21.8 판 기준이고, 여기에는 26.4.1 판에서 다른 것을 적는다.

- 1.21.8 판의 일반 기능 함수 · 이벤트는 포크 3.3.5.3 코어로 옮겨 26.4.1 판에서는 뺐다 — `get_heightmap_highest_block_at` → `get_highest_block_at(…, heightmap)` · `chf_pcooldown` · `chf_set_pcooldown` → `pcooldown` · `set_pcooldown` · `chf_get/set_entity_data` → `get/set_entity_data` · `chf_heal` → `heal_entity` · `chf_get_tracked_by` → `get_tracked_by` · `chf_collision_top` → `get_collision_top` · `chf_play_hurt_animation` → `play_entity_effect(…, 'HURT')` · `get/set_trading_inventory` · 이벤트 `chf_block_destroy` → `block_destroy`.
- ⚠ 코어 `3.3.5.3` 과 짝이다. [CommandHelper quadaFork](https://github.com/kwangsoo-assemble/MCplugin_CommandHelper_quadaFork) `3.3.5.3` 에 맞춰 빌드한다(Java 25 · `paper-api 26.4.1.build.72-alpha`).
- 대화창 글은 포크의 텍스트 규칙을 따른다 — MiniMessage 태그 · `§` 색코드도 된다.
- 판 `0.18.0+26.4.1` · 릴리스 `v0.18.0+26.4.1`(2026-12-20) — `main` 의 «Latest» · 1.21.8 판 릴리스는 꼬리 없는 태그다.
- 빌드: 포크 full jar 를 `com.sk89q:commandhelper:3.3.5.3:full` 로 로컬 설치한 뒤 Java 25 JDK 로 `./mvnw package`.

## 빌드

```
.\mvnw.cmd package
```

산출물: `target/chfeatures-<버전>.jar`
→ 서버의 `plugins/CommandHelper/extensions/`에 넣고 `/reloadaliases` (또는 서버 재시작).

## 구조

- `src/main/java/kr/asmbl/chfeatures/Extension.java` — `@MSExtension` 라이프사이클 클래스
- `src/main/java/kr/asmbl/chfeatures/Functions.java` — `@api` 함수들 (샘플: `chf_version()`)
- 빌드 시 `maven-processor-plugin`이 확장 어노테이션을 컴파일 타임 검증하고,
  `exec-maven-plugin`(CacheAnnotations)이 런타임 로딩용 어노테이션 캐시를 jar에 포함시킨다.
  이 두 플러그인은 필수 — 빼면 확장이 로드되지 않거나 매우 느려진다.

## 참고

- 공식 문서: https://methodscript.com/docs/3.3.5/Extension_Development.html
- 참고 확장: [CHPaper](https://github.com/PseudoKnight/CHPaper), [CHNaughty](https://github.com/PseudoKnight/CHNaughty)
- 빌드 서버: https://letsbuild.net/jenkins/

## 라이선스

**MIT** (`LICENSE`).

# CHFeatures 변경 이력

버전은 `pom.xml` + `Extension.java`(SimpleVersion) 동기. 규칙은 CLAUDE.md의 "업데이트 규칙" 참고.
(0.4.2 이전 이력은 소급 정리한 것 — 이후 버전부터는 업데이트 시점에 기록할 것)

## 0.19.0+26.4.1

- **추가** `chf_set_firework_fuse(entity, ticks)` → void — 폭죽 로켓이 지금부터 몇 틱 뒤에 터질지 정한다(0 ~ 12000 · 0 = 다음 틱) · Paper `Firework#setTicksToDetonate`(쏜 때부터 센다)에 지금까지 난 틱을 더해 넘긴다
  - 세운 자리에서 바로 터뜨리려면 `spawn_entity` 의 클로저 안에서 `set_entity_spec`(효과) **뒤에** 부른다 — 클로저는 월드에 넣기 전에 돌아 효과가 로켓과 함께 클라에 간다 · `set_entity_spec` 은 도화선을 새로 뽑으므로 순서를 지킨다
  - 왜: 코어 `launch_firework` 의 세기 -1 은 세운 뒤에 효과를 넣고 터뜨려 클라가 색을 모른 채 터진다(흰 연기만) — 생일라이브 완성 연출 · 🙋 «소환된 폭죽 엔티티 바로 터트리는 함수같은게 필요하다면 … 함수 추가해도 좋아»
  - 기울이기는 코어 `set_entity_velocity` 로 된다 — `BURST` 불꽃은 로켓 속도의 절반을 물려받는다

## 0.18.0+26.4 (`26.4` 가지)

- **지움** CommandHelper 포크 3.3.5.3 코어로 옮긴 것 — `get_heightmap_highest_block_at` → 코어 `get_highest_block_at(…, heightmap)` · `chf_pcooldown` · `chf_set_pcooldown` → 코어 `pcooldown` · `set_pcooldown`(쿨타임 그룹 키) · `chf_get_entity_data` · `chf_set_entity_data` → `get_entity_data` · `set_entity_data`(옛 `chfeatures:data` 를 읽고 쓸 때 옮겨 담는다) · `chf_heal` → `heal_entity` · `chf_get_tracked_by` → `get_tracked_by` · `chf_collision_top` → `get_collision_top` · `chf_play_hurt_animation` → `play_entity_effect(…, 'HURT')` · `get_trading_inventory` · `set_trading_inventory` → 코어 같은 이름 · 이벤트 `chf_block_destroy` → 코어 `block_destroy`
- **바뀜** `commandhelper` 3.3.5.3 에 맞춰 빌드 — ⚠ 이 판은 코어 3.3.5.3 과 짝이다(3.3.5.2 이하 위에 올리면 지운 함수가 어디에도 없다)
- 왜: 하네스 `projects/mc_repositories/design/CH_서버코드_26.4/plan.md` §2-3 — 확장 전용이 아닌 일반 기능은 코어에 둔다

## 0.17.1+26.4 (`26.4` 가지)

- **바뀜** Paper 26.4 · CommandHelper 포크(`kwangsoo-assemble/MCplugin_CommandHelper_quadaFork` 3.3.5.1) 기준으로 빌드 — pom `paper-api` 26.4.build.58-alpha · `commandhelper` 3.3.5.1(포크 full jar 를 로컬 설치) · Java release 25 · 함수 · 이벤트는 0.17.0 과 같다
- **바뀜** 대화창 글(`chf_show_dialog`)이 CH 포크의 텍스트 규칙을 따른다 — `LegacyComponentSerializer` 대신 CH 의 `BukkitText.in`(MiniMessage 태그 · § 색코드 둘 다) · 변환을 CH 한 곳에 둬서 CH 함수와 같은 글이 같은 모습으로 나온다
- 왜: 하네스 `projects/mc_repositories/design/CH_포크_26.4/plan.md` S7 · 시험(Paper 26.4-58): 로드 · PDC · 길찾기 가중치(NMS 리플렉션) · 투사체 판정 · 회복 · 맞는 몸짓 · 충돌 윗면 · json-api 명령줄 rc 0
- ⓘ main(1.21.8)은 0.17.0 그대로 — 이 판은 `26.4` 가지에만 있다

## 0.17.0

- **추가** Simple Voice Chat 통화 그룹 함수 셋 (`VoiceBridge` 격리 · provided `de.maxhenkel.voicechat:voicechat-bukkit` 2.6.21 — 서버 플러그인 jar 를 로컬 설치 · 기존 함수 · 이벤트는 그대로)
  - `chf_voice_group(name, [options])` → string | null — 이름이 같은 그룹 id · 없으면 만든다 · 옵션 `type`(`open` 기본 · `normal` · `isolated`) · `persistent`(기본 true — 비어도 남는다) · `password` · 이미 있으면 그대로 쓰고 유형 · 유지 · 암호가 다르면 콘솔 경고 · SVC 가 없거나 음성 서버가 안 떴으면 null
  - `chf_voice_set_group(player, name | null)` → boolean — 그룹에 넣는다(암호 없이) · null 이면 뺀다 · 모드가 없는 사람(`isInstalled` false) · 없는 그룹 · SVC 없음이면 false
  - `chf_voice_group_of(player)` → string | null — 지금 그룹 이름
  - 서버 API 는 `VoicechatServerApiImpl.instance()`(리플렉션)로 부를 때마다 얻는다 — `BukkitVoicechatService.registerPlugin` 은 SVC 가 켜질 때 한 번만 `initialize` 를 돌려(PluginManager.init) 그 뒤에 뜨는 확장 · `/reloadaliases` 뒤에는 API 가 안 온다
  - `groupBuilder().build()` 는 바로 서버 그룹 목록에 넣는다 · `setGroup(null)` = 빼기(`leaveGroup`) · 이름은 SVC `GROUP_REGEX` 를 따라야 한다(어기면 null + 콘솔 경고)
  - 명령(`/voicechat join · leave · invite · test`)으로는 그룹을 만들 수 없고 남을 뺄 수 없어 API 로 했다(서버 jar 2.6.21 javap)
  - 왜: 하네스 `projects/mc_repositories/design/보이스챗_그룹_일괄/brief.md` — 🙋 «열림유형의 room이라는 통화 그룹 없다면 만들게 … 다시한번 누르면 본인 제외 모두 강퇴시키며 그룹은 유지되게»

## 0.16.0

- **추가** HarnessLink 다리 — 함수 셋 · 이벤트 하나 (`HarnessBridge` 격리 · provided `kr.asmbl:harnesslink` 0.1.0 · 기존 함수 · 이벤트는 그대로)
  - `hl_linked()` → boolean — HarnessLink 플러그인이 있고 브리지(127.0.0.1 HTTP)가 열려 있나
  - `hl_tape(kind, data)` → void — 서버 테이프에 `ch` 줄(`{kind, data}`)을 남긴다 · kind 는 글 · data 는 아무 CH 값(null · boolean · int · double · string · array 는 JSON 그대로 · 그 밖은 글로 · 바이트 배열처럼 글로도 못 펴는 값은 `<CByteArray>` 꼴 자리표 · 예외를 던지지 않는다)
  - `hl_reply(id, data)` → boolean — `hl_request` 에 답한다 · 그 요청이 아직 기다리는 중이었으면 true(시한 지남 · 이미 답함 · HarnessLink 없음이면 false) · 이벤트 처리기 밖(`set_timeout` 등)에서 나중에 불러도 된다
  - 이벤트 `hl_request` — 데이터 `id` · `kind` · `args`(연관 배열) · 프리필터 `kind`(string match) — HarnessLink 의 `HarnessRequestEvent`(하네스 RPC `ch.request`)를 받아 쏜다 · 아무도 `hl_reply` 하지 않으면 하네스 쪽이 시한 뒤 `no_reply`
  - **HarnessLink 는 개발 서버에만 있다** — 없으면 `hl_linked` · `hl_reply` 는 false · `hl_tape` 는 아무것도 안 하고 돌아온다(예외 없음 — 콘텐츠 스크립트가 촬영 서버에서도 그대로 돈다) · `hl_request` 는 안 난다
  - `hl_tape` 는 메모리에 넣고 바로 돌아온다 — 이쪽은 값을 JSON 글로 바꿔 넘기기만 하고, HarnessLink 가 링에 넣는다(파일은 그쪽 전용 스레드) · `store_value` · 파일 · 네트워크 없음 → 주기 · 이벤트 안에서 불러도 된다 · 어느 스레드에서든(`runAsync` null)
  - 값 변환은 `HlJson`(플러그인 타입 없음) — `FcBridge.toJson` 을 안 쓰는 까닭: 그쪽은 못 보내는 타입에 예외를 던지고(테이프는 무엇이든 받아야 한다) FiguraController 타입과 한 클래스라 그 플러그인이 없으면 로드를 장담할 수 없다 · JSON → CH 는 정수 int · 소수 double(FcBridge 와 같은 규칙)
  - 플러그인 사이는 JSON **글**로 주고받는다(`HarnessLinkApi.tape(kind, json)` · `reply(id, json)` — Bukkit `ServicesManager` 에서 부를 때마다 찾는다) · 등록은 `Extension.onStartup` 에서 HarnessLink 가 켜져 있을 때만(HarnessLink `plugin.yml` 이 `loadbefore: [CommandHelper]`)
  - 왜: 하네스 `projects/harness_renewal/design/클라_MCP_자가_체크/plan.md` D14 · ML9 — 🙋 «플러그인 쪽은 커헬까지도 연결»
  - 빌드 전제: `cd ../HarnessLink && .\mvnw.cmd install`(JDK 21) — FiguraController 와 같은 로컬 설치

## 0.15.1

- **고침** `chf_set_projectile_hitbox` — 빠른 투사체가 넓힌 상자를 건너뛰던 것
  - 0.15.0 은 넓힌 상자 둘레 8칸 안의 투사체만 찾았다 → 한 틱 이동이 «8칸 + 상자 두께» 보다 길면 상자 앞 8칸 안에 들르지 못하고 지나갈 수 있었다(그 틱엔 둘레 밖 · 다음 틱엔 이미 지나침) · 그때는 바닐라 판정(진짜 히트박스)만 남는다
  - 시뮬레이션(paper-api `BoundingBox` 그대로 · 문어 넓힌 상자 1.32 × 3.9 · 곧게 가로지름 · 위상 400가지): 9블록/틱까지 0 % · 10 → 4 % · 12 → 20 % · 16 → 40 % · 20 → 52 % · 50 → 81 % 놓침 · 활 · 쇠뇌(약 3블록/틱)는 영향 없음
  - 지금: 등록 몹이 있는 월드의 투사체 전부(`World#getEntitiesByClass(Projectile)` — 월드마다 틱에 한 번)를 넓힌 상자들과 맞댄다 → 빠르기와 상관없이 0 % · 비용은 월드 엔티티 한 번 훑기 + 투사체 수 × 등록 몹 수
  - 선분이 길어지면 상자 여럿을 지날 수 있어 **가까운 상자부터** 맞힌다 · 관통 화살(`getPierceLevel` > 0)만 다음 상자로 이어 가고 아니면 첫 상자에서 멈춘다(튕긴 화살이 뒤 몹을 맞지 않게) · 블록이 앞을 막으면 더 먼 상자도 건너뛴다
  - 왜: 🙋 «빠른 탄속의 투사체가 무시 될수 있다고 했던거 같거든? 한번 실제로 그런지 체크 해주고 … 고치는 작업도» (하네스 mc_repositories)

## 0.15.0

- **추가** `chf_set_projectile_hitbox(entity, widthScale, heightScale)` · `chf_set_projectile_hitbox(entity, null)` → void — 몹의 **투사체 판정만** 넓힌다(서버 히트박스 · 이동 충돌 · 길찾기는 그대로)
  - 넓힌 상자 = 히트박스 가운데를 두고 너비 × widthScale · 발밑부터 높이 × heightScale · 배율 1 ~ 16(1 · 1 이나 null 이면 풂)
  - 매 틱(스케줄러 — 틱 앞) 등록한 몹마다 넓힌 상자 둘레 8칸의 투사체를 찾아 «이번 틱 이동 선분»(위치 → 위치 + 속도)이 상자와 겹치고 그 앞에 블록이 없으면 Paper `Projectile#hitEntity(entity, 맞은 자리)` — 피해 · `ProjectileHitEvent` · 관통은 바닐라 처리
  - 쏜 몹 자신 · 관통 화살이 이미 맞은 몹은 `Projectile#canHitEntity` 로 거른다 · 땅에 박힌 화살 · 멈춘 투사체 건너뜀 · 투사체 종류는 가리지 않는다(낚시찌 포함)
  - 왜: 하네스 별의별난연구소_3화 문어 몬스터 — 모델이 드라운드 박스보다 커서 맞히기 어렵다 · 🙋 «단순히 서버측 히트박스를 단순히 키우는게 가능한가» → 조사(하네스 BM253): 바닐라 투사체 판정(`ProjectileUtil.getEntityHitResult`)은 대상 서버 히트박스만 보고, 서버 히트박스를 키우면 블록 충돌 · 길찾기 몸 크기도 커진다(너비 0.6 × 2 = 1.2 블록이면 1칸 길 · 문을 못 지남) · 상호작용 엔티티는 `canBeHitByProjectile` = false → 🙋 «투사체만 넓게»
  - 비용: 바닐라가 투사체마다 하는 선분 검사를 등록한 몹 수만큼 더 한다 · 등록이 없으면 작업이 멈춘다
  - 등록은 메모리에만(UUID) — 서버 재시작 · 확장 리로드 뒤 다시 건다 · 청크가 내려가도 등록은 두고 다시 로드되면 이어진다 · 죽으면 지운다
  - Bukkit 참조는 `ProjectileHitboxBridge`(무어노테이션)에만 · 종료 때 작업을 끈다

## 0.14.0

- **추가** `chf_set_pathfinding_malus(entity, pathType, malus)` → void — 몹 하나의 길찾기 가중치(바닐라 `Mob.setPathfindingMalus`) · `PathType` 이름 글자(대소문자 무시) · −1 = 못 지나감 · 0 = 보통 땅 · 클수록 피한다
  - 왜: 하네스 별의별난연구소_3화 문어 몬스터(드라운드)가 철조망(달콤한 열매 덤불)을 피해 돌아온다 — 🙋 «달콤한 열매를 피해서 돌아오는 루트파인딩 규칙을 1.21.8에서 바꿀수 있어?» (하네스 `design/문어_덤불_길찾기/brief.md`)
  - 실측(서버 jar javap · 하네스 BM247): `WalkNodeEvaluator.getPathTypeFromState` — 선인장 · 달콤한 열매 덤불 · 석재 절단기 → `DAMAGE_OTHER`(기본 −1) · 그 옆 칸 → `DANGER_OTHER`(기본 8) · Paper · Purpur API(`Pathfinder` · `Mob`)에는 가중치 함수가 없다
  - 리플렉션(`NmsPackets.handle` → `setPathfindingMalus(PathType, float)`) · `PathType` 클래스와 메서드는 처음 부를 때 찾아 둔다(json-api 안전 — 핵심 제약 1)
  - ⚠ 값은 몹마다이고 **저장되지 않는다** — 청크 다시 로드 · 서버 재시작 뒤 다시 건다(엔티티 NBT 에 없음)
  - 몹이 아니면 BadEntityException · 모르는 이름이면 FormatException

## 0.13.0

- **추가** 이벤트 `chf_block_destroy`(block · blockdata · newdata · location · world · drops) — Paper `BlockDestroyEvent` 래핑 · **취소 가능** · 프리필터 block(macro) · world(string match)
  - 언제: 서버가 `Level.destroyBlock` 으로 블록을 부수려 할 때 — 받침을 잃은 식물(덤불 · 꽃) · 압력판이 블록 갱신으로 떨어질 때 · 피스톤 · `/setblock … destroy`
  - 플레이어가 부수는 것은 안 온다(`block_break` 몫) · 캔슬하면 블록이 그대로 남고 소리 · 입자 · 드롭이 없다
  - 왜: 하네스 별의별난연구소_3화 철조망(달콤한 열매 덤불 age 2 · 3 · 중형 무게 압력판)을 돌 · 공중 위에 둬도 이웃 갱신으로 안 떨어지게 (🙋 «chfeatures에 블럭 업데이트 이벤트를 추가해야 할거야» · 하네스 `design/철조망` D14 · D20)
  - 설계 결정: `BlockPhysicsEvent` 를 쓰지 않는다 — 리스너가 하나라도 있으면 Paper 가 서버 전체의 모든 블록 변경마다 이벤트 객체를 만든다(`MinecraftServer` 틱마다 `hasPhysicsEvent` 를 리스너 수로 다시 셈) · `BlockDestroyEvent` 는 블록이 실제로 부서질 때만 불린다
  - 덤불 생존 검사(`VegetationBlock.updateShape`)가 공기를 돌려주면 `Block.updateOrDestroy` → `destroyBlock` 으로 이어진다는 것은 바닐라 본문 추정 — 인게임 확인 대기(하네스 T1)
  - 위치는 `MCLocation` 으로 넘겨 @api 쪽은 Bukkit 참조 0(핵심 제약 1)

## 0.12.0

- **추가** `chf_collision_top(world, x1, y1, z1, x2, y2, z2)` → double 또는 null — 상자(축 정렬)와 겹치는 블록 **충돌 모양** 중 가장 높은 윗면 y · 안 겹치면 null
  - 블록마다 Bukkit `Block.getCollisionShape().getBoundingBoxes()` 를 블록 자리로 옮겨 `BoundingBox.overlaps` 로 본다 — 반 블록 · 계단 · 문 · 열린 다락문 · 울타리 · 카펫이 실제 모양 그대로(닿기만 한 면은 겹침이 아니다)
  - 왜: 코어 `get_block_info(loc, 'solid')` 는 `Material.isSolid` 라 반 블록 · 문 · 다락문까지 꽉 찬 칸으로 본다 — 하네스 본격플러팅강좌 지시봉 판넬 옮기기에서 «조작이 너무 불편» (🙋 FL101)
  - 윗면 y 를 돌려주는 까닭: «겹치나» 와 «어디까지 올려 세우나(반 블록 위 0.5)» 를 한 번에 — 스크립트가 블록마다 묻지 않는다(틱마다 수십 번 → 몇 번)
  - 안 읽힌 청크는 읽지 않고 막힌 것으로 본다(상자 꼭대기를 돌려준다) · 상자는 4096 블록까지(넘으면 RangeException)
  - Bukkit 타입은 exec 안에서만(json-api 안전 — 핵심 제약 1)

## 0.11.1

- **고침** `chf_show_dialog` 가 버튼을 만들다 `IllegalArgumentException: Additions must be a compound tag` 로 죽던 것 — Paper 는 사용자 지정 클릭 payload 로 **compound 태그만** 받는다(`CustomClickActionImpl.<init>` · 서버 실측 2026-10-29).
  payload 를 글자 태그 `"<seq>:<번호>"` 에서 `{c:"<seq>:<번호>"}` 로 바꾸고, 받을 때는 SNBT 글에서 `숫자:숫자` 를 정규식으로 뽑는다 · 0.11.0 은 다이얼로그가 한 번도 안 열렸다

## 0.11.0

- **추가** 바닐라 다이얼로그(1.21.6+) 함수 셋 · 이벤트 하나 — Paper 다이얼로그 API(`@ApiStatus.Experimental`)는 `DialogBridge` 에만(격리) ·
  CH 배열 → 순수 값 `DialogSpec` 은 `DialogFunctions`(@api · Bukkit 타입은 exec 안에서만) · 이벤트 값 `DialogClick`(Bukkit 참조 0)
  - `chf_show_dialog(player, dialog)` — `dialog` = `{id(필수), type(multi · notice · confirm), title, body(줄 배열),
    inputs([{key, label, label_visible, initial, max_length(기본 32), width}] — 글 입력만), buttons([{id(필수), label, tooltip, width}]),
    columns(기본 2), exit({id(기본 exit), label(기본 «닫기»), width}), escape(기본 true), after(close · none · wait)}` · 열린 창은 바뀐다
  - `chf_close_dialog(player)` · `chf_get_dialog(player)` → `{id, state(open · waiting)}` 또는 null
  - 이벤트 `chf_dialog_click` — player · uuid · dialog · button · exit · current · inputs(키 → 글) · 프리필터 player(string) · dialog · button(macro)
  - 왜: Figura 에는 글 입력 칸이 없다 — 하네스 본격플러팅강좌 «가상 인물 설정»(`design/가상인물_설정/plan.md` D1)
  - ★ **ESC 로 닫아도 서버가 안다** — 1.21.8 클라 `DialogScreen.onClose` → `dialog.onCancel()`(= 나가기 버튼 동작) → 사용자 지정 클릭이면
    `sendCustomAction`(javap 실측). 그래서 나가기 버튼도 사용자 지정 클릭으로 만들고, ESC 는 `exit: true` 로 온다
  - ★ **동작 없는 버튼은 만들지 않는다** — 바닐라 `ActionButton` 의 동작은 선택이고, 없으면 누르는 순간 **패킷 없이** 닫힌다. 그래서 버튼마다 id 필수(없으면 FormatException)
  - 클릭 payload 는 `"<seq>:<번호>"`(번호 -1 = 나가기) · 플레이어마다 최근 8장을 기억해 늦은 클릭도 풀어 준다(`current: false`)
  - `PlayerCustomClickEvent` 는 채팅 글의 사용자 지정 클릭에도 온다 — 키 `chf:dialog` 만 넘긴다 · 메인 스레드가 아니면 스케줄러로 옮겨 부른다
  - 새 다이얼로그는 옛 다이얼로그를 건너뛴 «이전 화면» 을 물려받는다(클라 `ClientCommonPacketListenerImpl.showDialog`) — 입력 창에서 ESC 면 게임으로 돌아간다
  - 빌드 ⚠ `mvnw` 는 JDK 가 필요하다 — `JAVA_HOME` 이 JRE 면 «No compiler is provided» (이 PC: `C:\Program Files\Java\jdk-21`)

## 0.10.0

- **추가** 이벤트 `player_stop_spectating`(player · target · target_type · target_name) — Paper `PlayerStopSpectatingEntityEvent` 래핑 · **취소 가능**
  (`cancel()` 이면 관전 대상에 그대로 붙어 있다 — 시프트로 빠져나오기 막기). 프리필터 `player`(string match) · `target_type`(macro)
  - 왜: 코어 `player_teleport` 로는 안 잡힌다 — 바닐라는 관전 해제를 `setCamera(self)` 로 하고 텔포를 하지 않는다(하네스 베리티_술래잡기 VR130 · 엔딩 관전 고정)
  - 취소는 따로 구현하지 않았다 — 래퍼의 `_GetObject()` 가 Bukkit `Cancellable` 이면 CH `BukkitAbstractEventMixin.cancel` 이 `setCancelled` 를 부른다(javap 실측)
  - ⚠ 대상이 사라지거나(나감 · 죽음) 게임 모드가 바뀔 때도 발동한다 — 스크립트가 제 손으로 풀 때(`/execute as <p> run spectate` · `set_pmode`)는 바인드 쪽에서 상태로 가린다
  - Bukkit 리스너는 `ChfListener.onStopSpectating`(LOWEST) · 래퍼 `ChfListener.StopSpectatingEvent` — @api 클래스는 Bukkit 참조 0(json-api 안전)

## 0.9.1

- **제거** 대상 `'~global'` — 옛 CH 컨트롤러 문법의 흔적. 전역은 `'global'` 하나다(FiguraController 0.2.0 과 함께 — 하네스 `projects/figura_controller` T11 레거시 정리)
  ⚠ `'~global'` 을 넘기면 이제 플레이어 이름으로 읽혀 `PlayerOfflineException` — 라이브 CH 는 2026-10-10 실측 0곳(아카이브 `x_save_contents/` 만)
- **문서** `fc_state_changed` 의 `cause` 에서 `IMPORT` 를 뺐다(플러그인 0.2.0 이 옛 CH 저장 가져오기 `import-legacy` 를 지웠다) · `fc_state_unset` 설명의 «옛 `~none`» 을 뺐다
- 빌드 의존 `kr.asmbl:figuracontroller` 0.1.0 → **0.2.0**(provided — 플러그인 저장소에서 `mvnw install`)

## 0.9.0

- **추가** FiguraController(서버가 주인인 Figura 상태 · 신호 플러그인 — 옛 CH 「플레이어 피구라 컨트롤러」를 갈음) 연동 9함수 · 이벤트 2
  (FcBridge 격리 · `kr.asmbl:figuracontroller:0.1.0` provided — 플러그인 저장소에서 `mvnw install`):
  - `fc_state_get(subject, name)` — 없으면 null · **자기 값만**(전역 대체는 클라 아바타 쪽)
  - `fc_state_get_all(subject)` — 연관 배열(사본)
  - `fc_state_set(subject, name, value, [options])` → 바뀌었나 · 옵션 `persist`(기본 true) · `private`(false) · `expire`(틱, 0)
  - `fc_states_set(subject, array, [options])` → 바뀐 수
  - `fc_state_unset(subject, name)` → 있었나 (옛 `~none`) · `fc_state_clear(subject)` → 지운 수
  - `fc_signal_send(subject, name, [data], [audience])` — `'trackers'`(기본) · `'self'` · `'all'` · 또는 플레이어 배열 · 전역은 늘 전원(배열이면 그들만)
  - `fc_preset_load(preset, subject | array)` → 바뀐 수 (전역은 `/fc preset load <이름> global`)
  - `fc_is_ready(player)` — 그 클라가 HELLO 를 보냈나(새 코어)
  - 대상 = 플레이어 이름(접속 · 캐시된 오프라인) · UUID(플레이어 · 몹 · 32자도) · `'global'`/`'~global'`
  - 이벤트 `fc_state_changed`(name · subject · player · old · new · existed · exists · cause) — ★ **name 프리필터 필수**: 없으면 bind 가
    `BindException`. CH 는 등록(add) 뒤 `bind()` 를 부르므로 **던지기 전에 그 묶음을 푼다**(안 풀면 오류인데도 돈다 — `EventUtils.RegisterEvent` 바이트코드 실측)
  - 이벤트 `fc_signal`(name · player · uuid · data) — 아바타(호스트) → 서버 `server_data.send`
  - **값 변환을 직접 한다** — CH `json_decode` 는 `1.0` 을 정수 1 로 바꿔(실측) 서버가 준 실수를 CH 가 다시 쓰면 «바뀜» 이 헛나온다.
    CInt ↔ 정수 · CDouble ↔ 실수 · 연관 배열 ↔ 객체 · 빈 배열/연관 배열 구분 유지 · 클로저 등은 CastException · 깊이 32
  - 플러그인 예외 → CRE: 메인 스레드 아님 → PluginInternalException · 너무 큼 → LengthException · 그 밖 → FormatException
- 검증: json-api rc 0 · 새 함수 9 실림(확장 이벤트는 원래 json-api 에 없다 — SEVERE 4줄은 옛 이벤트와 같음) ·
  하네스 `projects/figura_controller/tools/smoke_server.py` 격리 서버(Purpur + FSB + FiguraController + CommandHelper + 이 jar)에서
  `tools/smoke_ch.ms` **23/23**(정수/실수 · 묶음 · 옵션 · 이벤트 · 이름 없는 bind 오류 · 몹 · 프리셋 · 거절) · ⚠ `fc_signal` 은 클라가 있어야(인게임)

## 0.8.0

- **추가** `chf_get_item_despawn_ticks(entityUUID)` / `chf_set_item_despawn_ticks(entityUUID, ticks)` —
  떨어진 아이템이 사라지기까지 남은 틱 조회·설정 (ItemDespawnBridge).
  `ticks` 에 null 을 주면 영원히 사라지지 않는다. 설정 함수는 **실제로 적용된 남은 틱**을 돌려준다.
  - **배경**: 바닐라는 `ItemEntity.age` 를 매 틱 올리다가 디스폰 시간에 닿으면 지운다.
    즉 남은 시간 = `디스폰시간 - age` 인데, Bukkit/Paper API 로는 둘 다 다룰 수 없다 —
    `Item#setTicksLived()` 는 CraftItem 이 age 도 같이 세팅해 주긴 하지만 **값이 1 이상이어야** 하고
    (`CraftEntity` 의 Preconditions), 무엇보다 **적용 중인 디스폰 시간을 알 방법이 없다.**
  - 그래서 NMS 리플렉션으로 `ItemEntity.age`(public int)와 `ItemEntity.despawnRate`(Paper 추가 private int)를
    직접 읽고 쓴다. despawnRate 는 Paper 가 **월드 설정(item-despawn-rate)과 아이템별 예외 설정
    (alt-item-despawn-rate)을 엔티티 생성 시점에 캐시해 둔 값**이라, 이것만 읽으면 두 설정이 모두 반영된다.
    못 읽으면 바닐라 기본값 6000 으로 폴백한다 (기능이 죽는 것보다는 낫다).
  - **short 클램프**: age 는 청크 저장 시 NBT `Age` 에 short 로 기록된다. 범위를 넘겨두면 다음 로드에서
    값이 잘려 엉뚱한 시간에 사라지므로 age 를 `[-32767, 32767]` 로 자른다 →
    기본 디스폰 6000틱 기준 최대 약 38700틱까지만 설정 가능. 더 오래 두려면 null(무한)을 쓸 것.
    하한을 -32768 이 아니라 -32767 로 잡은 이유는 -32768(`Short.MIN_VALUE`)이 vanilla·Paper 양쪽에서
    **"영원히 안 사라짐" 센티넬**이기 때문이다 (`Item#willAge()` 도 이 값과 비교한다).
    그대로 두면 "아주 오래 유지" 를 요청했는데 조용히 무한이 되어버린다.
  - 검증: Purpur 1.21.8 서버 jar 를 javap 으로 확인 — `ItemEntity.age`(public int),
    `ItemEntity.despawnRate`(private int), `CraftItem.setTicksLived` 오버라이드 존재.
    서버 메이저 업데이트 시 재검증 필요

## 0.7.0

- **추가** `chf_play_hurt_animation(entityUUID, [yaw])` — 데미지 없이 바닐라 피격 연출(빨간 깜빡임)만 재생.
  `yaw` 는 피해가 날아온 방향(도, 엔티티 정면 기준 0). 기본 0.
  - **배경**: 코어의 `play_entity_effect(uuid, 'HURT')` 가 **1.19.4 이후 아무 동작도 하지 않는다.**
    피격 연출이 엔티티 상태(EntityEffect, status 2)에서 전용 패킷(hurt animation)으로 옮겨졌기 때문.
    실측(`/chdebug eval play_entity_effect(puuid(), 'HURT')`)에서도 반응 없음 확인.
  - 구현은 Paper API `LivingEntity#playHurtAnimation(float)` 한 줄. 본인 화면과 관전자 화면 모두 반영.
  - 데미지가 아니므로 **EntityDamageEvent·넉백·무적시간(noDamageTicks)이 전부 발생하지 않는다.**
    `damage_entity(uuid, 0.0001)` 로 연출을 흉내내면 이 부작용들이 따라오므로 그 대안으로 쓴다.
  - 용도 예: 체력 공유 시스템에서 실제로 맞지 않은 파트너에게 피격 연출만 전달

## 0.6.0

- **추가** `chf_send_fake_glowing(entityUUID, glowing, [targets])` /
  `chf_clear_fake_glowing(entityUUID, [targets])` — 보는 사람별 시각 전용 발광 (GlowBridge).
  코어 `set_entity_glowing()`은 전역이지만 이건 대상 플레이어에게만 적용되고 서버 상태는 그대로.
  `glowing`에 null → 해당 대상만 서버 실제 상태로 초기화. clear는 전원(기본) 초기화용.
  - 구현: 엔티티 메타데이터 공유 플래그 바이트(0x40=발광)를 **서버 현재값에서 읽어 해당 비트만 변경**해
    `ClientboundSetEntityDataPacket` 전송 → 불붙음·웅크림·스프린트·수영·투명·엘리트라 플래그 보존.
    accessor는 `Entity.DATA_SHARED_FLAGS_ID` 리플렉션, 실패 시 인덱스 0 + BYTE 직렬화기로 폴백
  - 발광 테두리 색은 각 수신자가 보는 그 엔티티의 스코어보드 팀 색을 따름
  - 클라 상태 전용: 서버가 해당 엔티티 메타데이터를 갱신하면(웅크림·화염 등) 덮어써짐, 트래킹
    재진입 시에도 소실 → 필요 시 재전송
- **정리** 패킷 송신 리플렉션을 `NmsPackets`(handle/send)로 공용화, LeashBridge가 이를 사용
  (RecipeBookBridge는 기존 동작 유지 위해 미변경)

## 0.5.0

- **추가** `chf_send_fake_leash(entityUUID, holderUUID, [receivers])` /
  `chf_clear_fake_leash(entityUUID, [receivers])` — 시각 전용 가짜 끈 (LeashBridge).
  `ClientboundSetEntityLinkPacket`을 NMS 리플렉션으로 직접 전송(ProtocolLib 불필요 — 송신만 하면 되므로).
  서버 리시 상태를 만들지 않으므로 **물리·거리 끊김·리드 드랍 없음**
  (vanilla `Leashable.tickLeash(ServerLevel, Entity)`가 서버 전용이라 구조적으로 보장).
  홀더는 **임의 엔티티 가능**(플레이어·아머스탠드·디스플레이 등) — Bukkit setLeashHolder 제약 우회.
  - ⚠️ **불가피한 제약**: 끈이 그려지는 대상(leashed)은 클라 하드코딩상 Mob 또는 Boat만 가능.
    `ClientPacketListener.handleEntityLinkPacket`이 `instanceof Leashable`을 검사하며,
    1.21.8에서 Leashable 구현체는 Mob·AbstractBoat뿐(Player/ArmorStand/Display/ItemFrame 불가 — 바이트코드로 확인).
    → 다른 타입에는 IllegalArgumentException + 안내(투명 몹을 끈 끝으로 쓰는 우회법)
  - receivers: 플레이어/배열/생략(=엔티티를 추적 중인 전원, getTrackedBy). 양쪽 엔티티가 수신자의
    트래킹 범위 안에 있어야 보임
  - 클라 상태 전용이라 트래킹 재진입·리스폰·차원 이동 시 소실 → 필요 시 재전송 (chf_get_tracked_by 활용)

## 0.4.2

- **추가** `chf_pcooldown([player], key)` / `chf_set_pcooldown([player], key, ticks)` —
  코어 pcooldown/set_pcooldown 확장판. key가 아이템 메테리얼과 일치하면 메테리얼 기준,
  아니면 커스텀 쿨다운 그룹 키(`namespace:key`, 네임스페이스 생략 시 `minecraft:`)로 처리.
  커스텀 그룹은 아이템의 `minecraft:use_cooldown` 컴포넌트 `cooldown_group`과 매칭되어
  HUD 오버레이 포함 적용. Paper `get/setCooldown(Key, int)` 사용.
  - ⚠️ 지뢰 발견: `setCooldown(NamespacedKey,..)`는 javac가 Adventure `Key` 오버로드로 컴파일
    → CH full jar에 Adventure 미번들이라 @api 클래스에 두면 json-api 로드 실패
    → `CooldownBridge`로 격리 (CLAUDE.md 핵심 제약 2·3 참고)
- **추가** `chf_get_tracked_by(entityUUID)` — 해당 엔티티를 클라이언트에서 추적(트래킹) 중인
  플레이어 이름 배열. Paper `Entity#getTrackedBy()` 래핑, 플레이어 본인은 수동 보장 포함.
  FSB 상태 전송 receivers 최적화용. (타 세션에서 추가)

## 0.4.0

- **추가** FiguraFSB 연동 (FsbBridge/FsbFunctions, jar는 install-file로 로컬 설치):
  - `fsb_send_packet(receiver, packetName, data)` — 수신자 호스트 아바타로 서버 패킷 전송
  - `fsb_send_packet(receiver, avatarOwnerUUID, packetName, data)` — 비호스트 아바타 지정
    (응답까지 받으려면 FSB config `allowNonHostPackets`)
  - data는 byte_array 또는 문자열(UTF-8), 최대 32,746바이트. FSB 미접속자는 조용히 무시
  - `fsb_register_packet(packetName)` — 수신 등록. FSB는 이름당 리스너 1개(전 플러그인 공용,
    재등록 덮어씀) → `chf:` 등 접두어 필수
  - `fsb_is_connected(player)` — FSB 핸드셰이크 완료 여부
  - 이벤트 `fsb_server_packet` — 프리필터 packet_name(macro)/player.
    데이터: packet_name, player(오프라인 시 null), sender_uuid, avatar_owner, is_host, data(byte_array)
- 사용 팁: 아바타의 `writeByteArray`는 날것 바이트 → CH에서 `string_from_bytes()`로 읽기.
  `ba_get_string()`은 CH 전용 길이-프리픽스 포맷이라 호환 안 됨 (RangeException)

## 0.3.3

- **추가** `set_trading_inventory([player], array)` — 거래 GUI 재료 슬롯 설정.
  키 input1/input2만 허용(값은 아이템 배열 또는 null=비우기), result는 서버가 재계산하므로 설정 불가.
  거래 중이 아니면 NotFoundException

## 0.3.2

- **추가** `get_trading_inventory([player])` — 보고 있는 주민/떠돌이상인 거래 GUI 조회.
  반환: input1/input2/result(거래 성립 시 미리 채워진 결과 포함, 빈 슬롯 null)/recipe_index.
  거래 중 아니면 null. 아이템은 CH 표준 아이템 배열(ObjectGenerator.item)
- ⚠️ 지뢰 발견: @api 클래스 메서드 시그니처(private 포함)의 타입은 CacheAnnotations 리플렉션 시
  해석 필요 → paper-api를 provided에서 **compile 스코프로 전환** (CHPaper와 동일)

## 0.3.1

- **추가** `chf_set_recipe_book_open(player, type, is_open)` / `chf_get_recipe_book_open(player, type)` —
  레시피북 열림 상태 강제 설정/조회. type: CRAFTING/FURNACE/BLAST_FURNACE/SMOKER.
  Bukkit API에 없어 NMS 리플렉션(RecipeBookBridge, Mojang 매핑 런타임 이름, 1.21.8 server.txt로 검증).
  설정 후 `ClientboundRecipeBookSettingsPacket`으로 즉시 클라 동기화 (GUI가 열려 있는 중엔 다음 열 때 반영).
  toggle 이벤트 캐시도 동기화, 이벤트는 발동 안 함. 서버 메이저 업데이트 시 매핑 재검증 필요

## 0.3.0

- **추가** 이벤트 `player_recipe_book_toggle` — 레시피북 열림/닫힘 감지 (첫 CH 이벤트).
  데이터: player, type, is_open. type은 CRAFTING북 공유 문제를 열려 있는 GUI로 구분:
  INVENTORY(2x2)/WORKBENCH(3x3)/FURNACE/BLAST_FURNACE/SMOKER.
  필터(제작가능만 보기) 토글은 플레이어별 열림 상태 캐시(EnumSet)로 걸러 미발동.
  구조: ChfListener(Bukkit 리스너 격리) + ChfEvents(@api AbstractEvent) + onStartup try/catch 등록.
  json-api에 확장 이벤트는 원래 미포함(CHPaper도 동일) — VSC 자동완성에만 안 뜨는 것

## 0.2.4

- **복구/수정** `chf_heal` — HUD 하트 하이라이트 미동작의 근본 원인 규명 후 재추가:
  클라 하이라이트는 SetHealth 패킷이 "클라이언트가 아는 체력보다 높은 값"으로 도착할 때만 발동하는데,
  CraftBukkit이 플레이어 체력을 메타데이터(DATA_HEALTH)로도 보내며 명령/스케줄러 타이밍에서는
  메타데이터가 먼저 도착해 하이라이트가 안 뜸 (바닐라 리젠·포션은 doTick 내부라 SetHealth가 먼저).
  → 회복 반영 시 `Player#sendHealthUpdate()`로 SetHealth 패킷을 즉시 전송해 해결.
  1.21.8 클라 바이트코드(hurtTo/Gui.renderPlayerHealth) + Paper 소스로 검증

## 0.2.3

- **제거** `chf_heal` (HUD 미동작으로 판단 — 0.2.4에서 원인 규명 후 복구됨)

## 0.2.2

- **추가** `chf_heal(entityUUID, amount, [reason])` — EntityRegainHealthEvent를 태우는 회복.
  reason: REGEN/SATIATED/EATING/ENDER_CRYSTAL/MAGIC/MAGIC_REGEN/WITHER_SPAWN/WITHER/CUSTOM(기본).
  Paper `Damageable#heal(double, RegainReason)` 사용

## 0.2.1

- **변경** `meg_add_model` — 모델 적용 시 베이스 엔티티 기본 숨김(setBaseEntityVisible(false)).
  재표시는 `meg_modify_model(..., array(base_visible: true))`

## 0.2.0

- **추가** ModelEngine R4.1.0 연동 9종 (MegBridge 격리, mvn.lumine.io provided 의존):
  - `meg_add_model(uuid, modelId, [overrideHitbox])` / `meg_remove_model` / `meg_get_models`
  - `meg_modify_model(uuid, modelId, options)` — scale/hitbox_scale/tint/damage_tint/glow/glow_color/
    hitbox_visible/shadow_visible/can_hurt/main_hitbox/base_visible
  - `meg_play_animation(uuid, modelId, anim, [options])` — lerpin/lerpout/lerpin_time/lerpout_time/
    speed/force/loop_mode(ONCE·HOLD·LOOP)/override(NONE·OVERRIDE)/empty_zero/skip_last_frame/
    merge_lerp/ignore_death (R4.1.0 IAnimationProperty 전수 반영)
  - `meg_modify_animation(uuid, modelId, anim, options)` — 재생 중 속성 변경 (force 제외 동일 옵션)
  - `meg_stop_animation(uuid, modelId, anim, [force])` — anim null이면 전체 강제 정지
  - `meg_get_animations(uuid, modelId)` / `meg_list_blueprints()`
  - ⚠️ 서버 MEG 버전과 pom 버전 일치 필수 (마이너 간 시그니처 변경 잦음)

## 0.1.2

- **수정** json-api(MethodScriptVSC) 크래시 — `get_heightmap_highest_block_at.docs()`의
  `HeightMap.values()` 참조가 Bukkit 없는 cmdline에서 NoClassDefFoundError로 전체를 죽임.
  docs() 하드코딩 + NamespacedKey static 필드 지연 생성으로 수정.
  **규칙 확립: docs()/getName()/static에서 Bukkit 참조 금지** (CLAUDE.md 핵심 제약 1)

## 0.1.1

- **추가** `chf_get_entity_data(uuid, [key])` / `chf_set_entity_data(uuid, array | uuid, key, value)` —
  엔티티 커스텀 데이터 영구 저장. 바닐라 `{data:{}}`는 marker 전용이라 PersistentDataContainer 사용,
  `BukkitValues."chfeatures:data"`에 CArray를 JSON 문자열로 저장 (재시작·청크 언로드 유지, 플레이어 포함).
  바닐라에서 값 전체를 문자열로 읽기/수정은 가능하나 내부 구조 접근은 불가

## 0.1.0

- 개발 환경 구성: Maven Wrapper 내장, CH full jar 로컬 설치(letsbuild Jenkins),
  ExtensionAnnotationProcessor + CacheAnnotations 빌드 파이프라인 (CHPaper/CHNaughty pom 참고)
- **추가** `chf_version()` — 로드 확인용
- **추가** `get_heightmap_highest_block_at(x, z, heightmap, [world] | locArray, heightmap, [world])` —
  코어 get_highest_block_at의 HeightMap 지정판. MOTION_BLOCKING/MOTION_BLOCKING_NO_LEAVES/
  OCEAN_FLOOR/OCEAN_FLOOR_WG/WORLD_SURFACE/WORLD_SURFACE_WG

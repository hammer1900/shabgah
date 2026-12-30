# Shabgah — agent instructions

Cross-app rules (push consent, secrets, public-repo privacy, store process) are
in `../AGENTS.md`. They are not repeated here.

Test phone access — the phone is on Wi-Fi (not USB), `adb devices` starts
empty, and the SDK adb must be pinned — read [`../phone-access.md`](../phone-access.md)
before saying there is no device.

## Identity

- An offline Android Quran reader for one moment: reciting during Tahajjud in
  a dark room, then reading the Witr dua. One dominant Continue action,
  continuous vertical reading with one saved position, Arabic only, quiet
  progress, Al-Kahf on Fridays.
- Display name, launcher label and wordmark: **Shabgah** (Urdu/Persian: place
  of the night; Urdu شب گاہ). Working title Night Quran is retired. Open item 1
  in `docs/state.md` records the lock.
- Package id / namespace: `io.github.hammer1900.shabgah` (slug `shabgah`).
- Repo: local folder `~/apps/shabgah` (renamed from `night-quran`), GitHub
  `hammer1900/shabgah` (public, pushed 2026-12-16) · Licence: GPL-3.0-or-later · minSdk 26,
  compile/target SDK 36.
- Current version: 0.2.0 / versionCode 2 (released on GitHub 2026-12-22 as `v0.2.0`; previous published release `v0.1.0`).

## Status

- Kotlin/Compose build is green and rebuilt to **ADR 0006 + ADR 0007 +
  ADR 0008 + ADR 0009 + ADR 0010 + ADR 0011**: continuous vertical-scroll reader with
  natural text reflow, one saved position per active script plus a persistent
  resume mark (marker highlight visible both modes, no status line; Continue
  prefers it over casual scrolling and never consumes it), Direct Choose-Juz-to-reader,
  Display bottom sheet (overlay Dimmer, text size, Script selector Indo-Pak
  default / Uthmani with script-filtered fonts), persisted **Reading mode**
  toggle in the reader top bar (`Home` | `Reading mode On/Off` | `Display`,
  quiet On indicator with dot, no filled block), 45%-viewport distance-only
  swipe guard, 200ms calm destination crossfade (instant when animator scale
  0), Al-Kahf track opening at basmalah + 18:1, Home `Witr` row opening
  `Witr Qunoot` (user-supplied verified Arabic, `WitrText.QUNOOT`), fifth
  Home `About` row (info outline) opening `About Shabgah` (runtime
  `versionName` meta, one static prayer ask `Please remember us in your
  prayers, especially at Tahajjud.`, and five 64dp-min rows: `How to use`,
  `Star on GitHub` external via `SupportLinks`, `Send feedback` mailto row
  with address only in `FeedbackMail.kt`, `Join Discord` external via
  `SupportLinks`, minimal `Licences` screen replacing rich credits), Progress
  Quiet Ledger report with no utility footer, and a
  one-time practice-only contextual hands-on tour on first Continue from Home
  on a fresh install (8 cards: practice Reading mode On/default Continue,
  resume mark, edge rail, surah picker, Display options, hidden bars;
  Skip/Next, About `How to use` replay; later Reading mode On does not
  trigger), with the
  graphite/ivory/celadon palette. **2026-12-19 basmalah opener + ayah spacing:**
  every surah opening (2–114 except 9) in both scripts shows a separate
  centered unnumbered opener rendered from the verified source prefix
  (`PagePresentation.kt`; page-top 0, mid-page 8dp above, 4dp below, divider
  then opener then body; Al-Fatiha 1:1 numbered, surah 9 none, 27:30
  untouched); display spacing
  around ayah markers is tightened (no space before, one stored space after
  kept as a line-break opportunity) while frozen logical text/offsets stay
  frozen (state schema v5 after the 2026-12-25 QPC Hafs Uthmani migration);
  Al-Kahf p293 uses the same generic pipeline/clip and main p293 shows
  Al-Isra tail → opener → 18:1. **Indo-Pak is the fresh default:** pinned
  Quranpedia Hafs Nastaliq dump (version 2026-12-16) + unmodified KFGQPC
  Nastaleeq font; Uthmani uses pinned QUL QPC Hafs text + KFGQPC Hafs
  (default) / Scheherazade New, with bare Arabic-Indic digit
  markers (KFGQPC Hafs medallions). Both scripts share the 604-page Madani
  mapping; page JSON schema 2 under `assets/quran/{uthmani,indopak}/pages`,
  manifest schema 2, state schema **v5** (v1–v4 migrate; v3/v4 Uthmani
  offsets reset to saved page top for the QPC text switch; Indo-Pak offsets
  and EndMark survive; legacy Amiri Quran / Noto Naskh preferences fall back
  to KFGQPC Hafs).
  Offline pipeline validated; **79 JVM tests pass**; APK has no INTERNET and
  bundled KFGQPC font entry hashes equal pinned sources (unmodified EULA
  compliance). Emulator API 30/35 smoke tests done; TECNO
  on-device pass checked migration/script switch/scrolling/Al-Kahf 30sp &
  44sp/landscape sheet (pinned header fix). Remaining manual/TECNO dark-room
  checks: new top-bar toggle, overlay Dimmer extremes (content dims, LCD
  backlight floor), transitions/reduced motion/predictive back,
  Al-Kahf opener both scripts, Witr glyph coverage (comma/period) and Friday +
  five-row Home, 20sp, persistent mark both modes/Continue after casual scroll,
  quiet On indicator, Licences screen (back About Shabgah), five-row Home /
  Quiet Ledger / About Shabgah (pressed states, large font, process-death
  restore), Send feedback with/without mail app (address absent from UI),
  About Shabgah static prayer ask wrapping + five rows at 320dp/200% font,
  Star on GitHub / Join Discord external handler and `No browser found`
  fallback,
  **basmalah opener/spacing on all Arabic faces at 20/30/44sp/narrow width,
  p293 both tracks, p502/p582/p601–604 ordering, old-state restore/marks**,
  long-session/process-death, and
  default lock. Marker-spacing fallback applied 2026-12-19: no space before
  marker, one stored space after kept for natural wrapping; persistent
  `Starts here` line removed; fresh-install tour triggered by Continue; release
  manifest `allowBackup=false`.
  **2026-12-16 Impeccable UI/UX pass:** Home redesigned as a quiet title page
  (Concept 3 brand mark + Literata wordmark + verified basmalah from the active
  script's page-1 asset in the active mushaf font; hero Continue card with
  surah name(s), Arabic surah title on single-surah pages and a Juz progress
  line — no repeated page counts; outline-icon rows; Friday Arabic title).
  Reader chrome fixed: top bar lowered below the cutout + 14dp; `Al-Kahf`
  moved from the top bar to the footer center between `Page X of 12` and
  `N pages left`; main footer names current surah(s) above Juz/Page/pages
  left; shared `Pressable` states and 400/600 weights across screens.
  `PRODUCT.md` added; `SurahPages.kt` + `PageAsset.basmalah()` with new tests.
  **2026-12-22 open item 16 implemented after Qwen + DeepSeek grills:** page
  seam padding removed for seamless flow (fixed 12dp non-scrolling top inset;
  zero item top padding; unified opener spacing 8dp above / 4dp below, 0 above
  after a Juz divider); footer surah name follows the single top-reading-line
  anchor via pure `PagePresentation.surahNumberAtOffset` (p106 single An-Nisa
  until Al-Ma'idah opener lead-in reaches top, then single Al-Ma'idah; p127/128
  clean swap; JuzHeader resolves to following content; frozen during
  Reading-mode rejected drag); Home Continue card uses the same anchor (single
  surah + Arabic title); Juz/Page counters stay page-based; schema v4/logical
  text/assets/counts unchanged; 67 JVM tests.
- Docs are current: ADR 0006 (+ 2026-12-16 UI/Home 01, 2026-12-17, 2026-12-19
  and 2026-12-22 amendments), ADR 0007 (+ supersede notes on ADR 0002/0003/0005 +
  2026-12-17 Al-Kahf and 2026-12-19 basmalah-opener amendments), **ADR 0008**
  (reading mode, end mark, Juz cue; amended 2026-12-17), **ADR 0009** (reader
  polish + Witr Qunoot + Al-Kahf opening; amended 2026-12-19 generic opener),
  ADR 0004 amendment, **ADR 0010** (+ 2026-12-19 About/Progress amendment and
  2026-12-22 Support ask / five-row amendment),
  **ADR 0011** (+ 2026-12-19 About replay amendment),
  `docs/design.md`, `docs/state.md`, `GLOSSARY.md`, `README.md`, `PRODUCT.md`,
  `docs/design/home-variants/{README.md,HANDOFF.md}`,
  `docs/design/progress-variants/README.md` (hybrid implemented 2026-12-19),
  `tools/sources/SOURCES.md`. Impeccable skill is installed globally for
  OpenCode (`~/.config/opencode/skills/impeccable`), not vendored in the repo.
- **Home 01 Quiet Index refined — IMPLEMENTED 2026-12-16; Witr 4th row
  2026-12-17; About 5th row 2026-12-19:** tokens in `ShabgahTheme.kt`,
  `ThinArrowIcon` replacing heavy chevrons, centered rows (`Pressable` default
  Center, `RowAction`, Progress Sources & credits), rebuilt `HomeScreen.kt`
  with celadon chapter-opener Continue card (ActionSurface #3E6558, #8FBFAE
  keyline, 36sp Arabic title, inline thin arrow, stacked fallback, 3dp
  progress), composed index group (tinted neutral family
  #55746A/#24332F/#8AA79D/#7F9E94), five `heightIn(min = 56.dp)` rows, Friday
  card; rows: Choose Juz, Al-Kahf, Progress, Witr (`PageIcon`), About
  (`InfoIcon`). Five-row spacious rhythm at 360×820dp: top 46, header→hero 24,
  hero→index 20, bottom 46; short/landscape/large-font/Friday scroll.
  Duas index deferred until more verified texts.
- **ADR 0008 reader items — IMPLEMENTED 2026-12-16; amended/implemented
  2026-12-17 per ADR 0009 after Qwen/DeepSeek grills:** Reading mode toggle
  lives in the reader top bar between `Home` and `Display`; ON = one-finger
  drag/tap + ayah long-press, no inertial fling, drag >45% viewport rolled back
  with `Long swipe ignored` fixed status slot (distance-only; provisional);
  OFF = unchanged native scroll, no notices. Resume mark only while Reading
  mode On (long-press + accessible action + engine guard); existing mark
  remains visible while Off; setting auto-off; Continue prefers mark and never
  clears it; clear needs On + long-press same marker or new cycle; Choose Juz/
  script switch/Continue keep it (ADR 0010). Al-Kahf track page 293 opens with centered basmalah +
  18:1, Al-Isra tail excluded from that view only, offsets stay full-page and
  clamp at read time; main track unchanged. Overlay Dimmer (no window/system
  brightness). Calm 200ms crossfade. Witr Qunoot screen + Home row.
- **Next priorities:** the v0.2.0 GitHub release and its release record
  (`docs/releases/v0.2.0.md`) are done 2026-12-22; Orion tracks the newest
  GitHub release automatically (no store action needed). Remaining work:
  1) TECNO/manual dark-room acceptance items still open (dimmer adaptive/LCD,
  transitions/reduced motion, Witr glyphs, About/Licences/feedback, Al-Kahf/
  basmalah pages, all Arabic faces/sizes, process death). 2) Uthmani
  typography tuning (KFGQPC Hafs v2.2 bundled; EULA allows unmodified
  redistribution + credit; QF account active, no app created).
  3) Non-Witr duas/Duas index pending verified texts. Final logo (Concept 3)
  approved and mipmaps updated. See `docs/state.md`.
- Target design: four destinations (Home, Reader, Choose Juz, Progress);
  About Shabgah detail from Home holding one static prayer ask + `How to use` /
  `Star on GitHub` / `Send feedback` / `Join Discord` / `Licences`; continuous vertical scroll reader with naturally reflowed text;
  one saved position; direct Choose-Juz-to-reader; visible labelled controls
  and predictable Home/back; Display bottom sheet with overlay Dimmer, text
  size, Script selector and script-filtered licensed Arabic fonts;
  graphite/ivory/celadon palette; Al-Kahf track opens at basmalah + 18:1;
  Witr one tap from Home. Detail and open items:
  [`docs/state.md`](docs/state.md).
- Grill policy (per `../AGENTS.md`): no local grill agents. Two web-only
  grillers — Claude (build/Android mechanics) and DeepSeek or Qwen
  (domain/UX/scope).
  Run only when the user explicitly asks; prompts dropped in chat. Every
  grill prompt must end with: "Answer in English only — no Chinese
  characters anywhere in the reply; DeepSeek and Qwen default to Chinese
  unprompted."

## Build and verify

- Core flow: Home → Continue/Choose Juz → continuous reading → saved
  position/Progress.
- Expected permissions: none declared by the app; no `INTERNET`; only
  AndroidX's signature
  `io.github.hammer1900.shabgah.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`
  (last release 0.2.0).

- Stack: Kotlin 2.2.20, Jetpack Compose (BOM 2026.01.01), AGP 8.13.2, Gradle
  8.14.7 wrapper, compile/target SDK 36, minSdk 26, JDK 21 running Gradle with
  Java/Kotlin target 17. Single module `:app`; pure-Kotlin domain package
  `io.github.hammer1900.shabgah.domain`. No network permission. Final Concept 3
  launcher icon in `docs/brand/`; legacy mipmaps replaced from it.
- Prereqs: JDK 21, `~/Android/Sdk` platform 36 + build-tools 36, and a
  `local.properties` with `sdk.dir`.
- Green command:
  `./gradlew --no-daemon testDebugUnitTest assembleDebug`
- APK: `app/build/outputs/apk/debug/app-debug.apk`.
- Permission gate: `$HOME/Android/Sdk/build-tools/36.0.0/aapt2 dump permissions
  app/build/outputs/apk/debug/app-debug.apk` must show no INTERNET.
- Device: TECNO KJ6, Android 13 (API 33), 1080×2460 @ 480dpi. Reached over
  Wi-Fi, not USB: find its IP, pin the SDK adb and `adb connect <ip>:5555` per
  [`../phone-access.md`](../phone-access.md). `adb devices` starts empty until
  connected; retry if it drops.
- **Phone pass hygiene — TECNO KJ6 colour-correction shortcut (owner,
  2026-12-18).** First thing on every phone touch: record the current
  accessibility shortcut state, then turn off TECNO's colour-correction
  floating shortcut (the pencil icon, an Accessibility floating button targeting
  `com.android.server.accessibility/Daltonizer`). It sits over top-right app
  controls and can turn the whole screen grayscale, so never test or screenshot
  with it on. Save the original values, then:
  `settings get secure accessibility_button_targets` (expect
  `com.android.server.accessibility/Daltonizer`) and
  `settings get secure accessibility_button_mode` (expect `1`); clear the target
  with `settings delete secure accessibility_button_targets`. Confirm
  `accessibility_display_daltonizer_enabled=0` and that the SystemUI
  `NAVIGATION_BAR_PANEL` overlay window is gone. When the phone work is done,
  restore the shortcut exactly as it was:
  `settings put secure accessibility_button_targets com.android.server.accessibility/Daltonizer`
  (and the saved mode, normally `1`). Leave the phone as found.
- **Agent stay-awake over adb — no Coffee/tile app needed (verified
  2026-12-22, TECNO KJ6 Android 13).** For long agent-driven phone sessions
  (builds/installs, UI flows, screenshot passes): leave the phone **unlocked**,
  face up and untouched, record the current timeout
  (`settings get system screen_off_timeout`, normally `30000`), then raise it:
  `settings put system screen_off_timeout 3600000` (1 h in ms). Verified live:
  unlocked + untouched stayed `mWakefulness=Awake` at every 15 s sample for
  3 minutes. **Locked is different:** secure-locked and woken by shell, HiOS
  ignores the timeout and forces sleep in ~5 s (`Dozing` ~6 s, `Asleep` ~8 s,
  proximity/face-down ruled out), and `svc power stayon` does nothing while
  unplugged (`mIsPowered=false`) — adb cannot dismiss a secure lockscreen, so
  if the phone locks mid-session the owner must unlock it. While plugged in,
  `svc power stayon usb` is the tethered alternative. At session end, restore
  the recorded timeout (and `svc power stayon false` if it was changed); if a
  previous session died leaving `3600000` behind, restore `30000` instead and
  say so. Never leave the raised timeout behind.
- Split to watch: JVM tests for continuous reading position, page/ayah
  counting, Juz boundaries + mid-page starts, khatm math, averages, plan
  projections, schema v4 codec/migration + EndMark, reading mode/end mark
  engine rules, gesture thresholds, `setScript`, page asset script/markers
  (all 6,236 marker spans per script), route restore/back policy
  (About→Home, Licences→About, others→Home, unknown→Home); real-device checks
  for Arabic shaping/reflow in both scripts, KFGQPC Nastaleeq medallions
  1–286 and line spacing at 20/30/44sp, script switch/back/restart, continuous
  scroll/fling, reading mode long-swipe rejection/end mark long-press/Juz
  dividers, relative dimmer across system brightness, immersive system bars,
  keep-awake, back behavior (About/Licences chain, reader exits Home),
  five-row Home fit/focus order, Quiet Ledger at largest font, About detail
  rows/version line, Send feedback mail app present/absent, 48dp targets and
  launcher icon at 48px.

## Signing

- Keystore convention: `~/.android/<slug>.jks`, secrets in
  `~/.android/<slug>-signing.properties` (chmod 600). Never the values.
- Gradle reads the properties file when present; without it the build is
  unsigned. Do not invent a key to "fix" that.
- Never generate or replace a release key without asking.
- **Generated 2026-12-18 with owner approval:** `~/.android/shabgah.jks` +
  `~/.android/shabgah-signing.properties` (chmod 600); `app/build.gradle.kts`
  has the conditional signing config; release APK verifies. Published v0.1.0
  used `0.1.0`/`versionCode 1`; v0.2.0 used `0.2.0`/`versionCode 2` (released
  2026-12-22).

## Release

- Follow the tiered QA policy and release order in [`../AGENTS.md`](../AGENTS.md).
- Files to bump: `versionCode`, `versionName`, changelog.
- Tag command (greenfield, plain tags): `git tag -a vX.Y.Z -m "<Name> X.Y.Z"`,
  push one tag by name; never `git push --tags`. A tag is immutable once
  pushed.
- Distribution: GitHub Releases (`v0.1.0` 2026-12-19, `v0.2.0` 2026-12-22).
  A live Orion listing whose catalogue entry has `version` and `latestVersion`
  `"Latest"`, `downloadUrl` `"#"` and `releaseKeyword` `"apk"` automatically
  tracks the newest GitHub release and its APK asset; after publishing a
  GitHub release, stop at the release — do not open an Orion issue, launch the
  Orion Store client, or file an App Update Request. Process rules:
  `../AGENTS.md`.

## Store channels

- GitHub Releases (latest `v0.3.1`). Orion tracks the newest GitHub release
  automatically; initial metadata/payload was `docs/releases/orion-v0.1.0.json`
  (kept as history). No Play, F-Droid or IzzyOnDroid decision.
- **Zapstore:** live since 2026-12-27 as `io.github.hammer1900.shabgah`, 0.3.1
  (versionCode 4), claimed under publisher
  `npub1730u8pqhhdmyd6eu5nvmu38ukepqkvag86gcnwepce72fx3dyqaqjpm7d0`; proof
  expires 2028-12-26; update mode "Let Zapstore publish them for you"
  (indexer-managed). `zapstore.yaml` and the `.env` ignore were committed and
  pushed to `main` on 2026-12-27 (`683b55c`); `zsp check` reports listed and
  authorized. Do not re-run the wizard; new GitHub releases reach Zapstore
  automatically. Licence is GPL-3.0-or-later (root `LICENSE`). Keystore files,
  `.env` and passwords stay private (`chmod 600`, gitignored, never commit or
  print). Playbook: `../zapstore.md`.

## Code map

- `app/src/main/java/io/github/hammer1900/shabgah/MainActivity.kt` — destination
  shell (Home, Reader, Choose Juz, Progress, About Shabgah, Licences, Witr)
  with explicit back map (`BackNavigationPolicy`: ABOUT→HOME,
  LICENCES→ABOUT, CHOOSE_JUZ/PROGRESS/WITR→HOME, READER/AL_KAHF handled in
  reader, unknown restore→HOME), 200ms Crossfade, activity-owned
  immersive bars/keep-awake.
- `.../ui/BackNavigationPolicy.kt` — pure `AppScreen` enum + `restore` /
  `backTarget` / `handlesSystemBack`, no Android imports; JVM tested.
- `.../ui/AboutScreen.kt` — `About Shabgah` detail from Home (runtime
  `versionName` meta via PackageManager with API 33/26 branches, static
  immutable prayer ask `Please remember us in your prayers, especially at
  Tahajjud.`, 64dp-min five-row index group: `How to use` tour replay,
  `Star on GitHub` external `ACTION_VIEW` via `SupportLinks`, `Send feedback`
  `ACTION_SENDTO` mailto + `No email app found` fallback, `Join Discord`
  external `ACTION_VIEW` via `SupportLinks`, `Licences`; external rows use
  `ExternalArrowIcon` and catch only `ActivityNotFoundException`/
  `SecurityException` with `No browser found`).
- `.../domain/JuzPages.kt` — corrected 604-page Juz page table + four
  mid-page Juz starts (`midPageStart`, `juzAtPageTop`).
- `.../domain/SurahPages.kt` — 114 surahs with English/Arabic titles and page
  spans from the pinned quran-meta/Quranpedia sources; `namesForPage`/
  `numbersForPage` remain data helpers; the live footer/Home surah name comes
  from `PagePresentation.surahNumberAtOffset` at the top-line logical anchor.
- `.../domain/ReadingTypes.kt` — Place (page + character offset), ReadingTrack,
  EndMark (canonical track/page/surah/ayah), QuranScript (INDOPAK default /
  UTHMANI), MushafFont (Uthmani), PageBitset (604-bit), AppState schema v5
  (readingMode/endMark), TextSize bounds, night key.
- `.../domain/ReadingEngine.kt` — position save/jump, sequential page/ayah
  completion, khatm latch/new cycle, reading mode toggle, persistent resume
  mark (`setEndMark`, `resumeAtEndMark`; never consumed by Continue), text
  size/font/script preferences.
- `.../domain/TourPolicy.kt` — pure fresh-install Continue trigger + step rules for the contextual Reading mode tour.
- `.../ui/TourOverlay.kt` — calm 4-card coach-mark overlay with consuming scrim cutouts and Skip/Next.
- `.../domain/FeedbackMail.kt` — sole holder of the feedback email address;
  builds `mailto:` URI + fixed subject; never referenced by UI text.
- `.../domain/SupportLinks.kt` — sole holder of the two bare canonical HTTPS
  URLs for About external rows (`GITHUB_REPOSITORY`, `DISCORD_INVITE`) and
  `NO_BROWSER_APP` fallback copy; JVM-audited, never shown in UI.
- `.../domain/ReadingGesturePolicy.kt` — pure 45% viewport drag threshold for
  reading-mode long-swipe rejection (distance-only).
- `.../domain/DimmerPolicy.kt` — pure Dimmer 10–100% clamp + overlay alpha mapping.
- `.../domain/MotionPolicy.kt` — 200ms destination transition duration, 0 when animator scale is 0.
- `.../domain/WitrText.kt` — codepoint-exact user-supplied Witr Qunoot Arabic constant.
- `.../domain/AlKahfEngine.kt` — separate 293–304 track helpers (no counts), `normalizeEndMark` for clipped 17:xxx marks.
- `.../domain/PageText.kt` — frozen logical composition: joins stored lines with
  spaces for natural reflow, inserts ayah markers and returns marker spans
  (start/end/textStart UTF-16 ranges); legacy spaces/offsets never change.
- `.../domain/PagePresentation.kt` — pure presentation projection over the
  frozen composed text: verified surah-opening opener detection (exact page-1
  basmalah; Uthmani 95/97 verified extra shadda accepted/kept verbatim),
  opener-only prefix deletion, tightened ayah-marker display, a11y strings,
  display↔logical offset maps, ordered `JuzHeader`/`Opener`/`Body` blocks,
  Al-Kahf p293 clip, fail-closed legacy fallback; JVM-tested across both
  scripts and all 604 pages.
- `.../domain/ProgressMath.kt` — tonight/7-night/plan/projection/completed-Juz.
- `.../data/PageAsset.kt`, `PageRepository.kt` — per-script lazy page JSON
  loading/cache (schema 2, script-tagged, script-specific markers);
  `PageAsset.basmalah()` extracts the verified 1:1 line from page 1 for Home.
- `.../data/StateCodec.kt`, `ShabgahRepository.kt` — schema v5 JSON blob codec
  (v1/v2 -> Indo-Pak, offsets reset; v3 offsets kept except Uthmani reset in
  v5 QPC swap; v3->v4 readingMode false/endMark null; v4->v5 Uthmani offsets
  reset on same page, legacy Amiri -> KFGQPC Hafs; strict script/track; corrupt backup;
  newer-version refusal) and DataStore persistence.
- `.../reader/ReaderScreen.kt` — continuous `LazyColumn` reader for Quran/Al-Kahf (quiet top-bar Reading mode toggle; overlay Dimmer; generic surah opener/ordered block rendering with premeasured heights; Al-Kahf p293 clip; On-gated persistent resume mark visible both modes via marker highlight (no status line); distance-only guard),
  saved logical-offset restore + mark-target resume keeping mark, scroll counting,
  footer + fixed status slot, reading-mode gesture guard/NoFlingBehavior,
  composed presentation bodies/Juz dividers/openers with display↔logical
  mapping, long-press ayah hit-testing on display spans + marker highlight +
  accessible custom action, body TalkBack via a11y string, Khatm complete,
  Display sheet (caption, overlay Dimmer, text size, Script selector +
  script-filtered fonts), script-switch preload/generation guards and
  per-script line height.
- `.../ui/WitrScreen.kt` — Arabic-only Witr Qunoot screen (Home entry row `Witr`).
- `.../ui/` — tokens/theme/fonts + mushaf font helpers, shared `Pressable`
  components (centered default), rebuilt 01 Quiet Index refined Home (five
  index rows, 56dp min height, `InfoIcon` for About), Choose Juz, Quiet
  Ledger Progress (report-only, no utility footer), `LicencesScreen` (back
  label parameter, `About Shabgah`), outline icons (`InfoIcon`, `EnvelopeIcon`,
  `StarIcon`, `ChatBubbleIcon`, `ExternalArrowIcon`) + `ThinArrowIcon`;
  `res/drawable/ic_brand_mark.xml` is the ivory Concept 3 page-form mark used
  on Home.
- `docs/design/home-variants/` — approved Home direction (01 Quiet Index
  refined), state sheets (first run, Friday, 4-row growth with future Witr
  row, color studies), `README.md`, `HANDOFF.md`, contact sheet and FigCraft
  source `shabgah-home-variants.figcraft`; design artifacts only.
- `docs/design/progress-variants/` — 2026-12-19 Progress overload design
  exploration and **owner-chosen hybrid implemented in app code 2026-12-19**:
  `README.md`, `contact-sheet.png`, baseline + 4 directions, and the hybrid
  (`chosen-direction.png`, `01-quiet-ledger-home-about-progress.png`,
  `home-five-row-about.png`, `about-shabgah-from-home.png`: Quiet Ledger
  Progress with no utility footer + 5th `About` row on Home (56 dp min rows)
  -> About Shabgah detail from Home (64 dp min rows)). Editable
  `shabgah-progress-variants.figcraft`; design record retained. Grilled Qwen +
  DeepSeek 2026-12-19; reconciled in state decision log; implemented with
  `BackNavigationPolicy` + tests (65 JVM tests total after the basmalah pass).
- `app/src/main/assets/quran/{uthmani,indopak}/pages/001.json..604.json` —
  generated page assets (schema 2; line breaks metadata only);
  `assets/quran/manifest.json` schema 2; `assets/licenses/`.
- `app/src/main/res/font/` — `kfgqpc_nastaleeq.otf` (Indo-Pak default,
  unmodified KFGQPC), `uthmanic_hafs.ttf` (Uthmani default), `scheherazade_new.ttf`
  (Uthmani), `literata.ttf`, `source_sans_3.ttf`.
- `tools/build_quran_assets.py`, `tools/validate_quran_assets.py`,
  `tools/quran_common.py`, `tools/sources/` — dual-script data pipeline, pinned
  sources (QPC Hafs, Quranpedia, quran-meta), checksums and `SOURCES.md`.
- `app/src/main/res/mipmap-*` — final Concept 3 launcher icon PNGs (36–192px,
  full-bleed night background); source files in `docs/brand/`.
- `docs/state.md` — resumption point and open items.
- `docs/design.md` — current visual system, palette and screen rules.
- `docs/adr/0006-continuous-reader-and-revised-visual-system.md` — governing reader/visual decision.
- `docs/adr/0007-dual-script-indo-pak-default.md` — dual script, sources, schema v3, markers.
- `docs/adr/0008-reading-mode-end-mark-juz-cue.md` — reading mode, end mark, Juz cue; schema v4 (amended by ADR 0010 for persistent resume mark).
- `docs/adr/0010-persistent-resume-mark-licences-feedback.md` — current rule for persistent resume mark/Continue, quiet On indicator, minimal Licences, Send feedback, and the 2026-12-22 static prayer ask + five-row About contract.
- `docs/adr/0011-contextual-reading-mode-tour.md` — Continue-triggered contextual practice-only tour, seen pref, How to use replay.
- `docs/adr/0001..0005` — history/scope/data; 0002/0003/0005 superseded by 0006.
- `docs/design/stitch/` — historical references only, not app code.

## Known traps

- **Any screenshot is cropped to the app window before it is kept.** The status
  bar leaks the carrier, SIM, Wi-Fi name, battery and clock; never keep, show
  or paste the top strip. On the 1080-wide phone:
  `adb exec-out screencap -p > raw.png && convert raw.png -gravity North -chop 0x140 shot.png`.
  Check it by eye; a remaining strip means crop more. Store screenshots follow
  the same rule.
- **Never screenshot the real record.** Replace real data with a generated demo
  log, capture that, then restore the real file byte for byte and compare the
  checksum. Captures stay generated demo data only.
- **ADR 0006, not the old ADR 0002/0005 model.** No Preview mode, no
  Place-vs-View split, no `Start reading here`/`Return to my place`, hidden tap
  zones, caret buttons, horizontal page turns or forced page-flip animations.
  One saved reading position; Choose Juz opens that Juz directly.
- **Persistent resume mark (ADR 0010):** `endMark` is a persistent
  track-scoped resume anchor, not a consumed one-shot mark. Continue prefers
  it over `place` and never clears it; casual scrolling never moves Continue
  while it exists; mark visible in both Reading mode On and Off; clears only
  on new mark, explicit clear while On, or new cycle; Choose Juz/script
  switch/Continue keep it. No persistent status label; the marker highlight is
  the only cue and the status slot shows transient notices only. One mark
  per track since schema v6 (2026-12-25 hotfix): `endMark` (main) and
  `alKahfEndMark` are independent — marking/clearing in Al-Kahf must never
  overwrite the main mark (the old single-field design lost main Continue's
  resume point; v≤5 single marks migrate by their stored track).
- **Licences & feedback (ADR 0010, amended 2026-12-19 and 2026-12-22):** rich `Sources & credits` is retired;
  minimal `Licences` screen stays because Tanzil terms require source + link
  to tanzil.net and copyright notice, and KFGQPC EULA accompanies the font.
  Progress is report-only; About Shabgah (from Home's fifth row) locks to:
  version meta + one static immutable prayer ask `Please remember us in your
  prayers, especially at Tahajjud.` (plain TextSecondary, no button/icon/
  click/close; sole approved product-UI exception for "Tahajjud") + exactly
  five 64dp-min rows in order `How to use`, `Star on GitHub`, `Send feedback`,
  `Join Discord`, `Licences`. Support ranking applies only to asks (prayer →
  star → feedback; Discord secondary community; How to use utility first;
  Licences last). `Star on GitHub`/`Join Discord` are bare canonical HTTPS
  `ACTION_VIEW` links from `SupportLinks.kt` only (never in UI/logs/Toasts),
  no auto-star/auto-join/success state, no `<queries>`/preflight/WebView/
  social SDK/INTERNET, catch only `ActivityNotFoundException`/
  `SecurityException` → `No browser found`; external handler may be browser or
  installed app (not guaranteed browser-only). External rows use quiet outline
  `ExternalArrowIcon`; internal rows `ThinArrowIcon`. `Send feedback` launches
  `ACTION_SENDTO` `mailto:` from `FeedbackMail.kt`; the email address must
  never appear in UI text, accessibility, dialogs, notices or logs (`No email
  app found` on failure); no body/device data, no INTERNET permission. Licences
  back label is `About Shabgah`; back map `ABOUT -> HOME`, `LICENCES -> ABOUT`;
  external rows add no in-app destination/back-stack entry; no settings creep;
  donations/website/in-app browser/social SDK/network permission permanently
  excluded from About.
- **Surah-opening basmalah + ayah spacing — RESOLVED 2026-12-19 (state item 14;
  after Qwen + DeepSeek grills).** Presentation-only `PagePresentation.kt`
  derives a centered unnumbered opener at every surah opening (2–114 except 9;
  112 per script; corrected census 54 page-top = Indo-Pak 35 line0 + 19
  multi-slot / Uthmani 38 + 16, and 58 mid-page; 12 multi-start pages, max 3 on
  601–604). Frozen logical `composePageText`/assets/schema v4 stay byte-
  identical (golden hashes); opener deletes the verified prefix + separator
  from the displayed body only, shows the embedded source prefix verbatim
  (exact page-1 basmalah; pinned Uthmani 95:1/97:1 retain their verified extra
  shadda; anything else fails closed to legacy inline + validator failure).
  Spacing: page-top 0 / mid-page 8dp above / 4dp below, suppressed after Juz
  divider; order Juz → opener → body (p502 Juz26→46, p582 Juz30→78, three
  openers on 601–604); main p293 tail→opener→18:1; Al-Kahf p293 clips tail via
  the same generic pipeline with `clipStart` body start, offsets at/below
  restore opener top; `normalizeEndMark` unchanged. Saved place/marks remain
  logical offsets; offsets inside prefixes restore to opener top (page top at
  0; save on opener stores prefix start); Juz headers keep next-content rule;
  Continue on surah-opening ayah 1 writes `textStart` and shows opener. Ayah
  gaps: display removes explicit space before marker but keeps the single
  stored U+0020 after it (internal word spaces kept; logical/a11y spacing
  intact); the pre-authorized one-space-after fallback was applied after
  TECNO wrapping showed zero-space gluing broke lines; no U+2009/U+200B/U+FDFD. Marker hit boxes/highlight use display
  spans; body TalkBack uses logical minus prefix with normal marker spaces;
  opener read verbatim once; blocks premeasured synchronously with
  TextMeasurer (no async mapping/credit). Al-Fatiha 1:1 stays numbered,
  surah 9 none, 27:30 untouched. Home/Witr/Progress/About and counts/fonts/
  deps/permissions unchanged; no asset regeneration.
- **Progress overload — RESOLVED 2026-12-19 (state item 15, quiet hybrid).**
  Progress is the Quiet Ledger report-only column (no utility footer). Home's
  index has a fifth `About` row (info icon, `heightIn(min = 56.dp)` rows so
  five fit; owner-approved Home amendment) opening `About Shabgah` detail
  (`heightIn(min = 64.dp)` rows, runtime `versionName` meta, `How to use`,
  `Send feedback`, `Licences`; back Home). Licences back label is
  `About Shabgah`; an old/restored `LICENCES` returns About (no persisted
  origin). Back map: `ABOUT -> HOME`, `LICENCES -> ABOUT`, other eligible
  screens -> `HOME`; Reader/Al-Kahf handle their own exit to Home. Tour replay
  `How to use` lives on About; reader still exits Home. Design record in
  `docs/design/progress-variants/`; pure `BackNavigationPolicy` + JVM tests.
- **Never show pre-broken asset lines as fixed lines.** That caused orphan
  single-word lines and half-empty screens because assets were wrapped at
  ~25em while the phone column was ~11em. Flow verified text naturally at the
  actual width/font/size.
- **Continuous vertical scroll is the primary reader gesture.** One scroll
  container; native drag/fling. Do not infer attention from scroll speed/dwell
  time. Jumping via Choose Juz credits no skipped pages; scrolling forward
  past a page end completes that page and all its ayah end markers atomically.
  Re-reads count toward tonight but never duplicate the 604-page cycle set.
  Backward scrolling never removes completed pages. Page 604 with gaps is a
  calm no-op; all 604 unique pages shows calm Khatm complete.
- **Home/back contract:** Home button always goes Home; system back mirrors
  the visible back control. Explicit safe back map: `ABOUT -> HOME`,
  `LICENCES -> ABOUT`, other eligible screens -> `HOME`; Reader/Al-Kahf handle
  their own exit to Home; unknown restored screen names fall back Home. Never
  route reader Home to a Tonight summary
  screen (retired); tonight's facts live in Progress. Home is a quiet title
  page (brand mark + wordmark + verified basmalah from the active script's
  page-1 asset in the active mushaf font); the Continue card shows the single
  surah at the Continue target's top-line anchor (+ its Arabic title) and a
  thin Juz progress line, never page-in-Juz/pages-left repeats or a two-name
  label. Reader top bar is `Home` + `Display` only, inset below display cutout
  + 14dp; the footer names the single surah at the top reading line (Juz
  header resolves to the following content) and places `Al-Kahf` between
  `Page X of 12` and `N pages left` on the Al-Kahf track; Juz/Page counters
  remain page-based. Pages flow seamlessly: fixed 12dp top viewport inset, zero
  per-page padding, no seam marker, openers 8dp above/4dp below except 0 above
  after a Juz divider. All clickables use the shared
  `Pressable` visible pressed fill; weights 400/600.
- **Display panel:** labeled `Display` control opens a bottom sheet with
  `Done`/back/tap-outside close. Reading mode toggle is NOT in the sheet; it
  is the centred `Reading mode` On/Off control in the reader top bar (wraps to
  a second row on narrow/large font); the sheet keeps only the reworded caption
  `With Reading mode on, long-press an ayah number to mark where you stop.`
  Dimmer is a draw-only black overlay over reader content (100% untouched,
  10% = 90% black), below the sheet/scrim, no Settings/window brightness
  writes, never brightens, resets on leaving, not persisted; LCD backlight
  floor remains. Script (`Indo-Pak` default / `Uthmani`) and script-filtered
  Arabic fonts persist globally; Indo-Pak's lone font row is selected
  non-interactive info; sheet content scrolls on small/landscape screens; no
  colour picker/settings screen. All controls ≥48dp with visible labels/values
  and accessible selected state.
- **Dual script (ADR 0007):** both scripts share the 604-page Madani mapping
  (not the source's 610-page print pagination), Juz, ayah boundaries, counting,
  khatm, plan and Al-Kahf pages. Fresh state and v1/v2 migration are Indo-Pak
  (offset 0, page kept). Script switch keeps pages, zeroes both place offsets
  (`setScript`), preloads target page, aborts if missing, uses script+generation
  guards against stale layout/scroll saves. Markers: Arabic-Indic digits alone
  for both scripts (KFGQPC Hafs / KFGQPC Nastaleeq draw compact medallions; no
  FD3E/FD3F). Sources have no bare digits/06DD/PUA; validator enforces.
  Indo-Pak line height 2.05× vs Uthmani 1.7×.
- **Palette:** neutral graphite `#141719`/`#1E2224` on true black `#000000`,
  warm ivory text `#F1EDE5`/`#ECE5D9`, muted celadon accent `#8FBFAE` only for
  progress/selection; border strong `#5F6B70` for control outlines; no old
  brown/madder Ribbon, no violet/gradients/glass/religious clichés. Accent is
  never the only indicator. True black is intentional for OLED night use.
- **Accessibility/interaction:** 48dp minimum targets, 8dp gaps, visible pressed
  states, accessible names/roles, label icon-only controls, no nested scroll
  containers, safe areas respected, reduced motion respected.
- **Juz boundaries are not all page-aligned.** Four pages start a new Juz
  partway down: p62 (3:92/3:93, Juz 3→4), p121 (5:81/5:82, 6→7), p201
  (9:92/9:93, 10→11), p502 (45:37/46:1, 25→26). Page-based ranges are corrected
  in `docs/state.md` (Juz 6/10 are 19 pages; 7/11 are 21; Juz 1 is 21; Juz 30
  is 23). Shared pages belong to the later Juz; footer updates quietly; Juz 4→5
  (p81→82) is clean.
- **Fonts/data:** bundled verified sources — Indo-Pak: Quranpedia Hafs
  Nastaliq dump (version 2026-12-16, sha256 `b9d9ed60…`) + unmodified KFGQPC
  Nastaleeq OTF (embedded EULA free use/copy/distribute, no selling/modifying;
  ship with EULA + credit; no subsetting; app stays free); Uthmani: QUL QPC
  Hafs Quran Script JSON (KFGQPC font licence; QUL attribution + notice) +
  quran-meta Hafs lists (MIT) + KFGQPC Hafs v2.2 EULA (default) /
  Scheherazade New (OFL); Amiri Quran removed (lacks U+065E), Noto Naskh
  Arabic removed 2026-12-25. Quranpedia needs
  credit + dump version when data is redistributed as a dataset (credit shown
  in Credits/licence notice). **Quran Foundation/Quran.com API data and QPC V2
  page/glyph fonts cannot ship** (terms bar offline bundles; Content Sync
  needs online refresh; size/licence unclear); Ahsanul Bayan fonts need
  permission. No unlicensed asset/font/Quran data
  without source/version/licence/checksum. Never generate/alter Quran, hadith
  or dua text with a model or by hand (only documented basmalah prefix + own
  markers); user checks verified Arabic. Asset size is reported, no hard 10 MB
  cap (keep lightweight without blocking useful features over a few MB).
- **Witr Qunoot** is the exact Arabic wording supplied by the user (2026-12-17),
  stored codepoint-exact in `domain/WitrText.kt`: 8 Arabic commas U+060C, final
  ASCII period, no bidi/tatweel/extra whitespace. No other narration, no
  translation, transliteration, source lines or hadith headings. The reference
  scan (which has an Urdu column) is not committed to the public repo; hash
  recorded in `docs/state.md`.
- **No religious clichés** (mosque, lantern, beads, arabesque, geometric
  patterns, gold foil, fake calligraphy). Name locked as Shabgah. **Final
  launcher icon (Concept 3, approved 2026-12-16):** ivory page-form mark
  (described as a crescent made from a page) on `#090909` night tile in
  `docs/brand/shabgah-concept-3.{svg,vectorcraft}` + preview; mipmaps replaced
  from the SVG. No religious props, text or gold; adaptive/monochrome launcher
  variants not yet created.
- **Stitch HTML files** in `docs/design/stitch/` load CDN assets, are
  historical references only; do not copy them into the app.
- **Comfort is not proven by one font/size.** User's AlQalam 30 is a reference,
  not proof. Keep size adjustable and multiple licensed font choices; lock
  defaults only after the real-app TECNO dark-room test. Indo-Pak line height
  (2.05×) and medallion spacing still need the device acceptance pass.

## Do not

- Add translation, transliteration, tafsir, audio, tajweed colouring,
  accounts, cloud, ads, analytics, network permission, notifications or
  reminders in V1.
- Add streaks, badges, red missed-night marks, leaderboards, sharing or
  motivational copy. Progress reports; it does not judge.
- Add a bottom navigation bar, tab bar, dashboard, settings screen, search or
  bookmark button. No "helpful" panels on the reader or under the Arabic.
- Reintroduce Preview mode, a second Place, hidden tap zones/carets, horizontal
  swipe page turns, or the Tonight summary on exit. Do not route Home anywhere
  but Home.
- Put translation, transliteration, source lines or explanatory paragraphs on
  dua screens. Duas are title + Arabic + back.
- Invent religious text, metrics or sample figures in UI; use canonical set in
  `docs/design.md`.
- Do not change the locked name/package id, replace the approved Concept 3
  logo without asking, create a release key or push anywhere without consent in
  the current conversation.

## Agent skills

### Issue tracker

Issues and specs live in GitHub Issues on this repo. See `docs/agents/issue-tracker.md`.

### Triage labels

Canonical labels: `needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`. See `docs/agents/triage-labels.md`.

### Domain docs

Single-context: `GLOSSARY.md` at the root and `docs/adr/`. See `docs/agents/domain.md`.

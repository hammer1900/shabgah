# Shabgah — agent instructions

Cross-app rules (push consent, secrets, public-repo privacy, store process) are
in `../AGENTS.md`. They are not repeated here.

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
  `hammer1900/shabgah` (public, pushed 2026-12-16) · Licence: TBD · minSdk 26,
  compile/target SDK 36.
- Current version: 0.1.0 unreleased, no tag.

## Status

- Kotlin/Compose build is green and rebuilt to **ADR 0006 + ADR 0007**
  (dual script): continuous vertical-scroll reader with natural text reflow,
  one saved position per active script, Direct Choose-Juz-to-reader, Display
  bottom sheet (relative brightness, text size, Script selector Indo-Pak
  default / Uthmani with script-filtered fonts), graphite/ivory/celadon
  palette. **Indo-Pak is the fresh default:** pinned Quranpedia Hafs Nastaliq
  dump (version 2026-12-16) + unmodified KFGQPC Nastaleeq font; Uthmani keeps
  Tanzil v1.1 + Noto/Amiri/Scheherazade. Both scripts share the 604-page
  Madani mapping; page JSON schema 2 under `assets/quran/{uthmani,indopak}/pages`,
  manifest schema 2, state schema v3 (v1/v2 migrate to Indo-Pak with page kept,
  both offsets reset to 0). Offline pipeline validated; 29 JVM tests pass; APK
  has no INTERNET and its `res/font/kfgqpc_nastaleeq.otf` entry hash equals the
  pinned source (unmodified EULA compliance). Emulator API 30/35 smoke tests
  done; TECNO on-device pass checked migration/script switch/scrolling/Al-Kahf
  30sp & 44sp/landscape sheet (pinned header fix); dark-room dimmer extremes,
  20sp, long-session/process-death checks and default lock still open.
- Docs are current: ADR 0006, ADR 0007 + supersede notes on ADR 0002/0003/0005,
  ADR 0004 amendment, `docs/design.md`, `docs/state.md`, `GLOSSARY.md`,
  `README.md`, `tools/sources/SOURCES.md`.
- **Next priorities:** 1) Home/landing page redesign (TOP: user finds it
  sad/horrible, no personality/life; problems logged in `docs/state.md` for
  the new thread, solutions not designed yet), plus reader chrome complaints
  logged there (Home/Display too high, Continue card redundantly repeats place
  details, footer lacks surah name(s), Al-Kahf label odd). 2) Uthmani crispness
  (KFGQPC Uthmanic Hafs Unicode font + Uthmani typography tuning; EULA allows
  unmodified redistribution + credit; QF Developer Console account active but
  no app created). 3) reading-mode-only long-swipe rejection notice.
  4) Remaining dark-room/device checks (20sp, dimmer extremes, long fling/
  process death, lock defaults). Witr/duas remain blocked on verified Arabic.
  Final logo (Concept 3) approved and moved to `docs/brand/`; launcher mipmaps
  updated. See `docs/state.md`.
- Target design: four destinations (Home, Reader, Choose Juz, Progress);
  continuous vertical scroll reader with naturally reflowed text; one saved
  position; direct Choose-Juz-to-reader; visible labelled controls and
  predictable Home/back; Display bottom sheet with relative brightness, text
  size, Script selector and script-filtered licensed Arabic fonts;
  graphite/ivory/celadon palette. Detail and open items:
  [`docs/state.md`](docs/state.md).
- Grill policy (per `../AGENTS.md`): no local grill agents. Two web-only
  grillers — Qwen (domain/UX/scope) and DeepSeek (build/Android mechanics).
  Run only when the user explicitly asks; prompts dropped in chat.

## Build and verify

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
- Device: TECNO Spark 20 Pro, Android 13 (API 33), 1080×2460 @ 480dpi. USB/adb
  connection is flaky; retry if `adb devices` drops.
- Split to watch: JVM tests for continuous reading position, page/ayah
  counting, Juz boundaries, khatm math, averages, plan projections, schema
  v3 codec/migration, `setScript`, page asset script/markers; real-device checks
  for Arabic shaping/reflow in both scripts, KFGQPC Nastaleeq medallions 1–286
  and line spacing at 20/30/44sp, script switch/back/restart, continuous
  scroll/fling, relative dimmer across system brightness, immersive system
  bars, keep-awake, back behavior, 48dp targets and launcher icon at 48px.

## Signing

- Keystore convention: `~/.android/<slug>.jks`, secrets in
  `~/.android/<slug>-signing.properties` (chmod 600). Never the values.
- Gradle reads the properties file when present; without it the build is
  unsigned. Do not invent a key to "fix" that.
- Never generate or replace a release key without asking.

## Release

- Files to bump: `versionCode`, `versionName`, changelog.
- Tag command (greenfield, plain tags): `git tag -a vX.Y.Z -m "<Name> X.Y.Z"`,
  push one tag by name; never `git push --tags`. A tag is immutable once
  pushed.
- Distribution: TBD. Never submit, edit or re-open a store submission without
  asking. Process rules: `../AGENTS.md`.

## Store channels

- None yet. GitHub Releases + Orion were used for other apps; not decided for
  this one. No Play, F-Droid or IzzyOnDroid decision.

## Code map

- `app/src/main/java/io/github/hammer1900/shabgah/MainActivity.kt` — four-destination
  shell (Home, Reader, Choose Juz, Progress, Credits detail) with predictable back.
- `.../domain/JuzPages.kt` — corrected 604-page Juz page table.
- `.../domain/ReadingTypes.kt` — Place (page + character offset), QuranScript
  (INDOPAK default / UTHMANI), MushafFont (Uthmani), PageBitset (604-bit),
  AppState schema v3, TextSize bounds, night key.
- `.../domain/ReadingEngine.kt` — position save/jump, sequential page/ayah
  completion, khatm latch/new cycle, text size/font/script preferences.
- `.../domain/AlKahfEngine.kt` — separate 293–304 track helpers (no counts).
- `.../domain/PageText.kt` — joins stored lines with spaces for natural reflow
  and inserts ayah markers; never displays fixed asset line breaks.
- `.../domain/ProgressMath.kt` — tonight/7-night/plan/projection/completed-Juz.
- `.../data/PageAsset.kt`, `PageRepository.kt` — per-script lazy page JSON
  loading/cache (schema 2, script-tagged, script-specific markers).
- `.../data/StateCodec.kt`, `ShabgahRepository.kt` — schema v3 JSON blob codec
  (v1/v2 -> Indo-Pak, offsets reset; strict v3 script; corrupt backup;
  newer-version refusal) and DataStore persistence.
- `.../reader/ReaderScreen.kt` — continuous `LazyColumn` reader for Quran/Al-Kahf,
  saved offset restore, scroll counting, footer, Khatm complete, Display sheet
  (Script selector + script-filtered fonts), script-switch preload/generation
  guards and per-script line height.
- `.../ui/` — tokens/theme/fonts, shared components, Home, Choose Juz, Progress,
  Credits, icons.
- `app/src/main/assets/quran/{uthmani,indopak}/pages/001.json..604.json` —
  generated page assets (schema 2; line breaks metadata only);
  `assets/quran/manifest.json` schema 2; `assets/licenses/`.
- `app/src/main/res/font/` — `kfgqpc_nastaleeq.otf` (Indo-Pak default,
  unmodified KFGQPC), `noto_naskh_arabic.ttf`, `amiri_quran.ttf`,
  `scheherazade_new.ttf` (Uthmani), `literata.ttf`, `source_sans_3.ttf`.
- `tools/build_quran_assets.py`, `tools/validate_quran_assets.py`,
  `tools/quran_common.py`, `tools/sources/` — dual-script data pipeline, pinned
  sources (Tanzil, Quranpedia, quran-meta), checksums and `SOURCES.md`.
- `app/src/main/res/mipmap-*` — final Concept 3 launcher icon PNGs (36–192px,
  full-bleed night background); source files in `docs/brand/`.
- `docs/state.md` — resumption point and open items.
- `docs/design.md` — current visual system, palette and screen rules.
- `docs/adr/0006-continuous-reader-and-revised-visual-system.md` — governing reader/visual decision.
- `docs/adr/0007-dual-script-indo-pak-default.md` — dual script, sources, schema v3, markers.
- `docs/adr/0001..0005` — history/scope/data; 0002/0003/0005 superseded by 0006.
- `docs/design/stitch/` — historical references only, not app code.

## Known traps

- **ADR 0006, not the old ADR 0002/0005 model.** No Preview mode, no
  Place-vs-View split, no `Start reading here`/`Return to my place`, hidden tap
  zones, caret buttons, horizontal page turns or forced page-flip animations.
  One saved reading position; Choose Juz opens that Juz directly.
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
  the visible back control. Never route reader Home to a Tonight summary
  screen (retired); tonight's facts live in Progress.
- **Display panel:** labeled `Display` control opens a bottom sheet with
  `Done`/back/tap-outside close. Brightness (`Dimmer`) is relative to current
  system brightness: 100% = phone brightness, only dims down (~10% min), never
  brighter; restore on leaving reader. Script (`Indo-Pak` default / `Uthmani`)
  and script-filtered Arabic fonts persist globally; Indo-Pak's lone font row
  is selected non-interactive info; sheet content scrolls on small/landscape
  screens; no colour picker/settings screen. All controls ≥48dp with visible
  labels/values and accessible selected state.
- **Dual script (ADR 0007):** both scripts share the 604-page Madani mapping
  (not the source's 610-page print pagination), Juz, ayah boundaries, counting,
  khatm, plan and Al-Kahf pages. Fresh state and v1/v2 migration are Indo-Pak
  (offset 0, page kept). Script switch keeps pages, zeroes both place offsets
  (`setScript`), preloads target page, aborts if missing, uses script+generation
  guards against stale layout/scroll saves. Markers: Uthmani `FD3F digits FD3E`;
  Indo-Pak Arabic-Indic digits alone (KFGQPC medallion; font lacks FD3E/FD3F).
  Source has no digits/06DD/PUA; validator enforces. Uthmani lines/`ayahEnds`
  stay semantically identical to preserve saved offsets. Indo-Pak line height
  2.05× vs Uthmani 1.7×.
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
  ship with EULA + credit; no subsetting; app stays free); Uthmani: Tanzil
  Uthmani v1.1 (CC BY 3.0 verbatim, attribution + link + copyright notice) +
  quran-meta Hafs lists (MIT) + Noto Naskh / Amiri Quran / Scheherazade New
  (OFL). Quranpedia needs credit + dump version when data is redistributed as
  a dataset (credit shown in Credits/licence notice). **Quran Foundation/
  Quran.com API data and QPC V2 page/glyph fonts cannot ship** (terms bar
  offline bundles; Content Sync needs online refresh; size/licence unclear);
  Ahsanul Bayan fonts need permission. Adding Uthmanic Hafs for Uthmani
  crispness is a separate next pass. No unlicensed asset/font/Quran data
  without source/version/licence/checksum. Never generate/alter Quran, hadith
  or dua text with a model or by hand (only documented basmalah prefix + own
  markers); user checks verified Arabic. Asset size is reported, no hard 10 MB
  cap (keep lightweight without blocking useful features over a few MB).
- **Witr Qunoot** is the exact wording from the user's image, beginning
  "Allahumma ihdini fiman hadayta..." and ending "...tabarakta Rabbana wa
  ta'alayt." No other narration, no translation, transliteration, source lines
  or hadith headings.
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

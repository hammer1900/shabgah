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
- Repo: local folder `~/apps/shabgah` (renamed from `night-quran`), no remote
  yet · Licence: TBD · minSdk 26, compile/target SDK 36.
- Current version: 0.1.0 unreleased, no tag.

## Status

- Kotlin/Compose build is green and the app has been rebuilt to **ADR 0006**:
  continuous vertical-scroll reader with natural text reflow, one saved
  position, visible labelled controls, direct Choose-Juz-to-reader, Display
  bottom sheet (relative brightness, text size, Noto Naskh / Amiri Quran /
  Scheherazade New), neutral graphite/ivory/celadon palette. Offline ADR 0004
  pipeline validated (Tanzil Uthmani v1.1 + quran-meta Hafs lists + fonts,
  604 page assets, licences/checksums/validation passing); 24 JVM tests pass;
  APK has no INTERNET. Device pass on the TECNO is still pending.
- Docs are current: ADR 0006 + supersede notes on ADR 0002/0003/0005, ADR 0004
  amendment, `docs/design.md`, `docs/state.md`, `GLOSSARY.md`, `README.md`.
- **Next-thread decision (2026-12-16, not yet implemented):** default script is
  **Indo-Pak**, with both Indo-Pak and Uthmani selectable like quran.com.
  Current build still ships Uthmani-only Tanzil + Noto/Amiri/Scheherazade.
  Also pending: KFGQPC Uthmanic Hafs Unicode font (EULA allows unmodified
  redistribution + credit; QF Developer Console account active but no app
  created), Home life pass, and reading-mode-only long-swipe rejection notice.
  See `docs/state.md` feedback/next sections.
- Target design: four destinations (Home, Reader, Choose Juz, Progress);
  continuous vertical scroll reader with naturally reflowed text; one saved
  position; direct Choose-Juz-to-reader; visible labelled controls and
  predictable Home/back; Display bottom sheet with relative brightness,
  text size and selectable licensed Arabic fonts; graphite/ivory/celadon
  palette. Detail and open items: [`docs/state.md`](docs/state.md).
- Grill policy (per `../AGENTS.md`): no local grill agents. Two web-only
  grillers — Qwen (domain/UX/scope) and DeepSeek (build/Android mechanics).
  Run only when the user explicitly asks; prompts dropped in chat.

## Build and verify

- Stack: Kotlin 2.2.20, Jetpack Compose (BOM 2026.01.01), AGP 8.13.2, Gradle
  8.14.7 wrapper, compile/target SDK 36, minSdk 26, JDK 21 running Gradle with
  Java/Kotlin target 17. Single module `:app`; pure-Kotlin domain package
  `io.github.hammer1900.shabgah.domain`. No network permission. Placeholder
  launcher icon from the Android SDK; final brand icon parked.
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
  counting, Juz boundaries, khatm math, averages and plan projections;
  real-device checks for Arabic shaping/reflow, continuous scroll/fling,
  relative dimmer across system brightness, immersive system bars, keep-awake,
  back behavior, 48dp targets and launcher icon at 48px.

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
- `.../domain/ReadingTypes.kt` — Place (page + character offset), MushafFont,
  PageBitset (604-bit), AppState schema v2, TextSize bounds, night key.
- `.../domain/ReadingEngine.kt` — position save/jump, sequential page/ayah
  completion, khatm latch/new cycle, text size/font preferences.
- `.../domain/AlKahfEngine.kt` — separate 293–304 track helpers (no counts).
- `.../domain/PageText.kt` — joins stored lines with spaces for natural reflow
  and inserts ayah markers; never displays fixed asset line breaks.
- `.../domain/ProgressMath.kt` — tonight/7-night/plan/projection/completed-Juz.
- `.../data/PageAsset.kt`, `PageRepository.kt` — lazy per-page JSON loading/cache.
- `.../data/StateCodec.kt`, `ShabgahRepository.kt` — schema v2 JSON blob codec
  (v1 migration) and DataStore persistence (corrupt backup, newer-version refusal).
- `.../reader/ReaderScreen.kt` — continuous `LazyColumn` reader for Quran/Al-Kahf,
  saved offset restore, scroll counting, footer, Khatm complete, Display sheet.
- `.../ui/` — tokens/theme/fonts, shared components, Home, Choose Juz, Progress,
  Credits, icons.
- `app/src/main/assets/quran/pages/001.json..604.json` — generated page assets
  (line breaks metadata only); `assets/quran/manifest.json`; `assets/licenses/`.
- `app/src/main/res/font/` — `noto_naskh_arabic.ttf` (default provisional),
  `amiri_quran.ttf`, `scheherazade_new.ttf`, `literata.ttf`, `source_sans_3.ttf`.
- `tools/build_quran_assets.py`, `tools/validate_quran_assets.py`,
  `tools/quran_common.py`, `tools/sources/` — data pipeline, pinned sources,
  checksums and `SOURCES.md`.
- `app/src/main/res/mipmap-*` — placeholder launcher icon from the Android SDK.
- `docs/state.md` — resumption point and open items.
- `docs/design.md` — current visual system, palette and screen rules.
- `docs/adr/0006-continuous-reader-and-revised-visual-system.md` — governing decision.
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
  brighter; restore on leaving reader. Size/font persist globally; no colour
  picker/settings screen. All controls ≥48dp with visible labels/values.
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
- **Fonts/data:** Amiri Quran is provisional OFL; selectable licensed Arabic
  faces with full Quranic-mark coverage are required, default chosen by TECNO
  dark-room test. KFGQPC and Ahsanul Bayan fonts have unverified redistribution
  terms; do not ship without permission/licensed files. **Quran Foundation/
  Quran.com API data cannot ship** (terms bar offline bundles; Content Sync
  needs online refresh). Tanzil text is CC BY 3.0 verbatim, needs attribution
  + link to tanzil.net + copyright notice. Data path (ADR 0004): Tanzil text +
  quran-meta (MIT) page/Juz metadata + own generated metadata; line breaks
  are metadata only and not displayed. No unlicensed asset/font/Quran data
  without source/version/licence/checksum. Never generate Quran, hadith or dua
  text with a model; user checks verified Arabic.
- **Witr Qunoot** is the exact wording from the user's image, beginning
  "Allahumma ihdini fiman hadayta..." and ending "...tabarakta Rabbana wa
  ta'alayt." No other narration, no translation, transliteration, source lines
  or hadith headings.
- **No religious clichés** (mosque, crescent, lantern, beads, arabesque,
  geometric patterns, gold foil, fake calligraphy). Name locked as Shabgah;
  icon direction is real Urdu calligraphy of شب گاہ with minimal open-book
  base; undecided/parked pending user approval.
- **Stitch HTML files** in `docs/design/stitch/` load CDN assets, are
  historical references only; do not copy them into the app.
- **Comfort is not proven by one font/size.** User's AlQalam 30 is a reference,
  not proof. Keep size adjustable and multiple licensed font choices; lock
  defaults only after the real-app TECNO dark-room test.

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
- Start coding, finalize the launcher icon, create a release key or push
  anywhere before the user has approved the icon and asked for code. The name
  and package id are locked; do not change them.

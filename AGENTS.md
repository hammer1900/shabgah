# Shabgah — agent instructions

Cross-app rules (push consent, secrets, public-repo privacy, store process) are
in `../AGENTS.md`. They are not repeated here.

## Identity

- An offline Android Quran reader for one moment: reciting during Tahajjud in
  a dark room, then reading the Witr dua. One dominant Continue action,
  continuous Juz reading, Reading vs Preview place safety, Arabic only, quiet
  progress.
- Display name, launcher label and wordmark: **Shabgah** (Urdu/Persian: place
  of the night; Urdu شب گاہ). Working title Night Quran is retired. Open item 1
  in `docs/state.md` records the lock.
- Package id / namespace: `io.github.hammer1900.shabgah` (slug `shabgah`).
- Repo: local folder `~/apps/shabgah` (renamed from `night-quran`), no remote
  yet · Licence: TBD · minSdk: TBD (proposed 26), compile/target SDK 36.
- Current version: 0.1.0 unreleased, no tag.

## Status

- Kotlin/Compose scaffold builds; corrected Juz page table + JVM tests exist.
  No reader UI, Quran assets or persistence yet. Detail and open items:
  [`docs/state.md`](docs/state.md).
- Grill policy (per `../AGENTS.md`): no local grill agents. Two web-only
  grillers — Qwen (domain/UX/scope) and DeepSeek (build/Android mechanics).
  Prompts are dropped in chat, self-contained (they have no repo access: same
  context block, per-agent job card); the user couriers prompts and pastes
  answers back. Run only when the user explicitly asks.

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
- Split to watch: JVM tests for Place/Preview state, page and ayat counting,
  Juz boundaries, khatm math, averages and plan projections; real-device
  checks for Arabic shaping and page fit, immersive system bars, in-reader
  dimmer, keep-awake, back gesture and launcher icon at 48px.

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

- None yet. GitHub releases + Orion were used for other apps; not decided for
  this one. No Play, F-Droid or IzzyOnDroid decision.

## Code map

- `app/src/main/java/io/github/hammer1900/shabgah/MainActivity.kt` — Compose
  shell (placeholder Home).
- `app/src/main/java/io/github/hammer1900/shabgah/domain/JuzPages.kt` —
  corrected 604-page Juz page table; tests in `app/src/test/...`.
- `app/src/main/res/mipmap-*` — placeholder launcher icon from the Android SDK.
- `docs/state.md` — resumption point and open items.
- `docs/design.md` — locked visual system and screen rules.
- `docs/design/stitch/claude/` — 10 final Stitch screens + design system
  (visual base).
- `docs/design/stitch/qwen/` — 5 Stitch screens from the competing pass; the
  Home Continue block is the part adopted. All Stitch files are references,
  not app code.
- `docs/adr/` — durable product decisions.

## Known traps

- **Place is not View.** Never update the saved reading position from a jump,
  a Preview page turn, or a backward look. Only a forward turn in Reading mode
  or "Start reading here" moves Place. See ADR 0002.
- **No free scrolling in the reader.** A standard 15-line Madani page is the
  content unit and may occupy 1–3 fitted screens at the user's text size; turns
  are discrete. Jumping is what opens Preview mode. A scroll-based resume is
  the bug this app exists to fix.
- **Do not infer reading from scroll speed or dwell time.** Reading vs viewing
  is an explicit mode, not a heuristic.
- **Page counting:** a page is completed only when left by a forward turn from
  its final screen in Reading mode. Closing mid-page leaves it in progress;
  ayat count when their end marker is passed. Preview and back-viewing never
  count and never complete a Juz.
- **System back vs page turn:** the Android back gesture/button leaves the
  reader for its source screen with Place preserved; it is not "previous page".
  Do not use edge-swipe page turns; they collide with the system back gesture.
- **Juz boundaries are not all page-aligned.** Four 15-line Madani pages start
  a new Juz partway down: p62 (3:92/3:93, Juz 3→4), p121 (5:81/5:82, 6→7),
  p201 (9:92/9:93, 10→11), p502 (45:37/46:1, 25→26). Page-based ranges are
  corrected in `docs/state.md` (Juz 6/10 are 19 pages; 7/11 are 21; Juz 1 is
  21; Juz 30 is 23). Shared pages are assigned to the later Juz; indicator
  follows page label, banner fires on boundary turn. The Juz 4→5 example used
  in Stitch (p81→82) is clean.
- **Fonts/data:** Amiri Quran is available locally under OFL and is the
  provisional candidate (plain monochrome only) until the user's dark-room
  device test. KFGQPC and Ahsanul Bayan fonts have unverified redistribution
  terms; do not ship them without permission. **Quran Foundation/Quran.com API
  data cannot ship** (terms bar raw data/bundled offline copies; Content Sync
  needs online refresh). Tanzil text is CC BY 3.0 verbatim, needs attribution +
  link to tanzil.net + copyright notice, and has no page/line layout or
  Indo-Pak script. Data path (ADR 0004): Tanzil text + `quran-meta` (MIT)
  page/Juz metadata + our own generated ≤15-line page layout; line breaks are
  ours, not a claim of exact printed KFGQPC positions. No QF API data, no
  unlicensed line dataset, no font or Quran asset without source/version/
  licence/checksum. Stitch mockups used skeleton bars, never real Arabic; never
  generate Quran, hadith or dua text with a model. Source all Arabic from a
  verified text and have the user check it.
- **The Witr Qunoot is the exact wording from the user's image**, beginning
  "Allahumma ihdini fiman hadayta..." and ending "...tabarakta Rabbana wa
  ta'alayt." Do not substitute the other qunut narration. No translations,
  transliteration, source lines or hadith headings on the Witr screen.
- **No religious clichés** in UI or icon: no mosque, crescent, lantern, prayer
  beads, arabesque, geometric Islamic patterns, gold foil, green/gold cliché
  or fake calligraphy. The name is locked as **Shabgah**; the icon direction
  is real Urdu calligraphy of شب گاہ with a minimal open-book base (ADR 0003).
  The final icon is still undecided and needs the user's approval.
- **Stitch HTML files** in `docs/design/stitch/` load Tailwind and fonts from
  CDNs and are references only. Do not copy them into the app.
- **True black is deliberate** (#000000) for the OLED reader; this is an
  explicit exception to a generic "no pure black" rule. Primary buttons stay
  dark raised surfaces with a hairline border, not bright filled brass.
- **Comfort is not proven to be the font.** The user's current AlQalam 30 is
  a reference, not a diagnosis. The product is both personal and general, so
  text size is user-adjustable; font face and colour are fixed. Do not lock
  size/leading before the real-app dark-room test on the TECNO. If comfortable
  type cannot fit 15 lines, revisit the page-per-screen model; page/Juz
  counting stays page-based if a page needs 1–2 screens.

## Do not

- Add translation, transliteration, tafsir, audio, tajweed colouring,
  accounts, cloud, ads, analytics, network permission, notifications or
  reminders in V1.
- Add streaks, badges, red missed-night marks, leaderboards, sharing or
  motivational copy. Progress reports; it does not judge.
- Add a bottom navigation bar, tab bar, dashboard, settings screen, search or
  bookmark button. No "helpful" panels on the reader or under the Arabic.
- Put translation, transliteration, source lines or explanatory paragraphs on
  dua screens. Duas are title + Arabic + back.
- Count Preview pages or ayat, relocate Place silently, or complete a Juz from
  Preview.
- Invent religious text, metrics or sample figures in UI; if sample data is
  needed use the canonical set in `docs/design.md`.
- Start coding, finalize the launcher icon, create a release key or push
  anywhere before the user has approved the icon and asked for code. The name
  and package id are locked; do not change them.

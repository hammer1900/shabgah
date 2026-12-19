<p align="center">
  <img src="docs/brand/readme-hero.png" alt="Shabgah — an offline Quran reader for Tahajjud and Witr" width="100%">
</p>

<p align="center">
  <a href="https://github.com/hammer1900/shabgah/releases/tag/v0.1.0"><img src="https://img.shields.io/github/v/release/hammer1900/shabgah?style=flat-square&label=release&labelColor=141719&color=3E6558" alt="Latest release"></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-3E6558?style=flat-square&labelColor=141719" alt="Android 8.0 or newer">
  <img src="https://img.shields.io/badge/Kotlin%20%2B%20Compose-3E6558?style=flat-square&labelColor=141719" alt="Kotlin and Jetpack Compose">
  <img src="https://img.shields.io/badge/Offline-no%20network%20permission-3E6558?style=flat-square&labelColor=141719" alt="Offline, no network permission">
</p>

Shabgah (Urdu/Persian: *place of the night*) is an offline Android Quran reader for one moment: reciting during Tahajjud in a dark room, then reading the Witr dua. The Arabic is the hero. One saved place carries you through all 604 pages in Indo-Pak or Uthmani script, progress is recorded quietly, and the app asks for no account, no network and no attention.

## Screenshots

<p align="center">
  <img src="docs/images/01-home.png" alt="Home: title page with the Continue card and five-row index" width="31%">
  <img src="docs/images/02-reader.png" alt="Reader: Al-Fatihah in Indo-Pak script, continuous vertical text" width="31%">
  <img src="docs/images/05-al-kahf.png" alt="Al-Kahf track opening with the basmalah opener and 18:1" width="31%">
</p>
<p align="center">
  <img src="docs/images/03-resume-marker.png" alt="Persistent resume mark highlighted on an ayah" width="31%">
  <img src="docs/images/04-display.png" alt="Display bottom sheet with Dimmer, text size, script and Arabic font" width="31%">
  <img src="docs/images/06-witr.png" alt="Witr Qunoot screen in Arabic" width="31%">
</p>

## What it does

- **Read continuously.** Naturally reflowed Arabic across all 604 pages in Indo-Pak (default) or Uthmani script, with one saved position and a persistent resume mark that Continue prefers without consuming it.
- **Two verified scripts.** Indo-Pak pairs the pinned Quranpedia Hafs Nastaliq dump with the unmodified KFGQPC Nastaleeq font. Uthmani uses Tanzil Uthmani v1.1 with Noto Naskh Arabic, Amiri Quran and Scheherazade New. Both share the 604-page Madani mapping.
- **Surah openers and markers.** Every surah opening (2–114 except 9) shows a separate centered basmalah opener in the active font and size; ayah markers are tightened for natural wrapping. Al-Fatiha 1:1 stays numbered, surah 9 has none, and 27:30 is untouched.
- **Direct paths.** Choose Juz opens that Juz for reading; Juz dividers sit in the flow, including the four mid-page boundaries. Al-Kahf is a separate 12-page track that opens at the basmalah and 18:1. Witr Qunoot is one tap from Home.
- **Quiet progress.** Tonight's pages and ayat, completed Juz, a 7-night average including zero nights, and an optional 30- or 60-night khatm plan with a projected finish. Progress reports; it never judges.
- **Reading controls.** A persisted Reading mode toggle in the reader top bar, an overlay Dimmer relative to live phone brightness, text size from 20 to 44sp, and script-filtered Arabic fonts. A short hands-on tour runs once on the first Continue.

## What it leaves out

Arabic only, and deliberately small: no translation, transliteration, tafsir, audio, tajweed colouring, accounts, cloud sync, ads, analytics, network permission, notifications or reminders, streaks, badges, leaderboards, sharing, settings screens, bottom navigation, prayer times or Qibla.

## Download

**v0.1.0** is the first public release (2026-12-19): [download the signed APK](https://github.com/hammer1900/shabgah/releases/download/v0.1.0/shabgah-v0.1.0-release.apk) · [release notes](https://github.com/hammer1900/shabgah/releases/tag/v0.1.0) · [release record](docs/releases/v0.1.0.md).

- Android 8.0 or newer (minSdk 26, compile/target SDK 36); signed APK, 11.2 MiB.
- No `INTERNET` permission; `allowBackup=false`.
- 65 JVM tests pass, the 604-page asset validator passes for both scripts, and the release checks passed on default emulator images API 26, 33, 35 and 36.

## Build and verify

Kotlin 2.2.20, Jetpack Compose (BOM 2026.01.01), AGP 8.13.2, single `:app` module. JDK 21 runs Gradle with Java/Kotlin target 17.

```sh
./gradlew --no-daemon testDebugUnitTest assembleDebug
python3 tools/validate_quran_assets.py
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`. The Android manifest requests no `INTERNET` permission.

## Design

Night-first by decision: true-black OLED ground, neutral graphite surfaces, warm ivory text and one muted celadon accent for progress and selection. Literata sets titles and numerals, Source Sans 3 sets UI text, weights 400 and 600 only. No gradients, glass, shadows, emoji or religious clichés; the Arabic text is the only ornament.

Governing decision: [ADR 0006 · Continuous reader and revised visual system](docs/adr/0006-continuous-reader-and-revised-visual-system.md) · [design reference](docs/design.md) · [product brief](PRODUCT.md) · [glossary](GLOSSARY.md).

## Docs

- [State and next steps](docs/state.md)
- [Design reference](docs/design.md) · [screenshots](docs/images/README.md)
- [Release record 0.1.0](docs/releases/v0.1.0.md)
- [Pinned Quran data sources](tools/sources/SOURCES.md) · [bundled licence texts](app/src/main/assets/licenses/)
- [Agent instructions](AGENTS.md) · [glossary](GLOSSARY.md)

<details>
<summary>Architecture decisions</summary>

- [ADR 0001 · Single-purpose night Quran reader](docs/adr/0001-single-purpose-night-quran-reader.md)
- [ADR 0004 · Offline mushaf data and generated layout](docs/adr/0004-offline-mushaf-data-and-generated-layout.md)
- [ADR 0006 · Continuous reader and revised visual system](docs/adr/0006-continuous-reader-and-revised-visual-system.md)
- [ADR 0007 · Dual script, Indo-Pak default](docs/adr/0007-dual-script-indo-pak-default.md)
- [ADR 0008 · Reading mode, end mark, Juz cue](docs/adr/0008-reading-mode-end-mark-juz-cue.md)
- [ADR 0009 · Reader polish and Witr Qunoot](docs/adr/0009-reader-polish-and-witr-qunoot.md)
- [ADR 0010 · Persistent resume mark, licences and feedback](docs/adr/0010-persistent-resume-mark-licences-feedback.md)
- [ADR 0011 · Contextual Reading mode tour](docs/adr/0011-contextual-reading-mode-tour.md)

ADRs 0002, 0003 and 0005 are retained for history and superseded by ADR 0006.

</details>

## Data and licences

Quran text, fonts and metadata come only from pinned sources with recorded versions and SHA-256 checksums, listed in [tools/sources/SOURCES.md](tools/sources/SOURCES.md). Licence texts and required notices ship inside the app in [`app/src/main/assets/licenses/`](app/src/main/assets/licenses/). The app's own licence is still to be decided (TBD).

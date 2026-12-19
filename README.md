<p align="center">
  <img src="docs/brand/readme-hero.png" alt="Shabgah. A quiet light for the night. An offline Quran reader for Tahajjud and Witr." width="100%">
</p>

<p align="center">
  <a href="https://github.com/hammer1900/shabgah/releases/tag/v0.1.0"><img src="https://img.shields.io/github/v/release/hammer1900/shabgah?style=flat-square&label=release&labelColor=141719&color=3E6558" alt="Latest release"></a>
  <a href="https://github.com/hammer1900/shabgah/releases/download/v0.1.0/shabgah-v0.1.0-release.apk"><img src="https://img.shields.io/badge/APK-11.2%20MB-3E6558?style=flat-square&labelColor=141719" alt="Signed APK size: 11.2 MB"></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-3E6558?style=flat-square&labelColor=141719" alt="Android 8.0 or newer">
  <img src="https://img.shields.io/badge/Offline-no%20network%20permission-3E6558?style=flat-square&labelColor=141719" alt="Offline, no network permission">
</p>

**A quiet light for the night.** Shabgah means *place of the night*. It is an offline Android Quran reader for Tahajjud and Witr. It opens straight to Continue, keeps your place across all 604 pages, and asks for nothing else: no account, no network, no notifications.

## Why I built it

Reading the Quran is the most rewarding thing I do. For a long time I kept telling myself I would read from the Quran directly, and I never did. I needed a light on to read from the mushaf in my dark room. Shabgah is the app I built so I could open it during Tahajjud, read for a few quiet minutes, and close it again without turning the room light on.

There are many excellent Quran and Muslim apps already, and I use some of them myself. Shabgah is not trying to compete with them or replace what they do. It solves one problem I had, in the way that worked for me, and I am sharing it so others can benefit from it too.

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

## What is inside

**Reading, in the dark.** Continuous vertical scrolling with naturally reflowed Arabic in Indo-Pak (default) or Uthmani script. Text size runs from 20 to 44sp, and Dimmer lowers the screen relative to your phone's current brightness without ever brightening it. Every surah opening (2 to 114 except 9) has its own centered basmalah opener, and ayah (verse) markers are spaced to wrap cleanly.

**Continue, verse markers and Reading mode.** Home centers on one Continue card and one saved position. In Reading mode, long-press an ayah marker to leave a persistent resume mark. Continue prefers that mark and never clears it. Reading mode also stops inertial flings, and a swipe past 45% of the screen rolls back with a quiet "Long swipe ignored" notice so an accidental slip does not carry you away from where you were reading.

**Al-Kahf, Witr Qunoot and Juz.** Choose Juz opens that Juz directly, with Juz dividers in the flow including the four mid-page starts. Al-Kahf is its own 12-page track that opens at the basmalah and 18:1, with a Friday card on Home. Witr Qunoot (Dua-e-Qunoot) is one tap from Home, in Arabic only.

**Quiet progress.** Tonight's pages and ayat, completed Juz, a 7-night average, and an optional 30- or 60-night khatm plan with a projected finish. Progress reports; it never judges. No streaks, badges or missed-night marks.

**Everything else stripped out.** Arabic only: no translation, transliteration, tafsir, audio, tajweed colouring, accounts, cloud sync, ads, analytics, network permission, notifications or reminders, streaks, badges, leaderboards, sharing, settings screens, bottom navigation, prayer times or Qibla.

The first Continue on a fresh install starts a short hands-on tour of Reading mode and the resume mark. It can be replayed from About > How to use, along with feedback and the licence notices.

## Download

The signed v0.1.0 APK is 11.2 MB, with both scripts and all 604 pages bundled offline.

- [Download the signed APK](https://github.com/hammer1900/shabgah/releases/download/v0.1.0/shabgah-v0.1.0-release.apk)
- [Release notes](https://github.com/hammer1900/shabgah/releases/tag/v0.1.0)
- [Release record](docs/releases/v0.1.0.md)

Android 8.0 or newer (minSdk 26, compile/target SDK 36). No `INTERNET` permission and `allowBackup=false`. 65 JVM tests pass, the 604-page asset validator passes for both scripts, and release checks passed on default emulator images API 26, 33, 35 and 36.

## Build and verify

Kotlin 2.2.20, Jetpack Compose (BOM 2026.01.01), AGP 8.13.2, single `:app` module. JDK 21 runs Gradle with Java/Kotlin target 17.

```sh
./gradlew --no-daemon testDebugUnitTest assembleDebug
python3 tools/validate_quran_assets.py
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`. The Android manifest requests no `INTERNET` permission.

## Design

Night-first: true-black OLED ground, neutral graphite surfaces, warm ivory text and one muted celadon accent for progress and selection. Literata sets titles and numerals, Source Sans 3 sets UI text, weights 400 and 600 only. The mark is the ivory page-form crescent on a `#090909` night tile; sources are in [`docs/brand/`](docs/brand/). No gradients, glass, shadows, emoji or religious clichés; the Arabic is the only ornament.

- [ADR 0006: Continuous reader and revised visual system](docs/adr/0006-continuous-reader-and-revised-visual-system.md)
- [Design reference](docs/design.md)
- [Product brief](PRODUCT.md)
- [Glossary](GLOSSARY.md)

## Docs

- [State and next steps](docs/state.md)
- [Design reference](docs/design.md)
- [Screenshot notes](docs/images/README.md)
- [Release record 0.1.0](docs/releases/v0.1.0.md)
- [Pinned Quran data sources](tools/sources/SOURCES.md)
- [Bundled licence texts](app/src/main/assets/licenses/)
- [Agent instructions](AGENTS.md)

<details>
<summary>Architecture decisions</summary>

- [ADR 0001: Single-purpose night Quran reader](docs/adr/0001-single-purpose-night-quran-reader.md)
- [ADR 0004: Offline mushaf data and generated layout](docs/adr/0004-offline-mushaf-data-and-generated-layout.md)
- [ADR 0006: Continuous reader and revised visual system](docs/adr/0006-continuous-reader-and-revised-visual-system.md)
- [ADR 0007: Dual script, Indo-Pak default](docs/adr/0007-dual-script-indo-pak-default.md)
- [ADR 0008: Reading mode, end mark, Juz cue](docs/adr/0008-reading-mode-end-mark-juz-cue.md)
- [ADR 0009: Reader polish and Witr Qunoot](docs/adr/0009-reader-polish-and-witr-qunoot.md)
- [ADR 0010: Persistent resume mark, licences and feedback](docs/adr/0010-persistent-resume-mark-licences-feedback.md)
- [ADR 0011: Contextual Reading mode tour](docs/adr/0011-contextual-reading-mode-tour.md)

ADRs 0002, 0003 and 0005 are retained for history and superseded by ADR 0006.

</details>

## Data and licences

Quran text, fonts and metadata come only from pinned sources with recorded versions and SHA-256 checksums, listed in [tools/sources/SOURCES.md](tools/sources/SOURCES.md). Licence texts and required notices ship inside the app in [`app/src/main/assets/licenses/`](app/src/main/assets/licenses/). The app's own licence is still to be decided (TBD).

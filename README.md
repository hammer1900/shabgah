<p align="center">
  <img src="docs/brand/readme-hero.png" alt="Shabgah. A quiet light for the night. An offline Android Quran reader for Tahajjud." width="100%">
</p>

<p align="center">
  <a href="https://github.com/hammer1900/shabgah/releases/tag/v0.3.1"><img src="https://img.shields.io/github/v/release/hammer1900/shabgah?style=flat-square&label=release&labelColor=141719&color=3E6558" alt="Latest release"></a>
  <a href="https://github.com/hammer1900/shabgah/releases/download/v0.3.1/shabgah-v0.3.1-release.apk"><img src="https://img.shields.io/badge/APK-11.2%20MB-3E6558?style=flat-square&labelColor=141719" alt="Signed APK size: 11.2 MB"></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-3E6558?style=flat-square&labelColor=141719" alt="Android 8.0 or newer">
  <img src="https://img.shields.io/badge/Offline-no%20network%20permission-3E6558?style=flat-square&labelColor=141719" alt="Offline, no network permission">
  <a href="LICENSE"><img src="https://img.shields.io/badge/licence-GPL--3.0--or--later-3E6558?style=flat-square&labelColor=141719" alt="Licence: GPL-3.0-or-later"></a>
</p>

**A quiet light for the night.** Shabgah means *place of the night*. It is an offline Android Quran reader for Tahajjud. It opens straight to Continue, keeps your place across all 604 pages, and asks for nothing else: no account, no network, no notifications.

## What is inside

<table>
<tr>
<td width="30%" valign="top">
  <img src="docs/images/01-home.png" alt="Shabgah Home: the Continue card above the five-row index" width="100%">
</td>
<td width="70%" valign="middle">
<h3>One Continue, one place</h3>
<p>Home is a quiet title page built around a single <strong>Continue</strong> card. One saved position follows you across all 604 pages, and five clear rows open Choose Juz, Al-Kahf, Progress, Witr and About. On Fridays, Home adds the Al-Kahf card.</p>
</td>
</tr>
</table>

<table>
<tr>
<td width="70%" valign="middle">
<h3>Read continuously, in your script</h3>
<p>The reader flows vertically with naturally reflowed Arabic, without pre-broken lines to break your attention. Choose <strong>Indo-Pak</strong> (the default) or <strong>Uthmani</strong>, each with its licensed fonts and all 604 pages on the Madani mapping. Every surah opening (2 to 114 except 9) has its own centered Bismillah opener, and ayah markers are spaced to wrap cleanly.</p>
</td>
<td width="30%" valign="top">
  <img src="docs/images/02-reader.png" alt="Reader: Al-Fatihah in Indo-Pak script with verse markers and the Juz 1 divider" width="100%">
</td>
</tr>
</table>

<table>
<tr>
<td width="30%" valign="top">
  <img src="docs/images/03-resume-marker.png" alt="Persistent resume mark highlighted on an ayah in the reader" width="100%">
</td>
<td width="70%" valign="middle">
<h3>Reading mode and the long-swipe guard</h3>
<p>Reading mode is a persisted toggle in the reader top bar, and Continue opens with it on. It stops inertial flings and rolls back a swipe past 45% of the screen with a quiet "Long swipe ignored" notice, so an accidental slip does not carry you away from your place. In Reading mode, long-press an ayah marker to leave a persistent resume mark. Continue prefers that mark and never clears it. Tap the surah name in the footer to jump to any surah, and the thin rail at the right edge shows your page within the current Juz.</p>
</td>
</tr>
</table>

<table>
<tr>
<td width="70%" valign="middle">
<h3>Text size, Dimmer and script</h3>
<p>The Display sheet holds an overlay <strong>Dimmer</strong> that lowers the screen relative to your phone's current brightness and never brightens it, text size from 20 to 44sp, and a Script selector with script-filtered Arabic fonts. Text size, script, font and Reading mode persist; Dimmer resets when you leave the reader.</p>
</td>
<td width="30%" valign="top">
  <img src="docs/images/04-display.png" alt="Display sheet with Dimmer, text size, Script selector and Arabic font list" width="100%">
</td>
</tr>
</table>

<table>
<tr>
<td width="30%" valign="top">
  <img src="docs/images/05-al-kahf.png" alt="Al-Kahf track opening at the Bismillah opener followed by 18:1" width="100%">
</td>
<td width="70%" valign="middle">
<h3>Al-Kahf, on Fridays</h3>
<p>Al-Kahf is its own 12-page track, surfaced with a Friday card on Home. It opens at the Bismillah and 18:1, with the Al-Isra tail clipped from that view only. It stays out of Quran totals, khatm and plan math.</p>
</td>
</tr>
</table>

<table>
<tr>
<td width="70%" valign="middle">
<h3>Witr Qunoot, one tap from Home</h3>
<p>Dua-e-Qunoot (Witr Qunoot) opens in one tap from Home, in verified Arabic only. No translation, transliteration, source notes or explanatory prose sit beneath it.</p>
</td>
<td width="30%" valign="top">
  <img src="docs/images/06-witr.png" alt="Witr Qunoot screen showing the Arabic dua" width="100%">
</td>
</tr>
</table>

## Quiet progress

Tonight's pages and ayat, completed Juz, a 7-night average that includes zero nights, and an optional 30- or 60-night khatm plan with a projected finish. Progress reports what happened; it never judges. There are no streaks, badges or missed-night marks.

## Small, offline and stripped back

The signed v0.3.1 APK is **11.2 MB**, with both scripts and all 604 pages bundled offline. It asks for no `INTERNET` permission and sets `allowBackup=false`.

Everything else is left out on purpose: translation, transliteration, tafsir, audio, tajweed colouring, accounts, cloud sync, ads, analytics, notifications, reminders, streaks, badges, leaderboards, sharing, settings screens, bottom navigation, prayer times and Qibla. Arabic only.

The first Continue on a fresh install starts a short hands-on tour covering Reading mode, the resume mark, the edge rail, the surah picker, Display options and the hidden system bars. It can be replayed from About > How to use, along with feedback and the licence notices.

## Download

- [Download the signed APK (11.2 MB)](https://github.com/hammer1900/shabgah/releases/download/v0.3.1/shabgah-v0.3.1-release.apk)
- [Release notes](https://github.com/hammer1900/shabgah/releases/tag/v0.3.1)
- [Release record](docs/releases/v0.3.1.md)

Android 8.0 or newer (minSdk 26, compile/target SDK 36). 89 JVM tests pass, the 604-page asset validator passes for both scripts, and this release was checked by installing over the published v0.3.0 on API 26 and API 36 emulators.

## Community

Questions and feedback: join the [Shabgah Discord](https://discord.gg/C4tnfaMdmk).

If Shabgah is useful to you, consider [starring the repository on GitHub](https://github.com/hammer1900/shabgah).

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
- [Release record 0.3.1](docs/releases/v0.3.1.md)
- [Release record 0.3.0](docs/releases/v0.3.0.md)
- [Release record 0.2.0](docs/releases/v0.2.0.md)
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

Quran text, fonts and metadata come only from pinned sources with recorded versions and SHA-256 checksums, listed in [tools/sources/SOURCES.md](tools/sources/SOURCES.md). Licence texts and required notices ship inside the app in [`app/src/main/assets/licenses/`](app/src/main/assets/licenses/). Shabgah's own source is free software under the GNU General Public License, version 3 or later; see [`LICENSE`](LICENSE).

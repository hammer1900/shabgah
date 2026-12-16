# Shabgah

An offline Android Quran reader for Tahajjud: open it, continue from where you left off, read continuously across Juz without returning to a menu, read the Witr dua without leaving the app, and keep a quiet record of what was recited.

**Shabgah** (Urdu/Persian: place of the night; Urdu **شب گاہ**) is the locked app name, launcher label and wordmark. Package id is `io.github.hammer1900.shabgah`. The launcher icon is still undecided: icon direction and the other open items are in [`docs/state.md`](docs/state.md). The local folder is `~/apps/shabgah`; final icon and repo remote are still pending.

**Status:** Kotlin/Compose build is green and rebuilt to **ADR 0006**: continuous vertical-scroll reader with natural text reflow, one saved position, visible labelled controls, direct Choose-Juz-to-reader, Display sheet with relative brightness/text size/three licensed Arabic fonts, and the graphite/ivory/celadon palette. 24 JVM tests pass; asset validation passes; APK has no INTERNET. The offline ADR 0004 pipeline (Tanzil Uthmani v1.1, quran-meta Hafs lists, 604 page assets, licences/checksums) is in place. TECNO device pass and dark-room typography comfort test remain. Current state, decisions and next steps: [`docs/state.md`](docs/state.md).

## What it will do (V1)

- Home with one dominant **Continue** action, three clear rows (Choose Juz, Al-Kahf, Progress), and a Friday-only Al-Kahf card.
- An immersive continuous vertical-scroll reader with naturally reflowed Arabic text and one saved position. No hidden gestures or Preview mode.
- Choose Juz opens directly for reading; page/Juz accounting stays page-based without crediting skipped pages.
- **Witr Qunoot** one tap from the reader, plus a small Arabic-only Duas index once texts are verified.
- **Surah Al-Kahf** as a separate reading track, surfaced on Fridays.
- Tonight's pages and ayat, completed Juz, a 7-night average including zero nights, and an optional 30- or 60-night khatm plan with a projected finish.
- A Display sheet with brightness relative to the phone's own brightness, adjustable text size, and selectable licensed Arabic fonts.

## What it will not do (V1)

Translation, transliteration, tafsir, audio, tajweed colouring, accounts, cloud sync, ads, network access, notifications or reminders, streaks, badges, leaderboards, sharing, settings screens, bottom navigation, prayer times or Qibla. Arabic only.

## Design

Governing decision: [ADR 0006](docs/adr/0006-continuous-reader-and-revised-visual-system.md). Night-first: true black OLED ground, neutral graphite surfaces, warm ivory text, one muted celadon accent for progress/selection. Full palette, typography and screen rules: [`docs/design.md`](docs/design.md). The Stitch HTML exports in [`docs/design/stitch/`](docs/design/stitch/) are historical references only.

## Building

Kotlin + Jetpack Compose, compile/target SDK 36, minSdk 26, JDK 21 (target 17).
Placeholder launcher icon; final icon parked.

```sh
./gradlew --no-daemon testDebugUnitTest assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`.

## Docs

- [`AGENTS.md`](AGENTS.md) — agent instructions
- [`GLOSSARY.md`](GLOSSARY.md) — domain language
- [`docs/state.md`](docs/state.md) — resumption point, decisions, open items
- [`docs/design.md`](docs/design.md) — current visual system and screen rules
- [`docs/adr/0001-single-purpose-night-quran-reader.md`](docs/adr/0001-single-purpose-night-quran-reader.md)
- [`docs/adr/0004-offline-mushaf-data-and-generated-layout.md`](docs/adr/0004-offline-mushaf-data-and-generated-layout.md)
- [`docs/adr/0006-continuous-reader-and-revised-visual-system.md`](docs/adr/0006-continuous-reader-and-revised-visual-system.md)

Licence: TBD.

# Shabgah

An offline Android Quran reader for Tahajjud: open it, continue from where you left off, read continuously across Juz without returning to a menu, read the Witr dua without leaving the app, and keep a quiet record of what was recited.

**Shabgah** (Urdu/Persian: place of the night; Urdu **شب گاہ**) is the locked app name, launcher label and wordmark. Package id is `io.github.hammer1900.shabgah`. The launcher icon is final: Concept 3, the ivory page-form mark on a dark night tile; source files and preview are in [`docs/brand/`](docs/brand/) (`shabgah-concept-3.svg`, `.vectorcraft`, `-preview.png`). Other open items are in [`docs/state.md`](docs/state.md). Source: `github.com/hammer1900/shabgah`.

**Status:** Kotlin/Compose build is green on **ADR 0006 + ADR 0007**: continuous vertical-scroll reader with natural text reflow, one saved position, visible labelled controls, direct Choose-Juz-to-reader, Display sheet with relative brightness/text size/Script selector (Indo-Pak default, Uthmani selectable) with script-filtered Arabic fonts, and the graphite/ivory/celadon palette. The offline pipeline (Quranpedia Hafs Nastaliq + KFGQPC Nastaleeq for Indo-Pak; Tanzil Uthmani v1.1 + quran-meta Hafs lists + Noto/Amiri/Scheherazade for Uthmani, 604 page assets per script, licences/checksums/validation) is in place. 29 JVM tests pass; asset validation passes; APK has no INTERNET. TECNO device pass and dark-room typography comfort test remain. Current state, decisions and next steps: [`docs/state.md`](docs/state.md).

## What it will do (V1)

- Home with one dominant **Continue** action, three clear rows (Choose Juz, Al-Kahf, Progress), and a Friday-only Al-Kahf card.
- An immersive continuous vertical-scroll reader with naturally reflowed Arabic text and one saved position. No hidden gestures or Preview mode.
- Choose Juz opens directly for reading; page/Juz accounting stays page-based without crediting skipped pages.
- **Witr Qunoot** one tap from the reader, plus a small Arabic-only Duas index once texts are verified.
- **Surah Al-Kahf** as a separate reading track, surfaced on Fridays.
- Tonight's pages and ayat, completed Juz, a 7-night average including zero nights, and an optional 30- or 60-night khatm plan with a projected finish.
- A Display sheet with brightness relative to the phone's own brightness, adjustable text size, and a Script selector (Indo-Pak default / Uthmani) with licensed Arabic fonts.

## What it will not do (V1)

Translation, transliteration, tafsir, audio, tajweed colouring, accounts, cloud sync, ads, network access, notifications or reminders, streaks, badges, leaderboards, sharing, settings screens, bottom navigation, prayer times or Qibla. Arabic only.

## Design

Governing decision: [ADR 0006](docs/adr/0006-continuous-reader-and-revised-visual-system.md). Night-first: true black OLED ground, neutral graphite surfaces, warm ivory text, one muted celadon accent for progress/selection. Full palette, typography and screen rules: [`docs/design.md`](docs/design.md). The Stitch HTML exports in [`docs/design/stitch/`](docs/design/stitch/) are historical references only.

## Building

Kotlin + Jetpack Compose, compile/target SDK 36, minSdk 26, JDK 21 (target 17).
Final launcher icon (Concept 3) source in `docs/brand/`; mipmaps built in.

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
- [`docs/adr/0007-dual-script-indo-pak-default.md`](docs/adr/0007-dual-script-indo-pak-default.md)

Licence: TBD.

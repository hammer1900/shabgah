# Shabgah

An offline Android Quran reader for Tahajjud: open it, continue from the exact page, turn through the Quran across Juz without returning to a menu, read the Witr dua without leaving the app, and keep a quiet record of what was recited.

**Shabgah** (Urdu/Persian: place of the night; Urdu **شب گاہ**) is the locked app name, launcher label and wordmark. Package id is `io.github.hammer1900.shabgah`. The launcher icon is still undecided: icon direction and the other open items are in [`docs/state.md`](docs/state.md). The local folder is `~/apps/shabgah`; final icon and repo remote are still pending.

**Status:** Kotlin/Compose scaffold builds and has the corrected Juz page table
with JVM tests. Reader, Quran data and persistence are next. Current state,
decisions and next steps: [`docs/state.md`](docs/state.md).

## What it will do (V1)

- Home with one dominant **Continue** action, four quiet secondary actions, and a Friday-only Al-Kahf card.
- A fitted 15-line Madani mushaf page in an immersive, night-first reader. No free scrolling.
- A saved **Place** that browsing cannot overwrite: Reading mode vs Preview mode.
- Continuous Juz reading with a clear, non-blocking Juz transition.
- **Witr Qunoot** one tap from the reader, plus a small Arabic-only Duas index.
- **Surah Al-Kahf** as a separate reading track, surfaced on Fridays.
- Tonight's pages and ayat, completed Juz, a 7-night average including zero nights, and an optional 30- or 60-night khatm plan with a projected finish.
- A warm, low-luminance in-reader dimmer.

## What it will not do (V1)

Translation, transliteration, tafsir, audio, tajweed colouring, accounts, cloud sync, ads, network access, notifications or reminders, streaks, badges, leaderboards, sharing, settings screens, bottom navigation, prayer times or Qibla. Arabic only.

## Design

Visual direction is locked from the Claude Stitch pass, with Qwen's bordered Continue block for Home. Night-first: true black, warm parchment, one madder ribbon that marks Place and progress only. Summary: [`docs/design.md`](docs/design.md).

The Stitch HTML exports are stored in [`docs/design/stitch/`](docs/design/stitch/) as design references, not app code. They were generated under the earlier working name "Tahajjud".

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
- [`docs/design.md`](docs/design.md) — visual system and screen rules
- [`docs/adr/0001-single-purpose-night-quran-reader.md`](docs/adr/0001-single-purpose-night-quran-reader.md)
- [`docs/adr/0002-place-vs-view-reading-and-preview.md`](docs/adr/0002-place-vs-view-reading-and-preview.md)
- [`docs/adr/0003-night-first-ribbon-visual-system.md`](docs/adr/0003-night-first-ribbon-visual-system.md)

Licence: TBD.

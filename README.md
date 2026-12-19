# Shabgah

An offline Android Quran reader for Tahajjud: open it, continue from where you left off, read continuously across Juz without returning to a menu, read the Witr dua without leaving the app, and keep a quiet record of what was recited.

**Shabgah** (Urdu/Persian: place of the night; Urdu **شب گاہ**) is the locked app name, launcher label and wordmark. Package id is `io.github.hammer1900.shabgah`. The launcher icon is final: Concept 3, the ivory page-form mark on a dark night tile; source files and preview are in [`docs/brand/`](docs/brand/) (`shabgah-concept-3.svg`, `.vectorcraft`, `-preview.png`). Other open items are in [`docs/state.md`](docs/state.md). Source: `github.com/hammer1900/shabgah`.

**Status:** Kotlin/Compose build is green on **ADR 0006 + ADR 0007 + ADR 0008 + ADR 0009 + ADR 0010 + ADR 0011** (plus 2026-12-19 Progress hybrid and basmalah-opener amendments): continuous vertical-scroll reader with natural text reflow, one saved position plus a persistent resume mark (marker highlight only, no status line, gated to Reading mode On; Continue prefers it and never consumes it), a fresh-install tour triggered by the first Continue tap (not by a hidden Reading mode toggle step), visible labelled controls, direct Choose-Juz-to-reader, Display sheet with overlay Dimmer/text size/Script selector (Indo-Pak default, Uthmani selectable) with script-filtered Arabic fonts, persisted Reading mode toggle in the reader top bar (quiet On indicator), in-flow Juz boundary dividers, calm 200ms destination crossfades, Al-Kahf opening at basmalah + 18:1, and the graphite/ivory/celadon palette. **Surah-opening basmalah fix implemented 2026-12-19:** every surah opening (2–114 except 9) in both scripts shows a separate centered unnumbered verified basmalah opener (active font/size, page-top 0 / mid-page 8dp above / 4dp below, divider→opener→body ordering; cards/positions/marks/schema v4 unchanged) and display spacing around ayah markers is tightened without editing verified text or logical offsets; Al-Fatiha 1:1 stays numbered, surah 9 has none and 27:30 stays untouched. Home implements the approved **01 Quiet Index refined** design (celadon chapter-opener Continue card, composed 56dp-min index group, thin shafted arrows, Friday card) with five rows: Choose Juz, Al-Kahf, Progress, Witr (Arabic-only `Witr Qunoot` screen from user-supplied verified text), and **About** opening the `About Shabgah` detail (runtime version line, `How to use` tour replay, `Send feedback` mailto with address never shown in UI, and minimal `Licences` replacing rich credits; long source prose stays in the repo). Progress is the Quiet Ledger: a pure reading report with no utility footer. The offline pipeline (Quranpedia Hafs Nastaliq + KFGQPC Nastaleeq for Indo-Pak; Tanzil Uthmani v1.1 + quran-meta Hafs lists + Noto/Amiri/Scheherazade for Uthmani, 604 page assets per script, licences/checksums/validation) is in place. **65 JVM tests pass**; asset validation passes (including opener census); APK has no INTERNET. State schema v4. **0.1.0 release gates passed 2026-12-19** (emulator smokes API 26/33/35/36, layout canaries, seeded schema v1–v4/corrupt/newer fixtures, phone release smoke, dimmer/marker/feedback checks; screenshots in [`docs/images/`](docs/images/) and record in [`docs/releases/v0.1.0.md`](docs/releases/v0.1.0.md)); no TalkBack pass is required and no accessibility claim is made. **Released 2026-12-19 as `v0.1.0`** ([GitHub release](https://github.com/hammer1900/shabgah/releases/tag/v0.1.0)); Orion submission is filed by the owner from the Orion Store client (payload at `docs/releases/orion-v0.1.0.json`). Remaining later: Uthmani crispness pass; Duas index waits for more verified duas. Current state, decisions and next steps: [`docs/state.md`](docs/state.md).

## What it will do (V1)

- Home with one dominant **Continue** action, five clear rows (Choose Juz, Al-Kahf, Progress, Witr, About), and a Friday-only Al-Kahf card.
- An immersive continuous vertical-scroll reader with naturally reflowed Arabic text, one saved position, separate verified surah-opening basmalah openers (2–114 except 9) and tightened ayah-marker spacing. No hidden gestures or Preview mode.
- Choose Juz opens directly for reading; page/Juz accounting stays page-based without crediting skipped pages.
- **Witr Qunoot** one tap from Home (`Witr` row), Arabic only; a small Duas index waits until more texts are verified.
- **Surah Al-Kahf** as a separate reading track, surfaced on Fridays.
- Tonight's pages and ayat, completed Juz, a 7-night average including zero nights, and an optional 30- or 60-night khatm plan with a projected finish.
- A Display sheet with an overlay Dimmer (dims content relative to live phone brightness), adjustable text size, and a Script selector (Indo-Pak default / Uthmani) with licensed Arabic fonts. Reading mode toggles in the reader top bar between `Home` and `Display`.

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
- [`docs/design/progress-variants/README.md`](docs/design/progress-variants/README.md) — Progress Quiet Ledger hybrid design record (implemented 2026-12-19)
- [`docs/adr/0001-single-purpose-night-quran-reader.md`](docs/adr/0001-single-purpose-night-quran-reader.md)
- [`docs/adr/0004-offline-mushaf-data-and-generated-layout.md`](docs/adr/0004-offline-mushaf-data-and-generated-layout.md)
- [`docs/adr/0006-continuous-reader-and-revised-visual-system.md`](docs/adr/0006-continuous-reader-and-revised-visual-system.md)
- [`docs/adr/0007-dual-script-indo-pak-default.md`](docs/adr/0007-dual-script-indo-pak-default.md)
- [`docs/adr/0008-reading-mode-end-mark-juz-cue.md`](docs/adr/0008-reading-mode-end-mark-juz-cue.md)
- [`docs/adr/0009-reader-polish-and-witr-qunoot.md`](docs/adr/0009-reader-polish-and-witr-qunoot.md)
- [`docs/adr/0010-persistent-resume-mark-licences-feedback.md`](docs/adr/0010-persistent-resume-mark-licences-feedback.md)
- [`docs/adr/0011-contextual-reading-mode-tour.md`](docs/adr/0011-contextual-reading-mode-tour.md)

Screenshots: [`docs/images/`](docs/images/). Licence: TBD.

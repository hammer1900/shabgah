# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

A Pakistani Muslim who reads Arabic script without translation or transliteration while praying. He prays Tahajjud nightly in a dark room, reads Witr qunut from an image today, reads Surah Al-Kahf on Fridays, and wants to finish the Quran in 30 or 60 nights. The app is used one-handed in the dark, often just after waking, so every control must be legible, reachable and calm at low brightness.

## Product Purpose

Shabgah is an offline Android Quran reader for one moment: reciting during Tahajjud in a dark room, then reading the Witr dua. Arabic only, with one dominant Continue action, one saved reading position in continuous vertical scrolling, quiet progress, an optional 30- or 60-night khatm plan, Al-Kahf on Fridays, and a small Duas index when verified texts are available. Success means the Arabic is the hero, the next action is obvious, progress is recorded without judgement, and the app works with no network, account or distraction.

## Positioning

A single-purpose night reader: true-black OLED ground, naturally reflowed Arabic in verified Indo-Pak (default) or Uthmani script, one saved position, progress reported and never gamified, and an explicit offline/licence-clean data pipeline. It is not a general Quran app, not a translation/tafsir/audio product, and not a habit tracker.

## Operating Context

- Used in a dark room during Tahajjud and Witr; the user's own Dimmer is the only thing allowed to lower effective contrast.
- Device: Android 13 phone, 1080x2460 @ 480dpi (TECNO Spark 20 Pro) is the reference hardware; minSdk 26, compile/target SDK 36.
- Four destinations: Home, Reader (Quran and Al-Kahf), Choose Juz, Progress; Sources & credits is a detail screen from Progress.
- Night boundary runs local noon to next local noon keyed by the evening's LocalDate; Friday uses device local date at render.
- Reference sample data and counting rules are recorded in docs/design.md and docs/adr/0006; canonical demo figures (Juz 4 page 9 of 20; tonight 8 pages / 62 ayat; 30-night plan Night 12 of 30) must be used for fixtures.

## Capabilities and Constraints

- Arabic only: no translation, transliteration, tafsir, audio, tajweed colouring, word-by-word, share cards or invented religious text. Qur'an/hadith/dua text comes only from verified sourced assets and the user checks it.
- Offline and on-device only: no account, cloud, ads, network permission, analytics, notifications, location or prayer times.
- No gamification: no streaks, badges, red missed-night marks, leaderboards, praise copy or competition. Progress reports; it never judges.
- Clutter budget: every element must be touched in the act of praying; extras live on separate screens the user deliberately opens.
- Navigation: Home button always goes Home; system back mirrors the visible back control; no mandatory end-of-session summary; Choose Juz opens that Juz directly in the reader.
- Reading model: continuous vertical scrolling with native drag/fling and natural text reflow; no horizontal swipe page turns, hidden tap zones, carets, Preview mode, Place-vs-View split or forced page-flip animation. One saved position; forward scrolling past a page end credits that page and its ayat atomically toward tonight and the 604-page cycle set; backward scrolling removes nothing.
- Reading mode (persisted, default Off) and end-of-reading mark (ADR 0008): ON accepts one-finger drag/tap and ayah-marker long-press, suppresses inertial fling and rolls back long swipes/flings beyond 30% viewport or 1000 dp/s with `Long swipe ignored`; OFF is unchanged native scroll with no notices. Long-press an ayah marker to mark `Ends here` (nearest-marker snap, accent/weight/underline, auto Off, credits nothing); Continue resumes that ayah start in the active script and consumes the mark. Juz starts show static in-flow `Juz N` hairline dividers (including four mid-page splits) without editing Quran text; state schema v4.
- Display panel: bottom sheet opened by a labelled Display control with Done/back/scrim close; relative Dimmer (100% = system brightness, dims to ~10%, never brighter, restored on leaving, not persisted); text size 20–44sp persisted globally; Script selector (Indo-Pak default / Uthmani) and script-filtered Arabic fonts; no colour picker or settings screen.
- Khatm: all 604 unique pages shows a calm Khatm complete state with Start a new cycle once per cycle; page 604 with gaps is a calm no-op. Al-Kahf is its own 12-page track (pages 293–304), excluded from Quran totals, plan and khatm.
- Current version 0.1.0 unreleased; signing key, release channels and licence undecided; never generate/replace keys or push/submit without consent.
- Built with Kotlin 2.2.20, Jetpack Compose (BOM 2026.01.01), AGP 8.13.2, single :app module + pure-Kotlin domain. Green check: `./gradlew --no-daemon testDebugUnitTest assembleDebug` (44 JVM tests).

## Brand Commitments

- Name: Shabgah (Urdu/Persian: place of the night; Urdu شب گاہ). Locked; do not put "Tahajjud" or the package id in product UI. Sole approved exception (2026-12-22): the static prayer ask on About Shabgah.
- Final launcher icon (Concept 3, approved 2026-12-16): ivory page-form "crescent made from a page" mark on a #090909 night tile; source in docs/brand/.
- Existing design locks confirmed binding for this pass: calm, uncluttered, Arabic-is-the-ornament character; no religious clichés (mosque, lantern, beads, arabesque, geometric patterns, gold foil, fake calligraphy); graphite/ivory/celadon palette with true OLED black ground; Literata titles/numerals + Source Sans 3 UI; weights 400/600; sentence case; no gradients, glass, neumorphism, shadows, emoji, decorative dots, card grids, violet or gold.
- Voice: quiet, plain, factual English chrome; no praise, shaming or motivational copy.
- Governing records: docs/design.md, docs/adr/0006-continuous-reader-and-revised-visual-system.md, docs/adr/0007-dual-script-indo-pak-default.md, docs/state.md, GLOSSARY.md.

## Evidence on Hand

- Verified Quran page assets for both scripts under app/src/main/assets/quran/{indopak,uthmani}/pages/, manifest schema 2, bundled licences under assets/licenses/.
- Bundled fonts: kfgqpc_nastaleeq.otf (Indo-Pak default), uthmanic_hafs (Uthmani default), scheherazade_new (Uthmani), literata + source_sans_3 (UI) under app/src/main/res/font/.
- Real reference device connected via adb (TECNO Spark 20 Pro, Android 13); emulator AVDs cs30/cs35 exist (screenshots from ATD images are black).
- 29 JVM tests and offline asset validator; no user testimonials, analytics or other invented evidence exist.

## Product Principles

1. The Arabic text is the only ornament; chrome is quiet, legible and out of the way.
2. One obvious next action per screen, with visible labelled controls and predictable navigation.
3. Progress records what was read; it never judges, gamifies or nags.
4. Everything works offline, in the dark, on a phone held in one hand.
5. Verified sources only: never generate, invent or silently alter religious text or metrics.

## Accessibility & Inclusion

- Minimum 48dp touch targets, at least 8dp gaps, visible pressed states and accessible names/roles; selected states never rely on colour alone.
- Text contrasts at least 4.5:1 on their surface; control outlines at least 3:1; only the user's Dimmer may lower effective brightness in the reader.
- Reduced motion respected; no motion stalls; safe areas/insets respected; system font scale and landscape supported.

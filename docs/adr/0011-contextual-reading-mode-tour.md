# Contextual hands-on Reading mode tour

Date: 2026-12-18

The owner rejected adding persistent status-slot hints, changed notices or
expanded Display captions because they would clutter the calm approved UI.
The request instead: a one-time hands-on tutorial like common apps ("press
this button, look what it does") that teaches Reading mode's intentional
gesture limits, automatic Reading-mode Off after marking a verse, and that
scrolling without any marker still saves Continue's place. Two grills (Qwen
domain/UX/scope and DeepSeek build/Android mechanics) attacked the proposal;
the hits below were reconciled against the repo before implementation.

## Decisions

### Trigger and placement

- **No cold-start auto tour and no permanent UI hints.** The tour starts only
  on the first Reading mode `On` toggle in the **main Quran reader** on a
  fresh install (no existing state blob). Al-Kahf and Witr never auto-trigger;
  a first On in Al-Kahf defers to the next main-reader On. Installations that
  already have an AppState blob are treated as seen, so existing/pre-release
  installs are not auto-toured.
- **Four short cards** anchored to the real reader, with `Skip` and
  `Next`/`Done` always available, 48dp targets, no timers, no forced gesture,
  no pulse/confetti. Back = Skip. The real status slot notices remain live.
  1. Cutout on reader content: `Reading mode is on. No fling, and long swipes
     are ignored — on purpose. Try a short drag.`
  2. Cutout on reader content: `Press and hold an ayah number to mark where
     you'll resume.` Long-pressing a marker while in this step also advances to
     step 3 automatically.
  3. Cutout on the real Reading mode toggle: `Marking a verse turns Reading
     mode off automatically.`
  4. Full quiet scrim, final card: `Practice only — your place and mark are
     unchanged. Without a mark, Continue opens your last saved place. A mark
     pins Continue to that ayah until you replace or clear it.` (`Done`)
- A quiet `How to use` row was added in Progress above `Send feedback` to
  replay the tour at any time. Normal Home/Reader chrome is visually unchanged.

### Practice-only state and persistence

- The tour runs on the real ReaderRoute but **does not persist practice state**
  while active: `persist` updates only the in-memory `stateRef`. The repository
  state blob stays untouched, so a demo mark, scroll, reading-mode toggle or
  step completion never reaches DataStore. On Skip/Done/Back, the pre-tour
  snapshot is restored in memory and the reader scrolls back to its saved
  place; no counting (`advanceReading`) happens during the tour. Process death
  or rotation mid-tour loses the overlay but cannot leak tutorial state.
- The seen flag is a separate DataStore boolean (`tour_seen_v1`), not a state
  schema bump. It is written at tour start so Skip/Back/crash cannot replay
  the tour. Fresh installs default unseen; existing state blobs default seen.
  Schema stays **v4**.
- Overlay: four consuming scrim boxes around a rectangular cutout so touches
  in the cutout reach the real control; card on `#1E2224` with `#F1EDE5` text
  and `#8FBFAE` action outline, no animation. New files `TourPolicy.kt`,
  `TourOverlay.kt`; `ShabgahRepository` gained `tourSeen`/`markTourSeen`;
  `ReaderRoute` gained tour anchor callbacks and practice-state handling;
  `MainActivity`/`ProgressScreen` wire replay.
- **Not added:** new permissions/dependencies, cold-start intro, permanent
  hints, caption rewrites, per-track tours, TalkBack focus trap suppression
  (manual TalkBack pass remains a TECNO check; card announces via polite live
  region and custom `Mark resume ayah` action exists while Reading mode On).

## Verification

- `./gradlew --no-daemon testDebugUnitTest assembleRelease` green; **54 JVM
  tests** including `TourPolicyTest`; signed release APK 11.2 MB, no INTERNET.
- Emulator (API 33) smoke: fresh install -> Home -> Continue -> first Reading
  mode On showed step 1, Next -> step 2 -> Next -> step 3 (toggle cutout) ->
  Next -> step 4 -> Done restored Reading mode Off and stayed page 1; a second
  Reading mode On did not reopen the tour. TECNO dark-room/manual checks still
  open (short drag in step 1, long-press marker auto-advance + state restore,
  Skip/Back, replay via `How to use`, process death, TalkBack).

**Amended 2026-12-19 (replay via About Shabgah).** The `How to use` replay
entry moved from Progress to `About Shabgah` (Home -> `About` -> `How to use`).
It still opens the main reader with `guideRequested = true` at the saved place
and the reader's Home/back returns Home, never About. Tour trigger, four
cards, practice-only state, `tour_seen_v1` persistence and schema v4 are
unchanged.

**Amended 2026-12-19 (Continue is the trigger).** The owner rejected the first-Reading-mode-On trigger because a new user has no reason to know Reading mode is the entry point. On a fresh unseen install, the first **Continue** tap from Home now opens the main reader directly into the practice tour (tour start forces Reading mode On only in in-memory practice state, as before); a later Reading mode On no longer auto-triggers. `About Shabgah` -> `How to use` replay is unchanged. The four cards, practice-only snapshot restoration, `tour_seen_v1`, and schema v4 are unchanged.

**Amended 2026-12-25 (eight cards; default-On + new reader aids).** Regular Home `Continue` now opens with Reading mode On (open item 17), so card 1 says so. Four teaching cards were added after the mark card, each with Skip/Next (Done on the final card) and the same practice-only snapshot restore: edge progress rail (tick = page boundary, celadon segment = current page, passive), surah picker (tap footer surah name; no skipped pages credited, mark kept), Display sheet (Dimmer, text size, script, Arabic font), and hidden status/navigation bars while reading (swipe from top to peek, restored on exit). Trigger, `tour_seen_v1`, replay via About, and state schema (now v5) are unchanged.

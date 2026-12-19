# Reading mode, end-of-reading mark and Juz boundary cue

Date: 2026-12-16

The 2026-12-16 user feedback log recorded four open reader items: a persisted
reading mode the user can feel on/off, accidental long-swipe/fling protection
only while reading mode is on, an end-of-reading mark on an ayah marker that
resumes at that verse next session, and a clearer calm cue at Juz boundaries.
The items were grilled by Qwen (domain/UX/scope) and DeepSeek (build/Android
mechanics); their hits were reconciled against the repo before this decision.
This ADR amends ADR 0006/0007 where noted and adds no network, permissions,
new screens or new religious text.

**Amended 2026-12-18 (ADR 0010):** the end mark is now a persistent resume
mark (`Starts here · ...`), not a one-shot consumed target: Continue prefers
it without clearing it, it stays visible in both modes until replaced/explicitly
cleared/new cycle, and Choose Juz no longer clears it. See ADR 0010 for the
authoritative current rule.

## Decision

### Reading mode

- Add a persisted global `readingMode` boolean, default **off** (schema v4;
  v1–v3 migrate with `readingMode = false` and `endMark = null`, v3 offsets
  preserved). **Amended 2026-12-17 (ADR 0009):** the toggle is a 48dp labelled
  `Reading mode` control with explicit `On`/`Off` text and Switch semantics
  centred in the reader top bar between `Home` and `Display` (wrapping to a
  second centred row on narrow/large-font layouts); it applies immediately and
  persists. The Display sheet no longer holds the toggle; its quiet caption is
  now `With Reading mode on, long-press an ayah number to mark where you
  stop.` Reading mode applies to the two mushaf tracks only; Witr always uses
  native scroll.
- **Continuous vertical scrolling stays in both modes.** Reading mode does not
  become verse-by-verse pages: ADR 0006's one-container continuous scroll with
  natural reflow remains the reader model; the user's "going verse by verse"
  reasoning is honoured as safer gesture handling, not page-by-page navigation.
- **When ON:** accept one-finger drag and tap, plus the single named exception
  of a long-press on an ayah marker (end mark; gated to On below). **Amended
  2026-12-17 (ADR 0009):** reject a gesture when its maximum dragged distance
  from gesture start exceeds **45% of the scroll viewport height** (exact
  boundary accepted). Velocity is not part of the rule; with inertial fling
  disabled it added nothing and rejected normal quick swipes. Suppress
  inertial fling via a zero-distance FlingBehavior and, after release, roll
  the scroll back to the gesture's start index/offset and show the quiet
  notice `Long swipe ignored`. Additional pointers/pinch are ignored;
  double-tap is two no-op taps. No hidden tap zones, no system back / edge
  gesture / Home / Display interception, and no accessibility-action
  interception. A rejected gesture never completes pages or saves a transient
  position: boundary completion and within-page saves wait until the gesture
  settles and are gated while the gesture guard is active.
- **When OFF:** exact current native drag/fling behavior, zero rejection and
  zero notices. Threshold constants are unit-tested in dp/viewport-fraction
  terms and remain provisional until the TECNO dark-room feel check.
- Reading mode applies to both reader tracks (main Quran and Al-Kahf); its
  toggle is global while each track keeps its own position/anchor/counting
  rules. Witr always uses native vertical scrolling regardless of the global
  toggle and has no rejection/notices (ADR 0009); Duas index remains pending
  verified texts.
- The quiet notice uses a reserved fixed-height 20dp single-line slot directly
  above the footer (never an overlay, never a layout shift), is announced as a
  polite live region, stays for 2.5s independent of reduced motion, and is
  never persisted.

### End-of-reading mark + auto-continue

- Long-press an ayah marker in the reader text **while Reading mode is On**
  (amended 2026-12-17, ADR 0009: creating, moving or clearing a mark requires
  On in both the pointer/accessibility UI and `ReadingEngine.setEndMark`; Off
  long-press is inert and the accessible custom action is only present On).
  The pick is snapped to the nearest ayah marker by the rendered bounding box
  of the marker within a text-size-scaled tolerance; a press beyond tolerance
  does nothing. The long-press recognition is cancelled by drag beyond touch
  slop and never hijacks scrolling.
- Marking is atomic: it stores a canonical `EndMark(track, page, surah, ayah)`
  (script-independent; no raw offset) and switches reading mode off
  automatically. It credits no pages/ayat, changes no nights/plan/khatm state
  and uses jump semantics. If reading mode was on, the status slot briefly says
  `Reading mode off`.
- The marked ayah gets a persistent in-text cue: accent `#8FBFAE` colour,
  SemiBold weight and underline on the marker (weight + underline are
  non-colour indicators). The status slot shows
  `Ends here · <Surah name> <ayah>` while the slot is not showing a transient
  notice. There is no overlay, dialog or extra screen; the status slot is the
  confirmation.
- The end mark is the one-shot Continue target for its track: Home Continue
  (or opening Al-Kahf for an Al-Kahf mark) opens the marked page, resolves the
  marked ayah's start offset in the active script, scrolls there, consumes the
  mark and stores that place. An existing mark set while On remains visible,
  resumable and consumable after the automatic Off (the normal post-mark
  state) and when the user manually toggles Off; toggling Off never clears it.
  Scroll saves do not silently destroy it; turning Reading mode On and
  long-pressing the same marker again clears it (One tap on the top-bar toggle
  now makes this immediate); marking another marker while On moves it; Choose
  Juz/`jumpTo`, and `startNewCycle` clear it; script switching keeps the
  canonical surah/ayah so the target re-resolves in the new script. This amends
  the "one saved position" wording to "one saved reading position plus one
  explicit, one-shot end-of-reading mark": the mark is not an editable second
  bookmark and does not survive consumption. Al-Kahf marks stay excluded from
  main Quran totals.
- A canonical marker needs composed-string positions: `PageText.composePageText`
  now returns marker spans (surah/ayah, start/end UTF-16 ranges and textStart)
  alongside the composed text; saved offsets and `PageAsset.compose()` keep
  their existing meaning. Both scripts' 6,236 markers are covered by JVM tests.
- Accessibility alternative: the reader list exposes a custom accessibility
  action `Mark ending ayah` that marks the marker nearest the current top
  anchor, so marking is not long-press-only; mark state is announced via the
  polite live region.

### Juz boundary cue

- Each of the 30 Juz starts shows a static in-flow divider at the exact start
  of that Juz: centered hairline `#2C3134` with `Juz N` in Source Sans 3
  13/18sp regular `#B0ACA4` (no accent, no animation, non-interactive). It is a
  UI divider, never injected into or editing the verified Quran string.
- 26 Juz begin at a page top and get the divider at the top of that page item.
  Four Juz begin mid-page (Juz 4 on p62 after 3:92 / at 3:93; Juz 7 on p121
  after 5:81 / at 5:82; Juz 11 on p201 after 9:92 / at 9:93; Juz 26 on p502
  after 45:37 / at 46:1): those pages are rendered as two text segments at the
  exact ayah boundary with the same divider between them. Segment rendering
  keeps global composed-character offsets and the existing line/page
  accounting; the footer still updates quietly and pages 62/121/201/502 still
  belong to the later Juz for page facts. Choose Juz still lands at the page
  top, with the divider below as the cue.
- The four boundary ayah coordinates live in `JuzPages.midPageStarts` and are
  validated against both scripts' assets by JVM tests.

## Consequences / rejected alternatives

- **Fling-suppression-only** (DeepSeek's cheapest slice) was kept for inertia
  but not enough alone: the user asked for sudden long swipes to be rejected,
  so post-drag rollback with settlement gating implements rejection without a
  custom scroll container. It is observable only after release; thresholds stay
  provisional until felt on the TECNO.
- **Verse-by-verse navigation** in reading mode was rejected: it contradicts
  ADR 0006's single continuous scroll and has no locked product decision.
- **Footer-only Juz cue** was rejected because the user said the footer-only
  change was not clear enough; **injecting English into the composed Quran
  string** was rejected to preserve verified text and offsets, hence split
  segments with global offset mapping.
- **Overlay toast/Snackbar** was rejected for layout-shift/no-overlay rules;
  the reserved status slot keeps a fixed 20dp footprint in both tracks.
- **Schema:** `AppState.SCHEMA_VERSION = 4`, adding `readingMode` and `endMark`;
  manual JSON codec keeps atomic whole-blob writes, corrupt backup and
  newer-version refusal.

**Amended 2026-12-19:** the persistent resume mark keeps its in-text marker highlight (accent + SemiBold + underline in both modes) and Continue preference, but no `Starts here` status line is shown; the status slot is for transient notices only.

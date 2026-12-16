# Multi-screen fitted pages, adjustable text size and a content anchor

> **Superseded by ADR 0006 (2026-12-15).** Multi-screen fitted pages, logical
> slot anchors, Preview/Start reading here/Return to my place, and the single
> fixed font lock are removed. The reader now uses continuous vertical
> scrolling with naturally reflowed text, one saved position, and selectable
> licensed Arabic fonts. Page-based Juz ranges, Al-Kahf exclusion, khatm latch
> and offline data/licence facts remain. This ADR is kept as history.

The first foundation grill assumed one fitted 15-line Madani page per screen.
Measurement on the test phone (TECNO Spark 20 Pro, 1080x2460 @480dpi) showed
that at 30sp (the user's AlQalam reference) page 62 needs about 22-24 wrapped
lines, the 604-page average about 22-23 and the maximum about 28-30. One page
per screen would force roughly 18-20sp. The product is both personal and
general, so text size must be adjustable while font face and colour stay fixed.
This ADR records the second-grill reconciliation (2026-12-15) that replaces the
one-screen-per-page model.

## Decision

### Layout and measurement

- The asset layout is generated from Tanzil text + `quran-meta` boundaries into
  at most 15 logical line slots per page (ADR 0004). Logical slots are
  size-independent content units.
- At render time the whole page is measured once as one Compose
  `TextLayoutResult` in the actual page rectangle, RTL, with the fixed mushaf
  font/style. A page may occupy **1-3 fitted screens** as the expected range at
  the reference viewport with system font scale 1.0. On a smaller window,
  landscape, larger system font scale or maximum user size it may take more
  than three screens: the split model allows N screens. Text is never edited,
  dropped or shrunk to force a screen count. A page that cannot fit even one
  complete line fails closed (no counting, Place preserved).
- Screens are contiguous ranges of whole wrapped visual lines of that one
  layout. No line is split, duplicated or lost. Screen breaks fall between
  real line boundaries; the last line's bottom must fit inside the page
  rectangle. Drawing a window of the one layout preserves Arabic shaping.
- The layout cache key includes page id, effective text size in px (including
  system font scale), page-rect width/height in px, font family/version,
  layout direction and stable insets-derived geometry. It is invalidated on
  rotation, display-size, font-size or stable-inset change. Transient
  system-bar reveals do not re-split the page. We do not precompute pixel
  splits at build time.
- System `fontScale` is respected for both chrome and mushaf text; the single
  in-reader size control remains authoritative for the chosen sp value.
  `BoxWithConstraints` may supply constraints; fixed logical-line-group
  splitting and scale-to-fit are rejected because large sizes wrap logical
  slots and scale-to-fit defeats adjustable size.

### Place anchor and re-splitting

- **Place is page + content anchor**: a stored logical line-slot index within
  the page (0-based). The rendered screen index/segment is a derived, transient
  index, never persisted as Place. This changes the earlier "page + segment"
  shorthand; ADR 0002 and GLOSSARY are amended accordingly.
- An anchor rounds to the start of the logical slot containing the first
  visible line, always backward, never forward past unseen text. Re-splitting
  picks the earlier segment as the deterministic tie-break when a logical slot's
  wrapped lines cross a screen boundary, and re-opens at the segment containing
  the anchor. At most one logical slot of re-read is accepted and invisible.
  A missing anchor after a data migration falls back to page slot 0.
- Text-size change, system font-scale change, rotation, window/display-size
  change and stable-inset change are layout-only events: they preserve the
  anchor, never move Place, never count, complete a page, fire a Juz banner or
  trigger Khatm. A size change writes only the global size preference; it
  re-splits the current View (main or Al-Kahf) and in Preview re-splits only the
  previewed page while Place stays untouched. Both saved anchors derive their
  segments on next open.
- Measurement is a platform responsibility: the platform produces the split
  result (screen count, per-screen first visible line/anchor, is-final flag);
  the pure-Kotlin domain consumes it and owns every Place, Preview, counting,
  Juz and Khatm decision. The renderer never counts.

### Screen turns, Reading and Preview

- Rendering is one full-page mushaf layout; no free scrolling, no pager, no
  scroll state. Turns are discrete via tap zones and carets. Left side and
  left caret turn forward; right side and right caret turn back; centre is
  neutral. System gesture insets are excluded from tap zones; no gesture
  exclusion is requested; motion respects reduced motion / animator scale.
- Reading forward turn from a non-final screen advances View **and** Place to
  the next screen's content anchor; it does not complete the page and counts
  nothing. Reading forward turn from the final screen completes the page and
  moves Place to the next page slot 0; Juz/Khatm rules then apply. Footer page
  items ("Juz 4", "Page 9 of 20", "11 pages left") describe the page and stay
  unchanged across its screens; no segment indicator is added. The ribbon is
  page-granular: it moves only when Place's page changes (page completion or
  Start reading here), never on segment advances; it resets on a boundary turn
  and re-labels silently on relocation. Carets and accessibility labels use
  next/previous *screen* semantics; visible glyphs stay carets.
- Any backward turn from Reading, including from screen 2 to screen 1 of the
  same page, is viewing and opens Preview mode. When a Preview turn lands
  exactly on the Place anchor, mode returns to Reading automatically (Place was
  never moved); otherwise the two explicit actions are the only exits.
- Preview turns freely across screens, pages and Juz boundaries; they never
  move Place, never count, never fire the Juz transition banner and never
  complete a Juz or Khatm. Forward at page 604's final screen and backward at
  page 1 slot 0 are no-ops in both modes (with the locked plain end-of-track
  state for Al-Kahf after its page 304 final screen).
- "Start reading here" moves Place to the exact viewed page + content anchor
  and enters Reading. It completes nothing, counts nothing and fires no Juz
  banner, even across a boundary; footer/ribbon re-label to the new page/Juz.
  "Return to my place" restores the exact Place anchor in Reading.
- Preview banner copy stays page-level only (no segment numbers): locked
  wording `Previewing Juz 5, Page 1 of 20` / `Your place: Juz 4, Page 9 of 20`
  with `Return to my place` and `Start reading here`. The Preview banner keeps
  its locked place above the page and the page fits remaining height; Place is
  a page+anchor so Preview and Reading screen splits may differ without moving
  Place. The Juz transition banner lives in the existing bottom band, swapping
  the quiet items while carets/ribbon stay, so it never resizes the page or
  overlays text.
- System back / Home from Reading returns Home with Place preserved; from a
  backward-look Preview, back returns to Reading at the exact Place anchor;
  from a Choose-Juz/Progress Preview it returns to the source screen; Home
  always goes Home. A display panel closes first on back.
- Playback/reading is never inferred from scroll speed or dwell time.

### Counting, night, khatm and edges

- A page is completed only by a forward turn from its final screen in Reading.
  Closing mid-page counts nothing for that page. Ayat count atomically with
  page completion: all ayah end markers on the completed page count then;
  segment advances count nothing. This amends the earlier "when passed"
  shorthand and keeps the canonical pages 62-69 = 62 ayat sample.
- Tonight pages and ayat count every Reading page completion (re-reads count
  toward tonight, as locked in `docs/state.md`), while the cycle completed set
  counts unique pages out of 604 (a 604-bit set). Re-completing an already
  counted page advances Place and may re-fire the Juz crossing banner, but adds
  no duplicate to the cycle set.
- The Juz crossing banner fires only on the Reading forward turn from the last
  assigned page's final screen to the next Juz's first page screen 0 (shared
  pages stay assigned to the later Juz). Copy stays verbatim `Juz N complete` /
  `Juz N+1 begins`; it is a crossing announcement, not a completeness audit
  even if pages were skipped earlier. The bottom band/ribbon reset on that
  boundary. Segment turns inside a shared page never fire it.
- Khatm fires only on the forward turn leaving the final screen of whichever
  page completes the 604-bit set, once per cycle via a persisted latch; the
  completing page counts into tonight first. "Start a new cycle" atomically
  resets Place to page 1 slot 0, clears the completed set and latch, keeps
  nightly history and ends the active plan. With gaps, the forward turn at page
  604's final screen is a calm no-op; gaps are filled via Preview + Start
  reading here.
- Night key is computed at each completion event from injected `Clock`/`ZoneId`
  using local noon to next local noon keyed by the evening's `LocalDate`. A
  session spanning noon splits counts by completion time. Friday uses device
  local date at render time.
- End-of-session summary appears only on explicit exit from the main reader to
  Home (system back or Home), not on process death, mid-session, or after
  Al-Kahf. It reports tonight's pages/ayat and Juz status, calm facts only.
  Night values already include re-reads per the locked rule.

### Al-Kahf, Witr and Display panel

- Al-Kahf keeps its own page + content anchor with the same re-split, Preview
  and resume rules. Backward at page 293 screen 0 is a no-op; forward from page
  304's final screen shows the locked plain end-of-track state (calm, no
  counts, no celebration), not a wrap. Track completions never touch the main
  bitset, tonight, averages or plan; exiting goes Home quietly without the
  main-reader summary. Display panel is available; Witr is not.
- Witr opened from the reader stays in the same reader session/window: window
  brightness, dimmer value, exact View (page + anchor + mode + Preview banner
  state) and screen-awake persist; back pops to that exact state with the
  panel closed. "Leaving the reader" means exiting to Home, which restores
  normal brightness and wakes system bars; dimmer is session-transient and not
  persisted. Global text size applies to the dua; dua overflow scrolls
  vertically on the dua screen only, with no added controls. Process death
  drops to Home.
- The in-reader brightness/text-size control is one compact raised **Display**
  panel opened by the top-band sun icon: unchanged brightness row (label
  `Dimmer`, dim sun, warm slider, bright sun) plus one text-size row and
  `Done`. It is never a sheet; window-level brightness returns to normal on
  leaving the reader. Size applies once on slider release/Done (one re-split,
  one preference write); tap zones are inert while open. Persistent chrome
  never overlays the page; this user-invoked transient panel may overlay the
  lower page while open and the page layout geometry stays frozen. No
  font/colour controls and no settings screen. The global size is one persisted
  sp value with an exact bounded range/default/step to be locked by the
  dark-room device test on the TECNO (provisional default 30sp; no font lock
  yet).
- Missing or corrupt page assets or failed layout fail closed: preserve Place,
  suppress counting, Juz banners and Khatm; no "helpful" error panel.
- Layout uses one full page layout per page and caches only the current (and
  optionally adjacent) page; never measures all 604 pages at startup and keeps
  asset/font I/O off the main thread.

### Persistence and schema

- Preferences DataStore holds one versioned JSON state blob. Schema v1 is
  created fresh; unknown newer versions are never overwritten; a corrupt parse
  is non-destructive (preserve raw value / backup before any reset, fail closed)
  rather than silently clobbering user state.
- v1 fields: schemaVersion, Place (page + slot anchor), Al-Kahf place (page
  index within 293-304 + slot anchor), completed pages bitset (604 bits),
  cycle/nightly history, plan state, Khatm latch, text size sp. Reading/Preview
  mode is transient. Every Reading forward turn writes Place atomically with
  any page/ayah/night/Juz/Khatm changes in one DataStore edit, off the main
  thread, application-scoped; Preview turns, backward views and re-splits write
  no Place. Fresh-install migration of any page-only Place maps to slot 0.

## Consequences

- The reader can honour eye comfort at 30sp or larger without pretending a
  standard page is one screen, while page/Juz/khatm counting remains page-based
  and the Place anchor never depends on font size, rotation or insets.
- Domain purity stays intact: platform measurement yields split descriptors;
  pure domain owns state transitions and is tested with fake splits and fake
  clock/zone. Instrumented checks cover real `TextMeasurer` partition
  invariants on the worst page/minimum viewport/maximum size and font loading.
- JVM tests must cover non-final advance without counting, final-screen
  completion, Preview scoping and auto-resume, Start reading here exact anchor,
  re-split anchor remap (3->1, 1->3, mid-slot, rotation/kill restore), Khatm
  with gaps, all four shared-page boundaries, Al-Kahf isolation and noon
  night-key rollover.
- A hard 1-3-screen cap, ignoring system fontScale, gating in-page backward as
  Reading-view-without-Preview, redefining tonight as unique-per-night, and
  making the Preview banner shrink the page geometry were considered during the
  second grill and overruled where they conflicted with locked wording or
  accessibility; see `docs/state.md` reconciliation.

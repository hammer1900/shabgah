# Reader polish and Witr Qunoot after device feedback

Date: 2026-12-17

Seven logged items from the 2026-12-16/17 device feedback were grilled by Qwen
(domain/UX/scope) and DeepSeek (build/Android mechanics), then reconciled
against the repository before implementation:

1. calmer destination transitions;
2. Reading mode toggle moved out of Display into the reader top bar;
3. end-of-reading mark gated to Reading mode On;
4. long-swipe rejection tuned;
5. Dimmer fixed under adaptive brightness;
6. Al-Kahf begins at basmalah + 18:1, not the Al-Isra tail on page 293;
7. Witr Qunoot implemented from the user's verified Arabic text.

**Amended 2026-12-18 (ADR 0010):** end-mark persistence/Continue semantics,
Reading mode On toggle styling, the minimal Licences screen (replacing the
rich Sources & credits screen), and the Send feedback mailto row are now
governed by ADR 0010.

This ADR amends ADR 0001, 0006, 0007 and 0008 where noted. Schema stays **v4**;
no permission, network, account or new religious text beyond the user-supplied
Witr Qunoot is added.

## Decisions

### 1. Destination transitions (MainActivity)

- User-initiated destination changes use a 200 ms opacity-only `Crossfade`
  (no slide, scale, parallax or content animation). The duration is chosen by
  pure `MotionPolicy.transitionDurationMillis(animatorScale)`; animator scale
  0 (reduced motion / animations off) makes the switch instant. Initial
  composition after launch or process death does not animate.
- System bars and `FLAG_KEEP_SCREEN_ON` are owned once in `MainActivity`, not
  per `ReaderRoute`: bars are hidden immediately on entering a reader track,
  held through the exit crossfade and restored after the transition; the flag
  is also held on the Witr screen (screen stays awake while reciting the dua).
  This avoids an exiting reader restoring bars/flags after a newer reader has
  taken over.
- No transition is added to in-reader scroll, script switching or opening the
  Display sheet. Re-entrant taps, TalkBack focus landing and predictive back
  remain verified manually on device.

### 2. Reading mode toggle in the reader top bar

- The reader top bar is now `Home` (left), a centred `Reading mode` toggle
  (`On`/`Off` text, Switch role/state, 48dp target, celadon accent only as a
  secondary selection cue), and `Display` (right). On narrow/large-font
  layouts the toggle moves to a second centred row rather than clipping.
- The toggle is removed from the Display sheet; the sheet keeps a quiet
  caption: `With Reading mode on, long-press an ayah number to mark where you
  stop.` Dimmer, text size, Script, Arabic font and Done stay in the sheet.
- Reading mode applies to the two mushaf reader tracks only. Witr always uses
  native vertical scrolling with no long-swipe guard or notices, so a mode-On
  user cannot be trapped on the dua.
- The value stays persisted global `readingMode` (schema v4 unchanged).

### 3. End-of-reading mark only while Reading mode is On

- Creating, moving or clearing a mark requires `readingMode == true` in the
  engine (`ReadingEngine.setEndMark` is a no-op when Off) and in the UI:
  marker long-press pointers are not installed while Off, and the accessible
  custom action `Mark ending ayah` exists only while On. The Display caption
  above teaches the gate.
- An existing mark remains visible (`Ends here · <Surah> <ayah>`), resumable
  and consumable while Off. Setting a mark still auto-turns Reading mode Off;
  that is the normal post-mark state, so toggling Off never clears the mark.
  To clear or move a mark, turn Reading mode On with the one-tap top-bar
  toggle (the marker is already on screen) and long-press it again; Choose Juz
  and new cycle keep their existing clear paths.
- The auto-off behaviour is kept (overruling the alternative of dropping it).

### 4. Long-swipe rejection tuned

- With inertial fling already disabled in Reading mode, velocity adds nothing
  to a distance guard and made ordinary quick swipes fail. The rule is now
  distance-only: reject when maximum drag from gesture start exceeds **45% of
  the scroll viewport height** (`ReadingGesturePolicy`, boundary accepted).
  Velocity constant and tracker are deleted.
- No-fling, rollback to gesture start, the `Long swipe ignored` fixed status
  slot (polite live region, 2.5 s, not persisted) and save gating are kept.
  The threshold remains provisional for the TECNO dark-room feel check.

### 5. Dimmer: draw-only overlay, relative to live system brightness

- The old relative-brightness calculation read the manual
  `Settings.System.SCREEN_BRIGHTNESS` value when the sheet opened and wrote an
  absolute window `screenBrightness` below 100%. Under adaptive brightness the
  actual panel brightness could be far lower, so the first step below 100%
  jumped brighter while 100% returned to adaptive minimum.
- The reader now never reads brightness settings and never changes window or
  system brightness. Dimmer draws a pure-black overlay over reader content
  (above text, top bar, footer, dividers and status slot; **below the Display
  sheet and its scrim** so the slider stays legible). `DimmerPolicy` maps
  100% -> 0 alpha and the 10% minimum -> 90% black; the overlay is draw-only,
  has no semantics and never consumes pointers. The slider updates state read
  in the draw phase, so dragging does not recompose the reader route.
- Contract: 100% equals whatever the phone's own brightness/adaptive setting
  is doing right now; the slider only darkens content, never brightens, and
  resets when leaving the reader (not persisted). On an LCD phone the panel
  backlight floor remains (content dims, backlight does not); this limitation
  is accepted and checked in the dark-room TECNO pass. Transient system bars
  shown by a swipe remain undimmed.
- Dimmer stays reader-scoped; Witr and Home use normal phone brightness as
  before (extending an invisible inherited dimmer to the control-less Witr
  screen was considered and overruled as a trap; revisit if the user asks).

### 6. Al-Kahf opening on shared page 293

- In both scripts Madani page 293 starts with the end of Al-Isra
  (17:105-111), then the basmalah inline, then Al-Kahf 18:1 at
  `clipStart = 941` (Indo-Pak) / `956` (Uthmani) in the composed page string.
  The Al-Kahf track's fresh place `Place(293, 0)` therefore opened on
  Al-Isra.
- **Al-Kahf track only:** page 293 renders the verified basmalah (from page-1
  `PageAsset.basmalah()` of the active script, centered) as an opener, then
  the composed page text from 18:1 onward (`alKahfPageOpening`); the Al-Isra
  tail and inline basmalah are excluded from this view. Main Quran track
  page 293 is unchanged (still full page with 17:105-111 and inline basmalah).
  Page 293 remains page 1 of 12; page 304 is verified pure Al-Kahf 18:98-110;
  the Juz 16 divider on page 302 is preserved.
- Persisted `alKahfPlace` offsets stay full-page UTF-16 offsets forever; no
  schema bump or offset re-basing migration. Reads clamp any offset below
  `clipStart` up to `clipStart`, and writes from the clipped view store
  full-page coordinates (`clipStart`-or-later). Render-time offset mapping
  accounts for the opener height so restored/resumed lines land correctly.
  Fresh `Place(293, 0)` and script-switch zeroing both land on the opener via
  the same clamp. Script switch still keeps the current page and zeroes both
  offsets (page 293 -> opener; any other Al-Kahf page -> its top).
- Canonical Al-Kahf-track end marks left on the clipped 17:xxx region are
  normalized to `18:1` at decode (`AlKahfEngine.normalizeEndMark`), with no
  schema bump. Existing main-track end marks are untouched.

**Amended 2026-12-19 (generic surah opener pipeline replaces Al-Kahf special
extractor).** `alKahfPageOpening`/`AlKahfPageOpening.kt` is retired; the
generic `PagePresentation.kt` handles both tracks and every surah opening.
On the Al-Kahf track, p293 keeps `clipStart` at the logical 18:1 body start
(after the verified prefix + separator), drops the Al-Isra tail/prefix and
renders the opener first followed by 18:1 onward; offsets at/below `clipStart`
still restore to the opener top, so fresh `Place(293, 0)` and script-switch
zeroing land on the opener. Writes/resume store logical offsets (ayah-1 mark
`textStart` prefix-inclusive; restore anchors opener top), and
`AlKahfEngine.normalizeEndMark` stays unchanged. Main Quran track page 293 is
no longer inline: it renders Al-Isra 17:105–111 tail → centered opener →
Al-Kahf 18:1 body, with logical offsets intact. Al-Kahf pages 294–304 match
the main track (no clip). Page 293 remains page 1 of 12, page 304 stays pure
18:98–110 and the Juz 16 divider on 302 is preserved. No count/schema changes.

### 7. Witr Qunoot

- Home gets the approved fourth 64dp index row `Witr` with a neutral page
  outline icon (`PageIcon`) below Progress; the four-row spacious rhythm from
  the approved growth check is applied. Because only one dua is verified, the
  label is `Witr` (not `Duas`) and the Duas index is deferred until a second
  dua is verified; the Friday card + four rows scroll as one column when
  needed.
- The Witr screen is title `Witr Qunoot` + Arabic + back to Home (system back
  mirrors it), Arabic only. It uses the active mushaf font family and
  persisted global text size, explicit RTL direction, vertical scroll starting
  at the top, no dimmer/Display sheet/reading-mode guard, and stays awake.
- The canonical Arabic text supplied by the user (2026-12-17) is stored
  codepoint-for-codepoint in pure domain `WitrText.QUNOOT`: Arabic comma
  U+060C between clauses, final ASCII period, no bidi marks, tatweel or extra
  whitespace. No translation, transliteration, source lines, Urdu column or
  image ships. Glyph coverage of the comma/period in the active fonts is a
  manual TECNO check.
- Entry is Home-only. README's and ADR 0001's "one tap from reader" wording is
  amended: there is no extra top-bar control on the reader; Witr is one tap
  from Home.
- The user's reference scan (which includes an Urdu translation column) is
  not committed to this public repository; provenance (date, 552x726 JPEG,
  sha256 `90237bf58fa8c3100572187c9fff6e19bc817f171947dc68febf6fdfa43752c3`)
  is recorded in `docs/state.md` only.

## Deliberately left out / deferred

- No schema bump, no migration for Al-Kahf offsets, no end-mark clearing while
  Off, no inherited dimmer on Witr, no Display panel or reading-mode guard on
  Witr, no Duas index until more texts are verified, no instrumentation test
  suite (pure domain policies are JVM-tested; visual/gesture/TalkBack checks
  are a short manual TECNO checklist), and no distribution/licence decision
  (F-Droid asset-licence review remains open, not a release blocker now).
- No top-bar growth beyond `Home`, `Reading mode`, `Display`.

# Continuous reader, visible controls and a revised visual system

Date: 2026-12-15

The first on-device reader build failed in use. The model in ADR 0002 / ADR
0005 was hard to discover and hard to trust: there were no swipe handlers and
turns were instant page jumps; invisible left/right tap zones and small carets
were the only controls; going back opened a separate Preview mode with
`Return to my place` / `Start reading here`; Choose Juz also opened Preview;
the reader's `Home` button opened the Tonight summary instead of Home; the
dimmer set an absolute window brightness and could make a dark-room phone
brighter; and the Home/title/detail hierarchy had no predictable back path.
The page text was also broken visually: assets pre-wrapped lines at ~25 em
while the phone's 30sp text column was ~11 em, so Compose re-wrapped them into
orphan words and the slot-based screen split left half-empty screens. The
brown monochrome palette was muddy and low-separation, with control borders
failing 3:1 contrast on raised surfaces.

## Decision

### Product shape and navigation

- Four destinations: **Home**, **Reader** (main Quran and Al-Kahf share the
  reader), **Choose Juz**, and **Progress**; `Sources & credits` is a detail
  screen from Progress. Duas/Witr remain pending verified texts.
- One primary action per screen. No hidden modes, banners or gestures needed
  to reach reading.
- **Home button means Home.** The top-bar Home control and Android back from
  the reader both return directly to Home. Sub-screens have a visible back
  control that mirrors system back. The Tonight summary screen on exit is
  removed; tonight's facts live in Progress.
- Remove Preview mode completely: no Place-vs-View split, no `Return to my
  place`, no `Start reading here`, no auto-resume, no per-screen Preview
  banner. Choose Juz opens that Juz directly for reading.
- **One saved reading position**: the reader resumes at the last scroll
  position. Jumping via Choose Juz sets the position to that Juz's start but
  does not credit skipped pages. Scrolling forward through pages counts them as
  completed (all their ayat atomically); rereads count toward tonight but not
  duplicate unique pages in the 604-page cycle. Jumping or scrolling backward
  never removes completed pages. This is explicitly a record of pages moved
  through, not a claim that the app can verify attention; no dwell-time or
  scroll-speed heuristics.

### Reader interaction and layout

- **Continuous vertical scrolling** in one scroll container, with native
  Android drag/fling. No horizontal swipe page turns, no edge gestures, no
  invisible tap zones, no caret buttons, no forced page-turn animation.
- Text flows naturally at the actual screen width and chosen text size/font.
  Stored pre-broken line strings are not displayed as fixed lines; page text
  and ayah metadata remain, but the renderer lets the device wrap the text at
  the current font metrics. No orphan-word lines or half-empty screen breaks.
- The bottom footer shows quiet reading facts: `Juz N`, `Page X of Y`, and
  pages left, with a thin progress bar using the accent colour. Juz updates
  happen quietly in the footer; no blocking overlay or page resize. Page
  boundaries are content/accounting boundaries, not visual screens.
- Reader top bar (amended 2026-12-17, ADR 0009): `Home` on the left, the
  `Reading mode` toggle with explicit `On`/`Off` in the centre, `Display` on
  the right; on narrow/large-font layouts the toggle wraps to a second centred
  row. `Display` remains a labeled
  control (icon + text, 48dp minimum). Al-Kahf uses the same reader with an
  `Al-Kahf` label.
- Reader stays immersive and screen-awake; system bars restore on leaving.
- Al-Kahf keeps its own position and end-of-track state, shows 12 pages, and
  remains excluded from tonight, averages, plan and khatm totals.
- Khatm complete remains a calm state with `Start a new cycle`; new cycle
  resets position to page 1, clears completed set/latch, keeps nightly history
  and ends the active plan.

### Display panel

- Opened from the visible labeled `Display` control as a standard bottom sheet
  with scrim, `Done`, and tap-outside/back to close. Controls are at least
  48dp with visible labels and values.
- **Brightness (amended 2026-12-17, ADR 0009):** relative to the phone's live
  brightness, implemented by a draw-only pure-black overlay over reader
  content (100% = untouched content; 10% minimum = 90% black) with the Display
  sheet kept above the overlay. It never reads brightness settings or changes
  window/system brightness, never brightens, and resets on leaving the reader;
  it is not persisted. The row keeps the label `Dimmer`. (Original window
  brightness override was removed because adaptive brightness made it
  non-monotonic; overlay dims content, not the LCD backlight floor.)
- **Text size:** clear value with explicit decrease/increase controls (or an
  equivalent labelled slider), applied on release/Done, persisted globally.
- **Arabic font:** multiple readable, licence-cleared faces selectable in the
  Display panel (default chosen by the dark-room device test). Amiri Quran
  remains a candidate; OFL alternatives with full Quranic-mark coverage are to
  be verified on device. Ahsanul Bayan fonts are not bundled without
  permission. No colour picker and no separate settings screen.
- Display geometry is transient; reopening or rotating preserves reading
  position and completes no pages.

### Home, Choose Juz and Progress

- **Home:** quiet wordmark; one large Continue card (`Continue`, Juz/page
  line, pages left, visible affordance) as the only hero; three clearly
  tappable bordered/labeled rows `Choose Juz`, `Al-Kahf`, `Progress` with
  chevrons and pressed states; Friday-only Al-Kahf card. First run shows
  `Begin Juz 1`. No plan line, no summary trap, no bottom navigation.
- **Choose Juz:** visible back control, title, 30 rows with `Juz N` and page
  ranges; the current Juz is marked with both accent and text (`Current`), not
  colour alone; tapping a row opens that Juz directly in the reader.
- **Progress:** clear section headings for Tonight, completed Juz, last 7
  nights, and khatm plan. Tonight remains quiet numbers, no cards/charts/
  streaks. Plan options are full-size selectable controls with a visible
  selected state in text/shape as well as colour. History rows use relative
  labels and zero nights look like any other row. One quiet `Sources & credits`
  entry at the bottom.

### Visual system and palette

Replace the brown monochrome with neutral graphite, warm ivory and one muted
celadon accent. True black stays for the OLED night reader and is an
intentional exception to generic no-pure-black guidance. Accent is used
sparingly for progress, selection and current markers; never large bright
fills and never the only indicator of state.

| Role | Value | Use |
|---|---|---|
| Ground | `#000000` | app and reader ground |
| Surface | `#141719` | cards, rows, bars |
| Surface raised | `#1E2224` | sheets/panel |
| Border subtle | `#2C3134` | dividers only |
| Border strong | `#5F6B70` | control outlines (≥3:1 on raised) |
| Text primary | `#F1EDE5` | warm ivory, ~16:1 on surface |
| Text secondary | `#B0ACA4` | ~8:1 on surface |
| Text muted | `#8F8D87` | ~5.5:1 on surface |
| Reader ink | `#ECE5D9` | Quran/dua Arabic on true black, ~16:1 |
| Accent | `#8FBFAE` | muted celadon progress/selection |
| Accent soft | `#263631` | pressed/selected surface |
| On accent | `#0B1210` | dark text on an accent fill |

- Typography: Literata for screen titles and large numerals; Source Sans 3
  for UI labels, body and buttons. One scale: 32/28 screen title, 20/26 card
  title, 16/24 body, 14/20 controls, 13/18 meta; weights 400 and 600 only.
  Sentence case, no tracked caps. Arabic uses the selected licensed mushaf
  face at the persisted size with comfortable leading; text is never edited,
  dropped or shrunk to fit.
- Spacing: 4/8/12/16/24/32 base; 24dp standard side margins (reader text
  margins may be 16–24dp); 12dp radius for containers and buttons.
- Every interactive control is at least 48dp with 8dp minimum gap, has a
  visible pressed state, an accessible name/role, and does not shift layout on
  press. Icon-only controls require a content description; prefer visible
  labels where an icon is not universally understood.
- One component system: one primary button/card style, one row style, one
  bottom-sheet style, one selection indicator. No gradients, glass,
  neumorphism, shadows, emoji, decorative dots, card grids or religious
  clichés (mosque, crescent, lantern, beads, arabesque, geometric pattern,
  gold foil, fake calligraphy). No violet.
- Motion is functional: native scroll physics, 120–150ms press feedback,
  ~200ms sheet transition, reduced motion respected. No decorative scroll
  animation, parallax, bounce or tilt.

## Supersedes / keeps

- **ADR 0002** (Place vs View, Reading/Preview, Start reading here, Return to
  my place, discrete turns): superseded by this ADR.
- **ADR 0003** (night-first brown palette, Ribbon, reader chrome): visual
  palette/tokens and reader chrome superseded; app name/icon direction and
  no-cliché/offline-night principles remain.
- **ADR 0005** (multi-screen fitted pages, content anchor, Preview/Display
  panel rules): reading/split/preview/font-lock parts superseded; page-based
  Juz ranges, Al-Kahf scope/exclusion, khatm latch, data/persistence
  principles and offline constraints remain.
- **ADR 0004** data source/licences stay. Amendment: the generated line breaks
  in page assets are metadata only and no longer define displayed line breaks;
  the renderer flows the verified text naturally at runtime.
- **ADR 0001** scope stays: offline, Arabic only, no accounts/network/ads/
  notifications, no gamification, no invented religious text.

## Consequences

- The reader becomes one obvious gesture (scroll) with visible, labelled
  controls; no hidden Preview state or second "place" to explain.
- Progress counts pages moved through sequentially while scrolling; jumping
  from Choose Juz never credits skipped pages. The app does not infer reading
  from speed or dwell time.
- Page/Juz/khatm arithmetic stays page-based; page content is the same pinned
  Tanzil text and quran-meta 604-page mapping.
- The rewrite needs new tokens/components, a continuous text flow/layout that
  works at every font and screen size, a relative-brightness controller, new
  accessibility semantics, and updated JVM/device tests. Old Preview/Place/
  screen-split code and tests are replaced rather than patched.
- Font comfort and any additional Arabic face remain subject to the TECNO
  dark-room test and licence verification.

**Amended 2026-12-16 (ADR 0007, dual script).** The Display panel adds a
`Script` selector (Indo-Pak default / Uthmani) above `Arabic font`; the font
list is filtered by active script (Indo-Pak lone selected row `KFGQPC
Nastaleeq`; Uthmani keeps the three OFL faces) and sheet content scrolls on
small/landscape screens. Reader Arabic uses the active script's text asset and
font: Indo-Pak = Quranpedia Hafs Nastaliq + KFGQPC Nastaleeq, line-height
2.05×, Arabic-Indic digit medallion markers; Uthmani unchanged with
line-height 1.7× and `FD3F…FD3E` markers. Everything else in ADR 0006
(palette, navigation, continuous scroll, counting, relative dimmer, 48dp and
accessibility rules) stays. Uthmani crispness remains for a later pass.

**Amended 2026-12-16 (Home life pass + reader chrome fixes, Impeccable).**
User feedback found Home "sad and horrible" with no personality/life, while
reader controls sat too high, the Continue card repeated the reader's page
facts, the footer never named the current surah(s), and the `Al-Kahf` label
beside `Display` looked orphaned. Changes, keeping every product/palette lock:

- **Home** becomes a quiet title page: approved Concept 3 brand mark
  (`res/drawable/ic_brand_mark.xml`) above the Literata wordmark, then the
  verified basmalah (1:1) read verbatim from the active script's page-1 asset
  in the active mushaf font as the only ornament. The hero Continue card is
  `Continue` (first run `Begin Juz 1`) in Literata 32sp with a chevron, the
  current surah name(s) (no page-in-Juz/pages-left repeat), the surah's Arabic
  title when the page belongs to a single surah, and a thin accent Juz progress
  line. Rows gain leading outline icons (open book/bookmark/bars); the
  Friday-only card adds the Arabic title `الكهف`. Tall screens use a spacious
  title-page layout; small/landscape screens scroll. No plan dashboard,
  Tonight summary, bottom navigation, clichés, gradients or shadows.
- **Reader top bar:** `Home` and `Display` only, inset below the display cutout
  plus 14dp top padding so controls never crowd the top edge. The `Al-Kahf`
  label moves out of the bar into the footer, exactly between `Page X of Y`
  and `N pages left`.
- **Reader footer:** thin accent progress bar on both tracks. Main Quran shows
  the current surah name(s) on the first line (derived from the pinned
  quran-meta page boundaries + Quranpedia Arabic titles via `SurahPages`) and
  `Juz N` / `Page X of Y` / `N pages left` as three quiet columns below;
  Al-Kahf shows `Page X of 12` / `Al-Kahf` / `N pages left`.
- **Cohesion:** shared `Pressable` surface gives every card/row/button a visible
  pressed fill without layout shift; weights stay 400/600; Display sheet title,
  section labels and step/done controls align with the same system; Choose Juz
  rows and Progress plan options gain pressed/selected shape cues.

Everything else in ADR 0006 and ADR 0007 (continuous scroll, counting, relative
dimmer, Display controls, palette, 48dp targets, accessibility) stays.

**Amended 2026-12-16 (Home 01 Quiet Index refined — approved; implementation
pending).** After four FigCraft Home directions in `docs/design/home-variants/`
(and state/growth/color-study sheets), the user chose and approved **01 Quiet
Index refined**. This supersedes the earlier Home layout details in this ADR
(the header title-page, verified basmalah, single Continue hero, three rows,
Friday card and all product/navigation/palette locks stay):

- **Continue card becomes a chapter opener:** 312×160 dp, 12 dp radius, 1 dp
  `#8FBFAE` keyline on `ActionSurface #3E6558`; `Continue` Literata 32/38 sp
  `#F1EDE5` with inline thin arrow `#D9EDE6`; caption 14/20 sp `#D9EDE6`;
  single-surah Arabic title at **36 sp** (approved Home-only display step; 2.05×
  Indo-Pak / 1.7× Uthmani leading) right-aligned `#ECE5D9`; bottom 3 dp progress
  line `#D9EDE6` on `#2A4A40`; pressed `#325248`; whole card one target.
  First run `Begin Juz 1` stacks the Arabic title above the English block in
  ~188 dp; never shrink/clip. Multi-surah pages keep `A · B` and hide the
  Arabic title.
- **One composed index group** replaces separate rows: surface `#141719`, 1 dp
  `#55746A` outline, 12 dp radius, 64 dp rows with vertically centred content
  (icon `#8AA79D`, label 16/24 SemiBold `#F1EDE5`, thin arrow `#7F9E94` aligned
  to the 24 dp right edge), inset 1 dp dividers `#24332F`, pressed `#232A2C`;
  icons/labels/arrows/row dividers align to the 24 dp grid. Fixed vertical
  rhythm replaces `Arrangement.SpaceBetween`; short/landscape/large-font uses
  one scroll column. Progress `Sources & credits` shares the centered-row fix.
- **Approved palette extension for integration:** action tokens
  `#3E6558`, `#325248`, `#D9EDE6`, `#2A4A40` and tinted night neutrals
  `#55746A`, `#24332F`, `#8AA79D`, `#7F9E94`; keyline reuses Accent `#8FBFAE`;
  base tokens unchanged. Contrast values and rationale are in `docs/design.md`
  and `docs/design/home-variants/README.md`. Solid `#8FBFAE` fill is rejected
  for dark-room brightness; `#263631` remains the quieter fallback.
- **Thin shafted arrow approved** (16×8.7 dp ink, 1.5 dp stroke, round caps) to
  replace the 20 dp chevron on Home and ideally shared right-chevron
  affordances consistently.
- **Future growth approved in layout only:** the index group accepts a fourth
  64 dp row (`Witr` / `Duas`), fitting the tall screen; 5+ rows scroll. Do not
  add that row to UI until verified Arabic text and final label/icon are
  confirmed.
- **Implementation status:** design approved 2026-12-16; app code still
  implements the previous Home. Code changes are queued for the next thread
  with the handoff in `docs/design/home-variants/HANDOFF.md`.

Everything else in ADR 0006 and ADR 0007 (continuous scroll, counting, relative
dimmer, Display controls, palette base tokens, 48 dp targets, accessibility,
navigation locks) stays.

**Amended 2026-12-19 (Progress Quiet Ledger hybrid; ADR 0010/0011 amendments).**
Progress becomes a pure reading report with no utility footer. `How to use`,
`Send feedback` and `Licences` move to a new `About Shabgah` detail screen
reached from a fifth `About` row (info outline icon) on Home. The Home index
rows are `heightIn(min = 56.dp)` (owner-approved Home amendment; still ≥48 dp
targets, content vertically centred, grows at large font, 24 dp horizontal
inset); About rows are `heightIn(min = 64.dp)`. The four destinations (Home,
Reader, Choose Juz, Progress) are unchanged: About is a detail from Home and
Licences is a detail from About. Back routing is an explicit safe map
(`ABOUT -> HOME`, `LICENCES -> ABOUT`, other eligible screens -> `HOME`;
Reader/Al-Kahf handle their own exit to Home; unknown restored screen names
fall back to Home). No Licences origin is persisted — an old or
process-death-restored `LICENCES` returns to About Shabgah. About uses the
existing palette/type tokens and index-group pattern plus one runtime
`versionName` meta line (`Offline Quran reader · version X`, version omitted
when unavailable); no settings creep, no new colours or fonts.

**Amended 2026-12-19 (reader surah openers and marker spacing).** The reader
now renders ordered presentation blocks per page (`JuzHeader`, `Opener`,
`Body`; `PagePresentation.kt`) instead of fixed two segments + one Al-Kahf
opener. Every surah opening (2–114 except 9) shows a centered unnumbered
basmalah opener with the active mushaf font, persisted text size, script
line-height, ReaderInk and natural wrap (no autoshrink/bold/colour/frame/surah
header): top gap 0 at page top or directly after a Juz divider, otherwise 8dp;
4dp below; order at shared boundaries is Juz divider → opener → body (p502
Juz 26 → 46:1 opener; p582 Juz 30 → 78:1 opener); pages 601–604 show all three
openers. Main p293 is Al-Isra tail → opener → 18:1. Al-Kahf track p293 reuses
the same generic opener pipeline and clip (`clipStart` logical body start,
offsets at/below restore to opener top); the special extractor is retired.
Ayah markers display tighter (no explicit space before the marker; one stored
U+0020 after it swallowed) with the display↔logical mapping preserving v4
offsets; marker hit-testing uses recomputed display spans, body TalkBack text
uses logical text minus prefix with normal marker spaces, opener read verbatim
once. Block heights are premeasured with TextMeasurer (same style/width/RTL)
and guarded by script/font/textSize/width/generation; mapping/anchor/completion
use the premeasured model, never async onTextLayout. No Home/Witr/Progress/
About UI, strings, counts, fonts, permissions or schema changes.


**Amended 2026-12-17 (ADR 0009, reader polish + Witr).** Destination changes
use a 200ms opacity-only crossfade (instant when animator scale is 0);
immersive bars and keep-awake are activity-owned, with bars held through the
reader exit fade. The reader top bar is `Home` + `Reading mode` (On/Off
toggle) + `Display`; the reading-mode row moved out of the Display sheet while
its caption stays there. Dimmer is the overlay described above. Al-Kahf opening
and Witr Qunoot are governed by ADR 0009. Home's approved fourth index row is
`Witr` (neutral page outline icon). No other top-bar growth is permitted.

**Amended 2026-12-19 (marker spacing fallback):** zero-space gluing around ayah markers broke natural line wrapping on the TECNO (oversized unbreakable word+marker+word tokens). The pre-authorized fallback is active: display removes whitespace before the marker but preserves the single stored U+0020 after it as a break opportunity, uniformly for both scripts. Logical text/offsets/schema/a11y are unchanged.


**Amended 2026-12-22 (open item 16: seamless page flow + top-line footer surah
name; after owner calls + Qwen/DeepSeek grills).** The 604 pages remain one
`LazyColumn` item each for counting/restore, but the per-page `12dp + 24dp`
padding is removed: text flows seamlessly with no page-seam blank or marker.
Top breathing is a single fixed 12dp non-scrolling viewport inset before the
list; all scroll/save/restore helpers use zero item top padding (no coordinate
change to saved logical offsets, schema v4 unchanged). Opener spacing becomes
uniform 8dp above / 4dp below, suppressed to 0dp above directly after a Juz
divider (supersedes the 2026-12-19 page-top 0 gap); page-top opener lead-in is
inside the opener block so its surah switch stays simultaneous with the page
item boundary. The footer surah name follows the single surah owning the TOP
READING LINE's logical anchor via pure `PagePresentation.surahNumberAtOffset`
(shared with Home's Continue card): opener owns lead-in/basmalah/tail;
opener-less surahs switch at first body offset; 27:30 is never an opener;
JuzHeader is surah-neutral and resolves to the content it introduces (p502
switches to Al-Ahqaf at the Juz divider top; mid-surah Juz pages 62/121/201 do
not switch); start/end clamp to first/last surah; never two names. p106 reads
`An-Nisa` alone while its last line is at the top and `Al-Ma'idah` alone once
the Al-Ma'idah opener lead-in reaches the top; p127→p128 keeps its clean
page-top swap. Footer `Juz N` / `Page X of Y` / pages-left remain page-based
(the surah may lead them on shared pages; Juz may lead top-line text on
62/121/201/502 — accepted). Reading-mode rejected drags freeze the footer at
the pre-gesture surah; accepted/allowed scrolling updates at boundaries.
Home's Continue card resolves its existing main target (valid main endMark
surah synchronously; otherwise place offset against the active script's
presentation) and shows one surah name plus its Arabic title, with a calm
single-name fallback while a shared-page asset loads; no two-name label
remains in UI. Al-Kahf footer stays constant `Al-Kahf`; clipped p293 resolves
Al-Kahf, main p293 Al-Isra → Al-Kahf, p304 pure Al-Kahf. No schema, logical
text, asset, count, permission or navigation change. JVM tests 67 green
(including resolver coverage on both scripts and all 604 pages); TECNO visual
acceptance of seam spacing/footer timing remains manual.

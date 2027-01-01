# Shabgah — design reference

Last updated 2026-12-22 (ADR 0010 Support ask + five-row About Shabgah: static prayer line, Star on GitHub, Join Discord; open item 16 seamless pages and top-line surah resolver). Earlier 2026-12-19: persistent resume mark, quiet Reading mode On indicator, minimal Licences and Send feedback row; contextual practice-only Reading mode tour; Progress Quiet Ledger hybrid; basmalah opener + tightened ayah-marker spacing. Governed by
[ADR 0006](adr/0006-continuous-reader-and-revised-visual-system.md), which
supersedes the old brown palette, Preview/Place reader model and multi-screen
page turn rules. The Stitch exports in `docs/design/stitch/` are historical
references only; where they disagree with this file, this file wins.

**App name is locked: Shabgah (Urdu شب گاہ). The launcher icon is final (Concept 3, approved 2026-12-16): ivory page-form mark on a `#090909` night tile; source in `docs/brand/`.**
Do not put "Tahajjud" or a package name in product UI. Approved sole exception
(2026-12-22): the static prayer ask on `About Shabgah` says "especially at
Tahajjud"; nowhere else in product UI.

## Principles

- One obvious way to do each thing; no hidden modes, invisible tap zones or
  mystery gestures.
- One primary action per screen. Every screen has a visible, predictable way
  back.
- Reading is the hero: calm, high-contrast, natural flowing Arabic text.
- Progress reports; it never judges. No streaks, badges, red missed marks,
  confetti or praise copy.
- The Arabic text is the only ornament. No religious clichés, no decorative
  clutter, no invented religious text.

## Tokens

| Role | Value | Use |
|---|---|---|
| Ground | `#000000` | app and reader ground (deliberate OLED black) |
| Surface | `#141719` | cards, rows, bars |
| Surface raised | `#1E2224` | bottom sheet / panel |
| Border subtle | `#2C3134` | dividers only, never the sole state indicator |
| Border strong | `#5F6B70` | control outlines, ≥3:1 on raised surface |
| Text primary | `#F1EDE5` | warm ivory; ~16:1 on surface |
| Text secondary | `#B0ACA4` | ~8:1 on surface |
| Text muted | `#8F8D87` | ~5.5:1 on surface |
| Reader ink | `#ECE5D9` | Quran/dua Arabic on true black; ~16:1 |
| Accent | `#8FBFAE` | muted celadon: progress bar, selection, Home action keyline |
| Accent soft | `#263631` | pressed/selected surface; quieter Home action fallback |
| On accent | `#0B1210` | dark text on an accent fill |
| Action surface | `#3E6558` | Home Continue card resting fill (approved 2026-12-16) |
| Action surface pressed | `#325248` | Home Continue card pressed fill |
| On action secondary | `#D9EDE6` | caption, Continue arrow, progress fill on action surface |
| Action track | `#2A4A40` | progress track inside Home action surface |
| Border strong tint | `#55746A` | Home index group & Friday card 1dp outline (3.5:1 on surface) |
| Border subtle tint | `#24332F` | Home inset row dividers (subtle, never sole indicator) |
| Icon tint | `#8AA79D` | Home row outline icons (6.9:1 on surface) |
| Arrow tint | `#7F9E94` | Home row thin arrows (6.2:1 on surface) |

- Text contrasts are ≥4.5:1 on their surface; control outlines ≥3:1. Only the
  user's own dimmer may lower effective brightness in the reader.
- The 2026-12-16 Home action + night-tint tokens extend the celadon family for
  the primary action so it belongs to one palette: action surface `#3E6558`
  (ivory 5.61:1, reader ink 5.23:1), `OnActionSecondary` `#D9EDE6` (5.36:1),
  keyline `#8FBFAE` (3.19:1 on `#3E6558`), tinted neutrals for Home surfaces
  (`#55746A` border 3.51:1, `#24332F` divider, `#8AA79D` icons 6.94:1,
  `#7F9E94` arrows 6.19:1). Base tokens stay for reader/other screens; do not
  add further colours without approval.
- Accent is sparse and never the only signal: selected/current states also use
  text or shape/position. On Home, celadon owns the primary action surface and
  the tinted night-neutral family; no bright solid celadon fills.
- No gradients, glass, neumorphism, shadows, emoji, decorative dots, card
  grids, blue/purple/violet, gold-foil, mosque/crescent/lantern/beads/
  arabesque/geometric clichés or fake calligraphy.
- True black is an intentional exception to generic "no pure black" rules for
  the night/OLED reader.

## Typography

- **Latin:** Literata (screen titles and large numerals) + Source Sans 3
  (UI labels, body, buttons). Weights 400 and 600 only. Sentence case, never
  tracked caps.
- **Scale:** screen title 32/28sp; card title 20/26sp; body 16/24sp; controls
  14/20sp; meta 13/18sp. No ad-hoc sizes. Approved Home-only display step
  (2026-12-16): single-surah Arabic title in the Home Continue card is 36sp at
  the active mushaf face's leading (Indo-Pak 2.05× -> ~73.8sp line; Uthmani
  1.7×); the basmalah stays 34sp and every other screen keeps this scale.
- **Arabic scripts and fonts:** ADR 0007 — default **Indo-Pak** (`QuranScript.
  INDOPAK`) for fresh installs and migrated v1/v2 state, with **Uthmani**
  selectable. Both scripts share the standard 604-page Madani page/Juz/ayah
  mapping (script/look only, not the source's 610-page print pagination).
  Indo-Pak: pinned Quranpedia KFGQPC Hafs Nastaliq text (dump 2026-12-16) with
  unmodified KFGQPC Nastaleeq font, ligature medallion ayah markers (Arabic-Indic
  digits), line-height 2.05×; Uthmani: pinned QUL QPC Hafs text (KFGQPC licence;
  112 verbatim 1:1 basmalah prefixes added at build) + **KFGQPC Hafs** (default)
  / Scheherazade New, line-height 1.7×, bare Arabic-Indic digit
  markers (KFGQPC Hafs draws compact medallions; no FD3F…FD3E). State schema v5
  (v4 Uthmani offsets reset to saved page top; Indo-Pak offsets and EndMark
  survive; old Amiri Quran / Noto Naskh preferences fall back to KFGQPC Hafs;
  Amiri lacks U+065E used by the QPC text). Text size persists globally (20–44sp,
  default 30); text is never edited, dropped or shrunk to fit; no pre-broken
  display lines (stored line slots are metadata only). QPC V2 page-glyph fonts
  are not ship-ready; Ahsanul Bayan fonts need permission.

## Layout and components

- Spacing scale: 4 / 8 / 12 / 16 / 24 / 32dp. Standard side margin 24dp
  (reader text may use 16–24dp). Radius 12dp for containers/buttons.
- Targets: minimum 48dp, minimum 8dp gap between adjacent targets; rows 56–64dp;
  primary card/button 64–136dp.
- Icons: one consistent outline icon set (e.g. Phosphor-style), 24dp in a
  48dp target; visible text label preferred for non-obvious actions. Icon-only
  controls need an accessible name. Approved Home affordance (2026-12-16):
  thin shafted right arrow, 16×8.7dp ink within a 20dp box, 1.5dp stroke,
  round caps/joins; `#D9EDE6` inline after Continue, `#7F9E94` in rows —
  replaces the 20dp chevron on Home and should replace shared right-chevron
  affordances consistently across screens when implemented. External-link
  rows on About Shabgah (`Star on GitHub`, `Join Discord`) use a distinct
  outline external-arrow glyph (partial box + arrow leaving top-right) in the
  same 20dp box and `#7F9E94` `ArrowTint`; in-app rows keep `ThinArrowIcon`.
- Components: one primary card style, one row style, one bottom sheet, one
  segmented/selection style. Shared `Pressable` surface shows a visible
  `#232A2C` pressed fill (no ripple) and never shifts layout; icon-only controls
  carry accessible names. Weights stay 400/600; screen titles Literata, UI
  Source Sans 3.
- Safe areas respected on all screens; no fixed bar covers content.
- Motion: native scroll physics; press feedback 120–150ms; sheet transition
  ~200ms ease-out; destination transitions are a 200ms opacity-only crossfade
  (instant when animator scale is 0 / reduced motion); reduced motion
  respected. No forced page-flip animation, parallax, tilt, bounce or
  decorative loops.

## Screens

### Home — approved 2026-12-16 (01 Quiet Index refined; implemented; amended 2026-12-19 five-row index)

Source of truth for this direction: [`docs/design/home-variants/README.md`](design/home-variants/README.md),
the exported PNGs/state sheets in `docs/design/home-variants/`, and
`docs/design/home-variants/shabgah-home-variants.figcraft`. This section is
implemented in `HomeScreen.kt` / `Components.kt` / `Icons.kt` / `ShabgahTheme.kt`.

- **Header — quiet title page:** centered approved Concept 3 mark (ivory
  `#F1EDE5`, 32dp visible glyph in the 44dp slot) -> 10dp -> Literata
  `Shabgah` 28/34sp `#F1EDE5` -> 16dp -> verified **basmalah** (1:1) read
  verbatim from the active script's page-1 asset in the active mushaf font at
  34sp (Indo-Pak KFGQPC 2.05× leading; Uthmani face 1.7×), reader ink `#ECE5D9`,
  inside a min-height 72dp box. The Arabic line is the only ornament; no
  subtitle, kicker or icons.
- **Continue chapter-opener card (single hero action):** 312×160dp (936×480px
  at 3×), 12dp radius, 1dp `#8FBFAE` keyline, fill **`#3E6558`** (`ActionSurface`).
  - Left: `Continue` Literata 32/38sp `#F1EDE5` (first run `Begin Juz 1`) with
    inline thin arrow in `#D9EDE6`; caption 14/20sp in `#D9EDE6` naming the
    single surah at the Continue target's top-line anchor (`Surah An-Nisa`;
    first run `Surah Al-Fatihah`; on a shared page like p106 the resolved surah
    alone, e.g. `Surah Al-Ma'idah`, never two names) — no page-in-Juz /
    pages-left / plan / Tonight copy.
  - Right: the Arabic surah title of that resolved surah in the active mushaf
    font at **36sp / 2.05× Indo-Pak leading** (Uthmani 1.7×), reader ink
    `#ECE5D9`, right-aligned on the 24dp content edge and vertically centred
    above the progress line. Hidden while a shared page's target is unresolved
    (single-name fallback only); never joins two names.
  - Bottom: 3dp progress line inset 24dp, fill `#D9EDE6` on `#2A4A40` track at
    `pageInJuz / pageCount` (13/20 = 65% in the reference state; 1/21 first
    run). Whole card is one tap target with pressed fill `#325248`, no ripple
    or layout shift.
  - **First run / long-title fallback:** when `Begin Juz 1` + arrow + Arabic
    title collide, stack: Arabic title 36sp right-aligned above the English
    block in the same action surface; card hugs to ~188dp height (564px at 3×)
    with progress line at 1/21; never shrink, clip or truncate.
- **Index group — one composed index, not floating cards:** directly below the
  hero (same 24dp margins, full 312dp width), 12dp radius, surface `#141719`,
  1dp `#55746A` (`BorderStrongTint`). Rows are `heightIn(min = 56.dp)` (owner-
  approved 2026-12-19 amendment for five rows; still ≥48dp targets, content
  vertically centred, grows at large font with no fixed clip), full-width
  targets with vertically centred content (icon 20dp outline in `#8AA79D`,
  label Source Sans 3 16/24sp SemiBold `#F1EDE5`, refined thin arrow in
  `#7F9E94` aligned to the 24dp right content edge), 24dp inner horizontal
  padding, inset 1dp dividers `#24332F` (`x=24dp..288dp`), pressed fill
  `#232A2C` with no ripple/shift. Rows in order (ADR 0009, amended 2026-12-19):
  `Choose Juz` (open book), `Al-Kahf` (bookmark), `Progress` (bars), `Duas`
  (neutral page outline; renamed from `Witr` 2027-01-01 when the second
  verified text landed, satisfying ADR 0009's condition), `About` (info
  outline). All icons/arrows are
  decorative; each row is one button-focus target with its accessible name
  from the visible label; focus order is Continue → Choose Juz → Al-Kahf →
  Progress → Duas → About → Friday card. Five rows use the approved tall
  rhythm (header top safe+46dp, header→hero 24dp, hero→index 20dp, bottom
  46dp ≈ 752dp inside 360×820dp with ~36/32dp insets); Friday card + five rows
  scroll as one column when needed. The `Duas` row opens the Duas index
  (Tahajjud Dua / Witr Qunoot / Laylatul Qadr Dua).
- **Friday only:** `Surah Al-Kahf` card below the index group — surface
  `#141719`, 1dp `#55746A`, 12dp radius, 76dp min height, 24dp internal grid,
  Literata 20/26sp `Surah Al-Kahf`, meta 14/20sp `Page N of 12` (`Page 3 of 12`
  canonical), Arabic `الكهف` 20sp in the active mushaf face right-aligned,
  thin arrow `#7F9E94`; whole card one target with `#232A2C` pressed fill;
  opens Al-Kahf. On Friday the screen scrolls or tightens fixed gaps as needed
  so the card never clips or pins to the gesture inset.
- **Layout rhythm (no `SpaceBetween`):** tall portrait uses fixed gaps and
  balanced safe margins — five rows: header top safe+~46dp, header→hero 24dp,
  hero→index 20dp, bottom ~46dp; short/landscape/large-font screens use the
  same order with top/bottom 24dp (or rely on the scroll fallback). Remove the
  `Arrangement.SpaceBetween` branch and the unrelated short-layout spacing; all
  sizes (short height, landscape, large system font, Friday) use one
  `verticalScroll` column, same order and fixed gaps, `safeDrawingPadding()`,
  labels wrap rather than clip, rows keep `heightIn(min = 56.dp)` / ≥48dp
  targets, hero uses the stacked fallback when needed. Row heights deliberately
  differ from About Shabgah: Home rows 56dp min vs About detail rows 64dp min.
- **Motion & state:** pressed feedback 120–150ms (hero `#3E6558` ->
  `#325248`; rows `#232A2C`; no ripple, no shift); entry is one 160ms ease-out
  fade of the content block, reduced motion instant; progress line updates
  once over 200ms after returning, reduced motion jumps directly; no parallax,
  loops, bounce or glow. Home stays Home; no plan line, Tonight summary,
  bottom navigation, dashboard or religious clichés.
- **Accessibility:** each row/hero/Friday card is one button with accessible
  name from its visible text; whole Continue card target; 48dp minimum targets;
  all controls visible labelled; contrast pairs verified in `README.md`.

### Reader (main Quran and Al-Kahf)

- Immersive, screen-awake; status/nav bars hidden and restored on leaving
  (activity-owned; bars held through the exit crossfade).
- Top bar (ADR 0009): `Home` left with visible back-arrow control, centred
  `Reading mode` toggle with explicit `On`/`Off` text and Switch semantics
  (48dp; celadon accent only as secondary selection cue), `Display` right as
  labeled control. Regular Home `Continue` opens with Reading mode On for that
  entry (implemented 2026-12-25; fresh-install tour practice and About replay
  unchanged, Choose Juz/Al-Kahf keep the persisted mode),
  labeled control (icon + text). On narrow/large-font layouts the toggle wraps
  to a second centred row rather than clipping. The bar sits below the display
  cutout plus a 14dp top inset; only these three controls appear there.
- Body: continuous vertical scrolling Arabic text in one scroll container;
  native drag/fling; natural wrapping at actual width/font/size; comfortable
  margins. No tap zones, carets, horizontal page swipes, edge turns or free
  page-turn animation. Reading mode (ADR 0008, amended ADR 0009) keeps this
  single continuous container: ON accepts one-finger drag/tap plus
  ayah-marker long-press (only while On), has no inertial fling, rolls back
  gestures whose dragged distance exceeds 45% of the viewport height
  (distance-only; boundary accepted) with notice `Long swipe ignored` (fixed
  20dp status slot above footer, polite live region, 2.5s, no layout
  shift/overlay), ignores extra pointers; OFF is unchanged native
  scroll/fling with no notices. Witr always uses native scroll regardless of
  the toggle.
- **Surah-opening basmalah (implemented 2026-12-19):** every surah opening
  (2–114 except 9) shows the verified basmalah as its own unnumbered centered
  opener block above ayah 1 in both scripts — active mushaf font, persisted
  text size, script line-height (2.05×/1.7×), ReaderInk, natural wrap, no
  autoshrink, no bold/colour/frame/surah header. The opener is read verbatim
  once by TalkBack, separate from the body. Page-top top gap 0; mid-page 8dp
  above; 4dp below; after a Juz divider the top gap is suppressed (divider
  supplies spacing). Shared-boundary order: Juz divider → opener → body
  (p502 Juz 26 → 46:1; p582 Juz 30 → 78:1); pages 601–604 render all three
  openers; main p293 is Al-Isra tail → opener → 18:1; Al-Kahf-track p293 is
  opener → 18:1 with the tail excluded. Al-Fatiha 1:1 stays the numbered ayah
  (`١`), surah 9 has none, 27:30 stays inline. Opener text is the verified
  source prefix verbatim (Indo-Pak exact; Uthmani QPC Hafs exact 1:1 basmalah
  prepended at build for all 112; 27:30 inline untouched). Logical offsets are
  frozen v5 page text; the opener is a presentation layer over stored text
  (ADR 0007/0009 amendments).
- **Ayah-marker spacing (implemented 2026-12-19, fallback applied):** display
  removes the explicit space before each ayah marker but **keeps the single
  stored space after it** so Android has a line-break opportunity and does not
  glue markers to the following word into oversized unbreakable tokens;
  internal word spaces stay. Logical text/offsets are frozen; body TalkBack
  uses the spaced logical text minus removed prefixes. Earlier zero-space
  both sides caused broken wrapping on the TECNO, so the pre-authorized
  one-space-after fallback is active uniformly for both scripts. No paragraph
  spacing, no U+2009/U+200B/U+FDFD, no letterSpacing hacks.
- **Sajda marking (implemented 2026-12-25, owner option B):** all 15 sajda
  ayat in both scripts show `last word  ۩ سجدة<marker>` — single ordinary space
  before `۩`, single ordinary space between `۩` and `سجدة`, no space before the
  ayah marker. `۩` and `سجدة` use muted ivory `Tokens.TextSecondary` `#B0ACA4`
  (9.28:1 on true black); celadon remains reserved for progress/selection.
  Uthmani keeps its frozen `U+06E9` and adds display-only `سجدة`; Indo-Pak
  inserts both presentation-only (frozen text, schema, assets and offsets
  unchanged). No NBSP (KFGQPC lacks `U+00A0`); sign+label stay attached to the
  marker while the word–sign gap may break. Long-press on last word, sign,
  label or marker selects the owning ayah; resume-mark highlight stays on the
  marker only. No word/badge stack, no required/optional or fiqh
  classification, no overline, no dua/prompt, no new setting/interaction;
  22:77 included identically (Hanafi 14 / Shafi'i 38:24 differences accepted
  as a union marker, not a ruling). Whole-body a11y text carries the same
  `۩ سجدة` tokens in both scripts; TalkBack verification is last, not a gate.
  QPC Hafs Uthmani attaches `۩` directly after its word (no space before the
  sign); Indo-Pak inserts a space before the sign; both show one space between
  `۩` and `سجدة` and none before the marker.
  Overline over the sajdah words remains a deferred separate feature.
- End-of-reading mark / resume mark (ADR 0008, amended 0009 and 0010):
  persistent mark = ayah to resume from. Available only while Reading mode is
  On (long-press pointer and accessible custom action `Mark resume ayah`
  only exist On; engine ignores changes Off). Long-press an ayah marker to
  snap to the nearest marker by rendered bounds; accent `#8FBFAE` + SemiBold
  + underline on the marker, reading mode switches Off (brief `Reading mode
  off` notice), credits nothing. No persistent status label; the marker
  highlight itself shows the resume point.
  Continue prefers the active track's mark over saved place, opens the marked
  ayah start in the active script, writes place to it, and never consumes the
  mark. Visible in both Reading mode On and Off until replaced by a new mark,
  explicitly cleared while On (long-press same marker), or a new khatm cycle;
  Choose Juz/script switch/Continue keep it. Al-Kahf mark stays on the
  Al-Kahf track; setting a mark auto-turns Reading mode Off.
- Juz cue (ADR 0008): static in-flow divider at each Juz start — centered 1dp
  `#2C3134` hairline with `Juz N` 13/18sp `#B0ACA4`; 26 page-top starts, and
  the four mid-page starts (Juz 4 p62 at 3:93, Juz 7 p121 at 5:82, Juz 11 p201
  at 9:93, Juz 26 p502 at 46:1) split that page into two text segments at the
  ayah boundary with global offsets preserved. No accent/animation; verified
  string is never edited; footer stays quiet and shared pages stay in the later
  Juz.
- Bottom footer: thin accent progress bar on both tracks; quiet 13sp facts.
  Directly above it sits the reserved 20dp status slot for transient notices only.
  Main Quran: the single current surah centered on the first line, resolved
  from the TOP READING LINE's logical anchor (`PagePresentation.surahNumberAtOffset`:
  e.g. `An-Nisa` while its last line is at the top, then `Al-Ma'idah` when the
  opener lead-in reaches the top; never a two-name label), then three equal
  columns `Juz N` · `Page X of Y` · `N pages left` (page-level facts; may lead
  the surah on shared pages). Pages flow seamlessly across 604-page items with
  no seam blank: a fixed 12dp non-scrolling top inset, zero per-page
  padding, openers 8dp above / 4dp below (0 above directly after a Juz divider).
  Sole exception (2027-01-01): the optional page-end mark row (below).
  JuzHeader resolves to the content it introduces for the surah name.
  Al-Kahf: single row `Page X of 12` · `Al-Kahf` (centered, emphasized) ·
  `N pages left`, no Juz/ribbon. Juz/page updates happen quietly in the
  footer; no overlay banner, no page resize.
- **Edge progress rail (implemented 2026-12-25, open item 18 chosen mock B):**
  passive, draw-only hairline in the right gutter scoped to the
  current Juz (Al-Kahf: its 12-page track), one tick per page boundary and a
  rounded celadon segment for the current page. No pointer input or semantics
  (the right edge stays the predictive-Back zone), no added height, footer and
  counters unchanged; dims with content under Dimmer. Default ON and
  toggleable in Display > Page guides (schema v7, 2027-01-01; "always-on"
  amended to default-on).
- **Page-end mark (implemented 2027-01-01, mock A):** optional in-flow
  1dp x 28dp `#5F6B70` hairline centred in a 20dp row at the bottom of every
  page item except the track's last page (604 / Al-Kahf 304), so jumps never
  open on an orphan mark. Shows before every opener/Juz divider (no
  exceptions); no text/number/semantics/pointer input; dims with content.
  Both guides default ON (fresh + v6 migration, owner 2027-01-01) and are
  independently switchable in Display > Page guides; the practice tour's
  rail card teaches both (force-shown in the practice snapshot only).
- **Reader surah picker (implemented 2026-12-25, open item 20):** tapping the
  main footer surah name (visible 48dp target with a chevron cue; tap-only, no
  hidden gesture) opens a bottom-sheet list of all 114 surahs (number, English
  name, Arabic title, current marked). Selecting one jumps to its ayah-1 logical
  start in the main reader (shared pages land mid-page, surah 18 opens the main
  track), credits no skipped pages and preserves the resume mark; Choose Juz
  stays. Main track only; back closes the sheet before exiting.
- Reader content is one continuous reading position. No Preview mode, no
  `Return to my place`, no `Start reading here`. Choose Juz opens directly at
  that Juz. Page boundaries are accounting boundaries; all ayah end markers on
  a page count atomically when the page is completed by scrolling past it.
  Jumping from Choose Juz credits no skipped pages. Rereads count toward
  tonight, never duplicate the 604-page cycle set. Reaching page 604 with gaps
  is a calm no-op; completing all 604 unique pages shows the calm Khatm
  complete state with `Start a new cycle`.
- Al-Kahf (ADR 0009): separate saved position and end-of-track state; excluded
  from tonight/averages/plan/khatm totals. Fresh page 293 opens on the Al-Kahf
  track with the verified basmalah as a centered opener followed by composed
  text from 18:1 onward; the Al-Isra 17:105-111 tail and inline basmalah are
  excluded from this track view only (main track page 293 now renders that
  tail followed by the generic centered opener and 18:1 after the 2026-12-19
  basmalah fix). Page 293 remains page 1 of 12; page 304 is pure Al-Kahf and
  the Juz 16 divider on page 302 remains.
- System back and top-bar Home both return directly to Home. The mandatory
  Tonight summary screen is removed.

### Display panel

- Standard bottom sheet opened by the labeled `Display` control: scrim,
  `Done`, tap-outside/back closes. Geometry is transient; position is
  preserved.
- **Reading mode (ADR 0008, amended ADR 0009):** moved to the reader top bar
  (`Reading mode` + `On`/`Off`, Switch semantics). The sheet keeps only the
  quiet caption `With Reading mode on, long-press an ayah number to mark where
  you stop.` Toggle applies immediately, persists globally and applies to both
  reader tracks; Witr uses native scroll regardless.
- **Brightness / `Dimmer` (ADR 0009):** a draw-only pure-black overlay over
  reader content (100% = untouched content; 10% minimum = 90% black), below the
  Display sheet/scrim so controls stay legible and never intercepting touches.
  It never changes window/system brightness, never brightens, follows live
  adaptive/system brightness at 100%, and resets on leaving the reader (not
  persisted). On LCD panels this dims content, not the backlight floor.
- **Text size:** labeled slider or decrease/increase with visible value,
  applied on release/Done, persisted globally.
- **Script:** `Script` section label above `Arabic font` with two 48dp selectable rows
  `Indo-Pak` and `Uthmani` (radio/selected semantics, accent-soft fill + accent
  border + check; not colour alone). Applies immediately and persists; keeps
  the current page, resets character offsets to 0 (both tracks), changes no
  counts. Target page asset loaded before commit; abort if missing.
- **Arabic font:** script-filtered list of license-cleared options, selected
  state shown by accent + check/label. Indo-Pak has one font, shown as a lone
  non-interactive selected row `KFGQPC Nastaleeq` (accessible selected label);
  Uthmani shows KFGQPC Hafs / Scheherazade New as radio rows
  (default KFGQPC Hafs).
  Sheet scrolls below a pinned Display/Done header on small/landscape screens
  so Done/back/scrim stay always available. No colour picker, no settings
  screen.
- All controls ≥48dp with visible labels and values, 8dp minimum gaps; closing
  by Done/back/scrim keeps the immediately applied Script/font choice.

### Choose Juz

- Visible back control + title `Choose Juz` in Literata 28.
- One vertical list of 30 rows, 56–64dp, hairline dividers: `Juz N` left,
  page range right. Current Juz marked with accent line plus the word
  `Current` (not colour alone).
- Tapping a row opens that Juz directly in the reader (no Preview).
- No grid, icons, badges, checkmarks or search box.

### Progress — Quiet Ledger (implemented 2026-12-19; report-only)

- Visible back control + title `Progress` in Literata 28/34.
- **Pure reading report: no utility footer at all.** `How to use`,
  `Star on GitHub`, `Send feedback`, `Join Discord` and `Licences` live on
  `About Shabgah` (below), reached from Home's fifth `About` row. Progress
  ends after the Last 7 nights ledger.
- One quiet `verticalScroll` column, 24dp side margins, 32dp bottom padding,
  values/ProgressMath/schema unchanged. Section labels 13/18sp SemiBold
  `#B0ACA4`; divider 1dp `#2C3134` with 20dp before and 18dp after.
  - **Tonight:** label→hero 6dp; Literata `8 pages` 32/38sp (not 40/46);
    hero→meta 4dp; one 14/20sp `#B0ACA4` line joining non-empty parts with
    ` · `: `62 ayat · Juz 4, page 9 of 20` (no dangling separator).
  - **Completed Juz:** label→body 6dp; one 16/24sp body line
    `Juz 1 · Juz 2 · Juz 3`; keeps neutral `None yet` when empty; wraps for
    30 Juz.
  - **Khatm plan:** label→options 10dp; full-size selectable options
    `30 nights`, `60 nights`, `No plan` (56dp min, Surface, selected =
    AccentSoft `#263631` + 2dp Accent border + SemiBold text, pressed state
    unchanged); options→status 14dp; `Night 12 of 30` 16/24sp SemiBold;
    pace and projection 14/20sp `#B0ACA4` with 4dp between status/metas;
    zero-pace copy unchanged (`No recent pace`).
  - **Last 7 nights:** label→average 4dp; average 14/20sp `#B0ACA4`
    `Average 6 pages a night`; average→rows 8dp; 7 plain non-clickable ledger
    rows `heightIn(min = 28.dp)` (grow at large font, no fixed clip) with
    16/24sp `#F1EDE5` label left / value right; zero-night rows styled like
    any other row.
- No cards, charts, streaks, badges, shaming or utility rows on Progress.

### About Shabgah — detail from Home (implemented 2026-12-19; Support ask + five rows 2026-12-22)

- Opened from Home's fifth index row `About` (info outline icon). Four
  destinations stay unchanged; About is a detail screen from Home.
- True-black ground `#000000`, `safeDrawingPadding()`, one `verticalScroll`
  column with 24dp side margins and 32dp bottom padding. Back control label
  `Home`; system back also returns Home.
- Title `About Shabgah` Literata 28/34sp; 18dp title→meta gap; one 14/20sp
  `#B0ACA4` meta line `Offline Quran reader · version 0.1.0` where the version
  is read at runtime from `PackageManager` (`versionName`; API 33
  `PackageInfoFlags` branch with minSdk 26 fallback; if null/blank show just
  `Offline Quran reader`; no `BuildConfig` enable, no Gradle resValue, no
  hard-coded `0.1.0`).
- **Static prayer ask (2026-12-22, priority 1):** 8dp meta→ask gap, then one
  plain 14/20sp `#B0ACA4` sentence on the ground (contrast ~9:1):
  `Please remember us in your prayers, especially at Tahajjud.` No button,
  icon, chevron, click role, close/dismiss or "don't show again"; immutable
  content, never a row/toggle/setting. 24dp ask→group gap. Reuses the existing
  spacing scale; no new spacing or colour tokens. Sole approved product-UI
  exception for the word "Tahajjud".
- One composed Home-style index group: Surface `#141719`, 1dp `#55746A`
  outline, 12dp radius; **five** rows `heightIn(min = 64.dp)` with 24dp inner
  horizontal padding and vertically centred content, inset 1dp `#24332F`
  dividers, labels Source Sans 3 16/24sp SemiBold `#F1EDE5` (wrap, never
  `maxLines = 1`), 20dp outline icons `#8AA79D`, trailing affordance 20dp in
  `#7F9E94` (internal rows: `ThinArrowIcon`; external rows: outline
  `ExternalArrowIcon`), pressed `#232A2C`, no ripple or layout shift. Each row
  is one ≥48dp button target with its accessible name from the visible label;
  icons/arrows are decorative; plain Column, no nested scroll. Focus order:
  back → `How to use` → `Star on GitHub` → `Send feedback` → `Join Discord` →
  `Licences`.
  - `How to use` — open-book outline; replays the practice-only Reading mode
    tour in the main reader (`guideRequested = true`, saved place); reader
    exit still returns Home (ADR 0011 amendment).
  - `Star on GitHub` — outline star; external row (external-arrow glyph);
    launches `ACTION_VIEW` for bare `https://github.com/hammer1900/shabgah`
    via `SupportLinks`; opens the repository page only — no auto-star, star
    API/state, return detection or success toast. No `<queries>`, no
    `resolveActivity` preflight. Failure shows only `No browser found`.
  - `Send feedback` — envelope outline; in-app/mail handoff row
    (`ThinArrowIcon`); launches `ACTION_SENDTO` `mailto:` from
    `FeedbackMail.kt` with fixed subject `Shabgah feedback`, empty body, no
    automatic device/app data; the address never appears in UI, accessibility,
    dialogs, notices or logs; no mail app shows `No email app found`.
  - `Join Discord` — outline speech bubble (generic, no Discord logo); external
    row (external-arrow glyph); launches `ACTION_VIEW` for bare
    `https://discord.gg/C4tnfaMdmk` via `SupportLinks`; opens the invite page
    externally only — no automatic join or success claim; same `No browser
    found` fallback. Discord is a secondary community link, not a third
    support ask.
  - `Licences` — neutral page outline; in-app row (`ThinArrowIcon`); opens the
    existing minimal `Licences` notice screen with content unchanged and back
    label `About Shabgah`.
- Both external URLs live only in pure `domain/SupportLinks.kt`; no URL ever
  appears in visible UI, accessibility, dialogs, notices, Toasts or logs.
  `ACTION_VIEW` opens an external handler (browser or installed app), not a
  guaranteed browser; the app does no connectivity check, error dialog or
  in-app fallback. External rows never add an in-app destination or back-stack
  entry; `ABOUT -> HOME`, `LICENCES -> ABOUT`. No `INTERNET` permission, no
  `<queries>`, no WebView/Custom Tabs/social SDK/dependency.
- **Scope guard (restated 2026-12-22):** About Shabgah = version meta + one
  static prayer ask + exactly these five rows; no settings creep; donations,
  website links, in-app browser, social SDKs and network permission are
  permanently excluded from About. Row heights are deliberately different by
  surface: Home index rows 56dp min, About detail rows 64dp min. Icon reuse
  (open book for Choose Juz/How to use, page for Witr/Licences) is accepted
  because the visible labels carry meaning. All icons/arrows decorative.

### Licences & feedback / Duas / Witr

- Minimal `Licences` detail (replaces rich `Sources & credits`; long source
  prose stays in the repo): QPC Hafs text (KFGQPC licence/credit) + QUL link,
  Quranpedia Hafs Nastaliq credit (dump 2026-12-16) + link, quran-meta MIT,
  KFGQPC Nastaleeq/EULA credit + link, OFL font notices and page layout note;
  offline app, no network permission; full licence texts are bundled under
  `assets/licenses/`; opened from `About Shabgah`, back label `About Shabgah`
  returns to About (an old/restored `LICENCES` route also returns About; no
  persisted origin).
- Reading mode On indicator: quiet label + 6dp dot + explicit `On`/`Off` text,
  no full-button accent fill/border; pressed state uses shared pressed fill.
- `Send feedback` lives on `About Shabgah`: launches `ACTION_SENDTO` `mailto:`
  with fixed subject `Shabgah feedback`; no body/device data; address lives
  only in `FeedbackMail.kt`; no mail app shows `No email app found`.
- Duas (ADR 0009 Witr screen, implemented 2026-12-17; Duas index added
  2027-01-01, revised same day): Home row `Duas` opens the Duas index;
  each item opens a detail screen (title + Arabic + back to Duas; system
  back mirrors the pure back policy: detail -> Duas -> Home). Details, in
  night order: `Tahajjud Dua` (Bukhari 1120 matn, `DuaText.TAHAJJUD`),
  `Witr Qunoot` (codepoint-exact user-supplied text, unchanged),
  `Laylatul Qadr Dua` (owner-verified Ibn Majah 3850 wording,
  `DuaText.LAYLATUL_QADR`). Surah Al-Qadr was briefly included then
  removed by the owner the same day (two duas for now). Arabic only on
  the detail itself, no translation/transliteration/source prose; the one
  addition (owner decision 2027-01-01, superseding the no-source-line
  lock for this element) is a small tappable reference line under the dua
  (`Sunan Abi Dawud 1425` / `Sunan Ibn Majah 3850` / `Sahih al-Bukhari
  1120`) opening the hadith screen: reference title, the occasion in
  English, the translated dua as a readable block, and a
  `Read on Sunnah.com` external button (owner revision 2027-01-01: no
  Arabic on that screen - the complete hadith is on Sunnah.com)
  (`ACTION_VIEW`, `No browser found` fallback; app has no INTERNET).
  Back from a hadith screen returns to its dua. Active mushaf font and
  persisted global text size, RTL, starts at top, scrolls vertically;
  details and hadith screens stay awake (index does not); no Display
  sheet, no dimmer and no reading-mode guard.

### Khatm complete / Al-Kahf end

- Calm centered state, no celebration. Khatm: `Khatm complete` and quiet
  `Start a new cycle`. Al-Kahf: `End of Al-Kahf` / `Page 12 of 12`, return to
  Home.

## Reading and counting rules (ADR 0006)

- One saved reading position (last scroll position). Jumping from Choose Juz
  moves to that Juz start but credits no skipped pages.
- Scrolling forward past a page's end completes it: its ayat and pages count
  for tonight; its page enters the 604-bit unique cycle set. Re-reads count
  toward tonight only.
- No inference of attention from scroll speed or dwell time. Progress records
  pages moved through sequentially, not a claim about reading quality.
- Juz boundaries are page-based: Juz 1 pages 1–21; Juz 2 22–41; Juz 3 42–61;
  Juz 4 62–81; Juz 5 82–101; Juz 6 102–120 (19); Juz 7 121–141 (21); Juz 8–9
  142–181; Juz 10 182–200 (19); Juz 11 201–221 (21); Juz 12–29 222–581 (20
  each); Juz 30 582–604 (23). Shared pages p62, p121, p201, p502 start a Juz
  partway down and are assigned to the later Juz.
- Al-Kahf pages 293–304 are excluded from all Quran progress/plan totals.

## Canonical sample data

Use this identical set in fixtures/mockups:

- Place/position: Juz 4, Page 9 of 20 (page 70 of 604); 11 pages left in Juz 4.
- Tonight: 8 pages, **62 ayat** (pages 62–69 end markers), Juz 4 in progress.
  Progress meta joins them as `62 ayat · Juz 4, page 9 of 20`.
- Completed Juz: 1, 2, 3 (`Juz 1 · Juz 2 · Juz 3`).
- Last 7 nights: 8, 6, 7, 0, 9, 5, 7 = 42, average 6 pages/night
  (`Average 6 pages a night`).
- Plan: 30 nights, Night 12 of 30; 69 unique pages completed, 535 remaining;
  18 nights after tonight → 535 / 18 ≈ 30 pages/night; recent pace 535 / 6 ≈
  89 more nights, around mid-March 2027.
- Al-Kahf sample: Page 3 of 12, 9 pages left.
- Night boundary: local noon to next local noon keyed by the evening's
  `LocalDate`; Friday is device local date at render time.

## Icon (final, approved 2026-12-16)

**Concept 3 — "crescent made from a page".** Ivory (`#F1EDE5`) page-form mark
on a `#090909` night tile; clean flat vector shapes, readable at 48px, tested
under circle/squircle masks; no text, religious props or gold. Source files:
`docs/brand/shabgah-concept-3.svg`, `.vectorcraft`, `-preview.png`. Launcher
mipmaps (`ic_launcher.png` 36–192px) are rasterized from the SVG with a
full-bleed `#090909` background. Adaptive/monochrome launcher variants are not
created yet.


## Hands-on Reading mode tour (ADR 0011)

- One-time contextual coach-mark tour on the first **Continue** tap from Home
  on a fresh install (main reader opens directly into the practice tour with
  Reading mode On in memory); existing state treated seen; Al-Kahf/Witr and a
  later Reading mode `On` never auto-start it. Replayable from `About Shabgah`
  → `How to use` (Home's fifth `About` row).
- Four short cards (15/22sp TextPrimary on `#1E2224` SurfaceRaised card,
  `#5F6B70` border, 12dp radius, action `#3E6558`/`#8FBFAE` for Next/Done,
  quiet transparent Skip, 48dp targets), bottom-center above footer/status
  slot; `Skip` and `Next`/`Done` always available; no timers/pulse/confetti.
- Cutouts: steps 1-2 cut out reader content so a real short drag/long-press
  works; step 3 cuts out the real Reading mode toggle; step 4 full quiet scrim.
  Four consuming scrim regions, no animation, reduced-motion safe.
- Practice-only: repository state is never written during the tour; pre-tour
  place/mark/counts/reading-mode restored in memory on Skip/Done/Back.

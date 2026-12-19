# Handoff prompt — implement approved Home 01 Quiet Index refined

Copy the block below into the next OpenCode thread opened in `~/apps/shabgah`.
Design approval and documentation are complete; **do not redesign** — implement
the approved target.

```markdown
You are working in `~/apps/shabgah` (Shabgah, offline Android Quran reader,
Kotlin 2.2.20 / Jetpack Compose, single `:app` module). The Home redesign was
approved on 2026-12-16 as a design-only pass. Your job in this thread is to
implement it in app code, verify it, and update docs only where the
implementation differs. Do not commit or push unless the user asks.

Read first (in this order):
1. `docs/design.md` — especially the updated Tokens, Typography, Layout, and
   **Home — approved 2026-12-16** sections. This is the target spec.
2. `docs/state.md` — top summary + decision log “Home 01 Quiet Index refined,
   approved — implementation pending”.
3. `docs/design/home-variants/README.md` — approved rationale, palette table,
   exact measurements, interaction/state notes.
4. `docs/design/home-variants/01-quiet-index.png`,
   `01-quiet-index-detail.png`,
   `states/01-quiet-index-growth-4rows.png` (for 4-row layout spacing; do NOT
   add the 4th row to UI yet),
   `states/01-quiet-index-states.png` (first-run stacked card, Friday card,
   Uthmani specimen), `states/01-continue-color-studies.png`.
5. Current code: `app/src/main/java/io/github/hammer1900/shabgah/ui/HomeScreen.kt`,
   `Components.kt`, `Icons.kt`, `ShabgahTheme.kt`,
   `ProgressScreen.kt` (Sources & credits row), and `data/PageAsset.kt` /
   `domain/SurahPages.kt` for data.
6. `AGENTS.md` for build/verify commands and locks.

Important working-tree note: the tree already contains an earlier UI/UX pass
(and docs updates) as uncommitted changes. Inspect actual files on disk; do not
revert unrelated changes. `docs/design.md` now describes the approved target
while app code still has the earlier Home — close that gap.

## What to implement

### 1. Palette tokens (`ui/ShabgahTheme.kt`)
Keep all existing tokens. Add the approved Home action + tinted-night tokens:
- `ActionSurface = #3E6558` (Continue card resting fill)
- `ActionSurfacePressed = #325248` (Continue card pressed fill)
- `OnActionSecondary = #D9EDE6` (caption, Continue arrow, progress fill on action surface)
- `ActionTrack = #2A4A40` (progress track inside action surface)
- `BorderStrongTint = #55746A` (Home index group / Friday card 1dp outline)
- `BorderSubtleTint = #24332F` (Home inset row dividers)
- `IconTint = #8AA79D` (Home row outline icons)
- `ArrowTint = #7F9E94` (Home row thin arrows)
Reuse existing `Accent #8FBFAE` for the Continue keyline, `TextPrimary`,
`ReaderInk`, `TextSecondary`, `Pressed #232A2C`, `Surface #141719`, `Ground
#000000`. No other colors.

### 2. Thin arrow icon (`ui/Icons.kt`)
Replace the heavy 20dp chevron on Home with the approved thin shafted right
arrow: 16×8.7dp ink inside a 20dp box, 1.5dp stroke, round caps and joins.
At 20dp box coordinates (derived from the design's 60px box / 3):
- shaft: (2,10) -> (18,10)
- head: (11.67,5.67) -> (18,10) -> (11.67,14.33)
Tint parameter, color from caller; on Home: `#D9EDE6` inline after Continue,
`#7F9E94` in rows/Friday card. Replace `ChevronRightIcon` usage on Home; for
icon-family coherence update shared right-chevron affordances across screens
(e.g. `Components.kt` `RowAction`, Progress/Choose Juz/Credits uses) with the
same arrow, keeping accessible names/roles. Back arrow stays as is.

### 3. Fix row vertical centering (`ui/Components.kt` + `Progress`)
- `Pressable` currently defaults to `ContentAlignment.TopStart`. Ensure
  `RowAction` and any Home row content are vertically centered inside their
  target (`contentAlignment = Center`, inner Row `fillMaxHeight` with
  `heightIn(min = ...)` / proper height) so icon, label and arrow sit on the
  visual centerline.
- Fix Progress → `Sources & credits` row (uses `RowAction`) with the same
  centered pattern. Don't otherwise redesign Progress/Choose Juz/Credits.

### 4. Rebuild Home (`ui/HomeScreen.kt`) to approved “01 Quiet Index refined”
Keep existing data logic (`firstRun`, `SurahPages.namesForPage`,
`arabicNamesForPage`, `JuzPages.forPage`, fraction `pageInJuz/pageCount`,
`isFriday`, `AlKahfEngine.pageIndex`, basmalah from `PageAsset.basmalah()` for
active script, active font/script line-height multiplier). Keep existing copy
locks: no plan line, no Tonight summary, no page-in-Juz/pages-left repeats, no
new screens, no bottom nav, no religious clichés, no gradients/shadows/glow,
true black.

**Removed:** tall-layout `Arrangement.SpaceBetween` three-child layout and the
unrelated short-layout spacing. Use one composed vertical layout with fixed
gaps and `safeDrawingPadding()`, 24dp side margins; if height/font scale/landscape
does not fit, the same column scrolls (`verticalScroll`), never `SpaceBetween`.

**Header (keep liked title page):** centered approved Concept 3 mark (visible
glyph ~32dp in the 44dp slot; keep `ic_brand_mark.xml` unchanged; adjust layout
size if needed), 10dp gap, `Shabgah` Literata 28/34sp `#F1EDE5`, 16dp gap,
verified basmalah (verbatim from page-1 asset via `PageAsset.basmalah()`) at
34sp in the active mushaf font, reader ink `#ECE5D9`, min-height 72dp box. No
other ornament/copy.

**Continue chapter-opener card (single hero action):**
- 312dp wide (full content width), height 160dp for the normal state; 12dp
  radius; fill `ActionSurface #3E6558`; 1dp keyline `#8FBFAE`; pressed fill
  `#325248`; whole card one `Pressable` button with accessible name/role;
  padding 24dp.
- Left: `Continue` Literata 32/38sp `#F1EDE5` (first run `Begin Juz 1`), with
  the thin arrow inline after it (8dp gap) in `#D9EDE6`; caption 14/20sp in
  `#D9EDE6` naming the current surah only: `Surah An-Nisa` (first run `Surah
  Al-Fatihah`; multiple surahs joined ` · ` without `Surah` prefix).
- Right: on single-surah pages, Arabic surah title at **36sp** in the active
  mushaf font (`mushafFontFamily(script, font)`), reader ink `#ECE5D9`,
  right-aligned to the 24dp content edge, vertically centered above the
  progress line, using script line-height multiplier (Indo-Pak 2.05×,
  Uthmani 1.7×). Hidden when `arabicNamesForPage(page).size != 1`.
- Bottom: 3dp progress line inset 24dp, fill `#D9EDE6` on `ActionTrack
  #2A4A40` at fraction `pageInJuz / range.pageCount` (13/20 = 65% for the
  reference page 94; 1/21 first run).
- First run / long-title fallback: when `Begin Juz 1` + arrow + Arabic title
  collide (definitely first run; measure width or rule on `firstRun`/measured
  widths), stack the Arabic title 36sp right-aligned above the English block in
  the same action surface; card height hugs (~188dp), progress line at 1/21;
  never shrink, clip or truncate. Verify multi-surah (`Al-Isra · Al-Kahf`)
  hides Arabic title and keeps layout clean.

**Index group (composed index, not floating cards):**
- Directly below hero: one container surface `#141719`, 1dp `#55746A`
  outline, 12dp radius, full width.
- 64dp rows, full-width buttons, pressed fill `#232A2C`, no ripple/layout
  shift, accessible names from labels, content vertically centered on 24dp
  grid: leading 20dp outline icon in `#8AA79D` (OpenBookIcon/BookmarkIcon/
  ProgressBarsIcon), label Source Sans 3 16/24sp SemiBold `#F1EDE5`, trailing
  thin arrow `#7F9E94` aligned to 24dp right edge.
- Rows now: `Choose Juz`, `Al-Kahf`, `Progress` (do NOT add a 4th row yet).
  Between rows: 1dp `#24332F` dividers inset 24dp left/right (`x=24dp..288dp`).
- Structure rows as data/list so a 4th row can slot in later: future row
  (`Witr` / `Duas`) awaits verified Arabic text + final label/icon; growth
  check shows 4 rows fit tall layout with header top safe+~46dp,
  header->hero 40dp, hero->index 24dp, bottom ~50dp; 5+ rows scroll one column.
- Do not add any Witr/Duas text or placeholder row to the real UI in this pass.

**Friday card:**
- Only when `isFriday`, below index group: `Surah Al-Kahf` card, 12dp radius,
  surface `#141719`, 1dp `#55746A`, min height 76dp, 24dp internal grid,
  pressed `#232A2C`, whole card one button. Literata 20/26sp `Surah Al-Kahf`,
  meta 14/20sp `Page $alKahfIndex of 12` (`Page 3 of 12` canonical sample),
  Arabic `الكهف` (from `SurahPages.arabicName(18)`) 20sp in active mushaf font
  reader ink right-aligned, thin arrow `#7F9E94`; opens Al-Kahf. Friday must
  scroll/tighten gaps rather than clip or pin to gesture inset.

**Rhythm / adaptive behavior:**
- 3-row tall portrait (reference 360×820dp, safe top 36/bottom 32dp): header
  block starts ~58dp below safe top; header->hero 56dp; hero->index 32dp;
  remaining bottom margin ~78dp (balanced, not SpaceBetween). Card top y≈326dp
  from screen top, index top y≈518dp, index end y≈710dp inside 788dp safe end
  (check visually against `01-quiet-index.png`).
- For short height, landscape, large system font scale: one vertical scroll
  column with same order, fixed 24/32/20-style gaps, safeDrawingPadding; rows
  remain 64dp (≥48dp target), labels wrap not clip, hero uses stacked fallback
  where needed. No nested scroll/horizontal scroll.
- Press feedback 120–150ms, no ripple/layout shift. Optional entry fade as one
  160ms block (no stagger/scale/parallax); reduced motion must cut instantly.
  Progress line updates once over 200ms after return or jumps instantly with
  reduced motion. No decorative loops.
- Do not change Reader, Display panel, Choose Juz flow, Progress data,
  models, schema, counting, or navigation.

## Verify
- `./gradlew --no-daemon testDebugUnitTest assembleDebug` green.
- `$HOME/Android/Sdk/build-tools/36.0.0/aapt2 dump permissions
  app/build/outputs/apk/debug/app-debug.apk` — no INTERNET permission.
- Visual/structural checks: compare against
  `docs/design/home-variants/01-quiet-index.png`,
  `01-quiet-index-detail.png`, `states/01-quiet-index-states.png`, and
  `states/01-quiet-index-growth-4rows.png` (layout geometry only; don't add row).
  Verify Home rows & Progress `Sources & credits` labels/icons/arrows are
  vertically centered; all taps ≥48dp; 8dp gaps between independent controls;
  pressed fills; no clipping of 36sp Arabic surah title (`النساء`, long names,
  Uthmani faces), first-run stacked card, Friday card, multi-surah page hides
  Arabic title, Indo-Pak + Uthmani script switch/line-height, landscape/short/
  large font scroll, reduced motion.
- If you can reach the TECNO device, capture a cropped app screenshot (no
  status/nav bars) in dark-room brightness; otherwise report what remains for
  device verification. Do not restore/reset user data without backing it up.
- Update docs only if implementation details differ from `docs/design.md`;
  no commits/tags/pushes without user consent.

Stop when implementation + checks are complete and report what changed, commands
run, screenshots/evidence, and anything left open (Witr/Duas row, TECNO checks).
```

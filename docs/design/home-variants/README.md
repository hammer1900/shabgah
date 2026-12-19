# Shabgah — Home screen design directions (01 revised + celadon action surface)

**Status:** **APPROVED 2026-12-16** (user: “Alhamdulillah!! this is much
better”). Design/documentation only; the code pass happens in the next thread —
see [`HANDOFF.md`](HANDOFF.md). No Android code was changed during design. No
commits were made. Mockups show the black app surface only (the separate Android
13 splash backdrop bug is deliberately excluded).

**Revisions (2026-12-16, after user feedback):**
1. **01 Quiet Index** chosen and refined: heavy 20 dp chevrons replaced by a
   refined 16×8.7 dp thin shafted arrow (1.5 dp stroke); Continue card became a
   chapter opener with generous Arabic surah title (36 sp) and inline arrow;
   rows/dividers aligned to the 24 dp internal grid; 4-row growth check added.
2. **Primary action color added and integrated:** the Continue card uses a
   muted celadon **action surface**, and the surrounding Home neutrals now share
   a subtle celadon-tinted night family so the card belongs to the system rather
   than sitting on it. Base palette tokens stay intact; six semantic action /
   tinted-neutral tokens are added (see below). A four-treatment color study is
   included at [`states/01-continue-color-studies.png`](states/01-continue-color-studies.png).

**Preview:** [`contact-sheet.png`](contact-sheet.png) ·
**01 detail crop:** [`01-quiet-index-detail.png`](01-quiet-index-detail.png) ·
**Handoff prompt:** [`HANDOFF.md`](HANDOFF.md)

| # | Variant | Main artboard (1080×2460) | State sheets |
|---|---|---|---|
| 01 | **Quiet Index · refined** (chosen) | [`01-quiet-index.png`](01-quiet-index.png) | [`states/01-quiet-index-states.png`](states/01-quiet-index-states.png) · [`4-row growth check`](states/01-quiet-index-growth-4rows.png) · [`color studies`](states/01-continue-color-studies.png) |
| 02 | Mushaf Cover | [`02-mushaf-cover.png`](02-mushaf-cover.png) | [`states/02-mushaf-cover-states.png`](states/02-mushaf-cover-states.png) |
| 03 | Night Editorial | [`03-night-editorial.png`](03-night-editorial.png) | [`states/03-night-editorial-states.png`](states/03-night-editorial-states.png) |
| 04 | Compact Night Instrument | [`04-compact-night-instrument.png`](04-compact-night-instrument.png) | [`states/04-compact-night-instrument-states.png`](states/04-compact-night-instrument-states.png) |

Tool source: [`shabgah-home-variants.figcraft`](shabgah-home-variants.figcraft)
(FigCraft format; original working copy at
`~/Documents/ArtCraft/Agents/FigCraft/shabgah-home-variants.figcraft`).

---

## Palette for the primary action (explicit extension)

Base tokens stay intact (ground `#000000`, surface `#141719`, border subtle
`#2C3134`, border strong `#5F6B70`, text primary `#F1EDE5`, secondary `#B0ACA4`,
muted `#8F8D87`, reader ink `#ECE5D9`, accent `#8FBFAE`, accent soft `#263631`,
pressed `#232A2C`). Added for 01’s action + tinted night system:

| New semantic token | Value | Role | Verified contrast |
|---|---|---|---|
| `ActionSurface` | `#3E6558` | Continue card resting fill (muted celadon 600) | shape vs black 3.21:1; ivory text 5.61:1; reader ink 5.23:1 |
| `ActionSurfacePressed` | `#325248` | Continue card pressed fill (no shift, 120–150 ms) | ivory 7.38:1; reader ink 6.89:1; visibly darker than resting |
| `OnActionSecondary` | `#D9EDE6` | Caption, thin arrow, progress fill on action surface | 5.36:1 on `#3E6558` |
| `ActionTrack` | `#2A4A40` | Progress track inside action surface | subtle track against `#3E6558`, like original track/surface pair |
| keyline | `Accent #8FBFAE` (existing) | 1 dp Continue card outline | 3.19:1 against `#3E6558`; 8.77:1 on surface |
| `BorderStrongTint` | `#55746A` | Index group / Friday card outline | 3.51:1 on `#141719`; 4.09:1 on black |
| `BorderSubtleTint` | `#24332F` | Inset row dividers | 1.36:1 on surface (subtle divider, same role as before) |
| `IconTint` | `#8AA79D` | Row outline icons | 6.94:1 on `#141719` |
| `ArrowTint` | `#7F9E94` | Row thin arrows | 6.19:1 on `#141719` |

Rationale (Impeccable colorize + system integration): the strongest brand color
owns a deliberate role, but it must belong to one material family. Celadon now
owns the primary action surface **and** tints the Home neutral family (card
outlines, dividers, icons, arrows) toward the same hue. Rows are no longer
neutral gray next to a green island — they are the quiet level of the same
celadon-night palette, and the Continue card is its lit action level. Secondary
action ink is derived from the surface hue (`OnActionSecondary`) rather than
generic gray; header/basmalah remain ivory on true black. The four-treatment
study compares:
- **A · Deep celadon** `#263631` fill + accent keyline — quietest, dark-room safe;
- **B · Muted celadon** `#3E6558` fill + `#D9EDE6` ink + accent keyline —
  **chosen**; clear focal action, still low-luminance and calm;
- **C · Solid celadon** `#8FBFAE` fill + `#0B1210` ink — maximum visibility but
  rejected as a large bright fill in a dark room;
- **D · Graphite + celadon ink** `#141719` fill + accent keyline/type — rejected
  because color is scattered into outline/type rather than owning the action.

Pressed state: hero darkens to `#325248`; rows still use `#232A2C` pressed fill
(no ripple, no layout shift). With reduced motion, states switch instantly.

---

## Common ground in every other artboard

- **Device canvas:** 1080×2460 px = 360×820 dp at 3× (TECNO Spark 20 Pro class),
  true-black `#000000` ground, no status/navigation bars drawn. Safe area:
  108 px (36 dp) top, 96 px (32 dp) bottom, 72 px (24 dp) side margins, 936 px
  content width.
- **Typography (real repo fonts):** Literata `literata.ttf` 400 (wordmark
  28/34 sp, hero 32/38 sp, Friday title 20/26 sp); Source Sans 3
  `source_sans_3.ttf` 400/600 (meta 14/20 sp, rows 16/24 sp at 600); KFGQPC
  Nastaleeq `kfgqpc_nastaleeq.otf` (Indo-Pak basmalah 34 sp at 2.05× leading =
  209 px at 3×, Arabic surah titles); Noto Naskh Arabic (Uthmani basmalah
  specimen 34 sp at 1.7× leading = 173 px at 3×). Amiri Quran and Scheherazade
  New remain the other active Uthmani choices.
- **Approved brand mark:** vector paths from `docs/brand/shabgah-concept-3.svg`
  / `res/drawable/ic_brand_mark.xml` (ivory `#F1EDE5`, three page-form shapes).
  Unchanged asset; display size 32 dp glyph in refined 01.
- **Main artboard state:** `Surah An-Nisa` / `النساء`, Juz 5, page 13 of 20
  (page 94), progress 13/20 = **65 %** (514.8 px of 792 px), single-surah page.
  Indo-Pak basmalah 1:1 from `assets/quran/indopak/pages/001.json`:
  `بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ`. All basmalah text layers in the
  saved FigCraft source were checked programmatically against the page-1 assets
  (Indo-Pak and Uthmani), including KFGQPC's sukun on ya.
- **State sheets (`states/`):** first run (`Begin Juz 1`, `Surah Al-Fatihah`,
  `الفاتحة`, 1/21), Friday (`Surah Al-Kahf`, `Page 3 of 12`, `الكهف`),
  multi-surah `Al-Isra · Al-Kahf` (Arabic title hidden), Uthmani basmalah 1:1
  specimen `بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ` in Noto Naskh, pressed/motion/adaptive notes.

---

## 01 — Quiet Index · refined (chosen)

**Thesis:** A quiet title page in one celadon-tinted night palette with one
unmistakable primary action: a muted celadon chapter-opener Continue card above
one celadon-keylined index group of centered 64 dp rows with refined thin
arrows — no voids, no floating boxes, no disconnected color block.

**Main artboard:** [`01-quiet-index.png`](01-quiet-index.png) ·
**Detail:** [`01-quiet-index-detail.png`](01-quiet-index-detail.png) ·
**States:** [`states/01-quiet-index-states.png`](states/01-quiet-index-states.png) ·
**Growth check:** [`states/01-quiet-index-growth-4rows.png`](states/01-quiet-index-growth-4rows.png) ·
**Color study:** [`states/01-continue-color-studies.png`](states/01-continue-color-studies.png)

- **Composition (px at 3×):**
  - Header: centered Concept 3 mark (32 dp glyph), Literata wordmark 28/34,
    verified basmalah 34 sp in a 72 dp min-height box, y=282..810.
  - **Continue chapter-opener card** 936×480 at y=978, 12 dp radius, 1 dp
    `#8FBFAE` keyline on **`#3E6558` action surface**. Left: `Continue`
    Literata 32/38 `#F1EDE5` at x=72 y=104; inline thin arrow in `#D9EDE6`
    (ink 522..570); `Surah An-Nisa` 14/20 `#D9EDE6` at y=236. Right: `النساء` at
    36 sp / 221 px, right-aligned on the 24 dp content edge, `#ECE5D9`,
    vertically centred above the progress line. Progress line 3 dp at y=399:
    `#D9EDE6` fill on `#2A4A40` track, inset 24 dp.
  - **Index group** 936×576 at y=1554 (surface `#141719`, 12 dp radius, 1 dp
    `BorderStrongTint #55746A`): three 64 dp rows; icon x=72 (`IconTint
    #8AA79D`), label x=174 (ivory), refined arrow `ArrowTint #7F9E94` ink right
    edge x=864; dividers inset 24 dp (`x=72..864`, 1 dp `BorderSubtleTint
    #24332F`); row content vertically centred (same fix pattern as Progress →
    Sources & credits). Friday card uses the same tinted outline and arrow.
  - **Refined arrow:** custom shafted arrow, 16×8.7 dp ink, 1.5 dp stroke, round
    caps/joins; muted `#8F8D87` in rows, `#D9EDE6` after Continue. Replaces the
    heavy 20 dp chevron.
  - Balanced vertical score: top safe gap ≈ 60 dp, header→card 56 dp,
    card→index 32 dp, bottom ≈ 78 dp; no `SpaceBetween`.
- **How it solves the diagnosis:** fused index group with centered rows and
  inset rule; fixed gaps replace flex voids and bottom pinning; hero card is
  the only celadon surface, so the whole button captures attention as the single
  primary action; the Arabic title gives the card a book-chapter identity.
- **What it keeps:** true black, Concept 3 mark, Literata wordmark, verified
  basmalah as the only ornament, one Continue hero, three icon rows, Friday
  card, palette family, type families/weights, 12 dp radius, 3 dp progress
  line, 24 dp margins.
- **States & growth:**
  - First run: stacked chapter card 936×564 in the same action surface (Arabic
    `الفاتحة` 36 sp top-right, `Begin Juz 1` + arrow below, caption, 1/21 line).
  - Friday: `Surah Al-Kahf` card 936×228, surface `#141719` with tinted
    `#55746A` outline, same 24 dp grid and `#7F9E94` thin arrow, `Page 3 of
    12`, `الكهف`.
  - **4-row growth check:** full Home with index group 936×768 (four 64 dp
    rows: `Choose Juz`, `Al-Kahf`, `Progress`, `Witr`), action surface on hero,
    46/50 dp outer gaps, header→hero 40 dp, hero→index 24 dp. Fourth row uses a
    neutral page outline icon; `Witr` is an example label pending verified dua
    text and final naming (`Witr` vs `Duas`). 5+ rows scroll as one column.
- **Tradeoffs/risks (approved with awareness):**
  - Palette extension (`ActionSurface`, `ActionSurfacePressed`,
    `OnActionSecondary`, `ActionTrack` + tinted neutrals `BorderStrongTint`,
    `BorderSubtleTint`, `IconTint`, `ArrowTint`) approved; base tokens
    unchanged.
  - 36 sp Arabic surah title on Home (from 20 sp) — approved Home-only display
    step.
  - Hairline-divided rows instead of 8 dp gaps (Choose Juz list pattern).
  - New arrow icon should replace shared chevrons across screens for coherence.
  - If `#3E6558` feels too bright in a pitch-dark room, study **A** `#263631`
    is the quieter same-layout fallback (contrast still high, less surface
    color).
- **Tool source frames:** `01 Quiet Index — refined — An-Nisa` (id 210),
  `01 Quiet Index refined — states & notes` (id 233),
  `01 Quiet Index — growth check (4 rows, Witr)` (id 254),
  `Continue — color studies (task)` (id 281). Archived originals: ids 10, 111.

---

## 02 — Mushaf Cover

**Thesis:** The reading card becomes a book cover: the Arabic surah title is
the unmistakable centered centrepiece above quiet English UI, with the masthead
set as a horizontal lockup and the index tightened to 56 dp rows.

**Main artboard:** [`02-mushaf-cover.png`](02-mushaf-cover.png) ·
**States:** [`states/02-mushaf-cover-states.png`](states/02-mushaf-cover-states.png)

- **Composition:** horizontal masthead (40 dp mark + wordmark), centered
  basmalah → cover card 936×900 with `النساء` at 52 sp / 320 px, hairline,
  centered `Continue` + chevron, `Surah An-Nisa`, progress line → one index
  group 936×504 with three 56 dp rows.
- **Tradeoffs/risks:** 52 sp Arabic display proposal; tall cover card scrolls on
  short/landscape/large-font; hairline rows share dividers.
- **Tool source frames:** ids 33 and 132.

---

## 03 — Night Editorial

**Thesis:** Asymmetric night-editorial composition: left masthead, right-aligned
basmalah, an editorial hero where Continue and the Arabic title share the stage,
and a quiet open hairline ledger for the three destinations.

**Main artboard:** [`03-night-editorial.png`](03-night-editorial.png) ·
**States:** [`states/03-night-editorial-states.png`](states/03-night-editorial-states.png)

- **Composition:** left masthead + rule, right-aligned basmalah, hero card
  936×630 (Continue + chevron left, `النساء` 36 sp right, progress line), open
  ledger of three 64 dp rows framed by strong top/bottom rules.
- **Tradeoffs/risks:** open ledger has no side borders (tap clarity relies on
  pressed fill); 36 sp Arabic proposal.
- **Tool source frames:** ids 57 and 154.

---

## 04 — Compact Night Instrument

**Thesis:** One coherent one-handed instrument: the header sits above a single
docked panel that joins the Continue hero and three centered destinations, with
an even 26–28 dp rhythm from masthead to bottom — no dead zones, thumb-reachable.

**Main artboard:** [`04-compact-night-instrument.png`](04-compact-night-instrument.png) ·
**States:** [`states/04-compact-night-instrument-states.png`](states/04-compact-night-instrument-states.png)

- **Composition:** centered masthead → one strong-bordered surface 936×1305:
  240 dp hero (Continue + chevron left, `النساء` 36 sp right, progress line) +
  three 64 dp rows with hairline dividers.
- **Tradeoffs/risks:** denser panel; rows touch at dividers; first run / long
  titles use stacked fallback.
- **Tool source frames:** ids 82 and 177.

---

## Why rows — and how Home grows for Witr / Duas later

Rows are not a lock; they are a deliberate fit, and they are one composed index
group, not floating cards.

- **Growth path:** the same index group absorbs a 4th row (`Witr` / `Duas`) at
  64 dp without changing the composition — proven in
  [`states/01-quiet-index-growth-4rows.png`](states/01-quiet-index-growth-4rows.png).
  Four rows fit the reference screen with balanced 46/50 dp outer gaps; five or
  more rows scroll as one column. Each row stays a ≥ 48 dp labelled target with
  icon, label and refined arrow.
- **Alternatives rejected:** 2×2 tile grid (card-grid feel, smaller labels);
  bottom navigation/tab bar (locked out, heavy, competes with hero); hidden
  “More” menu (extra layer, hides Witr at 2 a.m.); bare text footer links (weak
  dark-room affordance).
- **Later option if the list grows past 5–6 entries:** compress to 56 dp rows
  in the same hairline list; still one vertical index, never a grid or bottom
  bar.

---

## Interaction, state, and adaptive notes

- **Pressed states:** Continue card darkens `#3E6558 → #325248`; index/Friday
  rows use `#232A2C`; 120–150 ms; no ripple or layout shift. Whole Continue
  card is one button; labels provide accessible names.
- **Entry motion idea:** Home content fades in as one block over 160 ms ease-out
  on black (no stagger, scale, parallax or loop); reduced motion cuts instantly.
- **Progress line:** 3 dp `#D9EDE6` on `#2A4A40` inside the action surface;
  width = `pageInJuz / pageCount` (13/20 main, 1/21 first run); updates once
  over 200 ms after returning from reader; reduced motion jumps directly. Never
  the only indicator (surah name is textual).
- **Short height / landscape / large font:** one `verticalScroll` column with
  `safeDrawingPadding()`, fixed gaps, rows stay 64 dp, labels wrap, hero stacks
  when English + Arabic collide; no nested or horizontal scrolling.
- **Multi-surah pages:** `Al-Isra · Al-Kahf`, Arabic title hidden.
- **Uthmani / active script:** active mushaf face for basmalah/titles; Indo-Pak
  KFGQPC 2.05× leading; Uthmani Noto Naskh / Amiri Quran / Scheherazade New 1.7×
  leading; pages/counts unchanged.
- **Friday:** `Surah Al-Kahf` card below index; `Page N of 12`; `الكهف`; opens
  Al-Kahf.
- **Witr / Duas:** add once verified Arabic is available; growth check reserves
  the row, neutral page icon and label position.

---

## Design guidance applied (Impeccable + ui-ux-pro-max)

- **Impeccable colorize:** named the emotional temperature (calm, grounded,
  unmistakable primary action in a dark room), audited surface/text/action
  roles, then gave celadon a deliberate region — the whole primary action
  surface — instead of scattering accents. Derived secondary ink from the
  surface hue, verified every pair numerically, rejected large bright solid
  fills for dark-room comfort, and kept rows quiet so one element owns
  attention. Also applied `craft-floor` / `polish` / `typeset` / `bolder`: one
  decisive move, 24 dp optical grid, thin one-weight arrow icon family, rendered
  3× verification with real state copy.
- **ui-ux-pro-max:** Swiss minimal hierarchy, 48 dp/8 dp interaction floor,
  dark-mode contrast, safe areas, stable pressed states, readable measure.

---

## Approved decisions (2026-12-16 — recorded for implementation)

1. **Palette extension approved.** Base palette tokens stay intact; added:
   action tokens `ActionSurface #3E6558`, `ActionSurfacePressed #325248`,
   `OnActionSecondary #D9EDE6`, `ActionTrack #2A4A40`; tinted-night neutrals
   `BorderStrongTint #55746A`, `BorderSubtleTint #24332F`, `IconTint #8AA79D`,
   `ArrowTint #7F9E94`; keyline reuses Accent `#8FBFAE`. Contrast verified;
   solid `#8FBFAE` fill rejected for dark-room brightness; study A `#263631`
   remains the quieter fallback if needed later.
2. **Arabic surah-title display size approved:** 36 sp / 221 px at 3× (line
   height 2.05× Indo-Pak; 1.7× Uthmani) on the Home Continue card only (from
   20 sp). Basmalah stays 34 sp; other type sizes/families/weights unchanged.
3. **Hairline-divided index group approved:** three (later four) 64 dp rows in
   one strong-bordered `#55746A` container with 24 dp inset dividers
   `#24332F`; rows are full-width targets with centered content and pressed
   fill `#232A2C` (same pattern as the Choose Juz list; no 8 dp gap between
   rows).
4. **Thin arrow icon approved:** 16×8.7 dp ink in 20 dp box, 1.5 dp stroke,
   round caps/joins; `#D9EDE6` inline after Continue, `#7F9E94` in rows.
   Replaces the heavy 20 dp chevron on Home; update shared right-chevron
   affordances consistently across screens in the code pass.
5. **Witr / Duas row — layout approved, content pending:** the same index group
   accepts a 4th 64 dp row (four fit the tall layout; 5+ scroll). Do **not**
   add the row to UI until verified Arabic text and final label (`Witr` vs
   `Duas`), copy and icon are confirmed; growth check uses `Witr` + a neutral
   page outline icon as a layout placeholder only.
6. **No other locks changed:** no new gradients/shadows/glass/clichés, no bottom
   navigation/tabs, no plan/Tonight lines, no page-in-Juz repeats, true black
   ground, targets ≥ 48 dp, visible pressed states, safe areas respected.
   First-run stacked fallback, Friday card, multi-surah behavior, Uthmani face
   swap and reduced-motion rules are recorded in `docs/design.md` Home section.

## Recommendation

**Approved: 01 Quiet Index · refined with the celadon action surface and
tinted neutral family.** The Continue element is unmistakably the primary action
because it is the lit level of the same celadon-night palette used by the rows,
not a foreign colored block. Rows stay quiet, and the 4-row growth path for
Witr/Duas is proven. Approve the semantic action/tinted-neutral tokens + 36 sp
Arabic title + new arrow before implementation. If `#3E6558` feels too present
in the dark, study A (`#263631` fill + accent keyline) keeps the same hierarchy
with less surface color.

---

## Tool source & asset notes

- **FigCraft source:** `docs/design/home-variants/shabgah-home-variants.figcraft`
  (copy of `~/Documents/ArtCraft/Agents/FigCraft/shabgah-home-variants.figcraft`).
  - `01 Quiet Index — refined — An-Nisa` (id 210, x=0, y=0)
  - `01 Quiet Index refined — states & notes` (id 233, x=0, y=2700)
  - `01 Quiet Index — growth check (4 rows, Witr)` (id 254, x=4800, y=0)
  - `Continue — color studies (task)` (id 281, x=4800, y=2700)
  - archived 01 originals: id 10 (y=6500), id 111 (y=9500)
  - 02–04 main and state frames: ids 33/132, 57/154, 82/177.
- **Exports:** FigCraft PNG at 1× frame scale.
  - Main 01–04: 1080×2460 RGBA, opaque `#000000` corners.
  - 01 state sheet 1080×2630; growth check 1080×2460; color studies 1080×2580.
  - `01-quiet-index-detail.png`: 1000×1300 crop of hero + rows at full pixels.
- **Text verification:** all Indo-Pak and Uthmani basmalah layers in the saved
  `.figcraft` match the page-1 assets; surah titles `النساء`, `الفاتحة`, `الكهف`
  match `SurahPages.kt`. No Quran text was invented, edited or truncated.
- **Fonts in source:** `literata.ttf`, `source_sans_3.ttf`,
  `kfgqpc_nastaleeq.otf`, `noto_naskh_arabic.ttf`, `amiri_quran.ttf`,
  `scheherazade_new.ttf` from `app/src/main/res/font/`.
- **Not modified:** `app/src/main/**`, `docs/design.md`, `docs/state.md`,
  `docs/adr/**`, tests, build files; no commits, tags or pushes.

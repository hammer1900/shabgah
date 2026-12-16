# Shabgah — design reference

Last updated 2026-12-16. Governed by
[ADR 0006](adr/0006-continuous-reader-and-revised-visual-system.md), which
supersedes the old brown palette, Preview/Place reader model and multi-screen
page turn rules. The Stitch exports in `docs/design/stitch/` are historical
references only; where they disagree with this file, this file wins.

**App name is locked: Shabgah (Urdu شب گاہ). The launcher icon is final (Concept 3, approved 2026-12-16): ivory page-form mark on a `#090909` night tile; source in `docs/brand/`.**
Do not put "Tahajjud" or a package name in product UI.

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
| Accent | `#8FBFAE` | muted celadon: progress bar, selected/current marker |
| Accent soft | `#263631` | pressed/selected surface |
| On accent | `#0B1210` | dark text on an accent fill |

- Text contrasts are ≥4.5:1 on their surface; control outlines ≥3:1. Only the
  user's own dimmer may lower effective brightness in the reader.
- Accent is sparse and never the only signal: selected/current states also use
  text or shape/position.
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
  14/20sp; meta 13/18sp. No ad-hoc sizes.
- **Arabic scripts and fonts:** ADR 0007 — default **Indo-Pak** (`QuranScript.
  INDOPAK`) for fresh installs and migrated v1/v2 state, with **Uthmani**
  selectable. Both scripts share the standard 604-page Madani page/Juz/ayah
  mapping (script/look only, not the source's 610-page print pagination).
  Indo-Pak: pinned Quranpedia KFGQPC Hafs Nastaliq text (dump 2026-12-16) with
  unmodified KFGQPC Nastaleeq font, ligature medallion ayah markers (Arabic-Indic
  digits), line-height 2.05×; Uthmani: Tanzil Uthmani + Noto Naskh / Amiri
  Quran / Scheherazade New, line-height 1.7×, unchanged FD3F…FD3E markers.
  Text size persists globally (20–44sp, default 30); text is never edited,
  dropped or shrunk to fit; no pre-broken display lines (stored line slots are
  metadata only). Uthmani crispness (KFGQPC Uthmanic Hafs + typography tuning)
  remains a separate later pass; QPC V2 page-glyph fonts are not ship-ready.
  Ahsanul Bayan fonts need permission.

## Layout and components

- Spacing scale: 4 / 8 / 12 / 16 / 24 / 32dp. Standard side margin 24dp
  (reader text may use 16–24dp). Radius 12dp for containers/buttons.
- Targets: minimum 48dp, minimum 8dp gap between adjacent targets; rows 56–64dp;
  primary card/button 64–136dp.
- Icons: one consistent outline icon set (e.g. Phosphor-style), 24dp in a
  48dp target; visible text label preferred for non-obvious actions. Icon-only
  controls need an accessible name.
- Components: one primary card style, one row style, one bottom sheet, one
  segmented/selection style. Every clickable has a visible pressed state and
  does not shift layout when pressed.
- Safe areas respected on all screens; no fixed bar covers content.
- Motion: native scroll physics; press feedback 120–150ms; sheet transition
  ~200ms ease-out; reduced motion respected. No forced page-flip animation,
  parallax, tilt, bounce or decorative loops.

## Screens

### Home

- Quiet `Shabgah` wordmark. No plan dashboard, bottom navigation or logo mark
  competing with content.
- One hero **Continue card** (surface, border strong, accent left edge):
  `Continue` small secondary; `Juz 4, page 9 of 20` Literata ~26sp primary;
  `11 pages left in this Juz` secondary. Whole card is one tap target with
  chevron/affordance. First run uses `Begin Juz 1`.
- Below it three clear bordered/labeled rows, 56dp, each with chevron and
  pressed state: `Choose Juz`, `Al-Kahf`, `Progress`. Not bare text.
- Friday only: `Surah Al-Kahf` card with page index below the rows.
- No plan line, no Tonight summary on exit. Home is always Home.

### Reader (main Quran and Al-Kahf)

- Immersive, screen-awake; status/nav bars hidden and restored on leaving.
- Top bar: `Home` left with visible control; `Display` right as labeled
  control (icon + text), 48dp. Al-Kahf adds an `Al-Kahf` label.
- Body: continuous vertical scrolling Arabic text in one scroll container;
  native drag/fling; natural wrapping at actual width/font/size; comfortable
  margins. No tap zones, carets, horizontal page swipes, edge turns or free
  page-turn animation.
- Bottom footer: thin accent progress bar; quiet `Juz N`, `Page X of Y`,
  `N pages left` (page-level facts). Juz/page updates happen quietly in the
  footer; no overlay banner, no page resize. Al-Kahf shows
  `Page 3 of 12` / `9 pages left` and no Juz/ribbon.
- Reader content is one continuous reading position. No Preview mode, no
  `Return to my place`, no `Start reading here`. Choose Juz opens directly at
  that Juz. Page boundaries are accounting boundaries; all ayah end markers on
  a page count atomically when the page is completed by scrolling past it.
  Jumping from Choose Juz credits no skipped pages. Rereads count toward
  tonight, never duplicate the 604-page cycle set. Reaching page 604 with gaps
  is a calm no-op; completing all 604 unique pages shows the calm Khatm
  complete state with `Start a new cycle`.
- Al-Kahf: separate saved position and end-of-track state; excluded from
  tonight/averages/plan/khatm totals.
- System back and top-bar Home both return directly to Home. The mandatory
  Tonight summary screen is removed.

### Display panel

- Standard bottom sheet opened by the labeled `Display` control: scrim,
  `Done`, tap-outside/back closes. Geometry is transient; position is
  preserved.
- **Brightness / `Dimmer`:** relative to the phone's current brightness.
  100% = current system brightness; slider dims to ~10% and never exceeds
  system brightness. Restore normal brightness on leaving the reader; not
  persisted.
- **Text size:** labeled slider or decrease/increase with visible value,
  applied on release/Done, persisted globally.
- **Script:** `Script` section above `Arabic font` with two 48dp selectable rows
  `Indo-Pak` and `Uthmani` (radio/selected semantics, accent-soft fill + accent
  border + check; not colour alone). Applies immediately and persists; keeps
  the current page, resets character offsets to 0 (both tracks), changes no
  counts. Target page asset loaded before commit; abort if missing.
- **Arabic font:** script-filtered list of license-cleared options, selected
  state shown by accent + check/label. Indo-Pak has one font, shown as a lone
  non-interactive selected row `KFGQPC Nastaleeq` (accessible selected label);
  Uthmani shows Noto Naskh / Amiri Quran / Scheherazade New as radio rows.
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

### Progress

- Visible back control + title `Progress` in Literata.
- Quiet single column with clear section headings:
  - **Tonight:** big Literata numerals `8 pages`, `62 ayat`, current place.
  - **Completed Juz:** plain text list.
  - **Khatm plan:** full-size selectable options `30 nights`, `60 nights`,
    `No plan` with visible selected state (text/shape + accent, not colour
    alone). Active plan shows `Night 12 of 30`, `About 30 pages a night to
    finish on plan`, `At your recent pace: around mid-March 2027`.
  - **Last 7 nights:** average and plain rows with relative labels; zero
    nights styled like any other row.
  - One quiet `Sources & credits` row at the bottom.
- No cards, charts, streaks, badges or shaming.

### Credits / Duas / Witr

- Credits detail lists Tanzil attribution + tanzil.net link, Quranpedia
  Hafs Nastaliq credit (dump version 2026-12-16) + quranpedia.net link,
  quran-meta MIT notice, KFGQPC Nastaleeq/EULA credit + qurancomplex link and
  Uthmani font notices; offline app, no network permission; full licence
  texts are bundled under `assets/licenses/`; back returns to Progress.
- Duas/Witr remain pending confirmed Arabic text; Witr screen stays title +
  Arabic + back, no translation/transliteration/source lines. The global text
  size applies; dua overflow scrolls vertically.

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
- Completed Juz: 1, 2, 3.
- Last 7 nights: 8, 6, 7, 0, 9, 5, 7 = 42, average 6 pages/night.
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

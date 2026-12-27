# Page-boundary marker mocks — edge progress rail (logged, not implemented)

Status: **logged 2026-12-23 as open item 18 in `docs/state.md`; no app code
changes.** Owner liked the edge progress rail concept as a way to show page
start/end without bringing back the removed seam blank.

## Files

- `contact-sheet.png` — first comparison: A margin page number vs B edge
  progress rail.
- `01-margin-folio.png` — A: small muted `130` in the right gutter at the
  p129→p130 boundary. Not chosen (tiny 10px numeral; harder to read in the
  dark).
- `02-edge-rail.png` — **B: chosen look.** Hairline rail on the right edge,
  scoped to the current Juz (Juz 7 = 21 pages in the mock): 20 page-boundary
  ticks plus a rounded celadon segment for the current page, p130. Passive,
  zero added height, footer unchanged.
- `03-edge-rail-refined.png` — B2: squared celadon bracket variant. Mocked
  after design-skill review, **rejected by owner as ugly**; kept only as a
  rejected variant.
- `refined-rail-comparison.png` — B vs B2 side by side.
- `mock.html` — source; open with `?variant=margin`, `?variant=rail` (B) or
  `?variant=rail2` (B2). `contact-sheet.html` and
  `refined-rail-comparison.html` are the sheet sources.

Mocks use the real p129→p130 Indo-Pak text, KFGQPC Nastaleeq at 30sp (2.05×
leading), palette tokens and reader chrome on a 360×820dp phone at 3×.

## Chosen concept (B, for later)

- 1dp `#2C3134` rail in the right 20dp gutter, inset ~6dp from the edge and
  ~10dp from the content top/bottom.
- Current Juz scoped: 20 `#5F6B70` boundary ticks (1px high, 4dp long) for
  the Juz's pages; rounded `#8FBFAE` segment spanning the current page
  interval.
- Text flow/column, footer progress bar, `Juz N` / `Page X of Y` /
  `N pages left` counters and schema stay unchanged.

## Design-skill review notes (ui-ux-pro-max + Impeccable)

- Keep it **passive only**: no pointer input, no hit area. The right edge is
  Android's predictive Back gesture zone; if it ever becomes interactive it
  needs a 48dp target and conflicts with system Back.
- Mark decorative or use one concise semantics label so TalkBack does not
  duplicate the footer page text.
- Celadon is a current-state indicator only; current page must also differ by
  shape/position (not colour alone). Measured contrast on black: ticks
  `#5F6B70` 3.82:1, celadon `#8FBFAE` 10.23:1, track `#2C3134` 1.6:1
  (decorative only).
- Avoid reading as a draggable custom scrollbar thumb. Owner prefers the
  rounded segment look over the squared bracket.
- Stay Juz-local: 604 page ticks are too dense at phone height; global
  position stays in the footer.
- Check short/landscape viewport heights (21 ticks compress) and Dimmer at
  low brightness on the TECNO.

## Open decisions before implementing

Needs owner calls and the two-griller pass per repo policy: always visible vs
transient; whether the footer progress bar stays as is; tick density in
landscape/short viewports; semantics handling; any page-to-page motion.

## 2026-12-25 follow-up — in-flow page-end marks (A bare / B folio)

After living with the shipped edge rail, the owner said it doesn't work:
it is Juz-scoped, its celadon segment steps down without telling you where
the page actually ends in the text, and the seam was right in spirit
(predictable in-text page boundary) but unpredictable and awkward as a 36dp
blank. New mocks put a small **in-flow page-end mark** between page 129 and
page 130 (Al-An'am, real Indo-Pak text, 30sp KFGQPC Nastaleeq, same phone
chrome/footer; zero seam padding):

- `04-seam-mark-bare.png` — **A: bare seam mark.** A single 1dp × 28dp
  `#5F6B70` hairline centred in a 20dp in-flow row between the pages. No
  number, no text; just "the page ends here".
- `05-seam-mark-folio.png` — **B: folio seam mark.** Two 24dp hairlines with
  the global mushaf folio `130` between them (Source Sans 3 11sp 600,
  `#B0ACA4`, 8dp gaps), same 20dp row. Fixed landmark on the boundary.
- `seam-marks-comparison.png` — side-by-side sheet (also `seam-marks-comparison.html`).
- `seam-marks.html` — source; `?variant=bare` or `?variant=folio`.

The mark scrolls with the text, lands at the exact p129→p130 boundary in
both scripts, and adds only its own 20dp (not a blank seam). Footer,
counters and page counters stay unchanged. Still **mocks only, not
implemented**; owner picks A or B first. If chosen: remove the edge rail
(`EdgeProgressRail`, `EdgeRailMath`), rewrite the tour card that currently
introduces "the thin line at the right edge", and decide how the mark
coexists with a surah opener or Juz divider at the same boundary.

**Owner pick (2026-12-25): option A — bare seam mark.** B kept only as a
mock. Not implemented yet; pending the repo's two-griller pass. Planned
shape: the 20dp in-flow row at the bottom of every page item except the
last page of the track (main 604, Al-Kahf 304), so direct jumps never show
an orphan mark at the top; the mark always sits at the boundary, including
before a page-top surah opener or Juz divider (no exceptions — predictable);
the edge rail, `EdgeRailMath`, and its tour card are removed.

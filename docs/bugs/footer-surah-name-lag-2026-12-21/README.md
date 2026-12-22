# Reader footer surah name lags the scroll position — logged 2026-12-21, fixed 2026-12-22

**Status: RESOLVED 2026-12-22 (open item 16).** Owner-reported on device while
reading Al-Ma'idah; reproduced from the captures and source, owner decisions
locked, Qwen (domain) + DeepSeek (build) grills reconciled, and the fix
implemented. See "Resolution — 2026-12-22" at the end of this file. The
original report, evidence, repro and open questions are kept below unchanged
for history.

## Owner report (2026-12-21)

> I am in on the surah maida right now their is literal bismillah being
> shown but at the bottom i still see An nisa -maida it will continue to
> show this until the page count pages...and when finally the page count
> changed it changed the surah name as well...it's a bug

## Evidence

Cropped app-window captures from the owner (688×1568 JPEG, no status or
navigation bar), saved verbatim:

- [`02-page-5-an-nisa-al-maidah-basmalah-opener.jpg`](02-page-5-an-nisa-al-maidah-basmalah-opener.jpg)
  — **the bug state.** Global page 106 (Juz 6, `Page 5 of 19`, `14 pages
  left`). The screen is already past the An-Nisa tail (only its last line
  feet peek at the very top), showing the centered Al-Ma'idah basmalah
  opener, then 5:1–5:2 with ayah marker ١. Footer still reads
  `An-Nisa · Al-Ma'idah`.
- [`01-page-6-al-maidah-only.jpg`](01-page-6-al-maidah-only.jpg)
  — **after scrolling to the next page.** Global page 107 (Juz 6,
  `Page 6 of 19`, `13 pages left`), showing 5:3–5:4. Only now does the
  footer change, simultaneously with the page counter, to `Al-Ma'idah`.

## Repro

1. Main reader, Indo-Pak default, at Al-Ma'idah's opening on global
   page 106 (An-Nisa ends and Al-Ma'idah 5:1 begins mid-page, after the
   basmalah opener).
2. Scroll until the opener and 5:1 are what is being read.
3. Observe: footer still names `An-Nisa · Al-Ma'idah` and
   `Page 5 of 19` for the whole page; the surah name drops `An-Nisa`
   only when the visible page item flips to page 107, in the same step
   as the page counter changing to `Page 6 of 19`.

## Suspected cause (verified in source, fix not decided)

The footer surah name is page-granular, not scroll-offset-granular:

- `ReaderScreen.kt`: `visiblePage` is assigned only from
  `listState.firstVisibleItemIndex` (the first visible whole-page
  `LazyColumn` item); scrolling *within* a page never updates it.
- `ReaderFooter` renders `SurahPages.namesForPage(page)` for that
  `visiblePage` — for page 106 that is `An-Nisa, Al-Ma'idah` regardless
  of how far into the page the reader has scrolled
  (`SurahPagesTest` pins `namesForPage(106)`).

So the name can only change at a page-item boundary, which is exactly
when `Page X of Y` changes too — matching the report.

## Open questions for the fix (owner decision, then grills per repo policy)

1. What is "current surah" in the footer: surah at the first visible
   line, first fully visible line, the top-of-content anchor, or the
   saved scroll offset?
2. While a surah boundary is mid-screen (previous surah's tail and the
   new opener both visible), show both names or only the incoming one?
   At what scroll point does the previous name drop?
3. Should the same treatment apply to the mid-page Juz boundaries
   (pages 62, 121, 201, 502), where the footer `Juz N` is also derived
   from the whole page (`JuzPages.forPage(page)`)? The footer already
   has in-flow Juz dividers for those; this bug report is only about
   the surah name.
4. Is the `Page X of Y` counter itself acceptable as page-item-granular
   (it changes at the same boundary), with only the surah name made
   offset-aware?

## Later on 2026-12-21: Al-Ma'idah → Al-An'am behaves much better

Owner added a comparison case (same device, same reading session):

> But look here...here the surah name changes from maidah to al an'am in
> a very good manner i meant its not perfect but it's much better than
> what I saw in nisa and ma'aidah

- [`04-page-7-al-maidah-anam-opener-lower-half.jpg`](04-page-7-al-maidah-anam-opener-lower-half.jpg)
  — global page 127 (Juz 7, `Page 7 of 21`, `14 pages left`): Al-Ma'idah
  tail (5:119–120) fills the top half, then the centered Al-An'am
  basmalah opener and 6:1–2 in the lower half. Footer still
  `Al-Ma'idah` — the lag is still there ("not perfect"), because the
  first visible page item is still 127.
- [`03-page-8-al-anam-clean-swap.jpg`](03-page-8-al-anam-clean-swap.jpg)
  — global page 128 (Juz 7, `Page 8 of 21`, `13 pages left`): opener at
  the very top, 6:1–5 on screen, footer `Al-An'am`.

**Why this boundary feels better (verified in source/data):** this is a
*page-top* surah boundary — Al-Ma'idah spans pages 106–127 and Al-An'am
starts at the top of page 128 (`SurahPages.kt`), so `namesForPage` is
single-name on both sides and the footer swaps cleanly
`Al-Ma'idah → Al-An'am` at the page flip, never showing both names.
The An-Nisa → Al-Ma'idah boundary instead falls *mid-page* on shared
page 106 (An-Nisa 77–106, Al-Ma'idah 106–127): the both-names label
`An-Nisa · Al-Ma'idah` persists for the whole page and only drops
`An-Nisa` one page late, which is what the owner flagged as the bug.

**Scoping note for the fix (observation, not a decision):** the bad
case is the mid-page shared page; the page-top swap is rated
acceptable-but-imperfect by the owner. A fix should make the mid-page
case drop the previous surah once scrolled past it, without regressing
the clean page-top swap.

## Also asked 2026-12-21: the blank gaps at page seams

Owner (with capture
[`05-page-seam-gap-6-18-19.jpg`](05-page-seam-gap-6-18-19.jpg),
global p129→130, Al-An'am 6:18|19):

> Also what are these blank gaps supposed to represent? The page
> changes? And are they tied to this bug? Because i noticed that the
> whole blank space represing the next page thing seemed kinda
> inconsistent

**Yes — a blank gap marks every page change, and it is the same
underlying architecture as the footer bug, but a separable symptom.**

Verified in source:

- The reader is one `LazyColumn` with **one item per whole page**
  (`items(pageCount)` → `PageTextItem`). Each page item carries
  `padding(top = 12.dp, bottom = 24.dp)` (`ReaderScreen.kt`
  `PageTextItem`), so every page seam gets a fixed **36dp blank**
  (24dp below the old page + 12dp above the new one), on top of the
  normal line spacing. In the capture, the large blank sits exactly
  between 6:18 (last ayah end on p129) and 6:19 (first ayah end on
  p130) — mid-sentence, mid-flow.
- **Why it feels inconsistent:** the 36dp seam itself is constant, but
  what surrounds it is not. At a plain seam it is bare blank space; at
  a surah-opening seam the centered basmalah opener sits in/near it
  (8dp above / 4dp below mid-page, 0dp top at page-top/Juz); at a Juz
  seam a divider fills it; and a page whose last line is short makes
  the blank read larger still. Within a page there is no such gap
  between ayat, so seams appear as irregular pauses.
- **Tie to the footer bug:** both come from the whole-page-item model —
  the seam blank is where the first-visible-item flip (and therefore
  the footer/page-counter update) happens. But they are separable:
  making the footer offset-aware would not remove the seam blanks, and
  removing the seam padding would not fix the footer lag. Removing
  seams entirely (one continuous text flow across pages) would be a
  larger change touching page-based counting/restore; not decided.

Left as an open question for the same fix decision: keep a page-seam
marker at all (and if so, one consistent treatment), or flow text
seamlessly across pages.

Tracked as open item 16 in `docs/state.md`.


## Resolution — 2026-12-22 (open item 16)

Owner decisions (locked before grills) and reconciled grill outcome:

- **Footer surah name follows the TOP READING LINE only.** The footer names the
  single surah owning the logical anchor at the top of the viewport, using the
  same logical offset conversion as saved place/restore (`pageOffsetForScroll`
  → `PagePresentation.surahNumberAtOffset`). No two-name label remains anywhere
  in the app. On p106 the footer shows `An-Nisa` alone while An-Nisa's last line
  is at the top, then switches to `Al-Ma'idah` alone when the Al-Ma'idah opener
  lead-in reaches the top. Explicitly rejected: majority-visible or
  switch-when-opener-enters-lower-screen heuristics. This closes the reported
  bug under the chosen top-line rule; the p106 capture with An-Nisa's last line
  still peeking at the top will read `An-Nisa` until that line leaves the top.
- **Block ownership / clamping.** Opener owns its lead-in (8dp; 0dp directly
  after a Juz divider), basmalah and 4dp tail; switch happens at the opener
  lead-in top. Surahs without a basmalah opener (At-Tawbah) switch at their
  first body offset; the body basmalah at 27:30 is never an opener. JuzHeader
  is surah-neutral and resolves to the content it introduces (matching the
  existing save anchor `nextContentLogicalOffset`): p502 switches to Al-Ahqaf at
  the Juz 26 divider top, while mid-surah Juz pages 62/121/201 show no surah
  change. Trailing whitespace or end-footer keeps the last surah (An-Nas on
  main, Al-Kahf on its track); offsets before content clamp to the opening
  surah. The grill proposal to keep the preceding surah through a JuzHeader was
  overruled for this single-anchor rule and to avoid cross-page state.
- **p127/p128 verified from assets (both scripts):** p127 holds only
  Al-Ma'idah 5:114–120 and p128 starts Al-An'am 6:1. Capture 04 was the p127
  item's tail with the top of the p128 item below it; the clean swap is
  preserved and happens with the page flip. Page-top openers keep the 8dp
  lead-in inside the opener block, so the switch still coincides with the page
  item boundary. p127's lower Al-An'am opener is now `Al-An'am` once its lead-in
  reaches the top, not earlier.
- **Seam gaps removed (decision B).** PageTextItem no longer carries
  `padding(top = 12.dp, bottom = 24.dp)`; pages flow seamlessly with no seam
  marker or spacing. Top breathing is a single fixed non-scrolling 12dp viewport
  inset before the LazyColumn; all scroll/save/restore/anchor helpers use
  zero item top padding (`topPadPx` removed). Saved logical offsets remain the
  truth (schema v4 unchanged); pixel positions shift under the new layout but
  the same logical line resumes. One `LazyColumn` item per page plus end footer
  is kept (no merging; page counters stay page-item granular).
- **Opener spacing unified:** 8dp above and 4dp below everywhere, suppressed to
  0dp above directly after a Juz divider. This supersedes the 2026-12-19
  "page-top 0" gap; page-top openers now get the same 8dp lead-in (inside the
  opener block so the switch stays at the item boundary). JuzHeader keeps its
  44dp block with internal centred spacing; no generic seam gap returns.
- **Home Continue card uses the same anchor.** Main-track endMark (valid
  `endMark.surah`, which new marks already store from the pressed ayah marker)
  wins synchronously; otherwise the saved main place offset is resolved against
  the active script's page presentation. p106 inside Al-Ma'idah now shows
  `Surah Al-Ma'idah` and `المائدة`. Fallback while an asset loads is one
  deterministic page-first surah with Arabic hidden on a shared page; never two
  names, no layout/route/count change.
- **Counters stay page-based (decision D).** Footer `Juz N`, `Page X of Y` and
  `N pages left` stay derived from `visiblePage`/`JuzPages.forPage`; they can
  lead the top-line surah on shared pages (accepted and documented). Al-Kahf
  footer remains constant `Al-Kahf`; main p293 resolves Al-Isra → Al-Kahf at the
  opener, clipped Al-Kahf p293 resolves Al-Kahf throughout (p304 is pure
  Al-Kahf in both scripts).
- **Grill points accepted and implemented:** same logical resolver for footer,
  save/restore and Home; page-layout measurement keyed by render key
  (script/font/textSize/track) and generation guards; footer frozen during
  Reading-mode drag rejection and updated on accepted/allowed scroll; legacy
  unverified presentation fails closed to markers/page content without using
  Juz; no schema/asset/logical-text/count/permission change; no two-name output
  path remains in UI. **Overruled/deferred:** merging pages into one item;
  making Juz counters offset-aware; p106 majority/mid-screen switching; keeping
  JuzHeader on preceding surah; extra page-seam markers; Al-Kahf Home surah
  label (Home card only labels main Continue target; Friday/Al-Kahf entries have
  no surah-name row); Open item 17 (Reading mode On at Continue) untouched.
- **Verification:** `./gradlew --no-daemon testDebugUnitTest` green (**67 JVM
  tests**: existing 65 + 2 new resolver tests covering both scripts on p106,
  p127/128, p293 main vs Al-Kahf clip, p304, p502, p582, p596, p604, p1 and
  every logical offset on all 604 pages); asset validator OK; schema v4 and
  golden logical hashes unchanged. Device visual pass for seam spacing/footer
  timing remains listed as manual acceptance (no TECNO pass in this coding
  turn).

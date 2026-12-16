# Place is not View: Reading mode and Preview mode

> **Superseded by ADR 0006 (2026-12-15).** The Place/View split, Preview
> mode, `Return to my place`, `Start reading here` and discrete page turns
> are removed. Shabgah now has one saved reading position and continuous
> vertical scrolling; Choose Juz opens reading directly. This ADR is kept as
> history.

The saved reading position (Place) must never be changed by looking around.
The user's previous app moved its resume point whenever he scrolled to the end
of a Juz to see how much remained. We separate what the reader will continue
from (Place) from whatever page is on screen (View).

- Continue opens Place in Reading mode. A forward page turn completes the page
  being left, moves Place forward, and counts that page and its passed ayat
  toward tonight.
- Any jump outside the normal forward flow — Choose Juz, the Progress map or
  look-ahead, or a backward look at an earlier page — opens Preview mode. A
  persistent banner names what is being previewed and where Place is, with
  two actions: Return to my place, Start reading here. Page turns in Preview
  never move Place, never count pages or ayat, and never complete a Juz.
- Closing from Preview leaves Place untouched. System back from Reading
  returns Home with Place preserved; from Preview it returns to the source
  screen.
- Only Start reading here moves Place to the viewed page. It is the deliberate
  way to relocate, including re-reading from an earlier page. Going back a
  page from Reading is viewing, not relocating.
- A page is completed only by a forward turn in Reading; closing on a page
  before turning forward leaves it in progress. Ayat count when their end
  marker is passed. Reading is never inferred from scroll speed or dwell time.
- Juz transitions happen on forward turns in Reading, with a brief
  non-blocking banner and an updated Juz indicator. Crossing in Preview does
  not complete a Juz. At the final page of the Quran, a calm khatm-complete
  state replaces the forward action and offers starting a new cycle.

**Considered options:** inferring reading from scroll speed or dwell time,
rejected — unreliable, and one wrong guess costs progress; auto-saving any
viewed page, rejected — that is the original bug; a bookmark button, rejected
— the user forgets and should not need one; a modal confirmation before
jumping, rejected — it interrupts prayer. Preview is explicit, visible and
harmless instead.

**Consequences.** The reader has no free scrolling. A fitted standard page may
occupy 1-3 screens (or more on smaller windows / larger font scale) at the
user's chosen text size, and turns are discrete screens, never scrolls. The
Android back gesture leaves the reader for its source screen and is not
"previous page", so edge-swipe page turns are out; turns use tap zones
(forward primary on the left, back on the right, matching the RTL book
direction) and the visible carets. Page-based Juz boundaries are mostly clean,
but Juz 4 begins partway down page 62; shared pages are assigned to the later
Juz (ADR 0005).

**Amended 2026-12-15 (second grill; see ADR 0005).**

- **Place is page + content anchor** (a logical line-slot index within the
  page), not a bare screen/segment index. The screen containing that anchor is
  derived from the current layout and never persisted as Place. Re-splitting
  due to text size, system font scale, rotation, window size or stable insets
  preserves the anchor and never relocates Place. The anchor rounds backward to
  the start of the logical slot containing the first visible line and maps to
  the earlier segment on a mid-slot tie.
- **A backward look** includes going back one screen within the same page as
  well as an earlier page: it enters Preview mode and never moves Place. When a
  Preview turn lands exactly on the Place anchor, mode returns to Reading
  automatically; otherwise `Return to my place` and `Start reading here` are
  the exits.
- **Start reading here** moves Place to the exact viewed page + anchor and
  enters Reading. It completes/counts nothing and fires no Juz banner.
- **Ayat count atomically with page completion**: all end markers on the
  completed page count on the forward turn from its final screen; screen turns
  inside a page count nothing; closing mid-page counts nothing for that page.
  Re-reads still count toward tonight; the cycle set stays unique.
- **Forward turns** advance one screen at a time; only a turn from the final
  screen completes the page. The page text items ("Juz 4", "Page 9 of 20",
  "11 pages left") stay page-level and unchanged across screens; the ribbon
  moves only when Place's page changes. Carets mean next/previous screen.
- **Preview turns** move freely through screens, pages and Juz boundaries but
  never count, never fire the Juz banner and never complete a Juz/khatm.
  Forward at page 604's final screen and backward at page 1 screen 0 are
  no-ops. Preview banner copy stays page-level and keeps its locked space above
  the page; Place is an anchor so differing Preview/Reading splits cannot move
  Place. The Juz banner lives in the bottom band and does not resize the page.
- **Khatm** fires once per cycle on the forward turn leaving the final screen
  of whichever page completes all 604 unique pages; a persisted latch guards
  repeat. With gaps, page 604's final forward turn is a calm no-op.
- A user-invoked Display panel contains brightness and text size; leaving the
  reader restores normal brightness. Witr keeps the same reader session,
  brightness, mode, anchor and Preview state on return.

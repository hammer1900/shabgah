# Place is not View: Reading mode and Preview mode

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

**Consequences.** The reader has no free scrolling; it is one fitted page at a
time. The Android back gesture leaves the reader for its source screen and is
not "previous page", so edge-swipe page turns are out; page turns use tap
zones (forward primary on the left, back on the right, matching the RTL
book direction) and the visible carets. Page-based Juz boundaries are mostly
clean, but Juz 4 begins partway down page 62; mid-page boundary handling is
still open (state.md).

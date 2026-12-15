# Shabgah — glossary

An offline Android Quran reader for Tahajjud, used in a dark room. Arabic
only, one dominant Continue action, a saved Place that browsing cannot move,
continuous Juz reading, Witr Qunoot, a small Duas index, Al-Kahf on Fridays,
and quiet progress. App name: Shabgah.

## Language

### Reading and place

**Place** (capital P):
The saved reading position. Continue always opens Place in Reading mode. Only
a forward page turn in Reading mode or the explicit action "Start reading here"
moves Place.
_Avoid_: bookmark, resume point, scroll position, last page

**View** (or **viewing**):
Whatever page is currently on screen. View can differ from Place in Preview
mode.
_Avoid_: current page (ambiguous with Place)

**Reading mode**:
The state in which View is Place and forward page turns complete pages, move
Place forward and count pages and passed ayat toward tonight.
_Avoid_: normal mode, reading view

**Preview mode**:
The explicit state opened by any jump outside the normal forward flow
(Choose Juz, Progress map, Look ahead, or a backward look). A persistent banner
shows what is being previewed and where Place is, with two actions: Return to
my place, Start reading here. Page turns in Preview never move Place, never
count and never complete a Juz. Closing from Preview leaves Place untouched.
_Avoid_: browse mode, scroll mode, look mode

**Start reading here**:
The explicit action that moves Place to the viewed page and enters Reading
mode. The only way to relocate Place, including re-reading from an earlier
page.
_Avoid_: jump, set bookmark, resume here

**Return to my place**:
Leaves Preview and returns to Place in Reading mode.

**Completed page**:
A page left by a forward page turn in Reading mode. It is counted. A page
closed on before turning forward is still in progress. Pages turned in Preview
or viewed backwards are never completed.
_Avoid_: page read, pages turned

**Reader**:
The full-screen mushaf view. One fitted 15-line Madani page, no free
scrolling. While reading it is immersive: status and navigation bars are
hidden and return on leaving; the screen stays awake.
_Avoid_: mushaf mode, reading view, scroll view

**Chrome**:
The reader's only controls: a top band with Home, the dimmer icon and Witr;
a bottom band with the ribbon progress, carets and Juz/page indicators. In
Preview the banner sits above the page. Chrome never overlays the page text.
_Avoid_: toolbar, HUD, overlay

**Dimmer**:
The in-reader low-light control: a compact dark control with a warm slider
and Done, never a white sheet or bright system UI. Normal brightness returns
on leaving the reader.
_Avoid_: brightness sheet, night mode

### Quran navigation

**Juz** (plural **Juz**):
One of the 30 divisions of the 604-page Madani mushaf. UI word is Juz, never
Para. Page ranges used for the picker: Juz 1 pages 1–21; Juz 2–29 are 20 pages
each; Juz 30 pages 582–604.
_Avoid_: Para, part, section

**Juz transition**:
Crossing from the last assigned page of one Juz to the next by a forward turn
in Reading mode. The page changes with no menu; the Juz indicator updates and
a brief non-blocking banner reads "Juz N complete" / "Juz N+1 begins". No
dialog to dismiss. Crossing in Preview never completes a Juz.
_Avoid_: Juz modal, Juz popup

**Juz picker / Choose Juz**:
The 30-row screen reached from Home. Selecting a Juz opens its first page in
Preview mode, never Reading mode. Current Juz is marked with the ribbon line
and the word Current; no badges or checkmarks.
_Avoid_: Juz grid, Juz tab

**Juz page**:
Page number within the current Juz, shown as "Page 9 of 20", plus "11 pages
left". All reader/preview copy uses Juz-relative page numbers; the picker
shows overall 604-page ranges.
_Avoid_: overall page number in reader copy

**Khatm cycle**:
One complete reading of the Quran: all 604 unique pages completed since the
cycle began. Finishing the last page in Reading mode shows a calm khatm
complete state and offers starting a new cycle; history is kept. Home and
Progress count unique completed pages in the current cycle.
_Avoid_: Quran finish, completion

**Khatm plan**:
Optional 30-night (Ramadan pace, about 20 pages or 1 Juz a night) or 60-night
(about 10 pages a night) target. No plan is the default. Progress shows nights
elapsed, pages per night needed to finish on plan, and a projected finish at
current pace. Being behind is a plain fact, never shaming.
_Avoid_: challenge, goal streak

**Al-Kahf track**:
The separate reading track for Surah Al-Kahf (18:1–18:110, 12 pages, mushaf
pages 293–304). It keeps its own position, never touches Place or khatm
progress and has no Juz banner. A quiet card appears on Home on Fridays only;
the Al-Kahf action always opens it. Whether its pages/ayat count in tonight's
total is still open (state.md open item).
_Avoid_: Friday mode, Al-Kahf Juz

### Counting, night and progress

**Night** (reading night):
The grouping used for "tonight" and for nightly averages. Proposed: local noon
to next local noon, so Tahajjud after midnight belongs to the night that
began the evening before. Pending confirmation.
_Avoid_: day (for reading stats)

**Tonight**:
The summary of pages and ayat completed in the current night and the Juz
status. Shown after leaving the reader and at the top of Progress.
_Avoid_: session (one night can hold several sittings)

**Ayat**:
Verses, counted when their end marker is passed on a completed page. UI uses
"ayat", never "verses".
_Avoid_: verses (in UI), lines

**Last 7 nights**:
A rolling seven-night window including nights with zero pages. The average is
total pages divided by seven, never only active nights. Zero nights are plain
rows in the same style, never red and never a broken streak.
_Avoid_: streak, active-night average

**Projected finish**:
Where the current khatm cycle will end if the reader keeps the last-7-night
average. Shown with its basis ("At your recent pace: around mid-March 2027"),
never as a promise.
_Avoid_: prediction, forecast

**Progress**:
The single quiet screen reached from Home: tonight's summary, completed Juz,
last-7-night average, khatm plan state, projected finish and plain nightly
history. Never shown inside the reader; no charts, badges or shaming.
_Avoid_: dashboard, stats page, analytics

### Duas

**Witr Qunoot**:
The pinned dua read in Witr, in the exact wording of the user's image:
"Allahumma ihdini fiman hadayta..." through "...tabarakta Rabbana wa
ta'alayt." The other qunut narration is not used. The screen is title +
Arabic + back; no translation, transliteration, source line or hadith
heading.
_Avoid_: Qunut dua image, other qunut version

**Duas index**:
The short Arabic-only list reached from Home. Witr Qunoot is pinned first;
other occasion duas (Laylatul Qadr, beginning of night prayer, waking for
Tahajjud, after-Witr dhikr are candidates pending confirmation) are listed by
occasion only. No essays, descriptions or icons.
_Avoid_: dua library, dua collection, prayer book

### Design and brand

**Ribbon**:
The single madder accent (#A8714F) used as a 2px line that marks Place and
progress only: beside the Juz numeral/Continue block on Home, as reader
progress, and as the current/pinned marker in lists. It is never decoration.
_Avoid_: red line, accent bar

**Shabgah**:
The app name, launcher label and wordmark. Urdu/Persian "place of the night"
(shab = night, gah = place), written **شب گاہ**. Slug `shabgah`; package id
`io.github.hammer1900.shabgah`. The icon direction is real Urdu calligraphy of
شب گاہ with a minimal open-book base, not image-generated pseudo-Arabic.
_Avoid_: Night Quran, Tahajjud, app.shabgah, "Shab Gah" as two words.

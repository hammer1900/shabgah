# Shabgah — glossary

An offline Android Quran reader for Tahajjud, used in a dark room. Arabic
only, one clear Continue action, continuous vertical reading, one saved
position, quiet progress, Al-Kahf on Fridays, and Witr/duas pending verified
text. App name: Shabgah.

## Language

### Reading and navigation

**Place** (or **saved position**):
The single reading position persisted by the app: the last scroll position
(expressed as page plus character offset into the active script's composed page
text). The Continue card opens it. Choosing a Juz from Choose Juz moves the
position to that Juz's start but credits no skipped pages. Changing text size,
font or rotation preserves the position and never completes a page. Switching
script keeps the page in both tracks but resets the character offsets to 0
(offsets are script-specific) and never changes counts.
_Avoid_: Preview, second place, bookmark that the user must manage

**Script**:
The Quran text encoding/orthography selected in Display: **Indo-Pak** (default)
or **Uthmani**. Both use the same standard 604-page Madani page, Juz, ayah and
Al-Kahf boundaries; this is script/look only, not the printed Indo-Pak 610-page
pagination. Indo-Pak uses the pinned Quranpedia KFGQPC Hafs Nastaliq text and
the unmodified KFGQPC Nastaleeq font; Uthmani uses pinned Tanzil Uthmani text
with its three OFL fonts. Script choice is global and persisted (schema v3).
_Avoid_: translation, riwayat, changing page/Juz mapping per script

**Ayah marker**:
Typographic end-of-ayah marker inserted by the reader at stored ayah-end
offsets (never part of the source text and never a separate ayat count).
Uthmani keeps U+FD3F + Arabic-Indic digits + U+FD3E. Indo-Pak uses Arabic-Indic
digits alone, which KFGQPC Nastaleeq draws as ornamented number medallions.

**Display panel**:
The bottom sheet opened by the labeled `Display` control: scrim, `Done`,
back/tap-outside closes. Contains the relative `Dimmer` brightness row, text
size control (visible value, applies on release/Done), `Script` selector
(Indo-Pak / Uthmani) and a script-filtered `Arabic font` list (Uthmani: Noto
Naskh, Amiri Quran, Scheherazade New; Indo-Pak: KFGQPC Nastaleeq shown as lone
selected info), and no colour picker or settings screen. Content scrolls on
small/landscape screens. Brightness is relative to system brightness and
restores on leaving; script/font/size persist.
_Avoid_: settings screen, hidden sun button, absolute brightness override

**Reader**:
The immersive continuous-scroll view for the Quran or Al-Kahf. Native vertical
scrolling with drag/fling; one scroll container. Top bar has `Home` and a
labeled `Display` control. Bottom footer shows quiet `Juz N`, `Page X of Y`,
pages left and a thin accent progress bar. No tap zones, carets, horizontal
page turns, Preview mode or overlay banners. Stays awake; system bars restore
on leaving.
_Avoid_: mushaf page mode, pager, reading view with hidden gestures

**Dimmer**:
The brightness row label in the Display panel. 100% equals the phone's current
system brightness; the slider only dims down (about 10% minimum) and never
makes the screen brighter than the system setting. Session-transient.

**Completed page**:
A page the reader has scrolled past sequentially in the continuous forward
read. All its ayah end markers count atomically with page completion. Jumping
directly to a Juz from Choose Juz credits no skipped pages; scrolling backward
or re-reading counts toward tonight but never removes or duplicates unique
pages in the cycle set. Progress records pages moved through, not inferred
attention; never use scroll-speed or dwell-time heuristics.
_Avoid_: page "verified read", page turned by tap

### Quran navigation

**Juz**:
One of the 30 divisions of the 604-page Madani mushaf (shared by both scripts).
UI word is Juz, never Para. Page ranges: Juz 1 1–21; Juz 2 22–41; Juz 3 42–61; Juz 4 62–81; Juz 5
82–101; Juz 6 102–120; Juz 7 121–141; Juz 8–9 142–181; Juz 10 182–200; Juz 11
201–221; Juz 12–29 222–581; Juz 30 582–604. Four shared pages start a Juz
partway down (62, 121, 201, 502) and are assigned to the later Juz.
_Avoid_: Para, part, section

**Juz picker / Choose Juz**:
The 30-row screen reached from Home. Rows show `Juz N` and page range, 56–64dp
with dividers. Current Juz is marked by accent plus the word `Current`. Tapping
a row opens that Juz directly in the reader (no Preview). No grid/badges.
_Avoid_: Juz tab, Juz preview

**Juz page**:
Page number within the current Juz (`Page 9 of 20`) plus pages left. Reader
copy uses Juz-relative page numbers; Choose Juz shows overall page ranges.
_Avoid_: overall page number in reader copy

**Khatm cycle**:
One complete reading of all 604 unique pages since the cycle began. Completing
the 604th unique page shows a calm `Khatm complete` state with `Start a new
cycle`. A new cycle resets position to page 1, clears the completed set and
latch, keeps nightly history and ends the active plan. Reaching page 604 with
gaps is a calm no-op.
_Avoid_: Quran finish, score, page 604 alone completes khatm

**Khatm plan**:
Optional 30-night (about 20 pages or 1 Juz a night) or 60-night (about 10 pages
a night) target. No plan is the default. Progress shows nights elapsed, pages
needed per night and projected finish at current pace. Plain facts, no shame.
_Avoid_: challenge, streak

**Al-Kahf track**:
Separate reading track for 18:1–18:110 on pages 293–304 (p293 opens with
17:105–111; p304 ends 18:110; p302 begins Juz 16). Own saved position; same
continuous reader; excluded from tonight, averages, plan and Quran khatm
totals; shows `Page 3 of 12` / `9 pages left`; calm end-of-track state, no
wrap. Friday-only Home card plus always-available row.
_Avoid_: Friday mode, Al-Kahf Juz

### Counting, night and progress

**Night** (reading night):
Grouping for tonight/averages: local noon to next local noon, keyed by the
`LocalDate` of the evening the night begins, so after-midnight Tahajjud counts
with the previous evening. Computed from device `ZoneId` at each completion.
Friday uses current local `LocalDate` at render.

**Tonight**:
Pages and ayat completed in the current night; shown at the top of Progress
(no separate exit summary screen). UI uses "ayat", never "verses".
_Avoid_: session

**Last 7 nights**:
Rolling seven-night window including tonight and zero nights. Average = total
÷ 7. Zero rows look like any other row. Never streaks or red marks.

**Projected finish**:
Where the current cycle ends at the last-7-night pace; shown with its basis
("At your recent pace: ..."), never as a promise.

**Progress**:
Single quiet screen from Home: Tonight, completed Juz, khatm plan, last 7
nights and quiet `Sources & credits` entry. No charts, badges, shaming or
settings screen.
_Avoid_: dashboard, stats page

**Khatm complete**:
Calm centered state after completing all 604 unique pages, with `Start a new
cycle`; no celebration/confetti/score.

**End-of-session summary**:
Retired by ADR 0006. The reader's `Home`/back returns straight to Home;
tonight's facts live in Progress.

### Duas

**Witr Qunoot**:
Pinned dua in the exact wording of the user's image, beginning "Allahumma
ihdini fiman hadayta..." and ending "...tabarakta Rabbana wa ta'alayt." No
translation, transliteration, source line or hadith heading. Pending user
verification of Arabic text.

**Duas index**:
Short Arabic-only list reached from Home once texts are verified. Witr Qunoot
pinned first; candidate occasion duas pending confirmation. Title only.

### Design and brand

**Accent**:
The single muted celadon accent `#8FBFAE` used for the progress bar and
selected/current markers. Never decoration, never the only state indicator.
Replaces the retired "Ribbon" madder accent.

**Place vs View / Preview mode / Start reading here / Return to my place / Content anchor / Reading mode / Screen segment**: retired terms
from ADR 0002 / ADR 0005, superseded by ADR 0006. Do not use them in UI or new
docs.

**Shabgah**:
App name, launcher label and wordmark. Urdu/Persian "place of the night",
written **شب گاہ**. Package `io.github.hammer1900.shabgah`; slug `shabgah`.
Final launcher icon (Concept 3, approved 2026-12-16): ivory page-form mark
(crescent made from a page) on a `#090909` night tile; source in
`docs/brand/shabgah-concept-3.{svg,vectorcraft}` with preview; no text,
religious props or gold.
_Avoid_: Night Quran, Tahajjud, app.shabgah, "Shab Gah" as two words

# Shabgah — glossary

An offline Android Quran reader for Tahajjud, used in a dark room. Arabic
only, one clear Continue action, continuous vertical reading, one saved
position, quiet progress, Al-Kahf on Fridays, and the verified Witr Qunoot dua. App name: Shabgah.

## Language

### Reading and navigation

**Place** (or **saved position**):
The single reading position persisted by the app: the last scroll position
(expressed as page plus logical UTF-16 character offset into the active
script's frozen composed page text). The Continue card opens it. Choosing a
Juz from Choose Juz moves the position to that Juz's start but credits no
skipped pages. Changing text size, font or rotation preserves the position and
never completes a page. Switching script keeps the page in both tracks but
resets the character offsets to 0 (offsets are script-specific) and never
changes counts. An explicit end-of-reading mark can override Continue and is
never consumed into this position (ADR 0008/0010). Reading offsets and
opener-rendered prefixes are separate: presentation-only opener blocks do not
change logical offsets (ADR 0007 amended 2026-12-19).
_Avoid_: Preview, second place, bookmark that the user must manage

**Reading mode tour** (hands-on tour, ADR 0011):
A one-time practice-only coach-mark walkthrough shown on the first **Continue**
tap from Home on a fresh install (existing state is treated seen); the tour
enters practice Reading mode On in memory so the new reader sees it
immediately without knowing the toggle is the trigger. Four short cards with
`Skip`/`Next` always available explain no-fling and
ignored long swipes, long-press marking, automatic Reading mode Off after
marking, and no-marker auto-save/Continue precedence. Practice state stays in
memory and is restored on every exit; replay from About Shabgah `How to use`.
_Avoid_: onboarding info dump, permanent hints, tutorial mode, forced gestures

**Reading mode**:
Persisted global reader toggle in the reader top bar between `Home` and
`Display` (labelled `Reading mode` with `On`/`Off`), default Off (schema v4).
When On: one-finger drag, tap and long-press on an ayah marker (only while On)
are accepted; long swipes beyond 45% of the viewport height are rolled back to
the gesture start with the quiet status `Long swipe ignored` (distance-only
rule; no velocity gate); no inertial fling; additional pointers are ignored;
system back/edge, Home, Display and accessibility actions still work. When Off:
normal native drag/fling, no rejection and no notices. It never switches the
reader to verse-by-verse pages; it applies to the two mushaf tracks only (Witr
always uses native scroll). _Avoid_: Preview mode, page-turn mode, settings
screen, attention tracking

**End-of-reading mark / resume mark**:
Persistent canonical mark stored as track + page + surah + ayah (never a raw
offset); it means the ayah to resume from. Can only be created, moved or
cleared while Reading mode is On: long-press an ayah marker to mark it; the
pick snaps to the nearest marker by rendered bounds; marking switches reading
mode Off, credits nothing and shows accent/weight/underline at the marker. No
persistent status line is shown (the status slot is for transient notices
only). It stays visible in both Reading mode On and Off until replaced by
a new mark, explicitly cleared while On (long-press same marker again), or a
new khatm cycle starts; Choose Juz, script switch, Continue and scroll saves
do not clear it. Continue prefers the track's mark over the saved place and
opens the marked ayah start in the active script without consuming the mark;
an Al-Kahf mark never hijacks main Continue. Setting a mark auto-turns Reading
mode Off; toggling mode never clears it. Generic semantics: one quiet in-text
resume anchor, not a second editable bookmark. _Avoid_: bookmark, verse
bookmark, session anchor, second place, one-shot mark

**Juz boundary cue**:
Static in-flow divider at the exact start of each of the 30 Juz: centered
hairline `#2C3134` with `Juz N` in Source Sans 3 13/18sp `#B0ACA4`, no accent
or animation. 26 starts sit at a page top; the four mid-page starts (Juz 4
p62 at 3:93, Juz 7 p121 at 5:82, Juz 11 p201 at 9:93, Juz 26 p502 at 46:1)
split that page's text into two segments so the divider sits at the exact
ayah boundary without editing the verified Quran string or offsets. The
footer still updates quietly; shared pages stay assigned to the later Juz.
_Avoid_: overlay banner, page-break card, Juz toast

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
The presentation layer removes the explicit space before each marker while
keeping the one stored space after it for proper line breaking; the frozen
logical string keeps its original spacing/offsets, and TalkBack uses the spaced
logical text. Misspacing never edits verified letters.

**Basmalah prefix**:
The verified basmalah prepended before ayah 1 of the 112 surahs 2–114 except
9 in the stored page text (Indo-Pak: verbatim page-1 basmalah; Uthmani:
Tanzil Uthmani ayah-1 text includes the basmalah, with a verified extra shadda
on 95:1 and 97:1). It remains in the frozen logical string and schema-2 assets
and is not counted or numbered. Al-Fatiha 1:1 is the numbered ayah, surah 9
has none; 27:30's in-text basmalah is unrelated and stays untouched.

**Surah-opening basmalah opener**:
The centered unnumbered presentation block shown above ayah 1 at each of the
112 eligible surah openings (2–114 except 9) in both scripts. Source text is
the verified prefix verbatim; page-top top gap 0, mid-page 8dp above, 4dp
below (top gap suppressed after a Juz divider); order is Juz divider → opener
→ body. Main p293 tail → opener → 18:1; Al-Kahf p293 clips the tail and shows
opener → 18:1. Presentation-only; logical offsets, counts, marks and schema v4
are unchanged; the opener never consumes or displays an ayah number.
_Avoid_: heading, title, extra ayah, 786

**Display panel**:
The bottom sheet opened by the labeled `Display` control: scrim, `Done`,
back/tap-outside closes. Contains a quiet end-mark caption, the `Dimmer`
overlay slider, text size control (visible value, applies on release/Done),
`Script` selector (Indo-Pak / Uthmani) and a script-filtered `Arabic font`
list (Uthmani: Noto Naskh, Amiri Quran, Scheherazade New; Indo-Pak: KFGQPC
Nastaleeq shown as lone selected info), and no colour picker or settings
screen. Content scrolls on small/landscape screens. Dimmer draws a black
overlay over reader content only (100% untouched, 10% ~90% black; sheet stays
above it), never changes window/system brightness, only darkens and resets on
leaving the reader; script/font/size persist.
_Avoid_: settings screen, hidden sun button, absolute brightness override

**Reader**:
The immersive continuous-scroll view for the Quran or Al-Kahf. Native vertical
scrolling with drag/fling; one scroll container (reading mode adds gesture
guards and no inertial fling, still one continuous scroll). Top bar has
`Home`, the `Reading mode` toggle and a labeled `Display` control. Bottom
footer shows quiet `Juz N`,
`Page X of Y`, pages left and a thin accent progress bar; a fixed 20dp status
slot directly above it carries quiet transient notices only (`Long swipe
ignored`, `Reading mode off`). Juz
dividers sit in the reading flow at each Juz start. No tap zones, carets,
horizontal page turns, Preview mode or overlay banners. Stays awake; system
bars restore on leaving.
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
Separate reading track for 18:1–18:110 on pages 293–304 (p293 begins after the
Al-Isra tail 17:105–111 and opens at the verified basmalah opener + 18:1;
p304 ends 18:110; p302 begins Juz 16). Own saved position; same continuous
reader; excluded from tonight, averages, plan and Quran khatm totals; shows
`Page 3 of 12` / `9 pages left`; calm end-of-track state, no wrap.
Friday-only Home card plus always-available row.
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
Single quiet screen from Home: pure Quiet Ledger reading report (Tonight,
completed Juz, khatm plan, last 7 nights) with no utility footer. No charts,
badges, shaming or settings screen. `How to use`, `Send feedback` and
`Licences` live on `About Shabgah` reached from Home.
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

**Place vs View / Preview mode / Start reading here / Return to my place / Content anchor / Screen segment**: retired terms
from ADR 0002 / ADR 0005, superseded by ADR 0006. Do not use them in UI or new
docs. (Reading mode is a new ADR 0008 reader toggle, not the retired ADR 0002
term.)

**Shabgah**:
App name, launcher label and wordmark. Urdu/Persian "place of the night",
written **شب گاہ**. Package `io.github.hammer1900.shabgah`; slug `shabgah`.
Final launcher icon (Concept 3, approved 2026-12-16): ivory page-form mark
(crescent made from a page) on a `#090909` night tile; source in
`docs/brand/shabgah-concept-3.{svg,vectorcraft}` with preview; no text,
religious props or gold.
_Avoid_: Night Quran, Tahajjud, app.shabgah, "Shab Gah" as two words

**Witr screen**:
Title `Witr Qunoot` + Arabic-only verified user-supplied text + back to Home
(ADR 0009). Reached from the fourth Home index row `Witr`. Uses the active
mushaf font and global text size, RTL, scrolls vertically from the top, stays
awake, and has no dimmer, Display sheet, reading-mode guard, translation,
transliteration or source lines.
_Avoid_: Duas index (deferred), settings, extra panels

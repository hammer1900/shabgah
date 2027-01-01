# Grill brief — next release: Duas index + Page guides (2027-01-01)

Repo: https://github.com/hammer1900/shabgah.git

Durable copy of the prompts dropped in chat. Courier: Claude takes the
BUILD card, DeepSeek or Qwen takes the DOMAIN card. Same context block.

---

## CONTEXT BLOCK (same for both grillers)

Shabgah is an offline Android Quran reader for one moment: reciting during
Tahajjud in a dark room, then reading the Witr dua. Arabic only in the
reader/dua screens; UI chrome English. No account, cloud, ads, analytics,
network permission, notifications, translation, transliteration, tafsir,
audio, streaks or gamification. Kotlin/Jetpack Compose, single module,
minSdk 26, target 36, GPL-3.0. Current shipped version 0.3.1 (state
schema v6, 89 JVM tests).

Reader facts (locked, do not relitigate): continuous vertical scroll, one
saved position (page + character offset into frozen logical page text),
natural text reflow at actual width/font/size. Two scripts share the
604-page Madani mapping: Indo-Pak (default; Quranpedia Hafs Nastaliq text
+ KFGQPC Nastaleeq font) and Uthmani (QUL QPC Hafs text + KFGQPC Hafs
default / Scheherazade New). Progress (completed-page bitset, night
counts, khatm plan) is page-based and script-independent. Resume marks are
stored canonically as surah/ayah + page, per track (main and Al-Kahf
independent, schema v6). Pages flow seamlessly with zero seam padding.
Every surah opening 2-114 except 9 shows a centered unnumbered basmalah
opener (presentation-only). Home has five rows: Choose Juz, Al-Kahf,
Progress, Witr, About. The Witr row opens `Witr Qunoot`: title + Arabic +
back only, active mushaf font/script at persisted size, stays awake, no
Display sheet/Dimmer/Reading-mode machinery. A one-time practice-only
tour (8 cards, snapshot-restoring) runs on first Continue from Home;
replayable via About > How to use. The Display bottom sheet holds:
Reading-mode caption, Dimmer slider, Text size, Script selector, Arabic
font. A passive always-on edge progress rail (Juz-local; 12-page on
Al-Kahf track) shipped in 0.3.0; footer counters unchanged. TalkBack is
explicitly NOT a release gate (owner decision); accessible names remain
normal hygiene.

OWNER-LOCKED DECISIONS for this release (2026-12-30 to 2027-01-01):

1. Keep the edge rail exactly as shipped (an earlier plan to delete it
   when a seam mark landed is superseded). ADD an in-flow page-end
   hairline: mock A, a 1dp x 28dp `#5F6B70` hairline centred in a 20dp
   in-flow row at the bottom of every page item except the last page of
   the current track (main 604, Al-Kahf 304). It shows at every boundary,
   including before a page-top surah opener or Juz divider (no
   exceptions, predictable). No text, number, semantics or pointer input.
   Zero other seam padding.
2. Both page guides get independent persisted switches in the Display
   sheet (new "Page guides" section): `Edge rail` and `Page-end mark`,
   48dp targets, visible On/Off. All four combinations must work in both
   tracks and both scripts. Persistence = new AppState fields + schema
   v6 -> v7 bump with codec migration tests. Proposed defaults: BOTH ON,
   for fresh installs and for v6 migration (rail On preserves today's
   behaviour; seam mark On so it is discoverable). Logical text, offsets,
   counts, assets unchanged.
3. The tour must teach this: revise the existing edge-rail tour card so
   the user learns both guides exist and can be toggled in Display.
   Practice tour may force-show guides in memory when the user turned
   them off (precedent: practice tour already forces Reading mode On).
   Proposed: keep 8 cards, revise the rail card, no new card.
4. Duas index (triggered by a second verified dua): Home `Witr` row
   becomes `Duas`, opening a Duas index listing: Witr Qunoot (existing
   screen, unchanged text), Laylatul Qadr dua, Surah Al-Qadr. Each opens
   a detail screen: title + Arabic + back only. Back map: Duas -> Home,
   detail -> Duas (pure BackNavigationPolicy + JVM tests, same pattern as
   About/Licences).
5. Laylatul Qadr dua stored wording is OWNER-VERIFIED (2027-01-01),
   the Ibn Majah 3850 form fetched from Sunnah.com, no added punctuation:
   `اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي`
   (Tirmidhi 3513 print adds one word; owner chose Ibn Majah form.)
   References live in repo docs/code comments ONLY, never on screen:
   Witr Qunoot = Abu Dawud 1425 (Hasan ibn Ali); Laylatul Qadr dua =
   Tirmidhi 3513 / Ibn Majah 3850 (Aishah). No translation,
   transliteration, source lines, headings or explanatory text on any
   dua screen. No Hijri calendar logic, reminders or notifications.
6. Surah Al-Qadr (97:1-5) is a dedicated Arabic-only screen like Witr
   Qunoot (owner confirmed over a reader jump). Text extracted verbatim
   from pinned mushaf assets per active script (97:1-5 sit on page 598;
   asset line 0 begins with the basmalah prefix before 97:1, mirroring
   the Home basmalah extraction precedent). Active mushaf font/script at
   persisted global size, RTL, top-anchored vertical scroll, stays
   awake, no Display/Dimmer/Reading-mode guard. Whether the basmalah
   shows on that screen is an open detail.
7. Out of scope: Digital Khatt font/text (tested 2027-01-01: font-only
   fails on current text encoding - missing marks become .notdef;
   paired text would be a third 604-page copy. Parked by owner),
   ruku/hizb signs, other duas (need owner-supplied texts), adaptive
   icon, any permission/dependency/minSdk change.
8. Release tier 2 (code + schema storage extra checks): green gate
   (JVM tests + validate script + no-INTERNET check), install-over
   0.3.1 on minSdk API 26 and API 36, core flow, force-stop/relaunch,
   layout canaries 320dp/200% + landscape, TECNO glyph/spacing checks
   (both Arabic faces at 20/30/44sp, boundaries coinciding with
   openers/Juz dividers p502/p582/p601-604, p293 both tracks).

Files this touches (for build realism): `ui/HomeScreen.kt` (row label),
new `ui/DuasScreen.kt` + generalised dua detail (from `ui/WitrScreen.kt`),
`ui/BackNavigationPolicy.kt`, `domain/WitrText.kt` sibling constants,
`data/PageAsset.kt` (Qadr extraction), `reader/ReaderScreen.kt`
(DisplaySheet, EdgeProgressRail, page items, tour anchors),
`domain/EdgeRailMath.kt` (unchanged), `domain/ReadingTypes.kt` +
`data/StateCodec.kt` (schema v7), `domain/TourPolicy.kt` + `ui/TourOverlay.kt`,
JVM tests under `app/src/test`, docs (state/design/ADRs/README).

---

## JOB CARD A — BUILD GRILL (send to Claude)

Attack the implementation. Permissions (none may be added), API level,
persistence and the v6->v7 migration (missing-field defaults across
v1-v6 fixtures, corrupt/newer-schema behaviour, fields surviving script/
track switches and process death), the live-toggle problem (seam row
adds 20dp per page: scroll anchor, restore, premeasured page blocks,
Choose Juz/surah-picker/Continue jumps must never show an orphan mark),
Display sheet at 320dp/200% font and landscape with two more switches,
tour snapshot restore when guides are force-shown in practice,
semantics for two decorative guides vs footer duplication, performance
of per-page hairline rows in the LazyColumn, Qadr text extraction
(loading, fallback if asset missing, both scripts), tests that would
not cover this, release-gate gaps, and the cheaper alternative.
Flag cross-boundary blockers in one line each. No redesign, no code.

## JOB CARD B — DOMAIN GRILL (send to DeepSeek or Qwen)

Find every place this plan contradicts the locks above, a documented
promise, or the app's stated scope. Check: both-defaults-ON for existing
users (a new hairline appearing on every page after update - surprise
or feature?), seam mark before EVERY opener/Juz divider including
p601-604 triple openers, tour card teaching toggles without clutter or
contradicting "extras live on screens the user deliberately opens",
Duas index naming (index title, item labels `Witr Qunoot` /
`Laylatul Qadr` / `Surah Al-Qadr` - exact wording), basmalah on the
Surah Al-Qadr screen, dua screens reusing Witr rules verbatim, back-map
consistency (detail -> Duas -> Home, system back mirrors), Home row
rename Witr -> Duas against ADR history that locked `Witr` until a
second text, Friday/Al-Kahf and Reading-mode interactions (none claimed
- verify), and scope creep (settings smell in Display?). Quote the
lock or promise each hit rests on. No style opinions, no redesign, no code.

---

Both cards end with (verbatim):

Answer in English only — write your entire reply in English, with no Chinese characters anywhere (headings, ❓/➡️ lines and quotes included); DeepSeek and Qwen default to Chinese unprompted.

# Shabgah — state

Last verified 2026-12-15. Kotlin/Compose scaffold exists and builds; no reader
or Quran data pipeline yet. This is the resumption point.

## What it is

An offline Android Quran reader for one moment: reciting during Tahajjud in a
dark room, then reading the Witr dua. Arabic only. One dominant Continue
action, a fitted 15-line Madani page, continuous Juz reading, a saved Place
that browsing cannot overwrite, Witr Qunoot one tap away, a small Duas index,
Al-Kahf on Fridays, and quiet progress with an optional 30- or 60-night khatm
plan.

Display name, launcher label and wordmark: **Shabgah** (Urdu/Persian: place
of the night; Urdu **شب گاہ**), locked 2026-12-15. Slug `shabgah`; package id
and namespace `io.github.hammer1900.shabgah`. The local folder was renamed to
`~/apps/shabgah`; the launcher icon is still undecided (open items 1 and 2).

Founding decisions:
[ADR 0001](adr/0001-single-purpose-night-quran-reader.md) (scope),
[ADR 0002](adr/0002-place-vs-view-reading-and-preview.md) (Place vs View),
[ADR 0003](adr/0003-night-first-ribbon-visual-system.md) (visual system and
icon direction),
[ADR 0004](adr/0004-offline-mushaf-data-and-generated-layout.md) (offline data
and generated page layout). Domain terms: [`../GLOSSARY.md`](../GLOSSARY.md).
Design rules: [`design.md`](design.md).

## Locked decisions

### Product

- User and moment: a Pakistani Muslim who reads Arabic script and does not
  want translation or transliteration while praying; prays Tahajjud nightly
  with the lights off; reads Witr qunut from his own image today; reads Surah
  Al-Kahf on Fridays; wants to finish the Quran in 30 nights (Ramadan, about
  20 pages / 1 Juz a night) or 60 nights (about 10 pages a night).
- The app is offline and on-device only: no account, cloud, ads, network
  permission, analytics or notifications. No location, no prayer times.
- **Arabic only.** No translation, transliteration, tafsir, audio, tajweed
  colouring, word-by-word or share cards. UI chrome is English.
- **Clutter budget.** Every element must be touched in the act of praying.
  Extras live on separate screens the user deliberately opens. The user's
  own example: he never read the Urdu translation under his Witr dua in
  years; it is clutter. The same rule killed source lines and hadith
  headings on dua screens.
- **No gamification.** No streaks, badges, red missed-night marks,
  leaderboards, praise copy or competition. Progress reports; it does not
  judge.
- **No image model writes religious text.** Never generate Quran, hadith or
  dua text. Source all Arabic from a verified text and have the user check
  it. Stitch mockups used skeleton lines only; the AI-rendered pseudo-Arabic
  icon medallion was rejected.

### Home

- Almost empty. Continue is the only hero; everything else is quiet text.
- Returning reader: Qwen-style bordered Continue block (the one Qwen Stitch
  screen we adopt), restyled in Claude's tokens: `Continue` small / `Juz 4,
  page 9 of 20` in Literata / `11 pages left in this Juz`.
- Secondary plain-text actions: `Choose Juz`, `Duas`, `Al-Kahf`, `Progress`.
  No bottom navigation, tabs, dashboard, settings screen or search.
- Friday only: a quiet `Surah Al-Kahf` card at the bottom, below Continue and
  the four actions. No explanatory sentence.
- First run: `Begin Juz 1` as the single hero; no onboarding slides or
  permission prompts.
- No plan line on Home; the khatm plan lives in Progress.
- System status and navigation bars are visible on Home and the non-reader
  screens; hidden in the reader and states opened from it (Preview, Witr
  when opened from the reader, Al-Kahf, Dimmer).

### Reading model (the trust rule)

- **Place** = saved reading position, page plus the screen segment within that
  page when the page is split. **View** = screen on show.
- Continue opens Place in **Reading mode**. A forward turn off the final screen
  of a page completes that page, moves Place forward, and counts that page and
  its passed ayat toward tonight. Turns between screens of the same page are
  discrete page turns (never free scroll) and do not complete the page; Place
  remembers the segment. Mid-page segment counting is provisional until the
  real-app test.
- Any jump outside the normal forward flow — Choose Juz, Progress look-ahead,
  or a backward look at an earlier page — opens **Preview mode**. Banner:
  `Previewing Juz 5, Page 1 of 20` / `Your place: Juz 4, Page 9 of 20`, with
  `Return to my place` and `Start reading here`. Preview turns never move
  Place, never count, never complete a Juz, and closing from Preview leaves
  Place untouched.
- Only `Start reading here` moves Place to the viewed page. It is the
  deliberate way to relocate and to re-read from an earlier page.
- System back / Home in Reading returns Home with Place preserved; in Preview
  it returns to the source screen (or Home).
- **Counting:** a page is completed only when left by a forward turn from its
  final screen in Reading. Closing on a page before completing its final
  screen leaves it in progress. Ayat count when their end marker is passed.
  Preview and backward viewing never count. Reading is never inferred from
  scroll speed or dwell time.
- **No free scrolling.** The standard 15-line Madani page is the content unit,
  not necessarily one physical screen. At the user's comfortable text size a
  page may occupy **1–3 fitted screens**; each turn is discrete. Juz, page and
  khatm counting stay page-based. The exact split/resume semantics are
  provisional until the real-app typography test.
- **Build status:** single-module Kotlin/Compose scaffold, corrected Juz page
  source and JVM tests; placeholder launcher icon from the Android SDK. No
  reader, data assets or persistence yet.
- **No edge-swipe page turns** (they collide with the Android back gesture).
  Left side turns forward, right side turns back, centre neutral; visible
  carets too. Exact tap-zone split to test on device.
- **Juz transitions:** forward turn from last assigned page of Juz N to first
  page of Juz N+1 stays in Reading; Juz indicator updates and a brief
  non-blocking banner reads `Juz 4 complete` / `Juz 5 begins`. No dialog or
  dismiss. The ribbon resets to the new Juz's start while the banner shows.
  Crossing in Preview never completes a Juz. Completing all **604 unique
  pages** in the cycle produces a calm khatm-complete state with `Start a new
  cycle` (normally on the forward turn leaving page 604 in a straight read;
  if gaps were filled later, on whichever page completes the set). New cycle
  resets Place to page 1, clears the completed set, keeps nightly history and
  ends the active plan. Reaching page 604 with fewer than 604 unique pages
  never declares khatm.
- Page-based Juz ranges (verified against the 15-line Madani page mapping):
  Juz 1 pages 1–21; Juz 2 22–41; Juz 3 42–61; Juz 4 62–81; Juz 5 82–101;
  Juz 6 102–120 (19 pages); Juz 7 121–141 (21); Juz 8–9 142–181; Juz 10
  182–200 (19); Juz 11 201–221 (21); Juz 12–29 222–581 (20 each); Juz 30
  582–604 (23). Four pages start a new Juz partway down: p62 (3:92/3:93,
  Juz 3→4), p121 (5:81/5:82, 6→7), p201 (9:92/9:93, 10→11) and p502
  (45:37/46:1, 25→26). The page-based model assigns each shared page to the
  later Juz; the Juz indicator follows that page label and the transition
  banner fires on the forward turn across the boundary.

### Progress, counting and plan

- One quiet Progress screen, never in the reader. Tonight: pages, ayat, Juz
  status. Completed Juz. Last 7 nights (rolling window including zero nights;
  total divided by 7; zero rows look like any other row). Optional 30-night
  or 60-night khatm plan; `No plan` is default. Projected finish at current
  7-night pace. Plain nightly history.
- Khatm progress counts **unique completed pages in the current cycle** out
  of 604, so jumping and re-reading do not inflate or deflate progress.
  Tonight counts every forward Reading turn (re-reads count for tonight, but
  never duplicate a page in the cycle set). History rows use relative labels
  (`Tonight`, `Last night`, `2 nights ago`) rather than dates, so they cannot
  contradict the Friday Home card.
- Last 7 nights includes tonight as the newest row; average = total ÷ 7 with
  zero nights included. Juz `pages left` excludes the current in-progress
  page; khatm remaining = 604 − unique completed pages (includes the current
  page). Plan nights are calendar-anchored from the plan-start night; switching
  plan restarts the night count at the switch night.
- Plan copy: `Night 12 of 30`, `About 30 pages a night to finish on plan`,
  `At your recent pace: around mid-March 2027`. Canonical math: 69 unique
  pages completed, 535 remaining; plan Night 12 of 30 has 18 nights after
  tonight → 535 / 18 ≈ 30 pages/night; pace 535 / 6 ≈ 89 more nights. Zero
  recent pace shows plain "no recent pace" (no date, no shaming). No shaming
  when behind.
- Canonical sample data (use in fixtures/mockups): Place Juz 4 page 9 of 20;
  tonight 8 pages, **62 ayat** (pages 62–69, verse end markers), Juz 4 in
  progress; Juz 1–3 completed; last 7 nights 8, 6, 7, 0, 9, 5, 7 = 42, average
  6; plan Night 12 of 30, about 30 pages/night to finish on plan; current pace
  about 89 more nights, around mid-March 2027. Full table in `docs/design.md`.
  (Earlier fixture said 54; corrected 2026-12-15.)
- Night boundary: reconciled as local noon to next local noon, keyed by the
  `LocalDate` of the evening on which the night begins, so after-midnight
  Tahajjud counts with the previous evening. Compute from device `ZoneId` at
  each forward turn; accept reassignment if zone changes. Friday uses current
  device `LocalDate` at render time (accept midnight seam; no Maghrib-based
  rule). No location/prayer-time machinery. Inject clock + zone into domain.
- End-of-session summary: `Tonight` with pages, ayat, Juz status, `Close` and
  optional `Progress`; calm, no chart or celebration. It is shown after
  leaving the reader (exact trigger to confirm during UX build). This remains
  in scope.
- Progress ends with one quiet `Sources & credits` plain-text entry, opening
  the source/licence credits (Tanzil attribution, tanzil.net link, data/font
  notices). User approved this addition 2026-12-15. No settings screen.

### Duas

- Witr screen: title `Witr Qunoot`, Arabic only, back. **No translation,
  transliteration, source line, hadith heading, description or essay.** All
  such lines in Stitch screens are removed.
- Exact Witr wording is the user's image: the Hasan ibn Ali narration,
  `Allahumma ihdini fiman hadayta ... tabarakta Rabbana wa ta'alayt.` Do not
  substitute the other qunut narration. Verify the Arabic against a trusted
  text before shipping.
- Duas index: `Witr Qunoot` pinned first with ribbon line and `Pinned`;
  candidate occasion duas (not yet confirmed by user): `Laylatul Qadr`,
  `Beginning of night prayer`, `Waking for Tahajjud`, `After-Witr dhikr`.
  Rows are title only; no subtitles or descriptions.
- Witr is one tap from the reader via a small `Witr` text control in the top
  band; returning restores the exact page, mode and dimmed state without
  lighting system bars. The Duas action on Home opens the index.

### Al-Kahf

- Separate reading track for 18:1–18:110 on 12 fitted mushaf pages (293–304),
  own saved position, no Juz state or ribbon, never touches Place or khatm
  progress. Note: page 293 opens with 17:105–111 (end of Al-Isra) followed by
  18:1–4; p302 begins Juz 16; p304 ends 18:110. The track shows full fitted
  pages 293–304 (text never edited) and a plain end-of-track state after 304.
  Same Reading/Preview rules apply within the track. Top band: Home,
  `Al-Kahf`, dimmer; no Witr shortcut. Bottom: carets, `Page 3 of 12`,
  `9 pages left`.
- Friday-only quiet card on Home, below Continue; always reachable from the
  `Al-Kahf` action. Friday uses device local calendar day. Al-Kahf pages/ayat
  are **excluded** from tonight, averages and Progress totals (user confirmed
  2026-12-15); the track keeps only its own `Page 3 of 12` / `9 pages left`.

### Reader and dimmer

- Immersive 15-line mushaf page, Uthmani Arabic, RTL, fitted, no free scroll.
  Top band: `Home` left; sun/brightness icon and `Witr` right. Bottom band:
  2px ribbon progress filled from right, carets, and quiet `Juz 4` /
  `Page 9 of 20` / `11 pages left` (no middle dots). Controls never overlay
  the page. The Stitch split-circle dimmer icon is replaced by a normal sun
  icon. Screen stays awake while reading.
- Dimmer: compact raised control in the reader (label `Dimmer`, dim sun icon,
  warm slider around 40%, bright sun icon, `Done`), never a sheet, white
  overlay or blue light. Leaving reader restores normal brightness. Use
  window-level brightness (no system permission); confirm on device.

### Visual system and icon

- Base: Claude's Stitch design system (`docs/design/stitch/claude/`), with
  Qwen's Continue block on Home. Tokens: ground `#000000`, raised `#15110C`,
  primary text `#C4B08A`, secondary `#94836A`, page ink `#BFA982`, ribbon
  `#A8714F`, hairline `#2A2318`, button border `#6B5A3E`. Literata (Juz
  numerals/titles) + Source Sans 3 (UI) + a verified Quranic mushaf face.
  12px radius, 4px spacing base, 24px margins (16px page margins), 48dp
  targets, dark bordered primary button (no bright filled brass). True black
  is deliberate.
- No gradients, glass, neon, blue/purple, white slabs, shadows, emoji, card
  grids, eyebrow labels, tracked caps, middle-dot meta strings, religious
  clichés. The Ribbon is the only accent and marks Place/progress only.
  Details in `docs/design.md`.
- **Icon undecided.** The user rejected Claude's page-and-ribbon primary and
  "Slot" alternate, Gemini's four geometric marks (Sanctuary Threshold,
  Stationary Pillar, Station Marker, Open Ring) and an AI-rendered gold
  medallion with pseudo-Arabic. Current direction: the app name as real Urdu
  calligraphy with an open book adjusted at the bottom into one composition;
  flat, night palette, no medallion copy, no Quranic text, no ® mark,
  readable at 48px. Image generators cannot be trusted to spell Urdu; draw
  with real letterforms once the name is chosen.

### Stack (reconciled, not built)

- Kotlin, Jetpack Compose, single activity, compile/target SDK 36, **minSdk 26
  locked** (native `java.time`). Offline JSON Quran/layout assets; **Preferences
  DataStore** with one versioned JSON state blob and single transactional write
  per forward turn (no SharedPreferences, no Room unless earned). Persist Place,
  cycle/completed-page set (604-bit bitset), tonight/nightly history, plan and
  Al-Kahf place; Reading/Preview mode is transient; Continue always opens
  Reading. No network permission; add a merged-manifest check for INTERNET and
  an airplane-mode device smoke test.
- Single Gradle module `:app` with a pure-Kotlin `domain` package/source set
  (no multi-module yet; split only when a second consumer exists) so Place/
  Preview, counting, Juz boundaries, khatm, averages, plan math and time rules
  run as JVM tests with injected clock + `ZoneId`. Keep `tools/` validation
  script outside the app module. Test layers: JVM domain tests; small
  instrumented suite for DataStore persistence and merged-manifest
  permissions; manual device checklist for rendering, bars, dimmer and
  dark-room readability.
- Workspace tooling: JDK 21 installed; run Gradle on JDK 21 with Java/Kotlin
  bytecode target 17 (no second JDK needed). Android SDK platforms android-36
  and build-tools 35/36 are installed; cached Gradle 8.14.7, AGP 8.13.2,
  Kotlin 2.2.20. Pin one tested matrix in `AGENTS.md` at scaffold and verify
  with a real build before locking; DeepSeek's AGP 8.9.3/JDK 17 specifics are
  not current for this machine.
- Asset-size budget target ≤ 10 MB for text/layout/font assets; validation
  script reports compressed/uncompressed sizes and checksums. Domain uses
  `java.time` with injected clock/zone; no wall-clock calls in domain.
  Final stack commands and the single green command go in `AGENTS.md` when the
  project is scaffolded.

## Design process and artifacts (history)

- Four models were prompted with a shared brief: DeepSeek (state model),
  Qwen (restraint/domain), Claude (art direction), ChatGPT (interaction and
  copy). Outputs were reconciled: keep Claude's visual system + Qwen's Home
  Continue block + DeepSeek's Place/Preview model + ChatGPT's microcopy.
- Stitch runs: Claude (6 screens + 4 follow-up = 10 screens) and Qwen
  (5 screens). Rendered and reviewed; Claude chosen as visual base, Qwen's
  Home hero adopted. HTML exports preserved in `docs/design/stitch/claude/`
  and `docs/design/stitch/qwen/`; generated under the earlier title
  "Tahajjud". The four follow-up Claude screens cover Preview, Choose Juz,
  Al-Kahf and Dimmer.
- Superseded Stitch details are listed in `docs/design.md`: Friday card moved
  below Continue; Qwen Continue block merged into Claude tokens; Witr source
  lines removed; Progress weekday dates replaced by relative labels and 74
  ayat corrected to 54, then reconciled to **62** on 2026-12-15 (end-marker
  count on pages 62–69); Juz transition ribbon reset; sharper dimmer icon.
- Icon explorations all rejected; see above. Name candidates explored:
  Shabgah chosen and locked; see open item 1.

## Foundation grill reconciliation (2026-12-15)

Grills run on the Phase 1 foundation slice (Qwen domain + DeepSeek build).
Verified facts and settled build defaults; open user choices stay in Open items.

- **Data licence blocker (verified):** Quran Foundation Developer Terms
  (updated 2026-11-20) prohibit redistributing raw API data / build-time
  bundles; offline copies require Content Sync refreshed at least every 7 days
  when online — impossible under our no-network permission. Quran.com API data
  is out. Tanzil Quran text is CC BY 3.0, verbatim only (no text changes),
  requires source indication, link to tanzil.net and copyright notice; it
  provides Uthmani text only, no page/line mapping and no Indo-Pak text. A
  licence-cleared line-level Madani layout mapping is still needed; `quran-meta`
  (MIT) has ayah/page/juz metadata lists but not line-level text.
- **Verified page/Juz corrections:** Juz page ranges corrected (Juz 6 and 10
  are 19 pages; Juz 7 and 11 are 21; Juz 1 21 and Juz 30 23); four shared
  mid-page Juz starts: p62, p121, p201, p502 (Qwen found three, missed p502).
  Full ranges and page 62 rule are in Reading model above. Canonical sample is
  62 ayat (pages 62–69), not 54. Madani pages 1 and 2 have 8 line entries, so
  validation must check ≤15 line slots/exceptions, not exactly 15 text lines.
- **Al-Kahf:** page 293 contains 17:105–111 plus 18:1–4; p304 ends 18:110;
  p302 starts Juz 16 inside the track. Track shows pages 293–304 unedited.
- **Qwen overruled/corrected:** (1) end-of-session summary is in the locked
  model (state lines 126–128), keep it; "none in V1" is wrong. (2) Preview
  system back returns to source screen or Home (locked), not always Home.
  (3) Exactly 15 lines/page is false for pages 1–2; use ≤15 line slots.
  (4) Shared pages are four, not three. (5) App licence/F-Droid decision is a
  release-time open item, not a Phase 1 blocker.
- **DeepSeek overruled/corrected:** (1) Do not pin AGP 8.9.3/JDK 17 from stale
  release notes; local environment has JDK 21, platform 36, cached Gradle
  8.14.7, AGP 8.13.2, Kotlin 2.2.20 — verify and pin this matrix at scaffold.
  (2) Use JDK 21 to run Gradle with bytecode target 17; a second JDK is not
  required. (3) App licence/F-Droid target is not required for this local-only
  Phase 1; record constraints before release. (4) Single module + domain
  package is accepted (cheaper than :app/:domain).
- **Accepted from both:** Preferences DataStore single transaction; no
  persisted Reading/Preview mode; merged-manifest no-INTERNET gate + airplane
  mode device test; ≤10 MB asset budget with script-reported sizes; split
  JVM/instrumented/manual tests; Phase 1 device smoke checklist (cold start,
  sample page from assets, no permission prompt, force-stop during write,
  airplane mode); source attribution surface required if Tanzil text is used
  (confirmed 2026-12-15: quiet `Sources & credits` at the bottom of Progress,
  with tanzil.net link); Amiri Quran (OFL, plain
  monochrome, never Colored/tajweed variant) provisional until user's
  dark-room device test; **font face and colour stay fixed; one in-reader
  text-size control is required** (product is both personal and general;
  user decision 2026-12-15). No font picker or settings screen.
- **Data/asset gate:** no Quran/layout asset or font is committed until its
  licence/attribution is cleared and recorded here + an ADR; font and script
  family choices remain provisional until the user's comfort test on his
  phone.

## Open items

1. **App name.** Locked 2026-12-15: **Shabgah** (Urdu/Persian: place of the
   night; Urdu **شب گاہ**). Launcher label and wordmark `Shabgah`; slug
   `shabgah`; package id and namespace `io.github.hammer1900.shabgah`; repo
   name `shabgah` once a remote exists. Do not use `app.shabgah`. Quick search
   found no app-store or GitHub collision, not exhaustive; do a final
   availability check before release. Local folder renamed from
   `~/apps/night-quran` to `~/apps/shabgah`.
2. **Launcher icon.** Direction above; the name is now locked. Draw real Urdu
   Nastaliq letterforms for **شب گاہ** (e.g. with a verified OFL Nastaliq face
   or commissioned calligraphy) + minimal open-book base, flat palette; test
   at 48px, as adaptive foreground in the central safe zone with solid
   `#000000` background, and a single-colour monochrome layer. No final asset
   exists yet; needs user approval. **Parked 2026-12-15** while the foundation
   grills/build proceed. User generated Gemini concepts and likes Concept 2
   (crescent cradling calligraphy, teal/gold, ornate frame); it conflicts with
   the locked no-crescent/no-gold/no-arabesque rules and palette, and is
   raster only. No rule change or asset is locked.
3. **Repo remote, licence, release channels, signing.** No remote, no
   licence file, no store channel, no signing material. Decide before
   release; never generate or replace a key without asking. Convention:
   `~/.android/<slug>.jks` + `~/.android/<slug>-signing.properties` (chmod
   600), not in repo. Plain `vX.Y.Z` tags once a remote exists.
4. **Mushaf/script confirmation and data source.** Working assumption:
   Uthmani Madani, 15 line slots, 604 pages, 30 Juz, 114 surahs, 6236 ayat.
   User confirmed (2026-12-15) that his current app, Ahsanul Bayan, has **no
   line or page system**; its font is selectable (default Al-Qalam; also
   Muhammadi, PDMS Saleem, Noorehuda, etc.), with adjustable size and colour.
   So the fitted 15-line Madani page is a new choice, not matching an existing
   Ahsanul Bayan page layout. User's stated goal (2026-12-15): the app opens
   and he reads; the font must not pain his eyes. He is a normal reader, not a
   hafiz, and has no interest in the line system — treat the fitted page as
   invisible plumbing, not something he must choose. The product is both a
   personal reader and something others may use, so **text size must be
   adjustable** via one in-reader control; the font face and colour stay fixed.
   No settings screen or font/colour picker.
   **Device inspection 2026-12-15:** current app settings show Arabic Font
   `AlQalam`, size `30`, text colour `Default`, theme Dark, layout Horizontal
   Pages, auto-scroll shown; other available faces: Muhammadi, PDMS Saleem,
   NooreHuda, NooreHira. Use this as the eye-comfort reference. User has no
   stated page/script preference; retain the 604-page Madani layout unless the
   font test forces a change.
   **Licence findings (resolved data path 2026-12-15):** Quran Foundation
   developer terms forbid bundling raw API data/offline copies without Content
   Sync (7-day online refresh), so Quran.com API data cannot ship in our
   no-network app. Tanzil text is CC BY 3.0, verbatim (no text changes),
   attribution + link to tanzil.net + copyright notice; Uthmani only, no
   page/line map and no Indo-Pak. `quran-meta` (MIT) supplies the standard
   604-page Madani ayah/page and Juz metadata. We generate our own ≤15-line
   page layout from Tanzil text + those page boundaries; line breaks are ours,
   not a claim of exact printed KFGQPC line positions. Page numbers/Juz/ayat
   stay standard. No QF API data, no unlicensed line dataset. See ADR 0004.
   **Pending user choice:** keep 604-page Madani pagination (recommended;
   matches all locked numbers) vs switch to Indo-Pak 15-line print (611 pages,
   Al-Kahf 294–306 — reopens every page/Juz/sample number); choose script/font
   for eye comfort and test on his phone. Attribution surface confirmed:
   quiet `Sources & credits` at bottom of Progress. Each asset gets a source
   URL/version, licence text and checksum before commit.
5. **Arabic font and 15-line rendering.** Candidate: Amiri Quran (OFL, local
   `/usr/share/fonts/opentype/fonts-hosny-amiri/AmiriQuran.ttf`), plain
   monochrome only (never Colored/tajweed variant), provisional until tested.
   User's current reference: AlQalam at size 30 on his phone. The APK embeds
   AlQalam, Muhammadi, PDMS, NooreHuda and NooreHira, but their redistribution
   terms are unverified; do not copy or ship them without permission. Need
   dark-room device test on the TECNO phone that all 604 pages fit at readable
   size without eye pain, glyph shaping/waqf marks render, and line
   justification looks right; compare against AlQalam look. Data check is ≤15
   line slots (pages 1–2 have 8 line entries), not exactly 15 text lines.
   Mushaf text must never be edited to fit.
6. **Non-Witr duas.** Confirm the list, exact Arabic texts and source
   references: Laylatul Qadr (`Allahumma innaka 'afuwwun...`), beginning of
   night prayer, waking for Tahajjud, after-Witr dhikr are candidates only.
   User's Witr image wording must be transcribed and checked by him. UI
   stays Arabic-only with no source lines.
7. **Time boundaries.** Reconciled default: local noon-to-next-noon night,
   keyed by `LocalDate` of the evening the night begins; Friday = device local
   `LocalDate` at render time; accept midnight/DST/travel seams; no location or
   prayer-time machinery. Confirm user has no objection.
8. **Al-Kahf counting.** **Resolved 2026-12-15:** Al-Kahf is excluded from
   tonight, averages and Progress totals entirely; it never affects Tahajjud
   Place or khatm progress. Locked page span is 293–304 (p293 includes
   17:105–111, p304 ends 18:110); track keeps its own `Page 3 of 12` tracker.
   No extra Progress row.
9. **Mid-page Juz boundary.** Four shared pages: p62 (Juz 3→4 at 3:92/3:93),
   p121 (6→7 at 5:81/5:82), p201 (10→11 at 9:92/9:93), p502 (25→26 at
   45:37/46:1). Reconciled default: page-based model assigns each shared page
   to the later Juz; indicator follows page label; banner fires on forward turn
   across boundary; ribbon resets; document that previous Juz tail ayat sit on
   the shared page. No ayah-level trigger change unless user asks.
10. **Plan and cycle edge cases.** Page-completion timing is already locked
    (forward turn only; closing leaves page in progress) and is not open.
    Reconciled defaults: plan nights calendar-anchored from plan-start night;
    mid-cycle start uses remaining unique pages / remaining nights after
    tonight; new cycle resets Place 1, clears completed set, keeps nightly
    history, ends active plan; last 7 nights includes tonight, zeros included;
    average total ÷ 7; projection remaining unique pages ÷ 7-night average,
    ceil nights, "about" month-year, plain no-pace copy; switching plan
    restarts night count. Confirm user accepts copy.
11. **minSdk/test phone.** **Resolved 2026-12-15:** minSdk 26 locked; test
    phone is a TECNO Spark 20 Pro (`TECNO KJ6`), Android 13 (API 33),
    1080×2460 at 480 dpi. USB debugging works. Use this device for the
    dark-room font/readability test and real-device checks (immersive bars,
    dimmer window flag, themed/monochrome icon, haptics).
12. **UX details to validate in build.** Tap-zone split and one-handed reach;
    end-of-session summary trigger; auto-dismiss timing of Juz banner;
    handling screen-off/app-kill with Place saved; Friday card position on
    small screens; Arabic line fitting under large font scaling; RTL/LTR
    mixing in Compose.
13. **Reading-comfort test (open, before font/size lock).** User's current app
    is AlQalam at 30 in a busy all-in-one app; that is a reference, not proof
    that font is the problem. Do a controlled dark-room comparison on the
    TECNO: same verified Arabic sample and same brightness, varying only one
    thing at a time — typeface (AlQalam reference vs Amiri Quran vs a
    licensed Indo-Pak alternative), size (30/28/26), line height, margins/line
    length, warm ink contrast, and a fitted 15-line page at its maximum
    readable size vs a larger-type screen. Decide face, size, leading and
    whether the 15-line page is comfortable enough; if not, revisit the
    page-per-screen model before building it. No app code needed for the
    samples.
    **Size-control decision (resolved 2026-12-15): product is both personal
    and general.** A single fixed size cannot claim universal comfort. Keep
    one locked font face and fixed night colour, but allow an in-reader
    **text-size only** control (no font/colour picker, no settings screen),
    persisted, probably folded into the dimmer/Display panel. The real
    comfort test happens in the actual app on the TECNO, not a static mockup;
    do not lock size/leading before that. The old "no font-size controls in
    V1" lock is dropped. **Measured 2026-12-15 (provisional):** at 30 sp on
    the TECNO screen width, page 62 needs about 22–24 wrapped lines with
    AlQalam/Amiri; across 604 pages the average is about 22–23 lines, maximum
    about 28–30. One page per screen would force roughly 18–20 sp — much
    smaller than the user reads now. So the working model is 1–3 fitted
    screens per standard page (page/Juz counting page-based), not one screen
    per page; confirm in the real app before locking. Split-page resume
    semantics: persist page + segment; page completes only on final screen.

## Next

1. Before reader code, run a targeted second dual grill (Qwen domain +
   DeepSeek build) on the changed reader model: adjustable text size,
   1–3 fitted screens per standard page, page + segment Place, final-screen
   page completion. It changes the previously grilled one-page-per-screen
   model, so it is a new non-trivial change. If the user explicitly waives the
   grill, record that in state. Icon remains parked.
2. Build the licensed data path from ADR 0004: Tanzil Uthmani text + quran-meta
   page/Juz metadata + Amiri Quran, generate our own ≤15-line page layout; no
   QF API or unlicensed line dataset. Add source/version/licence/checksum,
   validation (114 surahs, 6236 ayat, 604 pages, corrected Juz table, Al-Kahf
   p293/304, canonical 62 ayat, ≤15 line slots) and measure asset budget
   ≤10 MB.
3. Build the reader shell with DataStore, adjustable text size, sample page,
   Place + segment, Reading/Preview; run the dark-room comfort test on the
   TECNO and lock font face/leading/size range. Then the screens in the locked
   order: Home → Reader → Preview → Juz transition → Dimmer → Witr → Duas →
   Choose Juz → Al-Kahf → Progress.
4. Real-device checks (including dark-room font comfort) before any release.
   No push, tag or store submission without the user's explicit ask in that
   conversation.

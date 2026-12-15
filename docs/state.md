# Shabgah — state

Last verified 2026-12-15. Repo and docs only; no app code. This is the
resumption point.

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
icon direction). Domain terms: [`../GLOSSARY.md`](../GLOSSARY.md). Design
rules: [`design.md`](design.md).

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

- **Place** = saved reading position. **View** = page on screen.
- Continue opens Place in **Reading mode**. Forward page turn completes the
  page being left, moves Place forward, and counts that page and its passed
  ayat toward tonight.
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
- **Counting:** a page is completed only when left by a forward turn in
  Reading. Closing on a page before turning forward leaves it in progress.
  Ayat count when their end marker is passed. Preview and backward viewing
  never count. Reading is never inferred from scroll speed or dwell time.
- **No free scrolling** in the reader: one fitted 15-line page per screen.
- **No edge-swipe page turns** (they collide with the Android back gesture).
  Left side turns forward, right side turns back, centre neutral; visible
  carets too. Exact tap-zone split to test on device.
- **Juz transitions:** forward turn from last assigned page of Juz N to first
  page of Juz N+1 stays in Reading; Juz indicator updates and a brief
  non-blocking banner reads `Juz 4 complete` / `Juz 5 begins`. No dialog or
  dismiss. The ribbon resets to the new Juz's start while the banner shows.
  Crossing in Preview never completes a Juz. Page 604 completion produces a
  calm khatm-complete state with `Start a new cycle`; new cycle resets Place
  to page 1, keeps history.
- Page-based Juz ranges: Juz 1 pages 1–21; Juz 2–29 are 20 pages each; Juz 30
  pages 582–604. Juz 4 pages 62–81, Juz 5 pages 82–101. See open item 9
  about Juz 4 starting partway down page 62.

### Progress, counting and plan

- One quiet Progress screen, never in the reader. Tonight: pages, ayat, Juz
  status. Completed Juz. Last 7 nights (rolling window including zero nights;
  total divided by 7; zero rows look like any other row). Optional 30-night
  or 60-night khatm plan; `No plan` is default. Projected finish at current
  7-night pace. Plain nightly history.
- Khatm progress counts **unique completed pages in the current cycle** out
  of 604, so jumping and re-reading do not inflate or deflate progress.
  History rows use relative labels (`Tonight`, `Last night`, `2 nights ago`)
  rather than dates, so they cannot contradict the Friday Home card.
- Plan copy: `Night 12 of 30`, `About 30 pages a night to finish on plan`,
  `At your recent pace: around mid-March 2027`. No shaming when behind.
- Canonical sample data (use in fixtures/mockups): Place Juz 4 page 9 of 20;
  tonight 8 pages, 54 ayat, Juz 4 in progress; Juz 1–3 completed; last 7
  nights 8, 6, 7, 0, 9, 5, 7 = 42, average 6; plan Night 12 of 30, about 30
  pages/night to finish on plan; current pace about 89 more nights, around
  mid-March 2027. Full table in `docs/design.md`.
- Night boundary for "tonight" and averages: **proposed** local noon to next
  local noon, so after-midnight Tahajjud counts with the previous evening
  (open item 7).
- End-of-session summary: `Tonight` with pages, ayat, Juz status, `Close` and
  optional `Progress`; calm, no chart or celebration. It is shown after
  leaving the reader (exact trigger to confirm during UX build).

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

- Separate reading track for 18:1–18:110, 12 mushaf pages (293–304), own
  saved position, no Juz state or ribbon, never touches Place or khatm
  progress. Top band: Home, `Al-Kahf`, dimmer; no Witr shortcut. Bottom:
  carets, `Page 3 of 12`, `9 pages left`.
- Friday-only quiet card on Home, below Continue; always reachable from the
  `Al-Kahf` action. Friday uses device local calendar day (open item 7).
  Whether Al-Kahf pages/ayat count in tonight's total is open item 8.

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

### Stack (proposed, not built)

- Kotlin, Jetpack Compose, compile/target SDK 36, minSdk TBD (proposed 26).
  Offline data in assets; local persistence via SharedPreferences/DataStore
  or equivalent (no server, no Room unless needed). No network permission.
  Use a single-activity Compose app with a tiny pure-Kotlin domain layer for
  Place/Preview, counting, Juz boundaries, khatm and averages so it is
  testable on the JVM. Existing workspace tooling: JDK 21 (Gradle toolchain
  17), Android SDK at `~/Android/Sdk`, Chrome available for local previews.
  Final stack commands go in `AGENTS.md` when the project is scaffolded.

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
  ayat corrected to 54; Juz transition ribbon reset; sharper dimmer icon.
- Icon explorations all rejected; see above. Name candidates explored:
  Shabgah chosen and locked; see open item 1.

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
   Uthmani Madani, 15 lines, 604 pages, 30 Juz, 114 surahs, 6236 ayat. User
   confirmed (2026-12-15) that his current app, Ahsanul Bayan, has **no line
   or page system**; its font is selectable (default Al-Qalam; also
   Muhammadi, PDMS Saleem, Noorehuda, etc.), with adjustable size and colour.
   So the fitted 15-line Madani page is a new choice, not matching an existing
   Ahsanul Bayan page layout. User's stated goal (2026-12-15): the app opens
   and he reads; the font must not pain his eyes. He is a normal reader, not a
   hafiz, and has no interest in the line system — treat the fitted page as
   invisible plumbing, not something he must choose. Still to settle in the
   foundation work: script/text family (Uthmani Madani vs Indo-Pak style used
   by those fonts) chosen for comfort + licence; font size/colour controls are
   deliberately out in V1 (dimmer only). Pick a verifiable text + page/line
   mapping dataset with clear licence/attribution (Quran.com API word line
   numbers were inspected; Tanzil/Quran Foundation terms must be checked;
   store provenance, checksum and a validation script in repo). Validate
   counts and page line counts before UI work.
5. **Arabic font and 15-line rendering.** Candidate: Amiri Quran (OFL, local
   `/usr/share/fonts/opentype/fonts-hosny-amiri/AmiriQuran.ttf`). KFGQPC
   Uthmanic Script Hafs used by models has unverified redistribution terms;
   do not ship without permission. Need real-device test that all 604 pages
   fit at readable size, glyph shaping/waqf marks render, and line
   justification looks right. Mushaf text must never be edited to fit.
6. **Non-Witr duas.** Confirm the list, exact Arabic texts and source
   references: Laylatul Qadr (`Allahumma innaka 'afuwwun...`), beginning of
   night prayer, waking for Tahajjud, after-Witr dhikr are candidates only.
   User's Witr image wording must be transcribed and checked by him. UI
   stays Arabic-only with no source lines.
7. **Time boundaries.** Confirm "night" as local noon-to-next-noon (so
   after-midnight Tahajjud belongs to the night before) and "Friday" as the
   device local calendar day. No location/prayer-time machinery planned.
8. **Al-Kahf counting.** Does reading Al-Kahf add to tonight's pages/ayat
   total? It must never affect Tahajjud Place or khatm progress. Proposed:
   count it in the day's/total recitation summary separately, not khatm.
   Confirm with user.
9. **Mid-page Juz boundary.** Juz 4 begins on page 62 after 3:92 (Juz 3);
   page 62 is also commonly listed as Juz 4's first page. Decide how the
   reader assigns page 62, when the Juz 3→4 banner appears, and how
   "pages left in Juz" counts it, without claiming a false full-page
   boundary. Juz 4→5 (p.81→82) is clean.
10. **Plan and cycle edge cases.** Confirm how a 30/60-night plan starts if
    the user is already mid-cycle (target from remaining unique pages /
    remaining nights), what resets on a new cycle (unique-page set, history
    retained), average definition (last 7 nights, zeros included) and exact
    projected-finish copy. Confirm page-completion on forward turn only:
    closing on a page without turning leaves it in progress.
11. **minSdk/test phone.** Proposed minSdk 26; confirm the user's phone model
    and Android version so immersive bars, dimmer brightness window flag,
    themed/monochrome icon and haptics are tested on real hardware.
12. **UX details to validate in build.** Tap-zone split and one-handed reach;
    end-of-session summary trigger; auto-dismiss timing of Juz banner;
    handling screen-off/app-kill with Place saved; Friday card position on
    small screens; Arabic line fitting under large font scaling; RTL/LTR
    mixing in Compose.

## Next

1. Design and approve the icon with real Urdu calligraphy of **شب گاہ** + book
   base; test at 48px.
2. Confirm open items 4–11, especially mushaf/script, data/font licence and
   the Witr text.
3. Scaffold the Android project (Kotlin + Compose), add the data pipeline and
   pure-Kotlin domain tests first, then screens in the locked order: Home →
   Reader → Preview → Juz transition → Dimmer → Witr → Duas → Choose Juz →
   Al-Kahf → Progress.
4. Real-device checks before any release. No push, tag or store submission
   without the user's explicit ask in that conversation.

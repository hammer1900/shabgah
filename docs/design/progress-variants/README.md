# Shabgah — Progress screen directions (solving the Progress overload)

**Status:** design exploration, 2026-12-19 — **owner selected the hybrid on
2026-12-19: 01 Quiet Ledger for Progress, with `About Shabgah` moved to a
fifth row on Home (no About row on Progress). Grilled with Qwen + DeepSeek and
implemented in app code 2026-12-19:** Home five-row index (56 dp min rows) ->
`About Shabgah` detail (runtime version meta + `How to use`, `Send feedback`,
`Licences`; 64 dp min rows), Progress pure Quiet Ledger report with no utility
footer, Licences back to About Shabgah, explicit back map + policy tests
(58 JVM tests green). Design artifacts remain the record of the directions and
grill; no commit, tag or push.

**Preview:** [`chosen-direction.png`](chosen-direction.png) (hybrid) ·
[`contact-sheet.png`](contact-sheet.png) (all alternatives) ·
**FigCraft source:** [`shabgah-progress-variants.figcraft`](shabgah-progress-variants.figcraft)

| # | Variant | Main artboard | Companion artboards |
|---|---|---|---|
| **Chosen** | **Quiet Ledger + Home holds About** (hybrid of 01 + 02's Home row) | [`01-quiet-ledger-home-about-progress.png`](01-quiet-ledger-home-about-progress.png) | [`home-five-row-about.png`](home-five-row-about.png) · [`about-shabgah-from-home.png`](about-shabgah-from-home.png) |
| 00 | **Current Progress (today)** — baseline | [`00-current-progress.png`](00-current-progress.png) | — |
| 01 | **Quiet Ledger** (original — About on Progress) | [`01-quiet-ledger.png`](01-quiet-ledger.png) | [`about-shabgah.png`](about-shabgah.png) |
| 02 | **Night Report** (utilities on Home, report airy) | [`02-night-report.png`](02-night-report.png) | [`02-home-five-row.png`](02-home-five-row.png) |
| 03 | **Khatm First** | [`03-khatm-first.png`](03-khatm-first.png) | [`about-shabgah.png`](about-shabgah.png) |
| 04 | **Quiet Sheet** | [`04-quiet-sheet.png`](04-quiet-sheet.png) | [`04-quiet-sheet-state.png`](04-quiet-sheet-state.png) |

---

## The problem (open item 15)

`ProgressScreen.kt` currently mixes two unrelated jobs in one long scroll
column:

1. **Reading record:** Tonight (`8 pages`, `62 ayat`, place), Completed Juz,
   Khatm plan (three options + status + pace + projection), Last 7 nights
   (average + 7 rows).
2. **App help / legal / feedback:** `How to use`, `Send feedback`, `Licences`
   — three full-width 60 dp bordered `RowAction` rows with label + arrow,
   sitting after the longest section as if they were report controls.

Diagnosis from the rendered baseline ([`00-current-progress.png`](00-current-progress.png),
1080 × 3645 px full scroll column at 3×):

- **Seven blocks** in one column; the utility tail reads with the same weight
  as the plan options and is placed where a reader is least likely to look for
  help or legal notices.
- **Type drifts off the approved scale** (40/46 sp hero, 17 sp and 15 sp
  body-ish lines mixed with 13 sp labels and 14 sp buttons) so hierarchy is
  carried by ad-hoc sizes rather than the token system.
- **Dividers and boxes multiply:** four rules plus three bordered utility
  rows at the end, on true black, turn a quiet report into a settings dump.
- Conceptually, "finish my khatm" (plan + projection), "what I did tonight",
  "my recent history" and "help/licences/feedback" are four different
  intents. The existing four-destination model says extras live on a screen
  the user deliberately opens; Progress currently absorbs the extras because
  there is nowhere else.

The verified canonical sample night is used unchanged in every mockup:
Tonight 8 pages / 62 ayat; place `Juz 4, page 9 of 20`; Completed Juz 1–3;
30-night plan, `Night 12 of 30`, `About 30 pages a night to finish on plan`,
`At your recent pace: around mid-March 2027`; Last 7 nights 8, 6, 7, 0, 9, 5,
7 (average 6 pages a night); variants 03 also uses the documented `69 of 604
pages · 535 left` cycle facts.

---

## Design guidance applied

- **Impeccable (native Android context).** `context` resolved
  `PRODUCT.md` + `docs/design.md`; Operate mode. Kept one dominant fact per
  screen (Tonight), used hierarchy through spacing/type instead of more boxes,
  and applied the "extras live on a screen you deliberately open" rule: rare
  utilities should not share visual weight with the reading record. No
  decorative moves, true black, reduced-motion not implicated (static sheets
  only). 48 dp targets and 8 dp gaps were checked in every layout.
- **ui-ux-pro-max.** `--design-system` returned a generic landing-page
  pattern ("Hero + Testimonials + CTA", Swiss Modernism palette); **rejected**
  as irrelevant to an Android utility screen rather than followed. Kept the
  verified platform checks (touch targets, safe areas, visible labels,
  pressed states, overflow, Android semantics/content descriptions) and
  retried UX guidance; its targeted results were generic web checks, so no
  unverified rule was persisted.
- **design-system.** Three-layer token discipline held: **no new primitive or
  semantic colours** — only existing `Tokens` (Ground, Surface, SurfaceRaised,
  BorderSubtle, BorderStrong, TextPrimary, TextSecondary, ReaderInk, Accent,
  AccentSoft, Pressed, BorderStrongTint, BorderSubtleTint, IconTint,
  ArrowTint, ActionSurface…). Type is snapped back to the documented scale:
  Literata 28/34 title + 32/38 hero; Source Sans 3 16/24 body, 14/20 label,
  13/18 section label; 400/600 only. 12 dp radius for cards/groups, 24 dp
  side margin, 56–64 dp Home rows, 60–64 dp action rows, thin 20 dp arrow
  icon family.
- **Content locks untouched:** Arabic is not invented, edited or placed on
  Progress; the Home growth sheet reuses the verified page-1 basmalah and the
  approved `An-Nisa` / `النساء` title (36 sp KFGQPC) exactly as in the approved
  Home direction.

---

## 01 — Quiet Ledger *(proposed recommendation)*

**Artboard:** 1080 × 2772 px · **Detail:** 1080 × 2460 px
([`01-quiet-ledger.png`](01-quiet-ledger.png), [`about-shabgah.png`](about-shabgah.png))

**Thesis:** Keep Progress as one quiet report, but give it a single calm exit
for the non-reading material: one TextSecondary `About Shabgah` text row with
the thin arrow opens a new `About Shabgah` detail screen that gathers
`How to use`, `Send feedback` and `Licences` in one Home-style index group.

**What changes on Progress:**
- Tonight stays the hero at the approved 32/38 display step (not 40/46);
  `62 ayat` and the place collapse into one 14/20 meta line
  (`62 ayat · Juz 4, page 9 of 20`), instead of 17 sp + 15 sp lines.
- Three full-width bordered utility rows become **zero** on Progress, plus one
  quiet secondary text link row after the final rule. It remains a 48 dp
  target with a visible label and arrow, but reads as a footer exit, not a
  primary control.
- Completed Juz is one body line (`Juz 1 · Juz 2 · Juz 3`), plan options and
  meta lines use the same 14/20 tokens, and Last 7 nights uses tighter 28 dp
  ledger rows so the whole report is ~23% shorter than today's column.
- Divider count drops from four rules to three plus one short footer rule.

**About Shabgah detail:**
- Back label `Progress` (or `Home` when entered from Home in variant 02),
  Literata `About Shabgah` title, one 14/20 meta line
  `Offline Quran reader · version 0.1.0`.
- One composed index group (Surface `#141719`, 1 dp `#55746A` outline,
  12 dp radius, three 64 dp rows, inset 1 dp dividers): `How to use`
  (open book icon), `Send feedback` (envelope icon), `Licences` (page icon).
  Icons are `IconTint #8AA79D`; arrows `ArrowTint #7F9E94`; pressed fill
  `#232A2C`. Every row is one ≥48 dp target with visible label.
- This preserves the four-destination model: `About Shabgah` is a detail
  screen from Progress, exactly like the old `Licences` detail. `Licences`
  itself remains a separate notice screen opened from About.

**Tradeoffs / risks:** utilities take one extra tap; a new detail screen and
its back-routing need code; no new tokens needed. It is the smallest visual
change from the approved screens while removing the overload at the source.

---

## 02 — Night Report

**Artboards:** 1080 × 2706 px Progress · 1080 × 2460 px Home
([`02-night-report.png`](02-night-report.png), [`02-home-five-row.png`](02-home-five-row.png))

**Thesis:** Progress is only progress. Help, licences and feedback leave
Progress entirely and become part of Home's existing index group as a fifth
`About` row (info icon), opening the shared `About Shabgah` detail.

**What changes:**
- **Progress** ends after the Khatm plan block — no utility tail at all.
  Sections use airy 24 dp spacing bands around each rule; Tonight keeps its
  three quiet lines; Completed Juz and Last 7 nights follow; plan last.
  Full column 2706 px, so the report breathes rather than packs.
- **Home** gains a 5th index row `About` (info outline icon, same 1 dp
  `#55746A` group, 24 dp inset dividers, thin arrows). To fit the tall
  screen with five destinations, rows compress from 64 dp to 56 dp
  (5 × 168 px = 840 px; header top 46 dp, hero→index 20 dp, bottom ~59 dp).
  Continue card stays the approved chapter opener (`An-Nisa` 13/20
  progress, verified basmalah at 34 sp). Five rows fit the 2460 px frame;
  Friday's Al-Kahf card and smaller screens still scroll.
- Home is the app's index; `About` sits with `Choose Juz`, `Al-Kahf`,
  `Progress`, `Witr` as the last, quietest entry.

**Tradeoffs / risks:** changes the approved Home (currently four rows) and
slightly reduces Home's airy 64 dp row rhythm; a reader looking for `Licences`
on Progress will not find it there. Strongest conceptual separation, and it
arguably improves discoverability of help/legal at the title page.

---

## 03 — Khatm First

**Artboard:** 1080 × 2652 px ([`03-khatm-first.png`](03-khatm-first.png);
same [`about-shabgah.png`](about-shabgah.png) detail)

**Thesis:** The overload is partly a hierarchy problem. Lead with the forward
aim — `Khatm plan` — as a calm Literata `Night 12 of 30` headline with a thin
accent cycle line (`69 of 604 pages · 535 left`), pace and projection right
under it, then plan options. Tonight becomes compact (`8 pages · 62 ayat`),
followed by Completed Juz and Last 7 nights. `About` is a labelled action in
the Progress top bar (opposite `Home`) opening the shared detail.

**What changes:**
- Adds one quiet progress line (3 dp, `Accent #8FBFAE` on `BorderSubtle`
  track, 69/604) and a meta line `69 of 604 pages · 535 left`; both facts
  already exist in the canonical sample/`ProgressMath.remaining`.
- Plan controls move to the top after the headline; tonight and history
  become quieter reading records below.
- Top bar gains a right-aligned `About` 14/20 SemiBold label action (48 dp
  target) beside the back control; Progress has no bottom utility block.

**Tradeoffs / risks:** the `About` top-bar action is less conventional than
a footer row for legal notices and shares a bar with back; new data lines
need `ProgressMath` copy/fields and approvals; plan-first changes what the
reader sees first. The cycle progress line adds an accent mark to Progress
(permitted for progress, but new visual weight).

---

## 04 — Quiet Sheet

**Artboards:** 1080 × 2604 px Progress · 1080 × 2460 px sheet state
([`04-quiet-sheet.png`](04-quiet-sheet.png),
[`04-quiet-sheet-state.png`](04-quiet-sheet-state.png))

**Thesis:** Shrink the report's own taxonomy to two groups — `Tonight` (with
Last 7 nights directly beneath as its week ledger) and `Khatm` (plan + pace +
projection + options + Completed Juz) — and gather the three utilities into
one `About & help` row that opens a standard bottom sheet instead of a new
detail screen.

**What changes:**
- Progress uses two section headings instead of four; Last 7 nights and
  Completed Juz become quiet sub-blocks inside their parent groups (no
  separate divider between Tonight and its week). Spacing returns to 84 px
  rows; full column 2604 px (barely longer than a 2460 px viewport).
- One 56 dp bordered row `About & help` (info icon left, thin arrow right;
  Surface + BorderStrong, pressed `#232A2C`) replaces the three utility rows.
- **Sheet state:** standard bottom sheet from the bottom edge (SurfaceRaised
  `#1E2224`, 24 dp top corner radius, 84% black scrim over Progress), header
  `About & help` + `Done`, one hairline, three 64 dp rows
  (`How to use`, `Send feedback`, `Licences`) with `IconTint` icons and
  `ArrowTint` arrows. Tap-outside/back closes like the Display sheet.

**Tradeoffs / risks:** adds a second sheet style (Display already exists);
a bottom sheet is transient whereas Licences is a legal notice; the Progress
tail still has one bordered row though far quieter than three. Keeps everything
on Progress in one layer less than a full detail screen.

---

## Chosen hybrid — Quiet Ledger + Home holds About (2026-12-19)

**Owner decision after reviewing the four directions:** "I like the quiet
ledger but the about shabgah must be out on the home screen because no one is
going to first progress and then about shabgah."

**Artboards:** Progress 1080 × 2544 px ·
Home five-row 1080 × 2460 px · About from Home 1080 × 2460 px
([`chosen-direction.png`](chosen-direction.png),
[`01-quiet-ledger-home-about-progress.png`](01-quiet-ledger-home-about-progress.png),
[`home-five-row-about.png`](home-five-row-about.png),
[`about-shabgah-from-home.png`](about-shabgah-from-home.png))

- **Progress = Quiet Ledger, pure report.** Same tightened column as 01
  (Tonight hero 32/38, one meta line, Completed Juz line, Khatm plan options +
  status/pace/projection, Last 7 nights ledger) and **no utility footer at
  all**; the column ends after `6 nights ago` (full scroll 2544 px, down from
  3645 px today).
- **Home = five-row index.** Add `About` as the fifth row of the approved
  composed index group, after `Choose Juz`, `Al-Kahf`, `Progress`, `Witr`
  (info outline icon, same `#55746A` 1 dp outline, 24 dp inset dividers,
  `#8AA79D` icons, `#7F9E94` thin arrows, pressed `#232A2C`). To keep the
  approved tall-screen rhythm with five rows, rows compress from 64 dp to
  **56 dp** (still ≥48 dp target; 5 × 168 px = 840 px; header top ~47 dp,
  header→hero 24 dp, hero→index 20 dp, bottom ~59 dp). The Continue card
  stays the approved chapter opener with verified basmalah (`بِسْمِ اللّٰهِ
  الرَّحْمٰنِ الرَّحِيْمِ`), `النساء` 36 sp, `Surah An-Nisa`, 13/20 progress
  line. Friday card and short/landscape/large-font screens still scroll.
- **About Shabgah = detail from Home.** Back label returns directly `Home`;
  title Literata `About Shabgah`; quiet meta `Offline Quran reader · version
  0.1.0`; one Home-style index group of three 64 dp rows: `How to use`
  (replay tour), `Send feedback` (mailto, address never shown), `Licences`
  (opens existing minimal notice screen). 12 dp radius, Surface `#141719`,
  1 dp `#55746A` outline, 3 dp dividers inset 24 dp.
- **Why this hybrid:** Progress becomes only the reading record (no help/
  legal clutter, no dead-end footer), and help/legal/feedback sit on the
  title page users actually open first; `About` is a labelled 48 dp+ row and
  back behaves predictably. Tradeoffs to grill: fifth Home row + 56 dp
  compression changes approved Home slightly; About adds one detail route
  and four utility rows now require two taps from Progress (one from Home).

**Implementation notes for the grill:** Home rows 56 dp vs 64 dp; whether
the fifth row should read `About` or `About Shabgah`; whether the `version
0.1.0` line is injected from `BuildConfig.VERSION_NAME` or hard-coded; back
routing `About → Home`; no changes to Licences content, FeedbackMail, tour,
counts, schema, tokens, or the four-destination model (About is a detail from
Home, like Licences is from About).

---

## What all variants share

- True black ground; 1080 px wide at 3× (360 dp), 72 px side margins, 108 px
  safe top / 96 px safe bottom; no new colours or fonts; only Literata +
  Source Sans 3 on these English screens.
- One back control (`Home`) top-left, Literata `Progress` screen title; every
  action ≥48 dp with visible label; 8 dp minimum gaps; pressed fills defined
  (`#232A2C`, selected plan `#263631` + 2 dp accent border + SemiBold);
  selection never colour-only; plan options stay 30 nights / 60 nights /
  No plan; complete and empty states inherit unchanged.
- All existing canonical copy/values untouched except where noted (03 adds
  the cycle-done meta line; 04 shortens the heading `Khatm plan` to `Khatm`).
- Arabic text absent on Progress and About; Home growth reuses the verified
  page-1 basmalah verbatim and the approved `An-Nisa` / `النساء` title
  unchanged.

---

## Grill outcome — 2026-12-19 (Qwen domain + DeepSeek build)

Both grills returned **accept with listed fixes**; reconciled and recorded in
`docs/state.md` (Decision log 2026-12-19, second entry). Key decisions for the
implementation handoff:

- **Routing/back:** explicit safe back map (`ABOUT -> HOME`, `LICENCES ->
  ABOUT`, others -> HOME, unknown restored screen -> HOME); no persisted
  Licences origin (old/restored `LICENCES` returns About; documented
  acceptable); `LicencesScreen` takes origin back label `About Shabgah`;
  About back label `Home`; `How to use` opens main reader with
  `guideRequested = true` and reader still exits Home (record in ADR 0011).
- **Version line:** read `versionName` at runtime from `PackageManager`
  (API 33 `PackageInfoFlags` branch / API 26 fallback; omit version segment
  if null); do **not** enable `buildConfig` or hard-code `0.1.0`. Meta stays
  `Offline Quran reader · version 0.1.0` at 14/20sp.
- **Layout heights:** Home rows `heightIn(min = 56.dp)` (owner-approved
  amendment to approved Home; can grow at large font, no fixed clip); About
  rows `heightIn(min = 64.dp)`; Last 7 nights non-interactive ledger rows
  `heightIn(min = 28.dp)` with 16/24sp (grow/wrap, not clickable). Re-measure
  Home five-row rhythm on 360×820 dp (mock gaps: top ~46, header→hero 24,
  hero→index 20, bottom ~47-59 dp; tune existing constants or rely on scroll
  fallback; verify boundary `maxHeight >= 700dp && fontScale <= 1.15`,
  Friday/large font/landscape).
- **Copy/accessibility:** Home label `About` (no subtitle), detail title
  `About Shabgah`, Licences back `About Shabgah`. All icons/arrows decorative
  (`contentDescription = null`); rows are single button focus targets with
  accessible names from visible labels; focus order Home: Continue → Choose
  Juz → Al-Kahf → Progress → Witr → About → Friday; About: back → title/meta
  → How to use → Send feedback → Licences. Icon reuse (open-book = Choose
  Juz/How to use, page = Witr/Licences) accepted because labels carry meaning.
- **About screen:** Ground `#000000`, `safeDrawingPadding()`, one
  `verticalScroll`, title Literata 28/34, meta 14/20, one index group with
  existing tokens only; scope guard in ADR: About = version meta + exactly
  the three rows; no settings creep; Licences content unchanged.
- **Progress Quiet Ledger:** remove utility rows + `onOpenLicences`/
  `onOpenGuide` params/imports; section label 13/18, hero 32/38, joined meta
  `62 ayat · Juz 4, page 9 of 20` 14/20 with no dangling `·`, Completed Juz
  one 16/24 line `Juz 1 · Juz 2 · Juz 3` (empty keeps existing neutral
  `None yet`; 30 Juz wraps), plan controls unchanged, Last 7 nights rows
  28dp min/16-24sp, no new values/schema.
- **Privacy/tests/build:** keep mailto behavior + address solely in
  `FeedbackMail.kt`; static `FeedbackMailTest` stays green; add small pure
  back-policy tests if extracted; no new deps/nav library/permissions/schema/
  version bump; commands `./gradlew --no-daemon testDebugUnitTest
  assembleDebug` and aapt2 no INTERNET; docs/ADRs amended in the
  implementation change; release stays held (open item 14 + TECNO manual
  acceptance).
- **Overruled:** omitting empty Completed Juz block (keep `None yet`);
  enabling BuildConfig/Gradle resValue for version; persisting Licences
  origin.

---

## Recommendation (resolved by owner)

**Owner selected the hybrid: 01 Quiet Ledger for Progress + Home's fifth
`About` row + About detail from Home** (see the chosen-hybrid section above;
original 01 had About reachable only from Progress). `About` belongs on Home
because nobody opens Progress to find app help or licences. The grill should
now review the hybrid's details (56 dp Home rows, fifth row label, About
version line, back routing) rather than choose an entry point.

**Open for owner / grill:**
1. Label on Home and detail: `About` / `About Shabgah`; whether the detail
   shows `Offline Quran reader · version 0.1.0`.
2. Approve the 56 dp five-row Home index (64 dp rows compressed) vs keeping
   64 dp and scrolling on tall screens.
3. Confirm `Licences` stays a separate minimal notice screen opened from
   About (Tanzil / KFGQPC obligations unchanged).

Per the cross-app rules, the chosen hybrid needs the two web grills (Qwen
domain + DeepSeek build) before implementation.

---

## Tool source & verification

- **Design tool:** FigCraft MCP (headless). Opened
  `~/Documents/ArtCraft/Agents/FigCraft/shabgah-progress-variants.figcraft`
  (copy in this folder), loaded the app fonts (`Literata`, `Source Sans 3`,
  `KFGQPC Nastaleeq` from `app/src/main/res/font/`) into the session, rendered
  each artboard and exported PNGs at 1×. Contact sheet composed from those
  exports with the same Literata/Source Sans 3 files.
- **Artboard sizes (px, 3×):** 00 Current Progress 1080×3645; 01 Quiet Ledger
  1080×2772; chosen hybrid Progress 1080×2544; About Shabgah detail (from
  Progress) 1080×2460; About Shabgah from Home 1080×2460; 02 Night Report
  1080×2706; Home five-row 1080×2460; 03 Khatm First 1080×2652; 04 Quiet
  Sheet 1080×2604; 04 sheet state 1080×2460; contact sheet 2400×1660; chosen
  direction sheet 2060×1700.
- **Why heights exceed 2460:** every Progress artboard shows the full scroll
  column at 1080 px wide so the bottom behaviour is visible; the TECNO
  viewport is 1080×2460 px (360×820 dp @3×) and Progress scrolls today.
- **Text verification:** Home five-row basmalah read verbatim from the
  approved home-variants source (`بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ`,
  matching `assets/quran/indopak/pages/001.json`), Arabic title `النساء` from
  the approved Home artboard / `SurahPages`; no Quran text invented or edited.
- **Not modified:** `app/src/main/**`, tests, Gradle files, `docs/design.md`,
  docs/ADRs beyond the state log below; no commits, tags or pushes.

## Files

- `chosen-direction.png` — chosen hybrid overview (Progress + Home + About).
- `contact-sheet.png` — five-column overview of all alternatives.
- `00-current-progress.png` — today's overloaded Progress (baseline).
- `01-quiet-ledger-home-about-progress.png`, `home-five-row-about.png`,
  `about-shabgah-from-home.png` — **chosen hybrid** screen set.
- `01-quiet-ledger.png`, `about-shabgah.png` — original 01 direction (About
  reachable only from Progress) + shared detail.
- `02-night-report.png`, `02-home-five-row.png` — pure report + Home growth.
- `03-khatm-first.png` — plan-led hierarchy + top-bar About.
- `04-quiet-sheet.png`, `04-quiet-sheet-state.png` — two-group report + sheet.
- `shabgah-progress-variants.figcraft` — editable FigCraft source.

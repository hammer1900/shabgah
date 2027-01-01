# Shabgah — state

Last updated 2026-12-27. The app implements **ADR 0006 + ADR 0007 + ADR 0008 +
ADR 0009 + ADR 0010 + ADR 0011** (plus 2026-12-19 basmalah-opener and Progress
hybrid amendments): the continuous vertical-scroll reader with one saved
position plus a persistent resume mark (marker highlight visible in both modes,
no status line; Continue prefers it over casual scrolling and never consumes
it), natural
reflow, visible labelled controls, direct Choose-Juz-to-reader, Display sheet
with overlay **Dimmer**, text size, Script/font choices, persisted **Reading
mode** toggle in the reader top bar (default Off, quiet On indicator), in-flow
**Juz boundary** dividers, graphite/ivory/celadon palette, dual-script Quran
text with Indo-Pak as the default, a Home `Witr` row + `Witr Qunoot` screen
with the user-supplied verified Arabic dua, 200ms calm destination crossfades
(instant when animations are off), 45%-viewport distance-only swipe guard,
**a centered unnumbered surah-opening basmalah opener at every eligible surah
opening (2–114 except 9, 112 per script; presentation-only over logical
text/offsets) with tightened ayah-marker display spacing (no space before; one
stored space after kept for line breaking)**,
and an Al-Kahf track whose page 293 opens (after the clipped
Al-Isra tail) with the verified basmalah opener followed by 18:1; main-track
page 293 shows Al-Isra tail → opener → 18:1. **Progress Quiet
Ledger hybrid implemented 2026-12-19:** Progress is a pure reading report
with no utility footer (no `How to use` / `Send feedback` / `Licences` rows);
Home's index gains a fifth `About` row (info outline, `heightIn(min = 56.dp)`
rows) opening the `About Shabgah` detail (runtime `versionName` meta line,
one static prayer ask `Please remember us in your prayers, especially at
Tahajjud.`, and five 64dp-min rows: `How to use`, `Star on GitHub`,
`Send feedback` mailto row with address only in `FeedbackMail.kt` never in UI,
`Join Discord`, and minimal `Licences` replacing rich `Sources & credits`;
`Licences` back label `About Shabgah`; external URLs only in pure
`domain/SupportLinks.kt`). Long source prose stays in repo docs (licence files
stay bundled and required notices stay visible). A one-time practice-only
contextual hands-on tour (ADR 0011) runs on the first **Continue** tap from
Home on a fresh install (the main reader opens directly into practice Reading
mode On in memory; a later Reading mode `On` is not a trigger): 8 calm
coach-mark cards (Reading mode/mark, edge rail, surah picker, Display,
hidden bars; expanded 2026-12-25) with Skip/Next, real gesture/mark practice, snapshot
restoration on every exit, replayable from `About Shabgah` `How to use`
(reader exit still returns Home). Fresh
installs and v1/v2 state migration open in
Indo-Pak using the pinned Quranpedia Hafs Nastaliq dump (version 2026-12-16)
and unmodified KFGQPC Nastaleeq OTF; **Uthmani uses pinned QUL QPC Hafs text
(2026-12-25) + KFGQPC Hafs (default) / Scheherazade New** with
112 build-added verbatim basmalah prefixes and bare Arabic-Indic digit markers
(KFGQPC Hafs medallions). Both scripts share the 604-page Madani mapping, Juz,
counting, khatm, plan and Al-Kahf tracks. State schema is **v5** (readingMode +
endMark; v1–v4 migrate with readingMode false/endMark null for older versions,
v3/v4 Uthmani offsets reset to saved page top for the QPC text switch; Indo-Pak
offsets and EndMark survive; legacy Amiri Quran / Noto Naskh font
preferences fall back to KFGQPC Hafs); page assets are schema 2 under
`assets/quran/{uthmani,indopak}/pages`; manifest is schema 2. Build and tests
are green (**79 JVM tests**), asset validation passes (both scripts, licences,
checksums; asset size reported with no hard cap per user request), APK has no
INTERNET and the packaged KFGQPC OTF/Hafs hashes match pinned sources. Emulator
smoke checks ran on API 30/35; the TECNO (Android 13) on-device pass checked
Indo-Pak default and v2->v3 migration in use, script switch/persistence,
scrolling/counting, Al-Kahf page opening, 30sp and 44sp rendering, and
Display sheet portrait/landscape (a pinned Display/Done header fix followed).
The approved **Home 01 Quiet Index refined** is implemented (tokens, thin
arrow, centered rows, chapter-opener Continue card with stacked first-run
fallback, composed index group, Friday card, fixed rhythm/scroll fallback).
**All feedback items through 2026-12-17 (later) were grilled (Qwen + DeepSeek),
reconciled against the repo and implemented 2026-12-17/18 per ADR 0009 and
ADR 0010** (transitions, top-bar Reading mode toggle, gated resume mark,
45% swipe threshold, overlay Dimmer, Al-Kahf 18:1 opening, Witr Qunoot,
persistent mark/Continue precedence, quiet On indicator, minimal Licences,
Send feedback mailto). Remaining manual/TECNO device checks: dark-room feel of
the top-bar toggle/On indicator, hands-on tour (step 1 short drag feels no
fling, long-press marker auto-advances and restores, Skip/Back/Done restore
state, replay via `About Shabgah` `How to use`),
persistent mark both modes/Continue after casual scroll/clear fallback,
overlay Dimmer at ~10%/adaptive extremes (content dims, LCD backlight floor),
20sp, transitions/reduced motion/predictive back, Al-Kahf
opener line placement/offsets both scripts, Witr font glyph coverage
(comma/period) and Friday + five-row Home at large font, **five-row Home fit
at 360×820dp / threshold boundary / landscape, Quiet Ledger at largest font,
About Shabgah scroll/rows/version meta, Licences back label/route, process
death restore of ABOUT/LICENCES, Send feedback (mail app present/absent;
address never in UI)**, basmalah opener/spacing acceptance on all Arabic
faces at 20/30/44sp and narrow width (no collisions; pre-authorized fallback),
p293 both tracks, p502/p582/p601–604 ordering, old-state restore/marks,
long-session/process-death, and locking
final defaults. TalkBack is not a gate (owner decision 2026-12-19).
TECNO still owes the full dark-room acceptance; the Orion first release is
held until manual/TECNO acceptance of the basmalah-opener spacing and earlier
reader/UI changes and the owner gives the final go-ahead. See decision log and
feedback log at the end.

**2026-12-22 page seams + offset-aware footer surah name (open item 16) —
IMPLEMENTED after Qwen + DeepSeek grills:** page-seam 36dp blanks removed for
seamless continuous flow (fixed non-scrolling 12dp viewport top inset; zero
item top padding; unified 8dp/4dp opener spacing, 0 above after a Juz divider);
footer surah name follows the single top-reading-line logical anchor via pure
`PagePresentation.surahNumberAtOffset` (p106 single An-Nisa until the
Al-Ma'idah opener lead-in reaches the top, then single Al-Ma'idah; p127→p128
clean page-top swap preserved; JuzHeader resolves to following content; footer
frozen during Reading-mode drag rejection; Juz/Page counters stay page-based);
Home Continue card uses the same anchor for its single surah name/Arabic title;
schema v4, frozen logical text, assets, counts and permissions unchanged;
67 JVM tests green. Reconciliation recorded in
`docs/bugs/footer-surah-name-lag-2026-12-21/README.md` and the decision log
below; TECNO visual acceptance of seam spacing and footer timing still owed.

**2026-12-22 quiet Support ask + five-row About Shabgah — IMPLEMENTED after
Qwen + DeepSeek grills:** About Shabgah gains one static immutable prayer line
under the version meta (`Please remember us in your prayers, especially at
Tahajjud.`, 14/20 TextSecondary, no tap/button/icon; sole approved product-UI
exception for "Tahajjud") and its index becomes five 64dp-min rows in fixed
order `How to use`, `Star on GitHub`, `Send feedback`, `Join Discord`,
`Licences` (ranking governs support asks only). `Star on GitHub` opens bare
`https://github.com/hammer1900/shabgah` and `Join Discord` opens bare
`https://discord.gg/C4tnfaMdmk` via `ACTION_VIEW` from `SupportLinks.kt` (no
auto-star/auto-join/success claim; no `<queries>`, no preflight; catch only
`ActivityNotFoundException`/`SecurityException` → `No browser found`; external
handler may be browser or installed app). External rows use a quiet outline
external-arrow glyph; `Send feedback`/`How to use`/`Licences` keep thin arrow,
behavior, address isolation and back map. No new assets/dependencies/
permissions/schema/count changes; 72 JVM tests green; asset validator passes;
debug APK has no INTERNET and manifest has no `<queries>`; local signed release
APK rebuilt and verified, not published. Owed TECNO visual pass: prayer ask
wrapping, five rows, 320dp/200% font, scroll to Licences with bottom padding,
external rows opening handler, and no-handler fallback. README and open item
17 untouched.

**2026-12-23 page-boundary marker idea — LOGGED only (open item 18):** owner
liked the edge progress rail mock (right-edge hairline rail scoped to the
current Juz with page-boundary ticks and a rounded celadon current-page
segment) as a way to show page start/end without bringing back the seam; the
refined squared-bracket B2 was rejected as ugly. Design-skill review notes and
the passive-only/gesture/accessibility constraints are recorded in open item
18 and `docs/design/seam-markers/README.md`. No app code, assets, tests or
release changes; implementation is pending owner decisions and grills.

**2026-12-16 UI/UX pass (Impeccable):** installed Impeccable globally for
OpenCode, wrote `PRODUCT.md`, ran a native design review and redesigned the
lifeless Home as a quiet title page (brand mark + wordmark + verified basmalah
from the active page-1 asset, hero Continue card without page-number repeats,
Arabic surah title, Juz progress line, icon rows, Friday Arabic title). Fixed
the logged reader chrome issues: top bar lowered below the cutout + 14dp, no
`Al-Kahf` label beside Display, footer names the current surah(s), and
`Al-Kahf` sits between `Page X of Y` and `N pages left`. Polish: shared
pressed states, 400/600 weights, Display/Choose Juz/Progress/Credits
cohesion, surah metadata (`SurahPages.kt`). TECNO visual checks and emulator
UI-tree smoke done; see decision log below.

**2026-12-16 Home 01 Quiet Index refined — IMPLEMENTED; ADR 0008 reader items
— IMPLEMENTED after grills:** user selected and approved 01 Quiet Index
refined; handoff implemented in `ShabgahTheme.kt` (8 new action/tint tokens),
`Icons.kt` (thin shafted arrow replacing chevrons), `Components.kt`
(Pressable centered, row centering + shared arrow/Progress Sources & credits),
and rebuilt `HomeScreen.kt`. The open 2026-12-16 reader feedback items were
grilled (Qwen domain + DeepSeek build), reconciled, recorded in
[`adr/0008-reading-mode-end-mark-juz-cue.md`](adr/0008-reading-mode-end-mark-juz-cue.md),
and implemented: persisted Reading mode toggle (Display sheet, default Off),
long-swipe/fling rejection + fixed status slot, long-press ayah end mark
(`Ends here`, auto reading mode off, Continue resumes exact verse), and
in-flow `Juz N` dividers including the four mid-page split pages. State schema
v4; composed marker spans; 44 JVM tests green. TECNO dark-room check pending.

## What it is

An offline Android Quran reader for one moment: reciting during Tahajjud in a
dark room, then reading the Witr dua. Arabic only. One dominant Continue
action, continuous reading with one saved position, quiet progress with an
optional 30- or 60-night khatm plan, Al-Kahf on Fridays, and a small Duas index
when verified texts are available.

Display name, launcher label and wordmark: **Shabgah** (Urdu/Persian: place of
the night; Urdu **شب گاہ**), locked 2026-12-15. Package id and namespace
`io.github.hammer1900.shabgah`; local folder `~/apps/shabgah`. Launcher icon
undecided (open items 1–2).

Governing records:
[ADR 0001](adr/0001-single-purpose-night-quran-reader.md) (scope),
[ADR 0004](adr/0004-offline-mushaf-data-and-generated-layout.md) (offline data
and licences; line breaks now metadata only),
[ADR 0006](adr/0006-continuous-reader-and-revised-visual-system.md) (reader,
navigation and visual system). ADR 0002, 0003 and 0005 are historical /
superseded. Design rules: [`design.md`](design.md). Terms:
[`../GLOSSARY.md`](../GLOSSARY.md).

## Locked decisions

### Product

- User and moment: a Pakistani Muslim who reads Arabic script without
  translation/transliteration while praying; prays Tahajjud nightly in the
  dark; reads Witr qunut from his image today; reads Surah Al-Kahf on Fridays;
  wants to finish the Quran in 30 or 60 nights.
- Offline and on-device only: no account, cloud, ads, network permission,
  analytics, notifications, location or prayer times.
- **Arabic only.** No translation, transliteration, tafsir, audio, tajweed
  colouring, word-by-word or share cards. UI chrome is English.
- **Clutter budget:** every element must be touched in the act of praying.
  Extras live on separate screens the user deliberately opens. No translations
  or source lines on dua screens.
- **No gamification:** no streaks, badges, red missed-night marks,
  leaderboards, praise copy or competition.
- **Never generate religious text.** Source all Quran/hadith/dua from verified
  text and have the user check it.

### Navigation (ADR 0006)

- Four destinations: **Home**, **Reader** (Quran and Al-Kahf), **Choose Juz**,
  **Progress**; Home has a fifth `About` row opening `About Shabgah` detail
  (static prayer ask + `How to use`, `Star on GitHub`, `Send feedback`,
  `Join Discord`, minimal `Licences`; Licences is a detail from About,
  ADR 0010/0011/0006 amended 2026-12-19 and 2026-12-22). No Licences origin is
  persisted: an old or restored `LICENCES` returns About Shabgah.
- One primary action per screen. **Home button always goes Home**; system back
  mirrors the visible back control with an explicit safe map: `ABOUT -> HOME`,
  `LICENCES -> ABOUT`, other eligible screens -> `HOME`; Reader/Al-Kahf handle
  their own exit to Home; unknown restored screen names fall back Home. Reader `Home`/back return directly Home;
  no mandatory Tonight summary screen (tonight's facts live in Progress).
- Remove Preview mode, Place-vs-View split, `Return to my place`, `Start
  reading here`, auto-resume and hidden tap zones. Choose Juz opens its Juz
  directly for reading.

### Reading model (ADR 0006)

- **Continuous vertical scrolling** in one scroll container with native
  Android drag/fling. No horizontal swipe page turns, hidden tap zones, caret
  buttons or forced page-flip animation.
- Text flows naturally at the actual screen width, font and text size; stored
  pre-broken line breaks are metadata only and not displayed as fixed lines
  (fixes orphan single-word lines and half-empty screens).
- **One saved reading position** = last scroll position. Continue opens it;
  Choose Juz moves to that Juz start without crediting skipped pages.
- **Counting:** scrolling forward past a page end completes that page and all
  its ayah end markers atomically toward tonight; the page enters the 604-bit
  unique cycle set. Re-reads count toward tonight only. Scrolling backward or
  jumping credits/removes nothing. Progress records pages moved through, not
  inferred attention; never infer reading from scroll speed or dwell time.
- Juz page ranges stay page-based: Juz 1 1–21; Juz 2 22–41; Juz 3 42–61; Juz 4
  62–81; Juz 5 82–101; Juz 6 102–120 (19); Juz 7 121–141 (21); Juz 8–9
  142–181; Juz 10 182–200 (19); Juz 11 201–221 (21); Juz 12–29 222–581 (20
  each); Juz 30 582–604 (23). Shared pages 62, 121, 201, 502 start a Juz
  partway down and belong to the later Juz. Reader footer updates quietly at
  boundaries; no overlay banner.
- **Khatm:** completing all 604 unique pages shows a calm `Khatm complete`
  state with `Start a new cycle` once per cycle via persisted latch. Reaching
  page 604 with gaps is a calm no-op. New cycle resets position to page 1,
  clears the completed set and latch, keeps nightly history and ends the
  active plan.
- **Al-Kahf:** own position and calm end state on pages 293–304; same
  continuous reader; 12-page tracker (`Page 3 of 12` / `9 pages left`), no Juz
  bar; excluded from tonight/averages/plan/khatm totals (user confirmed
  2026-12-15). **Implemented 2026-12-17 (ADR 0009; amended 2026-12-19):** on
  the Al-Kahf track, page 293 opens with the verified basmalah centered opener
  followed by composed text from 18:1; the end of Al-Isra (17:105–111) and
  inline basmalah are excluded from that track view. The generic
  `PagePresentation.kt` opener pipeline now serves every eligible surah
  opening and both tracks; main Quran track page 293 shows Al-Isra tail →
  opener → 18:1. Persisted offsets remain full-page logical UTF-16
  coordinates; Al-Kahf reads at/below the per-script `clipStart` (logical 18:1
  body start after prefix) restore to the opener top (no schema bump); page
  293 stays page 1 of 12; page 304 is pure Al-Kahf 18:98–110; Juz 16 divider
  on page 302 is preserved.
- **Display panel:** bottom sheet opened by labeled `Display` control, scrim,
  `Done`, tap-outside/back closes; content scrolls below a pinned Display/Done header on small/landscape screens.
  Reading mode toggle lives in the reader top bar (ADR 0009); the sheet keeps
  the caption `With Reading mode on, long-press an ayah number to mark where
  you stop.` Dimmer is a **draw-only pure-black overlay** over reader content
  (100% = untouched content, 10% minimum = 90% black), drawn above reader
  content and below the Display sheet/scrim; it never reads brightness
  settings or changes window/system brightness, only darkens, follows live
  adaptive/system brightness at 100%, and resets on leaving the reader (not
  persisted). LCD backlight floor remains. Text size with visible value,
  applied on release/Done, persisted globally. **Script** selector (`Indo-Pak`
  default / `Uthmani`) above **Arabic font**; applies immediately, persisted,
  keeps page and resets character offsets to 0 (both tracks), changes no
  counts. Font list filters by active script: Indo-Pak lone non-interactive
  selected row `KFGQPC Nastaleeq`; Uthmani selectable Noto Naskh / Amiri Quran /
  Scheherazade New. No colour picker or settings screen.
- Immersive reader stays awake; system bars restore on leaving (activity-level
  owner holds bars through the 200ms exit crossfade; system bars hidden in both
  reader tracks). Reader top bar (ADR 0009): `Home` + centred `Reading mode`
  toggle with `On`/`Off` text (wraps to a second centred row on narrow/large
  font) + labeled `Display`, seated below the display cutout plus 14dp top
  inset. Footer: thin accent progress bar; main Quran shows current surah
  name(s) then `Juz N` / `Page X of Y` / `N pages left`; Al-Kahf shows
  `Page X of 12` / `Al-Kahf` / `N pages left`. No Preview/preview banners.
- **Motion:** user-initiated destination changes use a 200ms opacity-only
  crossfade, instant when animator scale is 0; no transition on in-reader
  scroll, script switch or sheet open.

### Visual system (ADR 0006)

- Palette: ground `#000000` (deliberate OLED black), surface `#141719`, raised
  `#1E2224`, border subtle `#2C3134`, border strong `#5F6B70` (control outlines
  ≥3:1), text primary `#F1EDE5` (~16:1), secondary `#B0ACA4` (~8:1), muted
  `#8F8D87` (~5.5:1), reader ink `#ECE5D9` (~16:1 on black), accent `#8FBFAE`
  (muted celadon, progress/selection only), accent soft `#263631`, on-accent
  `#0B1210`.
- Type: Literata for screen titles/large numerals; Source Sans 3 for UI.
  Scale: 32/28, 20/26, 16/24, 14/20, 13/18; weights 400/600 only; sentence
  case. Arabic face selectable from licence-cleared options.
- 4/8/12/16/24/32 spacing; 24dp margins (reader text 16–24dp); 12dp radius;
  48dp minimum targets; 8dp minimum gaps; visible pressed states, accessible
  names/roles; one card/row/sheet/selection style. No gradients, glass,
  neumorphism, shadows, emoji, decorative dots, card grids, religious
  clichés, violet, or gold foil.
- Motion: native scroll physics, 120–150ms press, ~200ms sheet, reduced motion
  respected.
- **Icon finalized 2026-12-16 (Concept 3).** Ivory (`#F1EDE5`) "crescent made
  from a page" mark on a `#090909` night tile: three clean page/crescent
  shapes, readable at 48px, masks cleanly to circle/squircle, no religious
  cliché props or text. Final files in `docs/brand/`
  (`shabgah-concept-3.svg`, `.vectorcraft`, `-preview.png`); legacy launcher
  PNGs 36–192px replaced from the SVG (full-bleed night background); adaptive/
  monochrome launcher variants not created yet.

### Progress, counting and plan

- **Progress screen — Quiet Ledger (implemented 2026-12-19):** pure report
  with no utility footer. One `verticalScroll` column, 24dp margins, 32dp
  bottom padding: section labels 13/18 SemiBold TextSecondary; Tonight hero
  Literata 32/38 (`8 pages`) with one 14/20 meta line
  `62 ayat · Juz 4, page 9 of 20`; Completed Juz one 16/24 line
  `Juz 1 · Juz 2 · Juz 3` (neutral `None yet` when empty; wraps for 30 Juz);
  Khatm plan options (56dp, selected AccentSoft + 2dp Accent border +
  SemiBold), `Night 12 of 30` 16/24 SemiBold, pace/projection 14/20
  TextSecondary; Last 7 nights average 14/20 (`Average 6 pages a night`), 7
  plain non-clickable ledger rows `heightIn(min = 28.dp)` 16/24 (grow/wrap,
  no fixed clip), zero-night rows styled like any other; dividers 1dp
  `#2C3134` with 20dp before / 18dp after. No utilities on Progress.
- **About Shabgah (implemented 2026-12-19; Support ask + five rows 2026-12-22):**
  detail from Home's fifth `About` row (info outline; Home index rows
  `heightIn(min = 56.dp)`). Ground `#000000`, safeDrawingPadding, one
  verticalScroll, 24dp margins, 32dp bottom padding; title `About Shabgah`
  Literata 28/34; meta 14/20 TextSecondary
  `Offline Quran reader · version 0.1.0` where version comes from runtime
  `PackageManager` `versionName` (API 33/26 branches; omit version if
  null/blank; no BuildConfig/hard-code); 18dp title→meta, 8dp meta→static
  prayer ask, 24dp ask→group. Static ask is plain immutable 14/20 TextSecondary
  `Please remember us in your prayers, especially at Tahajjud.` (no button,
  icon, chevron, tap role, close or dismiss; sole approved product-UI
  exception for "Tahajjud"). One Home-style index group (Surface, 1dp
  BorderStrongTint, 12dp radius, five `heightIn(min = 64.dp)` rows, 24dp inner
  padding, inset dividers, wrapping labels 16/24 SemiBold, icons `IconTint`,
  trailing 20dp `ArrowTint` — `ThinArrowIcon` internal, outline
  `ExternalArrowIcon` external, pressed `#232A2C`): fixed order `How to use`
  (open book, tour replay), `Star on GitHub` (outline star, external
  `ACTION_VIEW` `SupportLinks.GITHUB_REPOSITORY`, no auto-star/success state),
  `Send feedback` (envelope, mailto address only in `FeedbackMail.kt`,
  fallback `No email app found`), `Join Discord` (outline speech bubble,
  external `ACTION_VIEW` `SupportLinks.DISCORD_INVITE`, secondary community,
  no auto-join), `Licences` (page icon, existing minimal notice screen, back
  label `About Shabgah`). External fallback is only `No browser found`; catch
  only `ActivityNotFoundException`/`SecurityException`; direct startActivity,
  no `<queries>`/preflight/WebView/social SDK/INTERNET; bare canonical URLs
  only in pure `domain/SupportLinks.kt`, never in UI/logs/Toasts.
  Icons/arrows decorative; rows one ≥48dp target with accessible names from
  labels; focus order back → How to use → Star on GitHub → Send feedback →
  Join Discord → Licences. Scope guard: version meta + one static prayer ask +
  exactly these five rows; no settings creep; donations/website/in-app
  browser/social SDK/network permission permanently excluded. Row heights
  deliberately differ: Home 56dp min vs About 64dp min.
- Last 7 nights includes tonight and zero rows styled like any other; average
  = total ÷ 7. Plan nights calendar-anchored from plan-start night; switching
  plan restarts night count. Copy: `Night 12 of 30`, `About 30 pages a night to
  finish on plan`, `At your recent pace: around mid-March 2027`; zero pace
  shows plain `No recent pace`.
- Night boundary: local noon to next local noon, keyed by the `LocalDate` of
  the evening the night begins; after-midnight Tahajjud counts with previous
  evening. Compute from device `ZoneId`; accept zone change; Friday uses
  device local `LocalDate` at render. Inject clock/zone into domain.
- Canonical sample data: position Juz 4 page 9 of 20 (pages 62–81; 11 left);
  tonight 8 pages / **62 ayat** (pages 62–69 end markers); Juz 1–3 completed;
  last 7 nights 8,6,7,0,9,5,7 = 42 average 6; plan 30 nights Night 12 of 30,
  69 unique done / 535 left → ~30 pages/night, pace ~89 more nights around
  mid-March 2027. Al-Kahf sample Page 3 of 12 / 9 left. Full table in
  `docs/design.md`.
- End-of-session summary retired (ADR 0006); stats in Progress.

### Duas

- **Witr screen — IMPLEMENTED 2026-12-17 (ADR 0009):** Home fourth row `Witr`
  (neutral page outline) opens title `Witr Qunoot` + Arabic-only text + back to
  Home (system back mirrors it). Codepoint-exact verified Arabic text supplied
  by the user 2026-12-17 is in pure domain `WitrText.QUNOOT` (8 Arabic commas
  U+060C, final ASCII period, no bidi marks/tatweel/extra whitespace). No
  other narration, translation/transliteration, source lines, hadith headings
  or Urdu translation column. Renders in active mushaf font + persisted global
  text size, explicit RTL, starts at top, scrolls vertically, stays awake; no
  Display sheet, dimmer or reading-mode guard. User-supplied reference scan
  (552×726 JPEG, sha256
  `90237bf58fa8c3100572187c9fff6e19bc817f171947dc68febf6fdfa43752c3`,
  includes an Urdu translation column) is **not committed** to the public repo;
  provenance recorded here only. Glyph coverage of comma/period is a manual
  TECNO check.
- Duas index: deferred until additional duas are verified; Home row label is
  `Witr`, not `Duas`. Candidate occasion duas remain pending (`Laylatul Qadr`,
  beginning of night prayer, waking for Tahajjud, after-Witr dhikr).

### Stack (built to ADR 0006 / ADR 0007)

- Kotlin 2.2.20, Jetpack Compose BOM 2026.01.01, AGP 8.13.2, Gradle 8.14.7,
  compile/target SDK 36, minSdk 26 locked, JDK 21 runs Gradle with Java/Kotlin
  target 17, single `:app` module + pure-Kotlin `domain`.
- Preferences DataStore single versioned JSON state blob; schema **v3** adds
  `script` (`QuranScript`: INDOPAK default / UTHMANI) alongside the single
  reading position (page + character offset per active script), Al-Kahf
  position, Uthmani font preference and progress. v1/v2 migrate to v3 as
  **INDOPAK**, keep page numbers, zero both offsets, preserve text size, font
  preference, counts, latch, nights and plan. v3 requires a valid script
  (missing/unknown -> corrupt path: backup raw blob then fresh v3); unknown
  font still falls back to Noto Naskh; newer versions are never overwritten and
  run on in-memory fresh defaults.
- Offline assets: **Indo-Pak** = pinned Quranpedia Hafs Nastaliq dump (version
  2026-12-16, sha256 `b9d9ed60…`, 114/6236, free in apps, credit + version
  recorded) + unmodified **KFGQPC Nastaleeq Regular v0.10** OTF (sha256
  `166b6dd8…`, embedded EULA free use/copy/distribute, no selling/modifying;
  full EULA + credit shipped). **Uthmani** = Tanzil Uthmani v1.1 (CC BY 3.0) +
  quran-meta Hafs lists (MIT) + Noto Naskh Arabic 2.004, Amiri Quran 1.000 and
  Scheherazade New 4.500 (OFL). Both scripts: 604 page assets each under
  `assets/quran/{uthmani,indopak}/pages/` (page schema 2 with `script`; line
  slots metadata only, ≤15), manifest schema 2, licences + checksums, 6236 ayah
  ends per script. Indo-Pak basmalah prepended verbatim from 1:1 before ayah 1
  of exactly 112 surahs (not 1 or 9; 27:30 untouched). Markers: Uthmani
  `U+FD3F digits U+FD3E`; Indo-Pak Arabic-Indic digits alone (KFGQPC medallion;
  all 1–286 verified single medallions in Raqm; font lacks FD3E/FD3F; source has
  no digits/06DD/PUA). Uthmani `lines`/`ayahEnds` verified semantic-identical
  to the previous build (saved offsets valid). Tool validation checks both
  scripts, font cmap coverage, licences/checksums incl. `.otf`; asset size is
  reported (~5.8 MB uncompressed / ~2.4 MB gzip) with **no hard 10 MB cap**
  (user retired the gate 2026-12-16). No network permission; gate with aapt2
  permissions check (passing); packaged OTF APK entry sha256 equals pinned file.
- Prereqs: JDK 21, `~/Android/Sdk` platform 36 + build-tools 36,
  `local.properties` with sdk.dir; tools build/validate need Python 3 +
  Pillow/Raqm + fontTools (offline).
- Green command:
  `./gradlew --no-daemon testDebugUnitTest assembleDebug` (65 JVM tests).
  APK: `app/build/outputs/apk/debug/app-debug.apk`.
- Test device: TECNO Spark 20 Pro, Android 13 (API 33), 1080×2460 @480dpi;
  wireless adb flaky — retry if `adb devices` drops. Emulator AVDs cs30 (API 30)
  and cs35 (API 35, 320×640 ATD) exist for smoke/UI-tree checks; screenshots
  on the ATD images come out black, so visual typography acceptance stays on
  the TECNO.
- Signing: `~/.android/shabgah.jks` + `~/.android/shabgah-signing.properties`
  (chmod 600), never values in repo; no key exists yet. Do not generate/replace
  without asking. Release files to bump: versionCode, versionName, changelog.
  Tag format plain `vX.Y.Z`, push one tag by name; never `--tags`; tag is
  immutable once pushed. Distribution TBD.

## Decision log — 2026-12-16 (Home 01 Quiet Index refined — approved, later implemented same day)

Design-only pass using FigCraft + Impeccable (`context`, `layout`, `typeset`,
`bolder`, `colorize`) and ui-ux-pro-max. Produced four complete Home directions
at 1080×2460 px (`01 Quiet Index`, `02 Mushaf Cover`, `03 Night Editorial`,
`04 Compact Night Instrument`) with first-run/Friday/Uthmani state sheets and a
4-row growth check under `docs/design/home-variants/`; editable source
`docs/design/home-variants/shabgah-home-variants.figcraft`.

User selected **01 Quiet Index** and iterated:
- **Diagnosed issues fixed in the approved direction:** index rows composed
  into one strong-bordered group with 64dp rows, vertically centered content
  (same fix pattern applies to Progress `Sources & credits`), inset 1dp
  dividers; `Arrangement.SpaceBetween` removed in favour of a fixed balanced
  vertical rhythm (no voids, no bottom pinning); first-run/Friday states;
  stacked hero fallback for `Begin Juz 1` / long Arabic titles.
- **Refined arrow:** thin shafted right arrow, 16×8.7dp ink in a 20dp box,
  1.5dp stroke, round caps/joins; `#D9EDE6` inline after Continue, `#7F9E94` in
  rows. Replaces the existing 20dp `ChevronRightIcon` on Home; apply shared
  right-chevron update consistently across screens in implementation.
- **Continue chapter-opener card:** 312×160dp (936×480 px at 3×), 12dp radius,
  1dp `#8FBFAE` keyline on **`ActionSurface #3E6558`**; `Continue` Literata
  32/38sp `#F1EDE5` + inline arrow; caption 14/20sp `#D9EDE6`; single-surah
  Arabic title at **36sp** in the active mushaf font, right-aligned `#ECE5D9`;
  bottom 3dp progress line `#D9EDE6` on `#2A4A40`; pressed `#325248`; whole card
  one tap target. First run stacks Arabic title above `Begin Juz 1` in a
  ~188dp card, progress 1/21.
- **Palette extension approved to integrate the action with the system:**
  `ActionSurface #3E6558`, `ActionSurfacePressed #325248`,
  `OnActionSecondary #D9EDE6`, `ActionTrack #2A4A40`,
  `BorderStrongTint #55746A`, `BorderSubtleTint #24332F`,
  `IconTint #8AA79D`, `ArrowTint #7F9E94`; keyline reuses Accent `#8FBFAE`;
  base palette tokens unchanged. Contrast verified (ivory on action 5.61:1,
  reader ink 5.23:1, on-action secondary 5.36:1, keyline 3.19:1, tinted border
  3.51:1, icons 6.94:1, arrows 6.19:1). Solid celadon `#8FBFAE` fill rejected
  as too bright for a dark room; deep-celadon study A `#263631` kept as the
  quieter fallback.
- **4-row growth approved in principle:** the same index group accepts a future
  `Witr` / `Duas` row (64dp; four rows fit the tall layout, 5+ scroll as one
  column). **Do not add the row or copy to the UI until verified Arabic text
  and final label/icon (`Witr` vs `Duas`) are confirmed.**
- Multi-surah pages keep `Al-Isra · Al-Kahf` with Arabic title hidden; Uthmani
  uses the active mushaf face at 1.7× leading; Friday `Surah Al-Kahf` card sits
  below the index using tinted neutrals and the thin arrow; motion/reduced
  motion/pressed notes are recorded in `docs/design.md`.
- **Artifacts:** `docs/design/home-variants/{contact-sheet.png,
  01-quiet-index.png, 01-quiet-index-detail.png, 02..04 PNGs, README.md,
  HANDOFF.md, shabgah-home-variants.figcraft}` and `states/` sheets. Docs
  updated (design.md, state.md, AGENTS.md, ADR 0006 amendment); `app/src/main/**`
  untouched; no commits/tags/pushes.
- **Next thread:** implement the approved Home design + palette tokens +
  arrow/row-centering changes per `docs/design/home-variants/HANDOFF.md`, then
  run build/tests and TECNO dark-room visual verification.

## Decision log — 2026-12-16 (Impeccable UI/UX pass, built)

User installed and used the Impeccable skill
(`github.com/pbakaus/impeccable`): `npx impeccable install --providers=opencode
--scope=global` installed the skill at `~/.config/opencode/skills/impeccable`;
`PRODUCT.md` at the repo root was written from the confirmed product truth
(platform `android`, all locks kept). Impeccable `context` resolved
`docs/design.md` as the visual authority and noted the detector is
web-only; the native Android review path was used (design review from source
and real TECNO captures, plus emulator UI-tree checks).

**Diagnosis:** Home was a tiny wordmark plus generic boxes on empty black:
no product-specific identity, no Arabic ornament, Continue repeated the
reader's page-in-Juz/pages-left facts, rows had no icons/pressed feedback,
top bar controls sat flush to the top edge, footer had no surah names, and
`Al-Kahf` sat orphaned beside `Display`. Weights/pressed states drifted across
Choose Juz, Progress, Credits and the Display sheet. Detector: not applicable
(native platform).

**Built (all product/palette locks kept):**
- Home: centered Concept 3 page-form mark (`res/drawable/ic_brand_mark.xml`)
  + Literata `Shabgah` wordmark + verified basmalah (1:1) extracted verbatim
  from the active script's page-1 asset and drawn in the active mushaf font
  (`PageAsset.basmalah()`). Hero Continue card: `Continue` (first-run
  `Begin Juz 1`) 32sp Literata + chevron, current surah name(s) from the new
  `SurahPages` mapping (no page counts/pages-left), Arabic surah title when
  the page has one surah, thin accent Juz progress line. Three rows gain
  leading outline icons (open book, bookmark, bars). Friday card adds the
  Arabic title `الكهف`. Tall screens compose header/hero/rows with space;
  small, landscape and large-font-scale screens scroll.
- Reader: top bar adds display-cutout padding + 14dp top inset, only `Home`
  and `Display`; `Al-Kahf` label moved to footer center between `Page X of
  12` and `N pages left`; main footer names current surah(s) (e.g. `An-Nisa`,
  `Al-Isra · Al-Kahf`) above `Juz N` / `Page X of Y` / `N pages left`; accent
  progress fill on both tracks.
- Cohesion: shared `Pressable` surface (visible `#232A2C` pressed fill, no
  layout shift) used by rows/buttons/cards/plan options/back & Display
  controls; weights 400/600 (no Medium usage); Display sheet Literata title
  and section labels; Choose Juz rows pressed; Progress plan options use a
  2dp accent border when selected.
- Data/tests: `SurahPages.kt` (114 surahs, English/Arabic titles + page spans
  generated from the pinned quran-meta page starts and Quranpedia dump;
  display metadata only), `PageAsset.basmalah()`, `SurahPagesTest` +
  `PageAssetTest` (5 new tests → 34 JVM tests). `PRODUCT.md` added.

**Verification:** `./gradlew --no-daemon testDebugUnitTest assembleDebug`
green (34 tests); `python3 tools/validate_quran_assets.py` passes; aapt2
permissions show no INTERNET. Emulator API 35 UI-tree smoke covered Home,
reader main footer, Al-Kahf footer, Display sheet, Choose Juz; TECNO visual
checks covered Home (Indo-Pak + Uthmani, basmalah fits, Arabic surah title),
main reader footer/top bar, Display sheet and Al-Kahf footer. TECNO state was
backed up before checks and restored byte-for-byte afterwards. ATD emulator
screenshots are black, so TECNO captures were used for visual review (cropped
to the app window).

**Overruled/left out:** no visual-world replacement beyond the locked palette/
fonts; no bottom navigation, dashboard, plan/tonight lines, religious
clichés, gradients/shadows or extra settings; Duas/Witr, Uthmani crispness,
long-swipe protection and remaining dark-room checks stay open.

## Redesign rationale (2026-12-15)

User rejected the first build as a maze and palette as awful. Skills
(`ui-ux-pro-max`, `ui-styling`, `design-taste-frontend`) audit found:

- No swipe handler; only hidden tap zones/carets and instant jumps.
- Preview mode/Place split, Choose Juz -> Preview, Home -> Tonight summary;
  unpredictable back paths; too many states.
- Page assets were pre-wrapped at ~25em while 30sp column was ~11em; Compose
  re-wrapped into orphan words and slot-based splits left half-empty screens.
- Dimmer set absolute brightness, ignoring system brightness.
- Sections used ad-hoc type sizes, unlabeled icon-only controls, missing
  pressed/accessibility semantics.
- Brown monochrome palette had muddy separation; border contrast 2.83:1 on
  raised surface; hairlines 1.2–1.35:1.

ADR 0006 replaces those decisions. The old code and tests for Preview/Place/
multi-screen splits are to be removed rather than patched.

## Decision log — 2026-12-16 (dual script, grilled, building)

The two web grills (Qwen domain, DeepSeek build) attacked the dual-script
brief. Reconciled and recorded in [ADR 0007](adr/0007-dual-script-indo-pak-default.md);
decisions before code:

- **Build now:** Indo-Pak default (`QuranScript.INDOPAK`) with Uthmani
  selectable; pinned Quranpedia Hafs Nastaliq dump (version 2026-12-16,
  sha256 `b9d9ed60…`) + unmodified KFGQPC Nastaleeq Regular v0.10 OTF
  (sha256 `166b6dd8…`); 604-page Madani mapping for both scripts; basmalah
  prefixed before ayah 1 of exactly 112 surahs (not 1, not 9; 27:30 untouched);
  script-specific ayah markers (Uthmani FD3F…FD3E unchanged; Indo-Pak
  Arabic-Indic digits alone, rendered as KFGQPC medallions — all 1–286 verified
  single medallions in Raqm, source has no digits/06DD/PUA); page JSON
  schema 2 with `script`, folders `quran/uthmani/pages/` and
  `quran/indopak/pages/`; manifest schema 2; asset-size report counts .otf and
  both sets (no hard cap); schema v3 adds `script`.
- **Changed after grills:** v1/v2 migration goes to **INDOPAK** (not Uthmani),
  keeps the page and zeroes both offsets, preserves text size, dormant Uthmani
  font preference, counts, latch, nights and plan; v3 requires a valid script
  (unknown/missing → corrupt + backup + fresh), unknown font still falls back.
  Script switch keeps pages, zeroes both offsets (Al-Kahf inline offset also
  resets, documented cost), pre-loads the target page and aborts on missing
  asset, uses script+generation guards and cancels stale saves. Indo-Pak line
  height is 2.05× (not 1.7×) in this change. Display sheet scrolls; Indo-Pak's
  lone font row is selected non-interactive info; Script rows are radio
  semantics. Validator compares page/Juz/surah:ayah identity across scripts,
  **not** character offsets; validates each script's own ayahEnds and composed
  text with markers. Uthmani lines/ayahEnds stay semantic-identical (offsets
  valid). Credits adds Quranpedia + version + KFGQPC/EULA; existing outbound
  Credits links stay (app itself has no INTERNET); no licence viewer screen.
- **Overruled / deferred:** Qwen's "Credits opens bundled local texts only" —
  no new licence viewer screen; full licence texts stay bundled and linked, app
  has no INTERNET permission. Qwen's "confirm 604 pagination" — already
  user-locked in the 2026-12-16 decision (keep standard 604-page mapping);
  recorded in GLOSSARY/ADR 0007. Uthmani crispness (KFGQPC Uthmanic Hafs +
  typography) stays a separate next pass; Home, long-swipe, Witr/duas, icon and
  release remain parked. On-device TECNO acceptance still required for "done".

## Open items

1. **App name:** locked Shabgah (شب گاہ); do final availability check before
   release.
2. **Launcher icon — RESOLVED 2026-12-16 (Concept 3).** User finalized the
   logo: ivory page/crescent mark on `#090909` tile. Files moved to
   `docs/brand/shabgah-concept-3.{svg,vectorcraft}` and
   `shabgah-concept-3-preview.png`; app launcher mipmaps (36–192px) replaced
   with rasterized full-bleed versions from the SVG. Adaptive/monochrome
   launcher variants not created.
3. **Repo remote, licence, release channels, signing:** remote
   `github.com/hammer1900/shabgah` created and pushed (public, branch `main`,
   2026-12-16). **Licence resolved 2026-12-27: GPL-3.0-or-later** (owner:
   same house licence as the other apps; root `LICENSE`, README/AGENTS
   updated). Release channel still undecided (Orion intended
   but not submitted). **Signing resolved 2026-12-18 with owner approval:**
   generated `~/.android/shabgah.jks` + chmod-600
   `~/.android/shabgah-signing.properties` (never commit values);
   `app/build.gradle.kts` now conditionally reads them; version chosen
   `0.1.0`/`versionCode 1`; signed release APK builds and verifies
   (`app/build/outputs/apk/release/app-release.apk`, ~11.21 MB). No
   commit/push/tag/GitHub release/Orion submission yet; require owner
   go-ahead and the open basmalah fix.
4. **Dual script / encoding — IMPLEMENTED 2026-12-16 (ADR 0007).** Default
   **Indo-Pak** (fresh state and v1/v2 migration, which keeps page and zeroes
   both offsets); **Uthmani** selectable in the Display sheet's `Script`
   section above `Arabic font` (font list filters by script). Both scripts use
   the standard 604-page Madani mapping/Juz/khatm/Al-Kahf pages. Sources:
   Quranpedia Hafs Nastaliq dump (version 2026-12-16, sha256 `b9d9ed60…`, free
   in apps; credit + version recorded) + unmodified KFGQPC Nastaleeq v0.10 OTF
   (sha256 `166b6dd8…`, embedded EULA free use/copy/distribute unmodified).
   Markers script-specific (Indo-Pak Arabic-Indic digits alone -> KFGQPC
   medallion; Uthmani FD3F…FD3E unchanged). State schema v3, page schema 2,
   manifest schema 2; validators/checksums/licences/credits updated. TECNO
   dark-room acceptance still pending (see item 13/item 12).
5. **Arabic fonts / licences (updated 2026-12-16):**
   - Uthmani faces Noto Naskh Arabic 2.004, Amiri Quran 1.000 and Scheherazade
     New 4.500 are OFL and verified shaping on AOSP API30/API35.
   - **Indo-Pak bundled:** KFGQPC Nastaleeq Regular v0.10
     (`kfgqpc_nastaleeq.otf`, 254,020 bytes) from KFGQPC via Quranpedia assets;
     embedded EULA permits free use/copy/distribute of the unmodified font (no
     selling/modifying/reverse engineering); EULA + credit shipped, no
     subsetting. Covers all 58 source chars + Arabic-Indic digits; digits map
     to ayah medallions (1–286 verified single medallions in Raqm); lacks
     FD3E/FD3F. Verified APK font entry sha256 equals source.
   - **KFGQPC HAFS Uthmanic Script v2.2 + QPC Hafs Uthmani text (2026-12-25):**
     `app/src/main/res/font/uthmanic_hafs.ttf` (297,700 bytes, sha256
     `aa68bffc…f145`, from QUL KFGQPC Hafs font resource / KFGQPC; embedded
     EULA, `KFGQPC-Hafs-EULA.txt` + credit) is the default Uthmani face.
     Uthmani text switched from Tanzil to pinned QUL QPC Hafs JSON
     (`tools/sources/qpc-hafs/qpc-hafs.json`, sha256 `93864197…0403`, KFGQPC
     font licence; 112 verbatim 1:1 basmalah prefixes added at build; 27:30
     untouched); markers are bare Arabic-Indic digits for both scripts (KFGQPC
     Hafs draws compact medallions; `U+FD3F/U+FD3E` no longer used). KFGQPC
     Hafs covers all QPC text characters; Scheherazade New also covers;
     **Amiri Quran removed** because it lacks `U+065E` (1,807 occurrences) and
     **Noto Naskh Arabic removed 2026-12-25** (font/OFL asset, manifest,
     checksums, validator, Licences); their font/licence assets removed. State
     schema **v5**: v4 Uthmani offsets reset to saved page top (QPC text
     offsets differ); Indo-Pak offsets survive; `EndMark` survives; legacy
     `AMIRI_QURAN` / `NOTO_NASKH` preferences fall back to KFGQPC Hafs.
     Older note about
     `UthmanicHafs1Ver18.ttf` / QF CDN retained as history; QF CDN sourcing
     still asks for Developer Console account + QF credit if used.
   - **Quran Foundation Developer Console:** user created account
     (https://dev-console.quran.foundation/projects); no app created yet.
     QF Terms allow bundling/caching font files and Mushaf images from
     documented QF URLs if account stays active and app credits Quran
     Foundation; files must be integrated, not separately distributed. I did
     not create an app or accept Terms for the user.
   - **QPC V2 per-page glyph fonts:** quran.com's Crisp Uthmani look uses
     `pNNN-v2` fonts with one precomposed glyph per word + fixed justified
     Madani lines. QUL currently lists QPC V2 Font licence as `Not yet
     confirmed`; glyph code data (`code_v2`) is QF Content subject to
     Content Sync/7-day offline refresh (incompatible with our offline
     no-network app) and the 604 fonts are ~93–130 MB. Do not ship until
     explicit permission/cleared glyph source and a size decision exist.
   - **Rejected for Indo-Pak:** DigitalKhatt `indopak` (MIT code but
     custom-encoded/PUA text + WASM renderer, not plain Compose Unicode); QUL
     IndoPak text/font (licence `not yet confirmed`); quran.com/marwan nastaleeq
     rewrite (no clear redistribution grant). Ahsanul Bayan AlQalam/Muhammadi/
     PDMS/NooreHuda/NooreHira cannot be bundled without permission/licensed
     files.
6. **Non-Witr duas:** confirm list/texts/sources; Witr Qunoot is implemented
   from the user-supplied verified Arabic text (ADR 0009). Duas index remains
   deferred; non-Witr duas still pending. UI remains Arabic-only title + text
   + back.
7. **Time boundaries:** noon-to-noon night, local date Friday; confirm no
   objection.
8. **Al-Kahf counting:** resolved excluded from totals (2026-12-15).
9. **Mid-page Juz boundaries:** page-based assignment to later Juz (62, 121,
   201, 502); footer updates quietly; confirm no objection.
10. **Plan/cycle edges:** calendar-anchored nights; last 7 nights zeros
    included; average ÷7; projection remaining ÷ pace; confirm copy.
11. **minSdk/test phone:** resolved minSdk 26; TECNO Spark 20 Pro.
12. **UX validation to do in rebuilt app:** scroll physics; reader text
    reflow at min/max size and system font scale; bottom footer readability;
    relative dimmer behavior across system brightness; Display sheet focus/
    back; 48dp targets/8dp gaps; TalkBack labels/roles; small/landscape
    screens; Friday card; picker/progress layouts.
13. **Reading-comfort test (open):** on TECNO compare candidate Arabic faces
    and sizes in the actual continuous reader under dark-room brightness;
    decide default size range and font options, then lock constants. User's
    AlQalam 30 is a reference, not proof. Colour palette test in dark room
    too (new celadon/ivory/graphite tokens). Dual-script checks: Indo-Pak
    joining/medallions, line spacing at 20/30/44sp (current 2.05×), no
    clipping/tofu, script switch/restart, v2->v3 migration showing Indo-Pak at
    the same page, Uthmani still one Display tap away.

14. **Basmalah at surah openings + ayah gaps — RESOLVED/IMPLEMENTED
    2026-12-19 (after Qwen domain + DeepSeek build grills).** Owner saw
    page 1–2: basmalah rendered inline with ayah 1 and the unnumbered prefix
    sat outside numbering; also asked about wide visible gaps between ayat.
    Cause confirmed: stored page text embeds the documented basmalah prefix
    before ayah 1 of exactly 112 surahs (2–114 except 9) and
    `composePageText` inserts spaces around every ayah marker; fonts add side
    bearings; only Al-Kahf p293 had an opener.
    **Decisions:** hard-lock state schema v4 and freeze logical
    `composePageText` output/spans byte-identical (golden hashes); add
    presentation-only `PagePresentation.kt` with deletion-interval logical↔
    display mapping; opener block renders the verified source prefix verbatim
    (no U+0651/U+FDFD/tatweel normalization; **asset-verified exception:**
    pinned Uthmani 95:1/97:1 carry an extra verified shadda U+0651 from
    Tanzil Uthmani v1.1 — keep that source substring verbatim; only extra
    shadda is tolerated; any other mismatch fails closed to legacy inline and
    fails validator). Corrected census: 112 openers per script; **54
    page-top** (Indo-Pak 35 ayah-1 end on line0 + 19 multi-slot; Uthmani
    38 + 16) and **58 mid-page**; 12 multi-start pages (587, 591, 595–604;
    max 3 on 601–604); Al-Fatiha 1:1 stays numbered `١`; surah 9 none; 27:30
    untouched. Opener look/style = existing Al-Kahf centered opener (active
    font/persisted size/script line-height/ReaderInk/natural wrap/no
    autoshrink/no header); page-top top gap 0; mid-page 8dp above, 4dp below;
    suppress 8dp directly after Juz divider; order Juz divider → opener →
    body (p502 Juz26→46:1, p582 Juz30→78:1); main p293 = 17:105–111 tail →
    opener → 18:1; Al-Kahf p293 uses the same generic pipeline (special
    `alKahfPageOpening` removed) with `clipStart` logical body start/offsets
    at/below clip restore opener top; `normalizeEndMark` unchanged.
    **Offsets/restore:** saved place/marks stay logical UTF-16 offsets; old
    offset inside removed prefix (incl. ayah-1 mark `textStart`) restores to
    opener block top (page top at 0; never rewrites stored offset); saving on
    opener stores prefix start (idempotent); Juz-header region keeps
    next-content rule; Continue on surah-opening ayah 1 writes `textStart`
    and shows opener; script switch zeroes offsets; font/size change keeps
    logical offset and re-anchors. **Ayah gaps:** display removes explicit
    space before each marker and swallows exactly one stored U+0020 after it;
    internal word spaces kept; logical string/a11y string uses logical minus
    prefix with normal marker spaces retained; opener read verbatim once;
    display spans recomputed for hit-test/highlight. Pre-authorized fallback
    if device tests show collision/overflow: one space after marker only,
    uniform per affected script; no U+2009/U+200B/U+FDFD. Premeasured
    synchronous `TextMeasurer` block model (`JuzHeader`/`Opener`/`Body`),
    guarded by page/script/font/textSize/width/generation; no async mapping or
    credit changes; no copy/Home/Witr/Progress/About/count/font/deps/
    permissions/asset regeneration.
    **Verification 2026-12-19:** `./gradlew --no-daemon testDebugUnitTest
    assembleDebug` green — **65 JVM tests** (58 previous + 7
    `PagePresentationTest`: golden logical hashes; opener census/negatives/
    p502/p582/p293; display spacing/marker spans/offset round-trips; anchor/
    restore/clip; fail-closed fallback; synthetic spacing/a11y; Juz/multi-
    opener ordering). `python3 tools/validate_quran_assets.py` passes with new
    opener census/prefix checks (still schema2/assets unchanged). Headless
    emulator u33 UI-tree smoke: page 1 keeps numbered basmalah in body; page 2
    shows separate centered opener TextView (bounds x53–1027, centered) with
    body a11y starting at `الٓمّٓ ١`; reader Home→Continue restores the scrolled
    position with the opener visible; Al-Kahf p293 shows opener + 18:1 with no
    17:105–111; no crash/copy issues. Remaining manual/TECNO: all Arabic faces
    × 20/30/44sp/narrow width spacing collision/overflow (apply fallback if
    needed), opener wrap/centering, p601–604 multiple openers, p502/p582
    ordering, old v4 offset/mark resume/Continue, script/font/size switches,
    tour snapshot restore, gesture guard/reading mode, TalkBack exact-once
    basmalah + marker spacing, long-press hit boxes, process death, counts/
    khatm unaffected. Release still held on TECNO manual pass + owner go-ahead.
15. **Progress tab overload — RESOLVED/IMPLEMENTED 2026-12-19 (quiet
    hybrid, grilled 2026-12-19).** Owner: dumping every utility into Progress
    is absurd. Design exploration (`impeccable` + `ui-ux-pro-max` +
    `design-system`, no new colours/type scale drift) produced four FigCraft
    directions in `docs/design/progress-variants/`; owner chose Quiet Ledger
    for Progress **plus** `About Shabgah` on Home (fifth `About` row, info
    icon, rows 56 dp min) opening `About Shabgah` detail (runtime `versionName`
    meta; 64 dp-min rows: `How to use`, `Send feedback`, `Licences`; back
    Home; Licences back label `About Shabgah`, old/restored LICENCES returns
    About with no persisted origin). Progress has no utility footer; all
    values/ProgressMath/schema unchanged. Pure `BackNavigationPolicy` +
    `BackNavigationPolicyTest` added (`ABOUT -> HOME`, `LICENCES -> ABOUT`,
    `CHOOSE_JUZ/PROGRESS/WITR -> HOME`, `READER/AL_KAHF` no shell back, unknown
    restore -> HOME). Tour replay `How to use` moved to About; reader still
    exits Home. Implemented files: `MainActivity.kt`, `ui/HomeScreen.kt`,
    `ui/AboutScreen.kt`, `ui/ProgressScreen.kt`, `ui/LicencesScreen.kt`,
    `ui/Icons.kt` (`InfoIcon`, `EnvelopeIcon`), `ui/BackNavigationPolicy.kt` +
    test; ADR 0006/0010/0011 amendments, `docs/design.md`, README/AGENTS/state
    updated. Verification 2026-12-19: `./gradlew --no-daemon
    testDebugUnitTest assembleDebug` green (58 JVM tests, including existing
    54 + 4 back-policy tests; `FeedbackMailTest` green); aapt2 permissions
    show no INTERNET; no schema/deps/permissions/version changes. Remaining
    manual/TECNO checks: five-row Home fit at 360×820dp/threshold/landscape/
    Friday/largest font, About/Quiet Ledger clipping/pressed states, back and
    process-death restore, tour replay via About exits Home, Send feedback
    with/without mail app (address never in UI), TalkBack focus order,
    reduced-motion crossfade, keep-awake/immersive bars unchanged.
16. **Reader footer surah name lag + blank page-seam gaps — RESOLVED/
    IMPLEMENTED 2026-12-22 (after owner calls + Qwen domain + DeepSeek build
    grills).** Owner decisions: footer surah = single surah owning the TOP
    READING LINE; seamless pages with the 36dp seam padding removed (no page
    marker); Home Continue card uses the same anchor; Juz/Page/pages-left
    counters stay page-based (only the surah name is offset-aware). Implemented:
    pure `PagePresentation.surahNumberAtOffset` (opener lead-in/tail owns the
    opener surah, JuzHeader resolves to following content matching
    `nextContentLogicalOffset`, body markers/`logicalTextStart` resolve
    transitions, start/end clamp; Al-Kahf clipped p293 resolves Al-Kahf, main
    p293 Al-Isra → Al-Kahf; p304 pure Al-Kahf), `ReaderScreen` footer resolves
    from the existing top-line offset mapping with fixed 12dp non-scrolling
    viewport top inset, zero item top padding, render-key keyed measured layouts,
    frozen footer during Reading-mode rejected drag, opener spacing 8dp above /
    4dp below (0 above after a Juz divider; supersedes page-top 0), no seam
    padding/marker, page counters unchanged; `HomeScreen` resolves the same
    main endMark (valid `endMark.surah` wins) / saved place target with single
    name + Arabic title and calm single-name fallback; `Surahs` adds
    `numbersForPage`. No schema/asset/logical-text/count/permission change.
    67 JVM tests green (2 new resolver tests covering both scripts on p106,
    p127/128, p293 main/clip, p304, p502, p582, p596, p604, p1 and every
    logical offset of all 604 pages); validator OK. Accepted mismatches
    documented: surah may lead page-based Juz/counter on shared pages; Juz may
    lead top-line text on p62/121/201/502; legacy invalid mark surahs still
    prefer stored surah; p106 capture with An-Nisa last line at the very top
    reads An-Nisa alone until that line leaves the top. Overruled: majority/
    mid-screen surah switching, keep-preceding through JuzHeader, merging page
    items, offset-aware Juz counters, seam markers, Home Kahf label (not
    applicable). TECNO visual pass for seams/footer timing still owed. Full
    rationale in the bug README; decision log 2026-12-22 below.

17. **Reading mode On at every regular Continue — IMPLEMENTED
    2026-12-25.** Owner (own words): "the reader mode
    is turned on my default when user hits the continue button...I
    don't know much about the tour side of it...but I want it whenever
    user hits continue in their regular life". Verified current
    behaviour: persisted `readingMode` defaults Off and a regular
    (post-tour) Continue opens with the persisted value; the On
    the owner saw is the one-time fresh-install tour only
    (`TourPolicy.shouldStartOnContinue` when `tourSeen == false` ->
    `ReaderScreen.startTour`, practice-only in-memory copy with
    `readingMode = true`, snapshot restored on exit; About `How to
    use` replay is the same practice path). Request as logged: every
    Home Continue in regular life opens the main reader with Reading
    mode On. Implemented decision (2026-12-25, owner "continue with
    your recommendations"): entry-scoped force-On for regular Home
    Continue only (`TourPolicy.continueEntryDecision`: null waits,
    unseen starts the tour, seen opens Reading mode On), applied at
    ReaderRoute init through the normal save path with no schema
    change. Toggling Off mid-session is honoured until the next Home
    Continue; Choose Juz, Al-Kahf and About replay keep prior paths;
    the tour is not retriggered and the persistent resume mark is
    never cleared or consumed. Note this flips the owner's own regular
    sessions (all 2026-12-21 captures show `Reading mode Off`) to
    On, with its no-fling / >45%-swipe-rejection behaviour. See the
    2026-12-21 feedback log at the end.

18. **Page-boundary marker idea — edge progress rail — IMPLEMENTED
    2026-12-25.** After the seamless-page change, owner asked how page
    start/end could still be shown without restoring the seam. Two quick
    mocks were made in `docs/design/seam-markers/`: (A) small muted page
    numeral in the side gutter at the boundary; (B) hairline rail along the
    right screen edge, scoped to the current Juz, with a notch per page
    boundary and a celadon marker for the current page. Owner liked **B**
    (the original rounded celadon segment) and rejected the refined squared
    bracket B2 as ugly. Chosen concept for later: 1dp `#2C3134` rail in the
    right 20dp gutter, 20 `#5F6B70` boundary ticks for the current Juz's
    pages, rounded `#8FBFAE` segment spanning the current page interval; zero
    added height, text flow/column unchanged, footer and page counters
    unchanged. Design-skill review (`ui-ux-pro-max` + Impeccable) recorded
    constraints for any future implementation: keep it passive only (no
    pointer input or hit area — right edge is the Android predictive Back
    gesture zone and an interactive rail would need a 48dp target), mark it
    decorative or give one concise semantics label so TalkBack does not
    duplicate the footer, keep celadon as current-state only and keep the
    shape/position cue alongside colour, stay Juz-local (604 page ticks are
    too dense at phone height), watch short/landscape heights and Dimmer at
    low brightness, and do not let it read as a draggable custom scrollbar
    thumb. Implemented decision (2026-12-25): mock B shipped as a passive,
    always-visible, Juz-local (Al-Kahf: 12-page track) page-based rail;
    footer bar/counters unchanged, no pointer input or semantics, no
    motion, dims with content. Pure `EdgeRailMath` + draw-only overlay;
    no schema/assets/deps changes.

19. **Sajda presentation V1 — IMPLEMENTED 2026-12-25 (after Claude build +
    DeepSeek/Qwen domain grills, reconciled 2026-12-25).** Owner chose **B**:
    on all 15 sajda ayat in both scripts, display `last word` + single ordinary
    space + `۩` + single ordinary space + `سجدة` + ayah marker (no space before
    marker); `۩` and `سجدة` in muted ivory `Tokens.TextSecondary` `#B0ACA4`
    (9.28:1 on true black; palette rule unchanged). Uthmani keeps its frozen
    `U+06E9` and gets the display-only `سجدة`; Indo-Pak inserts both in
    presentation only at the marker's logical start. No word label variants,
    badge, overline, required/optional labels, dua/prompt, settings or new
    interaction. No NBSP: verified KFGQPC Nastaleeq has no `U+00A0` glyph
    (Amiri/Noto/Scheherazade map it to space); `۩` + `سجدة` stay glued to the
    marker while the word–sign bond may yield at line breaks. Long-press hit
    range covers sign + label + marker in both scripts; resume-mark highlight
    stays on the marker only. Whole-body `a11yText` gets the same `۩ سجدة`
    tokens in both scripts; no new semantics tree; device TalkBack observation
    is last, not a gate. Frozen text/schema v4/assets/fonts/goldens unchanged;
    domain `SajdaAyahs` is the bare 15-key list incl. `22:77` (no QUL
    classification; 38:24/22:77 school differences recorded as accepted).
    Green gate: 77 JVM tests, asset validator OK, no INTERNET permission;
    signed release APK built and installed over 0.2.0 on the owner's phone;
    owner confirmed 2026-12-25 "works perfectly". TalkBack observation remains
    the last deferred check; full cross-font/320dp/200%/landscape matrix not
    separately claimed.

20. **Reader surah picker (scroll-wheel) — IMPLEMENTED 2026-12-25 as a
    bottom-sheet list.** Owner asked for tapping (or long-press; recommendation is
    tap-only on the footer surah name with a visible 48dp target and cue, no
    hidden gesture) the current surah name in the reader to open a calm
    scroll-wheel / sheet over all 114 surahs (number + Arabic title + English
    name) so any surah can be reached directly. Implemented decision
    (2026-12-25): tap-only footer target opens a bottom-sheet list (no custom
    wheel or number input); anchor is ayah-1 `textStart` on the surah's first
    page (opener top on shared pages); main track only — surah 18 opens the
    main track at 18:1, Al-Kahf footer has no picker; jump preserves the
    resume mark, credits no skipped pages (matches Choose Juz, which stays),
    works in either Reading mode, back closes the sheet first. No schema,
    asset or dependency change. (The original example's Juz for Al-A'raf was
    wrong; the picker uses real page data — Al-A'raf starts p151.) The tour
    now teaches all of this in 8 cards (see ADR 0011 amendment).

## Release gates — 2026-12-19 (complete; owner go-ahead given; released v0.1.0)

All gates from `../AGENTS.md` (Device checks and assurance policy) were run on
the signed release artifact (`app-release.apk`, `0.1.0` / versionCode `1`,
11,753,201 bytes, SHA-256
`d43c6766ff0b39405c902d0a15d6d2e927650d8da5c16460d782b272ed2fcf75`,
certificate SHA-256 `773330ea4f1dd451a8e6e0d42f1977ccbedb2bf3042eac4acd5ef51ef6c7822a`).
Green gate: `./gradlew --no-daemon testDebugUnitTest` (65 JVM tests),
`assembleDebug`/`assembleRelease` already green; asset validator OK; aapt2
permissions show no `INTERNET`; release manifest `allowBackup=false`; signer
verifies. No code changed since the artifact was built (only docs/screenshots).

- **Release smoke** (signed release, default x86_64 images, `-gpu software`,
  headless `-no-window -no-audio -no-boot-anim -no-snapshot -wipe-data`):
  - API 26 `Android/sdk_phone_x86_64/generic_x86_64:8.0.0/OSR1.180418.004/4931640:userdebug/test-keys` — clean install → tour (Continue opens step 1, Next×3/Done restores Reading mode Off) → long-swipe notice → Display (Uthmani/Indo-Pak fonts) → scroll Page 2 → force-stop/relaunch resume without tour → Choose Juz 4 → Al-Kahf opener/18:1 → Witr → Progress no utilities → About/Licences/back chains → Send feedback fallback `No email app found` (toast captured) → bars hidden in reader (`mSystemUiVisibility=0x3716`) and restored on Home (`0x3710`). All pass.
  - API 33 `Android/sdk_phone64_x86_64/emulator64_x86_64:13/TE1A.220922.034/10940250:userdebug/test-keys` — same core flow all pass; reader bars hidden (`ITYPE_STATUS_BAR`/`ITYPE_NAVIGATION_BAR` invisible via `Requested visibilities`) and restored on Home.
  - API 35 `Android/sdk_phone64_x86_64/emu64x:15/AE3A.240806.019/12368160:userdebug/test-keys` — same core flow all pass; reader bars hidden and restored (InsetsState `false/false` → `true/true`).
  - API 36 `Android/sdk_phone64_x86_64/emu64x:16/BE2A.250530.026.D1/13818094:userdebug/test-keys` — same core flow all pass including bars hidden/restored; seeded opener pages and process-death checks below.
- **Layout canaries**: API 26 and API 35 at 320dp/200% font (density 540, font_scale 2.0) and 800dp landscape at 1.0 (density 384, rotated 1920×1080) — Home five rows, tour card, reader top bar, Display sheet Done pinned + Arabic font reachable, About/Licences/Progress/Witr all reachable with no text bounds outside the screen. API 35 rotation mid-flow: page 2 reader landscape → Display sheet Done pinned → portrait page 2 preserved; About preserved across landscape/portrait; back Home.
- **Seeded state/update fixtures** (signed release APK, API 33 default image, `adb root` injection into DataStore; release phones cannot use this injection method — release-build userdebug-emulator limitation): v2 → schema v4 INDOPAK page 70 offset reset, font/text/plan/nights kept; v3 → schema v4 UTHMANI/Amiri/28sp, readingMode false/endMark null, offset kept (1194); v1 → page 70; v4 canonical intact (Tonight 8 pages / 62 ayat · Juz 4, page 9 of 20 / Juz 1·2·3 / Night 12 of 30 / 30 pages a night / mid-March 2027 / Average 6; endMark + Reading mode On restore; Continue prefers mark); corrupt → backup key preserved raw + fresh v4 on persist; schema 99 → fresh defaults, primary blob byte-preserved (read-only). No previous published release exists, so install-over-published is N/A. No user-facing corrupt/read-only notice exists by design (silent fallback/read-only).
- **Phone-only evidence (TECNO KJ6, API 33, 1080×2460, gesture nav mode 2)**, signed release fresh-installed after uninstalling debug; colour-correction shortcut recorded (`Daltonizer`/mode 1), cleared before checks, restored at end (`daltonizer_enabled=0`); battery 6%→3% then phone died after checks:
  - Fresh Continue → tour step 1; Next×3/Done → Reading mode Off page 1 of 21; Home five rows fit 1080×2460.
  - Display sheet capture; Dimmer near-min 12% dims content (mean luminance 11.44 → 1.39) with system brightness unchanged (58 → 58), resets to 100% on re-enter; LCD backlight floor remains by design.
  - Uthmani switch shows Noto Naskh/Amiri Quran/Scheherazade New (Amiri selected), restored Indo-Pak; Witr Qunoot screenshot shows full text with KFGQPC rosette comma glyphs and final period (no tofu); Al-Kahf p293 opener + 18:1; p2 opener; p582 Juz 30 opener; random-verse resume marker on Al-Ma'idah 5:68 (Reading mode auto-off, accent + underline, no status line; screenshot captured).
  - About runtime version `0.1.0`, rows; Licences back `About Shabgah`; gesture back Licences→About→Home, Progress→Home, Witr→Home; Send feedback launches Gmail `ComposeActivityGmailExternal` with subject `Shabgah feedback` (address never in Shabgah UI); Progress no utility footer.
  - Emulator process death (`always_finish_activities=1`) restored ABOUT and LICENCES routes; 30-swipe long session advanced to Page 6 of 21 without crash; seeded emulator checks confirmed p293 (Al-Isra tail → opener → 18:1 after scroll), p502 (Juz 26 → opener after scroll), p582, p601–604 openers (2–3 visible).
  - Residual manual/baseline debt (owner sign-off requested): exhaustive Arabic faces × 20/30/44sp on the physical phone was not repeated in this short battery-limited pass (phone release spot checks: Indo-Pak 30sp, Uthmani/Amiri switch, 320dp/200% canary on API26/35); dark-room hardware feel and LCD backlight floor remain physical acceptance items; phone did not run the final process-death/long-session checks (emulator API36 + JVM policy tests cover them). TalkBack is not a gate (owner decision 2026-12-19); no accessibility claim.
- **Screenshots** (fresh-install/demo data only, cropped top 140px, no status/nav bars, 1080×2320): `docs/images/01-home.png`, `02-reader.png`, `03-resume-marker.png` (Al-Ma'idah 5:68 random verse), `04-display.png`, `05-al-kahf.png`, `06-witr.png`, plus 512px `icon-512.png`; details in `docs/images/README.md`.
- **Known non-blocking copy quirk**: Progress renders `1 pages` when tonight is exactly one page (seen in phone demo); no code change made in this gate pass (follow-up polish).
- **Record / release**: `docs/releases/v0.1.0.md`; owner go-ahead given 2026-12-19. Pushed `main`, tagged `v0.1.0`, GitHub release `https://github.com/hammer1900/shabgah/releases/tag/v0.1.0` with asset `shabgah-v0.1.0-release.apk` (implementation commit `b790808`, record commit `3613e30`). Orion submission must be filed by the owner from the Orion Store app (agent cannot open the store issue); payload ready at `docs/releases/orion-v0.1.0.json`.
- **Thread wrap-up 2026-12-19:** GitHub release live and main pushed (final main commit `eea6fdd` before this note); showcase screenshots in `docs/images/` (6 phone captures + 512px icon). Orion not yet filed — owner files it from the Orion Store app using `docs/releases/orion-v0.1.0.json` (title `App Submission [1 Apps] - Shabgah`, fenced JSON array body). Phone died at 3% after the pass; colour-correction shortcut was restored beforehand; the signed release 0.1.0 remains installed on the phone with demo/test state (old debug prefs backup still at `/tmp/opencode/shabgah_prefs_backup.pb`, not in repo). Open follow-ups: `1 pages` pluralization copy fix, exhaustive physical-phone faces×sizes/dark-room matrix, Uthmani crispness pass, Duas index pending verified texts. No Orion issue opened by the agent.

## Next (resume in new thread — gates done; see Release gates section above)

**Current state at 2026-12-19 wrap-up:** all requested changes are implemented
locally and uncommitted. Green checks: `./gradlew --no-daemon
testDebugUnitTest assembleDebug assembleRelease` (65 JVM tests, 0 failures);
`python3 tools/validate_quran_assets.py` OK; aapt2 shows no `INTERNET` on
debug or release; release manifest `allowBackup=false`; signed release APK
verifies with the existing Shabgah key (cert SHA-256 `773330ea…`), 11.21 MB,
SHA-256 `d43c6766ff0b39405c902d0a15d6d2e927650d8da5c16460d782b272ed2fcf75`.
Latest post-device fixes included: removed persistent `Starts here` status
line (mark highlight + Continue-prefers-mark unchanged); applied ayah-marker
spacing fallback (no space before marker, one stored space after kept for
wrapping); fresh-install tour now triggered by Continue (not Reading mode
On); Al-Fatiha 1:1 remains numbered by design; release manifest
`allowBackup=false`.

**Phone pass (TECNO KJ6 over Wi-Fi adb):** latest debug APK installed and
hash-matched; fresh install verified Continue opens directly into the tour
(Reading mode On practice state, step 1); marker-spacing wrapping defect
reproduced and fixed; Uthmani switch observed; Al-Fatiha 1:1 numbered
confirmed expected. Phone currently holds a fresh-install demo state on tour
step 1; previous app prefs backup is local at
`/tmp/opencode/shabgah_prefs_backup.pb` (not in repo). No commits/pushes/tags/
releases/submissions.

**Next thread priority — release gates before tag/Orion submission (per
`../AGENTS.md` Device checks & assurance policy):**
1. Run release smoke on the signed release artifact using default x86_64
   emulator images API 26, 33, 35, 36 with `-gpu software` (never ATD): clean
   install, core flow end-to-end, error/read-only notices, system bars/insets;
   record each image fingerprint. Include layout canary on API 26 + 35
   (320dp portrait at 200% font, 800dp landscape 1.0, one rotation mid-flow on
   35), seeded older-schema/update/intact fixtures plus corrupt/empty state
   checks, and install-over-previous-published artifact/signing-cert check
   (no previous published release yet).
2. Complete change-forced manual checks still open: physical phone gesture-nav/
   OEM keyboard/IME pass, dark-room
   dimmer/LCD floor, Witr glyph coverage, five-row Home/About/Licences/feedback
   mail app present-absent, Al-Kahf/main p293/p502/p582/p601–604 opener
   ordering, all Arabic faces × 20/30/44sp/narrow width, process death/long
   session. Refresh store screenshots if UI is visible in them. TalkBack is
   not a gate (owner decision 2026-12-19).
3. Write `docs/releases/v0.1.0.md` dated record (commit, signed artifact
   SHA-256/size, emulator fingerprints, checks/results, screenshots, failures,
   exceptions, owner sign-off). Tag only after the record exists; one record
   covers GitHub and Orion. Do not commit secrets, push/tag/release/submit
   without owner go-ahead.
4. Separately still open: Uthmani crispness pass (Uthmanic Hafs Unicode font +
   typography tuning, licensed); Duas index/non-Witr duas pending verified
   texts; optional empty basmalah ornament / Al-Fatiha 1:1 own-line layout not
   requested further. Phone hygiene requires disabling/restoring TECNO
   colour-correction shortcut on future phone touches; current phone state
   left as found for shortcut.

Earlier passes (all done, kept for history):

- **DONE 2026-12-17 (ADR 0009):** all seven logged feedback items were grilled
  with Qwen + DeepSeek, reconciled against the repo and implemented:
  transitions; Reading mode toggle in reader top bar; end mark gated to
  Reading mode On; swipe threshold 45% distance-only; overlay Dimmer; Al-Kahf
  18:1 opening; Witr Qunoot screen + Home row. See decision log at the end.
- **DONE 2026-12-18 (ADR 0010):** 2026-12-17 later feedback grilled (Qwen +
  DeepSeek) and implemented: persistent resume mark (`Starts here`; Continue
  prefers track mark, never consumes; visible On/Off; only new mark, explicit
  On clear or new cycle clears; Choose Juz no longer clears), quiet Reading
  mode On indicator (no filled block), rich `Sources & credits` replaced by
  minimal `Licences` (licence obligations retained), `Send feedback` mailto
  row with address only in `FeedbackMail.kt`, tests 52 green, no schema bump,
  no added permission.
- **DONE 2026-12-18 (ADR 0011):** hands-on contextual tour grilled (Qwen +
  DeepSeek) and implemented before first release because owner requires the
  tutorial in the published build: triggered only on first Reading mode `On`
  in main reader on fresh install (existing state treated seen), 4 calm
  cards with Next/Skip/Back always available, practice-only in-memory state
  (no persistence/counting; snapshot restored on every exit), separate
  `tour_seen_v1` pref (schema stays v4), Progress `How to use` replay, new
  `TourPolicy`/`TourOverlay`; 54 JVM tests green; emulator u33 smoke passed
  steps/restore/no-reopen; release APK re-signed.
- **DONE 2026-12-19 (open item 15):** Progress Quiet Ledger hybrid (no
  utility footer) + Home fifth `About` row -> `About Shabgah` detail
  (`How to use`, `Send feedback`, `Licences`; back Home; Licences back About),
  runtime version meta, pure `BackNavigationPolicy`; ADR 0006/0010/0011
  amended; docs updated; 58 tests then.
- **DONE 2026-12-19 (open item 14):** surah-opening basmalah opener +
  tightened ayah markers after Qwen + DeepSeek grills; presentation-only
  `PagePresentation.kt`, frozen logical text/schema v4/assets, generic
  Al-Kahf pipeline, validator census checks, 65 JVM tests green; manual TECNO
  checklist remains in the Next section at the top.

Completed in this thread (2026-12-15/16):
- 2026-12-15: full ADR 0006 rebuild (details below), green build/tests and
  asset validation; user tested on TECNO and found it thousands of times
  better than the old build, with the feedback items logged above.
- 2026-12-16: diagnosed Arabic typography difference (Indo-Pak vs Uthmani +
  generic Naskh vs AlQalam/QPC V2); verified shaping on API30/API35 emulators;
  researched KFGQPC/Quran Foundation font licences; confirmed QF Developer
  Console account exists (no app created); recorded dual-script decision and
  updated handoff docs. Temporary diagnostic logging/capture was removed; no
  app code changes remain from that session (build still green).
- 2026-12-16 (later): ran two web grills (Qwen domain, DeepSeek build) on the
  dual-script brief, reconciled hits against repo/files, wrote ADR 0007 +
  decision log, and implemented the change: pinned Quranpedia dump + KFGQPC
  Nastaleeq font and licences; built 604 Uthmani (semantic-identical to prior)
  + 604 Indo-Pak page assets (schema 2, ≤15 slots each, 6,236 ayah ends each);
  manifest/checksums/validator rewritten for both scripts (basmalah rule,
  markers composed-text check, cross-script page/Juz/surah:ayah check, font
  cmap check, licence/checksum checks incl. .otf, size reported with no hard
  cap); domain/data updates (QuranScript, `setScript`, PageAsset script/markers,
  schema v3 codec/migration, script-aware PageRepository); Display Script
  selector + filtered fonts + scrollable sheet + accessible selected rows;
  script-switch preload + script/generation guards + stale-save cancellation;
  Indo-Pak line-height 2.05×; Credits updates incl. Arabic-free UI strings.
  Verified: `testDebugUnitTest` (29 tests) + `assembleDebug` green; no INTERNET
  permission; APK `res/font/kfgqpc_nastaleeq.otf` sha256 equals pinned source;
  `python3 tools/validate_quran_assets.py` passes (5,809.9 KiB uncompressed /
  2,394.2 KiB gzip reported, no cap). Emulator API30 smoke via uiautomator:
  fresh launch opens Indo-Pak page 1 (`بِسْمِ اللّٰهِ… ١ اَلْحَمْدُ… ٢`), Display
  sheet shows selected Indo-Pak radio + lone selected `KFGQPC Nastaleeq` row,
  switching to Uthmani swaps text (`﴿١﴾`) and shows the 3 Uthmani font rows;
  ATD emulator screenshots are black, so visual acceptance stays on TECNO.
- 2026-12-16 on-device TECNO check (phone live over wireless adb, build
  installed over existing v2 state):
  * Migration check: stored v2 state (`placePage 3`, `alKahfPage 297 offset
    501`, plan/nights/completed set) opened Home as `Juz 1, page 3 of 21`;
    Continue opened Indo-Pak page 3. Switching to Uthmani (Display) persisted
    schema v3 with `script:UTHMANI`, `placePage 3 offset 0`,
    `alKahfPage 297 offset 0`, preserving `font:NOTO_NASKH`, plan, nights,
    completed set and text size. Switched back to Indo-Pak; layout swapped
    text/markers and font rows correctly.
  * Scroll check: three swipes advanced from page 3 to page 5 (footer Page 5
    of 21), saved v3 state `script:INDOPAK`, `placePage 5`, `placeOffset 915`,
    added today's night counts (2 pages/19 ayat), completed-set/plan untouched.
  * Al-Kahf: opened `Page 5 of 12` / `7 pages left` (page 297 top, offset reset
    from 501 to 0), Indo-Pak text/medallions rendered.
  * Screen check: 30sp Indo-Pak (page 3 and Al-Kahf) and 44sp Al-Kahf rendered
    with correct joining, medallions and no visible clipping/overlap; Display
    sheet portrait shows Script + lone KFGQPC font row, Uthmani shows 3 font
    rows. In landscape the sheet initially scrolled Done off-screen; fixed by
    pinning the Display/Done header above the scrollable body, rebuilt and
    rechecked on device (Done stayed fixed while body scrolled to Arabic font
    row). Rotated back to portrait.
  * Phone state was restored byte-for-byte to the pre-test v2 backup after
    checks (app reopened Home `Juz 1, page 3 of 21`), so no test counts/places
    remain. Full dark-room visual acceptance (20sp, dimmer extremes, long fling/
    process death, locking defaults) still open for the user/next pass.

Implementation completed (2026-12-15, ADR 0006):
- Rebuilt theme/tokens to the graphite/ivory/celadon palette and readable
type scale; added shared accessible components, icons, labels and pressed
states.
- Rebuilt navigation: Home Continue card + bordered rows + Friday card;
Choose Juz opens directly in the reader; Progress sections and plan options;
Credits back to Progress; deleted Summary and Preview flow. Reader Home and
system back return directly Home.
- Rebuilt reader as continuous vertical `LazyColumn` with natural text reflow
(no pre-broken display lines), saved character-offset restore, scroll-based
page completion/ayat counting, Juz/page footer, Khatm complete + new cycle,
Al-Kahf track reuse and calm end state. No taps zones/carets/Preview.
- Rebuilt Display bottom sheet: relative brightness (reads system brightness,
100% = system, slider 10-100%, never brighter, restores on exit), text size
stepper + slider, selectable Noto Naskh / Amiri Quran / Scheherazade New,
Done/back/scrim close. Position anchor preserved across size/font changes.
- Updated domain (ReadingEngine, simplified AlKahfEngine, natural PageText,
schema v2 codec with v1 migration), rewrote JVM tests (24 passing), added
font licences/checksums/manifest entries, updated tools and validation.
- `./gradlew --no-daemon testDebugUnitTest assembleDebug` green; APK at
`app/build/outputs/apk/debug/app-debug.apk`; aapt2 permissions show no
INTERNET; `python3 tools/validate_quran_assets.py` passes.

Open for next session — priority order:
1. **Uthmani crispness (separate pass):** add `UthmanicHafs1Ver18.ttf`
   (KFGQPC EULA + KFGQPC credit; QF credit if from QF CDN), this time as the
   Uthmani default/option alongside the existing 3 OFL fonts (font list for
   Uthmani), test with Tanzil Uthmani, and tune Uthmani typography
   (justified/fitted lines, tighter leading, brighter ink) toward quran.com.
   Do not ship QPC V2 page glyphs offline yet. Validate new font sha/licence
   and update Credits/docs; keep script filtering coherent.
2. **Long-swipe protection while reading mode is on:** keep short swipes
   perfect; reject sudden long swipes/flings with a brief notice; no rejection
   or nagging when reading mode is off. Threshold/copy TBD.
3. **Device pass (TECNO) — remaining dark-room checks open:** verified on the
   TECNO: v2->v3 upgrade opened Indo-Pak page 3 preserving plan/nights/
   completed set; script switch to Uthmani persisted v3 with offsets reset and
   back; scrolling credited pages 3-4 and saved page 5; Al-Kahf opened page 297
   top at Page 5 of 12; 30sp/44sp rendered cleanly with medallions; Display
   sheet portrait/landscape (pinned Display/Done header after landscape fix).
   Still to check in real dark-room use: 20sp minimum, Dimmer at ~10% and
   restore across system brightness, long fling/scroll and process-death
   restore, TalkBack/48dp if desired, and locking final defaults (2.05
   line-height/30sp/KFGQPC) after user comfort feedback. Emulators cs30/cs35
   only give black screenshots; TECNO is used for visual checks.
4. Witr/Duas stay blocked on verified Arabic text. Launcher icon finalized
   (Concept 3) and moved to `docs/brand/`, mipmaps replaced. Repo remote exists
   (`hammer1900/shabgah`, public, `main`); licence, release channels and signing
   remain open; no tag, release key or store submission made.
- **Home life pass + reader chrome — DONE 2026-12-16** via Impeccable (see
  decision log above): new title-page Home with verified basmalah, Arabic
  surah title, progress line and icon rows; reader top bar lowered; Al-Kahf
  label moved to footer; footer names current surah(s); Continue card no longer
  repeats page counts.

## Decision log — 2026-12-16 (Home 01 implemented + reader items grilled/decided/built)

**Home handoff implemented** per `docs/design/home-variants/HANDOFF.md`:
- `ShabgahTheme.kt` adds `ActionSurface #3E6558`, `ActionSurfacePressed
  #325248`, `OnActionSecondary #D9EDE6`, `ActionTrack #2A4A40`,
  `BorderStrongTint #55746A`, `BorderSubtleTint #24332F`, `IconTint #8AA79D`,
  `ArrowTint #7F9E94`; base tokens unchanged.
- `Icons.kt` replaces the heavy chevron with `ThinArrowIcon` (16×8.7dp ink in
  20dp box, 1.5dp round stroke); used on Home Continue/rows/Friday and shared
  `RowAction`; `Pressable` defaults to centered content; Progress `Sources &
  credits` is centered and uses the thin arrow.
- `HomeScreen.kt` rebuilt to 01 Quiet Index refined: 32dp visible Concept 3
  mark in 44dp slot, Literata wordmark, verified basmalah 34sp, 312×160dp
  celadon chapter-opener Continue card (stacked 188dp+ when `Begin Juz 1` or
  measured title collides, 36sp Arabic surah title, inline arrow, animated
  3dp progress line 200ms/reduced-motion aware), one composed 24dp-grid index
  group (three 64dp centered rows, inset dividers, pressed `#232A2C`), Friday
  Al-Kahf card, fixed spacious/compact rhythm with one vertical scroll column
  (no `SpaceBetween`); rows remain data-list ready for a future 4th row.
- No Reader/model/schema/counting/navigation change from Home pass; no commits.

**Reader feedback items — grills reconciled and decided (ADR 0008):** Qwen and
DeepSeek reports checked against the repo. Kept: continuous scroll in both
modes (no verse-by-verse), velocity/distance gate never counts, settlement
gating for rejected gestures, canonical surah/ayah end mark not raw offsets,
fixed status slot with live region, no UI text injected into verified Quran
text (segment split for mid-page Juz), accessibility custom action, schema v4
migration; overruled: fling-suppression-only (distance rejection still needed
for the user's "long swipe rejected"), footer-only Juz cue (user rejected as
too unclear), second editable bookmark semantics. Thresholds 30% viewport /
1000dp/s and 2.5s notice remain provisional for TECNO feel. New ADR 0008.

Implemented in `ReaderTypes.kt` (`ReadingTrack`, `EndMark`, v4 fields),
`ReadingEngine.kt` (setReadingMode/setEndMark/clearEndMark/consumeEndMark,
jumpTo/new cycle clearing), `StateCodec.kt` (v4 encode/decode, v3 offsets kept,
invalid track/page corrupt), `PageText.kt` (marker spans + textStart),
`JuzPages.kt` (`midPageStarts`, `juzAtPageTop`), `ReadingGesturePolicy.kt`
(pure thresholds), `ReaderScreen.kt` (Reading mode observer + NoFlingBehavior,
settlement gating, status slot, Display row + caption, long-press hit-testing
with marker bounding boxes, marker highlight, split-page Juz dividers, page
layout stack offset mapping, end mark restore/consume), `HomeScreen` etc.
Verified: `./gradlew --no-daemon testDebugUnitTest` green (44 tests),
`assembleDebug` green, no INTERNET permission; emulator cs35 API35 UI-tree
smoke (screenshots black historically) confirmed fresh Home 01 (mark, basmalah,
stacked first-run card, index rows), Continue opens Indo-Pak page 1 with Juz 1
divider, Display sheet shows Reading mode row/caption Off, toggling On +
Done + fast long swipe showed `Long swipe ignored` and stayed on page 1,
short drag moved text; Choose Juz 4 opened page 62 with `Juz 4` divider
mid-page between two text segments and footer `Page 1 of 20` (emulator data
cleared, no user phone state touched). TECNO dark-room visual/feel pass not
run (no TECNO attached). Docs updated: ADR 0008, design.md, GLOSSARY.md,
state.md, AGENTS.md.

## User feedback log — 2026-12-16 (wrap-up; problems recorded, solutions next thread)

User reaction after the dual-script/on-device pass: **"a MASSIVE step up from
the app we had yesterday."** Remaining complaints recorded here as problems
only; solutions are for the new thread:

- **Home / landing page — RESOLVED 2026-12-16:** redesigned as a quiet title
  page (brand mark, Literata wordmark, verified basmalah in the active mushaf
  font, hero Continue card with surah name/Arabic title/Juz progress line,
  outline-icon rows, Friday Arabic title); no longer feels like empty boxes.
- **Reader top bar — RESOLVED 2026-12-16:** `Home`/`Display` now sit below the
  display cutout plus 14dp top inset; readable and reachable.
- **Home Continue card repeats the reader's immediate info — RESOLVED
  2026-12-16:** card now shows only the current surah identity, Arabic title
  (single-surah pages) and a quiet Juz progress line; page-in-Juz counts and
  pages-left were removed.
- **Reader footer lacks surah name(s) — RESOLVED 2026-12-16:** main footer
  names current surah(s) above `Juz N` / `Page X of Y` / `N pages left`.
- **`Al-Kahf` label beside Display looks odd — RESOLVED 2026-12-16:**
  removed from top bar; footer shows `Page X of 12` / `Al-Kahf` / `N pages
  left`.

## User feedback log — 2026-12-16 (earlier; partially implemented)

User feedback after trying the rebuilt ADR 0006 app:

- **Arabic font rendering feedback — IMPLEMENTED 2026-12-16 (ADR 0007).**
  User reported Arabic looking disconnected/weird across all three fonts.
  Diagnosis: not a shaping/asset/composition bug; emulator captures on
  API30/API35 confirmed correct connected shaping, valid word-boundary wrapping
  and intact Quranic marks. User compared screenshots with Ahsan ul Bayan,
  which uses Indo-Pak encoding + AlQalam-style font, while ours used Tanzil
  Uthmani encoding (`ٱ`, `ـٰ`, extra marks) + Noto/Amiri/Scheherazade. User
  also pointed to quran.com Uthmani, which is crisp because it uses QPC V2
  precomposed per-page glyph fonts + fixed justified lines + UthmanicHafs.
  Decision: default to Indo-Pak and also offer Uthmani, like quran.com; improve
  Uthmani with KFGQPC Uthmanic Hafs Unicode font and tighter styling; defer
  QPC V2 offline glyphs due licence/data/size blockers. **Done:** Indo-Pak
  default + script switch + Quranpedia/KFGQPC Nastaleeq sources/schema v3
  per ADR 0007; Uthmani crispness remains next pass; TECNO visual acceptance
  pending.
- **Home screen feels soulless/miserable — RESOLVED 2026-12-16.** Redesigned
  Home title page while keeping it calm and uncluttered (see decision log).
- **Accidental long-swipe protection — RESOLVED 2026-12-16 (ADR 0008):
  IMPLEMENTED.** Short drags work; while reading mode is on, sudden long
  swipes/flings beyond 30% viewport height or 1000 dp/s are rolled back to the
  swipe start with the quiet fixed-slot notice `Long swipe ignored`; no
  inertial fling; off = native drag/fling with no rejection or notices.
  Thresholds provisional until TECNO feel check.

## User feedback log — 2026-12-16 (new items logged for later; implemented 2026-12-16 per ADR 0008)

User asked for these to be logged for now; after grilling they were implemented
same day (details in ADR 0008 and decision log above).

- **Juz boundary has no clear visual cue — RESOLVED 2026-12-16 (ADR 0008):
  IMPLEMENTED.** Static in-flow `Juz N` hairline divider at each Juz start;
  26 page-top starts plus four mid-page split boundaries (p62/p121/p201/p502)
  at exact ayah edges without editing Quran text/offsets; footer stays quiet.
- **Reading mode toggle — RESOLVED 2026-12-16 (ADR 0008): IMPLEMENTED.**
  Persisted global On/Off row first in Display sheet with caption; default
  Off; applies to both Quran and Al-Kahf tracks.
- **Reading mode touch restrictions — RESOLVED 2026-12-16 (ADR 0008):
  IMPLEMENTED.** Kept continuous scroll (rejected verse-by-verse navigation).
  On = one-finger drag/tap + ayah-marker long-press, no inertial fling, extra
  pointers ignored, long swipes/flings rolled back with notice, system/back/
  accessibility untouched; Off = everything as before, no rejection/nagging.
- **End-of-reading marker + auto-continue at that verse — RESOLVED 2026-12-16
  (ADR 0008): IMPLEMENTED.** Long-press an ayah marker snaps to nearest marker
  (bounding-box tolerance + slop cancel), highlights it accent/weight/underline
  with status `Ends here · <Surah> <ayah>`, sets reading mode Off and credits
  nothing; Continue opens that exact ayah start in active script and consumes
  the mark into the saved position. Long-press same marker clears; Choose
  Juz/new cycle clear; script switch re-resolves canonical surah/ayah; accessible
  custom action `Mark ending ayah`; thresholds/copy pending TECNO check.


## User feedback log — 2026-12-16 (Home 01 + ADR 0008 APK on-device check; RESOLVED 2026-12-17 per ADR 0009)

User reaction: **"The application feels almost perfect"** — four problems
logged for the next thread; all four were grilled and implemented 2026-12-17.

- **Screen transitions feel abrupt — RESOLVED 2026-12-17 (ADR 0009).**
  200ms opacity-only destination crossfade, instant when animator scale is 0;
  activity-owned immersive bars held through reader exit fade and keep-awake
  extended to Witr; no in-reader scroll/sheet transitions.
- **Reading mode toggle is in the wrong place — RESOLVED 2026-12-17 (ADR
  0009).** Moved to the reader top bar between `Home` and `Display` as a 48dp
  `Reading mode` toggle with explicit `On`/`Off` text and Switch semantics
  (quiet neutral styling, celadon accent only as secondary selection cue); wraps
  to a second centred row on narrow/large-font layouts. Display sheet keeps
  only the reworded caption. Reading mode applies to the two reader tracks
  only; Witr always uses native scroll.
- **End-of-reading mark works while reading mode is Off — RESOLVED 2026-12-17
  (ADR 0009).** Creating/moving/clearing requires Reading mode On in UI
  (long-press pointer + accessible custom action only On) and engine
  (`ReadingEngine.setEndMark` no-op when Off). Existing mark stays visible,
  resumable and consumable while Off; setting a mark still auto-turns mode Off;
  toggling Off never clears the mark; to clear/move, turn mode On with the
  top-bar toggle and long-press the marker again. Choose Juz/new cycle keep
  clearing.
- **Long-swipe rejection slightly too aggressive — RESOLVED 2026-12-17 (ADR
  0009; provisional value).** Distance-only rule: reject when max drag exceeds
  45% of viewport height (exact boundary accepted); velocity gate/constant
  removed. No-fling, rollback, `Long swipe ignored` fixed status slot/live
  region/2.5s and save gating unchanged. Re-test on TECNO and record final
  value.

## User feedback log — 2026-12-17 (dimmer, Witr, Al-Kahf start; RESOLVED 2026-12-17 per ADR 0009)

User was reading at night with adaptive brightness at its minimum and added
three items; all three were grilled with the four above and implemented
2026-12-17.

- **Dimmer confusing/backwards under adaptive brightness — RESOLVED 2026-12-17
  (ADR 0009).** Root cause: snapshot of `Settings.System.SCREEN_BRIGHTNESS` +
  absolute window `screenBrightness` below 100% vs follow-system at 100%.
  Replaced with draw-only pure-black overlay over reader content, below the
  Display sheet/scrim: 100% = transparent, 10% = 90% black, pointer/semantics
  pass-through, draw-phase state read, no window/system brightness changes,
  follows live adaptive/system brightness at 100%, only darkens, resets on
  leaving reader (not persisted). Contract/design docs amended; pure mapping
  (`DimmerPolicy`) JVM-tested. On LCD panels backlight floor remains (content
  dims, not backlight) — accepted limitation, TECNO dark-room check pending.
  Dimmer stays reader-scoped; Witr/Home use normal phone brightness.
- **Witr Qunoot supplied and implemented — RESOLVED 2026-12-17 (ADR 0009).**
  User supplied exact Arabic text and confirmed online resources/no OCR needed
  (reference scan includes Urdu column; not committed to public repo; sha256
  `90237bf5…` recorded). `WitrText.QUNOOT` stores the codepoint-exact Arabic;
  Home fourth row `Witr` (neutral page outline) opens `Witr Qunoot` screen
  (title + Arabic + back), active mushaf font + global text size, RTL, top
  scroll, stays awake, no Display/dimmer/reading-mode guard, no translation/
  transliteration/source lines. Duas index deferred; Home-only entry amends
  README/ADR 0001 "one tap from reader" wording. Tests assert exact codepoints
  and rendering presence via constant; TECNO glyph coverage check pending.
- **Al-Kahf starts in a weird place — RESOLVED 2026-12-17 (ADR 0009).** Al-Kahf
  track page 293 now opens with verified page-1 basmalah centered opener +
  composed text from 18:1 (`alKahfPageOpening`); Al-Isra tail/inline basmalah
  excluded from Al-Kahf track view only; main track page 293 unchanged.
  Persisted offsets remain full-page UTF-16 offsets; reads clamp below clipStart
  (no schema bump); script switch 293 -> opener, other pages -> top; Al-Kahf
  end marks in 17:xxx normalize to 18:1 on decode. Page 293 still page 1 of 12;
  page 304 pure Al-Kahf; Juz 16 divider page 302 preserved. Tests cover both
  scripts, opening, markers, normalization; TECNO visual check pending.

## Decision log — 2026-12-17 (seven feedback items grilled + implemented per ADR 0009)

**Grills.** Two web grills were run at the user's request with the same
self-contained brief: Qwen (domain/UX/scope) and DeepSeek (build/Android
mechanics). Both were reconciled against the repo rather than trusted blindly.
Key accepted hits: overlay Dimmer must not claim to dim LCD backlight;
overlay belongs below Display sheet/scrim so the slider stays usable; reader
bars/keep-awake must be activity-owned to avoid overlapping reader dispose/
restore during crossfade; reduced-motion via animator scale free; Al-Kahf
offsets keep full-page coordinates and clamp at read time (no schema
bump/re-base); Al-Kahf opener abstraction must cover all offset-to-scroll
paths and Juz 16/page 304 invariants; end-mark engine guard + On-only pointer
and accessibility action; keep Display caption teaching the gated gesture;
distance-only swipe rule (velocity redundant with no-fling); Witr as RTL
codepoint-exact domain constant in active font; Home 4-row/Friday fit check;
source scan not committed to public repo; ADR amendments land with code; doc
wording about script switch corrected (keeps current page, zeros offsets).
**Decisions overruled / deferred with reason:** Qwen's schema v5 offset
re-base rejected in favour of DeepSeek's read-time clamp (no migration, no
corruption-on-double-run risk); Qwen's clear-mark-while-Off allowance rejected
to honour user's strict On-only gate (top-bar toggle is one tap with marker
still on screen); Qwen's keep-TalkBack-action-with-explanation rejected to
honour the logged "custom action On only" + DeepSeek removal (caption plus
visible toggle state guides discovery); Qwen/DeepSeek extension of dimmer onto
Witr rejected to keep dimmer reader-scoped per ADR 0006 (no controls on Witr;
Home also full brightness); Qwen's reworded "script switch lands on opener"
corrected to keep current page/zero offsets; F-Droid licence review recorded
as open but not a release decision now; no instrumentation test suite — pure
policy functions JVM-tested plus a short manual TECNO checklist.

**Implemented files.** `MotionPolicy.kt`, `DimmerPolicy.kt`, `WitrText.kt`,
`AlKahfPageOpening.kt`; `ReadingGesturePolicy.kt` (45% distance-only);
`AlKahfEngine.normalizeEndMark`; `ReadingEngine.setEndMark` On guard;
`StateCodec` decode normalization; `MainActivity.kt` (Safe screen restore,
Crossfade 200ms, activity-level bars/keep-awake incl. Witr, WITR route);
`HomeScreen.kt` + `Icons.kt` (`PageIcon`, 4th `Witr` row, 4-row rhythm);
`WitrScreen.kt`; `ReaderScreen.kt` (top-bar toggle/wrap, Display sheet toggle
removed/caption reworded, overlay dimmer below sheet, no window brightness,
Al-Kahf clip opener + offset mapping, On-gated mark/hit/action, distance-only
gesture, script-opener/restore clamp); tests updated/added (`PoliciesTest`,
`PageAssetTest` Al-Kahf both scripts, `StateCodecTest` normalization,
`ReadingEngineTest` gate, `PageTextTest` gesture boundary). Docs amended: ADR
0001/0006/0007/0008 + **ADR 0009**, `design.md`, `GLOSSARY.md`, `README.md`,
`AGENTS.md`, this state. Schema stays v4; no permissions/network added; no
reference scan committed.

## User feedback log — 2026-12-17 (later; end-mark persistence / Continue / Reading mode On styling — RESOLVED 2026-12-18 per ADR 0010)

**Intended behaviour (user's words):** the user ends his reading session by
putting a marker on the verse end — and that's it. When he hits Continue next
time, he lands on the same spot where he left off.

- **Marker disappears; should persist until replaced — RESOLVED 2026-12-18
  (ADR 0010).** `endMark` is reused as a persistent resume mark (`Starts here
  · <Surah> <ayah>`); Continue never consumes it; visible in both Reading mode
  On and Off wherever the marked ayah renders (accent + SemiBold + underline).
  Clears only on new mark, explicit clear while On, or new khatm cycle.
- **Continue follows non-Reading-mode scrolling — RESOLVED 2026-12-18
  (ADR 0010).** Continue prefers the active track's mark over saved place,
  opens the marked ayah start in the active script, writes place there, and
  keeps the mark; casual scrolling only updates place and never moves
  Continue while the mark exists. Home card resolves the same target. An
  Al-Kahf mark never hijacks main Continue. Explicit clear falls back to the
  mark's page. Choose Juz/script switch/Continue update keep the mark.
- **Reading mode On indicator is a loud filled rectangle — RESOLVED
  2026-12-18 (ADR 0010).** Removed the full-button accent fill/border; quiet
  row with label, 6dp dot and explicit `On`/`Off` text; pressed state only
  uses shared pressed fill; Switch semantics and 48dp target retained.

## User feedback log — 2026-12-18 (owner additions: credits removal + feedback mailto — RESOLVED 2026-12-18 per ADR 0010)

- **Remove rich credits from app UI, keep in repo only — PARTIALLY ACCEPTED
  (ADR 0010).** Rich `Sources & credits` screen/prose removed; minimal
  `Licences` screen kept in Progress because Tanzil terms require source
  indicated with a link to tanzil.net and copyright notice reproduced, and
  the KFGQPC EULA must accompany the unmodified font; repo docs + bundled
  `assets/licenses/` remain canonical for full texts/checksums.
- **In-app feedback via mailto without visible email — RESOLVED 2026-12-18
  (ADR 0010).** Progress `Send feedback` row launches `ACTION_SENDTO`
  `mailto:` with fixed subject `Shabgah feedback`; address is only in
  `FeedbackMail.kt` and never appears in labels, dialogs, notices,
  accessibility or logs; no mail app shows `No email app found`; no body or
  device data; no INTERNET permission.

## Decision log — 2026-12-18 (persistent mark, quiet toggle, minimal licences, feedback mailto)

**Grills.** Qwen (domain/UX/scope) and DeepSeek (build/Android mechanics)
attacked the combined brief for the three 2026-12-17 open items plus the
owner's credits/feedback additions, then were reconciled against repo code and
licence files. Accepted: reuse v4 `endMark` with no schema migration; Continue
resolves mark first, writes place to mark target, never clears; mark visible
in both modes; mark = resume/start ayah (`Starts here`); explicit clear
fallback to marked page; keep auto-off and On-gating; no new permission;
`ACTION_SENDTO` mailto with `ActivityNotFoundException` generic notice;
address isolated in one helper with static audit; remove rich Credits but keep
minimal required licence notice (Tanzil requires source + tanzil.net link;
KFGQPC EULA accompanies font); quiet toggle without filled block.
**Overruled:** per-track marks/schema v5 (Qwen #5) because the user described
one mark and singular v4 field works track-scoped; repo-only credits (licence
conflict); renaming/removing `endMark` or bumping schema (no new persisted
field).
**Implemented files:** `ReadingEngine.kt` (`setEndMark` persistent/normalize/
fallback, `resumeAtEndMark`, `jumpTo` keeps mark), `ReadingTypes.kt` comment,
`FeedbackMail.kt`; `ReaderScreen.kt` (derived active mark visible both modes,
`Starts here`, resume keeps mark, quiet ReadingModeToggle with dot, custom
action `Mark resume ayah`); `HomeScreen.kt` (Continue card resolves main mark
target); `ProgressScreen.kt` (`Send feedback` + `Licences`, mailto intent +
fallback); `LicencesScreen.kt` (replaces deleted `CreditsScreen.kt`);
`MainActivity.kt` (LICENCES route, Choose Juz no longer clears mark);
tests `ReadingEngineTest` updated + `FeedbackMailTest` added; docs ADR 0010,
0008/0009 amendment notes, `design.md`, `GLOSSARY.md`, `README.md`,
`AGENTS.md`, this state.
**Verified:** `./gradlew --no-daemon testDebugUnitTest assembleDebug` green
(52 JVM tests), APK permissions unchanged (no INTERNET); static test asserts
address only in `FeedbackMail.kt`; schema stays v4.


## Decision log — 2026-12-18 (hands-on contextual tour per ADR 0011)

**Grills.** Qwen (domain/UX/scope) and DeepSeek (build/Android mechanics)
attacked the hands-on tutorial brief. Accepted: no cold-start auto tour and
no persistent hints/caption changes (owner rejected clutter); trigger only on
first Reading mode On in main reader; existing installs treated seen; four
short cards with Next/Skip always; Back = Skip; mark in step 2 auto-advances
to step 3; practice-only state with no persisted tutorial changes; separate
DataStore seen flag set at start; TalkBack/manual gate; no new permissions/
deps. Overruled/deferred: cold-start intro; kept real demo mark; per-track
tour; TalkBack focus-trap hiding outside cutout (manual check remains);
replay snapshot journal unnecessary because tutorial state is never persisted.
**Implemented files:** `domain/TourPolicy.kt`, `ui/TourOverlay.kt`,
`data/ShabgahRepository.kt` (`tourSeen`, `markTourSeen`, `tour_seen_v1`),
`reader/ReaderScreen.kt` (in-memory practice state, snapshot restore, overlay/
anchors, auto-advance on mark, Back=Skip), `MainActivity.kt`,
`ui/ProgressScreen.kt` (`How to use` row); `domain/TourPolicyTest.kt`;
docs ADR 0011. Verified `testDebugUnitTest assembleRelease` green (54 tests),
signed release verified; emulator u33 smoke (fresh tour, steps 1-4, Done
restored mode Off/page 1, second On did not reopen).


## User feedback log — 2026-12-18 (late; after fresh tour install — LOGGED FOR NEXT UPDATE)

- **Tutorial discoverability on existing installs — FIXED/CLARIFIED:** owner
  installed over existing 12-15 debug data and only saw `How to use` inside
  Progress; fresh install + first main-reader Reading mode On does show the
  tour. Reproduced on the TECNO with cleared data: fresh install -> Continue ->
  Reading mode On showed step 1. (Owner remains critical of hidden Progress
  entry; see design review item 15.)
- **Basmalah inline at surah openings — OPEN, item 14.** Owner: "basmalah is
  never on the same line as the rest of surah... and it's not even considered
  inside the numbering mostly". Recorded for next update; requires grills
  before fixing; do not ship as-is. Not introduced by the tour.
- **Progress tab as dumping ground — OPEN, item 15.** Owner: dumping every
  utility into Progress is absurd; ask 3 design skills next session how to
  place utilities without breaking calm UI. Recorded for next session.

## Decision log — 2026-12-18 (wrap-up; no new feature code)

- End-of-day wrap-up after owner review on TECNO: tutorial is implemented and
  verified on emulator + phone fresh-install step 1; signing key generated and
  conditional signing config added (owner approval); release APK 0.1.0/
  versionCode 1 built and verified (54 JVM tests, no INTERNET).
- **Orion submission is held** until (a) basmalah surah-opening rendering is
  fixed next update after Qwen + DeepSeek grills, and (b) TECNO manual/talkback
  checks and owner go-ahead. No commits/pushes/tags/releases/submissions made
  today; working tree remains uncommitted.
- Next session: (1) basmalah opener design grills and fix (open item 14);
  (2) three design-skill review of Progress/utility placement (open item 15);
  (3) TECNO manual checklist (tour gestures/restore/TalkBack, reading-comfort,
  Al-Kahf, Witr, etc.). Phone currently holds the latest **debug** build with
  cleared data from the tour demonstration, not the signed release.

## Decision log — 2026-12-19 (Progress overload design exploration; open item 15)

**Input:** owner asked to use the design skills and a design MCP to produce
screen variants for the overloaded Progress tab (open item 15), and separately
asked why there are visible gaps between ayat to include in the upcoming
basmalah fix (open item 14).

**Design skills applied (no app code changed):**
- `impeccable` `context` (PRODUCT.md; native Android reference) — Operate mode:
  hierarchy through spacing/type, one dominant fact, extras on deliberately
  opened surfaces, 48 dp targets / 8 dp gaps, visible labels.
- `ui-ux-pro-max` — `--design-system` returned a generic landing "Hero +
  Testimonials + CTA" pattern; rejected as irrelevant and not persisted.
  Platform UX checklist kept (touch targets, safe areas, visible labels,
  pressed states, no overflow).
- `design-system` — token discipline kept: no new colours/tokens; Progress
  typography returned to the documented scale (28/34 title, 32/38 hero,
  16/24 body, 14/20 meta, 13/18 section label, 400/600 weights), 12 dp card
  radius, 24 dp margins. No new theme/colour tokens were added.

**Produced with FigCraft MCP (headless):**
`docs/design/progress-variants/` with `README.md`, `contact-sheet.png`
(2400×1660), 8 exported artboard PNGs, and editable
`shabgah-progress-variants.figcraft` (working copy also at
`~/Documents/ArtCraft/Agents/FigCraft/shabgah-progress-variants.figcraft`).
Fonts loaded into the session from `app/src/main/res/font/`: Literata,
Source Sans 3, KFGQPC Nastaleeq. Artboards are full scroll columns at 1080 px
wide (phone viewport is 1080×2460); heights 2460–3645 px.

- **00 Current Progress** (1080×3645) — faithful baseline reproduction of the
  overloaded screen (four stat blocks + three bordered utility rows).
- **01 Quiet Ledger** (1080×2772 + About detail 1080×2460) — **proposed
  recommendation.** Tightened single column at token scale; Tonight meta
  collapsed to one line; three utility rows become one quiet TextSecondary
  `About Shabgah` row (48 dp target) opening a new `About Shabgah` detail:
  `Offline Quran reader · version 0.1.0` meta + one Home-style index group
  with `How to use`, `Send feedback`, `Licences`. Four-destination model
  preserved (detail from Progress). Extra tap for utilities; new detail route.
- **02 Night Report** (1080×2706 + Home five-row 1080×2460) — Progress ends
  after Khatm plan with no utility tail; utilities move to a fifth `About`
  row (info icon) in Home's index group, with 56 dp rows to fit tall screens
  (5×168 px, header top ~47 dp, bottom ~59 dp). About detail is shared (back
  returns Home when opened there). Cost: approved Home changes to 5 rows.
- **03 Khatm First** (1080×2652) — plan-led hierarchy: Literata
  `Night 12 of 30` headline + 3 dp accent cycle line (`69 of 604` = 11.4%)
  + new meta line `69 of 604 pages · 535 left`, pace/projection then plan
  options; Tonight compact (`8 pages · 62 ayat`); Completed Juz; Last 7
  nights. Labelled `About` top-bar action opens the shared About detail.
  Cost: new derived copy/field for cycle done count; top-bar utility action.
- **04 Quiet Sheet** (1080×2604 + sheet state 1080×2460) — two group headings
  `Tonight` (with Last 7 nights directly beneath) and `Khatm` (plan +
  Completed Juz); one 56 dp bordered `About & help` row (info icon) opens a
  standard bottom sheet (SurfaceRaised `#1E2224`, 24 dp top radius, 84% black
  scrim, title + `Done`, three 64 dp rows with icons/arrows). Cost: second
  sheet style; one bordered row remains; heading `Khatm plan` shortened.

**Copy/state:** canonical sample night used exactly (8 pages, 62 ayat,
`Juz 4, page 9 of 20`, Completed Juz 1–3, 30 nights / Night 12 of 30 / 30
pages a night / mid-March 2027, Last 7 nights 8,6,7,0,9,5,7 average 6).
Home five-row reuses the approved verified basmalah and `النساء` title
unchanged. No Arabic invented/edited.

**Status after owner review (same day):** owner chose **01 Quiet Ledger for
Progress** but requires **`About Shabgah` on Home**, not under Progress
("no one is going to first progress and then about shabgah"). Chosen hybrid
built and exported: `01-quiet-ledger-home-about-progress.png` (Progress pure
report, no utility footer, 1080×2544), `home-five-row-about.png` (Home index
adds 5th `About` row, 56 dp rows, 1080×2460), `about-shabgah-from-home.png`
(back to Home, 1080×2460), overview `chosen-direction.png` (2060×1700). Open
for the grills: 56 dp rows vs 64 dp+scroll, row/detail label `About` vs
`About Shabgah`, version line source, About→Home back routing. No app code
changed; implementation needs Qwen + DeepSeek grills first. Not modified:
`app/src/main/**`, tests, Gradle files, `docs/design.md`, ADRs; no commits/
tags/pushes.

**Ayah-gap answer (open item 14):** in current `composePageText`, each
inserted marker is preceded by a space when needed and stored line slots are
joined with a single space; KFGQPC medallion digits (Indo-Pak) and ornate
brackets (Uthmani) add their own side bearings/glyph widths, so the gaps are
whitespace around the ayah marker, not paragraph spacing. Reader `TextStyle`
has no extra letter/paragraph spacing. Any tightening belongs in the basmalah
fix grills because it affects marker hit-testing/span bounds.

## Decision log — 2026-12-19 (Progress hybrid grills reconciled — ready to implement)

**Grills run.** Qwen (domain/UX/scope) and DeepSeek (Android/build mechanics)
attacked the owner-chosen hybrid brief. Reconciled against the repo; accepted
with fixes:

- **Routing/back (DeepSeek 1-2, 5; Qwen 1-3, 17).** Add `ABOUT` route; make
  back mapping explicit and safe: `ABOUT -> HOME`, `LICENCES -> ABOUT`, other
  eligible screens -> `HOME`; unknown restored `screenName` falls back Home.
  No persisted Licences-origin field; an old/restored `LICENCES` now returns
  About Shabgah (documented acceptable). `LicencesScreen` takes the origin
  back label/callback; back label `About Shabgah` matching system back. About
  back label `Home`, system back Home. `How to use` from About starts main
  reader with `guideRequested = true` exactly as before; reader exit returns
  Home (never About) — record in ADR 0011 amendment. Tour policy/persistence
  unchanged.
- **Version line (DeepSeek 3; Qwen 4).** AGP 8 leaves `buildConfig` off by
  default. Do not enable BuildConfig or hard-code `0.1.0`: read `versionName`
  at runtime from `PackageManager` (handle API 33 `PackageInfoFlags` branch/
  minSdk 26; omit version segment if null/blank) and render
  `Offline Quran reader · version <name>` (14/20sp, TextSecondary). No Gradle
  change.
- **Feedback privacy (DeepSeek 4; Qwen 11).** Move the Intent/Toast launcher
  from Progress to About or a shared helper; `FeedbackMail.kt` remains sole
  holder of the address and builds the mailto URI; no body/version/device
  auto-insertion; fallback exactly `No email app found`; existing static
  `FeedbackMailTest` continues to assert address only in `FeedbackMail.kt`.
- **Home rows & layout (DeepSeek 6-7; Qwen 5-6, 10, 15, 17).** 56 dp is an
  owner-approved amendment to approved Home (still ≥48 dp target); use
  `heightIn(min = 56.dp)` so large font can grow (no fixed clip), 24 dp inner
  horizontal padding, content vertically centered, pressed `#232A2C`; About
  rows use `heightIn(min = 64.dp)`; Last 7 nights non-interactive ledger rows
  use `heightIn(min = 28.dp)`, 16/24sp text (can grow/wrap; no fixed height
  clipping, not clickable). Home remains one verticalScroll column; re-measure
  and tune the existing spacious gap constants for five rows at 360×820 dp
  (`maxHeight >= 700dp && fontScale <= 1.15`): mock rhythm top ~46,
  header→hero 24, hero→index 20, bottom ~47-59 dp; if it still overflows
  tune within existing scale or rely on scroll fallback; Friday card already
  scrolls as today; verify on TECNO/emulator. Keep HomeHeader/basmalah/
  Continue/Friday untouched.
- **Copy & scope (Qwen 8-10, 12-18).** Home row label `About` (no subtitle);
  detail title `About Shabgah`; meta `Offline Quran reader · version 0.1.0`;
  Licences back `About Shabgah`. About: Ground `#000000`, safe insets, one
  verticalScroll column, Literata 28/34 title, 14/20 meta, 18 dp title→meta /
  24 dp meta→group gaps, one index group Surface `#141719`, 1 dp `#55746A`,
  12 dp radius, 24 dp margins, 3 rows 64 dp min, decorative icons 20 dp
  `IconTint #8AA79D`, labels Source Sans 3 16/24 SemiBold `#F1EDE5`, thin
  arrows `ArrowTint #7F9E94`, inset 1 dp `#24332F` dividers, pressed
  `#232A2C`; rollout of icons: InfoIcon on Home `About`, open-book icon for
  `How to use` (same as Choose Juz, acceptable because labels carry meaning),
  EnvelopeIcon for `Send feedback`, page icon for `Licences` (same as Witr,
  decorative). Icons/arrows `contentDescription = null`; whole rows one
  button-focus target with accessible name from label; focus order Home:
  Continue → Choose Juz → Al-Kahf → Progress → Witr → About → Friday card;
  About: back → title/meta → How to use → Send feedback → Licences. About is
  a detail screen from Home (four destinations unchanged), scoped to version
  line + three rows only; no settings creep. Licences stays its own notice
  screen with content unchanged.
- **Progress Quiet Ledger (Qwen 6-7, 16).** Remove `onOpenLicences`/
  `onOpenGuide` params from Progress and unused imports; keep `onHome`/
  `onPersist`. Section label 13/18 SemiBold secondary; Tonight hero Literata
  32/38; meta list joined with ` · ` and no dangling separator:
  `${tonightAyat} ayat · ${placeText}` at 14/20; Completed Juz label + one
  16/24 body `Juz 1 · · Juz 3` (keep existing neutral `None yet` when empty;
  allow wrap for 30 Juz); Khatm plan options unchanged (56 dp, selected
  AccentSoft + 2 dp Accent border + SemiBold), `Night 12 of 30` 16/24
  SemiBold, pace + projection 14/20; rules 1 dp `#2C3134`, section rhythm:
  label→hero 6 dp, hero→meta 4 dp, 20 dp before rule + 18 dp after, plan
  label→options 10 dp, options→status 14 dp, status→meta 4 dp, between metas
  4 dp; Last 7 nights label + 4 dp, `Average 6 pages a night` 14/20, 8 dp then
  7 non-clickable rows `heightIn(min=28.dp)` text 16/24 primary (values right
  aligned), no fixed truncation; zero-pace/zero-night behaviors unchanged;
  bottom padding stays 32 dp; no utilities in Progress. Values/ProgressMath/
  schema untouched.
- **Tooling/tests/release (DeepSeek 11, 14-19; Qwen 12-13, 18).** Reuse
  ScreenHeader/ScreenTitle/Pressable/index-group pattern; no nav library/new
  deps. Add a tiny pure route/back policy seam (e.g. `BackNavigationPolicy`
  with enum/route names, no Android imports) + JVM tests for ABOUT→HOME,
  LICENCES→ABOUT, CHOOSE_JUZ/PROGRESS/WITR→HOME, READER/AL_KAHF no back, and
  unknown restored name→HOME; keep 54 existing tests + FeedbackMail static
  test green. No schema/storage/deps/permissions/Gradle version bump; APK gate
  `./gradlew --no-daemon testDebugUnitTest assembleDebug`, aapt2 no INTERNET.
  Release stays held (open item 14 basmalah fix separate + TECNO manual
  acceptance; no commit/push/tag/submit). Docs to amend in the change:
  ADR 0006 (details About from Home, Licences from About; four destinations
  unchanged), ADR 0010 (utilities now on About Shabgah, Progress report-only),
  ADR 0011 (replay via About `How to use`, reader exits Home), docs/design.md
  (Home 5 rows 56dp min; Progress Quiet Ledger; About detail; Licences back
  About; icon map + 56 vs 64 row-height note; About scope guard),
  README/AGENTS/state.

**Overruled / not adopted:** Qwen's suggestion to omit the Completed Juz
block silently when empty — keep existing neutral `None yet` (already calm,
no nudge; fewer copy changes). Enabling `BuildConfig`/Gradle resValue for the
version — runtime PackageManager read is cheaper and avoids Gradle edits.
Persisting a Licences origin field — no schema change; old/restored LICENCES
always returns About. Remaining manual acceptance for next thread: five-row
Home fit at 360×820 dp / threshold boundary / Friday / landscape / largest
font, About scroll + back + Licences back, process-death restore, TalkBack
order, Send feedback with/without mail app and no address leak, reduced
motion, release hold unchanged. No code changed in the 2026-12-19 design/grill
thread.

## Decision log — 2026-12-19 (Progress Quiet Ledger hybrid implemented)

**Implemented per the owner decision and reconciled Qwen + DeepSeek grills
(no redesign):**
- **Navigation/back:** `AppScreen` moved into pure `ui/BackNavigationPolicy.kt`
  (`restore`, `backTarget`, `handlesSystemBack`, no Android imports) with
  `ABOUT -> HOME`, `LICENCES -> ABOUT`, `CHOOSE_JUZ/PROGRESS/WITR -> HOME`,
  Reader/Al-Kahf handled inside the reader, unknown restored name -> HOME.
  `MainActivity.kt` routes `ABOUT` -> `AboutScreen`, `LICENCES` ->
  `LicencesScreen(backLabel = "About Shabgah")`, removes Progress utility
  callbacks and keeps the 200ms `Crossfade`/motion policy and activity-owned
  immersive bars/keep-awake unchanged. `How to use` from About sets
  `guideRequested = true`, `readerPage = -1` and opens READER; reader exit
  still returns Home.
- **Home:** fifth `About` row after `Witr` with new `InfoIcon` (20dp outline,
  1.7dp round stroke, `IconTint`); index rows now
  `heightIn(min = 56.dp)`, content vertically centred, 24dp horizontal inset,
  same inset dividers/pressed fill/labels/arrows. Spacious five-row rhythm at
  360×820dp: top 46dp, header->hero 24dp, hero->index 20dp, bottom 46dp
  (752dp total inside ~36/32dp safe insets; short/landscape/large-font/Friday
  scroll as one column). HomeHeader/basmalah/Continue/Friday unchanged.
- **About Shabgah:** new `ui/AboutScreen.kt` (Ground, safeDrawingPadding, one
  verticalScroll, 24dp margins, 32dp bottom padding); `ScreenHeader("Home")`,
  `ScreenTitle("About Shabgah")` + 10dp spacer (with ScreenTitle's 8dp padding
  = 18dp title->meta gap), runtime `PackageManager` `versionName` meta line 14/20
  TextSecondary (`Offline Quran reader · version 0.1.0`; API 33
  `PackageInfoFlags` branch + minSdk 26 fallback; null/blank omits version; no
  BuildConfig/hard-code), 24dp meta->group gap; one composed index group
  (Surface, 1dp `#55746A`, 12dp radius, three `heightIn(min = 64.dp)` rows,
  24dp inner padding, inset `#24332F` dividers, 16/24 SemiBold labels, 20dp
  `IconTint` icons, thin `ArrowTint` arrows, pressed `#232A2C`). Rows:
  `How to use` (OpenBookIcon -> tour replay), `Send feedback` (new
  `EnvelopeIcon` -> `ACTION_SENDTO` `FeedbackMail.mailtoUri()`, catch
  `ActivityNotFoundException` -> `No email app found`), `Licences`
  (PageIcon -> LICENCES). Icons/arrows decorative; rows one target with
  accessible names from labels; focus order back -> How to use -> Send
  feedback -> Licences. Scope guard kept (version meta + exactly three rows).
- **Progress Quiet Ledger:** removed `onOpenLicences`/`onOpenGuide`, three
  `RowAction` utility rows and Intent/Uri/Toast/FeedbackMail imports. Kept
  Tonight/Completed Juz/Khatm plan/Last 7 nights values, `ProgressMath` and
  schema untouched. Section labels 13/18 SemiBold TextSecondary; hero
  Literata 32/38; one 14/20 meta `62 ayat · Juz 4, page 9 of 20` (blank parts
  filtered, joins with ` · `); Completed Juz `Juz 1 · Juz 2 · Juz 3` (empty
  keeps neutral `None yet`, wraps for 30 Juz); plan options unchanged 56dp
  selected AccentSoft + 2dp Accent + SemiBold, `Night 12 of 30` 16/24
  SemiBold, pace/projection 14/20 TextSecondary, 4dp between metas; Last 7
  nights `Average 6 pages a night` 14/20, 7 non-clickable
  `heightIn(min = 28.dp)` 16/24 ledger rows with right-aligned values and
  zero-night rows identical; dividers 1dp `#2C3134` with 20dp before / 18dp
  after; 24dp margins, 32dp bottom padding, one verticalScroll; no utility
  footer.
- **Docs:** ADR 0006/0010/0011 amended 2026-12-19; `docs/design.md` updated
  (Home 5 rows/56dp min, Progress Quiet Ledger spec, About Shabgah spec +
  scope guard + icon map, Licences back About, 56 vs 64 row-height note,
  tour replay); `README.md`, `AGENTS.md`, `docs/design/progress-variants/
  README.md` and this state updated. `docs/design/progress-variants/` PNGs
  and `.figcraft` unchanged.

**Verification 2026-12-19:** `./gradlew --no-daemon testDebugUnitTest
assembleDebug` green — **58 JVM tests** (54 existing + 4
`BackNavigationPolicyTest`), including static `FeedbackMailTest`; aapt2
permissions on `app/build/outputs/apk/debug/app-debug.apk` show no INTERNET
(only the framework `DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`). Headless
emulator `u33` (API 33) UI-tree smoke (app data cleared on emulator only):
fresh Home showed five index rows in order (scroll at 360×640dp); About row
(56dp rows) opened `About Shabgah` with runtime meta
`Offline Quran reader · version 0.1.0` and three 64dp rows; `Licences` opened
with back label `About Shabgah` and system back returned About; About system
back returned Home; Progress showed Quiet Ledger with joined meta
`0 ayat · Juz 1, page 1 of 21`, `None yet`, `Average 0 pages a night`, 28dp
zero-night ledger rows and no utility rows after scrolling to the bottom;
`How to use` from About opened the main reader at the saved place and showed
tour step 1 (fresh install), and reader Home returned Home (not About);
`Send feedback` tap from About stayed in About with no address in logcat;
font_scale 2.0 scrolls Home/About with labels wrapped/centred and no crash;
no state on the user's TECNO was touched. Remaining manual/TECNO checks are
listed in open item 15 (five-row Home fit at 360×820dp tall viewport /
threshold / Friday / landscape / largest font, Quiet Ledger and About
clipping/pressed states at 360×820, process-death restore of ABOUT/LICENCES,
Send feedback with/without mail app on TECNO and address absent from
UI/logs, TalkBack focus order, reduced-motion crossfade, keep-awake/immersive
bars). No commit, push, tag, release,
schema/dependency/permission/version change; release remains held on open
item 14 + TECNO manual pass + owner go-ahead.

## Decision log — 2026-12-19 (basmalah surah-opening opener + ayah-gap spacing implemented)

**Grills run (Qwen domain + DeepSeek build) and reconciled against the repo
before code.** The brief proposed frozen logical composition + a presentation
layer, generic openers, Al-Kahf unification, offset mapping and tightened
marker spacing. Accepted fixes: logical text/spans frozen with golden hashes;
deletion-interval minimal mapper (no schema v5, no AnnotatedString/inline
content tricks); exact verified basmalah prefix rule with fail-closed legacy
fallback; opener-anchor restore rule X (offsets inside removed prefixes
restore to opener top, stuck save idempotent at prefix start, Juz headers keep
next-body rule); Continue on surah-opening ayah 1 writes prefix-inclusive
`textStart`; generalized ordered `JuzHeader`/`Opener`/`Body` blocks with
synchronous TextMeasurer heights (no async onTextLayout mapping/credit);
RTL/safe hit-testing via display spans; Al-Kahf clipStart/restore/normalize
preserved and generic opener pipeline replaces special extractor; zero-space
display markers with pre-authorized one-space-after fallback; a11y text =
logical minus prefix with normal marker spaces (opener read verbatim once);
no new copy, Home/Witr/Progress/About untouched, schema v4 hard-locked,
tests/validator/docs updated.

**Repo fact discovered during implementation:** asset `Uthmani` 95:1 and 97:1
carry a verified extra shadda (U+0651) on the first basmalah letter in pinned
Tanzil Uthmani v1.1 (`بِّسْمِ` vs page-1 `بِسْمِ`). Strict byte-identical
page-1 matching would fail-close those two pages. Decision: only extra U+0651
marks are tolerated for prefix detection, and the opener renders the embedded
verified source substring verbatim (never normalizing/altering Quran text).
Validator asserts the same rule; docs/ADR record the verified exception.

**Implemented files:** new `domain/PagePresentation.kt` (SurahOpener,
DisplayMarkerSpan, PresentationBody with logical↔display maps, PageBlock,
PagePresentation, `composePagePresentation`, `buildPagePresentation`,
`pageNeedsBasmalah`, `matchVerifiedBasmalahPrefix`, `buildPresentationBody`);
deleted `domain/AlKahfPageOpening.kt`; `reader/ReaderScreen.kt` (script
basmalah load for both tracks, generic ordered block rendering, premeasured
`MeasuredPageLayout` via TextMeasurer with generation/script guards, display
spans for marker hit/highlight, body `clearAndSetSemantics` a11y text,
logical-offset anchor/save/restore mapping, Al-Kahf clip restore, generic
openers; all old segment/opener special code removed); `tools/
validate_quran_assets.py` (span composition + verified opener census/prefix
checks: 112 openers, 54 page-top/58 mid-page, line0 35/38, 12 multi pages
max3, p502/p582/p293, p1 no opener, surah1/9 none, 27:30 intact); tests
`data/PageAssetTest.kt` updated and new `data/PagePresentationTest.kt`
(7 tests: golden logical hashes; opener census/negatives/p502/p582/p293;
display tightening/offset round-trip/marker spans; opener and Al-Kahf anchors;
fail-closed fallback; synthetic spacing/a11y; mid-Juz/multi-opener ordering).

**Docs updated:** ADR 0007/0006/0009 amendments 2026-12-19; `docs/design.md`
(opener/gap tokens, Al-Kahf main p293 note); `GLOSSARY.md` (Place, Ayah marker
spacing, Basmalah prefix, Surah-opening opener, Al-Kahf track, Reading tour
replay, Progress); `README.md`, `AGENTS.md`, this state.

**Verification 2026-12-19:** `./gradlew --no-daemon testDebugUnitTest
assembleDebug` green — **65 JVM tests**, 0 failures; `python3 tools/
validate_quran_assets.py` OK (logical composed sha256 unchanged: Uthmani
`4bcc2052…`, Indo-Pak `76583161…`; assets byte-identical, schema 2); aapt2
permissions show no INTERNET (only framework receiver permission). Headless
emulator u33 UI-tree smoke: page 1 numbered basmalah stays in body; page 2
shows separate centered opener TextView with body a11y starting at ʾalif-lām-
mīm marker ١; Home→Continue restores scrolled position with opener visible;
Al-Kahf p293 shows opener + 18:1 with no 17:105–111; no crashes. Remaining
manual/TECNO checks: all Arabic faces × 20/30/44sp/narrow width spacing
collision/overflow and fallback if needed, opener wrap/centering, p601–604
three openers, p502/p582 ordering, old v4 offset/mark resume/Continue, script/
font/size switches, tour snapshot restore, reading-mode guard/no-fling,
TalkBack exact-once basmalah + marker spacing, long-press marker boxes, process
death, counts/khatm unaffected. No commit/push/tag/release; release remains
held on manual/TECNO pass + owner go-ahead.

## Decision log — 2026-12-19 (remove `Starts here` status line)

Owner confirmed the long-press resume mark and Continue-prefers-mark behavior stay, but the persistent `Starts here · <Surah> <ayah>` line on every reading screen is redundant clutter. `ReaderScreen.kt` now derives the status slot from transient `statusNotice` only; the active mark still renders as accent + SemiBold + underline on its ayah marker in both Reading mode On/Off, and Continue still prefers it over `place` without consuming it. No schema/behavior change to `ReadingEngine` (`endMark` reuse, On-gating, clear rules unchanged). Docs amended: `docs/design.md`, `GLOSSARY.md`, `AGENTS.md`, `README.md`, `docs/state.md`, ADR 0008/0010.

## Decision log — 2026-12-19 (ayah-marker spacing fallback applied)

On-device inspection showed the zero-space display tightening around ayah markers glued `lastWord + marker + nextWord` into oversized unbreakable tokens, producing broken wrapping and ragged gaps in both scripts; smaller text size could not fix it because the gluing was structural. Applied the pre-authorized fallback uniformly for both scripts in `PagePresentation.buildPresentationBody`: remove whitespace before each marker, preserve the single stored space after it so Android gets a proper break opportunity, logical text/a11y/offsets/schema/assets unchanged. Tests updated; `./gradlew --no-daemon testDebugUnitTest assembleDebug` green (65 tests). Docs amended: `docs/design.md`, `GLOSSARY.md`, `AGENTS.md`, `docs/state.md`, ADR 0006/0007.

## Decision log — 2026-12-19 (tour trigger moved to Continue)

Owner feedback after fresh-install validation: a new user will not know Reading mode is required or that turning it On triggers the tour. Changed trigger: on a fresh unseen install, the first **Continue** tap from Home sets the tour request and opens the main reader directly into the practice tour (practice state still sets Reading mode On in memory and restores the pre-tour snapshot on exit). Reading mode On no longer starts the tour; About `How to use` replay is unchanged. `TourPolicy` now exposes `shouldStartOnContinue`; `ReaderRoute` drops `tourEligible`; tests/docs updated. `./gradlew --no-daemon testDebugUnitTest assembleDebug` green (65 tests).

## User feedback log — 2026-12-21 (footer surah name lags scroll — LOGGED, open item 16)

Owner, reading Al-Ma'idah on device (own words): "I am in on the surah
maida right now their is literal bismillah being shown but at the bottom
i still see An nisa -maida it will continue to show this until the page
count pages...and when finally the page count changed it changed the
surah name as well...it's a bug". Asked for the report to be logged with
the images saved for reference; no fix made in this pass.

- **What the captures show:**
  `docs/bugs/footer-surah-name-lag-2026-12-21/02-page-5-an-nisa-al-maidah-basmalah-opener.jpg`
  — global page 106 (Juz 6, `Page 5 of 19`, `14 pages left`): An-Nisa tail
  only peeking at the top, centered Al-Ma'idah basmalah opener, then
  5:1–5:2 (marker ١ visible); footer `An-Nisa · Al-Ma'idah`.
  `01-page-6-al-maidah-only.jpg` — global page 107 (`Page 6 of 19`,
  `13 pages left`), 5:3–5:4 on screen; footer now `Al-Ma'idah` only,
  changed in the same step as the page counter.
- **Cause (verified in source):** `ReaderFooter` shows
  `SurahPages.namesForPage(visiblePage)` and `visiblePage` is updated
  only from `listState.firstVisibleItemIndex` (whole-page items), so the
  name is page-granular and cannot drop `An-Nisa` mid-page after the
  opener. Full repro, suspected cause and open fix decisions (anchor for
  "current surah", boundary transition, mid-page Juz footer pages
  62/121/201/502, page counter granularity) are in the bug README;
  tracked as open item 16 above. No code, schema or asset change.
- **Comparison case added later 2026-12-21 (owner words):** "here the
  surah name changes from maidah to al an'am in a very good manner i
  meant its not perfect but it's much better than what I saw in nisa
  and ma'aidah". Captures `03-page-8-al-anam-clean-swap.jpg` /
  `04-page-7-al-maidah-anam-opener-lower-half.jpg` saved in the same bug
  folder. Why: Al-An'am starts at the top of page 128 (Al-Ma'idah
  106–127), so `namesForPage` is single-name on both sides and the
  footer swaps cleanly at the page flip; the lag in capture 04 (footer
  still `Al-Ma'idah` / `Page 7 of 21` while the lower half already
  shows the Al-An'am opener + 6:1–2) is the "not perfect" residue.
  The severe case remains the mid-page shared page 106
  (An-Nisa 77–106 → Al-Ma'idah 106–127), where the both-names label
  persists a whole page too long. Fix scoping note added to the bug
  README: repair the mid-page case without regressing the page-top
  swap. Still logged only; no code change.
- **Blank page-seam gaps (asked 2026-12-21, same session):** owner
  noticed the blank space "representing the next page" feels
  inconsistent and asked if it ties to the footer bug. Answer logged
  in the bug README: yes, seams are page changes (36dp fixed blank per
  whole-page item; capture 05 at 6:18|19, p129→130); inconsistency is
  from neighbouring content (openers/dividers/short last lines), not
  varying seam size. Same architecture, separable fix; seam-marker
  decision folded into open item 16. No code change.
- **Reading mode On whenever the user hits Continue in regular life —
  REQUEST LOGGED 2026-12-21 (open item 17, not implemented).** Owner:
  "the reader mode is turned on my default when user hits the continue
  button...I don't know much about the tour side of it...but I want it
  whenever user hits continue in their regular life". Clarification
  recorded for the fix decision: today that On-at-Continue behaviour
  exists only as the one-time fresh-install tour (practice-only,
  in-memory, restored on exit; persisted default is Off, and every
  regular-session capture in this log shows `Reading mode Off`).
  The request is to make it the regular behaviour. Decisions pending
  (persisted vs per-entry, entry scope, tour/mark separation) are in
  open item 17. No code change in this pass.


## Decision log — 2026-12-22 (open item 16: page seams + footer surah name; grills reconciled, implemented)

Owner calls locked before grills: (A) footer surah = single surah of the top
reading line; (B) remove the page-seam blank entirely for seamless flow; (C)
Home Continue card uses the same anchor-based surah name; (D) Juz/Page counters
stay page-based. Qwen (domain/UX/scope) and DeepSeek (build/Android mechanics)
attacked the brief; each hit was checked against repo assets/source.

**Verified from assets (both scripts):** p106 contains An-Nisa 4:176 +
Al-Ma'idah 5:1–2 (mid-page opener); p127 only Al-Ma'idah 5:114–120 and p128
starts Al-An'am 6:1–8 (capture 04 showed p127 tail + p128 top together);
p293 main has 17:105–111 + 18:1–4 and clipped Al-Kahf starts at 18:1; p304 is
pure 18:98–110; p502 45:33–37 + 46:1–5; p582 78:1–30; p596 92:15–21 + 93:1–11
+ 94:1–8; p604 112:1–4 + 113:1–5 + 114:1–6.

**Accepted from grills:** explicit block ownership/clamping (opener owns
lead-in/tail and switches at its top; openerless surah switches at first body
offset; 27:30 never an opener; JuzHeader surah-neutral; trailing/end clamp);
same logical resolver for footer/save/restore/Home; fix p106 expectation
documented (An-Nisa single while its last line is top); page-top opener lead-in
inside opener block keeps p128 simultaneous page/surah swap; surah-vs-counter
and later-Juz mismatches accepted/documented, Juz never derives surah; single
item per page retained; 12dp top breathing as fixed non-scrolling viewport
inset outside items (not scrolling contentPadding), zero item top padding,
remove `topPadPx` everywhere; two-phase restore already exists, re-anchor after
measurement; measured layouts keyed by render key (script/font/textSize/track)
with generation guards and last-single-surah fail-safe; footer frozen during
Reading-mode drag rejection; live update when allowed; logical offsets remain
the truth so no migration; uniform 8/4 opener spacing + 44dp divider's
internal spacing; Home resolves exact main Continue target (endMark.surah
wins; otherwise target place offset via presentation), single-name fallback,
Arabic only when unambiguous, stable single-name/no two-name transient; copy
stays `Surah <Name>`, no separator, counters unchanged; Al-Kahf footer constant
and p293 clip resolver input; no schema/asset/logical-text/count/permission/
serialization changes; tests cover resolver edge cases across both scripts.

**Overruled / refined:** Qwen's "keep preceding surah through JuzHeader" —
JuzHeader resolves to following content so p502 switches to Al-Ahqaf at the
divider top, matching existing `nextContentLogicalOffset` save anchor and
avoiding cross-page state; mid-surah dividers 62/121/201 unchanged. Qwen's
p127 "check whether opener is p127 or p128" — verified from assets, p127 has
only Al-Ma'idah; capture 04 is p127 tail + p128 top. Qwen's Home Kahf label —
Home Continue card labels only the main track target (Friday/Al-Kahf entries
have no surah-name row). Qwen's "keep all namesForPage paths" — data helper
`namesForPage` stays tested, but no UI path joins two names. DeepSeek's
suggestion to publish only on settled fling was narrowed to freeze during
Reading-mode rejected drag while allowing live allowed-scroll updates; no extra
gesture/timing complexity. Page merging / offset-aware Juz counters / seam
markers / p106 majority rule rejected as scope/consistency violations.

**Implemented files:** `domain/PagePresentation.kt` (`DisplayMarkerSpan
.logicalTextStart`, `surahNumberAtOffset`, body/Juz/clip ownership),
`domain/SurahPages.kt` (`numbersForPage`), `reader/ReaderScreen.kt` (seamless
item padding removal, fixed 12dp top inset, unified opener gaps, zero item
top-padding offset/restore helpers, render-keyed layouts, top-line footer
resolver, Home-facing `surahNumberAtOffset` import, page counters/visiblePage
unchanged), `ui/HomeScreen.kt` (target/anchor-based single surah name +
Arabic title with async asset load and calm fallback), `PagePresentationTest.kt`
(2 new tests, 67 total), `README.md` Discord + star-repo Community links;
bug README, ADR 0006 amendment, `docs/design.md`, `AGENTS.md`, this state.
No commits/pushes/tags/releases/submissions made. TECNO visual acceptance for
seamless seams/footer timing remains manual follow-up.

## Decision log — 2026-12-22 (quiet Support ask + five-row About Shabgah; grills reconciled, implemented)

Owner priority order: (1) prayer ask — remember us in their prayers, especially
at Tahajjud, static quiet text with no button; (2) star the repository on
GitHub; (3) send feedback; Discord secondary community link. Tentative layout:
static prayer line under version meta, then five-row index group `How to use`,
`Star on GitHub`, `Send feedback`, `Join Discord`, `Licences`. Qwen
(domain/UX/scope) and DeepSeek (build/Android mechanics) attacked the brief;
each hit was reconciled against the repo (including the earlier `Tahajjud`
copy lock in `docs/design.md` and PRODUCT.md).

**Accepted from grills:** single unconditional prayer sentence with no action
verbs, no GitHub/feedback/Discord mention, no "support" framing, no
tap/button/icon/chevron/close semantics, immutable content; owner's fixed row
order (ranking governs support asks only — `How to use` stays first as
utility, Discord fourth, Licences last); keep `Star on GitHub` and
`Join Discord` labels while forbidding auto-star, star API/state, return
detection, success toasts and auto-join/success claims; distinct quiet outline
external-arrow glyph in the same 20dp box/`ArrowTint` for the two external
rows, internal rows keep `ThinArrowIcon`; direct `ACTION_VIEW` from Compose
Activity `LocalContext`, no `<queries>`, no `resolveActivity` preflight, no
WebView/Custom Tabs/social SDK; catch only `ActivityNotFoundException` and
`SecurityException`, generic `No browser found` Toast via
`applicationContext` (no URL/retry UI); bare canonical URLs only in pure
`domain/SupportLinks.kt`, never in UI/logs/Toasts, matching README Community
links; explicit contract that `ACTION_VIEW` opens an external handler
(browser or installed app), not guaranteed browser-only, with no connectivity
check/dialog/in-app fallback; plain `Column` (no nested scroll/lazy), labels
wrap without `maxLines = 1`; rows stay one button target with visible-label
name; external rows add no in-app destination/back-stack entry; scope guard
restated as version meta + one static prayer ask + exactly five rows, no
settings creep, donations/website/in-app browser/social SDK/network permission
permanently excluded.

**Overruled / refined with reason:** Qwen's conditional prayer wording
("If Shabgah helps your Tahajjud...") — drops the owner's explicit "especially
at Tahajjud" and makes the ask transactional; DeepSeek's unconditional
two-sentence copy adding "star the repository... or send feedback" — duplicates
rows and reads transactional; Qwen's `Discord community` rename and
DeepSeek's `Open GitHub to star` rename — the tentatively chosen labels already
name the user's action and the no-auto-star/no-auto-join contract handles the
risk; DeepSeek's Star-first reorder and Discord-below-group move — breaks the
owner's fixed layout and misreads utility/licence rows as support asks; Qwen's
"single sentence only" vs DeepSeek's "prayer first then optional actions" —
single static ask chosen, actions are the rows; catch-all `runCatching`/
`Exception` rejected (masks real defects); no Robolectric/new test dependency
(URL + audit tests are the JVM boundary; fallback manual check owed). Found
and amended a repo contradiction: `docs/design.md` (and PRODUCT.md) banned
"Tahajjud" in product UI; the approved static prayer ask is now the sole
named exception.

**Implemented files:** new `domain/SupportLinks.kt` (`GITHUB_REPOSITORY`,
`DISCORD_INVITE`, `NO_BROWSER_APP`); `ui/AboutScreen.kt` (static `SUPPORT_ASK`,
8dp/24dp gaps, five-row group, `openExternalLink` + `showNoBrowser`,
`AboutRow.external`); `ui/Icons.kt` (`StarIcon`, `ChatBubbleIcon`,
`ExternalArrowIcon`); new `domain/SupportLinksTest.kt` (5 tests: bare URLs,
no URL in fallback, helper-only URL storage, README match); docs ADR 0010
amendment, `docs/design.md`, `AGENTS.md`, `PRODUCT.md` exception, this state.
No README, schema, asset, count, navigation, dependency or signing changes;
open item 17 untouched.

**Verification:** `./gradlew --no-daemon testDebugUnitTest assembleDebug
assembleRelease` green — **72 JVM tests**, 0 failures; `python3
tools/validate_quran_assets.py` passes unchanged; debug and signed release
APKs have no `INTERNET` permission and the merged manifest has no `<queries>`;
version bumped to **0.2.0 / versionCode 2** (published baseline is 0.1.0 /
versionCode 1); release manifest `allowBackup=false`; local signed release APK
rebuilt (`app-release.apk`, 11,769,585 bytes, SHA-256
`b84b37a1eeab32c0bb10b7650d806dbb09fe585dc99d9ce0e6fa10315e21885c`,
signer cert SHA-256 `773330ea4f1dd451a8e6e0d42f1977ccbedb2bf3042eac4acd5ef51ef6c7822a`;
debug `app-debug.apk` 16,043,139 bytes, SHA-256
`2a269ddbb0209f3c821517b0becbf6410c440fd4039cd093f50877d99ee6acd3`);
released as **v0.2.0** on GitHub 2026-12-22 — release gates, emulator/phone
evidence and remaining manual debt are recorded in the Release gates section
below and `docs/releases/v0.2.0.md`.

## Release gates — 2026-12-22 (v0.2.0; complete, published)

Owner go-ahead given 2026-12-22 ("check things on your end and then ship it")
after installing the build on the physical TECNO and confirming it works
("working perfectly"); owner said phone testing is okay / don't worry about
further phone checks. No separate agent TECNO matrix ran in this gate pass;
phone-only baseline debt (dark-room hardware feel/LCD floor, exhaustive Arabic
faces × 20/30/44sp, OEM gesture/keyboard edge cases) remains listed as before
and no accessibility/Screen-reader claim is made (TalkBack not a gate, owner
decision 2026-12-19).

- **Identity / artifact:** `0.2.0`, versionCode `2`; previous published
  `v0.1.0` / versionCode `1`; signed release `app-release.apk`, 11,769,585
  bytes, SHA-256
  `b84b37a1eeab32c0bb10b7650d806dbb09fe585dc99d9ce0e6fa10315e21885c`; signer
  cert SHA-256
  `773330ea4f1dd451a8e6e0d42f1977ccbedb2bf3042eac4acd5ef51ef6c7822a` (matches
  published v0.1.0 key). GitHub asset name `shabgah-v0.2.0-release.apk` (same
  bytes).
- **Green gate / manifest:** `./gradlew --no-daemon testDebugUnitTest
  assembleDebug assembleRelease` green — **72 JVM tests**, 0 failures;
  `python3 tools/validate_quran_assets.py` OK; debug and release APKs have no
  `INTERNET`; merged manifests have no `<queries>`; release manifest
  `allowBackup=false`; only expected signature permission
  `io.github.hammer1900.shabgah.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION`;
  `minSdk 26`, `target/compileSdk 36`.
- **Emulator smoke** (signed release, default x86_64 images, `-gpu software`,
  headless `-no-window -no-audio -no-boot-anim -no-snapshot -wipe-data`):
  - API 26 `Android/sdk_phone_x86_64/generic_x86_64:8.0.0/OSR1.180418.004/4931640:userdebug/test-keys`:
    clean install → Home/tour/long-swipe notice/Display + script switch/
    scroll Page 2/force-stop relaunch resume without tour/Choose Juz 4/Al-Kahf
    opener + 18:1/Witr/Progress no utilities/About 0.2.0 prayer ask + five rows
    + Licences back chain/Send feedback no-handler fallback/reader hides bars
    and restores on Home all pass. External rows opened the image's system
    WebView Browser Tester (which crashes because that bare image has no
    WebView provider); app itself did not crash and returned cleanly. Synthetic
    150ms swipe was intermittent on the API 26 emulator; 400ms long swipe
    reliably showed `Long swipe ignored` (2/2).
  - API 33 `Android/sdk_phone64_x86_64/emulator64_x86_64:13/TE1A.220922.034/10940250:userdebug/test-keys`:
    full smoke all pass including About prayer/five rows, Licences/back,
    external rows opening handlers, bars hidden/restored. Install-over exact
    published `v0.1.0` asset (downloaded from GitHub, SHA-256 `d43c6766…`
    matching published) → `v0.2.0` update succeeded: saved `Page 2 of 21`
    resumed, About showed 0.2.0 + prayer ask + five rows. Seeded fixtures
    (root injection on userdebug release build; release phones cannot inject):
    v2→v4 INDOPAK page 70 offset reset font/text/plan/nights kept; v3→v4
    UTHMANI/Amiri/28sp offset kept (1194), readingMode false/endMark null; v1
    migrates page 70; v4 intact canonical Progress values and Continue prefers
    endMark with Reading mode On; corrupt blob backed up raw + fresh v4;
    schema 99 primary blob byte-preserved (read-only). v4 fixture dates were
    shifted to the 2026-12-22 gate date (Night 12 of 30, Tonight 8/62, average
    6, projection `late-March 2027` because projection is date-relative; design
    canonical `mid-March 2027` corresponds to 2026-12-19).
  - API 35 `Android/sdk_phone64_x86_64/emu64x:15/AE3A.240806.019/12368160:userdebug/test-keys`:
    full smoke all pass; layout canary 320dp/200% (`wm density 540`,
    `font_scale 2.0`) and 800dp landscape 1.0 (`density 384`): Home, tour,
    reader, Display sheet Done pinned, About prayer ask + all five rows to
    Licences with clean bounds, Licences, Progress, Witr all pass. Rotation
    mid-flow: reader page 2 preserved landscape/portrait with Display Done
    pinned; About preserved through landscape↔portrait and reaches Licences in
    landscape; back Home passes.
  - API 36 `Android/sdk_phone64_x86_64/emu64x:16/BE2A.250530.026.D1/13818094:userdebug/test-keys`:
    first smoke run blocked by the known System UI ANR dialog (emulator image,
    same as v0.1.0 gate); dismissed and clean rerun passed all smoke checks
    including About prayer/five rows, external rows, bars hidden/restored.
    Seeded opener pages on release: p293 scroll shows Al-Isra tail → centered
    basmalah opener → 18:1; p502 scroll shows tail → Juz 26 divider → opener;
    p582/601/602/603/604 show 1/2/2/3/3 openers. Process death
    (`always_finish_activities=1`): About and Licences routes survive
    background destroy/relaunch with 0.2.0 prayer/five rows present. Long
    session: 30 swipes advanced to `Page 6 of 21` without crash.
    No-handler fallback: disabled the single emulator VIEW handler; tapping
    `Star on GitHub` left the app on About with no crash and showed
    `No browser found` (toast captured/OCR); handler re-enabled.
- **Store screenshots / channels:** `docs/images/` screenshots unchanged; the
  new About prayer ask/five rows and external rows are not in the screenshot
  set, and existing Home/reader captures remain representative for the shown
  states. GitHub release `v0.2.0` is the published artifact; per parent
  `../AGENTS.md` (updated 2026-12-22) Orion automatically tracks the latest
  GitHub release/APK, so no Orion issue/client action was taken and no v0.2.0
  Orion payload is needed (`docs/releases/orion-v0.1.0.json` remains history).
- **Known non-blocking:** Progress `1 pages` copy quirk from v0.1.0 remains
  open; manual dark-room/hardware acceptance items remain baseline debt.

## User feedback log — 2026-12-23 (page-boundary marker idea — LOGGED, open item 18)

Owner asked whether the removed seam blank represented the page split (yes:
it was the old 36dp per-page-item padding; the split is still one LazyColumn
item per page for counters/restore, now visually seamless). Asked for ways to
show page start/end without restoring the seam; two quick mocks were made in
`docs/design/seam-markers/`: A margin page number and B edge progress rail.
Owner liked B and asked for a design-skill review. `ui-ux-pro-max` and
Impeccable supported the rail as a passive progress/position indicator and
flagged: keep it non-interactive (right edge = Android predictive Back zone;
48dp target if ever interactive), decorative/concise semantics so TalkBack
does not duplicate the footer, celadon only for current state plus a
shape/position cue, keep it Juz-local (604 ticks too dense), avoid reading as
a draggable custom scrollbar thumb, and check short/landscape heights and
Dimmer. A refined squared-bracket B2 was mocked and rejected by the owner as
ugly; the original rounded celadon segment stays the chosen look. Logged as
open item 18 — not implemented, no code/schema/asset/test/release changes.


## Decision log — 2026-12-25 (Sajda presentation V1, option B, implemented)

Owner chose option B (sign + label) after seeing current Indo-Pak render
mockups; C (label only) was second. Reconciled grills (Claude build,
DeepSeek/Qwen domain) against the repo: dropped the proposed NBSP binding
because KFGQPC Nastaleeq lacks U+00A0 (Amiri/Noto/Scheherazade map it to their
space glyph), used muted ivory `Tokens.TextSecondary` `#B0ACA4` instead of
celadon (palette rule: accent only for progress/selection), moved TalkBack to
the final verification item per owner, and rejected adding instrumented
Compose test dependencies (manual layout sweep instead). Implementation:
`SajdaAyahs.kt` 15-key list; `PagePresentation.kt` display-only `۩ سجدة`
before each sajda marker + `DisplaySajdaSpan` + a11y parity; `ReaderScreen.kt`
muted-ivory spans and hit range sign+label+marker. No schema/assets/font/
permission changes; 77 JVM tests green; validator OK. Logged future items:
edge progress rail (open item 18), ruku/hizb/rub/manzil signs, Uthmani font
`Uthmanic Hafs V22`, Digital Khatt Indopak text/font replacement, TalkBack
observation. Docs: `docs/design.md`, this state.


## Decision log — 2026-12-25 (KFGQPC Hafs v2.2 Uthmani face)

Owner asked why Uthmani font was not fixed in the sajda build; added the
prepared font-only pass: bundled `uthmanic_hafs.ttf` (KFGQPC HAFS Uthmanic
Script v2.2, embedded EULA, `KFGQPC-Hafs-EULA.txt`, manifest + checksum +
validator), `MushafFont.KFGQPC_HAFS("KFGQPC Hafs")` as a fourth Uthmani face
and new `MushafFont.DEFAULT`; saved font preferences are preserved. Because
the font lacks U+FD3E/U+FD3F, marker spans render in Amiri Quran fallback
only; no text/schema/offset/asset/page changes. Display sheet copies updated
(Licences adds KFGQPC Hafs line). Existing states on `NOTO_NASKH` keep Noto
until the user picks KFGQPC Hafs in Display > Arabic font. Green gate 77 JVM
tests, validator OK; signed release rebuilt for owner phone check.


## Decision log — 2026-12-25 (QPC Hafs Uthmani text migration implemented)

Owner asked to do the QPC migration after the KFGQPC Hafs font exposed the
Tanzil `U+06DF` full-width ornament mismatch. Pinned QUL QPC Hafs ayah JSON
(`tools/sources/qpc-hafs/qpc-hafs.json`; QPC Hafs script licence KFGQPC font
licence; `QPC-Hafs-Text.txt` shipped; QUL link in Licences), replaced Tanzil
source/notice/checksum and removed Amiri Quran (font + OFL asset) because it
lacks `U+065E` used 1,807 times by QPC text. Parser strips embedded NBSP/space +
Arabic-Indic ayah numbers, normalizes internal NBSP after `U+06DE` to a space,
validates 6,236 ayat / 114 surahs / 15 sajda `U+06E9` / 27:30 basmalah, and
effective build prepends the verbatim 1:1 basmalah for 112 surahs. Uthmani page
assets regenerated with KFGQPC Hafs measurement; markers are bare Arabic-Indic
digits for both scripts (KFGQPC Hafs medallions; Amiri marker fallback removed).
`PageAsset`, manifest (`qpcHafs`), CHECKSUMS, validator and Licences updated;
Uthmani composed golden sha256 now `46d9c0ea…6106` (line-0 ayah-1 ends 35).
State schema **v5**: v4 Uthmani `place`/`alKahfPlace` offsets reset to 0 on
same page; Indo-Pak offsets preserved; `EndMark`, progress, plan, readingMode
preserved; legacy `AMIRI_QURAN` font decodes to default KFGQPC Hafs. 78 JVM
tests green, validator OK, APK permission check no INTERNET. Visual acceptance
on phone still to run; saved Uthmani position lands at page top (documented).
Owner installed the signed release over the existing app and confirmed the
result on the phone: "It looks so much beautiful man" (2026-12-25); dotted
`U+06DF` circles gone, QPC Uthmani rendering accepted, progress preserved.


## Decision log — 2026-12-25 (Noto Naskh Arabic option removed)

Owner asked to remove the Noto Naskh Arabic Uthmani font option. Removed
`MushafFont.NOTO_NASKH` (Display lists only KFGQPC Hafs default and
Scheherazade New), `noto_naskh_arabic.ttf`, `NotoNaskhArabic-OFL.txt`, and the
Noto entries in `MushafFamilies`, `MUSHAF_FONT_SOURCES`, manifest/CHECKSUMS,
validator and Licences (OFL line is now Scheherazade New only). Rebuilt assets:
page JSON unchanged; manifest, checksums and licences updated. State schema
stays **v5** (no bump); a saved `NOTO_NASKH` preference decodes to
`MushafFont.DEFAULT` (KFGQPC Hafs) once and re-encodes as `KFGQPC_HAFS`;
places, Indo-Pak offsets, EndMark, progress and plan are preserved. 79 JVM
tests green, validator OK, signed release rebuilt and verified.


## Decision log — 2026-12-25 (future updates implemented; next-release scope)

Owner ("continue with your recommendations") approved the six-agent future
plan's recommended code/UI scope. Implemented on top of the accepted
sajda/QPC/KFGQPC baseline (still uncommitted, no version bump, no tag):
open item 17 Reading mode On at every regular Home Continue (entry-scoped,
null-safe via `TourPolicy.continueEntryDecision`, no schema change), open
item 18 passive always-visible Juz-local edge progress rail (mock B;
Al-Kahf uses its 12-page track), open item 20 bottom-sheet surah picker
(tap-only 48dp footer target, ayah-1 anchors, main track only, mark kept,
no skipped pages credited), and the Progress `1 page` pluralization fix.
Green gate: 87 JVM tests (8 new: edge-rail math, surah anchors both
scripts, continue decision, mark-preserving force-on/jump), validator OK,
debug+release assemble, no INTERNET. Emulator smoke (debug APK): API 36
tour/regular-Continue On, toggle-off then Continue On again, picker
Al-Baqarah and shared-page Al-Ma'idah (p106) jumps, cropped screenshots
checked; API 26 tour Skip restores Off, next Continue On, picker opens.
Deferred on purpose: Indo-Pak text/font replacement (Digital Khatt
OFL/CC BY 4.0 candidate needs a separate licensed migration, likely
schema v6), ruku/hizb/rub/manzil signs, Duas index (verified texts
pending), adaptive/monochrome icon, licence TBD. Next release must use a
new version (0.3.0/code 3 recommended); Tier 2 gates plus insets checks
apply to this code/UI scope.


## Decision log — 2026-12-25 (hotfix: per-track resume marks, schema v6)

Owner-reported after 0.3.0: marking an ayah in Al-Kahf overwrote the single
shared `endMark`, so main Continue lost its pinned resume point. Supersedes
ADR 0010's single-field decision (see its 2026-12-25 amendment). Schema v6:
`endMark` (main) + `alKahfEndMark` independent; `setEndMark`/`clearEndMark`
touch only their track; v≤5 single marks migrate by stored track (main
place/offsets/progress preserved). Regression tests: Kahf mark/clear never
steals or clears the main mark and main resume still lands on it; codec
round-trips both marks and migrates v5 MAIN/AL_KAHF singles. 89 JVM tests
green, validator OK. Emulator (API 36, debug): marked 2:1 in main
(highlighted), marked 18:1 in Al-Kahf (auto-Off), Home Continue still
shows Al-Baqarah and the 2:1 highlight remains. Ships as the next patch
release (0.3.1) once owner confirms.

## User feedback log — 2026-12-25 (edge rail disliked; in-flow seam marks A/B mocked)

Owner: does not like the shipped edge progress rail ("the new edge line");
the celadon segment steps down with no indication in the text of when/where
a page ends. The removed seam was the right idea (something in the mushaf
that says the page ends here) but was unpredictable and awkward. Asked for a
better in-flow page-end mark. Two new mocks added to
`docs/design/seam-markers/` (real p129→p130 Indo-Pak text, 30sp, same phone
chrome, 20dp in-flow row, zero seam padding): A `04-seam-mark-bare.png` bare
centred 1dp × 28dp `#5F6B70` hairline; B `05-seam-mark-folio.png` hairline +
folio `130` + hairline in `#B0ACA4`; sheet `seam-marks-comparison.png`,
source `seam-marks.html?variant=bare|folio`. Logged only — no app code,
tests, assets or schema changes. Pending owner pick (A or B); if chosen,
remove `EdgeProgressRail`/`EdgeRailMath`, rewrite the edge-rail tour card,
and define coincidence handling with surah openers/Juz dividers.

## Decision log — 2026-12-25 (seam mark: owner picked A, bare hairline)

Owner picked **A — bare seam mark** from `docs/design/seam-markers/`
(`04-seam-mark-bare.png`) to replace the disliked edge progress rail.
Planned, not yet coded (needs the two-griller pass per `../AGENTS.md`):
remove `EdgeProgressRail`, `EdgeRailMath`, its tests and the tour's
edge-rail card (8 → 7 cards); add a display-only 20dp in-flow row at the
bottom of every page item except the last page of the current track
(hairline 1dp × 28dp centered, `#5F6B70`, no text/number/semantics/
pointer input, no motion); zero seam padding kept; the mark shows at every
boundary including before page-top surah openers/Juz dividers (no
exceptions, so it stays predictable); bottom placement means Choose Juz /
surah-picker / Continue jumps never start with an orphan mark at the top.
Footer, counters, logical offsets and schema unchanged. Mock only so far;
no app code/tests/assets touched.

## Store channels — Zapstore (live 2026-12-27)

Zapstore: live since 2026-12-27 as `io.github.hammer1900.shabgah`, 0.3.1
(versionCode 4), claimed under publisher
`npub1730u8pqhhdmyd6eu5nvmu38ukepqkvag86gcnwepce72fx3dyqaqjpm7d0`; proof
expires 2028-12-26; update mode "Let Zapstore publish them for you"
(indexer-managed). `zapstore.yaml` and the `.env` ignore were committed and
pushed to `main` on 2026-12-27 (`683b55c`); `zsp check` reports `listed: true`,
`authorized: true`, `published_version_code: 4`. Licence is GPL-3.0-or-later
(root `LICENSE`). Keystore files, `.env` and passwords stay private
(`chmod 600`, gitignored, never commit or print). Playbook: `../zapstore.md`.
Do not re-run the wizard; new GitHub releases reach Zapstore automatically.

## Decision log — 2026-12-27 (owner decided licence: GPL-3.0-or-later)

Owner: Shabgah is free and open source like the other apps. Decided
**GPL-3.0-or-later**, matching unhook, chatsweep and done-launcher. Added
the root `LICENSE` (verbatim GPLv3 text, same file as the other repos) and
replaced "Licence: TBD" in `README.md` (badge + Data and licences),
`AGENTS.md` (Identity + Zapstore note), `PRODUCT.md` and `docs/state.md`
(open item 3 + Zapstore section). No app code, assets, schema or tests
changed; bundled third-party licences in `app/src/main/assets/licenses/`
are untouched. Not committed or pushed yet.

## Decision log — 2027-01-01 (Duas: Laylatul Qadr wording verified; Surah Al-Qadr dedicated screen)

Owner decisions (issue #2): **B wording wins** — the Sunan Ibn Majah 3850
form *without* `Karīm`, fetched from Sunnah.com and verified by the owner
(2027-01-01): `اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي`.
Tirmidhi 3513 print includes `كَرِيمٌ` (bracketed in Sunnah.com's English);
stored text is the Ibn Majah wording only, no added punctuation decided yet.
References recorded once, in docs/code provenance only — never on dua
screens (locked title + Arabic + back rule): Witr Qunoot = words taught to
Hasan ibn Ali for Witr (Abu Dawud 1425, verified on Sunnah.com 2027-01-01;
Tirmidhi 464 / Ibn Majah 1178 corroborating); Allahumma dua = Aishah asked
what to say on Laylatul Qadr (Tirmidhi 3513, Ibn Majah 3850). **Surah
Al-Qadr (97:1–5): dedicated Arabic-only screen like Witr Qunoot, confirmed
by owner** — text extracted verbatim from the pinned mushaf assets, no
Hijri/calendar logic. This settles issue #2 structure (b): Home `Witr` row
becomes a `Duas` index (Witr Qunoot / Laylatul Qadr dua / Surah Al-Qadr);
implementation still needs the two-griller pass and a back-map update.

## Decision log — 2027-01-01 (Digital Khatt spike TESTED durably; process flaw fixed)

Owner: "we have already done this whole testing phase… there is some flaw
in our flow." Correct — the earlier notes conflated two different things
both called Digital Khatt (old JS/WASM typesetting, rejected for PUA/WASM)
with **DigitalKhatt/indopakfont** (2024, Tarteel-sponsored Unicode OTF,
SIL OFL-1.1), mentioned an unnamed "OFL/CC BY candidate," and pinned no
source/font/checksum/test artifact — so the next session had to redo the
investigation. Spike re-run test-first (owner picked this 2027-01-01) and
recorded durably in `docs/design/khatt-spike-2027-01-01/README.md` +
renders (`compare.png`, `zoom.png`):

- Candidate: `DigitalKhatt IndoPak Regular` OTF via fonts.quran.ws/QUL,
  494,828 bytes, sha256 `59a5e78c…042a` (spike only, binary **not**
  committed to the app), internal licence OFL-1.1 (© Amine Anane /
  Tarteel Inc., GitHub `DigitalKhatt/indopakfont`).
- **Font-only on current Quranpedia Indo-Pak text: FAIL.** Font cmap
  (96 codepoints) lacks 4 marks our assets use — U+0658 (3,027×),
  U+06E3 (546×), U+06E0 (25×), U+06E1 (1×) — rendering as `؟` (.notdef)
  in Raqm; Arabic comma U+060C also missing (Witr commas break); ayah
  digits render as plain small numerals, losing KFGQPC medallions.
  Progress/place/mark were never at risk (see page-based model), but
  this path is unusable.
- **Paired bundle text: viable encoding, big project.** The Digital
  Khatt bundle text contains none of those 4 codepoints (uses its own
  encoding); missing-from-font only ASCII separators + U+06D7. Using it
  means a third 604-page script asset set + validator/tests — not a
  font swap. Bundle-text licence not yet pinned in `tools/sources/`.
- Verdict recorded for the owner decision: park Khatt (keep current
  KFGQPC Nastaleeq Indo-Pak) unless the owner-on-TECNO prefers the
  Khatt look enough to fund the third-script project. **Flow fix:**
  no comparison/test claim without pinned source + checksum + saved
  artifact + this decision-log entry in the same session.

## Decision log — 2027-01-01 (next release locked: Duas + Page guides; Khatt parked)

Owner go-ahead: next release = **Duas index + Page guides together**
(issues #2 + #1), including teaching the guide toggles in the tour
(revise the edge-rail card; practice tour may force-show guides).
**Khatt parked** per the spike verdict above (font-only FAIL; paired
text = third shipped copy, not funded). Grill briefs drafted durably at
`docs/grills/2027-01-01-next-release-brief.md` (Claude = build card,
DeepSeek/Qwen = domain card) — no code until both grill reports are
reconciled. Open calls carried into the grills: both-defaults-ON
proposal, basmalah on the Surah Al-Qadr screen, exact Duas index/item
labels, stored dua punctuation (none added proposed).

## Decision log — 2027-01-01 (grills reconciled: Duas + Page guides)

Both grill reports reconciled against the repo (Claude build D1-D8;
DeepSeek/Qwen domain 1-13). Verified: codec is one-pass version-gated
(`>=7` strict reads like `readingMode`, `<7` defaults; newer schema ->
read-only defaults, blob never overwritten); the v6 round-trip test
would silently become v7 at the bump, so a frozen hand-written v6 JSON
fixture lands BEFORE `SCHEMA_VERSION = 7`. Page credit keys on
`firstVisibleItemIndex` (verified collector); `pageOffsetForScroll`
already clamps past-last-block to the last body line, so a seam-row
viewport top maps safely; seam row (~20dp) delays the index flip by
that much only. Tour `startTour` copies the full snapshot and forces
in memory — guides forcing goes there ONLY, never the persisted
`entryForceOn` path. `MainActivity.kt` added to scope (routing,
keep-awake set, Home wiring were missed). **Accepted:** app-wide guide
fields + pure setters + survival tests; trailing 20dp row inside the
page item with pure `shouldShowSeam` (absent Off/track-last 604/304);
seam dims with content under the Dimmer (accepted asymmetry, TECNO
check); Page guides section last in Display, merged 48dp toggle rows;
tour stays 8 cards, rail card copy revised, force-show in snapshot
only; Al-Qadr as two per-script domain constants (opener basmalah +
97:1-5 body with markers) golden-tested byte-equal to the
`ayahEnds`-bounded page-598 slice — no runtime asset load on a dua
screen (overrules runtime extraction; `PageAsset.kt` untouched);
basmalah renders as the separate centred opener line, never duplicated
in body (domain #8 accepted over build D8 inline); keep enum `WITR`
(restore compat), back detail -> DUAS -> HOME, Duas index does not
stay awake, all three details do; labels/titles exactly `Witr Qunoot`,
`Laylatul Qadr Dua`, `Surah Al-Qadr`; both new details inherit Witr
rules verbatim (active font/script/size, RTL, stays awake, no
Display/Dimmer/Reading-mode); lock amendments recorded at build:
zero seam padding *except* the single 20dp mark row, rail
*default-on toggleable*, Display inventory gains exactly Page guides,
Home label condition (second text) met. **Overruled:** runtime Qadr
extraction (silent drift risk), inline basmalah (reader-wide opener
presentation wins), ninth tour card / opening Display in tour.
**Owner call remaining:** guide defaults on v6 migration (both ON
proposed vs seam OFF for existing users) — asked 2027-01-01, no code
until answered.

## Decision log — 2027-01-01 (defaults ON confirmed; Duas + Page guides implemented)

Owner confirmed: both guides default ON on update (fresh + v6
migration). Implemented per the reconciled grill decisions above:
schema **v7** (`showEdgeRail`/`showPageEndMark`, strict-at-v7 decode,
frozen v6 fixture test, 99 JVM tests green); trailing 20dp seam row
inside page items via pure `PageGuidePolicy` (absent Off / track-last);
Display > Page guides section last with two merged 48dp toggle rows;
tour rail card revised, guides force-shown in the practice snapshot
only; Duas index replaces the Home `Witr` row (details back -> Duas ->
Home, `WITR` enum kept for restore compat), Laylatul Qadr dua pinned
(codepoint-exact test), Surah Al-Qadr pinned per-script constants
(opener + body golden-tested against page-598 assets; `PageAsset.kt`
untouched); all three details stay awake, index does not. Verified:
green gate (`testDebugUnitTest assembleDebug assembleRelease`, 99
tests), asset validator OK, aapt2 no INTERNET; API 36 emulator smoke
(debug): Home `Duas` row, index -> all three details render (Qadr
opener separate + medallion body), system-back chains detail -> Duas ->
Home, tour rail card copy + Skip restore, seam hairline visible at the
p1->p2 boundary with rail lit, Display toggles switch live and persist
across force-stop (raw blob `showPageEndMark:false` read back).
`MainActivity.kt` keep-awake/routing included (grill catch). No version
bump/tag/push: release (Tier 2 gates incl. install-over published
0.3.1 on API 26/36 + TECNO matrix) awaits owner go-ahead.

## Decision log — 2027-01-01 (Duas revised: Qadr out, Tahajjud in, hadith screens)

Owner revision same day: **remove Surah Al-Qadr** from the Duas section
(two items for now, then the third below); add the dua from Sahih
al-Bukhari 1120 (`https://sunnah.com/bukhari:1120`, fetched verbatim on
LEVI): the Tahajjud opening dua (`DuaText.TAHAJJUD`, matn to the first
`لا إِلَهَ إِلاَّ أَنْتَ` ending; owner verifies on device). **Reference
lines on dua screens (owner decision superseding the no-source-line lock
for this element):** each dua detail shows a small tappable reference
(`Sahih al-Bukhari 1120` / `Sunan Abi Dawud 1425` /
`Sunan Ibn Majah 3850`) opening a full hadith screen (complete Arabic
hadith + English translation pinned verbatim from Sunnah.com in
`domain/HadithText.kt`, back to its dua) with a `Read on Sunnah.com`
external button (`ACTION_VIEW`, `No browser found` fallback, no
INTERNET). Index order: Tahajjud Dua, Witr Qunoot, Laylatul Qadr Dua.
Surah Al-Qadr code (route/enum/constants/tests) removed. Green gate
green (tests/builds); signed build pushed to the owner's TECNO over
0.3.1 (data preserved, launched clean; owner took the phone over before
the tap-through finished, so hadith-screen/TECNO glyph checks are
owner-on-device). Emulator re-smoke skipped: u36 kept shutting down
after boot; JVM tests + owner device check cover this revision.
Owner revision same day: hadith screens are **English-only and
structured** (Arabic removed - the full hadith is behind the
Sunnah.com button): occasion/context line, translated dua as a
readable raised block, optional narrator note. `HadithText` now stores
context/duaEnglish/note only. Green gate green; signed build pushed to
the owner's TECNO (install-only, owner was using the phone).

## Handoff — 2027-01-01 evening (release day, next thread)

Owner: "this is perfect... wrap up things here in this thread and
write a handoff prompt we cut the version put the tag make the
publication today." Handoff prompt (full checklist: bump 0.4.0/code 5,
Tier 2 gates incl. install-over published 0.3.1 on API 26/36, home
screenshot refresh for the `Duas` row, release record, commit ->
record commit -> tag `v0.4.0` -> push -> GitHub release, close issues
#1/#2, no Orion/Zapstore action, emulator-shutdown trap, phone
hygiene) is durable at `docs/handoff-2027-01-01-release.md`. Work is
implemented and green (101 tests) but **uncommitted**; version still
0.3.1/code 4 in tree. Next thread executes the release today under the
owner consent given 2027-01-01.

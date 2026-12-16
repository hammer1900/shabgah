# Shabgah — state

Last updated 2026-12-16. The app implements **ADR 0006 + ADR 0007**: the
continuous vertical-scroll reader (one saved position, natural reflow,
visible labelled controls, direct Choose-Juz-to-reader, Display sheet with
relative brightness, text size and fonts, graphite/ivory/celadon palette) now
has a **dual-script Quran text with Indo-Pak as the default**. Fresh installs
and v1/v2 state migration open in Indo-Pak using the pinned Quranpedia Hafs
Nastaliq dump (version 2026-12-16) and unmodified KFGQPC Nastaleeq OTF; Uthmani
stays selectable with Tanzil Uthmani + Noto/Amiri/Scheherazade. Both scripts
share the 604-page Madani mapping, Juz, counting, khatm, plan and Al-Kahf
tracks. State schema is v3; page assets are schema 2 under
`assets/quran/{uthmani,indopak}/pages`; manifest is schema 2. Build and tests
are green (29 JVM tests), asset validation passes (both scripts, licences,
checksums; asset size reported with no hard cap per user request), APK has no
INTERNET and the packaged KFGQPC OTF hash matches the pinned source. Emulator
smoke checks ran on API 30/35; the TECNO (Android 13) on-device pass checked
Indo-Pak default and v2->v3 migration in use, script switch/persistence,
scrolling/counting, Al-Kahf page opening, 30sp and 44sp rendering, and Display
sheet portrait/landscape (a pinned Display/Done header fix followed). Dimmer
extremes/dark-room comfort, 20sp, long-session fling/process-death checks and
locking final defaults remain.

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
  **Progress**; `Sources & credits` is a detail screen from Progress.
- One primary action per screen. **Home button always goes Home**; system back
  mirrors the visible back control. Reader `Home`/back return directly Home;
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
  2026-12-15).
- **Display panel:** bottom sheet opened by labeled `Display` control, scrim,
  `Done`, tap-outside/back closes; content scrolls below a pinned Display/Done header on small/landscape screens.
  Brightness row (`Dimmer`) is **relative to the phone's current brightness**:
  100% = system brightness, slider only dims to ~10%, never brighter; restores
  on leaving reader and is not persisted. Text size with visible value, applied
  on release/Done, persisted globally. **Script** selector (`Indo-Pak` default /
  `Uthmani`) above **Arabic font**; applies immediately, persisted, keeps page
  and resets character offsets to 0 (both tracks), changes no counts. Font
  list filters by active script: Indo-Pak lone non-interactive selected row
  `KFGQPC Nastaleeq`; Uthmani selectable Noto Naskh / Amiri Quran / Scheherazade
  New. No colour picker or settings screen.
- Immersive reader stays awake; system bars restore on leaving. Reader top
  bar: `Home` + labeled `Display`; Al-Kahf shows `Al-Kahf`. Footer: quiet Juz,
  page X of Y, pages left and thin accent progress bar. No Preview/preview
  banners.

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

- **Progress screen:** section headings for Tonight (pages, ayat, current
  place), completed Juz, last 7 nights, khatm plan, quiet history and
  `Sources & credits` row. No charts/badges/shaming.
- Last 7 nights includes tonight and zero rows styled like any other; average
  = total ÷ 7. Plan nights calendar-anchored from plan-start night; switching
  plan restarts night count. Copy: `Night 12 of 30`, `About 30 pages a night to
  finish on plan`, `At your recent pace: around mid-March 2027`; zero pace
  shows plain "no recent pace".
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

- Witr screen: title `Witr Qunoot`, Arabic only, back. Exact wording from the
  user's image (Hasan ibn Ali narration, `Allahumma ihdini fiman hadayta...`
  to `...tabarakta Rabbana wa ta'alayt.`). No other narration, no translation/
  transliteration/source lines/hadith headings. Pending verified Arabic.
- Duas index: `Witr Qunoot` pinned first; candidate occasion duas pending
  confirmation (`Laylatul Qadr`, beginning of night prayer, waking for
  Tahajjud, after-Witr dhikr). Rows title only.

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
  `./gradlew --no-daemon testDebugUnitTest assembleDebug` (29 JVM tests).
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
   2026-12-16). Licence, release channels and signing key still undecided;
   decide before release; never invent/replace keys; no store submission
   without asking.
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
   - **KFGQPC HAFS Uthmanic Script** `UthmanicHafs1Ver18.ttf` (242 KB,
     downloaded from QF CDN) has an embedded KFGQPC EULA granting free
     use/copy/distribute of the **unmodified** font (no selling, modifying,
     reverse engineering). Can bundle with KFGQPC EULA + KFGQPC credit; QF
     CDN sourcing also asks for active Developer Console account + QF credit.
     Promising route to crisp Uthmani Unicode without QPC V2 page fonts —
     **next pass, not yet bundled** (Uthmani crispness deferred separate).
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
6. **Non-Witr duas:** confirm list/texts/sources; Witr exact Arabic from user's
   image still pending verification. UI remains Arabic-only title + text +
   back.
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

## Next (resume in new thread)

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
1. **Home / landing page redesign (TOP PRIORITY; user feedback logged below,
   solutions not designed yet):** user finds Home sad/horrible with no
   personality, nothing attractive, no life. Problems recorded only; think
   solutions in the new thread. Related logged reader/UI complaints: top bar
   `Home`/`Display` controls sit too high on the reading screen; the Continue
   card repeats place/page details the reader shows immediately after tapping
   (feels pointless); reader footer never names the current surah(s); the
   `Al-Kahf` label beside Display looks odd (user suggests moving it to the
   footer between `Page X of Y` and `N pages left`). Do not implement until
   planned.
2. **Uthmani crispness (separate pass):** add `UthmanicHafs1Ver18.ttf`
   (KFGQPC EULA + KFGQPC credit; QF credit if from QF CDN), this time as the
   Uthmani default/option alongside the existing 3 OFL fonts (font list for
   Uthmani), test with Tanzil Uthmani, and tune Uthmani typography
   (justified/fitted lines, tighter leading, brighter ink) toward quran.com.
   Do not ship QPC V2 page glyphs offline yet. Validate new font sha/licence
   and update Credits/docs; keep script filtering coherent.
2. **Home life pass:** keep uncluttered/calm, add character/life per user
   feedback; no clutter/dashboard.
3. **Long-swipe protection while reading mode is on:** keep short swipes
   perfect; reject sudden long swipes/flings with a brief notice; no rejection
   or nagging when reading mode is off. Threshold/copy TBD.
4. **Device pass (TECNO) — partially done 2026-12-16; remaining dark-room
   checks open:** verified on the TECNO: v2->v3 upgrade opened Indo-Pak page 3
   preserving plan/nights/completed set; script switch to Uthmani persisted v3
   with offsets reset and back; scrolling credited pages 3-4 and saved page 5;
   Al-Kahf opened page 297 top at Page 5 of 12; 30sp/44sp rendered cleanly with
   medallions; Display sheet portrait/landscape (pinned Display/Done header
   after landscape fix). Still to check in real dark-room use: 20sp minimum,
   Dimmer at ~10% and restore across system brightness, long fling/scroll and
   process-death restore, TalkBack/48dp if desired, and locking final defaults
   (2.05 line-height/30sp/KFGQPC) after user comfort feedback. Emulators
   cs30/cs35 only give black screenshots.
5. Witr/Duas stay blocked on verified Arabic text. Launcher icon finalized
   (Concept 3) and moved to `docs/brand/`, mipmaps replaced. Repo remote exists
   (`hammer1900/shabgah`, public, `main`); licence, release channels and signing
   remain open; no tag, release key or store submission made.

## User feedback log — 2026-12-16 (wrap-up; problems recorded, solutions next thread)

User reaction after the dual-script/on-device pass: **"a MASSIVE step up from
the app we had yesterday."** Remaining complaints recorded here as problems
only; solutions are for the new thread:

- **Home / landing page — TOP PRIORITY, currently feels "sad and horrible":**
  no personality, nothing attractive, no life at all. Full redesign needed;
  do not jump to solutions in this thread.
- **Reader top bar — `Home` and `Display` appear too high up** on the reading
  screen (unclear why; check bar placement/insets in new thread).
- **Home Continue card repeats the reader's immediate info:** card shows
  `Continue` with `Juz 5, page X of Y` / `N pages left`, but tapping it opens
  the reader showing the exact same place/page details right away, so showing
  that info on the card feels pointless/redundant.
- **Reader footer lacks surah name(s):** footer mentions Juz and page counts
  but not which surah(s) you are reading; Juz contains surah(s) and it should
  be mentioned too.
- **`Al-Kahf` label beside Display looks odd:** user suggests placing Al-Kahf
  at the bottom footer between `Page X of Y` and `N pages left`.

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
- **Home screen feels soulless/miserable — PENDING.** The uncluttered layout
  is good, but it needs more life/character. Keep it calm and uncluttered;
  direction TBD.
- **Accidental long-swipe protection — PENDING.** Short swipes feel perfect
  and must keep working. Sudden long swipes/flings should be rejected while
  "reading mode" is on, with a brief reminder/notice (e.g. accidental long
  swipe detected and rejected). When reading mode is off, the user must be
  able to do whatever he wants with no rejection and no nagging. Exact
  threshold and notice wording/copy TBD.

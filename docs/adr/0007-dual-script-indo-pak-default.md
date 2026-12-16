# ADR 0007 — Dual script with Indo-Pak default

- Date: 2026-12-16
- Status: Accepted; supersedes the Uthmani-only limitation recorded in ADR 0004/0006
- Related: ADR 0001 (scope), ADR 0004 (offline data/licences), ADR 0006 (reader and visual system)

## Context

The rebuilt ADR 0006 app shipped only Tanzil Uthmani text with generic Naskh
faces. The user rejected that look (the reference is Ahsan ul Bayan / the
Indo-Pak mushaf) and asked for Indo-Pak as the default script with Uthmani
still selectable, like quran.com. Two web grills (domain and build) reviewed
the plan; their hit list was reconciled against the repository and the
verification below before this ADR was written.

## Decision

1. **Scripts and default.** `QuranScript { INDOPAK, UTHMANI }`, default
   `INDOPAK` for fresh state and for the one upgrade from schema v1/v2. Both
   scripts use the existing standard **604-page Madani mapping**, Juz table,
   ayah boundaries, counting, khatm, plan, night rules and Al-Kahf track
   (pages 293–304). Indo-Pak script does not change pagination: the source's
   own 610-page metadata is discarded. The user's printed mushaf may differ
   in page numbering; this is script/look only and is recorded in GLOSSARY.

2. **Text source.** Quranpedia.net dump `mushafs-3.json.gz`, "مصحف حفص
   نستعليق" (KFGQPC Hafs Nastaliq, 114 surahs / 6,236 ayat, contiguous Hafs
   numbering), pinned as `tools/sources/quranpedia/hafs-nastaliq-2026-12-16.json.gz`
   with sha256 `b9d9ed60f4c8a75056cfd8c5e4d57ec16ee82d1956ce6ee500a17d977227445a`,
   dump `license.version` **2026-12-16**. Its licence permits free use in apps
   (attribution appreciated) and asks for Quranpedia.net credit, link and dump
   version when redistributing the data as a dataset; we credit Quranpedia.net +
   version 2026-12-16 in Credits, `SOURCES.md` and the bundled licence notice.
   The source is continuously corrected; any future refresh re-snapshots and
   re-pins the checksum. Text tokens are used verbatim; only the documented
   basmalah prefix and our own ayah markers are added.

3. **Indo-Pak orthography check.** The text is genuine South-Asian orthography,
   e.g. `الصَّلٰوةَ` (superscript alef on lam before waw), `هُدًي`, `اَلْحَمْدُ`
   with wasla dropped, compared with the Uthmani Tanzil forms. It is not
   byte-identical to quran.com's IndoPak encoding (which uses U+06E1 and
   different letter forms); KFGQPC's text uses U+0652 and KFGQPC conventions.
   Both are Indo-Pak script; this is the official KFGQPC Hafs Nastaliq edition.
   No text is edited to match another encoding.

4. **Basmalah rule.** Only Fatihah 1:1 contains the basmalah in the source;
   surah 9 has none; other surahs' ayah 1 starts with verse text. For display
   we prepend the verbatim basmalah from 1:1 (`data.surahs[0].ayahs[0].text`,
   not the dump's top-level `bismillah` field which has a trailing U+0600)
   before ayah 1 of surahs 2–114 except 9 — exactly **112** prepends; 1:1 keeps
   its basmalah; 27:30's in-text basmalah is untouched. The prepended basmalah
   is part of the displayed ayah-1 run and has no own ayah marker or count;
   ayah ends remain 6,236.

5. **Font.** KFGQPC Nastaleeq Regular v0.10, `HafsNastaleeqVer10.otf`
   (254,020 bytes, sha256 `166b6dd86d76832ccef684a42ec6b0645ad6cc9b78f6041772ea3412138d2a69`),
   from `https://quranpedia.net/assets/fonts/arabic/HafsNastaleeqVer10.otf`
   (KFGQPC font, `http://fonts.qurancomplex.gov.sa/`). Its embedded name-table
   EULA grants free-of-cost use, copy and distribution provided the font is
   not sold, modified, altered, translated, reverse engineered, decompiled or
   disassembled. Ship it **unmodified, unsubsetted**, as
   `app/src/main/res/font/kfgqpc_nastaleeq.otf`, with the full EULA in
   `assets/licenses/KFGQPC-Nastaleeq-EULA.txt` and KFGQPC credit in Credits.
   The app stays free. Checked: every one of the 58 source characters is in
   the font cmap; the font maps Arabic-Indic digits U+0660–U+0669 to ornate
   ayah-number medallions that ligate multi-digit numbers into one medallion
   (all ayah numbers 1–286 verified as single medallions in HarfBuzz/Raqm), and
   maps U+06DD to an empty rosette. It lacks U+FD3E/U+FD3F.

6. **Ayah markers.** Script-specific, inserted by `composePageText` at the
   stored ayah-end offsets with the existing single-space rule:
   - Uthmani: unchanged `U+FD3F + Arabic-Indic digits + U+FD3E`.
   - Indo-Pak: Arabic-Indic digits alone (`٢٥٥`); the font draws the medallion.
   The source contains no U+0660–U+0669, U+06DD, U+FD3E/U+FD3F or PUA
   characters (validator enforces this), so marker digits cannot be confused
   with source text. Plain digits in the RTL run are an Arabic-number bidi
   span; no extra bidi controls are required (verified in Raqm; device check
   remains). No space is added inside the marker string.

7. **Assets.** Both scripts live side by side:
   `app/src/main/assets/quran/uthmani/pages/001..604.json` and
   `.../indopak/pages/001..604.json`. Page files bump to schema 2 and add
   `"script": "uthmani"|"indopak"`. Manifest bumps to schema 2. Uthmani page
   `page/juz/lines/ayahEnds` stay semantic-identical to the ADR 0006 build so
   existing saved character offsets remain valid. `lines` remain generated
   layout metadata (per-script font measurement, ≤15 slots; prototype confirms
   Indo-Pak fits ≤15) and are never displayed as fixed lines. Page and Juz and
   surah:ayah order are compared across scripts in the validator; character
   offsets are naturally per script.

8. **State schema v3.** `AppState` adds `script`; `font` remains the Uthmani
   font preference (dormant while Indo-Pak is active). Fresh state is
   Indo-Pak / Noto Naskh / text size 30. Decode:
   - v1/v2 → v3: `script = INDOPAK`, same page numbers, **both offsets reset to
     0** (offsets are script-specific), text size, font preference, completed
     pages, latch, nights, plan and plan start preserved. This makes the
     updated phone open in Indo-Pak rather than keeping the old script.
   - v3: requires a valid `script`; missing/unknown script is corrupt (backup
     raw blob, fresh v3 default). Unknown `font` still falls back to Noto Naskh
     (safe presentation preference, existing behaviour).
   - v4+: refused without overwriting; in-memory fresh default, no writes.
   - corrupt blob: unchanged backup-then-fresh path.

9. **Switching script.** Display applies the change immediately and persists
   one atomic v3 write: same page numbers, both `place.offset` and
   `alKahfPlace.offset` reset to 0, counts/plan/cycle untouched. The reader
   anchors the top of the current page, clears layout caches, and guards
   layout/scroll callbacks with script + generation so stale callbacks cannot
   write old offsets into the new script; pending position saves are cancelled.
   The current page asset in the target script is loaded before committing; if
   missing/corrupt the switch is aborted (never silently falls back to Uthmani).
   Documented cost: resetting the other (Al-Kahf or main) track's inline offset
   loses its exact intra-page spot while keeping its page. Scrolling forward
   after a switch follows the existing re-read rule (the switch itself credits
   or removes nothing).

10. **Typography.** Uthmani keeps line-height multiplier 1.7 and its three OFL
    fonts. Indo-Pak uses KFGQPC Nastaleeq with multiplier 2.05 (font metrics
    1.758 em ascent+descent, glyph range 1.818 em), text-size range 20–44sp
    unchanged. Device acceptance: no clipping/overlap/tofu at 20/30/44sp and
    low dimmer, correct joining and medallions; tune constant if the TECNO
    dark-room test shows crowding. Uthmani crispness (KFGQPC Uthmanic Hafs font
    + Uthmani typography tuning) is deliberately a separate later pass.

11. **Display sheet (ADR 0006 visual system kept).** Add a "Script" section
    above "Arabic font": two 48dp selectable rows `Indo-Pak` / `Uthmani` with
    radio/selected semantics, check icon and accent border (not colour alone).
    "Arabic font" lists fonts for the active script: Uthmani keeps three
    selectable rows; Indo-Pak shows one non-interactive selected row,
    `KFGQPC Nastaleeq`, with accessible selected label. Content area scrolls
    below a pinned Display/Done header so Done, back and scrim stay reachable
    on small/landscape screens. All close paths keep the applied choice. No new
    screen, settings, icon or palette token; UI chrome stays English/Latin
    digits in Literata/Source Sans 3, so no other screen uses Arabic-Indic
    digits.

12. **Credits/offline.** Credits adds Quranpedia.net (dump version 2026-12-16,
    link, free-in-apps terms) and KFGQPC Nastaleeq (v0.10, EULA summary,
    credit, link); full licence texts are bundled under `assets/licenses/`.
    Existing source links remain external-browser links; the app itself has
    no INTERNET permission and no licence viewer screen is added (out of
    scope; URLs are also shown as text in `SOURCES.md` and licence files).

13. **Out of scope for this change:** Uthmani crispness/font (KFGQPC Uthmanic
    Hafs) and typography tuning; additional Indo-Pak fonts; Home life pass;
    accidental long-swipe rejection; Witr/duas; launcher icon; release,
    signing, remote, submission; translations; changing Juz/khatm/night/plan
    rules; generating/editing Quran text; QF/quran.com API or content sync.

## Consequences and verification

- Existing Uthmani assets keep the same lines/ayahEnds so saved offsets stay
  valid; the asset path moves under `quran/uthmani/pages/` with schema 2.
- Tools: `build_quran_assets.py` builds both scripts from pinned sources;
  `validate_quran_assets.py` checks both sets (604 pages each, schema/script,
  Juz, ≤15 slots, verbatim tokens, basmalah rules, ayah ends, markers in
  composed text and offset bounds, shared page/Juz/surah:ayah mapping, font
  cmap coverage, licences/checksums including the .otf, reports total asset
  size over all nested page/font/licence files with no hard cap (the user
  retired the 10 MB gate on 2026-12-16; keep assets lightweight but do not
  block useful features over a few MB). `SOURCES.md` pins Quranpedia and KFGQPC
  sources with versions, URLs, licences and checksums.
- JVM tests cover codec v3 round-trip/migration(→Indo-Pak, offsets 0, history
  kept)/strict script/unknown newer, engine `setScript` (pages kept, both
  offsets reset, counts/latch/plan untouched, Al-Kahf and Khatm-complete
  paths), page assets schema/script and script-specific markers/composition.
- Emulator API 30/35: app launches, Indo-Pak page renders with KFGQPC
  medallions, script switch updates text and survives restart; APK font entry
  hash equals the pinned OTF (unmodified EULA compliance). TECNO Spark 20 Pro
  (Android 13 API 33) on-device checks (2026-12-16): v2->v3 upgrade opened
  Indo-Pak page 3, switch/persistence and scroll counting wrote v3, Al-Kahf
  page 297 opened top at Page 5 of 12, 30sp/44sp rendered cleanly, Display
  sheet portrait/landscape verified (Display/Done header pinned after a
  landscape scroll bug); test state restored to backup afterwards. Remaining
  dark-room acceptance: 20sp, dimmer extremes/restore, long fling/process
  death, final default lock.
- Update `state.md`, `design.md`, `AGENTS.md`, `GLOSSARY.md`, `SOURCES.md`,
  `README.md` and amend ADR 0004/0006 notes.

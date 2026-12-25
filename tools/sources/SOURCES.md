# Pinned Quran data sources (ADR 0004 / ADR 0005 / ADR 0007)

All third-party files used to build Shabgah's offline page assets are pinned
here. Checksums are enforced by `tools/validate_quran_assets.py` and recorded
again in `app/src/main/assets/quran/manifest.json`. Runtime/licence notices are
bundled in `app/src/main/assets/licenses/`.

Two scripts share the 604-page Madani mapping: Uthmani (QUL QPC Hafs text +
KFGQPC Hafs) and Indo-Pak (Quranpedia Hafs Nastaliq + KFGQPC Nastaleeq), per
ADR 0007 as amended 2026-12-25 (Tanzil v1.1 removed after the QPC migration).

## QPC Hafs Quran Script (Uthmani, QUL ayah-by-ayah JSON)

- File: `tools/sources/qpc-hafs/qpc-hafs.json`
- Source: QUL (Quranic Universal Library) resource
  https://qul.tarteel.ai/resources/quran-script/qpc-hafs-script-ayah-by-ayah
  (download `/resources/quran-script/qpc-hafs-script-ayah-by-ayah/download/143`);
  retrieved 2026-12-24; QUL version/update 2025-05-27.
- Document: QPC Hafs Quran Script, ayah by ayah; 114 surahs / 6236 ayat;
  records keyed `surah:ayah` with id 1..6236; Unicode text from the King Fahd
  Glorious Quran Printing Complex.
- License: KFGQPC font licence (King Fahd Glorious Quran Printing Complex,
  https://qurancomplex.gov.sa/fonts) — free use, copy and distribution
  including in apps; may not be sold or modified; keep the text unmodified and
  credit KFGQPC. Notice shipped in
  `app/src/main/assets/licenses/QPC-Hafs-Text.txt`.
- SHA-256: `93864197a949dac54f324875f41348875455bb138b7abdfde43daefe87230403`
- Used: verse text verbatim after mechanical layout preparation: the trailing
  embedded separator (NBSP; one record uses a plain space) + Arabic-Indic ayah
  number is stripped (replaced by Shabgah's own bare digit markers), internal
  NBSP separators after `U+06DE` are normalized to ordinary spaces, and the
  verbatim 1:1 basmalah is prepended before ayah 1 of exactly 112 surahs
  (2..114 except 9; 27:30 in-text basmalah untouched). QPC text has zero
  `U+06DF`, 15 `U+06E9` sajda signs, 199 `U+06DE` rub ornaments and no PUA.
  All page line breaks are generated; every page's tokens reconstruct this
  source plus the normalized prefix.

## Quranpedia Hafs Nastaliq text (Indo-Pak, dump version 2026-12-16)

- File: `tools/sources/quranpedia/hafs-nastaliq-2026-12-16.json.gz`
- Document: مصحف حفص نستعليق (KFGQPC Hafs Nastaliq), 114 surahs / 6236 ayat,
  contiguous Hafs numbering; description says from King Fahd Complex, not
  conforming to a printed edition.
- Source: https://quranpedia.net/ (dump file
  https://api.quranpedia.net/dumps/mushafs-3.json.gz); retrieved 2026-12-16;
  embedded `license.version` = `2026-12-16`.
- License: Quranpedia.net data licence — free to use inside apps, websites and
  research tools with no attribution required (a link is appreciated);
  republishing the data in full or in part as a downloadable
  database/dataset requires crediting Quranpedia.net with a link and stating
  this dump's version; content is continuously corrected and provided as-is.
  Shabgah credits Quranpedia.net + dump version 2026-12-16 in Credits,
  `assets/licenses/Quranpedia-Hafs-Nastaliq.txt` and `manifest.json`.
- SHA-256: `b9d9ed60f4c8a75056cfd8c5e4d57ec16ee82d1956ce6ee500a17d977227445a`
- Used: verse text verbatim. Ignored: the dump's own 610-page `page_number`
  pagination, juz/ruku fields and PUA `marker` glyph. Shabgah maps ayat onto
  the quran-meta 604-page Madani mapping, prepends the verbatim 1:1 basmalah
  before ayah 1 of exactly 112 surahs (2..114 except 9; 27:30's in-text
  basmalah untouched; no own marker/count for the prefix), and adds its own
  Arabic-Indic-digit ayah markers (drawn as KFGQPC medallions). The source
  contains no U+0660–U+0669, U+06DD, U+FD3E/U+FD3F or PUA characters
  (validator enforces), so digits belong only to markers. Orthography is
  genuine Indo-Pak (e.g. `الصَّلٰوةَ`, `هُدًي`), KFGQPC conventions; it is not
  byte-identical to quran.com's IndoPak encoding.

## KFGQPC Nastaleeq font (Indo-Pak default)

- File bundled at `app/src/main/res/font/kfgqpc_nastaleeq.otf`
- Metadata: KFGQPC Nastaleeq Regular, Version 0.10 (file name
  `HafsNastaleeqVer10.otf`); Copyright (c) 2010 King Fahd Glorious Quran
  Printing Complex (KFGQPC), ISBN 978-603-8187-36-4, Accession 1438/1338;
  designer credit Alif Lam Mim Tech. (Ashfaq A. Niazi).
- Source: https://quranpedia.net/assets/fonts/arabic/HafsNastaleeqVer10.otf
  (KFGQPC font; http://fonts.qurancomplex.gov.sa/); retrieved 2026-12-16.
- License: embedded KFGQPC Electronic End-User License Agreement — free of
  cost permission to use, copy and distribute the font; the font may not be
  sold, modified, altered, translated, reverse engineered, decompiled or
  disassembled; provided as-is; KFGQPC retains ownership. Full EULA shipped in
  `assets/licenses/KFGQPC-Nastaleeq-EULA.txt` (also embedded in the font name
  table). Ship unmodified and unsubsetted; the app stays free. Verified APK
  entry hash equals this file under Gradle assembly.
- SHA-256: `166b6dd86d76832ccef684a42ec6b0645ad6cc9b78f6041772ea3412138d2a69`
- Coverage (fontTools cmap): all 58 source characters + space and Arabic-Indic
  digits U+0660–U+0669 and U+06DD. Maps Arabic-Indic digits to ornate
  ayah-number medallions; every number 1..286 shapes into one medallion in
  HarfBuzz/Raqm. Lacks U+FD3E/U+FD3F. No subsetting/modification.

## quran-meta Hafs metadata lists

- Files: `tools/sources/quran-meta/HafsLists.ts`,
  `tools/sources/quran-meta/LICENSE`
- Source: https://github.com/quran-center/quran-meta
- Pinned commit: `a7b9fd09792aa290b8c706c1310ff5a02c528842` (package version 7.1.0)
- Used: `PageList`, `JuzList` and `SurahList` boundaries only (no optional
  runtime package). Four shared page-based Juz boundaries are cross-checked
  against the corrected table in `domain/JuzPages.kt`.
- License: MIT (notice shipped in
  `app/src/main/assets/licenses/quran-meta-MIT.txt`).
- `HafsLists.ts` SHA-256:
  `12f33df1060dfa4a6f458898cfa180ebab66a6eefa83ae98da6eb160fbe6f0a4`
- `LICENSE` SHA-256:
  `be86fd2adaf7924b2670cb20ef8984f72fc83ae1eae8bd1abc91b33bbab54381`

## Scheherazade New font

- File bundled at `app/src/main/res/font/scheherazade_new.ttf`
- Upstream: https://github.com/silnrsi/font-scheherazade, release v4.500
  (`ScheherazadeNew-Regular.ttf`).
- Font metadata version: `4.500`; Copyright (c) 1994-2026 SIL Global, with
  Reserved Font Names "Scheherazade" and "SIL".
- License: SIL Open Font License 1.1 (full text in
  `app/src/main/assets/licenses/ScheherazadeNew-OFL.txt`).
- SHA-256: `794bac8dc9e83d1d620bc471ea694f5f31d0965ce8006490a79dfc51a2d283b3`

## KFGQPC HAFS Uthmanic Script v2.2 (Uthmani face)

- File bundled at `app/src/main/res/font/uthmanic_hafs.ttf` (297,700 bytes).
- Source: QUL (Quranic Universal Library) KFGQPC Hafs font resource
  (`https://qul.tarteel.ai/resources/font/qpc-hafs-font`), retrieved
  2026-12-24; font metadata: KFGQPC HAFS Uthmanic Script, Version 2.2,
  ISBN 978-603-8010-15-0, Accession No. 1430/7278.
- License: embedded KFGQPC Electronic End-User License Agreement — free use,
  copy and distribution of the unmodified font; no selling, modification,
  reverse engineering; provided as-is. Full notice shipped in
  `app/src/main/assets/licenses/KFGQPC-Hafs-EULA.txt`.
- SHA-256: `aa68bffce289b4c0ebac68e90502eb69e42356abcd1603cb2b8e99c2c723f145`.
- Covers all QPC Hafs Uthmani page characters plus Arabic-Indic digits used
  by bare digit markers (and maps digit runs to compact ayah medallions).
  Not subsetted. Default Uthmani face; Scheherazade New is the alternate
  Uthmani face and also covers all QPC characters.

## UI Latin fonts (design.md tokens)

- **Literata** variable font (`app/src/main/res/font/literata.ttf`), version
  3.103; source https://raw.githubusercontent.com/google/fonts/main/ofl/literata/Literata%5Bopsz%2Cwght%5D.ttf ;
  copyright 2017 The Literata Project Authors; SIL OFL 1.1 (OFL text in
  `app/src/main/assets/licenses/Literata-OFL.txt`).
  SHA-256: `b41138c9373112f32abb589cc22e8674b06ed4048b0c513be922bdd26f274440`
- **Source Sans 3** variable font (`app/src/main/res/font/source_sans_3.ttf`),
  version 3.052; source https://raw.githubusercontent.com/google/fonts/main/ofl/sourcesans3/SourceSans3%5Bwght%5D.ttf ;
  copyright 2023 Adobe (Reserved Font Name 'Source'); SIL OFL 1.1 (OFL text in
  `app/src/main/assets/licenses/SourceSans3-OFL.txt`).
  SHA-256: `042fe2cc0b933e328410d7acbd0aa6a1873dca5aef81875f4bc214b08825c7b9`
- Font variation axes are pinned in Compose (`wght` 400/500/600) so the
  variable defaults (notably Source Sans 3's 200 default) cannot render too
  thin. Both remain provisional with the Arabic face until the TECNO
  dark-room test; tokens/budget include them.

## Reproducing the generated assets

Requirements: Python 3, Pillow with Raqm (for shaping-aware width measurement)
and fontTools (for reading the KFGQPC cmap/EULA); no network is needed (sources
are pinned). Verified with the local Python 3 / Pillow 10.2.0 (+Raqm) / fontTools 4.60.1
install; build and validation are offline.

```sh
python3 tools/build_quran_assets.py
python3 tools/validate_quran_assets.py
```

The build writes 604 compact JSON page files per script under
`app/src/main/assets/quran/{uthmani,indopak}/pages/`, the manifest schema 2,
licence notices and `tools/sources/CHECKSUMS.sha256`. Validation checks both
scripts: 114 surahs, 6236 ayat, 604 pages, corrected Juz table/shared pages,
Al-Kahf 293–304, canonical 62 ayat for pages 62–69, `<=15` logical line slots
per page, verbatim token reconstruction per source, Indo-Pak basmalah prefix
rules (112 prepends, 27:30 untouched), exact ayahEnds per script, composed
text with inserted script markers, identical page/Juz/surah:ayah mapping
across scripts, font cmap coverage, licence notices, source checksums
(including the .otf), unexpected-file checks and reports total size (both
page sets + fonts + licences; no hard cap — keep it lightweight without
blocking useful features over a few MB). The dual-script build reported
~5.8 MB uncompressed / ~2.4 MB gzip at the time of writing.

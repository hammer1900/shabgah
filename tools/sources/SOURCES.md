# Pinned Quran data sources (ADR 0004 / ADR 0005 / ADR 0007)

All third-party files used to build Shabgah's offline page assets are pinned
here. Checksums are enforced by `tools/validate_quran_assets.py` and recorded
again in `app/src/main/assets/quran/manifest.json`. Runtime/licence notices are
bundled in `app/src/main/assets/licenses/`.

Two scripts share the 604-page Madani mapping: Uthmani (Tanzil + Amiri Quran
layout reference) and Indo-Pak (Quranpedia Hafs Nastaliq + KFGQPC Nastaleeq),
per ADR 0007.

## Tanzil Quran Text (Uthmani, Version 1.1)

- File: `tools/sources/tanzil/tanzil-uthmani-v1.1.txt`
- Source: https://tanzil.net/ (download page https://tanzil.net/download/)
- Retrieved: 2026-12-15
- Options used: Uthmani, output `txt` with aya numbers (prefix `surah|ayah|`),
  pause marks included, sajdah signs included, tatweel included.
- License: Creative Commons Attribution 3.0 (verbatim copies only; copyright
  and terms block kept in the file; attribution + link to tanzil.net + notice
  shipped in `app/src/main/assets/licenses/Tanzil-Quran-Text.txt`).
- SHA-256: `6933e133dd56db778c801bf738848454e43648105a151e8d84d86a7cae39ec5f`

The generated page layout is derived from this text verbatim (only logical line
breaks and typographic ayah end markers are added; text words/symbols are
unchanged). Validation reconstructs every page's tokens against this source.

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

## Amiri Quran font

- File bundled at `app/src/main/res/font/amiri_quran.ttf`
- Upstream: https://www.amirifont.org / https://github.com/aliftype/amiri
- Local unmodified copy from Debian package `fonts-hosny-amiri` version
  `1.000-1` (`/usr/share/fonts/opentype/fonts-hosny-amiri/AmiriQuran.ttf`).
- Font metadata version: `1.000`; Copyright 2010-2022 The Amiri Project
  Authors.
- License: SIL Open Font License 1.1 (full text in
  `app/src/main/assets/licenses/AmiriQuran-OFL.txt`).
- SHA-256: `ed4be0345b66d092294140096e10296ba829e6de4f12dbeb1d882c2acc4571cc`
- Plain monochrome only; never the Colored/tajweed variant. No KFGQPC/QPC or
  Ahsanul Bayan font/data is bundled.

## Noto Naskh Arabic font

- File bundled at `app/src/main/res/font/noto_naskh_arabic.ttf`
- Upstream: https://github.com/notofonts/arabic (Debian package
  `fonts-noto-core`, unmodified `NotoNaskhArabic-Regular.ttf`).
- Font metadata version: `2.004`; Copyright 2019-2020 Google LLC.
- License: SIL Open Font License 1.1 (full text in
  `app/src/main/assets/licenses/NotoNaskhArabic-OFL.txt`).
- SHA-256: `8c67eaa2f0086872628fc3f7f760386f83c8be5c5e9a1ba3a38891237b2ac7cb` (see CHECKSUMS).

## Scheherazade New font

- File bundled at `app/src/main/res/font/scheherazade_new.ttf`
- Upstream: https://github.com/silnrsi/font-scheherazade, release v4.500
  (`ScheherazadeNew-Regular.ttf`).
- Font metadata version: `4.500`; Copyright (c) 1994-2026 SIL Global, with
  Reserved Font Names "Scheherazade" and "SIL".
- License: SIL Open Font License 1.1 (full text in
  `app/src/main/assets/licenses/ScheherazadeNew-OFL.txt`).
- SHA-256: `794bac8dc9e83d1d620bc471ea694f5f31d0965ce8006490a79dfc51a2d283b3`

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

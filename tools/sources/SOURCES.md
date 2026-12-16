# Pinned Quran data sources (ADR 0004 / ADR 0005)

All third-party files used to build Shabgah's offline page assets are pinned
here. Checksums are enforced by `tools/validate_quran_assets.py` and recorded
again in `app/src/main/assets/quran/manifest.json`. Runtime/licence notices are
bundled in `app/src/main/assets/licenses/`.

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

Requirements: Python 3, Pillow with Raqm (for shaping-aware width measurement),
fontTools only if inspecting the font; no network is needed (sources are
pinned).

```sh
python3 tools/build_quran_assets.py
python3 tools/validate_quran_assets.py
```

The build writes 604 compact JSON page files under
`app/src/main/assets/quran/pages/`, the manifest, licence notices and
`tools/sources/CHECKSUMS.sha256`. Validation checks 114 surahs, 6236 ayat, 604
pages, corrected Juz table/shared pages, Al-Kahf 293–304, canonical 62 ayat for
pages 62–69, `<=15` logical line slots per page, verbatim token reconstruction,
licence notices, source checksums and the `<=10 MB` asset budget. The final
build reported 1.8 MB uncompressed / 0.7 MB gzip for page/layout/font/licence
assets (budget 10 MB).

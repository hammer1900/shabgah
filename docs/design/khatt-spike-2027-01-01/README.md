# Digital Khatt spike — 2027-01-01 (test-first, durable record)

Owner call: test it before deciding. This folder is the durable artifact —
do not re-run this investigation from scratch; read this + the 2027-01-01
decision log in `docs/state.md` first.

## Candidate pinned (spike only, binary NOT committed to the app)

- Font: `DigitalKhatt IndoPak Regular` (internal name), OTF, 494,828 bytes,
  sha256 `59a5e78c530de236a365354d558b37706f37d782f7ee95c3c9b7fe9e0fad042a`
- Source: https://fonts.quran.ws/assets/fonts/digital-khatt-indopak.otf
  (QUL "Digital Khatt Indopak font" listing; upstream repo
  https://github.com/DigitalKhatt/indopakfont — note: repo holds MetaFont
  sources, no binary, which is why the QUL/fonts.quran.ws binary was used)
- Licence: SIL OFL-1.1 per the font's internal name table and the GitHub
  LICENSE (Copyright © 2024-2025 Amine Anane / Tarteel Inc.)
- This is NOT the old DigitalKhatt JS/WASM typesetting (MIT code, PUA/WASM
  text) rejected earlier — same name, different project.

## Method

- fontTools cmap diff vs every character in
  `app/src/main/assets/quran/indopak/pages/*.json` (+ Arabic-Indic digits,
  sajda sign, Witr/dua texts).
- Pillow + Raqm renders (same shaping family as Android) of real asset
  lines in current KFGQPC Nastaleeq vs Digital Khatt, saved as
  `compare.png` / `zoom.png` in this folder.
- Paired bundle text (`https://fonts.quran.ws/bundles/digital-khatt-indopak/quran.txt`)
  cmap/encoding check.

## Results

Font cmap: 96 codepoints. Missing vs our Indo-Pak assets:

| Codepoint | Mark | Occurrences in assets |
|---|---|---|
| U+0658 | noon ghunna | 3,027 |
| U+06E3 | small low seen | 546 |
| U+06E0 | small high upright zero | 25 |
| U+06E1 | small high dotless head of khah | 1 |

Also missing: U+060C Arabic comma (Witr Qunoot commas break).

Renders show: missing marks appear as `؟` (.notdef); ayah digits are plain
small numerals with no medallions (current KFGQPC draws medallions).
Style itself is upright/compact (printed-mushaf-like) vs current flowing
Nastaleeq — preference is the owner's TECNO call, but it is moot below.

### Verdict A — font-only swap onto current text: FAIL

Marks break everywhere (3,598 occurrences). Unusable for Quran text.
(Android system fallback might substitute the marks, but that is unproven,
would mix styles, and does not fix the digit medallions.)

### Verdict B — paired Digital Khatt text + font: encoding viable, big project

Bundle text uses none of the 4 missing codepoints; font-missing set is
only ASCII digit/colon separators + U+06D7. Adopting it means a **third
604-page script asset set** (new text encoding, validator, opener/sajda/
anchor tests ×3 scripts) — the full migration the owner wanted to avoid.
Bundle-text licence is not yet pinned in `tools/sources/SOURCES.md`
(third-party summaries say MIT for Digital Khatt text; verify before use).

## Decision recorded

Progress was never at risk in either path (progress/plan/nights are
page-based; resume mark is canonical surah/ayah). The choice is purely
cost vs look: **park Khatt and keep current KFGQPC Nastaleeq Indo-Pak**,
unless the owner personally prefers the Khatt look enough to fund the
third-script project. No app code, assets, schema or fonts changed.

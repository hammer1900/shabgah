#!/usr/bin/env python3
"""Validate the generated Shabgah Quran assets and their source/licence gates.

Checks:
- pinned Tanzil Uthmani v1.1 text: 114 surahs, 6236 ayat, copyright block
- quran-meta Hafs lists: 604 pages, 30 Juz, Surah boundaries
- corrected page-based Juz table in domain/JuzPages.kt (all 30 ranges/counts,
  shared pages 62/121/201/502 assigned to later Juz, shared boundaries)
- Al-Kahf track pages 293-304 and p293/p304 boundaries
- canonical pages 62-69 = 62 ayat
- every generated page: 1..604, <=15 logical line slots, ayah end offsets,
  exact verbatim reconstruction of the page's Tanzil text tokens
- manifest and source checksums match pinned files
- licence notices are present
- total text/layout/font/licence asset size <=10 MB (uncompressed and gzip)
"""

from __future__ import annotations

import gzip
import hashlib
import json
import sys
from pathlib import Path

from quran_common import (
    AL_KAHF_END_PAGE,
    AL_KAHF_START_PAGE,
    CANONICAL_AYAT,
    CANONICAL_TOTAL_PAGES,
    CHECKSUMS_PATH,
    FONT_SOURCE,
    LICENSES_DIR,
    MANIFEST_PATH,
    MAX_LINE_SLOTS,
    MUSHAF_FONT_SOURCES,
    PAGES_DIR,
    REPO_ROOT,
    UI_FONT_SOURCES,
    ValidationError,
    juz_of_page,
    page_ayat,
    sha256_file,
    validate_source_invariants,
)

ASSET_BUDGET_BYTES = 10 * 1024 * 1024


def check(condition: bool, message: str) -> None:
    if not condition:
        raise ValidationError(message)


def validate_pages(
    ayat: dict[tuple[int, int], str],
    meta: dict[str, object],
    ranges: list[tuple[int, int, int]],
) -> tuple[int, int]:
    pages = page_ayat(meta)
    files = sorted(PAGES_DIR.glob("*.json"))
    check(len(files) == 604, f"Expected 604 page JSON files, found {len(files)}")
    expected_names = {f"{page:03d}.json" for page in range(1, 605)}
    check(
        {p.name for p in files} == expected_names,
        "Page asset filenames are not exactly 001.json..604.json",
    )

    max_lines = 0
    total_ayah_ends = 0
    for page in range(1, 605):
        path = PAGES_DIR / f"{page:03d}.json"
        try:
            record = json.loads(path.read_text(encoding="utf-8"))
        except Exception as exc:
            raise ValidationError(f"Page {page} JSON parse failed: {exc}") from exc
        check(record.get("schema") == 1, f"Page {page} has wrong schema")
        check(record.get("page") == page, f"Page {page} has mismatched page field")
        check(
            record.get("juz") == juz_of_page(ranges, page),
            f"Page {page} has mismatched juz field",
        )
        lines = record.get("lines")
        check(isinstance(lines, list) and lines, f"Page {page} has no lines")
        check(
            len(lines) <= MAX_LINE_SLOTS,
            f"Page {page} has {len(lines)} line slots (max {MAX_LINE_SLOTS})",
        )
        max_lines = max(max_lines, len(lines))
        check(
            all(isinstance(line, str) and line and "\n" not in line for line in lines),
            f"Page {page} has an invalid line string",
        )

        expected_words: list[str] = []
        expected_end_tokens: list[tuple[tuple[int, int], int]] = []
        for surah, ayah in pages[page]:
            words = ayat[(surah, ayah)].split(" ")
            expected_words.extend(words)
            expected_end_tokens.append(((surah, ayah), len(expected_words) - 1))

        actual_words: list[str] = []
        token_locations: list[tuple[int, int]] = []  # (line index, char offset after word)
        for line_index, line in enumerate(lines):
            line_words = line.split(" ")
            check(all(line_words), f"Page {page} line {line_index} has empty token")
            offset = 0
            for word in line_words:
                offset += len(word)
                actual_words.append(word)
                token_locations.append((line_index, offset))
                offset += 1  # separator space
        check(
            actual_words == expected_words,
            f"Page {page} text tokens do not reconstruct Tanzil text verbatim",
        )

        expected_ends = []
        for (surah, ayah), token_index in expected_end_tokens:
            line_index, offset = token_locations[token_index]
            expected_ends.append(
                {
                    "surah": surah,
                    "ayah": ayah,
                    "line": line_index,
                    "offset": offset,
                }
            )
        check(
            record.get("ayahEnds") == expected_ends,
            f"Page {page} ayah end positions do not match its lines/text",
        )
        total_ayah_ends += len(expected_ends)
    check(total_ayah_ends == 6236, "Page ayah ends do not total 6236")
    return max_lines, total_ayah_ends


def validate_manifest_and_checksums() -> None:
    check(MANIFEST_PATH.is_file(), "quran/manifest.json is missing")
    manifest = json.loads(MANIFEST_PATH.read_text(encoding="utf-8"))
    check(manifest.get("schema") == 1, "Manifest schema is not 1")
    check(manifest.get("pageCount") == 604, "Manifest pageCount != 604")
    check(manifest.get("juzCount") == 30, "Manifest juzCount != 30")
    check(manifest.get("surahCount") == 114, "Manifest surahCount != 114")
    check(manifest.get("ayahCount") == 6236, "Manifest ayahCount != 6236")
    check(manifest.get("maxLineSlots") == 15, "Manifest maxLineSlots != 15")
    check(
        manifest.get("tanzil", {}).get("version") == "1.1",
        "Manifest does not pin Tanzil v1.1",
    )
    check(
        manifest.get("tanzil", {}).get("sha256") == sha256_file(REPO_ROOT / "tools/sources/tanzil/tanzil-uthmani-v1.1.txt"),
        "Tanzil source sha256 mismatch",
    )
    check(
        manifest.get("quranMeta", {}).get("sha256")
        == sha256_file(REPO_ROOT / "tools/sources/quran-meta/HafsLists.ts"),
        "quran-meta source sha256 mismatch",
    )
    check(
        manifest.get("font", {}).get("sha256") == sha256_file(FONT_SOURCE),
        "Amiri Quran font sha256 mismatch",
    )
    mushaf_fonts = {item["name"]: item for item in manifest.get("mushafFonts", [])}
    for name, path in MUSHAF_FONT_SOURCES.items():
        check(name in mushaf_fonts, f"Manifest mushafFonts missing {name}")
        check(
            mushaf_fonts[name].get("sha256") == sha256_file(path),
            f"{name} font sha256 mismatch",
        )
    ui_fonts = {item["name"]: item for item in manifest.get("uiFonts", [])}
    for name, path in UI_FONT_SOURCES.items():
        check(name in ui_fonts, f"Manifest uiFonts missing {name}")
        check(
            ui_fonts[name].get("sha256") == sha256_file(path),
            f"{name} font sha256 mismatch",
        )
    check(
        manifest.get("quranMeta", {}).get("commit")
        == "a7b9fd09792aa290b8c706c1310ff5a02c528842",
        "quran-meta commit pin mismatch",
    )

    check(CHECKSUMS_PATH.is_file(), "tools/sources/CHECKSUMS.sha256 is missing")
    recorded: dict[str, str] = {}
    for line in CHECKSUMS_PATH.read_text(encoding="utf-8").splitlines():
        if not line.strip():
            continue
        digest, rel = line.split(None, 1)
        recorded[rel.strip()] = digest
    expected_sources = {
        "tools/sources/tanzil/tanzil-uthmani-v1.1.txt": REPO_ROOT
        / "tools/sources/tanzil/tanzil-uthmani-v1.1.txt",
        "tools/sources/quran-meta/HafsLists.ts": REPO_ROOT
        / "tools/sources/quran-meta/HafsLists.ts",
        "tools/sources/quran-meta/LICENSE": REPO_ROOT
        / "tools/sources/quran-meta/LICENSE",
        "app/src/main/res/font/amiri_quran.ttf": FONT_SOURCE,
        "app/src/main/res/font/noto_naskh_arabic.ttf": MUSHAF_FONT_SOURCES[
            "Noto Naskh Arabic"
        ],
        "app/src/main/res/font/scheherazade_new.ttf": MUSHAF_FONT_SOURCES[
            "Scheherazade New"
        ],
        "app/src/main/res/font/literata.ttf": UI_FONT_SOURCES["Literata"],
        "app/src/main/res/font/source_sans_3.ttf": UI_FONT_SOURCES["Source Sans 3"],
    }
    for rel, path in expected_sources.items():
        check(rel in recorded, f"Source checksum missing for {rel}")
        check(recorded[rel] == sha256_file(path), f"Source checksum drifted for {rel}")

    for licence in (
        "Tanzil-Quran-Text.txt",
        "quran-meta-MIT.txt",
        "AmiriQuran-OFL.txt",
        "NotoNaskhArabic-OFL.txt",
        "ScheherazadeNew-OFL.txt",
        "Literata-OFL.txt",
        "SourceSans3-OFL.txt",
    ):
        path = LICENSES_DIR / licence
        check(path.is_file() and path.stat().st_size > 100, f"Licence notice missing: {licence}")
    for licence in (
        "Literata-OFL.txt",
        "SourceSans3-OFL.txt",
        "NotoNaskhArabic-OFL.txt",
        "ScheherazadeNew-OFL.txt",
    ):
        notice = (LICENSES_DIR / licence).read_text(encoding="utf-8")
        check("SIL OPEN FONT LICENSE" in notice, f"{licence} lacks OFL text")
    tanzil_notice = (LICENSES_DIR / "Tanzil-Quran-Text.txt").read_text(encoding="utf-8")
    for needle in (
        "Tanzil Quran Text",
        "Copyright (C) 2007-2026 Tanzil Project",
        "Creative Commons Attribution 3.0",
        "tanzil.net",
    ):
        check(needle in tanzil_notice, f"Tanzil notice lacks {needle!r}")
    meta_notice = (LICENSES_DIR / "quran-meta-MIT.txt").read_text(encoding="utf-8")
    check("MIT License" in meta_notice and "a7b9fd" in meta_notice, "quran-meta notice incomplete")
    font_notice = (LICENSES_DIR / "AmiriQuran-OFL.txt").read_text(encoding="utf-8")
    check(
        "SIL OPEN FONT LICENSE" in font_notice and "Amiri" in font_notice,
        "Amiri Quran OFL notice incomplete",
    )


def asset_size_report() -> tuple[int, int]:
    paths: list[Path] = []
    paths.extend(sorted(PAGES_DIR.glob("*.json")))
    paths.append(MANIFEST_PATH)
    paths.extend(sorted(LICENSES_DIR.glob("*")))
    paths.extend(sorted((REPO_ROOT / "app" / "src" / "main" / "res" / "font").glob("*.ttf")))
    total = 0
    compressed = 0
    for path in paths:
        if not path.is_file():
            continue
        data = path.read_bytes()
        total += len(data)
        compressed += len(gzip.compress(data, compresslevel=9))
    check(total <= ASSET_BUDGET_BYTES, f"Assets exceed 10 MB: {total} bytes")
    check(compressed <= ASSET_BUDGET_BYTES, f"Compressed assets exceed 10 MB: {compressed} bytes")
    return total, compressed


def main() -> int:
    ayat, meta, ranges = validate_source_invariants()
    pages = page_ayat(meta)
    max_lines, total_ends = validate_pages(ayat, meta, ranges)
    validate_manifest_and_checksums()
    total, compressed = asset_size_report()

    aggregate = hashlib.sha256()
    for path in sorted(PAGES_DIR.glob("*.json")):
        aggregate.update(path.read_bytes())
    print("Shabgah Quran asset validation: OK")
    print(f"  Surahs: {len(meta['surahs'])}  Ayat: {len(ayat)}  Pages: {len(pages)}  Juz: {len(ranges)}")
    print(f"  Page ayah end markers: {total_ends}")
    print(f"  Max logical line slots per page: {max_lines} (limit {MAX_LINE_SLOTS})")
    print(
        "  Al-Kahf track: pages "
        f"{AL_KAHF_START_PAGE}-{AL_KAHF_END_PAGE} (18:1..18:110, 12 pages)"
    )
    print(
        f"  Canonical pages {CANONICAL_TOTAL_PAGES.start}-{CANONICAL_TOTAL_PAGES.stop - 1}: "
        f"{sum(len(pages[p]) for p in CANONICAL_TOTAL_PAGES)} ayat (expected {CANONICAL_AYAT})"
    )
    print("  Shared boundary pages: 62, 121, 201, 502 (assigned to later Juz)")
    print(f"  Asset size: {total / 1024:.1f} KiB uncompressed, {compressed / 1024:.1f} KiB gzip (budget 10240 KiB)")
    print(f"  Page assets aggregate sha256: {aggregate.hexdigest()}")
    print(f"  Font sha256: {sha256_file(FONT_SOURCE)}")
    return 0


if __name__ == "__main__":
    try:
        sys.exit(main())
    except ValidationError as error:
        print(f"VALIDATION FAILED: {error}", file=sys.stderr)
        sys.exit(1)

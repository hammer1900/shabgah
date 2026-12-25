#!/usr/bin/env python3
"""Validate the generated Shabgah Quran assets and their source/licence gates.

ADR 0007 (dual script) checks:
- pinned QUL QPC Hafs Uthmani JSON: 114 surahs, 6236 ayat, basmalah prepends
- pinned Quranpedia Hafs Nastaliq dump (version 2026-12-16): 114 surahs,
  6236 ayat, contiguous numbering, no forbidden marker chars (U+0660-0669,
  U+06DD, U+FD3E/FD3F, PUA), basmalah rules (112 prepends; not surah 1 or 9;
  27:30 in-text basmalah untouched), KFGQPC cmap covers every source char plus
  all Arabic-Indic digits used by markers
- quran-meta Hafs lists: 604 pages, 30 Juz, Surah boundaries
- corrected page-based Juz table in domain/JuzPages.kt
- Al-Kahf track pages 293-304 and p293/p304 boundaries
- canonical pages 62-69 = 62 ayat
- for each script (uthmani, indopak): 604 page files, schema 2 + script field,
  page/juz fields, <=15 logical line slots, ayahEnds exact line/offset match,
  verbatim token reconstruction against that script's source, composed text
  with inserted script-specific markers, 6236 ayah ends
- cross-script: same page/Juz mapping and same ordered (surah, ayah) per page
  (character offsets are per script)
- manifest schema 2 and source checksums match pinned files (incl. .otf)
- licence notices are present and complete
- total text/layout/font/licence asset size is reported (no hard cap; keep
  the app lightweight but do not block useful features over a few MB),
  including both page sets and the .otf font; unexpected files fail
"""

from __future__ import annotations

import gzip
import hashlib
import json
import sys
from pathlib import Path

from fontTools.ttLib import TTFont

from quran_common import (
    AL_KAHF_END_PAGE,
    AL_KAHF_START_PAGE,
    CANONICAL_AYAT,
    CANONICAL_TOTAL_PAGES,
    CHECKSUMS_PATH,
    FONTS_DIR,
    KFGQPC_FONT_SOURCE,
    LICENSES_DIR,
    MANIFEST_PATH,
    MAX_LINE_SLOTS,
    MUSHAF_FONT_SOURCES,
    QPC_HAFS_SOURCE,
    QURAN_DIR,
    QURAN_META_SOURCE,
    QURANPEDIA_SOURCE,
    QURANPEDIA_VERSION,
    REPO_ROOT,
    SCRIPT_PAGES_DIRS,
    SCRIPTS,
    UTHMANIC_HAFS_FONT_SOURCE,
    UI_FONT_SOURCES,
    ValidationError,
    effective_quranpedia_ayat,
    juz_of_page,
    page_ayat,
    parse_quranpedia,
    script_marker_text,
    sha256_file,
    validate_source_invariants,
)

PAGE_SCHEMA_VERSION = 2
MANIFEST_SCHEMA_VERSION = 2


def check(condition: bool, message: str) -> None:
    if not condition:
        raise ValidationError(message)


def compose_page_text(
    lines: list[str],
    ayah_ends: list[dict[str, object]],
    script: str,
) -> str:
    """Mirror of Kotlin domain/PageText.kt composePageText for validation."""
    by_line: dict[int, list[dict[str, object]]] = {}
    for end in ayah_ends:
        by_line.setdefault(int(end["line"]), []).append(end)
    builder = ""
    for line_index, line in enumerate(lines):
        line_ends = sorted(by_line.get(line_index, []), key=lambda e: int(e["offset"]))
        cursor = 0
        for end in line_ends:
            offset = max(cursor, min(int(end["offset"]), len(line)))
            builder += line[cursor:offset]
            if builder and builder[-1] != " ":
                builder += " "
            builder += script_marker_text(script, int(end["ayah"]))
            cursor = offset
        if cursor < len(line):
            builder += line[cursor:]
        if line_index != len(lines) - 1:
            builder += " "
    return builder


def compose_with_marker_spans(
    lines: list[str],
    ayah_ends: list[dict[str, object]],
    script: str,
) -> tuple[str, list[tuple[dict[str, object], int, int, int]]]:
    """Mirror of Kotlin composePageText including marker spans and textStart."""
    by_line: dict[int, list[dict[str, object]]] = {}
    for end in ayah_ends:
        by_line.setdefault(int(end["line"]), []).append(end)
    builder = ""
    raw: list[tuple[dict[str, object], int, int]] = []
    for line_index, line in enumerate(lines):
        line_ends = sorted(by_line.get(line_index, []), key=lambda e: int(e["offset"]))
        cursor = 0
        for end in line_ends:
            offset = max(cursor, min(int(end["offset"]), len(line)))
            builder += line[cursor:offset]
            if builder and builder[-1] != " ":
                builder += " "
            marker_start = len(builder)
            builder += script_marker_text(script, int(end["ayah"]))
            raw.append((end, marker_start, len(builder)))
            cursor = offset
        if cursor < len(line):
            builder += line[cursor:]
        if line_index != len(lines) - 1:
            builder += " "
    spans: list[tuple[dict[str, object], int, int, int]] = []
    for index, (end, start, marker_end) in enumerate(raw):
        text_start = 0 if index == 0 else raw[index - 1][2]
        while text_start < len(builder) and builder[text_start].isspace():
            text_start += 1
        spans.append((end, start, marker_end, text_start))
    return builder, spans


def match_basmalah_prefix(text: str, start: int, basmalah: str) -> int | None:
    """Return exclusive end of verified basmalah prefix + separator, or None.

    Exact match is the rule. Only extra U+0651 shadda marks present in the
    pinned source are tolerated (verified Uthmani 95:1 and 97:1); no letter,
    vowel or mark is ever dropped or substituted.
    """
    if start < 0 or start > len(text):
        return None
    if text.startswith(basmalah, start):
        end = start + len(basmalah)
        return end + 1 if end < len(text) and text[end] == " " else None
    source = start
    target = 0
    while source < len(text) and target < len(basmalah):
        if text[source] == basmalah[target]:
            source += 1
            target += 1
        elif text[source] == "\u0651":
            source += 1
        else:
            return None
    if target != len(basmalah):
        return None
    while source < len(text) and text[source] == "\u0651":
        source += 1
    return source + 1 if source < len(text) and text[source] == " " else None


def expected_composed_text(
    ayahs: list[tuple[int, int]],
    ayat: dict[tuple[int, int], str],
    script: str,
) -> str:
    tokens: list[str] = []
    for surah, ayah in ayahs:
        words = ayat[(surah, ayah)].split(" ")
        tokens.extend(words)
        tokens.append(script_marker_text(script, ayah))
    return " ".join(tokens)


def validate_indopak_source(parsed: dict[str, object]) -> tuple[dict[tuple[int, int], str], int]:
    source = parsed["ayat"]
    assert isinstance(source, dict)
    basmalah = str(parsed["basmalah"])
    basmalah_tokens = basmalah.split(" ")
    prepends = [
        key for key, text in source.items()
        if key[1] == 1 and key[0] not in (1, 9)
    ]
    check(len(prepends) == 112, f"Expected 112 basmalah prepends, found {len(prepends)}")
    check(source[(1, 1)] == basmalah, "Quranpedia 1:1 basmalah drifted")
    check(not source[(9, 1)].startswith(basmalah), "Surah 9:1 must not be prefixed")
    check(
        source[(27, 30)].startswith("اِنَّهٗ مِنْ سُلَيْمٰنَ") and basmalah in source[(27, 30)],
        "Quranpedia 27:30 in-text basmalah changed",
    )
    effective = effective_quranpedia_ayat(parsed)
    for surah, ayah in prepends:
        check(
            effective[(surah, ayah)].startswith(basmalah + " "),
            f"Missing basmalah prefix at {surah}:{ayah}",
        )
        check(
            not effective[(surah, ayah)].startswith(basmalah + " " + basmalah),
            f"Double basmalah prefix at {surah}:{ayah}",
        )
    check(
        effective[(1, 1)] == basmalah and effective[(27, 30)] == source[(27, 30)],
        "1:1 or 27:30 was modified by prefixing",
    )
    # 112 prefixes + 1:1 + 27:30 = 114 occurrences of the exact basmalah phrase.
    occurrences = sum(
        text.count(basmalah) for text in effective.values()
    )
    check(occurrences == 114, f"Expected 114 basmalah occurrences, found {occurrences}")
    # Every source character must be renderable by KFGQPC; source has no
    # forbidden marker chars/digits (parse_quranpedia already enforces that).
    font = TTFont(str(KFGQPC_FONT_SOURCE))
    cmap = set(font.getBestCmap())
    needed = set("".join(source.values())) | set(" " + "٠١٢٣٤٥٦٧٨٩")
    missing = sorted(ch for ch in needed if ord(ch) not in cmap)
    check(not missing, f"KFGQPC font missing glyphs for: {missing}")
    all_digits = "٠١٢٣٤٥٦٧٨٩"
    check(all(ord(c) in cmap for c in all_digits), "KFGQPC missing Arabic-Indic digits")
    check(len(basmalah_tokens) > 0, "Empty basmalah")
    return effective, len(prepends)


def validate_one_script(
    script: str,
    ayat: dict[tuple[int, int], str],
    pages: dict[int, list[tuple[int, int]]],
    ranges: list[tuple[int, int, int]],
) -> tuple[int, int, dict[int, dict[str, object]], str]:
    pages_dir = SCRIPT_PAGES_DIRS[script]
    check(pages_dir.is_dir(), f"{script} pages directory is missing")
    files = sorted(pages_dir.glob("*.json"))
    check(len(files) == 604, f"{script}: expected 604 page JSON files, found {len(files)}")
    expected_names = {f"{page:03d}.json" for page in range(1, 605)}
    check(
        {p.name for p in files} == expected_names,
        f"{script}: page asset filenames are not exactly 001.json..604.json",
    )

    max_lines = 0
    total_ayah_ends = 0
    records: dict[int, dict[str, object]] = {}
    basmalah = ayat[(1, 1)]
    openers: list[tuple[int, int]] = []
    page_top_openers = 0
    mid_page_openers = 0
    line_zero_ends = 0
    check(basmalah in ayat[(27, 30)], f"{script}: 27:30 in-text basmalah missing")
    for page in range(1, 605):
        path = pages_dir / f"{page:03d}.json"
        try:
            record = json.loads(path.read_text(encoding="utf-8"))
        except Exception as exc:
            raise ValidationError(f"{script} page {page} JSON parse failed: {exc}") from exc
        check(
            record.get("schema") == PAGE_SCHEMA_VERSION,
            f"{script} page {page} has wrong schema",
        )
        check(record.get("script") == script, f"{script} page {page} has wrong script field")
        check(record.get("page") == page, f"{script} page {page} has mismatched page field")
        check(
            record.get("juz") == juz_of_page(ranges, page),
            f"{script} page {page} has mismatched juz field",
        )
        lines = record.get("lines")
        check(isinstance(lines, list) and lines, f"{script} page {page} has no lines")
        check(
            len(lines) <= MAX_LINE_SLOTS,
            f"{script} page {page} has {len(lines)} line slots (max {MAX_LINE_SLOTS})",
        )
        max_lines = max(max_lines, len(lines))
        check(
            all(isinstance(line, str) and line and "\n" not in line for line in lines),
            f"{script} page {page} has an invalid line string",
        )

        expected_words: list[str] = []
        expected_end_tokens: list[tuple[tuple[int, int], int]] = []
        for surah, ayah in pages[page]:
            words = ayat[(surah, ayah)].split(" ")
            expected_words.extend(words)
            expected_end_tokens.append(((surah, ayah), len(expected_words) - 1))
        check(
            all(expected_words) and len(expected_words) > 0,
            f"{script} page {page} has empty ayah text",
        )

        actual_words: list[str] = []
        token_locations: list[tuple[int, int]] = []
        for line_index, line in enumerate(lines):
            line_words = line.split(" ")
            check(all(line_words), f"{script} page {page} line {line_index} has empty token")
            offset = 0
            for word in line_words:
                offset += len(word)
                actual_words.append(word)
                token_locations.append((line_index, offset))
                offset += 1  # separator space
        check(
            actual_words == expected_words,
            f"{script} page {page} text tokens do not reconstruct its source verbatim",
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
            f"{script} page {page} ayah end positions do not match its lines/text",
        )
        total_ayah_ends += len(expected_ends)

        composed = compose_page_text(lines, expected_ends, script)
        expected_composed = expected_composed_text(pages[page], ayat, script)
        check(
            composed == expected_composed,
            f"{script} page {page} composed text with markers does not match token order",
        )
        spans_composed, spans = compose_with_marker_spans(lines, expected_ends, script)
        check(
            spans_composed == composed,
            f"{script} page {page} span composition drifted",
        )
        page_openers: list[int] = []
        for end, marker_start, _marker_end, text_start in spans:
            surah = int(end["surah"])
            ayah = int(end["ayah"])
            if ayah == 1 and 2 <= surah <= 114 and surah != 9:
                prefix_end = match_basmalah_prefix(composed, text_start, basmalah)
                check(
                    prefix_end is not None and prefix_end < marker_start,
                    f"{script} page {page} {surah}:1 missing verified basmalah prefix",
                )
                opener_text = composed[text_start : prefix_end - 1]
                check(
                    opener_text == basmalah
                    or (
                        opener_text.count("\u0651")
                        > basmalah.count("\u0651")
                        and match_basmalah_prefix(opener_text + " ", 0, basmalah)
                        is not None
                    ),
                    f"{script} page {page} {surah}:1 basmalah variant not verified",
                )
                page_openers.append(surah)
                openers.append((page, surah))
                if pages[page][0] == (surah, 1):
                    page_top_openers += 1
                else:
                    mid_page_openers += 1
                if end["line"] == 0:
                    line_zero_ends += 1
        check(
            len(page_openers) <= 3,
            f"{script} page {page} has too many surah openers ({len(page_openers)})",
        )
        check("\n" not in composed and "  " not in composed, f"{script} page {page} composed whitespace invalid")
        for end in expected_ends:
            line_text = lines[int(end["line"])]
            offset = int(end["offset"])
            check(
                1 <= offset <= len(line_text),
                f"{script} page {page} ayah end offset out of range",
            )
            marker = script_marker_text(script, int(end["ayah"]))
            check(
                marker in composed and composed.count(marker) >= 1,
                f"{script} page {page} missing marker {marker}",
            )
        records[page] = record

    check(total_ayah_ends == 6236, f"{script}: page ayah ends do not total 6236")
    check(len(openers) == 112, f"{script}: expected 112 surah openers, found {len(openers)}")
    check(
        page_top_openers == 54,
        f"{script}: expected 54 page-top openers, found {page_top_openers}",
    )
    check(
        mid_page_openers == 58,
        f"{script}: expected 58 mid-page openers, found {mid_page_openers}",
    )
    check(
        line_zero_ends == 35,
        f"{script}: unexpected line-0 ayah-1 end count {line_zero_ends}",
    )
    check(all(surah not in (1, 9) for _, surah in openers), f"{script}: opener for surah 1 or 9")
    check(sum(1 for _, surah in openers if surah == 27) == 1, f"{script}: surah 27 opener count")
    starts_per_page: dict[int, int] = {}
    for page, _surah in openers:
        starts_per_page[page] = starts_per_page.get(page, 0) + 1
    multi_pages = {page for page, count in starts_per_page.items() if count > 1}
    check(
        multi_pages == {587, 591, 595, 596, 597, 598, 599, 600, 601, 602, 603, 604},
        f"{script}: multi-opener pages drifted: {sorted(multi_pages)}",
    )
    for page in (601, 602, 603, 604):
        check(starts_per_page.get(page) == 3, f"{script}: page {page} should have 3 openers")
    check(not any(page == 1 for page, _ in openers), f"{script}: page 1 must not have a separate opener")
    check(any(page == 502 and surah == 46 for page, surah in openers), f"{script}: p502 46:1 opener missing")
    check(any(page == 582 and surah == 78 for page, surah in openers), f"{script}: p582 78:1 opener missing")
    check(any(page == 293 and surah == 18 for page, surah in openers), f"{script}: p293 18:1 opener missing")
    composed_all = "".join(
        compose_page_text(
            records[p]["lines"], records[p]["ayahEnds"], script  # type: ignore[arg-type]
        )
        for p in range(1, 605)
    )
    aggregate = hashlib.sha256(composed_all.encode("utf-8")).hexdigest()
    return max_lines, total_ayah_ends, records, aggregate


def validate_cross_script(
    records_by_script: dict[str, dict[int, dict[str, object]]],
) -> None:
    uthmani = records_by_script["uthmani"]
    indopak = records_by_script["indopak"]
    for page in range(1, 605):
        u = uthmani[page]
        k = indopak[page]
        check(u["juz"] == k["juz"], f"Page {page} Juz differs across scripts")
        u_ends = [(e["surah"], e["ayah"]) for e in u["ayahEnds"]]  # type: ignore[index]
        k_ends = [(e["surah"], e["ayah"]) for e in k["ayahEnds"]]  # type: ignore[index]
        check(
            u_ends == k_ends,
            f"Page {page} surah:ayah boundary order differs across scripts",
        )
        check(u_ends, f"Page {page} has no ayat")
    # 604 and 6236 are enforced per script; also check shared page count.
    check(len(uthmani) == len(indopak) == 604, "Script page counts differ")


def validate_uthmani_font_coverage(uthmani_ayat: dict[tuple[int, int], str]) -> None:
    needed = set("".join(uthmani_ayat.values())) | set("٠١٢٣٤٥٦٧٨٩")
    for name, path in (
        ("KFGQPC Hafs", UTHMANIC_HAFS_FONT_SOURCE),
        ("Scheherazade New", MUSHAF_FONT_SOURCES["Scheherazade New"]),
    ):
        cmap = set(TTFont(str(path)).getBestCmap())
        missing = sorted(ch for ch in needed if ord(ch) not in cmap)
        check(not missing, f"{name} missing glyphs for Uthmani QPC text: {missing[:10]}")


def validate_manifest_and_checksums() -> None:
    check(MANIFEST_PATH.is_file(), "quran/manifest.json is missing")
    manifest = json.loads(MANIFEST_PATH.read_text(encoding="utf-8"))
    check(manifest.get("schema") == MANIFEST_SCHEMA_VERSION, "Manifest schema is not 2")
    check(manifest.get("pageCount") == 604, "Manifest pageCount != 604")
    check(manifest.get("juzCount") == 30, "Manifest juzCount != 30")
    check(manifest.get("surahCount") == 114, "Manifest surahCount != 114")
    check(manifest.get("ayahCount") == 6236, "Manifest ayahCount != 6236")
    check(manifest.get("maxLineSlots") == MAX_LINE_SLOTS, "Manifest maxLineSlots != 15")
    check(
        "QPC Hafs" in str(manifest.get("qpcHafs", {}).get("name", "")),
        "Manifest does not pin QPC Hafs Uthmani text",
    )
    check(
        manifest.get("qpcHafs", {}).get("sha256") == sha256_file(QPC_HAFS_SOURCE),
        "QPC Hafs source sha256 mismatch",
    )
    check(
        manifest.get("quranpedia", {}).get("version") == QURANPEDIA_VERSION,
        "Manifest does not pin Quranpedia version",
    )
    check(
        manifest.get("quranpedia", {}).get("sha256") == sha256_file(QURANPEDIA_SOURCE),
        "Quranpedia source sha256 mismatch",
    )
    check(
        manifest.get("quranMeta", {}).get("sha256") == sha256_file(QURAN_META_SOURCE),
        "quran-meta source sha256 mismatch",
    )
    check(
        manifest.get("quranMeta", {}).get("commit")
        == "a7b9fd09792aa290b8c706c1310ff5a02c528842",
        "quran-meta commit pin mismatch",
    )
    check(
        manifest.get("kfgqpcFont", {}).get("sha256") == sha256_file(KFGQPC_FONT_SOURCE),
        "KFGQPC Nastaleeq font sha256 mismatch",
    )
    check(
        manifest.get("kfgqpcFont", {}).get("version") == "0.10",
        "KFGQPC font version pin mismatch",
    )
    hafs_manifest = next(
        (f for f in manifest.get("mushafFonts", []) if f.get("name") == "KFGQPC Hafs"),
        None,
    )
    check(hafs_manifest is not None, "Manifest mushafFonts missing KFGQPC Hafs")
    check(
        hafs_manifest.get("sha256") == sha256_file(UTHMANIC_HAFS_FONT_SOURCE),
        "KFGQPC Hafs font sha256 mismatch",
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
    scripts = manifest.get("scripts", {})
    for script in SCRIPTS:
        entry = scripts.get(script)
        check(isinstance(entry, dict), f"Manifest scripts missing {script}")
        check(
            entry.get("pagesDir") == f"quran/{script}/pages",
            f"Manifest pagesDir mismatch for {script}",
        )
        check(bool(entry.get("font")) and bool(entry.get("marker")), f"Manifest script metadata incomplete for {script}")
    measured = manifest.get("layout", {}).get("measuredWith", {})
    for script in SCRIPTS:
        check(bool(measured.get(script)), f"Manifest layout.measuredWith missing {script}")

    check(CHECKSUMS_PATH.is_file(), "tools/sources/CHECKSUMS.sha256 is missing")
    recorded: dict[str, str] = {}
    for line in CHECKSUMS_PATH.read_text(encoding="utf-8").splitlines():
        if not line.strip():
            continue
        digest, rel = line.split(None, 1)
        recorded[rel.strip()] = digest
    expected_sources = {
        "tools/sources/qpc-hafs/qpc-hafs.json": QPC_HAFS_SOURCE,
        "tools/sources/quranpedia/hafs-nastaliq-2026-12-16.json.gz": QURANPEDIA_SOURCE,
        "tools/sources/quran-meta/HafsLists.ts": QURAN_META_SOURCE,
        "tools/sources/quran-meta/LICENSE": REPO_ROOT / "tools/sources/quran-meta/LICENSE",
        "app/src/main/res/font/scheherazade_new.ttf": MUSHAF_FONT_SOURCES[
            "Scheherazade New"
        ],
        "app/src/main/res/font/kfgqpc_nastaleeq.otf": KFGQPC_FONT_SOURCE,
        "app/src/main/res/font/uthmanic_hafs.ttf": UTHMANIC_HAFS_FONT_SOURCE,
        "app/src/main/res/font/literata.ttf": UI_FONT_SOURCES["Literata"],
        "app/src/main/res/font/source_sans_3.ttf": UI_FONT_SOURCES["Source Sans 3"],
    }
    for rel, path in expected_sources.items():
        check(rel in recorded, f"Source checksum missing for {rel}")
        check(recorded[rel] == sha256_file(path), f"Source checksum drifted for {rel}")
    for rel in recorded:
        check(rel in expected_sources, f"Unexpected checksum entry: {rel}")

    for licence in (
        "QPC-Hafs-Text.txt",
        "quran-meta-MIT.txt",
        "Quranpedia-Hafs-Nastaliq.txt",
        "KFGQPC-Nastaleeq-EULA.txt",
        "KFGQPC-Hafs-EULA.txt",
        "ScheherazadeNew-OFL.txt",
        "Literata-OFL.txt",
        "SourceSans3-OFL.txt",
    ):
        path = LICENSES_DIR / licence
        check(path.is_file() and path.stat().st_size > 100, f"Licence notice missing: {licence}")
    for licence in (
        "Literata-OFL.txt",
        "SourceSans3-OFL.txt",
        "ScheherazadeNew-OFL.txt",
    ):
        notice = (LICENSES_DIR / licence).read_text(encoding="utf-8")
        check("SIL OPEN FONT LICENSE" in notice, f"{licence} lacks OFL text")
    qpc_notice = (LICENSES_DIR / "QPC-Hafs-Text.txt").read_text(encoding="utf-8")
    for needle in (
        "QPC Hafs Quran Script",
        "QUL (Quranic Universal Library)",
        "KFGQPC font licence",
        "King Fahd Glorious Quran Printing Complex",
        "qpc-hafs-script-ayah-by-ayah",
        sha256_file(QPC_HAFS_SOURCE),
    ):
        check(needle in qpc_notice, f"QPC Hafs text notice lacks {needle!r}")
    meta_notice = (LICENSES_DIR / "quran-meta-MIT.txt").read_text(encoding="utf-8")
    check("MIT License" in meta_notice and "a7b9fd" in meta_notice, "quran-meta notice incomplete")
    quranpedia_notice = (LICENSES_DIR / "Quranpedia-Hafs-Nastaliq.txt").read_text(encoding="utf-8")
    for needle in (
        "Quranpedia",
        "https://quranpedia.net",
        "2026-12-16",
        "مصحف حفص نستعليق",
        "free to use",
        "as-is",
        sha256_file(QURANPEDIA_SOURCE),
    ):
        check(needle in quranpedia_notice, f"Quranpedia notice lacks {needle!r}")
    hafs_notice = (LICENSES_DIR / "KFGQPC-Hafs-EULA.txt").read_text(encoding="utf-8")
    for needle in (
        "King Fahd Glorious Quran Printing Complex",
        "ELECTRONIC END-USER LICENSE AGREEMENT",
        "Permission is hereby granted, Free of Cost",
        "cannot be Sold",
        "KFGQPC HAFS Uthmanic Script",
        "unmodified",
        sha256_file(UTHMANIC_HAFS_FONT_SOURCE),
    ):
        check(needle in hafs_notice, f"KFGQPC Hafs notice lacks {needle!r}")
    kfgqpc_notice = (LICENSES_DIR / "KFGQPC-Nastaleeq-EULA.txt").read_text(encoding="utf-8")
    for needle in (
        "King Fahd Glorious Quran Printing Complex",
        "ELECTRONIC END-USER LICENSE AGREEMENT",
        "Permission is hereby granted, Free of Cost",
        "cannot be Sold",
        "KFGQPC Nastaleeq",
        "unmodified",
        sha256_file(KFGQPC_FONT_SOURCE),
    ):
        check(needle in kfgqpc_notice, f"KFGQPC notice lacks {needle!r}")


def asset_size_report() -> tuple[int, int]:
    # Expected asset tree: manifest + two script page dirs + licences (txt) + fonts.
    expected_quran = {MANIFEST_PATH}
    for script in SCRIPTS:
        for page in range(1, 605):
            expected_quran.add(SCRIPT_PAGES_DIRS[script] / f"{page:03d}.json")
    actual_quran = {p for p in QURAN_DIR.rglob("*") if p.is_file()}
    unexpected = sorted(str(p.relative_to(REPO_ROOT)) for p in actual_quran - expected_quran)
    missing = sorted(str(p.relative_to(REPO_ROOT)) for p in expected_quran - actual_quran)
    check(not unexpected, f"Unexpected files under assets/quran: {unexpected[:5]}")
    check(not missing, f"Missing files under assets/quran: {missing[:5]}")
    check(not (QURAN_DIR / "pages").exists(), "Legacy single-script quran/pages directory exists")

    font_files = sorted(
        p for p in FONTS_DIR.rglob("*") if p.is_file() and p.suffix in (".ttf", ".otf")
    )
    expected_fonts = {
        MUSHAF_FONT_SOURCES["Scheherazade New"],
        KFGQPC_FONT_SOURCE,
        UTHMANIC_HAFS_FONT_SOURCE,
        UI_FONT_SOURCES["Literata"],
        UI_FONT_SOURCES["Source Sans 3"],
    }
    check(
        {p for p in font_files} == expected_fonts,
        "res/font files are not exactly the expected fonts (ttf + otf)",
    )

    paths: list[Path] = sorted(actual_quran) + sorted(LICENSES_DIR.glob("*"))
    paths.extend(font_files)
    total = 0
    compressed = 0
    for path in paths:
        if not path.is_file():
            continue
        data = path.read_bytes()
        total += len(data)
        compressed += len(gzip.compress(data, compresslevel=9))
    return total, compressed


def main() -> int:
    uthmani_ayat, meta, ranges = validate_source_invariants()
    quranpedia = parse_quranpedia()
    indopak_ayat, prepends = validate_indopak_source(quranpedia)
    pages = page_ayat(meta)

    validate_uthmani_font_coverage(uthmani_ayat)
    results: dict[str, tuple[int, int, dict[int, dict[str, object]], str]] = {}
    for script, ayat in (("uthmani", uthmani_ayat), ("indopak", indopak_ayat)):
        results[script] = validate_one_script(script, ayat, pages, ranges)
    validate_cross_script({s: results[s][2] for s in SCRIPTS})
    validate_manifest_and_checksums()
    total, compressed = asset_size_report()

    print("Shabgah Quran asset validation: OK (dual script: uthmani + indopak)")
    print(
        f"  Surahs: {len(meta['surahs'])}  Ayat: {len(uthmani_ayat)}  "
        f"Pages: {len(pages)} per script  Juz: {len(ranges)}"
    )
    print(f"  Quranpedia basmalah prepends: {prepends} (surahs 2..114 except 9)")
    print(
        "  Surah-opening basmalah census: 112 per script "
        "(54 page-top / 58 mid-page; max 3 on pages 601-604; 27:30 in-text untouched)"
    )
    for script in SCRIPTS:
        max_lines, total_ends, _, aggregate = results[script]
        print(
            f"  [{script}] page ayah ends: {total_ends}  max line slots: {max_lines} "
            f"(limit {MAX_LINE_SLOTS})  composed sha256: {aggregate}"
        )
    print(
        "  Al-Kahf track: pages "
        f"{AL_KAHF_START_PAGE}-{AL_KAHF_END_PAGE} (18:1..18:110, 12 pages), shared by both scripts"
    )
    print(
        f"  Canonical pages {CANONICAL_TOTAL_PAGES.start}-{CANONICAL_TOTAL_PAGES.stop - 1}: "
        f"{sum(len(pages[p]) for p in CANONICAL_TOTAL_PAGES)} ayat (expected {CANONICAL_AYAT}), shared"
    )
    print("  Shared boundary pages: 62, 121, 201, 502 (assigned to later Juz)")
    print(f"  Asset size: {total / 1024:.1f} KiB uncompressed, {compressed / 1024:.1f} KiB gzip (reported, no hard cap)")
    print(f"  Uthmani Hafs font sha256: {sha256_file(UTHMANIC_HAFS_FONT_SOURCE)}")
    print(f"  KFGQPC Nastaleeq sha256: {sha256_file(KFGQPC_FONT_SOURCE)}")
    return 0


if __name__ == "__main__":
    try:
        sys.exit(main())
    except ValidationError as error:
        print(f"VALIDATION FAILED: {error}", file=sys.stderr)
        sys.exit(1)

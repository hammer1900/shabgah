#!/usr/bin/env python3
"""Generate the offline Shabgah page layouts from pinned ADR 0004/0007 sources.

Inputs are pinned under tools/sources (Tanzil Uthmani v1.1, Quranpedia Hafs
Nastaliq version 2026-12-16, quran-meta Hafs lists at a recorded commit) and
the bundled fonts (Amiri Quran for Uthmani, KFGQPC Nastaleeq for Indo-Pak).
Output is one compact JSON asset per Madani page per script under
app/src/main/assets/quran/{uthmani,indopak}/pages, with at most 15 logical line
slots per page and ayah end offsets for atomic page completion counting.

Requires Pillow built with Raqm (libraqm) for Arabic shaping-aware width
measurement and fontTools for reading the embedded KFGQPC EULA from the font.
The output is committed/validated; runtime does not run this.
"""

from __future__ import annotations

import gzip
import json
import sys
from pathlib import Path

from PIL import ImageFont

from quran_common import (
    CHECKSUMS_PATH,
    FONT_SOURCE,
    FONTS_DIR,
    KFGQPC_FONT_SOURCE,
    LICENSES_DIR,
    MANIFEST_PATH,
    MAX_LINE_SLOTS,
    MUSHAF_FONT_SOURCES,
    QURAN_DIR,
    QURAN_META_SOURCE,
    QURANPEDIA_SOURCE,
    QURANPEDIA_VERSION,
    REPO_ROOT,
    SCRIPT_PAGES_DIRS,
    SCRIPTS,
    TANZIL_SOURCE,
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

QURAN_META_COMMIT = "a7b9fd09792aa290b8c706c1310ff5a02c528842"
QURAN_META_VERSION = "7.1.0"
TANZIL_VERSION = "1.1"
FONT_VERSION = "1.000"
KFGQPC_FONT_VERSION = "0.10"
LAYOUT_VERSION = 2
PAGE_SCHEMA_VERSION = 2
MANIFEST_SCHEMA_VERSION = 2


def build_page_tokens(
    page: int,
    ayahs: list[tuple[int, int]],
    ayat: dict[tuple[int, int], str],
    measure,
    space_width: float,
    marker_widths: dict[int, float],
) -> list[dict[str, object]]:
    tokens: list[dict[str, object]] = []
    for surah, ayah in ayahs:
        text = ayat[(surah, ayah)]
        words = text.split(" ")
        for index, word in enumerate(words):
            is_end = index == len(words) - 1
            width = measure(word)
            if is_end:
                width += marker_widths[ayah]
            tokens.append(
                {
                    "text": word,
                    "width": width,
                    "end": (surah, ayah) if is_end else None,
                }
            )
    return tokens


def wrap_count(tokens: list[dict[str, object]], max_width: float, space: float) -> int:
    lines = 0
    current = 0.0
    for token in tokens:
        width = float(token["width"])
        if current == 0.0:
            current = width
            lines += 1
        elif current + space + width <= max_width:
            current += space + width
        else:
            current = width
            lines += 1
    return lines


def choose_global_width(
    token_pages: dict[int, list[dict[str, object]]], space: float
) -> float:
    """Smallest global slot width that keeps every page at <=15 logical slots."""

    upper = 0.0
    for tokens in token_pages.values():
        total = sum(float(t["width"]) for t in tokens)
        total += space * max(0, len(tokens) - 1)
        upper = max(upper, total)
    lower = 0.0
    for _ in range(60):
        mid = (lower + upper) / 2
        if all(wrap_count(tokens, mid, space) <= MAX_LINE_SLOTS for tokens in token_pages.values()):
            upper = mid
        else:
            lower = mid
    # A tiny epsilon protects against float boundary ties deterministically.
    return upper * (1.0 + 1e-9)


def wrap_page(
    tokens: list[dict[str, object]],
    max_width: float,
    space: float,
) -> tuple[list[str], list[dict[str, object]]]:
    lines: list[list[dict[str, object]]] = []
    current: list[dict[str, object]] = []
    current_width = 0.0
    for token in tokens:
        width = float(token["width"])
        if current and current_width + space + width > max_width:
            lines.append(current)
            current = []
            current_width = 0.0
        if not current:
            current_width = width
        else:
            current_width += space + width
        current.append(token)
    if current:
        lines.append(current)

    line_texts: list[str] = []
    ayah_ends: list[dict[str, object]] = []
    for line_index, line_tokens in enumerate(lines):
        parts: list[str] = []
        length = 0
        for token in line_tokens:
            if parts:
                parts.append(" ")
                length += 1
            text = str(token["text"])
            parts.append(text)
            length += len(text)
            end = token["end"]
            if end is not None:
                surah, ayah = end  # type: ignore[misc]
                ayah_ends.append(
                    {
                        "surah": int(surah),
                        "ayah": int(ayah),
                        "line": int(line_index),
                        "offset": int(length),
                    }
                )
        line_texts.append("".join(parts))
    return line_texts, ayah_ends


def kfgqpc_eula_text() -> str:
    try:
        from fontTools.ttLib import TTFont
    except Exception as exc:  # pragma: no cover - dependency guard
        raise ValidationError("fontTools is required to read the KFGQPC EULA") from exc
    font = TTFont(str(KFGQPC_FONT_SOURCE))
    names = [rec for rec in font["name"].names if rec.nameID == 13]
    texts = []
    for rec in names:
        try:
            value = rec.toUnicode()
        except Exception:
            continue
        if "King Fahd" in value and "Permission" in value:
            texts.append(value)
    if not texts:
        raise ValidationError("Could not find the KFGQPC EULA in the font name table")
    return max(texts, key=len).replace("\r\n", "\n").strip() + "\n"


def write_licenses() -> None:
    LICENSES_DIR.mkdir(parents=True, exist_ok=True)
    tanzil_raw = TANZIL_SOURCE.read_text(encoding="utf-8")
    block_lines = []
    capture = False
    for line in tanzil_raw.splitlines():
        if "PLEASE DO NOT REMOVE OR CHANGE THIS COPYRIGHT BLOCK" in line:
            capture = True
        if capture:
            clean = line[2:] if line.startswith("# ") else (line[1:] if line.startswith("#") else line)
            block_lines.append(clean.rstrip())
    if not block_lines:
        raise ValidationError("Could not extract Tanzil copyright block")
    tanzil_notice = "\n".join(block_lines).strip() + "\n"
    tanzil_notice = tanzil_notice.replace(
        "PLEASE DO NOT REMOVE OR CHANGE THIS COPYRIGHT BLOCK",
        "PLEASE DO NOT REMOVE OR CHANGE THIS COPYRIGHT BLOCK\n"
        "\n"
        "Shipped with Shabgah from the pinned source file\n"
        "tools/sources/tanzil/tanzil-uthmani-v1.1.txt\n"
        "Source: https://tanzil.net/ (download page: https://tanzil.net/download/)\n"
        "License: Creative Commons Attribution 3.0 (https://creativecommons.org/licenses/by/3.0/)\n"
        "Retrieved: 2026-12-15 (Uthmani, txt with aya numbers; marks, sajdah signs and tatweel included)",
    )
    (LICENSES_DIR / "Tanzil-Quran-Text.txt").write_text(tanzil_notice, encoding="utf-8")

    mit = Path(REPO_ROOT / "tools" / "sources" / "quran-meta" / "LICENSE").read_text(
        encoding="utf-8"
    )
    quran_meta_notice = (
        "quran-meta Hafs metadata lists\n"
        "Source: https://github.com/quran-center/quran-meta\n"
        f"Pinned commit: {QURAN_META_COMMIT}\n"
        f"Package version: {QURAN_META_VERSION}\n"
        "Used files: src/lists/HafsLists.ts (PageList, JuzList, SurahList boundaries only)\n"
        "License: MIT\n\n" + mit
    )
    (LICENSES_DIR / "quran-meta-MIT.txt").write_text(quran_meta_notice, encoding="utf-8")

    debian_copyright = Path("/usr/share/doc/fonts-hosny-amiri/copyright").read_text(
        encoding="utf-8"
    )
    ofl_start = debian_copyright.find("License: OFL")
    if ofl_start == -1:
        raise ValidationError("Could not locate OFL text for Amiri Quran")
    ofl_block = debian_copyright[ofl_start:]
    # Strip Debian copyright-format leading space and its ' .' blank-line marker.
    cleaned_lines = []
    for line in ofl_block.splitlines():
        if line.startswith(" "):
            line = line[1:]
        if line == ".":
            line = ""
        cleaned_lines.append(line)
    ofl_text = "\n".join(cleaned_lines).strip() + "\n"
    font_notice = (
        "Amiri Quran (AmiriQuran.ttf)\n"
        "Source: https://www.amirifont.org / https://github.com/aliftype/amiri\n"
        "Local package: fonts-hosny-amiri 1.000-1 (unmodified AmiriQuran.ttf)\n"
        "Font metadata version: 1.000\n"
        "Copyright 2010-2022 The Amiri Project Authors (https://github.com/aliftype/amiri).\n"
        "License: SIL Open Font License, Version 1.1\n\n" + ofl_text
    )
    (LICENSES_DIR / "AmiriQuran-OFL.txt").write_text(font_notice, encoding="utf-8")

    with gzip.open(QURANPEDIA_SOURCE, "rt", encoding="utf-8") as handle:
        dump = json.load(handle)
    licence = dump["license"]
    quranpedia_notice = (
        "Quranpedia.net — Hafs Nastaliq (Indo-Pak) Quran text\n"
        "Document: مصحف حفص نستعليق (KFGQPC Hafs Nastaliq), 114 surahs, 6236 ayat\n"
        "Source: https://quranpedia.net/ (dump file https://api.quranpedia.net/dumps/mushafs-3.json.gz)\n"
        f"Dump / licence version: {licence['version']}\n"
        f"Pinned file: tools/sources/quranpedia/hafs-nastaliq-{QURANPEDIA_VERSION}.json.gz\n"
        f"SHA-256: {sha256_file(QURANPEDIA_SOURCE)}\n"
        "Retrieved: 2026-12-16\n"
        "Usage note: Shabgah uses this text inside an offline app; the text is used\n"
        "verbatim (only the documented basmalah prefix and Shabgah's own ayah\n"
        "markers are added). Credit: Quranpedia.net, dump version 2026-12-16.\n\n"
        "Licence (embedded in the dump):\n"
        f"{licence['en']}\n\n"
        f"Arabic licence text:\n{licence['ar']}\n"
    )
    (LICENSES_DIR / "Quranpedia-Hafs-Nastaliq.txt").write_text(
        quranpedia_notice, encoding="utf-8"
    )

    kfgqpc_notice = (
        "KFGQPC Nastaleeq Regular (kfgqpc_nastaleeq.otf)\n"
        "Font name: KFGQPC Nastaleeq\n"
        "Font version: 0.10 (file name HafsNastaleeqVer10.otf)\n"
        "Copyright (c) 2010 by King Fahd Glorious Quran Printing Complex (KFGQPC),\n"
        "AlMadinah AlMunawwarah, Kingdom of Saudi Arabia. All Rights Reserved.\n"
        "ISBN: 978-603-8187-36-4, Accession No. 1438/1338\n"
        "Source: https://quranpedia.net/assets/fonts/arabic/HafsNastaleeqVer10.otf (KFGQPC font; http://fonts.qurancomplex.gov.sa/)\n"
        f"SHA-256: {sha256_file(KFGQPC_FONT_SOURCE)}\n"
        "Shipped unmodified and unsubsetted for use inside the free Shabgah app.\n\n"
        "Embedded ELECTRONIC END-USER LICENSE AGREEMENT:\n" + kfgqpc_eula_text()
    )
    (LICENSES_DIR / "KFGQPC-Nastaleeq-EULA.txt").write_text(
        kfgqpc_notice, encoding="utf-8"
    )


def write_checksums() -> None:
    entries = [
        ("tools/sources/tanzil/tanzil-uthmani-v1.1.txt", TANZIL_SOURCE),
        (
            "tools/sources/quranpedia/hafs-nastaliq-2026-12-16.json.gz",
            QURANPEDIA_SOURCE,
        ),
        ("tools/sources/quran-meta/HafsLists.ts", QURAN_META_SOURCE),
        ("tools/sources/quran-meta/LICENSE", REPO_ROOT / "tools/sources/quran-meta/LICENSE"),
        ("app/src/main/res/font/amiri_quran.ttf", FONT_SOURCE),
        (
            "app/src/main/res/font/noto_naskh_arabic.ttf",
            MUSHAF_FONT_SOURCES["Noto Naskh Arabic"],
        ),
        (
            "app/src/main/res/font/scheherazade_new.ttf",
            MUSHAF_FONT_SOURCES["Scheherazade New"],
        ),
        ("app/src/main/res/font/kfgqpc_nastaleeq.otf", KFGQPC_FONT_SOURCE),
        ("app/src/main/res/font/literata.ttf", UI_FONT_SOURCES["Literata"]),
        ("app/src/main/res/font/source_sans_3.ttf", UI_FONT_SOURCES["Source Sans 3"]),
    ]
    lines = [f"{sha256_file(path)}  {rel}" for rel, path in entries]
    CHECKSUMS_PATH.write_text("\n".join(lines) + "\n", encoding="utf-8")


def build_script_pages(
    script: str,
    pages: dict[int, list[tuple[int, int]]],
    ranges: list[tuple[int, int, int]],
    ayat: dict[tuple[int, int], str],
) -> tuple[int, float, dict[int, int], int]:
    pages_dir = SCRIPT_PAGES_DIRS[script]
    pages_dir.mkdir(parents=True, exist_ok=True)
    for old in pages_dir.glob("*.json"):
        old.unlink()

    font_path = FONT_SOURCE if script == "uthmani" else KFGQPC_FONT_SOURCE
    font = ImageFont.truetype(str(font_path), 100, layout_engine=ImageFont.Layout.RAQM)
    width_cache: dict[str, float] = {}

    def measure(text: str) -> float:
        value = width_cache.get(text)
        if value is None:
            value = float(font.getlength(text))
            width_cache[text] = value
        return value

    space_width = measure(" ")
    marker_widths = {
        ayah: measure(script_marker_text(script, ayah)) for ayah in range(1, 287)
    }

    token_pages: dict[int, list[dict[str, object]]] = {}
    for page in range(1, 605):
        token_pages[page] = build_page_tokens(
            page, pages[page], ayat, measure, space_width, marker_widths
        )
    slot_width = choose_global_width(token_pages, space_width)

    max_lines_seen = 0
    line_histogram: dict[int, int] = {}
    for page in range(1, 605):
        lines, ayah_ends = wrap_page(token_pages[page], slot_width, space_width)
        if not 1 <= len(lines) <= MAX_LINE_SLOTS:
            raise ValidationError(
                f"{script} page {page} produced {len(lines)} line slots"
            )
        max_lines_seen = max(max_lines_seen, len(lines))
        line_histogram[len(lines)] = line_histogram.get(len(lines), 0) + 1
        record = {
            "schema": PAGE_SCHEMA_VERSION,
            "script": script,
            "page": page,
            "juz": juz_of_page(ranges, page),
            "lines": lines,
            "ayahEnds": ayah_ends,
        }
        target = pages_dir / f"{page:03d}.json"
        target.write_text(
            json.dumps(record, ensure_ascii=False, separators=(",", ":")) + "\n",
            encoding="utf-8",
        )
    page_bytes = sum(p.stat().st_size for p in pages_dir.glob("*.json"))
    return max_lines_seen, slot_width, line_histogram, page_bytes


def build() -> None:
    uthmani_ayat, meta, ranges = validate_source_invariants()
    quranpedia = parse_quranpedia()
    indopak_ayat = effective_quranpedia_ayat(quranpedia)
    pages = page_ayat(meta)

    results: dict[str, tuple[int, float, dict[int, int], int]] = {}
    for script, ayat in (("uthmani", uthmani_ayat), ("indopak", indopak_ayat)):
        results[script] = build_script_pages(script, pages, ranges, ayat)

    # Remove the old single-script page directory if present.
    legacy_pages = QURAN_DIR / "pages"
    if legacy_pages.is_dir():
        for old in legacy_pages.glob("*.json"):
            old.unlink()
        try:
            legacy_pages.rmdir()
        except OSError:
            pass

    write_licenses()
    write_checksums()

    manifest = {
        "schema": MANIFEST_SCHEMA_VERSION,
        "layoutVersion": LAYOUT_VERSION,
        "maxLineSlots": MAX_LINE_SLOTS,
        "pageCount": 604,
        "juzCount": 30,
        "surahCount": 114,
        "ayahCount": 6236,
        "tanzil": {
            "name": "Tanzil Quran Text (Uthmani)",
            "version": TANZIL_VERSION,
            "source": "https://tanzil.net/",
            "license": "CC BY 3.0",
            "sha256": sha256_file(TANZIL_SOURCE),
        },
        "quranpedia": {
            "name": "Quranpedia — Hafs Nastaliq (Indo-Pak)",
            "version": QURANPEDIA_VERSION,
            "source": "https://quranpedia.net/ (dump https://api.quranpedia.net/dumps/mushafs-3.json.gz)",
            "license": "Quranpedia.net data licence (free in apps; credit + version for dataset redistribution)",
            "sha256": sha256_file(QURANPEDIA_SOURCE),
        },
        "quranMeta": {
            "name": "quran-meta Hafs lists",
            "version": QURAN_META_VERSION,
            "commit": QURAN_META_COMMIT,
            "source": "https://github.com/quran-center/quran-meta",
            "license": "MIT",
            "sha256": sha256_file(QURAN_META_SOURCE),
        },
        "font": {
            "name": "Amiri Quran",
            "version": FONT_VERSION,
            "source": "https://www.amirifont.org",
            "license": "SIL OFL 1.1",
            "sha256": sha256_file(FONT_SOURCE),
        },
        "kfgqpcFont": {
            "name": "KFGQPC Nastaleeq",
            "version": KFGQPC_FONT_VERSION,
            "source": "https://quranpedia.net/assets/fonts/arabic/HafsNastaleeqVer10.otf (KFGQPC http://fonts.qurancomplex.gov.sa/)",
            "license": "KFGQPC embedded EULA (free use/copy/distribute unmodified)",
            "sha256": sha256_file(KFGQPC_FONT_SOURCE),
        },
        "mushafFonts": [
            {
                "name": "Noto Naskh Arabic",
                "version": "2.004",
                "source": "https://github.com/notofonts/arabic",
                "license": "SIL OFL 1.1",
                "sha256": sha256_file(MUSHAF_FONT_SOURCES["Noto Naskh Arabic"]),
            },
            {
                "name": "Amiri Quran",
                "version": FONT_VERSION,
                "source": "https://www.amirifont.org",
                "license": "SIL OFL 1.1",
                "sha256": sha256_file(MUSHAF_FONT_SOURCES["Amiri Quran"]),
            },
            {
                "name": "Scheherazade New",
                "version": "4.500",
                "source": "https://github.com/silnrsi/font-scheherazade",
                "license": "SIL OFL 1.1",
                "sha256": sha256_file(MUSHAF_FONT_SOURCES["Scheherazade New"]),
            },
        ],
        "uiFonts": [
            {
                "name": "Literata",
                "version": "3.103",
                "source": "https://github.com/googlefonts/literata",
                "license": "SIL OFL 1.1",
                "sha256": sha256_file(UI_FONT_SOURCES["Literata"]),
            },
            {
                "name": "Source Sans 3",
                "version": "3.052",
                "source": "https://github.com/adobe-fonts/source-sans",
                "license": "SIL OFL 1.1",
                "sha256": sha256_file(UI_FONT_SOURCES["Source Sans 3"]),
            },
        ],
        "scripts": {
            "uthmani": {
                "label": "Uthmani",
                "pagesDir": "quran/uthmani/pages",
                "source": "tanzil",
                "font": "Amiri Quran",
                "marker": "U+FD3F + Arabic-Indic digits + U+FD3E",
                "basmalah": "Tanzil Uthmani convention: included in ayah 1 text for surahs 2..114 except 9",
            },
            "indopak": {
                "label": "Indo-Pak",
                "pagesDir": "quran/indopak/pages",
                "source": "quranpedia",
                "font": "KFGQPC Nastaleeq",
                "marker": "Arabic-Indic digits alone; KFGQPC Nastaleeq draws the medallion",
                "basmalah": "Prepended verbatim from 1:1 before ayah 1 of exactly 112 surahs (2..114 except 9); 27:30 untouched; no own marker or count",
            },
        },
        "layout": {
            "lineBreaks": "generated from each script's pinned source + quran-meta 604-page mapping; not printed KFGQPC positions",
            "maxLineSlots": MAX_LINE_SLOTS,
            "measuredWith": {
                "uthmani": "AmiriQuran.ttf via Pillow/LibRaqm at 100px reference",
                "indopak": "kfgqpc_nastaleeq.otf via Pillow/LibRaqm at 100px reference",
            },
        },
    }
    MANIFEST_PATH.write_text(
        json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
    )

    for script in SCRIPTS:
        max_lines, slot_width, histogram, page_bytes = results[script]
        print(
            f"{script}: generated 604 page assets, max line slots {max_lines}, "
            f"slot width {slot_width:.2f}px @100px, pages {page_bytes / 1024:.1f} KiB"
        )
        print(f"{script}: line-slot histogram {dict(sorted(histogram.items()))}")
    print("Manifest:", MANIFEST_PATH.relative_to(REPO_ROOT))
    print("Licenses:", ", ".join(sorted(p.name for p in LICENSES_DIR.glob("*.txt"))))


if __name__ == "__main__":
    try:
        build()
    except ValidationError as error:
        print(f"ERROR: {error}", file=sys.stderr)
        sys.exit(1)

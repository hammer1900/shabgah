"""Shared source parsing and invariants for the Shabgah Quran asset pipeline."""

from __future__ import annotations

import gzip
import hashlib
import json
import re
from bisect import bisect_right
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
QPC_HAFS_SOURCE = REPO_ROOT / "tools" / "sources" / "qpc-hafs" / "qpc-hafs.json"
QPC_HAFS_VERSION = "QUL qpc-hafs (2025-05-27)"
QURANPEDIA_SOURCE = (
    REPO_ROOT
    / "tools"
    / "sources"
    / "quranpedia"
    / "hafs-nastaliq-2026-12-16.json.gz"
)
QURANPEDIA_VERSION = "2026-12-16"
QURAN_META_SOURCE = REPO_ROOT / "tools" / "sources" / "quran-meta" / "HafsLists.ts"
QURAN_META_LICENSE = REPO_ROOT / "tools" / "sources" / "quran-meta" / "LICENSE"
JUZ_PAGES_KT = (
    REPO_ROOT
    / "app"
    / "src"
    / "main"
    / "java"
    / "io"
    / "github"
    / "hammer1900"
    / "shabgah"
    / "domain"
    / "JuzPages.kt"
)
KFGQPC_FONT_SOURCE = (
    REPO_ROOT / "app" / "src" / "main" / "res" / "font" / "kfgqpc_nastaleeq.otf"
)
MUSHAF_FONT_SOURCES = {
    "Scheherazade New": REPO_ROOT
    / "app"
    / "src"
    / "main"
    / "res"
    / "font"
    / "scheherazade_new.ttf",
}
UI_FONT_SOURCES = {
    "Literata": REPO_ROOT / "app" / "src" / "main" / "res" / "font" / "literata.ttf",
    "Source Sans 3": REPO_ROOT
    / "app"
    / "src"
    / "main"
    / "res"
    / "font"
    / "source_sans_3.ttf",
}
ASSETS_ROOT = REPO_ROOT / "app" / "src" / "main" / "assets"
QURAN_DIR = ASSETS_ROOT / "quran"
SCRIPT_PAGES_DIRS = {
    "uthmani": QURAN_DIR / "uthmani" / "pages",
    "indopak": QURAN_DIR / "indopak" / "pages",
}
SCRIPTS = ("uthmani", "indopak")
PAGES_DIR = SCRIPT_PAGES_DIRS["uthmani"]  # legacy alias; prefer SCRIPT_PAGES_DIRS
LICENSES_DIR = ASSETS_ROOT / "licenses"
MANIFEST_PATH = QURAN_DIR / "manifest.json"
CHECKSUMS_PATH = REPO_ROOT / "tools" / "sources" / "CHECKSUMS.sha256"
FONTS_DIR = REPO_ROOT / "app" / "src" / "main" / "res" / "font"
UTHMANIC_HAFS_FONT_SOURCE = FONTS_DIR / "uthmanic_hafs.ttf"

ARABIC_INDIC_DIGITS = "٠١٢٣٤٥٦٧٨٩"
MAX_LINE_SLOTS = 15
PAGE_COUNT = 604
AYAH_COUNT = 6236
SURAH_COUNT = 114
SHARED_BOUNDARY_PAGES = {
    4: 62,
    7: 121,
    11: 201,
    26: 502,
}
AL_KAHF_START_PAGE = 293
AL_KAHF_END_PAGE = 304
CANONICAL_TOTAL_PAGES = range(62, 70)
CANONICAL_AYAT = 62


class ValidationError(Exception):
    pass


def sha256_file(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as handle:
        for chunk in iter(lambda: handle.read(1 << 20), b""):
            digest.update(chunk)
    return digest.hexdigest()


def arabic_digits(number: int) -> str:
    return "".join(ARABIC_INDIC_DIGITS[int(d)] for d in str(number))


def indopak_marker_text(ayah: int) -> str:
    # KFGQPC Nastaleeq and KFGQPC Hafs render Arabic-Indic digits as compact
    # ayah medallions; both source texts contain no standalone digits.
    return arabic_digits(ayah)


def script_marker_text(script: str, ayah: int) -> str:
    if script in ("uthmani", "indopak"):
        return indopak_marker_text(ayah)
    raise ValidationError(f"Unknown script: {script}")


def _is_forbidden_indopak_char(ch: str) -> bool:
    cp = ord(ch)
    return (
        0x0660 <= cp <= 0x0669  # Arabic-Indic digits (reserved for markers)
        or cp == 0x06DD  # Arabic end of ayah rosette
        or cp in (0xFD3E, 0xFD3F)  # ornate parentheses (absent from KFGQPC font)
        or 0xE000 <= cp <= 0xF8FF  # private use
    )


def _is_forbidden_uthmani_source_char(ch: str) -> bool:
    cp = ord(ch)
    return (
        0x0660 <= cp <= 0x0669  # Arabic-Indic digits (markers are stripped)
        or cp == 0x06DD  # Arabic end of ayah rosette (not used in our markers)
        or cp in (0xFD3E, 0xFD3F)  # ornate parentheses (replaced by digit markers)
        or 0xE000 <= cp <= 0xF8FF  # private use
        or cp == 0x00A0  # internal NBSP separators are normalised to spaces
    )


def parse_qpc_hafs(path: Path = QPC_HAFS_SOURCE) -> dict[str, object]:
    """Parse the pinned QUL QPC Hafs ayah-by-ayah JSON (Uthmani script).

    The QUL ayah text carries a trailing separator (NBSP; one record uses a
    plain space) plus Arabic-Indic ayah number; both are stripped. Internal NBSP separators after U+06DE are normalised to plain
    spaces. No Quran letter or mark is changed.
    """
    try:
        dump = json.loads(path.read_text(encoding="utf-8"))
    except Exception as exc:
        raise ValidationError(f"Could not read QPC Hafs JSON: {exc}") from exc
    if not isinstance(dump, dict) or len(dump) != AYAH_COUNT:
        raise ValidationError(
            f"Expected {AYAH_COUNT} QPC Hafs records, found {len(dump) if isinstance(dump, dict) else '?'}"
        )
    ayat: dict[tuple[int, int], str] = {}
    surah_counts: dict[int, int] = {}
    last_ayah_for_surah: dict[int, int] = {}
    ids: list[int] = []
    for key, row in dump.items():
        if not isinstance(row, dict):
            raise ValidationError(f"QPC Hafs row {key!r} is not an object")
        if row.get("verse_key") != key:
            raise ValidationError(f"QPC Hafs verse_key mismatch at {key!r}")
        match = re.fullmatch(r"(\d+):(\d+)", str(key))
        if not match:
            raise ValidationError(f"Unexpected QPC Hafs key {key!r}")
        surah, ayah = int(match.group(1)), int(match.group(2))
        if row.get("surah") != surah or row.get("ayah") != ayah:
            raise ValidationError(f"QPC Hafs surah/ayah mismatch at {key!r}")
        if isinstance(row.get("id"), int):
            ids.append(row["id"])
        text = row.get("text")
        if not isinstance(text, str) or not text:
            raise ValidationError(f"QPC Hafs text missing at {key!r}")
        marker_match = re.fullmatch(r"(.*)[\u00a0 ]([\u0660-\u0669]+)", text, re.S)
        if not marker_match:
            raise ValidationError(f"QPC Hafs text lacks NBSP+digit marker at {key!r}")
        body, marker = marker_match.group(1), marker_match.group(2)
        if marker != arabic_digits(ayah):
            raise ValidationError(f"QPC Hafs marker {marker!r} does not match {key!r}")
        body = body.replace("\u00a0", " ")
        if not body or body != " ".join(body.split()):
            raise ValidationError(f"QPC Hafs text has irregular whitespace at {key!r}")
        for ch in body:
            if _is_forbidden_uthmani_source_char(ch):
                raise ValidationError(
                    f"Forbidden character U+{ord(ch):04X} in QPC Hafs source at {key!r}"
                )
        previous = last_ayah_for_surah.get(surah, 0)
        if ayah != previous + 1:
            raise ValidationError(
                f"Non-contiguous ayah numbering at {key!r}, previous {previous}"
            )
        last_ayah_for_surah[surah] = ayah
        surah_counts[surah] = surah_counts.get(surah, 0) + 1
        ayat[(surah, ayah)] = body

    if ids != list(range(1, AYAH_COUNT + 1)):
        raise ValidationError("QPC Hafs id sequence is not 1..6236")
    if len(ayat) != AYAH_COUNT:
        raise ValidationError(f"Expected {AYAH_COUNT} ayat, found {len(ayat)}")
    if len(surah_counts) != SURAH_COUNT or sorted(surah_counts) != list(
        range(1, SURAH_COUNT + 1)
    ):
        raise ValidationError("Expected surahs 1..114")
    if sum(surah_counts.values()) != AYAH_COUNT:
        raise ValidationError("Surah ayah counts do not sum to 6236")

    basmalah = ayat[(1, 1)]
    if not basmalah or any(_is_forbidden_uthmani_source_char(c) for c in basmalah):
        raise ValidationError("Invalid QPC Hafs basmalah in 1:1")
    for surah in range(2, SURAH_COUNT + 1):
        first = ayat[(surah, 1)]
        if surah != 9 and first.startswith(basmalah):
            raise ValidationError(f"QPC Hafs {surah}:1 already starts with basmalah")
    if basmalah not in ayat[(27, 30)]:
        raise ValidationError("QPC Hafs 27:30 is missing its in-text basmalah")
    sajda = sum(text.count("\u06E9") for text in ayat.values())
    if sajda != 15:
        raise ValidationError(f"Expected 15 QPC Hafs sajda signs, found {sajda}")
    return {
        "ayat": ayat,
        "basmalah": basmalah,
        "version": QPC_HAFS_VERSION,
    }


def effective_qpc_hafs_ayat(parsed: dict[str, object]) -> dict[tuple[int, int], str]:
    """QPC Hafs ayat with the documented basmalah prefix for surahs 2..114 except 9."""
    source = parsed["ayat"]
    assert isinstance(source, dict)
    basmalah = str(parsed["basmalah"])
    effective: dict[tuple[int, int], str] = {}
    for (surah, ayah), text in source.items():
        if ayah == 1 and surah not in (1, 9):
            text = basmalah + " " + text
        effective[(surah, ayah)] = text
    return effective


def parse_quranpedia(path: Path = QURANPEDIA_SOURCE) -> dict[str, object]:
    """Parse the pinned Quranpedia Hafs Nastaliq dump (Indo-Pak script)."""
    try:
        with gzip.open(path, "rt", encoding="utf-8") as handle:
            dump = json.load(handle)
    except Exception as exc:
        raise ValidationError(f"Could not read Quranpedia dump: {exc}") from exc
    license_info = dump.get("license")
    if not isinstance(license_info, dict):
        raise ValidationError("Quranpedia licence block is missing")
    if license_info.get("version") != QURANPEDIA_VERSION:
        raise ValidationError(
            f"Quranpedia dump version {license_info.get('version')!r} "
            f"does not match pinned {QURANPEDIA_VERSION!r}"
        )
    data = dump.get("data")
    if not isinstance(data, dict):
        raise ValidationError("Quranpedia data block is missing")
    surahs = data.get("surahs")
    if not isinstance(surahs, list) or len(surahs) != SURAH_COUNT:
        raise ValidationError(f"Expected {SURAH_COUNT} surahs in Quranpedia dump")

    ayat: dict[tuple[int, int], str] = {}
    for surah_index, surah in enumerate(surahs, start=1):
        if surah.get("id") != surah_index:
            raise ValidationError(f"Quranpedia surah id mismatch at {surah_index}")
        ayah_rows = surah.get("ayahs")
        if not isinstance(ayah_rows, list) or not ayah_rows:
            raise ValidationError(f"Quranpedia surah {surah_index} has no ayat")
        for expected_number, row in enumerate(ayah_rows, start=1):
            if row.get("number") != expected_number:
                raise ValidationError(
                    f"Quranpedia numbering mismatch at {surah_index}:{expected_number}"
                )
            if str(row.get("surah")) != str(surah_index):
                raise ValidationError(
                    f"Quranpedia surah field mismatch at {surah_index}:{expected_number}"
                )
            text = row.get("text")
            if not isinstance(text, str) or not text or text != " ".join(text.split()):
                raise ValidationError(
                    f"Quranpedia text is empty or has irregular whitespace at "
                    f"{surah_index}:{expected_number}"
                )
            for ch in text:
                if _is_forbidden_indopak_char(ch):
                    raise ValidationError(
                        f"Forbidden character U+{ord(ch):04X} in Quranpedia source at "
                        f"{surah_index}:{expected_number}"
                    )
            ayat[(surah_index, expected_number)] = text

    if len(ayat) != AYAH_COUNT:
        raise ValidationError(f"Expected {AYAH_COUNT} ayat in Quranpedia dump, found {len(ayat)}")
    basmalah = ayat[(1, 1)]
    if not basmalah or any(_is_forbidden_indopak_char(c) for c in basmalah):
        raise ValidationError("Invalid basmalah in Quranpedia 1:1")
    # Source ayah 1 of surahs 2..114 must not already contain the basmalah
    # (would double-prefix), except 1:1 itself and 27:30 which is not ayah 1.
    for surah in range(2, SURAH_COUNT + 1):
        first = ayat[(surah, 1)]
        if first.startswith(basmalah):
            raise ValidationError(f"Quranpedia {surah}:1 already starts with basmalah")
    if basmalah not in ayat[(27, 30)]:
        raise ValidationError("Quranpedia 27:30 is missing its in-text basmalah")
    return {
        "ayat": ayat,
        "basmalah": basmalah,
        "version": QURANPEDIA_VERSION,
    }


def effective_quranpedia_ayat(
    parsed: dict[str, object],
) -> dict[tuple[int, int], str]:
    """Source ayat with the documented basmalah prefix for surahs 2..114 except 9."""
    source = parsed["ayat"]
    assert isinstance(source, dict)
    basmalah = str(parsed["basmalah"])
    effective: dict[tuple[int, int], str] = {}
    for (surah, ayah), text in source.items():
        if ayah == 1 and surah not in (1, 9):
            text = basmalah + " " + text
        effective[(surah, ayah)] = text
    return effective


def _ts_array_body(source: str, name: str) -> str:
    match = re.search(
        r"export const " + re.escape(name) + r"[^=]*=\s*\[(.*?)\]\s*as const",
        source,
        re.S,
    )
    if not match:
        raise ValidationError(f"Could not find {name} in quran-meta HafsLists.ts")
    return match.group(1)


def parse_quran_meta(path: Path = QURAN_META_SOURCE) -> dict[str, object]:
    source = path.read_text(encoding="utf-8")
    page_body = re.sub(r"//.*", "", _ts_array_body(source, "PageList"))
    juz_body = re.sub(r"//.*", "", _ts_array_body(source, "JuzList"))
    page_starts = [int(x) for x in re.findall(r"\d+", page_body)]
    juz_starts = [int(x) for x in re.findall(r"\d+", juz_body)]

    if len(page_starts) != PAGE_COUNT + 2:
        raise ValidationError(
            f"Unexpected PageList length {len(page_starts)} (expected {PAGE_COUNT + 2})"
        )
    if page_starts[0] != 0 or page_starts[1] != 1 or page_starts[-1] != AYAH_COUNT + 1:
        raise ValidationError("Unexpected PageList endpoints/sentinels")
    if any(a >= b for a, b in zip(page_starts[1:], page_starts[2:])):
        raise ValidationError("PageList is not strictly increasing")
    if len(juz_starts) != 32:
        raise ValidationError(f"Unexpected JuzList length {len(juz_starts)}")
    if juz_starts[0] != 0 or juz_starts[1] != 1 or juz_starts[-1] != AYAH_COUNT + 1:
        raise ValidationError("Unexpected JuzList endpoints/sentinels")
    if any(a >= b for a, b in zip(juz_starts[1:], juz_starts[2:])):
        raise ValidationError("JuzList is not strictly increasing")

    surah_rows = re.findall(r"\[([^\[\]]+)\]", _ts_array_body(source, "SurahList"))
    # Dummy row at index 0, 114 surahs at 1..114, sentinel at 115 (start 6237).
    if len(surah_rows) != SURAH_COUNT + 2:
        raise ValidationError(f"Expected 116 SurahList rows, found {len(surah_rows)}")
    surahs: list[tuple[int, int]] = []
    next_global = 1
    for row in surah_rows[1 : SURAH_COUNT + 1]:
        numbers = [
            int(x)
            for x in re.findall(r"(?<![\w.-])-?\d+", row.split('"')[0])
        ]
        if len(numbers) < 2:
            raise ValidationError(f"Could not parse SurahList row {row!r}")
        start, count = numbers[0], numbers[1]
        if start != next_global:
            raise ValidationError(
                f"Surah start {start} does not follow previous surah end {next_global - 1}"
            )
        surahs.append((start, count))
        next_global += count
    if next_global != AYAH_COUNT + 1:
        raise ValidationError("SurahList ayah counts do not cover 6236 ayat")
    sentinel_numbers = [
        int(x)
        for x in re.findall(r"(?<![\w.-])-?\d+", surah_rows[-1].split('"')[0])
    ]
    if sentinel_numbers[0] != AYAH_COUNT + 1:
        raise ValidationError("SurahList sentinel row does not start at 6237")

    id_to_surah_ayah: dict[int, tuple[int, int]] = {}
    for surah_index, (start, count) in enumerate(surahs, start=1):
        for ayah in range(1, count + 1):
            id_to_surah_ayah[start + ayah - 1] = (surah_index, ayah)

    return {
        "page_starts": page_starts,
        "juz_starts": juz_starts,
        "surahs": surahs,
        "id_to_surah_ayah": id_to_surah_ayah,
    }


def surah_ayah_id(meta: dict[str, object], surah: int, ayah: int) -> int:
    starts = meta["surahs"]
    assert isinstance(starts, list)
    start, count = starts[surah - 1]
    if not 1 <= ayah <= count:
        raise ValidationError(f"Ayah out of range: {surah}:{ayah}")
    return start + ayah - 1


def page_of_id(meta: dict[str, object], ayah_id: int) -> int:
    page_starts = meta["page_starts"]
    assert isinstance(page_starts, list)
    if not 1 <= ayah_id <= AYAH_COUNT:
        raise ValidationError(f"Ayah id out of range: {ayah_id}")
    page = bisect_right(page_starts, ayah_id) - 1
    if not 1 <= page <= PAGE_COUNT:
        raise ValidationError(f"Could not map ayah id {ayah_id} to a page")
    return page


def page_ayat(
    meta: dict[str, object],
) -> dict[int, list[tuple[int, int]]]:
    """Map page number -> ordered list of (surah, ayah)."""

    page_starts = meta["page_starts"]
    id_to_surah_ayah = meta["id_to_surah_ayah"]
    assert isinstance(page_starts, list)
    assert isinstance(id_to_surah_ayah, dict)
    pages: dict[int, list[tuple[int, int]]] = {p: [] for p in range(1, PAGE_COUNT + 1)}
    for ayah_id in range(1, AYAH_COUNT + 1):
        page = page_of_id(meta, ayah_id)
        pages[page].append(id_to_surah_ayah[ayah_id])
    return pages


def parse_juz_pages_kt(path: Path = JUZ_PAGES_KT) -> list[tuple[int, int, int]]:
    source = path.read_text(encoding="utf-8")
    matches = [
        (int(j), int(first), int(last))
        for j, first, last in re.findall(
            r"JuzPageRange\(\s*(\d+)\s*,\s*(\d+)\s*,\s*(\d+)\s*\)",
            source,
        )
        if int(j) >= 1
    ]
    if len(matches) != 30:
        raise ValidationError(f"Expected 30 JuzPageRange entries, found {len(matches)}")
    expected_next = 1
    for expected_juz, (juz, first, last) in enumerate(matches, start=1):
        if juz != expected_juz:
            raise ValidationError(f"Juz range out of order at {juz}")
        if first != expected_next or last < first:
            raise ValidationError(f"Juz ranges not contiguous at Juz {juz}")
        expected_next = last + 1
    if expected_next != PAGE_COUNT + 1:
        raise ValidationError("Juz ranges do not cover all 604 pages")
    counts = {j: last - first + 1 for j, first, last in matches}
    expected_counts = {j: 20 for j in range(1, 31)}
    expected_counts.update(
        {1: 21, 6: 19, 7: 21, 10: 19, 11: 21, 30: 23}
    )
    if counts != expected_counts:
        raise ValidationError(f"Corrected Juz page counts drifted: {counts}")
    return matches


def juz_of_page(ranges: list[tuple[int, int, int]], page: int) -> int:
    for juz, first, last in ranges:
        if first <= page <= last:
            return juz
    raise ValidationError(f"Page {page} is not in any Juz range")


def validate_source_invariants() -> tuple[
    dict[tuple[int, int], str],
    dict[str, object],
    list[tuple[int, int, int]],
]:
    qpc_parsed = parse_qpc_hafs()
    ayat = effective_qpc_hafs_ayat(qpc_parsed)
    meta = parse_quran_meta()
    ranges = parse_juz_pages_kt()
    pages = page_ayat(meta)
    id_to_sa = meta["id_to_surah_ayah"]
    assert isinstance(id_to_sa, dict)
    juz_starts = meta["juz_starts"]
    assert isinstance(juz_starts, list)

    # Shared mid-page Juz starts use quran-meta boundaries, assigned to later Juz.
    for juz, expected_page in SHARED_BOUNDARY_PAGES.items():
        start_id = juz_starts[juz]
        previous_id = start_id - 1
        if page_of_id(meta, previous_id) != expected_page:
            raise ValidationError(
                f"Shared Juz {juz} start previous ayah not on page {expected_page}"
            )
        if page_of_id(meta, start_id) != expected_page:
            raise ValidationError(
                f"Shared Juz {juz} start ayah not on page {expected_page}"
            )
    if juz_of_page(ranges, 62) != 4 or juz_of_page(ranges, 121) != 7:
        raise ValidationError("Shared page Juz assignment drifted (62/121)")
    if juz_of_page(ranges, 201) != 11 or juz_of_page(ranges, 502) != 26:
        raise ValidationError("Shared page Juz assignment drifted (201/502)")

    # Al-Kahf track: 18:1..18:110 on pages 293..304, with 17:105..111 opening p293.
    al_kahf_first = surah_ayah_id(meta, 18, 1)
    al_kahf_last = surah_ayah_id(meta, 18, 110)
    if page_of_id(meta, al_kahf_first) != AL_KAHF_START_PAGE:
        raise ValidationError("Al-Kahf 18:1 is not on page 293")
    if page_of_id(meta, al_kahf_last) != AL_KAHF_END_PAGE:
        raise ValidationError("Al-Kahf 18:110 is not on page 304")
    for ayah in range(1, 111):
        page = page_of_id(meta, surah_ayah_id(meta, 18, ayah))
        if not AL_KAHF_START_PAGE <= page <= AL_KAHF_END_PAGE:
            raise ValidationError(f"Al-Kahf 18:{ayah} falls outside pages 293-304")
    for ayah in range(105, 112):
        if page_of_id(meta, surah_ayah_id(meta, 17, ayah)) != 293:
            raise ValidationError(f"17:{ayah} is not on page 293")
    for ayah in range(1, 5):
        if page_of_id(meta, surah_ayah_id(meta, 18, ayah)) != 293:
            raise ValidationError(f"18:{ayah} is not on page 293")
    if page_of_id(meta, surah_ayah_id(meta, 19, 1)) != 305:
        raise ValidationError("19:1 should begin page 305 after Al-Kahf track")

    # Juz 16 begins inside the Al-Kahf track at page 302 (9:93 starts Juz 11; Juz 16 starts 18:75).
    juz16_start = juz_starts[16]
    if page_of_id(meta, juz16_start) != 302:
        raise ValidationError("Juz 16 does not begin on page 302")

    # Canonical sample: pages 62-69 contain 62 ayah end markers.
    count = 0
    for page in CANONICAL_TOTAL_PAGES:
        count += len(pages[page])
    if count != CANONICAL_AYAT:
        raise ValidationError(
            f"Canonical pages 62-69 have {count} ayat, expected {CANONICAL_AYAT}"
        )

    # Every ayah's text exists and page mapping is complete.
    for page, ayahs in pages.items():
        if not ayahs:
            raise ValidationError(f"Page {page} has no ayat")
        for surah, ayah in ayahs:
            if (surah, ayah) not in ayat:
                raise ValidationError(f"Missing text for {surah}:{ayah}")
    return ayat, meta, ranges

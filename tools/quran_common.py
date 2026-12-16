"""Shared source parsing and invariants for the Shabgah Quran asset pipeline."""

from __future__ import annotations

import hashlib
import re
from bisect import bisect_right
from pathlib import Path

REPO_ROOT = Path(__file__).resolve().parent.parent
TANZIL_SOURCE = REPO_ROOT / "tools" / "sources" / "tanzil" / "tanzil-uthmani-v1.1.txt"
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
FONT_SOURCE = REPO_ROOT / "app" / "src" / "main" / "res" / "font" / "amiri_quran.ttf"
MUSHAF_FONT_SOURCES = {
    "Noto Naskh Arabic": REPO_ROOT
    / "app"
    / "src"
    / "main"
    / "res"
    / "font"
    / "noto_naskh_arabic.ttf",
    "Amiri Quran": FONT_SOURCE,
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
PAGES_DIR = ASSETS_ROOT / "quran" / "pages"
LICENSES_DIR = ASSETS_ROOT / "licenses"
MANIFEST_PATH = ASSETS_ROOT / "quran" / "manifest.json"
CHECKSUMS_PATH = REPO_ROOT / "tools" / "sources" / "CHECKSUMS.sha256"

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


def ayah_marker_text(ayah: int) -> str:
    # Typographic end marker, not part of the verbatim Tanzil text.
    return "\uFD3F" + arabic_digits(ayah) + "\uFD3E"


def parse_tanzil(path: Path = TANZIL_SOURCE) -> dict[tuple[int, int], str]:
    """Parse the pinned Tanzil Uthmani v1.1 file (surah|ayah|text lines)."""

    raw = path.read_text(encoding="utf-8")
    notice = False
    ayat: dict[tuple[int, int], str] = {}
    surah_counts: dict[int, int] = {}
    last_ayah_for_surah: dict[int, int] = {}
    for line in raw.splitlines():
        if line.startswith("#"):
            if "Tanzil Quran Text" in line or "PLEASE DO NOT REMOVE" in line:
                notice = True
            continue
        if not line:
            continue
        match = re.match(r"^(\d+)\|(\d+)\|(.*)$", line)
        if not match:
            raise ValidationError(f"Unexpected Tanzil line: {line[:60]!r}")
        surah, ayah, text = int(match.group(1)), int(match.group(2)), match.group(3)
        if not text or text != " ".join(text.split()):
            raise ValidationError(
                f"Tanzil text is empty or has non-single-space whitespace at {surah}:{ayah}"
            )
        previous = last_ayah_for_surah.get(surah, 0)
        if ayah != previous + 1:
            raise ValidationError(
                f"Non-contiguous ayah numbering at {surah}:{ayah}, previous {previous}"
            )
        last_ayah_for_surah[surah] = ayah
        surah_counts[surah] = surah_counts.get(surah, 0) + 1
        if (surah, ayah) in ayat:
            raise ValidationError(f"Duplicate ayah {surah}:{ayah}")
        ayat[(surah, ayah)] = text

    if not notice:
        raise ValidationError("Tanzil copyright/terms block is missing")
    if len(ayat) != AYAH_COUNT:
        raise ValidationError(f"Expected {AYAH_COUNT} ayat, found {len(ayat)}")
    if len(surah_counts) != SURAH_COUNT or sorted(surah_counts) != list(
        range(1, SURAH_COUNT + 1)
    ):
        raise ValidationError("Expected surahs 1..114")
    if sum(surah_counts.values()) != AYAH_COUNT:
        raise ValidationError("Surah ayah counts do not sum to 6236")
    return ayat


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
    ayat = parse_tanzil()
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

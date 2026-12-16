# Offline mushaf data: Tanzil text, quran-meta pages, generated 15-line layout

We need a verified 604-page Madani mushaf that can ship fully offline with no
network permission, without passing off an unlicensed dataset as ours. The
Quran Foundation API cannot be used: its developer terms prohibit raw-data
redistribution and build-time/offline bundles outside Content Sync, and Content
Sync requires online refresh at least every seven days. Datasets refetched from
Quran.com carry the same problem. A third-party line-level layout whose terms
are unclear is not acceptable either.

**Decision.** Build the page layout ourselves from separately licensed pieces:

- **Text:** Tanzil Project Uthmani Quran text, used verbatim under its
  CC BY 3.0 terms. This means no text changes, the Tanzil copyright notice is
  kept in the data files, and the app credits Tanzania Project with a link to
  tanzil.net. Verse-end markers and page breaks are typographic, not edits to
  the text.
- **Page/Juz metadata:** `quran-center/quran-meta` Hafs lists (MIT): the
  ayah-to-page and ayah-to-Juz boundaries for the 604-page Madani mushaf, plus
  its validation helpers. We use the metadata, not its optional runtime
  package, and keep the MIT notice.
- **Font:** Amiri Quran (OFL), provisional until the dark-room device test;
  plain monochrome only. No KFGQPC/QPC or Ahsanul Bayan font is bundled without
  separate permission.
- **Line layout:** generated in our build pipeline from the Tanzil text and the
  quran-meta page boundaries, fitted into at most 15 line slots per page. This
  is our own line-breaking; we do **not** claim the exact printed line breaks
  of the KFGQPC Madani mushaf. Page boundaries, page numbers, Juz ranges and
  ayat are the standard 604-page Madani ones. Pages 1–2 are short (8 line
  entries), so validation checks ≤15 line slots, not exactly 15 text lines.

**Consequences.**

- The offline build is licence-clean and self-contained: no network, no
  Quran.com/Quran Foundation content, no unexplained third-party layout.
- Line breaks can differ from the printed Madani mushaf. For a normal reader
  who wants a calm fixed page, that is acceptable; the canonical page content
  and page/Juz arithmetic stay correct. If exact printed line fidelity or an
  Indo-Pak script becomes a hard requirement, this decision must be reopened
  with a different licensed source.
- Text/script is Uthmani (Tanzil), not the Indo-Pak script in Ahsanul Bayan.
  The font/size comfort test still decides the face; if the user rejects
  Uthmani shapes, the data path must be revisited.
- The banner/page numbering still uses the corrected 15-line Madani table:
  Juz 6/10 are 19 pages; Juz 7/11 are 21; shared pages 62, 121, 201, 502 are
  assigned to the later Juz; Al-Kahf track is pages 293–304 (p293 includes
  17:105–111; p304 ends 18:110).
- Every asset addition must record source URL/version, licence text and a
  checksum; the app's Progress credits screen carries the attribution.

**Amended 2026-12-15 (ADR 0006).** The generated line breaks are metadata
only; they are not displayed as fixed line breaks. The renderer flows the
verified page text naturally at the current device width, font and text size.
Page boundaries, ayah metadata, Juz ranges and the pinned licences/checksums
stay as described here.

**Amended 2026-12-15 (multi-screen reader model; see ADR 0005).** The stored
`<=15` logical line slots are the generated page layout (size-independent
content units) and remain what the validation script checks. At render time
the reader measures the full page at the chosen text size and splits wrapped
visual lines into 1-N fitted screens; it never rewrites the stored text or
claims printed KFGQPC line fidelity. Each page asset also carries ayah end
positions within its logical lines so ayah counting happens atomically on page
completion. Assets are generated from the pinned Tanzil Uthmani v1.1 file and
pinned `quran-meta` Hafs lists (commit recorded), with the Tanzil copyright
notice, MIT notice and OFL font notice shipped in `assets/licenses/`; per-page
engines load lazily off the main thread. The asset-size budget remains ≤10 MB
for text/layout/font assets.

**Rejected:** Quran Foundation API data (licence bars offline bundles);
Quran.com-derived line datasets such as mushaf-layout (data licence not
cleared); KFGQPC/QPC font+data bundles without confirmed redistribution terms;
third-party line-level data with no licence; generating or editing Quran text
to make it fit.

**Amended 2026-12-16 (ADR 0007, dual script).** Adds a second, pinned text
source: Quranpedia.net Hafs Nastaliq dump (version 2026-12-16, sha256
`b9d9ed60…`, free in apps / credit + version if redistributed as a dataset)
with the unmodified KFGQPC Nastaleeq Regular v0.10 OTF (embedded EULA allows
free use/copy/distribute unmodified; full EULA + credit shipped). Indo-Pak is
the default script; both scripts share the same quran-meta 604-page mapping
and generate per-script page assets (`assets/quran/{uthmani,indopak}/pages`)
under manifest/page schema 2. The old pre-ADR-0006 multi-screen note above is
historical. The hard 10 MB asset-size cap is retired at the user's request:
total size is reported by the validator but not a failure gate; keep assets
lightweight without blocking useful features over a few MB.

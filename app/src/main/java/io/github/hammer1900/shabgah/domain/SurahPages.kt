package io.github.hammer1900.shabgah.domain

/**
 * Surah names and the 604-page Madani page span each surah touches.
 *
 * Derived from the same pinned sources as the page assets:
 * quran-meta Hafs page starts (MIT) for spans and the Quranpedia Hafs
 * Nastaliq dump (version 2026-12-16) for the Arabic surah titles. The
 * English names are standard transliterations. Kept in sync by
 * SurahPagesTest. The Arabic name is display metadata only, never Quran text.
 */
data class SurahPageSpan(
    val number: Int,
    val name: String,
    val arabicName: String,
    val firstPage: Int,
    val lastPage: Int,
)

object SurahPages {
    val spans: List<SurahPageSpan> = listOf(
        SurahPageSpan(1, "Al-Fatihah", "الفاتحة", 1, 1),
        SurahPageSpan(2, "Al-Baqarah", "البقرة", 2, 49),
        SurahPageSpan(3, "Ali 'Imran", "آل عمران", 50, 76),
        SurahPageSpan(4, "An-Nisa", "النساء", 77, 106),
        SurahPageSpan(5, "Al-Ma'idah", "المائدة", 106, 127),
        SurahPageSpan(6, "Al-An'am", "الأنعام", 128, 150),
        SurahPageSpan(7, "Al-A'raf", "الأعراف", 151, 176),
        SurahPageSpan(8, "Al-Anfal", "الأنفال", 177, 186),
        SurahPageSpan(9, "At-Tawbah", "التوبة", 187, 207),
        SurahPageSpan(10, "Yunus", "يونس", 208, 221),
        SurahPageSpan(11, "Hud", "هود", 221, 235),
        SurahPageSpan(12, "Yusuf", "يوسف", 235, 248),
        SurahPageSpan(13, "Ar-Ra'd", "الرعد", 249, 255),
        SurahPageSpan(14, "Ibrahim", "إبراهيم", 255, 261),
        SurahPageSpan(15, "Al-Hijr", "الحجر", 262, 267),
        SurahPageSpan(16, "An-Nahl", "النحل", 267, 281),
        SurahPageSpan(17, "Al-Isra", "الإسراء", 282, 293),
        SurahPageSpan(18, "Al-Kahf", "الكهف", 293, 304),
        SurahPageSpan(19, "Maryam", "مريم", 305, 312),
        SurahPageSpan(20, "Taha", "طه", 312, 321),
        SurahPageSpan(21, "Al-Anbiya", "الأنبياء", 322, 331),
        SurahPageSpan(22, "Al-Hajj", "الحج", 332, 341),
        SurahPageSpan(23, "Al-Mu'minun", "المؤمنون", 342, 349),
        SurahPageSpan(24, "An-Nur", "النور", 350, 359),
        SurahPageSpan(25, "Al-Furqan", "الفرقان", 359, 366),
        SurahPageSpan(26, "Ash-Shu'ara", "الشعراء", 367, 376),
        SurahPageSpan(27, "An-Naml", "النمل", 377, 385),
        SurahPageSpan(28, "Al-Qasas", "القصص", 385, 396),
        SurahPageSpan(29, "Al-'Ankabut", "العنكبوت", 396, 404),
        SurahPageSpan(30, "Ar-Rum", "الروم", 404, 410),
        SurahPageSpan(31, "Luqman", "لقمان", 411, 414),
        SurahPageSpan(32, "As-Sajdah", "السجدة", 415, 417),
        SurahPageSpan(33, "Al-Ahzab", "الأحزاب", 418, 427),
        SurahPageSpan(34, "Saba", "سبأ", 428, 434),
        SurahPageSpan(35, "Fatir", "فاطر", 434, 440),
        SurahPageSpan(36, "Ya-Sin", "يس", 440, 445),
        SurahPageSpan(37, "As-Saffat", "الصافات", 446, 452),
        SurahPageSpan(38, "Sad", "ص", 453, 458),
        SurahPageSpan(39, "Az-Zumar", "الزمر", 458, 467),
        SurahPageSpan(40, "Ghafir", "غافر", 467, 476),
        SurahPageSpan(41, "Fussilat", "فصلت", 477, 482),
        SurahPageSpan(42, "Ash-Shura", "الشورى", 483, 489),
        SurahPageSpan(43, "Az-Zukhruf", "الزخرف", 489, 495),
        SurahPageSpan(44, "Ad-Dukhan", "الدخان", 496, 498),
        SurahPageSpan(45, "Al-Jathiyah", "الجاثية", 499, 502),
        SurahPageSpan(46, "Al-Ahqaf", "الأحقاف", 502, 506),
        SurahPageSpan(47, "Muhammad", "محمد", 507, 510),
        SurahPageSpan(48, "Al-Fath", "الفتح", 511, 515),
        SurahPageSpan(49, "Al-Hujurat", "الحجرات", 515, 517),
        SurahPageSpan(50, "Qaf", "ق", 518, 520),
        SurahPageSpan(51, "Adh-Dhariyat", "الذاريات", 520, 523),
        SurahPageSpan(52, "At-Tur", "الطور", 523, 525),
        SurahPageSpan(53, "An-Najm", "النجم", 526, 528),
        SurahPageSpan(54, "Al-Qamar", "القمر", 528, 531),
        SurahPageSpan(55, "Ar-Rahman", "الرحمن", 531, 534),
        SurahPageSpan(56, "Al-Waqi'ah", "الواقعة", 534, 537),
        SurahPageSpan(57, "Al-Hadid", "الحديد", 537, 541),
        SurahPageSpan(58, "Al-Mujadilah", "المجادلة", 542, 545),
        SurahPageSpan(59, "Al-Hashr", "الحشر", 545, 548),
        SurahPageSpan(60, "Al-Mumtahanah", "الممتحنة", 549, 551),
        SurahPageSpan(61, "As-Saff", "الصف", 551, 552),
        SurahPageSpan(62, "Al-Jumu'ah", "الجمعة", 553, 554),
        SurahPageSpan(63, "Al-Munafiqun", "المنافقون", 554, 555),
        SurahPageSpan(64, "At-Taghabun", "التغابن", 556, 557),
        SurahPageSpan(65, "At-Talaq", "الطلاق", 558, 559),
        SurahPageSpan(66, "At-Tahrim", "التحريم", 560, 561),
        SurahPageSpan(67, "Al-Mulk", "الملك", 562, 564),
        SurahPageSpan(68, "Al-Qalam", "القلم", 564, 566),
        SurahPageSpan(69, "Al-Haqqah", "الحاقة", 566, 568),
        SurahPageSpan(70, "Al-Ma'arij", "المعارج", 568, 570),
        SurahPageSpan(71, "Nuh", "نوح", 570, 571),
        SurahPageSpan(72, "Al-Jinn", "الجن", 572, 573),
        SurahPageSpan(73, "Al-Muzzammil", "المزمل", 574, 575),
        SurahPageSpan(74, "Al-Muddaththir", "المدثر", 575, 577),
        SurahPageSpan(75, "Al-Qiyamah", "القيامة", 577, 578),
        SurahPageSpan(76, "Al-Insan", "الإنسان", 578, 580),
        SurahPageSpan(77, "Al-Mursalat", "المرسلات", 580, 581),
        SurahPageSpan(78, "An-Naba", "النبأ", 582, 583),
        SurahPageSpan(79, "An-Nazi'at", "النازعات", 583, 584),
        SurahPageSpan(80, "'Abasa", "عبس", 585, 585),
        SurahPageSpan(81, "At-Takwir", "التكوير", 586, 586),
        SurahPageSpan(82, "Al-Infitar", "الإنفطار", 587, 587),
        SurahPageSpan(83, "Al-Mutaffifin", "المطففين", 587, 589),
        SurahPageSpan(84, "Al-Inshiqaq", "الإنشقاق", 589, 589),
        SurahPageSpan(85, "Al-Buruj", "البروج", 590, 590),
        SurahPageSpan(86, "At-Tariq", "الطارق", 591, 591),
        SurahPageSpan(87, "Al-A'la", "الأعلى", 591, 592),
        SurahPageSpan(88, "Al-Ghashiyah", "الغاشية", 592, 592),
        SurahPageSpan(89, "Al-Fajr", "الفجر", 593, 594),
        SurahPageSpan(90, "Al-Balad", "البلد", 594, 594),
        SurahPageSpan(91, "Ash-Shams", "الشمس", 595, 595),
        SurahPageSpan(92, "Al-Layl", "الليل", 595, 596),
        SurahPageSpan(93, "Ad-Duha", "الضحى", 596, 596),
        SurahPageSpan(94, "Ash-Sharh", "الشرح", 596, 596),
        SurahPageSpan(95, "At-Tin", "التين", 597, 597),
        SurahPageSpan(96, "Al-'Alaq", "العلق", 597, 597),
        SurahPageSpan(97, "Al-Qadr", "القدر", 598, 598),
        SurahPageSpan(98, "Al-Bayyinah", "البينة", 598, 599),
        SurahPageSpan(99, "Az-Zalzalah", "الزلزلة", 599, 599),
        SurahPageSpan(100, "Al-'Adiyat", "العاديات", 599, 600),
        SurahPageSpan(101, "Al-Qari'ah", "القارعة", 600, 600),
        SurahPageSpan(102, "At-Takathur", "التكاثر", 600, 600),
        SurahPageSpan(103, "Al-'Asr", "العصر", 601, 601),
        SurahPageSpan(104, "Al-Humazah", "الهمزة", 601, 601),
        SurahPageSpan(105, "Al-Fil", "الفيل", 601, 601),
        SurahPageSpan(106, "Quraysh", "قريش", 602, 602),
        SurahPageSpan(107, "Al-Ma'un", "الماعون", 602, 602),
        SurahPageSpan(108, "Al-Kawthar", "الكوثر", 602, 602),
        SurahPageSpan(109, "Al-Kafirun", "الكافرون", 603, 603),
        SurahPageSpan(110, "An-Nasr", "النصر", 603, 603),
        SurahPageSpan(111, "Al-Masad", "المسد", 603, 603),
        SurahPageSpan(112, "Al-Ikhlas", "الإخلاص", 604, 604),
        SurahPageSpan(113, "Al-Falaq", "الفلق", 604, 604),
        SurahPageSpan(114, "An-Nas", "الناس", 604, 604),
    )

    init {
        require(spans.size == 114) { "Expected 114 surahs" }
    }

    fun name(number: Int): String = spans[number - 1].name

    fun arabicName(number: Int): String = spans[number - 1].arabicName

    /** Surahs whose ayat appear on [page], in reading order. */
    fun namesForPage(page: Int): List<String> {
        require(page in 1..JuzPages.PAGE_COUNT) { "Page must be 1..604, was $page" }
        return spans.filter { page in it.firstPage..it.lastPage }.map { it.name }
    }

    /** Surah numbers whose ayat appear on [page], in reading order. */
    fun numbersForPage(page: Int): List<Int> {
        require(page in 1..JuzPages.PAGE_COUNT) { "Page must be 1..604, was $page" }
        return spans.filter { page in it.firstPage..it.lastPage }.map { it.number }
    }

    /** Arabic surah titles for [page], in reading order (display metadata only). */
    fun arabicNamesForPage(page: Int): List<String> {
        require(page in 1..JuzPages.PAGE_COUNT) { "Page must be 1..604, was $page" }
        return spans.filter { page in it.firstPage..it.lastPage }.map { it.arabicName }
    }
}

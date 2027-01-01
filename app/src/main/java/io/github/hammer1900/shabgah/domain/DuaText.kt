package io.github.hammer1900.shabgah.domain

/**
 * Verified Laylatul Qadr dua wording, fetched from Sunnah.com (Sunan Ibn
 * Majah 3850) and verified by the user on 2027-01-01 (he chose the Ibn
 * Majah form; Tirmidhi 3513's print adds one word). Stored codepoint-exact
 * as verified, no added punctuation. Reference lives in docs only; the
 * dua screen shows title + Arabic + back, never a source line.
 */
object DuaText {
    const val LAYLATUL_QADR: String =
        "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي"

    /**
     * Tahajjud opening dua, matn extracted verbatim from Sahih al-Bukhari
     * 1120 (Ibn `Abbas: the Prophet when he got up at night for Tahajjud
     * used to say it), fetched from Sunnah.com 2027-01-01 per the owner's
     * link. Stored form ends at the first variant `لا إِلَهَ إِلاَّ أَنْتَ`
     * (the page's parenthetical second variant and Sufyan's added sentence
     * stay in the hadith screen text, not in the dua). Owner to verify on
     * device like the Laylatul Qadr wording.
     */
    const val TAHAJJUD: String =
        "اللَّهُمَّ لَكَ الْحَمْدُ أَنْتَ قَيِّمُ السَّمَوَاتِ وَالأَرْضِ وَمَنْ فِيهِنَّ وَلَكَ الْحَمْدُ، لَكَ مُلْكُ السَّمَوَاتِ وَالأَرْضِ وَمَنْ فِيهِنَّ، وَلَكَ الْحَمْدُ أَنْتَ نُورُ السَّمَوَاتِ وَالأَرْضِ، وَلَكَ الْحَمْدُ أَنْتَ الْحَقُّ، وَوَعْدُكَ الْحَقُّ، وَلِقَاؤُكَ حَقٌّ، وَقَوْلُكَ حَقٌّ، وَالْجَنَّةُ حَقٌّ، وَالنَّارُ حَقٌّ، وَالنَّبِيُّونَ حَقٌّ، وَمُحَمَّدٌ صلى الله عليه وسلم حَقٌّ، وَالسَّاعَةُ حَقٌّ، اللَّهُمَّ لَكَ أَسْلَمْتُ، وَبِكَ آمَنْتُ وَعَلَيْكَ تَوَكَّلْتُ، وَإِلَيْكَ أَنَبْتُ، وَبِكَ خَاصَمْتُ، وَإِلَيْكَ حَاكَمْتُ، فَاغْفِرْ لِي مَا قَدَّمْتُ وَمَا أَخَّرْتُ، وَمَا أَسْرَرْتُ وَمَا أَعْلَنْتُ، أَنْتَ الْمُقَدِّمُ وَأَنْتَ الْمُؤَخِّرُ، لاَ إِلَهَ إِلاَّ أَنْتَ"
}

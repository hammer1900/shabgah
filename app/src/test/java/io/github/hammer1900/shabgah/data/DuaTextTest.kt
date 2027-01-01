package io.github.hammer1900.shabgah.data

import io.github.hammer1900.shabgah.domain.DuaText
import io.github.hammer1900.shabgah.domain.HadithText
import io.github.hammer1900.shabgah.domain.WitrText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DuaTextTest {
    @Test
    fun `laylatul qadr dua is the owner-verified ibn majah wording`() {
        // Pinned exact string (Sunan Ibn Majah 3850 form chosen by the
        // owner 2027-01-01; Tirmidhi 3513 print adds one word).
        assertEquals(
            "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
            DuaText.LAYLATUL_QADR,
        )
    }

    @Test
    fun `tahajjud dua is the bukhari 1120 matn to the first ending`() {
        assertEquals(
            "اللَّهُمَّ لَكَ الْحَمْدُ أَنْتَ قَيِّمُ السَّمَوَاتِ وَالأَرْضِ وَمَنْ فِيهِنَّ وَلَكَ الْحَمْدُ، لَكَ مُلْكُ السَّمَوَاتِ وَالأَرْضِ وَمَنْ فِيهِنَّ، وَلَكَ الْحَمْدُ أَنْتَ نُورُ السَّمَوَاتِ وَالأَرْضِ، وَلَكَ الْحَمْدُ أَنْتَ الْحَقُّ، وَوَعْدُكَ الْحَقُّ، وَلِقَاؤُكَ حَقٌّ، وَقَوْلُكَ حَقٌّ، وَالْجَنَّةُ حَقٌّ، وَالنَّارُ حَقٌّ، وَالنَّبِيُّونَ حَقٌّ، وَمُحَمَّدٌ صلى الله عليه وسلم حَقٌّ، وَالسَّاعَةُ حَقٌّ، اللَّهُمَّ لَكَ أَسْلَمْتُ، وَبِكَ آمَنْتُ وَعَلَيْكَ تَوَكَّلْتُ، وَإِلَيْكَ أَنَبْتُ، وَبِكَ خَاصَمْتُ، وَإِلَيْكَ حَاكَمْتُ، فَاغْفِرْ لِي مَا قَدَّمْتُ وَمَا أَخَّرْتُ، وَمَا أَسْرَرْتُ وَمَا أَعْلَنْتُ، أَنْتَ الْمُقَدِّمُ وَأَنْتَ الْمُؤَخِّرُ، لاَ إِلَهَ إِلاَّ أَنْتَ",
            DuaText.TAHAJJUD,
        )
        // The stored dua ends at the first variant; Sufyan's addition
        // lives only as the hadith screen note (English).
        assertTrue(HadithText.TAHAJJUD.note!!.contains("neither might nor power"))
        assertTrue(HadithText.TAHAJJUD.duaEnglish.contains("All the praises are for You"))
    }

    @Test
    fun `witr qunoot text is unchanged`() {
        assertEquals(
            "اللَّهُمَّ اهْدِنِي فِيمَنْ هَدَيْتَ، وَعَافِنِي فِيمَنْ عَافَيْتَ، وَتَوَلَّنِي فِيمَنْ تَوَلَّيْتَ، وَبَارِكْ لِي فِيمَا أَعْطَيْتَ، وَقِنِي شَرَّ مَا قَضَيْتَ، إِنَّكَ تَقْضِي وَلَا يُقْضَى عَلَيْكَ، وَإِنَّهُ لَا يَذِلُّ مَنْ وَالَيْتَ، وَلَا يَعِزُّ مَنْ عَادَيْتَ، تَبَارَكْتَ رَبَّنَا وَتَعَالَيْتَ.",
            WitrText.QUNOOT,
        )
    }

    @Test
    fun `hadith entries carry their sunnah references and english pages`() {
        assertEquals("Sunan Abi Dawud 1425", HadithText.WITR.referenceLabel)
        assertEquals("https://sunnah.com/abudawud:1425", HadithText.WITR.sunnahUrl)
        assertTrue(HadithText.WITR.context.contains("Al-Hasan ibn Ali"))
        assertTrue(HadithText.WITR.duaEnglish.contains("guide me among those"))

        assertEquals("Sunan Ibn Majah 3850", HadithText.LAYLATUL_QADR.referenceLabel)
        assertEquals("https://sunnah.com/ibnmajah:3850", HadithText.LAYLATUL_QADR.sunnahUrl)
        assertTrue(HadithText.LAYLATUL_QADR.context.contains("Laylatul-Qadr"))
        assertTrue(HadithText.LAYLATUL_QADR.duaEnglish.contains("You are Forgiving and love forgiveness"))

        assertEquals("Sahih al-Bukhari 1120", HadithText.TAHAJJUD.referenceLabel)
        assertEquals("https://sunnah.com/bukhari:1120", HadithText.TAHAJJUD.sunnahUrl)
        assertTrue(HadithText.TAHAJJUD.context.contains("Tahajjud prayer"))
        assertTrue(HadithText.TAHAJJUD.mentionNote())
    }

    private fun HadithText.Entry.mentionNote(): Boolean =
        note != null && duaEnglish.contains("I surrender to You")
}

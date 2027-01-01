package io.github.hammer1900.shabgah.domain

/**
 * English hadith pages behind each dua's tappable reference line (owner
 * decision 2027-01-01, revised same day): the screen shows only the
 * occasion/context and the translated dua, structured for reading -
 * the complete Arabic hadith lives at the Sunnah.com link, one tap away
 * on that screen. Wordings are the Sunnah.com English translations
 * (fetched 2027-01-01), lightly structured into [context] / [duaEnglish]
 * paragraphs / [note]; no Arabic text is stored here any more. URLs live
 * only here (pure domain, JVM-audited), never as visible UI text.
 */
object HadithText {
    data class Entry(
        val referenceLabel: String,
        val sunnahUrl: String,
        val context: String,
        val duaEnglish: String,
        val note: String? = null,
    )

    val WITR = Entry(
        referenceLabel = "Sunan Abi Dawud 1425",
        sunnahUrl = "https://sunnah.com/abudawud:1425",
        context = "Narrated Al-Hasan ibn Ali: the Messenger of Allah taught him words to say in the Witr prayer —",
        duaEnglish = "\"O Allah, guide me among those Thou hast guided, grant me security among those Thou hast granted security, take me into Thy charge among those Thou hast taken into Thy charge, bless me in what Thou hast given, guard me from the evil of what Thou hast decreed, for Thou dost decree, and nothing is decreed for Thee. He whom Thou befriendest is not humbled. Blessed and Exalted art Thou, our Lord.\"",
        note = "The version of Ibn Jawwas adds: in the supplication of the witr.",
    )

    val LAYLATUL_QADR = Entry(
        referenceLabel = "Sunan Ibn Majah 3850",
        sunnahUrl = "https://sunnah.com/ibnmajah:3850",
        context = "'Aishah asked the Messenger of Allah what she should say in her supplication if she came upon Laylatul-Qadr. He said, say:",
        duaEnglish = "\"O Allah, You are Forgiving and love forgiveness, so forgive me.\"",
    )

    val TAHAJJUD = Entry(
        referenceLabel = "Sahih al-Bukhari 1120",
        sunnahUrl = "https://sunnah.com/bukhari:1120",
        context = "Narrated Ibn 'Abbas: when the Prophet got up at night to offer the Tahajjud prayer, he used to say:",
        duaEnglish = """
            "O Allah! All the praises are for You. You are the Holder of the heavens and the earth and whatever is in them. All praises are Yours; You have possession of the heavens and the earth and whatever is in them. All praises are Yours; You are the Light of the heavens and the earth. All praises are Yours; You are the King of the heavens and the earth.

            All praises are Yours; You are the Truth and Your Promise is the truth, and to meet You is true. Your Word is the truth, and Paradise is true, and Hell is true, and all the Prophets are true; and Muhammad is true, and the Day of Resurrection is true.

            O Allah! I surrender to You; I believe in You and depend on You. I repent to You, and with Your help I argue, and I take You as a judge between us. Please forgive me my previous and future sins, and whatever I concealed or revealed. You are the One who brings forward and the One who puts back. There is none to be worshipped but You."
        """.trimIndent(),
        note = "Sufyan said that 'Abdul Karim Abu Umaiya added to the above: \"There is neither might nor power except with Allah.\"",
    )
}

package com.rouachedi.hilal

import java.time.ZonedDateTime

object Azkar {
    private val morning = listOf(
        "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ",
        "اللَّهُمَّ بِكَ أَصْبَحْنَا وَبِكَ أَمْسَيْنَا وَبِكَ نَحْيَا وَبِكَ نَمُوتُ وَإِلَيْكَ النُّشُور",
        "اللَّهُمَّ إِنِّي أَسْأَلُكَ عِلْمًا نَافِعًا وَرِزْقًا طَيِّبًا وَعَمَلًا مُتَقَبَّلًا"
    )

    private val evening = listOf(
        "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ، وَالْحَمْدُ لِلَّهِ",
        "اللَّهُمَّ بِكَ أَمْسَيْنَا وَبِكَ أَصْبَحْنَا وَبِكَ نَحْيَا وَبِكَ نَمُوتُ وَإِلَيْكَ الْمَصِير",
        "اللَّهُمَّ إِنِّي أَعُوذُ بِكَ مِنَ الْهَمِّ وَالْحَزَنِ وَالْعَجْزِ وَالْكَسَلِ"
    )

    private val postPrayer = listOf(
        "بعد الصلاة: سُبْحَانَ اللهِ ×33  •  الْحَمْدُ لِلَّهِ ×33  •  اللَّهُ أَكْبَرُ ×34",
        "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ وَحُسْنِ عِبَادَتِكَ",
        "أَسْتَغْفِرُ اللهَ ×3  •  اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ"
    )

    fun line(now: ZonedDateTime, prayerTimes: List<ZonedDateTime>): String {
        val nearPrayer = prayerTimes.any { prayer ->
            val elapsed = java.time.Duration.between(prayer, now).toMinutes()
            elapsed in 0..30
        }
        val hour = now.hour
        val choices = if (nearPrayer) postPrayer else if (hour < 12) morning else if (hour < 15) postPrayer else evening
        val index = ((now.toEpochSecond() / 600).toInt()).mod(choices.size)
        return choices[index]
    }
}

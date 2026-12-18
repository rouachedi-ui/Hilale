package com.rouachedi.hilal

import java.time.LocalDate

enum class Kind(val label: String) {
    WHITE("الأيام البيض"),
    RELIGIOUS("مناسبة دينية"),
    HISTORY("من تاريخ المسلمين")
}

data class Occasion(val title: String, val note: String, val kind: Kind)
data class Upcoming(val date: LocalDate, val h: HDate, val occ: Occasion)

object Occasions {
    private class E(val m: Int, val d: Int, val o: Occasion)

    private fun e(m: Int, d: Int, t: String, n: String, k: Kind) = E(m, d, Occasion(t, n, k))

    private val table: Map<Int, List<E>> = listOf(
        e(1, 1, "رأس السنة الهجرية", "مطلع عام هجري جديد. اعتُمد التأريخ الهجري في خلافة عمر بن الخطاب رضي الله عنه، ومبدؤه هجرة النبي ﷺ.", Kind.RELIGIOUS),
        e(1, 9, "تاسوعاء", "يُستحب صيامه مع عاشوراء.", Kind.RELIGIOUS),
        e(1, 10, "يوم عاشوراء", "يوم نجّى الله فيه موسى عليه السلام، وصيامه يكفّر السنة الماضية.", Kind.RELIGIOUS),
        e(3, 12, "المولد النبوي الشريف", "ذكرى مولد النبي ﷺ على القول المشهور، وهو يوم عطلة رسمية في الجزائر.", Kind.RELIGIOUS),
        e(4, 25, "معركة حطين (583 هـ)", "انتصر فيها صلاح الدين الأيوبي على الصليبيين، وتبعها فتح بيت المقدس.", Kind.HISTORY),
        e(5, 20, "فتح القسطنطينية (857 هـ)", "فتحها السلطان العثماني محمد الفاتح تحقيقًا لبشارة النبي ﷺ.", Kind.HISTORY),
        e(7, 12, "معركة الزلاقة (479 هـ)", "انتصر فيها المرابطون بقيادة يوسف بن تاشفين مع المعتمد بن عباد على ألفونسو السادس.", Kind.HISTORY),
        e(7, 27, "ذكرى الإسراء والمعراج", "رحلة النبي ﷺ من المسجد الحرام إلى المسجد الأقصى ثم العروج إلى السماء، على القول المشهور.", Kind.RELIGIOUS),
        e(8, 15, "نصف شعبان", "منتصف شهر شعبان، وتُصام فيه الأيام البيض. أما تخصيص ليلته بعبادة مخصوصة ففيه خلاف بين العلماء.", Kind.RELIGIOUS),
        e(9, 1, "غرة رمضان", "بداية شهر الصيام والقرآن، تقبّل الله منا ومنكم.", Kind.RELIGIOUS),
        e(9, 15, "منتصف رمضان", "انقضى نصف الشهر الكريم، فاستدرك ما بقي منه.", Kind.RELIGIOUS),
        e(9, 17, "غزوة بدر الكبرى (2 هـ)", "يوم الفرقان؛ أول معركة فاصلة بين المسلمين وقريش.", Kind.HISTORY),
        e(9, 20, "فتح مكة (8 هـ)", "دخل النبي ﷺ مكة فاتحًا وعفا عن أهلها.", Kind.HISTORY),
        e(9, 25, "معركة عين جالوت (658 هـ)", "هزم فيها المماليك بقيادة قطز جيش المغول.", Kind.HISTORY),
        e(10, 1, "عيد الفطر المبارك", "تقبّل الله طاعاتكم. لا يجوز صيام هذا اليوم.", Kind.RELIGIOUS),
        e(12, 1, "مطلع ذي الحجة", "بداية العشر الأوائل، وهي من أحب الأيام إلى الله للعمل الصالح.", Kind.RELIGIOUS),
        e(12, 9, "يوم عرفة", "يُستحب صيامه لغير الحاج، وهو يكفّر سنتين.", Kind.RELIGIOUS),
        e(12, 10, "عيد الأضحى المبارك", "يوم النحر. تقبّل الله منا ومنكم.", Kind.RELIGIOUS),
        e(12, 11, "أيام التشريق", "أيام أكل وشرب وذكر لله، ولا يُصام فيها.", Kind.RELIGIOUS),
        e(12, 12, "أيام التشريق", "أيام أكل وشرب وذكر لله، ولا يُصام فيها.", Kind.RELIGIOUS),
        e(12, 13, "أيام التشريق", "آخر أيام التشريق، ولا يُصام فيها.", Kind.RELIGIOUS)
    ).groupBy { it.m * 100 + it.d }

    /** مناسبات يوم هجري معيّن. */
    fun on(h: HDate): List<Occasion> {
        val out = mutableListOf<Occasion>()
        table[h.month * 100 + h.day]?.forEach { out += it.o }

        val white = h.day in 13..15 && h.month != 9 && !(h.month == 12 && h.day == 13)
        if (white) {
            out += Occasion(
                "من الأيام البيض",
                "اليوم ${h.day} ${h.monthName}: يُستحب صيام الأيام البيض (13 و14 و15) من كل شهر هجري.",
                Kind.WHITE
            )
        }
        if (h.month == 9 && h.day in intArrayOf(20, 22, 24, 26, 28)) {
            out += Occasion(
                "الليلة ليلة ${h.day + 1} من رمضان",
                "من الليالي الوترية في العشر الأواخر، فتحرَّ فيها ليلة القدر.",
                Kind.RELIGIOUS
            )
        }
        return out
    }

    fun upcoming(from: LocalDate, offset: Int, days: Int, includeWhite: Boolean = false): List<Upcoming> {
        val res = mutableListOf<Upcoming>()
        for (i in 0..days) {
            val d = from.plusDays(i.toLong())
            val h = Hijri.of(d, offset)
            for (o in on(h)) if (includeWhite || o.kind != Kind.WHITE) res += Upcoming(d, h, o)
        }
        return res
    }

    fun nextNotable(from: LocalDate, offset: Int): Upcoming? =
        upcoming(from.plusDays(1), offset, 400).firstOrNull()
}

package com.rouachedi.hilal

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

data class HDate(val day: Int, val month: Int, val year: Int) {
    val monthName: String get() = Hijri.months[month - 1]
    override fun toString() = "$day $monthName $year هـ"
}

object Hijri {
    val months = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الثاني", "جمادى الأولى", "جمادى الآخرة",
        "رجب", "شعبان", "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    // أسماء الأشهر الميلادية كما تُكتب في الجزائر
    val gregMonths = listOf(
        "جانفي", "فيفري", "مارس", "أفريل", "ماي", "جوان",
        "جويلية", "أوت", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    )

    fun weekday(d: LocalDate): String = when (d.dayOfWeek) {
        DayOfWeek.SATURDAY -> "السبت"
        DayOfWeek.SUNDAY -> "الأحد"
        DayOfWeek.MONDAY -> "الاثنين"
        DayOfWeek.TUESDAY -> "الثلاثاء"
        DayOfWeek.WEDNESDAY -> "الأربعاء"
        DayOfWeek.THURSDAY -> "الخميس"
        DayOfWeek.FRIDAY -> "الجمعة"
        else -> ""
    }

    /** تحويل التاريخ الميلادي إلى هجري (أم القرى) مع تعديل بالأيام (-1 / 0 / +1). */
    fun of(date: LocalDate, offset: Int = 0): HDate {
        val h = HijrahDate.from(date.plusDays(offset.toLong()))
        return HDate(
            h.get(ChronoField.DAY_OF_MONTH),
            h.get(ChronoField.MONTH_OF_YEAR),
            h.get(ChronoField.YEAR)
        )
    }

    fun greg(d: LocalDate) = "${d.dayOfMonth} ${gregMonths[d.monthValue - 1]} ${d.year}"

    fun nextMonthName(h: HDate) = months[h.month % 12]
}

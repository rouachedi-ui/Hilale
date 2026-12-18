package com.rouachedi.hilal

import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import kotlin.math.*

/** مواقيت الصلاة: الفجر 18° والعشاء 17° (قريب من طريقة وزارة الشؤون الدينية الجزائرية)، العصر بظل المثل. */
object Prayer {
    val names = listOf("الفجر", "الظهر", "العصر", "المغرب", "العشاء")

    /** دقائق منذ منتصف الليل المحلي لكل صلاة */
    fun minutes(date: LocalDate, lat: Double, lon: Double): List<Double> {
        val zone = ZoneId.systemDefault()
        val noon = date.atTime(12, 0)
        val tz = zone.rules.getOffset(noon.atZone(zone).toInstant()).totalSeconds / 3600.0
        val k = 12 / PI
        val d = noon.toEpochSecond(ZoneOffset.UTC) / 86400.0 + 2440587.5 - 2451545.0
        val g = Math.toRadians(357.529 + 0.98560028 * d)
        val q = 280.459 + 0.98564736 * d
        val l = Math.toRadians(q + 1.915 * sin(g) + 0.020 * sin(2 * g))
        val e = Math.toRadians(23.439 - 3.6e-7 * d)
        val dec = asin(sin(e) * sin(l))
        val ra = atan2(cos(e) * sin(l), cos(l)) * k
        var eq = ((q / 15 - ra) % 24 + 24) % 24
        if (eq > 12) eq -= 24
        val dh = 12 + tz - lon / 15 - eq
        val phi = Math.toRadians(lat)
        val den = cos(dec) * cos(phi)
        val sl = sin(dec) * sin(phi)
        fun t(a: Double) = acos(((-sin(Math.toRadians(a)) - sl) / den).coerceIn(-1.0, 1.0)) * k
        val aa = atan(1 / (1 + tan(abs(phi - dec))))
        val asr = acos(((sin(aa) - sl) / den).coerceIn(-1.0, 1.0)) * k
        return listOf(dh - t(18.0), dh, dh + asr, dh + t(0.833), dh + t(17.0)).map { it * 60 }
    }

    fun times(date: LocalDate, lat: Double, lon: Double): List<ZonedDateTime> {
        val start = date.atStartOfDay(ZoneId.systemDefault())
        return minutes(date, lat, lon).map { start.plusSeconds((it * 60).toLong()) }
    }

    /** (رقم الصلاة الحالية، وقت دخولها). قبل الفجر ترجع عشاء الأمس. */
    fun current(lat: Double, lon: Double, now: ZonedDateTime): Pair<Int, ZonedDateTime> {
        val today = times(now.toLocalDate(), lat, lon)
        for (i in 4 downTo 0) if (!today[i].isAfter(now)) return i to today[i]
        return 4 to times(now.toLocalDate().minusDays(1), lat, lon)[4]
    }

    /** (رقم الصلاة القادمة، وقتها). بعد العشاء ترجع فجر الغد. */
    fun next(lat: Double, lon: Double, now: ZonedDateTime): Pair<Int, ZonedDateTime> {
        val today = times(now.toLocalDate(), lat, lon)
        today.forEachIndexed { i, t -> if (t.isAfter(now)) return i to t }
        return 0 to times(now.toLocalDate().plusDays(1), lat, lon)[0]
    }
}

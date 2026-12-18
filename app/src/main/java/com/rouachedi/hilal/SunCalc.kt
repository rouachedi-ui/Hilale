package com.rouachedi.hilal

import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import kotlin.math.*

data class City(val name: String, val lat: Double, val lon: Double)

object Cities {
    const val DEFAULT = 2
    val list = listOf(
        City("الجزائر العاصمة", 36.753, 3.059),
        City("وهران", 35.697, -0.633),
        City("قسنطينة", 36.365, 6.615),
        City("عنابة", 36.900, 7.766),
        City("سطيف", 36.190, 5.413),
        City("باتنة", 35.555, 6.174),
        City("ميلة", 36.450, 6.264),
        City("جيجل", 36.820, 5.766),
        City("بجاية", 36.751, 5.057),
        City("بسكرة", 34.850, 5.728),
        City("تبسة", 35.404, 8.124),
        City("تلمسان", 34.878, -1.315),
        City("ورقلة", 31.950, 5.325),
        City("تمنراست", 22.785, 5.523),
        City("تيزي وزو", 36.717, 4.050),
        City("البليدة", 36.470, 2.830),
        City("سكيكدة", 36.876, 6.909),
        City("قالمة", 36.462, 7.426),
        City("سوق أهراس", 36.286, 7.951),
        City("خنشلة", 35.435, 7.143),
        City("أم البواقي", 35.876, 7.113),
        City("برج بوعريريج", 36.073, 4.761),
        City("المسيلة", 35.705, 4.542),
        City("الجلفة", 34.670, 3.263),
        City("الأغواط", 33.800, 2.865),
        City("غرداية", 32.490, 3.670),
        City("الوادي", 33.368, 6.867),
        City("بشار", 31.617, -2.217),
        City("سعيدة", 34.830, 0.150),
        City("مستغانم", 35.930, 0.090),
        City("الشلف", 36.165, 1.334),
        City("المدية", 36.264, 2.750),
        City("تيارت", 35.370, 1.320),
        City("سيدي بلعباس", 35.190, -0.630)
    )
}

/** حساب وقت الغروب (المغرب) بخوارزمية Almanac المبسّطة. */
object SunCalc {
    private const val ZENITH = 90.833

    private fun rad(d: Double) = Math.toRadians(d)
    private fun deg(r: Double) = Math.toDegrees(r)
    private fun norm(x: Double, m: Double): Double {
        val r = x % m
        return if (r < 0) r + m else r
    }

    fun sunset(date: LocalDate, lat: Double, lon: Double): ZonedDateTime? {
        val n = date.dayOfYear
        val lngHour = lon / 15.0
        val t = n + (18.0 - lngHour) / 24.0
        val m = 0.9856 * t - 3.289
        val l = norm(m + 1.916 * sin(rad(m)) + 0.020 * sin(rad(2 * m)) + 282.634, 360.0)
        var ra = norm(deg(atan(0.91764 * tan(rad(l)))), 360.0)
        ra += (floor(l / 90.0) * 90.0) - (floor(ra / 90.0) * 90.0)
        ra /= 15.0
        val sinDec = 0.39782 * sin(rad(l))
        val cosDec = cos(asin(sinDec))
        val cosH = (cos(rad(ZENITH)) - sinDec * sin(rad(lat))) / (cosDec * cos(rad(lat)))
        if (cosH > 1 || cosH < -1) return null
        val h = deg(acos(cosH)) / 15.0
        val tt = h + ra - 0.06571 * t - 6.622
        val ut = norm(tt - lngHour, 24.0)
        val instant = date.atStartOfDay(ZoneOffset.UTC).toInstant().plusSeconds((ut * 3600).toLong())
        return instant.atZone(ZoneId.systemDefault())
    }
}

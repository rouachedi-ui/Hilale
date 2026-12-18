package com.rouachedi.hilal

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** الطقس من خدمة Open-Meteo (مجانية، بدون مفتاح). */
object Weather {

    fun stale(p: Prefs) = System.currentTimeMillis() - p.wxTime > 45 * 60 * 1000L

    fun icon(code: Int, day: Boolean): String = when (code) {
        0 -> if (day) "☀️" else "🌙"
        1, 2 -> if (day) "⛅" else "☁️"
        3 -> "☁️"
        45, 48 -> "🌫️"
        in 51..67, in 80..82 -> "🌧️"
        in 71..77, 85, 86 -> "❄️"
        95, 96, 99 -> "⛈️"
        else -> "☁️"
    }

    fun refreshAsync(ctx: Context, done: () -> Unit = {}) {
        val c = ctx.applicationContext
        Thread {
            try {
                val p = Prefs(c)
                val city = Cities.list[p.city]
                val url = URL(
                    "https://api.open-meteo.com/v1/forecast?latitude=${city.lat}&longitude=${city.lon}" +
                        "&current=temperature_2m,weather_code,is_day&timezone=auto"
                )
                val con = url.openConnection() as HttpURLConnection
                con.connectTimeout = 8000
                con.readTimeout = 8000
                val txt = con.inputStream.bufferedReader().use { it.readText() }
                con.disconnect()
                val cur = JSONObject(txt).getJSONObject("current")
                p.wxCode = cur.getInt("weather_code")
                p.wxTemp = cur.getDouble("temperature_2m").toFloat()
                p.wxDay = cur.getInt("is_day") == 1
                p.wxTime = System.currentTimeMillis()
                HijriWidget.updateAll(c)
            } catch (e: Exception) {
                // لا إنترنت: نبقي آخر قيمة محفوظة
            }
            done()
        }.start()
    }
}

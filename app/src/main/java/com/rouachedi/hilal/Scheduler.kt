package com.rouachedi.hilal

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

object Scheduler {
    const val ACT_HILAL = "com.rouachedi.hilal.HILAL"
    const val ACT_MORNING = "com.rouachedi.hilal.MORNING"
    const val ACT_MIDNIGHT = "com.rouachedi.hilal.MIDNIGHT"
    private const val RC_HILAL = 11
    private const val RC_MORNING = 12
    const val ACT_PRAYER = "com.rouachedi.hilal.PRAYER"
    const val ACT_WEATHER = "com.rouachedi.hilal.WEATHER"
    private const val RC_WEATHER = 15
    private const val RC_MIDNIGHT = 13
    private const val RC_PRAYER = 14

    data class Hilal(
        val civilDay: LocalDate,
        val h: HDate,
        val sunset: ZonedDateTime,
        val alarmAt: ZonedDateTime
    )

    /** أقرب مساء 29 هجري يكون فيه وقت التنبيه لم يفت بعد. */
    fun nextHilal(ctx: Context): Hilal? {
        val p = Prefs(ctx)
        val c = Cities.list[p.city]
        val now = ZonedDateTime.now()
        var d = LocalDate.now()
        repeat(65) {
            val h = Hijri.of(d, p.offset)
            if (h.day == 29) {
                val s = SunCalc.sunset(d, c.lat, c.lon)
                if (s != null) {
                    val at = s.minusMinutes(p.lead.toLong())
                    if (at.isAfter(now)) return Hilal(d, h, s, at)
                }
            }
            d = d.plusDays(1)
        }
        return null
    }

    fun scheduleAll(ctx: Context) {
        val c = ctx.applicationContext
        val p = Prefs(c)
        val zone = ZoneId.systemDefault()
        val now = ZonedDateTime.now(zone)

        // تحديث الويدجت بعد منتصف الليل
        arm(c, RC_MIDNIGHT, ACT_MIDNIGHT, now.toLocalDate().plusDays(1).atStartOfDay(zone).plusSeconds(20), false)

        // تحديث الويدج عند دخول وقت الصلاة القادمة (العدّاد نفسه يعمل دون تحديث)
        val loc = Cities.list[p.city]
        val (_, nextAt) = Prayer.next(loc.lat, loc.lon, now)
        arm(c, RC_PRAYER, ACT_PRAYER, nextAt.plusSeconds(3), true)

        // تحديث الطقس كل ساعة
        val nextHour = now.truncatedTo(java.time.temporal.ChronoUnit.HOURS).plusHours(1).plusMinutes(2)
        arm(c, RC_WEATHER, ACT_WEATHER, nextHour, false)

        // إشعار المناسبات كل صباح 7:30
        if (p.daysOn) {
            var t = now.toLocalDate().atTime(7, 30).atZone(zone)
            if (!t.isAfter(now)) t = t.plusDays(1)
            arm(c, RC_MORNING, ACT_MORNING, t, false)
        } else cancel(c, RC_MORNING, ACT_MORNING)

        // منبّه الهلال
        val hl = if (p.hilalOn) nextHilal(c) else null
        if (hl != null) arm(c, RC_HILAL, ACT_HILAL, hl.alarmAt, true)
        else cancel(c, RC_HILAL, ACT_HILAL)
    }

    private fun pi(ctx: Context, code: Int, action: String): PendingIntent =
        PendingIntent.getBroadcast(
            ctx, code,
            Intent(ctx, AlarmReceiver::class.java).setAction(action),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

    private fun cancel(ctx: Context, code: Int, action: String) {
        ctx.getSystemService(AlarmManager::class.java).cancel(pi(ctx, code, action))
    }

    private fun arm(ctx: Context, code: Int, action: String, at: ZonedDateTime, exact: Boolean) {
        val am = ctx.getSystemService(AlarmManager::class.java)
        val ms = at.toInstant().toEpochMilli()
        val p = pi(ctx, code, action)
        try {
            if (exact && (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms())) {
                am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ms, p)
            } else {
                am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ms, p)
            }
        } catch (e: SecurityException) {
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, ms, p)
        }
    }
}

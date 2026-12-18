package com.rouachedi.hilal

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.widget.RemoteViews
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

class HijriWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, mgr: AppWidgetManager, ids: IntArray) {
        val v = build(context)
        ids.forEach { mgr.updateAppWidget(it, v) }
        Scheduler.scheduleAll(context)
        if (Weather.stale(Prefs(context))) Weather.refreshAsync(context)
    }

    override fun onEnabled(context: Context) {
        Scheduler.scheduleAll(context)
        Weather.refreshAsync(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED -> updateAll(context)
        }
    }

    companion object {
        private val hm: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

        private class Slot(val box: Int, val lbl: Int, val name: Int, val time: Int)

        private val SLOTS = listOf(
            Slot(R.id.p0, R.id.p0l, R.id.p0n, R.id.p0t),
            Slot(R.id.p1, R.id.p1l, R.id.p1n, R.id.p1t),
            Slot(R.id.p2, R.id.p2l, R.id.p2n, R.id.p2t),
            Slot(R.id.p3, R.id.p3l, R.id.p3n, R.id.p3t),
            Slot(R.id.p4, R.id.p4l, R.id.p4n, R.id.p4t)
        )

        fun updateAll(ctx: Context) {
            val mgr = AppWidgetManager.getInstance(ctx)
            val ids = mgr.getAppWidgetIds(ComponentName(ctx, HijriWidget::class.java))
            if (ids.isEmpty()) return
            val v = build(ctx)
            ids.forEach { mgr.updateAppWidget(it, v) }
        }

        private fun build(ctx: Context): RemoteViews {
            val p = Prefs(ctx)
            val today = LocalDate.now()
            val now = ZonedDateTime.now()
            val h = Hijri.of(today, p.offset)
            val city = Cities.list[p.city]
            val v = RemoteViews(ctx.packageName, R.layout.widget_hijri)

            // التاريخ
            v.setTextViewText(R.id.w_day, h.day.toString())
            v.setTextViewText(R.id.w_month, "${h.monthName} ${h.year} هـ")
            v.setTextViewText(R.id.w_greg, "${Hijri.weekday(today)} • ${Hijri.greg(today)}")

            // المدينة والطقس
            v.setTextViewText(R.id.w_loc, "📍 ${city.name}")
            val wx = if (p.wxTime == 0L) "—"
            else "${Weather.icon(p.wxCode, p.wxDay)} \u2066${p.wxTemp.roundToInt()}°\u2069"
            v.setTextViewText(R.id.w_wx, wx)

            // المواقيت
            val times = Prayer.times(today, city.lat, city.lon)
            val (next, nextAt) = Prayer.next(city.lat, city.lon, now)
            val (cur, curAt) = Prayer.current(city.lat, city.lon, now)
            SLOTS.forEachIndexed { i, s ->
                v.setTextViewText(s.name, Prayer.names[i])
                v.setTextViewText(s.time, hm.format(times[i]))
                val isCur = i == cur
                val isNext = i == next
                v.setInt(s.box, "setBackgroundResource",
                    if (isCur || isNext) R.drawable.glass_cell_on else R.drawable.glass_cell)
                v.setTextViewText(s.lbl, if (isCur) "الآن" else if (isNext) "لاحقًا" else "")
                v.setInt(s.lbl, "setBackgroundResource",
                    if (isCur) R.drawable.lbl_now else if (isNext) R.drawable.lbl_next else 0)
            }

            // الشريط: الصلاة الحالية + الوقت المنقضي، والعدّاد للقادمة (عدّادان حيّان)
            v.setTextViewText(R.id.w_now, Prayer.names[cur])
            val elapsed = Duration.between(curAt, now).toMillis().coerceAtLeast(0)
            v.setChronometerCountDown(R.id.w_el, false)
            v.setChronometer(R.id.w_el, SystemClock.elapsedRealtime() - elapsed, "+ %s", true)

            v.setTextViewText(R.id.w_cd_label, "${Prayer.names[next]} بعد")
            val remain = Duration.between(now, nextAt).toMillis().coerceAtLeast(0)
            v.setChronometerCountDown(R.id.w_cd, true)
            v.setChronometer(R.id.w_cd, SystemClock.elapsedRealtime() + remain, null, true)

            v.setTextViewText(R.id.w_note, "${Azkar.line(now, times)}  •  ${noteLine(p, today, h)}")
            v.setBoolean(R.id.w_note, "setSelected", true)
            v.setOnClickPendingIntent(
                R.id.w_root,
                PendingIntent.getActivity(
                    ctx, 0, Intent(ctx, MainActivity::class.java),
                    PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
                )
            )
            return v
        }

        private fun noteLine(p: Prefs, today: LocalDate, h: HDate): String {
            val s = StringBuilder()
            if (h.day == 29) s.append("✦ الليلة ترقّب هلال ${Hijri.nextMonthName(h)} — ")
            else Occasions.on(h).firstOrNull { it.kind != Kind.WHITE }?.let { s.append("✦ اليوم: ${it.title} — ") }
            Occasions.nextNotable(today, p.offset)?.let {
                s.append("القادم: ${it.occ.title} · بعد ${ChronoUnit.DAYS.between(today, it.date)} يوم")
            }
            return s.toString()
        }
    }
}

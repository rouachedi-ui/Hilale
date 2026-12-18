package com.rouachedi.hilal

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object Notifier {
    const val CH_HILAL = "hilal"
    const val CH_DAYS = "days"
    private val hm: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

    fun ensureChannels(ctx: Context) {
        val nm = ctx.getSystemService(NotificationManager::class.java)
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val hilal = NotificationChannel(CH_HILAL, "ترقّب الهلال", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "منبّه قبيل المغرب في يوم 29 من كل شهر هجري"
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 500, 250, 500, 250, 500)
            setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM), attrs)
        }
        val days = NotificationChannel(CH_DAYS, "الأيام والمناسبات", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "الأيام البيض والمناسبات الدينية وأحداث التاريخ الإسلامي"
        }
        nm.createNotificationChannel(hilal)
        nm.createNotificationChannel(days)
    }

    private fun openApp(ctx: Context): PendingIntent = PendingIntent.getActivity(
        ctx, 0,
        Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
    )

    private fun post(ctx: Context, id: Int, channel: String, title: String, text: String, alarm: Boolean) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ctx.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        ensureChannels(ctx)
        val b = NotificationCompat.Builder(ctx, channel)
            .setSmallIcon(R.drawable.ic_star)
            .setContentTitle(title)
            .setContentText(text.lineSequence().first())
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(openApp(ctx))
            .setAutoCancel(true)
        if (alarm) b.setPriority(NotificationCompat.PRIORITY_HIGH).setCategory(NotificationCompat.CATEGORY_ALARM)
        ctx.getSystemService(NotificationManager::class.java).notify(id, b.build())
    }

    /** تنبيه ترقّب الهلال قبل المغرب. */
    fun hilal(ctx: Context, test: Boolean = false) {
        val p = Prefs(ctx)
        val c = Cities.list[p.city]
        val today = LocalDate.now()
        val h = Hijri.of(today, p.offset)
        val sunset = SunCalc.sunset(today, c.lat, c.lon)
        val next = Hijri.nextMonthName(h)
        val title = (if (test) "(تجربة) " else "") + "ترقّب هلال شهر $next"
        val body = buildString {
            append("اليوم ${h.day} ${h.monthName}.")
            if (sunset != null) append(" المغرب بـ${c.name} على الساعة ${hm.format(sunset)}.")
            append("\nتأهّب لرؤية الهلال بعد الغروب مباشرة في الأفق الغربي.")
        }
        post(ctx, 1001, CH_HILAL, title, body, true)
    }

    /** إشعار صباحي بمناسبات اليوم الهجري. */
    fun morning(ctx: Context) {
        val p = Prefs(ctx)
        val h = Hijri.of(LocalDate.now(), p.offset)
        val list = Occasions.on(h)
        if (list.isEmpty()) return
        val title = "اليوم ${h.day} ${h.monthName} ${h.year} هـ"
        val body = list.joinToString("\n\n") { "✦ ${it.title}\n${it.note}" }
        post(ctx, 1002, CH_DAYS, title, body, false)
    }
}

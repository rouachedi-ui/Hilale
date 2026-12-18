package com.rouachedi.hilal

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Build
import kotlin.math.cos
import kotlin.math.hypot

/** تحديد أقرب مدينة من القائمة بالموقع التقريبي (إذن ACCESS_COARSE_LOCATION). */
object LocationHelper {

    fun nearest(lat: Double, lon: Double): Int {
        var best = 0
        var bd = Double.MAX_VALUE
        Cities.list.forEachIndexed { i, c ->
            val d = hypot(c.lat - lat, (c.lon - lon) * cos(Math.toRadians(lat)))
            if (d < bd) { bd = d; best = i }
        }
        return best
    }

    private fun save(c: Context, loc: Location): Int {
        val idx = nearest(loc.latitude, loc.longitude)
        val p = Prefs(c)
        p.city = idx
        p.autoLoc = true
        Scheduler.scheduleAll(c)
        HijriWidget.updateAll(c)
        Weather.refreshAsync(c)
        return idx
    }

    @SuppressLint("MissingPermission")
    fun detect(ctx: Context, cb: (Int?) -> Unit) {
        val c = ctx.applicationContext
        if (c.checkSelfPermission(Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            cb(null); return
        }
        val lm = c.getSystemService(LocationManager::class.java)
        val last = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
            .mapNotNull { try { lm.getLastKnownLocation(it) } catch (e: Exception) { null } }
            .maxByOrNull { it.time }
        if (last != null) { cb(save(c, last)); return }

        if (Build.VERSION.SDK_INT >= 30 && lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            lm.getCurrentLocation(LocationManager.NETWORK_PROVIDER, null, c.mainExecutor) { loc ->
                cb(loc?.let { save(c, it) })
            }
        } else cb(null)
    }
}

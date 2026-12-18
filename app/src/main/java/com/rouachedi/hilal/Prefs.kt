package com.rouachedi.hilal

import android.content.Context

class Prefs(ctx: Context) {
    private val sp = ctx.applicationContext.getSharedPreferences("hilal", Context.MODE_PRIVATE)

    var offset: Int
        get() = sp.getInt("offset", 0).coerceIn(-1, 1)
        set(v) = sp.edit().putInt("offset", v).apply()

    var city: Int
        get() = sp.getInt("city", Cities.DEFAULT).coerceIn(0, Cities.list.size - 1)
        set(v) = sp.edit().putInt("city", v).apply()

    var hilalOn: Boolean
        get() = sp.getBoolean("hilalOn", true)
        set(v) = sp.edit().putBoolean("hilalOn", v).apply()

    var daysOn: Boolean
        get() = sp.getBoolean("daysOn", true)
        set(v) = sp.edit().putBoolean("daysOn", v).apply()

    // آخر طقس محفوظ
    var wxCode: Int
        get() = sp.getInt("wxCode", 0)
        set(v) = sp.edit().putInt("wxCode", v).apply()
    var wxTemp: Float
        get() = sp.getFloat("wxTemp", 0f)
        set(v) = sp.edit().putFloat("wxTemp", v).apply()
    var wxDay: Boolean
        get() = sp.getBoolean("wxDay", true)
        set(v) = sp.edit().putBoolean("wxDay", v).apply()
    var wxTime: Long
        get() = sp.getLong("wxTime", 0L)
        set(v) = sp.edit().putLong("wxTime", v).apply()

    /** المدينة محدّدة تلقائيًا بالموقع */
    var autoLoc: Boolean
        get() = sp.getBoolean("autoLoc", false)
        set(v) = sp.edit().putBoolean("autoLoc", v).apply()

    /** دقائق التنبيه قبل المغرب */
    var lead: Int
        get() = sp.getInt("lead", 30)
        set(v) = sp.edit().putInt("lead", v).apply()
}

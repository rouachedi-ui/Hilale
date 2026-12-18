package com.rouachedi.hilal

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Scheduler.ACT_HILAL -> Notifier.hilal(context)
            Scheduler.ACT_MORNING -> Notifier.morning(context)
            Scheduler.ACT_WEATHER -> {
                val pending = goAsync()
                Weather.refreshAsync(context) { pending.finish() }
            }
        }
        Scheduler.scheduleAll(context)
        HijriWidget.updateAll(context)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Notifier.ensureChannels(context)
        Scheduler.scheduleAll(context)
        HijriWidget.updateAll(context)
        Weather.refreshAsync(context)
    }
}

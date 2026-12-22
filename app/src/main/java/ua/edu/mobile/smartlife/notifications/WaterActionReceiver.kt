package ua.edu.mobile.smartlife.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import ua.edu.mobile.smartlife.work.ReminderScheduler

class WaterActionReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_SNOOZE) {
            NotificationHelper(context).cancelWaterReminder()
            ReminderScheduler(context).snoozeTenMinutes()
        }
    }
    companion object { const val ACTION_SNOOZE = "ua.edu.mobile.smartlife.action.SNOOZE_WATER" }
}

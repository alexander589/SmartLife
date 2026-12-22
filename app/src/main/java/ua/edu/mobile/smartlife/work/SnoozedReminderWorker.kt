package ua.edu.mobile.smartlife.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import ua.edu.mobile.smartlife.notifications.NotificationHelper

class SnoozedReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        NotificationHelper(applicationContext).showWaterReminder("Ви просили нагадати пізніше. Час випити води 💧")
        return Result.success()
    }
}

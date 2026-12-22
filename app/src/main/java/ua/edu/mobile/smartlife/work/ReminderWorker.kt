package ua.edu.mobile.smartlife.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.flow.first
import ua.edu.mobile.smartlife.data.local.DatabaseProvider
import ua.edu.mobile.smartlife.notifications.NotificationHelper

class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = try {
        val records = DatabaseProvider.getDatabase(applicationContext).recordDao().getAllRecords().first()
        val water = records.filter { it.type.contains("Вода", true) }.sumOf { it.title.replace(',', '.').toDoubleOrNull() ?: 0.0 }
        if (water < 2.0) NotificationHelper(applicationContext).showWaterReminder("Сьогодні випито ${"%.2f".format(water)} л води. Час випити склянку 💧")
        Result.success()
    } catch (_: Exception) { Result.retry() }
}

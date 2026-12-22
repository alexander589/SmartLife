package ua.edu.mobile.smartlife.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.flow.first
import ua.edu.mobile.smartlife.data.local.DatabaseProvider
import ua.edu.mobile.smartlife.notifications.NotificationHelper

class DailySummaryWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = try {
        val records = DatabaseProvider.getDatabase(applicationContext).recordDao().getAllRecords().first()
        val today = java.time.LocalDate.now()
        val todayRecords = records.filter { java.time.Instant.ofEpochMilli(it.date).atZone(java.time.ZoneId.systemDefault()).toLocalDate() == today }
        val water = todayRecords.filter { it.type.contains("Вода", true) }.sumOf { it.title.replace(',', '.').toDoubleOrNull() ?: 0.0 }
        val pulses = todayRecords.filter { it.type.contains("Пульс", true) }.mapNotNull { it.title.toIntOrNull() }
        val sleeps = todayRecords.filter { it.type.contains("Сон", true) }.mapNotNull { it.title.replace(',', '.').toDoubleOrNull() }
        val pulseText = if (pulses.isEmpty()) "немає даних" else "${pulses.average().toInt()} уд/хв"
        val sleepText = if (sleeps.isEmpty()) "немає даних" else "${"%.1f".format(sleeps.sum())} год"
        val message = "Вода: ${"%.2f".format(water)} л • Пульс: $pulseText • Сон: $sleepText"
        NotificationHelper(applicationContext).showDailySummary(message)
        Result.success()
    } catch (_: Exception) { Result.retry() }
}

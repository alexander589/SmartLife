package ua.edu.mobile.smartlife.work

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

class ReminderScheduler(context: Context) {
    private val manager = WorkManager.getInstance(context.applicationContext)

    fun scheduleAll() {
        val reminders = PeriodicWorkRequestBuilder<ReminderWorker>(60, TimeUnit.MINUTES).build()
        manager.enqueueUniquePeriodicWork("smartlife_water_reminder", ExistingPeriodicWorkPolicy.KEEP, reminders)
        val delay = delayUntil2100(LocalDateTime.now())
        val daily = PeriodicWorkRequestBuilder<DailySummaryWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(delay.toMillis(), TimeUnit.MILLISECONDS).build()
        manager.enqueueUniquePeriodicWork("smartlife_daily_summary", ExistingPeriodicWorkPolicy.KEEP, daily)
    }

    fun snoozeTenMinutes() {
        val request = OneTimeWorkRequestBuilder<SnoozedReminderWorker>()
            .setInitialDelay(10, TimeUnit.MINUTES).build()
        manager.enqueueUniqueWork("smartlife_snoozed_reminder", ExistingWorkPolicy.REPLACE, request)
    }

    companion object {
        fun delayUntil2100(now: LocalDateTime): Duration {
            var target = now.toLocalDate().atTime(LocalTime.of(21, 0))
            if (!target.isAfter(now)) target = target.plusDays(1)
            return Duration.between(now, target)
        }
    }
}

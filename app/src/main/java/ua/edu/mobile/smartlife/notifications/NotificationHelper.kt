package ua.edu.mobile.smartlife.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import ua.edu.mobile.smartlife.MainActivity

class NotificationHelper(private val context: Context) {
    fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Нагадування SmartLife", NotificationManager.IMPORTANCE_DEFAULT)
                .apply { description = "Нагадування та підсумки дня" }
            context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    fun showWaterReminder(message: String = "Час випити склянку води 💧") {
        createChannel()
        if (!canNotify()) return
        val laterIntent = Intent(context, WaterActionReceiver::class.java).setAction(WaterActionReceiver.ACTION_SNOOZE)
        val laterPending = PendingIntent.getBroadcast(context, 302, laterIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val openIntent = PendingIntent.getActivity(context, 301, Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("SmartLife — нагадування")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .addAction(android.R.drawable.ic_dialog_info, "Нагадати пізніше", laterPending)
            .build()
        NotificationManagerCompat.from(context).notify(WATER_ID, notification)
    }

    fun showDailySummary(message: String) {
        createChannel()
        if (!canNotify()) return
        val openIntent = PendingIntent.getActivity(context, 303, Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Підсумок дня SmartLife")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(SUMMARY_ID, notification)
    }

    fun cancelWaterReminder() = NotificationManagerCompat.from(context).cancel(WATER_ID)

    private fun canNotify(): Boolean = Build.VERSION.SDK_INT < 33 ||
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    companion object {
        const val CHANNEL_ID = "smartlife_reminders"
        const val WATER_ID = 5701
        const val SUMMARY_ID = 5702
    }
}

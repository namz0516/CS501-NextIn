package com.example.nextin.notifications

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
import com.example.nextin.MainActivity
import com.example.nextin.R
import com.example.nextin.domain.queue.QueueAlert

class QueueNotifier(context: Context) {
    private val context = context.applicationContext
    private val manager = NotificationManagerCompat.from(this.context)

    init {
        createChannel()
    }

    fun canNotify(): Boolean = canNotify(context)

    fun show(alert: QueueAlert) {
        if (alert is QueueAlert.Clear) {
            manager.cancel(notificationId(alert.entryId))
            return
        }
        if (!canNotify()) return

        val (title, text) = when (alert) {
            is QueueAlert.Called -> "It's your turn at ${alert.businessName}" to
                    "Please check in within ${alert.graceMinutes} ${if (alert.graceMinutes == 1) "minute" else "minutes"}."
            is QueueAlert.Reminder -> (if (alert.secondsLeft >= 60) "1 minute left" else "${alert.secondsLeft} seconds left") to
                    "Please check in at ${alert.businessName} before your check-in time ends."
            is QueueAlert.Expired -> "Check-in time ended" to
                    "Please talk to the staff at ${alert.businessName} about your spot."
            is QueueAlert.Removed -> "Removed from the queue" to
                    "The staff at ${alert.businessName} removed your spot."
            is QueueAlert.Clear -> return
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_nextin)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setAutoCancel(true)
            .setContentIntent(openMyQueueIntent())
            .build()

        try {
            manager.notify(notificationId(alert.entryId), notification)
        } catch (_: SecurityException) {
        }
    }

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Queue updates",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Alerts when it's your turn and before your check-in time ends."
        }
        context.getSystemService(NotificationManager::class.java)?.createNotificationChannel(channel)
    }

    private fun openMyQueueIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_MY_QUEUE, true)
        }
        return PendingIntent.getActivity(
            context,
            REQUEST_OPEN_MY_QUEUE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun notificationId(entryId: String): Int = entryId.hashCode()

    companion object {
        const val CHANNEL_ID = "queue_updates"
        const val EXTRA_OPEN_MY_QUEUE = "com.example.nextin.OPEN_MY_QUEUE"
        private const val REQUEST_OPEN_MY_QUEUE = 1001

        fun needsRuntimePermission(): Boolean =
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

        fun permissionGranted(context: Context): Boolean =
            !needsRuntimePermission() ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED

        fun canNotify(context: Context): Boolean {
            if (!permissionGranted(context)) return false
            val manager = NotificationManagerCompat.from(context)
            if (!manager.areNotificationsEnabled()) return false
            val channel = manager.getNotificationChannel(CHANNEL_ID) ?: return true
            return channel.importance != NotificationManager.IMPORTANCE_NONE
        }
    }
}

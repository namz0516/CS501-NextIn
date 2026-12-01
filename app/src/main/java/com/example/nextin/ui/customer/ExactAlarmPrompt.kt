package com.example.nextin.ui.customer

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.net.toUri
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.example.nextin.notifications.AlertPreferences
import com.example.nextin.notifications.AlertScheduler
import com.example.nextin.notifications.QueueNotifier
import com.example.nextin.ui.theme.NextInIcons

@Composable
fun ExactAlarmPrompt(entryId: String, modifier: Modifier = Modifier) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val context = LocalContext.current
    val preferences = remember { AlertPreferences(context) }
    var notificationsOn by remember { mutableStateOf(QueueNotifier.canNotify(context)) }
    var exactAllowed by remember { mutableStateOf(AlertScheduler.exactAllowed(context)) }
    var dismissed by remember(entryId) { mutableStateOf(preferences.alarmPromptDismissedFor(entryId)) }

    LifecycleResumeEffect(Unit) {
        notificationsOn = QueueNotifier.canNotify(context)
        exactAllowed = AlertScheduler.exactAllowed(context)
        onPauseOrDispose { }
    }

    if (!notificationsOn || exactAllowed || dismissed) return

    PromptCard(
        icon = NextInIcons.Clock,
        title = "Get check-in alerts on time",
        body = "Allow alarms so your reminders arrive on time, even when the app is closed.",
        action = "Allow alarms",
        onAction = { openAlarmSettings(context) },
        onDismiss = {
            preferences.dismissAlarmPrompt(entryId)
            dismissed = true
        },
        modifier = modifier
    )
}

fun openAlarmSettings(context: android.content.Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
    val packageUri = "package:${context.packageName}".toUri()
    val request = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, packageUri)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    try {
        context.startActivity(request)
    } catch (_: ActivityNotFoundException) {
        context.startActivity(
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}

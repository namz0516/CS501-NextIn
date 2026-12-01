package com.example.nextin.ui.customer

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.core.app.ActivityCompat
import com.example.nextin.notifications.AlertPreferences
import com.example.nextin.notifications.QueueNotifier
import com.example.nextin.ui.components.NIcon
import com.example.nextin.ui.components.QuietButton
import com.example.nextin.ui.components.TonalButton
import com.example.nextin.ui.theme.Label
import com.example.nextin.ui.theme.NextIn
import com.example.nextin.ui.theme.NextInIcons
import com.example.nextin.ui.theme.TitleText

@Composable
fun NotificationPrompt(entryId: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val preferences = remember { AlertPreferences(context) }
    var enabled by remember { mutableStateOf(QueueNotifier.canNotify(context)) }
    var dismissed by remember(entryId) { mutableStateOf(preferences.promptDismissedFor(entryId)) }
    var blocked by remember { mutableStateOf(permissionBlocked(activity, preferences)) }

    LifecycleResumeEffect(Unit) {
        enabled = QueueNotifier.canNotify(context)
        blocked = permissionBlocked(activity, preferences)
        onPauseOrDispose { }
    }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        preferences.markPermissionAsked()
        enabled = QueueNotifier.canNotify(context)
        blocked = permissionBlocked(activity, preferences)
    }

    if (enabled || dismissed) return

    val openSettings = !QueueNotifier.needsRuntimePermission() || blocked ||
            QueueNotifier.permissionGranted(context)

    PromptCard(
        icon = NextInIcons.Bell,
        title = "Get an alert when it's your turn",
        body = "We'll notify you when you're called and before your check-in time ends.",
        action = if (openSettings) "Open settings" else "Turn on",
        onAction = {
            if (openSettings) {
                context.startActivity(
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            } else {
                launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        },
        onDismiss = {
            preferences.dismissPrompt(entryId)
            dismissed = true
        },
        modifier = modifier
    )
}

@Composable
internal fun PromptCard(
    icon: ImageVector,
    title: String,
    body: String,
    action: String,
    onAction: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val c = NextIn.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(c.primarySoft)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            NIcon(icon, c.primaryText, 20.dp)
            Text(title, style = TitleText.copy(fontSize = 15.sp), color = c.ink)
        }
        Text(body, style = Label, color = c.muted)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            TonalButton(action, onAction, container = c.primary, content = c.onPrimary, height = 40.dp)
            QuietButton("Not now", c.muted, onDismiss)
        }
    }
}

private fun permissionBlocked(activity: Activity?, preferences: AlertPreferences): Boolean {
    if (!QueueNotifier.needsRuntimePermission() || activity == null) return false
    return preferences.permissionAsked() &&
            !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.POST_NOTIFICATIONS)
}

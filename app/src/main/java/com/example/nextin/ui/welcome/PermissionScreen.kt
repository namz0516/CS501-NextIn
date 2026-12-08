package com.example.nextin.ui.welcome

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nextin.notifications.AlertPreferences
import com.example.nextin.notifications.QueueNotifier
import com.example.nextin.ui.components.CircleButton
import com.example.nextin.ui.components.Hairline
import com.example.nextin.ui.components.NIcon
import com.example.nextin.ui.components.Panel
import com.example.nextin.ui.components.PrimaryButton
import com.example.nextin.ui.components.QuietButton
import com.example.nextin.ui.theme.BodyL
import com.example.nextin.ui.theme.Headline
import com.example.nextin.ui.theme.Label
import com.example.nextin.ui.theme.NextIn
import com.example.nextin.ui.theme.NextInIcons
import com.example.nextin.ui.theme.TitleText

@Composable
fun PermissionScreen(onDone: () -> Unit, onBack: () -> Unit) {
    val c = NextIn.colors
    val context = LocalContext.current
    val preferences = remember { AlertPreferences(context) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        preferences.markPermissionAsked()
        onDone()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        CircleButton(NextInIcons.Back, "Back", onBack)
        Box(
            Modifier.align(Alignment.CenterHorizontally).size(112.dp).clip(RoundedCornerShape(36.dp)).background(c.primarySoft),
            contentAlignment = Alignment.Center
        ) { NIcon(NextInIcons.Bell, c.primaryText, 52.dp) }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Turn on notifications", style = Headline.copy(fontSize = 32.sp), color = c.ink, textAlign = TextAlign.Center)
            Text(
                "So you don't miss your turn, even when the app is closed.",
                style = BodyL,
                color = c.muted,
                textAlign = TextAlign.Center
            )
        }
        Panel {
            AlertRow(c.success, "It's your turn", "When the business calls you")
            Hairline()
            AlertRow(c.grace, "1 minute left", "Before your check-in time ends")
            Hairline()
            AlertRow(c.danger, "Check-in time ended", "If your spot is released")
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            PrimaryButton("Turn on notifications", onClick = {
                if (QueueNotifier.needsRuntimePermission() && !QueueNotifier.permissionGranted(context)) {
                    launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    onDone()
                }
            })
            QuietButton("Not now", c.muted, onDone, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun AlertRow(dot: Color, title: String, subtitle: String) {
    val c = NextIn.colors
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(dot))
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = TitleText.copy(fontSize = 15.sp), color = c.ink)
            Text(subtitle, style = Label, color = c.muted)
        }
    }
}

package com.example.nextin.ui.profile

import androidx.compose.ui.graphics.Color
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.example.nextin.data.model.Business
import com.example.nextin.data.model.QueueEntry
import com.example.nextin.data.model.QueueStatus
import com.example.nextin.notifications.AlertScheduler
import com.example.nextin.notifications.QueueNotifier
import com.example.nextin.ui.components.ColourBlindRow
import com.example.nextin.ui.components.Hairline
import com.example.nextin.ui.components.Monogram
import com.example.nextin.ui.components.TypeTile
import com.example.nextin.ui.components.NIcon
import com.example.nextin.ui.components.OverlineText
import com.example.nextin.ui.components.Panel
import com.example.nextin.ui.components.Segmented
import com.example.nextin.ui.components.ToggleRow
import com.example.nextin.ui.components.TonalButton
import com.example.nextin.ui.components.dayLabel
import com.example.nextin.ui.components.tintFor
import com.example.nextin.ui.customer.openAlarmSettings
import com.example.nextin.ui.theme.Headline
import com.example.nextin.ui.theme.Label
import com.example.nextin.ui.theme.NextIn
import com.example.nextin.ui.theme.NextInIcons
import com.example.nextin.ui.theme.ThemeMode
import com.example.nextin.ui.theme.TitleText

@Composable
fun ProfileScreen(
    name: String,
    history: List<QueueEntry>,
    businesses: List<Business>,
    inQueue: Boolean,
    themeMode: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    colourBlind: Boolean,
    onColourBlindChange: (Boolean) -> Unit,
    onJoinAgain: (String) -> Unit,
    onStaff: () -> Unit
) {
    val c = NextIn.colors
    val context = LocalContext.current
    var notificationsOn by remember { mutableStateOf(QueueNotifier.canNotify(context)) }
    var alarmsOn by remember { mutableStateOf(AlertScheduler.exactAllowed(context)) }
    LifecycleResumeEffect(Unit) {
        notificationsOn = QueueNotifier.canNotify(context)
        alarmsOn = AlertScheduler.exactAllowed(context)
        onPauseOrDispose { }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Monogram(name.ifBlank { "G" }, c.accentSoft, c.accentText, 56.dp, 999.dp)
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(name.ifBlank { "Guest" }, style = Headline.copy(fontSize = 26.sp), color = c.ink)
                Text("Guest · saved on this phone", style = Label, color = c.muted)
            }
        }

        if (history.isNotEmpty()) {
            Spacer(Modifier.height(4.dp))
            OverlineText("Recent visits")
            Panel {
                history.take(4).forEachIndexed { index, entry ->
                    if (index > 0) Hairline()
                    val business = businesses.firstOrNull { it.id == entry.businessId }
                    VisitRow(entry, business, !inQueue && business?.queueOpen == true) { onJoinAgain(entry.businessId) }
                }
            }
        }

        Spacer(Modifier.height(4.dp))
        OverlineText("Alerts")
        Panel {
            ToggleRow(
                "Queue notifications",
                "Your turn, 1 minute left, time ended",
                notificationsOn,
                {
                    context.startActivity(
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            )
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S) {
                Hairline()
                ToggleRow("On-time alarms", "Exact timing when the app is closed", alarmsOn, { openAlarmSettings(context) })
            }
        }

        Spacer(Modifier.height(4.dp))
        OverlineText("Appearance")
        Segmented(
            options = listOf("System", "Light", "Dark"),
            selected = themeMode.ordinal,
            onSelect = { onThemeChange(ThemeMode.entries[it]) },
            modifier = Modifier.fillMaxWidth()
        )
        Panel {
            ColourBlindRow(colourBlind, onColourBlindChange)
        }

        Spacer(Modifier.height(4.dp))
        Panel {
            Row(
                Modifier.fillMaxWidth().clickable(onClick = onStaff).padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(c.track), contentAlignment = Alignment.Center) {
                    NIcon(NextInIcons.Briefcase, c.ink, 20.dp)
                }
                Text("Staff sign in", style = TitleText.copy(fontSize = 15.sp), color = c.ink, modifier = Modifier.weight(1f))
                NIcon(NextInIcons.Chevron, c.muted, 20.dp)
            }
        }
    }
}

@Composable
private fun VisitRow(entry: QueueEntry, business: Business?, canJoin: Boolean, onJoinAgain: () -> Unit) {
    val c = NextIn.colors
    val tint = tintFor(entry.businessId)
    val outcome = when (entry.status) {
        QueueStatus.SEATED -> "Seated"
        QueueStatus.LEFT -> "Left queue"
        QueueStatus.REMOVED -> "Removed"
        else -> "Visited"
    }
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        TypeTile(business?.type ?: com.example.nextin.data.model.BusinessType.OTHER, tint.container, tint.content, 44.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(business?.name ?: "Place", style = TitleText.copy(fontSize = 15.sp), color = c.ink, maxLines = 1)
            Text("$outcome · ${dayLabel(entry.completedAtMillis ?: entry.joinedAtMillis)}", style = Label.copy(fontSize = 12.sp), color = c.muted)
        }
        if (canJoin) TonalButton("Join again", onJoinAgain, height = 36.dp)
    }
}

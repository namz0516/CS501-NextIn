package com.example.nextin.ui.customer

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.core.net.toUri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nextin.data.model.Business
import com.example.nextin.data.model.QueueEntry
import com.example.nextin.data.model.QueueStatus
import com.example.nextin.domain.queue.GracePeriod
import com.example.nextin.ui.components.Banner
import com.example.nextin.ui.components.CircleButton
import com.example.nextin.ui.components.EmptyState
import com.example.nextin.ui.components.Hairline
import com.example.nextin.ui.components.NIcon
import com.example.nextin.ui.components.OutlineButton
import com.example.nextin.ui.components.OverlineText
import com.example.nextin.ui.components.Panel
import com.example.nextin.ui.components.PrimaryButton
import com.example.nextin.ui.components.ProgressRing
import com.example.nextin.ui.components.QuietButton
import com.example.nextin.ui.components.TonalButton
import com.example.nextin.ui.components.clockTime
import com.example.nextin.ui.components.countdown
import com.example.nextin.ui.components.ordinal
import com.example.nextin.ui.components.tableName
import com.example.nextin.ui.theme.Body
import com.example.nextin.ui.theme.BodyL
import com.example.nextin.ui.theme.DisplayXL
import com.example.nextin.ui.theme.Headline
import com.example.nextin.ui.theme.Label
import com.example.nextin.ui.theme.NextIn
import com.example.nextin.ui.theme.NextInIcons
import com.example.nextin.ui.theme.Overline
import com.example.nextin.ui.theme.TitleL
import com.example.nextin.ui.theme.TitleText

@Composable
fun QueueStatusScreen(
    business: Business?,
    entry: QueueEntry?,
    position: Int?,
    busy: Boolean,
    nowMillis: Long,
    connected: Boolean,
    onConfirm: () -> Unit,
    estimatedWaitMinutes: Int?,
    error: String?,
    onLeave: () -> Unit,
    onBrowse: () -> Unit,
    onJoinAgain: (String) -> Unit,
    onScanQr: () -> Unit
) {
    val c = NextIn.colors
    var confirmLeave by rememberSaveable(entry?.id) { mutableStateOf(false) }

    if (entry == null || business == null) {
        Column(Modifier.fillMaxSize().background(Color.Transparent).statusBarsPadding().padding(20.dp)) {
            Text("My queue", style = Headline, color = c.ink)
            EmptyState(
                NextInIcons.Ticket,
                "You're not in a queue",
                "Find a place nearby or scan a QR code at the door to join.",
                Modifier.padding(top = 96.dp)
            ) {
                TonalButton("Find a place", onBrowse, container = c.primary, content = c.onPrimary)
                OutlineButton("Scan QR code", onScanQr)
            }
        }
        return
    }

    val haptics = LocalHapticFeedback.current
    var lastStatus by rememberSaveable(entry.id) { mutableStateOf(entry.status) }
    LaunchedEffect(entry.status) {
        if (entry.status == QueueStatus.CALLED && lastStatus != QueueStatus.CALLED) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            kotlinx.coroutines.delay(180)
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        lastStatus = entry.status
    }
    val remaining = GracePeriod.remainingMillis(entry, business, nowMillis) ?: 0L
    val graceTotal = business.settings.gracePeriodMinutes * 60_000L

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                when (entry.status) {
                    QueueStatus.WAITING -> OverlineText("In queue · party of ${entry.partySize}", c.primaryText, c.primary)
                    QueueStatus.CALLED -> OverlineText("Called · party of ${entry.partySize}", c.successText, c.success)
                    QueueStatus.EXPIRED -> OverlineText("Check-in time ended", c.dangerText, c.danger)
                    else -> OverlineText("My queue")
                }
                Text(business.name, style = Headline.copy(fontSize = 28.sp), color = c.ink)
            }
            if (entry.status == QueueStatus.WAITING || entry.status == QueueStatus.CALLED) {
                val context = LocalContext.current
                CircleButton(NextInIcons.Share, "Share my spot", {
                    val text = when {
                        entry.status == QueueStatus.CALLED -> "It's my turn at ${business.name}."
                        position != null -> "I'm ${ordinal(position)} in the queue at ${business.name}."
                        else -> "I'm in the queue at ${business.name}."
                    }
                    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)
                    context.startActivity(Intent.createChooser(send, "Share"))
                })
            }
        }

        if (!connected && entry.status in setOf(QueueStatus.WAITING, QueueStatus.CALLED)) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(c.inverse).padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NIcon(NextInIcons.Offline, c.onInverse)
                Column {
                    Text("You're offline", style = TitleText.copy(fontSize = 15.sp), color = c.onInverse)
                    Text("Your spot is saved. Reconnecting…", style = Label, color = c.onInverse.copy(alpha = 0.75f))
                }
            }
        }

        when (entry.status) {
            QueueStatus.WAITING -> Waiting(entry, business, position, estimatedWaitMinutes, nowMillis, connected)
            QueueStatus.CALLED -> Called(entry, remaining, graceTotal, busy, onConfirm)
            QueueStatus.EXPIRED -> Ended(
                NextInIcons.Clock, c.dangerSoft, c.dangerText,
                "Check-in time ended",
                "Please talk to the staff at ${business.name} about your spot."
            )
            QueueStatus.SEATED -> Ended(NextInIcons.Check, c.successSoft, c.successText, "You're seated", "Enjoy your visit.")
            QueueStatus.LEFT -> Ended(NextInIcons.Ticket, c.track, c.muted, "You left the queue", "Your spot was released.")
            QueueStatus.REMOVED -> Ended(NextInIcons.Close, c.track, c.muted, "Removed from the queue", "Contact ${business.name} if you need help.")
        }

        if (entry.status == QueueStatus.WAITING || (entry.status == QueueStatus.CALLED && !entry.confirmedArrival)) {
            NotificationPrompt(entryId = entry.id)
            ExactAlarmPrompt(entryId = entry.id)
        }

        if (error != null) Banner(error, c.dangerSoft, c.dangerText)

        when (entry.status) {
            QueueStatus.WAITING -> {
                DirectionsButton(business)
                QuietButton("Leave queue", c.dangerText, { confirmLeave = true }, Modifier.align(Alignment.CenterHorizontally), enabled = !busy)
            }
            QueueStatus.CALLED -> QuietButton("Leave queue", c.dangerText, { confirmLeave = true }, Modifier.align(Alignment.CenterHorizontally), enabled = !busy)
            QueueStatus.EXPIRED -> {
                Panel {
                    InfoLine("Called", entry.calledAtMillis?.let { clockTime(it) } ?: "–")
                    Hairline()
                    InfoLine("Party", "${entry.name} · ${entry.partySize}")
                }
                TonalButton("Leave queue", { confirmLeave = true }, Modifier.fillMaxWidth(), container = c.dangerSoft, content = c.dangerText, enabled = !busy)
            }
            else -> {
                PrimaryButton("Join queue again", { onJoinAgain(business.id) }, enabled = business.queueOpen)
                OutlineButton("Find another place", onBrowse, Modifier.fillMaxWidth())
            }
        }
    }

    if (confirmLeave) {
        AlertDialog(
            onDismissRequest = { confirmLeave = false },
            containerColor = c.sheet,
            title = { Text("Leave this queue?", style = TitleL, color = c.ink) },
            text = { Text("Your spot will be released. If you join again, you'll start at the end.", style = Body, color = c.muted) },
            confirmButton = {
                TextButton(onClick = { confirmLeave = false; onLeave() }, enabled = !busy) {
                    Text("Leave", style = TitleText, color = c.dangerText)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmLeave = false }) { Text("Stay", style = TitleText, color = c.ink) }
            }
        )
    }
}

@Composable
private fun Waiting(entry: QueueEntry, business: Business, position: Int?, waitMinutes: Int?, nowMillis: Long, connected: Boolean) {
    val c = NextIn.colors
    val ahead = ((position ?: 1) - 1).coerceAtLeast(0)
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ProgressRing(
            progress = 1f / (ahead + 1),
            color = c.primary,
            track = c.track,
            size = 232.dp,
            stroke = 16.dp,
            fill = c.surface,
            modifier = Modifier
                .padding(top = 4.dp)
                .shadow(28.dp, CircleShape, ambientColor = c.primary, spotColor = c.primary)
                .alpha(if (connected) 1f else 0.6f)
                .semantics { contentDescription = position?.let { "${ordinal(it)} in queue" } ?: "In queue" }
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("YOU'RE", style = Overline, color = c.primaryText)
                AnimatedContent(
                    targetState = position,
                    transitionSpec = {
                        (slideInVertically { it } + fadeIn()) togetherWith (slideOutVertically { -it } + fadeOut())
                    },
                    label = "position"
                ) { value ->
                    Text(value?.let { ordinal(it) } ?: "–", style = DisplayXL, color = c.ink)
                }
                Text(
                    when (ahead) {
                        0 -> "You're next"
                        1 -> "1 party ahead"
                        else -> "$ahead parties ahead"
                    },
                    style = Body,
                    color = c.muted
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                when (waitMinutes) {
                    null -> "Wait unavailable"
                    0 -> "Almost there"
                    else -> "$waitMinutes min wait"
                },
                style = TitleL.copy(fontSize = 26.sp),
                color = c.ink
            )
            if (waitMinutes != null && waitMinutes > 0) {
                Text("Ready around ${clockTime(nowMillis + waitMinutes * 60_000L)}", style = Label, color = c.muted)
            }
        }
        Panel(padding = 16.dp) {
            Row {
                Step("Joined", clockTime(entry.joinedAtMillis), StepState.DONE, Modifier.weight(1f))
                Step("Waiting", "Now", StepState.CURRENT, Modifier.weight(1f))
                Step("Called", "Next", StepState.LATER, Modifier.weight(1f))
                Step("Seated", " ", StepState.LATER, Modifier.weight(1f))
            }
        }
    }
}

private enum class StepState { DONE, CURRENT, LATER }

@Composable
private fun Step(label: String, detail: String, state: StepState, modifier: Modifier) {
    val c = NextIn.colors
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            Modifier
                .size(28.dp)
                .clip(CircleShape)
                .background(
                    when (state) {
                        StepState.DONE -> c.success
                        StepState.CURRENT -> c.primary
                        StepState.LATER -> c.track
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (state == StepState.DONE) NIcon(NextInIcons.Check, c.onSuccess, 16.dp)
        }
        Text(
            label,
            style = Label.copy(fontSize = 12.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold),
            color = when (state) {
                StepState.CURRENT -> c.primaryText
                StepState.DONE -> c.ink
                StepState.LATER -> c.muted
            }
        )
        Text(detail, style = Label.copy(fontSize = 11.sp), color = c.muted)
    }
}

@Composable
private fun Called(entry: QueueEntry, remaining: Long, graceTotal: Long, busy: Boolean, onConfirm: () -> Unit) {
    val c = NextIn.colors
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(16.dp, RoundedCornerShape(28.dp), ambientColor = c.success, spotColor = c.success)
            .clip(RoundedCornerShape(28.dp))
            .background(c.success)
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(c.onSuccess), contentAlignment = Alignment.Center) {
            NIcon(NextInIcons.Check, c.success, 26.dp)
        }
        Text(if (entry.confirmedArrival) "You're checked in" else "It's your turn", style = Headline.copy(fontSize = 38.sp, lineHeight = 40.sp), color = c.onSuccess)
        Text(
            when {
                entry.confirmedArrival -> "Staff can see you're here. They'll seat you shortly."
                entry.tableId != null -> "Table ${tableName(entry.tableId)} is ready. Please check in at the host stand."
                else -> "Please check in at the host stand."
            },
            style = TitleText.copy(fontSize = 15.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
            color = c.onSuccess
        )
    }
    if (!entry.confirmedArrival) {
        Panel(padding = 18.dp) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
            ) {
                ProgressRing(
                    progress = if (graceTotal > 0) remaining.toFloat() / graceTotal else 0f,
                    color = c.grace,
                    track = c.graceSoft,
                    size = 92.dp,
                    stroke = 8.dp
                ) { Text(countdown(remaining), style = TitleL, color = c.ink) }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Check-in time left", style = TitleText, color = c.ink)
                    Text("We'll remind you when 1 minute is left.", style = Label, color = c.muted)
                }
            }
        }
        PrimaryButton(if (busy) "Saving…" else "I'm here", onConfirm, enabled = remaining > 0 && !busy)
    }
}

@Composable
private fun Ended(icon: androidx.compose.ui.graphics.vector.ImageVector, container: Color, content: Color, title: String, body: String) {
    val c = NextIn.colors
    Column(
        Modifier.fillMaxWidth().padding(top = 32.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(Modifier.size(96.dp).clip(CircleShape).background(container), contentAlignment = Alignment.Center) {
            NIcon(icon, content, 44.dp)
        }
        Text(title, style = Headline.copy(fontSize = 30.sp), color = c.ink, textAlign = TextAlign.Center)
        Text(body, style = BodyL, color = c.muted, textAlign = TextAlign.Center)
    }
}

@Composable
private fun InfoLine(label: String, value: String) {
    val c = NextIn.colors
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
        Text(label, style = Label.copy(fontSize = 14.sp), color = c.muted, modifier = Modifier.weight(1f))
        Text(value, style = Label.copy(fontSize = 14.sp), color = c.ink)
    }
}

@Composable
private fun DirectionsButton(business: Business) {
    val context = LocalContext.current
    TonalButton(
        "Get directions",
        onClick = {
            val query = if (business.latitude != 0.0 || business.longitude != 0.0) {
                "${business.latitude},${business.longitude}(${business.name})"
            } else {
                business.address
            }
            val intent = Intent(Intent.ACTION_VIEW, "geo:0,0?q=${Uri.encode(query)}".toUri())
            try {
                context.startActivity(intent)
            } catch (_: ActivityNotFoundException) {
            }
        },
        modifier = Modifier.fillMaxWidth(),
        icon = NextInIcons.Navigate,
        height = 52.dp
    )
}

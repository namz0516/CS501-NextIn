package com.example.nextin.ui.customer

import androidx.compose.ui.graphics.Color
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.example.nextin.ui.theme.LocalNextInColors
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nextin.data.model.Business
import com.example.nextin.ui.components.CircleButton
import com.example.nextin.ui.components.EmptyState
import com.example.nextin.ui.components.Hairline
import com.example.nextin.ui.components.NIcon
import com.example.nextin.ui.components.OverlineText
import com.example.nextin.ui.components.Panel
import com.example.nextin.ui.components.Pill
import com.example.nextin.ui.components.PrimaryButton
import com.example.nextin.ui.components.isDemo
import com.example.nextin.ui.components.typeIcon
import com.example.nextin.ui.components.waitingText
import com.example.nextin.ui.components.minutes
import com.example.nextin.ui.components.ordinal
import com.example.nextin.ui.components.tintFor
import com.example.nextin.ui.components.typeLabel
import com.example.nextin.ui.theme.Body
import com.example.nextin.ui.theme.Headline
import com.example.nextin.ui.theme.Label
import com.example.nextin.ui.theme.NextIn
import com.example.nextin.ui.theme.NextInIcons
import com.example.nextin.ui.theme.TitleL
import com.example.nextin.ui.theme.TitleText

@Composable
fun BusinessDetailsScreen(
    business: Business?,
    estimatedWaitMinutes: Int?,
    waitingCount: Int,
    onJoin: () -> Unit,
    onBack: () -> Unit
) {
    val base = NextIn.colors
    val detailsColors = if (base.dark) base else base.copy(
        surface = Color(0xFFE0F1FC),
        glass = Color(0xFFE0F1FC),
        border = Color(0xFFCEE5F2),
        hairline = Color(0xFFC5DFEE)
    )
    CompositionLocalProvider(LocalNextInColors provides detailsColors) {
        BusinessDetailsContent(business, estimatedWaitMinutes, waitingCount, onJoin, onBack)
    }
}

@Composable
private fun BusinessDetailsContent(
    business: Business?,
    estimatedWaitMinutes: Int?,
    waitingCount: Int,
    onJoin: () -> Unit,
    onBack: () -> Unit
) {
    val c = NextIn.colors
    val context = LocalContext.current
    if (business == null) {
        Column(Modifier.fillMaxSize().background(Color.Transparent).systemBarsPadding().padding(20.dp)) {
            CircleButton(NextInIcons.Back, "Back", onBack)
            EmptyState(NextInIcons.NoResults, "Business not found", "Go back and choose another place.", Modifier.padding(top = 80.dp))
        }
        return
    }
    val tint = tintFor(business.id)

    Box(Modifier.fillMaxSize().background(Color.Transparent)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth().height(210.dp), contentAlignment = Alignment.Center) {
                Box(
                    Modifier.padding(top = 24.dp).size(88.dp).clip(RoundedCornerShape(28.dp)).background(c.surface),
                    contentAlignment = Alignment.Center
                ) {
                    NIcon(typeIcon(business.type), tint.content, 40.dp)
                }
            }
            Column(
                Modifier
                    .background(Color.Transparent)
                    .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 140.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (business.queueOpen) Pill("Queue open", c.successSoft, c.successText, dot = c.success)
                        else Pill("Queue closed", c.track, c.muted)
                        Pill(typeLabel(business), c.track, c.muted)
                        if (isDemo(business)) Pill("Demo", c.graceSoft, c.graceText)
                    }
                    Text(business.name, style = Headline.copy(fontSize = 32.sp), color = c.ink)
                    Text(business.address, style = Label, color = c.muted)
                    if (business.address.isNotBlank() || (business.latitude != 0.0 || business.longitude != 0.0)) {
                        com.example.nextin.ui.components.TonalButton("Directions", {
                            com.example.nextin.ui.components.openDirections(context, business.name, business.address,
                                business.latitude, business.longitude,
                                business.id.takeIf { it.startsWith("google-demo:") }?.removePrefix("google-demo:"))
                        }, icon = NextInIcons.Navigate, height = 40.dp)
                    }
                }
                Panel(padding = 18.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.weight(1f)) { OverlineText("Live queue") }
                        Text(waitingText(waitingCount), style = Label, color = c.muted)
                    }
                    Spacer(Modifier.height(14.dp))
                    QueueDots(waitingCount, business.queueOpen)
                }
                Panel {
                    InfoRow(NextInIcons.Bell, if (c.dark) c.primarySoft else Color(0xFFB5E6F8), c.primaryText, "We'll notify you when it's your turn.")
                    Hairline()
                    InfoRow(NextInIcons.Clock, if (c.dark) c.graceSoft else Color(0xFFB5E6F8), if (c.dark) c.graceText else c.primaryText, "You'll have ${minutes(business.settings.gracePeriodMinutes)} to check in.")
                }
                if (business.description.isNotBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("About", style = TitleL.copy(fontSize = 18.sp), color = c.ink)
                        Text(business.description, style = Body, color = c.muted)
                    }
                }
                if (isDemo(business)) {
                    Text("Demo queue in NextIn. It is not managed by this business.", style = Label, color = c.muted)
                }
            }
        }

        Row(
            Modifier.statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            CircleButton(NextInIcons.Back, "Back", onBack, container = c.glass, bordered = false)
            CircleButton(NextInIcons.Share, "Share", {
                val link = "nextin://join/${business.id}"
                val send = Intent(Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, "Join the queue at ${business.name}: $link")
                context.startActivity(Intent.createChooser(send, "Share"))
            }, container = c.glass, bordered = false)
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(16.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            color = c.glass,
            shadowElevation = 10.dp
        ) {
            Row(Modifier.padding(start = 20.dp, end = 10.dp, top = 10.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        when {
                            !business.queueOpen -> "Queue closed"
                            estimatedWaitMinutes == null -> "Wait unavailable"
                            estimatedWaitMinutes == 0 -> "No wait"
                            else -> "$estimatedWaitMinutes min wait"
                        },
                        style = TitleL.copy(fontSize = 18.sp),
                        color = c.ink
                    )
                    Text(
                        if (!business.queueOpen) "Check back later" else if (waitingCount == 0) "You'd be next" else "You'd be ${ordinal(waitingCount + 1)} in line",
                        style = Label.copy(fontSize = 12.sp),
                        color = c.muted
                    )
                }
                PrimaryButton("Join queue", onJoin, Modifier.width(150.dp), enabled = business.queueOpen)
            }
        }
    }
}

@Composable
private fun QueueDots(count: Int, open: Boolean) {
    val c = NextIn.colors
    val shown = count.coerceAtMost(6)
    Row(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.semantics { contentDescription = "$count waiting" }
    ) {
        repeat(shown) { Box(Modifier.size(34.dp).clip(CircleShape).background(c.track)) }
        if (count > shown) Text("+${count - shown}", style = Label, color = c.muted)
        if (open) {
            Box(
                Modifier
                    .size(34.dp)
                    .drawBehind {
                        drawCircle(
                            color = c.primary,
                            radius = size.minDimension / 2 - 2.dp.toPx(),
                            style = Stroke(width = 2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f)))
                        )
                    },
                contentAlignment = Alignment.Center
            ) { Text("You", style = Label.copy(fontSize = 11.sp), color = c.primaryText) }
        }
    }
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, container: androidx.compose.ui.graphics.Color, content: androidx.compose.ui.graphics.Color, text: String) {
    val c = NextIn.colors
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(container), contentAlignment = Alignment.Center) {
            NIcon(icon, content, 20.dp)
        }
        Text(text, style = TitleText.copy(fontSize = 14.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold), color = c.ink)
    }
}

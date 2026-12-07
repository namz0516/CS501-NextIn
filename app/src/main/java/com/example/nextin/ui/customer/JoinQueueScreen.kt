package com.example.nextin.ui.customer

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.text.input.ImeAction
import com.example.nextin.ui.components.NIcon
import com.example.nextin.ui.components.typeIcon
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nextin.data.model.Business
import com.example.nextin.data.model.BusinessType
import com.example.nextin.ui.components.Banner
import com.example.nextin.ui.components.CircleButton
import com.example.nextin.ui.components.Field
import com.example.nextin.ui.components.PrimaryButton
import com.example.nextin.ui.components.TonalButton
import com.example.nextin.ui.components.tintFor
import com.example.nextin.ui.theme.Label
import com.example.nextin.ui.theme.NextIn
import com.example.nextin.ui.theme.NextInIcons
import com.example.nextin.ui.theme.TitleL

@Composable
fun JoinQueueScreen(
    business: Business?,
    estimatedWaitMinutes: Int?,
    waitingCount: Int,
    savedName: String,
    hasActiveEntry: Boolean,
    busy: Boolean,
    error: String?,
    onJoin: (String, Int) -> Unit,
    onMyQueue: () -> Unit,
    onBack: () -> Unit
) {
    val c = NextIn.colors
    var name by rememberSaveable(business?.id) { mutableStateOf(savedName) }
    var partySize by rememberSaveable(business?.id) { mutableIntStateOf(1) }
    val shown = remember { MutableTransitionState(false).apply { targetState = true } }
    BackHandler { if (!busy) onBack() }

    val tint = tintFor(business?.id ?: "")
    Box(Modifier.fillMaxSize().background(tint.container.copy(alpha = 0.18f))) {
        Box(
            Modifier.statusBarsPadding().padding(top = 80.dp).align(Alignment.TopCenter).size(88.dp)
                .clip(RoundedCornerShape(28.dp)).background(c.surface),
            contentAlignment = Alignment.Center
        ) {
            NIcon(typeIcon(business?.type ?: BusinessType.OTHER), tint.content, 40.dp)
        }
        Box(Modifier.fillMaxSize().background(c.scrim).clickable(enabled = !busy, onClick = onBack))
        AnimatedVisibility(
            visibleState = shown,
            enter = slideInVertically(tween(320)) { it } + fadeIn(tween(200)),
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                    .background(c.sheet)
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 24.dp, end = 24.dp, top = 10.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Box(Modifier.align(Alignment.CenterHorizontally).width(40.dp).height(5.dp).clip(RoundedCornerShape(999.dp)).background(c.track))
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Join queue", style = TitleL.copy(fontSize = 26.sp), color = c.ink)
                        Text(
                            business?.let {
                                when {
                                    !it.queueOpen -> it.name
                                    waitingCount == 0 -> "${it.name} · you'd be next"
                                    estimatedWaitMinutes != null && estimatedWaitMinutes > 0 -> "${it.name} · about $estimatedWaitMinutes min"
                                    else -> it.name
                                }
                            } ?: "Business not found",
                            style = Label.copy(fontSize = 14.sp),
                            color = c.muted
                        )
                    }
                    CircleButton(NextInIcons.Close, "Close", { if (!busy) onBack() }, container = c.track, bordered = false, size = 40.dp)
                }

                if (business != null) {
                    val canJoin = business.queueOpen && !hasActiveEntry && !busy
                    val submit = {
                        if (canJoin && name.isNotBlank()) {
                            onJoin(name.trim(), if (business.type == BusinessType.RESTAURANT) partySize else 1)
                        }
                    }

                    if (hasActiveEntry) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Banner("You're already in a queue. Leave it before joining another.", c.primarySoft, c.primaryText, NextInIcons.Ticket)
                            TonalButton("View my queue", onMyQueue, Modifier.fillMaxWidth())
                        }
                    }
                    if (!business.queueOpen) {
                        Banner("This queue is closed right now.", c.track, c.muted, NextInIcons.Clock)
                    }

                    Field(
                        value = name,
                        onChange = { name = it },
                        label = "Name",
                        placeholder = "Your first name",
                        supporting = "We'll use this name when it's your turn.",
                        enabled = canJoin,
                        keyboard = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
                        actions = KeyboardActions(onDone = { submit() })
                    )

                    if (business.type == BusinessType.RESTAURANT) {
                        PartySize(partySize, business.settings.maxPartySize, canJoin) { partySize = it }
                    }

                    Banner("We'll notify you when it's your turn, even if the app is closed.", c.background, c.muted, NextInIcons.Bell)

                    if (error != null) Banner(error, c.dangerSoft, c.dangerText)

                    PrimaryButton(
                        if (busy) "Joining…" else "Join queue",
                        onClick = { submit() },
                        enabled = canJoin && name.isNotBlank()
                    )
                }
            }
        }
    }
}

@Composable
private fun PartySize(value: Int, maximum: Int, enabled: Boolean, onChange: (Int) -> Unit) {
    val c = NextIn.colors
    val quick = (1..minOf(5, maximum)).toList()
    var more by rememberSaveable { mutableStateOf(value > 5) }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Party size", style = Label.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold), color = c.muted)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            quick.forEach { size ->
                SizeOption("$size", !more && value == size, enabled, Modifier.weight(1f)) { more = false; onChange(size) }
            }
            if (maximum > 5) {
                SizeOption("6+", more, enabled, Modifier.weight(1f), "More than 5") { more = true; if (value < 6) onChange(6) }
            }
        }
        if (more) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                CircleButton(NextInIcons.Minus, "Fewer people", { if (value > 6) onChange(value - 1) }, container = c.track, bordered = false, size = 48.dp)
                Text("$value people", style = TitleL, color = c.ink)
                CircleButton(NextInIcons.Plus, "More people", { if (value < maximum) onChange(value + 1) }, container = c.track, bordered = false, size = 48.dp)
            }
        }
    }
}

@Composable
private fun SizeOption(label: String, selected: Boolean, enabled: Boolean, modifier: Modifier, description: String = "$label people", onClick: () -> Unit) {
    val c = NextIn.colors
    Box(
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) c.inverse else c.surface)
            .then(if (selected) Modifier else Modifier.border(1.dp, c.border, RoundedCornerShape(14.dp)))
            .clickable(enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .semantics { this.selected = selected; contentDescription = description },
        contentAlignment = Alignment.Center
    ) {
        Text(label, style = TitleL.copy(fontSize = 17.sp), color = if (selected) c.onInverse else c.ink)
    }
}

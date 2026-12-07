package com.example.nextin.ui.staff

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nextin.data.model.*
import com.example.nextin.domain.queue.GracePeriod
import com.example.nextin.domain.queue.QueuePolicy
import com.example.nextin.ui.components.Banner
import com.example.nextin.ui.components.Chip
import com.example.nextin.ui.components.CircleButton
import com.example.nextin.ui.components.Field
import com.example.nextin.ui.components.Hairline
import com.example.nextin.ui.components.NIcon
import com.example.nextin.ui.components.OverlineText
import com.example.nextin.ui.components.Panel
import com.example.nextin.ui.components.Pill
import com.example.nextin.ui.components.PrimaryButton
import com.example.nextin.ui.components.Segmented
import com.example.nextin.ui.components.ToggleRow
import com.example.nextin.ui.components.TonalButton
import com.example.nextin.ui.components.countdown
import com.example.nextin.ui.components.minutes
import com.example.nextin.ui.components.tableName
import com.example.nextin.ui.theme.Body
import com.example.nextin.ui.theme.Headline
import com.example.nextin.ui.theme.Label
import com.example.nextin.ui.theme.NextIn
import com.example.nextin.ui.theme.NextInIcons
import com.example.nextin.ui.theme.Overline
import com.example.nextin.ui.theme.TitleL
import com.example.nextin.ui.theme.TitleText

private val ActiveStatuses = setOf(QueueStatus.WAITING, QueueStatus.CALLED, QueueStatus.EXPIRED)

private fun bestTable(business: Business, party: QueueEntry?, tableId: String?): RestaurantTable? {
    if (party == null) return null
    val open = business.tables.filter { it.occupiedByEntryId == null && it.capacity >= party.partySize }
    return if (tableId != null) open.firstOrNull { it.id == tableId } else open.minByOrNull { it.capacity }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StaffDashboardScreen(
    snapshot: QueueSnapshot,
    error: String?,
    nowMillis: Long,
    onKeep: (String, String) -> Unit,
    onSettings: (String, BusinessSettings, () -> Unit) -> Unit,
    onAddWalkIn: (String, String, Int, () -> Unit) -> Unit,
    onCall: (String, String?, String?) -> Unit,
    onSeat: (String, String) -> Unit,
    onRemove: (String, String) -> Unit,
    onRelease: (String, String) -> Unit,
    onQueueOpen: (String, Boolean) -> Unit,
    onClearError: () -> Unit,
    onBack: () -> Unit,
    busy: Boolean = false
) {
    val c = NextIn.colors
    var showSettings by rememberSaveable { mutableStateOf(false) }
    var selectedId by rememberSaveable { mutableStateOf("") }
    val business = snapshot.businesses.firstOrNull { it.id == selectedId } ?: snapshot.businesses.firstOrNull()
    var showWalkIn by rememberSaveable(business?.id) { mutableStateOf(false) }
    var removeId by rememberSaveable(business?.id) { mutableStateOf<String?>(null) }
    var callSheet by rememberSaveable(business?.id) { mutableStateOf(false) }
    var overrideId by rememberSaveable(business?.id) { mutableStateOf<String?>(null) }
    var tablesTab by rememberSaveable(business?.id) { mutableStateOf(false) }
    var confirmSignOut by rememberSaveable { mutableStateOf(false) }
    BackHandler { if (!busy) confirmSignOut = true }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color.Transparent),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 40.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(Modifier.statusBarsPadding(), verticalAlignment = Alignment.CenterVertically) {
                CircleButton(NextInIcons.Back, "Sign out", { if (!busy) confirmSignOut = true })
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (business?.queueOpen == true) OverlineText("Staff · live queue", c.successText, c.success)
                    else OverlineText("Staff · queue closed")
                    Text(business?.name ?: "Staff", style = Headline.copy(fontSize = 24.sp), color = c.ink, maxLines = 1)
                }
                if (business != null) {
                    CircleButton(
                        NextInIcons.Plus, "Add walk-in",
                        { if (business.queueOpen && !busy) { onClearError(); showWalkIn = true } },
                        container = c.inverse, content = c.onInverse, bordered = false
                    )
                    Spacer(Modifier.width(8.dp))
                    CircleButton(NextInIcons.Sliders, "Queue settings", { if (!busy) { onClearError(); showSettings = true } })
                }
            }
        }
        if (snapshot.businesses.size > 1) item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                snapshot.businesses.forEach { current ->
                    Chip(current.name, current.id == business?.id, { selectedId = current.id; onClearError() })
                }
            }
        }
        if (business == null) {
            item { Text("No businesses available.", style = Body, color = c.muted) }
            return@LazyColumn
        }

        val line = QueuePolicy.waiting(business.id, snapshot.entries)
        val called = snapshot.entries.filter { it.businessId == business.id && it.status in setOf(QueueStatus.CALLED, QueueStatus.EXPIRED) }
        val suggested = QueuePolicy.suggest(business, snapshot.entries, null)
        val restaurant = business.type == BusinessType.RESTAURANT
        val openTables = business.tables.count { it.occupiedByEntryId == null }

        item {
            Panel {
                ToggleRow(
                    "Accepting arrivals",
                    if (business.queueOpen) "New customers can join" else "Closed to new customers",
                    business.queueOpen,
                    { if (!busy) onQueueOpen(business.id, it) }
                )
            }
        }
        if (restaurant) item {
            Segmented(
                listOf("Queue · ${line.size + called.size}", "Tables · $openTables open"),
                if (tablesTab) 1 else 0,
                { tablesTab = it == 1 },
                Modifier.fillMaxWidth()
            )
        }
        if (error != null) item { Banner(error, c.dangerSoft, c.dangerText) }

        if (restaurant && tablesTab) {
            item { TableGrid(business, snapshot.entries, nowMillis, busy, onRelease) }
            return@LazyColumn
        }

        item {
            NextUp(
                business = business,
                suggested = suggested,
                firstInLine = line.firstOrNull(),
                now = nowMillis,
                busy = busy,
                onCall = {
                    if (restaurant) { overrideId = null; callSheet = true }
                    else onCall(business.id, null, null)
                }
            )
        }
        if (called.isNotEmpty()) {
            item { OverlineText("Called") }
            item {
                Panel {
                    called.forEachIndexed { index, entry ->
                        if (index > 0) Hairline()
                        CalledRow(entry, business, nowMillis, busy, { onKeep(business.id, entry.id) }, { onSeat(business.id, entry.id) }, { removeId = entry.id })
                    }
                }
            }
        }
        if (line.isNotEmpty()) {
            item { OverlineText("Waiting list") }
            item {
                Panel {
                    line.forEachIndexed { index, entry ->
                        if (index > 0) Hairline()
                        WaitingRow(
                            index + 1, entry, business, nowMillis, busy,
                            onCall = {
                                if (restaurant) { overrideId = entry.id; callSheet = true }
                                else onCall(business.id, null, entry.id)
                            },
                            onRemove = { removeId = entry.id }
                        )
                    }
                }
            }
        }
    }

    if (callSheet && business != null) {
        CallSheet(
            business = business,
            entries = snapshot.entries,
            overrideId = overrideId,
            busy = busy,
            onDismiss = { callSheet = false },
            onConfirm = { tableId ->
                onCall(business.id, tableId, overrideId)
                callSheet = false
            }
        )
    }
    if (showSettings && business != null) {
        SettingsDialog(business, error, busy, onDismiss = { showSettings = false }, onSave = { settings ->
            onSettings(business.id, settings) { showSettings = false }
        })
    }
    if (showWalkIn && business != null) {
        WalkInDialog(business, error, busy, onDismiss = { showWalkIn = false }, onAdd = { name, size ->
            onAddWalkIn(business.id, name, size) { showWalkIn = false }
        })
    }
    if (confirmSignOut) {
        AlertDialog(
            onDismissRequest = { confirmSignOut = false },
            containerColor = c.sheet,
            title = { Text("Sign out?", style = TitleL, color = c.ink) },
            text = { Text("You'll need to sign in again to manage the queue.", style = Body, color = c.muted) },
            confirmButton = {
                TextButton(onClick = { confirmSignOut = false; onBack() }, enabled = !busy) {
                    Text("Sign out", style = TitleText, color = c.dangerText)
                }
            },
            dismissButton = { TextButton(onClick = { confirmSignOut = false }) { Text("Stay", style = TitleText, color = c.ink) } }
        )
    }
    if (removeId != null && business != null) {
        AlertDialog(
            onDismissRequest = { removeId = null },
            containerColor = c.sheet,
            title = { Text("Remove this party?", style = TitleL, color = c.ink) },
            text = { Text("Their spot and any reserved table will be released.", style = Body, color = c.muted) },
            confirmButton = { TextButton(onClick = { removeId?.let { onRemove(business.id, it) }; removeId = null }) { Text("Remove", style = TitleText, color = c.dangerText) } },
            dismissButton = { TextButton(onClick = { removeId = null }) { Text("Cancel", style = TitleText, color = c.ink) } }
        )
    }
}

@Composable
private fun NextUp(business: Business, suggested: QueueEntry?, firstInLine: QueueEntry?, now: Long, busy: Boolean, onCall: () -> Unit) {
    val c = NextIn.colors
    val table = bestTable(business, suggested, null)
    if (suggested == null) {
        Panel(padding = 18.dp) {
            OverlineText("Next up")
            Spacer(Modifier.height(6.dp))
            Text(
                when {
                    firstInLine == null -> "No one is waiting."
                    business.tables.isEmpty() && business.type == BusinessType.RESTAURANT -> "No tables are set up yet."
                    business.tables.all { it.occupiedByEntryId != null } -> "All tables are busy."
                    else -> "${firstInLine.name}, party of ${firstInLine.partySize}, doesn't fit an open table yet."
                },
                style = Body,
                color = c.muted
            )
        }
        return
    }
    Column(
        Modifier
            .fillMaxWidth()
            .shadow(14.dp, RoundedCornerShape(28.dp), ambientColor = c.primary, spotColor = c.primary)
            .clip(RoundedCornerShape(28.dp))
            .background(c.primary)
            .padding(horizontal = 20.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("NEXT UP", style = Overline, color = Color.White, modifier = Modifier.weight(1f))
            if (table != null) Text("Best fit: ${tableName(table.id)} · ${table.capacity} seats", style = Label, color = Color.White)
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text(suggested.name, style = Headline, color = Color.White, modifier = Modifier.weight(1f), maxLines = 1)
            Text(
                "Party of ${suggested.partySize} · " + ((now - suggested.joinedAtMillis) / 60_000L).let { if (it < 1) "just joined" else "waiting $it min" },
                style = Label.copy(fontSize = 14.sp),
                color = Color.White
            )
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White)
                .clickable(enabled = !busy, role = Role.Button, onClick = onCall),
            contentAlignment = Alignment.Center
        ) { Text("Call ${suggested.name}", style = TitleText, color = Color(0xFF08717D)) }
    }
}

@Composable
private fun CalledRow(
    entry: QueueEntry, business: Business, nowMillis: Long, busy: Boolean,
    onKeep: () -> Unit, onSeat: () -> Unit, onRemove: () -> Unit
) {
    val c = NextIn.colors
    val remaining = GracePeriod.remainingMillis(entry, business, nowMillis) ?: 0L
    val total = business.settings.gracePeriodMinutes * 60_000L
    Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(entry.name, style = TitleText.copy(fontSize = 15.sp), color = c.ink)
                Text(
                    listOfNotNull("Party of ${entry.partySize}", entry.tableId?.let { tableName(it) }).joinToString(" · "),
                    style = Label.copy(fontSize = 12.sp),
                    color = c.muted
                )
            }
            when {
                entry.status == QueueStatus.EXPIRED -> Pill("Grace ended", c.dangerSoft, c.dangerText)
                entry.confirmedArrival -> Pill("Here", c.successSoft, c.successText, dot = c.success)
                else -> Text(countdown(remaining), style = TitleL.copy(fontSize = 20.sp), color = c.graceText)
            }
        }
        if (entry.status == QueueStatus.CALLED && !entry.confirmedArrival) {
            Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(999.dp)).background(c.graceSoft)) {
                Box(
                    Modifier
                        .fillMaxWidth(if (total > 0) (remaining.toFloat() / total).coerceIn(0f, 1f) else 0f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(999.dp))
                        .background(c.grace)
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (entry.status == QueueStatus.EXPIRED) {
                TonalButton("Keep", onKeep, Modifier.weight(1f), container = c.track, content = c.ink, enabled = !busy, height = 38.dp)
            }
            TonalButton("Seat", onSeat, Modifier.weight(1f), enabled = !busy, height = 38.dp)
            TonalButton("Remove", onRemove, Modifier.weight(1f), container = c.dangerSoft, content = c.dangerText, enabled = !busy, height = 38.dp)
        }
    }
}

@Composable
private fun WaitingRow(
    number: Int, entry: QueueEntry, business: Business, nowMillis: Long, busy: Boolean,
    onCall: () -> Unit, onRemove: () -> Unit
) {
    val c = NextIn.colors
    val minutes = ((nowMillis - entry.joinedAtMillis) / 60_000L).coerceAtLeast(0)
    val priority = business.type == BusinessType.RESTAURANT && entry.skipCount >= business.settings.skipLimit
    Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                Modifier.size(34.dp).clip(RoundedCornerShape(11.dp)).background(c.track),
                contentAlignment = Alignment.Center
            ) { Text("$number", style = TitleText.copy(fontSize = 14.sp), color = c.ink) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(entry.name, style = TitleText.copy(fontSize = 15.sp), color = c.ink, maxLines = 1)
                Text(
                    "Party of ${entry.partySize} · ${if (entry.source == QueueSource.APP) "app" else "walk-in"} · ${if (minutes == 0L) "just joined" else "waiting $minutes min"}",
                    style = Label.copy(fontSize = 12.sp),
                    color = c.muted
                )
            }
            if (priority) Pill("Priority", c.graceSoft, c.graceText)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TonalButton("Call", onCall, Modifier.weight(1f), enabled = !busy, height = 38.dp)
            TonalButton("Remove", onRemove, Modifier.weight(1f), container = c.track, content = c.ink, enabled = !busy, height = 38.dp)
        }
    }
}

@Composable
private fun TableGrid(business: Business, entries: List<QueueEntry>, nowMillis: Long, busy: Boolean, onRelease: (String, String) -> Unit) {
    val c = NextIn.colors
    if (business.tables.isEmpty()) {
        Text("No tables are set up yet.", style = Body, color = c.muted)
        return
    }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        business.tables.chunked(2).forEach { pair ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { table ->
                    val holder = entries.firstOrNull { it.id == table.occupiedByEntryId }
                    val reserved = holder != null && holder.status in ActiveStatuses
                    val (container, title, detail) = when {
                        table.occupiedByEntryId == null -> Triple(c.successSoft, "Open", "Ready now")
                        reserved -> Triple(c.graceSoft, "Reserved", holder?.name ?: "")
                        else -> Triple(c.track, "Occupied", holder?.completedAtMillis?.let { "Seated ${com.example.nextin.ui.components.clockTime(it)}" } ?: "In use")
                    }
                    Column(
                        Modifier.weight(1f).heightIn(min = 132.dp).clip(RoundedCornerShape(22.dp)).background(container).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(tableName(table.id), style = TitleL.copy(fontSize = 26.sp), color = c.ink, modifier = Modifier.weight(1f))
                            Text("${table.capacity} seats", style = Label, color = c.muted)
                        }
                        Text(title, style = TitleText.copy(fontSize = 15.sp), color = if (table.occupiedByEntryId == null) c.successText else c.ink)
                        Text(detail, style = Label.copy(fontSize = 12.sp), color = c.muted, maxLines = 1)
                        if (table.occupiedByEntryId != null && !reserved) {
                            TonalButton("Mark open", { onRelease(business.id, table.id) }, container = c.surface, content = c.ink, enabled = !busy, height = 34.dp)
                        }
                    }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CallSheet(
    business: Business,
    entries: List<QueueEntry>,
    overrideId: String?,
    busy: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (String?) -> Unit
) {
    val c = NextIn.colors
    val state = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val override = entries.firstOrNull { it.id == overrideId }
    var tableId by rememberSaveable(overrideId) {
        mutableStateOf(bestTable(business, override ?: QueuePolicy.suggest(business, entries, null), null)?.id)
    }
    val party = override ?: QueuePolicy.suggest(business, entries, tableId)
    val fitting = bestTable(business, party, null)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = state, containerColor = c.sheet) {
        Column(
            Modifier.padding(horizontal = 24.dp).padding(bottom = 24.dp).navigationBarsPadding().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(party?.let { "Call ${it.name}" } ?: "No party fits", style = TitleL.copy(fontSize = 26.sp), color = c.ink)
                Text(
                    party?.let { "Party of ${it.partySize} · ${if (it.source == QueueSource.APP) "joined in the app" else "walk-in"}" }
                        ?: "Choose another table.",
                    style = Label.copy(fontSize = 14.sp),
                    color = c.muted
                )
            }
            Text("Choose a table", style = Label.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.Bold), color = c.muted)
            business.tables.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { table ->
                        val holder = entries.firstOrNull { it.id == table.occupiedByEntryId }
                        val taken = table.occupiedByEntryId != null
                        val tooSmall = party != null && table.capacity < party.partySize
                        val available = !taken && (override == null || !tooSmall)
                        val selected = table.id == tableId
                        val label = when {
                            taken && holder?.status in ActiveStatuses -> "Reserved"
                            taken -> "Occupied"
                            tooSmall -> "Too small"
                            table.id == fitting?.id -> "${table.capacity} seats · best fit"
                            else -> "${table.capacity} seats"
                        }
                        Column(
                            Modifier
                                .weight(1f)
                                .height(76.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (selected) c.primarySoft else if (available) c.surface else Color.Transparent)
                                .then(
                                    when {
                                        selected -> Modifier.border(2.dp, c.primary, RoundedCornerShape(18.dp))
                                        available -> Modifier.border(1.dp, c.border, RoundedCornerShape(18.dp))
                                        else -> Modifier.drawBehind {
                                            drawRoundRect(
                                                color = c.inputBorder,
                                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(18.dp.toPx()),
                                                style = Stroke(1.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
                                            )
                                        }
                                    }
                                )
                                .clickable(enabled = available, role = Role.RadioButton) { tableId = table.id }
                                .semantics { this.selected = selected },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(tableName(table.id), style = TitleL.copy(fontSize = 20.sp), color = if (selected) c.primaryText else if (available) c.ink else c.muted)
                            Text(label, style = Label.copy(fontSize = 11.sp), color = if (selected) c.primaryText else c.muted, maxLines = 1)
                        }
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
            if (party != null) {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(c.graceSoft).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NIcon(NextInIcons.Clock, c.graceText, 20.dp)
                    Text(
                        if (party.source == QueueSource.APP) "${party.name} will be notified and has ${minutes(business.settings.gracePeriodMinutes)} to check in." else "${party.name} has ${minutes(business.settings.gracePeriodMinutes)} to check in.",
                        style = Label,
                        color = c.ink
                    )
                }
            }
            PrimaryButton(
                tableId?.let { "Call to ${tableName(it)}" } ?: "Call",
                { onConfirm(tableId) },
                enabled = party != null && tableId != null && !busy
            )
        }
    }
}

@Composable
private fun WalkInDialog(business: Business, error: String?, busy: Boolean, onDismiss: () -> Unit, onAdd: (String, Int) -> Unit) {
    val c = NextIn.colors
    var name by rememberSaveable { mutableStateOf("") }
    var size by rememberSaveable { mutableStateOf("1") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.sheet,
        title = { Text("Add walk-in", style = TitleL, color = c.ink) },
        text = {
            Column(Modifier.imePadding(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Field(name, { name = it }, "Name")
                if (business.type == BusinessType.RESTAURANT) {
                    Field(size, { size = it }, "Party size", keyboard = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
                if (error != null) Text(error, style = Label, color = c.dangerText)
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onAdd(name, if (business.type == BusinessType.RESTAURANT) size.toIntOrNull() ?: 0 else 1) },
                enabled = !busy
            ) { Text("Add", style = TitleText, color = c.primaryText) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", style = TitleText, color = c.ink) } }
    )
}

@Composable
private fun SettingsDialog(business: Business, error: String?, busy: Boolean, onDismiss: () -> Unit, onSave: (BusinessSettings) -> Unit) {
    val c = NextIn.colors
    var mode by rememberSaveable { mutableStateOf(business.settings.seatingMode.name) }
    var service by rememberSaveable { mutableStateOf(business.settings.averageServiceMinutes.toString()) }
    var grace by rememberSaveable { mutableStateOf(business.settings.gracePeriodMinutes.toString()) }
    var skip by rememberSaveable { mutableStateOf(business.settings.skipLimit.toString()) }
    var maximum by rememberSaveable { mutableStateOf(business.settings.maxPartySize.toString()) }
    var inputError by rememberSaveable { mutableStateOf<String?>(null) }
    val number = KeyboardOptions(keyboardType = KeyboardType.Number)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.sheet,
        title = { Text("Queue settings", style = TitleL, color = c.ink) },
        text = {
            Column(
                Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()).imePadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (business.type == BusinessType.RESTAURANT) {
                    Segmented(
                        listOf("First come", "Best table fit"),
                        if (mode == SeatingMode.FCFS.name) 0 else 1,
                        { mode = if (it == 0) SeatingMode.FCFS.name else SeatingMode.entries.first { m -> m != SeatingMode.FCFS }.name },
                        Modifier.fillMaxWidth()
                    )
                    Field(skip, { skip = it }, "Skip limit (1 to 10)", keyboard = number)
                    Field(maximum, { maximum = it }, "Largest party (1 to 8)", keyboard = number)
                }
                Field(service, { service = it }, "Average service minutes (1 to 240)", keyboard = number)
                Field(grace, { grace = it }, "Grace period minutes (1 to 30)", keyboard = number,
                    supporting = "Changing this also changes the time left for parties already called.")
                (inputError ?: error)?.let { Text(it, style = Label, color = c.dangerText) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val serviceNumber = service.toIntOrNull()
                val graceNumber = grace.toIntOrNull()
                val skipNumber = skip.toIntOrNull()
                val maxNumber = maximum.toIntOrNull()
                if (serviceNumber == null || graceNumber == null || skipNumber == null || maxNumber == null) {
                    inputError = "Enter whole numbers for each setting."
                } else {
                    inputError = null
                    onSave(BusinessSettings(SeatingMode.valueOf(mode), maxNumber, skipNumber, serviceNumber, graceNumber))
                }
            }, enabled = !busy) { Text("Save", style = TitleText, color = c.primaryText) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", style = TitleText, color = c.ink) } }
    )
}

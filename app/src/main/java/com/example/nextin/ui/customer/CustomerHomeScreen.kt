package com.example.nextin.ui.customer

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.FetchPhotoRequest
import kotlinx.coroutines.tasks.await
import com.example.nextin.ui.components.TonalButton
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nextin.data.model.Business
import com.example.nextin.data.model.BusinessType
import com.example.nextin.data.model.QueueEntry
import com.example.nextin.data.model.QueueStatus
import com.example.nextin.domain.queue.QueuePolicy
import com.example.nextin.ui.components.Chip
import com.example.nextin.ui.components.CircleButton
import com.example.nextin.ui.components.Hairline
import com.example.nextin.ui.components.Monogram
import com.example.nextin.ui.components.NIcon
import com.example.nextin.ui.components.Panel
import com.example.nextin.ui.components.Pill
import com.example.nextin.ui.components.ProgressRing
import com.example.nextin.ui.components.Skeleton
import com.example.nextin.ui.components.isDemo
import com.example.nextin.ui.components.ordinal
import com.example.nextin.ui.components.tintFor
import com.example.nextin.ui.components.typeLabel
import com.example.nextin.ui.components.typeIcon
import com.example.nextin.ui.components.TypeTile
import com.example.nextin.ui.components.waitingText
import com.example.nextin.ui.components.waitText
import com.example.nextin.ui.components.waitTint
import com.example.nextin.ui.theme.Headline
import com.example.nextin.ui.theme.Label
import com.example.nextin.ui.theme.NextIn
import com.example.nextin.ui.theme.NextInIcons
import com.example.nextin.ui.theme.Overline
import com.example.nextin.ui.theme.TitleL
import com.example.nextin.ui.theme.TitleText
import java.time.LocalTime

private enum class Filter(val label: String) { ALL("All"), RESTAURANTS("Restaurants"), SALONS("Salons"), SHORT("Short wait") }

@Composable
fun CustomerHomeScreen(
    businesses: List<Business>,
    recentIds: List<String>,
    onClearRecent: () -> Unit,
    onExplore: () -> Unit,
    onSearch: (String) -> Unit,
    entries: List<QueueEntry>,
    activeEntry: QueueEntry?,
    activePosition: Int?,
    activeWaitMinutes: Int?,
    onBusinessClick: (String) -> Unit,
    onMyQueue: () -> Unit,
    onScanQr: () -> Unit,
    onProfile: () -> Unit,
    profileInitial: String,
    connected: Boolean = true
) {
    val c = NextIn.colors
    var query by rememberSaveable { mutableStateOf("") }
    val featured = listOf(
        "olive-ember",
        "bloom-studio",
        "orca-sightseeing",
        "miso-house"
    ).mapNotNull { id ->
        businesses.firstOrNull { it.id == id }
    }
    val recent = recentIds.mapNotNull { id -> businesses.firstOrNull { it.id == id } }
    val waits = businesses.associate { it.id to QueuePolicy.estimatedWaitMinutes(it, entries, 1) }
    val greeting = when (LocalTime.now().hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..23 -> "Good evening"
        else -> "Hello"
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color.Transparent),
        contentPadding = PaddingValues(top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Row(
                Modifier.statusBarsPadding().padding(horizontal = 20.dp).fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        if (connected) java.time.LocalDate.now().format(java.time.format.DateTimeFormatter.ofPattern("EEEE, MMMM d", java.util.Locale.US))
                        else "Offline · showing saved data",
                        style = Label,
                        color = c.muted
                    )
                    Text(greeting, style = Headline, color = c.ink)
                }
                CircleButton(NextInIcons.Qr, "Scan a QR code", onScanQr)
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(c.accentSoft)
                        .clickable(role = Role.Button, onClick = onProfile)
                        .semantics { contentDescription = "Profile" },
                    contentAlignment = Alignment.Center
                ) { Text(profileInitial, style = TitleText.copy(fontSize = 17.sp), color = c.accentText) }
            }
        }
        item {
            SearchField(query, { query = it }, Modifier.padding(horizontal = 20.dp)) {
                if (query.isNotBlank()) onSearch(query.trim()) else onExplore()
            }
        }
        if (activeEntry != null) {
            item {
                LiveCard(activeEntry, businesses.firstOrNull { it.id == activeEntry.businessId }, activePosition, activeWaitMinutes, onMyQueue)
            }
        }
        item {
            Text(
                "Featured businesses",
                style = TitleL,
                color = c.ink,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        items(featured.chunked(2)) { pair ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                pair.forEach { business ->
                    GlassBusinessCard(
                        business = business,
                        entries = entries,
                        waitMinutes = waits[business.id],
                        modifier = Modifier.weight(1f)
                    ) {
                        onBusinessClick(business.id)
                    }
                }

                if (pair.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Recently viewed places", style = TitleL, color = c.ink, modifier = Modifier.weight(1f))
                if (recentIds.isNotEmpty()) TonalButton("Clear", onClearRecent, height = 36.dp)
            }
        }
        if (recent.isEmpty()) item {
            Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Places you explore will appear here.", style = Label, color = c.muted)
                TonalButton("Explore nearby", onExplore, Modifier.fillMaxWidth())
            }
        }
        items(recent.chunked(2)) { pair ->
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                pair.forEach { business ->
                    RecentPlaceCard(business, Modifier.weight(1f)) { onBusinessClick(business.id) }
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun SearchField(value: String, onChange: (String) -> Unit, modifier: Modifier, onSearch: () -> Unit) {
    val c = NextIn.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.clickable(onClick = onSearch).semantics { contentDescription = "Search" }) { NIcon(NextInIcons.Search, c.muted, 20.dp) }
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) Text("Search restaurants and salons", style = TextStyle(fontFamily = com.example.nextin.ui.theme.Sans, fontSize = 15.sp), color = c.muted)
            BasicTextField(
                value = value,
                onValueChange = onChange,
                singleLine = true,
                textStyle = TextStyle(fontFamily = com.example.nextin.ui.theme.Sans, fontSize = 15.sp, color = c.ink),
                cursorBrush = SolidColor(c.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Search places" }
            )
        }
    }
}

@Composable
private fun LiveCard(entry: QueueEntry, business: Business?, position: Int?, waitMinutes: Int?, onClick: () -> Unit) {
    val c = NextIn.colors
    val called = entry.status == QueueStatus.CALLED
    val ended = entry.status == QueueStatus.EXPIRED
    val container = when {
        called -> c.success
        ended -> c.dangerFill
        else -> c.primary
    }
    val content = if (called) c.onSuccess else Color.White
    Row(
        modifier = Modifier
            .padding(horizontal = 20.dp)
            .fillMaxWidth()
            .shadow(14.dp, RoundedCornerShape(22.dp), ambientColor = container, spotColor = container)
            .clip(RoundedCornerShape(22.dp))
            .background(container)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        if (called) {
            Box(
                Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(c.onSuccess),
                contentAlignment = Alignment.Center
            ) { NIcon(NextInIcons.Check, c.success, 26.dp) }
        } else if (ended) {
            Box(
                Modifier.size(52.dp).clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) { NIcon(NextInIcons.Clock, Color.White, 26.dp) }
        } else {
            val ahead = (position ?: 1) - 1
            ProgressRing(
                progress = 1f / (ahead + 1).coerceAtLeast(1),
                color = Color.White,
                track = Color.White.copy(alpha = 0.25f),
                size = 52.dp,
                stroke = 5.dp
            ) { Text(position?.let { ordinal(it) } ?: "–", style = TitleText.copy(fontSize = 16.sp), color = Color.White) }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                when (entry.status) {
                    QueueStatus.CALLED -> "IT'S YOUR TURN"
                    QueueStatus.EXPIRED -> "CHECK-IN TIME ENDED"
                    else -> "IN QUEUE"
                },
                style = Overline,
                color = content
            )
            Text(
                business?.name.orEmpty() + if (entry.status == QueueStatus.WAITING && waitMinutes != null && waitMinutes > 0) " · $waitMinutes min" else "",
                style = TitleText,
                color = content
            )
        }
        NIcon(NextInIcons.Chevron, content, 20.dp)
    }
}

@Composable
private fun PlaceCard(business: Business, entries: List<QueueEntry>, waitMinutes: Int?, onClick: () -> Unit) {
    val c = NextIn.colors
    val tint = tintFor(business.id)
    val pill = waitTint(waitMinutes, business.queueOpen)
    val waiting = entries.count { it.businessId == business.id && it.status == QueueStatus.WAITING }
    Panel(Modifier.width(210.dp), onClick = onClick) {
        Box(Modifier.fillMaxWidth().height(110.dp).background(tint.container)) {
            Box(Modifier.align(Alignment.BottomStart).padding(14.dp)) {
                NIcon(typeIcon(business.type), tint.content, 36.dp)
            }
            Pill(waitText(waitMinutes, business.queueOpen), pill.container, pill.content, Modifier.align(Alignment.TopEnd).padding(10.dp))
        }
        Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(business.name, style = TitleText.copy(fontSize = 15.sp), color = c.ink, maxLines = 1)
            Text("${typeLabel(business)} · ${waitingText(waiting)}", style = Label, color = c.muted, maxLines = 1)
        }
    }
}

@Composable
private fun GlassBusinessCard(
    business: Business, entries: List<QueueEntry>, waitMinutes: Int?,
    modifier: Modifier = Modifier, onClick: () -> Unit
) {
    val c = NextIn.colors
    val coral = business.type == BusinessType.SALON_AND_BEAUTY
    val accent = if (coral) Color(0xFFC65D68) else Color(0xFF087F8C)
    val accentText = if (coral) c.accentText else c.primaryText
    val pill = waitTint(waitMinutes, business.queueOpen)
    val waiting = entries.count { it.businessId == business.id && it.status == QueueStatus.WAITING }
    val shape = RoundedCornerShape(24.dp)
    val cardColors = if (c.dark) {
        if (coral) listOf(Color(0xFF48353F), Color(0xFF392D39), Color(0xFF59404B))
        else listOf(Color(0xFF245762), Color(0xFF21434F), Color(0xFF28515D))
    } else {
        if (coral) listOf(Color(0xFFF9E9E9), Color(0xFFF3DDE0), Color(0xFFEBC3C9))
        else listOf(Color(0xFFE5F4F4), Color(0xFFD0E9EB), Color(0xFFB9DDE0))
    }
    val rim = Brush.linearGradient(listOf(
        if (c.dark) accentText.copy(alpha = 0.85f) else Color.White,
        accent.copy(alpha = if (c.dark) 0.85f else 0.48f),
        accentText.copy(alpha = if (c.dark) 0.85f else 0.45f)
    ))
    Column(
        modifier.shadow(12.dp, shape, ambientColor = accent, spotColor = Color.Black)
            .clip(shape)
            .background(Brush.linearGradient(cardColors))
            .border(2.dp, rim, shape)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TypeTile(business.type, accent.copy(alpha = if (c.dark) 0.35f else 0.19f), accentText, 46.dp)
            Spacer(Modifier.weight(1f))
            NIcon(NextInIcons.Chevron, c.muted, 18.dp)
        }
        Text(business.name, style = TitleText.copy(fontSize = 16.sp), color = c.ink,
            minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(typeLabel(business), style = Label, color = c.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(waitingText(waiting), style = Label, color = c.muted, maxLines = 2)
        Pill(waitText(waitMinutes, business.queueOpen), pill.container, pill.content)
        if (isDemo(business)) Pill("Demo", c.track, c.muted)
    }
}

@Composable
private fun LoadingCards() {
    val c = NextIn.colors
    Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Skeleton(Modifier.width(150.dp).height(22.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            repeat(2) {
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(24.dp)).background(c.surface).border(1.dp, c.border, RoundedCornerShape(24.dp))
                ) {
                    Skeleton(Modifier.fillMaxWidth().height(110.dp), 0.dp)
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Skeleton(Modifier.width(110.dp).height(14.dp))
                        Skeleton(Modifier.width(70.dp).height(12.dp))
                    }
                }
            }
        }
    }
}


@Composable
private fun RecentPlaceCard(business: Business, modifier: Modifier, onClick: () -> Unit) {
    val c = NextIn.colors
    val context = LocalContext.current
    var bitmap by remember(business.id) { mutableStateOf<Bitmap?>(null) }
    var attribution by remember(business.id) { mutableStateOf("") }
    LaunchedEffect(business.id) {
        if (Places.isInitialized()) try {
            val client = Places.createClient(context.applicationContext)
            val request = FetchPlaceRequest.builder(business.id.removePrefix("google-demo:"), listOf(Place.Field.PHOTO_METADATAS)).build()
            val metadata = client.fetchPlace(request).await().place.photoMetadatas?.firstOrNull()
            if (metadata != null) {
                bitmap = client.fetchPhoto(FetchPhotoRequest.builder(metadata).setMaxWidth(320).setMaxHeight(240).build()).await().bitmap
                attribution = metadata.attributions.orEmpty()
            }
        } catch (cancelled: kotlinx.coroutines.CancellationException) { throw cancelled }
        catch (_: Exception) { bitmap = null }
    }
    val shape = RoundedCornerShape(24.dp)
    Column(modifier.shadow(8.dp, shape).clip(shape)
        .background(if (c.dark) Color(0xFF245762) else Color(0xFFD8EDF2))
        .border(1.dp, c.primary.copy(alpha = 0.4f), shape)
        .clickable(role = Role.Button, onClick = onClick)) {
        Box(Modifier.fillMaxWidth().height(100.dp).background(c.photo), contentAlignment = Alignment.Center) {
            val photo = bitmap
            if (photo != null) Image(photo.asImageBitmap(), business.name, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            else NIcon(typeIcon(business.type), c.primaryText, 32.dp)
        }
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(business.name, style = TitleText.copy(fontSize = 15.sp), color = c.ink, minLines = 2, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(typeLabel(business), style = Label, color = c.muted)
            Text("Join Queue", style = Label, color = c.muted)
            if (bitmap != null && attribution.isNotBlank()) Text(android.text.Html.fromHtml(attribution, android.text.Html.FROM_HTML_MODE_LEGACY).toString(), style = Label.copy(fontSize = 10.sp), color = c.muted)
            //NIcon(NextInIcons.Chevron, c.primaryText, 18.dp)
        }
    }
}

@Composable
private fun FeaturedCard(business: Business, entries: List<QueueEntry>, waitMinutes: Int?, modifier: Modifier, onClick: () -> Unit) {
    val c = NextIn.colors
    val shape = RoundedCornerShape(24.dp)
    val pill = waitTint(waitMinutes, business.queueOpen)
    val waiting = entries.count { it.businessId == business.id && it.status == QueueStatus.WAITING }
    Row(modifier.shadow(10.dp, shape).clip(shape)
        .background(Brush.linearGradient(if (c.dark) listOf(Color(0xFF245762), Color(0xFF21434F)) else listOf(Color(0xFFE5F4F4), Color(0xFFB9DDE0))))
        .border(1.dp, c.primary.copy(alpha = 0.5f), shape)
        .clickable(role = Role.Button, onClick = onClick).padding(16.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        TypeTile(business.type, c.primarySoft, c.primaryText, 48.dp)
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(business.name, style = TitleText, color = c.ink)
            Text("${typeLabel(business)} · Demo business", style = Label, color = c.muted)
            Text(waitingText(waiting), style = Label, color = c.muted)
            Pill(waitText(waitMinutes, business.queueOpen), pill.container, pill.content)
        }
        NIcon(NextInIcons.Chevron, c.primaryText, 20.dp)
    }
}

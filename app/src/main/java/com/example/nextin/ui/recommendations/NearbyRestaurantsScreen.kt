package com.example.nextin.ui.recommendations

import androidx.compose.ui.graphics.Color
import android.Manifest
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.example.nextin.data.places.PlacesRepository
import com.google.android.libraries.places.api.net.FetchPhotoRequest
import kotlinx.coroutines.tasks.await
import android.content.pm.PackageManager
import android.location.Location
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nextin.data.places.NearbyRestaurant
import com.example.nextin.data.places.demoQueueType
import com.example.nextin.ui.components.Banner
import com.example.nextin.ui.components.CircleButton
import com.example.nextin.ui.components.EmptyState
import com.example.nextin.ui.components.Hairline
import com.example.nextin.ui.components.NIcon
import com.example.nextin.ui.components.Panel
import com.example.nextin.ui.components.PrimaryButton
import com.example.nextin.ui.components.Segmented
import com.example.nextin.ui.components.Skeleton
import com.example.nextin.ui.components.TonalButton
import com.example.nextin.ui.theme.Body
import com.example.nextin.ui.theme.Headline
import com.example.nextin.ui.theme.Label
import com.example.nextin.ui.theme.NextIn
import com.example.nextin.ui.theme.NextInIcons
import com.example.nextin.ui.theme.TitleText
import java.util.Locale

@Composable
fun NearbyRestaurantsScreen(
    initialQuery: String? = null,
    queueBusy: Boolean = false,
    queueError: String? = null,
    onDemoQueue: (NearbyRestaurant) -> Unit,
    model: RecommendationsViewModel = viewModel()
) {
    val c = NextIn.colors
    var searchMode by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var searched by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    val state by model.state.collectAsStateWithLifecycle()
    var searchPermissionAsked by rememberSaveable { mutableStateOf(false) }
    var searchWithoutLocation by rememberSaveable { mutableStateOf(false) }
    val locationPermissions = arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
    fun permitted() = locationPermissions.any {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }
    val searchLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        searchPermissionAsked = true
        val granted = grants.values.any { it }
        searchWithoutLocation = !granted
        model.searchAnywhere(searchQuery, useLocation = granted)
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        if (grants.values.any { it }) model.refresh()
    }
    fun requestNearby() {
        searched = true
        if (permitted()) model.refresh() else launcher.launch(locationPermissions)
    }
    fun search() {
        searched = true
        when {
            permitted() -> { searchWithoutLocation = false; model.searchAnywhere(searchQuery, useLocation = true) }
            searchPermissionAsked -> { searchWithoutLocation = true; model.searchAnywhere(searchQuery, useLocation = false) }
            else -> searchLauncher.launch(locationPermissions)
        }
    }

    LaunchedEffect(initialQuery) {
        if (!initialQuery.isNullOrBlank()) {
            searchMode = true
            searchQuery = initialQuery
            model.clearResults()
            search()
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Color.Transparent),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Nearby", style = Headline, color = c.ink, modifier = Modifier.statusBarsPadding())
        }
        item {
            Segmented(
                options = listOf("Near me", "Anywhere"),
                selected = if (searchMode) 1 else 0,
                onSelect = { index ->
                    searchMode = index == 1
                    searched = false
                    model.clearResults()
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (searchMode) {
            item {
                SearchBox(searchQuery, { searchQuery = it }, onSearch = { if (searchQuery.isNotBlank() && !state.loading) search() })
            }
            if (searchWithoutLocation) item {
                Text("Location is off, so results are not sorted by distance.", style = Label, color = c.muted)
            }
        } else if (state.restaurants.isEmpty() && !state.loading) {
            item {
                Panel(padding = 20.dp) {
                    Text("Find places around you", style = TitleText, color = c.ink)
                    Spacer(Modifier.height(4.dp))
                    Text("We use your location to show places close by.", style = Body, color = c.muted)
                    Spacer(Modifier.height(16.dp))
                    PrimaryButton("Find places near me", { requestNearby() }, icon = NextInIcons.Navigate)
                }
            }
        }
        queueError?.let { item { Banner(it, c.dangerSoft, c.dangerText) } }
        state.error?.let { item { Banner(it, c.dangerSoft, c.dangerText) } }
        if (state.loading) {
            item { LoadingRows() }
        } else if (state.restaurants.isNotEmpty()) {
            item {
                Panel {
                    state.restaurants.forEachIndexed { index, restaurant ->
                        if (index > 0) Hairline()
                        ResultRow(restaurant, state.userLatitude, state.userLongitude, queueBusy) { onDemoQueue(restaurant) }
                    }
                }
            }
            if (!searchMode) item {
                TonalButton("Refresh", { requestNearby() }, Modifier.fillMaxWidth(), container = c.track, content = c.ink)
            }
            item { Text(if (searchMode) "Place details from Google Maps." else "Sorted by distance. Place details from Google Maps.", style = Label.copy(fontSize = 12.sp), color = c.muted) }
        } else if (searched && state.error == null) {
            item {
                EmptyState(
                    NextInIcons.NoResults,
                    "No supported businesses found",
                    if (searchMode) "Nothing matched \"${searchQuery.trim()}\". Try a restaurant, café, bakery, salon or spa." else "No supported businesses were found near you.",
                    Modifier.padding(top = 40.dp)
                )
            }
        }
    }
}

@Composable
private fun SearchBox(value: String, onChange: (String) -> Unit, onSearch: () -> Unit) {
    val c = NextIn.colors
    Row(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(c.surface)
            .border(1.dp, c.border, RoundedCornerShape(16.dp))
            .padding(start = 16.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        NIcon(NextInIcons.Search, c.muted, 20.dp)
        Box(Modifier.weight(1f)) {
            if (value.isEmpty()) Text("Search for a business", style = TextStyle(fontFamily = com.example.nextin.ui.theme.Sans, fontSize = 15.sp), color = c.muted)
            BasicTextField(
                value = value,
                onValueChange = onChange,
                singleLine = true,
                textStyle = TextStyle(fontFamily = com.example.nextin.ui.theme.Sans, fontSize = 15.sp, color = c.ink),
                cursorBrush = SolidColor(c.primary),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { onSearch() }),
                modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Place name" }
            )
        }
        TonalButton("Search", onSearch, height = 40.dp, enabled = value.isNotBlank())
    }
}

@Composable
private fun ResultRow(restaurant: NearbyRestaurant, latitude: Double?, longitude: Double?, busy: Boolean, onOpen: () -> Unit) {
    val c = NextIn.colors
    val context = LocalContext.current
    val metadata = restaurant.photoMetadata
    var bitmap by remember(restaurant.id, metadata) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(restaurant.id, metadata) {
        if (metadata != null) {
            try {
                bitmap = PlacesRepository.client(context).fetchPhoto(
                    FetchPhotoRequest.builder(metadata).setMaxWidth(240).setMaxHeight(240).build()
                ).await().bitmap
            } catch (cancelled: kotlinx.coroutines.CancellationException) {
                throw cancelled
            } catch (_: Exception) { bitmap = null }
        }
    }
    val distance = if (latitude != null && longitude != null) {
        val meters = FloatArray(1)
        Location.distanceBetween(latitude, longitude, restaurant.latitude, restaurant.longitude, meters)
        val miles = meters[0] / 1609.34f
        if (miles < 0.1f) "Under 0.1 mi" else String.format(Locale.US, "%.1f mi", miles)
    } else null
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(c.photo),
            contentAlignment = Alignment.Center
        ) {
            val photo = bitmap
            if (photo != null) {
                Image(photo.asImageBitmap(), contentDescription = restaurant.name,
                    modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                val icon = when (restaurant.primaryType) {
                    "cafe", "coffee_shop", "tea_house" -> NextInIcons.Cup
                    "beauty_salon", "hair_salon", "nail_salon" -> NextInIcons.Scissors
                    "movie_theater" -> NextInIcons.Film
                    "store", "shopping_mall", "clothing_store" -> NextInIcons.Store
                    else -> if (restaurant.primaryType?.contains("restaurant") == true) NextInIcons.Utensils else NextInIcons.Pin
                }
                NIcon(icon, c.muted, 22.dp)
            }
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(restaurant.name, style = TitleText.copy(fontSize = 15.sp), color = c.ink, maxLines = 2)
            Text(listOfNotNull(distance, shortAddress(restaurant.address).takeIf { it.isNotBlank() }).joinToString(" · "), style = Label, color = c.muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (bitmap != null) {
                val attribution = metadata?.attributions.orEmpty()
                if (attribution.isNotBlank()) Text(android.text.Html.fromHtml(attribution, android.text.Html.FROM_HTML_MODE_LEGACY).toString(), style = Label.copy(fontSize = 10.sp), color = c.muted)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CircleButton(NextInIcons.Navigate, "Directions to ${restaurant.name}", {
                com.example.nextin.ui.components.openDirections(context, restaurant.name, restaurant.address,
                    restaurant.latitude, restaurant.longitude, restaurant.id)
            }, size = 40.dp)
            if (restaurant.demoQueueType() != null) {
                TonalButton("Join", onOpen, height = 40.dp, enabled = !busy, container = c.primary, content = Color.White)
            }
        }
    }
}

@Composable
private fun LoadingRows() {
    val c = NextIn.colors
    Panel {
        repeat(3) { index ->
            if (index > 0) Hairline()
            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Skeleton(Modifier.size(52.dp), 16.dp)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Skeleton(Modifier.width(140.dp).height(14.dp))
                    Skeleton(Modifier.width(90.dp).height(12.dp))
                }
            }
        }
    }
}

private fun shortAddress(address: String): String {
    val parts = address.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    val numberOnly = parts.size > 1 && parts[0].all { it.isDigit() }
    val street = if (numberOnly) "${parts[0]} ${parts[1]}" else parts.firstOrNull().orEmpty()
    val area = parts.drop(if (numberOnly) 2 else 1).firstOrNull()
    return listOfNotNull(street, area).joinToString(", ")
}

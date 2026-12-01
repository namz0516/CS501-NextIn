package com.example.nextin.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.nextin.data.model.Business
import com.example.nextin.data.model.BusinessType
import com.example.nextin.ui.theme.NextIn
import com.example.nextin.ui.theme.NextInIcons
import androidx.compose.ui.graphics.vector.ImageVector
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

fun ordinal(n: Int): String {
    val suffix = if (n % 100 in 11..13) "th" else when (n % 10) {
        1 -> "st"
        2 -> "nd"
        3 -> "rd"
        else -> "th"
    }
    return "$n$suffix"
}

fun typeLabel(business: Business): String = when (business.type) {
    BusinessType.RESTAURANT -> business.cuisine ?: "Restaurant"
    BusinessType.CAFE -> "Cafe"
    BusinessType.CINEMA -> "Cinema"
    BusinessType.SHOP -> "Shop"
    BusinessType.TOURS_AND_ATTRACTIONS -> "Tours and attractions"
    BusinessType.SALON_AND_BEAUTY -> "Salon"
    BusinessType.OTHER -> "Service"
}

fun isDemo(business: Business): Boolean = business.id.startsWith("google-demo:")

fun countdown(millis: Long): String {
    val seconds = millis.coerceAtLeast(0L) / 1000
    return "%d:%02d".format(seconds / 60, seconds % 60)
}

private val timeFormat = DateTimeFormatter.ofPattern("h:mm a", Locale.US)
private val dayFormat = DateTimeFormatter.ofPattern("MMM d", Locale.US)

fun clockTime(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(timeFormat)

fun dayLabel(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(dayFormat)

data class Tint(val container: Color, val content: Color)

@Composable
fun tintFor(key: String): Tint {
    val c = NextIn.colors
    return when (Math.floorMod(key.hashCode(), 3)) {
        0 -> Tint(c.successSoft, c.successText)
        1 -> Tint(c.primarySoft, c.primaryText)
        else -> Tint(c.accentSoft, c.accentText)
    }
}

@Composable
fun waitTint(minutes: Int?, open: Boolean): Tint {
    val c = NextIn.colors
    return when {
        !open || minutes == null -> Tint(c.track, c.muted)
        minutes >= 30 -> Tint(c.grace, c.onGrace)
        else -> Tint(c.success, c.onSuccess)
    }
}

fun waitText(minutes: Int?, open: Boolean): String = when {
    !open -> "Closed"
    minutes == null -> "No wait info"
    minutes == 0 -> "No wait"
    else -> "$minutes min"
}

fun tableName(id: String): String = id.substringAfterLast('-').uppercase()

fun minutes(n: Int): String = if (n == 1) "1 minute" else "$n minutes"

fun typeIcon(type: BusinessType): ImageVector = when (type) {
    BusinessType.RESTAURANT -> NextInIcons.Utensils
    BusinessType.CAFE -> NextInIcons.Cup
    BusinessType.CINEMA -> NextInIcons.Film
    BusinessType.SHOP -> NextInIcons.Bag
    BusinessType.TOURS_AND_ATTRACTIONS -> NextInIcons.Compass
    BusinessType.SALON_AND_BEAUTY -> NextInIcons.Scissors
    BusinessType.OTHER -> NextInIcons.Store
}

fun waitingText(count: Int): String = when (count) {
    0 -> "No one waiting"
    else -> "$count waiting"
}

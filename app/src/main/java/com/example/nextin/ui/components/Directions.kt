package com.example.nextin.ui.components

import android.content.Context
import android.content.Intent
import android.content.ActivityNotFoundException
import android.net.Uri
import android.widget.Toast

fun openDirections(context: Context, name: String, address: String, latitude: Double, longitude: Double, placeId: String? = null) {
    val destination = if (latitude.isFinite() && longitude.isFinite() && (latitude != 0.0 || longitude != 0.0))
        "$latitude,$longitude" else listOf(name, address).filter { it.isNotBlank() }.joinToString(" ")
    val builder = Uri.parse("https://www.google.com/maps/dir/").buildUpon()
        .appendQueryParameter("api", "1")
        .appendQueryParameter("destination", destination)
    if (!placeId.isNullOrBlank()) builder.appendQueryParameter("destination_place_id", placeId)
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, builder.build()))
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, "No maps or browser app is available.", Toast.LENGTH_LONG).show()
    }
}

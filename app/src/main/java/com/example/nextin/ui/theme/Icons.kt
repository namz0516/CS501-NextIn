package com.example.nextin.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

private fun icon(name: String, vararg paths: String, width: Float = 1.9f): ImageVector {
    val builder = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    )
    paths.forEach { data ->
        builder.addPath(
            pathData = PathParser().parsePathString(data).toNodes(),
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = width,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
    }
    return builder.build()
}

private fun circle(cx: Float, cy: Float, r: Float) =
    "M${cx - r},$cy a$r,$r 0 1,0 ${r * 2},0 a$r,$r 0 1,0 ${-r * 2},0"

object NextInIcons {
    val Compass = icon("compass", circle(12f, 12f, 9f), "M15.5 8.5l-2 5-5 2 2-5z")
    val Pin = icon("pin", "M12 21s-7-6.2-7-11.5a7 7 0 0 1 14 0C19 14.8 12 21 12 21z", circle(12f, 9.5f, 2.5f))
    val Ticket = icon("ticket", "M4 7a2 2 0 0 1 2-2h12a2 2 0 0 1 2 2v2a2 2 0 0 0 0 4v2a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2v-2a2 2 0 0 0 0-4z")
    val User = icon("user", circle(12f, 8f, 4f), "M4 21a8 8 0 0 1 16 0")
    val Search = icon("search", circle(11f, 11f, 7f), "M20 20l-3.5-3.5")
    val Qr = icon(
        "qr",
        "M5 4h4a1 1 0 0 1 1 1v4a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1V5a1 1 0 0 1 1-1z",
        "M15 4h4a1 1 0 0 1 1 1v4a1 1 0 0 1-1 1h-4a1 1 0 0 1-1-1V5a1 1 0 0 1 1-1z",
        "M5 14h4a1 1 0 0 1 1 1v4a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1v-4a1 1 0 0 1 1-1z",
        "M14 14h2v2M20 14v6h-4M14 20v-2"
    )
    val Back = icon("back", "M15 6l-6 6 6 6")
    val Chevron = icon("chevron", "M9 6l6 6-6 6")
    val Close = icon("close", "M6 6l12 12M18 6L6 18")
    val Check = icon("check", "M5 12l5 5L20 7", width = 2.4f)
    val Plus = icon("plus", "M12 5v14M5 12h14", width = 2.2f)
    val Minus = icon("minus", "M5 12h14", width = 2.2f)
    val Bell = icon("bell", "M6 8a6 6 0 0 1 12 0c0 7 3 9 3 9H3s3-2 3-9", "M10.3 21a1.94 1.94 0 0 0 3.4 0")
    val Clock = icon("clock", circle(12f, 13f, 8f), "M12 9v4l2 2M9 2h6")
    val Share = icon("share", "M12 3v12M7 8l5-5 5 5M5 14v5a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2v-5")
    val Navigate = icon("navigate", "M3 11l18-8-8 18-2-8z")
    val Sliders = icon("sliders", "M4 6h10M18 6h2M4 12h4M12 12h8M4 18h12", circle(16f, 6f, 2f), circle(10f, 12f, 2f), circle(18f, 18f, 2f))
    val Briefcase = icon("briefcase", "M5 7h14a2 2 0 0 1 2 2v9a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V9a2 2 0 0 1 2-2z", "M8 7V5a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2")
    val Eye = icon("eye", "M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12z", circle(12f, 12f, 3f))
    val Offline = icon(
        "offline",
        "M2 8.8a15 15 0 0 1 4.2-2.6M9.6 5.2A15 15 0 0 1 22 8.8M5 12.5a10 10 0 0 1 5-2.4M14.5 10.4A10 10 0 0 1 19 12.5M8.5 16a5 5 0 0 1 7 0M12 20h.01M3 3l18 18"
    )
    val Image = icon("image", "M6 5h12a3 3 0 0 1 3 3v8a3 3 0 0 1-3 3H6a3 3 0 0 1-3-3V8a3 3 0 0 1 3-3z", circle(9f, 10f, 2f), "M21 16l-5-5-9 8", width = 1.7f)
    val Utensils = icon("utensils", "M6 3v7a3 3 0 0 0 6 0V3M9 3v18M17 3c-1.7 1-3 3.5-3 6s1.3 3 3 3v9")
    val Scissors = icon("scissors", circle(6f, 6f, 3f), circle(6f, 18f, 3f), "M20 4L8.12 15.88M14.47 14.48L20 20M8.12 8.12L12 12")
    val Cup = icon("cup", "M17 8h1a4 4 0 1 1 0 8h-1", "M3 8h14v9a4 4 0 0 1-4 4H7a4 4 0 0 1-4-4V8z", "M6 2v2M10 2v2M14 2v2")
    val Film = icon("film", "M5 4h14a1 1 0 0 1 1 1v14a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1V5a1 1 0 0 1 1-1z", "M8 4v16M16 4v16M4 9h4M4 15h4M16 9h4M16 15h4")
    val Bag = icon("bag", "M6 7h12l1 13H5L6 7z", "M9 7a3 3 0 0 1 6 0")
    val Store = icon("store", "M3 9l1.5-5h15L21 9M3 9h18M4 9v11h16V9M9 20v-6h6v6")
    val NoResults = icon("no_results", circle(11f, 11f, 7f), "M20 20l-3.5-3.5M8.5 8.5l5 5M13.5 8.5l-5 5", width = 1.7f)
}

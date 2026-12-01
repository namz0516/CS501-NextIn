package com.example.nextin.wear

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material3.MaterialTheme
import androidx.wear.compose.material3.Text
import com.google.android.gms.wearable.DataClient
import com.google.android.gms.wearable.DataEvent
import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.DataMapItem
import com.google.android.gms.wearable.Wearable
import kotlinx.coroutines.delay

private data class QueueStatusUi(
    val business: String = "",
    val status: String = "NONE",
    val ahead: Int = 0,
    val waitMinutes: Int = -1,
    val deadline: Long = 0L,
    val graceMinutes: Int = 0,
    val confirmed: Boolean = false,
    val updatedAt: Long = 0L
)

private val Ink = Color(0xFFF5F5F7)
private val Muted = Color(0xFFA1A1AA)
private val Track = Color(0x1FFFFFFF)
private val Blue = Color(0xFF3366FF)
private val BlueText = Color(0xFF7BA0FF)
private val Green = Color(0xFF30D158)
private val OnGreen = Color(0xFF052E14)
private val Yellow = Color(0xFFFFD60A)
private val Red = Color(0xFFFF453A)
private val RedText = Color(0xFFFF7A70)

@OptIn(ExperimentalTextApi::class)
private fun variable(resource: Int, weight: Int) = Font(
    resource,
    weight = FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight))
)

private val Display = FontFamily(variable(R.font.space_grotesk, 700))
private val Sans = FontFamily(variable(R.font.inter, 500), variable(R.font.inter, 600), variable(R.font.inter, 700))

private fun ordinal(n: Int): String {
    val suffix = if (n % 100 in 11..13) "th" else when (n % 10) {
        1 -> "st"
        2 -> "nd"
        3 -> "rd"
        else -> "th"
    }
    return "$n$suffix"
}

class MainActivity : ComponentActivity(), DataClient.OnDataChangedListener {
    private val dataClient by lazy { Wearable.getDataClient(this) }
    private val queue = mutableStateOf(QueueStatusUi())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val value by queue
                QueueFace(value)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        dataClient.addListener(this)
        dataClient.dataItems.addOnSuccessListener { buffer ->
            try {
                for (item in buffer) {
                    if (item.uri.path == "/nextin/queue-status") {
                        read(item)
                    }
                }
            } finally {
                buffer.release()
            }
        }
    }

    override fun onStop() {
        dataClient.removeListener(this)
        super.onStop()
    }

    override fun onDataChanged(events: DataEventBuffer) {
        for (event in events) {
            if (event.type == DataEvent.TYPE_CHANGED &&
                event.dataItem.uri.path == "/nextin/queue-status") {
                read(event.dataItem)
            }
        }
    }

    private fun read(item: com.google.android.gms.wearable.DataItem) {
        val map = DataMapItem.fromDataItem(item).dataMap
        val received = System.currentTimeMillis()
        val sentAt = map.getLong("updatedAt")
        val remaining = map.getLong("remaining", 0L)
        val age = received - sentAt
        val deadline = when {
            remaining <= 0L -> 0L
            age in 0L until 10 * 60_000L -> received + remaining - age
            else -> received + remaining
        }
        queue.value = QueueStatusUi(
            business = map.getString("business").orEmpty(),
            status = map.getString("status") ?: "NONE",
            ahead = map.getInt("ahead"),
            waitMinutes = map.getInt("waitMinutes", -1),
            deadline = deadline,
            graceMinutes = map.getInt("graceMinutes", 0),
            confirmed = map.getBoolean("confirmed", false),
            updatedAt = map.getLong("updatedAt")
        )
    }
}

@Composable
private fun QueueFace(value: QueueStatusUi) {
    var now by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(value.status, value.deadline) {
        while (value.status == "CALLED" && value.deadline > 0L) {
            now = System.currentTimeMillis()
            delay(1000)
        }
    }
    val haptics = LocalHapticFeedback.current
    var lastStatus by remember { mutableStateOf(value.status) }
    LaunchedEffect(value.status) {
        if (value.status == "CALLED" && lastStatus != "CALLED") {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        lastStatus = value.status
    }

    val remaining = (value.deadline - now).coerceAtLeast(0L)
    val total = value.graceMinutes * 60_000L
    val (ringColor, ringTrack, progress) = when (value.status) {
        "WAITING" -> Triple(Blue, Track, 1f / (value.ahead + 1))
        "CALLED" -> if (value.confirmed) Triple(Green, Track, 1f)
        else Triple(Yellow, Yellow.copy(alpha = 0.18f), if (total > 0) remaining.toFloat() / total else 1f)
        "EXPIRED" -> Triple(Red, Track, 1f)
        else -> Triple(Track, Track, 0f)
    }
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), tween(700), label = "ring")

    Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().padding(5.dp)) {
            val width = 7.dp.toPx()
            val inset = width / 2
            val size = androidx.compose.ui.geometry.Size(this.size.width - width, this.size.height - width)
            val topLeft = androidx.compose.ui.geometry.Offset(inset, inset)
            drawArc(ringTrack, 0f, 360f, false, topLeft, size, style = Stroke(width))
            drawArc(ringColor, -90f, 360f * animated, false, topLeft, size, style = Stroke(width, cap = StrokeCap.Round))
        }
        Column(
            modifier = Modifier.padding(horizontal = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            when (value.status) {
                "WAITING" -> {
                    Caption(value.business, Muted)
                    Big(ordinal(value.ahead + 1), 56)
                    Caption(
                        when {
                            value.waitMinutes > 0 -> "${value.waitMinutes} min"
                            value.ahead == 0 -> "You're next"
                            else -> "${value.ahead} ahead"
                        },
                        BlueText,
                        bold = true,
                        size = 16
                    )
                }
                "CALLED" -> if (value.confirmed) {
                    Chip("Checked in", Green, OnGreen)
                    Big("Here", 40)
                    Caption(value.business, Muted)
                } else {
                    Chip("Your turn", Green, OnGreen)
                    Big(if (value.deadline > 0L) countdown(remaining) else "Now", 46)
                    Caption("to check in", Muted)
                }
                "EXPIRED" -> {
                    Caption("Check-in time ended", RedText, bold = true)
                    Big("See staff", 26)
                    Caption(value.business, Muted)
                }
                else -> {
                    Image(
                        painter = painterResource(R.drawable.logo_dark),
                        contentDescription = null,
                        modifier = Modifier.size(52.dp).padding(bottom = 4.dp)
                    )
                    Caption("Not in a queue", Ink, bold = true, size = 15)
                    Caption("Join one on your phone", Muted)
                }
            }
        }
    }
}

private fun countdown(millis: Long): String {
    val seconds = millis / 1000
    return "%d:%02d".format(seconds / 60, seconds % 60)
}

@Composable
private fun Big(text: String, size: Int) {
    Text(
        text = text,
        color = Ink,
        textAlign = TextAlign.Center,
        maxLines = 1,
        style = TextStyle(fontFamily = Display, fontWeight = FontWeight.Bold, fontSize = size.sp, lineHeight = size.sp, letterSpacing = (-0.04).em)
    )
}

@Composable
private fun Caption(text: String, color: Color, bold: Boolean = false, size: Int = 12) {
    Text(
        text = text,
        color = color,
        textAlign = TextAlign.Center,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        style = TextStyle(fontFamily = Sans, fontWeight = if (bold) FontWeight.Bold else FontWeight.SemiBold, fontSize = size.sp, lineHeight = (size + 3).sp)
    )
}

@Composable
private fun Chip(text: String, container: Color, content: Color) {
    Text(
        text = text,
        color = content,
        style = TextStyle(fontFamily = Sans, fontWeight = FontWeight.Bold, fontSize = 12.sp),
        modifier = Modifier
            .background(container, RoundedCornerShape(999.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

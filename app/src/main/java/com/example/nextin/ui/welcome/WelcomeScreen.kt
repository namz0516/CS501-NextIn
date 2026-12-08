package com.example.nextin.ui.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nextin.R
import com.example.nextin.ui.components.*
import com.example.nextin.ui.theme.*

@Composable
fun WelcomeScreen(
    onCustomerClick: () -> Unit,
    onStaffClick: () -> Unit,
    onScanQr: () -> Unit,
    colourBlind: Boolean,
    onColourBlindChange: (Boolean) -> Unit
) {
    val c = NextIn.colors
    var page by rememberSaveable { mutableIntStateOf(0) }
    val titles = listOf("Your time.", "Find your", "Join the queue.", "Enjoy your time.")
    val accents = listOf("Your turn.", "favourite place.", "Skip the line.", "We'll call you.")
    val descriptions = listOf(
        "Save your spot virtually and spend less time standing in line.",
        "Discover nearby restaurants and find a place to visit.",
        "Join a participating business or scan its QR code. Track your position as you wait.",
        "Check your queue status and get notified when it's your turn."
    )
    val icons = listOf(NextInIcons.Clock, NextInIcons.Store, NextInIcons.Ticket, NextInIcons.Bell)
    Column(
        Modifier.fillMaxSize().background(Color.Transparent).systemBarsPadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 28.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(if (c.dark) R.drawable.logo_dark else R.drawable.logo_light),
                contentDescription = null,
                modifier = Modifier.size(36.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text("nextin.", style = Headline, color = c.primaryText, modifier = Modifier.weight(1f))
            QuietButton("Skip", c.muted, onCustomerClick)
        }
        Box(Modifier.fillMaxWidth().height(250.dp), contentAlignment = Alignment.Center) {
            Box(Modifier.size(224.dp).background(c.primarySoft, CircleShape))
            Box(Modifier.align(Alignment.Center).offset(x = 84.dp, y = (-70).dp)
                .size(54.dp).background(Color(0xFFC65D68), CircleShape), contentAlignment = Alignment.Center) {
                NIcon(NextInIcons.Check, Color(0xFF171E23), 26.dp)
            }
            Box(Modifier.size(148.dp).background(c.primary, RoundedCornerShape(40.dp)), contentAlignment = Alignment.Center) {
                NIcon(icons[page], c.onPrimary, 76.dp)
            }
            Box(Modifier.align(Alignment.Center).offset(x = (-78).dp, y = 80.dp)
                .size(48.dp).background(c.surface, CircleShape), contentAlignment = Alignment.Center) {
                NIcon(NextInIcons.Chevron, c.primaryText, 24.dp)
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(titles[page], style = Headline.copy(fontSize = 38.sp, lineHeight = 44.sp), color = c.ink)
            Text(accents[page], style = Headline.copy(fontSize = 38.sp, lineHeight = 44.sp), color = c.accentText)
            Spacer(Modifier.height(8.dp))
            Text(descriptions[page], style = BodyL, color = c.muted)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            repeat(titles.size) { index ->
                Box(Modifier.width(if (index == page) 28.dp else 8.dp).height(8.dp)
                    .background(if (index == page) c.primary else c.inputBorder, CircleShape))
            }
        }
        PrimaryButton(if (page == titles.lastIndex) "Get started" else "Continue", {
            if (page == titles.lastIndex) onCustomerClick() else page++
        })
        if (page > 0) QuietButton("Back", c.muted, { page-- }, Modifier.fillMaxWidth())
        OutlineButton("Scan a QR code", onScanQr, Modifier.fillMaxWidth(), icon = NextInIcons.Qr)
        QuietButton("For businesses", c.primaryText, onStaffClick, Modifier.fillMaxWidth())
        ColourBlindRow(
            checked = colourBlind,
            onChange = onColourBlindChange,
            hint = "You can change this later in Profile.",
            showTile = false
        )
    }
}

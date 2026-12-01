package com.example.nextin.ui.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.ui.res.painterResource
import com.example.nextin.R
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nextin.ui.components.NIcon
import com.example.nextin.ui.components.OutlineButton
import com.example.nextin.ui.components.OverlineText
import com.example.nextin.ui.components.PrimaryButton
import com.example.nextin.ui.theme.BodyL
import com.example.nextin.ui.theme.Headline
import com.example.nextin.ui.theme.Label
import com.example.nextin.ui.theme.NextIn
import com.example.nextin.ui.theme.NextInIcons
import com.example.nextin.ui.theme.TitleL
import com.example.nextin.ui.theme.TitleText

@Composable
fun WelcomeScreen(onCustomerClick: () -> Unit, onStaffClick: () -> Unit, onScanQr: () -> Unit) {
    val c = NextIn.colors
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(c.background)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(if (c.dark) R.drawable.logo_dark else R.drawable.logo_light),
                contentDescription = null,
                modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text("NextIn", style = TitleL.copy(fontSize = 20.sp), color = c.ink, modifier = Modifier.weight(1f))
            Text(
                "For businesses",
                style = Label,
                color = c.ink,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(c.track)
                    .clickable(role = Role.Button, onClick = onStaffClick)
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            )
        }

        Box(Modifier.fillMaxWidth().height(300.dp)) {
            Box(
                Modifier
                    .padding(horizontal = 18.dp)
                    .padding(top = 26.dp)
                    .fillMaxWidth()
                    .height(190.dp)
                    .rotate(-4f)
                    .clip(RoundedCornerShape(28.dp))
                    .background(c.surface)
                    .border(1.dp, c.border, RoundedCornerShape(28.dp))
            )
            Column(
                modifier = Modifier
                    .padding(top = 40.dp)
                    .fillMaxWidth()
                    .shadow(20.dp, RoundedCornerShape(28.dp), ambientColor = c.primary, spotColor = c.primary)
                    .clip(RoundedCornerShape(28.dp))
                    .background(c.primary)
                    .padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { OverlineText("In queue", Color.White, dot = Color.White) }
                    Text("Olive & Ember", style = Label, color = Color.White)
                }
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
                    Row(Modifier.weight(1f), verticalAlignment = Alignment.Bottom) {
                        Text("3rd", style = Headline.copy(fontSize = 64.sp, lineHeight = 60.sp), color = Color.White)
                        Spacer(Modifier.width(6.dp))
                        Text("in queue", style = TitleText.copy(fontSize = 15.sp), color = Color.White, modifier = Modifier.padding(bottom = 8.dp))
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("12 min", style = TitleL, color = Color.White)
                        Text("Ready around 8:04 PM", style = Label, color = Color.White)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    repeat(6) { index ->
                        Box(
                            Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(3.dp))
                                .background(if (index < 4) Color.White else Color.White.copy(alpha = 0.3f))
                        )
                    }
                }
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 12.dp)
                    .shadow(12.dp, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
                    .background(c.surface)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    Modifier.size(32.dp).clip(RoundedCornerShape(10.dp)).background(c.success),
                    contentAlignment = Alignment.Center
                ) { NIcon(NextInIcons.Check, c.onSuccess, 18.dp) }
                Column {
                    Text("It's your turn", style = TitleText.copy(fontSize = 14.sp), color = c.ink)
                    Text("5 min to check in", style = Label.copy(fontSize = 12.sp), color = c.muted)
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Join the queue from anywhere", style = Headline.copy(fontSize = 38.sp, lineHeight = 42.sp), color = c.ink)
            Text("Save your spot and get notified when it's your turn.", style = BodyL, color = c.muted)
        }


        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            PrimaryButton("Get started", onCustomerClick)
            OutlineButton("Scan a QR code", onScanQr, Modifier.fillMaxWidth(), icon = NextInIcons.Qr)
        }
    }
}

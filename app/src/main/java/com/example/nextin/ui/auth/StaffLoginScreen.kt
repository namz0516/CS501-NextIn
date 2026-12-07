package com.example.nextin.ui.auth

import androidx.compose.ui.graphics.Color
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.nextin.ui.components.Banner
import com.example.nextin.ui.components.CircleButton
import com.example.nextin.ui.components.Field
import com.example.nextin.ui.components.NIcon
import com.example.nextin.ui.components.PrimaryButton
import com.example.nextin.ui.theme.BodyL
import com.example.nextin.ui.theme.Headline
import com.example.nextin.ui.theme.Label
import com.example.nextin.ui.theme.NextIn
import com.example.nextin.ui.theme.NextInIcons

@Composable
fun StaffLoginScreen(
    busy: Boolean,
    error: String?,
    onSignIn: (String, String) -> Unit,
    onBack: () -> Unit
) {
    val c = NextIn.colors
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }

    BackHandler { if (!busy) onBack() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        CircleButton(NextInIcons.Back, "Back", { if (!busy) onBack() })
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Box(
                Modifier.size(56.dp).clip(RoundedCornerShape(18.dp)).background(c.inverse),
                contentAlignment = Alignment.Center
            ) { NIcon(NextInIcons.Briefcase, c.onInverse, 26.dp) }
            Text("Staff sign in", style = Headline.copy(fontSize = 34.sp), color = c.ink)
            Text("Use the account assigned to your business.", style = BodyL, color = c.muted)
        }
        Field(
            value = email,
            onChange = { email = it },
            label = "Email",
            placeholder = "you@business.com",
            enabled = !busy,
            keyboard = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        Field(
            value = password,
            onChange = { password = it },
            label = "Password",
            enabled = !busy,
            keyboard = KeyboardOptions(keyboardType = KeyboardType.Password),
            transformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            trailing = {
                IconButton(onClick = { showPassword = !showPassword }) {
                    NIcon(NextInIcons.Eye, c.muted, 20.dp, if (showPassword) "Hide password" else "Show password")
                }
            }
        )
        if (error != null) Banner(error, c.dangerSoft, c.dangerText)
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            PrimaryButton(
                if (busy) "Signing in…" else "Sign in",
                { onSignIn(email, password) },
                enabled = !busy && email.isNotBlank() && password.isNotBlank()
            )
            Text(
                "Contact your manager if you need an account.",
                style = Label,
                color = c.muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

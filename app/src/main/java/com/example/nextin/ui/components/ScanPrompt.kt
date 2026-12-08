package com.example.nextin.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.nextin.ui.theme.Body
import com.example.nextin.ui.theme.NextIn
import com.example.nextin.ui.theme.NextInIcons
import com.example.nextin.ui.theme.TitleL
import com.example.nextin.ui.theme.TitleText

enum class ScanPrompt { INTRO, BLOCKED }

@Composable
fun ScanPromptDialog(
    prompt: ScanPrompt,
    onContinue: () -> Unit,
    onOpenSettings: () -> Unit,
    onDismiss: () -> Unit
) {
    val c = NextIn.colors
    val intro = prompt == ScanPrompt.INTRO
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = c.sheet,
        icon = { NIcon(NextInIcons.Qr, c.primaryText, 28.dp) },
        title = {
            Text(
                if (intro) "Scan a QR code" else "Camera access is off",
                style = TitleL,
                color = c.ink
            )
        },
        text = {
            Text(
                if (intro) {
                    "NextIn uses your camera to scan the QR code at a business. If you're asked, allow camera access.\n\n" +
                        "If you don't allow it, you can't scan QR codes, but you can still find the business in Discover and join from there."
                } else {
                    "Scanning needs camera access. In Settings, allow Camera for Google Play services, which runs the scanner.\n\n" +
                        "You can still find the business in Discover and join from there."
                },
                style = Body,
                color = c.muted
            )
        },
        confirmButton = {
            TextButton(onClick = if (intro) onContinue else onOpenSettings) {
                Text(if (intro) "Continue" else "Open Settings", style = TitleText, color = c.primaryText)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Not now", style = TitleText, color = c.muted) }
        }
    )
}

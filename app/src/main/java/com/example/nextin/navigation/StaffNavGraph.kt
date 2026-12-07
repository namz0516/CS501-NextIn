package com.example.nextin.navigation

import androidx.compose.ui.graphics.Color
import androidx.activity.compose.BackHandler
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.nextin.ui.auth.StaffAuthViewModel
import com.example.nextin.ui.auth.StaffLoginScreen
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.background
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import com.example.nextin.ui.components.PrimaryButton
import com.example.nextin.ui.components.QuietButton
import com.example.nextin.ui.components.tableName
import com.example.nextin.domain.queue.QueuePolicy
import com.example.nextin.ui.theme.Body
import com.example.nextin.ui.theme.NextIn
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.example.nextin.ui.queue.QueueViewModel
import com.example.nextin.ui.staff.StaffDashboardScreen

fun NavGraphBuilder.staffNavGraph(
    navController: NavHostController,
    queueViewModel: QueueViewModel,
    onMessage: (String) -> Unit
) {
    composable(Routes.STAFF) {
        val staffAuth: StaffAuthViewModel = viewModel()
        val businessId by staffAuth.businessId.collectAsStateWithLifecycle()
        val signingIn by staffAuth.busy.collectAsStateWithLifecycle()
        val loginError by staffAuth.error.collectAsStateWithLifecycle()
        val exitStaff: () -> Unit = {
            if (!queueViewModel.busy.value) {
                queueViewModel.stopStaff()
                staffAuth.signOut()
                navController.popBackStack()
            }
        }

        // Keep listener startup separate from destination cleanup.
        DisposableEffect(Unit) {
            onDispose { queueViewModel.stopStaff() }
        }
        val assignedBusiness = businessId
        LaunchedEffect(assignedBusiness) {
            if (assignedBusiness == null) queueViewModel.stopStaff()
            else queueViewModel.startStaff(assignedBusiness)
        }

        if (businessId == null) {
            StaffLoginScreen(
                busy = signingIn,
                error = loginError,
                onSignIn = { email, password -> staffAuth.signIn(email, password) },
                onBack = exitStaff
            )
            return@composable
        }
        BackHandler(onBack = exitStaff)
        val snapshot by queueViewModel.staffState.collectAsStateWithLifecycle()
        val now by queueViewModel.now.collectAsStateWithLifecycle()
        val busy by queueViewModel.busy.collectAsStateWithLifecycle()
        val error by queueViewModel.error.collectAsStateWithLifecycle()
        LaunchedEffect(Unit) { queueViewModel.clearError() }

        val staffReady by queueViewModel.staffReady.collectAsStateWithLifecycle()
        if (!staffReady) {
            val c = NextIn.colors
            Column(
                Modifier.fillMaxSize().background(Color.Transparent).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (error == null) CircularProgressIndicator(color = c.primary)
                Text("Connecting to your business…", style = Body, color = c.muted)
                error?.let { Text(it, style = Body, color = c.dangerText, textAlign = TextAlign.Center) }
                if (error != null) PrimaryButton("Try again", { businessId?.let { queueViewModel.startStaff(it) } }, Modifier.widthIn(max = 240.dp))
                QuietButton("Back", c.muted, exitStaff)
            }
            return@composable
        }

        StaffDashboardScreen(
            snapshot = snapshot.copy(
                businesses = snapshot.businesses.filter { it.id == businessId },
                entries = snapshot.entries.filter { it.businessId == businessId }
            ),
            error = error,
            busy = busy,
            nowMillis = now,
            onKeep = { id, entry -> queueViewModel.keepExpired(id, entry) },
            onSettings = { id, settings, done -> queueViewModel.updateSettings(id, settings, done) },
            onAddWalkIn = { id, name, size, done -> queueViewModel.addWalkIn(id, name, size, done) },
            onCall = { id, table, entry ->
                val business = snapshot.businesses.firstOrNull { it.id == id }
                val party = snapshot.entries.firstOrNull { it.id == entry }
                    ?: business?.let { QueuePolicy.suggest(it, snapshot.entries, table) }
                queueViewModel.callParty(id, table, entry) {
                    onMessage(
                        listOfNotNull(party?.name ?: "Party", "called", table?.let { "to ${tableName(it)}" }).joinToString(" ")
                    )
                }
            },
            onSeat = { id, entry ->
                val name = snapshot.entries.firstOrNull { it.id == entry }?.name ?: "Party"
                queueViewModel.seat(id, entry) { onMessage("$name seated") }
            },
            onRemove = { id, entry ->
                val name = snapshot.entries.firstOrNull { it.id == entry }?.name ?: "Party"
                queueViewModel.remove(id, entry) { onMessage("$name removed from the queue") }
            },
            onRelease = { id, table -> queueViewModel.releaseTable(id, table) },
            onQueueOpen = { id, open -> queueViewModel.setQueueOpen(id, open) },
            onClearError = { queueViewModel.clearError() },
            onBack = exitStaff
        )
    }
}
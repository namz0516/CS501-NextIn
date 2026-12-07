package com.example.nextin.navigation

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import com.example.nextin.data.places.RecentPlaces
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.nextin.data.model.QueueEntry
import com.example.nextin.data.model.QueueSnapshot
import com.example.nextin.data.model.QueueStatus
import com.example.nextin.domain.queue.QueuePolicy
import com.example.nextin.ui.components.Tab
import com.example.nextin.ui.customer.BusinessDetailsScreen
import com.example.nextin.ui.customer.CustomerHomeScreen
import com.example.nextin.ui.customer.JoinQueueScreen
import com.example.nextin.ui.customer.QueueStatusScreen
import com.example.nextin.ui.profile.ProfileScreen
import com.example.nextin.ui.queue.QueueViewModel
import com.example.nextin.ui.recommendations.NearbyRestaurantsScreen
import com.example.nextin.ui.theme.ThemeSettings

private fun positionOf(entry: QueueEntry?, snapshot: QueueSnapshot): Int? {
    if (entry == null) return null
    val waiting = snapshot.entries.filter {
        it.businessId == entry.businessId && it.status == QueueStatus.WAITING
    }.sortedWith(compareBy<QueueEntry> { it.joinedAtMillis }.thenBy { it.id })
    val index = waiting.indexOfFirst { it.id == entry.id }
    return if (index >= 0) index + 1 else null
}

fun NavGraphBuilder.customerNavGraph(
    navController: NavHostController,
    queueViewModel: QueueViewModel,
    onScanQr: () -> Unit,
    onMessage: (String) -> Unit
) {
    fun openMyQueue() {
        navController.openTab(Tab.QUEUE)
    }

    fun profileName(snapshot: QueueSnapshot): String =
        (queueViewModel.currentEntry(snapshot) ?: queueViewModel.history(snapshot).firstOrNull())?.name.orEmpty()

    composable(Routes.CUSTOMER) { homeEntry ->
        val context = LocalContext.current
        val recent = remember(context) { RecentPlaces(context) }
        val recentIds by recent.ids.collectAsStateWithLifecycle(initialValue = emptyList())
        val scope = rememberCoroutineScope()
        val connected by queueViewModel.connected.collectAsStateWithLifecycle()
        val snapshot by queueViewModel.state.collectAsStateWithLifecycle()
        val active = queueViewModel.activeEntry(snapshot)
        val activeBusiness = snapshot.businesses.firstOrNull { it.id == active?.businessId }

        CustomerHomeScreen(
            connected = connected,
            businesses = snapshot.businesses,
            recentIds = recentIds,
            onClearRecent = { scope.launch { recent.clear() } },
            onExplore = { navController.openTab(Tab.NEARBY) },
            onSearch = { query ->
                homeEntry.savedStateHandle["discover_search"] = query
                navController.openTab(Tab.NEARBY)
            },
            entries = snapshot.entries,
            activeEntry = active,
            activePosition = positionOf(active, snapshot),
            activeWaitMinutes = if (active != null && activeBusiness != null && active.status == QueueStatus.WAITING) {
                QueuePolicy.estimatedWaitMinutes(activeBusiness, snapshot.entries, active.partySize, active.id)
            } else null,
            onBusinessClick = { id -> navController.navigate(Routes.businessDetails(id)) },
            onMyQueue = { openMyQueue() },
            onScanQr = onScanQr,
            onProfile = { navController.openTab(Tab.PROFILE) },
            profileInitial = profileName(snapshot).trim().take(1).uppercase().ifBlank { "G" }
        )
    }

    composable(Routes.NEARBY) { nearbyEntry ->
        val home = remember(nearbyEntry) { runCatching { navController.getBackStackEntry(Routes.CUSTOMER) }.getOrNull() }
        val initialQuery = remember { home?.savedStateHandle?.get<String>("discover_search") }
        LaunchedEffect(initialQuery) { if (initialQuery != null) home?.savedStateHandle?.remove<String>("discover_search") }
        val busy by queueViewModel.busy.collectAsStateWithLifecycle()
        val error by queueViewModel.error.collectAsStateWithLifecycle()
        NearbyRestaurantsScreen(
            initialQuery = initialQuery,
            queueBusy = busy,
            queueError = error,
            onDemoQueue = { restaurant ->
                queueViewModel.registerDemoRestaurant(restaurant) { id ->
                    navController.navigate(Routes.businessDetails(id))
                }
            }
        )
    }

    composable(
        route = Routes.BUSINESS_DETAILS,
        arguments = listOf(navArgument("businessId") { type = NavType.StringType })
    ) { backStackEntry ->
        val snapshot by queueViewModel.state.collectAsStateWithLifecycle()
        val id = backStackEntry.arguments?.getString("businessId")
        val business = snapshot.businesses.firstOrNull { it.id == id }

        val context = LocalContext.current
        val recent = remember(context) { RecentPlaces(context) }
        LaunchedEffect(business?.id) { business?.id?.let { recent.record(it) } }

        BusinessDetailsScreen(
            business = business,
            estimatedWaitMinutes = business?.let {
                QueuePolicy.estimatedWaitMinutes(it, snapshot.entries, 1)
            },
            waitingCount = snapshot.entries.count { it.businessId == id && it.status == QueueStatus.WAITING },
            onJoin = {
                business?.let { navController.navigate(Routes.joinQueue(it.id)) }
            },
            onBack = { navController.popBackStack() }
        )
    }

    composable(
        route = Routes.JOIN_QUEUE,
        arguments = listOf(navArgument("businessId") { type = NavType.StringType })
    ) { backStackEntry ->
        val busy by queueViewModel.busy.collectAsStateWithLifecycle()
        val snapshot by queueViewModel.state.collectAsStateWithLifecycle()
        val error by queueViewModel.error.collectAsStateWithLifecycle()
        val id = backStackEntry.arguments?.getString("businessId")
        val business = snapshot.businesses.firstOrNull { it.id == id }

        LaunchedEffect(id) { queueViewModel.clearError() }

        val haptics = LocalHapticFeedback.current
        JoinQueueScreen(
            business = business,
            estimatedWaitMinutes = business?.let { QueuePolicy.estimatedWaitMinutes(it, snapshot.entries, 1) },
            waitingCount = snapshot.entries.count { it.businessId == id && it.status == QueueStatus.WAITING },
            savedName = profileName(snapshot),
            hasActiveEntry = queueViewModel.activeEntry(snapshot) != null,
            busy = busy,
            error = error,
            onJoin = { name, size ->
                queueViewModel.join(id.orEmpty(), name, size) {
                    haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                    onMessage("You joined the queue at ${business?.name.orEmpty()}")
                    openMyQueue()
                }
            },
            onMyQueue = { openMyQueue() },
            onBack = { navController.popBackStack() }
        )
    }

    composable(Routes.MY_QUEUE) {
        val busy by queueViewModel.busy.collectAsStateWithLifecycle()
        val now by queueViewModel.now.collectAsStateWithLifecycle()
        val connected by queueViewModel.connected.collectAsStateWithLifecycle()
        val snapshot by queueViewModel.state.collectAsStateWithLifecycle()
        val error by queueViewModel.error.collectAsStateWithLifecycle()
        val entry = queueViewModel.currentEntry(snapshot)
        val business = snapshot.businesses.firstOrNull { it.id == entry?.businessId }

        LaunchedEffect(Unit) { queueViewModel.clearError() }

        QueueStatusScreen(
            business = business,
            entry = entry,
            position = positionOf(entry, snapshot),
            busy = busy,
            nowMillis = now,
            connected = connected,
            onConfirm = {
                entry?.let { queueViewModel.confirmArrival(it.id) { onMessage("Checked in. The staff can see you're here.") } }
            },
            estimatedWaitMinutes = if (business != null && entry?.status == QueueStatus.WAITING) {
                QueuePolicy.estimatedWaitMinutes(business, snapshot.entries, entry.partySize, entry.id)
            } else null,
            error = error,
            onLeave = {
                entry?.let { queueViewModel.leave(it.id) { onMessage("You left the queue at ${business?.name.orEmpty()}") } }
            },
            onBrowse = { navController.openTab(Tab.DISCOVER) },
            onJoinAgain = { businessId -> navController.navigate(Routes.joinQueue(businessId)) },
            onScanQr = onScanQr
        )
    }

    composable(Routes.PROFILE) {
        val snapshot by queueViewModel.state.collectAsStateWithLifecycle()
        val themeSettings = ThemeSettings.get(LocalContext.current)
        val themeMode by themeSettings.mode.collectAsStateWithLifecycle()
        val colourBlind by themeSettings.colourBlind.collectAsStateWithLifecycle()
        ProfileScreen(
            name = profileName(snapshot),
            history = queueViewModel.history(snapshot),
            businesses = snapshot.businesses,
            inQueue = queueViewModel.activeEntry(snapshot) != null,
            themeMode = themeMode,
            onThemeChange = { themeSettings.set(it) },
            colourBlind = colourBlind,
            onColourBlindChange = { themeSettings.setColourBlind(it) },
            onJoinAgain = { businessId -> navController.navigate(Routes.joinQueue(businessId)) },
            onStaff = { navController.navigate(Routes.STAFF) }
        )
    }
}

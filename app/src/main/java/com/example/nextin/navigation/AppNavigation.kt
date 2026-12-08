package com.example.nextin.navigation

import androidx.compose.ui.graphics.Color
import android.net.Uri
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.core.content.edit
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.foundation.shape.RoundedCornerShape
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.nextin.notifications.AlertPreferences
import com.example.nextin.notifications.QueueNotifier
import com.example.nextin.ui.components.BottomBar
import com.example.nextin.ui.components.PrimaryButton
import com.example.nextin.ui.components.Tab
import com.example.nextin.ui.queue.QueueViewModel
import com.example.nextin.ui.theme.Body
import com.example.nextin.ui.theme.NextIn
import com.example.nextin.ui.theme.ThemeSettings
import com.example.nextin.ui.welcome.PermissionScreen
import com.example.nextin.ui.welcome.WelcomeScreen

object Routes {
    const val WELCOME = "welcome"
    const val PERMISSION = "permission"
    const val CUSTOMER = "customer"
    const val STAFF = "staff"

    const val BUSINESS_DETAILS = "business/{businessId}"
    const val JOIN_QUEUE = "business/{businessId}/join"
    const val MY_QUEUE = "my_queue"
    const val NEARBY = "nearby_restaurants"
    const val PROFILE = "profile"

    fun joinQueue(businessId: String): String {
        return "business/${Uri.encode(businessId)}/join"
    }

    fun businessDetails(businessId: String): String {
        return "business/${Uri.encode(businessId)}"
    }
}

fun NavHostController.openTab(tab: Tab) {
    val hasDiscover = runCatching { getBackStackEntry(Routes.CUSTOMER) }.isSuccess
    if (tab == Tab.DISCOVER) {
        if (!hasDiscover || !popBackStack(Routes.CUSTOMER, false)) {
            navigate(Routes.CUSTOMER) {
                popUpTo(graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
        return
    }
    if (!hasDiscover) {
        navigate(Routes.CUSTOMER) {
            popUpTo(graph.id) { inclusive = true }
            launchSingleTop = true
        }
    }
    val route = when (tab) {
        Tab.NEARBY -> Routes.NEARBY
        Tab.QUEUE -> Routes.MY_QUEUE
        else -> Routes.PROFILE
    }
    navigate(route) {
        popUpTo(Routes.CUSTOMER) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun AppNavigation(
    queueViewModel: QueueViewModel = viewModel(),
    openMyQueue: Boolean = false,
    onMyQueueOpened: () -> Unit = {},
    pendingJoinBusinessId: String? = null,
    onJoinLinkHandled: () -> Unit = {},
    onScanQr: () -> Unit = {}
) {
    val ready by queueViewModel.ready.collectAsStateWithLifecycle()
    val loading by queueViewModel.loading.collectAsStateWithLifecycle()
    val error by queueViewModel.error.collectAsStateWithLifecycle()
    val c = NextIn.colors
    val context = LocalContext.current
    val themeSettings = remember { ThemeSettings.get(context) }
    val colourBlind by themeSettings.colourBlind.collectAsStateWithLifecycle()

    if (!ready) {
        Column(
            Modifier.fillMaxSize().background(Color.Transparent).padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (loading) {
                CircularProgressIndicator(color = c.primary)
                Text("Loading your queues…", style = Body, color = c.muted)
            } else {
                Text(error ?: "Queues could not be loaded.", style = Body, color = c.ink, textAlign = TextAlign.Center)
                PrimaryButton("Try again", { queueViewModel.initialize() }, Modifier.widthIn(max = 240.dp))
            }
        }
        return
    }

    val navController = rememberNavController()
    val appState = remember { context.getSharedPreferences("app_state", android.content.Context.MODE_PRIVATE) }
    val startRoute = remember {
        val current = queueViewModel.state.value
        val returning = appState.getBoolean("onboarded", false) ||
                queueViewModel.activeEntry(current) != null ||
                queueViewModel.history(current).isNotEmpty()
        if (returning) Routes.CUSTOMER else Routes.WELCOME
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val showMessage: (String) -> Unit = { message ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(message)
        }
    }
    val backStack by navController.currentBackStackEntryAsState()
    val snapshot by queueViewModel.state.collectAsStateWithLifecycle()
    val inQueue = queueViewModel.activeEntry(snapshot) != null
    val currentTab = when (backStack?.destination?.route) {
        Routes.CUSTOMER -> Tab.DISCOVER
        Routes.NEARBY -> Tab.NEARBY
        Routes.MY_QUEUE -> Tab.QUEUE
        Routes.PROFILE -> Tab.PROFILE
        else -> null
    }

    LaunchedEffect(openMyQueue, pendingJoinBusinessId, ready) {
        if (openMyQueue) {
            if (navController.currentDestination?.route != Routes.MY_QUEUE) {
                navController.navigate(Routes.CUSTOMER) {
                    popUpTo(Routes.WELCOME)
                    launchSingleTop = true
                }
                navController.navigate(Routes.MY_QUEUE) {
                    popUpTo(Routes.CUSTOMER)
                    launchSingleTop = true
                }
            }
            onMyQueueOpened()
        } else if (ready && pendingJoinBusinessId != null) {
            val known = queueViewModel.state.value.businesses.any {
                it.id == pendingJoinBusinessId
            }
            if (known) {
                navController.navigate(Routes.joinQueue(pendingJoinBusinessId)) {
                    launchSingleTop = true
                }
            } else {
                snackbarHostState.showSnackbar("This business is not available in NextIn.")
            }
            onJoinLinkHandled()
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Transparent)) {
        NavHost(
            navController = navController,
            startDestination = startRoute,
            enterTransition = { fadeIn(tween(220)) + slideInHorizontally(tween(260)) { it / 10 } },
            exitTransition = { fadeOut(tween(160)) },
            popEnterTransition = { fadeIn(tween(220)) },
            popExitTransition = { fadeOut(tween(160)) + slideOutHorizontally(tween(260)) { it / 10 } }
        ) {
            composable(Routes.WELCOME) {
                WelcomeScreen(
                    onCustomerClick = {
                        appState.edit { putBoolean("onboarded", true) }
                        val preferences = AlertPreferences(context)
                        val ask = QueueNotifier.needsRuntimePermission() &&
                                !QueueNotifier.permissionGranted(context) &&
                                !preferences.permissionAsked()
                        if (ask) {
                            navController.navigate(Routes.PERMISSION)
                        } else {
                            navController.navigate(Routes.CUSTOMER) {
                                popUpTo(Routes.WELCOME) { inclusive = true }
                            }
                        }
                    },
                    onStaffClick = { navController.navigate(Routes.STAFF) },
                    onScanQr = onScanQr,
                    colourBlind = colourBlind,
                    onColourBlindChange = { themeSettings.setColourBlind(it) }
                )
            }

            composable(Routes.PERMISSION) {
                PermissionScreen(
                    onDone = {
                        navController.navigate(Routes.CUSTOMER) {
                            popUpTo(Routes.WELCOME) { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            customerNavGraph(
                navController = navController,
                queueViewModel = queueViewModel,
                onScanQr = onScanQr,
                onMessage = showMessage
            )

            staffNavGraph(navController, queueViewModel, showMessage)
        }

        if (currentTab != null) {
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .windowInsetsTopHeight(WindowInsets.statusBars)
                    .background(c.background.copy(alpha = 0.94f))
            )
            BottomBar(
                selected = currentTab,
                inQueue = inQueue,
                onSelect = { navController.openTab(it) },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = if (currentTab != null) 88.dp else 12.dp)
        ) { data ->
            Snackbar(
                snackbarData = data,
                shape = RoundedCornerShape(16.dp),
                containerColor = c.inverse,
                contentColor = c.onInverse
            )
        }
    }
}

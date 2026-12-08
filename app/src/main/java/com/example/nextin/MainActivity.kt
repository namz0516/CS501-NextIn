package com.example.nextin

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.graphics.Color
import androidx.compose.material3.Surface
import com.example.nextin.ui.theme.NextIn
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.core.content.edit
import com.example.nextin.navigation.AppNavigation
import com.example.nextin.notifications.QueueNotifier
import com.example.nextin.ui.components.ScanPrompt
import com.example.nextin.ui.components.ScanPromptDialog
import com.example.nextin.ui.theme.NextInTheme
import com.example.nextin.ui.theme.ThemeSettings
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.google.android.libraries.places.api.Places
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions

class MainActivity : ComponentActivity() {

    private val openMyQueue = mutableStateOf(false)
    private val pendingJoinBusiness = mutableStateOf<String?>(null)
    private val scanPrompt = mutableStateOf<ScanPrompt?>(null)
    private val scanPrefs by lazy { getSharedPreferences("qr_scan", Context.MODE_PRIVATE) }

    private fun scannerCameraAllowed(): Boolean =
        packageManager.checkPermission(Manifest.permission.CAMERA, PLAY_SERVICES) == PackageManager.PERMISSION_GRANTED

    private fun requestQrScan() {
        when {
            !scanPrefs.getBoolean(KEY_INTRO_SEEN, false) -> scanPrompt.value = ScanPrompt.INTRO
            scanPrefs.getBoolean(KEY_SCANNED_BEFORE, false) && !scannerCameraAllowed() -> scanPrompt.value = ScanPrompt.BLOCKED
            else -> scanQueueQr()
        }
    }

    private fun openScannerSettings() {
        try {
            startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", PLAY_SERVICES, null)))
        } catch (_: Exception) {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        }
    }

    // Link that opens the app
    private fun receiveJoinLink(intent: Intent?) {
        val uri = intent?.data ?: return
        if (uri.scheme == "nextin" &&
            uri.host == "join" &&
            uri.pathSegments.size == 1) {
            pendingJoinBusiness.value = uri.pathSegments.first()
        }
    }

    // Handle notification navigation
    private fun readOpenMyQueue(intent: Intent?) {
        if (intent?.getBooleanExtra(
                QueueNotifier.EXTRA_OPEN_MY_QUEUE, false
            ) == true) {
            openMyQueue.value = true
            intent.removeExtra(QueueNotifier.EXTRA_OPEN_MY_QUEUE)
        }
    }

    // Handle links and notifications when the app is already running
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        receiveJoinLink(intent)
        readOpenMyQueue(intent)
    }

    // Open QR scanner
    private fun scanQueueQr() {
        val options = GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .enableAutoZoom()
            .build()

        scanPrefs.edit { putBoolean(KEY_SCANNED_BEFORE, true) }
        GmsBarcodeScanning.getClient(this, options).startScan()
            .addOnSuccessListener { barcode ->
                val uri = barcode.rawValue?.let(android.net.Uri::parse)

                if (uri?.scheme == "nextin" &&
                    uri.host == "join" &&
                    uri.pathSegments.size == 1) {
                    pendingJoinBusiness.value = uri.pathSegments.first()
                } else {
                    Toast.makeText(
                        this,
                        "This QR code is not a supported NextIn queue.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
            .addOnCanceledListener {
                if (!scannerCameraAllowed()) scanPrompt.value = ScanPrompt.BLOCKED
            }
            .addOnFailureListener {
                if (!scannerCameraAllowed()) {
                    scanPrompt.value = ScanPrompt.BLOCKED
                } else {
                    Toast.makeText(this, "Couldn't scan the QR code. Please try again.", Toast.LENGTH_LONG).show()
                }
            }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        receiveJoinLink(intent)

        if (savedInstanceState == null) {
            readOpenMyQueue(intent)
        }

        // Initialize Google Places SDK
        if (BuildConfig.PLACES_API_KEY.isNotBlank() &&
            !Places.isInitialized()) {
            Places.initializeWithNewPlacesApiEnabled(
                applicationContext,
                BuildConfig.PLACES_API_KEY
            )
        }

        val themeSettings = ThemeSettings.get(this)
        setContent {
            val themeMode by themeSettings.mode.collectAsState()
            val colourBlind by themeSettings.colourBlind.collectAsState()
            NextInTheme(themeMode, colourBlind) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(if (NextIn.colors.dark) R.drawable.mesh_dark else R.drawable.mesh_light),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )
                    Surface(modifier = Modifier.fillMaxSize(), color = Color.Transparent) {
                    AppNavigation(
                        openMyQueue = openMyQueue.value,
                        onMyQueueOpened = { openMyQueue.value = false },
                        pendingJoinBusinessId = pendingJoinBusiness.value,
                        onJoinLinkHandled = { pendingJoinBusiness.value = null },
                        onScanQr = { requestQrScan() }
                    )
                    }
                    scanPrompt.value?.let { prompt ->
                        ScanPromptDialog(
                            prompt = prompt,
                            onContinue = {
                                scanPrefs.edit { putBoolean(KEY_INTRO_SEEN, true) }
                                scanPrompt.value = null
                                scanQueueQr()
                            },
                            onOpenSettings = {
                                scanPrompt.value = null
                                openScannerSettings()
                            },
                            onDismiss = { scanPrompt.value = null }
                        )
                    }
                }
            }
        }
    }

    private companion object {
        const val PLAY_SERVICES = "com.google.android.gms"
        const val KEY_INTRO_SEEN = "intro_seen"
        const val KEY_SCANNED_BEFORE = "scanned_before"
    }
}

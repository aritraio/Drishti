package dev.drishti.app

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.drishti.app.camera.RearCameraController
import dev.drishti.app.session.CameraPermissionPort
import dev.drishti.app.session.DetectorPort
import dev.drishti.app.session.Screen
import dev.drishti.app.session.SessionCoordinator
import dev.drishti.app.session.SpeechPort
import dev.drishti.app.speech.AndroidSpeechBridge
import dev.drishti.app.speech.SpeechCoordinator
import dev.drishti.app.ui.DrishtiApp
import dev.drishti.app.ui.DrishtiTheme

class MainActivity : ComponentActivity() {

    private lateinit var speechCoordinator: SpeechCoordinator
    private lateinit var sessionCoordinator: SessionCoordinator
    private lateinit var cameraController: RearCameraController
    private var hasStoppedOnce = false

    private val cameraPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        sessionCoordinator.onCameraPermissionResult(granted)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val uiFlags = getSharedPreferences(PREFS_UI_FLAGS, Context.MODE_PRIVATE)
        val bridge = AndroidSpeechBridge(
            context = this,
            onAudioFocusLost = { sessionCoordinator.onAudioFocusLost() },
        )
        speechCoordinator = SpeechCoordinator(
            engine = bridge,
            audioFocus = bridge,
            scheduler = bridge,
            onEvent = { event -> sessionCoordinator.handleSpeechEvent(event) },
        )
        cameraController = RearCameraController(
            context = this,
            lifecycleOwner = this,
            onDetectorReady = { modelName -> sessionCoordinator.onDetectorReady(modelName) },
            onDetectorError = { message -> sessionCoordinator.onDetectorError(message) },
            onFindDiagnostic = { snapshot -> sessionCoordinator.onFindDiagnostic(snapshot) },
            onCameraError = { cameraSessionId, message ->
                sessionCoordinator.onCameraError(cameraSessionId, message)
            },
        )
        sessionCoordinator = SessionCoordinator(
            speech = object : SpeechPort {
                override fun recheckVoice() = speechCoordinator.recheckVoice()
                override fun speak(generation: Long, text: String) = speechCoordinator.speak(generation, text)
                override fun stop() = speechCoordinator.stop()
            },
            cameraPermission = object : CameraPermissionPort {
                override fun isGranted(): Boolean {
                    return ContextCompat.checkSelfPermission(
                        this@MainActivity,
                        Manifest.permission.CAMERA,
                    ) == PackageManager.PERMISSION_GRANTED
                }

                override fun shouldShowRationale(): Boolean {
                    return ActivityCompat.shouldShowRequestPermissionRationale(
                        this@MainActivity,
                        Manifest.permission.CAMERA,
                    )
                }

                override fun hasAskedBefore(): Boolean {
                    return uiFlags.getBoolean(KEY_ASKED_CAMERA, false)
                }

                override fun markAsked() {
                    uiFlags.edit().putBoolean(KEY_ASKED_CAMERA, true).apply()
                }

                override fun launchSystemPrompt() {
                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                }
            },
            detector = object : DetectorPort {
                override fun retryDetectorInit() = cameraController.warmupDetector()
            },
        )
        speechCoordinator.initialize()
        cameraController.warmupDetector()

        setContent {
            val state by sessionCoordinator.state.collectAsStateWithLifecycle()
            val surfaceRequest by cameraController.surfaceRequest.collectAsStateWithLifecycle()

            LaunchedEffect(state.cameraBindMode, state.cameraSessionId) {
                cameraController.applyBinding(state.cameraBindMode, state.cameraSessionId)
            }

            BackHandler(enabled = state.screen != Screen.IDLE) {
                sessionCoordinator.backToHome()
            }

            DrishtiTheme {
                DrishtiApp(
                    state = state,
                    surfaceRequest = surfaceRequest,
                    onEnterFind = sessionCoordinator::enterFind,
                    onEnterRead = sessionCoordinator::enterRead,
                    onStartFindDetectorCheck = sessionCoordinator::startFindDetectorCheck,
                    onAnnounceCurrentMatch = sessionCoordinator::announceCurrentMatch,
                    onStartSimulatedRead = sessionCoordinator::startSimulatedRead,
                    onRetryCameraPermission = sessionCoordinator::retryCameraPermission,
                    onOpenAppSettings = ::openAppSettings,
                    onRetryCameraBind = sessionCoordinator::retryCameraBind,
                    onRetryDetectorInit = sessionCoordinator::retryDetectorInit,
                    onRepeat = sessionCoordinator::repeat,
                    onStop = sessionCoordinator::stop,
                    onBackToHome = sessionCoordinator::backToHome,
                    onRetryVoiceCheck = sessionCoordinator::retryVoiceCheck,
                    onOpenTtsSettings = ::openTtsSettings,
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        if (hasStoppedOnce) {
            sessionCoordinator.onResumeChecks()
        }
    }

    override fun onStop() {
        hasStoppedOnce = true
        cameraController.unbind()
        sessionCoordinator.onBackground()
        super.onStop()
    }

    override fun onDestroy() {
        cameraController.release()
        speechCoordinator.release()
        super.onDestroy()
    }

    private fun openTtsSettings() {
        val ttsIntent = Intent("com.android.settings.TTS_SETTINGS")
        try {
            startActivity(ttsIntent)
        } catch (_: ActivityNotFoundException) {
            openFallbackSettings()
        }
    }

    private fun openAppSettings() {
        val appIntent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", packageName, null),
        )
        try {
            startActivity(appIntent)
        } catch (_: ActivityNotFoundException) {
            openFallbackSettings()
        }
    }

    private fun openFallbackSettings() {
        try {
            startActivity(Intent(Settings.ACTION_SETTINGS))
        } catch (_: ActivityNotFoundException) {
            // Keep user on screen with Retry guidance if no Settings activity resolves.
        }
    }

    companion object {
        private const val PREFS_UI_FLAGS = "drishti_ui_flags"
        private const val KEY_ASKED_CAMERA = "has_asked_camera_permission"
    }
}

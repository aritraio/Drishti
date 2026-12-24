package dev.drishti.app

import android.content.ActivityNotFoundException
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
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
    private var hasStoppedOnce = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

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
        sessionCoordinator = SessionCoordinator(
            speech = object : SpeechPort {
                override fun recheckVoice() = speechCoordinator.recheckVoice()
                override fun speak(generation: Long, text: String) = speechCoordinator.speak(generation, text)
                override fun stop() = speechCoordinator.stop()
            }
        )
        speechCoordinator.initialize()

        setContent {
            val state by sessionCoordinator.state.collectAsStateWithLifecycle()

            BackHandler(enabled = state.screen != Screen.IDLE) {
                sessionCoordinator.backToHome()
            }

            DrishtiTheme {
                DrishtiApp(
                    state = state,
                    onEnterFind = sessionCoordinator::enterFind,
                    onEnterRead = sessionCoordinator::enterRead,
                    onStartSimulatedFind = sessionCoordinator::startSimulatedFind,
                    onStartSimulatedRead = sessionCoordinator::startSimulatedRead,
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
            sessionCoordinator.onResumeVoiceCheck()
        }
    }

    override fun onStop() {
        hasStoppedOnce = true
        sessionCoordinator.onBackground()
        super.onStop()
    }

    override fun onDestroy() {
        speechCoordinator.release()
        super.onDestroy()
    }

    private fun openTtsSettings() {
        val ttsIntent = Intent("com.android.settings.TTS_SETTINGS")
        try {
            startActivity(ttsIntent)
        } catch (_: ActivityNotFoundException) {
            try {
                startActivity(Intent(Settings.ACTION_SETTINGS))
            } catch (_: ActivityNotFoundException) {
                // Keep user on Home with Retry guidance if no Settings activity resolves.
            }
        }
    }
}

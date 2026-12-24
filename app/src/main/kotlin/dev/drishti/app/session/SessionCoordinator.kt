package dev.drishti.app.session

import dev.drishti.app.speech.SpeechEvent
import dev.drishti.app.speech.SpeechFailure
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Minimal speech port so SessionCoordinator stays pure Kotlin and testable without Android. */
interface SpeechPort {
    fun recheckVoice()
    fun speak(generation: Long, text: String)
    fun stop()
}

/**
 * Single owner of mode, generation counter, replay validity, and Stop / Back transitions for M0.
 *
 * Key invariants (CTRL-1, D15, D18, SYS-1):
 * - Generation increments before cancelling speech so synchronous or delayed callbacks are ignored.
 * - Stop immediately silences app speech, clears replay, and stays in safe mode idle:
 *   `SELECTING` (Find) or `READY` (Read).
 * - Back to Home and backgrounding clear volatile state and return `IDLE`.
 * - Tasks stay disabled until an installed offline English voice is confirmed.
 */
class SessionCoordinator(
    private val speech: SpeechPort,
) {
    private val mutableState = MutableStateFlow(SessionUiState())
    val state: StateFlow<SessionUiState> = mutableState.asStateFlow()

    private var activeReplayText: String? = null

    fun enterFind() {
        if (!mutableState.value.tasksEnabled) return
        val nextGen = nextGeneration()
        speech.stop()
        activeReplayText = null
        mutableState.value = mutableState.value.copy(
            screen = Screen.SELECTING,
            playbackPhase = PlaybackPhase.NONE,
            canRepeat = false,
            statusMessage = "Simulated Find preview. No detector items are enabled until Week 3 label checks.",
            errorMessage = null,
            generation = nextGen,
        )
    }

    fun enterRead() {
        if (!mutableState.value.tasksEnabled) return
        val nextGen = nextGeneration()
        speech.stop()
        activeReplayText = null
        mutableState.value = mutableState.value.copy(
            screen = Screen.READY,
            playbackPhase = PlaybackPhase.NONE,
            canRepeat = false,
            statusMessage = "Simulated Read preview. Press Play simulated sentence to test offline speech and Stop.",
            errorMessage = null,
            generation = nextGen,
        )
    }

    fun startSimulatedFind() {
        val current = mutableState.value
        if (!current.tasksEnabled) return
        if (current.screen != Screen.SELECTING) return

        val nextGen = nextGeneration()
        activeReplayText = SimulatedSamples.FIND_SENTENCE
        mutableState.value = current.copy(
            screen = Screen.FINDING,
            playbackPhase = PlaybackPhase.WAITING_QUIET_DELAY,
            canRepeat = true,
            statusMessage = "Starting simulated Find sentence.",
            errorMessage = null,
            generation = nextGen,
        )
        speech.speak(nextGen, SimulatedSamples.FIND_SENTENCE)
    }

    fun startSimulatedRead() {
        val current = mutableState.value
        if (!current.tasksEnabled) return
        if (current.screen != Screen.READY && current.screen != Screen.FINISHED) return

        val nextGen = nextGeneration()
        activeReplayText = SimulatedSamples.READ_SENTENCE
        mutableState.value = current.copy(
            screen = Screen.READING,
            playbackPhase = PlaybackPhase.WAITING_QUIET_DELAY,
            canRepeat = true,
            statusMessage = "Starting simulated Read sentence.",
            errorMessage = null,
            generation = nextGen,
        )
        speech.speak(nextGen, SimulatedSamples.READ_SENTENCE)
    }

    fun repeat() {
        val current = mutableState.value
        val replayText = activeReplayText ?: return
        if (!current.tasksEnabled || !current.canRepeat) return
        val nextScreen = when (current.screen) {
            Screen.FINDING -> Screen.FINDING
            Screen.READING, Screen.FINISHED -> Screen.READING
            else -> return
        }

        val nextGen = nextGeneration()
        mutableState.value = current.copy(
            screen = nextScreen,
            playbackPhase = PlaybackPhase.WAITING_QUIET_DELAY,
            statusMessage = if (nextScreen == Screen.FINDING) {
                "Repeating simulated Find sentence."
            } else {
                "Repeating simulated Read sentence."
            },
            errorMessage = null,
            generation = nextGen,
        )
        speech.speak(nextGen, replayText)
    }

    fun stop() {
        val current = mutableState.value
        val nextGen = nextGeneration()
        activeReplayText = null

        val targetScreen = when (current.screen) {
            Screen.FINDING, Screen.SELECTING -> Screen.SELECTING
            Screen.READING, Screen.FINISHED, Screen.READY -> Screen.READY
            Screen.IDLE -> Screen.IDLE
        }
        val status = when (targetScreen) {
            Screen.SELECTING -> "Stopped. Back in Find item check. Replay cleared."
            Screen.READY -> "Stopped. Ready to play the simulated sentence again. Replay cleared."
            else -> current.statusMessage
        }

        // Publish invalidated generation before stopping speech so synchronous callbacks are ignored.
        mutableState.value = current.copy(
            screen = targetScreen,
            playbackPhase = PlaybackPhase.NONE,
            canRepeat = false,
            statusMessage = status,
            errorMessage = null,
            generation = nextGen,
        )
        speech.stop()
    }

    fun backToHome() {
        val current = mutableState.value
        val nextGen = nextGeneration()
        activeReplayText = null
        mutableState.value = current.copy(
            screen = Screen.IDLE,
            playbackPhase = PlaybackPhase.NONE,
            canRepeat = false,
            statusMessage = homeStatusFor(current.voiceAvailability, current.selectedVoiceTag),
            errorMessage = if (current.voiceAvailability == VoiceAvailability.READY) null else current.errorMessage,
            generation = nextGen,
        )
        speech.stop()
    }

    fun onBackground() {
        if (mutableState.value.screen != Screen.IDLE || mutableState.value.isPlaybackActive || activeReplayText != null) {
            backToHome()
        } else {
            speech.stop()
        }
    }

    fun onResumeVoiceCheck() {
        // Recheck installed voice availability without auto-starting any task or speech.
        speech.recheckVoice()
    }

    fun onAudioFocusLost() {
        if (mutableState.value.isPlaybackActive) {
            stop()
            val current = mutableState.value
            mutableState.value = current.copy(
                statusMessage = "Stopped because another app or alert took audio focus.",
            )
        }
    }

    fun retryVoiceCheck() {
        val current = mutableState.value
        val nextGen = nextGeneration()
        activeReplayText = null
        mutableState.value = current.copy(
            screen = Screen.IDLE,
            voiceAvailability = VoiceAvailability.CHECKING,
            playbackPhase = PlaybackPhase.NONE,
            canRepeat = false,
            statusMessage = "Checking installed offline English voice.",
            errorMessage = null,
            generation = nextGen,
        )
        speech.stop()
        speech.recheckVoice()
    }

    fun handleSpeechEvent(event: SpeechEvent) {
        val current = mutableState.value
        when (event) {
            is SpeechEvent.Ready -> {
                mutableState.value = current.copy(
                    voiceAvailability = VoiceAvailability.READY,
                    selectedVoiceTag = event.voiceTag,
                    selectedEnginePackage = event.enginePackage,
                    statusMessage = if (current.screen == Screen.IDLE) {
                        homeStatusFor(VoiceAvailability.READY, event.voiceTag)
                    } else {
                        current.statusMessage
                    },
                    errorMessage = if (current.screen == Screen.IDLE) null else current.errorMessage,
                )
            }

            is SpeechEvent.Unavailable -> {
                val nextGen = nextGeneration()
                activeReplayText = null
                mutableState.value = current.copy(
                    screen = Screen.IDLE,
                    voiceAvailability = VoiceAvailability.MISSING_OFFLINE_VOICE,
                    selectedVoiceTag = null,
                    playbackPhase = PlaybackPhase.NONE,
                    canRepeat = false,
                    statusMessage = "Offline English voice required.",
                    errorMessage = event.reason,
                    generation = nextGen,
                )
            }

            is SpeechEvent.EngineError -> {
                val nextGen = nextGeneration()
                activeReplayText = null
                mutableState.value = current.copy(
                    screen = Screen.IDLE,
                    voiceAvailability = VoiceAvailability.ENGINE_ERROR,
                    selectedVoiceTag = null,
                    playbackPhase = PlaybackPhase.NONE,
                    canRepeat = false,
                    statusMessage = "Speech engine unavailable.",
                    errorMessage = event.reason,
                    generation = nextGen,
                )
            }

            is SpeechEvent.Started -> {
                if (event.generation != current.generation) return
                mutableState.value = current.copy(
                    playbackPhase = PlaybackPhase.SPEAKING,
                    statusMessage = if (current.screen == Screen.FINDING) {
                        "Speaking simulated Find sentence. Press Stop to interrupt."
                    } else {
                        "Speaking simulated Read sentence. Press Stop to interrupt."
                    },
                    errorMessage = null,
                )
            }

            is SpeechEvent.Completed -> {
                if (event.generation != current.generation) return
                val nextScreen = if (current.screen == Screen.READING) Screen.FINISHED else current.screen
                mutableState.value = current.copy(
                    screen = nextScreen,
                    playbackPhase = PlaybackPhase.COMPLETED,
                    statusMessage = when (nextScreen) {
                        Screen.FINDING -> "Finished simulated Find sentence. Press Repeat, Stop, or Back to Home."
                        Screen.FINISHED -> "Finished simulated Read sentence. Press Repeat, Play again, Stop, or Back to Home."
                        else -> current.statusMessage
                    },
                )
            }

            is SpeechEvent.UtteranceFailed -> {
                if (event.generation != current.generation) return
                activeReplayText = null
                val reason = when (event.failure) {
                    SpeechFailure.AUDIO_FOCUS_DENIED ->
                        "Could not acquire audio focus for app speech. Pause other audio and try again."
                    SpeechFailure.SYNTHESIS_ERROR ->
                        "Offline speech playback failed. Check TTS settings or press Stop and try again."
                }
                mutableState.value = current.copy(
                    playbackPhase = PlaybackPhase.ERROR,
                    canRepeat = false,
                    statusMessage = "Playback failed.",
                    errorMessage = reason,
                )
            }
        }
    }

    private fun nextGeneration(): Long = mutableState.value.generation + 1L

    private fun homeStatusFor(availability: VoiceAvailability, voiceTag: String?): String {
        return when (availability) {
            VoiceAvailability.CHECKING -> "Checking installed offline English voice."
            VoiceAvailability.READY -> if (voiceTag != null) {
                "Offline English voice ready ($voiceTag)."
            } else {
                "Offline English voice ready."
            }
            VoiceAvailability.MISSING_OFFLINE_VOICE -> "Offline English voice required."
            VoiceAvailability.ENGINE_ERROR -> "Speech engine unavailable."
        }
    }
}

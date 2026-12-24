package dev.drishti.app.speech

interface Cancellable {
    fun cancel()
}

interface DelayedScheduler {
    fun schedule(delayMs: Long, action: () -> Unit): Cancellable
}

interface AudioFocusController {
    fun requestTransientFocus(): Boolean
    fun abandonFocus()
}

enum class SpeechFailure {
    AUDIO_FOCUS_DENIED,
    SYNTHESIS_ERROR,
}

sealed interface SpeechEvent {
    data class Ready(val voiceTag: String, val enginePackage: String?) : SpeechEvent
    data class Unavailable(val reason: String) : SpeechEvent
    data class EngineError(val reason: String) : SpeechEvent
    data class Started(val utteranceId: String, val generation: Long) : SpeechEvent
    data class Completed(val utteranceId: String, val generation: Long) : SpeechEvent
    data class UtteranceFailed(
        val utteranceId: String,
        val generation: Long,
        val failure: SpeechFailure,
    ) : SpeechEvent
}

interface SpeechEngineCallbacks {
    fun onVoiceReady(voiceTag: String, enginePackage: String?)
    fun onVoiceUnavailable(reason: String)
    fun onEngineError(reason: String)
    fun onUtteranceStarted(utteranceId: String)
    fun onUtteranceCompleted(utteranceId: String)
    fun onUtteranceError(utteranceId: String)
}

interface SpeechEngine {
    fun initialize(callbacks: SpeechEngineCallbacks)
    fun recheckVoice()
    fun speak(utteranceId: String, text: String): Boolean
    fun stop()
    fun release()
}

/**
 * Coordinates one active app-TTS utterance at a time with:
 * - transient audio focus acquisition/release
 * - a brief quiet delay before speech starts (to reduce TalkBack activation overlap)
 * - generation-tagged utterance IDs so stale callbacks are ignored safely
 * - immediate cancellation (including during the quiet delay before `engine.speak` fires)
 */
class SpeechCoordinator(
    private val engine: SpeechEngine,
    private val audioFocus: AudioFocusController,
    private val scheduler: DelayedScheduler,
    private val onEvent: (SpeechEvent) -> Unit,
    private val quietDelayMs: Long = DEFAULT_QUIET_DELAY_MS,
) : SpeechEngineCallbacks {

    private data class ActiveUtterance(
        val utteranceId: String,
        val generation: Long,
        val text: String,
    )

    private var initialized = false
    private var utteranceCounter = 0L
    private var activeUtterance: ActiveUtterance? = null
    private var pendingStart: Cancellable? = null

    fun initialize() {
        if (initialized) return
        initialized = true
        engine.initialize(this)
    }

    fun recheckVoice() {
        if (!initialized) {
            initialize()
        } else {
            engine.recheckVoice()
        }
    }

    fun speak(generation: Long, text: String) {
        cancelInternal(stopEngine = true, abandonAudioFocus = false)

        if (!audioFocus.requestTransientFocus()) {
            val failedId = nextUtteranceId(generation)
            audioFocus.abandonFocus()
            onEvent(SpeechEvent.UtteranceFailed(failedId, generation, SpeechFailure.AUDIO_FOCUS_DENIED))
            return
        }

        val utteranceId = nextUtteranceId(generation)
        val active = ActiveUtterance(utteranceId = utteranceId, generation = generation, text = text)
        activeUtterance = active

        pendingStart = scheduler.schedule(quietDelayMs) {
            pendingStart = null
            val current = activeUtterance ?: return@schedule
            if (current.utteranceId != utteranceId) return@schedule

            val queued = engine.speak(utteranceId, current.text)
            if (!queued) {
                activeUtterance = null
                audioFocus.abandonFocus()
                onEvent(SpeechEvent.UtteranceFailed(utteranceId, generation, SpeechFailure.SYNTHESIS_ERROR))
            }
        }
    }

    fun stop() {
        cancelInternal(stopEngine = true, abandonAudioFocus = true)
    }

    fun release() {
        cancelInternal(stopEngine = true, abandonAudioFocus = true)
        engine.release()
    }

    override fun onVoiceReady(voiceTag: String, enginePackage: String?) {
        onEvent(SpeechEvent.Ready(voiceTag = voiceTag, enginePackage = enginePackage))
    }

    override fun onVoiceUnavailable(reason: String) {
        cancelInternal(stopEngine = true, abandonAudioFocus = true)
        onEvent(SpeechEvent.Unavailable(reason))
    }

    override fun onEngineError(reason: String) {
        cancelInternal(stopEngine = true, abandonAudioFocus = true)
        onEvent(SpeechEvent.EngineError(reason))
    }

    override fun onUtteranceStarted(utteranceId: String) {
        val current = activeUtterance ?: return
        if (current.utteranceId != utteranceId) return
        onEvent(SpeechEvent.Started(utteranceId = utteranceId, generation = current.generation))
    }

    override fun onUtteranceCompleted(utteranceId: String) {
        val current = activeUtterance ?: return
        if (current.utteranceId != utteranceId) return
        activeUtterance = null
        audioFocus.abandonFocus()
        onEvent(SpeechEvent.Completed(utteranceId = utteranceId, generation = current.generation))
    }

    override fun onUtteranceError(utteranceId: String) {
        val current = activeUtterance ?: return
        if (current.utteranceId != utteranceId) return
        activeUtterance = null
        audioFocus.abandonFocus()
        onEvent(SpeechEvent.UtteranceFailed(utteranceId, current.generation, SpeechFailure.SYNTHESIS_ERROR))
    }

    private fun nextUtteranceId(generation: Long): String {
        utteranceCounter += 1L
        return "u-$generation-$utteranceCounter"
    }

    private fun cancelInternal(stopEngine: Boolean, abandonAudioFocus: Boolean) {
        // Clear active utterance first so any synchronous engine callback during stop() is ignored.
        activeUtterance = null
        pendingStart?.cancel()
        pendingStart = null
        if (stopEngine) {
            engine.stop()
        }
        if (abandonAudioFocus) {
            audioFocus.abandonFocus()
        }
    }

    companion object {
        /** Gives TalkBack time to finish short button-activation feedback before app speech begins. */
        const val DEFAULT_QUIET_DELAY_MS: Long = 250L
    }
}

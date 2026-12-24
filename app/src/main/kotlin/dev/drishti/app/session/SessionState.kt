package dev.drishti.app.session

enum class Screen {
    IDLE,
    SELECTING,
    FINDING,
    READY,
    READING,
    FINISHED,
}

enum class VoiceAvailability {
    CHECKING,
    READY,
    MISSING_OFFLINE_VOICE,
    ENGINE_ERROR,
}

enum class PlaybackPhase {
    NONE,
    WAITING_QUIET_DELAY,
    SPEAKING,
    COMPLETED,
    ERROR,
}

/**
 * Fixed offline sentences for M0 (Week 2) verification only.
 * Explicitly labelled as simulated because camera, object detection, and OCR arrive in W03–W08.
 */
object SimulatedSamples {
    const val FIND_SENTENCE: String =
        "Simulated Find check. This fixed offline sentence lets you test Repeat, Stop, and Back to Home. No camera or object detector is running yet."

    const val READ_SENTENCE: String =
        "Simulated Read check. Drishti works offline after setup and gives image-relative directions only. Press Stop at any time to interrupt this sentence."
}

data class SessionUiState(
    val screen: Screen = Screen.IDLE,
    val voiceAvailability: VoiceAvailability = VoiceAvailability.CHECKING,
    val selectedVoiceTag: String? = null,
    val selectedEnginePackage: String? = null,
    val playbackPhase: PlaybackPhase = PlaybackPhase.NONE,
    val canRepeat: Boolean = false,
    val statusMessage: String = "Checking installed offline English voice.",
    val errorMessage: String? = null,
    val generation: Long = 0L,
) {
    val tasksEnabled: Boolean
        get() = voiceAvailability == VoiceAvailability.READY

    val isPlaybackActive: Boolean
        get() = playbackPhase == PlaybackPhase.WAITING_QUIET_DELAY || playbackPhase == PlaybackPhase.SPEAKING
}

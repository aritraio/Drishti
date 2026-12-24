package dev.drishti.app.session

import dev.drishti.app.camera.CameraBindMode
import dev.drishti.app.camera.CameraPermissionState
import dev.drishti.app.camera.CameraPermissionStatus
import dev.drishti.app.camera.FrameHealthSnapshot

enum class Screen {
    IDLE,
    CHECKING,
    SELECTING,
    FINDING,
    READY,
    READING,
    FINISHED,
}

enum class TaskMode {
    FIND,
    READ,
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
 * Fixed offline check sentences for Week 3 preview verification.
 * Explicitly honest that detector labels arrive in W04 and OCR arrives in W07.
 */
object CheckSamples {
    const val FIND_PREVIEW_SENTENCE: String =
        "Rear camera preview active for Find. Object detection is not enabled yet. Press Stop to return to Find."

    const val READ_SENTENCE: String =
        "Simulated Read check. Rear camera preview is ready. Text recognition arrives in Week 7. Press Stop at any time to interrupt this sentence."
}

data class SessionUiState(
    val screen: Screen = Screen.IDLE,
    val pendingTask: TaskMode? = null,
    val voiceAvailability: VoiceAvailability = VoiceAvailability.CHECKING,
    val selectedVoiceTag: String? = null,
    val selectedEnginePackage: String? = null,
    val cameraPermission: CameraPermissionState = CameraPermissionState(),
    val cameraError: String? = null,
    val frameHealth: FrameHealthSnapshot? = null,
    val playbackPhase: PlaybackPhase = PlaybackPhase.NONE,
    val canRepeat: Boolean = false,
    val statusMessage: String = "Checking installed offline English voice.",
    val errorMessage: String? = null,
    val generation: Long = 0L,
    val cameraSessionId: Long = 0L,
) {
    val tasksEnabled: Boolean
        get() = voiceAvailability == VoiceAvailability.READY

    val isPlaybackActive: Boolean
        get() = playbackPhase == PlaybackPhase.WAITING_QUIET_DELAY || playbackPhase == PlaybackPhase.SPEAKING

    val cameraBindMode: CameraBindMode
        get() {
            if (cameraPermission.status != CameraPermissionStatus.GRANTED) return CameraBindMode.OFF
            return when (screen) {
                Screen.FINDING -> CameraBindMode.PREVIEW_AND_ANALYSIS
                Screen.READY, Screen.READING, Screen.FINISHED -> CameraBindMode.PREVIEW_ONLY
                Screen.IDLE, Screen.CHECKING, Screen.SELECTING -> CameraBindMode.OFF
            }
        }
}

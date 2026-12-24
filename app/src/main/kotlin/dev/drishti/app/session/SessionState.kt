package dev.drishti.app.session

import dev.drishti.app.camera.CameraBindMode
import dev.drishti.app.camera.CameraPermissionState
import dev.drishti.app.camera.CameraPermissionStatus
import dev.drishti.app.find.DeskItemCatalog
import dev.drishti.app.find.DetectorAvailability
import dev.drishti.app.find.FindDiagnosticSnapshot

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
 * Fixed offline check sentences for Week 4 detector diagnostic and Read preview verification.
 * Explicitly honest that W05 adds item selection / 3-frame stability and W07 adds OCR.
 */
object CheckSamples {
    const val FIND_START_SENTENCE: String =
        "Live detector diagnostic started using EfficientDet-Lite0. Verified desk classes appear on screen. Press Announce current match to hear detections, or Stop to return."

    const val READ_SENTENCE: String =
        "Simulated Read check. Rear camera preview is ready. Text recognition arrives in Week 7. Press Stop at any time to interrupt this sentence."
}

data class SessionUiState(
    val screen: Screen = Screen.IDLE,
    val pendingTask: TaskMode? = null,
    val voiceAvailability: VoiceAvailability = VoiceAvailability.CHECKING,
    val selectedVoiceTag: String? = null,
    val selectedEnginePackage: String? = null,
    val detectorAvailability: DetectorAvailability = DetectorAvailability.LOADING,
    val detectorModelName: String = DeskItemCatalog.MODEL_DISPLAY_NAME,
    val detectorError: String? = null,
    val cameraPermission: CameraPermissionState = CameraPermissionState(),
    val cameraError: String? = null,
    val findDiagnostic: FindDiagnosticSnapshot? = null,
    val playbackPhase: PlaybackPhase = PlaybackPhase.NONE,
    val canRepeat: Boolean = false,
    val statusMessage: String = "Checking installed offline English voice.",
    val errorMessage: String? = null,
    val generation: Long = 0L,
    val cameraSessionId: Long = 0L,
) {
    /** Read depends only on the offline voice so a detector failure cannot disable Read (SYS-1). */
    val readEnabled: Boolean
        get() = voiceAvailability == VoiceAvailability.READY

    /** Find requires both offline English voice and the bundled local object detector. */
    val findEnabled: Boolean
        get() = voiceAvailability == VoiceAvailability.READY && detectorAvailability == DetectorAvailability.READY

    val tasksEnabled: Boolean
        get() = readEnabled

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

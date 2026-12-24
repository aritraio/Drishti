package dev.drishti.app.session

import dev.drishti.app.camera.CameraBindMode
import dev.drishti.app.camera.CameraPermissionAction
import dev.drishti.app.camera.CameraPermissionPolicy
import dev.drishti.app.camera.CameraPermissionStatus
import dev.drishti.app.find.DeskItemCatalog
import dev.drishti.app.find.DetectorAvailability
import dev.drishti.app.find.FindDiagnosticSnapshot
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

/** Minimal camera-permission port so CAM-1 flows are deterministic and JVM-testable. */
interface CameraPermissionPort {
    fun isGranted(): Boolean
    fun shouldShowRationale(): Boolean
    fun hasAskedBefore(): Boolean
    fun markAsked()
    fun launchSystemPrompt()
}

/** Minimal detector lifecycle port for retry/recovery without Android dependencies. */
interface DetectorPort {
    fun retryDetectorInit()
}

/**
 * Single owner of mode, speech generation, camera session ID, permission state,
 * detector availability, replay validity, and Stop / Back transitions
 * (CTRL-1, CAM-1, CAM-2, D15, D18, SYS-1).
 *
 * Key invariants:
 * - Speech `generation` increments before cancelling speech so synchronous or delayed callbacks are ignored.
 * - `cameraSessionId` changes only on camera lifecycle/mode transitions (never on Repeat or Announce),
 *   preventing camera flicker.
 * - Stop immediately silences app speech, clears replay, and stays in safe mode idle:
 *   `SELECTING` (Find, camera unbound) or `READY` (Read, preview retained for next capture).
 * - Back to Home and backgrounding clear volatile state, unbind camera, and return `IDLE`.
 * - A detector load error disables only Find; Read remains available if the offline voice is ready.
 */
class SessionCoordinator(
    private val speech: SpeechPort,
    private val cameraPermission: CameraPermissionPort,
    private val detector: DetectorPort = object : DetectorPort {
        override fun retryDetectorInit() {}
    },
) {
    private val mutableState = MutableStateFlow(SessionUiState())
    val state: StateFlow<SessionUiState> = mutableState.asStateFlow()

    private var activeReplayText: String? = null

    fun enterFind() = enterCameraTask(TaskMode.FIND)

    fun enterRead() = enterCameraTask(TaskMode.READ)

    private fun enterCameraTask(task: TaskMode) {
        val current = mutableState.value
        val allowed = if (task == TaskMode.FIND) current.findEnabled else current.readEnabled
        if (!allowed) return
        val nextGen = nextGeneration()
        val nextCamId = nextCameraSessionId()
        speech.stop()
        activeReplayText = null

        val permState = CameraPermissionPolicy.onEnterCameraTask(
            isGranted = cameraPermission.isGranted(),
            shouldShowRationale = cameraPermission.shouldShowRationale(),
            hasAskedBefore = cameraPermission.hasAskedBefore(),
        )

        if (permState.status == CameraPermissionStatus.GRANTED) {
            mutableState.value = transitionToTaskIdle(
                base = current.copy(
                    cameraPermission = permState,
                    cameraError = null,
                    findDiagnostic = null,
                    playbackPhase = PlaybackPhase.NONE,
                    canRepeat = false,
                    errorMessage = null,
                    generation = nextGen,
                    cameraSessionId = nextCamId,
                ),
                task = task,
            )
            return
        }

        val shouldLaunch = permState.pendingAction == CameraPermissionAction.REQUEST_SYSTEM_PROMPT
        val finalPermState = if (shouldLaunch) {
            CameraPermissionPolicy.onPromptLaunched(permState)
        } else {
            permState
        }

        mutableState.value = current.copy(
            screen = Screen.CHECKING,
            pendingTask = task,
            cameraPermission = finalPermState,
            cameraError = null,
            findDiagnostic = null,
            playbackPhase = PlaybackPhase.NONE,
            canRepeat = false,
            statusMessage = permissionExplanationFor(finalPermState.status),
            errorMessage = null,
            generation = nextGen,
            cameraSessionId = nextCamId,
        )

        if (shouldLaunch) {
            cameraPermission.markAsked()
            cameraPermission.launchSystemPrompt()
        }
    }

    fun onCameraPermissionResult(isGranted: Boolean) {
        val current = mutableState.value
        val updatedPerm = CameraPermissionPolicy.onSystemPromptResult(
            current = current.cameraPermission,
            isGranted = isGranted,
            shouldShowRationale = if (isGranted) false else cameraPermission.shouldShowRationale(),
        )
        val targetTask = current.pendingTask
        if (current.screen != Screen.CHECKING || targetTask == null) {
            mutableState.value = current.copy(cameraPermission = updatedPerm)
            return
        }

        if (updatedPerm.status == CameraPermissionStatus.GRANTED) {
            mutableState.value = transitionToTaskIdle(
                base = current.copy(
                    cameraPermission = updatedPerm,
                    cameraError = null,
                    findDiagnostic = null,
                    cameraSessionId = nextCameraSessionId(),
                ),
                task = targetTask,
            )
        } else {
            mutableState.value = current.copy(
                cameraPermission = updatedPerm,
                statusMessage = permissionExplanationFor(updatedPerm.status),
            )
        }
    }

    fun retryCameraPermission() {
        val current = mutableState.value
        if (current.screen != Screen.CHECKING) return
        val targetTask = current.pendingTask ?: return
        val nextPerm = CameraPermissionPolicy.onUserRetry(
            current = current.cameraPermission,
            isGranted = cameraPermission.isGranted(),
        )

        if (nextPerm.status == CameraPermissionStatus.GRANTED) {
            mutableState.value = transitionToTaskIdle(
                base = current.copy(
                    cameraPermission = nextPerm,
                    cameraError = null,
                    findDiagnostic = null,
                    cameraSessionId = nextCameraSessionId(),
                ),
                task = targetTask,
            )
            return
        }

        if (nextPerm.pendingAction == CameraPermissionAction.REQUEST_SYSTEM_PROMPT) {
            val launched = CameraPermissionPolicy.onPromptLaunched(nextPerm)
            mutableState.value = current.copy(
                cameraPermission = launched,
                statusMessage = permissionExplanationFor(launched.status),
            )
            cameraPermission.markAsked()
            cameraPermission.launchSystemPrompt()
        } else {
            mutableState.value = current.copy(
                cameraPermission = nextPerm,
                statusMessage = permissionExplanationFor(nextPerm.status),
            )
        }
    }

    fun onResumeChecks() {
        // Recheck voice and camera permission without auto-firing prompts or starting tasks.
        speech.recheckVoice()
        val current = mutableState.value
        val updatedPerm = CameraPermissionPolicy.onResumeRecheck(
            current = current.cameraPermission,
            isGranted = cameraPermission.isGranted(),
            shouldShowRationale = cameraPermission.shouldShowRationale(),
            hasAskedBefore = cameraPermission.hasAskedBefore(),
        )

        when {
            current.screen == Screen.CHECKING && updatedPerm.status == CameraPermissionStatus.GRANTED -> {
                val targetTask = current.pendingTask
                if (targetTask != null) {
                    mutableState.value = transitionToTaskIdle(
                        base = current.copy(
                            cameraPermission = updatedPerm,
                            cameraError = null,
                            findDiagnostic = null,
                            cameraSessionId = nextCameraSessionId(),
                        ),
                        task = targetTask,
                    )
                } else {
                    mutableState.value = current.copy(
                        screen = Screen.IDLE,
                        cameraPermission = updatedPerm,
                        statusMessage = homeStatusFor(current.voiceAvailability, current.selectedVoiceTag),
                    )
                }
            }

            current.screen == Screen.CHECKING -> {
                mutableState.value = current.copy(
                    cameraPermission = updatedPerm,
                    statusMessage = permissionExplanationFor(updatedPerm.status),
                )
            }

            isTaskScreen(current.screen) && updatedPerm.status != CameraPermissionStatus.GRANTED -> {
                val nextGen = nextGeneration()
                val nextCamId = nextCameraSessionId()
                val task = when (current.screen) {
                    Screen.SELECTING, Screen.FINDING -> TaskMode.FIND
                    else -> TaskMode.READ
                }
                activeReplayText = null
                mutableState.value = current.copy(
                    screen = Screen.CHECKING,
                    pendingTask = task,
                    cameraPermission = updatedPerm,
                    cameraError = null,
                    findDiagnostic = null,
                    playbackPhase = PlaybackPhase.NONE,
                    canRepeat = false,
                    statusMessage = permissionExplanationFor(updatedPerm.status),
                    errorMessage = null,
                    generation = nextGen,
                    cameraSessionId = nextCamId,
                )
                speech.stop()
            }

            else -> {
                mutableState.value = current.copy(cameraPermission = updatedPerm)
            }
        }
    }

    fun onDetectorReady(modelName: String) {
        val current = mutableState.value
        mutableState.value = current.copy(
            detectorAvailability = DetectorAvailability.READY,
            detectorModelName = modelName,
            detectorError = null,
        )
    }

    fun onDetectorError(message: String) {
        val current = mutableState.value
        val wasInFind = current.screen == Screen.SELECTING ||
            current.screen == Screen.FINDING ||
            (current.screen == Screen.CHECKING && current.pendingTask == TaskMode.FIND)
        if (wasInFind) {
            val nextGen = nextGeneration()
            val nextCamId = nextCameraSessionId()
            activeReplayText = null
            mutableState.value = current.copy(
                screen = Screen.IDLE,
                pendingTask = null,
                detectorAvailability = DetectorAvailability.ERROR,
                detectorError = message,
                cameraError = null,
                findDiagnostic = null,
                playbackPhase = PlaybackPhase.NONE,
                canRepeat = false,
                statusMessage = homeStatusFor(current.voiceAvailability, current.selectedVoiceTag),
                errorMessage = null,
                generation = nextGen,
                cameraSessionId = nextCamId,
            )
            speech.stop()
        } else {
            mutableState.value = current.copy(
                detectorAvailability = DetectorAvailability.ERROR,
                detectorError = message,
            )
        }
    }

    fun retryDetectorInit() {
        val current = mutableState.value
        mutableState.value = current.copy(
            detectorAvailability = DetectorAvailability.LOADING,
            detectorError = null,
        )
        detector.retryDetectorInit()
    }

    fun startFindDetectorCheck() {
        val current = mutableState.value
        if (!current.findEnabled || current.cameraPermission.status != CameraPermissionStatus.GRANTED) return
        if (current.screen != Screen.SELECTING) return

        val nextGen = nextGeneration()
        val nextCamId = nextCameraSessionId()
        activeReplayText = CheckSamples.FIND_START_SENTENCE
        mutableState.value = current.copy(
            screen = Screen.FINDING,
            pendingTask = TaskMode.FIND,
            cameraError = null,
            findDiagnostic = null,
            playbackPhase = PlaybackPhase.WAITING_QUIET_DELAY,
            canRepeat = true,
            statusMessage = "Starting rear camera and local EfficientDet-Lite0 detector.",
            errorMessage = null,
            generation = nextGen,
            cameraSessionId = nextCamId,
        )
        speech.speak(nextGen, CheckSamples.FIND_START_SENTENCE)
    }

    /**
     * Explicit on-demand spoken announcement of the latest verified desk detection (or image issue)
     * during W04 T02 verification so TalkBack users can verify classes without noisy per-frame speech.
     */
    fun announceCurrentMatch() {
        val current = mutableState.value
        if (!current.findEnabled || current.screen != Screen.FINDING) return
        val cue = DeskItemCatalog.formatDiagnosticCue(current.findDiagnostic)
        val nextGen = nextGeneration()
        activeReplayText = cue
        mutableState.value = current.copy(
            playbackPhase = PlaybackPhase.WAITING_QUIET_DELAY,
            canRepeat = true,
            statusMessage = cue,
            errorMessage = null,
            generation = nextGen,
        )
        speech.speak(nextGen, cue)
    }

    fun startSimulatedRead() {
        val current = mutableState.value
        if (!current.readEnabled || current.cameraPermission.status != CameraPermissionStatus.GRANTED) return
        if (current.screen != Screen.READY && current.screen != Screen.FINISHED) return

        val nextGen = nextGeneration()
        activeReplayText = CheckSamples.READ_SENTENCE
        mutableState.value = current.copy(
            screen = Screen.READING,
            pendingTask = TaskMode.READ,
            playbackPhase = PlaybackPhase.WAITING_QUIET_DELAY,
            canRepeat = true,
            statusMessage = "Starting simulated Read sentence.",
            errorMessage = null,
            generation = nextGen,
        )
        speech.speak(nextGen, CheckSamples.READ_SENTENCE)
    }

    fun retryCameraBind() {
        val current = mutableState.value
        if (current.cameraPermission.status != CameraPermissionStatus.GRANTED) return
        if (current.screen != Screen.FINDING && current.screen != Screen.READY &&
            current.screen != Screen.READING && current.screen != Screen.FINISHED
        ) {
            return
        }
        mutableState.value = current.copy(
            cameraError = null,
            findDiagnostic = null,
            cameraSessionId = nextCameraSessionId(),
        )
    }

    fun onFindDiagnostic(snapshot: FindDiagnosticSnapshot) {
        val current = mutableState.value
        if (current.screen != Screen.FINDING) return
        if (snapshot.cameraSessionId != current.cameraSessionId) return
        mutableState.value = current.copy(
            findDiagnostic = snapshot,
            cameraError = null,
        )
    }

    fun onCameraError(cameraSessionId: Long, message: String) {
        val current = mutableState.value
        if (cameraSessionId != current.cameraSessionId) return
        if (current.cameraBindMode == CameraBindMode.OFF) return
        mutableState.value = current.copy(
            cameraError = message,
            findDiagnostic = null,
        )
    }

    fun repeat() {
        val current = mutableState.value
        val replayText = activeReplayText ?: return
        if (!current.readEnabled || !current.canRepeat) return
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
                "Repeating last spoken cue."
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
        val needsCameraReset = current.screen == Screen.FINDING
        val nextCamId = if (needsCameraReset) nextCameraSessionId() else current.cameraSessionId
        activeReplayText = null

        val targetScreen = when (current.screen) {
            Screen.FINDING, Screen.SELECTING -> Screen.SELECTING
            Screen.READING, Screen.FINISHED, Screen.READY -> Screen.READY
            Screen.CHECKING -> Screen.CHECKING
            Screen.IDLE -> Screen.IDLE
        }
        val status = when (targetScreen) {
            Screen.SELECTING -> "Stopped. Camera and detector stopped. Replay cleared."
            Screen.READY -> "Stopped. Ready in Read preview. Replay cleared."
            else -> current.statusMessage
        }

        // Publish invalidated generation (and cameraSessionId on Find stop) before cancelling speech.
        mutableState.value = current.copy(
            screen = targetScreen,
            cameraError = if (needsCameraReset) null else current.cameraError,
            findDiagnostic = if (needsCameraReset) null else current.findDiagnostic,
            playbackPhase = PlaybackPhase.NONE,
            canRepeat = false,
            statusMessage = status,
            errorMessage = null,
            generation = nextGen,
            cameraSessionId = nextCamId,
        )
        speech.stop()
    }

    fun backToHome() {
        val current = mutableState.value
        val nextGen = nextGeneration()
        val nextCamId = nextCameraSessionId()
        activeReplayText = null
        mutableState.value = current.copy(
            screen = Screen.IDLE,
            pendingTask = null,
            cameraError = null,
            findDiagnostic = null,
            playbackPhase = PlaybackPhase.NONE,
            canRepeat = false,
            statusMessage = homeStatusFor(current.voiceAvailability, current.selectedVoiceTag),
            errorMessage = if (current.voiceAvailability == VoiceAvailability.READY) null else current.errorMessage,
            generation = nextGen,
            cameraSessionId = nextCamId,
        )
        speech.stop()
    }

    fun onBackground() {
        val current = mutableState.value
        if (current.screen == Screen.CHECKING) {
            // Preserve pending task across system permission dialog or App Settings round-trip (CAM-1).
            speech.stop()
            return
        }
        if (current.screen != Screen.IDLE || current.isPlaybackActive || activeReplayText != null) {
            backToHome()
        } else {
            speech.stop()
        }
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
        val nextCamId = nextCameraSessionId()
        activeReplayText = null
        mutableState.value = current.copy(
            screen = Screen.IDLE,
            pendingTask = null,
            voiceAvailability = VoiceAvailability.CHECKING,
            cameraError = null,
            findDiagnostic = null,
            playbackPhase = PlaybackPhase.NONE,
            canRepeat = false,
            statusMessage = "Checking installed offline English voice.",
            errorMessage = null,
            generation = nextGen,
            cameraSessionId = nextCamId,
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
                val nextCamId = nextCameraSessionId()
                activeReplayText = null
                mutableState.value = current.copy(
                    screen = Screen.IDLE,
                    pendingTask = null,
                    voiceAvailability = VoiceAvailability.MISSING_OFFLINE_VOICE,
                    selectedVoiceTag = null,
                    cameraError = null,
                    findDiagnostic = null,
                    playbackPhase = PlaybackPhase.NONE,
                    canRepeat = false,
                    statusMessage = "Offline English voice required.",
                    errorMessage = event.reason,
                    generation = nextGen,
                    cameraSessionId = nextCamId,
                )
            }

            is SpeechEvent.EngineError -> {
                val nextGen = nextGeneration()
                val nextCamId = nextCameraSessionId()
                activeReplayText = null
                mutableState.value = current.copy(
                    screen = Screen.IDLE,
                    pendingTask = null,
                    voiceAvailability = VoiceAvailability.ENGINE_ERROR,
                    selectedVoiceTag = null,
                    cameraError = null,
                    findDiagnostic = null,
                    playbackPhase = PlaybackPhase.NONE,
                    canRepeat = false,
                    statusMessage = "Speech engine unavailable.",
                    errorMessage = event.reason,
                    generation = nextGen,
                    cameraSessionId = nextCamId,
                )
            }

            is SpeechEvent.Started -> {
                if (event.generation != current.generation) return
                mutableState.value = current.copy(
                    playbackPhase = PlaybackPhase.SPEAKING,
                    statusMessage = if (current.screen == Screen.FINDING) {
                        "Speaking offline detector cue. Press Stop to interrupt."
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
                        Screen.FINDING -> "Detector check active. Press Announce current match, Repeat, Stop, or Back to Home."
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

    private fun transitionToTaskIdle(base: SessionUiState, task: TaskMode): SessionUiState {
        return when (task) {
            TaskMode.FIND -> base.copy(
                screen = Screen.SELECTING,
                pendingTask = TaskMode.FIND,
                statusMessage = "Local EfficientDet-Lite0 ready for diagnostic T02 check. Verified item selector unlocks in Week 5.",
            )

            TaskMode.READ -> base.copy(
                screen = Screen.READY,
                pendingTask = TaskMode.READ,
                statusMessage = "Rear camera preview ready. Text recognition arrives in Week 7. You can still test offline speech.",
            )
        }
    }

    private fun isTaskScreen(screen: Screen): Boolean = when (screen) {
        Screen.SELECTING, Screen.FINDING, Screen.READY, Screen.READING, Screen.FINISHED -> true
        Screen.IDLE, Screen.CHECKING -> false
    }

    private fun permissionExplanationFor(status: CameraPermissionStatus): String {
        return when (status) {
            CameraPermissionStatus.DENIED_PERMANENTLY ->
                "Camera access is blocked. Open app settings to allow Camera, then return here. Photos and text stay on this phone."
            CameraPermissionStatus.DENIED_CAN_RETRY ->
                "Drishti needs the rear camera to locate desk items and read printed notices locally. Nothing leaves this phone. Press Retry or Back to Home."
            else ->
                "Checking camera access. Drishti uses the rear camera locally only when a task is open."
        }
    }

    private fun nextGeneration(): Long = mutableState.value.generation + 1L

    private fun nextCameraSessionId(): Long = mutableState.value.cameraSessionId + 1L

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

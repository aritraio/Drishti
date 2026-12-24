package dev.drishti.app.session

import dev.drishti.app.camera.CameraBindMode
import dev.drishti.app.camera.CameraPermissionStatus
import dev.drishti.app.camera.FloatRect
import dev.drishti.app.camera.FrameHealthStatus
import dev.drishti.app.camera.HorizontalZone
import dev.drishti.app.find.DeskItemCatalog
import dev.drishti.app.find.DetectorAvailability
import dev.drishti.app.find.FindDiagnosticSnapshot
import dev.drishti.app.find.VerifiedDetection
import dev.drishti.app.speech.FakeAudioFocusController
import dev.drishti.app.speech.FakeDelayedScheduler
import dev.drishti.app.speech.FakeSpeechEngine
import dev.drishti.app.speech.SpeechCoordinator
import dev.drishti.app.speech.SpeechEvent
import dev.drishti.app.speech.SpeechFailure
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionCoordinatorTest {

    @Test
    fun tasksStayDisabledUntilOfflineEnglishVoiceIsReadyAndRecoverOnRetry() {
        val harness = IntegratedHarness(detectorReady = true)
        assertFalse(harness.session.state.value.readEnabled)
        assertFalse(harness.session.state.value.findEnabled)

        harness.session.enterFind()
        assertEquals(Screen.IDLE, harness.session.state.value.screen)

        harness.engine.callbacks!!.onVoiceUnavailable("No offline English voice")
        assertEquals(VoiceAvailability.MISSING_OFFLINE_VOICE, harness.session.state.value.voiceAvailability)
        harness.session.enterRead()
        assertEquals(Screen.IDLE, harness.session.state.value.screen)

        harness.session.retryVoiceCheck()
        assertEquals(1, harness.engine.recheckCount)
        assertEquals(VoiceAvailability.CHECKING, harness.session.state.value.voiceAvailability)

        harness.engine.callbacks!!.onVoiceReady("en-IN", "com.google.android.tts")
        assertTrue(harness.session.state.value.readEnabled)
        assertTrue(harness.session.state.value.findEnabled)
        assertEquals("en-IN", harness.session.state.value.selectedVoiceTag)
        assertNull(harness.session.state.value.errorMessage)
    }

    @Test
    fun detectorErrorDisablesOnlyFindWhileKeepingReadAvailableAndRecoversOnRetry() {
        val harness = IntegratedHarness(voiceTag = "en-IN", initiallyGranted = true, detectorReady = false)
        harness.session.onDetectorError("Missing model file")

        assertEquals(DetectorAvailability.ERROR, harness.session.state.value.detectorAvailability)
        assertFalse(harness.session.state.value.findEnabled)
        assertTrue(harness.session.state.value.readEnabled)

        harness.session.enterFind()
        assertEquals(Screen.IDLE, harness.session.state.value.screen)

        harness.session.enterRead()
        assertEquals(Screen.READY, harness.session.state.value.screen)
        harness.session.backToHome()

        harness.session.retryDetectorInit()
        assertEquals(1, harness.detectorPort.retryCount)
        assertEquals(DetectorAvailability.LOADING, harness.session.state.value.detectorAvailability)
        harness.session.onDetectorReady(DeskItemCatalog.MODEL_DISPLAY_NAME)
        assertTrue(harness.session.state.value.findEnabled)
    }

    @Test
    fun detectorErrorMidFindUnbindsCameraStopsSpeechAndReturnsHome() {
        val harness = IntegratedHarness(voiceTag = "en-IN", initiallyGranted = true, detectorReady = true)
        harness.session.enterFind()
        harness.session.startFindDetectorCheck()
        harness.scheduler.advanceBy(SpeechCoordinator.DEFAULT_QUIET_DELAY_MS)
        harness.engine.callbacks!!.onUtteranceStarted(harness.engine.spoken.single().first)

        harness.session.onDetectorError("Runtime failure")
        assertEquals(Screen.IDLE, harness.session.state.value.screen)
        assertEquals(CameraBindMode.OFF, harness.session.state.value.cameraBindMode)
        assertFalse(harness.session.state.value.canRepeat)
        assertNull(harness.session.state.value.findDiagnostic)
        assertTrue(harness.session.state.value.readEnabled)
    }

    @Test
    fun cameraPermissionDeniedRecoversViaSettingsAndResumeWithoutLooping() {
        val harness = IntegratedHarness(voiceTag = "en-IN", initiallyGranted = false, detectorReady = true)

        // First entry asks once and lands in CHECKING.
        harness.session.enterFind()
        assertEquals(Screen.CHECKING, harness.session.state.value.screen)
        assertEquals(CameraBindMode.OFF, harness.session.state.value.cameraBindMode)
        assertEquals(1, harness.cameraPerm.launchCount)
        assertTrue(harness.cameraPerm.asked)

        // Deny with rationale -> retryable state, no auto-reprompt on resume.
        harness.cameraPerm.rationale = true
        harness.session.onCameraPermissionResult(isGranted = false)
        assertEquals(CameraPermissionStatus.DENIED_CAN_RETRY, harness.session.state.value.cameraPermission.status)
        harness.session.onBackground()
        harness.session.onResumeChecks()
        assertEquals(Screen.CHECKING, harness.session.state.value.screen)
        assertEquals(1, harness.cameraPerm.launchCount)

        // Explicit Retry asks again; permanent denial routes to Open Settings.
        harness.session.retryCameraPermission()
        assertEquals(2, harness.cameraPerm.launchCount)
        harness.cameraPerm.rationale = false
        harness.session.onCameraPermissionResult(isGranted = false)
        assertEquals(CameraPermissionStatus.DENIED_PERMANENTLY, harness.session.state.value.cameraPermission.status)
        harness.session.retryCameraPermission()
        assertEquals(2, harness.cameraPerm.launchCount)

        // Simulate user granting permission in Android Settings and returning.
        harness.cameraPerm.granted = true
        harness.session.onBackground()
        harness.session.onResumeChecks()
        assertEquals(Screen.SELECTING, harness.session.state.value.screen)
        assertEquals(CameraPermissionStatus.GRANTED, harness.session.state.value.cameraPermission.status)
        assertEquals(CameraBindMode.OFF, harness.session.state.value.cameraBindMode)
    }

    @Test
    fun findAnnounceStopUnbindsAnalysisClearsReplayAndIgnoresLateCallbacks() {
        val harness = IntegratedHarness(voiceTag = "en-IN", initiallyGranted = true, detectorReady = true)

        harness.session.enterFind()
        assertEquals(Screen.SELECTING, harness.session.state.value.screen)
        assertEquals(CameraBindMode.OFF, harness.session.state.value.cameraBindMode)

        harness.session.startFindDetectorCheck()
        assertEquals(Screen.FINDING, harness.session.state.value.screen)
        assertEquals(CameraBindMode.PREVIEW_AND_ANALYSIS, harness.session.state.value.cameraBindMode)
        val camId = harness.session.state.value.cameraSessionId

        val bottle = DeskItemCatalog.lookup("bottle")!!
        val validSnapshot = FindDiagnosticSnapshot(
            cameraSessionId = camId,
            timestampNs = 1_000L,
            modelName = DeskItemCatalog.MODEL_DISPLAY_NAME,
            scoreThreshold = 0.35f,
            health = FrameHealthStatus.USABLE,
            detections = listOf(
                VerifiedDetection(bottle, 0.78f, FloatRect(10f, 20f, 150f, 300f), HorizontalZone.LEFT)
            ),
            ignoredCount = 1,
            inferenceMs = 42L,
            uprightWidth = 480,
            uprightHeight = 640,
            rotationDegrees = 90,
            cropLeft = 0,
            cropTop = 0,
            cropRight = 480,
            cropBottom = 640,
            framesReceived = 3,
            framesAnalyzed = 3,
            framesReleased = 3,
        )
        harness.session.onFindDiagnostic(validSnapshot)
        assertEquals(validSnapshot, harness.session.state.value.findDiagnostic)

        // Announce current match speaks the cue and preserves cameraSessionId (no camera flicker).
        harness.scheduler.advanceBy(SpeechCoordinator.DEFAULT_QUIET_DELAY_MS)
        val firstUtteranceId = harness.engine.spoken.single().first
        harness.engine.callbacks!!.onUtteranceStarted(firstUtteranceId)
        harness.session.announceCurrentMatch()
        harness.scheduler.advanceBy(SpeechCoordinator.DEFAULT_QUIET_DELAY_MS)
        assertEquals(camId, harness.session.state.value.cameraSessionId)
        assertEquals("Bottle, left in view.", harness.engine.spoken.last().second)

        // Repeat keeps camera stable and replays the announced match.
        harness.session.repeat()
        harness.scheduler.advanceBy(SpeechCoordinator.DEFAULT_QUIET_DELAY_MS)
        assertEquals(camId, harness.session.state.value.cameraSessionId)
        assertEquals("Bottle, left in view.", harness.engine.spoken.last().second)

        // Stop lands in SELECTING, unbinds camera, disables Repeat, and rejects stale diagnostic/speech/errors.
        harness.session.stop()
        assertEquals(Screen.SELECTING, harness.session.state.value.screen)
        assertEquals(CameraBindMode.OFF, harness.session.state.value.cameraBindMode)
        assertNull(harness.session.state.value.findDiagnostic)
        assertFalse(harness.session.state.value.canRepeat)

        harness.session.onFindDiagnostic(validSnapshot.copy(health = FrameHealthStatus.TOO_DARK))
        harness.session.onCameraError(camId, "Stale bind error")
        harness.engine.callbacks!!.onUtteranceCompleted(firstUtteranceId)
        assertNull(harness.session.state.value.findDiagnostic)
        assertNull(harness.session.state.value.cameraError)
        assertEquals(Screen.SELECTING, harness.session.state.value.screen)

        // Repeat after Stop stays silent.
        val countAfterStop = harness.engine.spoken.size
        harness.session.repeat()
        harness.scheduler.advanceBy(500L)
        assertEquals(countAfterStop, harness.engine.spoken.size)
    }

    @Test
    fun readHappyPathKeepsPreviewOnlyRepeatAndStopLandingInReady() {
        val harness = IntegratedHarness(voiceTag = "en-US", initiallyGranted = true, detectorReady = true)

        harness.session.enterRead()
        assertEquals(Screen.READY, harness.session.state.value.screen)
        assertEquals(CameraBindMode.PREVIEW_ONLY, harness.session.state.value.cameraBindMode)

        harness.session.startSimulatedRead()
        assertEquals(CameraBindMode.PREVIEW_ONLY, harness.session.state.value.cameraBindMode)
        harness.scheduler.advanceBy(SpeechCoordinator.DEFAULT_QUIET_DELAY_MS)
        val firstId = harness.engine.spoken.single().first
        harness.engine.callbacks!!.onUtteranceStarted(firstId)
        harness.engine.callbacks!!.onUtteranceCompleted(firstId)

        assertEquals(Screen.FINISHED, harness.session.state.value.screen)
        assertEquals(PlaybackPhase.COMPLETED, harness.session.state.value.playbackPhase)
        assertTrue(harness.session.state.value.canRepeat)

        harness.session.repeat()
        harness.scheduler.advanceBy(SpeechCoordinator.DEFAULT_QUIET_DELAY_MS)
        assertEquals(2, harness.engine.spoken.size)
        val secondId = harness.engine.spoken.last().first
        harness.engine.callbacks!!.onUtteranceStarted(secondId)

        harness.session.stop()
        assertEquals(Screen.READY, harness.session.state.value.screen)
        assertEquals(CameraBindMode.PREVIEW_ONLY, harness.session.state.value.cameraBindMode)
        assertFalse(harness.session.state.value.canRepeat)
    }

    @Test
    fun staleReadCallbackAfterSwitchToFindDoesNotAffectFind() {
        val harness = IntegratedHarness(voiceTag = "en-IN", initiallyGranted = true, detectorReady = true)

        harness.session.enterRead()
        harness.session.startSimulatedRead()
        val staleGen = harness.session.state.value.generation
        val staleCamId = harness.session.state.value.cameraSessionId
        harness.scheduler.advanceBy(SpeechCoordinator.DEFAULT_QUIET_DELAY_MS)

        harness.session.stop()
        harness.session.backToHome()
        assertEquals(Screen.IDLE, harness.session.state.value.screen)
        assertEquals(CameraBindMode.OFF, harness.session.state.value.cameraBindMode)

        harness.session.enterFind()
        assertEquals(Screen.SELECTING, harness.session.state.value.screen)

        harness.session.handleSpeechEvent(SpeechEvent.Started("u-old", staleGen))
        harness.session.handleSpeechEvent(SpeechEvent.Completed("u-old", staleGen))
        harness.session.handleSpeechEvent(
            SpeechEvent.UtteranceFailed("u-old", staleGen, SpeechFailure.SYNTHESIS_ERROR)
        )
        harness.session.onCameraError(staleCamId, "Stale read camera failure")

        assertEquals(Screen.SELECTING, harness.session.state.value.screen)
        assertEquals(PlaybackPhase.NONE, harness.session.state.value.playbackPhase)
        assertNull(harness.session.state.value.errorMessage)
        assertNull(harness.session.state.value.cameraError)
    }

    @Test
    fun revokedPermissionOnResumeExitsActiveCameraAndStopsSpeech() {
        val harness = IntegratedHarness(voiceTag = "en-IN", initiallyGranted = true, detectorReady = true)
        harness.session.enterFind()
        harness.session.startFindDetectorCheck()
        harness.scheduler.advanceBy(SpeechCoordinator.DEFAULT_QUIET_DELAY_MS)
        harness.engine.callbacks!!.onUtteranceStarted(harness.engine.spoken.single().first)

        harness.cameraPerm.granted = false
        harness.cameraPerm.asked = true
        harness.cameraPerm.rationale = false
        harness.session.onResumeChecks()

        assertEquals(Screen.CHECKING, harness.session.state.value.screen)
        assertEquals(CameraBindMode.OFF, harness.session.state.value.cameraBindMode)
        assertFalse(harness.session.state.value.canRepeat)
    }

    @Test
    fun duplicateActivationTapsDoNotQueueMultipleUtterances() {
        val harness = IntegratedHarness(voiceTag = "en-IN", initiallyGranted = true, detectorReady = true)

        harness.session.enterRead()
        harness.session.startSimulatedRead()
        harness.session.startSimulatedRead()
        harness.scheduler.advanceBy(SpeechCoordinator.DEFAULT_QUIET_DELAY_MS)
        assertEquals(1, harness.engine.spoken.size)

        harness.session.backToHome()
        harness.session.enterFind()
        harness.session.startFindDetectorCheck()
        harness.session.startFindDetectorCheck()
        harness.scheduler.advanceBy(SpeechCoordinator.DEFAULT_QUIET_DELAY_MS)
        assertEquals(2, harness.engine.spoken.size)
    }

    @Test
    fun stopDuringQuietDelayPreventsSpokenOutputAndUnbindsCamera() {
        val harness = IntegratedHarness(voiceTag = "en-IN", initiallyGranted = true, detectorReady = true)

        harness.session.enterFind()
        harness.session.startFindDetectorCheck()
        harness.scheduler.advanceBy(50L)
        harness.session.stop()
        harness.scheduler.advanceBy(500L)

        assertTrue(harness.engine.spoken.isEmpty())
        assertEquals(Screen.SELECTING, harness.session.state.value.screen)
        assertEquals(CameraBindMode.OFF, harness.session.state.value.cameraBindMode)
        assertFalse(harness.session.state.value.canRepeat)
    }

    @Test
    fun backgroundingAndAudioFocusLossCancelActivePlaybackSafely() {
        val harness = IntegratedHarness(voiceTag = "en-IN", initiallyGranted = true, detectorReady = true)

        harness.session.enterFind()
        harness.session.startFindDetectorCheck()
        harness.scheduler.advanceBy(SpeechCoordinator.DEFAULT_QUIET_DELAY_MS)
        harness.engine.callbacks!!.onUtteranceStarted(harness.engine.spoken.single().first)

        harness.session.onAudioFocusLost()
        assertEquals(Screen.SELECTING, harness.session.state.value.screen)
        assertEquals(CameraBindMode.OFF, harness.session.state.value.cameraBindMode)
        assertFalse(harness.session.state.value.canRepeat)

        harness.session.startFindDetectorCheck()
        harness.session.onBackground()
        harness.scheduler.advanceBy(500L)
        assertEquals(Screen.IDLE, harness.session.state.value.screen)
        assertEquals(CameraBindMode.OFF, harness.session.state.value.cameraBindMode)
        assertFalse(harness.session.state.value.canRepeat)
        assertEquals(1, harness.engine.spoken.size)
    }

    @Test
    fun voiceBecomingUnavailableMidTaskReturnsToIdleAndUnbindsCamera() {
        val harness = IntegratedHarness(voiceTag = "en-IN", initiallyGranted = true, detectorReady = true)

        harness.session.enterRead()
        harness.session.startSimulatedRead()
        harness.engine.callbacks!!.onVoiceUnavailable("Voice pack removed")
        harness.scheduler.advanceBy(500L)

        assertEquals(Screen.IDLE, harness.session.state.value.screen)
        assertEquals(CameraBindMode.OFF, harness.session.state.value.cameraBindMode)
        assertFalse(harness.session.state.value.readEnabled)
        assertFalse(harness.session.state.value.canRepeat)
        assertTrue(harness.engine.spoken.isEmpty())
    }

    private class FakeCameraPermissionPort(
        var granted: Boolean = false,
        var rationale: Boolean = false,
        var asked: Boolean = false,
    ) : CameraPermissionPort {
        var launchCount: Int = 0
        override fun isGranted(): Boolean = granted
        override fun shouldShowRationale(): Boolean = rationale
        override fun hasAskedBefore(): Boolean = asked
        override fun markAsked() {
            asked = true
        }
        override fun launchSystemPrompt() {
            launchCount++
        }
    }

    private class FakeDetectorPort : DetectorPort {
        var retryCount: Int = 0
        override fun retryDetectorInit() {
            retryCount++
        }
    }

    private class IntegratedHarness(
        voiceTag: String? = null,
        initiallyGranted: Boolean = false,
        detectorReady: Boolean = false,
    ) {
        val engine = FakeSpeechEngine()
        val audioFocus = FakeAudioFocusController()
        val scheduler = FakeDelayedScheduler()
        val cameraPerm = FakeCameraPermissionPort(granted = initiallyGranted)
        val detectorPort = FakeDetectorPort()
        private var sessionRef: SessionCoordinator? = null
        val speech = SpeechCoordinator(
            engine = engine,
            audioFocus = audioFocus,
            scheduler = scheduler,
            onEvent = { event -> sessionRef?.handleSpeechEvent(event) },
        )
        val session: SessionCoordinator = SessionCoordinator(
            speech = object : SpeechPort {
                override fun recheckVoice() = speech.recheckVoice()
                override fun speak(generation: Long, text: String) = speech.speak(generation, text)
                override fun stop() = speech.stop()
            },
            cameraPermission = cameraPerm,
            detector = detectorPort,
        )

        init {
            sessionRef = session
            speech.initialize()
            if (voiceTag != null) {
                engine.callbacks!!.onVoiceReady(voiceTag, "com.google.android.tts")
            }
            if (detectorReady) {
                session.onDetectorReady(DeskItemCatalog.MODEL_DISPLAY_NAME)
            }
        }
    }
}

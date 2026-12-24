package dev.drishti.app.session

import dev.drishti.app.camera.CameraBindMode
import dev.drishti.app.camera.CameraPermissionStatus
import dev.drishti.app.camera.FrameHealthSnapshot
import dev.drishti.app.camera.FrameHealthStatus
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
        val harness = IntegratedHarness()
        assertFalse(harness.session.state.value.tasksEnabled)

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
        assertTrue(harness.session.state.value.tasksEnabled)
        assertEquals("en-IN", harness.session.state.value.selectedVoiceTag)
        assertNull(harness.session.state.value.errorMessage)
    }

    @Test
    fun cameraPermissionDeniedRecoversViaSettingsAndResumeWithoutLooping() {
        val harness = IntegratedHarness(voiceTag = "en-IN", initiallyGranted = false)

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
    fun findStopUnbindsAnalysisClearsReplayAndIgnoresLateFrameAndSpeechCallbacks() {
        val harness = IntegratedHarness(voiceTag = "en-IN", initiallyGranted = true)

        harness.session.enterFind()
        assertEquals(Screen.SELECTING, harness.session.state.value.screen)
        assertEquals(CameraBindMode.OFF, harness.session.state.value.cameraBindMode)

        harness.session.startFindPreviewCheck()
        assertEquals(Screen.FINDING, harness.session.state.value.screen)
        assertEquals(CameraBindMode.PREVIEW_AND_ANALYSIS, harness.session.state.value.cameraBindMode)
        val camId = harness.session.state.value.cameraSessionId

        val validSnapshot = FrameHealthSnapshot(
            generation = camId,
            timestampNs = 1_000L,
            uprightWidth = 720,
            uprightHeight = 1280,
            rotationDegrees = 90,
            cropLeft = 0,
            cropTop = 160,
            cropRight = 720,
            cropBottom = 1120,
            health = FrameHealthStatus.USABLE,
            framesAnalyzed = 3,
            framesReleased = 3,
        )
        harness.session.onFrameHealth(validSnapshot)
        assertEquals(validSnapshot, harness.session.state.value.frameHealth)

        // Repeat during active preview keeps cameraSessionId stable (no camera flicker).
        harness.scheduler.advanceBy(SpeechCoordinator.DEFAULT_QUIET_DELAY_MS)
        val firstUtteranceId = harness.engine.spoken.single().first
        harness.engine.callbacks!!.onUtteranceStarted(firstUtteranceId)
        harness.session.repeat()
        assertEquals(camId, harness.session.state.value.cameraSessionId)

        // Stop lands in SELECTING, unbinds camera, disables Repeat, and rejects stale frame/speech/errors.
        harness.session.stop()
        assertEquals(Screen.SELECTING, harness.session.state.value.screen)
        assertEquals(CameraBindMode.OFF, harness.session.state.value.cameraBindMode)
        assertNull(harness.session.state.value.frameHealth)
        assertFalse(harness.session.state.value.canRepeat)

        harness.session.onFrameHealth(validSnapshot.copy(health = FrameHealthStatus.TOO_DARK))
        harness.session.onCameraError(camId, "Stale bind error")
        harness.engine.callbacks!!.onUtteranceCompleted(firstUtteranceId)
        assertNull(harness.session.state.value.frameHealth)
        assertNull(harness.session.state.value.cameraError)
        assertEquals(Screen.SELECTING, harness.session.state.value.screen)

        // Repeat after Stop stays silent.
        harness.session.repeat()
        harness.scheduler.advanceBy(500L)
        assertEquals(1, harness.engine.spoken.size)
    }

    @Test
    fun readHappyPathKeepsPreviewOnlyRepeatAndStopLandingInReady() {
        val harness = IntegratedHarness(voiceTag = "en-US", initiallyGranted = true)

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
        val harness = IntegratedHarness(voiceTag = "en-IN", initiallyGranted = true)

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
        val harness = IntegratedHarness(voiceTag = "en-IN", initiallyGranted = true)
        harness.session.enterFind()
        harness.session.startFindPreviewCheck()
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
        val harness = IntegratedHarness(voiceTag = "en-IN", initiallyGranted = true)

        harness.session.enterRead()
        harness.session.startSimulatedRead()
        harness.session.startSimulatedRead()
        harness.scheduler.advanceBy(SpeechCoordinator.DEFAULT_QUIET_DELAY_MS)
        assertEquals(1, harness.engine.spoken.size)

        harness.session.backToHome()
        harness.session.enterFind()
        harness.session.startFindPreviewCheck()
        harness.session.startFindPreviewCheck()
        harness.scheduler.advanceBy(SpeechCoordinator.DEFAULT_QUIET_DELAY_MS)
        assertEquals(2, harness.engine.spoken.size)
    }

    @Test
    fun stopDuringQuietDelayPreventsSpokenOutputAndUnbindsCamera() {
        val harness = IntegratedHarness(voiceTag = "en-IN", initiallyGranted = true)

        harness.session.enterFind()
        harness.session.startFindPreviewCheck()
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
        val harness = IntegratedHarness(voiceTag = "en-IN", initiallyGranted = true)

        harness.session.enterFind()
        harness.session.startFindPreviewCheck()
        harness.scheduler.advanceBy(SpeechCoordinator.DEFAULT_QUIET_DELAY_MS)
        harness.engine.callbacks!!.onUtteranceStarted(harness.engine.spoken.single().first)

        harness.session.onAudioFocusLost()
        assertEquals(Screen.SELECTING, harness.session.state.value.screen)
        assertEquals(CameraBindMode.OFF, harness.session.state.value.cameraBindMode)
        assertFalse(harness.session.state.value.canRepeat)

        harness.session.startFindPreviewCheck()
        harness.session.onBackground()
        harness.scheduler.advanceBy(500L)
        assertEquals(Screen.IDLE, harness.session.state.value.screen)
        assertEquals(CameraBindMode.OFF, harness.session.state.value.cameraBindMode)
        assertFalse(harness.session.state.value.canRepeat)
        assertEquals(1, harness.engine.spoken.size)
    }

    @Test
    fun voiceBecomingUnavailableMidTaskReturnsToIdleAndUnbindsCamera() {
        val harness = IntegratedHarness(voiceTag = "en-IN", initiallyGranted = true)

        harness.session.enterRead()
        harness.session.startSimulatedRead()
        harness.engine.callbacks!!.onVoiceUnavailable("Voice pack removed")
        harness.scheduler.advanceBy(500L)

        assertEquals(Screen.IDLE, harness.session.state.value.screen)
        assertEquals(CameraBindMode.OFF, harness.session.state.value.cameraBindMode)
        assertFalse(harness.session.state.value.tasksEnabled)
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

    private class IntegratedHarness(
        voiceTag: String? = null,
        initiallyGranted: Boolean = false,
    ) {
        val engine = FakeSpeechEngine()
        val audioFocus = FakeAudioFocusController()
        val scheduler = FakeDelayedScheduler()
        val cameraPerm = FakeCameraPermissionPort(granted = initiallyGranted)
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
        )

        init {
            sessionRef = session
            speech.initialize()
            if (voiceTag != null) {
                engine.callbacks!!.onVoiceReady(voiceTag, "com.google.android.tts")
            }
        }
    }
}

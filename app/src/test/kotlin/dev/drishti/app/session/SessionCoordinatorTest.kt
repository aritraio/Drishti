package dev.drishti.app.session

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
    fun findStopReturnsToSelectingClearsReplayAndIgnoresLateCallbacks() {
        val harness = IntegratedHarness(voiceTag = "en-IN")

        harness.session.enterFind()
        assertEquals(Screen.SELECTING, harness.session.state.value.screen)

        harness.session.startSimulatedFind()
        assertEquals(Screen.FINDING, harness.session.state.value.screen)
        assertEquals(PlaybackPhase.WAITING_QUIET_DELAY, harness.session.state.value.playbackPhase)

        // Advance past quiet delay and start speaking.
        harness.scheduler.advanceBy(SpeechCoordinator.DEFAULT_QUIET_DELAY_MS)
        val findUtteranceId = harness.engine.spoken.single().first
        harness.engine.callbacks!!.onUtteranceStarted(findUtteranceId)
        assertEquals(PlaybackPhase.SPEAKING, harness.session.state.value.playbackPhase)

        // Stop must land in SELECTING, disable Repeat, and drop late completion callbacks.
        harness.session.stop()
        assertEquals(Screen.SELECTING, harness.session.state.value.screen)
        assertEquals(PlaybackPhase.NONE, harness.session.state.value.playbackPhase)
        assertFalse(harness.session.state.value.canRepeat)

        harness.engine.callbacks!!.onUtteranceCompleted(findUtteranceId)
        assertEquals(Screen.SELECTING, harness.session.state.value.screen)

        // Repeat after Stop must stay silent.
        harness.session.repeat()
        harness.scheduler.advanceBy(500L)
        assertEquals(1, harness.engine.spoken.size)
    }

    @Test
    fun readHappyPathRepeatAndStopLandingInReady() {
        val harness = IntegratedHarness(voiceTag = "en-US")

        harness.session.enterRead()
        assertEquals(Screen.READY, harness.session.state.value.screen)

        harness.session.startSimulatedRead()
        harness.scheduler.advanceBy(SpeechCoordinator.DEFAULT_QUIET_DELAY_MS)
        val firstId = harness.engine.spoken.single().first
        harness.engine.callbacks!!.onUtteranceStarted(firstId)
        harness.engine.callbacks!!.onUtteranceCompleted(firstId)

        assertEquals(Screen.FINISHED, harness.session.state.value.screen)
        assertEquals(PlaybackPhase.COMPLETED, harness.session.state.value.playbackPhase)
        assertTrue(harness.session.state.value.canRepeat)

        // Repeat replays the fixed simulated Read sentence.
        harness.session.repeat()
        harness.scheduler.advanceBy(SpeechCoordinator.DEFAULT_QUIET_DELAY_MS)
        assertEquals(2, harness.engine.spoken.size)
        val secondId = harness.engine.spoken.last().first
        harness.engine.callbacks!!.onUtteranceStarted(secondId)

        // Stop during replay lands in READY and clears replay.
        harness.session.stop()
        assertEquals(Screen.READY, harness.session.state.value.screen)
        assertFalse(harness.session.state.value.canRepeat)
    }

    @Test
    fun staleReadCallbackAfterSwitchToFindDoesNotAffectFind() {
        val harness = IntegratedHarness(voiceTag = "en-IN")

        harness.session.enterRead()
        harness.session.startSimulatedRead()
        val staleGen = harness.session.state.value.generation
        harness.scheduler.advanceBy(SpeechCoordinator.DEFAULT_QUIET_DELAY_MS)

        harness.session.stop()
        assertEquals(Screen.READY, harness.session.state.value.screen)

        harness.session.backToHome()
        assertEquals(Screen.IDLE, harness.session.state.value.screen)

        harness.session.enterFind()
        assertEquals(Screen.SELECTING, harness.session.state.value.screen)

        // Inject stale callbacks from the abandoned Read generation directly.
        harness.session.handleSpeechEvent(SpeechEvent.Started("u-old", staleGen))
        harness.session.handleSpeechEvent(SpeechEvent.Completed("u-old", staleGen))
        harness.session.handleSpeechEvent(
            SpeechEvent.UtteranceFailed("u-old", staleGen, SpeechFailure.SYNTHESIS_ERROR)
        )

        assertEquals(Screen.SELECTING, harness.session.state.value.screen)
        assertEquals(PlaybackPhase.NONE, harness.session.state.value.playbackPhase)
        assertNull(harness.session.state.value.errorMessage)
    }

    @Test
    fun duplicateActivationTapsDoNotQueueMultipleUtterances() {
        val harness = IntegratedHarness(voiceTag = "en-IN")

        harness.session.enterRead()
        harness.session.startSimulatedRead()
        harness.session.startSimulatedRead()
        harness.scheduler.advanceBy(SpeechCoordinator.DEFAULT_QUIET_DELAY_MS)
        assertEquals(1, harness.engine.spoken.size)

        harness.session.backToHome()
        harness.session.enterFind()
        harness.session.startSimulatedFind()
        harness.session.startSimulatedFind()
        harness.scheduler.advanceBy(SpeechCoordinator.DEFAULT_QUIET_DELAY_MS)
        assertEquals(2, harness.engine.spoken.size)
    }

    @Test
    fun stopDuringQuietDelayPreventsSpokenOutput() {
        val harness = IntegratedHarness(voiceTag = "en-IN")

        harness.session.enterFind()
        harness.session.startSimulatedFind()
        harness.scheduler.advanceBy(50L)
        harness.session.stop()
        harness.scheduler.advanceBy(500L)

        assertTrue(harness.engine.spoken.isEmpty())
        assertEquals(Screen.SELECTING, harness.session.state.value.screen)
        assertFalse(harness.session.state.value.canRepeat)
    }

    @Test
    fun backgroundingAndAudioFocusLossCancelActivePlaybackSafely() {
        val harness = IntegratedHarness(voiceTag = "en-IN")

        harness.session.enterFind()
        harness.session.startSimulatedFind()
        harness.scheduler.advanceBy(SpeechCoordinator.DEFAULT_QUIET_DELAY_MS)
        harness.engine.callbacks!!.onUtteranceStarted(harness.engine.spoken.single().first)

        harness.session.onAudioFocusLost()
        assertEquals(Screen.SELECTING, harness.session.state.value.screen)
        assertFalse(harness.session.state.value.canRepeat)

        harness.session.startSimulatedFind()
        harness.session.onBackground()
        harness.scheduler.advanceBy(500L)
        assertEquals(Screen.IDLE, harness.session.state.value.screen)
        assertFalse(harness.session.state.value.canRepeat)
        assertEquals(1, harness.engine.spoken.size)
    }

    @Test
    fun voiceBecomingUnavailableMidTaskReturnsToIdleAndClearsReplay() {
        val harness = IntegratedHarness(voiceTag = "en-IN")

        harness.session.enterRead()
        harness.session.startSimulatedRead()
        harness.engine.callbacks!!.onVoiceUnavailable("Voice pack removed")
        harness.scheduler.advanceBy(500L)

        assertEquals(Screen.IDLE, harness.session.state.value.screen)
        assertFalse(harness.session.state.value.tasksEnabled)
        assertFalse(harness.session.state.value.canRepeat)
        assertTrue(harness.engine.spoken.isEmpty())
    }

    private class IntegratedHarness(voiceTag: String? = null) {
        val engine = FakeSpeechEngine()
        val audioFocus = FakeAudioFocusController()
        val scheduler = FakeDelayedScheduler()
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
            }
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

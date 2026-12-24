package dev.drishti.app.speech

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeechCoordinatorTest {

    @Test
    fun waitsQuietDelayAcquiresFocusAndReleasesOnCompletion() {
        val harness = SpeechHarness(quietDelayMs = 250L)

        harness.coordinator.speak(generation = 1L, text = "Hello")
        assertEquals(1, harness.audioFocus.requests)
        assertEquals(0, harness.audioFocus.abandons)
        assertTrue(harness.engine.spoken.isEmpty())

        harness.scheduler.advanceBy(249L)
        assertTrue(harness.engine.spoken.isEmpty())

        harness.scheduler.advanceBy(1L)
        assertEquals(1, harness.engine.spoken.size)
        val (utteranceId, text) = harness.engine.spoken.single()
        assertEquals("Hello", text)

        harness.engine.callbacks!!.onUtteranceStarted(utteranceId)
        harness.engine.callbacks!!.onUtteranceCompleted(utteranceId)

        assertEquals(1, harness.audioFocus.abandons)
        assertEquals(
            listOf(
                SpeechEvent.Started(utteranceId, 1L),
                SpeechEvent.Completed(utteranceId, 1L),
            ),
            harness.events,
        )
    }

    @Test
    fun stopDuringQuietDelayPreventsEngineSpeakAndAbandonsFocus() {
        val harness = SpeechHarness(quietDelayMs = 250L)

        harness.coordinator.speak(generation = 2L, text = "Delayed sentence")
        harness.scheduler.advanceBy(100L)
        harness.coordinator.stop()
        harness.scheduler.advanceBy(500L)

        assertTrue(harness.engine.spoken.isEmpty())
        assertEquals(1, harness.audioFocus.abandons)
        assertTrue(harness.events.isEmpty())
    }

    @Test
    fun ignoresStaleCallbacksFromPreviousUtteranceOrAfterStop() {
        val harness = SpeechHarness(quietDelayMs = 0L)

        harness.coordinator.speak(generation = 1L, text = "First")
        harness.scheduler.advanceBy(0L)
        val firstId = harness.engine.spoken.first().first

        harness.coordinator.speak(generation = 2L, text = "Second")
        harness.scheduler.advanceBy(0L)
        val secondId = harness.engine.spoken.last().first

        // Late callbacks from first utterance must be dropped completely.
        harness.engine.callbacks!!.onUtteranceStarted(firstId)
        harness.engine.callbacks!!.onUtteranceCompleted(firstId)
        assertTrue(harness.events.isEmpty())
        assertEquals(0, harness.audioFocus.abandons)

        // Stop ignores late callback from second utterance too.
        harness.coordinator.stop()
        harness.engine.callbacks!!.onUtteranceCompleted(secondId)
        harness.engine.callbacks!!.onUtteranceError(secondId)
        assertTrue(harness.events.isEmpty())
        assertEquals(1, harness.audioFocus.abandons)
    }

    @Test
    fun ignoresSynchronousCallbackFiredInsideEngineStop() {
        val harness = SpeechHarness(quietDelayMs = 0L)
        var lastId = ""
        harness.engine.onStopHook = {
            if (lastId.isNotEmpty()) {
                harness.engine.callbacks?.onUtteranceError(lastId)
            }
        }

        harness.coordinator.speak(generation = 1L, text = "Speaking")
        harness.scheduler.advanceBy(0L)
        lastId = harness.engine.spoken.single().first

        harness.coordinator.stop()
        assertTrue(harness.events.isEmpty())
    }

    @Test
    fun audioFocusDeniedFailsWithoutSpeaking() {
        val harness = SpeechHarness(quietDelayMs = 0L)
        harness.audioFocus.grant = false

        harness.coordinator.speak(generation = 3L, text = "Blocked")
        harness.scheduler.advanceBy(500L)

        assertTrue(harness.engine.spoken.isEmpty())
        val failure = harness.events.single() as SpeechEvent.UtteranceFailed
        assertEquals(3L, failure.generation)
        assertEquals(SpeechFailure.AUDIO_FOCUS_DENIED, failure.failure)
    }

    @Test
    fun engineSpeakFailureEmitsErrorAndAbandonsFocus() {
        val harness = SpeechHarness(quietDelayMs = 0L)
        harness.engine.queueResult = false

        harness.coordinator.speak(generation = 4L, text = "Fail")
        harness.scheduler.advanceBy(0L)

        val failure = harness.events.single() as SpeechEvent.UtteranceFailed
        assertEquals(SpeechFailure.SYNTHESIS_ERROR, failure.failure)
        assertEquals(1, harness.audioFocus.abandons)
    }

    @Test
    fun releaseStopsEngineAbandonsFocusAndReleasesEngine() {
        val harness = SpeechHarness(quietDelayMs = 250L)

        harness.coordinator.speak(generation = 1L, text = "Active")
        harness.coordinator.release()
        harness.scheduler.advanceBy(500L)

        assertFalse(harness.engine.spoken.isNotEmpty())
        assertTrue(harness.engine.released)
        assertEquals(1, harness.audioFocus.abandons)
    }

    private class SpeechHarness(quietDelayMs: Long) {
        val engine = FakeSpeechEngine()
        val audioFocus = FakeAudioFocusController()
        val scheduler = FakeDelayedScheduler()
        val events = mutableListOf<SpeechEvent>()
        val coordinator = SpeechCoordinator(
            engine = engine,
            audioFocus = audioFocus,
            scheduler = scheduler,
            onEvent = { events.add(it) },
            quietDelayMs = quietDelayMs,
        ).also { it.initialize() }
    }
}

class FakeSpeechEngine : SpeechEngine {
    var callbacks: SpeechEngineCallbacks? = null
    val spoken = mutableListOf<Pair<String, String>>()
    var stopCount = 0
    var recheckCount = 0
    var released = false
    var queueResult = true
    var onStopHook: (() -> Unit)? = null

    override fun initialize(callbacks: SpeechEngineCallbacks) {
        this.callbacks = callbacks
    }

    override fun recheckVoice() {
        recheckCount += 1
    }

    override fun speak(utteranceId: String, text: String): Boolean {
        spoken.add(utteranceId to text)
        return queueResult
    }

    override fun stop() {
        stopCount += 1
        onStopHook?.invoke()
    }

    override fun release() {
        released = true
    }
}

class FakeAudioFocusController : AudioFocusController {
    var grant = true
    var requests = 0
    var abandons = 0

    override fun requestTransientFocus(): Boolean {
        requests += 1
        return grant
    }

    override fun abandonFocus() {
        abandons += 1
    }
}

class FakeDelayedScheduler : DelayedScheduler {
    private data class Task(val runAtMs: Long, val action: () -> Unit, var cancelled: Boolean = false)

    private var nowMs = 0L
    private val tasks = mutableListOf<Task>()

    override fun schedule(delayMs: Long, action: () -> Unit): Cancellable {
        val task = Task(runAtMs = nowMs + delayMs, action = action)
        tasks.add(task)
        return object : Cancellable {
            override fun cancel() {
                task.cancelled = true
            }
        }
    }

    fun advanceBy(deltaMs: Long) {
        nowMs += deltaMs
        while (true) {
            val next = tasks
                .filter { !it.cancelled && it.runAtMs <= nowMs }
                .minByOrNull { it.runAtMs } ?: break
            next.cancelled = true
            next.action()
        }
    }
}

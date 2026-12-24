package dev.drishti.app.speech

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import android.util.Log

/**
 * Android adapter for local `TextToSpeech`, `AudioFocusRequest`, and main-thread delayed scheduling.
 * Never logs recognised text, transcripts, or personal identifiers (DATA-1).
 */
class AndroidSpeechBridge(
    context: Context,
    private val onAudioFocusLost: () -> Unit,
) : SpeechEngine, AudioFocusController, DelayedScheduler {

    private val appContext = context.applicationContext
    private val mainHandler = Handler(Looper.getMainLooper())
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private val speechAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private val focusChangeListener = AudioManager.OnAudioFocusChangeListener { change ->
        if (change == AudioManager.AUDIOFOCUS_LOSS || change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) {
            mainHandler.post { onAudioFocusLost() }
        }
    }

    private val focusRequest: AudioFocusRequest =
        AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(speechAttributes)
            .setAcceptsDelayedFocusGain(false)
            .setWillPauseWhenDucked(false)
            .setOnAudioFocusChangeListener(focusChangeListener, mainHandler)
            .build()

    private var callbacks: SpeechEngineCallbacks? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var released = false
    private var hasAudioFocus = false

    override fun initialize(callbacks: SpeechEngineCallbacks) {
        this.callbacks = callbacks
        if (released) return
        createEngine()
    }

    override fun recheckVoice() {
        if (released) return
        if (!ttsReady || tts == null) {
            safeShutdownEngine()
            createEngine()
            return
        }
        applyPreferredOfflineEnglishVoice(tts!!)
    }

    override fun speak(utteranceId: String, text: String): Boolean {
        val engine = tts ?: return false
        if (!ttsReady || released) return false

        val params = Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceId)
        }
        val result = engine.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
        return result == TextToSpeech.SUCCESS
    }

    override fun stop() {
        tts?.stop()
    }

    override fun release() {
        released = true
        abandonFocus()
        safeShutdownEngine()
        mainHandler.removeCallbacksAndMessages(null)
    }

    override fun requestTransientFocus(): Boolean {
        val outcome = audioManager.requestAudioFocus(focusRequest)
        hasAudioFocus = outcome == AudioManager.AUDIOFOCUS_REQUEST_GRANTED
        return hasAudioFocus
    }

    override fun abandonFocus() {
        if (!hasAudioFocus) return
        hasAudioFocus = false
        audioManager.abandonAudioFocusRequest(focusRequest)
    }

    override fun schedule(delayMs: Long, action: () -> Unit): Cancellable {
        val runnable = Runnable { action() }
        mainHandler.postDelayed(runnable, delayMs)
        return object : Cancellable {
            override fun cancel() {
                mainHandler.removeCallbacks(runnable)
            }
        }
    }

    private fun createEngine() {
        ttsReady = false
        var instance: TextToSpeech? = null
        instance = TextToSpeech(appContext) { status ->
            mainHandler.post {
                if (released || tts !== instance) return@post
                if (status != TextToSpeech.SUCCESS) {
                    ttsReady = false
                    Log.w(TAG, "TTS init failed status=$status")
                    callbacks?.onEngineError("Speech engine could not start. Check phone Text-to-speech settings and retry.")
                    return@post
                }
                val engine = instance ?: return@post
                engine.setAudioAttributes(speechAttributes)
                engine.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        val id = utteranceId ?: return
                        mainHandler.post { callbacks?.onUtteranceStarted(id) }
                    }

                    override fun onDone(utteranceId: String?) {
                        val id = utteranceId ?: return
                        mainHandler.post { callbacks?.onUtteranceCompleted(id) }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        val id = utteranceId ?: return
                        mainHandler.post { callbacks?.onUtteranceError(id) }
                    }

                    override fun onError(utteranceId: String?, errorCode: Int) {
                        val id = utteranceId ?: return
                        mainHandler.post { callbacks?.onUtteranceError(id) }
                    }
                })
                ttsReady = true
                applyPreferredOfflineEnglishVoice(engine)
            }
        }
        tts = instance
    }

    private fun applyPreferredOfflineEnglishVoice(engine: TextToSpeech) {
        val rawVoices: Set<Voice> = try {
            engine.voices.orEmpty()
        } catch (t: RuntimeException) {
            Log.w(TAG, "Failed to query TTS voices: ${t.javaClass.simpleName}")
            callbacks?.onEngineError("Could not inspect installed offline voices. Check TTS settings and retry.")
            return
        }

        val descriptorsById = LinkedHashMap<String, Voice>(rawVoices.size)
        val descriptors = rawVoices.map { voice ->
            val locale = voice.locale
            val notInstalled = voice.features?.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED) == true
            val descriptor = VoiceDescriptor(
                id = voice.name,
                language = locale?.language.orEmpty(),
                country = locale?.country.orEmpty(),
                quality = voice.quality,
                networkRequired = voice.isNetworkConnectionRequired,
                notInstalled = notInstalled,
            )
            descriptorsById[descriptor.id] = voice
            descriptor
        }

        val ranked = VoicePolicy.rankOfflineEnglishVoices(descriptors)
        for (candidate in ranked) {
            val androidVoice = descriptorsById[candidate.id] ?: continue
            val applyResult = try {
                engine.setVoice(androidVoice)
            } catch (t: RuntimeException) {
                Log.w(TAG, "setVoice threw ${t.javaClass.simpleName} for ${candidate.localeTag}")
                TextToSpeech.ERROR
            }
            if (applyResult == TextToSpeech.SUCCESS) {
                val enginePkg = try {
                    engine.defaultEngine
                } catch (_: RuntimeException) {
                    null
                }
                // Log locale tag and engine package only — never spoken text or user identifiers.
                Log.i(TAG, "Selected offline voice locale=${candidate.localeTag} engine=$enginePkg")
                callbacks?.onVoiceReady(voiceTag = candidate.localeTag, enginePackage = enginePkg)
                return
            }
        }

        Log.w(TAG, "No installed offline English voice found (totalVoices=${rawVoices.size})")
        callbacks?.onVoiceUnavailable(
            "No installed offline English voice was found. Open TTS settings to download English (India) or English (United States), then press Retry."
        )
    }

    private fun safeShutdownEngine() {
        ttsReady = false
        val previous = tts
        tts = null
        if (previous != null) {
            try {
                previous.stop()
                previous.shutdown()
            } catch (_: RuntimeException) {
                // Best-effort cleanup during teardown.
            }
        }
    }

    companion object {
        private const val TAG = "DrishtiSpeech"
    }
}

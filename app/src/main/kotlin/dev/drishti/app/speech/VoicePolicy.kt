package dev.drishti.app.speech

/**
 * Platform-independent description of a local TTS voice for deterministic selection tests.
 * Never holds spoken content or user identifiers.
 */
data class VoiceDescriptor(
    val id: String,
    val language: String,
    val country: String,
    val quality: Int,
    val networkRequired: Boolean,
    val notInstalled: Boolean,
) {
    /** Compact non-personal locale tag suitable for UI status and diagnostics (e.g., "en-IN"). */
    val localeTag: String
        get() = if (country.isBlank()) language.lowercase() else "${language.lowercase()}-${country.uppercase()}"
}

/**
 * Enforces D17 / SYS-1 offline English voice selection priority:
 * 1. Installed offline `en-IN`
 * 2. Installed offline `en-US`
 * 3. Any other installed offline `en` / `en-*` voice
 * Network-required and uninstalled voices are never selected.
 */
object VoicePolicy {
    fun rankOfflineEnglishVoices(voices: Collection<VoiceDescriptor>): List<VoiceDescriptor> {
        return voices
            .asSequence()
            .filter(::isEligibleOfflineEnglish)
            .sortedWith(
                compareBy<VoiceDescriptor>(::localePriority)
                    .thenByDescending { it.quality }
                    .thenBy { it.id }
            )
            .toList()
    }

    fun selectOfflineEnglishVoice(voices: Collection<VoiceDescriptor>): VoiceDescriptor? {
        return rankOfflineEnglishVoices(voices).firstOrNull()
    }

    private fun isEligibleOfflineEnglish(voice: VoiceDescriptor): Boolean {
        return voice.language.equals("en", ignoreCase = true) &&
            !voice.networkRequired &&
            !voice.notInstalled
    }

    private fun localePriority(voice: VoiceDescriptor): Int {
        val country = voice.country.uppercase()
        return when (country) {
            "IN" -> 0
            "US" -> 1
            else -> 2
        }
    }
}

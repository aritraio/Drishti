package dev.drishti.app.speech

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VoicePolicyTest {

    @Test
    fun prefersOfflineEnInOverEnUsAndOtherEnglish() {
        val voices = listOf(
            voice(id = "gb", language = "en", country = "GB", quality = 500),
            voice(id = "us", language = "en", country = "US", quality = 400),
            voice(id = "in", language = "en", country = "IN", quality = 300),
        )

        val selected = VoicePolicy.selectOfflineEnglishVoice(voices)
        assertEquals("in", selected?.id)
        assertEquals("en-IN", selected?.localeTag)
    }

    @Test
    fun fallsBackToOfflineEnUsWhenEnInIsNetworkOrMissing() {
        val voices = listOf(
            voice(id = "in-net", language = "en", country = "IN", networkRequired = true),
            voice(id = "in-missing", language = "en", country = "IN", notInstalled = true),
            voice(id = "us-offline", language = "en", country = "US"),
            voice(id = "gb-offline", language = "en", country = "GB"),
        )

        val selected = VoicePolicy.selectOfflineEnglishVoice(voices)
        assertEquals("us-offline", selected?.id)
        assertEquals("en-US", selected?.localeTag)
    }

    @Test
    fun fallsBackToOtherOfflineEnglishVoiceWhenInAndUsUnavailable() {
        val voices = listOf(
            voice(id = "en-plain", language = "en", country = ""),
            voice(id = "gb", language = "en", country = "GB", quality = 400),
            voice(id = "hi", language = "hi", country = "IN", quality = 500),
        )

        val selected = VoicePolicy.selectOfflineEnglishVoice(voices)
        assertEquals("gb", selected?.id)
        assertEquals("en-GB", selected?.localeTag)
    }

    @Test
    fun ignoresNonEnglishNetworkAndUninstalledVoices() {
        val voices = listOf(
            voice(id = "hi-in", language = "hi", country = "IN"),
            voice(id = "bn-in", language = "bn", country = "IN"),
            voice(id = "fr-fr", language = "fr", country = "FR"),
            voice(id = "en-us-net", language = "en", country = "US", networkRequired = true),
            voice(id = "en-in-missing", language = "en", country = "IN", notInstalled = true),
        )

        assertNull(VoicePolicy.selectOfflineEnglishVoice(voices))
    }

    @Test
    fun ranksByQualityDescendingThenIdAscendingWithinSameLocale() {
        val voices = listOf(
            voice(id = "in-b", language = "en", country = "IN", quality = 400),
            voice(id = "in-a", language = "en", country = "IN", quality = 400),
            voice(id = "in-low", language = "en", country = "IN", quality = 300),
        )

        val rankedIds = VoicePolicy.rankOfflineEnglishVoices(voices).map { it.id }
        assertEquals(listOf("in-a", "in-b", "in-low"), rankedIds)
    }

    private fun voice(
        id: String,
        language: String,
        country: String,
        quality: Int = 300,
        networkRequired: Boolean = false,
        notInstalled: Boolean = false,
    ) = VoiceDescriptor(
        id = id,
        language = language,
        country = country,
        quality = quality,
        networkRequired = networkRequired,
        notInstalled = notInstalled,
    )
}

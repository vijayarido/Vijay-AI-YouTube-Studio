package com.vijayai.studio.core.ai

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProviderCatalogTest {

    @Test
    fun maskKeyHidesTheKeyBody() {
        assertEquals("••••7f2a", ProviderCatalog.maskKey("sk-1234567f2a"))
        assertEquals("••••", ProviderCatalog.maskKey("abcd"))
        assertEquals("", ProviderCatalog.maskKey(""))
    }

    @Test
    fun normalizeBaseUrlTrimsSpacesAndTrailingSlash() {
        assertEquals(
            "https://api.groq.com/openai/v1",
            ProviderCatalog.normalizeBaseUrl(" https://api.groq.com/openai/v1/ ")
        )
    }

    @Test
    fun baseUrlValidationAcceptsHttpsAndRejectsGarbage() {
        assertTrue(ProviderCatalog.isValidBaseUrl("https://example.com/v1"))
        assertTrue(ProviderCatalog.isValidBaseUrl("http://localhost:11434/v1"))
        assertFalse(ProviderCatalog.isValidBaseUrl("not a url"))
        assertFalse(ProviderCatalog.isValidBaseUrl("ftp://example.com"))
        assertFalse(ProviderCatalog.isValidBaseUrl(""))
    }

    @Test
    fun geminiPresetIgnoresCustomBaseUrl() {
        val preset = ProviderCatalog.presetFor(ProviderId.GEMINI)
        assertEquals(
            preset.defaultBaseUrl,
            ProviderCatalog.resolveBaseUrl(preset, "https://evil.example")
        )
        assertFalse(preset.needsBaseUrl)
    }

    @Test
    fun customPresetUsesNormalizedInput() {
        val preset = ProviderCatalog.presetFor(ProviderId.OPENAI_COMPAT)
        assertTrue(preset.needsBaseUrl)
        assertEquals(
            "https://my.host/v1",
            ProviderCatalog.resolveBaseUrl(preset, "https://my.host/v1/")
        )
    }

    @Test
    fun presetForUnknownKeyFallsBackToGemini() {
        assertEquals(ProviderId.GEMINI, ProviderId.fromKey("nope"))
        assertEquals(ProviderId.GROQ, ProviderId.fromKey("groq"))
    }
}

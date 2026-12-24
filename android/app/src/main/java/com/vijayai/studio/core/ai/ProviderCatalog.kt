package com.vijayai.studio.core.ai

import com.vijayai.studio.R
import java.net.URI

enum class ProviderId(val key: String) {
    GEMINI("gemini"),
    GROQ("groq"),
    OPENROUTER("openrouter"),
    OPENAI_COMPAT("openai_compat");

    companion object {
        fun fromKey(key: String?): ProviderId = entries.firstOrNull { it.key == key } ?: GEMINI
    }
}

data class ProviderPreset(
    val id: ProviderId,
    val displayName: String,
    val defaultBaseUrl: String,
    val needsBaseUrl: Boolean,
    val hintRes: Int
)

/**
 * Static provider metadata only. Model names are never hardcoded: they are always
 * fetched live from the provider with the user's own key.
 */
object ProviderCatalog {

    val presets: List<ProviderPreset> = listOf(
        ProviderPreset(
            id = ProviderId.GEMINI,
            displayName = "Google Gemini",
            defaultBaseUrl = "https://generativelanguage.googleapis.com/v1beta",
            needsBaseUrl = false,
            hintRes = R.string.gemini_key_hint
        ),
        ProviderPreset(
            id = ProviderId.GROQ,
            displayName = "Groq",
            defaultBaseUrl = "https://api.groq.com/openai/v1",
            needsBaseUrl = false,
            hintRes = R.string.groq_key_hint
        ),
        ProviderPreset(
            id = ProviderId.OPENROUTER,
            displayName = "OpenRouter",
            defaultBaseUrl = "https://openrouter.ai/api/v1",
            needsBaseUrl = false,
            hintRes = R.string.openrouter_key_hint
        ),
        ProviderPreset(
            id = ProviderId.OPENAI_COMPAT,
            displayName = "Custom (OpenAI-compatible)",
            defaultBaseUrl = "",
            needsBaseUrl = true,
            hintRes = R.string.custom_key_hint
        )
    )

    fun presetFor(id: ProviderId): ProviderPreset = presets.first { it.id == id }

    fun normalizeBaseUrl(url: String): String = url.trim().trimEnd('/')

    fun resolveBaseUrl(preset: ProviderPreset, input: String): String =
        if (preset.needsBaseUrl) normalizeBaseUrl(input) else preset.defaultBaseUrl

    fun isValidBaseUrl(url: String): Boolean {
        val normalized = normalizeBaseUrl(url)
        return try {
            val uri = URI(normalized)
            (uri.scheme == "https" || uri.scheme == "http") && !uri.host.isNullOrBlank()
        } catch (e: Exception) {
            false
        }
    }

    fun maskKey(key: String): String = when {
        key.isEmpty() -> ""
        key.length <= 4 -> "••••"
        else -> "••••" + key.takeLast(4)
    }
}

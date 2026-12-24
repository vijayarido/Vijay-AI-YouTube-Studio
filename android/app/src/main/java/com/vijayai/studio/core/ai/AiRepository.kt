package com.vijayai.studio.core.ai

import com.vijayai.studio.core.security.KeystoreVault
import com.vijayai.studio.core.settings.SettingsStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Talks to the user's chosen LLM provider to list models and verify the key.
 * The key is sent only to the selected provider over HTTPS. Nothing is logged.
 */
class AiRepository(
    private val settings: SettingsStore,
    private val vault: KeystoreVault
) {

    suspend fun loadPlainKey(): String? = withContext(Dispatchers.IO) {
        val snap = settings.snapshot.first()
        vault.decrypt(snap.encryptedKey)
    }

    suspend fun testConnection(
        preset: ProviderPreset,
        baseUrlInput: String,
        apiKey: String
    ): ConnectionTest = withContext(Dispatchers.IO) {
        val base = ProviderCatalog.resolveBaseUrl(preset, baseUrlInput)
        val url = when (preset.id) {
            ProviderId.GEMINI -> "$base/models?key=${URLEncoder.encode(apiKey, "UTF-8")}"
            else -> "$base/models"
        }
        val started = System.currentTimeMillis()
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 15_000
                readTimeout = 20_000
                setRequestProperty("Accept", "application/json")
                if (preset.id != ProviderId.GEMINI) {
                    setRequestProperty("Authorization", "Bearer $apiKey")
                }
            }
            val code = connection.responseCode
            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
            val body = stream?.bufferedReader()?.use { it.readText() } ?: ""
            if (code !in 200..299) {
                return@withContext ConnectionTest.Failure("HTTP $code ${extractError(body)}".trim())
            }
            val models = parseModels(preset.id, body)
            val elapsed = System.currentTimeMillis() - started
            ConnectionTest.Success(elapsed, models)
        } catch (e: Exception) {
            ConnectionTest.Failure(e.message ?: e.javaClass.simpleName)
        } finally {
            connection?.disconnect()
        }
    }

    fun parseModels(provider: ProviderId, body: String): List<String> {
        return try {
            val root = JSONObject(body)
            when (provider) {
                ProviderId.GEMINI -> {
                    val arr = root.optJSONArray("models") ?: return emptyList()
                    val out = mutableListOf<String>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val methods = obj.optJSONArray("supportedGenerationMethods")
                        val canChat = methods == null || (0 until methods.length())
                            .any { methods.optString(it) == "generateContent" }
                        if (!canChat) continue
                        val name = obj.optString("name").removePrefix("models/")
                        if (name.isNotEmpty()) out.add(name)
                    }
                    out.sorted()
                }
                else -> {
                    val arr = root.optJSONArray("data") ?: return emptyList()
                    val out = mutableListOf<String>()
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val id = obj.optString("id")
                        if (id.isNotEmpty()) out.add(id)
                    }
                    out.sorted()
                }
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun extractError(body: String): String {
        return try {
            val parsed = JSONObject(body)
            val err = parsed.optJSONObject("error")
            val message = err?.optString("message").orEmpty()
            if (message.isNotBlank()) message else body.take(160)
        } catch (e: Exception) {
            body.take(160)
        }
    }
}

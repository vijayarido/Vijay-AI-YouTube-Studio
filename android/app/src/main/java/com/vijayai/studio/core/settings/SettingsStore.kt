package com.vijayai.studio.core.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "vijay_settings")

data class SettingsSnapshot(
    val language: String = "en",
    val onboardingDone: Boolean = false,
    val providerId: String = "gemini",
    val baseUrl: String = "",
    val encryptedKey: String = "",
    val model: String = ""
) {
    val hasKey: Boolean get() = encryptedKey.isNotEmpty()
    val hasUsableAi: Boolean get() = hasKey && model.isNotEmpty()
}

class SettingsStore(context: Context) {

    private val appContext = context.applicationContext

    val snapshot: Flow<SettingsSnapshot> = appContext.dataStore.data.map { p ->
        SettingsSnapshot(
            language = p[KEY_LANGUAGE] ?: "en",
            onboardingDone = p[KEY_ONBOARDING] ?: false,
            providerId = p[KEY_PROVIDER] ?: "gemini",
            baseUrl = p[KEY_BASE_URL] ?: "",
            encryptedKey = p[KEY_CIPHER] ?: "",
            model = p[KEY_MODEL] ?: ""
        )
    }

    suspend fun setLanguage(code: String) {
        appContext.dataStore.edit { it[KEY_LANGUAGE] = code }
    }

    suspend fun setOnboardingDone(done: Boolean) {
        appContext.dataStore.edit { it[KEY_ONBOARDING] = done }
    }

    suspend fun setProvider(providerId: String, baseUrl: String) {
        appContext.dataStore.edit {
            it[KEY_PROVIDER] = providerId
            it[KEY_BASE_URL] = baseUrl
        }
    }

    suspend fun setEncryptedKey(cipher: String) {
        appContext.dataStore.edit { it[KEY_CIPHER] = cipher }
    }

    suspend fun setModel(model: String) {
        appContext.dataStore.edit { it[KEY_MODEL] = model }
    }

    suspend fun clearAiConfig() {
        appContext.dataStore.edit {
            it.remove(KEY_CIPHER)
            it.remove(KEY_MODEL)
            it.remove(KEY_BASE_URL)
            it.remove(KEY_PROVIDER)
        }
    }

    suspend fun clearAll() {
        appContext.dataStore.edit { it.clear() }
    }

    private companion object {
        val KEY_LANGUAGE = stringPreferencesKey("language")
        val KEY_ONBOARDING = booleanPreferencesKey("onboarding_done")
        val KEY_PROVIDER = stringPreferencesKey("provider_id")
        val KEY_BASE_URL = stringPreferencesKey("base_url")
        val KEY_CIPHER = stringPreferencesKey("api_key_cipher")
        val KEY_MODEL = stringPreferencesKey("model")
    }
}

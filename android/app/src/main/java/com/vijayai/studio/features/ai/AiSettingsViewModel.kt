package com.vijayai.studio.features.ai

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.vijayai.studio.R
import com.vijayai.studio.VijayApp
import com.vijayai.studio.core.ai.ConnectionTest
import com.vijayai.studio.core.ai.ProviderCatalog
import com.vijayai.studio.core.ai.ProviderId
import com.vijayai.studio.core.ai.ProviderPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed interface UiMessage {
    data class Error(val resId: Int) : UiMessage
    data class Info(val resId: Int) : UiMessage
    data class RawError(val text: String) : UiMessage
}

data class AiUiState(
    val loaded: Boolean = false,
    val provider: ProviderId = ProviderId.GEMINI,
    val baseUrlInput: String = "",
    val keyInput: String = "",
    val showKey: Boolean = false,
    val savedKeyMask: String = "",
    val hasSavedKey: Boolean = false,
    val testing: Boolean = false,
    val tested: Boolean = false,
    val testResult: ConnectionTest? = null,
    val models: List<String> = emptyList(),
    val selectedModel: String = "",
    val showModelPicker: Boolean = false,
    val message: UiMessage? = null
)

class AiSettingsViewModel(application: Application) : AndroidViewModel(application) {

    private val graph = (application as VijayApp).graph

    private val _state = MutableStateFlow(AiUiState())
    val state: StateFlow<AiUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val snap = graph.settings.snapshot.first()
            val plain = graph.aiRepository.loadPlainKey().orEmpty()
            val preset = ProviderCatalog.presetFor(ProviderId.fromKey(snap.providerId))
            _state.value = AiUiState(
                loaded = true,
                provider = preset.id,
                baseUrlInput = if (preset.needsBaseUrl) snap.baseUrl else "",
                keyInput = plain,
                savedKeyMask = ProviderCatalog.maskKey(plain),
                hasSavedKey = snap.hasKey,
                selectedModel = snap.model
            )
        }
    }

    fun selectProvider(preset: ProviderPreset) {
        _state.value = _state.value.copy(
            provider = preset.id,
            baseUrlInput = if (preset.needsBaseUrl) _state.value.baseUrlInput else "",
            testResult = null,
            tested = false,
            models = emptyList(),
            selectedModel = "",
            showModelPicker = false
        )
    }

    fun setBaseUrl(value: String) {
        _state.value = _state.value.copy(baseUrlInput = value)
    }

    fun setKey(value: String) {
        _state.value = _state.value.copy(keyInput = value)
    }

    fun toggleShowKey() {
        _state.value = _state.value.copy(showKey = !_state.value.showKey)
    }

    fun setSelectedModel(model: String) {
        _state.value = _state.value.copy(selectedModel = model, showModelPicker = false)
    }

    fun openModelPicker() {
        if (_state.value.models.isNotEmpty()) {
            _state.value = _state.value.copy(showModelPicker = true)
        }
    }

    fun closeModelPicker() {
        _state.value = _state.value.copy(showModelPicker = false)
    }

    fun testConnection() {
        val s = _state.value
        if (s.testing) return
        val preset = ProviderCatalog.presetFor(s.provider)
        val key = s.keyInput.trim()
        if (key.isEmpty()) {
            _state.value = s.copy(message = UiMessage.Error(R.string.error_key_empty))
            return
        }
        val base = ProviderCatalog.resolveBaseUrl(preset, s.baseUrlInput)
        if (preset.needsBaseUrl && !ProviderCatalog.isValidBaseUrl(base)) {
            _state.value = s.copy(message = UiMessage.Error(R.string.error_base_url))
            return
        }
        _state.value = s.copy(testing = true, tested = false, testResult = null, message = null)
        viewModelScope.launch {
            val result = graph.aiRepository.testConnection(preset, base, key)
            val cur = _state.value
            _state.value = when (result) {
                is ConnectionTest.Success -> {
                    val models = result.models
                    val chosen = if (cur.selectedModel.isNotEmpty() && models.contains(cur.selectedModel)) {
                        cur.selectedModel
                    } else {
                        models.firstOrNull() ?: ""
                    }
                    cur.copy(
                        testing = false,
                        tested = true,
                        testResult = result,
                        models = models,
                        selectedModel = chosen
                    )
                }
                is ConnectionTest.Failure -> cur.copy(
                    testing = false,
                    tested = true,
                    testResult = result,
                    models = emptyList()
                )
            }
        }
    }

    fun save() {
        val s = _state.value
        val preset = ProviderCatalog.presetFor(s.provider)
        val key = s.keyInput.trim()
        if (key.isEmpty()) {
            _state.value = s.copy(message = UiMessage.Error(R.string.error_key_empty))
            return
        }
        val base = ProviderCatalog.resolveBaseUrl(preset, s.baseUrlInput)
        if (preset.needsBaseUrl && !ProviderCatalog.isValidBaseUrl(base)) {
            _state.value = s.copy(message = UiMessage.Error(R.string.error_base_url))
            return
        }
        viewModelScope.launch {
            val cipher = graph.vault.encrypt(key)
            if (cipher == null) {
                _state.value = _state.value.copy(
                    message = UiMessage.RawError("Could not encrypt the key on this device.")
                )
                return@launch
            }
            graph.settings.setProvider(preset.id.key, base)
            graph.settings.setEncryptedKey(cipher)
            graph.settings.setModel(s.selectedModel)
            _state.value = _state.value.copy(
                hasSavedKey = true,
                savedKeyMask = ProviderCatalog.maskKey(key),
                message = UiMessage.Info(R.string.saved_ok)
            )
        }
    }

    fun deleteKey() {
        viewModelScope.launch {
            graph.vault.deleteKey()
            graph.settings.clearAiConfig()
            _state.value = _state.value.copy(
                keyInput = "",
                savedKeyMask = "",
                hasSavedKey = false,
                selectedModel = "",
                models = emptyList(),
                testResult = null,
                tested = false,
                message = UiMessage.Info(R.string.key_deleted)
            )
        }
    }

    fun consumeMessage() {
        _state.value = _state.value.copy(message = null)
    }
}

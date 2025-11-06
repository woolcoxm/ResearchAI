package com.example.researchai.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.researchai.security.ApiKeyType
import com.example.researchai.security.SecureKeyManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

// Sealed class to represent all possible user actions on the screen
sealed class ApiKeyEvent {
    data class UpdateSerperKey(val key: String) : ApiKeyEvent()
    data class UpdateDeepSeekKey(val key: String) : ApiKeyEvent()
    object SaveSerperKey : ApiKeyEvent()
    object SaveDeepSeekKey : ApiKeyEvent()
    object DeleteSerperKey : ApiKeyEvent()
    object DeleteDeepSeekKey : ApiKeyEvent()
    object ClearAllKeys : ApiKeyEvent()
}

// Data class to hold all the state for the UI
data class ApiKeyUiState(
    val isLoading: Boolean = true,
    val hasSerperKey: Boolean = false,
    val hasDeepSeekKey: Boolean = false,
    val serperApiKey: String = "",
    val deepSeekApiKey: String = ""
)

@HiltViewModel
class ApiKeyViewModel @Inject constructor(
    private val secureKeyManager: SecureKeyManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ApiKeyUiState())
    val uiState = _uiState.asStateFlow()

    private val _snackbarEvent = Channel<String>()
    val snackbarEvent = _snackbarEvent.receiveAsFlow()

    init {
        loadKeyStatus()
    }

    // Single entry point for all user actions
    fun onEvent(event: ApiKeyEvent) {
        when (event) {
            is ApiKeyEvent.UpdateSerperKey -> _uiState.update { it.copy(serperApiKey = event.key) }
            is ApiKeyEvent.UpdateDeepSeekKey -> _uiState.update { it.copy(deepSeekApiKey = event.key) }
            is ApiKeyEvent.SaveSerperKey -> storeApiKey(ApiKeyType.SERPER, _uiState.value.serperApiKey)
            is ApiKeyEvent.SaveDeepSeekKey -> storeApiKey(ApiKeyType.DEEPSEEK, _uiState.value.deepSeekApiKey)
            is ApiKeyEvent.DeleteSerperKey -> deleteApiKey(ApiKeyType.SERPER)
            is ApiKeyEvent.DeleteDeepSeekKey -> deleteApiKey(ApiKeyType.DEEPSEEK)
            is ApiKeyEvent.ClearAllKeys -> clearAllKeys()
        }
    }

    private fun loadKeyStatus() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            secureKeyManager.isInitialized.first { it } // Wait for initialization

            val hasSerper = secureKeyManager.hasApiKey(ApiKeyType.SERPER)
            val hasDeepSeek = secureKeyManager.hasApiKey(ApiKeyType.DEEPSEEK)

            _uiState.update {
                it.copy(
                    isLoading = false,
                    hasSerperKey = hasSerper,
                    hasDeepSeekKey = hasDeepSeek
                )
            }
        }
    }

    private fun storeApiKey(keyType: ApiKeyType, apiKey: String) {
        if (apiKey.isBlank()) {
            sendSnackbarMessage("Please enter an API key")
            return
        }
        viewModelScope.launch {
            secureKeyManager.storeApiKey(keyType, apiKey)
            _uiState.update {
                when (keyType) {
                    ApiKeyType.SERPER -> it.copy(serperApiKey = "", hasSerperKey = true)
                    ApiKeyType.DEEPSEEK -> it.copy(deepSeekApiKey = "", hasDeepSeekKey = true)
                }
            }
            sendSnackbarMessage("${keyType.name} API key saved securely")
        }
    }

    private fun deleteApiKey(keyType: ApiKeyType) {
        viewModelScope.launch {
            secureKeyManager.deleteApiKey(keyType)
            loadKeyStatus() // Reload status for all keys
            sendSnackbarMessage("${keyType.name} API key deleted")
        }
    }

    private fun clearAllKeys() {
        viewModelScope.launch {
            secureKeyManager.clearAllKeys()
            loadKeyStatus()
            sendSnackbarMessage("All API keys cleared")
        }
    }

    private fun sendSnackbarMessage(message: String) {
        viewModelScope.launch {
            _snackbarEvent.send(message)
        }
    }
}

package com.example.researchai.security

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecureKeyManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val keyCache = ConcurrentHashMap<ApiKeyType, String>()
    private val _isInitialized = MutableStateFlow(false)
    val isInitialized = _isInitialized.asStateFlow()

    private var encryptedPrefs: SharedPreferences? = null

    fun initialize() {
        applicationScope.launch {
            getEncryptedPrefs() // Initialize on a background thread
            loadKeysIntoCache()
            _isInitialized.value = true
        }
    }

    private suspend fun getEncryptedPrefs(): SharedPreferences {
        return encryptedPrefs ?: withContext(Dispatchers.IO) {
            val masterKey = MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build()

            EncryptedSharedPreferences.create(
                context,
                "secure_api_keys",
                masterKey,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            ).also { encryptedPrefs = it }
        }
    }

    private suspend fun loadKeysIntoCache() {
        val prefs = getEncryptedPrefs()
        withContext(Dispatchers.IO) {
            for (keyType in ApiKeyType.values()) {
                prefs.getString(getKeyName(keyType), null)?.let { keyCache[keyType] = it }
            }
        }
    }

    fun getApiKeyFromCache(keyType: ApiKeyType): String? {
        return keyCache[keyType]
    }

    suspend fun storeApiKey(keyType: ApiKeyType, apiKey: String) {
        keyCache[keyType] = apiKey
        withContext(Dispatchers.IO) {
            getEncryptedPrefs().edit().putString(getKeyName(keyType), apiKey).apply()
        }
    }

    suspend fun deleteApiKey(keyType: ApiKeyType) {
        keyCache.remove(keyType)
        withContext(Dispatchers.IO) {
            getEncryptedPrefs().edit().remove(getKeyName(keyType)).apply()
        }
    }

    suspend fun hasApiKey(keyType: ApiKeyType): Boolean {
        // Use the cache for hasApiKey to avoid I/O
        return keyCache.containsKey(keyType)
    }

    suspend fun clearAllKeys() {
        keyCache.clear()
        withContext(Dispatchers.IO) {
            getEncryptedPrefs().edit().clear().apply()
        }
    }

    private fun getKeyName(keyType: ApiKeyType): String {
        return when (keyType) {
            ApiKeyType.SERPER -> "serper_api_key"
            ApiKeyType.DEEPSEEK -> "deepseek_api_key"
        }
    }
}

enum class ApiKeyType {
    SERPER,
    DEEPSEEK
}

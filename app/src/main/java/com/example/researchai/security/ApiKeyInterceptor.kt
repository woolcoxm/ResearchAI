package com.example.researchai.security

import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiKeyInterceptor @Inject constructor(
    private val secureKeyManager: SecureKeyManager
) : Interceptor {

    companion object {
        private const val HEADER_X_API_KEY = "X-API-KEY"
        private const val HEADER_AUTHORIZATION = "Authorization"
        private const val BEARER_PREFIX = "Bearer "
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        val url = originalRequest.url.toString()

        val apiKeyType = when {
            url.contains("serper.dev", ignoreCase = true) -> ApiKeyType.SERPER
            url.contains("deepseek.com", ignoreCase = true) -> ApiKeyType.DEEPSEEK
            else -> null
        }

        val apiKey = apiKeyType?.let {
            secureKeyManager.getApiKeyFromCache(it)
        }

        val newRequest = if (apiKey != null) {
            originalRequest.newBuilder().apply {
                when (apiKeyType) {
                    ApiKeyType.SERPER -> addHeader(HEADER_X_API_KEY, apiKey)
                    ApiKeyType.DEEPSEEK -> addHeader(HEADER_AUTHORIZATION, "$BEARER_PREFIX$apiKey")
                    else -> {}
                }
            }.build()
        } else {
            originalRequest
        }

        return chain.proceed(newRequest)
    }
}

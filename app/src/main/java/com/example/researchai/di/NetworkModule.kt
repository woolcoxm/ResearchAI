package com.example.researchai.di

import android.content.Context
import com.example.researchai.data.api.DeepSeekApi
import com.example.researchai.data.api.SerperApi
import com.example.researchai.data.model.DetailedAnalysisAdapter
import com.example.researchai.data.model.KeyPointsAdapter
import com.example.researchai.data.repository.SimpleResearchRepository
import com.example.researchai.security.ApiKeyInterceptor
import com.example.researchai.security.SecureKeyManager
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.create
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideMoshi(): Moshi {
        return Moshi.Builder()
            .add(KeyPointsAdapter())
            .add(DetailedAnalysisAdapter())
            .add(KotlinJsonAdapterFactory())
            .build()
    }

    @Provides
    @Singleton
    fun provideSecureKeyManager(@ApplicationContext context: Context): SecureKeyManager {
        return SecureKeyManager(context)
    }

    @Provides
    @Singleton
    fun provideApiKeyInterceptor(secureKeyManager: SecureKeyManager): ApiKeyInterceptor {
        return ApiKeyInterceptor(secureKeyManager)
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        apiKeyInterceptor: ApiKeyInterceptor
    ): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }

        return OkHttpClient.Builder()
            .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(120, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .addInterceptor(apiKeyInterceptor) // Secure API key injection
            .addInterceptor { chain ->
                try {
                    chain.proceed(chain.request())
                } catch (e: Exception) {
                    throw when (e) {
                        is java.net.SocketTimeoutException ->
                            java.io.IOException("Request timeout. Please check your connection and try again.")
                        is java.net.UnknownHostException ->
                            java.io.IOException("No internet connection. Please check your network settings.")
                        else -> e
                    }
                }
            }
            .build()
    }

    @Provides
    @Singleton
    fun provideSerperApi(okHttpClient: OkHttpClient, moshi: Moshi): SerperApi {
        return Retrofit.Builder()
            .baseUrl("https://google.serper.dev/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create<SerperApi>()
    }

    @Provides
    @Singleton
    fun provideDeepSeekApi(okHttpClient: OkHttpClient, moshi: Moshi): DeepSeekApi {
        return Retrofit.Builder()
            .baseUrl("https://api.deepseek.com/v1/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create<DeepSeekApi>()
    }

    @Provides
    @Singleton
    fun provideSimpleResearchRepository(
        serperApi: SerperApi,
        deepSeekApi: DeepSeekApi,
        secureKeyManager: SecureKeyManager,
        moshi: Moshi
    ): SimpleResearchRepository {
        return SimpleResearchRepository(serperApi, deepSeekApi, secureKeyManager, moshi)
    }
}

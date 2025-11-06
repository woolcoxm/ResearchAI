package com.example.researchai

import android.app.Application
import com.example.researchai.security.SecureKeyManager
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class ResearchAIApplication : Application() {

    @Inject
    lateinit var secureKeyManager: SecureKeyManager

    override fun onCreate() {
        super.onCreate()
        // Proactively initialize the SecureKeyManager
        secureKeyManager.initialize()
    }
}

package com.example.di

import android.content.Context
import com.example.ai.AiAssistantRepository
import com.example.data.BrowserRepository
import com.example.data.OmniDatabase
import com.example.data.PreferencesRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext
    val database: OmniDatabase by lazy { OmniDatabase.getInstance(appContext) }
    val browserRepository: BrowserRepository by lazy { BrowserRepository(database) }
    val preferencesRepository: PreferencesRepository by lazy { PreferencesRepository(appContext) }
    val aiAssistantRepository: AiAssistantRepository by lazy { AiAssistantRepository() }
}

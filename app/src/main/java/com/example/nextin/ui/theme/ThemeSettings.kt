package com.example.nextin.ui.theme

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode { SYSTEM, LIGHT, DARK }

class ThemeSettings private constructor(context: Context) {
    private val prefs = context.getSharedPreferences("theme_settings", Context.MODE_PRIVATE)
    private val current = MutableStateFlow(read())
    val mode: StateFlow<ThemeMode> = current.asStateFlow()
    private val colourBlindState = MutableStateFlow(prefs.getBoolean(KEY_COLOUR_BLIND, false))
    val colourBlind: StateFlow<Boolean> = colourBlindState.asStateFlow()

    fun set(mode: ThemeMode) {
        prefs.edit { putString(KEY_MODE, mode.name) }
        current.value = mode
    }

    fun setColourBlind(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_COLOUR_BLIND, enabled) }
        colourBlindState.value = enabled
    }

    private fun read(): ThemeMode {
        val saved = prefs.getString(KEY_MODE, null)
        return ThemeMode.entries.firstOrNull { it.name == saved } ?: ThemeMode.SYSTEM
    }

    companion object {
        private const val KEY_MODE = "mode"
        private const val KEY_COLOUR_BLIND = "colour_blind"

        @Volatile
        private var instance: ThemeSettings? = null

        fun get(context: Context): ThemeSettings =
            instance ?: synchronized(this) {
                instance ?: ThemeSettings(context.applicationContext).also { instance = it }
            }
    }
}

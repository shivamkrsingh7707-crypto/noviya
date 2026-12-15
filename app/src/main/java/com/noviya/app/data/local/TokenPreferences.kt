package com.noviya.app.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class NoviyaColorPalette(val label: String) {
    ELECTRIC_BLUE("Electric Blue"),
    ROYAL_INDIGO("Royal Indigo"),
    EMERALD_TEAL("Emerald Teal"),
    CRIMSON_NEON("Crimson Neon"),
    AMBER_GOLD("Amber Gold")
}

class TokenPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("noviya_token_prefs", Context.MODE_PRIVATE)

    private val _totalTokens = MutableStateFlow(prefs.getLong(KEY_TOTAL_TOKENS, 0L))
    val totalTokens: StateFlow<Long> = _totalTokens.asStateFlow()

    private val _pendingStudySeconds = MutableStateFlow(prefs.getLong(KEY_PENDING_SECONDS, 0L))

    private val _displayName = MutableStateFlow(prefs.getString(KEY_DISPLAY_NAME, "Student") ?: "Student")
    val displayName: StateFlow<String> = _displayName.asStateFlow()

    private val _googleEmail = MutableStateFlow(prefs.getString(KEY_GOOGLE_EMAIL, null))
    val googleEmail: StateFlow<String?> = _googleEmail.asStateFlow()

    private val _animationsEnabled = MutableStateFlow(prefs.getBoolean(KEY_ANIMATIONS, true))
    val animationsEnabled: StateFlow<Boolean> = _animationsEnabled.asStateFlow()

    private val _liquidGlassEnabled = MutableStateFlow(prefs.getBoolean(KEY_LIQUID_GLASS, true))
    val liquidGlassEnabled: StateFlow<Boolean> = _liquidGlassEnabled.asStateFlow()

    private val _glassIntensity = MutableStateFlow(prefs.getFloat(KEY_GLASS_INTENSITY, 0.72f))
    val glassIntensity: StateFlow<Float> = _glassIntensity.asStateFlow()

    private val _selectedPalette = MutableStateFlow(
        NoviyaColorPalette.entries.firstOrNull {
            it.name == prefs.getString(KEY_COLOR_PALETTE, NoviyaColorPalette.ELECTRIC_BLUE.name)
        } ?: NoviyaColorPalette.ELECTRIC_BLUE
    )
    val selectedPalette: StateFlow<NoviyaColorPalette> = _selectedPalette.asStateFlow()

    fun addStudySecondsAndConvertToTokens(deltaSeconds: Long): Long {
        if (deltaSeconds <= 0L) return 0L
        val totalPending = _pendingStudySeconds.value + deltaSeconds
        // 1 minute (60s) = 5 Tokens -> 12s = 1 Token for instant crediting
        val earnedTokens = totalPending / 12L
        val remainingSeconds = totalPending % 12L

        val editor = prefs.edit().putLong(KEY_PENDING_SECONDS, remainingSeconds)
        if (earnedTokens > 0L) {
            val updated = _totalTokens.value + earnedTokens
            editor.putLong(KEY_TOTAL_TOKENS, updated)
            _totalTokens.value = updated
        }
        editor.apply()
        _pendingStudySeconds.value = remainingSeconds
        return earnedTokens
    }

    fun addTokensDirect(tokens: Long) {
        if (tokens <= 0L) return
        val updated = _totalTokens.value + tokens
        prefs.edit().putLong(KEY_TOTAL_TOKENS, updated).apply()
        _totalTokens.value = updated
    }

    fun setDisplayName(name: String) {
        val clean = name.trim().ifEmpty { "Student" }
        prefs.edit().putString(KEY_DISPLAY_NAME, clean).apply()
        _displayName.value = clean
    }

    fun setGoogleAccount(name: String?, email: String?) {
        val cleanName = name?.trim()?.takeIf { it.isNotEmpty() }
        prefs.edit().apply {
            if (cleanName != null) putString(KEY_DISPLAY_NAME, cleanName)
            if (email != null) putString(KEY_GOOGLE_EMAIL, email) else remove(KEY_GOOGLE_EMAIL)
        }.apply()
        if (cleanName != null) _displayName.value = cleanName
        _googleEmail.value = email
    }

    fun setAnimationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_ANIMATIONS, enabled).apply()
        _animationsEnabled.value = enabled
    }

    fun setLiquidGlassEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LIQUID_GLASS, enabled).apply()
        _liquidGlassEnabled.value = enabled
    }

    fun setGlassIntensity(value: Float) {
        val clamped = value.coerceIn(0.2f, 1.0f)
        prefs.edit().putFloat(KEY_GLASS_INTENSITY, clamped).apply()
        _glassIntensity.value = clamped
    }

    fun setSelectedPalette(palette: NoviyaColorPalette) {
        prefs.edit().putString(KEY_COLOR_PALETTE, palette.name).apply()
        _selectedPalette.value = palette
    }

    fun setLastSyncTimestamp(timestamp: Long) {
        prefs.edit().putLong(KEY_LAST_SYNC_TS, timestamp).apply()
    }

    companion object {
        private const val KEY_TOTAL_TOKENS = "total_tokens"
        private const val KEY_PENDING_SECONDS = "pending_study_seconds"
        private const val KEY_DISPLAY_NAME = "display_name"
        private const val KEY_GOOGLE_EMAIL = "google_email"
        private const val KEY_ANIMATIONS = "animations_enabled"
        private const val KEY_LIQUID_GLASS = "liquid_glass_enabled"
        private const val KEY_GLASS_INTENSITY = "glass_intensity"
        private const val KEY_COLOR_PALETTE = "color_palette"
        private const val KEY_LAST_SYNC_TS = "last_sync_ts"
    }
}

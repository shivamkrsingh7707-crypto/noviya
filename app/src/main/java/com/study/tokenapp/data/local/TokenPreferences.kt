package com.study.tokenapp.data.local

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class TokenPreferences(context: Context) {
    private val prefs = context.getSharedPreferences("study_token_prefs", Context.MODE_PRIVATE)

    private val _totalTokens = MutableStateFlow(prefs.getLong(KEY_TOTAL_TOKENS, 0L))
    val totalTokens: StateFlow<Long> = _totalTokens.asStateFlow()

    private val _displayName = MutableStateFlow(prefs.getString(KEY_DISPLAY_NAME, "Student") ?: "Student")
    val displayName: StateFlow<String> = _displayName.asStateFlow()

    fun addTokens(deltaTokens: Long) {
        if (deltaTokens <= 0L) return
        val updated = _totalTokens.value + deltaTokens
        prefs.edit().putLong(KEY_TOTAL_TOKENS, updated).apply()
        _totalTokens.value = updated
    }

    fun setDisplayName(name: String) {
        val clean = name.trim().ifEmpty { "Student" }
        prefs.edit().putString(KEY_DISPLAY_NAME, clean).apply()
        _displayName.value = clean
    }

    fun getLastSyncTimestamp(): Long =
        prefs.getLong(KEY_LAST_SYNC_TS, 0L)

    fun setLastSyncTimestamp(timestamp: Long) {
        prefs.edit().putLong(KEY_LAST_SYNC_TS, timestamp).apply()
    }

    companion object {
        private const val KEY_TOTAL_TOKENS = "total_tokens"
        private const val KEY_DISPLAY_NAME = "display_name"
        private const val KEY_LAST_SYNC_TS = "last_sync_ts"
    }
}

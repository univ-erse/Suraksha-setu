package com.setu.app.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "setu_prefs")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val ONBOARDED = booleanPreferencesKey("onboarded")
        val VOLUNTEER_MODE = booleanPreferencesKey("volunteer_mode")
        val PROTECTION_ENABLED = booleanPreferencesKey("protection_enabled")
    }

    val userName: Flow<String> = context.dataStore.data.map { it[Keys.USER_NAME] ?: "" }
    val onboarded: Flow<Boolean> = context.dataStore.data.map { it[Keys.ONBOARDED] ?: false }
    val volunteerMode: Flow<Boolean> = context.dataStore.data.map { it[Keys.VOLUNTEER_MODE] ?: false }
    val protectionEnabled: Flow<Boolean> = context.dataStore.data.map { it[Keys.PROTECTION_ENABLED] ?: false }

    suspend fun setUserName(name: String) {
        val trimmed = name.trim()
        context.dataStore.edit { it[Keys.USER_NAME] = trimmed }
        // Mirror into SharedPreferences for synchronous reads from background services
        // (the alert pipeline cannot suspend on DataStore mid-trigger).
        context.getSharedPreferences("setu_user", Context.MODE_PRIVATE)
            .edit().putString("user_name", trimmed).apply()
    }

    suspend fun setOnboarded(value: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDED] = value }
    }

    suspend fun setVolunteerMode(value: Boolean) {
        context.dataStore.edit { it[Keys.VOLUNTEER_MODE] = value }
    }

    suspend fun setProtectionEnabled(value: Boolean) {
        context.dataStore.edit { it[Keys.PROTECTION_ENABLED] = value }
    }
}

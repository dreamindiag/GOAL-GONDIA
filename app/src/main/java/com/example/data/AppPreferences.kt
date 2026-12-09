package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.goalGondiaDataStore by preferencesDataStore(name = "goal_gondia_prefs")

enum class AppLanguage(val code: String, val shortBadge: String, val nativeLabel: String) {
    EN("en", "EN", "English"),
    HI("hi", "हिं", "हिंदी"),
    MR("mr", "मरा", "मराठी");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: EN
    }
}

data class UserPreferences(
    val language: AppLanguage = AppLanguage.EN,
    val darkMode: Boolean = false,
    val loggedInMobile: String = ""
)

class AppPreferencesRepository(private val context: Context) {
    private val keyLanguage = stringPreferencesKey("app_language")
    private val keyDarkMode = booleanPreferencesKey("dark_mode")
    private val keyLoggedInMobile = stringPreferencesKey("logged_in_mobile")

    val preferencesFlow: Flow<UserPreferences> = context.goalGondiaDataStore.data.map { prefs ->
        UserPreferences(
            language = AppLanguage.fromCode(prefs[keyLanguage]),
            darkMode = prefs[keyDarkMode] ?: false,
            loggedInMobile = prefs[keyLoggedInMobile].orEmpty()
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.goalGondiaDataStore.edit { prefs ->
            prefs[keyLanguage] = language.code
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.goalGondiaDataStore.edit { prefs ->
            prefs[keyDarkMode] = enabled
        }
    }

    suspend fun setLoggedInMobile(mobile: String) {
        context.goalGondiaDataStore.edit { prefs ->
            prefs[keyLoggedInMobile] = mobile.filter { it.isDigit() }.take(10)
        }
    }

    suspend fun clearSession() {
        context.goalGondiaDataStore.edit { prefs ->
            prefs[keyLoggedInMobile] = ""
        }
    }
}

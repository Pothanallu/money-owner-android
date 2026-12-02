package com.pothan.personalfinance.presentation.settings

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/*
 * =========================================================
 * APPEARANCE DATASTORE
 * =========================================================
 */

private val Context.appearanceDataStore by preferencesDataStore(
    name = "appearance_preferences"
)


/*
 * =========================================================
 * THEME OPTIONS
 * =========================================================
 */

enum class AppTheme {
    SYSTEM,
    LIGHT,
    DARK
}


/*
 * =========================================================
 * APPEARANCE PREFERENCES
 * =========================================================
 */

class AppearancePreferences(
    private val context: Context
) {

    private companion object {

        val THEME_KEY =
            stringPreferencesKey("app_theme")
    }


    /*
     * =====================================================
     * CURRENT THEME
     * =====================================================
     */

    val theme: Flow<AppTheme> =
        context.appearanceDataStore.data.map { preferences ->

            when (
                preferences[THEME_KEY]
            ) {

                "LIGHT" ->
                    AppTheme.LIGHT

                "DARK" ->
                    AppTheme.DARK

                else ->
                    AppTheme.SYSTEM
            }
        }


    /*
     * =====================================================
     * SAVE THEME
     * =====================================================
     */

    suspend fun setTheme(
        theme: AppTheme
    ) {

        context.appearanceDataStore.edit { preferences ->

            preferences[THEME_KEY] =
                when (theme) {

                    AppTheme.SYSTEM ->
                        "SYSTEM"

                    AppTheme.LIGHT ->
                        "LIGHT"

                    AppTheme.DARK ->
                        "DARK"
                }
        }
    }
}
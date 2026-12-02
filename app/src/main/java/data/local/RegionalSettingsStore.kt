package com.pothan.personalfinance.data.local

import android.content.Context

data class SavedRegionalSettings(
    val country: String = "India",
    val timeZone: String = "Asia/Kolkata",
    val dateFormat: String = "17 Sep 2026",
    val timeFormat: String = "12-hour",
    val currency: String = "INR (₹)"
)

class RegionalSettingsStore(
    context: Context
) {

    private val preferences = context.getSharedPreferences(
        "regional_settings",
        Context.MODE_PRIVATE
    )

    fun saveSettings(
        settings: SavedRegionalSettings
    ) {
        preferences.edit()
            .putString(KEY_COUNTRY, settings.country)
            .putString(KEY_TIME_ZONE, settings.timeZone)
            .putString(KEY_DATE_FORMAT, settings.dateFormat)
            .putString(KEY_TIME_FORMAT, settings.timeFormat)
            .putString(KEY_CURRENCY, settings.currency)
            .apply()
    }

    fun getSettings(): SavedRegionalSettings {
        return SavedRegionalSettings(
            country = preferences.getString(
                KEY_COUNTRY,
                "India"
            ) ?: "India",

            timeZone = preferences.getString(
                KEY_TIME_ZONE,
                "Asia/Kolkata"
            ) ?: "Asia/Kolkata",

            dateFormat = preferences.getString(
                KEY_DATE_FORMAT,
                "17 Sep 2026"
            ) ?: "17 Sep 2026",

            timeFormat = preferences.getString(
                KEY_TIME_FORMAT,
                "12-hour"
            ) ?: "12-hour",

            currency = preferences.getString(
                KEY_CURRENCY,
                "INR (₹)"
            ) ?: "INR (₹)"
        )
    }

    fun clearSettings() {
        preferences.edit()
            .clear()
            .apply()
    }

    private companion object {
        const val KEY_COUNTRY = "country"
        const val KEY_TIME_ZONE = "time_zone"
        const val KEY_DATE_FORMAT = "date_format"
        const val KEY_TIME_FORMAT = "time_format"
        const val KEY_CURRENCY = "currency"
    }
}
package com.pothan.personalfinance.data.local

import android.content.Context

class BackupScheduleStore(
    context: Context
) {

    companion object {

        private const val PREF_NAME =
            "money_owner_backup_preferences"

        private const val KEY_BACKUP_SCHEDULE =
            "backup_schedule"

        private val DEFAULT_SCHEDULE =
            BackupSchedule.DAILY
    }

    private val preferences =
        context.applicationContext.getSharedPreferences(
            PREF_NAME,
            Context.MODE_PRIVATE
        )

    fun getSchedule(): BackupSchedule {

        val savedValue =
            preferences.getString(
                KEY_BACKUP_SCHEDULE,
                DEFAULT_SCHEDULE.name
            )

        return try {

            BackupSchedule.valueOf(
                savedValue ?: DEFAULT_SCHEDULE.name
            )

        } catch (_: IllegalArgumentException) {

            DEFAULT_SCHEDULE
        }
    }

    fun saveSchedule(
        schedule: BackupSchedule
    ) {

        preferences.edit()
            .putString(
                KEY_BACKUP_SCHEDULE,
                schedule.name
            )
            .apply()
    }
}
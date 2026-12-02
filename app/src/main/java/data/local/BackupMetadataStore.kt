package com.pothan.personalfinance.data.local

import android.content.Context

data class LocalBackupInfo(
    val fileName: String,
    val fileUri: String,
    val createdAt: Long,
    val fileSize: Long
)

class BackupMetadataStore(
    context: Context
) {

    private val preferences =
        context.getSharedPreferences(
            "backup_metadata",
            Context.MODE_PRIVATE
        )

    fun saveLocalBackupInfo(
        fileName: String,
        fileUri: String,
        createdAt: Long,
        fileSize: Long
    ) {
        preferences.edit()
            .putString(KEY_FILE_NAME, fileName)
            .putString(KEY_FILE_URI, fileUri)
            .putLong(KEY_CREATED_AT, createdAt)
            .putLong(KEY_FILE_SIZE, fileSize)
            .apply()
    }

    fun getLocalBackupInfo(): LocalBackupInfo? {

        val fileName =
            preferences.getString(
                KEY_FILE_NAME,
                null
            ) ?: return null

        val fileUri =
            preferences.getString(
                KEY_FILE_URI,
                null
            ) ?: return null

        val createdAt =
            preferences.getLong(
                KEY_CREATED_AT,
                0L
            )

        val fileSize =
            preferences.getLong(
                KEY_FILE_SIZE,
                0L
            )

        if (createdAt <= 0L) {
            return null
        }

        return LocalBackupInfo(
            fileName = fileName,
            fileUri = fileUri,
            createdAt = createdAt,
            fileSize = fileSize
        )
    }

    fun clearLocalBackupInfo() {
        preferences.edit()
            .clear()
            .apply()
    }

    companion object {

        private const val KEY_FILE_NAME =
            "local_backup_file_name"

        private const val KEY_FILE_URI =
            "local_backup_file_uri"

        private const val KEY_CREATED_AT =
            "local_backup_created_at"

        private const val KEY_FILE_SIZE =
            "local_backup_file_size"
    }
}
package com.pothan.personalfinance.data.remote

import android.content.Context
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.http.ByteArrayContent
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.DriveScopes
import com.google.api.services.drive.model.File
import com.pothan.personalfinance.data.local.DataBackupManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.nio.charset.StandardCharsets

class GoogleDriveManager(
    private val context: Context
) {

    companion object {

        private const val BACKUP_FILE_NAME =
            "MoneyOwner_Backup.json"

        private const val JSON_MIME_TYPE =
            "application/json"

        private const val APPLICATION_NAME =
            "Money Owner"
    }

    /*
     * =====================================================
     * CREATE GOOGLE DRIVE SERVICE
     * =====================================================
     */

    private fun getDriveService(): Drive {

        val googleAccountManager =
            GoogleAccountManager(context)

        val signedInAccount =
            googleAccountManager.getSignedInAccount()
                ?: throw IllegalStateException(
                    "No Google account is connected."
                )

        /*
         * Use the real Android account from Google Sign-In.
         */
        val credential =
            GoogleAccountCredential.usingOAuth2(
                context,
                listOf(DriveScopes.DRIVE_FILE)
            ).apply {

                selectedAccount =
                    signedInAccount.account
            }

        return Drive.Builder(
            NetHttpTransport(),
            GsonFactory.getDefaultInstance(),
            credential
        )
            .setApplicationName(APPLICATION_NAME)
            .build()
    }

    /*
     * =====================================================
     * CREATE BACKUP JSON
     * =====================================================
     */

    private suspend fun createBackupJson(
        dataBackupManager: DataBackupManager
    ): String {

        return withContext(Dispatchers.IO) {

            dataBackupManager.createBackupJson()
        }
    }

    /*
     * =====================================================
     * UPLOAD BACKUP
     * =====================================================
     *
     * Creates the file if it does not exist.
     * Updates the existing file if it already exists.
     */

    suspend fun uploadBackup(
        dataBackupManager: DataBackupManager
    ) {

        withContext(Dispatchers.IO) {

            val driveService =
                getDriveService()

            val backupJson =
                createBackupJson(
                    dataBackupManager
                )

            val mediaContent =
                ByteArrayContent(
                    JSON_MIME_TYPE,
                    backupJson.toByteArray(
                        StandardCharsets.UTF_8
                    )
                )

            val existingFile =
                findBackupFile(
                    driveService
                )

            if (existingFile == null) {

                val fileMetadata =
                    File().apply {

                        name =
                            BACKUP_FILE_NAME

                        mimeType =
                            JSON_MIME_TYPE
                    }

                driveService.files()
                    .create(
                        fileMetadata,
                        mediaContent
                    )
                    .setFields(
                        "id, name, mimeType, modifiedTime, size"
                    )
                    .execute()

            } else {

                driveService.files()
                    .update(
                        existingFile.id,
                        null,
                        mediaContent
                    )
                    .setFields(
                        "id, name, mimeType, modifiedTime, size"
                    )
                    .execute()
            }
        }
    }

    /*
     * =====================================================
     * RESTORE BACKUP
     * =====================================================
     */

    suspend fun restoreBackup(
        dataBackupManager: DataBackupManager
    ) {

        withContext(Dispatchers.IO) {

            val driveService =
                getDriveService()

            val backupFile =
                findBackupFile(
                    driveService
                )
                    ?: throw IllegalStateException(
                        "No $BACKUP_FILE_NAME found in Google Drive."
                    )

            val outputStream =
                ByteArrayOutputStream()

            driveService.files()
                .get(backupFile.id)
                .executeMediaAndDownloadTo(
                    outputStream
                )

            val backupJson =
                outputStream.toString(
                    StandardCharsets.UTF_8.name()
                )

            dataBackupManager.restoreFromJson(
                backupJson
            )
        }
    }

    /*
     * =====================================================
     * GET BACKUP FILE INFORMATION
     * =====================================================
     */

    suspend fun getBackupFileInfo(): DriveBackupInfo? {

        return withContext(Dispatchers.IO) {

            val driveService =
                getDriveService()

            val backupFile =
                findBackupFile(
                    driveService
                )
                    ?: return@withContext null

            DriveBackupInfo(

                fileId =
                    backupFile.id.orEmpty(),

                fileName =
                    backupFile.name
                        ?: BACKUP_FILE_NAME,

                modifiedTime =
                    backupFile.modifiedTime
                        ?.toString(),

                /*
                 * Important fix:
                 *
                 * File.size may be generated as Number?
                 * Convert it explicitly to Long.
                 */
                fileSize =
                    backupFile.size
                        ?.toLong()
                        ?: 0L
            )
        }
    }

    /*
     * =====================================================
     * FIND BACKUP FILE
     * =====================================================
     */

    private fun findBackupFile(
        driveService: Drive
    ): File? {

        val result =
            driveService.files()
                .list()
                .setQ(
                    "name = '$BACKUP_FILE_NAME' " +
                            "and trashed = false"
                )
                .setSpaces("drive")
                .setFields(
                    "files(id, name, mimeType, modifiedTime, size)"
                )
                .setPageSize(10)
                .execute()

        return result.files
            ?.firstOrNull()
    }
}

/*
 * =========================================================
 * GOOGLE DRIVE BACKUP INFORMATION MODEL
 * =========================================================
 */

data class DriveBackupInfo(

    val fileId: String,

    val fileName: String,

    val modifiedTime: String?,

    val fileSize: Long
)
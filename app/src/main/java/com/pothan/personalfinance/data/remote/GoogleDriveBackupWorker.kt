package com.pothan.personalfinance.data.remote

import android.content.Context
import android.util.Log

import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

import com.pothan.personalfinance.data.local.DataBackupManager

class GoogleDriveBackupWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(
    appContext,
    workerParams
) {

    companion object {

        private const val TAG =
            "GoogleDriveBackupWorker"
    }

    override suspend fun doWork(): Result {

        return try {

            Log.d(
                TAG,
                "Automatic Google Drive backup started"
            )

            val googleAccountManager =
                GoogleAccountManager(
                    applicationContext
                )

            /*
             * If the user disconnected Google,
             * skip the backup without retrying.
             */
            if (!googleAccountManager.isSignedIn()) {

                Log.d(
                    TAG,
                    "Google account is not connected. Backup skipped."
                )

                return Result.success()
            }

            val dataBackupManager =
                DataBackupManager(
                    applicationContext
                )

            val googleDriveManager =
                GoogleDriveManager(
                    applicationContext
                )

            googleDriveManager.uploadBackup(
                dataBackupManager = dataBackupManager
            )

            Log.d(
                TAG,
                "Automatic Google Drive backup completed successfully"
            )

            Result.success()

        } catch (exception: Exception) {

            Log.e(
                TAG,
                "Automatic Google Drive backup failed",
                exception
            )

            /*
             * Temporary problems:
             * - Internet unavailable
             * - Google Drive temporary error
             * - Server error
             */
            Result.retry()
        }
    }
}
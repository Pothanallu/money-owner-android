package com.pothan.personalfinance.data.remote

import android.content.Context
import android.util.Log

import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager

import com.pothan.personalfinance.data.local.BackupSchedule

import java.util.concurrent.TimeUnit

object GoogleDriveBackupScheduler {

    private const val TAG =
        "GoogleDriveBackupScheduler"

    private const val WORK_NAME =
        "money_owner_google_drive_backup"

    fun schedule(
        context: Context,
        schedule: BackupSchedule
    ) {

        val applicationContext =
            context.applicationContext

        val workManager =
            WorkManager.getInstance(
                applicationContext
            )

        /*
         * Manual mode disables automatic backup.
         */
        if (schedule == BackupSchedule.MANUAL) {

            cancel(
                applicationContext
            )

            Log.d(
                TAG,
                "Automatic backup disabled"
            )

            return
        }

        val repeatIntervalDays =
            when (schedule) {

                BackupSchedule.DAILY -> {
                    1L
                }

                BackupSchedule.WEEKLY -> {
                    7L
                }

                BackupSchedule.MONTHLY -> {
                    30L
                }

                BackupSchedule.YEARLY -> {
                    365L
                }

                BackupSchedule.MANUAL -> {
                    return
                }
            }

        val constraints =
            Constraints.Builder()
                .setRequiredNetworkType(
                    NetworkType.CONNECTED
                )
                .build()

        val backupRequest =
            PeriodicWorkRequestBuilder<GoogleDriveBackupWorker>(
                repeatIntervalDays,
                TimeUnit.DAYS
            )
                .setConstraints(
                    constraints
                )
                .setBackoffCriteria(
                    BackoffPolicy.EXPONENTIAL,
                    30L,
                    TimeUnit.SECONDS
                )
                .build()

        workManager.enqueueUniquePeriodicWork(

            WORK_NAME,

            ExistingPeriodicWorkPolicy.UPDATE,

            backupRequest
        )

        Log.d(
            TAG,
            "Automatic backup scheduled: $schedule"
        )
    }

    fun cancel(
        context: Context
    ) {

        WorkManager
            .getInstance(
                context.applicationContext
            )
            .cancelUniqueWork(
                WORK_NAME
            )

        Log.d(
            TAG,
            "Automatic Google Drive backup cancelled"
        )
    }
}
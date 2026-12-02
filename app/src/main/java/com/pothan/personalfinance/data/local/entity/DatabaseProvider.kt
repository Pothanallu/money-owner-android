package com.pothan.personalfinance.data.local

import android.content.Context
import androidx.room.Room

object DatabaseProvider {

    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getDatabase(
        context: Context
    ): AppDatabase {

        return INSTANCE ?: synchronized(this) {

            INSTANCE ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "money_owner_database.db"
            )
                .addMigrations(
                    DatabaseMigrations.MIGRATION_3_4
                )
                .addCallback(
                    DatabaseSeeder()
                )
                .build()
                .also {
                    INSTANCE = it
                }
        }
    }
}
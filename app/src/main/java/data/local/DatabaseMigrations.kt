package com.pothan.personalfinance.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseMigrations {

    /*
     * =====================================================
     * DATABASE MIGRATION
     * =====================================================
     *
     * Version 3 → Version 4
     *
     * Adds:
     *
     * payment_methods
     *
     * Existing accounts, transactions, categories and
     * subcategories are preserved.
     */

    val MIGRATION_3_4 =
        object : Migration(
            3,
            4
        ) {

            override fun migrate(
                database: SupportSQLiteDatabase
            ) {

                /*
                 * =================================================
                 * CREATE PAYMENT METHODS TABLE
                 * =================================================
                 */

                database.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS payment_methods (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        name TEXT NOT NULL,
                        isActive INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        updatedAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )


                /*
                 * =================================================
                 * INSERT DEFAULT PAYMENT METHODS
                 * =================================================
                 *
                 * These are added during the migration so an
                 * existing v3 database also receives them.
                 */

                val now =
                    System.currentTimeMillis()


                database.execSQL(
                    """
                    INSERT INTO payment_methods
                    (
                        name,
                        isActive,
                        createdAt,
                        updatedAt
                    )
                    VALUES
                    (
                        'UPI',
                        1,
                        $now,
                        $now
                    )
                    """.trimIndent()
                )


                database.execSQL(
                    """
                    INSERT INTO payment_methods
                    (
                        name,
                        isActive,
                        createdAt,
                        updatedAt
                    )
                    VALUES
                    (
                        'Cash',
                        1,
                        $now,
                        $now
                    )
                    """.trimIndent()
                )


                database.execSQL(
                    """
                    INSERT INTO payment_methods
                    (
                        name,
                        isActive,
                        createdAt,
                        updatedAt
                    )
                    VALUES
                    (
                        'Debit Card',
                        1,
                        $now,
                        $now
                    )
                    """.trimIndent()
                )


                database.execSQL(
                    """
                    INSERT INTO payment_methods
                    (
                        name,
                        isActive,
                        createdAt,
                        updatedAt
                    )
                    VALUES
                    (
                        'Credit Card',
                        1,
                        $now,
                        $now
                    )
                    """.trimIndent()
                )


                database.execSQL(
                    """
                    INSERT INTO payment_methods
                    (
                        name,
                        isActive,
                        createdAt,
                        updatedAt
                    )
                    VALUES
                    (
                        'Bank Transfer',
                        1,
                        $now,
                        $now
                    )
                    """.trimIndent()
                )


                database.execSQL(
                    """
                    INSERT INTO payment_methods
                    (
                        name,
                        isActive,
                        createdAt,
                        updatedAt
                    )
                    VALUES
                    (
                        'Other',
                        1,
                        $now,
                        $now
                    )
                    """.trimIndent()
                )
            }
        }
}
package com.pothan.personalfinance.data.local

import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase

class DatabaseSeeder : RoomDatabase.Callback() {

    override fun onCreate(
        db: SupportSQLiteDatabase
    ) {
        super.onCreate(db)

        /*
         * =====================================================
         * DEFAULT PAYMENT METHODS
         * =====================================================
         *
         * These are inserted only when the database is
         * created for the first time.
         *
         * Existing payment methods are never overwritten.
         */

        db.execSQL(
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
                ${System.currentTimeMillis()},
                ${System.currentTimeMillis()}
            )
            """.trimIndent()
        )

        db.execSQL(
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
                ${System.currentTimeMillis()},
                ${System.currentTimeMillis()}
            )
            """.trimIndent()
        )

        db.execSQL(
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
                ${System.currentTimeMillis()},
                ${System.currentTimeMillis()}
            )
            """.trimIndent()
        )

        db.execSQL(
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
                ${System.currentTimeMillis()},
                ${System.currentTimeMillis()}
            )
            """.trimIndent()
        )

        db.execSQL(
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
                ${System.currentTimeMillis()},
                ${System.currentTimeMillis()}
            )
            """.trimIndent()
        )

        db.execSQL(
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
                ${System.currentTimeMillis()},
                ${System.currentTimeMillis()}
            )
            """.trimIndent()
        )
    }
}
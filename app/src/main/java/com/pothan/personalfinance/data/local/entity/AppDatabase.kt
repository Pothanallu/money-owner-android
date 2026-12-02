package com.pothan.personalfinance.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.pothan.personalfinance.data.local.dao.AccountDao
import com.pothan.personalfinance.data.local.dao.CategoryDao
import com.pothan.personalfinance.data.local.dao.PaymentMethodDao
import com.pothan.personalfinance.data.local.dao.SubcategoryDao
import com.pothan.personalfinance.data.local.dao.TransactionDao
import com.pothan.personalfinance.data.local.entity.AccountEntity
import com.pothan.personalfinance.data.local.entity.CategoryEntity
import com.pothan.personalfinance.data.local.entity.PaymentMethodEntity
import com.pothan.personalfinance.data.local.entity.SubcategoryEntity
import com.pothan.personalfinance.data.local.entity.TransactionEntity

@Database(
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
        SubcategoryEntity::class,
        TransactionEntity::class,
        PaymentMethodEntity::class
    ],
    version = 4,
    exportSchema = true
)
@TypeConverters(DatabaseConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun accountDao(): AccountDao

    abstract fun categoryDao(): CategoryDao

    abstract fun subcategoryDao(): SubcategoryDao

    abstract fun transactionDao(): TransactionDao

    abstract fun paymentMethodDao(): PaymentMethodDao
}
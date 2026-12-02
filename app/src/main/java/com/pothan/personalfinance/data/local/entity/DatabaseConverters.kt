package com.pothan.personalfinance.data.local

import androidx.room.TypeConverter
import com.pothan.personalfinance.data.local.entity.AccountType
import com.pothan.personalfinance.data.local.entity.TransactionType

class DatabaseConverters {

    @TypeConverter
    fun fromAccountType(type: AccountType): String {
        return type.name
    }

    @TypeConverter
    fun toAccountType(value: String): AccountType {
        return AccountType.valueOf(value)
    }

    @TypeConverter
    fun fromTransactionType(type: TransactionType): String {
        return type.name
    }

    @TypeConverter
    fun toTransactionType(value: String): TransactionType {
        return TransactionType.valueOf(value)
    }
}
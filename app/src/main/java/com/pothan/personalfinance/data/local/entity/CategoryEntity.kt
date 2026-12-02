package com.pothan.personalfinance.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val name: String,

    val type: TransactionType,

    val icon: String? = null,

    val isActive: Boolean = true,

    val sortOrder: Int = 0,

    val createdAt: Long,

    val updatedAt: Long
)
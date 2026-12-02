package com.pothan.personalfinance.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "payment_methods"
)
data class PaymentMethodEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val name: String,

    val isActive: Boolean = true,

    val createdAt: Long,

    val updatedAt: Long
)
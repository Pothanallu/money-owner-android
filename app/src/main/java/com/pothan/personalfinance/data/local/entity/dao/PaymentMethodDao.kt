package com.pothan.personalfinance.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.pothan.personalfinance.data.local.entity.PaymentMethodEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentMethodDao {

    @Insert
    suspend fun insert(
        paymentMethod: PaymentMethodEntity
    ): Long

    @Update
    suspend fun update(
        paymentMethod: PaymentMethodEntity
    )

    @Delete
    suspend fun delete(
        paymentMethod: PaymentMethodEntity
    )

    @Query("""
        SELECT *
        FROM payment_methods
        WHERE isActive = 1
        ORDER BY name ASC
    """)
    fun getActivePaymentMethods():
            Flow<List<PaymentMethodEntity>>

    @Query("""
        SELECT *
        FROM payment_methods
        WHERE isActive = 0
        ORDER BY name ASC
    """)
    fun getInactivePaymentMethods():
            Flow<List<PaymentMethodEntity>>

    @Query("""
        SELECT *
        FROM payment_methods
        ORDER BY name ASC
    """)
    fun getAllPaymentMethods():
            Flow<List<PaymentMethodEntity>>

    @Query("""
        SELECT *
        FROM payment_methods
        WHERE id = :paymentMethodId
        LIMIT 1
    """)
    suspend fun getById(
        paymentMethodId: Long
    ): PaymentMethodEntity?

    @Query("""
        SELECT COUNT(*)
        FROM payment_methods
    """)
    suspend fun getPaymentMethodCount(): Int
}
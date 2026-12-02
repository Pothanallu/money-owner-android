package com.pothan.personalfinance.presentation.paymentmethod

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pothan.personalfinance.data.local.dao.PaymentMethodDao
import com.pothan.personalfinance.data.local.entity.PaymentMethodEntity
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PaymentMethodViewModel(
    private val paymentMethodDao: PaymentMethodDao
) : ViewModel() {

    /*
     * =====================================================
     * ACTIVE PAYMENT METHODS
     * =====================================================
     */

    val activePaymentMethods:
            StateFlow<List<PaymentMethodEntity>> =

        paymentMethodDao
            .getActivePaymentMethods()
            .stateIn(
                scope =
                    viewModelScope,

                started =
                    SharingStarted.WhileSubscribed(
                        5_000
                    ),

                initialValue =
                    emptyList()
            )


    /*
     * =====================================================
     * INACTIVE PAYMENT METHODS
     * =====================================================
     */

    val inactivePaymentMethods:
            StateFlow<List<PaymentMethodEntity>> =

        paymentMethodDao
            .getInactivePaymentMethods()
            .stateIn(
                scope =
                    viewModelScope,

                started =
                    SharingStarted.WhileSubscribed(
                        5_000
                    ),

                initialValue =
                    emptyList()
            )


    /*
     * =====================================================
     * ADD PAYMENT METHOD
     * =====================================================
     */

    fun addPaymentMethod(
        name: String
    ) {

        val trimmedName =
            name.trim()

        if (trimmedName.isEmpty()) {
            return
        }

        val now =
            System.currentTimeMillis()

        val paymentMethod =
            PaymentMethodEntity(

                name =
                    trimmedName,

                isActive =
                    true,

                createdAt =
                    now,

                updatedAt =
                    now
            )

        viewModelScope.launch {

            paymentMethodDao.insert(
                paymentMethod
            )
        }
    }


    /*
     * =====================================================
     * EDIT PAYMENT METHOD
     * =====================================================
     */

    fun updatePaymentMethod(
        paymentMethod: PaymentMethodEntity,
        newName: String
    ) {

        val trimmedName =
            newName.trim()

        if (trimmedName.isEmpty()) {
            return
        }

        val updatedPaymentMethod =
            paymentMethod.copy(

                name =
                    trimmedName,

                updatedAt =
                    System.currentTimeMillis()
            )

        viewModelScope.launch {

            paymentMethodDao.update(
                updatedPaymentMethod
            )
        }
    }


    /*
     * =====================================================
     * DEACTIVATE PAYMENT METHOD
     * =====================================================
     */

    fun deactivatePaymentMethod(
        paymentMethod: PaymentMethodEntity
    ) {

        val updatedPaymentMethod =
            paymentMethod.copy(

                isActive =
                    false,

                updatedAt =
                    System.currentTimeMillis()
            )

        viewModelScope.launch {

            paymentMethodDao.update(
                updatedPaymentMethod
            )
        }
    }


    /*
     * =====================================================
     * REACTIVATE PAYMENT METHOD
     * =====================================================
     */

    fun reactivatePaymentMethod(
        paymentMethod: PaymentMethodEntity
    ) {

        val updatedPaymentMethod =
            paymentMethod.copy(

                isActive =
                    true,

                updatedAt =
                    System.currentTimeMillis()
            )

        viewModelScope.launch {

            paymentMethodDao.update(
                updatedPaymentMethod
            )
        }
    }
}
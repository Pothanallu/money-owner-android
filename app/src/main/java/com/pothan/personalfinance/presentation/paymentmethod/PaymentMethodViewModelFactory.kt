package com.pothan.personalfinance.presentation.paymentmethod

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.pothan.personalfinance.data.local.dao.PaymentMethodDao

class PaymentMethodViewModelFactory(
    private val paymentMethodDao: PaymentMethodDao
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (
            modelClass.isAssignableFrom(
                PaymentMethodViewModel::class.java
            )
        ) {

            return PaymentMethodViewModel(
                paymentMethodDao =
                    paymentMethodDao
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: " +
                    modelClass.name
        )
    }
}
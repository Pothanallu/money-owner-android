package com.pothan.personalfinance.data.local

import com.pothan.personalfinance.data.local.dao.PaymentMethodDao
import com.pothan.personalfinance.data.local.entity.PaymentMethodEntity

class PaymentMethodInitializer(
    private val paymentMethodDao: PaymentMethodDao
) {

    suspend fun initialize() {

        val count =
            paymentMethodDao.getPaymentMethodCount()

        if (count > 0) {
            return
        }

        val now =
            System.currentTimeMillis()

        val defaultMethods =
            listOf(
                "UPI",
                "Cash",
                "Debit Card",
                "Credit Card",
                "Bank Transfer",
                "Other"
            )

        defaultMethods.forEach { methodName ->

            paymentMethodDao.insert(

                PaymentMethodEntity(

                    name =
                        methodName,

                    isActive =
                        true,

                    createdAt =
                        now,

                    updatedAt =
                        now
                )
            )
        }
    }
}
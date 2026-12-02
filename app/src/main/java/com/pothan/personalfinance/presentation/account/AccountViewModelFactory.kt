package com.pothan.personalfinance.presentation.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.pothan.personalfinance.data.local.dao.AccountDao

class AccountViewModelFactory(
    private val accountDao: AccountDao
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        return when {

            modelClass.isAssignableFrom(
                AccountViewModel::class.java
            ) -> {

                AccountViewModel(
                    accountDao = accountDao
                ) as T
            }

            else -> {

                throw IllegalArgumentException(
                    "Unknown ViewModel class: " +
                            modelClass.name
                )
            }
        }
    }
}
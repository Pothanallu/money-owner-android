package com.pothan.personalfinance.presentation.transaction

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pothan.personalfinance.data.local.dao.TransactionDao
import com.pothan.personalfinance.data.local.entity.TransactionEntity
import kotlinx.coroutines.launch

class TransactionViewModel(
    private val transactionDao: TransactionDao
) : ViewModel() {

    fun saveTransaction(
        transaction: TransactionEntity,
        onSuccess: () -> Unit
    ) {

        viewModelScope.launch {

            transactionDao.insert(transaction)

            onSuccess()
        }
    }
}

class TransactionViewModelFactory(
    private val transactionDao: TransactionDao
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (
            modelClass.isAssignableFrom(
                TransactionViewModel::class.java
            )
        ) {
            return TransactionViewModel(
                transactionDao
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}
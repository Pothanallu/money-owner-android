package com.pothan.personalfinance.presentation.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pothan.personalfinance.data.local.dao.AccountDao
import com.pothan.personalfinance.data.local.dao.CategorySpending
import com.pothan.personalfinance.data.local.dao.TransactionDao
import com.pothan.personalfinance.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlin.math.max

class DashboardViewModel(
    private val transactionDao: TransactionDao,
    private val accountDao: AccountDao
) : ViewModel() {

    /*
     * =====================================================
     * TOTAL INCOME — ALL TIME
     * =====================================================
     *
     * Used by the Dashboard.
     *
     * This is NOT period-specific.
     */

    val totalIncome: StateFlow<Double> =
        transactionDao
            .getTotalIncome()
            .stateIn(
                scope = viewModelScope,
                started =
                    SharingStarted.WhileSubscribed(
                        5_000
                    ),
                initialValue = 0.0
            )


    /*
     * =====================================================
     * TOTAL EXPENSES — ALL TIME
     * =====================================================
     *
     * Used by the Dashboard.
     *
     * This is NOT period-specific.
     */

    val totalExpenses: StateFlow<Double> =
        transactionDao
            .getTotalExpenses()
            .stateIn(
                scope = viewModelScope,
                started =
                    SharingStarted.WhileSubscribed(
                        5_000
                    ),
                initialValue = 0.0
            )


    /*
     * =====================================================
     * TOTAL ACCOUNT BALANCE
     * =====================================================
     *
     * Current balance across active accounts.
     *
     * Opening balances
     * + Income
     * - Expenses
     *
     * This intentionally does NOT change when the user
     * switches Day / Week / Month / Year in Analytics.
     */

    val totalBalance: StateFlow<Double> =
        accountDao
            .getTotalBalance()
            .stateIn(
                scope = viewModelScope,
                started =
                    SharingStarted.WhileSubscribed(
                        5_000
                    ),
                initialValue = 0.0
            )


    /*
     * =====================================================
     * SAVINGS — ALL TIME
     * =====================================================
     *
     * Dashboard value:
     *
     * Income - Expenses
     *
     * Negative values are displayed as zero here because
     * this value is used by the Dashboard.
     */

    val savings: StateFlow<Double> =
        combine(
            totalIncome,
            totalExpenses
        ) { income, expenses ->

            max(
                0.0,
                income - expenses
            )

        }.stateIn(
            scope = viewModelScope,
            started =
                SharingStarted.WhileSubscribed(
                    5_000
                ),
            initialValue = 0.0
        )


    /*
     * =====================================================
     * RECENT TRANSACTIONS
     * =====================================================
     */

    val recentTransactions:
            StateFlow<List<TransactionEntity>> =

        transactionDao
            .getRecentTransactions()
            .stateIn(
                scope = viewModelScope,
                started =
                    SharingStarted.WhileSubscribed(
                        5_000
                    ),
                initialValue =
                    emptyList()
            )


    /*
     * =====================================================
     * PERIOD INCOME
     * =====================================================
     *
     * Used by Analytics.
     *
     * Day
     * Week
     * Month
     * Year
     *
     * Only income inside the selected date range
     * is included.
     */

    fun getIncomeForPeriod(
        startMillis: Long,
        endMillis: Long
    ): Flow<Double> {

        return transactionDao
            .getIncomeForPeriod(
                startMillis =
                    startMillis,

                endMillis =
                    endMillis
            )
    }


    /*
     * =====================================================
     * PERIOD EXPENSES
     * =====================================================
     *
     * Used by Analytics.
     *
     * Only expenses inside the selected date range
     * are included.
     */

    fun getExpensesForPeriod(
        startMillis: Long,
        endMillis: Long
    ): Flow<Double> {

        return transactionDao
            .getExpensesForPeriod(
                startMillis =
                    startMillis,

                endMillis =
                    endMillis
            )
    }


    /*
     * =====================================================
     * PERIOD NET
     * =====================================================
     *
     * Net =
     *
     * Period Income
     * -
     * Period Expenses
     *
     * This is the value Analytics should use.
     */

    fun getNetForPeriod(
        startMillis: Long,
        endMillis: Long
    ): Flow<Double> {

        return combine(

            transactionDao
                .getIncomeForPeriod(
                    startMillis =
                        startMillis,

                    endMillis =
                        endMillis
                ),

            transactionDao
                .getExpensesForPeriod(
                    startMillis =
                        startMillis,

                    endMillis =
                        endMillis
                )

        ) { income, expenses ->

            income - expenses
        }
    }


    /*
     * =====================================================
     * CATEGORY SPENDING
     * =====================================================
     *
     * Used by Analytics.
     *
     * Returns expense totals grouped by category
     * for the selected period.
     */

    fun getSpendingForPeriod(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<CategorySpending>> {

        return transactionDao
            .getCategorySpending(
                startMillis =
                    startMillis,

                endMillis =
                    endMillis
            )
    }
}


/*
 * =========================================================
 * VIEWMODEL FACTORY
 * =========================================================
 */

class DashboardViewModelFactory(
    private val transactionDao: TransactionDao,
    private val accountDao: AccountDao
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (
            modelClass.isAssignableFrom(
                DashboardViewModel::class.java
            )
        ) {

            return DashboardViewModel(

                transactionDao =
                    transactionDao,

                accountDao =
                    accountDao

            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class: ${modelClass.name}"
        )
    }
}
package com.pothan.personalfinance.presentation.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pothan.personalfinance.data.local.dao.AccountDao
import com.pothan.personalfinance.data.local.entity.AccountEntity
import com.pothan.personalfinance.data.local.entity.AccountType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AccountViewModel(
    private val accountDao: AccountDao
) : ViewModel() {

    /*
     * =====================================================
     * ACTIVE ACCOUNTS
     * =====================================================
     */

    val accounts: StateFlow<List<AccountEntity>> =
        accountDao
            .getActiveAccounts()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(
                    5_000
                ),
                initialValue = emptyList()
            )


    /*
     * =====================================================
     * INACTIVE ACCOUNTS
     * =====================================================
     *
     * Deactivated accounts remain available here.
     *
     * Their transactions are NOT deleted.
     */

    val inactiveAccounts: StateFlow<List<AccountEntity>> =
        accountDao
            .getInactiveAccounts()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(
                    5_000
                ),
                initialValue = emptyList()
            )


    /*
     * =====================================================
     * LIVE ACCOUNT BALANCE
     * =====================================================
     */

    fun getAccountBalance(
        accountId: Long
    ): StateFlow<Long> {

        return accountDao
            .getAccountBalance(
                accountId
            )
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(
                    5_000
                ),
                initialValue = 0L
            )
    }


    /*
     * =====================================================
     * ADD ACCOUNT
     * =====================================================
     */

    fun addAccount(
        name: String,
        type: AccountType,
        openingBalancePaise: Long
    ) {

        val now =
            System.currentTimeMillis()

        val account =
            AccountEntity(
                name = name.trim(),
                type = type,
                openingBalancePaise =
                    openingBalancePaise,
                currency = "INR",
                isActive = true,
                createdAt = now,
                updatedAt = now
            )

        viewModelScope.launch {

            accountDao.insert(
                account
            )
        }
    }


    /*
     * =====================================================
     * EDIT ACCOUNT
     * =====================================================
     */

    fun updateAccount(
        account: AccountEntity,
        name: String,
        type: AccountType,
        openingBalancePaise: Long
    ) {

        val updatedAccount =
            account.copy(
                name = name.trim(),
                type = type,
                openingBalancePaise =
                    openingBalancePaise,
                updatedAt =
                    System.currentTimeMillis()
            )

        viewModelScope.launch {

            accountDao.update(
                updatedAccount
            )
        }
    }


    /*
     * =====================================================
     * DEACTIVATE ACCOUNT
     * =====================================================
     *
     * Account remains in database.
     *
     * Transactions remain in database.
     */

    fun deactivateAccount(
        account: AccountEntity
    ) {

        val deactivatedAccount =
            account.copy(
                isActive = false,
                updatedAt =
                    System.currentTimeMillis()
            )

        viewModelScope.launch {

            accountDao.update(
                deactivatedAccount
            )
        }
    }


    /*
     * =====================================================
     * REACTIVATE ACCOUNT
     * =====================================================
     */

    fun reactivateAccount(
        account: AccountEntity
    ) {

        val reactivatedAccount =
            account.copy(
                isActive = true,
                updatedAt =
                    System.currentTimeMillis()
            )

        viewModelScope.launch {

            accountDao.update(
                reactivatedAccount
            )
        }
    }
}
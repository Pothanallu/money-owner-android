package com.pothan.personalfinance.data.local

import com.pothan.personalfinance.data.local.dao.AccountDao
import com.pothan.personalfinance.data.local.dao.TransactionDao
import kotlinx.coroutines.flow.first

class AccountInitializer(
    private val accountDao: AccountDao,
    private val transactionDao: TransactionDao
) {

    suspend fun initialize() {

        /*
         * =====================================================
         * REMOVE OLD UNUSED DEFAULT ACCOUNT
         * =====================================================
         *
         * Older versions of the app automatically created:
         *
         * "Bank Account"
         *
         * We no longer want that behaviour.
         *
         * If that old account still exists and has NO
         * transactions, it is safe to remove it.
         *
         * If it has transactions, we keep it.
         */

        val accounts =
            accountDao
                .getActiveAccounts()
                .first()

        val defaultAccount =
            accounts.firstOrNull {

                it.name.equals(
                    "Bank Account",
                    ignoreCase = true
                )
            }

        if (defaultAccount != null) {

            val transactions =
                transactionDao
                    .getTransactionsForAccount(
                        defaultAccount.id
                    )
                    .first()

            /*
             * Only remove the old default account if
             * it has never been used.
             */

            if (transactions.isEmpty()) {

                accountDao.delete(
                    defaultAccount
                )
            }
        }

        /*
         * IMPORTANT:
         *
         * We do NOT create a new default account.
         *
         * The application starts with zero accounts.
         */
    }
}
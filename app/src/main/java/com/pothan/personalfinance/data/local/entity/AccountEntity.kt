package com.pothan.personalfinance.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(
    tableName = "accounts"
)
data class AccountEntity(

    /*
     * =========================================================
     * PRIMARY KEY
     * =========================================================
     */

    @PrimaryKey(
        autoGenerate = true
    )
    val id: Long = 0,


    /*
     * =========================================================
     * ACCOUNT NAME
     * =========================================================
     *
     * Examples:
     *
     * SBI Savings
     * HDFC Bank
     * Cash Wallet
     * UPI
     */

    val name: String,


    /*
     * =========================================================
     * ACCOUNT TYPE
     * =========================================================
     */

    val type: AccountType,


    /*
     * =========================================================
     * OPENING BALANCE
     * =========================================================
     *
     * Stored in paise.
     *
     * Example:
     *
     * ₹1,000.00 = 100000 paise
     */

    val openingBalancePaise: Long = 0,


    /*
     * =========================================================
     * CURRENCY
     * =========================================================
     */

    val currency: String = "INR",


    /*
     * =========================================================
     * ACTIVE / INACTIVE
     * =========================================================
     *
     * true:
     * Account is active and appears in the normal
     * Accounts screen.
     *
     * false:
     * Account is deactivated.
     *
     * IMPORTANT:
     * Deactivation does NOT delete the account.
     * Deactivation does NOT delete transactions.
     *
     * This allows the application to preserve the
     * complete financial history.
     */

    val isActive: Boolean = true,


    /*
     * =========================================================
     * CREATED TIME
     * =========================================================
     */

    val createdAt: Long,


    /*
     * =========================================================
     * LAST UPDATED TIME
     * =========================================================
     */

    val updatedAt: Long
)
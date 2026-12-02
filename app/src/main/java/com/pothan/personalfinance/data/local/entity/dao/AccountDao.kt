package com.pothan.personalfinance.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.pothan.personalfinance.data.local.entity.AccountEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {

    /*
     * =========================================================
     * INSERT
     * =========================================================
     */

    @Insert
    suspend fun insert(
        account: AccountEntity
    ): Long


    /*
     * =========================================================
     * UPDATE
     * =========================================================
     */

    @Update
    suspend fun update(
        account: AccountEntity
    )


    /*
     * =========================================================
     * DELETE
     * =========================================================
     *
     * Kept for internal cleanup / future use.
     *
     * Normal users will use Deactivate instead.
     */

    @Delete
    suspend fun delete(
        account: AccountEntity
    )


    /*
     * =========================================================
     * ACTIVE ACCOUNTS
     * =========================================================
     */

    @Query("""
        SELECT *
        FROM accounts
        WHERE isActive = 1
        ORDER BY name ASC
    """)
    fun getActiveAccounts(): Flow<List<AccountEntity>>


    /*
     * =========================================================
     * INACTIVE ACCOUNTS
     * =========================================================
     *
     * Deactivated accounts remain stored.
     *
     * Their transactions are also preserved.
     */

    @Query("""
        SELECT *
        FROM accounts
        WHERE isActive = 0
        ORDER BY name ASC
    """)
    fun getInactiveAccounts(): Flow<List<AccountEntity>>


    /*
     * =========================================================
     * GET ACCOUNT BY ID
     * =========================================================
     */

    @Query("""
        SELECT *
        FROM accounts
        WHERE id = :accountId
        LIMIT 1
    """)
    suspend fun getById(
        accountId: Long
    ): AccountEntity?


    /*
     * =========================================================
     * ACCOUNT COUNT
     * =========================================================
     */

    @Query("""
        SELECT COUNT(*)
        FROM accounts
    """)
    suspend fun getAccountCount(): Int


    /*
     * =========================================================
     * ACCOUNT BALANCE
     * =========================================================
     */

    @Query("""
        SELECT
            COALESCE(
                (
                    SELECT openingBalancePaise
                    FROM accounts
                    WHERE id = :accountId
                ),
                0
            )
            +
            COALESCE(
                (
                    SELECT
                        CAST(SUM(amount * 100) AS INTEGER)
                    FROM transactions
                    WHERE accountId = :accountId
                    AND type = 'INCOME'
                ),
                0
            )
            -
            COALESCE(
                (
                    SELECT
                        CAST(SUM(amount * 100) AS INTEGER)
                    FROM transactions
                    WHERE accountId = :accountId
                    AND type = 'EXPENSE'
                ),
                0
            )
        AS balancePaise
    """)
    fun getAccountBalance(
        accountId: Long
    ): Flow<Long>


    /*
     * =========================================================
     * TOTAL ACTIVE ACCOUNT BALANCE
     * =========================================================
     */

    @Query("""
        SELECT
            COALESCE(
                SUM(
                    openingBalancePaise / 100.0
                    +
                    COALESCE(
                        (
                            SELECT
                                SUM(
                                    CASE
                                        WHEN t.type = 'INCOME'
                                            THEN t.amount

                                        WHEN t.type = 'EXPENSE'
                                            THEN -t.amount

                                        ELSE 0.0
                                    END
                                )
                            FROM transactions t
                            WHERE t.accountId = accounts.id
                        ),
                        0.0
                    )
                ),
                0.0
            )
        FROM accounts
        WHERE isActive = 1
    """)
    fun getTotalBalance(): Flow<Double>
}
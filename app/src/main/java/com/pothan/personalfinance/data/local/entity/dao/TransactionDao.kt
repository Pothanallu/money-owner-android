package com.pothan.personalfinance.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.pothan.personalfinance.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

/*
 * =========================================================
 * CATEGORY SPENDING RESULT
 * =========================================================
 */

data class CategorySpending(
    val categoryId: Long,
    val categoryName: String,
    val totalAmount: Double
)


/*
 * =========================================================
 * TRANSACTION DAO
 * =========================================================
 */

@Dao
interface TransactionDao {

    /*
     * =====================================================
     * INSERT
     * =====================================================
     */

    @Insert
    suspend fun insert(
        transaction: TransactionEntity
    ): Long


    /*
     * =====================================================
     * UPDATE
     * =====================================================
     */

    @Update
    suspend fun update(
        transaction: TransactionEntity
    ): Int


    /*
     * =====================================================
     * DELETE
     * =====================================================
     */

    @Delete
    suspend fun delete(
        transaction: TransactionEntity
    )


    /*
     * =====================================================
     * ALL TRANSACTIONS
     * =====================================================
     */

    @Query("""
        SELECT *
        FROM transactions
        ORDER BY transactionDate DESC, transactionTime DESC
    """)
    fun getAllTransactions(): Flow<List<TransactionEntity>>


    /*
     * =====================================================
     * GET BY ID
     * =====================================================
     */

    @Query("""
        SELECT *
        FROM transactions
        WHERE id = :transactionId
        LIMIT 1
    """)
    suspend fun getById(
        transactionId: Long
    ): TransactionEntity?


    /*
     * =====================================================
     * ACCOUNT TRANSACTIONS
     * =====================================================
     */

    @Query("""
        SELECT *
        FROM transactions
        WHERE accountId = :accountId
        ORDER BY transactionDate DESC, transactionTime DESC
    """)
    fun getTransactionsForAccount(
        accountId: Long
    ): Flow<List<TransactionEntity>>


    /*
     * =====================================================
     * TOTAL INCOME — ALL TIME
     * =====================================================
     */

    @Query("""
        SELECT COALESCE(SUM(amount), 0)
        FROM transactions
        WHERE type = 'INCOME'
    """)
    fun getTotalIncome(): Flow<Double>


    /*
     * =====================================================
     * TOTAL EXPENSES — ALL TIME
     * =====================================================
     */

    @Query("""
        SELECT COALESCE(SUM(amount), 0)
        FROM transactions
        WHERE type = 'EXPENSE'
    """)
    fun getTotalExpenses(): Flow<Double>


    /*
     * =====================================================
     * INCOME FOR DATE RANGE
     * =====================================================
     *
     * Used by Analytics:
     *
     * Day
     * Week
     * Month
     * Year
     *
     * Only transactions inside the selected period
     * are included.
     */

    @Query("""
        SELECT COALESCE(SUM(amount), 0)
        FROM transactions
        WHERE type = 'INCOME'
        AND transactionDate >= :startMillis
        AND transactionDate < :endMillis
    """)
    fun getIncomeForPeriod(
        startMillis: Long,
        endMillis: Long
    ): Flow<Double>


    /*
     * =====================================================
     * EXPENSES FOR DATE RANGE
     * =====================================================
     *
     * Used by Analytics:
     *
     * Day
     * Week
     * Month
     * Year
     *
     * Only transactions inside the selected period
     * are included.
     */

    @Query("""
        SELECT COALESCE(SUM(amount), 0)
        FROM transactions
        WHERE type = 'EXPENSE'
        AND transactionDate >= :startMillis
        AND transactionDate < :endMillis
    """)
    fun getExpensesForPeriod(
        startMillis: Long,
        endMillis: Long
    ): Flow<Double>


    /*
     * =====================================================
     * ACCOUNT INCOME
     * =====================================================
     */

    @Query("""
        SELECT COALESCE(SUM(amount), 0)
        FROM transactions
        WHERE accountId = :accountId
        AND type = 'INCOME'
    """)
    fun getAccountIncome(
        accountId: Long
    ): Flow<Double>


    /*
     * =====================================================
     * ACCOUNT EXPENSES
     * =====================================================
     */

    @Query("""
        SELECT COALESCE(SUM(amount), 0)
        FROM transactions
        WHERE accountId = :accountId
        AND type = 'EXPENSE'
    """)
    fun getAccountExpenses(
        accountId: Long
    ): Flow<Double>


    /*
     * =====================================================
     * RECENT TRANSACTIONS
     * =====================================================
     */

    @Query("""
        SELECT *
        FROM transactions
        ORDER BY transactionDate DESC, transactionTime DESC
        LIMIT 5
    """)
    fun getRecentTransactions(): Flow<List<TransactionEntity>>


    /*
     * =====================================================
     * CATEGORY SPENDING FOR A DATE RANGE
     * =====================================================
     *
     * Used by:
     *
     * Day
     * Week
     * Month
     * Year
     *
     * Returns expense totals grouped by category.
     */

    @Query("""
        SELECT
            c.id AS categoryId,
            c.name AS categoryName,
            COALESCE(SUM(t.amount), 0) AS totalAmount

        FROM transactions t

        INNER JOIN categories c
            ON c.id = t.categoryId

        WHERE t.type = 'EXPENSE'

        AND t.transactionDate >= :startMillis

        AND t.transactionDate < :endMillis

        GROUP BY
            c.id,
            c.name

        ORDER BY
            totalAmount DESC
    """)
    fun getCategorySpending(
        startMillis: Long,
        endMillis: Long
    ): Flow<List<CategorySpending>>
}
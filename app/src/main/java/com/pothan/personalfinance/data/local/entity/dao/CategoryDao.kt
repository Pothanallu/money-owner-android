package com.pothan.personalfinance.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.pothan.personalfinance.data.local.entity.CategoryEntity
import com.pothan.personalfinance.data.local.entity.TransactionType
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Insert
    suspend fun insert(
        category: CategoryEntity
    ): Long

    @Update
    suspend fun update(
        category: CategoryEntity
    )

    @Delete
    suspend fun delete(
        category: CategoryEntity
    )

    @Query("""
        SELECT * FROM categories
        WHERE type = :type
        AND isActive = 1
        ORDER BY sortOrder ASC, name ASC
    """)
    fun getActiveCategories(
        type: TransactionType
    ): Flow<List<CategoryEntity>>

    @Query("""
        SELECT * FROM categories
        WHERE id = :categoryId
        LIMIT 1
    """)
    suspend fun getById(
        categoryId: Long
    ): CategoryEntity?

    @Query("""
        SELECT * FROM categories
        ORDER BY sortOrder ASC, name ASC
    """)
    suspend fun getAllCategoriesOnce(): List<CategoryEntity>
}
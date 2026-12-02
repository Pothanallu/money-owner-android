package com.pothan.personalfinance.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.pothan.personalfinance.data.local.entity.SubcategoryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SubcategoryDao {

    @Insert
    suspend fun insert(
        subcategory: SubcategoryEntity
    ): Long

    @Update
    suspend fun update(
        subcategory: SubcategoryEntity
    )

    @Delete
    suspend fun delete(
        subcategory: SubcategoryEntity
    )

    @Query("""
        SELECT * FROM subcategories
        WHERE categoryId = :categoryId
        AND isActive = 1
        ORDER BY sortOrder ASC, name ASC
    """)
    fun getActiveSubcategories(
        categoryId: Long
    ): Flow<List<SubcategoryEntity>>

    @Query("""
        SELECT * FROM subcategories
        WHERE id = :subcategoryId
        LIMIT 1
    """)
    suspend fun getById(
        subcategoryId: Long
    ): SubcategoryEntity?
}
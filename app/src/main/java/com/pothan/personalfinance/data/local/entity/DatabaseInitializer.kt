package com.pothan.personalfinance.data.local

import com.pothan.personalfinance.data.local.entity.CategoryEntity
import com.pothan.personalfinance.data.local.entity.SubcategoryEntity

class DatabaseInitializer(
    private val database: AppDatabase
) {

    suspend fun initialize() {

        val categoryDao = database.categoryDao()
        val subcategoryDao = database.subcategoryDao()

        val existingCategories =
            categoryDao.getAllCategoriesOnce()

        if (existingCategories.isNotEmpty()) {
            return
        }

        val now = System.currentTimeMillis()

        defaultCategories.forEachIndexed { index, defaultCategory ->

            val categoryId = categoryDao.insert(
                CategoryEntity(
                    name = defaultCategory.name,
                    type = defaultCategory.type,
                    sortOrder = index,
                    createdAt = now,
                    updatedAt = now
                )
            )

            defaultCategory.subcategories.forEachIndexed { subIndex, name ->

                subcategoryDao.insert(
                    SubcategoryEntity(
                        categoryId = categoryId,
                        name = name,
                        sortOrder = subIndex,
                        createdAt = now,
                        updatedAt = now
                    )
                )
            }
        }
    }
}

package com.pothan.personalfinance.presentation.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pothan.personalfinance.data.local.dao.CategoryDao
import com.pothan.personalfinance.data.local.entity.CategoryEntity
import com.pothan.personalfinance.data.local.entity.TransactionType
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class CategoryViewModel(
    private val categoryDao: CategoryDao
) : ViewModel() {

    /*
     * =====================================================
     * ACTIVE EXPENSE CATEGORIES
     * =====================================================
     */

    val expenseCategories: StateFlow<List<CategoryEntity>> =
        categoryDao
            .getActiveCategories(
                TransactionType.EXPENSE
            )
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
     * ACTIVE INCOME CATEGORIES
     * =====================================================
     */

    val incomeCategories: StateFlow<List<CategoryEntity>> =
        categoryDao
            .getActiveCategories(
                TransactionType.INCOME
            )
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
     * ADD CATEGORY
     * =====================================================
     */

    fun addCategory(
        name: String,
        type: TransactionType,
        icon: String? = null,
        sortOrder: Int = 0,
        onSuccess: (() -> Unit)? = null
    ) {

        val trimmedName =
            name.trim()

        if (trimmedName.isEmpty()) {
            return
        }

        viewModelScope.launch {

            val now =
                System.currentTimeMillis()

            categoryDao.insert(

                CategoryEntity(

                    name =
                        trimmedName,

                    type =
                        type,

                    icon =
                        icon,

                    isActive =
                        true,

                    sortOrder =
                        sortOrder,

                    createdAt =
                        now,

                    updatedAt =
                        now
                )
            )

            onSuccess?.invoke()
        }
    }


    /*
     * =====================================================
     * UPDATE CATEGORY
     * =====================================================
     */

    fun updateCategory(
        category: CategoryEntity,
        name: String,
        icon: String? = category.icon,
        sortOrder: Int = category.sortOrder,
        onSuccess: (() -> Unit)? = null
    ) {

        val trimmedName =
            name.trim()

        if (trimmedName.isEmpty()) {
            return
        }

        viewModelScope.launch {

            categoryDao.update(

                category.copy(

                    name =
                        trimmedName,

                    icon =
                        icon,

                    sortOrder =
                        sortOrder,

                    updatedAt =
                        System.currentTimeMillis()
                )
            )

            onSuccess?.invoke()
        }
    }


    /*
     * =====================================================
     * DELETE CATEGORY
     * =====================================================
     */

    fun deleteCategory(
        category: CategoryEntity,
        onSuccess: (() -> Unit)? = null
    ) {

        viewModelScope.launch {

            categoryDao.delete(
                category
            )

            onSuccess?.invoke()
        }
    }


    /*
     * =====================================================
     * DEACTIVATE CATEGORY
     * =====================================================
     *
     * Useful when a category is already used by
     * existing transactions.
     *
     * Existing transactions remain intact,
     * while the category disappears from
     * active category lists.
     */

    fun deactivateCategory(
        category: CategoryEntity,
        onSuccess: (() -> Unit)? = null
    ) {

        viewModelScope.launch {

            categoryDao.update(

                category.copy(

                    isActive =
                        false,

                    updatedAt =
                        System.currentTimeMillis()
                )
            )

            onSuccess?.invoke()
        }
    }


    /*
     * =====================================================
     * REACTIVATE CATEGORY
     * =====================================================
     */

    fun reactivateCategory(
        category: CategoryEntity,
        onSuccess: (() -> Unit)? = null
    ) {

        viewModelScope.launch {

            categoryDao.update(

                category.copy(

                    isActive =
                        true,

                    updatedAt =
                        System.currentTimeMillis()
                )
            )

            onSuccess?.invoke()
        }
    }
}


/*
 * =========================================================
 * VIEWMODEL FACTORY
 * =========================================================
 */

class CategoryViewModelFactory(
    private val categoryDao: CategoryDao
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (
            modelClass.isAssignableFrom(
                CategoryViewModel::class.java
            )
        ) {

            return CategoryViewModel(
                categoryDao =
                    categoryDao
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}
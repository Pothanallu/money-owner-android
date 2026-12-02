package com.pothan.personalfinance.presentation.subcategory

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.pothan.personalfinance.data.local.dao.SubcategoryDao
import com.pothan.personalfinance.data.local.entity.SubcategoryEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SubcategoryViewModel(
    private val subcategoryDao: SubcategoryDao
) : ViewModel() {

    /*
     * =====================================================
     * SELECTED CATEGORY
     * =====================================================
     */

    private val selectedCategoryId =
        MutableStateFlow<Long?>(null)


    /*
     * =====================================================
     * ACTIVE SUBCATEGORIES
     * =====================================================
     *
     * Automatically updates when the selected category
     * changes.
     */

    val subcategories:
            StateFlow<List<SubcategoryEntity>> =

        selectedCategoryId
            .flatMapLatest { categoryId ->

                if (categoryId == null) {

                    flowOf(
                        emptyList()
                    )

                } else {

                    subcategoryDao
                        .getActiveSubcategories(
                            categoryId
                        )
                }
            }
            .stateIn(
                scope =
                    viewModelScope,

                started =
                    SharingStarted
                        .WhileSubscribed(
                            5_000
                        ),

                initialValue =
                    emptyList()
            )


    /*
     * =====================================================
     * SELECT CATEGORY
     * =====================================================
     */

    fun selectCategory(
        categoryId: Long?
    ) {

        selectedCategoryId.value =
            categoryId
    }


    /*
     * =====================================================
     * ADD SUBCATEGORY
     * =====================================================
     */

    fun addSubcategory(
        categoryId: Long,
        name: String,
        sortOrder: Int = 0,
        onSuccess: (() -> Unit)? = null
    ) {

        val trimmedName =
            name.trim()

        if (
            trimmedName.isEmpty()
        ) {
            return
        }

        viewModelScope.launch {

            val now =
                System.currentTimeMillis()

            subcategoryDao.insert(

                SubcategoryEntity(

                    categoryId =
                        categoryId,

                    name =
                        trimmedName,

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
     * UPDATE SUBCATEGORY
     * =====================================================
     */

    fun updateSubcategory(
        subcategory: SubcategoryEntity,
        name: String,
        sortOrder: Int =
            subcategory.sortOrder,
        onSuccess: (() -> Unit)? = null
    ) {

        val trimmedName =
            name.trim()

        if (
            trimmedName.isEmpty()
        ) {
            return
        }

        viewModelScope.launch {

            subcategoryDao.update(

                subcategory.copy(

                    name =
                        trimmedName,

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
     * DELETE SUBCATEGORY
     * =====================================================
     */

    fun deleteSubcategory(
        subcategory: SubcategoryEntity,
        onSuccess: (() -> Unit)? = null
    ) {

        viewModelScope.launch {

            subcategoryDao.delete(
                subcategory
            )

            onSuccess?.invoke()
        }
    }


    /*
     * =====================================================
     * DEACTIVATE SUBCATEGORY
     * =====================================================
     *
     * Keeps existing records intact while removing
     * the subcategory from active lists.
     */

    fun deactivateSubcategory(
        subcategory: SubcategoryEntity,
        onSuccess: (() -> Unit)? = null
    ) {

        viewModelScope.launch {

            subcategoryDao.update(

                subcategory.copy(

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
     * REACTIVATE SUBCATEGORY
     * =====================================================
     */

    fun reactivateSubcategory(
        subcategory: SubcategoryEntity,
        onSuccess: (() -> Unit)? = null
    ) {

        viewModelScope.launch {

            subcategoryDao.update(

                subcategory.copy(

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

class SubcategoryViewModelFactory(
    private val subcategoryDao: SubcategoryDao
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(
        modelClass: Class<T>
    ): T {

        if (
            modelClass.isAssignableFrom(
                SubcategoryViewModel::class.java
            )
        ) {

            return SubcategoryViewModel(
                subcategoryDao =
                    subcategoryDao
            ) as T
        }

        throw IllegalArgumentException(
            "Unknown ViewModel class"
        )
    }
}

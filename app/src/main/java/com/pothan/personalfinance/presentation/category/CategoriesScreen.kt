package com.pothan.personalfinance.presentation.category

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pothan.personalfinance.data.local.entity.CategoryEntity
import com.pothan.personalfinance.data.local.entity.TransactionType

@Composable
fun CategoriesScreen(
    categoryViewModel: CategoryViewModel,
    onBack: () -> Unit,
    onCategoryClick: (CategoryEntity) -> Unit
) {

    val expenseCategories by
    categoryViewModel
        .expenseCategories
        .collectAsState()

    val incomeCategories by
    categoryViewModel
        .incomeCategories
        .collectAsState()

    var showAddDialog by
    remember {
        mutableStateOf(false)
    }

    var editingCategory by
    remember {
        mutableStateOf<CategoryEntity?>(null)
    }

    var deletingCategory by
    remember {
        mutableStateOf<CategoryEntity?>(null)
    }

    BackHandler {
        onBack()
    }

    Scaffold(

        topBar = {

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
            ) {

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .padding(
                                horizontal = 8.dp
                            ),

                    verticalAlignment =
                        androidx.compose.ui.Alignment.CenterVertically
                ) {

                    IconButton(
                        onClick =
                            onBack
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.ArrowBack,

                            contentDescription =
                                "Back"
                        )
                    }

                    Text(
                        text =
                            "Categories",

                        style =
                            MaterialTheme
                                .typography
                                .titleLarge,

                        fontWeight =
                            FontWeight.SemiBold,

                        modifier =
                            Modifier.padding(
                                start = 8.dp
                            )
                    )
                }
            }
        },

        floatingActionButton = {

            androidx.compose.material3.FloatingActionButton(

                onClick = {
                    showAddDialog = true
                }
            ) {

                Icon(
                    imageVector =
                        Icons.Default.Add,
                    contentDescription =
                        "Add category"
                )
            }
        }

    ) { paddingValues ->

        LazyColumn(

            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        paddingValues
                    )
                    .padding(
                        horizontal = 20.dp
                    ),

            verticalArrangement =
                Arrangement.spacedBy(
                    12.dp
                )
        ) {

            item {

                Spacer(
                    modifier =
                        Modifier.height(
                            4.dp
                        )
                )
            }

            item {

                Text(
                    text = "Expense",
                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,
                    fontWeight =
                        FontWeight.Bold
                )
            }

            if (expenseCategories.isEmpty()) {

                item {

                    EmptyCategoryText(
                        text =
                            "No expense categories"
                    )
                }

            } else {

                items(
                    items =
                        expenseCategories,
                    key = {
                        it.id
                    }
                ) { category ->

                    CategoryCard(

                        category =
                            category,

                        onClick = {
                            onCategoryClick(
                                category
                            )
                        },

                        onEdit = {
                            editingCategory =
                                category
                        },

                        onDelete = {
                            deletingCategory =
                                category
                        }
                    )
                }
            }

            item {

                Spacer(
                    modifier =
                        Modifier.height(
                            8.dp
                        )
                )
            }

            item {

                Text(
                    text = "Income",
                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,
                    fontWeight =
                        FontWeight.Bold
                )
            }

            if (incomeCategories.isEmpty()) {

                item {

                    EmptyCategoryText(
                        text =
                            "No income categories"
                    )
                }

            } else {

                items(
                    items =
                        incomeCategories,
                    key = {
                        it.id
                    }
                ) { category ->

                    CategoryCard(

                        category =
                            category,

                        onClick = {
                            onCategoryClick(
                                category
                            )
                        },

                        onEdit = {
                            editingCategory =
                                category
                        },

                        onDelete = {
                            deletingCategory =
                                category
                        }
                    )
                }
            }

            item {

                Spacer(
                    modifier =
                        Modifier.height(
                            80.dp
                        )
                )
            }
        }
    }


    /*
     * =====================================================
     * ADD CATEGORY
     * =====================================================
     */

    if (showAddDialog) {

        CategoryDialog(

            title =
                "Add Category",

            initialName =
                "",

            initialType =
                TransactionType.EXPENSE,

            confirmText =
                "Add",

            onDismiss = {
                showAddDialog = false
            },

            onConfirm = { name, type ->

                categoryViewModel.addCategory(

                    name =
                        name,

                    type =
                        type,

                    onSuccess = {

                        showAddDialog = false
                    }
                )
            }
        )
    }


    /*
     * =====================================================
     * EDIT CATEGORY
     * =====================================================
     */

    editingCategory?.let { category ->

        CategoryDialog(

            title =
                "Edit Category",

            initialName =
                category.name,

            initialType =
                category.type,

            confirmText =
                "Save",

            onDismiss = {
                editingCategory = null
            },

            onConfirm = { name, type ->

                categoryViewModel.updateCategory(

                    category =
                        category,

                    name =
                        name,

                    onSuccess = {

                        editingCategory = null
                    }
                )
            },

            typeEnabled = false
        )
    }


    /*
     * =====================================================
     * DELETE CATEGORY
     * =====================================================
     */

    deletingCategory?.let { category ->

        AlertDialog(

            onDismissRequest = {
                deletingCategory = null
            },

            title = {
                Text("Delete category?")
            },

            text = {
                Text(
                    "Delete \"${category.name}\"? " +
                            "This action cannot be undone."
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        categoryViewModel.deleteCategory(
                            category
                        )

                        deletingCategory = null
                    }
                ) {

                    Text("Delete")
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {
                        deletingCategory = null
                    }
                ) {

                    Text("Cancel")
                }
            }
        )
    }
}


/*
 * =========================================================
 * CATEGORY CARD
 * =========================================================
 */

@Composable
private fun CategoryCard(
    category: CategoryEntity,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    Card(

        modifier =
            Modifier.fillMaxWidth(),

        onClick = onClick,

        shape =
            androidx.compose.foundation.shape
                .RoundedCornerShape(18.dp),

        colors =
            CardDefaults.cardColors()
    ) {

        Row(

            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 14.dp
                    )
            ,
            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            Column(
                modifier =
                    Modifier.weight(1f)
            ) {

                Text(

                    text =
                        category.icon
                            ?.takeIf {
                                it.isNotBlank()
                            }
                            ?.let {
                                "$it ${category.name}"
                            }
                            ?: category.name,

                    style =
                        MaterialTheme
                            .typography
                            .bodyLarge,

                    fontWeight =
                        FontWeight.Medium
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            3.dp
                        )
                )

                Text(

                    text =
                        "Tap to view subcategories",

                    style =
                        MaterialTheme
                            .typography
                            .bodySmall,

                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )
            }

            Row {

                IconButton(
                    onClick = onEdit
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Edit,
                        contentDescription =
                            "Edit ${category.name}"
                    )
                }

                IconButton(
                    onClick = onDelete
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Delete,
                        contentDescription =
                            "Delete ${category.name}"
                    )
                }
            }
        }
    }
}


/*
 * =========================================================
 * EMPTY STATE
 * =========================================================
 */

@Composable
private fun EmptyCategoryText(
    text: String
) {

    Text(

        text =
            text,

        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 12.dp
                ),

        color =
            MaterialTheme
                .colorScheme
                .onSurfaceVariant
    )
}


/*
 * =========================================================
 * CATEGORY DIALOG
 * =========================================================
 */

@Composable
private fun CategoryDialog(
    title: String,
    initialName: String,
    initialType: TransactionType,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: (
        String,
        TransactionType
    ) -> Unit,
    typeEnabled: Boolean = true
) {

    var name by
    remember(initialName) {
        mutableStateOf(
            initialName
        )
    }

    var type by
    remember(initialType) {
        mutableStateOf(
            initialType
        )
    }

    var expanded by
    remember {
        mutableStateOf(false)
    }

    AlertDialog(

        onDismissRequest =
            onDismiss,

        title = {
            Text(title)
        },

        text = {

            Column {

                OutlinedTextField(

                    value =
                        name,

                    onValueChange = {
                        name = it
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    singleLine = true,

                    label = {
                        Text("Category name")
                    }
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            12.dp
                        )
                )

                Column {

                    OutlinedTextField(

                        value =
                            if (
                                type ==
                                TransactionType.EXPENSE
                            ) {
                                "Expense"
                            } else {
                                "Income"
                            },

                        onValueChange = {},

                        readOnly = true,

                        enabled =
                            typeEnabled,

                        modifier =
                            Modifier.fillMaxWidth(),

                        label = {
                            Text("Type")
                        }
                    )

                    androidx.compose.foundation.layout.Box {

                        androidx.compose.foundation.layout.Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                        )

                        if (typeEnabled) {

                            androidx.compose.foundation.layout.Box(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .clickable {
                                            expanded =
                                                !expanded
                                        }
                            )
                        }

                        DropdownMenu(

                            expanded =
                                expanded,

                            onDismissRequest = {
                                expanded =
                                    false
                            }
                        ) {

                            DropdownMenuItem(

                                text = {
                                    Text("Expense")
                                },

                                onClick = {

                                    type =
                                        TransactionType
                                            .EXPENSE

                                    expanded =
                                        false
                                }
                            )

                            DropdownMenuItem(

                                text = {
                                    Text("Income")
                                },

                                onClick = {

                                    type =
                                        TransactionType
                                            .INCOME

                                    expanded =
                                        false
                                }
                            )
                        }
                    }
                }
            }
        },

        confirmButton = {

            Button(

                enabled =
                    name.trim().isNotEmpty(),

                onClick = {

                    onConfirm(
                        name.trim(),
                        type
                    )
                }
            ) {

                Text(confirmText)
            }
        },

        dismissButton = {

            TextButton(
                onClick =
                    onDismiss
            ) {

                Text("Cancel")
            }
        }
    )
}
package com.pothan.personalfinance.presentation.subcategory

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pothan.personalfinance.data.local.entity.CategoryEntity
import com.pothan.personalfinance.data.local.entity.SubcategoryEntity

@Composable
fun SubcategoriesScreen(
    category: CategoryEntity,
    subcategoryViewModel: SubcategoryViewModel,
    onBack: () -> Unit
) {

    LaunchedEffect(category.id) {
        subcategoryViewModel.selectCategory(category.id)
    }

    val subcategories by
    subcategoryViewModel.subcategories.collectAsState()

    var showAddDialog by remember {
        mutableStateOf(false)
    }

    var editingSubcategory by remember {
        mutableStateOf<SubcategoryEntity?>(null)
    }

    var deletingSubcategory by remember {
        mutableStateOf<SubcategoryEntity?>(null)
    }

    BackHandler {
        onBack()
    }

    Scaffold(

        /*
         * Custom top bar instead of Material3 TopAppBar.
         *
         * This avoids the experimental Material API warning
         * and also keeps the bar below the phone status bar.
         */

        topBar = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .padding(horizontal = 8.dp),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    IconButton(
                        onClick = onBack
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.ArrowBack,

                            contentDescription =
                                "Back"
                        )
                    }

                    Column(
                        modifier =
                            Modifier.padding(
                                start = 8.dp
                            )
                    ) {

                        Text(
                            text = category.name,

                            style =
                                MaterialTheme
                                    .typography
                                    .titleLarge,

                            fontWeight =
                                FontWeight.SemiBold
                        )

                        Text(
                            text = "Subcategories",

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
                }
            }
        },

        floatingActionButton = {

            FloatingActionButton(
                onClick = {
                    showAddDialog = true
                }
            ) {

                Icon(
                    imageVector =
                        Icons.Default.Add,

                    contentDescription =
                        "Add subcategory"
                )
            }
        }

    ) { paddingValues ->

        LazyColumn(

            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            item {

                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )
            }

            item {

                Text(
                    text =
                        "Manage subcategories for ${category.name}",

                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium,

                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )
            }

            if (subcategories.isEmpty()) {

                item {

                    Text(
                        text =
                            "No subcategories yet.",

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(
                                    vertical = 24.dp
                                ),

                        color =
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant
                    )
                }

            } else {

                items(
                    items = subcategories,
                    key = { it.id }
                ) { subcategory ->

                    SubcategoryCard(

                        subcategory =
                            subcategory,

                        onEdit = {
                            editingSubcategory =
                                subcategory
                        },

                        onDelete = {
                            deletingSubcategory =
                                subcategory
                        }
                    )
                }
            }

            item {

                Spacer(
                    modifier =
                        Modifier.height(80.dp)
                )
            }
        }
    }

    /*
     * =====================================================
     * ADD SUBCATEGORY
     * =====================================================
     */

    if (showAddDialog) {

        SubcategoryDialog(

            title = "Add Subcategory",

            initialName = "",

            confirmText = "Add",

            onDismiss = {
                showAddDialog = false
            },

            onConfirm = { name ->

                subcategoryViewModel.addSubcategory(

                    categoryId =
                        category.id,

                    name =
                        name,

                    onSuccess = {
                        showAddDialog = false
                    }
                )
            }
        )
    }

    /*
     * =====================================================
     * EDIT SUBCATEGORY
     * =====================================================
     */

    editingSubcategory?.let { subcategory ->

        SubcategoryDialog(

            title = "Edit Subcategory",

            initialName =
                subcategory.name,

            confirmText = "Save",

            onDismiss = {
                editingSubcategory = null
            },

            onConfirm = { name ->

                subcategoryViewModel.updateSubcategory(

                    subcategory =
                        subcategory,

                    name =
                        name,

                    onSuccess = {
                        editingSubcategory = null
                    }
                )
            }
        )
    }

    /*
     * =====================================================
     * DELETE SUBCATEGORY
     * =====================================================
     */

    deletingSubcategory?.let { subcategory ->

        AlertDialog(

            onDismissRequest = {
                deletingSubcategory = null
            },

            title = {
                Text("Delete subcategory?")
            },

            text = {
                Text(
                    "Delete \"${subcategory.name}\"? " +
                            "This action cannot be undone."
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        subcategoryViewModel
                            .deleteSubcategory(
                                subcategory
                            )

                        deletingSubcategory = null
                    }
                ) {

                    Text("Delete")
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {
                        deletingSubcategory = null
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
 * SUBCATEGORY CARD
 * =========================================================
 */

@Composable
private fun SubcategoryCard(
    subcategory: SubcategoryEntity,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    Card(

        modifier =
            Modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(18.dp),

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
                    ),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Column(
                modifier =
                    Modifier.weight(1f)
            ) {

                Text(

                    text =
                        subcategory.name,

                    style =
                        MaterialTheme
                            .typography
                            .bodyLarge,

                    fontWeight =
                        FontWeight.Medium
                )
            }

            IconButton(
                onClick =
                    onEdit
            ) {

                Icon(

                    imageVector =
                        Icons.Default.Edit,

                    contentDescription =
                        "Edit ${subcategory.name}"
                )
            }

            IconButton(
                onClick =
                    onDelete
            ) {

                Icon(

                    imageVector =
                        Icons.Default.Delete,

                    contentDescription =
                        "Delete ${subcategory.name}"
                )
            }
        }
    }
}


/*
 * =========================================================
 * SUBCATEGORY DIALOG
 * =========================================================
 */

@Composable
private fun SubcategoryDialog(
    title: String,
    initialName: String,
    confirmText: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {

    var name by remember(initialName) {
        mutableStateOf(initialName)
    }

    AlertDialog(

        onDismissRequest =
            onDismiss,

        title = {
            Text(title)
        },

        text = {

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
                    Text("Subcategory name")
                }
            )
        },

        confirmButton = {

            Button(

                enabled =
                    name.trim().isNotEmpty(),

                onClick = {
                    onConfirm(name.trim())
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
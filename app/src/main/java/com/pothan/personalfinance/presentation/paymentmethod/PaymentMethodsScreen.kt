package com.pothan.personalfinance.presentation.paymentmethod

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
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pothan.personalfinance.data.local.DatabaseProvider
import com.pothan.personalfinance.data.local.entity.PaymentMethodEntity


/*
 * =========================================================
 * PAYMENT METHODS SCREEN
 * =========================================================
 */

@Composable
fun PaymentMethodsScreen(
    onBack: () -> Unit
) {

    val context =
        LocalContext.current


    /*
     * =====================================================
     * DATABASE
     * =====================================================
     */

    val database =
        remember(context) {

            DatabaseProvider.getDatabase(
                context
            )
        }


    /*
     * =====================================================
     * VIEWMODEL
     * =====================================================
     */

    val paymentMethodViewModel:
            PaymentMethodViewModel =

        viewModel(

            factory =
                PaymentMethodViewModelFactory(

                    database.paymentMethodDao()
                )
        )


    /*
     * =====================================================
     * ACTIVE PAYMENT METHODS
     * =====================================================
     */

    val activePaymentMethods by
    paymentMethodViewModel
        .activePaymentMethods
        .collectAsState()


    /*
     * =====================================================
     * INACTIVE PAYMENT METHODS
     * =====================================================
     */

    val inactivePaymentMethods by
    paymentMethodViewModel
        .inactivePaymentMethods
        .collectAsState()


    /*
     * =====================================================
     * DIALOG STATE
     * =====================================================
     */

    var showAddDialog by remember {

        mutableStateOf(
            false
        )
    }

    var editingMethod by remember {

        mutableStateOf<
                PaymentMethodEntity?
                >(null)
    }

    var showInactive by remember {

        mutableStateOf(
            false
        )
    }


    /*
     * =====================================================
     * SCAFFOLD
     * =====================================================
     */

    Scaffold(

        /*
         * =================================================
         * TOP BAR
         * =================================================
         *
         * statusBarsPadding() is important because
         * MainActivity uses enableEdgeToEdge().
         *
         * It prevents the title and buttons from appearing
         * underneath the Android notification/status bar.
         */

        topBar = {

            Row(

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(
                            horizontal = 12.dp,
                            vertical = 8.dp
                        ),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                /*
                 * BACK
                 */

                TextButton(

                    onClick =
                        onBack
                ) {

                    Text(
                        text =
                            "← Back"
                    )
                }


                /*
                 * CENTER TITLE
                 */

                Spacer(
                    modifier =
                        Modifier.weight(
                            1f
                        )
                )

                Text(

                    text =
                        "Payment Methods",

                    style =
                        MaterialTheme
                            .typography
                            .titleLarge
                )


                /*
                 * RIGHT SPACE
                 */

                Spacer(
                    modifier =
                        Modifier.weight(
                            1f
                        )
                )


                /*
                 * ADD
                 */

                IconButton(

                    onClick = {

                        showAddDialog =
                            true
                    }
                ) {

                    Icon(

                        imageVector =
                            Icons.Default.Add,

                        contentDescription =
                            "Add payment method"
                    )
                }
            }
        }

    ) { paddingValues ->


        /*
         * =================================================
         * CONTENT
         * =================================================
         */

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
                    10.dp
                )
        ) {


            /*
             * =================================================
             * HEADER
             * =================================================
             */

            item {

                Spacer(
                    modifier =
                        Modifier.height(
                            8.dp
                        )
                )

                Text(

                    text =
                        "Active Payment Methods",

                    style =
                        MaterialTheme
                            .typography
                            .titleMedium
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            4.dp
                        )
                )

                Text(

                    text =
                        "These methods are available when adding a transaction.",

                    style =
                        MaterialTheme
                            .typography
                            .bodySmall,

                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            8.dp
                        )
                )
            }


            /*
             * =================================================
             * ACTIVE METHODS
             * =================================================
             */

            if (
                activePaymentMethods.isEmpty()
            ) {

                item {

                    Text(

                        text =
                            "No active payment methods",

                        color =
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant,

                        modifier =
                            Modifier.padding(
                                vertical = 20.dp
                            )
                    )
                }

            } else {

                items(

                    items =
                        activePaymentMethods,

                    key = {
                        it.id
                    }

                ) { paymentMethod ->

                    PaymentMethodItem(

                        paymentMethod =
                            paymentMethod,

                        onEdit = {

                            editingMethod =
                                paymentMethod
                        },

                        onDeactivate = {

                            paymentMethodViewModel
                                .deactivatePaymentMethod(
                                    paymentMethod
                                )
                        }
                    )
                }
            }


            /*
             * =================================================
             * INACTIVE METHODS
             * =================================================
             */

            if (
                inactivePaymentMethods.isNotEmpty()
            ) {

                item {

                    Spacer(
                        modifier =
                            Modifier.height(
                                12.dp
                            )
                    )

                    TextButton(

                        onClick = {

                            showInactive =
                                !showInactive
                        }
                    ) {

                        Icon(

                            imageVector =
                                Icons.Default.Refresh,

                            contentDescription =
                                null
                        )

                        Spacer(
                            modifier =
                                Modifier.padding(
                                    horizontal = 3.dp
                                )
                        )

                        Text(

                            text =
                                if (
                                    showInactive
                                ) {

                                    "Hide inactive methods"

                                } else {

                                    "Show inactive methods"
                                }
                        )
                    }
                }


                /*
                 * =================================================
                 * SHOW INACTIVE
                 * =================================================
                 */

                if (showInactive) {

                    items(

                        items =
                            inactivePaymentMethods,

                        key = {
                            it.id
                        }

                    ) { paymentMethod ->

                        InactivePaymentMethodItem(

                            paymentMethod =
                                paymentMethod,

                            onReactivate = {

                                paymentMethodViewModel
                                    .reactivatePaymentMethod(
                                        paymentMethod
                                    )
                            }
                        )
                    }
                }
            }


            /*
             * =================================================
             * BOTTOM SPACE
             * =================================================
             */

            item {

                Spacer(
                    modifier =
                        Modifier.height(
                            30.dp
                        )
                )
            }
        }
    }


    /*
     * =====================================================
     * ADD PAYMENT METHOD DIALOG
     * =====================================================
     */

    if (showAddDialog) {

        PaymentMethodNameDialog(

            title =
                "Add Payment Method",

            initialName =
                "",

            confirmText =
                "Add",

            onDismiss = {

                showAddDialog =
                    false
            },

            onConfirm = { name ->

                paymentMethodViewModel
                    .addPaymentMethod(
                        name
                    )

                showAddDialog =
                    false
            }
        )
    }


    /*
     * =====================================================
     * EDIT PAYMENT METHOD DIALOG
     * =====================================================
     */

    editingMethod?.let { paymentMethod ->

        PaymentMethodNameDialog(

            title =
                "Edit Payment Method",

            initialName =
                paymentMethod.name,

            confirmText =
                "Save",

            onDismiss = {

                editingMethod =
                    null
            },

            onConfirm = { name ->

                paymentMethodViewModel
                    .updatePaymentMethod(

                        paymentMethod,

                        name
                    )

                editingMethod =
                    null
            }
        )
    }
}


/*
 * =========================================================
 * ACTIVE PAYMENT METHOD ITEM
 * =========================================================
 */

@Composable
private fun PaymentMethodItem(
    paymentMethod:
    PaymentMethodEntity,

    onEdit: () -> Unit,

    onDeactivate: () -> Unit
) {

    var menuExpanded by remember {

        mutableStateOf(
            false
        )
    }


    Card(

        modifier =
            Modifier.fillMaxWidth(),

        colors =
            CardDefaults.cardColors(

                containerColor =
                    MaterialTheme
                        .colorScheme
                        .surface
            )
    ) {

        Row(

            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(

                        start = 16.dp,

                        end = 8.dp,

                        top = 10.dp,

                        bottom = 10.dp
                    ),

            verticalAlignment =
                Alignment.CenterVertically
        ) {


            /*
             * ICON
             */

            Icon(

                imageVector =
                    Icons.Default.CreditCard,

                contentDescription =
                    null,

                tint =
                    MaterialTheme
                        .colorScheme
                        .primary
            )


            Spacer(
                modifier =
                    Modifier.padding(
                        horizontal = 8.dp
                    )
            )


            /*
             * NAME
             */

            Text(

                text =
                    paymentMethod.name,

                style =
                    MaterialTheme
                        .typography
                        .bodyLarge,

                modifier =
                    Modifier.weight(
                        1f
                    )
            )


            /*
             * THREE DOTS
             */

            IconButton(

                onClick = {

                    menuExpanded =
                        true
                }
            ) {

                Icon(

                    imageVector =
                        Icons.Default.MoreVert,

                    contentDescription =
                        "Manage ${paymentMethod.name}"
                )


                /*
                 * DROPDOWN
                 */

                DropdownMenu(

                    expanded =
                        menuExpanded,

                    onDismissRequest = {

                        menuExpanded =
                            false
                    }
                ) {

                    /*
                     * EDIT
                     */

                    DropdownMenuItem(

                        text = {

                            Text(
                                text =
                                    "Edit"
                            )
                        },

                        onClick = {

                            menuExpanded =
                                false

                            onEdit()
                        }
                    )


                    /*
                     * DEACTIVATE
                     */

                    DropdownMenuItem(

                        text = {

                            Text(
                                text =
                                    "Deactivate"
                            )
                        },

                        onClick = {

                            menuExpanded =
                                false

                            onDeactivate()
                        }
                    )
                }
            }
        }
    }
}


/*
 * =========================================================
 * INACTIVE PAYMENT METHOD ITEM
 * =========================================================
 */

@Composable
private fun InactivePaymentMethodItem(
    paymentMethod:
    PaymentMethodEntity,

    onReactivate: () -> Unit
) {

    var menuExpanded by remember {

        mutableStateOf(
            false
        )
    }


    Card(

        modifier =
            Modifier.fillMaxWidth(),

        colors =
            CardDefaults.cardColors(

                containerColor =
                    MaterialTheme
                        .colorScheme
                        .surfaceVariant
            )
    ) {

        Row(

            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(

                        start = 16.dp,

                        end = 8.dp,

                        top = 10.dp,

                        bottom = 10.dp
                    ),

            verticalAlignment =
                Alignment.CenterVertically
        ) {


            /*
             * ICON
             */

            Icon(

                imageVector =
                    Icons.Default.CreditCard,

                contentDescription =
                    null,

                tint =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant
            )


            Spacer(
                modifier =
                    Modifier.padding(
                        horizontal = 8.dp
                    )
            )


            /*
             * NAME + STATUS
             */

            Column(

                modifier =
                    Modifier.weight(
                        1f
                    )
            ) {

                Text(

                    text =
                        paymentMethod.name,

                    style =
                        MaterialTheme
                            .typography
                            .bodyLarge
                )

                Text(

                    text =
                        "Inactive",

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


            /*
             * THREE DOTS
             */

            IconButton(

                onClick = {

                    menuExpanded =
                        true
                }
            ) {

                Icon(

                    imageVector =
                        Icons.Default.MoreVert,

                    contentDescription =
                        "Manage ${paymentMethod.name}"
                )


                /*
                 * DROPDOWN
                 */

                DropdownMenu(

                    expanded =
                        menuExpanded,

                    onDismissRequest = {

                        menuExpanded =
                            false
                    }
                ) {

                    DropdownMenuItem(

                        text = {

                            Text(
                                text =
                                    "Reactivate"
                            )
                        },

                        onClick = {

                            menuExpanded =
                                false

                            onReactivate()
                        }
                    )
                }
            }
        }
    }
}


/*
 * =========================================================
 * ADD / EDIT DIALOG
 * =========================================================
 */

@Composable
private fun PaymentMethodNameDialog(
    title: String,

    initialName: String,

    confirmText: String,

    onDismiss: () -> Unit,

    onConfirm:
        (String) -> Unit
) {

    var name by remember(
        initialName
    ) {

        mutableStateOf(
            initialName
        )
    }


    val isValid =
        name.trim().isNotEmpty()


    AlertDialog(

        onDismissRequest =
            onDismiss,

        title = {

            Text(

                text =
                    title
            )
        },

        text = {

            OutlinedTextField(

                value =
                    name,

                onValueChange = {

                    name =
                        it
                },

                modifier =
                    Modifier.fillMaxWidth(),

                singleLine =
                    true,

                label = {

                    Text(
                        text =
                            "Payment method name"
                    )
                }
            )
        },

        confirmButton = {

            TextButton(

                enabled =
                    isValid,

                onClick = {

                    onConfirm(
                        name.trim()
                    )
                }
            ) {

                Text(
                    text =
                        confirmText
                )
            }
        },

        dismissButton = {

            TextButton(

                onClick =
                    onDismiss
            ) {

                Text(
                    text =
                        "Cancel"
                )
            }
        }
    )
}
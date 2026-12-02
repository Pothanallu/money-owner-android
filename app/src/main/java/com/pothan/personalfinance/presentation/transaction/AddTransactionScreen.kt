package com.pothan.personalfinance.presentation.transaction

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pothan.personalfinance.data.local.DatabaseProvider
import com.pothan.personalfinance.data.local.entity.AccountEntity
import com.pothan.personalfinance.data.local.entity.CategoryEntity
import com.pothan.personalfinance.data.local.entity.SubcategoryEntity
import com.pothan.personalfinance.data.local.entity.TransactionEntity
import com.pothan.personalfinance.data.local.entity.TransactionType
import kotlinx.coroutines.flow.flowOf


@Composable
fun AddTransactionScreen(
    onBack: () -> Unit
) {

    /*
     * =====================================================
     * DATABASE
     * =====================================================
     */

    val context =
        androidx.compose.ui.platform.LocalContext.current

    val database =
        DatabaseProvider.getDatabase(
            context
        )


    /*
     * =====================================================
     * VIEWMODEL
     * =====================================================
     */

    val transactionViewModel:
            TransactionViewModel =

        viewModel(

            factory =
                TransactionViewModelFactory(
                    database.transactionDao()
                )
        )


    /*
     * =====================================================
     * ACCOUNTS
     * =====================================================
     */

    val accounts by
    database
        .accountDao()
        .getActiveAccounts()
        .collectAsState(
            initial = emptyList()
        )


    /*
     * =====================================================
     * PAYMENT METHODS
     * =====================================================
     *
     * IMPORTANT:
     *
     * Payment methods now come directly from Room.
     *
     * Settings
     *     ↓
     * PaymentMethodDao
     *     ↓
     * Active payment methods
     *     ↓
     * Add Transaction
     *
     * There is NO hard-coded payment-method list anymore.
     */

    val paymentMethods by
    database
        .paymentMethodDao()
        .getActivePaymentMethods()
        .collectAsState(
            initial = emptyList()
        )


    /*
     * =====================================================
     * TRANSACTION TYPE
     * =====================================================
     */

    var transactionType by remember {

        mutableStateOf(
            TransactionType.EXPENSE
        )
    }


    /*
     * =====================================================
     * CATEGORIES
     * =====================================================
     */

    val categories by
    database
        .categoryDao()
        .getActiveCategories(
            transactionType
        )
        .collectAsState(
            initial = emptyList()
        )


    /*
     * =====================================================
     * SELECTED ACCOUNT
     * =====================================================
     */

    var selectedAccount by remember {

        mutableStateOf<AccountEntity?>(
            null
        )
    }


    /*
     * =====================================================
     * SELECTED CATEGORY
     * =====================================================
     */

    var selectedCategory by remember {

        mutableStateOf<CategoryEntity?>(
            null
        )
    }


    /*
     * =====================================================
     * SELECTED SUBCATEGORY
     * =====================================================
     */

    var selectedSubcategory by remember {

        mutableStateOf<SubcategoryEntity?>(
            null
        )
    }


    /*
     * =====================================================
     * SUBCATEGORIES
     * =====================================================
     */

    val subcategoryFlow =

        if (
            selectedCategory != null
        ) {

            database
                .subcategoryDao()
                .getActiveSubcategories(
                    selectedCategory!!.id
                )

        } else {

            flowOf(
                emptyList<SubcategoryEntity>()
            )
        }


    val subcategories by
    subcategoryFlow
        .collectAsState(
            initial = emptyList()
        )


    /*
     * =====================================================
     * AMOUNT
     * =====================================================
     */

    var amount by remember {

        mutableStateOf("")
    }


    /*
     * =====================================================
     * NAME
     * =====================================================
     */

    var name by remember {

        mutableStateOf("")
    }


    /*
     * =====================================================
     * NOTE
     * =====================================================
     */

    var note by remember {

        mutableStateOf("")
    }


    /*
     * =====================================================
     * SELECTED PAYMENT METHOD
     * =====================================================
     */

    var selectedPaymentMethodId by remember {

        mutableStateOf<Long?>(
            null
        )
    }

    var paymentExpanded by remember {

        mutableStateOf(
            false
        )
    }


    /*
     * =====================================================
     * KEEP SELECTION VALID
     * =====================================================
     *
     * If the currently selected payment method is
     * deactivated somewhere else, clear the selection.
     */

    if (
        selectedPaymentMethodId != null &&
        paymentMethods.none {
            it.id ==
                    selectedPaymentMethodId
        }
    ) {

        selectedPaymentMethodId =
            null
    }


    val selectedPaymentMethod =
        paymentMethods.firstOrNull {

            it.id ==
                    selectedPaymentMethodId
        }


    /*
     * =====================================================
     * SCREEN
     * =====================================================
     */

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
                            .height(
                                64.dp
                            )
                            .padding(
                                horizontal = 8.dp
                            ),

                    verticalAlignment =
                        Alignment.CenterVertically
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
                            "Add Transaction",

                        style =
                            MaterialTheme
                                .typography
                                .titleLarge,

                        modifier =
                            Modifier.padding(
                                start = 8.dp
                            )
                    )
                }
            }
        }

    ) { paddingValues ->


        Column(

            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        paddingValues
                    )
                    .padding(
                        horizontal = 20.dp
                    )
                    .verticalScroll(
                        rememberScrollState()
                    ),

            verticalArrangement =
                Arrangement.spacedBy(
                    14.dp
                )
        ) {

            Spacer(
                modifier =
                    Modifier.height(
                        4.dp
                    )
            )


            /*
             * =================================================
             * TRANSACTION TYPE
             * =================================================
             */

            Text(

                text =
                    "Transaction Type",

                style =
                    MaterialTheme
                        .typography
                        .labelLarge
            )


            /*
             * EXPENSE + INCOME
             */

            Row(

                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(
                        12.dp
                    )
            ) {

                /*
                 * EXPENSE
                 */

                Button(

                    onClick = {

                        if (
                            transactionType !=
                            TransactionType.EXPENSE
                        ) {

                            transactionType =
                                TransactionType.EXPENSE

                            selectedCategory =
                                null

                            selectedSubcategory =
                                null
                        }
                    },

                    modifier =
                        Modifier.weight(
                            1f
                        ),

                    colors =
                        ButtonDefaults
                            .buttonColors(

                                containerColor =
                                    if (
                                        transactionType ==
                                        TransactionType.EXPENSE
                                    ) {

                                        MaterialTheme
                                            .colorScheme
                                            .primary

                                    } else {

                                        MaterialTheme
                                            .colorScheme
                                            .surfaceVariant
                                    },

                                contentColor =
                                    if (
                                        transactionType ==
                                        TransactionType.EXPENSE
                                    ) {

                                        MaterialTheme
                                            .colorScheme
                                            .onPrimary

                                    } else {

                                        MaterialTheme
                                            .colorScheme
                                            .onSurfaceVariant
                                    }
                            )
                ) {

                    Text(
                        text =
                            "Expense"
                    )
                }


                /*
                 * INCOME
                 */

                Button(

                    onClick = {

                        if (
                            transactionType !=
                            TransactionType.INCOME
                        ) {

                            transactionType =
                                TransactionType.INCOME

                            selectedCategory =
                                null

                            selectedSubcategory =
                                null
                        }
                    },

                    modifier =
                        Modifier.weight(
                            1f
                        ),

                    colors =
                        ButtonDefaults
                            .buttonColors(

                                containerColor =
                                    if (
                                        transactionType ==
                                        TransactionType.INCOME
                                    ) {

                                        MaterialTheme
                                            .colorScheme
                                            .primary

                                    } else {

                                        MaterialTheme
                                            .colorScheme
                                            .surfaceVariant
                                    },

                                contentColor =
                                    if (
                                        transactionType ==
                                        TransactionType.INCOME
                                    ) {

                                        MaterialTheme
                                            .colorScheme
                                            .onPrimary

                                    } else {

                                        MaterialTheme
                                            .colorScheme
                                            .onSurfaceVariant
                                    }
                            )
                ) {

                    Text(
                        text =
                            "Income"
                    )
                }
            }


            /*
             * =================================================
             * AMOUNT
             * =================================================
             */

            OutlinedTextField(

                value =
                    amount,

                onValueChange = { value ->

                    if (
                        value.isEmpty() ||
                        value.matches(
                            Regex(
                                """\d*\.?\d{0,2}"""
                            )
                        )
                    ) {

                        amount =
                            value
                    }
                },

                modifier =
                    Modifier.fillMaxWidth(),

                label = {

                    Text(
                        text =
                            "Amount"
                    )
                },

                placeholder = {

                    Text(
                        text =
                            "₹0.00"
                    )
                },

                singleLine =
                    true
            )


            /*
             * =================================================
             * ACCOUNT
             * =================================================
             */

            AccountDropdown(

                accounts =
                    accounts,

                selectedAccount =
                    selectedAccount,

                onAccountSelected = { account ->

                    selectedAccount =
                        account
                }
            )


            /*
             * =================================================
             * CATEGORY
             * =================================================
             */

            CategoryDropdown(

                categories =
                    categories,

                selectedCategory =
                    selectedCategory,

                onCategorySelected = { category ->

                    selectedCategory =
                        category

                    selectedSubcategory =
                        null
                }
            )


            /*
             * =================================================
             * SUBCATEGORY
             * =================================================
             */

            if (
                selectedCategory != null
            ) {

                SubcategoryDropdown(

                    subcategories =
                        subcategories,

                    selectedSubcategory =
                        selectedSubcategory,

                    onSubcategorySelected =
                        { subcategory ->

                            selectedSubcategory =
                                subcategory
                        },

                    label =
                        "Subcategory"
                )
            }


            /*
             * =================================================
             * TRANSACTION NAME
             * =================================================
             */

            OutlinedTextField(

                value =
                    name,

                onValueChange = { value ->

                    name =
                        value
                },

                modifier =
                    Modifier.fillMaxWidth(),

                label = {

                    Text(
                        text =
                            "Transaction name"
                    )
                },

                placeholder = {

                    Text(
                        text =
                            "e.g. Groceries"
                    )
                },

                singleLine =
                    true
            )


            /*
             * =================================================
             * PAYMENT METHOD
             * =================================================
             */

            Column(

                modifier =
                    Modifier.fillMaxWidth()
            ) {

                Text(

                    text =
                        "Payment Method",

                    style =
                        MaterialTheme
                            .typography
                            .labelLarge
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            6.dp
                        )
                )


                /*
                 * =================================================
                 * NO PAYMENT METHODS
                 * =================================================
                 */

                if (
                    paymentMethods.isEmpty()
                ) {

                    Text(

                        text =
                            "No payment methods available. Add one in Settings.",

                        style =
                            MaterialTheme
                                .typography
                                .bodyMedium,

                        color =
                            MaterialTheme
                                .colorScheme
                                .error,

                        modifier =
                            Modifier.padding(
                                vertical = 8.dp
                            )
                    )

                } else {

                    /*
                     * =================================================
                     * PAYMENT METHOD BUTTON
                     * =================================================
                     */

                    Button(

                        onClick = {

                            paymentExpanded =
                                !paymentExpanded
                        },

                        modifier =
                            Modifier.fillMaxWidth()
                    ) {

                        Text(

                            text =
                                selectedPaymentMethod
                                    ?.name
                                    ?: "Select payment method"
                        )
                    }


                    /*
                     * =================================================
                     * PAYMENT METHOD DROPDOWN
                     * =================================================
                     */

                    DropdownMenu(

                        expanded =
                            paymentExpanded,

                        onDismissRequest = {

                            paymentExpanded =
                                false
                        }

                    ) {

                        paymentMethods.forEach { method ->

                            DropdownMenuItem(

                                text = {

                                    Text(

                                        text =
                                            method.name
                                    )
                                },

                                onClick = {

                                    selectedPaymentMethodId =
                                        method.id

                                    paymentExpanded =
                                        false
                                }
                            )
                        }
                    }
                }
            }


            /*
             * =================================================
             * NOTE
             * =================================================
             */

            OutlinedTextField(

                value =
                    note,

                onValueChange = { value ->

                    note =
                        value
                },

                modifier =
                    Modifier.fillMaxWidth(),

                label = {

                    Text(
                        text =
                            "Note"
                    )
                },

                minLines =
                    3
            )


            Spacer(
                modifier =
                    Modifier.height(
                        8.dp
                    )
            )


            /*
             * =================================================
             * SAVE
             * =================================================
             */

            Button(

                onClick = {

                    val amountValue =
                        amount.toDoubleOrNull()
                            ?: return@Button

                    val account =
                        selectedAccount
                            ?: return@Button

                    val category =
                        selectedCategory
                            ?: return@Button

                    val selectedPayment =
                        selectedPaymentMethod
                            ?: return@Button

                    val now =
                        System.currentTimeMillis()


                    /*
                     * =================================================
                     * CREATE TRANSACTION
                     * =================================================
                     *
                     * TransactionEntity currently stores the payment
                     * method as a String, so we save the selected
                     * PaymentMethodEntity.name here.
                     *
                     * Later, if we decide to migrate transactions
                     * to paymentMethodId, we can do that separately.
                     */

                    val transaction =
                        TransactionEntity(

                            id =
                                0L,

                            type =
                                transactionType,

                            amount =
                                amountValue,

                            accountId =
                                account.id,

                            categoryId =
                                category.id,

                            subcategoryId =
                                selectedSubcategory?.id,

                            name =
                                name.trim(),

                            transactionDate =
                                now,

                            transactionTime =
                                now,

                            paymentMethod =
                                selectedPayment.name,

                            note =
                                note
                                    .trim()
                                    .ifEmpty {
                                        null
                                    },

                            receiptPath =
                                null,

                            createdAt =
                                now,

                            updatedAt =
                                now
                        )


                    transactionViewModel
                        .saveTransaction(

                            transaction =
                                transaction,

                            onSuccess = {

                                onBack()
                            }
                        )
                },

                enabled =

                    amount
                        .toDoubleOrNull()
                            != null &&

                            selectedAccount != null &&

                            selectedCategory != null &&

                            selectedPaymentMethod != null &&

                            name
                                .trim()
                                .isNotEmpty(),

                modifier =
                    Modifier.fillMaxWidth()

            ) {

                Text(
                    text =
                        "Save Transaction"
                )
            }


            Spacer(
                modifier =
                    Modifier.height(
                        40.dp
                    )
            )
        }
    }
}
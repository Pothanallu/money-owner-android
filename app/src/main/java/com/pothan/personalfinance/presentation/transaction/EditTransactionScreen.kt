package com.pothan.personalfinance.presentation.transaction

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pothan.personalfinance.data.local.DatabaseProvider
import com.pothan.personalfinance.data.local.dao.TransactionDao
import com.pothan.personalfinance.data.local.entity.AccountEntity
import com.pothan.personalfinance.data.local.entity.CategoryEntity
import com.pothan.personalfinance.data.local.entity.SubcategoryEntity
import com.pothan.personalfinance.data.local.entity.TransactionEntity
import com.pothan.personalfinance.data.local.entity.TransactionType
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/*
 * =========================================================
 * EDIT TRANSACTION SCREEN
 * =========================================================
 *
 * This first edit version safely edits the user-entered
 * fields without changing account/category relationships.
 * The existing foreign-key IDs remain intact.
 */

@Composable
fun EditTransactionScreen(
    transaction: TransactionEntity,
    transactionDao: TransactionDao,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {

    val context =
        androidx.compose.ui.platform.LocalContext.current

    val database =
        DatabaseProvider.getDatabase(context)

    val scope =
        androidx.compose.runtime.rememberCoroutineScope()

    /*
     * =====================================================
     * TRANSACTION TYPE
     * =====================================================
     */

    /*
     * The transaction type is fixed while editing.
     *
     * If the user opened an Income transaction,
     * this screen stays in Income mode.
     *
     * If the user opened an Expense transaction,
     * this screen stays in Expense mode.
     *
     * We do not allow changing Income <-> Expense here
     * because that also changes which category set belongs
     * to the transaction.
     */
    val transactionType =
        transaction.type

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

    var selectedAccount by remember(
        transaction.id
    ) {
        mutableStateOf<AccountEntity?>(null)
    }

    /*
     * =====================================================
     * SELECTED CATEGORY
     * =====================================================
     */

    var selectedCategory by remember(
        transaction.id
    ) {
        mutableStateOf<CategoryEntity?>(null)
    }

    /*
     * =====================================================
     * SELECTED SUBCATEGORY
     * =====================================================
     */

    var selectedSubcategory by remember(
        transaction.id
    ) {
        mutableStateOf<SubcategoryEntity?>(null)
    }

    /*
     * =====================================================
     * LOAD EXISTING DATABASE OBJECTS
     * =====================================================
     *
     * The transaction stores IDs. We resolve those IDs
     * against the current Room data so the dropdowns show
     * the existing selections.
     */

    LaunchedEffect(
        transaction.id,
        accounts,
        categories
    ) {

        selectedAccount =
            accounts.firstOrNull {
                it.id == transaction.accountId
            }

        selectedCategory =
            categories.firstOrNull {
                it.id == transaction.categoryId
            }
    }

    val subcategories =
        if (selectedCategory != null) {

            database
                .subcategoryDao()
                .getActiveSubcategories(
                    selectedCategory!!.id
                )

        } else {

            kotlinx.coroutines.flow.flowOf(
                emptyList<SubcategoryEntity>()
            )
        }

    val subcategoryList by
    subcategories.collectAsState(
        initial = emptyList()
    )

    LaunchedEffect(
        transaction.id,
        selectedCategory,
        subcategoryList
    ) {

        selectedSubcategory =
            subcategoryList.firstOrNull {
                it.id == transaction.subcategoryId
            }
    }

    /*
     * =====================================================
     * TEXT FIELDS
     * =====================================================
     */

    var amount by remember(
        transaction.id
    ) {
        mutableStateOf(
            transaction.amount
                .toString()
        )
    }

    var name by remember(
        transaction.id
    ) {
        mutableStateOf(
            transaction.name
        )
    }

    var paymentMethod by remember(
        transaction.id
    ) {
        mutableStateOf(
            transaction.paymentMethod
        )
    }

    var note by remember(
        transaction.id
    ) {
        mutableStateOf(
            transaction.note.orEmpty()
        )
    }

    /*
     * =====================================================
     * DATE / TIME
     * =====================================================
     */

    var transactionTimestamp by remember(
        transaction.id
    ) {
        mutableStateOf(
            transaction.transactionDate
        )
    }

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    var showTimePicker by remember {
        mutableStateOf(false)
    }

    /*
     * =====================================================
     * ERROR
     * =====================================================
     */

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    /*
     * =====================================================
     * DATE / TIME DISPLAY
     * =====================================================
     */

    val formattedDate =
        SimpleDateFormat(
            "dd MMMM yyyy",
            Locale.getDefault()
        ).format(
            transactionTimestamp
        )

    val formattedTime =
        SimpleDateFormat(
            "hh:mm a",
            Locale.getDefault()
        ).format(
            transactionTimestamp
        )

    /*
     * =====================================================
     * DATE PICKER
     * =====================================================
     */

    if (showDatePicker) {

        val selectedCalendar =
            Calendar.getInstance().apply {
                timeInMillis =
                    transactionTimestamp
            }

        DatePickerDialog(

            context,

            { _, year, month, dayOfMonth ->

                val updatedCalendar =
                    Calendar.getInstance().apply {

                        timeInMillis =
                            transactionTimestamp

                        set(
                            Calendar.YEAR,
                            year
                        )

                        set(
                            Calendar.MONTH,
                            month
                        )

                        set(
                            Calendar.DAY_OF_MONTH,
                            dayOfMonth
                        )
                    }

                transactionTimestamp =
                    updatedCalendar.timeInMillis

                showDatePicker = false
            },

            selectedCalendar.get(
                Calendar.YEAR
            ),

            selectedCalendar.get(
                Calendar.MONTH
            ),

            selectedCalendar.get(
                Calendar.DAY_OF_MONTH
            )

        ).apply {

            setOnDismissListener {
                showDatePicker = false
            }

        }.show()
    }

    /*
     * =====================================================
     * TIME PICKER
     * =====================================================
     */

    if (showTimePicker) {

        val selectedCalendar =
            Calendar.getInstance().apply {
                timeInMillis =
                    transactionTimestamp
            }

        TimePickerDialog(

            context,

            { _, hourOfDay, minute ->

                val updatedCalendar =
                    Calendar.getInstance().apply {

                        timeInMillis =
                            transactionTimestamp

                        set(
                            Calendar.HOUR_OF_DAY,
                            hourOfDay
                        )

                        set(
                            Calendar.MINUTE,
                            minute
                        )

                        set(
                            Calendar.SECOND,
                            0
                        )

                        set(
                            Calendar.MILLISECOND,
                            0
                        )
                    }

                transactionTimestamp =
                    updatedCalendar.timeInMillis

                showTimePicker = false
            },

            selectedCalendar.get(
                Calendar.HOUR_OF_DAY
            ),

            selectedCalendar.get(
                Calendar.MINUTE
            ),

            false

        ).apply {

            setOnDismissListener {
                showTimePicker = false
            }

        }.show()
    }

    /*
     * =====================================================
     * SCREEN
     * =====================================================
     */

    Scaffold(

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

                TextButton(
                    onClick =
                        onBack
                ) {

                    Text("← Back")
                }

                Spacer(
                    modifier =
                        Modifier.width(8.dp)
                )

                Text(

                    text =
                        "Edit Transaction",

                    style =
                        MaterialTheme
                            .typography
                            .titleLarge,

                    fontWeight =
                        FontWeight.Bold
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
                    14.dp
                )
        ) {

            /*
             * =================================================
             * TRANSACTION TYPE
             * =================================================
             *
             * Type is read-only during editing.
             * The screen automatically follows the transaction
             * that was opened.
             */

            item {

                Text(

                    text =
                        "Transaction Type",

                    style =
                        MaterialTheme
                            .typography
                            .labelLarge
                )

                Spacer(
                    modifier =
                        Modifier.height(6.dp)
                )

                OutlinedTextField(

                    value =
                        if (
                            transactionType ==
                            TransactionType.INCOME
                        ) {
                            "Income"
                        } else {
                            "Expense"
                        },

                    onValueChange = {},

                    modifier =
                        Modifier.fillMaxWidth(),

                    readOnly = true,

                    singleLine = true
                )
            }

            /*
             * =================================================
             * AMOUNT
             * =================================================
             */

            item {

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

                            amount = value
                        }
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    label = {
                        Text("Amount")
                    },

                    placeholder = {
                        Text("₹0.00")
                    },

                    singleLine = true
                )
            }

            /*
             * =================================================
             * ACCOUNT
             * =================================================
             */

            item {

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
            }

            /*
             * =================================================
             * CATEGORY
             * =================================================
             */

            item {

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
            }

            /*
             * =================================================
             * SUBCATEGORY
             * =================================================
             */

            if (
                selectedCategory != null
            ) {

                item {

                    SubcategoryDropdown(

                        subcategories =
                            subcategoryList,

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
            }

            /*
             * =================================================
             * TRANSACTION NAME
             * =================================================
             */

            item {

                OutlinedTextField(

                    value =
                        name,

                    onValueChange = {
                        name = it
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    label = {
                        Text("Transaction name")
                    },

                    placeholder = {
                        Text("e.g. Groceries")
                    },

                    singleLine = true
                )
            }

            /*
             * =================================================
             * DATE
             * =================================================
             */

            item {

                OutlinedTextField(

                    value =
                        formattedDate,

                    onValueChange = {},

                    readOnly = true,

                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                showDatePicker =
                                    true
                            },

                    label = {
                        Text("Date")
                    },

                    singleLine = true,

                    supportingText = {
                        Text("Tap to change date")
                    }
                )
            }

            /*
             * =================================================
             * TIME
             * =================================================
             */

            item {

                OutlinedTextField(

                    value =
                        formattedTime,

                    onValueChange = {},

                    readOnly = true,

                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                showTimePicker =
                                    true
                            },

                    label = {
                        Text("Time")
                    },

                    singleLine = true,

                    supportingText = {
                        Text("Tap to change time")
                    }
                )
            }

            /*
             * =================================================
             * PAYMENT METHOD
             * =================================================
             */

            item {

                PaymentMethodEditDropdown(

                    selectedMethod =
                        paymentMethod,

                    onMethodSelected = {
                        paymentMethod = it
                    }
                )
            }

            /*
             * =================================================
             * NOTE
             * =================================================
             */

            item {

                OutlinedTextField(

                    value =
                        note,

                    onValueChange = {
                        note = it
                    },

                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(120.dp),

                    label = {
                        Text("Note (optional)")
                    },

                    minLines = 3
                )
            }

            /*
             * =================================================
             * ERROR
             * =================================================
             */

            errorMessage?.let { message ->

                item {

                    Text(

                        text =
                            message,

                        color =
                            MaterialTheme
                                .colorScheme
                                .error,

                        style =
                            MaterialTheme
                                .typography
                                .bodySmall
                    )
                }
            }

            /*
             * =================================================
             * SAVE CHANGES
             * =================================================
             */

            item {

                Button(

                    modifier =
                        Modifier.fillMaxWidth(),

                    enabled =
                        amount
                            .toDoubleOrNull()
                            ?.let {
                                it > 0.0
                            }
                                == true &&
                                selectedAccount != null &&
                                selectedCategory != null &&
                                name.trim()
                                    .isNotEmpty(),

                    onClick = {

                        val amountValue =
                            amount
                                .trim()
                                .toDoubleOrNull()

                        val account =
                            selectedAccount

                        val category =
                            selectedCategory

                        if (
                            amountValue == null ||
                            amountValue <= 0.0
                        ) {

                            errorMessage =
                                "Enter a valid amount."

                            return@Button
                        }

                        if (
                            account == null
                        ) {

                            errorMessage =
                                "Please select an account."

                            return@Button
                        }

                        if (
                            category == null
                        ) {

                            errorMessage =
                                "Please select a category."

                            return@Button
                        }

                        if (
                            name.trim().isEmpty()
                        ) {

                            errorMessage =
                                "Transaction name cannot be empty."

                            return@Button
                        }

                        errorMessage = null

                        val updatedTransaction =
                            transaction.copy(

                                /*
                                 * Keep the same primary key.
                                 */

                                id =
                                    transaction.id,

                                type =
                                    transactionType,

                                amount =
                                    amountValue,

                                accountId =
                                    account.id,

                                categoryId =
                                    category.id,

                                subcategoryId =
                                    selectedSubcategory
                                        ?.id,

                                name =
                                    name.trim(),

                                transactionDate =
                                    transactionTimestamp,

                                transactionTime =
                                    transactionTimestamp,

                                paymentMethod =
                                    paymentMethod,

                                note =
                                    note.trim()
                                        .ifEmpty {
                                            null
                                        },

                                /*
                                 * Keep existing receipt.
                                 */

                                receiptPath =
                                    transaction.receiptPath,

                                /*
                                 * Keep original creation time.
                                 */

                                createdAt =
                                    transaction.createdAt,

                                updatedAt =
                                    System
                                        .currentTimeMillis()
                            )

                        scope.launch {

                            val updatedRows =
                                transactionDao.update(
                                    updatedTransaction
                                )

                            if (
                                updatedRows > 0
                            ) {

                                onSaved()

                            } else {

                                errorMessage =
                                    "Transaction could not be updated."
                            }
                        }
                    }
                ) {

                    Icon(

                        imageVector =
                            Icons.Default.Edit,

                        contentDescription =
                            null
                    )

                    Spacer(
                        modifier =
                            Modifier.width(6.dp)
                    )

                    Text(
                        text =
                            "Save Changes"
                    )
                }
            }

            item {

                Spacer(
                    modifier =
                        Modifier.height(30.dp)
                )
            }
        }
    }
}


/*
 * =========================================================
 * PAYMENT METHOD DROPDOWN FOR EDIT
 * =========================================================
 */

@Composable
private fun PaymentMethodEditDropdown(
    selectedMethod: String,
    onMethodSelected: (String) -> Unit
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    val paymentMethods =
        listOf(
            "UPI",
            "Cash",
            "Debit Card",
            "Credit Card",
            "Bank Transfer",
            "Other"
        )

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
                Modifier.height(6.dp)
        )

        Button(

            onClick = {
                expanded = true
            },

            modifier =
                Modifier.fillMaxWidth()
        ) {

            Text(
                text =
                    selectedMethod
            )
        }

        androidx.compose.material3.DropdownMenu(

            expanded =
                expanded,

            onDismissRequest = {
                expanded = false
            }
        ) {

            paymentMethods.forEach { method ->

                androidx.compose.material3.DropdownMenuItem(

                    text = {
                        Text(method)
                    },

                    onClick = {

                        onMethodSelected(
                            method
                        )

                        expanded = false
                    }
                )
            }
        }
    }
}

private fun formatEditCurrency(amount: Double): String =
    String.format(
        Locale.getDefault(),
        "₹%,.2f",
        amount
    )
package com.pothan.personalfinance

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pothan.personalfinance.data.local.DatabaseProvider
import com.pothan.personalfinance.data.local.entity.CategoryEntity
import com.pothan.personalfinance.data.local.entity.SubcategoryEntity
import com.pothan.personalfinance.presentation.category.CategoryViewModel
import com.pothan.personalfinance.presentation.category.CategoryViewModelFactory
import com.pothan.personalfinance.presentation.subcategory.SubcategoryViewModel
import com.pothan.personalfinance.presentation.subcategory.SubcategoryViewModelFactory
import com.pothan.personalfinance.presentation.transaction.CategoryDropdown
import com.pothan.personalfinance.presentation.transaction.PaymentMethodDropdown
import com.pothan.personalfinance.presentation.transaction.SubcategoryDropdown
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import com.pothan.personalfinance.presentation.transaction.TransactionViewModel
import com.pothan.personalfinance.presentation.transaction.TransactionViewModelFactory
import com.pothan.personalfinance.data.local.entity.TransactionEntity
import com.pothan.personalfinance.data.local.entity.TransactionType
import com.pothan.personalfinance.data.local.entity.AccountEntity
import com.pothan.personalfinance.presentation.transaction.AccountDropdown

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    onBack: () -> Unit
) {

    // --------------------------------------------------
    // DATABASE
    // --------------------------------------------------

    val context = androidx.compose.ui.platform.LocalContext.current

    val database = DatabaseProvider.getDatabase(context)

    val accounts by database
        .accountDao()
        .getActiveAccounts()
        .collectAsState(initial = emptyList())

    val categoryViewModel: CategoryViewModel = viewModel(
        factory = CategoryViewModelFactory(
            database.categoryDao()
        )
    )

    val subcategoryViewModel: SubcategoryViewModel = viewModel(
        factory = SubcategoryViewModelFactory(
            database.subcategoryDao()
        )
    )

    val transactionViewModel: TransactionViewModel = viewModel(
        factory = TransactionViewModelFactory(
            database.transactionDao()
        )
    )

    val expenseCategories by categoryViewModel
        .expenseCategories
        .collectAsState()

    val incomeCategories by categoryViewModel
        .incomeCategories
        .collectAsState()

    val subcategories by subcategoryViewModel
        .subcategories
        .collectAsState()

    // --------------------------------------------------
    // TRANSACTION STATE
    // --------------------------------------------------

    var selectedAccount by remember {
        mutableStateOf<AccountEntity?>(null)
    }

    var isIncome by remember {
        mutableStateOf(false)
    }

    var amount by remember {
        mutableStateOf("")
    }

    var selectedCategory by remember {
        mutableStateOf<CategoryEntity?>(null)
    }

    var selectedSubcategory by remember {
        mutableStateOf<SubcategoryEntity?>(null)
    }

    var name by remember {
        mutableStateOf("")
    }

    var paymentMethod by remember {
        mutableStateOf("")
    }

    var note by remember {
        mutableStateOf("")
    }

    // --------------------------------------------------
    // DATE STATE
    // --------------------------------------------------

    var selectedDateMillis by remember {
        mutableStateOf(System.currentTimeMillis())
    }

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    // --------------------------------------------------
    // TIME STATE
    // --------------------------------------------------

    val currentCalendar = remember {
        Calendar.getInstance()
    }

    var selectedHour by remember {
        mutableStateOf(currentCalendar.get(Calendar.HOUR_OF_DAY))
    }

    var selectedMinute by remember {
        mutableStateOf(currentCalendar.get(Calendar.MINUTE))
    }

    var showTimePicker by remember {
        mutableStateOf(false)
    }

    // --------------------------------------------------
    // FORMATTED DATE
    // --------------------------------------------------

    val formattedDate = remember(selectedDateMillis) {

        SimpleDateFormat(
            "dd MMM yyyy",
            Locale.getDefault()
        ).format(
            Date(selectedDateMillis)
        )
    }

    // --------------------------------------------------
    // FORMATTED TIME
    // --------------------------------------------------

    val formattedTime = remember(
        selectedHour,
        selectedMinute
    ) {

        val calendar = Calendar.getInstance()

        calendar.set(
            Calendar.HOUR_OF_DAY,
            selectedHour
        )

        calendar.set(
            Calendar.MINUTE,
            selectedMinute
        )

        SimpleDateFormat(
            "hh:mm a",
            Locale.getDefault()
        ).format(
            calendar.time
        )
    }

    val transactionTimestamp = remember(
        selectedDateMillis,
        selectedHour,
        selectedMinute
    ) {

        val calendar = Calendar.getInstance()

        calendar.timeInMillis = selectedDateMillis

        calendar.set(
            Calendar.HOUR_OF_DAY,
            selectedHour
        )

        calendar.set(
            Calendar.MINUTE,
            selectedMinute
        )

        calendar.set(
            Calendar.SECOND,
            0
        )

        calendar.set(
            Calendar.MILLISECOND,
            0
        )

        calendar.timeInMillis
    }

    // --------------------------------------------------
    // SCREEN
    // --------------------------------------------------

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text("Add Transaction")
                },

                navigationIcon = {

                    IconButton(
                        onClick = onBack
                    ) {

                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }

    ) { paddingValues ->

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(horizontal = 20.dp),

            verticalArrangement =
                Arrangement.spacedBy(14.dp)
        ) {

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            // --------------------------------------------------
            // EXPENSE / INCOME
            // --------------------------------------------------

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Button(
                    modifier = Modifier.weight(1f),

                    onClick = {

                        isIncome = false

                        selectedCategory = null
                        selectedSubcategory = null

                        subcategoryViewModel
                            .selectCategory(null)
                    }
                ) {

                    Text("Expense")
                }

                Button(
                    modifier = Modifier.weight(1f),

                    onClick = {

                        isIncome = true

                        selectedCategory = null
                        selectedSubcategory = null

                        subcategoryViewModel
                            .selectCategory(null)
                    }
                ) {

                    Text("Income")
                }
            }

            AccountDropdown(
                accounts = accounts,
                selectedAccount = selectedAccount,
                onAccountSelected = { account ->
                    selectedAccount = account
                }
            )

            // --------------------------------------------------
            // AMOUNT
            // --------------------------------------------------

            OutlinedTextField(

                value = amount,

                onValueChange = {
                    amount = it
                },

                modifier = Modifier.fillMaxWidth(),

                label = {
                    Text("Amount")
                },

                prefix = {
                    Text("₹ ")
                },

                singleLine = true,

                keyboardOptions = KeyboardOptions(
                    keyboardType =
                        KeyboardType.Decimal
                )
            )

            // --------------------------------------------------
            // CATEGORY
            // --------------------------------------------------

            CategoryDropdown(

                categories = if (isIncome) {
                    incomeCategories
                } else {
                    expenseCategories
                },

                selectedCategory =
                    selectedCategory,

                onCategorySelected = { category ->

                    selectedCategory = category

                    selectedSubcategory = null

                    subcategoryViewModel
                        .selectCategory(category.id)
                }
            )

            // --------------------------------------------------
            // SUBCATEGORY
            // --------------------------------------------------

            SubcategoryDropdown(

                subcategories = subcategories,

                selectedSubcategory =
                    selectedSubcategory,

                onSubcategorySelected = {
                    selectedSubcategory = it
                },

                label = if (isIncome) {
                    "Source"
                } else {
                    "Subcategory"
                }
            )

            // --------------------------------------------------
            // TRANSACTION NAME
            // --------------------------------------------------

            OutlinedTextField(

                value = name,

                onValueChange = {
                    name = it
                },

                modifier = Modifier.fillMaxWidth(),

                label = {

                    Text(
                        if (isIncome) {
                            "Income name"
                        } else {
                            "Expense name"
                        }
                    )
                },

                singleLine = true
            )

            // --------------------------------------------------
            // DATE
            // --------------------------------------------------

            OutlinedTextField(

                value = formattedDate,

                onValueChange = {},

                readOnly = true,

                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        showDatePicker = true
                    },

                label = {
                    Text("Date")
                },

                leadingIcon = {

                    Icon(
                        imageVector =
                            Icons.Default.CalendarToday,

                        contentDescription =
                            "Select date"
                    )
                },

                singleLine = true,

                supportingText = {
                    Text("Tap to select date")
                }
            )

            // --------------------------------------------------
            // TIME
            // --------------------------------------------------

            OutlinedTextField(

                value = formattedTime,

                onValueChange = {},

                readOnly = true,

                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        showTimePicker = true
                    },

                label = {
                    Text("Time")
                },

                leadingIcon = {

                    Icon(
                        imageVector =
                            Icons.Default.AccessTime,

                        contentDescription =
                            "Select time"
                    )
                },

                singleLine = true,

                supportingText = {
                    Text("Tap to select time")
                }
            )

            // --------------------------------------------------
            // PAYMENT METHOD
            // --------------------------------------------------

            PaymentMethodDropdown(

                selectedMethod =
                    paymentMethod,

                onMethodSelected = { method ->
                    paymentMethod = method
                }
            )

            // --------------------------------------------------
            // NOTE
            // --------------------------------------------------

            OutlinedTextField(

                value = note,

                onValueChange = {
                    note = it
                },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),

                label = {
                    Text("Note (optional)")
                }
            )

            // --------------------------------------------------
            // RECEIPT
            // --------------------------------------------------

            Card(

                modifier = Modifier.fillMaxWidth(),

                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme
                            .colorScheme
                            .surfaceVariant
                )
            ) {

                Row(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),

                    horizontalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.AttachFile,

                        contentDescription = null
                    )

                    Column {

                        Text(
                            text = "Receipt",

                            style =
                                MaterialTheme
                                    .typography
                                    .titleSmall
                        )

                        Text(
                            text =
                                "Add a receipt photo later",

                            style =
                                MaterialTheme
                                    .typography
                                    .bodySmall
                        )
                    }
                }
            }

            // --------------------------------------------------
            // SAVE
            // --------------------------------------------------

            Button(

                modifier = Modifier.fillMaxWidth(),

                onClick = {

                    val amountValue = amount.toDoubleOrNull()

                    if (
                        amountValue == null ||
                        amountValue <= 0 ||
                        selectedAccount == null ||
                        selectedCategory == null
                    ) {
                        return@Button
                    }

                    val transaction = TransactionEntity(

                        type = if (isIncome) {
                            TransactionType.INCOME
                        } else {
                            TransactionType.EXPENSE
                        },

                        amount = amountValue,

                        accountId = selectedAccount!!.id,

                        categoryId = selectedCategory!!.id,

                        subcategoryId = selectedSubcategory?.id,

                        name = name.trim(),

                        transactionDate = transactionTimestamp,

                        transactionTime = transactionTimestamp,

                        paymentMethod = paymentMethod,

                        note = note.trim().ifEmpty {
                            null
                        },

                        receiptPath = null,

                        createdAt = System.currentTimeMillis(),

                        updatedAt = System.currentTimeMillis()
                    )

                    transactionViewModel.saveTransaction(
                        transaction = transaction,

                        onSuccess = {
                            onBack()
                        }
                    )
                }
            ) {

                Icon(
                    imageVector =
                        Icons.Default.ReceiptLong,

                    contentDescription = null
                )

                Spacer(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                )

                Text("Save Transaction")
            }

            Spacer(
                modifier = Modifier.height(20.dp)
            )
        }
    }

    // ==================================================
    // DATE PICKER
    // ==================================================

    if (showDatePicker) {

        val datePickerState =
            rememberDatePickerState(
                initialSelectedDateMillis =
                    selectedDateMillis
            )

        DatePickerDialog(

            onDismissRequest = {
                showDatePicker = false
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        datePickerState
                            .selectedDateMillis
                            ?.let { millis ->

                                selectedDateMillis =
                                    millis
                            }

                        showDatePicker = false
                    }
                ) {

                    Text("OK")
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {
                        showDatePicker = false
                    }
                ) {

                    Text("Cancel")
                }
            }
        ) {

            DatePicker(
                state = datePickerState
            )
        }
    }

    // ==================================================
    // TIME PICKER
    // ==================================================

    if (showTimePicker) {

        val timePickerState =
            rememberTimePickerState(
                initialHour = selectedHour,
                initialMinute = selectedMinute,
                is24Hour = false
            )

        TimePickerDialog(

            onDismissRequest = {
                showTimePicker = false
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        selectedHour = timePickerState.hour
                        selectedMinute = timePickerState.minute

                        showTimePicker = false
                    }
                ) {
                    Text("OK")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showTimePicker = false
                    }
                ) {
                    Text("Cancel")
                }
            },

            title = {
                Text("Select time")
            }
        ) {

            TimePicker(
                state = timePickerState
            )
        }
    }
}
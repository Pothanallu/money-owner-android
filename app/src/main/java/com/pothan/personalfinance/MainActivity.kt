    package com.pothan.personalfinance
    
    import android.os.Bundle
    import androidx.activity.compose.BackHandler
    import androidx.activity.enableEdgeToEdge
    import androidx.activity.compose.setContent
    import androidx.compose.foundation.background
    import androidx.compose.foundation.clickable
    import androidx.compose.foundation.layout.Arrangement
    import androidx.compose.foundation.layout.Box
    import androidx.compose.foundation.layout.Column
    import androidx.compose.foundation.layout.PaddingValues
    import androidx.compose.foundation.layout.Row
    import androidx.compose.foundation.layout.Spacer
    import androidx.compose.foundation.layout.fillMaxSize
    import androidx.compose.foundation.layout.fillMaxWidth
    import androidx.compose.foundation.layout.height
    import androidx.compose.foundation.layout.padding
    import androidx.compose.foundation.layout.size
    import androidx.compose.foundation.layout.statusBarsPadding
    import androidx.compose.foundation.layout.width
    import androidx.compose.foundation.layout.widthIn
    import androidx.compose.foundation.layout.wrapContentWidth
    import androidx.compose.foundation.lazy.LazyColumn
    import androidx.compose.foundation.lazy.items
    import androidx.compose.foundation.shape.CircleShape
    import androidx.compose.foundation.shape.RoundedCornerShape
    import androidx.compose.material.icons.Icons
    import androidx.compose.material.icons.filled.AccessTime
    import androidx.compose.material.icons.filled.AccountBalanceWallet
    import androidx.compose.material.icons.filled.Add
    import androidx.compose.material.icons.filled.Analytics
    import androidx.compose.material.icons.filled.ArrowDownward
    import androidx.compose.material.icons.filled.ArrowUpward
    import androidx.compose.material.icons.filled.CalendarToday
    import androidx.compose.material.icons.filled.Category
    import androidx.compose.material.icons.filled.Close
    import androidx.compose.material.icons.filled.Delete
    import androidx.compose.material.icons.filled.Edit
    import androidx.compose.material.icons.filled.Home
    import androidx.compose.material.icons.filled.Inventory2
    import androidx.compose.material.icons.filled.Notes
    import androidx.compose.material.icons.filled.Payment
    import androidx.compose.material.icons.filled.ReceiptLong
    import androidx.compose.material.icons.filled.Search
    import androidx.compose.material.icons.filled.Settings
    import androidx.compose.material3.AlertDialog
    import androidx.compose.material3.Button
    import androidx.compose.material3.Card
    import androidx.compose.material3.CardDefaults
    import androidx.compose.material3.Checkbox
    import androidx.compose.material3.FloatingActionButton
    import androidx.compose.material3.HorizontalDivider
    import androidx.compose.material3.Icon
    import androidx.compose.material3.IconButton
    import androidx.compose.material3.MaterialTheme
    import androidx.compose.material3.NavigationBar
    import androidx.compose.material3.NavigationBarItem
    import androidx.compose.material3.OutlinedButton
    import androidx.compose.material3.OutlinedTextField
    import androidx.compose.material3.Scaffold
    import androidx.compose.material3.Surface
    import androidx.compose.material3.Text
    import androidx.compose.material3.TextButton
    import androidx.compose.runtime.Composable
    import androidx.compose.runtime.DisposableEffect
    import androidx.compose.runtime.LaunchedEffect
    import androidx.compose.runtime.collectAsState
    import androidx.compose.runtime.getValue
    import androidx.compose.runtime.mutableIntStateOf
    import androidx.compose.runtime.mutableStateOf
    import androidx.compose.runtime.remember
    import androidx.compose.runtime.rememberCoroutineScope
    import androidx.compose.runtime.setValue
    import androidx.compose.ui.Alignment
    import androidx.compose.ui.Modifier
    import androidx.compose.ui.draw.clip
    import androidx.compose.ui.graphics.Color
    import androidx.compose.ui.graphics.vector.ImageVector
    import androidx.compose.ui.platform.LocalContext
    import androidx.compose.ui.text.font.FontWeight
    import androidx.compose.ui.unit.dp
    import androidx.fragment.app.FragmentActivity
    import androidx.lifecycle.Lifecycle
    import androidx.lifecycle.LifecycleEventObserver
    import androidx.lifecycle.lifecycleScope
    import androidx.lifecycle.viewmodel.compose.viewModel
    import com.pothan.personalfinance.data.local.AccountInitializer
    import com.pothan.personalfinance.data.local.DatabaseInitializer
    import com.pothan.personalfinance.data.local.DatabaseProvider
    import com.pothan.personalfinance.data.local.dao.CategorySpending
    import com.pothan.personalfinance.data.local.dao.TransactionDao
    import com.pothan.personalfinance.data.local.entity.CategoryEntity
    import com.pothan.personalfinance.data.local.entity.TransactionEntity
    import com.pothan.personalfinance.data.local.entity.TransactionType
    import com.pothan.personalfinance.presentation.account.AccountViewModel
    import com.pothan.personalfinance.presentation.account.AccountViewModelFactory
    import com.pothan.personalfinance.presentation.account.AccountsScreen
    import com.pothan.personalfinance.presentation.analytics.AnalyticsScreen
    import com.pothan.personalfinance.presentation.category.CategoriesScreen
    import com.pothan.personalfinance.presentation.category.CategoryViewModel
    import com.pothan.personalfinance.presentation.category.CategoryViewModelFactory
    import com.pothan.personalfinance.presentation.dashboard.DashboardViewModel
    import com.pothan.personalfinance.presentation.dashboard.DashboardViewModelFactory
    import com.pothan.personalfinance.presentation.security.AppLockScreen
    import com.pothan.personalfinance.presentation.settings.BackupSyncScreen
    import com.pothan.personalfinance.presentation.settings.SettingsScreen
    import com.pothan.personalfinance.presentation.subcategory.SubcategoriesScreen
    import com.pothan.personalfinance.presentation.subcategory.SubcategoryViewModel
    import com.pothan.personalfinance.presentation.subcategory.SubcategoryViewModelFactory
    import com.pothan.personalfinance.presentation.transaction.AddTransactionScreen
    import com.pothan.personalfinance.presentation.transaction.EditTransactionScreen
    import com.pothan.personalfinance.presentation.paymentmethod.PaymentMethodsScreen
    import com.pothan.personalfinance.security.AppLockManager
    import com.pothan.personalfinance.ui.theme.PersonalFinanceTheme
    import kotlinx.coroutines.delay
    import kotlinx.coroutines.launch
    import java.text.SimpleDateFormat
    import java.util.Calendar
    import java.util.Locale
    import kotlin.time.Duration.Companion.seconds
    import androidx.compose.runtime.saveable.rememberSaveable
    import com.pothan.personalfinance.ui.settings.RegionalSettingsScreen
    import com.pothan.personalfinance.data.local.RegionalSettingsStore
    import com.pothan.personalfinance.data.local.BackupScheduleStore
    import com.pothan.personalfinance.data.remote.GoogleDriveBackupScheduler
    import androidx.compose.material3.DropdownMenu
    import androidx.compose.material3.DropdownMenuItem
    import com.pothan.personalfinance.data.local.BackupSchedule
    import com.pothan.personalfinance.presentation.settings.ExportDataScreen
    import com.pothan.personalfinance.presentation.settings.DeleteAllDataScreen
    import com.pothan.personalfinance.presentation.settings.AppearanceScreen
    import androidx.compose.runtime.getValue
    import androidx.compose.runtime.mutableStateOf
    import androidx.compose.runtime.remember
    import androidx.compose.runtime.setValue
    import androidx.compose.foundation.isSystemInDarkTheme
    import androidx.compose.runtime.collectAsState
    import androidx.compose.runtime.getValue
    import androidx.compose.runtime.remember
    import com.pothan.personalfinance.presentation.settings.AppTheme
    import com.pothan.personalfinance.presentation.settings.AppearancePreferences
    import com.pothan.personalfinance.presentation.settings.AboutMoneyOwnerScreen

    
    class MainActivity : FragmentActivity() {
    
        override fun onCreate(
            savedInstanceState: Bundle?
        ) {
    
            super.onCreate(
                savedInstanceState
            )
    
            val backupScheduleStore =
                BackupScheduleStore(this)
    
            val savedBackupSchedule =
                backupScheduleStore.getSchedule()
    
            GoogleDriveBackupScheduler.schedule(
                context = this,
                schedule = savedBackupSchedule
            )
    
            enableEdgeToEdge()
    
            val database =
                DatabaseProvider.getDatabase(
                    applicationContext
                )
    
            lifecycleScope.launch {
    
                DatabaseInitializer(
                    database
                ).initialize()
    
                AccountInitializer(
                    accountDao =
                        database.accountDao(),
    
                    transactionDao =
                        database.transactionDao()
                ).initialize()
            }
    
            setContent {
    
                PersonalFinanceTheme {

                    val appearancePreferences = remember {
                        AppearancePreferences(applicationContext)
                    }

                    val savedTheme by appearancePreferences.theme
                        .collectAsState(initial = AppTheme.SYSTEM)

                    val isDarkTheme = when (savedTheme) {
                        AppTheme.SYSTEM -> isSystemInDarkTheme()
                        AppTheme.LIGHT -> false
                        AppTheme.DARK -> true
                    }

                    PersonalFinanceTheme(
                        darkTheme = isDarkTheme,
                        dynamicColor = true
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxSize(),
                            color = MaterialTheme.colorScheme.background
                        ) {
                            FinanceApp()
                        }
                    }
                }
            }
        }
    }
    
    
    /*
     * =========================================================
     * APP SCREEN
     * =========================================================
     */

    private enum class AppScreen {

        Dashboard,

        AddTransaction,

        TransactionDetails,

        SpendingDetails,

        Categories,

        Subcategories,

        PaymentMethods,

        AppLock,

        Appearance,

        DataBackup,

        ExportData,

        DeleteAllData,

        AboutMoneyOwner
    }
    
    
    /*
     * =========================================================
     * SPENDING PERIOD
     * =========================================================
     */
    
    enum class SpendingPeriod {
    
        DAY,
    
        WEEK,
    
        MONTH,
    
        YEAR
    }
    
    
    /*
     * =========================================================
     * TRANSACTION FILTER
     * =========================================================
     */
    
    private enum class TransactionFilter {
    
        ALL,
    
        INCOME,
    
        EXPENSE
    }
    
    
    /*
     * =========================================================
     * GREETING
     * =========================================================
     */
    
    fun getTimeBasedGreeting(): String {
    
        val hour =
            Calendar.getInstance()
                .get(Calendar.HOUR_OF_DAY)
    
        return when (hour) {
    
            in 5..11 ->
                "Good morning 👋"
    
            in 12..16 ->
                "Good afternoon ☀️"
    
            in 17..20 ->
                "Good evening 🌆"
    
            else ->
                "Good night 🌙"
        }
    }
    
    
    /*
     * =========================================================
     * APP ROOT
     * =========================================================
     */

    @Composable
    fun FinanceApp() {

        val context =
            LocalContext.current


        /*
         * =====================================================
         * APP LOCK
         * =====================================================
         */

        val appLockManager =
            remember(context) {

                AppLockManager(context)
            }

        var isAppLocked by remember {

            mutableStateOf(
                appLockManager.isAppLockEnabled()
            )
        }



        /*
         * =====================================================
         * CURRENT SCREEN
         * =====================================================
         */

        var currentScreen by remember {

            mutableStateOf(

                if (
                    appLockManager
                        .isAppLockEnabled()
                ) {

                    AppScreen.Dashboard

                } else {

                    AppScreen.AppLock
                }
            )
        }


        /*
         * =====================================================
         * DASHBOARD TAB
         * =====================================================
         *
         * 0 = Home
         * 1 = Transactions
         * 2 = Analytics
         * 3 = Settings
         */

        var selectedDashboardTab by remember {

            mutableIntStateOf(0)
        }


        /*
         * =====================================================
         * SPENDING
         * =====================================================
         */

        var selectedSpendingPeriod by remember {

            mutableStateOf(
                SpendingPeriod.MONTH
            )
        }


        var selectedPeriodOffset by remember {

            mutableIntStateOf(0)
        }


        /*
         * =====================================================
         * CATEGORY
         * =====================================================
         */

        var selectedCategory by remember {

            mutableStateOf<CategoryEntity?>(null)
        }


        /*
         * =====================================================
         * TRANSACTION
         * =====================================================
         */

        var selectedTransaction by remember {

            mutableStateOf<TransactionEntity?>(null)
        }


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


        val transactionDao =
            database.transactionDao()


        /*
         * =====================================================
         * RETURN TO SETTINGS
         * =====================================================
         */

        fun returnToSettings() {

            selectedDashboardTab =
                3

            currentScreen =
                AppScreen.Dashboard
        }

        /*
 * =====================================================
 * APP LOCK OVERLAY
 * =====================================================
 */

        if (
            isAppLocked &&
            appLockManager.isAppLockEnabled()
        ) {

            AppLockScreen(

                appLockManager =
                    appLockManager,

                unlockMode =
                    true,

                onBack = {

                    /*
                     * Do nothing.
                     *
                     * User must unlock the app.
                     */
                },

                onUnlocked = {

                    isAppLocked =
                        false
                }
            )

            return
        }


        /*
         * =====================================================
         * SCREEN NAVIGATION
         * =====================================================
         */

        when (currentScreen) {


            /*
             * =================================================
             * DASHBOARD
             * =================================================
             */

            AppScreen.Dashboard -> {

                FinanceDashboard(

                    selectedItem =
                        selectedDashboardTab,

                    onSelectedItemChange = {

                        selectedDashboardTab =
                            it
                    },

                    onAddTransaction = {

                        currentScreen =
                            AppScreen.AddTransaction
                    },

                    onSpendingPeriodSelected = {

                            period ->

                        selectedSpendingPeriod =
                            period

                        selectedPeriodOffset =
                            0

                        currentScreen =
                            AppScreen.SpendingDetails
                    },


                    /*
                     * CATEGORIES
                     */

                    onCategoriesClick = {

                        selectedDashboardTab =
                            3

                        currentScreen =
                            AppScreen.Categories
                    },


                    /*
                     * PAYMENT METHODS
                     */

                    onPaymentMethodsClick = {

                        selectedDashboardTab =
                            3

                        currentScreen =
                            AppScreen.PaymentMethods
                    },


                    /*
                     * APP LOCK
                     */

                    onAppLockClick = {

                        currentScreen =
                            AppScreen.AppLock
                    },

                    onAppearanceClick = {

                        selectedDashboardTab =
                            3

                        currentScreen =
                            AppScreen.Appearance
                    },


                    /*
                     * BACKUP & SYNC
                     *
                     * This is handled by FinanceDashboard.
                     */

                    onDataBackupClick = {

                        // FinanceDashboard handles
                        // Backup & Sync locally.
                    },


                    /*
                     * EXPORT DATA
                     */

                    onExportDataClick = {

                        selectedDashboardTab =
                            3

                        currentScreen =
                            AppScreen.ExportData
                    },


                    /*
                     * DELETE ALL DATA
                     */

                    onDeleteAllDataClick = {

                        selectedDashboardTab =
                            3

                        currentScreen =
                            AppScreen.DeleteAllData
                    },

                    onAboutClick = {

                        selectedDashboardTab = 3

                        currentScreen =
                            AppScreen.AboutMoneyOwner
                    },


                    /*
                     * TRANSACTION
                     */

                    onTransactionClick = {

                            transaction ->

                        selectedTransaction =
                            transaction

                        currentScreen =
                            AppScreen.TransactionDetails
                    }
                )
            }


            /*
             * =================================================
             * ADD TRANSACTION
             * =================================================
             */

            AppScreen.AddTransaction -> {

                BackHandler {

                    currentScreen =
                        AppScreen.Dashboard
                }

                AddTransactionScreen(

                    onBack = {

                        currentScreen =
                            AppScreen.Dashboard
                    }
                )
            }


            /*
             * =================================================
             * TRANSACTION DETAILS
             * =================================================
             */

            AppScreen.TransactionDetails -> {

                BackHandler {

                    selectedTransaction =
                        null

                    currentScreen =
                        AppScreen.Dashboard
                }

                selectedTransaction?.let {

                        transaction ->

                    TransactionDetailsScreen(

                        transaction =
                            transaction,

                        transactionDao =
                            transactionDao,

                        onBack = {

                            selectedTransaction =
                                null

                            currentScreen =
                                AppScreen.Dashboard
                        },

                        onDeleted = {

                            selectedTransaction =
                                null

                            currentScreen =
                                AppScreen.Dashboard
                        }
                    )
                }
            }


            /*
             * =================================================
             * SPENDING DETAILS
             * =================================================
             */

            AppScreen.SpendingDetails -> {

                BackHandler {

                    currentScreen =
                        AppScreen.Dashboard
                }

                SpendingDetailsScreen(

                    period =
                        selectedSpendingPeriod,

                    periodOffset =
                        selectedPeriodOffset,

                    onPeriodSelected = {

                            period ->

                        selectedSpendingPeriod =
                            period

                        selectedPeriodOffset =
                            0
                    },

                    onPeriodOffsetChanged = {

                            offset ->

                        selectedPeriodOffset =
                            offset
                    },

                    onBack = {

                        currentScreen =
                            AppScreen.Dashboard
                    }
                )
            }


            /*
             * =================================================
             * CATEGORIES
             * =================================================
             */

            AppScreen.Categories -> {

                BackHandler {

                    returnToSettings()
                }

                CategoriesRoute(

                    onBack = {

                        returnToSettings()
                    },

                    onCategoryClick = {

                            category ->

                        selectedCategory =
                            category

                        currentScreen =
                            AppScreen.Subcategories
                    }
                )
            }


            /*
             * =================================================
             * SUBCATEGORIES
             * =================================================
             */

            AppScreen.Subcategories -> {

                BackHandler {

                    selectedCategory =
                        null

                    currentScreen =
                        AppScreen.Categories
                }

                selectedCategory?.let {

                        category ->

                    SubcategoriesRoute(

                        category =
                            category,

                        onBack = {

                            selectedCategory =
                                null

                            currentScreen =
                                AppScreen.Categories
                        }
                    )
                }
            }


            /*
             * =================================================
             * PAYMENT METHODS
             * =================================================
             */

            AppScreen.PaymentMethods -> {

                BackHandler {

                    returnToSettings()
                }

                PaymentMethodsScreen(

                    onBack = {

                        returnToSettings()
                    }
                )
            }


            /*
             * =================================================
             * APP LOCK
             * =================================================
             */

            /*
 * =================================================
 * APP LOCK
 * =================================================
 */

            AppScreen.AppLock -> {

                BackHandler {

                    if (
                        appLockManager
                            .isAppLockEnabled()
                    ) {

                        /*
                         * App Lock is enabled.
                         * Going back means:
                         * LOCK THE APP.
                         */

                        isAppLocked =
                            true

                        currentScreen =
                            AppScreen.Dashboard

                    } else {

                        /*
                         * App Lock is not enabled.
                         * Simply return to Settings.
                         */

                        returnToSettings()
                    }
                }


                AppLockScreen(

                    appLockManager =
                        appLockManager,

                    onBack = {

                        if (
                            appLockManager
                                .isAppLockEnabled()
                        ) {

                            /*
                             * Lock the app when leaving
                             * App Lock settings.
                             */

                            isAppLocked =
                                true

                            currentScreen =
                                AppScreen.Dashboard

                        } else {

                            returnToSettings()
                        }
                    },

                    /*
                     * Called immediately after
                     * App Lock is successfully enabled.
                     */

                    onAppLockEnabled = {

                        isAppLocked =
                            true

                        currentScreen =
                            AppScreen.Dashboard
                    }
                )
            }


            /*
             * =================================================
             * DATA BACKUP
             * =================================================
             */

            AppScreen.DataBackup -> {

                BackHandler {

                    returnToSettings()
                }

                BackupSyncScreen(

                    onBack = {

                        returnToSettings()
                    }
                )
            }


            /*
             * =================================================
             * EXPORT DATA
             * =================================================
             */

            AppScreen.ExportData -> {

                BackHandler {

                    returnToSettings()
                }

                ExportDataScreen(

                    onBack = {

                        returnToSettings()
                    }
                )
            }


            /*
             * =================================================
             * DELETE ALL DATA
             * =================================================
             */


            AppScreen.DeleteAllData -> {

                BackHandler {

                    returnToSettings()
                }

                val dataBackupManager =
                    remember(context) {

                        com.pothan.personalfinance.data.local.DataBackupManager(
                            context
                        )
                    }

                DeleteAllDataScreen(

                    appLockManager =
                        appLockManager,

                    dataBackupManager =
                        dataBackupManager,

                    onBack = {

                        returnToSettings()
                    },

                    onDeleted = {

                        returnToSettings()
                    }
                )
            }

            /*
             * =================================================
             * APPEARANCE
             * =================================================
             */

            AppScreen.Appearance -> {

                BackHandler {

                    selectedDashboardTab =
                        3

                    currentScreen =
                        AppScreen.Dashboard
                }

                AppearanceScreen(

                    onBackClick = {

                        selectedDashboardTab =
                            3

                        currentScreen =
                            AppScreen.Dashboard
                    }
                )
            }

            AppScreen.AboutMoneyOwner -> {
                BackHandler {
                    returnToSettings()
                }

                AboutMoneyOwnerScreen(
                    onBackClick = {
                        returnToSettings()
                    }
                )
            }
        }
    }
    
    
    /*
     * =========================================================
     * MAIN DASHBOARD
     * =========================================================
     */

    @Composable
    fun FinanceDashboard(

        selectedItem: Int,

        onSelectedItemChange:
            (Int) -> Unit,

        onAddTransaction:
            () -> Unit,

        onSpendingPeriodSelected:
            (SpendingPeriod) -> Unit,

        onCategoriesClick:
            () -> Unit,

        onPaymentMethodsClick:
            () -> Unit,

        onAppLockClick:
            () -> Unit,

        onDataBackupClick:
            () -> Unit,

        onExportDataClick:
            () -> Unit,

        onAppearanceClick:
            () -> Unit,

        onDeleteAllDataClick:
            () -> Unit,

        onAboutClick:
            () -> Unit,

        onTransactionClick:
            (TransactionEntity) -> Unit
    ) {
    
        val context =
            LocalContext.current
    
        val database =
            DatabaseProvider.getDatabase(
                context
            )
    
    
        /*
         * =====================================================
         * DASHBOARD VIEWMODEL
         * =====================================================
         */
    
        val dashboardViewModel:
                DashboardViewModel =
    
            viewModel(
    
                factory =
                    DashboardViewModelFactory(
    
                        transactionDao =
                            database.transactionDao(),
    
                        accountDao =
                            database.accountDao()
                    )
            )
    
    
        /*
         * =====================================================
         * ACCOUNT VIEWMODEL
         * =====================================================
         */
    
        val accountViewModel:
                AccountViewModel =
    
            viewModel(
    
                factory =
                    AccountViewModelFactory(
                        database.accountDao()
                    )
            )
    
        val accounts by
        accountViewModel
            .accounts
            .collectAsState()
    
    
        /*
         * =====================================================
         * DASHBOARD VALUES
         * =====================================================
         */
    
        val totalIncome by
        dashboardViewModel
            .totalIncome
            .collectAsState()
    
        val totalExpenses by
        dashboardViewModel
            .totalExpenses
            .collectAsState()
    
        val totalBalance by
        dashboardViewModel
            .totalBalance
            .collectAsState()
    
        val savings by
        dashboardViewModel
            .savings
            .collectAsState()
    
    
        /*
         * =====================================================
         * ALL TRANSACTIONS
         * =====================================================
         */
    
        val allTransactions by
        database
            .transactionDao()
            .getAllTransactions()
            .collectAsState(
                initial = emptyList()
            )


        var showAccounts by remember {

            mutableStateOf(false)
        }

        var showBackupSync by remember {

            mutableStateOf(false)
        }

        var showRegionalSettings by remember {

            mutableStateOf(false)
        }

        var showAppearance by remember {

            mutableStateOf(false)
        }
    
        /*
         * =====================================================
         * TRANSACTION FILTER
         * =====================================================
         */
    
        var transactionFilter by remember {
    
            mutableStateOf(
                TransactionFilter.ALL
            )
        }
    
        /*
     * =====================================================
     * BACK HANDLER
     * =====================================================
     */

        /*
 * =====================================================
 * BACK HANDLER
 * =====================================================
 */

        BackHandler(

            enabled =
                showAppearance ||
                        showRegionalSettings ||
                        showBackupSync ||
                        showAccounts ||
                        selectedItem != 0

        ) {

            when {

                showAppearance -> {

                    showAppearance =
                        false
                }

                showRegionalSettings -> {

                    showRegionalSettings =
                        false
                }

                showBackupSync -> {

                    showBackupSync =
                        false
                }

                showAccounts -> {

                    showAccounts =
                        false
                }

                selectedItem != 0 -> {

                    onSelectedItemChange(0)
                }
            }
        }
    
    
        /*
         * =====================================================
         * GREETING
         * =====================================================
         */
    
        var greeting by remember {
    
            mutableStateOf(
                getTimeBasedGreeting()
            )
        }
    
        LaunchedEffect(Unit) {
    
            while (true) {
    
                greeting =
                    getTimeBasedGreeting()
    
                delay(
                    60.seconds
                )
            }
        }
    
    
        /*
         * =====================================================
         * SCAFFOLD
         * =====================================================
         */
    
        Scaffold(
    
            /*
             * =================================================
             * FLOATING ACTION BUTTON
             * =================================================
             */
    
            floatingActionButton = {
    
                if (
                    selectedItem == 0 &&
                    !showAppearance &&
                    !showAccounts &&
                    !showBackupSync &&
                    !showRegionalSettings
                ){
    
                    FloatingActionButton(
    
                        onClick =
                            onAddTransaction,
    
                        containerColor =
                            MaterialTheme
                                .colorScheme
                                .primary,
    
                        contentColor =
                            MaterialTheme
                                .colorScheme
                                .onPrimary
    
                    ) {
    
                        Icon(
    
                            imageVector =
                                Icons.Default.Add,
    
                            contentDescription =
                                "Add transaction"
                        )
                    }
                }
            },
    
    
            /*
             * =================================================
             * BOTTOM NAVIGATION
             * =================================================
             */
    
            bottomBar = {
    
                if (
                    !showAppearance &&
                    !showAccounts &&
                    !showBackupSync &&
                    !showRegionalSettings
                ) {
    
                    NavigationBar {
    
    
                        /*
                         * HOME
                         */
    
                        NavigationBarItem(
    
                            selected =
                                selectedItem == 0,
    
                            onClick = {
                                onSelectedItemChange(0)
                            },
    
                            icon = {
    
                                Icon(
    
                                    imageVector =
                                        Icons.Default.Home,
    
                                    contentDescription =
                                        "Home"
                                )
                            },
    
                            label = {
    
                                Text("Home")
                            }
                        )
    
    
                        /*
                         * TRANSACTIONS
                         */
    
                        NavigationBarItem(
    
                            selected =
                                selectedItem == 1,
    
                            onClick = {
                                onSelectedItemChange(1)
                            },
    
                            icon = {
    
                                Icon(
    
                                    imageVector =
                                        Icons.Default.ReceiptLong,
    
                                    contentDescription =
                                        "Transactions"
                                )
                            },
    
                            label = {
    
                                Text("Transactions")
                            }
                        )
    
    
                        /*
                         * ANALYTICS
                         */
    
                        NavigationBarItem(
    
                            selected =
                                selectedItem == 2,
    
                            onClick = {
                                onSelectedItemChange(2)
                            },
    
                            icon = {
    
                                Icon(
    
                                    imageVector =
                                        Icons.Default.Analytics,
    
                                    contentDescription =
                                        "Analytics"
                                )
                            },
    
                            label = {
    
                                Text("Analytics")
                            }
                        )
    
    
                        /*
                         * SETTINGS
                         */
    
                        NavigationBarItem(
    
                            selected =
                                selectedItem == 3,
    
                            onClick = {
                                onSelectedItemChange(3)
                            },
    
                            icon = {
    
                                Icon(
    
                                    imageVector =
                                        Icons.Default.Settings,
    
                                    contentDescription =
                                        "Settings"
                                )
                            },
    
                            label = {
    
                                Text("Settings")
                            }
                        )
                    }
                }
            }
    
        ) { paddingValues ->
    
    
            /*
             * =================================================
             * SCREEN CONTENT
             * =================================================
             */
    
            when (selectedItem) {
    
    
                /*
                 * =================================================
                 * HOME
                 * =================================================
                 */
    
                0 -> {
    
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
                                16.dp
                            )
    
                    ) {
    
                        item {
    
                            Spacer(
                                modifier =
                                    Modifier.height(
                                        12.dp
                                    )
                            )
    
                            Text(
    
                                text =
                                    greeting,
    
                                style =
                                    MaterialTheme
                                        .typography
                                        .headlineSmall,
    
                                fontWeight =
                                    FontWeight.Bold
                            )
    
                            Spacer(
                                modifier =
                                    Modifier.height(
                                        4.dp
                                    )
                            )
    
                            Text(
    
                                text =
                                    "Here's your financial overview",
    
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
    
    
                        item {
    
                            BalanceCard(
    
                                balance =
                                    totalBalance
                            )
                        }
    
    
                        item {
    
                            IncomeExpenseRow(
    
                                income =
                                    totalIncome,
    
                                expenses =
                                    totalExpenses
                            )
                        }
    
    
                        item {
    
                            SavingsCard(
    
                                savings =
                                    savings,
    
                                income =
                                    totalIncome
                            )
                        }
    
    
                        item {
    
                            CurrentMonthSpendingOverview(
    
                                dashboardViewModel =
                                    dashboardViewModel,
    
                                onPeriodSelected =
                                    onSpendingPeriodSelected
                            )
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
                 * =================================================
                 * TRANSACTIONS
                 * =================================================
                 */
    
                1 -> {
    
                    val filteredTransactions =
    
                        when (transactionFilter) {
    
                            TransactionFilter.ALL ->
                                allTransactions
    
                            TransactionFilter.INCOME ->
    
                                allTransactions.filter {
    
                                    it.type ==
                                            TransactionType.INCOME
                                }
    
                            TransactionFilter.EXPENSE ->
    
                                allTransactions.filter {
    
                                    it.type ==
                                            TransactionType.EXPENSE
                                }
                        }
    
                    AllTransactionsScreen(
    
                        transactions =
                            filteredTransactions,
    
                        selectedFilter =
                            transactionFilter,
    
                        onFilterSelected = {
    
                            transactionFilter =
                                it
                        },
    
                        transactionDao =
                            database.transactionDao(),
    
                        onAddTransaction =
                            onAddTransaction,
    
                        onTransactionClick =
                            onTransactionClick,
    
                        contentPadding =
                            paddingValues
                    )
                }
    
    
                /*
                 * =================================================
                 * ANALYTICS
                 * =================================================
                 */
    
                2 -> {
    
                    AnalyticsScreen(
    
                        dashboardViewModel =
                            dashboardViewModel
                    )
                }
    
    
                /*
                 * =================================================
                 * SETTINGS
                 * =================================================
                 */

                3 -> {

                    /*
                     * =============================================
                     * APPEARANCE
                     * =============================================
                     */

                    if (showAppearance) {

                        AppearanceScreen(

                            onBackClick = {

                                showAppearance =
                                    false
                            }
                        )
                    }


                    /*
                     * =============================================
                     * REGIONAL SETTINGS
                     * =============================================
                     */

                    else if (showRegionalSettings) {

                        RegionalSettingsScreen(

                            onBackClick = {

                                showRegionalSettings =
                                    false
                            },

                            onSaveClick = {

                                showRegionalSettings =
                                    false
                            }
                        )
                    }


                    /*
                     * =============================================
                     * BACKUP & SYNC
                     * =============================================
                     */

                    else if (showBackupSync) {

                        BackupSyncScreen(

                            onBack = {

                                showBackupSync =
                                    false
                            }
                        )
                    }


                    /*
                     * =============================================
                     * ACCOUNTS
                     * =============================================
                     */

                    else if (showAccounts) {

                        AccountsScreen(

                            accounts =
                                accounts,

                            accountViewModel =
                                accountViewModel,

                            onBack = {

                                showAccounts =
                                    false
                            },

                            onAddAccount = {

                                    name,
                                    type,
                                    balance ->

                                accountViewModel
                                    .addAccount(

                                        name =
                                            name,

                                        type =
                                            type,

                                        openingBalancePaise =
                                            balance
                                    )
                            }
                        )
                    }


                    /*
                     * =============================================
                     * SETTINGS HOME
                     * =============================================
                     */

                    else {

                        SettingsScreen(

                            modifier =
                                Modifier.fillMaxSize(),

                            onAccountsClick = {

                                showAccounts =
                                    true
                            },

                            onCategoriesClick =
                                onCategoriesClick,

                            onPaymentMethodsClick =
                                onPaymentMethodsClick,

                            onAppLockClick =
                                onAppLockClick,


                            /*
                             * APPEARANCE
                             */

                            onAppearanceClick = {

                                showAppearance =
                                    true
                            },


                            /*
                             * BACKUP & SYNC
                             */

                            onDataBackupClick = {

                                showBackupSync =
                                    true
                            },


                            /*
                             * REGIONAL SETTINGS
                             */

                            onRegionalSettingsClick = {

                                showRegionalSettings =
                                    true
                            },


                            /*
                             * EXPORT
                             */

                            onExportDataClick =
                                onExportDataClick,


                            /*
                             * DELETE ALL DATA
                             */

                            onDeleteAllDataClick =
                                onDeleteAllDataClick,


                            onAboutClick=
                                onAboutClick
                        )
                    }
                }
            }
        }
    }
    
    
    /*
     * =========================================================
     * CATEGORIES ROUTE
     * =========================================================
     */
    
    @Composable
    private fun CategoriesRoute(
    
        onBack:
            () -> Unit,
    
        onCategoryClick:
            (CategoryEntity) -> Unit
    ) {
    
        val context =
            LocalContext.current
    
        val database =
            DatabaseProvider.getDatabase(
                context
            )
    
        val categoryViewModel:
                CategoryViewModel =
    
            viewModel(
    
                factory =
                    CategoryViewModelFactory(
    
                        database.categoryDao()
                    )
            )
    
        CategoriesScreen(
    
            categoryViewModel =
                categoryViewModel,
    
            onBack =
                onBack,
    
            onCategoryClick =
                onCategoryClick
        )
    }
    
    
    /*
     * =========================================================
     * SUBCATEGORIES ROUTE
     * =========================================================
     */
    
    @Composable
    private fun SubcategoriesRoute(
    
        category:
        CategoryEntity,
    
        onBack:
            () -> Unit
    ) {
    
        val context =
            LocalContext.current
    
        val database =
            DatabaseProvider.getDatabase(
                context
            )
    
        val subcategoryViewModel:
                SubcategoryViewModel =
    
            viewModel(
    
                factory =
                    SubcategoryViewModelFactory(
    
                        database.subcategoryDao()
                    )
            )
    
        SubcategoriesScreen(
    
            category =
                category,
    
            subcategoryViewModel =
                subcategoryViewModel,
    
            onBack =
                onBack
        )
    }
    
    
    /*
     * =========================================================
     * BALANCE CARD
     * =========================================================
     */
    
    @Composable
    fun BalanceCard(
        balance: Double
    ) {
    
        Card(
    
            modifier =
                Modifier.fillMaxWidth(),
    
            shape =
                RoundedCornerShape(24.dp),
    
            colors =
                CardDefaults.cardColors(
    
                    containerColor =
                        MaterialTheme
                            .colorScheme
                            .primary
                )
        ) {
    
            Column(
    
                modifier =
                    Modifier.padding(
                        24.dp
                    )
            ) {
    
                Text(
    
                    text =
                        "Total Balance",
    
                    color =
                        MaterialTheme
                            .colorScheme
                            .onPrimary
                            .copy(
                                alpha = 0.8f
                            ),
    
                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium
                )
    
                Spacer(
                    modifier =
                        Modifier.height(
                            8.dp
                        )
                )
    
                Text(
    
                    text =
                        formatCurrency(
                            balance
                        ),
    
                    color =
                        MaterialTheme
                            .colorScheme
                            .onPrimary,
    
                    style =
                        MaterialTheme
                            .typography
                            .headlineLarge,
    
                    fontWeight =
                        FontWeight.Bold
                )
    
                Spacer(
                    modifier =
                        Modifier.height(
                            8.dp
                        )
                )
    
                Text(
    
                    text =
                        "Across all your accounts",
    
                    color =
                        MaterialTheme
                            .colorScheme
                            .onPrimary
                            .copy(
                                alpha = 0.75f
                            ),
    
                    style =
                        MaterialTheme
                            .typography
                            .bodySmall
                )
            }
        }
    }
    
    
    /*
     * =========================================================
     * INCOME + EXPENSE
     * =========================================================
     */
    
    @Composable
    fun IncomeExpenseRow(
    
        income: Double,
    
        expenses: Double
    ) {
    
        Row(
    
            modifier =
                Modifier.fillMaxWidth(),
    
            horizontalArrangement =
                Arrangement.spacedBy(
                    12.dp
                )
        ) {
    
            MoneyCard(
    
                modifier =
                    Modifier.weight(1f),
    
                title =
                    "Income",
    
                amount =
                    formatCurrency(
                        income
                    ),
    
                icon =
                    Icons.Default.ArrowDownward,
    
                iconColor =
                    Color(0xFF2E7D32)
            )
    
            MoneyCard(
    
                modifier =
                    Modifier.weight(1f),
    
                title =
                    "Expenses",
    
                amount =
                    formatCurrency(
                        expenses
                    ),
    
                icon =
                    Icons.Default.ArrowUpward,
    
                iconColor =
                    Color(0xFFC62828)
            )
        }
    }
    
    
    /*
     * =========================================================
     * MONEY CARD
     * =========================================================
     */
    
    @Composable
    fun MoneyCard(
    
        modifier:
        Modifier,
    
        title:
        String,
    
        amount:
        String,
    
        icon:
        ImageVector,
    
        iconColor:
        Color
    ) {
    
        Card(
    
            modifier =
                modifier,
    
            shape =
                RoundedCornerShape(
                    20.dp
                ),
    
            colors =
                CardDefaults.cardColors(
    
                    containerColor =
                        MaterialTheme
                            .colorScheme
                            .surface
                ),
    
            elevation =
                CardDefaults.cardElevation(
                    defaultElevation = 1.dp
                )
        ) {
    
            Column(
    
                modifier =
                    Modifier.padding(
                        16.dp
                    )
            ) {
    
                Box(
    
                    modifier =
                        Modifier
                            .size(38.dp)
                            .clip(
                                CircleShape
                            )
                            .background(
                                iconColor.copy(
                                    alpha = 0.12f
                                )
                            ),
    
                    contentAlignment =
                        Alignment.Center
                ) {
    
                    Icon(
    
                        imageVector =
                            icon,
    
                        contentDescription =
                            null,
    
                        tint =
                            iconColor,
    
                        modifier =
                            Modifier.size(
                                20.dp
                            )
                    )
                }
    
                Spacer(
                    modifier =
                        Modifier.height(
                            12.dp
                        )
                )
    
                Text(
    
                    text =
                        title,
    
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
                            4.dp
                        )
                )
    
                Text(
    
                    text =
                        amount,
    
                    style =
                        MaterialTheme
                            .typography
                            .titleLarge,
    
                    fontWeight =
                        FontWeight.Bold
                )
            }
        }
    }
    
    
    /*
     * =========================================================
     * SAVINGS CARD
     * =========================================================
     */
    
    @Composable
    fun SavingsCard(
    
        savings:
        Double,
    
        income:
        Double
    ) {
    
        val savingsPercentage =
    
            if (income > 0) {
    
                (
                        savings /
                                income
                        ) * 100
    
            } else {
    
                0.0
            }
    
        Card(
    
            modifier =
                Modifier.fillMaxWidth(),
    
            shape =
                RoundedCornerShape(
                    20.dp
                ),
    
            colors =
                CardDefaults.cardColors(
    
                    containerColor =
                        MaterialTheme
                            .colorScheme
                            .secondaryContainer
                )
        ) {
    
            Row(
    
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            20.dp
                        ),
    
                horizontalArrangement =
                    Arrangement.SpaceBetween,
    
                verticalAlignment =
                    Alignment.CenterVertically
            ) {
    
                Column {
    
                    Text(
    
                        text =
                            "Savings",
    
                        style =
                            MaterialTheme
                                .typography
                                .bodyMedium
                    )
    
                    Spacer(
                        modifier =
                            Modifier.height(
                                4.dp
                            )
                    )
    
                    Text(
    
                        text =
                            formatCurrency(
                                savings
                            ),
    
                        style =
                            MaterialTheme
                                .typography
                                .headlineSmall,
    
                        fontWeight =
                            FontWeight.Bold
                    )
                }
    
                Text(
    
                    text =
                        String.format(
    
                            Locale.getDefault(),
    
                            "%.1f%% of income",
    
                            savingsPercentage
                        ),
    
                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium,
    
                    color =
                        MaterialTheme
                            .colorScheme
                            .onSecondaryContainer
                )
            }
        }
    }
    
    
    /*
     * =========================================================
     * CURRENCY
     * =========================================================
     */
    
    fun formatCurrency(
        amount: Double
    ): String {
    
        return String.format(
    
            Locale.getDefault(),
    
            "₹%,.2f",
    
            amount
        )
    }
    
    
    /*
     * =========================================================
     * CURRENT MONTH SPENDING
     * =========================================================
     */
    
    @Composable
    fun CurrentMonthSpendingOverview(
    
        dashboardViewModel:
        DashboardViewModel,
    
        onPeriodSelected:
            (SpendingPeriod) -> Unit
    ) {
    
        val range =
            remember {
    
                getSpendingRange(
                    SpendingPeriod.MONTH
                )
            }
    
        val spendingFlow =
            remember(
                range.first,
                range.second
            ) {
    
                dashboardViewModel
                    .getSpendingForPeriod(
    
                        range.first,
    
                        range.second
                    )
            }
    
        val spending by
        spendingFlow.collectAsState(
            initial = emptyList()
        )
    
        SpendingOverviewCard(
    
            title =
                getMonthTitle(),
    
            spending =
                spending,
    
            onPeriodSelected =
                onPeriodSelected
        )
    }
    
    
    /*
     * =========================================================
     * SPENDING OVERVIEW CARD
     * =========================================================
     */
    
    @Composable
    fun SpendingOverviewCard(
    
        title:
        String,
    
        spending:
        List<CategorySpending>,
    
        onPeriodSelected:
            (SpendingPeriod) -> Unit
    ) {
    
        Card(
    
            modifier =
                Modifier.fillMaxWidth(),
    
            shape =
                RoundedCornerShape(
                    20.dp
                ),
    
            colors =
                CardDefaults.cardColors(
    
                    containerColor =
                        MaterialTheme
                            .colorScheme
                            .surface
                )
        ) {
    
            Column(
    
                modifier =
                    Modifier.padding(
                        20.dp
                    )
            ) {
    
                Text(
    
                    text =
                        "Spending Overview",
    
                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,
    
                    fontWeight =
                        FontWeight.SemiBold
                )
    
                Spacer(
                    modifier =
                        Modifier.height(
                            4.dp
                        )
                )
    
                Text(
    
                    text =
                        title,
    
                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium,
    
                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )
    
                Spacer(
                    modifier =
                        Modifier.height(
                            16.dp
                        )
                )
    
                if (spending.isEmpty()) {
    
                    Text(
    
                        text =
                            "No expenses this month",
    
                        style =
                            MaterialTheme
                                .typography
                                .bodyMedium,
    
                        color =
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant
                    )
    
                } else {
    
                    val maxAmount =
                        spending
                            .maxOf {
                                it.totalAmount
                            }
                            .coerceAtLeast(
                                1.0
                            )
    
                    spending
                        .take(5)
                        .forEach { item ->
    
                            SpendingRow(
    
                                category =
                                    item.categoryName,
    
                                amount =
                                    formatCurrency(
                                        item.totalAmount
                                    ),
    
                                progress =
                                    (
                                            item.totalAmount /
                                                    maxAmount
                                            )
                                        .toFloat()
                                        .coerceIn(
                                            0f,
                                            1f
                                        )
                            )
                        }
    
                    if (spending.size > 5) {
    
                        Spacer(
                            modifier =
                                Modifier.height(
                                    4.dp
                                )
                        )
    
                        Text(
    
                            text =
                                "+ ${spending.size - 5} more categories",
    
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
    
                Spacer(
                    modifier =
                        Modifier.height(
                            12.dp
                        )
                )
    
                HorizontalDivider()
    
                Spacer(
                    modifier =
                        Modifier.height(
                            12.dp
                        )
                )
    
                Text(
    
                    text =
                        "View spending by period",
    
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
    
                Row(
    
                    modifier =
                        Modifier.fillMaxWidth(),
    
                    horizontalArrangement =
                        Arrangement.spacedBy(
                            6.dp
                        )
                ) {
    
                    SpendingPeriodButton(
                        text = "Day",
                        modifier =
                            Modifier.weight(1f),
                        onClick = {
    
                            onPeriodSelected(
                                SpendingPeriod.DAY
                            )
                        }
                    )
    
                    SpendingPeriodButton(
                        text = "Week",
                        modifier =
                            Modifier.weight(1f),
                        onClick = {
    
                            onPeriodSelected(
                                SpendingPeriod.WEEK
                            )
                        }
                    )
    
                    SpendingPeriodButton(
                        text = "Month",
                        modifier =
                            Modifier.weight(1f),
                        onClick = {
    
                            onPeriodSelected(
                                SpendingPeriod.MONTH
                            )
                        }
                    )
    
                    SpendingPeriodButton(
                        text = "Year",
                        modifier =
                            Modifier.weight(1f),
                        onClick = {
    
                            onPeriodSelected(
                                SpendingPeriod.YEAR
                            )
                        }
                    )
                }
            }
        }
    }
    
    
    /*
     * =========================================================
     * SPENDING ROW
     * =========================================================
     */
    
    @Composable
    private fun SpendingRow(
    
        category:
        String,
    
        amount:
        String,
    
        progress:
        Float
    ) {
    
        Column(
    
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        vertical = 7.dp
                    )
        ) {
    
            Row(
    
                modifier =
                    Modifier.fillMaxWidth(),
    
                horizontalArrangement =
                    Arrangement.SpaceBetween,
    
                verticalAlignment =
                    Alignment.CenterVertically
            ) {
    
                Text(
    
                    text =
                        category,
    
                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium
                )
    
                Text(
    
                    text =
                        amount,
    
                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium,
    
                    fontWeight =
                        FontWeight.SemiBold
                )
            }
    
            Spacer(
                modifier =
                    Modifier.height(
                        6.dp
                    )
            )
    
            Box(
    
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(
                            RoundedCornerShape(
                                10.dp
                            )
                        )
                        .background(
                            MaterialTheme
                                .colorScheme
                                .surfaceVariant
                        )
            ) {
    
                Box(
    
                    modifier =
                        Modifier
                            .fillMaxWidth(
                                progress.coerceIn(
                                    0f,
                                    1f
                                )
                            )
                            .height(7.dp)
                            .clip(
                                RoundedCornerShape(
                                    10.dp
                                )
                            )
                            .background(
                                MaterialTheme
                                    .colorScheme
                                    .primary
                            )
                )
            }
        }
    }
    
    
    /*
     * =========================================================
     * SPENDING PERIOD BUTTON
     * =========================================================
     */
    
    @Composable
    private fun SpendingPeriodButton(
    
        text:
        String,
    
        modifier:
        Modifier,
    
        onClick:
            () -> Unit
    ) {
    
        OutlinedButton(
    
            onClick =
                onClick,
    
            modifier =
                modifier,
    
            contentPadding =
                PaddingValues(
                    horizontal = 4.dp
                )
        ) {
    
            Text(
                text =
                    text
            )
        }
    }
    
    
    /*
     * =========================================================
     * SPENDING DETAILS
     * =========================================================
     */
    
    @Composable
    private fun SpendingDetailsScreen(
    
        period:
        SpendingPeriod,
    
        periodOffset:
        Int,
    
        onPeriodSelected:
            (SpendingPeriod) -> Unit,
    
        onPeriodOffsetChanged:
            (Int) -> Unit,
    
        onBack:
            () -> Unit
    ) {
    
        val context =
            LocalContext.current
    
        val database =
            DatabaseProvider.getDatabase(
                context
            )
    
        val dashboardViewModel:
                DashboardViewModel =
    
            viewModel(
    
                factory =
                    DashboardViewModelFactory(
    
                        transactionDao =
                            database.transactionDao(),
    
                        accountDao =
                            database.accountDao()
                    )
            )
    
        val range =
            remember(
                period,
                periodOffset
            ) {
    
                getSpendingRange(
                    period,
                    periodOffset
                )
            }
    
        val spendingFlow =
            remember(
                period,
                range.first,
                range.second
            ) {
    
                dashboardViewModel
                    .getSpendingForPeriod(
    
                        range.first,
    
                        range.second
                    )
            }
    
        val spending by
        spendingFlow.collectAsState(
            initial = emptyList()
        )
    
        val totalSpending =
            spending.sumOf {
                it.totalAmount
            }
    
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
    
                        Text(
                            text =
                                "← Back"
                        )
                    }
    
                    Text(
    
                        text =
                            spendingPeriodTitle(
                                period
                            ),
    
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
                        16.dp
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
    
    
                /*
                 * PERIOD BUTTONS
                 */
    
                item {
    
                    Row(
    
                        modifier =
                            Modifier.fillMaxWidth(),
    
                        horizontalArrangement =
                            Arrangement.spacedBy(
                                6.dp
                            )
                    ) {
    
                        SpendingDetailPeriodButton(
                            text = "Day",
                            selected =
                                period ==
                                        SpendingPeriod.DAY,
                            onClick = {
    
                                onPeriodSelected(
                                    SpendingPeriod.DAY
                                )
                            },
                            modifier =
                                Modifier.weight(1f)
                        )
    
                        SpendingDetailPeriodButton(
                            text = "Week",
                            selected =
                                period ==
                                        SpendingPeriod.WEEK,
                            onClick = {
    
                                onPeriodSelected(
                                    SpendingPeriod.WEEK
                                )
                            },
                            modifier =
                                Modifier.weight(1f)
                        )
    
                        SpendingDetailPeriodButton(
                            text = "Month",
                            selected =
                                period ==
                                        SpendingPeriod.MONTH,
                            onClick = {
    
                                onPeriodSelected(
                                    SpendingPeriod.MONTH
                                )
                            },
                            modifier =
                                Modifier.weight(1f)
                        )
    
                        SpendingDetailPeriodButton(
                            text = "Year",
                            selected =
                                period ==
                                        SpendingPeriod.YEAR,
                            onClick = {
    
                                onPeriodSelected(
                                    SpendingPeriod.YEAR
                                )
                            },
                            modifier =
                                Modifier.weight(1f)
                        )
                    }
                }
    
    
                /*
                 * PERIOD NAVIGATION
                 */
    
                item {
    
                    Card(
    
                        modifier =
                            Modifier.fillMaxWidth(),
    
                        shape =
                            RoundedCornerShape(
                                20.dp
                            )
                    ) {
    
                        Row(
    
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = 8.dp,
                                        vertical = 6.dp
                                    ),
    
                            verticalAlignment =
                                Alignment.CenterVertically,
    
                            horizontalArrangement =
                                Arrangement.SpaceBetween
                        ) {
    
                            TextButton(
    
                                onClick = {
    
                                    onPeriodOffsetChanged(
                                        periodOffset - 1
                                    )
                                }
                            ) {
    
                                Text(
                                    "‹ Previous"
                                )
                            }
    
                            Text(
    
                                text =
                                    getPeriodDisplayName(
                                        period,
                                        periodOffset
                                    ),
    
                                style =
                                    MaterialTheme
                                        .typography
                                        .titleMedium,
    
                                fontWeight =
                                    FontWeight.SemiBold
                            )
    
                            TextButton(
    
                                onClick = {
    
                                    onPeriodOffsetChanged(
                                        periodOffset + 1
                                    )
                                }
                            ) {
    
                                Text(
                                    "Next ›"
                                )
                            }
                        }
                    }
                }
    
    
                /*
                 * TOTAL SPENDING
                 */
    
                item {
    
                    Card(
    
                        modifier =
                            Modifier.fillMaxWidth(),
    
                        shape =
                            RoundedCornerShape(
                                20.dp
                            ),
    
                        colors =
                            CardDefaults.cardColors(
    
                                containerColor =
                                    MaterialTheme
                                        .colorScheme
                                        .primaryContainer
                            )
                    ) {
    
                        Column(
    
                            modifier =
                                Modifier.padding(
                                    20.dp
                                )
                        ) {
    
                            Text(
    
                                text =
                                    "Total Spending",
    
                                style =
                                    MaterialTheme
                                        .typography
                                        .bodyMedium
                            )
    
                            Spacer(
                                modifier =
                                    Modifier.height(
                                        6.dp
                                    )
                            )
    
                            Text(
    
                                text =
                                    formatCurrency(
                                        totalSpending
                                    ),
    
                                style =
                                    MaterialTheme
                                        .typography
                                        .headlineMedium,
    
                                fontWeight =
                                    FontWeight.Bold
                            )
                        }
                    }
                }
    
    
                /*
                 * CATEGORY BREAKDOWN
                 */
    
                if (spending.isEmpty()) {
    
                    item {
    
                        Box(
    
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .height(
                                        200.dp
                                    ),
    
                            contentAlignment =
                                Alignment.Center
                        ) {
    
                            Text(
    
                                text =
                                    "No expenses for this period",
    
                                color =
                                    MaterialTheme
                                        .colorScheme
                                        .onSurfaceVariant
                            )
                        }
                    }
    
                } else {
    
                    val maxAmount =
                        spending
                            .maxOf {
                                it.totalAmount
                            }
                            .coerceAtLeast(
                                1.0
                            )
    
                    item {
    
                        Card(
    
                            modifier =
                                Modifier.fillMaxWidth(),
    
                            shape =
                                RoundedCornerShape(
                                    20.dp
                                )
                        ) {
    
                            Column(
    
                                modifier =
                                    Modifier.padding(
                                        20.dp
                                    )
                            ) {
    
                                Text(
    
                                    text =
                                        "Category Breakdown",
    
                                    style =
                                        MaterialTheme
                                            .typography
                                            .titleMedium,
    
                                    fontWeight =
                                        FontWeight.SemiBold
                                )
    
                                Spacer(
                                    modifier =
                                        Modifier.height(
                                            12.dp
                                        )
                                )
    
                                spending.forEach { item ->
    
                                    SpendingRow(
    
                                        category =
                                            item.categoryName,
    
                                        amount =
                                            formatCurrency(
                                                item.totalAmount
                                            ),
    
                                        progress =
                                            (
                                                    item.totalAmount /
                                                            maxAmount
                                                    )
                                                .toFloat()
                                                .coerceIn(
                                                    0f,
                                                    1f
                                                )
                                    )
                                }
                            }
                        }
                    }
                }
    
    
                item {
    
                    Spacer(
                        modifier =
                            Modifier.height(
                                40.dp
                            )
                    )
                }
            }
        }
    }
    
    
    /*
     * =========================================================
     * DETAIL PERIOD BUTTON
     * =========================================================
     */
    
    @Composable
    private fun SpendingDetailPeriodButton(
    
        text:
        String,
    
        selected:
        Boolean,
    
        onClick:
            () -> Unit,
    
        modifier:
        Modifier
    ) {
    
        if (selected) {
    
            Button(
    
                onClick =
                    onClick,
    
                modifier =
                    modifier,
    
                contentPadding =
                    PaddingValues(
                        horizontal = 4.dp
                    )
            ) {
    
                Text(
                    text =
                        text
                )
            }
    
        } else {
    
            OutlinedButton(
    
                onClick =
                    onClick,
    
                modifier =
                    modifier,
    
                contentPadding =
                    PaddingValues(
                        horizontal = 4.dp
                    )
            ) {
    
                Text(
                    text =
                        text
                )
            }
        }
    }
    
    
    /*
     * =========================================================
     * DATE RANGE HELPERS
     * =========================================================
     */
    
    private fun getSpendingRange(
    
        period:
        SpendingPeriod,
    
        offset:
        Int = 0
    ): Pair<Long, Long> {
    
        val calendar =
            Calendar.getInstance()
    
        val start =
            Calendar.getInstance()
    
        when (period) {
    
            SpendingPeriod.DAY -> {
    
                start.set(
    
                    calendar.get(
                        Calendar.YEAR
                    ),
    
                    calendar.get(
                        Calendar.MONTH
                    ),
    
                    calendar.get(
                        Calendar.DAY_OF_MONTH
                    ),
    
                    0,
                    0,
                    0
                )
    
                start.set(
                    Calendar.MILLISECOND,
                    0
                )
    
                start.add(
                    Calendar.DAY_OF_MONTH,
                    offset
                )
            }
    
    
            SpendingPeriod.WEEK -> {
    
                start.timeInMillis =
                    calendar.timeInMillis
    
                start.set(
                    Calendar.DAY_OF_WEEK,
                    start.firstDayOfWeek
                )
    
                start.set(
                    Calendar.HOUR_OF_DAY,
                    0
                )
    
                start.set(
                    Calendar.MINUTE,
                    0
                )
    
                start.set(
                    Calendar.SECOND,
                    0
                )
    
                start.set(
                    Calendar.MILLISECOND,
                    0
                )
    
                start.add(
                    Calendar.WEEK_OF_YEAR,
                    offset
                )
            }
    
    
            SpendingPeriod.MONTH -> {
    
                start.set(
    
                    calendar.get(
                        Calendar.YEAR
                    ),
    
                    calendar.get(
                        Calendar.MONTH
                    ),
    
                    1,
    
                    0,
                    0,
                    0
                )
    
                start.set(
                    Calendar.MILLISECOND,
                    0
                )
    
                start.add(
                    Calendar.MONTH,
                    offset
                )
            }
    
    
            SpendingPeriod.YEAR -> {
    
                start.set(
    
                    calendar.get(
                        Calendar.YEAR
                    ),
    
                    Calendar.JANUARY,
    
                    1,
    
                    0,
                    0,
                    0
                )
    
                start.set(
                    Calendar.MILLISECOND,
                    0
                )
    
                start.add(
                    Calendar.YEAR,
                    offset
                )
            }
        }
    
        val end =
            Calendar.getInstance()
    
        end.timeInMillis =
            start.timeInMillis
    
        when (period) {
    
            SpendingPeriod.DAY ->
    
                end.add(
                    Calendar.DAY_OF_MONTH,
                    1
                )
    
            SpendingPeriod.WEEK ->
    
                end.add(
                    Calendar.WEEK_OF_YEAR,
                    1
                )
    
            SpendingPeriod.MONTH ->
    
                end.add(
                    Calendar.MONTH,
                    1
                )
    
            SpendingPeriod.YEAR ->
    
                end.add(
                    Calendar.YEAR,
                    1
                )
        }
    
        return Pair(
    
            start.timeInMillis,
    
            end.timeInMillis
        )
    }
    
    
    /*
     * =========================================================
     * PERIOD DISPLAY NAME
     * =========================================================
     */
    
    private fun getPeriodDisplayName(
    
        period:
        SpendingPeriod,
    
        offset:
        Int
    ): String {
    
        val range =
            getSpendingRange(
                period,
                offset
            )
    
        val start =
            Calendar.getInstance().apply {
    
                timeInMillis =
                    range.first
            }
    
        val end =
            Calendar.getInstance().apply {
    
                timeInMillis =
                    range.second - 1
            }
    
        return when (period) {
    
            SpendingPeriod.DAY ->
    
                SimpleDateFormat(
    
                    "dd MMMM yyyy",
    
                    Locale.getDefault()
    
                ).format(
                    start.time
                )
    
    
            SpendingPeriod.WEEK -> {
    
                val startText =
                    SimpleDateFormat(
    
                        "dd MMM",
    
                        Locale.getDefault()
    
                    ).format(
                        start.time
                    )
    
                val endText =
                    SimpleDateFormat(
    
                        "dd MMM yyyy",
    
                        Locale.getDefault()
    
                    ).format(
                        end.time
                    )
    
                "$startText – $endText"
            }
    
    
            SpendingPeriod.MONTH ->
    
                SimpleDateFormat(
    
                    "MMMM yyyy",
    
                    Locale.getDefault()
    
                ).format(
                    start.time
                )
    
    
            SpendingPeriod.YEAR ->
    
                SimpleDateFormat(
    
                    "yyyy",
    
                    Locale.getDefault()
    
                ).format(
                    start.time
                )
        }
    }
    
    
    /*
     * =========================================================
     * MONTH TITLE
     * =========================================================
     */
    
    private fun getMonthTitle(): String {
    
        return SimpleDateFormat(
    
            "MMMM yyyy",
    
            Locale.getDefault()
    
        ).format(
            Calendar.getInstance().time
        )
    }
    
    
    /*
     * =========================================================
     * SPENDING PERIOD TITLE
     * =========================================================
     */
    
    private fun spendingPeriodTitle(
    
        period:
        SpendingPeriod
    ): String {
    
        return when (period) {
    
            SpendingPeriod.DAY ->
                "Daily Spending"
    
            SpendingPeriod.WEEK ->
                "Weekly Spending"
    
            SpendingPeriod.MONTH ->
                "Monthly Spending"
    
            SpendingPeriod.YEAR ->
                "Yearly Spending"
        }
    }
    
    
    /*
     * =========================================================
     * ALL TRANSACTIONS SCREEN
     * =========================================================
     */
    
    @Composable
    private fun AllTransactionsScreen(
    
        transactions:
        List<TransactionEntity>,
    
        selectedFilter:
        TransactionFilter,
    
        onFilterSelected:
            (TransactionFilter) -> Unit,
    
        transactionDao:
        TransactionDao,
    
        onAddTransaction:
            () -> Unit,
    
        onTransactionClick:
            (TransactionEntity) -> Unit,
    
        contentPadding:
        PaddingValues
    ) {
    
        var deleteMode by remember {
    
            mutableStateOf(false)
        }
    
        var searchMode by remember {
    
            mutableStateOf(false)
        }
    
        var searchQuery by remember {
    
            mutableStateOf("")
        }
    
        var selectedTransactionIds by remember {
    
            mutableStateOf(
                emptySet<Long>()
            )
        }
    
        val scope =
            rememberCoroutineScope()
    
    
        /*
         * SEARCH
         */
    
        val searchedTransactions =
            remember(
                transactions,
                searchQuery
            ) {
    
                val query =
                    searchQuery
                        .trim()
                        .lowercase(
                            Locale.getDefault()
                        )
    
                if (query.isEmpty()) {
    
                    transactions
    
                } else {
    
                    transactions.filter { transaction ->
    
                        transaction.name
                            .lowercase(
                                Locale.getDefault()
                            )
                            .contains(query) ||
    
                                transaction.paymentMethod
                                    .lowercase(
                                        Locale.getDefault()
                                    )
                                    .contains(query) ||
    
                                (
                                        transaction.note
                                            ?.lowercase(
                                                Locale.getDefault()
                                            )
                                            ?.contains(query)
                                            ?: false
                                        )
                    }
                }
            }
    
    
        Column(
    
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        contentPadding
                    )
        ) {
    
    
            /*
             * TOP BAR
             */
    
            Row(
    
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 20.dp,
                            vertical = 12.dp
                        ),
    
                verticalAlignment =
                    Alignment.CenterVertically,
    
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {
    
                if (searchMode) {
    
                    OutlinedTextField(
    
                        value =
                            searchQuery,
    
                        onValueChange = {
    
                            searchQuery =
                                it
                        },
    
                        modifier =
                            Modifier.weight(1f),
    
                        singleLine = true,
    
                        placeholder = {
    
                            Text(
                                "Search transactions"
                            )
                        },
    
                        leadingIcon = {
    
                            Icon(
    
                                imageVector =
                                    Icons.Default.Search,
    
                                contentDescription =
                                    "Search"
                            )
                        },
    
                        trailingIcon = {
    
                            IconButton(
    
                                onClick = {
    
                                    searchQuery =
                                        ""
    
                                    searchMode =
                                        false
                                }
                            ) {
    
                                Icon(
    
                                    imageVector =
                                        Icons.Default.Close,
    
                                    contentDescription =
                                        "Close search"
                                )
                            }
                        }
                    )
    
                } else {
    
                    Text(
    
                        text =
                            if (deleteMode) {
    
                                "${selectedTransactionIds.size} selected"
    
                            } else {
    
                                "Transactions"
                            },
    
                        style =
                            MaterialTheme
                                .typography
                                .headlineSmall,
    
                        fontWeight =
                            FontWeight.Bold
                    )
    
                    Row(
    
                        modifier =
                            Modifier.wrapContentWidth(),
    
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {
    
                        if (!deleteMode) {
    
                            IconButton(
    
                                modifier =
                                    Modifier.size(
                                        44.dp
                                    ),
    
                                onClick = {
    
                                    searchMode =
                                        true
                                }
                            ) {
    
                                Icon(
    
                                    imageVector =
                                        Icons.Default.Search,
    
                                    contentDescription =
                                        "Search transactions"
                                )
                            }
                        }
    
    
                        if (deleteMode) {
    
                            TextButton(
    
                                onClick = {
    
                                    deleteMode =
                                        false
    
                                    selectedTransactionIds =
                                        emptySet()
                                }
                            ) {
    
                                Text(
                                    "Cancel"
                                )
                            }
    
    
                            TextButton(
    
                                enabled =
                                    selectedTransactionIds
                                        .isNotEmpty(),
    
                                onClick = {
    
                                    val idsToDelete =
                                        selectedTransactionIds
    
                                    scope.launch {
    
                                        transactions
                                            .filter {
    
                                                idsToDelete
                                                    .contains(
                                                        it.id
                                                    )
                                            }
                                            .forEach {
    
                                                    transaction ->
    
                                                transactionDao
                                                    .delete(
                                                        transaction
                                                    )
                                            }
    
                                        selectedTransactionIds =
                                            emptySet()
    
                                        deleteMode =
                                            false
                                    }
                                }
                            ) {
    
                                Icon(
    
                                    imageVector =
                                        Icons.Default.Delete,
    
                                    contentDescription =
                                        "Delete selected"
                                )
    
                                Spacer(
                                    modifier =
                                        Modifier.width(
                                            4.dp
                                        )
                                )
    
                                Text(
                                    "Delete"
                                )
                            }
    
                        } else {
    
                            TextButton(
    
                                onClick = {
    
                                    deleteMode =
                                        true
    
                                    selectedTransactionIds =
                                        emptySet()
                                }
                            ) {
    
                                Icon(
    
                                    imageVector =
                                        Icons.Default.Delete,
    
                                    contentDescription =
                                        "Delete transactions"
                                )
    
                                Spacer(
                                    modifier =
                                        Modifier.width(
                                            4.dp
                                        )
                                )
    
                                Text(
                                    "Delete"
                                )
                            }
    
    
                            TextButton(
    
                                onClick =
                                    onAddTransaction
                            ) {
    
                                Text(
                                    "Add"
                                )
                            }
                        }
                    }
                }
            }
    
    
            /*
             * FILTERS
             */
    
            Row(
    
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 20.dp
                        ),
    
                horizontalArrangement =
                    Arrangement.spacedBy(
                        8.dp
                    )
            ) {
    
                TransactionFilterButton(
    
                    text =
                        "All",
    
                    selected =
                        selectedFilter ==
                                TransactionFilter.ALL,
    
                    onClick = {
    
                        onFilterSelected(
                            TransactionFilter.ALL
                        )
    
                        selectedTransactionIds =
                            emptySet()
                    },
    
                    modifier =
                        Modifier.weight(1f)
                )
    
    
                TransactionFilterButton(
    
                    text =
                        "Income",
    
                    selected =
                        selectedFilter ==
                                TransactionFilter.INCOME,
    
                    onClick = {
    
                        onFilterSelected(
                            TransactionFilter.INCOME
                        )
    
                        selectedTransactionIds =
                            emptySet()
                    },
    
                    modifier =
                        Modifier.weight(1f)
                )
    
    
                TransactionFilterButton(
    
                    text =
                        "Expenses",
    
                    selected =
                        selectedFilter ==
                                TransactionFilter.EXPENSE,
    
                    onClick = {
    
                        onFilterSelected(
                            TransactionFilter.EXPENSE
                        )
    
                        selectedTransactionIds =
                            emptySet()
                    },
    
                    modifier =
                        Modifier.weight(1f)
                )
            }
    
    
            if (
                searchMode &&
                searchQuery.isNotBlank()
            ) {
    
                Text(
    
                    text =
                        "${searchedTransactions.size} result(s)",
    
                    modifier =
                        Modifier.padding(
                            start = 20.dp,
                            top = 10.dp,
                            end = 20.dp
                        ),
    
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
    
    
            Spacer(
                modifier =
                    Modifier.height(
                        12.dp
                    )
            )
    
    
            /*
             * TRANSACTION LIST
             */
    
            if (searchedTransactions.isEmpty()) {
    
                Box(
    
                    modifier =
                        Modifier.fillMaxSize(),
    
                    contentAlignment =
                        Alignment.Center
                ) {
    
                    Text(
    
                        text =
    
                            if (
                                searchMode &&
                                searchQuery.isNotBlank()
                            ) {
    
                                "No transactions found"
    
                            } else {
    
                                when (
                                    selectedFilter
                                ) {
    
                                    TransactionFilter.ALL ->
                                        "No transactions yet"
    
                                    TransactionFilter.INCOME ->
                                        "No income transactions yet"
    
                                    TransactionFilter.EXPENSE ->
                                        "No expense transactions yet"
                                }
                            },
    
                        color =
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant
                    )
                }
    
            } else {
    
                LazyColumn(
    
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(
                                start = 20.dp,
                                end = 20.dp,
                                bottom = 24.dp
                            )
                ) {
    
                    items(
    
                        items =
                            searchedTransactions,
    
                        key = {
                            it.id
                        }
    
                    ) { transaction ->
    
                        val selected =
                            selectedTransactionIds
                                .contains(
                                    transaction.id
                                )
    
                        Row(
    
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .clip(
                                        RoundedCornerShape(
                                            12.dp
                                        )
                                    )
                                    .background(
    
                                        if (
                                            deleteMode &&
                                            selected
                                        ) {
    
                                            MaterialTheme
                                                .colorScheme
                                                .secondaryContainer
    
                                        } else {
    
                                            Color.Transparent
                                        }
                                    ),
    
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {
    
                            if (deleteMode) {
    
                                Checkbox(
    
                                    checked =
                                        selected,
    
                                    onCheckedChange = {
    
                                        selectedTransactionIds =
    
                                            if (it) {
    
                                                selectedTransactionIds +
                                                        transaction.id
    
                                            } else {
    
                                                selectedTransactionIds -
                                                        transaction.id
                                            }
                                    }
                                )
                            }
    
    
                            Box(
    
                                modifier =
                                    Modifier.weight(
                                        1f
                                    )
                            ) {
    
                                TransactionItem(
    
                                    transaction =
                                        transaction,
    
                                    onClick = {
    
                                        if (!deleteMode) {
    
                                            onTransactionClick(
                                                transaction
                                            )
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
    
    
    /*
     * =========================================================
     * TRANSACTION FILTER BUTTON
     * =========================================================
     */
    
    @Composable
    private fun TransactionFilterButton(
    
        text:
        String,
    
        selected:
        Boolean,
    
        onClick:
            () -> Unit,
    
        modifier:
        Modifier
    ) {
    
        if (selected) {
    
            Button(
    
                onClick =
                    onClick,
    
                modifier =
                    modifier,
    
                contentPadding =
                    PaddingValues(
                        horizontal = 8.dp
                    )
            ) {
    
                Text(
                    text =
                        text
                )
            }
    
        } else {
    
            OutlinedButton(
    
                onClick =
                    onClick,
    
                modifier =
                    modifier,
    
                contentPadding =
                    PaddingValues(
                        horizontal = 8.dp
                    )
            ) {
    
                Text(
                    text =
                        text
                )
            }
        }
    }
    
    
    /*
     * =========================================================
     * TRANSACTION ITEM
     * =========================================================
     */
    
    @Composable
    fun TransactionItem(
    
        transaction:
        TransactionEntity,
    
        onClick:
            () -> Unit
    ) {
    
        val isIncome =
            transaction.type ==
                    TransactionType.INCOME
    
        val amountPrefix =
    
            if (isIncome) {
    
                "+ "
    
            } else {
    
                "− "
            }
    
        val amountText =
            amountPrefix +
                    formatCurrency(
                        transaction.amount
                    )
    
        val iconColor =
    
            if (isIncome) {
    
                Color(0xFF2E7D32)
    
            } else {
    
                Color(0xFFC62828)
            }
    
        val backgroundColor =
    
            if (isIncome) {
    
                Color(0xFFE8F5E9)
    
            } else {
    
                Color(0xFFFFEBEE)
            }
    
        Row(
    
            modifier =
                Modifier
                    .fillMaxWidth()
                    .clip(
                        RoundedCornerShape(
                            12.dp
                        )
                    )
                    .clickable(
                        onClick =
                            onClick
                    )
                    .padding(
                        vertical = 10.dp
                    ),
    
            verticalAlignment =
                Alignment.CenterVertically
        ) {
    
            Box(
    
                modifier =
                    Modifier
                        .size(42.dp)
                        .clip(
                            CircleShape
                        )
                        .background(
                            backgroundColor
                        ),
    
                contentAlignment =
                    Alignment.Center
            ) {
    
                Icon(
    
                    imageVector =
                        Icons.Default.ReceiptLong,
    
                    contentDescription =
                        null,
    
                    tint =
                        iconColor
                )
            }
    
    
            Column(
    
                modifier =
                    Modifier
                        .weight(1f)
                        .padding(
                            start = 12.dp
                        )
            ) {
    
                Text(
    
                    text =
                        transaction.name,
    
                    style =
                        MaterialTheme
                            .typography
                            .bodyLarge,
    
                    fontWeight =
                        FontWeight.Medium
                )
    
                Text(
    
                    text =
                        transaction.paymentMethod,
    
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
    
    
            Text(
    
                text =
                    amountText,
    
                style =
                    MaterialTheme
                        .typography
                        .bodyLarge,
    
                fontWeight =
                    FontWeight.SemiBold,
    
                color =
                    iconColor
            )
        }
    }
    
    
    /*
     * =========================================================
     * TRANSACTION DETAILS SCREEN
     * =========================================================
     */
    
    @Composable
    private fun TransactionDetailsScreen(
    
        transaction:
        TransactionEntity,
    
        transactionDao:
        TransactionDao,
    
        onBack:
            () -> Unit,
    
        onDeleted:
            () -> Unit
    ) {
    
        val scope =
            rememberCoroutineScope()
    
        val context =
            LocalContext.current
    
        val database =
            remember(context) {
    
                DatabaseProvider.getDatabase(
                    context
                )
            }
    
        var accountName by remember(
            transaction.id
        ) {
    
            mutableStateOf(
                "Loading…"
            )
        }
    
        var categoryName by remember(
            transaction.id
        ) {
    
            mutableStateOf(
                "Loading…"
            )
        }
    
        var subcategoryName by remember(
            transaction.id
        ) {
    
            mutableStateOf(
                "None"
            )
        }
    
    
        LaunchedEffect(
    
            transaction.id,
    
            transaction.accountId,
    
            transaction.categoryId,
    
            transaction.subcategoryId
        ) {
    
            accountName =
                database
                    .accountDao()
                    .getById(
                        transaction.accountId
                    )
                    ?.name
                    ?: "Unknown account"
    
            categoryName =
                database
                    .categoryDao()
                    .getById(
                        transaction.categoryId
                    )
                    ?.name
                    ?: "Unknown category"
    
            subcategoryName =
    
                transaction.subcategoryId
                    ?.let { id ->
    
                        database
                            .subcategoryDao()
                            .getById(id)
                            ?.name
                    }
                    ?: "None"
        }
    
    
        var showEditScreen by remember {
    
            mutableStateOf(false)
        }
    
        var showDeleteConfirmation by remember {
    
            mutableStateOf(false)
        }
    
    
        /*
         * EDIT
         */
    
        if (showEditScreen) {
    
            EditTransactionScreen(
    
                transaction =
                    transaction,
    
                transactionDao =
                    transactionDao,
    
                onBack = {
    
                    showEditScreen =
                        false
                },
    
                onSaved = {
    
                    showEditScreen =
                        false
                }
            )
    
            return
        }
    
    
        /*
         * DELETE CONFIRMATION
         */
    
        if (showDeleteConfirmation) {
    
            AlertDialog(
    
                onDismissRequest = {
    
                    showDeleteConfirmation =
                        false
                },
    
                title = {
    
                    Text(
                        "Delete transaction?"
                    )
                },
    
                text = {
    
                    Text(
                        "This transaction will be permanently deleted."
                    )
                },
    
                confirmButton = {
    
                    TextButton(
    
                        onClick = {
    
                            scope.launch {
    
                                transactionDao
                                    .delete(
                                        transaction
                                    )
    
                                showDeleteConfirmation =
                                    false
    
                                onDeleted()
                            }
                        }
                    ) {
    
                        Text(
                            "Delete"
                        )
                    }
                },
    
                dismissButton = {
    
                    TextButton(
    
                        onClick = {
    
                            showDeleteConfirmation =
                                false
                        }
                    ) {
    
                        Text(
                            "Cancel"
                        )
                    }
                }
            )
        }
    
    
        /*
         * SCREEN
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
    
                        Text(
                            "← Back"
                        )
                    }
    
                    Spacer(
                        modifier =
                            Modifier.width(
                                8.dp
                            )
                    )
    
                    Text(
    
                        text =
                            "Transaction Details",
    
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
                 * AMOUNT CARD
                 */
    
                item {
    
                    Card(
    
                        modifier =
                            Modifier.fillMaxWidth(),
    
                        shape =
                            RoundedCornerShape(
                                24.dp
                            ),
    
                        colors =
                            CardDefaults.cardColors(
    
                                containerColor =
    
                                    if (
                                        transaction.type ==
                                        TransactionType.INCOME
                                    ) {
    
                                        Color(0xFFDFF5E3)
    
                                    } else {
    
                                        Color(0xFFFFE0E0)
                                    }
                            )
                    ) {
    
                        val isIncome =
    
                            transaction.type ==
                                    TransactionType.INCOME
    
                        Column(
    
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        28.dp
                                    ),
    
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {
    
                            Text(
    
                                text =
                                    if (isIncome) {
    
                                        "Income"
    
                                    } else {
    
                                        "Expense"
                                    },
    
                                style =
                                    MaterialTheme
                                        .typography
                                        .titleMedium,
    
                                fontWeight =
                                    FontWeight.SemiBold
                            )
    
                            Spacer(
                                modifier =
                                    Modifier.height(
                                        10.dp
                                    )
                            )
    
                            Text(
    
                                text =
    
                                    (
                                            if (isIncome) {
    
                                                "+ "
    
                                            } else {
    
                                                "− "
                                            }
                                            ) +
    
                                            formatCurrency(
                                                transaction.amount
                                            ),
    
                                style =
                                    MaterialTheme
                                        .typography
                                        .headlineLarge,
    
                                fontWeight =
                                    FontWeight.ExtraBold
                            )
    
                            Spacer(
                                modifier =
                                    Modifier.height(
                                        8.dp
                                    )
                            )
    
                            Text(
    
                                text =
                                    transaction.name,
    
                                style =
                                    MaterialTheme
                                        .typography
                                        .bodyLarge,
    
                                fontWeight =
                                    FontWeight.Medium
                            )
                        }
                    }
                }
    
    
                /*
                 * DETAILS
                 */
    
                item {
    
                    Card(
    
                        modifier =
                            Modifier.fillMaxWidth(),
    
                        shape =
                            RoundedCornerShape(
                                20.dp
                            )
                    ) {
    
                        Column(
    
                            modifier =
                                Modifier.padding(
                                    20.dp
                                ),
    
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    14.dp
                                )
                        ) {
    
                            DetailLine(
    
                                icon =
                                    Icons.Default.Payment,
    
                                label =
                                    "Payment Method",
    
                                value =
                                    transaction.paymentMethod
                            )
    
                            DetailLine(
    
                                icon =
                                    Icons.Default.AccountBalanceWallet,
    
                                label =
                                    "Account",
    
                                value =
                                    accountName
                            )
    
                            DetailLine(
    
                                icon =
                                    Icons.Default.Category,
    
                                label =
                                    "Category",
    
                                value =
                                    categoryName
                            )
    
                            DetailLine(
    
                                icon =
                                    Icons.Default.Inventory2,
    
                                label =
                                    "Subcategory",
    
                                value =
                                    subcategoryName
                            )
    
                            DetailLine(
    
                                icon =
                                    Icons.Default.CalendarToday,
    
                                label =
                                    "Date",
    
                                value =
                                    SimpleDateFormat(
    
                                        "dd MMMM yyyy",
    
                                        Locale.getDefault()
    
                                    ).format(
                                        transaction.transactionDate
                                    )
                            )
    
                            DetailLine(
    
                                icon =
                                    Icons.Default.AccessTime,
    
                                label =
                                    "Time",
    
                                value =
                                    SimpleDateFormat(
    
                                        "hh:mm a",
    
                                        Locale.getDefault()
    
                                    ).format(
                                        transaction.transactionTime
                                    )
                            )
    
    
                            if (
                                !transaction.note
                                    .isNullOrBlank()
                            ) {
    
                                DetailLine(
    
                                    icon =
                                        Icons.Default.Notes,
    
                                    label =
                                        "Note",
    
                                    value =
                                        transaction.note
                                            .orEmpty()
                                )
                            }
                        }
                    }
                }
    
    
                /*
                 * ACTIONS
                 */
    
                item {
    
                    Row(
    
                        modifier =
                            Modifier.fillMaxWidth(),
    
                        horizontalArrangement =
                            Arrangement.spacedBy(
                                10.dp
                            )
                    ) {
    
                        OutlinedButton(
    
                            modifier =
                                Modifier.weight(
                                    1f
                                ),
    
                            onClick = {
    
                                showEditScreen =
                                    true
                            }
                        ) {
    
                            Icon(
    
                                imageVector =
                                    Icons.Default.Edit,
    
                                contentDescription =
                                    "Edit"
                            )
    
                            Spacer(
                                modifier =
                                    Modifier.width(
                                        6.dp
                                    )
                            )
    
                            Text(
                                "Edit"
                            )
                        }
    
    
                        Button(
    
                            modifier =
                                Modifier.weight(
                                    1f
                                ),
    
                            onClick = {
    
                                showDeleteConfirmation =
                                    true
                            }
                        ) {
    
                            Icon(
    
                                imageVector =
                                    Icons.Default.Delete,
    
                                contentDescription =
                                    "Delete"
                            )
    
                            Spacer(
                                modifier =
                                    Modifier.width(
                                        6.dp
                                    )
                            )
    
                            Text(
                                "Delete"
                            )
                        }
                    }
                }
    
    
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
    }
    
    
    /*
     * =========================================================
     * DETAIL LINE
     * =========================================================
     */
    
    @Composable
    private fun DetailLine(
    
        icon:
        ImageVector,
    
        label:
        String,
    
        value:
        String
    ) {
    
        Row(
    
            modifier =
                Modifier.fillMaxWidth(),
    
            verticalAlignment =
                Alignment.CenterVertically
        ) {
    
            Box(
    
                modifier =
                    Modifier
                        .size(42.dp)
                        .clip(
                            CircleShape
                        )
                        .background(
                            MaterialTheme
                                .colorScheme
                                .primaryContainer
                        ),
    
                contentAlignment =
                    Alignment.Center
            ) {
    
                Icon(
    
                    imageVector =
                        icon,
    
                    contentDescription =
                        null,
    
                    tint =
                        MaterialTheme
                            .colorScheme
                            .onPrimaryContainer,
    
                    modifier =
                        Modifier.size(
                            20.dp
                        )
                )
            }
    
            Spacer(
                modifier =
                    Modifier.width(
                        14.dp
                    )
            )
    
            Column(
    
                modifier =
                    Modifier.weight(
                        1f
                    )
            ) {
    
                Text(
    
                    text =
                        label,
    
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
                            2.dp
                        )
                )
    
                Text(
    
                    text =
                        value,
    
                    style =
                        MaterialTheme
                            .typography
                            .bodyLarge,
    
                    fontWeight =
                        FontWeight.Medium
                )
            }
        }
    }

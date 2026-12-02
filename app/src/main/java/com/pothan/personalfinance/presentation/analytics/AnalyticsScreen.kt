package com.pothan.personalfinance.presentation.analytics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pothan.personalfinance.data.local.dao.CategorySpending
import com.pothan.personalfinance.presentation.dashboard.DashboardViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale


/*
 * =========================================================
 * ANALYTICS SCREEN
 * =========================================================
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    dashboardViewModel: DashboardViewModel,
    onBack: (() -> Unit)? = null
) {

    /*
     * =====================================================
     * PERIOD SELECTION
     * =====================================================
     *
     * 0 = Day
     * 1 = Week
     * 2 = Month
     * 3 = Year
     */

    var selectedPeriod by remember {
        mutableIntStateOf(2)
    }

    val periodNames =
        listOf(
            "Day",
            "Week",
            "Month",
            "Year"
        )


    /*
     * =====================================================
     * PERIOD OFFSET
     * =====================================================
     *
     * 0  = current period
     * -1 = previous period
     * -2 = two periods ago
     */

    var periodOffset by remember {
        mutableIntStateOf(0)
    }


    /*
     * =====================================================
     * SELECTED PERIOD RANGE
     * =====================================================
     */

    val periodRange =
        remember(
            selectedPeriod,
            periodOffset
        ) {

            calculatePeriodRange(
                period = selectedPeriod,
                offset = periodOffset
            )
        }


    val startMillis =
        periodRange.first

    val endMillis =
        periodRange.second


    /*
     * =====================================================
     * PERIOD INCOME
     * =====================================================
     */

    val periodIncome by
    dashboardViewModel
        .getIncomeForPeriod(
            startMillis = startMillis,
            endMillis = endMillis
        )
        .collectAsState(
            initial = 0.0
        )


    /*
     * =====================================================
     * PERIOD EXPENSES
     * =====================================================
     */

    val periodExpenses by
    dashboardViewModel
        .getExpensesForPeriod(
            startMillis = startMillis,
            endMillis = endMillis
        )
        .collectAsState(
            initial = 0.0
        )


    /*
     * =====================================================
     * PERIOD NET
     * =====================================================
     */

    val periodNet by
    dashboardViewModel
        .getNetForPeriod(
            startMillis = startMillis,
            endMillis = endMillis
        )
        .collectAsState(
            initial = 0.0
        )


    /*
     * =====================================================
     * CURRENT ACCOUNT BALANCE
     * =====================================================
     */

    val totalBalance by
    dashboardViewModel
        .totalBalance
        .collectAsState()


    /*
     * =====================================================
     * CATEGORY SPENDING
     * =====================================================
     */

    val categorySpending by
    dashboardViewModel
        .getSpendingForPeriod(
            startMillis = startMillis,
            endMillis = endMillis
        )
        .collectAsState(
            initial = emptyList()
        )


    /*
     * =====================================================
     * SCREEN
     * =====================================================
     */

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text(
                        "Analytics"
                    )
                },

                navigationIcon = {

                    if (onBack != null) {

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
                    }
                }
            )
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
                        horizontal = 16.dp
                    ),

            verticalArrangement =
                Arrangement.spacedBy(
                    16.dp
                )
        ) {

            /*
             * =============================================
             * HEADER
             * =============================================
             */

            item {

                Spacer(
                    modifier =
                        Modifier.height(
                            4.dp
                        )
                )

                Row(

                    modifier =
                        Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Icon(

                        imageVector =
                            Icons.Default.Analytics,

                        contentDescription =
                            null,

                        tint =
                            MaterialTheme
                                .colorScheme
                                .primary
                    )

                    Spacer(
                        modifier =
                            Modifier.width(
                                10.dp
                            )
                    )

                    Column {

                        Text(

                            text =
                                "Financial Overview",

                            style =
                                MaterialTheme
                                    .typography
                                    .titleLarge,

                            fontWeight =
                                FontWeight.Bold
                        )

                        Text(

                            text =
                                periodRangeLabel(
                                    period =
                                        selectedPeriod,

                                    offset =
                                        periodOffset
                                ),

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
                }
            }


            /*
             * =============================================
             * PERIOD TABS
             * =============================================
             */

            item {

                TabRow(

                    selectedTabIndex =
                        selectedPeriod
                ) {

                    periodNames.forEachIndexed {
                            index,
                            name ->

                        Tab(

                            selected =
                                selectedPeriod ==
                                        index,

                            onClick = {

                                selectedPeriod =
                                    index

                                periodOffset =
                                    0
                            },

                            text = {

                                Text(
                                    name
                                )
                            }
                        )
                    }
                }
            }


            /*
             * =============================================
             * PERIOD NAVIGATION
             * =============================================
             */

            item {

                PeriodNavigation(

                    label =
                        periodRangeLabel(
                            period =
                                selectedPeriod,

                            offset =
                                periodOffset
                        ),

                    canGoNext =
                        periodOffset < 0,

                    onPrevious = {

                        periodOffset--
                    },

                    onNext = {

                        if (
                            periodOffset < 0
                        ) {

                            periodOffset++
                        }
                    }
                )
            }


            /*
             * =============================================
             * CURRENT BALANCE
             * =============================================
             */

            item {

                AnalyticsBalanceCard(

                    totalBalance =
                        totalBalance
                )
            }


            /*
             * =============================================
             * PERIOD INCOME / EXPENSES
             * =============================================
             */

            item {

                Row(

                    modifier =
                        Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(
                            12.dp
                        )
                ) {

                    AnalyticsValueCard(

                        modifier =
                            Modifier.weight(
                                1f
                            ),

                        title =
                            "Income",

                        amount =
                            periodIncome,

                        subtitle =
                            periodNames[
                                selectedPeriod
                            ]
                    )

                    AnalyticsValueCard(

                        modifier =
                            Modifier.weight(
                                1f
                            ),

                        title =
                            "Expenses",

                        amount =
                            periodExpenses,

                        subtitle =
                            periodNames[
                                selectedPeriod
                            ]
                    )
                }
            }


            /*
             * =============================================
             * PERIOD NET
             * =============================================
             */

            item {

                AnalyticsValueCard(

                    modifier =
                        Modifier.fillMaxWidth(),

                    title =
                        "Net",

                    amount =
                        periodNet,

                    subtitle =
                        "Income - Expenses"
                )
            }


            /*
             * =============================================
             * SPENDING BY CATEGORY
             * =============================================
             */

            item {

                Text(

                    text =
                        "Spending by Category",

                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,

                    fontWeight =
                        FontWeight.Bold
                )
            }


            if (
                categorySpending.isEmpty()
            ) {

                item {

                    EmptyAnalyticsCard()
                }

            } else {

                items(

                    items =
                        categorySpending,

                    key = {
                        it.categoryId
                    }

                ) { category ->

                    CategorySpendingCard(

                        category =
                            category,

                        total =
                            periodExpenses
                    )
                }
            }


            /*
             * =============================================
             * BOTTOM SPACE
             * =============================================
             */

            item {

                Spacer(
                    modifier =
                        Modifier.height(
                            60.dp
                        )
                )
            }
        }
    }
}


/*
 * =========================================================
 * PERIOD NAVIGATION
 * =========================================================
 */

@Composable
private fun PeriodNavigation(
    label: String,
    canGoNext: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit
) {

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
                        horizontal = 8.dp,
                        vertical = 4.dp
                    ),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.SpaceBetween
        ) {

            /*
             * PREVIOUS
             */

            IconButton(
                onClick =
                    onPrevious
            ) {

                Icon(

                    imageVector =
                        Icons.Default.ChevronLeft,

                    contentDescription =
                        "Previous period"
                )
            }


            /*
             * PERIOD LABEL
             */

            Text(

                text =
                    label,

                style =
                    MaterialTheme
                        .typography
                        .titleSmall,

                fontWeight =
                    FontWeight.Medium
            )


            /*
             * NEXT
             */

            IconButton(

                onClick =
                    onNext,

                enabled =
                    canGoNext
            ) {

                Icon(

                    imageVector =
                        Icons.Default.ChevronRight,

                    contentDescription =
                        "Next period"
                )
            }
        }
    }
}


/*
 * =========================================================
 * BALANCE CARD
 * =========================================================
 */

@Composable
private fun AnalyticsBalanceCard(
    totalBalance: Double
) {

    Card(

        modifier =
            Modifier.fillMaxWidth(),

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
                    "Current Balance",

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

            Text(

                text =
                    formatCurrency(
                        totalBalance
                    ),

                style =
                    MaterialTheme
                        .typography
                        .headlineMedium,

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
                    "Across active accounts",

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
 * VALUE CARD
 * =========================================================
 */

@Composable
private fun AnalyticsValueCard(
    modifier: Modifier,
    title: String,
    amount: Double,
    subtitle: String
) {

    Card(

        modifier =
            modifier
    ) {

        Column(

            modifier =
                Modifier.padding(
                    16.dp
                )
        ) {

            Text(

                text =
                    title,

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

            Text(

                text =
                    formatCurrency(
                        amount
                    ),

                style =
                    MaterialTheme
                        .typography
                        .titleLarge,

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
                    subtitle,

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


/*
 * =========================================================
 * CATEGORY SPENDING CARD
 * =========================================================
 */

@Composable
private fun CategorySpendingCard(
    category: CategorySpending,
    total: Double
) {

    val percentage =
        if (total > 0.0) {

            (
                    category.totalAmount /
                            total
                    ) * 100.0

        } else {

            0.0
        }

    Card(

        modifier =
            Modifier.fillMaxWidth()
    ) {

        Column(

            modifier =
                Modifier.padding(
                    16.dp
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

                Column(

                    modifier =
                        Modifier.weight(
                            1f
                        )
                ) {

                    Text(

                        text =
                            category.categoryName,

                        style =
                            MaterialTheme
                                .typography
                                .titleSmall,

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
                            String.format(
                                Locale.getDefault(),
                                "%.1f%%",
                                percentage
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

                Text(

                    text =
                        formatCurrency(
                            category.totalAmount
                        ),

                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,

                    fontWeight =
                        FontWeight.Bold
                )
            }
        }
    }
}


/*
 * =========================================================
 * EMPTY ANALYTICS STATE
 * =========================================================
 */

@Composable
private fun EmptyAnalyticsCard() {

    Card(

        modifier =
            Modifier.fillMaxWidth()
    ) {

        Column(

            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        24.dp
                    ),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(

                text =
                    "No expenses in this period",

                style =
                    MaterialTheme
                        .typography
                        .titleSmall
            )

            Spacer(
                modifier =
                    Modifier.height(
                        6.dp
                    )
            )

            Text(

                text =
                    "Add expense transactions to see " +
                            "category spending here.",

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


/*
 * =========================================================
 * PERIOD CALCULATION
 * =========================================================
 */

private fun calculatePeriodRange(
    period: Int,
    offset: Int
): Pair<Long, Long> {

    val calendar =
        Calendar.getInstance()

    return when (period) {

        /*
         * DAY
         */

        0 -> {

            calendar.add(
                Calendar.DAY_OF_YEAR,
                offset
            )

            calendar.set(
                Calendar.HOUR_OF_DAY,
                0
            )

            calendar.set(
                Calendar.MINUTE,
                0
            )

            calendar.set(
                Calendar.SECOND,
                0
            )

            calendar.set(
                Calendar.MILLISECOND,
                0
            )

            val startMillis =
                calendar.timeInMillis

            calendar.add(
                Calendar.DAY_OF_YEAR,
                1
            )

            val endMillis =
                calendar.timeInMillis

            Pair(
                startMillis,
                endMillis
            )
        }


        /*
         * WEEK
         */

        1 -> {

            calendar.firstDayOfWeek =
                Calendar.MONDAY

            calendar.set(
                Calendar.DAY_OF_WEEK,
                Calendar.MONDAY
            )

            calendar.set(
                Calendar.HOUR_OF_DAY,
                0
            )

            calendar.set(
                Calendar.MINUTE,
                0
            )

            calendar.set(
                Calendar.SECOND,
                0
            )

            calendar.set(
                Calendar.MILLISECOND,
                0
            )

            calendar.add(
                Calendar.WEEK_OF_YEAR,
                offset
            )

            val startMillis =
                calendar.timeInMillis

            calendar.add(
                Calendar.WEEK_OF_YEAR,
                1
            )

            val endMillis =
                calendar.timeInMillis

            Pair(
                startMillis,
                endMillis
            )
        }


        /*
         * MONTH
         */

        2 -> {

            calendar.set(
                Calendar.DAY_OF_MONTH,
                1
            )

            calendar.set(
                Calendar.HOUR_OF_DAY,
                0
            )

            calendar.set(
                Calendar.MINUTE,
                0
            )

            calendar.set(
                Calendar.SECOND,
                0
            )

            calendar.set(
                Calendar.MILLISECOND,
                0
            )

            calendar.add(
                Calendar.MONTH,
                offset
            )

            val startMillis =
                calendar.timeInMillis

            calendar.add(
                Calendar.MONTH,
                1
            )

            val endMillis =
                calendar.timeInMillis

            Pair(
                startMillis,
                endMillis
            )
        }


        /*
         * YEAR
         */

        3 -> {

            calendar.set(
                Calendar.DAY_OF_YEAR,
                1
            )

            calendar.set(
                Calendar.HOUR_OF_DAY,
                0
            )

            calendar.set(
                Calendar.MINUTE,
                0
            )

            calendar.set(
                Calendar.SECOND,
                0
            )

            calendar.set(
                Calendar.MILLISECOND,
                0
            )

            calendar.add(
                Calendar.YEAR,
                offset
            )

            val startMillis =
                calendar.timeInMillis

            calendar.add(
                Calendar.YEAR,
                1
            )

            val endMillis =
                calendar.timeInMillis

            Pair(
                startMillis,
                endMillis
            )
        }


        /*
         * FALLBACK
         */

        else -> {

            calendar.set(
                Calendar.DAY_OF_MONTH,
                1
            )

            calendar.set(
                Calendar.HOUR_OF_DAY,
                0
            )

            calendar.set(
                Calendar.MINUTE,
                0
            )

            calendar.set(
                Calendar.SECOND,
                0
            )

            calendar.set(
                Calendar.MILLISECOND,
                0
            )

            val startMillis =
                calendar.timeInMillis

            calendar.add(
                Calendar.MONTH,
                1
            )

            val endMillis =
                calendar.timeInMillis

            Pair(
                startMillis,
                endMillis
            )
        }
    }
}


/*
 * =========================================================
 * PERIOD LABEL
 * =========================================================
 */

private fun periodRangeLabel(
    period: Int,
    offset: Int
): String {

    val calendar =
        Calendar.getInstance()

    calendar.timeInMillis =
        calculatePeriodRange(
            period =
                period,

            offset =
                offset
        ).first

    return when (period) {

        /*
         * DAY
         */

        0 -> {

            SimpleDateFormat(
                "dd MMM yyyy",
                Locale.getDefault()
            ).format(
                calendar.time
            )
        }


        /*
         * WEEK
         */

        1 -> {

            val start =
                calendar.time

            calendar.add(
                Calendar.DAY_OF_YEAR,
                6
            )

            val end =
                calendar.time

            val formatter =
                SimpleDateFormat(
                    "dd MMM",
                    Locale.getDefault()
                )

            "${formatter.format(start)} - " +
                    formatter.format(end)
        }


        /*
         * MONTH
         */

        2 -> {

            SimpleDateFormat(
                "MMMM yyyy",
                Locale.getDefault()
            ).format(
                calendar.time
            )
        }


        /*
         * YEAR
         */

        3 -> {

            SimpleDateFormat(
                "yyyy",
                Locale.getDefault()
            ).format(
                calendar.time
            )
        }


        /*
         * FALLBACK
         */

        else -> {

            SimpleDateFormat(
                "MMMM yyyy",
                Locale.getDefault()
            ).format(
                calendar.time
            )
        }
    }
}


/*
 * =========================================================
 * CURRENCY FORMATTER
 * =========================================================
 */

private fun formatCurrency(
    amount: Double
): String {

    return String.format(

        Locale.getDefault(),

        "₹%,.2f",

        amount
    )
}
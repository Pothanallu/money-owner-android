package com.pothan.personalfinance.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import com.pothan.personalfinance.data.local.RegionalSettingsStore
import com.pothan.personalfinance.data.local.SavedRegionalSettings
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.text.NumberFormat
import java.util.Currency

data class RegionalSettings(
    val country: String,
    val timeZone: String,
    val dateFormat: String,
    val timeFormat: String,
    val currency: String
)

private data class CountryOption(
    val name: String,
    val timeZone: String,
    val currency: String
)

private val countryOptions = listOf(
    CountryOption(
        name = "India",
        timeZone = "Asia/Kolkata",
        currency = "INR (₹)"
    ),
    CountryOption(
        name = "United States",
        timeZone = "America/New_York",
        currency = "USD ($)"
    ),
    CountryOption(
        name = "United Kingdom",
        timeZone = "Europe/London",
        currency = "GBP (£)"
    ),
    CountryOption(
        name = "United Arab Emirates",
        timeZone = "Asia/Dubai",
        currency = "AED (د.إ)"
    ),
    CountryOption(
        name = "Singapore",
        timeZone = "Asia/Singapore",
        currency = "SGD ($)"
    ),
    CountryOption(
        name = "Australia",
        timeZone = "Australia/Sydney",
        currency = "AUD ($)"
    ),
    CountryOption(
        name = "Canada",
        timeZone = "America/Toronto",
        currency = "CAD ($)"
    ),
    CountryOption(
        name = "Germany",
        timeZone = "Europe/Berlin",
        currency = "EUR (€)"
    ),
    CountryOption(
        name = "Japan",
        timeZone = "Asia/Tokyo",
        currency = "JPY (¥)"
    )
)

private val dateFormatOptions = listOf(
    "17 Sep 2026",
    "17/09/2026",
    "09/17/2026",
    "2026-09-17"
)

private val timeFormatOptions = listOf(
    "12-hour",
    "24-hour"
)

private val currencyOptions = listOf(
    "INR (₹)",
    "USD ($)",
    "GBP (£)",
    "AED (د.إ)",
    "SGD ($)",
    "AUD ($)",
    "CAD ($)",
    "EUR (€)",
    "JPY (¥)"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegionalSettingsScreen(
    onBackClick: () -> Unit,
    onSaveClick: (RegionalSettings) -> Unit
) {
    val context = LocalContext.current
    val regionalSettingsStore = RegionalSettingsStore(context)

    val savedSettings = regionalSettingsStore.getSettings()

    var selectedCountry by rememberSaveable {
        mutableStateOf(savedSettings.country)
    }

    var selectedTimeZone by rememberSaveable {
        mutableStateOf(savedSettings.timeZone)
    }

    var selectedDateFormat by rememberSaveable {
        mutableStateOf(savedSettings.dateFormat)
    }

    var selectedTimeFormat by rememberSaveable {
        mutableStateOf(savedSettings.timeFormat)
    }

    var selectedCurrency by rememberSaveable {
        mutableStateOf(savedSettings.currency)
    }

    val selectedCountryOption = countryOptions.firstOrNull {
        it.name == selectedCountry
    }

    val previewDateTime = getPreviewDateTime(
        timeZone = selectedTimeZone,
        dateFormat = selectedDateFormat,
        timeFormat = selectedTimeFormat
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Regional Settings",
                        fontWeight = FontWeight.SemiBold
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBackClick
                    ) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors()
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Customize how Money Owner displays dates, times and currency.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            RegionalSectionTitle(
                title = "Country and Time Zone"
            )

            RegionalDropdown(
                label = "Country",
                selectedValue = selectedCountry,
                options = countryOptions.map { it.name },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null
                    )
                },
                onOptionSelected = { country ->

                    selectedCountry = country

                    val countryOption = countryOptions.firstOrNull {
                        it.name == country
                    }

                    if (countryOption != null) {
                        selectedTimeZone = countryOption.timeZone
                        selectedCurrency = countryOption.currency
                    }
                }
            )

            RegionalDropdown(
                label = "Time Zone",
                selectedValue = selectedTimeZone,
                options = getTimeZoneOptions(),
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null
                    )
                },
                onOptionSelected = { timeZone ->
                    selectedTimeZone = timeZone
                }
            )

            if (selectedCountryOption != null) {
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Suggested settings",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "Country: ${selectedCountryOption.name}",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Text(
                            text = "Time zone: ${selectedCountryOption.timeZone}",
                            style = MaterialTheme.typography.bodyMedium
                        )

                        Text(
                            text = "Currency: ${selectedCountryOption.currency}",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            RegionalSectionTitle(
                title = "Date and Time Format"
            )

            RegionalDropdown(
                label = "Date Format",
                selectedValue = selectedDateFormat,
                options = dateFormatOptions,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null
                    )
                },
                onOptionSelected = { dateFormat ->
                    selectedDateFormat = dateFormat
                }
            )

            RegionalDropdown(
                label = "Time Format",
                selectedValue = selectedTimeFormat,
                options = timeFormatOptions,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null
                    )
                },
                onOptionSelected = { timeFormat ->
                    selectedTimeFormat = timeFormat
                }
            )

            RegionalSectionTitle(
                title = "Currency"
            )

            RegionalDropdown(
                label = "Currency",
                selectedValue = selectedCurrency,
                options = currencyOptions,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Payments,
                        contentDescription = null
                    )
                },
                onOptionSelected = { currency ->
                    selectedCurrency = currency
                }
            )

            RegionalSectionTitle(
                title = "Preview"
            )

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Example Date",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = previewDateTime.first,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "Example Time",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = previewDateTime.second,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "Example Amount",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = getCurrencyPreview(selectedCurrency),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = onBackClick
                ) {
                    Text(
                        text = "Cancel"
                    )
                }

                Button(
                    modifier = Modifier.weight(1f),
                    onClick = {

                        val settings = RegionalSettings(
                            country = selectedCountry,
                            timeZone = selectedTimeZone,
                            dateFormat = selectedDateFormat,
                            timeFormat = selectedTimeFormat,
                            currency = selectedCurrency
                        )

                        regionalSettingsStore.saveSettings(
                            SavedRegionalSettings(
                                country = settings.country,
                                timeZone = settings.timeZone,
                                dateFormat = settings.dateFormat,
                                timeFormat = settings.timeFormat,
                                currency = settings.currency
                            )
                        )

                        onSaveClick(settings)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(
                        modifier = Modifier.size(6.dp)
                    )

                    Text(
                        text = "Save"
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(16.dp)
            )
        }
    }
}

@Composable
private fun RegionalSectionTitle(
    title: String
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
private fun RegionalDropdown(
    label: String,
    selectedValue: String,
    options: List<String>,
    leadingIcon: @Composable (() -> Unit)? = null,
    onOptionSelected: (String) -> Unit
) {
    var expanded by rememberSaveable {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {

        Box(
            modifier = Modifier.fillMaxWidth()
        ) {

            OutlinedTextField(
                value = selectedValue,
                onValueChange = {},
                readOnly = true,
                label = {
                    Text(
                        text = label
                    )
                },
                leadingIcon = leadingIcon,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable {
                        expanded = !expanded
                    }
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = {
                expanded = false
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            options.forEach { option ->

                DropdownMenuItem(
                    text = {
                        Text(
                            text = option
                        )
                    },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

private fun getTimeZoneOptions(): List<String> {
    val timeZones = listOf(
        "Asia/Kolkata",
        "America/New_York",
        "America/Chicago",
        "America/Denver",
        "America/Los_Angeles",
        "Europe/London",
        "Europe/Berlin",
        "Asia/Dubai",
        "Asia/Singapore",
        "Asia/Tokyo",
        "Australia/Sydney",
        "America/Toronto"
    )

    return timeZones.filter { timeZone ->
        ZoneId.getAvailableZoneIds().contains(timeZone)
    }
}

private fun getPreviewDateTime(
    timeZone: String,
    dateFormat: String,
    timeFormat: String
): Pair<String, String> {

    val zoneId = runCatching {
        ZoneId.of(timeZone)
    }.getOrDefault(
        ZoneId.systemDefault()
    )

    val currentDateTime = LocalDateTime.now(zoneId)

    val datePattern = when (dateFormat) {
        "17 Sep 2026" -> "dd MMM yyyy"
        "17/09/2026" -> "dd/MM/yyyy"
        "09/17/2026" -> "MM/dd/yyyy"
        "2026-09-17" -> "yyyy-MM-dd"
        else -> "dd MMM yyyy"
    }

    val timePattern = if (timeFormat == "24-hour") {
        "HH:mm"
    } else {
        "hh:mm a"
    }

    val dateFormatter = DateTimeFormatter.ofPattern(
        datePattern,
        Locale.getDefault()
    )

    val timeFormatter = DateTimeFormatter.ofPattern(
        timePattern,
        Locale.getDefault()
    )

    val formattedDate = currentDateTime.format(dateFormatter)
    val formattedTime = currentDateTime.format(timeFormatter)

    return Pair(
        formattedDate,
        formattedTime
    )
}

private fun getCurrencyPreview(
    currency: String
): String {

    val currencyCode = when (currency) {
        "INR (₹)" -> "INR"
        "USD ($)" -> "USD"
        "GBP (£)" -> "GBP"
        "AED (د.إ)" -> "AED"
        "SGD ($)" -> "SGD"
        "AUD ($)" -> "AUD"
        "CAD ($)" -> "CAD"
        "EUR (€)" -> "EUR"
        "JPY (¥)" -> "JPY"
        else -> "INR"
    }

    val locale = when (currencyCode) {
        "INR" -> Locale("en", "IN")
        "USD" -> Locale.US
        "GBP" -> Locale.UK
        "AED" -> Locale("en", "AE")
        "SGD" -> Locale("en", "SG")
        "AUD" -> Locale("en", "AU")
        "CAD" -> Locale("en", "CA")
        "EUR" -> Locale.GERMANY
        "JPY" -> Locale.JAPAN
        else -> Locale("en", "IN")
    }

    val formatter = NumberFormat.getCurrencyInstance(locale)

    formatter.currency = Currency.getInstance(currencyCode)

    return formatter.format(1250.0)
}
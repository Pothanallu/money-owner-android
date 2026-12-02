package com.pothan.personalfinance.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.Language


data class SettingsItem(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)


@Composable
fun SettingsScreen(
    modifier: Modifier = Modifier,

    onAccountsClick: () -> Unit,

    onCategoriesClick: () -> Unit,

    onPaymentMethodsClick: () -> Unit,

    onAppLockClick: () -> Unit,

    onAppearanceClick: () -> Unit,

    onDataBackupClick: () -> Unit,

    onRegionalSettingsClick: () -> Unit,

    onExportDataClick: () -> Unit,

    onDeleteAllDataClick: () -> Unit,

    onAboutClick: () -> Unit

) {

    val financialItems = listOf(

        SettingsItem(
            title = "Accounts",
            subtitle = "Manage bank, cash and wallet accounts",
            icon = Icons.Default.AccountBalance,
            onClick = onAccountsClick
        ),

        SettingsItem(
            title = "Categories",
            subtitle = "Manage categories and subcategories",
            icon = Icons.Default.Category,
            onClick = onCategoriesClick
        ),

        SettingsItem(
            title = "Payment Methods",
            subtitle = "Customize UPI, cash, cards and more",
            icon = Icons.Default.CreditCard,
            onClick = onPaymentMethodsClick
        )
    )


    val dataItems = listOf(

        SettingsItem(
            title = "Backup & Sync",
            subtitle = "Create, restore and sync your financial data",
            icon = Icons.Default.Backup,
            onClick = onDataBackupClick
        ),

        SettingsItem(
            title = "Export Data",
            subtitle = "Export your financial records as CSV or JSON",
            icon = Icons.Default.FileDownload,
            onClick = onExportDataClick
        ),

        SettingsItem(
            title = "Delete All Data",
            subtitle = "Permanently remove all financial data",
            icon = Icons.Default.DeleteForever,
            onClick = onDeleteAllDataClick
        )
    )


    val securityItems = listOf(

        SettingsItem(
            title = "App Lock",
            subtitle = "Protect the app with PIN or biometric",
            icon = Icons.Default.Lock,
            onClick = onAppLockClick
        )
    )


    val preferenceItems = listOf(

        SettingsItem(
            title = "Appearance",
            subtitle = "Theme and display preferences",
            icon = Icons.Default.DarkMode,
            onClick = onAppearanceClick
        ),

        SettingsItem(
            title = "Notifications",
            subtitle = "Spending reminders and summaries",
            icon = Icons.Default.Notifications,
            onClick = {
                // Connect Notifications screen later.
            }
        ),

        SettingsItem(
            title = "Regional Settings",
            subtitle = "Country, time zone, date and currency",
            icon = Icons.Default.Language,
            onClick = onRegionalSettingsClick
        ),

        SettingsItem(
            title = "AI Assistant",
            subtitle = "Spending insights and financial analysis",
            icon = Icons.Default.Psychology,
            onClick = {
                // Connect AI settings later.
            }
        )
    )


    val aboutItems = listOf(

        SettingsItem(
            title = "About Money Owner",
            subtitle = "Version and application information",
            icon = Icons.Default.Info,
            onClick = onAboutClick
        )
    )


    LazyColumn(

        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp),

        contentPadding = PaddingValues(
            top = 16.dp,
            bottom = 24.dp
        ),

        verticalArrangement = Arrangement.spacedBy(8.dp)

    ) {

        item {

            Spacer(
                modifier = Modifier.height(16.dp)
            )

            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            Text(
                text = "Manage your financial app",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(
                modifier = Modifier.height(20.dp)
            )
        }


        item {
            SettingsSectionTitle("Financial")
        }

        items(financialItems) { item ->
            SettingsCard(item)
        }


        item {

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            SettingsSectionTitle("Data & Backup")
        }

        items(dataItems) { item ->
            SettingsCard(item)
        }


        item {

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            SettingsSectionTitle("Security")
        }

        items(securityItems) { item ->
            SettingsCard(item)
        }


        item {

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            SettingsSectionTitle("Preferences")
        }

        items(preferenceItems) { item ->
            SettingsCard(item)
        }


        item {

            Spacer(
                modifier = Modifier.height(12.dp)
            )

            SettingsSectionTitle("About")
        }

        items(aboutItems) { item ->
            SettingsCard(item)
        }


        item {

            Spacer(
                modifier = Modifier.height(30.dp)
            )

            Text(
                text = "Money Owner",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(
                modifier = Modifier.height(30.dp)
            )
        }
    }
}


@Composable
private fun SettingsSectionTitle(
    title: String
) {

    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(vertical = 6.dp)
    )
}


@Composable
private fun SettingsCard(
    item: SettingsItem
) {

    Card(

        modifier = Modifier.fillMaxWidth(),

        onClick = item.onClick,

        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )

    ) {

        ListItem(

            headlineContent = {
                Text(
                    text = item.title
                )
            },

            supportingContent = {
                Text(
                    text = item.subtitle
                )
            },

            leadingContent = {

                Icon(
                    imageVector = item.icon,
                    contentDescription = item.title,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        )
    }
}
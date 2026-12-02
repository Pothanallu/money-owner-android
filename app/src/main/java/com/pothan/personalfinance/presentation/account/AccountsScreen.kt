package com.pothan.personalfinance.presentation.account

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pothan.personalfinance.data.local.entity.AccountEntity
import com.pothan.personalfinance.data.local.entity.AccountType
import java.util.Locale


/*
 * =========================================================
 * ACCOUNTS SCREEN
 * =========================================================
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountsScreen(
    accounts: List<AccountEntity>,
    accountViewModel: AccountViewModel,
    onBack: () -> Unit,
    onAddAccount: (
        name: String,
        type: AccountType,
        openingBalancePaise: Long
    ) -> Unit
) {

    /*
     * =====================================================
     * INACTIVE ACCOUNTS
     * =====================================================
     */

    val inactiveAccounts by
    accountViewModel
        .inactiveAccounts
        .collectAsState()


    /*
     * =====================================================
     * SCREEN STATE
     * =====================================================
     */

    var showAddAccount by remember {
        mutableStateOf(false)
    }

    var accountBeingEdited by remember {
        mutableStateOf<AccountEntity?>(null)
    }

    var accountBeingDeactivated by remember {
        mutableStateOf<AccountEntity?>(null)
    }

    var accountBeingReactivated by remember {
        mutableStateOf<AccountEntity?>(null)
    }


    /*
     * =====================================================
     * ADD ACCOUNT
     * =====================================================
     */

    if (showAddAccount) {

        AccountFormScreen(

            title = "Add Account",

            initialName = "",

            initialType =
                AccountType.BANK,

            initialBalancePaise = 0L,

            onBack = {
                showAddAccount = false
            },

            onSave = {
                    name,
                    type,
                    balance ->

                onAddAccount(
                    name,
                    type,
                    balance
                )

                showAddAccount = false
            }
        )

        return
    }


    /*
     * =====================================================
     * EDIT ACCOUNT
     * =====================================================
     */

    accountBeingEdited?.let { account ->

        AccountFormScreen(

            title = "Edit Account",

            initialName =
                account.name,

            initialType =
                account.type,

            initialBalancePaise =
                account.openingBalancePaise,

            onBack = {
                accountBeingEdited = null
            },

            onSave = {
                    name,
                    type,
                    balance ->

                accountViewModel.updateAccount(

                    account = account,

                    name = name,

                    type = type,

                    openingBalancePaise =
                        balance
                )

                accountBeingEdited = null
            }
        )

        return
    }


    /*
     * =====================================================
     * DEACTIVATE CONFIRMATION
     * =====================================================
     */

    accountBeingDeactivated?.let { account ->

        AlertDialog(

            onDismissRequest = {
                accountBeingDeactivated = null
            },

            title = {
                Text(
                    "Deactivate account?"
                )
            },

            text = {
                Text(
                    "This account will become inactive, " +
                            "but its transactions and financial " +
                            "history will be kept."
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        accountViewModel
                            .deactivateAccount(
                                account
                            )

                        accountBeingDeactivated =
                            null
                    }
                ) {

                    Text(
                        "Deactivate"
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {
                        accountBeingDeactivated = null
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
     * =====================================================
     * REACTIVATE CONFIRMATION
     * =====================================================
     */

    accountBeingReactivated?.let { account ->

        AlertDialog(

            onDismissRequest = {
                accountBeingReactivated = null
            },

            title = {
                Text(
                    "Reactivate account?"
                )
            },

            text = {
                Text(
                    "This account will become active again " +
                            "and appear in your active accounts."
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        accountViewModel
                            .reactivateAccount(
                                account
                            )

                        accountBeingReactivated =
                            null
                    }
                ) {

                    Text(
                        "Reactivate"
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {
                        accountBeingReactivated = null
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
     * =====================================================
     * MAIN SCREEN
     * =====================================================
     */

    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text(
                        "Accounts"
                    )
                },

                navigationIcon = {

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
            )
        },

        floatingActionButton = {

            FloatingActionButton(

                onClick = {
                    showAddAccount = true
                }
            ) {

                Icon(

                    imageVector =
                        Icons.Default.Add,

                    contentDescription =
                        "Add account"
                )
            }
        }

    ) { paddingValues ->


        /*
         * =================================================
         * NO ACCOUNTS AT ALL
         * =================================================
         */

        if (
            accounts.isEmpty() &&
            inactiveAccounts.isEmpty()
        ) {

            EmptyAccountsState(
                paddingValues = paddingValues,
                onAddAccount = {
                    showAddAccount = true
                }
            )

        } else {


            /*
             * =================================================
             * ACTIVE + INACTIVE ACCOUNT LIST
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
                        12.dp
                    )
            ) {


                /*
                 * =============================================
                 * ACTIVE ACCOUNTS HEADER
                 * =============================================
                 */

                if (accounts.isNotEmpty()) {

                    item {

                        Spacer(
                            modifier =
                                Modifier.height(
                                    16.dp
                                )
                        )

                        Text(

                            text =
                                "Active Accounts",

                            style =
                                MaterialTheme
                                    .typography
                                    .titleMedium,

                            color =
                                MaterialTheme
                                    .colorScheme
                                    .onSurface
                        )
                    }


                    /*
                     * ACTIVE ACCOUNTS
                     */

                    items(

                        items = accounts,

                        key = {
                            "active_${it.id}"
                        }

                    ) { account ->

                        AccountCard(

                            account =
                                account,

                            accountViewModel =
                                accountViewModel,

                            isInactive = false,

                            onEdit = {

                                accountBeingEdited =
                                    account
                            },

                            onDeactivate = {

                                accountBeingDeactivated =
                                    account
                            },

                            onReactivate = null
                        )
                    }
                }


                /*
                 * =============================================
                 * INACTIVE ACCOUNTS HEADER
                 * =============================================
                 */

                if (inactiveAccounts.isNotEmpty()) {

                    item {

                        Spacer(
                            modifier =
                                Modifier.height(
                                    16.dp
                                )
                        )

                        Text(

                            text =
                                "Inactive Accounts",

                            style =
                                MaterialTheme
                                    .typography
                                    .titleMedium,

                            color =
                                MaterialTheme
                                    .colorScheme
                                    .onSurfaceVariant
                        )
                    }


                    /*
                     * INACTIVE ACCOUNTS
                     */

                    items(

                        items = inactiveAccounts,

                        key = {
                            "inactive_${it.id}"
                        }

                    ) { account ->

                        AccountCard(

                            account =
                                account,

                            accountViewModel =
                                accountViewModel,

                            isInactive = true,

                            onEdit = {

                                accountBeingEdited =
                                    account
                            },

                            onDeactivate = null,

                            onReactivate = {

                                accountBeingReactivated =
                                    account
                            }
                        )
                    }
                }


                /*
                 * BOTTOM SPACE
                 */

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
    }
}


/*
 * =========================================================
 * EMPTY ACCOUNTS STATE
 * =========================================================
 */

@Composable
private fun EmptyAccountsState(
    paddingValues: androidx.compose.foundation.layout.PaddingValues,
    onAddAccount: () -> Unit
) {

    Column(

        modifier =
            Modifier
                .fillMaxSize()
                .padding(
                    paddingValues
                )
                .padding(
                    24.dp
                ),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.Center
    ) {

        Icon(

            imageVector =
                Icons.Default.AccountBalance,

            contentDescription =
                null,

            tint =
                MaterialTheme
                    .colorScheme
                    .primary
        )

        Spacer(
            modifier =
                Modifier.height(
                    16.dp
                )
        )

        Text(

            text =
                "No accounts yet",

            style =
                MaterialTheme
                    .typography
                    .titleMedium
        )

        Spacer(
            modifier =
                Modifier.height(
                    8.dp
                )
        )

        Text(

            text =
                "Add your first account to start " +
                        "managing your finances.",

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
                    20.dp
                )
        )

        Button(

            onClick =
                onAddAccount
        ) {

            Icon(

                imageVector =
                    Icons.Default.Add,

                contentDescription =
                    null
            )

            Spacer(
                modifier =
                    Modifier.width(
                        6.dp
                    )
            )

            Text(
                "Add Account"
            )
        }
    }
}


/*
 * =========================================================
 * ACCOUNT CARD
 * =========================================================
 */

@Composable
private fun AccountCard(
    account: AccountEntity,
    accountViewModel: AccountViewModel,
    isInactive: Boolean,
    onEdit: () -> Unit,
    onDeactivate: (() -> Unit)?,
    onReactivate: (() -> Unit)?
) {

    /*
     * LIVE BALANCE
     */

    val balancePaise by
    accountViewModel
        .getAccountBalance(
            account.id
        )
        .collectAsState()


    /*
     * THREE-DOT MENU
     */

    var menuExpanded by remember {
        mutableStateOf(false)
    }


    Card(

        modifier =
            Modifier.fillMaxWidth(),

        colors =
            CardDefaults.cardColors(

                containerColor =
                    if (isInactive) {

                        MaterialTheme
                            .colorScheme
                            .surfaceVariant

                    } else {

                        MaterialTheme
                            .colorScheme
                            .surface
                    }
            )
    ) {

        Column(

            modifier =
                Modifier.padding(
                    18.dp
                )
        ) {

            Row(

                modifier =
                    Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {


                /*
                 * ACCOUNT ICON
                 */

                Icon(

                    imageVector =
                        Icons.Default.AccountBalance,

                    contentDescription =
                        null,

                    tint =
                        if (isInactive) {

                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant

                        } else {

                            MaterialTheme
                                .colorScheme
                                .primary
                        }
                )


                /*
                 * ACCOUNT INFORMATION
                 */

                Column(

                    modifier =
                        Modifier
                            .weight(1f)
                            .padding(
                                start = 14.dp
                            )
                ) {

                    Text(

                        text =
                            account.name,

                        style =
                            MaterialTheme
                                .typography
                                .titleMedium,

                        color =
                            if (isInactive) {

                                MaterialTheme
                                    .colorScheme
                                    .onSurfaceVariant

                            } else {

                                MaterialTheme
                                    .colorScheme
                                    .onSurface
                            }
                    )

                    Spacer(
                        modifier =
                            Modifier.height(
                                3.dp
                            )
                    )

                    Text(

                        text =
                            account.type.name
                                .replace(
                                    "_",
                                    " "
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


                /*
                 * BALANCE
                 */

                Text(

                    text =
                        formatPaise(
                            balancePaise
                        ),

                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,

                    color =
                        if (isInactive) {

                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant

                        } else {

                            MaterialTheme
                                .colorScheme
                                .onSurface
                        }
                )


                /*
                 * THREE DOTS
                 */

                Box {

                    IconButton(

                        onClick = {
                            menuExpanded = true
                        }
                    ) {

                        Icon(

                            imageVector =
                                Icons.Default.MoreVert,

                            contentDescription =
                                "Account options"
                        )
                    }


                    /*
                     * ACCOUNT MENU
                     */

                    DropdownMenu(

                        expanded =
                            menuExpanded,

                        onDismissRequest = {
                            menuExpanded = false
                        }
                    ) {


                        /*
                         * EDIT
                         */

                        DropdownMenuItem(

                            text = {
                                Text(
                                    "Edit"
                                )
                            },

                            leadingIcon = {

                                Icon(

                                    imageVector =
                                        Icons.Default.Edit,

                                    contentDescription =
                                        null
                                )
                            },

                            onClick = {

                                menuExpanded = false

                                onEdit()
                            }
                        )


                        /*
                         * ACTIVE ACCOUNT:
                         * DEACTIVATE
                         */

                        if (
                            !isInactive &&
                            onDeactivate != null
                        ) {

                            DropdownMenuItem(

                                text = {
                                    Text(
                                        "Deactivate"
                                    )
                                },

                                leadingIcon = {

                                    Icon(

                                        imageVector =
                                            Icons.Default.Archive,

                                        contentDescription =
                                            null
                                    )
                                },

                                onClick = {

                                    menuExpanded =
                                        false

                                    onDeactivate()
                                }
                            )
                        }


                        /*
                         * INACTIVE ACCOUNT:
                         * REACTIVATE
                         */

                        if (
                            isInactive &&
                            onReactivate != null
                        ) {

                            DropdownMenuItem(

                                text = {
                                    Text(
                                        "Reactivate"
                                    )
                                },

                                leadingIcon = {

                                    Icon(

                                        imageVector =
                                            Icons.Default.Refresh,

                                        contentDescription =
                                            null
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
    }
}


/*
 * =========================================================
 * ACCOUNT FORM
 * =========================================================
 */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AccountFormScreen(
    title: String,
    initialName: String,
    initialType: AccountType,
    initialBalancePaise: Long,
    onBack: () -> Unit,
    onSave: (
        String,
        AccountType,
        Long
    ) -> Unit
) {

    var name by remember(
        initialName
    ) {
        mutableStateOf(
            initialName
        )
    }

    var openingBalance by remember(
        initialBalancePaise
    ) {

        mutableStateOf(

            if (
                initialBalancePaise == 0L
            ) {

                ""

            } else {

                String.format(

                    Locale.getDefault(),

                    "%.2f",

                    initialBalancePaise /
                            100.0
                )
            }
        )
    }

    var selectedType by remember(
        initialType
    ) {

        mutableStateOf(
            initialType
        )
    }


    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text(
                        title
                    )
                },

                navigationIcon = {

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
                }
            )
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
                        20.dp
                    ),

            verticalArrangement =
                Arrangement.spacedBy(
                    16.dp
                )
        ) {

            OutlinedTextField(

                value =
                    name,

                onValueChange = {
                    name = it
                },

                modifier =
                    Modifier.fillMaxWidth(),

                label = {
                    Text(
                        "Account name"
                    )
                },

                placeholder = {
                    Text(
                        "e.g. SBI Savings"
                    )
                },

                singleLine = true
            )


            AccountTypeDropdown(

                selectedType =
                    selectedType,

                onTypeSelected = {
                    selectedType = it
                }
            )


            OutlinedTextField(

                value =
                    openingBalance,

                onValueChange = { value ->

                    if (
                        value.isEmpty() ||
                        value.matches(
                            Regex(
                                """\d*\.?\d{0,2}"""
                            )
                        )
                    ) {

                        openingBalance =
                            value
                    }
                },

                modifier =
                    Modifier.fillMaxWidth(),

                label = {
                    Text(
                        "Opening balance"
                    )
                },

                placeholder = {
                    Text(
                        "₹0.00"
                    )
                },

                singleLine = true
            )


            Spacer(
                modifier =
                    Modifier.height(
                        8.dp
                    )
            )


            Button(

                onClick = {

                    val balance =
                        openingBalance
                            .toDoubleOrNull()
                            ?: 0.0

                    val paise =
                        (
                                balance * 100
                                ).toLong()

                    onSave(

                        name.trim(),

                        selectedType,

                        paise
                    )
                },

                enabled =
                    name.trim().isNotEmpty(),

                modifier =
                    Modifier.fillMaxWidth()
            ) {

                Text(

                    if (
                        title ==
                        "Add Account"
                    ) {

                        "Save Account"

                    } else {

                        "Save Changes"
                    }
                )
            }
        }
    }
}


/*
 * =========================================================
 * ACCOUNT TYPE DROPDOWN
 * =========================================================
 */

@Composable
private fun AccountTypeDropdown(
    selectedType: AccountType,
    onTypeSelected: (AccountType) -> Unit
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    Column(
        modifier =
            Modifier.fillMaxWidth()
    ) {

        Box(
            modifier =
                Modifier.fillMaxWidth()
        ) {

            OutlinedTextField(

                value =
                    selectedType.name
                        .replace(
                            "_",
                            " "
                        ),

                onValueChange = {},

                readOnly = true,

                modifier =
                    Modifier.fillMaxWidth(),

                label = {
                    Text(
                        "Account type"
                    )
                },

                trailingIcon = {

                    Text(

                        if (expanded) {
                            "▲"
                        } else {
                            "▼"
                        }
                    )
                }
            )

            Box(

                modifier =
                    Modifier
                        .matchParentSize()
                        .clickable {
                            expanded = true
                        }
            )
        }

        DropdownMenu(

            expanded =
                expanded,

            onDismissRequest = {
                expanded = false
            }
        ) {

            AccountType.entries.forEach { type ->

                DropdownMenuItem(

                    text = {

                        Text(

                            type.name
                                .replace(
                                    "_",
                                    " "
                                )
                        )
                    },

                    onClick = {

                        onTypeSelected(
                            type
                        )

                        expanded = false
                    }
                )
            }
        }
    }
}


/*
 * =========================================================
 * FORMAT PAISE
 * =========================================================
 */

private fun formatPaise(
    paise: Long
): String {

    return String.format(

        Locale.getDefault(),

        "₹%,.2f",

        paise / 100.0
    )
}
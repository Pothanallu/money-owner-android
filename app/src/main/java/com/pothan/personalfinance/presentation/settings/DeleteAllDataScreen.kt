package com.pothan.personalfinance.presentation.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import com.pothan.personalfinance.data.local.DataBackupManager
import com.pothan.personalfinance.security.AppLockManager
import kotlinx.coroutines.launch


@Composable
fun DeleteAllDataScreen(
    appLockManager: AppLockManager,
    dataBackupManager: DataBackupManager,
    onBack: () -> Unit,
    onDeleted: () -> Unit
) {

    /*
     * =========================================================
     * SCREEN STATE
     * =========================================================
     */

    var step by remember {
        mutableStateOf(1)
    }

    var deleteText by remember {
        mutableStateOf("")
    }

    var pin by remember {
        mutableStateOf("")
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }

    var isDeleting by remember {
        mutableStateOf(false)
    }

    val scope = rememberCoroutineScope()


    /*
     * =========================================================
     * THEME-AWARE COLORS
     * =========================================================
     */

    val dangerColor =
        MaterialTheme.colorScheme.error

    val dangerContainer =
        MaterialTheme.colorScheme.errorContainer

    val onDangerContainer =
        MaterialTheme.colorScheme.onErrorContainer

    val dangerButtonText =
        MaterialTheme.colorScheme.onError

    val normalText =
        MaterialTheme.colorScheme.onSurface

    val secondaryText =
        MaterialTheme.colorScheme.onSurfaceVariant

    val securityBackground =
        MaterialTheme.colorScheme.surfaceVariant

    val securityText =
        MaterialTheme.colorScheme.onSurfaceVariant

    val keepContainer =
        MaterialTheme.colorScheme.primaryContainer

    val keepText =
        MaterialTheme.colorScheme.onPrimaryContainer

    val keepIcon =
        MaterialTheme.colorScheme.primary


    /*
     * =========================================================
     * STEP 1
     * DANGER ZONE
     * =========================================================
     */

    if (step == 1) {

        Scaffold(

            topBar = {

                DeleteTopBar(
                    title = "Delete All Data",
                    onBack = onBack
                )
            }

        ) { paddingValues ->

            LazyColumn(

                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 20.dp),

                contentPadding =
                    PaddingValues(
                        top = 12.dp,
                        bottom = 32.dp
                    ),

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                /*
                 * =================================================
                 * MAIN DANGER CARD
                 * =================================================
                 */

                item {

                    Card(

                        modifier =
                            Modifier.fillMaxWidth(),

                        colors =
                            CardDefaults.cardColors(
                                containerColor =
                                    dangerContainer
                            ),

                        border =
                            BorderStroke(
                                1.dp,
                                dangerColor.copy(alpha = 0.45f)
                            )
                    ) {

                        Column(

                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),

                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Icon(

                                imageVector =
                                    Icons.Default.Warning,

                                contentDescription =
                                    "Danger",

                                tint =
                                    dangerColor,

                                modifier =
                                    Modifier.size(46.dp)
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(12.dp)
                            )

                            Text(

                                text =
                                    "DANGER ZONE",

                                style =
                                    MaterialTheme.typography.titleLarge,

                                fontWeight =
                                    FontWeight.ExtraBold,

                                color =
                                    dangerColor
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            Text(

                                text =
                                    "Delete All Data",

                                style =
                                    MaterialTheme.typography.headlineSmall,

                                fontWeight =
                                    FontWeight.Bold,

                                color =
                                    onDangerContainer
                            )

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            Text(

                                text =
                                    "This permanently removes your financial records stored in this app.",

                                style =
                                    MaterialTheme.typography.bodyMedium,

                                color =
                                    onDangerContainer
                            )
                        }
                    }
                }


                /*
                 * =================================================
                 * IRREVERSIBLE WARNING
                 * =================================================
                 */

                item {

                    Card(

                        modifier =
                            Modifier.fillMaxWidth(),

                        colors =
                            CardDefaults.cardColors(
                                containerColor =
                                    dangerContainer.copy(alpha = 0.65f)
                            ),

                        border =
                            BorderStroke(
                                1.dp,
                                dangerColor.copy(alpha = 0.30f)
                            )
                    ) {

                        Row(

                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Icon(

                                imageVector =
                                    Icons.Default.Warning,

                                contentDescription =
                                    "Warning",

                                tint =
                                    dangerColor,

                                modifier =
                                    Modifier.size(30.dp)
                            )

                            Spacer(
                                modifier =
                                    Modifier.size(14.dp)
                            )

                            Column(
                                modifier =
                                    Modifier.weight(1f)
                            ) {

                                Text(

                                    text =
                                        "This action cannot be undone.",

                                    style =
                                        MaterialTheme.typography.titleMedium,

                                    fontWeight =
                                        FontWeight.Bold,

                                    color =
                                        dangerColor
                                )

                                Spacer(
                                    modifier =
                                        Modifier.height(4.dp)
                                )

                                Text(

                                    text =
                                        "Your transactions and accounts cannot be recovered after deletion.",

                                    style =
                                        MaterialTheme.typography.bodyMedium,

                                    color =
                                        onDangerContainer
                                )
                            }
                        }
                    }
                }


                /*
                 * =================================================
                 * WILL BE DELETED
                 * =================================================
                 */

                item {

                    Spacer(
                        modifier =
                            Modifier.height(4.dp)
                    )

                    Text(

                        text =
                            "The following will be permanently deleted:",

                        style =
                            MaterialTheme.typography.titleMedium,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            normalText
                    )
                }


                /*
                 * =================================================
                 * TRANSACTIONS
                 * =================================================
                 */

                item {

                    DeleteItem(

                        icon =
                            Icons.Default.DeleteForever,

                        title =
                            "All Transactions",

                        subtitle =
                            "All income, expenses and transaction records",

                        dangerColor =
                            dangerColor,

                        background =
                            dangerContainer,

                        titleColor =
                            onDangerContainer,

                        subtitleColor =
                            onDangerContainer
                    )
                }


                /*
                 * =================================================
                 * ACCOUNTS
                 * =================================================
                 */

                item {

                    DeleteItem(

                        icon =
                            Icons.Default.AccountBalance,

                        title =
                            "All Accounts",

                        subtitle =
                            "Bank, cash, wallet and other account records",

                        dangerColor =
                            dangerColor,

                        background =
                            dangerContainer,

                        titleColor =
                            onDangerContainer,

                        subtitleColor =
                            onDangerContainer
                    )
                }


                /*
                 * =================================================
                 * DATA THAT WILL REMAIN
                 * =================================================
                 */

                item {

                    Spacer(
                        modifier =
                            Modifier.height(8.dp)
                    )

                    Text(

                        text =
                            "The following will remain available:",

                        style =
                            MaterialTheme.typography.titleMedium,

                        fontWeight =
                            FontWeight.Bold,

                        color =
                            normalText
                    )
                }


                /*
                 * =================================================
                 * DEFAULT CATEGORIES
                 * =================================================
                 */

                item {

                    KeepItem(

                        icon =
                            Icons.Default.Category,

                        title =
                            "Categories & Subcategories",

                        subtitle =
                            "Default categories and subcategories will remain available.",

                        background =
                            keepContainer,

                        iconColor =
                            keepIcon,

                        titleColor =
                            keepText,

                        subtitleColor =
                            keepText
                    )
                }


                /*
                 * =================================================
                 * PAYMENT METHODS
                 * =================================================
                 */

                item {

                    KeepItem(

                        icon =
                            Icons.Default.CloudOff,

                        title =
                            "Payment Methods",

                        subtitle =
                            "Default payment methods will remain available.",

                        background =
                            keepContainer,

                        iconColor =
                            keepIcon,

                        titleColor =
                            keepText,

                        subtitleColor =
                            keepText
                    )
                }


                /*
                 * =================================================
                 * SECURITY INFORMATION
                 * =================================================
                 */

                item {

                    Card(

                        modifier =
                            Modifier.fillMaxWidth(),

                        colors =
                            CardDefaults.cardColors(
                                containerColor =
                                    securityBackground
                            )
                    ) {

                        Row(

                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Icon(

                                imageVector =
                                    Icons.Default.Lock,

                                contentDescription =
                                    "Security",

                                tint =
                                    MaterialTheme.colorScheme.primary,

                                modifier =
                                    Modifier.size(26.dp)
                            )

                            Spacer(
                                modifier =
                                    Modifier.size(12.dp)
                            )

                            Text(

                                text =
                                    "For your security, you will need to verify your App Lock PIN before permanent deletion.",

                                style =
                                    MaterialTheme.typography.bodyMedium,

                                color =
                                    securityText
                            )
                        }
                    }
                }


                /*
                 * =================================================
                 * CONTINUE BUTTON
                 * =================================================
                 */

                item {

                    Spacer(
                        modifier =
                            Modifier.height(4.dp)
                    )

                    Button(

                        onClick = {

                            deleteText = ""
                            error = null
                            step = 2
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

                        colors =
                            ButtonDefaults.buttonColors(

                                containerColor =
                                    dangerColor,

                                contentColor =
                                    dangerButtonText
                            )
                    ) {

                        Icon(

                            imageVector =
                                Icons.Default.DeleteForever,

                            contentDescription =
                                null
                        )

                        Spacer(
                            modifier =
                                Modifier.size(8.dp)
                        )

                        Text(

                            text =
                                "Continue to Delete",

                            fontWeight =
                                FontWeight.Bold
                        )
                    }
                }
            }
        }

        return
    }


    /*
     * =========================================================
     * STEP 2
     * TYPE DELETE
     * =========================================================
     */

    if (step == 2) {

        Scaffold(

            topBar = {

                DeleteTopBar(

                    title =
                        "Confirm Deletion",

                    onBack = {

                        error = null
                        deleteText = ""
                        step = 1
                    }
                )
            }

        ) { paddingValues ->

            Column(

                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 20.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Spacer(
                    modifier =
                        Modifier.height(36.dp)
                )

                Icon(

                    imageVector =
                        Icons.Default.DeleteForever,

                    contentDescription =
                        "Delete",

                    tint =
                        dangerColor,

                    modifier =
                        Modifier.size(52.dp)
                )

                Spacer(
                    modifier =
                        Modifier.height(18.dp)
                )

                Text(

                    text =
                        "Are you absolutely sure?",

                    style =
                        MaterialTheme.typography.headlineSmall,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        normalText
                )

                Spacer(
                    modifier =
                        Modifier.height(10.dp)
                )

                Text(

                    text =
                        "This will permanently delete all transactions and accounts.",

                    style =
                        MaterialTheme.typography.bodyLarge,

                    color =
                        secondaryText
                )

                Spacer(
                    modifier =
                        Modifier.height(6.dp)
                )

                Text(

                    text =
                        "Categories, subcategories and payment methods will remain available.",

                    style =
                        MaterialTheme.typography.bodyMedium,

                    color =
                        keepIcon
                )

                Spacer(
                    modifier =
                        Modifier.height(8.dp)
                )

                Text(

                    text =
                        "This action cannot be undone.",

                    style =
                        MaterialTheme.typography.bodyMedium,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        dangerColor
                )

                Spacer(
                    modifier =
                        Modifier.height(28.dp)
                )


                /*
                 * TYPE DELETE CARD
                 */

                Card(

                    modifier =
                        Modifier.fillMaxWidth(),

                    colors =
                        CardDefaults.cardColors(
                            containerColor =
                                dangerContainer
                        ),

                    border =
                        BorderStroke(
                            1.dp,
                            dangerColor.copy(alpha = 0.40f)
                        )
                ) {

                    Column(

                        modifier =
                            Modifier.padding(20.dp)
                    ) {

                        Text(

                            text =
                                "Type DELETE to continue",

                            style =
                                MaterialTheme.typography.titleMedium,

                            fontWeight =
                                FontWeight.Bold,

                            color =
                                onDangerContainer
                        )

                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )

                        OutlinedTextField(

                            value =
                                deleteText,

                            onValueChange = {

                                deleteText = it
                                error = null
                            },

                            modifier =
                                Modifier.fillMaxWidth(),

                            singleLine =
                                true,

                            label = {
                                Text("Confirmation")
                            },

                            placeholder = {
                                Text("DELETE")
                            },

                            isError =
                                error != null
                        )

                        if (error != null) {

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            Text(

                                text =
                                    error!!,

                                style =
                                    MaterialTheme.typography.bodySmall,

                                color =
                                    dangerColor
                            )
                        }
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(20.dp)
                )

                Button(

                    onClick = {

                        if (
                            deleteText
                                .trim()
                                .equals(
                                    "DELETE",
                                    ignoreCase = true
                                )
                        ) {

                            error = null
                            pin = ""
                            step = 3

                        } else {

                            error =
                                "Please type DELETE exactly to continue."
                        }
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    enabled =
                        deleteText.isNotBlank(),

                    colors =
                        ButtonDefaults.buttonColors(

                            containerColor =
                                dangerColor,

                            contentColor =
                                dangerButtonText
                        )
                ) {

                    Text(

                        text =
                            "Continue to Security Verification",

                        fontWeight =
                            FontWeight.Bold
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(10.dp)
                )

                OutlinedButton(

                    onClick =
                        onBack,

                    modifier =
                        Modifier.fillMaxWidth()
                ) {

                    Text(
                        text =
                            "Cancel"
                    )
                }
            }
        }

        return
    }


    /*
     * =========================================================
     * STEP 3
     * APP LOCK VERIFICATION
     * =========================================================
     */

    if (step == 3) {

        Scaffold(

            topBar = {

                DeleteTopBar(

                    title =
                        "Verify App Lock",

                    onBack = {

                        error = null
                        pin = ""
                        step = 2
                    }
                )
            }

        ) { paddingValues ->

            Column(

                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 20.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Spacer(
                    modifier =
                        Modifier.height(40.dp)
                )

                Icon(

                    imageVector =
                        Icons.Default.Lock,

                    contentDescription =
                        "App Lock",

                    tint =
                        MaterialTheme.colorScheme.primary,

                    modifier =
                        Modifier.size(52.dp)
                )

                Spacer(
                    modifier =
                        Modifier.height(18.dp)
                )

                Text(

                    text =
                        "Security Verification",

                    style =
                        MaterialTheme.typography.headlineSmall,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        normalText
                )

                Spacer(
                    modifier =
                        Modifier.height(10.dp)
                )

                Text(

                    text =
                        "Enter your App Lock PIN to authorize permanent deletion of your financial records.",

                    style =
                        MaterialTheme.typography.bodyLarge,

                    color =
                        secondaryText
                )

                Spacer(
                    modifier =
                        Modifier.height(28.dp)
                )

                Card(

                    modifier =
                        Modifier.fillMaxWidth(),

                    colors =
                        CardDefaults.cardColors(
                            containerColor =
                                securityBackground
                        )
                ) {

                    Column(

                        modifier =
                            Modifier.padding(20.dp)
                    ) {

                        OutlinedTextField(

                            value =
                                pin,

                            onValueChange = {

                                if (
                                    it.length <= 6 &&
                                    it.all { char ->
                                        char.isDigit()
                                    }
                                ) {

                                    pin = it
                                    error = null
                                }
                            },

                            modifier =
                                Modifier.fillMaxWidth(),

                            label = {
                                Text("App Lock PIN")
                            },

                            placeholder = {
                                Text("Enter PIN")
                            },

                            singleLine =
                                true,

                            keyboardOptions =
                                KeyboardOptions(
                                    keyboardType =
                                        KeyboardType.NumberPassword
                                ),

                            isError =
                                error != null
                        )

                        if (error != null) {

                            Spacer(
                                modifier =
                                    Modifier.height(8.dp)
                            )

                            Text(

                                text =
                                    error!!,

                                style =
                                    MaterialTheme.typography.bodySmall,

                                color =
                                    dangerColor
                            )
                        }
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(20.dp)
                )

                Button(

                    onClick = {

                        if (
                            appLockManager.verifyPin(pin)
                        ) {

                            pin = ""
                            error = null
                            step = 4

                        } else {

                            error =
                                if (
                                    appLockManager.isLockedOut()
                                ) {

                                    "Too many incorrect attempts. Try again later."

                                } else {

                                    "Incorrect App Lock PIN."
                                }
                        }
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    enabled =
                        pin.isNotBlank(),

                    colors =
                        ButtonDefaults.buttonColors(

                            containerColor =
                                dangerColor,

                            contentColor =
                                dangerButtonText
                        )
                ) {

                    Text(

                        text =
                            "Verify & Continue",

                        fontWeight =
                            FontWeight.Bold
                    )
                }
            }
        }

        return
    }


    /*
     * =========================================================
     * STEP 4
     * FINAL DELETE
     * =========================================================
     */

    if (step == 4) {

        Scaffold(

            topBar = {

                DeleteTopBar(

                    title =
                        "Final Confirmation",

                    onBack = {

                        if (!isDeleting) {

                            step = 3
                            error = null
                        }
                    }
                )
            }

        ) { paddingValues ->

            Column(

                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(horizontal = 20.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Spacer(
                    modifier =
                        Modifier.height(40.dp)
                )

                Icon(

                    imageVector =
                        Icons.Default.Warning,

                    contentDescription =
                        "Final warning",

                    tint =
                        dangerColor,

                    modifier =
                        Modifier.size(58.dp)
                )

                Spacer(
                    modifier =
                        Modifier.height(18.dp)
                )

                Text(

                    text =
                        "FINAL WARNING",

                    style =
                        MaterialTheme.typography.headlineSmall,

                    fontWeight =
                        FontWeight.ExtraBold,

                    color =
                        dangerColor
                )

                Spacer(
                    modifier =
                        Modifier.height(12.dp)
                )

                Text(

                    text =
                        "You are about to permanently delete all transactions and accounts from this app.",

                    style =
                        MaterialTheme.typography.bodyLarge,

                    color =
                        normalText
                )

                Spacer(
                    modifier =
                        Modifier.height(10.dp)
                )

                Text(

                    text =
                        "Your default categories, subcategories and payment methods will remain available.",

                    style =
                        MaterialTheme.typography.bodyMedium,

                    color =
                        keepIcon
                )

                Spacer(
                    modifier =
                        Modifier.height(20.dp)
                )

                Card(

                    modifier =
                        Modifier.fillMaxWidth(),

                    colors =
                        CardDefaults.cardColors(
                            containerColor =
                                dangerContainer
                        ),

                    border =
                        BorderStroke(
                            1.dp,
                            dangerColor.copy(alpha = 0.45f)
                        )
                ) {

                    Column(

                        modifier =
                            Modifier.padding(20.dp)
                    ) {

                        Text(

                            text =
                                "What will be deleted",

                            style =
                                MaterialTheme.typography.titleMedium,

                            fontWeight =
                                FontWeight.Bold,

                            color =
                                onDangerContainer
                        )

                        Spacer(
                            modifier =
                                Modifier.height(8.dp)
                        )

                        Text(

                            text =
                                "• All transactions\n• All income and expenses\n• All accounts",

                            style =
                                MaterialTheme.typography.bodyMedium,

                            color =
                                onDangerContainer
                        )

                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )

                        Text(

                            text =
                                "What will remain",

                            style =
                                MaterialTheme.typography.titleMedium,

                            fontWeight =
                                FontWeight.Bold,

                            color =
                                keepIcon
                        )

                        Spacer(
                            modifier =
                                Modifier.height(8.dp)
                        )

                        Text(

                            text =
                                "• Default categories and subcategories\n• Default payment methods\n• App settings",

                            style =
                                MaterialTheme.typography.bodyMedium,

                            color =
                                onDangerContainer
                        )

                        Spacer(
                            modifier =
                                Modifier.height(12.dp)
                        )

                        Text(

                            text =
                                "This action cannot be undone.",

                            style =
                                MaterialTheme.typography.bodyMedium,

                            fontWeight =
                                FontWeight.Bold,

                            color =
                                dangerColor
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.weight(1f)
                )


                /*
                 * =================================================
                 * DELETE BUTTON
                 * =================================================
                 */

                Button(

                    onClick = {

                        if (!isDeleting) {

                            isDeleting = true
                            error = null

                            scope.launch {

                                try {

                                    dataBackupManager.deleteAllData()

                                    onDeleted()

                                } catch (
                                    e: Exception
                                ) {

                                    isDeleting = false

                                    error =
                                        "Unable to delete your financial data. Please try again."
                                }
                            }
                        }
                    },

                    modifier =
                        Modifier.fillMaxWidth(),

                    enabled =
                        !isDeleting,

                    colors =
                        ButtonDefaults.buttonColors(

                            containerColor =
                                dangerColor,

                            contentColor =
                                dangerButtonText
                        )
                ) {

                    Icon(

                        imageVector =
                            Icons.Default.DeleteForever,

                        contentDescription =
                            null
                    )

                    Spacer(
                        modifier =
                            Modifier.size(8.dp)
                    )

                    Text(

                        text =
                            if (isDeleting) {
                                "Deleting..."
                            } else {
                                "YES, DELETE ALL DATA"
                            },

                        fontWeight =
                            FontWeight.Bold
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(10.dp)
                )

                OutlinedButton(

                    onClick =
                        onBack,

                    modifier =
                        Modifier.fillMaxWidth(),

                    enabled =
                        !isDeleting
                ) {

                    Text(
                        text =
                            "Cancel"
                    )
                }

                if (error != null) {

                    Spacer(
                        modifier =
                            Modifier.height(12.dp)
                    )

                    Text(

                        text =
                            error!!,

                        style =
                            MaterialTheme.typography.bodyMedium,

                        color =
                            dangerColor
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(24.dp)
                )
            }
        }
    }
}


/*
 * =========================================================
 * DELETE TOP BAR
 * =========================================================
 */

@Composable
private fun DeleteTopBar(
    title: String,
    onBack: () -> Unit
) {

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
            onClick = onBack
        ) {

            Text(
                text =
                    "← Back",

                color =
                    MaterialTheme.colorScheme.primary
            )
        }

        Spacer(
            modifier =
                Modifier.size(4.dp)
        )

        Text(

            text =
                title,

            style =
                MaterialTheme.typography.titleLarge,

            fontWeight =
                FontWeight.Bold,

            color =
                MaterialTheme.colorScheme.onSurface
        )
    }
}


/*
 * =========================================================
 * DELETE ITEM
 * =========================================================
 */

@Composable
private fun DeleteItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    dangerColor: Color,
    background: Color,
    titleColor: Color,
    subtitleColor: Color
) {

    Card(

        modifier =
            Modifier.fillMaxWidth(),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    background
            ),

        border =
            BorderStroke(
                1.dp,
                dangerColor.copy(alpha = 0.35f)
            )
    ) {

        Row(

            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Icon(

                imageVector =
                    icon,

                contentDescription =
                    null,

                tint =
                    dangerColor,

                modifier =
                    Modifier.size(30.dp)
            )

            Spacer(
                modifier =
                    Modifier.size(14.dp)
            )

            Column(
                modifier =
                    Modifier.weight(1f)
            ) {

                Text(

                    text =
                        title,

                    style =
                        MaterialTheme.typography.bodyLarge,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        titleColor
                )

                Spacer(
                    modifier =
                        Modifier.height(3.dp)
                )

                Text(

                    text =
                        subtitle,

                    style =
                        MaterialTheme.typography.bodySmall,

                    color =
                        subtitleColor
                )
            }
        }
    }
}


/*
 * =========================================================
 * KEEP ITEM
 * =========================================================
 */

@Composable
private fun KeepItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    background: Color,
    iconColor: Color,
    titleColor: Color,
    subtitleColor: Color
) {

    Card(

        modifier =
            Modifier.fillMaxWidth(),

        colors =
            CardDefaults.cardColors(
                containerColor =
                    background
            )
    ) {

        Row(

            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(16.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Icon(

                imageVector =
                    icon,

                contentDescription =
                    null,

                tint =
                    iconColor,

                modifier =
                    Modifier.size(28.dp)
            )

            Spacer(
                modifier =
                    Modifier.size(14.dp)
            )

            Column(
                modifier =
                    Modifier.weight(1f)
            ) {

                Text(

                    text =
                        title,

                    style =
                        MaterialTheme.typography.bodyLarge,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        titleColor
                )

                Spacer(
                    modifier =
                        Modifier.height(3.dp)
                )

                Text(

                    text =
                        subtitle,

                    style =
                        MaterialTheme.typography.bodySmall,

                    color =
                        subtitleColor
                )
            }
        }
    }
}
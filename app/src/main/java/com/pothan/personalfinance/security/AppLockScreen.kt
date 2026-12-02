package com.pothan.personalfinance.presentation.security

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.fragment.app.FragmentActivity
import androidx.core.content.ContextCompat
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import kotlinx.coroutines.delay
import com.pothan.personalfinance.security.AppLockManager
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.width


/*
 * =========================================================
 * APP LOCK UNLOCK SCREEN
 * =========================================================
 */

@Composable
private fun AppLockUnlockScreen(
    appLockManager: AppLockManager,
    onUnlocked: () -> Unit
) {

    val context =
        LocalContext.current

    var pin by remember {
        mutableStateOf("")
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var remainingSeconds by remember {
        mutableStateOf(
            appLockManager
                .getRemainingLockoutSeconds()
        )
    }

    var showForgotPinDialog by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(remainingSeconds) {

        if (remainingSeconds > 0) {

            kotlinx.coroutines.delay(1000L)

            remainingSeconds =
                appLockManager
                    .getRemainingLockoutSeconds()
        }
    }

    val biometricAvailable =
        BiometricManager
            .from(context)
            .canAuthenticate(
                BiometricManager.Authenticators.BIOMETRIC_STRONG
            ) ==
                BiometricManager.BIOMETRIC_SUCCESS

    fun authenticateWithBiometric() {

        if (
            !biometricAvailable ||
            !appLockManager.isBiometricEnabled()
        ) {
            return
        }

        val activity =
            context as? FragmentActivity
                ?: return

        val executor =
            ContextCompat.getMainExecutor(
                activity
            )

        val prompt =
            BiometricPrompt(
                activity,
                executor,
                object : BiometricPrompt.AuthenticationCallback() {

                    override fun onAuthenticationSucceeded(
                        result: BiometricPrompt.AuthenticationResult
                    ) {
                        super.onAuthenticationSucceeded(
                            result
                        )

                        errorMessage = null
                        onUnlocked()
                    }

                    override fun onAuthenticationError(
                        errorCode: Int,
                        errString: CharSequence
                    ) {
                        super.onAuthenticationError(
                            errorCode,
                            errString
                        )

                        errorMessage =
                            errString.toString()
                    }
                }
            )

        val promptInfo =
            BiometricPrompt.PromptInfo.Builder()
                .setTitle(
                    "Unlock Personal Finance"
                )
                .setSubtitle(
                    "Use biometric authentication to continue"
                )
                .setNegativeButtonText(
                    "Use PIN"
                )
                .build()

        prompt.authenticate(
            promptInfo
        )
    }

    LaunchedEffect(Unit) {

        if (
            biometricAvailable &&
            appLockManager.isBiometricEnabled()
        ) {
            authenticateWithBiometric()
        }
    }

    if (showForgotPinDialog) {

        ForgotPinDialog(
            appLockManager = appLockManager,
            onDismiss = {
                showForgotPinDialog = false
            },
            onPinReset = {
                showForgotPinDialog = false
                onUnlocked()
            }
        )

        return
    }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(24.dp),
        verticalArrangement =
            Arrangement.Center,
        horizontalAlignment =
            Alignment.CenterHorizontally
    ) {

        Icon(
            imageVector =
                Icons.Default.Lock,
            contentDescription = null,
            tint =
                MaterialTheme
                    .colorScheme
                    .primary
        )

        Spacer(
            modifier =
                Modifier.height(16.dp)
        )

        Text(
            text = "App Locked",
            style =
                MaterialTheme
                    .typography
                    .headlineMedium,
            fontWeight =
                androidx.compose.ui.text.font.FontWeight.Bold
        )

        Spacer(
            modifier =
                Modifier.height(8.dp)
        )

        Text(
            text = "Enter your PIN to continue.",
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
                Modifier.height(20.dp)
        )

        PinField(
            value = pin,
            label = "PIN",
            onValueChange = {
                pin = it
                errorMessage = null
            }
        )

        Spacer(
            modifier =
                Modifier.height(12.dp)
        )

        Button(
            modifier =
                Modifier.fillMaxWidth(),
            enabled =
                pin.length in 4..6 &&
                        remainingSeconds == 0L,
            onClick = {

                if (
                    appLockManager
                        .verifyPin(pin)
                ) {

                    pin = ""
                    errorMessage = null
                    onUnlocked()

                } else {

                    remainingSeconds =
                        appLockManager
                            .getRemainingLockoutSeconds()

                    errorMessage =
                        if (remainingSeconds > 0) {
                            "Too many failed attempts. Try again in $remainingSeconds seconds."
                        } else {
                            "Incorrect PIN."
                        }
                }
            }
        ) {
            Text("Unlock")
        }

        if (
            biometricAvailable &&
            appLockManager.isBiometricEnabled()
        ) {

            Spacer(
                modifier =
                    Modifier.height(8.dp)
            )

            OutlinedButton(
                modifier =
                    Modifier.fillMaxWidth(),
                onClick =
                    ::authenticateWithBiometric
            ) {

                Icon(
                    imageVector =
                        Icons.Default.Fingerprint,
                    contentDescription = null
                )

                Spacer(
                    modifier =
                        Modifier.width(8.dp)
                )

                Text("Use biometrics")
            }
        }

        TextButton(
            onClick = {
                showForgotPinDialog = true
            }
        ) {
            Text("Forgot PIN?")
        }

        errorMessage?.let { message ->

            Text(
                text = message,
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
}

private val recoveryQuestions =
    listOf(
        "What was the name of your first school?",
        "What was your childhood nickname?",
        "What was the name of your first pet?",
        "What was your favorite childhood game?",
        "What was your favorite cartoon as a child?",
        "What was the name of your favorite teacher?",
        "What was the first city you traveled to?",
        "What was your favorite movie as a child?"
    )


@Composable
fun AppLockScreen(

    appLockManager:
    AppLockManager,

    onBack:
        () -> Unit,

    unlockMode:
    Boolean = false,

    onUnlocked:
        () -> Unit = {},

    onAppLockEnabled:
        () -> Unit = {}
) {

    if (unlockMode) {

        AppLockUnlockScreen(
            appLockManager = appLockManager,
            onUnlocked = onUnlocked
        )

        return
    }

    var enabled by remember {
        mutableStateOf(
            appLockManager.isAppLockEnabled()
        )
    }

    var showSetupDialog by remember {
        mutableStateOf(false)
    }

    var showChangePinDialog by remember {
        mutableStateOf(false)
    }

    var showForgotPinDialog by remember {
        mutableStateOf(false)
    }

    var showDisableDialog by remember {
        mutableStateOf(false)
    }


    Column(

        modifier =
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(
                    rememberScrollState()
                )
                .padding(
                    horizontal = 20.dp,
                    vertical = 16.dp
                ),

        verticalArrangement =
            Arrangement.spacedBy(
                16.dp
            )
    ) {

        /*
         * =====================================================
         * TOP BAR
         * =====================================================
         */

        Row(

            modifier =
                Modifier.fillMaxWidth(),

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
                    "App Lock",

                style =
                    MaterialTheme
                        .typography
                        .headlineSmall,

                modifier =
                    Modifier.padding(
                        start = 8.dp
                    )
            )
        }


        /*
         * =====================================================
         * HEADER CARD
         * =====================================================
         */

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
                            16.dp
                        ),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Icon(

                    imageVector =
                        Icons.Default.Lock,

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

                Column {

                    Text(

                        text =
                            if (enabled)
                                "App Lock is enabled"
                            else
                                "App Lock is disabled",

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
                            "Protect your financial data with a PIN.",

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
         * =====================================================
         * ENABLE / DISABLE
         * =====================================================
         */

        Card(

            modifier =
                Modifier.fillMaxWidth()
        ) {

            Row(

                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            16.dp
                        ),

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
                            "App Lock",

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
                            if (enabled)
                                "Your app is protected."
                            else
                                "Require a PIN when opening the app.",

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

                Switch(

                    checked =
                        enabled,

                    onCheckedChange = { value ->

                        if (value) {

                            showSetupDialog =
                                true

                        } else {

                            showDisableDialog =
                                true
                        }
                    }
                )
            }
        }


        /*
         * =====================================================
         * ENABLED OPTIONS
         * =====================================================
         */

        if (enabled) {

            Card(

                modifier =
                    Modifier.fillMaxWidth()
            ) {

                Row(

                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                16.dp
                            ),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Column(
                        modifier =
                            Modifier.weight(1f)
                    ) {

                        Text(
                            text =
                                "Biometric unlock",
                            style =
                                MaterialTheme
                                    .typography
                                    .titleMedium
                        )

                        Spacer(
                            modifier =
                                Modifier.height(4.dp)
                        )

                        Text(
                            text =
                                "Use fingerprint or face unlock when available.",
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

                    Switch(
                        checked =
                            appLockManager
                                .isBiometricEnabled(),
                        onCheckedChange = { value ->
                            appLockManager
                                .setBiometricEnabled(value)
                        }
                    )
                }
            }

            Card(

                modifier =
                    Modifier.fillMaxWidth()
            ) {

                Column(

                    modifier =
                        Modifier.padding(
                            16.dp
                        ),

                    verticalArrangement =
                        Arrangement.spacedBy(
                            10.dp
                        )
                ) {

                    Text(

                        text =
                            "Security options",

                        style =
                            MaterialTheme
                                .typography
                                .titleMedium
                    )


                    OutlinedButton(

                        modifier =
                            Modifier.fillMaxWidth(),

                        onClick = {

                            showChangePinDialog =
                                true
                        }
                    ) {

                        Text(
                            text =
                                "Change PIN"
                        )
                    }


                    OutlinedButton(

                        modifier =
                            Modifier.fillMaxWidth(),

                        onClick = {

                            showForgotPinDialog =
                                true
                        }
                    ) {

                        Text(
                            text =
                                "Forgot PIN"
                        )
                    }
                }
            }
        }


        /*
         * =====================================================
         * SECURITY INFORMATION
         * =====================================================
         */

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

            Column(

                modifier =
                    Modifier.padding(
                        16.dp
                    ),

                verticalArrangement =
                    Arrangement.spacedBy(
                        6.dp
                    )
            ) {

                Text(

                    text =
                        "Security",

                    style =
                        MaterialTheme
                            .typography
                            .titleMedium
                )

                Text(

                    text =
                        "Your PIN and recovery answer are protected locally and are not stored as plain text.",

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
     * =====================================================
     * SETUP DIALOG
     * =====================================================
     */

    if (showSetupDialog) {

        AppLockSetupDialog(

            onDismiss = {

                showSetupDialog =
                    false
            },

            onSuccess = {

                enabled =
                    true

                showSetupDialog =
                    false

                onAppLockEnabled()
            },

            appLockManager =
                appLockManager
        )
    }


    /*
     * =====================================================
     * CHANGE PIN
     * =====================================================
     */

    if (showChangePinDialog) {

        ChangePinDialog(

            appLockManager =
                appLockManager,

            onDismiss = {

                showChangePinDialog =
                    false
            }
        )
    }


    /*
     * =====================================================
     * FORGOT PIN
     * =====================================================
     */

    if (showForgotPinDialog) {

        ForgotPinDialog(

            appLockManager =
                appLockManager,

            onDismiss = {

                showForgotPinDialog =
                    false
            }
        )
    }


    /*
     * =====================================================
     * DISABLE CONFIRMATION
     * =====================================================
     */

    if (showDisableDialog) {

        DisableAppLockDialog(

            appLockManager =
                appLockManager,

            onDismiss = {

                showDisableDialog =
                    false
            },

            onDisabled = {

                enabled =
                    false

                showDisableDialog =
                    false
            }
        )
    }
}


/*
 * =========================================================
 * SETUP DIALOG
 * =========================================================
 */

@Composable
private fun AppLockSetupDialog(
    appLockManager: AppLockManager,
    onDismiss: () -> Unit,
    onSuccess: () -> Unit
) {

    var step by remember {
        mutableStateOf(1)
    }

    var pin by remember {
        mutableStateOf("")
    }

    var confirmPin by remember {
        mutableStateOf("")
    }

    var selectedQuestion by remember {
        mutableStateOf<String?>(null)
    }

    var answer by remember {
        mutableStateOf("")
    }

    var questionExpanded by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }


    AlertDialog(

        onDismissRequest =
            onDismiss,

        title = {

            Text(
                text =
                    when (step) {
                        1 -> "Create PIN"
                        2 -> "Confirm PIN"
                        else -> "Recovery Question"
                    }
            )
        },

        text = {

            Column(

                verticalArrangement =
                    Arrangement.spacedBy(
                        10.dp
                    )
            ) {

                if (step == 1) {

                    Text(
                        text =
                            "Create a 4–6 digit PIN."
                    )

                    OutlinedTextField(

                        value =
                            pin,

                        onValueChange = { value ->

                            if (
                                value.length <= 6 &&
                                value.all {
                                    it.isDigit()
                                }
                            ) {

                                pin =
                                    value

                                errorMessage =
                                    null
                            }
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

                        singleLine =
                            true,

                        keyboardOptions =
                            KeyboardOptions(
                                keyboardType =
                                    KeyboardType.NumberPassword
                            ),

                        visualTransformation =
                            PasswordVisualTransformation(),

                        label = {

                            Text(
                                text =
                                    "PIN"
                            )
                        }
                    )

                } else if (step == 2) {

                    Text(
                        text =
                            "Enter the same PIN again."
                    )

                    OutlinedTextField(

                        value =
                            confirmPin,

                        onValueChange = { value ->

                            if (
                                value.length <= 6 &&
                                value.all {
                                    it.isDigit()
                                }
                            ) {

                                confirmPin =
                                    value

                                errorMessage =
                                    null
                            }
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

                        singleLine =
                            true,

                        keyboardOptions =
                            KeyboardOptions(
                                keyboardType =
                                    KeyboardType.NumberPassword
                            ),

                        visualTransformation =
                            PasswordVisualTransformation(),

                        label = {

                            Text(
                                text =
                                    "Confirm PIN"
                            )
                        }
                    )

                } else {

                    Text(
                        text =
                            "Choose one question that you can remember later."
                    )


                    /*
                     * QUESTION SELECTOR
                     */

                    OutlinedButton(

                        modifier =
                            Modifier.fillMaxWidth(),

                        onClick = {

                            questionExpanded =
                                true
                        }
                    ) {

                        Text(

                            text =
                                selectedQuestion
                                    ?: "Select recovery question"
                        )
                    }


                    DropdownMenu(

                        expanded =
                            questionExpanded,

                        onDismissRequest = {

                            questionExpanded =
                                false
                        }
                    ) {

                        recoveryQuestions
                            .forEach { question ->

                                DropdownMenuItem(

                                    text = {

                                        Text(
                                            text =
                                                question
                                        )
                                    },

                                    onClick = {

                                        selectedQuestion =
                                            question

                                        questionExpanded =
                                            false

                                        errorMessage =
                                            null
                                    }
                                )
                            }
                    }


                    OutlinedTextField(

                        value =
                            answer,

                        onValueChange = { value ->

                            answer =
                                value

                            errorMessage =
                                null
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

                        singleLine =
                            true,

                        label = {

                            Text(
                                text =
                                    "Your answer"
                            )
                        }
                    )
                }


                errorMessage?.let { message ->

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
        },

        confirmButton = {

            TextButton(

                onClick = {

                    when (step) {

                        1 -> {

                            when {

                                pin.length < 4 -> {

                                    errorMessage =
                                        "PIN must contain at least 4 digits."
                                }

                                else -> {

                                    step =
                                        2

                                    errorMessage =
                                        null
                                }
                            }
                        }


                        2 -> {

                            if (
                                pin !=
                                confirmPin
                            ) {

                                errorMessage =
                                    "PINs do not match."

                            } else {

                                step =
                                    3

                                errorMessage =
                                    null
                            }
                        }


                        3 -> {

                            when {

                                selectedQuestion == null -> {

                                    errorMessage =
                                        "Please select a recovery question."
                                }

                                answer
                                    .trim()
                                    .isEmpty() -> {

                                    errorMessage =
                                        "Please enter your recovery answer."
                                }

                                else -> {

                                    appLockManager
                                        .enableAppLock(

                                            pin =
                                                pin,

                                            recoveryQuestion =
                                                selectedQuestion!!,

                                            recoveryAnswer =
                                                answer
                                        )

                                    onSuccess()
                                }
                            }
                        }
                    }
                }
            ) {

                Text(

                    text =
                        when (step) {
                            1 -> "Next"
                            2 -> "Next"
                            else -> "Enable"
                        }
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


/*
 * =========================================================
 * CHANGE PIN DIALOG
 * =========================================================
 */

@Composable
private fun ChangePinDialog(
    appLockManager: AppLockManager,
    onDismiss: () -> Unit
) {

    var currentPin by remember {
        mutableStateOf("")
    }

    var newPin by remember {
        mutableStateOf("")
    }

    var confirmPin by remember {
        mutableStateOf("")
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }


    AlertDialog(

        onDismissRequest =
            onDismiss,

        title = {

            Text(
                text =
                    "Change PIN"
            )
        },

        text = {

            Column(

                verticalArrangement =
                    Arrangement.spacedBy(
                        8.dp
                    )
            ) {

                PinField(
                    value =
                        currentPin,

                    label =
                        "Current PIN",

                    onValueChange = {

                        currentPin =
                            it

                        error =
                            null
                    }
                )

                PinField(
                    value =
                        newPin,

                    label =
                        "New PIN",

                    onValueChange = {

                        newPin =
                            it

                        error =
                            null
                    }
                )

                PinField(
                    value =
                        confirmPin,

                    label =
                        "Confirm new PIN",

                    onValueChange = {

                        confirmPin =
                            it

                        error =
                            null
                    }
                )

                error?.let {

                    Text(

                        text =
                            it,

                        color =
                            MaterialTheme
                                .colorScheme
                                .error
                    )
                }
            }
        },

        confirmButton = {

            TextButton(

                onClick = {

                    when {

                        newPin.length < 4 -> {

                            error =
                                "New PIN must contain at least 4 digits."
                        }

                        newPin != confirmPin -> {

                            error =
                                "New PINs do not match."
                        }

                        !appLockManager.changePin(
                            currentPin,
                            newPin
                        ) -> {

                            error =
                                if (
                                    appLockManager.isLockedOut()
                                ) {
                                    "Too many attempts. Try again later."
                                } else {
                                    "Current PIN is incorrect."
                                }
                        }

                        else -> {

                            onDismiss()
                        }
                    }
                }
            ) {

                Text(
                    text =
                        "Save"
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


/*
 * =========================================================
 * FORGOT PIN DIALOG
 * =========================================================
 */

@Composable
private fun ForgotPinDialog(
    appLockManager: AppLockManager,
    onDismiss: () -> Unit,
    onPinReset: () -> Unit = {}
) {

    var answer by remember {
        mutableStateOf("")
    }

    var newPin by remember {
        mutableStateOf("")
    }

    var confirmPin by remember {
        mutableStateOf("")
    }

    var step by remember {
        mutableStateOf(1)
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }


    val question =
        appLockManager
            .getRecoveryQuestion()


    AlertDialog(

        onDismissRequest =
            onDismiss,

        title = {

            Text(

                text =
                    if (step == 1)
                        "Forgot PIN?"
                    else
                        "Create New PIN"
            )
        },

        text = {

            Column(

                verticalArrangement =
                    Arrangement.spacedBy(
                        8.dp
                    )
            ) {

                if (step == 1) {

                    Text(

                        text =
                            question
                                ?: "No recovery question is configured."
                    )

                    OutlinedTextField(

                        value =
                            answer,

                        onValueChange = {

                            answer =
                                it

                            error =
                                null
                        },

                        modifier =
                            Modifier.fillMaxWidth(),

                        singleLine =
                            true,

                        label = {

                            Text(
                                text =
                                    "Answer"
                            )
                        }
                    )

                } else {

                    PinField(
                        value =
                            newPin,

                        label =
                            "New PIN",

                        onValueChange = {

                            newPin =
                                it

                            error =
                                null
                        }
                    )

                    PinField(
                        value =
                            confirmPin,

                        label =
                            "Confirm PIN",

                        onValueChange = {

                            confirmPin =
                                it

                            error =
                                null
                        }
                    )
                }


                error?.let {

                    Text(

                        text =
                            it,

                        color =
                            MaterialTheme
                                .colorScheme
                                .error
                    )
                }
            }
        },

        confirmButton = {

            TextButton(

                onClick = {

                    if (step == 1) {

                        if (
                            question == null
                        ) {

                            error =
                                "Recovery information is not available."

                        } else if (
                            answer
                                .trim()
                                .isEmpty()
                        ) {

                            error =
                                "Please enter your answer."

                        } else if (
                            !appLockManager
                                .verifyRecoveryAnswer(
                                    answer
                                )
                        ) {

                            error =
                                "Incorrect recovery answer."

                        } else {

                            step =
                                2

                            error =
                                null
                        }

                    } else {

                        when {

                            newPin.length < 4 -> {

                                error =
                                    "PIN must contain at least 4 digits."
                            }

                            newPin != confirmPin -> {

                                error =
                                    "PINs do not match."
                            }

                            else -> {

                                appLockManager
                                    .resetPin(
                                        newPin
                                    )

                                onPinReset()
                                onDismiss()
                            }
                        }
                    }
                }
            ) {

                Text(

                    text =
                        if (step == 1)
                            "Verify"
                        else
                            "Reset PIN"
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


/*
 * =========================================================
 * DISABLE APP LOCK
 * =========================================================
 */

@Composable
private fun DisableAppLockDialog(
    appLockManager: AppLockManager,
    onDismiss: () -> Unit,
    onDisabled: () -> Unit
) {

    var pin by remember {
        mutableStateOf("")
    }

    var error by remember {
        mutableStateOf<String?>(null)
    }


    AlertDialog(

        onDismissRequest =
            onDismiss,

        title = {

            Text(
                text =
                    "Disable App Lock"
            )
        },

        text = {

            Column {

                Text(
                    text =
                        "Enter your current PIN to disable App Lock."
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            10.dp
                        )
                )

                PinField(

                    value =
                        pin,

                    label =
                        "Current PIN",

                    onValueChange = {

                        pin =
                            it

                        error =
                            null
                    }
                )

                error?.let {

                    Spacer(
                        modifier =
                            Modifier.height(
                                6.dp
                            )
                    )

                    Text(

                        text =
                            it,

                        color =
                            MaterialTheme
                                .colorScheme
                                .error
                    )
                }
            }
        },

        confirmButton = {

            TextButton(

                onClick = {

                    if (
                        appLockManager
                            .verifyPin(
                                pin
                            )
                    ) {

                        appLockManager
                            .disableAppLock()

                        onDisabled()

                    } else {

                        error =
                            if (
                                appLockManager.isLockedOut()
                            ) {

                                "Too many attempts. Try again later."

                            } else {

                                "Incorrect PIN."
                            }
                    }
                }
            ) {

                Text(
                    text =
                        "Disable"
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


/*
 * =========================================================
 * PIN FIELD
 * =========================================================
 */

@Composable
private fun PinField(
    value: String,
    label: String,
    onValueChange: (String) -> Unit
) {

    OutlinedTextField(

        value =
            value,

        onValueChange = { newValue ->

            if (
                newValue.length <= 6 &&
                newValue.all {
                    it.isDigit()
                }
            ) {

                onValueChange(
                    newValue
                )
            }
        },

        modifier =
            Modifier.fillMaxWidth(),

        singleLine =
            true,

        keyboardOptions =
            KeyboardOptions(
                keyboardType =
                    KeyboardType.NumberPassword
            ),

        visualTransformation =
            PasswordVisualTransformation(),

        label = {

            Text(
                text =
                    label
            )
        }
    )
}
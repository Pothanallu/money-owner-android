package com.pothan.personalfinance.presentation.settings

import android.app.Activity
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.os.StatFs
import android.widget.Toast

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Warning

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue

import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

import com.pothan.personalfinance.data.local.BackupSchedule
import com.pothan.personalfinance.data.local.BackupScheduleStore
import com.pothan.personalfinance.data.local.DataBackupManager
import com.pothan.personalfinance.data.local.RegionalSettingsStore
import com.pothan.personalfinance.data.remote.GoogleAccountManager
import com.pothan.personalfinance.data.remote.GoogleDriveBackupScheduler
import com.pothan.personalfinance.data.remote.GoogleDriveManager

import kotlinx.coroutines.launch

import java.io.File
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackupSyncScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val dataBackupManager = remember {
        DataBackupManager(context)
    }

    val googleAccountManager = remember {
        GoogleAccountManager(context)
    }

    val googleDriveManager = remember {
        GoogleDriveManager(context)
    }

    val backupScheduleStore = remember {
        BackupScheduleStore(context)
    }

    val regionalSettingsStore = remember {
        RegionalSettingsStore(context)
    }

    val connectivityManager = remember {
        context.getSystemService(
            ConnectivityManager::class.java
        )
    }

    var signedInEmail by remember {
        mutableStateOf<String?>(null)
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    var loadingMessage by remember {
        mutableStateOf("")
    }

    var showBackupInfo by remember {
        mutableStateOf(false)
    }

    var showDisconnectWarning by remember {
        mutableStateOf(false)
    }

    var selectedBackupSchedule by remember {
        mutableStateOf(
            backupScheduleStore.getSchedule()
        )
    }

    var isInternetAvailable by remember {
        mutableStateOf(false)
    }

    var isScheduleMenuExpanded by remember {
        mutableStateOf(false)
    }

    var driveBackupFileName by remember {
        mutableStateOf("No cloud backup found")
    }

    var driveBackupModifiedTime by remember {
        mutableStateOf("Not available")
    }

    var driveBackupSize by remember {
        mutableStateOf("Not available")
    }

    var isRefreshingDriveInfo by remember {
        mutableStateOf(false)
    }

    var databaseSize by remember {
        mutableStateOf(0L)
    }

    var availablePhoneStorage by remember {
        mutableStateOf(0L)
    }

    var databaseAvailable by remember {
        mutableStateOf(false)
    }

    val isSignedIn = signedInEmail != null


    fun showMessage(
        message: String
    ) {
        Toast.makeText(
            context,
            message,
            Toast.LENGTH_LONG
        ).show()
    }


    fun getErrorMessage(
        exception: Exception,
        fallback: String
    ): String {
        return exception.message
            ?.takeIf {
                it.isNotBlank()
            }
            ?: fallback
    }


    /*
     * Formats file size.
     *
     * Used for:
     * - Google Drive backup size
     * - Local database size
     * - Available phone storage
     */
    fun formatFileSize(
        size: Long?
    ): String {

        if (size == null || size <= 0L) {
            return "Not available"
        }

        return when {

            size < 1024L -> {
                "$size B"
            }

            size < 1024L * 1024L -> {
                String.format(
                    Locale.getDefault(),
                    "%.1f KB",
                    size / 1024.0
                )
            }

            size < 1024L * 1024L * 1024L -> {
                String.format(
                    Locale.getDefault(),
                    "%.1f MB",
                    size / (1024.0 * 1024.0)
                )
            }

            else -> {
                String.format(
                    Locale.getDefault(),
                    "%.1f GB",
                    size / (1024.0 * 1024.0 * 1024.0)
                )
            }
        }
    }


    /*
     * Formats Google Drive's modified timestamp
     * according to the application's Regional Settings.
     *
     * Applies:
     * - Selected date format
     * - Selected time format
     * - Selected timezone
     * - Selected country locale
     */
    fun formatDriveModifiedTime(
        modifiedTime: String?
    ): String {

        if (modifiedTime.isNullOrBlank()) {
            return "Not available"
        }

        return try {

            val settings =
                regionalSettingsStore.getSettings()

            val instant =
                Instant.parse(
                    modifiedTime
                )

            val zoneId =
                runCatching {
                    ZoneId.of(
                        settings.timeZone
                    )
                }.getOrDefault(
                    ZoneId.systemDefault()
                )

            val locale =
                when (settings.country) {

                    "India" ->
                        Locale("en", "IN")

                    "United States" ->
                        Locale.US

                    "United Kingdom" ->
                        Locale.UK

                    "United Arab Emirates" ->
                        Locale("en", "AE")

                    "Singapore" ->
                        Locale("en", "SG")

                    "Australia" ->
                        Locale("en", "AU")

                    "Canada" ->
                        Locale("en", "CA")

                    "Germany" ->
                        Locale.GERMANY

                    "Japan" ->
                        Locale.JAPAN

                    else ->
                        Locale.getDefault()
                }

            val datePattern =
                when (settings.dateFormat) {

                    "17 Sep 2026" ->
                        "dd MMM yyyy"

                    "17/09/2026" ->
                        "dd/MM/yyyy"

                    "09/17/2026" ->
                        "MM/dd/yyyy"

                    "2026-09-17" ->
                        "yyyy-MM-dd"

                    else ->
                        "dd MMM yyyy"
                }

            val timePattern =
                if (
                    settings.timeFormat == "24-hour"
                ) {
                    "HH:mm"
                } else {
                    "hh:mm a"
                }

            val formatter =
                DateTimeFormatter.ofPattern(
                    "$datePattern, $timePattern",
                    locale
                )

            instant
                .atZone(zoneId)
                .format(formatter)

        } catch (
            exception: Exception
        ) {

            "Not available"
        }
    }


    fun resetDriveInfo() {

        driveBackupFileName =
            "No cloud backup found"

        driveBackupModifiedTime =
            "Not available"

        driveBackupSize =
            "Not available"
    }


    /*
     * Loads the latest Google Drive backup information.
     */
    fun loadGoogleDriveBackupInfo(
        showLoading: Boolean = false
    ) {

        if (!isSignedIn) {
            resetDriveInfo()
            return
        }

        scope.launch {

            if (showLoading) {
                isRefreshingDriveInfo = true
            }

            try {

                val backupInfo =
                    googleDriveManager
                        .getBackupFileInfo()

                if (backupInfo != null) {

                    driveBackupFileName =
                        backupInfo.fileName

                    driveBackupModifiedTime =
                        formatDriveModifiedTime(
                            backupInfo.modifiedTime
                        )

                    driveBackupSize =
                        formatFileSize(
                            backupInfo.fileSize
                        )

                } else {

                    resetDriveInfo()
                }

            } catch (
                exception: Exception
            ) {

                driveBackupFileName =
                    "Unable to read cloud backup"

                driveBackupModifiedTime =
                    "Not available"

                driveBackupSize =
                    "Not available"

                if (showLoading) {

                    showMessage(
                        getErrorMessage(
                            exception,
                            "Unable to load Google Drive backup information."
                        )
                    )
                }

            } finally {

                isRefreshingDriveInfo =
                    false
            }
        }
    }


    /*
     * Refreshes local database and phone storage information.
     */
    fun refreshPhoneStorageInfo() {

        try {

            val databasePath =
                context.getDatabasePath(
                    "money_owner_database.db"
                )

            val walPath =
                File(
                    databasePath.path + "-wal"
                )

            val shmPath =
                File(
                    databasePath.path + "-shm"
                )

            databaseAvailable =
                databasePath.exists()

            /*
             * Include the main database,
             * WAL and SHM files.
             */
            databaseSize =
                if (databaseAvailable) {

                    databasePath.length() +
                            (
                                    if (
                                        walPath.exists()
                                    ) {
                                        walPath.length()
                                    } else {
                                        0L
                                    }
                                    ) +
                            (
                                    if (
                                        shmPath.exists()
                                    ) {
                                        shmPath.length()
                                    } else {
                                        0L
                                    }
                                    )

                } else {

                    0L
                }

            val statFs =
                StatFs(
                    context.filesDir.absolutePath
                )

            availablePhoneStorage =
                statFs.availableBytes

        } catch (
            exception: Exception
        ) {

            databaseAvailable = false
            databaseSize = 0L
            availablePhoneStorage = 0L
        }
    }


    /*
     * Checks whether the current network actually
     * has validated internet access.
     */
    fun checkInternetAvailability(): Boolean {

        val activeNetwork =
            connectivityManager.activeNetwork
                ?: return false

        val capabilities =
            connectivityManager.getNetworkCapabilities(
                activeNetwork
            )
                ?: return false

        return capabilities.hasCapability(
            NetworkCapabilities.NET_CAPABILITY_INTERNET
        ) &&
                capabilities.hasCapability(
                    NetworkCapabilities.NET_CAPABILITY_VALIDATED
                )
    }


    /*
     * Initial screen loading.
     */
    LaunchedEffect(Unit) {

        signedInEmail =
            googleAccountManager.getSignedInEmail()

        isInternetAvailable =
            checkInternetAvailability()

        refreshPhoneStorageInfo()
    }


    /*
     * Load Google Drive information when
     * Google account connection state changes.
     */
    LaunchedEffect(signedInEmail) {

        if (signedInEmail != null) {

            if (isInternetAvailable) {

                loadGoogleDriveBackupInfo()

            } else {

                /*
                 * Do not attempt a cloud request
                 * when the device is offline.
                 */
                driveBackupFileName =
                    "Cloud backup unavailable offline"

                driveBackupModifiedTime =
                    "Not available"

                driveBackupSize =
                    "Not available"
            }

        } else {

            resetDriveInfo()
        }
    }


    /*
     * Monitor internet connectivity while
     * Backup & Sync screen is open.
     *
     * When internet becomes available:
     * - update connectivity state
     * - automatically reload Google Drive information
     *
     * When internet is lost:
     * - update connectivity state
     * - do not destroy already-loaded cloud information
     */
    DisposableEffect(
        connectivityManager
    ) {

        val networkCallback =
            object :
                ConnectivityManager.NetworkCallback() {

                override fun onAvailable(
                    network: Network
                ) {

                    scope.launch {

                        isInternetAvailable =
                            true
                    }
                }

                override fun onLost(
                    network: Network
                ) {

                    scope.launch {

                        isInternetAvailable =
                            checkInternetAvailability()
                    }
                }
            }

        /*
         * Get the current state before
         * registering the callback.
         */
        isInternetAvailable =
            checkInternetAvailability()

        connectivityManager
            .registerDefaultNetworkCallback(
                networkCallback
            )

        onDispose {

            runCatching {

                connectivityManager
                    .unregisterNetworkCallback(
                        networkCallback
                    )
            }
        }
    }


    /*
     * When internet becomes available again,
     * automatically refresh Google Drive.
     */
    LaunchedEffect(
        isInternetAvailable,
        signedInEmail
    ) {

        if (
            isInternetAvailable &&
            signedInEmail != null
        ) {

            loadGoogleDriveBackupInfo()
        }
    }


    /*
     * Google Sign-In launcher.
     */
    val googleSignInLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts
                    .StartActivityForResult()
        ) { result ->

            if (
                result.resultCode !=
                Activity.RESULT_OK
            ) {

                showMessage(
                    "Google sign-in cancelled."
                )

                return@rememberLauncherForActivityResult
            }

            val data: Intent? =
                result.data

            scope.launch {

                isLoading = true

                loadingMessage =
                    "Connecting Google account..."

                try {

                    val account =
                        googleAccountManager
                            .handleSignInResult(
                                data
                            )

                    signedInEmail =
                        account.email

                    showMessage(
                        "Google account connected successfully."
                    )

                } catch (
                    exception: Exception
                ) {

                    showMessage(
                        getErrorMessage(
                            exception,
                            "Google sign-in failed."
                        )
                    )

                } finally {

                    isLoading = false
                    loadingMessage = ""
                }
            }
        }


    /*
     * Disconnect Google account.
     */
    fun disconnectGoogleAccount() {

        if (isLoading) {
            return
        }

        googleAccountManager.signOut {

            signedInEmail = null

            resetDriveInfo()

            selectedBackupSchedule =
                BackupSchedule.MANUAL

            backupScheduleStore.saveSchedule(
                BackupSchedule.MANUAL
            )

            GoogleDriveBackupScheduler.cancel(
                context
            )

            showMessage(
                "Google account disconnected."
            )
        }
    }


    /*
     * Upload current local database
     * to Google Drive.
     */
    fun backupToGoogleDrive() {

        if (!isSignedIn) {

            showMessage(
                "Connect your Google account first."
            )

            return
        }

        if (!isInternetAvailable) {

            showMessage(
                "Internet connection is required for Google Drive backup."
            )

            return
        }

        if (isLoading) {
            return
        }

        scope.launch {

            isLoading = true

            loadingMessage =
                "Uploading backup to Google Drive..."

            try {

                googleDriveManager.uploadBackup(
                    dataBackupManager =
                        dataBackupManager
                )

                val backupInfo =
                    googleDriveManager
                        .getBackupFileInfo()

                if (backupInfo != null) {

                    driveBackupFileName =
                        backupInfo.fileName

                    driveBackupModifiedTime =
                        formatDriveModifiedTime(
                            backupInfo.modifiedTime
                        )

                    driveBackupSize =
                        formatFileSize(
                            backupInfo.fileSize
                        )
                }

                showMessage(
                    "Backup uploaded to Google Drive successfully."
                )

            } catch (
                exception: Exception
            ) {

                showMessage(
                    getErrorMessage(
                        exception,
                        "Google Drive backup failed."
                    )
                )

            } finally {

                isLoading = false
                loadingMessage = ""
            }
        }
    }


    /*
     * Restore database backup from Google Drive.
     */
    fun restoreFromGoogleDrive() {

        if (!isSignedIn) {

            showMessage(
                "Connect your Google account first."
            )

            return
        }

        if (!isInternetAvailable) {

            showMessage(
                "Internet connection is required for Google Drive restore."
            )

            return
        }

        if (isLoading) {
            return
        }

        scope.launch {

            isLoading = true

            loadingMessage =
                "Downloading backup from Google Drive..."

            try {

                googleDriveManager.restoreBackup(
                    dataBackupManager =
                        dataBackupManager
                )

                showMessage(
                    "Google Drive backup restored successfully."
                )

            } catch (
                exception: Exception
            ) {

                showMessage(
                    getErrorMessage(
                        exception,
                        "Google Drive restore failed."
                    )
                )

            } finally {

                isLoading = false
                loadingMessage = ""
            }
        }
    }


    /*
     * Disconnect confirmation dialog.
     */
    if (showDisconnectWarning) {

        AlertDialog(

            onDismissRequest = {

                if (!isLoading) {
                    showDisconnectWarning = false
                }
            },

            icon = {

                Icon(
                    imageVector =
                        Icons.Default.Warning,
                    contentDescription = null,
                    tint =
                        MaterialTheme
                            .colorScheme
                            .error
                )
            },

            title = {

                Text(
                    text =
                        "Disconnect Google account?"
                )
            },

            text = {

                Text(
                    text =
                        "Are you sure you want to disconnect your Google account?\n\n" +
                                "Automatic Google Drive backup will be disabled. " +
                                "Your existing backup file in Google Drive will not be deleted."
                )
            },

            confirmButton = {

                Button(
                    enabled = !isLoading,
                    onClick = {

                        showDisconnectWarning =
                            false

                        disconnectGoogleAccount()
                    }
                ) {

                    Text(
                        text =
                            "Disconnect"
                    )
                }
            },

            dismissButton = {

                TextButton(
                    enabled = !isLoading,
                    onClick = {

                        showDisconnectWarning =
                            false
                    }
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
     * Backup information dialog.
     */
    if (showBackupInfo) {

        AlertDialog(

            onDismissRequest = {

                showBackupInfo = false
            },

            title = {

                Text(
                    text =
                        "Backup information"
                )
            },

            text = {

                Text(
                    text =
                        "Your backup contains:\n\n" +
                                "• Accounts\n" +
                                "• Categories\n" +
                                "• Subcategories\n" +
                                "• Transactions\n" +
                                "• Payment methods\n\n" +
                                "The backup is stored as JSON data in Google Drive."
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        showBackupInfo = false
                    }
                ) {

                    Text(
                        text =
                            "Close"
                    )
                }
            }
        )
    }


    Scaffold(

        topBar = {

            TopAppBar(

                title = {

                    Text(
                        text =
                            "Backup & Sync",
                        fontWeight =
                            FontWeight.SemiBold
                    )
                },

                navigationIcon = {

                    IconButton(
                        enabled =
                            !isLoading,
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

        LazyColumn(

            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(
                        horizontal = 20.dp
                    ),

            verticalArrangement =
                Arrangement.spacedBy(
                    16.dp
                )
        ) {

            /*
             * Header.
             */
            item {

                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )

                Text(
                    text =
                        "Protect your financial data",
                    style =
                        MaterialTheme
                            .typography
                            .headlineSmall,
                    fontWeight =
                        FontWeight.Bold
                )

                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )

                Text(
                    text =
                        "Securely back up and restore your financial data using Google Drive.",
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


            /*
             * Global loading indicator.
             */
            if (isLoading) {

                item {

                    Card(

                        modifier =
                            Modifier.fillMaxWidth(),

                        colors =
                            CardDefaults
                                .cardColors(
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
                                    .padding(16.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            CircularProgressIndicator(
                                modifier =
                                    Modifier.size(
                                        24.dp
                                    )
                            )

                            Spacer(
                                modifier =
                                    Modifier.width(
                                        12.dp
                                    )
                            )

                            Text(
                                text =
                                    loadingMessage
                            )
                        }
                    }
                }
            }


            /*
             * Google Account.
             */
            item {

                Text(
                    text =
                        "Google Account",
                    style =
                        MaterialTheme
                            .typography
                            .headlineSmall,
                    fontWeight =
                        FontWeight.Medium
                )

                Card(
                    modifier =
                        Modifier.fillMaxWidth()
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
                                Icons.Default.AccountCircle,
                            contentDescription =
                                null,
                            tint =
                                MaterialTheme
                                    .colorScheme
                                    .primary,
                            modifier =
                                Modifier.size(
                                    42.dp
                                )
                        )

                        Spacer(
                            modifier =
                                Modifier.width(
                                    12.dp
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
                                    if (
                                        isSignedIn
                                    ) {
                                        "Connected"
                                    } else {
                                        "Not connected"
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
                                        4.dp
                                    )
                            )

                            Text(
                                text =
                                    signedInEmail
                                        ?: "Connect your Google account",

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

                    HorizontalDivider()

                    Row(

                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(12.dp),

                        horizontalArrangement =
                            Arrangement.End
                    ) {

                        if (isSignedIn) {

                            OutlinedButton(

                                enabled =
                                    !isLoading,

                                onClick = {

                                    showDisconnectWarning =
                                        true
                                }
                            ) {

                                Text(
                                    text =
                                        "Disconnect"
                                )
                            }

                        } else {

                            Button(

                                enabled =
                                    !isLoading,

                                onClick = {

                                    googleSignInLauncher
                                        .launch(
                                            googleAccountManager
                                                .signInIntent()
                                        )
                                }
                            ) {

                                Text(
                                    text =
                                        "Connect Google"
                                )
                            }
                        }
                    }
                }
            }


            /*
             * Google Drive.
             */
            item {

                Text(
                    text =
                        "Google Drive",
                    style =
                        MaterialTheme
                            .typography
                            .headlineSmall,
                    fontWeight =
                        FontWeight.Medium
                )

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
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.Cloud,
                                contentDescription =
                                    null,
                                tint =
                                    MaterialTheme
                                        .colorScheme
                                        .primary,
                                modifier =
                                    Modifier.size(
                                        32.dp
                                    )
                            )

                            Spacer(
                                modifier =
                                    Modifier.width(
                                        12.dp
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
                                        "Cloud backup",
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
                                        "Your latest Money Owner backup.",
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

                        Spacer(
                            modifier =
                                Modifier.height(
                                    20.dp
                                )
                        )

                        Text(
                            text =
                                "Backup file",
                            style =
                                MaterialTheme
                                    .typography
                                    .labelLarge,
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
                                driveBackupFileName,
                            style =
                                MaterialTheme
                                    .typography
                                    .bodyLarge,
                            fontWeight =
                                FontWeight.Medium
                        )

                        Spacer(
                            modifier =
                                Modifier.height(
                                    14.dp
                                )
                        )

                        Text(
                            text =
                                "Last modified",
                            style =
                                MaterialTheme
                                    .typography
                                    .labelLarge,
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
                                driveBackupModifiedTime,
                            style =
                                MaterialTheme
                                    .typography
                                    .bodyLarge
                        )

                        Spacer(
                            modifier =
                                Modifier.height(
                                    14.dp
                                )
                        )

                        Text(
                            text =
                                "Backup size",
                            style =
                                MaterialTheme
                                    .typography
                                    .labelLarge,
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
                                driveBackupSize,
                            style =
                                MaterialTheme
                                    .typography
                                    .bodyLarge
                        )

                        Spacer(
                            modifier =
                                Modifier.height(
                                    20.dp
                                )
                        )

                        /*
                         * Refresh Google Drive information.
                         */
                        OutlinedButton(

                            enabled =
                                isSignedIn &&
                                        isInternetAvailable &&
                                        !isLoading &&
                                        !isRefreshingDriveInfo,

                            onClick = {

                                loadGoogleDriveBackupInfo(
                                    showLoading = true
                                )
                            },

                            modifier =
                                Modifier.fillMaxWidth()
                        ) {

                            if (
                                isRefreshingDriveInfo
                            ) {

                                CircularProgressIndicator(
                                    modifier =
                                        Modifier.size(
                                            18.dp
                                        ),
                                    strokeWidth =
                                        2.dp
                                )

                            } else {

                                Icon(
                                    imageVector =
                                        Icons.Default.Refresh,
                                    contentDescription =
                                        null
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
                                    if (
                                        isRefreshingDriveInfo
                                    ) {
                                        "Refreshing..."
                                    } else {
                                        "Refresh Cloud Backup"
                                    }
                            )
                        }

                        Spacer(
                            modifier =
                                Modifier.height(
                                    8.dp
                                )
                        )

                        /*
                         * Manual Google Drive backup.
                         */
                        Button(

                            enabled =
                                isSignedIn &&
                                        isInternetAvailable &&
                                        !isLoading,

                            onClick =
                                ::backupToGoogleDrive,

                            modifier =
                                Modifier.fillMaxWidth()
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.CloudUpload,
                                contentDescription =
                                    null
                            )

                            Spacer(
                                modifier =
                                    Modifier.width(
                                        8.dp
                                    )
                            )

                            Text(
                                text =
                                    "Backup to Google Drive"
                            )
                        }

                        Spacer(
                            modifier =
                                Modifier.height(
                                    8.dp
                                )
                        )

                        /*
                         * Restore from Google Drive.
                         */
                        OutlinedButton(

                            enabled =
                                isSignedIn &&
                                        isInternetAvailable &&
                                        !isLoading,

                            onClick =
                                ::restoreFromGoogleDrive,

                            modifier =
                                Modifier.fillMaxWidth()
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.CloudDownload,
                                contentDescription =
                                    null
                            )

                            Spacer(
                                modifier =
                                    Modifier.width(
                                        8.dp
                                    )
                            )

                            Text(
                                text =
                                    "Restore from Google Drive"
                            )
                        }
                    }
                }
            }


            /*
             * Automatic Backup.
             */
            item {

                Text(
                    text =
                        "Automatic Backup",
                    style =
                        MaterialTheme
                            .typography
                            .headlineSmall,
                    fontWeight =
                        FontWeight.Medium
                )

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

                        Text(
                            text =
                                "Backup schedule",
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
                                    6.dp
                                )
                        )

                        Text(
                            text =
                                "Automatically upload your financial data to Google Drive.",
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

                        Button(

                            enabled =
                                isSignedIn &&
                                        !isLoading,

                            onClick = {

                                isScheduleMenuExpanded =
                                    !isScheduleMenuExpanded
                            },

                            modifier =
                                Modifier.fillMaxWidth()
                        ) {

                            Text(
                                text =
                                    selectedBackupSchedule
                                        .displayName
                            )
                        }

                        DropdownMenu(

                            expanded =
                                isScheduleMenuExpanded,

                            onDismissRequest = {

                                isScheduleMenuExpanded =
                                    false
                            }
                        ) {

                            BackupSchedule
                                .values()
                                .forEach { schedule ->

                                    DropdownMenuItem(

                                        text = {

                                            Text(
                                                text =
                                                    schedule
                                                        .displayName
                                            )
                                        },

                                        onClick = {

                                            selectedBackupSchedule =
                                                schedule

                                            backupScheduleStore
                                                .saveSchedule(
                                                    schedule
                                                )

                                            if (
                                                isSignedIn
                                            ) {

                                                GoogleDriveBackupScheduler
                                                    .schedule(
                                                        context =
                                                            context,
                                                        schedule =
                                                            schedule
                                                    )
                                            }

                                            isScheduleMenuExpanded =
                                                false

                                            showMessage(

                                                when (
                                                    schedule
                                                ) {

                                                    BackupSchedule.MANUAL ->
                                                        "Automatic backup disabled."

                                                    BackupSchedule.DAILY ->
                                                        "Daily automatic backup enabled."

                                                    BackupSchedule.WEEKLY ->
                                                        "Weekly automatic backup enabled."

                                                    BackupSchedule.MONTHLY ->
                                                        "Monthly automatic backup enabled."

                                                    BackupSchedule.YEARLY ->
                                                        "Yearly automatic backup enabled."
                                                }
                                            )
                                        }
                                    )
                                }
                        }

                        Spacer(
                            modifier =
                                Modifier.height(
                                    12.dp
                                )
                        )

                        Text(

                            text =

                                when (
                                    selectedBackupSchedule
                                ) {

                                    BackupSchedule.MANUAL ->
                                        "Automatic backup is disabled."

                                    BackupSchedule.DAILY ->
                                        "Backup runs approximately every day."

                                    BackupSchedule.WEEKLY ->
                                        "Backup runs approximately every week."

                                    BackupSchedule.MONTHLY ->
                                        "Backup runs approximately every 30 days."

                                    BackupSchedule.YEARLY ->
                                        "Backup runs approximately every 365 days."
                                },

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

                        Text(

                            text =

                                if (
                                    isSignedIn
                                ) {

                                    "Automatic backup requires an internet connection."

                                } else {

                                    "Connect your Google account to enable automatic backup."
                                },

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
             * Phone Storage.
             */
            item {

                Text(
                    text =
                        "Phone Storage",
                    style =
                        MaterialTheme
                            .typography
                            .headlineSmall,
                    fontWeight =
                        FontWeight.Medium
                )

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
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.Storage,
                                contentDescription =
                                    null,
                                tint =
                                    MaterialTheme
                                        .colorScheme
                                        .primary,
                                modifier =
                                    Modifier.size(
                                        32.dp
                                    )
                            )

                            Spacer(
                                modifier =
                                    Modifier.width(
                                        12.dp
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
                                        "App data storage",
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
                                        "Money Owner stores your financial data securely inside the app's private storage.",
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

                        Spacer(
                            modifier =
                                Modifier.height(
                                    16.dp
                                )
                        )

                        HorizontalDivider()

                        Spacer(
                            modifier =
                                Modifier.height(
                                    16.dp
                                )
                        )

                        Text(
                            text =
                                "Database status",
                            style =
                                MaterialTheme
                                    .typography
                                    .labelLarge,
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
                                if (
                                    databaseAvailable
                                ) {
                                    "Available"
                                } else {
                                    "Not created yet"
                                },

                            style =
                                MaterialTheme
                                    .typography
                                    .bodyLarge,

                            fontWeight =
                                FontWeight.Medium
                        )

                        Spacer(
                            modifier =
                                Modifier.height(
                                    12.dp
                                )
                        )

                        Text(
                            text =
                                "Storage type",
                            style =
                                MaterialTheme
                                    .typography
                                    .labelLarge,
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
                                "App-private storage",
                            style =
                                MaterialTheme
                                    .typography
                                    .bodyLarge
                        )

                        Spacer(
                            modifier =
                                Modifier.height(
                                    12.dp
                                )
                        )

                        Text(
                            text =
                                "Database size",
                            style =
                                MaterialTheme
                                    .typography
                                    .labelLarge,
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
                                formatFileSize(
                                    databaseSize
                                ),

                            style =
                                MaterialTheme
                                    .typography
                                    .bodyLarge
                        )

                        Spacer(
                            modifier =
                                Modifier.height(
                                    12.dp
                                )
                        )

                        Text(
                            text =
                                "Available phone storage",
                            style =
                                MaterialTheme
                                    .typography
                                    .labelLarge,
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
                                formatFileSize(
                                    availablePhoneStorage
                                ),

                            style =
                                MaterialTheme
                                    .typography
                                    .bodyLarge
                        )

                        Spacer(
                            modifier =
                                Modifier.height(
                                    16.dp
                                )
                        )

                        Text(

                            text =

                                if (
                                    databaseAvailable
                                ) {

                                    "Your accounts, categories and transactions are stored locally and remain available offline."

                                } else {

                                    "The local database will be created automatically when the app first uses the database."
                                },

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

                        Text(

                            text =
                                "Google Drive is used separately for backup and restore.",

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
             * Backup information button.
             */
            item {

                OutlinedButton(

                    enabled =
                        !isLoading,

                    onClick = {

                        showBackupInfo =
                            true
                    },

                    modifier =
                        Modifier.fillMaxWidth()
                ) {

                    Icon(
                        imageVector =
                            Icons.Default.Info,
                        contentDescription =
                            null
                    )

                    Spacer(
                        modifier =
                            Modifier.width(
                                8.dp
                            )
                    )

                    Text(
                        text =
                            "What is included in backup?"
                    )
                }
            }


            /*
             * Security information.
             */
            item {

                Row(

                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                bottom = 24.dp
                            ),

                    verticalAlignment =
                        Alignment.Top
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
                            Modifier.width(
                                10.dp
                            )
                    )

                    Text(

                        text =
                            "Your local database remains on your phone. " +
                                    "Google Drive backup is stored in the connected Google account.",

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
    }
}
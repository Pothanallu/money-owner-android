package com.pothan.personalfinance.presentation.settings

import android.content.Intent
import android.net.Uri
import android.widget.Toast

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider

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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Storage

import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar

import androidx.compose.runtime.Composable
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

import com.pothan.personalfinance.data.local.DataBackupManager

import kotlinx.coroutines.launch

import java.io.File


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportDataScreen(
    onBack: () -> Unit
) {

    val context =
        LocalContext.current

    val scope =
        rememberCoroutineScope()

    val dataBackupManager =
        DataBackupManager(context)


    /*
     * =========================================================
     * LAST EXPORTED FILES
     * =========================================================
     */

    var lastCsvUri by remember {
        mutableStateOf<Uri?>(null)
    }

    var lastJsonUri by remember {
        mutableStateOf<Uri?>(null)
    }


    /*
     * =========================================================
     * SHARE FILE
     * =========================================================
     */

    fun shareFile(
        uri: Uri,
        mimeType: String,
        title: String
    ) {

        try {

            val shareIntent =
                Intent(Intent.ACTION_SEND).apply {

                    type = mimeType

                    putExtra(
                        Intent.EXTRA_STREAM,
                        uri
                    )

                    addFlags(
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }

            context.startActivity(
                Intent.createChooser(
                    shareIntent,
                    title
                )
            )

        } catch (exception: Exception) {

            Toast.makeText(
                context,
                "Unable to share file.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }


    /*
     * =========================================================
     * CREATE TEMPORARY SHARE FILE
     * =========================================================
     */

    fun createShareUri(
        fileName: String
    ): Uri {

        val exportDirectory =
            File(
                context.cacheDir,
                "exports"
            )

        if (!exportDirectory.exists()) {

            exportDirectory.mkdirs()
        }

        val file =
            File(
                exportDirectory,
                fileName
            )

        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }


    /*
     * =========================================================
     * CSV EXPORT
     * =========================================================
     */

    val csvLauncher =
        rememberLauncherForActivityResult(

            contract =
                ActivityResultContracts
                    .CreateDocument(
                        "text/csv"
                    )

        ) { uri ->

            if (uri == null) {

                return@rememberLauncherForActivityResult
            }

            scope.launch {

                try {

                    dataBackupManager
                        .exportCsvTo(uri)

                    lastCsvUri = uri

                    Toast.makeText(
                        context,
                        "CSV exported successfully.",
                        Toast.LENGTH_SHORT
                    ).show()

                } catch (exception: Exception) {

                    Toast.makeText(
                        context,
                        "CSV export failed: ${exception.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }


    /*
     * =========================================================
     * JSON EXPORT
     * =========================================================
     */

    val jsonLauncher =
        rememberLauncherForActivityResult(

            contract =
                ActivityResultContracts
                    .CreateDocument(
                        "application/json"
                    )

        ) { uri ->

            if (uri == null) {

                return@rememberLauncherForActivityResult
            }

            scope.launch {

                try {

                    dataBackupManager
                        .backupTo(uri)

                    lastJsonUri = uri

                    Toast.makeText(
                        context,
                        "JSON exported successfully.",
                        Toast.LENGTH_SHORT
                    ).show()

                } catch (exception: Exception) {

                    Toast.makeText(
                        context,
                        "JSON export failed: ${exception.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }


    /*
     * =========================================================
     * SHARE CSV
     * =========================================================
     */

    fun shareCsv() {

        scope.launch {

            try {

                val uri =
                    lastCsvUri
                        ?: createShareUri(
                            "MoneyOwner_Export.csv"
                        )

                if (lastCsvUri == null) {

                    dataBackupManager
                        .exportCsvTo(uri)
                }

                lastCsvUri = uri

                shareFile(
                    uri = uri,
                    mimeType = "text/csv",
                    title = "Share CSV"
                )

            } catch (exception: Exception) {

                Toast.makeText(
                    context,
                    "CSV sharing failed: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }


    /*
     * =========================================================
     * SHARE JSON
     * =========================================================
     */

    fun shareJson() {

        scope.launch {

            try {

                val uri =
                    lastJsonUri
                        ?: createShareUri(
                            "MoneyOwner_Export.json"
                        )

                if (lastJsonUri == null) {

                    dataBackupManager
                        .backupTo(uri)
                }

                lastJsonUri = uri

                shareFile(
                    uri = uri,
                    mimeType = "application/json",
                    title = "Share JSON"
                )

            } catch (exception: Exception) {

                Toast.makeText(
                    context,
                    "JSON sharing failed: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }


    /*
     * =========================================================
     * SCREEN
     * =========================================================
     */

    Scaffold(

        topBar = {

            TopAppBar(

                title = {

                    Text(
                        text = "Export Data",
                        fontWeight =
                            FontWeight.SemiBold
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
             * =================================================
             * HEADER
             * =================================================
             */

            item {

                Spacer(
                    modifier =
                        Modifier.height(4.dp)
                )

                Text(
                    text =
                        "Export your financial records",

                    style =
                        MaterialTheme
                            .typography
                            .headlineSmall,

                    fontWeight =
                        FontWeight.Bold
                )

                Spacer(
                    modifier =
                        Modifier.height(6.dp)
                )

                Text(
                    text =
                        "Export your financial records as CSV or JSON.",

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
             * =================================================
             * CSV
             * =================================================
             */

            item {

                Card(
                    modifier =
                        Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier =
                            Modifier.padding(
                                18.dp
                            )
                    ) {

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Default.Description,

                                contentDescription =
                                    null,

                                tint =
                                    MaterialTheme
                                        .colorScheme
                                        .primary,

                                modifier =
                                    Modifier.size(
                                        34.dp
                                    )
                            )

                            Spacer(
                                modifier =
                                    Modifier.width(
                                        12.dp
                                    )
                            )

                            Column {

                                Text(
                                    text =
                                        "CSV",

                                    style =
                                        MaterialTheme
                                            .typography
                                            .titleMedium,

                                    fontWeight =
                                        FontWeight.SemiBold
                                )

                                Text(
                                    text =
                                        "Spreadsheet-compatible format",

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
                                    14.dp
                                )
                        )

                        Text(
                            text =
                                "Export your financial transactions in a format that can be opened with Excel, Google Sheets and other spreadsheet applications.",

                            style =
                                MaterialTheme
                                    .typography
                                    .bodyMedium
                        )

                        Spacer(
                            modifier =
                                Modifier.height(
                                    16.dp
                                )
                        )

                        Row(
                            modifier =
                                Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.spacedBy(
                                    10.dp
                                )
                        ) {

                            OutlinedButton(

                                onClick = {

                                    csvLauncher.launch(
                                        "MoneyOwner_Export.csv"
                                    )
                                },

                                modifier =
                                    Modifier.weight(1f)
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Default.FileDownload,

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
                                    text =
                                        "Export"
                                )
                            }

                            OutlinedButton(

                                onClick = {

                                    shareCsv()
                                },

                                modifier =
                                    Modifier.weight(1f)
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Default.Share,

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
                                    text =
                                        "Share"
                                )
                            }
                        }
                    }
                }
            }


            /*
             * =================================================
             * JSON
             * =================================================
             */

            item {

                Card(
                    modifier =
                        Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier =
                            Modifier.padding(
                                18.dp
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
                                        34.dp
                                    )
                            )

                            Spacer(
                                modifier =
                                    Modifier.width(
                                        12.dp
                                    )
                            )

                            Column {

                                Text(
                                    text =
                                        "JSON",

                                    style =
                                        MaterialTheme
                                            .typography
                                            .titleMedium,

                                    fontWeight =
                                        FontWeight.SemiBold
                                )

                                Text(
                                    text =
                                        "Structured data format",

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
                                    14.dp
                                )
                        )

                        Text(
                            text =
                                "Export your complete financial data in a structured format that preserves accounts, categories, subcategories and transactions.",

                            style =
                                MaterialTheme
                                    .typography
                                    .bodyMedium
                        )

                        Spacer(
                            modifier =
                                Modifier.height(
                                    16.dp
                                )
                        )

                        Row(
                            modifier =
                                Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.spacedBy(
                                    10.dp
                                )
                        ) {

                            OutlinedButton(

                                onClick = {

                                    jsonLauncher.launch(
                                        "MoneyOwner_Export.json"
                                    )
                                },

                                modifier =
                                    Modifier.weight(1f)
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Default.FileDownload,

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
                                    text =
                                        "Export"
                                )
                            }

                            OutlinedButton(

                                onClick = {

                                    shareJson()
                                },

                                modifier =
                                    Modifier.weight(1f)
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Default.Share,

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
                                    text =
                                        "Share"
                                )
                            }
                        }
                    }
                }
            }


            /*
             * =================================================
             * INFORMATION
             * =================================================
             */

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
                            Modifier.padding(
                                16.dp
                            ),

                        verticalAlignment =
                            Alignment.Top
                    ) {

                        Icon(
                            imageVector =
                                Icons.Default.Info,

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
                                    12.dp
                                )
                        )

                        Text(
                            text =
                                "Export works offline. Your data is read from the local Money Owner database. Google Drive or an internet connection is not required.",

                            style =
                                MaterialTheme
                                    .typography
                                    .bodyMedium
                        )
                    }
                }
            }


            /*
             * =================================================
             * INCLUDED DATA
             * =================================================
             */

            item {

                Card(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                bottom = 24.dp
                            )
                ) {

                    Column(
                        modifier =
                            Modifier.padding(
                                18.dp
                            )
                    ) {

                        Text(
                            text =
                                "Data included",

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

                        Text(
                            text =
                                "• Accounts\n" +
                                        "• Categories\n" +
                                        "• Subcategories\n" +
                                        "• Transactions\n" +
                                        "• Payment methods\n" +
                                        "• Notes\n" +
                                        "• Transaction dates and times\n" +
                                        "• Account and category relationships",

                            style =
                                MaterialTheme
                                    .typography
                                    .bodyMedium
                        )
                    }
                }
            }
        }
    }
}
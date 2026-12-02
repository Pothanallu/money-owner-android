package com.pothan.personalfinance.data.local

import android.content.Context
import android.database.Cursor
import android.net.Uri
import androidx.sqlite.db.SupportSQLiteDatabase
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException

/*
 * =========================================================
 * DATA BACKUP MANAGER
 * =========================================================
 *
 * Handles:
 * 1. JSON backup to local file
 * 2. JSON restore from local file
 * 3. JSON backup for Google Drive
 * 4. JSON restore from Google Drive
 * 5. CSV export
 * 6. Delete all application data
 *
 * Included tables:
 * - accounts
 * - categories
 * - subcategories
 * - transactions
 * - payment_methods
 *
 * Receipt files are not copied.
 * Their receiptPath values are preserved.
 */
class DataBackupManager(
    private val context: Context
) {

    companion object {

        private const val BACKUP_FORMAT = "money_owner_backup"
        private const val BACKUP_VERSION = 1

        private const val TABLE_ACCOUNTS = "accounts"
        private const val TABLE_CATEGORIES = "categories"
        private const val TABLE_SUBCATEGORIES = "subcategories"
        private const val TABLE_TRANSACTIONS = "transactions"
        private const val TABLE_PAYMENT_METHODS = "payment_methods"
    }

    private val database: AppDatabase
        get() = DatabaseProvider.getDatabase(context)

    /*
     * =========================================================
     * DATABASE ACCESS
     * =========================================================
     */

    private fun writableDatabase(): SupportSQLiteDatabase {
        return database.openHelper.writableDatabase
    }

    private fun readableDatabase(): SupportSQLiteDatabase {
        return database.openHelper.readableDatabase
    }

    /*
     * =========================================================
     * LOCAL BACKUP
     * =========================================================
     */

    suspend fun backupTo(uri: Uri) {

        val backupJson = createBackupJson()

        writeText(
            uri = uri,
            text = backupJson
        )
    }

    /*
     * =========================================================
     * CREATE BACKUP JSON
     * =========================================================
     *
     * Used by:
     * - Local backup
     * - Google Drive upload
     */

    suspend fun createBackupJson(): String {

        val db = readableDatabase()

        val root = JSONObject()

        root.put(
            "format",
            BACKUP_FORMAT
        )

        root.put(
            "version",
            BACKUP_VERSION
        )

        root.put(
            "exportedAt",
            System.currentTimeMillis()
        )

        root.put(
            TABLE_ACCOUNTS,
            readTable(
                db = db,
                tableName = TABLE_ACCOUNTS
            )
        )

        root.put(
            TABLE_CATEGORIES,
            readTable(
                db = db,
                tableName = TABLE_CATEGORIES
            )
        )

        root.put(
            TABLE_SUBCATEGORIES,
            readTable(
                db = db,
                tableName = TABLE_SUBCATEGORIES
            )
        )

        root.put(
            TABLE_TRANSACTIONS,
            readTable(
                db = db,
                tableName = TABLE_TRANSACTIONS
            )
        )

        root.put(
            TABLE_PAYMENT_METHODS,
            readTable(
                db = db,
                tableName = TABLE_PAYMENT_METHODS
            )
        )

        return root.toString(2)
    }

    /*
     * =========================================================
     * LOCAL RESTORE
     * =========================================================
     */

    suspend fun restoreFrom(uri: Uri) {

        val json = readText(uri)

        restoreFromJson(json)
    }

    /*
     * =========================================================
     * RESTORE FROM JSON
     * =========================================================
     *
     * Used by:
     * - Local restore
     * - Google Drive restore
     */

    suspend fun restoreFromJson(json: String) {

        val root = try {
            JSONObject(json)
        } catch (exception: Exception) {
            throw IOException(
                "The selected file is not valid JSON.",
                exception
            )
        }

        validateBackup(root)

        val db = writableDatabase()

        db.beginTransaction()

        try {

            /*
             * Delete child tables first because of
             * foreign-key RESTRICT constraints.
             */

            db.execSQL(
                "DELETE FROM $TABLE_TRANSACTIONS"
            )

            db.execSQL(
                "DELETE FROM $TABLE_SUBCATEGORIES"
            )

            db.execSQL(
                "DELETE FROM $TABLE_CATEGORIES"
            )

            db.execSQL(
                "DELETE FROM $TABLE_PAYMENT_METHODS"
            )

            db.execSQL(
                "DELETE FROM $TABLE_ACCOUNTS"
            )

            /*
             * Restore parent tables first.
             */

            insertAccounts(
                db = db,
                rows = root.getJSONArray(TABLE_ACCOUNTS)
            )

            insertCategories(
                db = db,
                rows = root.getJSONArray(TABLE_CATEGORIES)
            )

            insertPaymentMethods(
                db = db,
                rows = root.getJSONArray(TABLE_PAYMENT_METHODS)
            )

            insertSubcategories(
                db = db,
                rows = root.getJSONArray(TABLE_SUBCATEGORIES)
            )

            insertTransactions(
                db = db,
                rows = root.getJSONArray(TABLE_TRANSACTIONS)
            )

            db.setTransactionSuccessful()

        } finally {

            db.endTransaction()
        }
    }

    /*
     * =========================================================
     * CSV EXPORT
     * =========================================================
     */

    suspend fun exportCsvTo(uri: Uri) {

        val db = readableDatabase()

        val output = StringBuilder()

        output.append(
            "Date,Time,Type,Amount,Account,Category,Subcategory,Payment Method,Name,Note,Receipt Path\n"
        )

        val cursor = db.query(
            """
        SELECT
            t.transactionDate,
            t.transactionTime,
            t.type,
            t.amount,
            a.name AS accountName,
            c.name AS categoryName,
            s.name AS subcategoryName,
            t.paymentMethod,
            t.name,
            t.note,
            t.receiptPath
        FROM transactions t
        LEFT JOIN accounts a
            ON a.id = t.accountId
        LEFT JOIN categories c
            ON c.id = t.categoryId
        LEFT JOIN subcategories s
            ON s.id = t.subcategoryId
        ORDER BY
            t.transactionDate DESC,
            t.transactionTime DESC
        """.trimIndent(),
            emptyArray()
        )

        cursor.use {

            while (it.moveToNext()) {

                val transactionDate =
                    formatCsvDate(it.getLong(0))

                val transactionTime =
                    formatCsvTime(it.getLong(1))

                output.append(
                    csv(transactionDate)
                )

                output.append(",")

                output.append(
                    csv(transactionTime)
                )

                output.append(",")

                output.append(
                    csv(it.getString(2))
                )

                output.append(",")

                output.append(
                    csv(it.getDouble(3))
                )

                output.append(",")

                output.append(
                    csvNullable(it.getStringOrNull(4))
                )

                output.append(",")

                output.append(
                    csvNullable(it.getStringOrNull(5))
                )

                output.append(",")

                output.append(
                    csvNullable(it.getStringOrNull(6))
                )

                output.append(",")

                output.append(
                    csvNullable(it.getStringOrNull(7))
                )

                output.append(",")

                output.append(
                    csvNullable(it.getStringOrNull(8))
                )

                output.append(",")

                output.append(
                    csvNullable(it.getStringOrNull(9))
                )

                output.append(",")

                output.append(
                    csvNullable(it.getStringOrNull(10))
                )

                output.append("\n")
            }
        }

        writeText(
            uri = uri,
            text = output.toString()
        )
    }

    /*
     * =========================================================
     * DELETE ALL DATA
     * =========================================================
     */

    suspend fun deleteAllData() {

        val db = writableDatabase()

        db.beginTransaction()

        try {

            db.execSQL(
                "DELETE FROM $TABLE_TRANSACTIONS"
            )

            db.execSQL(
                "DELETE FROM $TABLE_ACCOUNTS"
            )

            db.setTransactionSuccessful()

        } finally {

            db.endTransaction()
        }
    }

    /*
     * =========================================================
     * READ TABLE
     * =========================================================
     */

    private fun readTable(
        db: SupportSQLiteDatabase,
        tableName: String
    ): JSONArray {

        val array = JSONArray()

        val cursor = db.query(
            "SELECT * FROM $tableName",
            emptyArray()
        )

        cursor.use {

            while (it.moveToNext()) {

                val row = JSONObject()

                for (columnIndex in 0 until it.columnCount) {

                    val columnName =
                        it.getColumnName(columnIndex)

                    if (it.isNull(columnIndex)) {

                        row.put(
                            columnName,
                            JSONObject.NULL
                        )

                    } else {

                        when (it.getType(columnIndex)) {

                            Cursor.FIELD_TYPE_INTEGER -> {
                                row.put(
                                    columnName,
                                    it.getLong(columnIndex)
                                )
                            }

                            Cursor.FIELD_TYPE_FLOAT -> {
                                row.put(
                                    columnName,
                                    it.getDouble(columnIndex)
                                )
                            }

                            Cursor.FIELD_TYPE_STRING -> {
                                row.put(
                                    columnName,
                                    it.getString(columnIndex)
                                )
                            }

                            Cursor.FIELD_TYPE_BLOB -> {
                                row.put(
                                    columnName,
                                    String(
                                        it.getBlob(columnIndex),
                                        Charsets.UTF_8
                                    )
                                )
                            }

                            else -> {
                                row.put(
                                    columnName,
                                    JSONObject.NULL
                                )
                            }
                        }
                    }
                }

                array.put(row)
            }
        }

        return array
    }

    /*
     * =========================================================
     * INSERT ACCOUNTS
     * =========================================================
     */

    private fun insertAccounts(
        db: SupportSQLiteDatabase,
        rows: JSONArray
    ) {

        for (index in 0 until rows.length()) {

            val row = rows.getJSONObject(index)

            db.execSQL(
                """
                INSERT INTO accounts
                (
                    id,
                    name,
                    type,
                    openingBalancePaise,
                    currency,
                    isActive,
                    createdAt,
                    updatedAt
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """.trimIndent(),
                arrayOf(
                    row.getLong("id"),
                    row.getString("name"),
                    row.getString("type"),
                    row.getLong("openingBalancePaise"),
                    row.getString("currency"),
                    row.getInt("isActive"),
                    row.getLong("createdAt"),
                    row.getLong("updatedAt")
                )
            )
        }
    }

    /*
     * =========================================================
     * INSERT CATEGORIES
     * =========================================================
     */

    private fun insertCategories(
        db: SupportSQLiteDatabase,
        rows: JSONArray
    ) {

        for (index in 0 until rows.length()) {

            val row = rows.getJSONObject(index)

            db.execSQL(
                """
                INSERT INTO categories
                (
                    id,
                    name,
                    type,
                    icon,
                    isActive,
                    sortOrder,
                    createdAt,
                    updatedAt
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """.trimIndent(),
                arrayOf(
                    row.getLong("id"),
                    row.getString("name"),
                    row.getString("type"),
                    nullableString(row, "icon"),
                    row.getInt("isActive"),
                    row.getInt("sortOrder"),
                    row.getLong("createdAt"),
                    row.getLong("updatedAt")
                )
            )
        }
    }

    /*
     * =========================================================
     * INSERT PAYMENT METHODS
     * =========================================================
     */

    private fun insertPaymentMethods(
        db: SupportSQLiteDatabase,
        rows: JSONArray
    ) {

        for (index in 0 until rows.length()) {

            val row = rows.getJSONObject(index)

            db.execSQL(
                """
                INSERT INTO payment_methods
                (
                    id,
                    name,
                    isActive,
                    createdAt,
                    updatedAt
                )
                VALUES (?, ?, ?, ?, ?)
                """.trimIndent(),
                arrayOf(
                    row.getLong("id"),
                    row.getString("name"),
                    row.getInt("isActive"),
                    row.getLong("createdAt"),
                    row.getLong("updatedAt")
                )
            )
        }
    }

    /*
     * =========================================================
     * INSERT SUBCATEGORIES
     * =========================================================
     */

    private fun insertSubcategories(
        db: SupportSQLiteDatabase,
        rows: JSONArray
    ) {

        for (index in 0 until rows.length()) {

            val row = rows.getJSONObject(index)

            db.execSQL(
                """
                INSERT INTO subcategories
                (
                    id,
                    categoryId,
                    name,
                    isActive,
                    sortOrder,
                    createdAt,
                    updatedAt
                )
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """.trimIndent(),
                arrayOf(
                    row.getLong("id"),
                    row.getLong("categoryId"),
                    row.getString("name"),
                    row.getInt("isActive"),
                    row.getInt("sortOrder"),
                    row.getLong("createdAt"),
                    row.getLong("updatedAt")
                )
            )
        }
    }

    /*
     * =========================================================
     * INSERT TRANSACTIONS
     * =========================================================
     *
     * accountId and categoryId are nullable in your entity.
     * Therefore, they must be restored using nullableLong().
     */

    private fun insertTransactions(
        db: SupportSQLiteDatabase,
        rows: JSONArray
    ) {

        for (index in 0 until rows.length()) {

            val row = rows.getJSONObject(index)

            db.execSQL(
                """
                INSERT INTO transactions
                (
                    id,
                    type,
                    amount,
                    accountId,
                    categoryId,
                    subcategoryId,
                    name,
                    transactionDate,
                    transactionTime,
                    paymentMethod,
                    note,
                    receiptPath,
                    createdAt,
                    updatedAt
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """.trimIndent(),
                arrayOf(
                    row.getLong("id"),
                    row.getString("type"),
                    row.getDouble("amount"),
                    nullableLong(row, "accountId"),
                    nullableLong(row, "categoryId"),
                    nullableLong(row, "subcategoryId"),
                    row.getString("name"),
                    row.getLong("transactionDate"),
                    row.getLong("transactionTime"),
                    row.getString("paymentMethod"),
                    nullableString(row, "note"),
                    nullableString(row, "receiptPath"),
                    row.getLong("createdAt"),
                    row.getLong("updatedAt")
                )
            )
        }
    }

    /*
     * =========================================================
     * BACKUP VALIDATION
     * =========================================================
     */

    private fun validateBackup(
        root: JSONObject
    ) {

        if (
            root.optString("format") != BACKUP_FORMAT
        ) {
            throw IOException(
                "This is not a Money Owner backup file."
            )
        }

        if (
            root.optInt("version", -1) != BACKUP_VERSION
        ) {
            throw IOException(
                "Unsupported backup version."
            )
        }

        val requiredTables = listOf(
            TABLE_ACCOUNTS,
            TABLE_CATEGORIES,
            TABLE_SUBCATEGORIES,
            TABLE_TRANSACTIONS,
            TABLE_PAYMENT_METHODS
        )

        requiredTables.forEach { tableName ->

            if (!root.has(tableName)) {

                throw IOException(
                    "Backup is missing table: $tableName"
                )
            }

            if (root.isNull(tableName)) {

                throw IOException(
                    "Backup table is empty or invalid: $tableName"
                )
            }
        }
    }

    /*
     * =========================================================
     * JSON NULL HELPERS
     * =========================================================
     */

    private fun nullableString(
        row: JSONObject,
        key: String
    ): String? {

        return if (
            !row.has(key) ||
            row.isNull(key)
        ) {
            null
        } else {
            row.getString(key)
        }
    }

    private fun nullableLong(
        row: JSONObject,
        key: String
    ): Long? {

        return if (
            !row.has(key) ||
            row.isNull(key)
        ) {
            null
        } else {
            row.getLong(key)
        }
    }

    /*
     * =========================================================
     * FILE READ / WRITE
     * =========================================================
     */

    private fun writeText(
        uri: Uri,
        text: String
    ) {

        context.contentResolver
            .openOutputStream(uri)
            ?.bufferedWriter()
            ?.use { writer ->

                writer.write(text)

            }
            ?: throw IOException(
                "Unable to open selected file for writing."
            )
    }

    private fun readText(
        uri: Uri
    ): String {

        return context.contentResolver
            .openInputStream(uri)
            ?.bufferedReader()
            ?.use { reader ->

                reader.readText()

            }
            ?: throw IOException(
                "Unable to read selected file."
            )
    }

    /*
 * =========================================================
 * CSV HELPERS
 * =========================================================
 */

    private fun formatCsvDate(
        timestamp: Long
    ): String {

        val formatter = java.text.SimpleDateFormat(
            "dd MMM yyyy",
            java.util.Locale.getDefault()
        )

        return formatter.format(
            java.util.Date(timestamp)
        )
    }

    private fun formatCsvTime(
        timestamp: Long
    ): String {

        val formatter = java.text.SimpleDateFormat(
            "hh:mm a",
            java.util.Locale.getDefault()
        )

        return formatter.format(
            java.util.Date(timestamp)
        )
    }

    private fun csv(
        value: Any
    ): String {

        return "\"" +
                value.toString()
                    .replace("\"", "\"\"") +
                "\""
    }

    private fun csvNullable(
        value: String?
    ): String {

        return csv(
            value ?: ""
        )
    }

    /*
     * =========================================================
     * CURSOR NULL-SAFE STRING HELPER
     * =========================================================
     */

    private fun Cursor.getStringOrNull(
        index: Int
    ): String? {

        return if (isNull(index)) {
            null
        } else {
            getString(index)
        }
    }
}
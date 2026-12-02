package com.pothan.personalfinance.data.local

enum class BackupSchedule(
    val displayName: String
) {
    MANUAL("Manual only"),
    DAILY("Every day"),
    WEEKLY("Every week"),
    MONTHLY("Every month"),
    YEARLY("Every year")
}
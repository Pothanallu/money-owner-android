package com.pothan.personalfinance

import android.app.Application
import com.pothan.personalfinance.data.local.DatabaseProvider

class MoneyOwnerApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize the local Room database when the app starts.
        DatabaseProvider.getDatabase(this)
    }
}
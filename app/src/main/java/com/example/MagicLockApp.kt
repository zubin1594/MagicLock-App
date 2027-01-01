package com.example

import android.app.Application
import com.example.util.CrashLogger

class MagicLockApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CrashLogger.install(this)
        // Razorpay Checkout is initialized lazily on payment launch to avoid spawning
        // a headless background WebView renderer process during Application cold start.
    }
}

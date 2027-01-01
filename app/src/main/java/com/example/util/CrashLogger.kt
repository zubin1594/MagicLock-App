package com.example.util

import android.content.Context
import java.io.PrintWriter
import java.io.StringWriter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SavedCrashReport(
    val timestamp: String,
    val exceptionType: String,
    val message: String,
    val topLocation: String,
    val stackTrace: String
) {
    fun formatForCopy(): String = buildString {
        appendLine("Magic Lock Crash Report ($timestamp)")
        appendLine("Exception: $exceptionType")
        if (message.isNotBlank()) appendLine("Message: $message")
        if (topLocation.isNotBlank()) appendLine("Location: $topLocation")
        appendLine()
        append(stackTrace)
    }
}

/**
 * Global uncaught exception handler that persists the last fatal crash
 * (exception class, message, top app file:line, and compact stack trace)
 * to SharedPreferences using synchronous commit() so the next launch can
 * display a readable frosted diagnostic dialog.
 */
object CrashLogger {
    private const val PREFS_NAME = "magic_lock_crash_logger_prefs"
    private const val KEY_HAS_CRASH = "has_pending_crash"
    private const val KEY_TIMESTAMP = "crash_timestamp"
    private const val KEY_TYPE = "crash_type"
    private const val KEY_MESSAGE = "crash_message"
    private const val KEY_LOCATION = "crash_location"
    private const val KEY_STACK = "crash_stack"

    @Volatile
    private var installed = false

    fun install(context: Context) {
        if (installed) return
        synchronized(this) {
            if (installed) return
            val appCtx = context.applicationContext
            val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
            Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
                runCatching {
                    saveCrash(appCtx, thread, throwable)
                }
                previousHandler?.uncaughtException(thread, throwable)
            }
            installed = true
        }
    }

    private fun saveCrash(context: Context, thread: Thread, throwable: Throwable) {
        val root = unwrapRootCause(throwable)
        val sw = StringWriter()
        throwable.printStackTrace(PrintWriter(sw))
        val fullStack = sw.toString().take(6000)

        val appFrame = (root.stackTrace.asList() + throwable.stackTrace.asList())
            .firstOrNull { it.className.startsWith("com.example") }
            ?: root.stackTrace.firstOrNull()
            ?: throwable.stackTrace.firstOrNull()

        val location = appFrame?.let {
            "${it.fileName ?: it.className}:${it.lineNumber} (${it.methodName})"
        }.orEmpty()

        val ts = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putBoolean(KEY_HAS_CRASH, true)
            .putString(KEY_TIMESTAMP, ts)
            .putString(KEY_TYPE, "${root.javaClass.simpleName} [${thread.name}]")
            .putString(KEY_MESSAGE, (root.message ?: throwable.message).orEmpty().take(500))
            .putString(KEY_LOCATION, location)
            .putString(KEY_STACK, fullStack)
            .commit()
    }

    private fun unwrapRootCause(t: Throwable): Throwable {
        var current: Throwable = t
        var guard = 0
        while (current.cause != null && current.cause !== current && guard < 10) {
            current = current.cause ?: break
            guard++
        }
        return current
    }

    fun getPendingCrash(context: Context): SavedCrashReport? {
        return runCatching {
            val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            if (!prefs.getBoolean(KEY_HAS_CRASH, false)) return null
            SavedCrashReport(
                timestamp = prefs.getString(KEY_TIMESTAMP, "").orEmpty(),
                exceptionType = prefs.getString(KEY_TYPE, "Unexpected Error").orEmpty(),
                message = prefs.getString(KEY_MESSAGE, "").orEmpty(),
                topLocation = prefs.getString(KEY_LOCATION, "").orEmpty(),
                stackTrace = prefs.getString(KEY_STACK, "").orEmpty()
            )
        }.getOrNull()
    }

    fun clearPendingCrash(context: Context) {
        runCatching {
            context.applicationContext
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .apply()
        }
    }
}

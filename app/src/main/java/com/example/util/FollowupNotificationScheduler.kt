package com.example.util

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

/**
 * Play-Policy-compliant local notification scheduler for Telecaller CRM follow-up dates.
 * Uses AlarmManager.setAndAllowWhileIdle (no restricted SCHEDULE_EXACT_ALARM permission).
 */
object FollowupNotificationScheduler {
    const val CHANNEL_ID = "telecaller_followups"
    const val CHANNEL_NAME = "Lead Follow-up Reminders"
    const val EXTRA_OPEN_TELECALLER_CRM = "extra_open_telecaller_crm"
    const val EXTRA_LEAD_ID = "extra_lead_id"
    const val EXTRA_LEAD_NAME = "extra_lead_name"
    const val EXTRA_LEAD_PHONE = "extra_lead_phone"
    const val EXTRA_LEAD_LOCATION = "extra_lead_location"
    const val EXTRA_FOLLOWUP_DISPLAY = "extra_followup_display"

    private const val TAG = "FollowupReminder"

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Alerts telecallers when a scheduled lead follow-up is due."
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    /**
     * Schedules a local reminder notification for the lead's follow-up date (IST).
     * Returns true if an alarm was scheduled, false if the follow-up is blank/past.
     */
    fun scheduleFollowupReminder(
        context: Context,
        leadId: Int,
        leadName: String,
        leadPhone: String,
        leadLocation: String,
        followupRaw: String
    ): Boolean {
        ensureChannel(context)
        val triggerAtMillis = LeadTimeUtils.computeFollowupTriggerMillisIst(followupRaw) ?: return false
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false

        val intent = Intent(context, FollowupNotificationReceiver::class.java).apply {
            action = "com.example.ACTION_LEAD_FOLLOWUP_REMINDER"
            putExtra(EXTRA_LEAD_ID, leadId)
            putExtra(EXTRA_LEAD_NAME, leadName.ifBlank { "CRM Lead" })
            putExtra(EXTRA_LEAD_PHONE, LeadContactUtils.formatPhoneForDisplay(leadPhone))
            putExtra(EXTRA_LEAD_LOCATION, leadLocation)
            putExtra(EXTRA_FOLLOWUP_DISPLAY, LeadTimeUtils.formatFollowupToIst(followupRaw))
        }

        val requestCode = 40_000 + (leadId.coerceAtLeast(1) % 20_000)
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getBroadcast(context, requestCode, intent, flags)

        return runCatching {
            alarmManager.cancel(pendingIntent)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            } else {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
            Log.d(TAG, "Scheduled follow-up reminder for lead #$leadId at ${LeadTimeUtils.formatMillisToIstDisplay(triggerAtMillis)}")
            true
        }.onFailure { err ->
            Log.e(TAG, "Failed to schedule follow-up reminder for lead #$leadId", err)
        }.getOrDefault(false)
    }

    fun cancelFollowupReminder(context: Context, leadId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, FollowupNotificationReceiver::class.java).apply {
            action = "com.example.ACTION_LEAD_FOLLOWUP_REMINDER"
        }
        val requestCode = 40_000 + (leadId.coerceAtLeast(1) % 20_000)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            runCatching { alarmManager.cancel(pendingIntent) }
        }
    }
}

class FollowupNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val safeIntent = intent ?: return
        val leadId = safeIntent.getIntExtra(FollowupNotificationScheduler.EXTRA_LEAD_ID, 0)
        val leadName = safeIntent.getStringExtra(FollowupNotificationScheduler.EXTRA_LEAD_NAME)
            ?.takeIf { it.isNotBlank() } ?: "CRM Lead"
        val leadPhone = safeIntent.getStringExtra(FollowupNotificationScheduler.EXTRA_LEAD_PHONE).orEmpty()
        val leadLocation = safeIntent.getStringExtra(FollowupNotificationScheduler.EXTRA_LEAD_LOCATION).orEmpty()
        val followupDisplay = safeIntent.getStringExtra(FollowupNotificationScheduler.EXTRA_FOLLOWUP_DISPLAY).orEmpty()

        FollowupNotificationScheduler.ensureChannel(context)

        if (!FollowupNotificationScheduler.hasNotificationPermission(context)) {
            return
        }

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(FollowupNotificationScheduler.EXTRA_OPEN_TELECALLER_CRM, true)
            putExtra(FollowupNotificationScheduler.EXTRA_LEAD_ID, leadId)
        }
        val tapPendingIntent = PendingIntent.getActivity(
            context,
            50_000 + (leadId.coerceAtLeast(1) % 20_000),
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val bodyText = buildString {
            if (leadPhone.isNotBlank() && leadPhone != "No phone number") {
                append(leadPhone)
            }
            if (leadLocation.isNotBlank()) {
                if (isNotEmpty()) append(" • ")
                append(leadLocation)
            }
            if (followupDisplay.isNotBlank()) {
                if (isNotEmpty()) append("\n")
                append("Scheduled: ").append(followupDisplay)
            }
            if (isEmpty()) {
                append("Tap to open Meta Ads CRM and follow up now.")
            }
        }

        val notification = NotificationCompat.Builder(context, FollowupNotificationScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_magic_lock_logo)
            .setContentTitle("Follow-up Due: $leadName")
            .setContentText(bodyText.lineSequence().firstOrNull().orEmpty())
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(tapPendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(
                60_000 + (leadId.coerceAtLeast(1) % 20_000),
                notification
            )
        }
    }
}

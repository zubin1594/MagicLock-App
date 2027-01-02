package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.ui.graphics.Color
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

/**
 * Canonical priority buckets for Telecaller CRM leads.
 */
object LeadPriority {
    const val HIGH = "High / Urgent"
    const val MODERATE = "Moderate"
    const val LOW = "Low / Normal"

    val allOptions = listOf(HIGH, MODERATE, LOW)

    fun normalize(raw: String?): String {
        val clean = raw.orEmpty().trim().lowercase(Locale.US)
        return when {
            clean.contains("high") || clean.contains("urgent") || clean == "p1" -> HIGH
            clean.contains("mod") || clean.contains("med") || clean == "p2" -> MODERATE
            clean.contains("low") || clean.contains("normal") || clean == "p3" -> LOW
            else -> LOW
        }
    }
}

/**
 * High-contrast full-card tint styling for CRM lead cards.
 * Keeps dark, crisp text on all three pastel card fills regardless of Light/Dark app theme.
 */
data class LeadCardTintPalette(
    val containerColor: Color,
    val borderColor: Color,
    val badgeBgColor: Color,
    val badgeTextColor: Color,
    val accentColor: Color,
    val titleColor: Color = Color(0xFF141619),
    val bodyColor: Color = Color(0xFF2D3136),
    val mutedColor: Color = Color(0xFF4F565E),
    val chipBgColor: Color = Color(0xE6FFFFFF),
    val categoryLabel: String
)

object LeadCardColors {
    // Soft Green — Contacted / Closed
    private val GreenBg = Color(0xFFE8F5E9)
    private val GreenAccent = Color(0xFF2E7D32)
    private val GreenBadgeBg = Color(0xFFC8E6C9)

    // Soft Red — Pending / Missed / Unattended / Overdue / High Priority
    private val RedBg = Color(0xFFFFEBEE)
    private val RedAccent = Color(0xFFC62828)
    private val RedBadgeBg = Color(0xFFFFCDD2)

    // Soft Yellow / Amber — Moderate Priority / Scheduled Upcoming Follow-up
    private val AmberBg = Color(0xFFFFF8E1)
    private val AmberAccent = Color(0xFFF9A825)
    private val AmberTextAccent = Color(0xFF8D5B00)
    private val AmberBadgeBg = Color(0xFFFFECB3)

    val dueTodayRedPalette = LeadCardTintPalette(
        containerColor = RedBg,
        borderColor = RedAccent,
        badgeBgColor = RedBadgeBg,
        badgeTextColor = RedAccent,
        accentColor = RedAccent,
        categoryLabel = "Due Today"
    )

    fun resolve(
        status: String?,
        priority: String?,
        nextFollowupAt: String?
    ): LeadCardTintPalette {
        val normStatus = status.orEmpty().trim().lowercase(Locale.US)
        val normPriority = LeadPriority.normalize(priority)
        val isDueOrOverdue = LeadTimeUtils.isFollowupDueTodayOrOverdueIst(nextFollowupAt)

        // 1. Closed / Contacted (unless an overdue follow-up is explicitly due today/past)
        val isClosed = normStatus == "closed won" || normStatus == "closed_won" ||
            normStatus == "won" || normStatus == "closed"
        val isContacted = normStatus == "contacted" || normStatus == "attended"
        if (isClosed) {
            return LeadCardTintPalette(
                containerColor = GreenBg,
                borderColor = GreenAccent,
                badgeBgColor = GreenBadgeBg,
                badgeTextColor = GreenAccent,
                accentColor = GreenAccent,
                categoryLabel = "Closed"
            )
        }

        // 2. Overdue or Today follow-up ALWAYS highlights soft red so callers act immediately
        if (isDueOrOverdue && normStatus != "lost") {
            return LeadCardTintPalette(
                containerColor = RedBg,
                borderColor = RedAccent,
                badgeBgColor = RedBadgeBg,
                badgeTextColor = RedAccent,
                accentColor = RedAccent,
                categoryLabel = if (LeadTimeUtils.isFollowupOverdueIst(nextFollowupAt)) "Overdue" else "Due Today"
            )
        }

        // 3. Moderate priority (when not closed and not overdue) -> Soft Yellow / Amber card
        if (normPriority == LeadPriority.MODERATE && normStatus != "lost") {
            return LeadCardTintPalette(
                containerColor = AmberBg,
                borderColor = AmberAccent,
                badgeBgColor = AmberBadgeBg,
                badgeTextColor = AmberTextAccent,
                accentColor = AmberTextAccent,
                categoryLabel = "Moderate"
            )
        }

        // 4. High / Urgent priority -> Soft Red card
        if (normPriority == LeadPriority.HIGH && normStatus != "lost") {
            return LeadCardTintPalette(
                containerColor = RedBg,
                borderColor = RedAccent,
                badgeBgColor = RedBadgeBg,
                badgeTextColor = RedAccent,
                accentColor = RedAccent,
                categoryLabel = "High Priority"
            )
        }

        // 5. Contacted -> Soft Green card
        if (isContacted) {
            return LeadCardTintPalette(
                containerColor = GreenBg,
                borderColor = GreenAccent,
                badgeBgColor = GreenBadgeBg,
                badgeTextColor = GreenAccent,
                accentColor = GreenAccent,
                categoryLabel = "Contacted"
            )
        }

        // 6. Scheduled future Follow-Up -> Soft Yellow / Amber card
        if (normStatus == "follow-up" || normStatus == "follow up" || normStatus == "followup" || normStatus == "follow_up") {
            return LeadCardTintPalette(
                containerColor = AmberBg,
                borderColor = AmberAccent,
                badgeBgColor = AmberBadgeBg,
                badgeTextColor = AmberTextAccent,
                accentColor = AmberTextAccent,
                categoryLabel = "Follow-Up"
            )
        }

        // 7. Pending / New / Unattended / Missed / Lost -> Soft Red card
        return LeadCardTintPalette(
            containerColor = RedBg,
            borderColor = RedAccent,
            badgeBgColor = RedBadgeBg,
            badgeTextColor = RedAccent,
            accentColor = RedAccent,
            categoryLabel = if (normStatus == "lost") "Missed / Lost" else "Pending"
        )
    }
}

/**
 * Strict Indian Standard Time (Asia/Kolkata) parser and formatter for all Telecaller / CRM timestamps.
 */
object LeadTimeUtils {
    val IST_ZONE: TimeZone = TimeZone.getTimeZone("Asia/Kolkata")
    private val UTC_ZONE: TimeZone = TimeZone.getTimeZone("UTC")

    private val isoUtcPatterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
        "yyyy-MM-dd'T'HH:mm:ssZ",
        "yyyy-MM-dd HH:mm:ss",
        "yyyy-MM-dd'T'HH:mm:ss",
        "yyyy-MM-dd HH:mm",
        "dd-MM-yyyy HH:mm:ss",
        "dd/MM/yyyy HH:mm:ss",
        "dd MMM yyyy, hh:mm a"
    )

    private val dateOnlyPatterns = listOf(
        "yyyy-MM-dd",
        "dd-MM-yyyy",
        "dd/MM/yyyy"
    )

    /**
     * Parses a server/UTC timestamp string into a [Date].
     * Backend timestamps without explicit offset (e.g. MySQL `yyyy-MM-dd HH:mm:ss`) are treated as UTC
     * so they convert accurately to IST (`Asia/Kolkata`, +05:30).
     */
    fun parseServerTimestamp(raw: String?, assumeUtcIfNoZone: Boolean = true): Date? {
        val text = raw?.trim().orEmpty()
        if (text.isBlank()) return null

        // Epoch seconds or milliseconds
        if (text.all { it.isDigit() } && (text.length == 10 || text.length == 13)) {
            val epoch = text.toLongOrNull() ?: return null
            val millis = if (text.length == 10) epoch * 1000L else epoch
            return Date(millis)
        }

        // Strip trailing " IST" if already formatted
        val cleaned = text.removeSuffix(" IST").trim()
        val hasExplicitZone = cleaned.endsWith("Z", ignoreCase = true) ||
            Regex(".*[+-]\\d{2}:?\\d{2}$").matches(cleaned)

        for (pattern in isoUtcPatterns) {
            runCatching {
                val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                    isLenient = false
                    timeZone = when {
                        hasExplicitZone -> UTC_ZONE
                        text.endsWith("IST", ignoreCase = true) -> IST_ZONE
                        assumeUtcIfNoZone -> UTC_ZONE
                        else -> IST_ZONE
                    }
                }
                sdf.parse(cleaned)
            }.getOrNull()?.let { return it }
        }

        // Fallback date-only strings (default to 09:00 AM IST)
        for (pattern in dateOnlyPatterns) {
            runCatching {
                val sdf = SimpleDateFormat(pattern, Locale.US).apply {
                    isLenient = false
                    timeZone = IST_ZONE
                }
                val parsed = sdf.parse(cleaned)
                if (parsed != null) {
                    val cal = Calendar.getInstance(IST_ZONE).apply {
                        time = parsed
                        set(Calendar.HOUR_OF_DAY, 9)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }
                    cal.time
                } else null
            }.getOrNull()?.let { return it }
        }

        return null
    }

    /**
     * Formats any incoming backend lead timestamp strictly to IST: e.g. "02 Jan 2027, 12:45 PM IST".
     */
    fun formatToIst(raw: String?, assumeUtcIfNoZone: Boolean = true): String {
        val text = raw?.trim().orEmpty()
        if (text.isBlank()) return ""
        val parsed = parseServerTimestamp(text, assumeUtcIfNoZone = assumeUtcIfNoZone) ?: return text
        val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).apply {
            timeZone = IST_ZONE
        }
        return "${formatter.format(parsed)} IST"
    }

    /**
     * Formats a scheduled follow-up date/time strictly in IST: e.g. "02 Jan 2027, 09:00 AM IST".
     * Local date-picker values (`yyyy-MM-dd` or `yyyy-MM-dd HH:mm`) are treated as IST directly;
     * ISO strings with `Z`/offset are converted to IST.
     */
    fun formatFollowupToIst(raw: String?): String {
        val text = raw?.trim().orEmpty()
        if (text.isBlank()) return ""
        val hasExplicitZone = text.endsWith("Z", ignoreCase = true) ||
            Regex(".*[+-]\\d{2}:?\\d{2}$").matches(text)
        return formatToIst(text, assumeUtcIfNoZone = hasExplicitZone)
    }

    fun formatMillisToIstDisplay(millis: Long): String {
        val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).apply {
            timeZone = IST_ZONE
        }
        return "${formatter.format(Date(millis))} IST"
    }

    fun formatMillisToStorageIst(millis: Long): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).apply {
            timeZone = IST_ZONE
        }
        return formatter.format(Date(millis))
    }

    fun nowIstStorageTimestamp(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).apply {
            timeZone = IST_ZONE
        }
        return formatter.format(Date())
    }

    fun nowIstDisplay(): String = formatMillisToIstDisplay(System.currentTimeMillis())

    fun todayIstDateKey(): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = IST_ZONE
        }
        return formatter.format(Date())
    }

    /**
     * Extracts the `yyyy-MM-dd` date key in IST (`Asia/Kolkata`) for any follow-up timestamp.
     */
    fun extractFollowupDateKeyIst(raw: String?): String? {
        val text = raw?.trim().orEmpty()
        if (text.isBlank()) return null

        // If it already starts with yyyy-MM-dd and has no UTC Z/offset, avoid shifting dates
        val hasExplicitZone = text.endsWith("Z", ignoreCase = true) ||
            Regex(".*[+-]\\d{2}:?\\d{2}$").matches(text)
        if (!hasExplicitZone && Regex("^\\d{4}-\\d{2}-\\d{2}.*").matches(text)) {
            return text.substring(0, 10)
        }

        val parsed = parseServerTimestamp(text, assumeUtcIfNoZone = hasExplicitZone) ?: return null
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = IST_ZONE
        }
        return formatter.format(parsed)
    }

    fun isFollowupDueTodayIst(raw: String?): Boolean {
        val key = extractFollowupDateKeyIst(raw) ?: return false
        return key == todayIstDateKey()
    }

    fun isFollowupOverdueIst(raw: String?): Boolean {
        val key = extractFollowupDateKeyIst(raw) ?: return false
        return key < todayIstDateKey()
    }

    fun isFollowupDueTodayOrOverdueIst(raw: String?): Boolean {
        val key = extractFollowupDateKeyIst(raw) ?: return false
        return key <= todayIstDateKey()
    }

    /**
     * Computes trigger epoch millis (in IST) for scheduling a follow-up local notification.
     * Defaults date-only follow-ups to 9:00 AM IST. If the chosen time is earlier today,
     * fires 5 seconds from now so the telecaller still receives a timely reminder.
     */
    fun computeFollowupTriggerMillisIst(raw: String?): Long? {
        val text = raw?.trim().orEmpty()
        if (text.isBlank()) return null
        val hasExplicitZone = text.endsWith("Z", ignoreCase = true) ||
            Regex(".*[+-]\\d{2}:?\\d{2}$").matches(text)
        val parsed = parseServerTimestamp(text, assumeUtcIfNoZone = hasExplicitZone) ?: return null
        val now = System.currentTimeMillis()
        val parsedMillis = parsed.time
        return when {
            parsedMillis > now -> parsedMillis
            isFollowupDueTodayIst(text) -> now + 5_000L
            else -> null
        }
    }

    /**
     * Builds a UTC-agnostic epoch millis representing year/month/day + hour/minute in IST.
     */
    fun buildIstMillisFromPicker(
        utcDatePickerMillis: Long,
        hourOfDayIst: Int = 9,
        minuteIst: Int = 0
    ): Long {
        val utcCal = Calendar.getInstance(UTC_ZONE).apply { timeInMillis = utcDatePickerMillis }
        val istCal = Calendar.getInstance(IST_ZONE).apply {
            set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
            set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
            set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, hourOfDayIst.coerceIn(0, 23))
            set(Calendar.MINUTE, minuteIst.coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return istCal.timeInMillis
    }
}

/**
 * Direct phone dialer and Indian WhatsApp (`https://wa.me/91<10-digit>`) helpers with clean fallbacks.
 */
object LeadContactUtils {

    /**
     * Extracts a clean 10-digit Indian phone number (stripping spaces, hyphens, leading `+91`, `91`, or `0`).
     */
    fun normalizeIndianTenDigitPhone(raw: String?): String {
        val digits = raw.orEmpty().filter { it.isDigit() }
        if (digits.isBlank()) return ""
        return when {
            digits.length == 10 -> digits
            digits.length == 12 && digits.startsWith("91") -> digits.substring(2)
            digits.length == 11 && digits.startsWith("0") -> digits.substring(1)
            digits.length > 10 && digits.startsWith("91") -> digits.takeLast(10)
            else -> digits
        }
    }

    /**
     * Formats phone for crisp display on CRM cards (e.g. "+91 98765 43210").
     */
    fun formatPhoneForDisplay(raw: String?): String {
        val clean = raw.orEmpty().trim()
        if (clean.isBlank()) return "No phone number"
        val ten = normalizeIndianTenDigitPhone(clean)
        return if (ten.length == 10) {
            "+91 ${ten.substring(0, 5)} ${ten.substring(5)}"
        } else {
            clean
        }
    }

    fun openDialer(context: Context, rawPhone: String?): Boolean {
        val cleanPhone = rawPhone.orEmpty().filter { it.isDigit() || it == '+' }.trim()
        if (cleanPhone.isBlank()) {
            Toast.makeText(context, "Phone number not available for this lead", Toast.LENGTH_SHORT).show()
            return false
        }
        return runCatching {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanPhone")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrElse {
            Toast.makeText(context, "Unable to open phone dialer", Toast.LENGTH_SHORT).show()
            false
        }
    }

    fun openWhatsAppIndia(context: Context, rawPhone: String?, prefillMessage: String? = null): Boolean {
        val tenDigit = normalizeIndianTenDigitPhone(rawPhone)
        if (tenDigit.isBlank()) {
            Toast.makeText(context, "Phone number not available for WhatsApp", Toast.LENGTH_SHORT).show()
            return false
        }
        val waNumber = if (tenDigit.length == 10) "91$tenDigit" else tenDigit
        val url = if (!prefillMessage.isNullOrBlank()) {
            val encoded = URLEncoder.encode(prefillMessage, "UTF-8")
            "https://wa.me/$waNumber?text=$encoded"
        } else {
            "https://wa.me/$waNumber"
        }
        return runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrElse {
            Toast.makeText(context, "WhatsApp is not installed on this device", Toast.LENGTH_SHORT).show()
            false
        }
    }
}

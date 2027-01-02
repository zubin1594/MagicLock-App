package com.example.ui.state

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.example.data.api.OrderItem
import com.razorpay.Checkout
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

const val FIXED_INSURANCE_RENEWAL_AMOUNT_INR = 149
const val FIXED_INSURANCE_RENEWAL_AMOUNT_PAISE = 14900
const val INSURANCE_RENEWAL_MIN_DAYS = 365L

data class InsuranceRenewalEligibility(
    val isEligible: Boolean,
    val daysSinceSale: Long?,
    val daysRemaining: Long,
    val validUntilDisplay: String,
    val eligibleDateDisplay: String
)

object InsuranceEligibilityChecker {
    private fun parseIsoDateStartOfDay(raw: String?): Calendar? {
        val clean = raw?.trim()?.take(10).orEmpty()
        if (clean.length < 10) return null
        return runCatching {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }
            val parsed: Date = sdf.parse(clean) ?: return@runCatching null
            Calendar.getInstance().apply {
                time = parsed
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        }.getOrNull()
    }

    private fun formatDisplayDate(cal: Calendar): String {
        return SimpleDateFormat("dd MMM yyyy", Locale.US).format(cal.time)
    }

    fun formatIsoToDisplay(raw: String?): String {
        val cal = parseIsoDateStartOfDay(raw) ?: return raw?.trim().orEmpty()
        return formatDisplayDate(cal)
    }

    /**
     * Checks whether at least 1 full year (365 days) has completed since the original sale/order date.
     */
    fun evaluate(order: OrderItem): InsuranceRenewalEligibility {
        val today = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val saleCal = parseIsoDateStartOfDay(order.orderDate)
            ?: parseIsoDateStartOfDay(order.startDate)
        val endCal = parseIsoDateStartOfDay(order.endDate)

        if (saleCal != null) {
            val diffMillis = today.timeInMillis - saleCal.timeInMillis
            val daysElapsed = TimeUnit.MILLISECONDS.toDays(diffMillis)
            val eligibleCal = (saleCal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, INSURANCE_RENEWAL_MIN_DAYS.toInt())
            }
            val validUntilCal = endCal ?: eligibleCal
            val remaining = (INSURANCE_RENEWAL_MIN_DAYS - daysElapsed).coerceAtLeast(0L)
            return InsuranceRenewalEligibility(
                isEligible = daysElapsed >= INSURANCE_RENEWAL_MIN_DAYS,
                daysSinceSale = daysElapsed,
                daysRemaining = remaining,
                validUntilDisplay = formatDisplayDate(validUntilCal),
                eligibleDateDisplay = formatDisplayDate(eligibleCal)
            )
        }

        if (endCal != null) {
            val remaining = TimeUnit.MILLISECONDS.toDays(endCal.timeInMillis - today.timeInMillis).coerceAtLeast(0L)
            val validText = formatDisplayDate(endCal)
            return InsuranceRenewalEligibility(
                isEligible = today.timeInMillis >= endCal.timeInMillis,
                daysSinceSale = null,
                daysRemaining = remaining,
                validUntilDisplay = validText,
                eligibleDateDisplay = validText
            )
        }

        return InsuranceRenewalEligibility(
            isEligible = true,
            daysSinceSale = null,
            daysRemaining = 0L,
            validUntilDisplay = "",
            eligibleDateDisplay = ""
        )
    }

    fun isAlreadyActiveServerError(message: String?): Boolean {
        val lower = message?.lowercase().orEmpty()
        return lower.contains("409") ||
            lower.contains("already marked as paid") ||
            lower.contains("already paid") ||
            lower.contains("already active") ||
            lower.contains("not eligible for renewal")
    }
}

enum class RazorpayFlowOrigin {
    GUEST,
    DEALER
}

data class RazorpayCheckoutPayload(
    val launchId: Long,
    val keyId: String,
    val razorpayOrderId: String,
    val amountPaise: Int,
    val currency: String,
    val customerName: String,
    val customerEmail: String,
    val customerPhone: String,
    val description: String
)

data class RazorpayPendingContext(
    val origin: RazorpayFlowOrigin,
    val orderId: Int? = null,
    val renewalId: String? = null,
    val razorpayOrderId: String = "",
    val policyNumber: String = "",
    val orderDate: String = "",
    val endDate: String = "",
    val pdfUrl: String = "",
    val pdfToken: String = "",
    val customerName: String = "",
    val customerEmail: String = "",
    val customerPhone: String = ""
)

data class RazorpayVerifiedReceipt(
    val origin: RazorpayFlowOrigin,
    val orderId: Int? = null,
    val renewalId: String? = null,
    val razorpayPaymentId: String,
    val paymentStatus: String = "PAID",
    val amountInr: Int = FIXED_INSURANCE_RENEWAL_AMOUNT_INR,
    val policyNumber: String = "",
    val endDate: String = "",
    val customerName: String = "",
    val customerEmail: String = "",
    val pdfUrl: String = "",
    val pdfToken: String = ""
)

sealed class RazorpayUiState {
    data object Idle : RazorpayUiState()
    data class CreatingOrder(val origin: RazorpayFlowOrigin) : RazorpayUiState()
    data class ReadyToLaunch(val payload: RazorpayCheckoutPayload) : RazorpayUiState()
    data class AwaitingCheckout(val origin: RazorpayFlowOrigin) : RazorpayUiState()
    data class Verifying(val origin: RazorpayFlowOrigin, val paymentId: String) : RazorpayUiState()
    data class Success(val receipt: RazorpayVerifiedReceipt) : RazorpayUiState()
    data class AlreadyActiveInsurance(
        val origin: RazorpayFlowOrigin,
        val customerName: String = "",
        val policyNumber: String = "",
        val validUntil: String = "",
        val eligibleDate: String = ""
    ) : RazorpayUiState()
    data class Error(
        val origin: RazorpayFlowOrigin,
        val message: String,
        val canRetry: Boolean = true,
        val statusBadge: String = "FAILED"
    ) : RazorpayUiState()
}

object RazorpayCheckoutLauncher {

    fun findActivity(context: Context): Activity? {
        var current: Context? = context
        while (current is ContextWrapper) {
            if (current is Activity) return current
            current = current.baseContext
        }
        return current as? Activity
    }

    fun openCheckout(
        activity: Activity,
        payload: RazorpayCheckoutPayload,
        themeColor: Color
    ): Result<Unit> {
        return try {
            val checkout = Checkout()
            checkout.setKeyID(payload.keyId)

            val rgbHex = String.format("#%06X", 0xFFFFFF and themeColor.toArgb())
            val options = JSONObject().apply {
                put("name", "Magic Lock")
                put("description", payload.description.ifBlank { "Magic Lock Insurance Renewal" })
                put("order_id", payload.razorpayOrderId)
                put("currency", payload.currency.ifBlank { "INR" })
                put("amount", payload.amountPaise)
                put("method", JSONObject().apply {
                    put("upi", true)
                    put("card", true)
                    put("netbanking", true)
                    put("wallet", true)
                })
                put("retry", JSONObject().apply {
                    put("enabled", true)
                    put("max_count", 2)
                })
                put("theme", JSONObject().apply {
                    put("color", rgbHex)
                })
                put("prefill", JSONObject().apply {
                    if (payload.customerEmail.isNotBlank()) {
                        put("email", payload.customerEmail.trim())
                    }
                    val digits = payload.customerPhone.filter { it.isDigit() }
                    if (digits.isNotBlank()) {
                        val normalizedPhone = if (digits.length >= 10) digits.takeLast(10) else digits
                        put("contact", normalizedPhone)
                    }
                })
            }

            checkout.open(activity, options)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun parseErrorMessage(code: Int, rawResponse: String?, isHindi: Boolean = false): String {
        val trimmed = rawResponse?.trim().orEmpty()
        if (code == Checkout.PAYMENT_CANCELED) {
            return if (isHindi) {
                "भुगतान रद्द किया गया। आपकी दर्ज जानकारी सुरक्षित है — आप दोबारा प्रयास कर सकते हैं।"
            } else {
                "Payment was cancelled. Your entered details are saved — tap Retry Payment to continue."
            }
        }
        if (code == Checkout.NETWORK_ERROR) {
            return if (isHindi) {
                "नेटवर्क त्रुटि के कारण भुगतान पूरा नहीं हो सका। कृपया इंटरनेट जांचें और पुनः प्रयास करें।"
            } else {
                "Network error during payment. Please check your connection and retry."
            }
        }
        if (trimmed.startsWith("{")) {
            val parsed = runCatching {
                val root = JSONObject(trimmed)
                val errObj = root.optJSONObject("error")
                errObj?.optString("description")?.takeIf { it.isNotBlank() }
                    ?: errObj?.optString("reason")?.takeIf { it.isNotBlank() }
                    ?: root.optString("description").takeIf { it.isNotBlank() }
                    ?: root.optString("message").takeIf { it.isNotBlank() }
            }.getOrNull()
            if (!parsed.isNullOrBlank()) {
                return parsed
            }
        }
        if (trimmed.isNotBlank() && trimmed.length <= 180) {
            return trimmed
        }
        return if (isHindi) {
            "भुगतान पूरा नहीं हो सका (कोड $code)। कृपया पुनः प्रयास करें।"
        } else {
            "Payment could not be completed (code $code). Please tap Retry Payment."
        }
    }
}

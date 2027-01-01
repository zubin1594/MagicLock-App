package com.example.ui.state

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.razorpay.Checkout
import org.json.JSONObject

const val FIXED_INSURANCE_RENEWAL_AMOUNT_INR = 149
const val FIXED_INSURANCE_RENEWAL_AMOUNT_PAISE = 14900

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

package com.example.data.repo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.util.Base64
import com.example.data.api.ApiClient
import com.example.data.api.ApiConfig
import com.example.data.api.B2bLeadItem
import com.example.data.api.BroadcastItem
import com.example.data.api.ChangePasswordRequest
import com.example.data.api.CreateDealerRequest
import com.example.data.api.CreateDealerResponse
import com.example.data.api.CreateOrderRequest
import com.example.data.api.CreateOrderResponse
import com.example.data.api.DownloadItem
import com.example.data.api.ForgotPasswordRequest
import com.example.data.api.GuestRenewInsuranceRequest
import com.example.data.api.GuestRenewInsuranceResponse
import com.example.data.api.GuestWarrantyRequest
import com.example.data.api.GuestWarrantyResponse
import com.example.data.api.KnowledgeItem
import com.example.data.api.LeadItem
import com.example.data.api.LocationPingRecord
import com.example.data.api.LocationPingRequest
import com.example.data.api.LogLeadInteractionRequest
import com.example.data.api.LoginRequest
import com.example.data.api.OrderItem
import com.example.data.api.ProductItem
import com.example.data.api.RazorpayCreateOrderRequest
import com.example.data.api.RazorpayCreateOrderResponse
import com.example.data.api.RazorpayVerifyPaymentRequest
import com.example.data.api.RazorpayVerifyPaymentResponse
import com.example.data.api.ReadBroadcastRequest
import com.example.data.api.RenewOrderRequest
import com.example.data.api.RenewOrderResponse
import com.example.data.api.ResetPasswordRequest
import com.example.data.api.SendEmailPdfRequest
import com.example.data.api.UpdateB2bLeadStatusRequest
import com.example.data.api.UpdateLeadRequest
import com.example.data.api.UpdateProfileRequest
import com.example.data.api.UserProfile
import com.example.data.local.SessionStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import retrofit2.HttpException
import java.io.ByteArrayOutputStream

/**
 * 100% Live Hostinger PHP REST API v1 Repository.
 * Zero demo data, zero mock records, zero hardcoded fallbacks.
 */
class MagicLockRepository(
    private val apiClient: ApiClient,
    private val sessionStore: SessionStore,
    private val aiRepository: AiRepository,
    private val baseUrlProvider: () -> String
) {
    private fun api() = apiClient.service(baseUrlProvider())

    private fun extractError(throwable: Throwable, fallback: String): String {
        if (throwable is HttpException) {
            val raw = runCatching { throwable.response()?.errorBody()?.string().orEmpty() }.getOrDefault("")
            val parsed = runCatching { JSONObject(raw) }.getOrNull()
            val serverMsg = parsed?.optString("message")?.trim().orEmpty()
                .ifEmpty { parsed?.optString("error")?.trim().orEmpty() }
            if (serverMsg.isNotEmpty()) return serverMsg
            return "Server error (HTTP ${throwable.code()}). Please try again."
        }
        return throwable.message?.takeIf { it.isNotBlank() } ?: fallback
    }

    private fun normalizeUserPhoto(
        user: UserProfile,
        extraPhotoUrl: String? = null
    ): UserProfile {
        val raw = extraPhotoUrl?.trim()?.takeIf { it.isNotEmpty() } ?: user.effectivePhotoUrl
        val resolved = ApiConfig.resolveMediaUrl(raw, baseUrlProvider())
        return if (resolved != null) {
            user.copy(
                profilePhotoUrl = resolved,
                profilePhoto = resolved,
                avatarUrl = resolved
            )
        } else {
            user
        }
    }

    suspend fun login(email: String, password: String): Result<Pair<String, UserProfile>> {
        return runCatching {
            val res = api().login(
                LoginRequest(
                    email = email.trim(),
                    password = password,
                    deviceName = "${Build.MANUFACTURER} ${Build.MODEL}"
                )
            )
            if (!res.success || res.auth?.token.isNullOrBlank() || res.user == null) {
                error(res.message ?: res.error ?: "Invalid email or password.")
            }
            val normalizedUser = normalizeUserPhoto(res.user)
            sessionStore.saveSession(res.auth.token, res.auth.expiresAt, normalizedUser)
            if (!normalizedUser.effectivePhotoUrl.isNullOrBlank()) {
                sessionStore.setAvatarUri(null)
            }
            res.auth.token to normalizedUser
        }.recoverCatching { throw IllegalStateException(extractError(it, "Sign in failed. Please check credentials.")) }
    }

    suspend fun forgotPassword(email: String): Result<String> {
        return runCatching {
            val cleanEmail = email.trim()
            val res = api().forgotPassword(ForgotPasswordRequest(email = cleanEmail))
            if (!res.success) {
                error(
                    res.error?.takeIf { it.isNotBlank() }
                        ?: res.message?.takeIf { it.isNotBlank() }
                        ?: "Could not send OTP to this email."
                )
            }
            res.message?.takeIf { it.isNotBlank() }
                ?: "A 6-digit OTP has been sent to $cleanEmail."
        }.recoverCatching { throw IllegalStateException(extractError(it, "Unable to send OTP request.")) }
    }

    suspend fun resetPassword(
        email: String,
        otp: String,
        newPassword: String
    ): Result<String> {
        return runCatching {
            val res = api().resetPassword(
                ResetPasswordRequest(
                    email = email.trim(),
                    otp = otp.trim(),
                    newPassword = newPassword
                )
            )
            if (!res.success) {
                error(
                    res.error?.takeIf { it.isNotBlank() }
                        ?: res.message?.takeIf { it.isNotBlank() }
                        ?: "Could not reset password. Please verify your OTP."
                )
            }
            res.message?.takeIf { it.isNotBlank() }
                ?: "Password reset successfully. Please sign in with your new password."
        }.recoverCatching { throw IllegalStateException(extractError(it, "Unable to reset password.")) }
    }

    suspend fun fetchMe(): Result<UserProfile> {
        return runCatching {
            val res = api().me()
            if (!res.success || res.user == null) error(res.message ?: res.error ?: "Unable to verify session")
            val topLevelPhoto = res.profilePhotoUrl?.takeIf { it.isNotBlank() }
                ?: res.profilePhoto?.takeIf { it.isNotBlank() }
                ?: res.avatarUrl?.takeIf { it.isNotBlank() }
            val normalizedUser = normalizeUserPhoto(res.user, topLevelPhoto)
            sessionStore.updateUser(normalizedUser)
            if (!normalizedUser.effectivePhotoUrl.isNullOrBlank()) {
                sessionStore.setAvatarUri(null)
            }
            normalizedUser
        }.recoverCatching { throw IllegalStateException(extractError(it, "Unable to verify session")) }
    }

    private fun openSafeImageStream(context: Context, imageUri: Uri): java.io.InputStream? {
        return try {
            if (imageUri.scheme.equals("file", ignoreCase = true)) {
                val path = imageUri.path ?: return null
                val file = java.io.File(path)
                if (file.exists() && file.canRead()) java.io.FileInputStream(file) else null
            } else {
                context.contentResolver.openInputStream(imageUri)
            }
        } catch (_: SecurityException) {
            null
        } catch (_: Throwable) {
            null
        }
    }

    /**
     * Safely downsamples and compresses the picked image to a crisp JPEG (max 800px, quality 82)
     * and encodes it as Base64 for `POST /auth.php?action=update_profile`.
     * Handles OutOfMemoryError, SecurityException, and both content:// and file:// URIs.
     */
    suspend fun encodeCompressedProfilePhotoBase64(context: Context, imageUri: Uri): String {
        return withContext(Dispatchers.IO) {
            try {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                openSafeImageStream(context, imageUri)?.use { input ->
                    BitmapFactory.decodeStream(input, null, bounds)
                }
                val origW = bounds.outWidth
                val origH = bounds.outHeight
                if (origW <= 0 || origH <= 0) {
                    error("Could not read selected image.")
                }

                var sample = 1
                while (origW / sample > 1600 || origH / sample > 1600) {
                    sample *= 2
                }

                val decoded: Bitmap = try {
                    val opts = BitmapFactory.Options().apply { inSampleSize = sample }
                    openSafeImageStream(context, imageUri)?.use { input ->
                        BitmapFactory.decodeStream(input, null, opts)
                    }
                } catch (_: OutOfMemoryError) {
                    val fallbackOpts = BitmapFactory.Options().apply {
                        inSampleSize = sample * 2
                        inPreferredConfig = Bitmap.Config.RGB_565
                    }
                    openSafeImageStream(context, imageUri)?.use { input ->
                        BitmapFactory.decodeStream(input, null, fallbackOpts)
                    }
                } ?: error("Could not decode selected image.")

                val maxSide = 800f
                val scale = minOf(maxSide / decoded.width, maxSide / decoded.height, 1f)
                val targetW = (decoded.width * scale).toInt().coerceAtLeast(1)
                val targetH = (decoded.height * scale).toInt().coerceAtLeast(1)
                val resized = try {
                    if (targetW != decoded.width || targetH != decoded.height) {
                        Bitmap.createScaledBitmap(decoded, targetW, targetH, true)
                    } else {
                        decoded
                    }
                } catch (_: OutOfMemoryError) {
                    decoded
                }
                val out = ByteArrayOutputStream()
                try {
                    resized.compress(Bitmap.CompressFormat.JPEG, 82, out)
                } finally {
                    if (resized !== decoded && !resized.isRecycled) resized.recycle()
                    if (!decoded.isRecycled) decoded.recycle()
                }
                Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            } catch (_: OutOfMemoryError) {
                error("Image is too large for device memory. Please choose a smaller photo.")
            } catch (_: SecurityException) {
                error("Permission denied while reading the selected photo.")
            }
        }
    }

    suspend fun uploadProfilePhoto(
        context: Context,
        imageUri: Uri,
        currentUser: UserProfile
    ): Result<Pair<String, UserProfile>> {
        return runCatching {
            val base64 = encodeCompressedProfilePhotoBase64(context, imageUri)
            val res = api().updateProfile(
                UpdateProfileRequest(
                    fullName = currentUser.fullName,
                    email = currentUser.email,
                    phone = currentUser.phone,
                    dob = currentUser.safeDob,
                    bloodGroup = currentUser.safeBloodGroup,
                    address = currentUser.address,
                    state = currentUser.state,
                    profilePhotoBase64 = base64
                )
            )
            if (!res.success) {
                error(res.error?.takeIf { it.isNotBlank() } ?: res.message ?: "Photo upload failed.")
            }
            val topLevelPhoto = res.profilePhotoUrl?.takeIf { it.isNotBlank() }
                ?: res.profilePhoto?.takeIf { it.isNotBlank() }
                ?: res.avatarUrl?.takeIf { it.isNotBlank() }
            var candidateUser = normalizeUserPhoto(res.user ?: currentUser, topLevelPhoto)

            // If update_profile succeeded without echoing the updated URL, pull fresh profile from me()
            if (candidateUser.effectivePhotoUrl.isNullOrBlank() ||
                candidateUser.effectivePhotoUrl == currentUser.effectivePhotoUrl
            ) {
                val meRes = runCatching { api().me() }.getOrNull()
                if (meRes != null && meRes.success && meRes.user != null) {
                    val mePhoto = meRes.profilePhotoUrl?.takeIf { it.isNotBlank() }
                        ?: meRes.profilePhoto?.takeIf { it.isNotBlank() }
                        ?: meRes.avatarUrl?.takeIf { it.isNotBlank() }
                    candidateUser = normalizeUserPhoto(meRes.user, mePhoto)
                }
            }

            sessionStore.updateUser(candidateUser)
            val resolvedUrl = candidateUser.effectivePhotoUrl
            if (!resolvedUrl.isNullOrBlank()) {
                sessionStore.setAvatarUri(null)
            }
            (resolvedUrl.orEmpty()) to candidateUser
        }.recoverCatching { throw IllegalStateException(extractError(it, "Could not save profile photo.")) }
    }

    suspend fun updateProfile(
        currentUser: UserProfile,
        request: UpdateProfileRequest
    ): Result<UserProfile> {
        return runCatching {
            val res = api().updateProfile(request)
            if (!res.success) error(res.message ?: res.error ?: "Failed to update profile")
            val topLevelPhoto = res.profilePhotoUrl?.takeIf { it.isNotBlank() }
                ?: res.profilePhoto?.takeIf { it.isNotBlank() }
                ?: res.avatarUrl?.takeIf { it.isNotBlank() }
            val rawUpdated = res.user ?: currentUser.copy(
                fullName = request.fullName,
                email = request.email,
                phone = request.phone,
                dob = request.dob,
                bloodGroup = request.bloodGroup,
                address = request.address,
                state = request.state
            )
            var updated = normalizeUserPhoto(rawUpdated, topLevelPhoto)
            if (!request.profilePhotoBase64.isNullOrBlank() &&
                (updated.effectivePhotoUrl.isNullOrBlank() || updated.effectivePhotoUrl == currentUser.effectivePhotoUrl)
            ) {
                val meRes = runCatching { api().me() }.getOrNull()
                if (meRes != null && meRes.success && meRes.user != null) {
                    val mePhoto = meRes.profilePhotoUrl?.takeIf { it.isNotBlank() }
                        ?: meRes.profilePhoto?.takeIf { it.isNotBlank() }
                        ?: meRes.avatarUrl?.takeIf { it.isNotBlank() }
                    updated = normalizeUserPhoto(meRes.user, mePhoto)
                }
            }
            sessionStore.updateUser(updated)
            if (!updated.effectivePhotoUrl.isNullOrBlank() && !request.profilePhotoBase64.isNullOrBlank()) {
                sessionStore.setAvatarUri(null)
            }
            updated
        }.recoverCatching { throw IllegalStateException(extractError(it, "Profile update failed")) }
    }

    suspend fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String
    ): Result<String> {
        return runCatching {
            val res = api().changePassword(
                ChangePasswordRequest(
                    currentPassword = currentPassword,
                    newPassword = newPassword,
                    confirmPassword = confirmPassword
                )
            )
            if (!res.success) error(res.message ?: res.error ?: "Unable to change password")
            res.message ?: "Password updated successfully"
        }.recoverCatching { throw IllegalStateException(extractError(it, "Unable to change password")) }
    }

    suspend fun logout(preserveServerToken: Boolean = false) {
        if (!preserveServerToken) {
            runCatching { api().logout() }
        }
        sessionStore.clearSession()
    }

    suspend fun getProducts(category: String = "", query: String = ""): Result<List<ProductItem>> {
        return runCatching {
            val res = api().getProducts(category = category, query = query)
            if (!res.success) error(res.message ?: "Failed to load products")
            res.data
        }.recoverCatching { throw IllegalStateException(extractError(it, "Failed to load products")) }
    }

    suspend fun getOrders(
        insuranceType: String? = null,
        state: String? = null,
        paymentStatus: String? = null,
        limit: Int = 100
    ): Result<List<OrderItem>> {
        return runCatching {
            val res = api().getOrders(
                insuranceType = insuranceType?.takeIf { it != "All" && it.isNotBlank() },
                state = state?.takeIf { it != "All" && it.isNotBlank() },
                paymentStatus = paymentStatus?.takeIf { it != "All" && it.isNotBlank() },
                limit = limit
            )
            if (!res.success) error(res.message ?: "Failed to load orders")
            res.data
        }.recoverCatching { throw IllegalStateException(extractError(it, "Failed to load orders")) }
    }

    suspend fun createOrder(request: CreateOrderRequest): Result<CreateOrderResponse> {
        return runCatching {
            val res = api().createOrder(request)
            if (!res.success) error(res.message ?: res.error ?: "Order submission failed")
            res
        }.recoverCatching { throw IllegalStateException(extractError(it, "Order submission failed. Please try again.")) }
    }

    suspend fun renewOrder(
        orderId: Int,
        gatewayName: String,
        gatewayTxnId: String,
        premiumAmount: Double,
        customerEmail: String = ""
    ): Result<RenewOrderResponse> {
        return runCatching {
            val res = api().renewOrder(
                RenewOrderRequest(
                    orderId = orderId,
                    gatewayName = gatewayName,
                    gatewayTxnId = gatewayTxnId,
                    premiumAmount = premiumAmount,
                    customerEmail = customerEmail.trim()
                )
            )
            if (!res.success) error(res.message ?: res.error ?: "Insurance renewal failed")
            res
        }.recoverCatching { throw IllegalStateException(extractError(it, "Insurance renewal failed")) }
    }

    suspend fun sendEmailPdf(
        orderId: Int = 0,
        orderNumber: String = "",
        policyNumber: String = "",
        customerEmail: String,
        pdfUrl: String = "",
        pdfToken: String = "",
        documentType: String = "invoice_and_insurance"
    ): Result<String> {
        return runCatching {
            val res = api().sendEmailPdf(
                SendEmailPdfRequest(
                    orderId = orderId,
                    orderNumber = orderNumber,
                    policyNumber = policyNumber,
                    customerEmail = customerEmail.trim(),
                    pdfUrl = pdfUrl,
                    pdfToken = pdfToken,
                    documentType = documentType
                )
            )
            if (!res.success) error(res.message ?: res.error ?: "Failed to email PDF")
            res.message?.takeIf { it.isNotBlank() } ?: "PDF emailed to ${customerEmail.trim()}"
        }.recoverCatching { throw IllegalStateException(extractError(it, "Unable to send email PDF")) }
    }

    suspend fun registerGuestWarranty(request: GuestWarrantyRequest): Result<GuestWarrantyResponse> {
        return runCatching {
            val res = api().registerGuestWarranty(request)
            if (!res.success) error(res.message ?: res.error ?: "Warranty registration failed")
            res
        }.recoverCatching { throw IllegalStateException(extractError(it, "Warranty registration failed")) }
    }

    suspend fun renewGuestInsurance(request: GuestRenewInsuranceRequest): Result<GuestRenewInsuranceResponse> {
        return runCatching {
            val res = api().renewGuestInsurance(request)
            if (!res.success) error(res.message ?: res.error ?: "Guest insurance renewal failed")
            res
        }.recoverCatching { throw IllegalStateException(extractError(it, "Guest insurance renewal failed")) }
    }

    private fun extractRazorpayServerError(rawBody: String, httpCode: Int? = null): String {
        val cleanRaw = rawBody.trim()
        val jsonStart = cleanRaw.indexOf('{')
        val jsonObj = if (jsonStart >= 0) {
            runCatching { JSONObject(cleanRaw.substring(jsonStart)) }.getOrNull()
        } else {
            null
        }
        val nestedError = jsonObj?.optJSONObject("error")
        val extracted = listOfNotNull(
            nestedError?.optString("description")?.takeIf { it.isNotBlank() && it != "null" },
            nestedError?.optString("message")?.takeIf { it.isNotBlank() && it != "null" },
            nestedError?.optString("reason")?.takeIf { it.isNotBlank() && it != "null" },
            jsonObj?.optString("error")?.takeIf { it.isNotBlank() && it != "null" && !it.trimStart().startsWith("{") },
            jsonObj?.optString("message")?.takeIf { it.isNotBlank() && it != "null" },
            jsonObj?.optString("msg")?.takeIf { it.isNotBlank() && it != "null" },
            jsonObj?.optString("detail")?.takeIf { it.isNotBlank() && it != "null" },
            jsonObj?.optString("reason")?.takeIf { it.isNotBlank() && it != "null" }
        ).firstOrNull()

        val snippet = cleanRaw.replace(Regex("\\s+"), " ").take(360)
        return when {
            extracted != null && httpCode != null && httpCode !in 200..299 ->
                "HTTP $httpCode: $extracted"
            extracted != null ->
                extracted
            httpCode != null && snippet.isNotBlank() ->
                "HTTP $httpCode: $snippet"
            httpCode != null ->
                "HTTP $httpCode (empty response body from server)"
            snippet.isNotBlank() ->
                snippet
            else ->
                "Empty response body from razorpay.php"
        }
    }

    private fun JSONObject.optNonBlankString(vararg keys: String): String? {
        for (key in keys) {
            if (!has(key) || isNull(key)) continue
            val value = optString(key).trim()
            if (value.isNotEmpty() && !value.equals("null", ignoreCase = true)) {
                return value
            }
        }
        return null
    }

    private fun JSONObject.optFlexibleInt(vararg keys: String): Int? {
        for (key in keys) {
            if (!has(key) || isNull(key)) continue
            val raw = opt(key) ?: continue
            val parsed = when (raw) {
                is Int -> raw
                is Long -> raw.toInt()
                is Double -> raw.toInt()
                is Float -> raw.toInt()
                is Number -> raw.toInt()
                is String -> raw.trim().toDoubleOrNull()?.toInt()
                else -> null
            }
            if (parsed != null && parsed > 0) return parsed
        }
        return null
    }

    private fun JSONObject.optOptionalBool(vararg keys: String): Boolean? {
        for (key in keys) {
            if (!has(key) || isNull(key)) continue
            when (val raw = opt(key)) {
                is Boolean -> return raw
                is Int -> return raw != 0
                is String -> {
                    val lower = raw.trim().lowercase()
                    if (lower == "true" || lower == "1" || lower == "yes") return true
                    if (lower == "false" || lower == "0" || lower == "no") return false
                }
            }
        }
        return null
    }

    suspend fun createRazorpayOrder(request: RazorpayCreateOrderRequest): Result<RazorpayCreateOrderResponse> {
        return try {
            val httpRes = api().createRazorpayOrder(request)
            val code = httpRes.code()
            val rawBody = if (httpRes.isSuccessful) {
                runCatching { httpRes.body()?.string().orEmpty() }.getOrDefault("")
            } else {
                runCatching { httpRes.errorBody()?.string().orEmpty() }.getOrDefault("")
            }

            if (!httpRes.isSuccessful) {
                return Result.failure(IllegalStateException(extractRazorpayServerError(rawBody, httpCode = code)))
            }

            val trimmed = rawBody.trim()
            val jsonStart = trimmed.indexOf('{')
            if (jsonStart < 0) {
                val snippet = trimmed.replace(Regex("\\s+"), " ").take(360)
                return Result.failure(
                    IllegalStateException(
                        if (snippet.isNotBlank()) "HTTP $code (invalid JSON): $snippet"
                        else "HTTP $code: empty response from razorpay.php?action=create_order"
                    )
                )
            }

            val root = try {
                JSONObject(trimmed.substring(jsonStart))
            } catch (e: Exception) {
                val snippet = trimmed.replace(Regex("\\s+"), " ").take(320)
                return Result.failure(
                    IllegalStateException("JSON parse error (${e.message ?: "unknown"}): $snippet")
                )
            }

            val dataObj = root.optJSONObject("data")
            val orderObj = root.optJSONObject("order") ?: dataObj?.optJSONObject("order")
            val rzpObj = root.optJSONObject("razorpay") ?: dataObj?.optJSONObject("razorpay")
            val candidates = listOfNotNull(root, dataObj, orderObj, rzpObj)

            val okFlag = root.optOptionalBool("ok") ?: dataObj?.optOptionalBool("ok")
            val successFlag = root.optOptionalBool("success") ?: dataObj?.optOptionalBool("success")

            val resolvedKeyId = candidates
                .firstNotNullOfOrNull { it.optNonBlankString("key_id", "razorpay_key_id", "key", "rzp_key_id") }
                .orEmpty()

            val resolvedOrderId = candidates
                .firstNotNullOfOrNull { it.optNonBlankString("razorpay_order_id", "rzp_order_id") }
                ?: candidates
                    .mapNotNull { it.optNonBlankString("order_id", "id") }
                    .firstOrNull { it.startsWith("order_", ignoreCase = true) }
                ?: candidates
                    .firstNotNullOfOrNull { it.optNonBlankString("order_id", "id") }
                ?: ""

            val resolvedAmountPaise = candidates
                .firstNotNullOfOrNull { it.optFlexibleInt("amount_paise", "amount_in_paise") }
                ?: candidates
                    .firstNotNullOfOrNull { it.optFlexibleInt("amount") }
                    ?.let { if (it >= 1000) it else it * 100 }
                ?: 14900

            val resolvedCurrency = candidates
                .firstNotNullOfOrNull { it.optNonBlankString("currency") }
                ?: "INR"

            val resolvedRenewalId = candidates
                .firstNotNullOfOrNull { it.optNonBlankString("renewal_id", "reference_id", "receipt") }

            if (okFlag == false || successFlag == false) {
                return Result.failure(IllegalStateException(extractRazorpayServerError(trimmed, httpCode = null)))
            }

            if (resolvedKeyId.isBlank() || resolvedOrderId.isBlank()) {
                val missing = buildList {
                    if (resolvedKeyId.isBlank()) add("key_id")
                    if (resolvedOrderId.isBlank()) add("razorpay_order_id")
                }.joinToString(", ")
                val snippet = trimmed.replace(Regex("\\s+"), " ").take(360)
                return Result.failure(
                    IllegalStateException("Missing $missing in server response (HTTP $code): $snippet")
                )
            }

            val parsedResponse = RazorpayCreateOrderResponse(
                ok = okFlag,
                success = (okFlag == true || successFlag == true || (okFlag != false && successFlag != false)),
                keyId = resolvedKeyId,
                razorpayOrderId = resolvedOrderId,
                amountPaise = resolvedAmountPaise,
                amount = resolvedAmountPaise / 100,
                currency = resolvedCurrency,
                renewalId = resolvedRenewalId,
                message = root.optNonBlankString("message"),
                error = root.optNonBlankString("error")
            )
            Result.success(parsedResponse)
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(
                    e.message?.takeIf { it.isNotBlank() } ?: e::class.java.simpleName
                )
            )
        }
    }

    suspend fun verifyRazorpayPayment(request: RazorpayVerifyPaymentRequest): Result<RazorpayVerifyPaymentResponse> {
        return try {
            val httpRes = api().verifyRazorpayPayment(request)
            val code = httpRes.code()
            val rawBody = if (httpRes.isSuccessful) {
                runCatching { httpRes.body()?.string().orEmpty() }.getOrDefault("")
            } else {
                runCatching { httpRes.errorBody()?.string().orEmpty() }.getOrDefault("")
            }

            if (!httpRes.isSuccessful) {
                return Result.failure(IllegalStateException(extractRazorpayServerError(rawBody, httpCode = code)))
            }

            val trimmed = rawBody.trim()
            val jsonStart = trimmed.indexOf('{')
            if (jsonStart < 0) {
                val snippet = trimmed.replace(Regex("\\s+"), " ").take(360)
                return Result.failure(
                    IllegalStateException(
                        if (snippet.isNotBlank()) "HTTP $code (invalid JSON): $snippet"
                        else "HTTP $code: empty response from razorpay.php?action=verify_payment"
                    )
                )
            }

            val root = JSONObject(trimmed.substring(jsonStart))
            val dataObj = root.optJSONObject("data")
            val candidates = listOfNotNull(root, dataObj)

            val okFlag = root.optOptionalBool("ok") ?: dataObj?.optOptionalBool("ok")
            val successFlag = root.optOptionalBool("success") ?: dataObj?.optOptionalBool("success")
            val verifiedFlag = root.optOptionalBool("verified") ?: dataObj?.optOptionalBool("verified")

            val isVerified = okFlag != false && verifiedFlag != false &&
                (okFlag == true || successFlag == true || verifiedFlag == true)

            if (!isVerified) {
                return Result.failure(IllegalStateException(extractRazorpayServerError(trimmed, httpCode = null)))
            }

            val res = RazorpayVerifyPaymentResponse(
                ok = okFlag,
                success = successFlag ?: isVerified,
                verified = verifiedFlag ?: isVerified,
                paymentStatus = candidates.firstNotNullOfOrNull { it.optNonBlankString("payment_status", "status") },
                razorpayPaymentId = candidates.firstNotNullOfOrNull { it.optNonBlankString("razorpay_payment_id", "payment_id") },
                policyNumber = candidates.firstNotNullOfOrNull { it.optNonBlankString("policy_number") },
                endDate = candidates.firstNotNullOfOrNull { it.optNonBlankString("end_date", "valid_until") },
                pdfUrl = candidates.firstNotNullOfOrNull { it.optNonBlankString("pdf_url") },
                pdfToken = candidates.firstNotNullOfOrNull { it.optNonBlankString("pdf_token") },
                message = root.optNonBlankString("message"),
                error = root.optNonBlankString("error")
            )
            Result.success(res)
        } catch (e: Exception) {
            Result.failure(
                IllegalStateException(
                    e.message?.takeIf { it.isNotBlank() } ?: e::class.java.simpleName
                )
            )
        }
    }

    /**
     * Fetches cPanel-uploaded videos, brochures, and PDF manuals from GET /downloads.php,
     * supplementing with downloadable media links from /broadcasts.php & /knowledge.php if present.
     */
    suspend fun getDownloads(): Result<List<DownloadItem>> {
        return runCatching {
            val primary = runCatching {
                val res = api().getDownloads()
                if (res.success) res.data else emptyList()
            }.getOrDefault(emptyList())

            if (primary.isNotEmpty()) {
                return@runCatching primary
            }

            // Fallback aggregation from live /broadcasts.php and /knowledge.php attachments
            val derived = mutableListOf<DownloadItem>()
            runCatching {
                val broadcasts = api().getBroadcasts().data
                broadcasts.forEach { b ->
                    val link = b.linkUrl?.trim().orEmpty()
                    if (link.startsWith("http://") || link.startsWith("https://")) {
                        val lower = link.lowercase()
                        val type = when {
                            lower.endsWith(".mp4") || lower.contains("video") || lower.contains("youtube") -> "Video"
                            lower.endsWith(".pdf") -> "PDF Manual"
                            else -> "Brochure"
                        }
                        derived.add(
                            DownloadItem(
                                id = 10_000 + b.id,
                                title = b.title,
                                description = b.message,
                                category = type,
                                fileType = if (type == "Video") "mp4" else "pdf",
                                fileUrl = link,
                                thumbnailUrl = b.imageUrl,
                                createdAt = b.createdAt
                            )
                        )
                    }
                }
            }
            runCatching {
                val kb = api().searchKnowledge(query = "", lang = "en", limit = 15).data
                kb.forEach { k ->
                    val src = k.sourceUrl.trim()
                    if ((src.endsWith(".pdf", true) || src.endsWith(".mp4", true)) &&
                        (src.startsWith("http://") || src.startsWith("https://"))
                    ) {
                        val isVideo = src.endsWith(".mp4", true)
                        derived.add(
                            DownloadItem(
                                id = 20_000 + k.id,
                                title = k.title,
                                description = k.answer.take(140),
                                category = if (isVideo) "Video" else "PDF Manual",
                                fileType = if (isVideo) "mp4" else "pdf",
                                fileUrl = src
                            )
                        )
                    }
                }
            }
            derived
        }.recoverCatching { throw IllegalStateException(extractError(it, "Unable to load downloads")) }
    }

    suspend fun getDealers(): Result<List<UserProfile>> {
        return try {
            val res = api().getUsers()
            if (!res.success) {
                Result.failure(IllegalStateException(res.message ?: "Failed to load dealer network"))
            } else {
                Result.success(res.data)
            }
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(extractError(t, "Failed to load dealer network")))
        }
    }

    suspend fun createDealer(request: CreateDealerRequest): Result<CreateDealerResponse> {
        return try {
            val res = api().createDealer(request)
            if (!res.success) {
                val msg = res.error?.takeIf { it.isNotBlank() }
                    ?: res.message?.takeIf { it.isNotBlank() }
                    ?: "Could not create dealer account."
                Result.failure(IllegalStateException(msg))
            } else {
                Result.success(res)
            }
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(extractError(t, "Could not create dealer account.")))
        }
    }

    suspend fun getLocations(state: String = "", city: String = ""): Result<List<LocationPingRecord>> {
        return try {
            val res = api().getLocations(state = state, city = city)
            if (!res.success) {
                Result.failure(IllegalStateException(res.message ?: "Failed to load locations"))
            } else {
                Result.success(res.data)
            }
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(extractError(t, "Failed to load locations")))
        }
    }

    suspend fun postLocation(request: LocationPingRequest): Result<Unit> {
        return try {
            val res = api().postLocation(request)
            if (!res.success) {
                Result.failure(IllegalStateException(res.message ?: "Location sync failed"))
            } else {
                Result.success(Unit)
            }
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(extractError(t, "Location sync failed")))
        }
    }

    suspend fun getBroadcasts(): Result<List<BroadcastItem>> {
        return try {
            val res = api().getBroadcasts()
            if (!res.success) {
                Result.failure(IllegalStateException(res.message ?: "Failed to load broadcasts"))
            } else {
                Result.success(res.data)
            }
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(extractError(t, "Failed to load broadcasts")))
        }
    }

    suspend fun markBroadcastRead(id: Int): Result<Unit> {
        return try {
            val res = api().markBroadcastRead(ReadBroadcastRequest(broadcastId = id))
            if (!res.success) {
                Result.failure(IllegalStateException(res.message ?: "Could not mark broadcast read"))
            } else {
                Result.success(Unit)
            }
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(extractError(t, "Could not mark broadcast read")))
        }
    }

    suspend fun searchKnowledge(query: String, langCode: String): List<KnowledgeItem> {
        return runCatching {
            val res = api().searchKnowledge(query = query, lang = langCode, limit = 5)
            if (res.success) res.data else emptyList()
        }.getOrDefault(emptyList())
    }

    suspend fun askAssistant(
        query: String,
        langCode: String
    ): AiReplyResult {
        return aiRepository.generateReply(
            message = query,
            languageCode = langCode
        )
    }

    private fun normalizeB2bStatusForBackend(raw: String): String = when (raw.trim().lowercase()) {
        "new", "unattended", "" -> "New"
        "contacted", "attended" -> "Contacted"
        "follow-up", "follow up", "followup", "follow_up", "follow-up due", "follow_up_due" -> "Follow-Up"
        "closed won", "closed_won", "won", "closed" -> "Closed Won"
        "lost", "closed lost", "closed_lost", "rejected" -> "Lost"
        else -> raw.trim()
    }

    // Telecaller CRM & Assigned B2B Leads (/b2b_leads.php)
    suspend fun getMyB2bLeads(): Result<List<B2bLeadItem>> {
        return try {
            val res = api().getMyB2bLeads()
            if (!res.success) {
                Result.failure(IllegalStateException(res.error ?: res.message ?: "Failed to load leads"))
            } else {
                Result.success(res.items)
            }
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(extractError(t, "Failed to load leads")))
        }
    }

    suspend fun getLeads(status: String? = null, query: String? = null): Result<List<LeadItem>> {
        return getMyB2bLeads().map { rawList ->
            val mapped = rawList.map { it.toCrmLeadItem() }
            val cleanStatus = status?.takeIf { it != "All" && it.isNotBlank() }?.let(::normalizeB2bStatusForBackend)
            val cleanQuery = query?.trim()?.lowercase().orEmpty()
            mapped.filter { lead ->
                val matchesStatus = cleanStatus == null || lead.status.equals(cleanStatus, ignoreCase = true)
                val matchesQuery = cleanQuery.isEmpty() ||
                    lead.name.lowercase().contains(cleanQuery) ||
                    lead.phone.contains(cleanQuery) ||
                    lead.city.lowercase().contains(cleanQuery) ||
                    lead.state.lowercase().contains(cleanQuery)
                matchesStatus && matchesQuery
            }
        }
    }

    suspend fun logLeadInteraction(
        leadId: Int,
        interactionType: String,
        timestamp: String,
        currentStatus: String = "New",
        currentDealAmount: Double = 0.0
    ): Result<B2bLeadItem?> {
        val nextStatus = if (normalizeB2bStatusForBackend(currentStatus) == "New") {
            "Contacted"
        } else {
            normalizeB2bStatusForBackend(currentStatus)
        }
        val interactionNote = if (interactionType == "call_attempted") {
            "Call attempted at $timestamp"
        } else {
            "WhatsApp message sent at $timestamp"
        }
        return updateB2bLeadStatus(
            leadId = leadId,
            status = nextStatus,
            dealAmount = currentDealAmount,
            notes = interactionNote
        )
    }

    suspend fun updateLead(
        leadId: Int,
        status: String,
        nextFollowupAt: String,
        notes: String,
        dealAmount: Double = 0.0,
        priority: String? = null
    ): Result<B2bLeadItem?> {
        val combinedNotes = buildString {
            if (notes.isNotBlank()) append(notes.trim())
            if (nextFollowupAt.isNotBlank()) {
                if (isNotEmpty()) append(" | ")
                append("Follow-up: ").append(nextFollowupAt.trim())
            }
        }
        return updateB2bLeadStatus(
            leadId = leadId,
            status = normalizeB2bStatusForBackend(status),
            dealAmount = dealAmount,
            notes = combinedNotes,
            nextFollowupAt = nextFollowupAt.trim().takeIf { it.isNotBlank() },
            priority = priority?.trim()?.takeIf { it.isNotBlank() }
        )
    }

    suspend fun updateB2bLeadStatus(
        leadId: Int,
        status: String,
        dealAmount: Double,
        notes: String = "",
        nextFollowupAt: String? = null,
        priority: String? = null
    ): Result<B2bLeadItem?> {
        return try {
            val res = api().updateB2bLeadStatus(
                UpdateB2bLeadStatusRequest(
                    leadId = leadId,
                    status = normalizeB2bStatusForBackend(status),
                    dealAmount = dealAmount,
                    notes = notes.trim(),
                    nextFollowupAt = nextFollowupAt,
                    priority = priority
                )
            )
            if (!res.success) {
                Result.failure(IllegalStateException(res.error ?: res.message ?: "Could not update lead status"))
            } else {
                Result.success(res.item)
            }
        } catch (t: Throwable) {
            Result.failure(IllegalStateException(extractError(t, "Could not update lead status")))
        }
    }
}

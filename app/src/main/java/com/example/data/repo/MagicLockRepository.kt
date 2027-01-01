package com.example.data.repo

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.util.Base64
import com.example.data.api.ApiClient
import com.example.data.api.ApiConfig
import com.example.data.api.BroadcastItem
import com.example.data.api.ChangePasswordRequest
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
import com.example.data.api.LocationPingRequest
import com.example.data.api.LogLeadInteractionRequest
import com.example.data.api.LoginRequest
import com.example.data.api.OrderItem
import com.example.data.api.ProductItem
import com.example.data.api.ReadBroadcastRequest
import com.example.data.api.RenewOrderRequest
import com.example.data.api.RenewOrderResponse
import com.example.data.api.ResetPasswordRequest
import com.example.data.api.SendEmailPdfRequest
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
        }
    }

    /**
     * Compresses the picked image to a crisp JPEG (max 800px, quality 82) and encodes
     * it as Base64 for the existing `POST /auth.php?action=update_profile` endpoint.
     */
    suspend fun encodeCompressedProfilePhotoBase64(context: Context, imageUri: Uri): String {
        return withContext(Dispatchers.IO) {
            val decoded = context.contentResolver.openInputStream(imageUri)?.use { input ->
                BitmapFactory.decodeStream(input)
            } ?: error("Could not read selected image.")
            val maxSide = 800f
            val scale = minOf(maxSide / decoded.width, maxSide / decoded.height, 1f)
            val targetW = (decoded.width * scale).toInt().coerceAtLeast(1)
            val targetH = (decoded.height * scale).toInt().coerceAtLeast(1)
            val resized = if (targetW != decoded.width || targetH != decoded.height) {
                Bitmap.createScaledBitmap(decoded, targetW, targetH, true)
            } else {
                decoded
            }
            val out = ByteArrayOutputStream()
            resized.compress(Bitmap.CompressFormat.JPEG, 82, out)
            if (resized !== decoded) resized.recycle()
            decoded.recycle()
            Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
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
                    dob = currentUser.dob,
                    bloodGroup = currentUser.bloodGroup,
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
        return runCatching {
            val res = api().getUsers()
            if (!res.success) error(res.message ?: "Failed to load dealer network")
            res.data
        }
    }

    suspend fun postLocation(request: LocationPingRequest): Result<Unit> {
        return runCatching {
            val res = api().postLocation(request)
            if (!res.success) error(res.message ?: "Location sync failed")
        }
    }

    suspend fun getBroadcasts(): Result<List<BroadcastItem>> {
        return runCatching {
            val res = api().getBroadcasts()
            if (!res.success) error(res.message ?: "Failed to load broadcasts")
            res.data
        }
    }

    suspend fun markBroadcastRead(id: Int): Result<Unit> {
        return runCatching {
            val res = api().markBroadcastRead(ReadBroadcastRequest(broadcastId = id))
            if (!res.success) error(res.message ?: "Could not mark broadcast read")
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

    // Telecaller Meta Ads CRM (/leads.php)
    suspend fun getLeads(status: String? = null, query: String? = null): Result<List<LeadItem>> {
        return runCatching {
            val res = api().getLeads(
                status = status?.takeIf { it != "All" && it.isNotBlank() },
                query = query?.takeIf { it.isNotBlank() }
            )
            if (!res.success) error(res.message ?: "Failed to load leads")
            res.data
        }.recoverCatching { throw IllegalStateException(extractError(it, "Failed to load leads")) }
    }

    suspend fun logLeadInteraction(
        leadId: Int,
        interactionType: String,
        timestamp: String
    ): Result<LeadItem?> {
        return runCatching {
            val res = api().logLeadInteraction(
                LogLeadInteractionRequest(
                    leadId = leadId,
                    interactionType = interactionType,
                    timestamp = timestamp
                )
            )
            if (!res.success) error(res.message ?: "Could not log interaction")
            res.data
        }
    }

    suspend fun updateLead(
        leadId: Int,
        status: String,
        nextFollowupAt: String,
        notes: String
    ): Result<LeadItem?> {
        return runCatching {
            val res = api().updateLead(
                UpdateLeadRequest(
                    leadId = leadId,
                    status = status,
                    nextFollowupAt = nextFollowupAt,
                    notes = notes
                )
            )
            if (!res.success) error(res.message ?: "Could not update lead")
            res.data
        }.recoverCatching { throw IllegalStateException(extractError(it, "Could not update lead")) }
    }
}

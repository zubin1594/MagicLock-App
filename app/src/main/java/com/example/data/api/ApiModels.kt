package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LoginRequest(
    val email: String,
    val password: String,
    @Json(name = "device_name") val deviceName: String
)

@JsonClass(generateAdapter = true)
data class ForgotPasswordRequest(
    val email: String
)

@JsonClass(generateAdapter = true)
data class ResetPasswordRequest(
    val email: String,
    val otp: String,
    @Json(name = "new_password") val newPassword: String
)

@JsonClass(generateAdapter = true)
data class AuthToken(
    val token: String = "",
    @Json(name = "expires_at") val expiresAt: String = ""
)

@JsonClass(generateAdapter = true)
data class UserProfile(
    val id: Int = 0,
    @Json(name = "user_code") val userCode: String = "",
    @Json(name = "full_name") val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "Dealer",
    @Json(name = "parent_id") val parentId: Int? = null,
    @Json(name = "parent_distributor_id") val parentDistributorId: Int? = null,
    @Json(name = "parent_name") val parentName: String? = null,
    val state: String = "",
    val city: String = "",
    val aadhaar: String = "",
    val address: String = "",
    @Json(name = "pin_code") val pinCode: String = "",
    @Json(name = "dob") val dob: String? = null,
    @Json(name = "blood_group") val bloodGroup: String? = null,
    @Json(name = "avatar_url") val avatarUrl: String? = null,
    @Json(name = "profile_photo_url") val profilePhotoUrl: String? = null,
    @Json(name = "profile_photo") val profilePhoto: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    @Json(name = "last_seen_at") val lastSeenAt: String? = null
) {
    val safeDob: String get() = dob.orEmpty()
    val safeBloodGroup: String get() = bloodGroup.orEmpty()
    val effectiveParentId: Int? get() = parentId ?: parentDistributorId

    /**
     * Authoritative backend profile image URL, preferring `profile_photo_url`,
     * then `profile_photo`, with backwards-compatible fallback to `avatar_url`.
     */
    val effectivePhotoUrl: String?
        get() = profilePhotoUrl?.trim()?.takeIf { it.isNotEmpty() }
            ?: profilePhoto?.trim()?.takeIf { it.isNotEmpty() }
            ?: avatarUrl?.trim()?.takeIf { it.isNotEmpty() }
}

@JsonClass(generateAdapter = true)
data class UpdateProfileRequest(
    @Json(name = "full_name") val fullName: String,
    val email: String,
    val phone: String,
    val dob: String,
    @Json(name = "blood_group") val bloodGroup: String,
    val address: String,
    val state: String,
    @Json(name = "profile_photo_base64") val profilePhotoBase64: String? = null
)

@JsonClass(generateAdapter = true)
data class ChangePasswordRequest(
    @Json(name = "current_password") val currentPassword: String,
    @Json(name = "new_password") val newPassword: String,
    @Json(name = "confirm_password") val confirmPassword: String
)

@JsonClass(generateAdapter = true)
data class LoginResponse(
    val success: Boolean = false,
    val message: String? = null,
    val error: String? = null,
    val auth: AuthToken? = null,
    val user: UserProfile? = null
)

@JsonClass(generateAdapter = true)
data class MeResponse(
    val success: Boolean = false,
    val user: UserProfile? = null,
    @Json(name = "profile_photo_url") val profilePhotoUrl: String? = null,
    @Json(name = "profile_photo") val profilePhoto: String? = null,
    @Json(name = "avatar_url") val avatarUrl: String? = null,
    val message: String? = null,
    val error: String? = null
)

@JsonClass(generateAdapter = true)
data class GenericResponse(
    val success: Boolean = false,
    val message: String? = null,
    val error: String? = null
)

@JsonClass(generateAdapter = true)
data class ProductItem(
    val id: Int = 0,
    val sku: String = "",
    val name: String = "",
    val category: String = "",
    val description: String = "",
    val price: Double = 0.0,
    val mrp: Double = 0.0,
    @Json(name = "gst_percent") val gstPercent: Double = 18.0,
    @Json(name = "warranty_months") val warrantyMonths: Int = 12,
    @Json(name = "insurance_eligible") val insuranceEligible: Boolean = true,
    @Json(name = "insurance_cover_amount") val insuranceCoverAmount: Double = 0.0,
    @Json(name = "stock_qty") val stockQty: Int = 0,
    @Json(name = "image_url") val imageUrl: String? = null,
    val certification: String = ""
)

@JsonClass(generateAdapter = true)
data class ProductsResponse(
    val success: Boolean = false,
    val data: List<ProductItem> = emptyList(),
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class OrderItem(
    val id: Int = 0,
    @Json(name = "order_number") val orderNumber: String = "",
    @Json(name = "product_name") val productName: String = "",
    val sku: String = "",
    val quantity: Int = 1,
    @Json(name = "amount_charged") val amountCharged: Double = 0.0,
    @Json(name = "order_date") val orderDate: String = "",
    @Json(name = "created_by") val createdBy: Int = 0,
    @Json(name = "created_by_name") val createdByName: String = "",
    @Json(name = "created_by_role") val createdByRole: String = "",
    @Json(name = "customer_name") val customerName: String = "",
    @Json(name = "customer_phone") val customerPhone: String = "",
    @Json(name = "customer_email") val customerEmail: String = "",
    @Json(name = "customer_address") val customerAddress: String = "",
    @Json(name = "customer_city") val customerCity: String = "",
    @Json(name = "customer_pin") val customerPin: String = "",
    @Json(name = "customer_state") val customerState: String = "",
    @Json(name = "customer_aadhaar_masked") val customerAadhaarMasked: String = "",
    @Json(name = "payment_mode") val paymentMode: String = "UPI",
    @Json(name = "payment_status") val paymentStatus: String = "Paid",
    @Json(name = "policy_number") val policyNumber: String = "",
    @Json(name = "insurance_type") val insuranceType: String = "Regular",
    @Json(name = "coverage_amount") val coverageAmount: Double = 0.0,
    @Json(name = "start_date") val startDate: String = "",
    @Json(name = "end_date") val endDate: String = "",
    @Json(name = "warranty_end_date") val warrantyEndDate: String = "",
    @Json(name = "pdf_url") val pdfUrl: String = "",
    @Json(name = "pdf_token") val pdfToken: String = "",
    @Json(name = "razorpay_payment_id") val razorpayPaymentId: String? = null,
    @Json(name = "payment_ref") val paymentRef: String? = null,
    @Json(name = "gateway_txn_id") val gatewayTxnId: String? = null
) {
    val effectivePaymentId: String?
        get() = listOf(razorpayPaymentId, paymentRef, gatewayTxnId)
            .mapNotNull { it?.trim() }
            .firstOrNull { it.isNotEmpty() && !it.equals("PENDING", ignoreCase = true) }
}

@JsonClass(generateAdapter = true)
data class OrdersResponse(
    val success: Boolean = false,
    val data: List<OrderItem> = emptyList(),
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class CreateOrderRequest(
    @Json(name = "product_id") val productId: Int,
    val quantity: Int,
    @Json(name = "customer_name") val customerName: String,
    @Json(name = "customer_phone") val customerPhone: String,
    @Json(name = "customer_email") val customerEmail: String,
    @Json(name = "customer_address") val customerAddress: String,
    @Json(name = "customer_city") val customerCity: String,
    @Json(name = "customer_pin") val customerPin: String,
    @Json(name = "customer_state") val customerState: String,
    @Json(name = "customer_aadhaar") val customerAadhaar: String,
    @Json(name = "unit_price") val unitPrice: Double,
    @Json(name = "amount_charged") val amountCharged: Double,
    @Json(name = "payment_mode") val paymentMode: String,
    @Json(name = "payment_status") val paymentStatus: String,
    @Json(name = "payment_ref") val paymentRef: String = "",
    @Json(name = "serial_number") val serialNumber: String = "",
    val notes: String = ""
)

@JsonClass(generateAdapter = true)
data class CreateOrderResponse(
    val success: Boolean = false,
    @Json(name = "order_id") val orderId: Int = 0,
    @Json(name = "order_number") val orderNumber: String = "",
    @Json(name = "policy_number") val policyNumber: String = "",
    @Json(name = "insurance_type") val insuranceType: String = "Regular",
    @Json(name = "amount_charged") val amountCharged: Double = 0.0,
    @Json(name = "pdf_url") val pdfUrl: String = "",
    @Json(name = "pdf_token") val pdfToken: String = "",
    val message: String? = null,
    val error: String? = null
)

@JsonClass(generateAdapter = true)
data class RenewOrderRequest(
    @Json(name = "order_id") val orderId: Int,
    @Json(name = "gateway_name") val gatewayName: String,
    @Json(name = "gateway_txn_id") val gatewayTxnId: String,
    @Json(name = "premium_amount") val premiumAmount: Double,
    @Json(name = "customer_email") val customerEmail: String = ""
)

@JsonClass(generateAdapter = true)
data class SendEmailPdfRequest(
    @Json(name = "order_id") val orderId: Int = 0,
    @Json(name = "order_number") val orderNumber: String = "",
    @Json(name = "policy_number") val policyNumber: String = "",
    @Json(name = "customer_email") val customerEmail: String,
    @Json(name = "pdf_url") val pdfUrl: String = "",
    @Json(name = "pdf_token") val pdfToken: String = "",
    @Json(name = "document_type") val documentType: String = "invoice_and_insurance"
)

@JsonClass(generateAdapter = true)
data class RenewOrderResponse(
    val success: Boolean = false,
    @Json(name = "policy_number") val policyNumber: String = "",
    @Json(name = "insurance_type") val insuranceType: String = "Renewed",
    @Json(name = "start_date") val startDate: String = "",
    @Json(name = "end_date") val endDate: String = "",
    @Json(name = "pdf_url") val pdfUrl: String = "",
    @Json(name = "pdf_token") val pdfToken: String = "",
    @Json(name = "renewal_id") val renewalId: String? = null,
    @Json(name = "order_id") val orderId: Int? = null,
    @Json(name = "razorpay_payment_id") val razorpayPaymentId: String? = null,
    val message: String? = null,
    val error: String? = null
)

// Public Guest Warranty & Guest Insurance Renewal (/guest_warranty.php)
@JsonClass(generateAdapter = true)
data class GuestWarrantyRequest(
    @Json(name = "purchase_channel") val purchaseChannel: String,
    @Json(name = "invoice_number") val invoiceNumber: String,
    @Json(name = "purchase_date") val purchaseDate: String,
    @Json(name = "product_name") val productName: String,
    @Json(name = "serial_number") val serialNumber: String,
    @Json(name = "customer_name") val customerName: String,
    @Json(name = "customer_phone") val customerPhone: String,
    @Json(name = "customer_email") val customerEmail: String,
    @Json(name = "customer_address") val customerAddress: String,
    @Json(name = "customer_city") val customerCity: String,
    @Json(name = "customer_pin") val customerPin: String,
    @Json(name = "customer_state") val customerState: String
)

@JsonClass(generateAdapter = true)
data class GuestWarrantyResponse(
    val success: Boolean = false,
    @Json(name = "warranty_code") val warrantyCode: String = "",
    @Json(name = "valid_until") val validUntil: String = "",
    val message: String? = null,
    val error: String? = null
)

@JsonClass(generateAdapter = true)
data class GuestRenewInsuranceRequest(
    @Json(name = "existing_policy_or_order") val existingPolicyOrOrder: String,
    @Json(name = "customer_name") val customerName: String,
    @Json(name = "customer_phone") val customerPhone: String,
    @Json(name = "customer_aadhaar") val customerAadhaar: String,
    @Json(name = "customer_email") val customerEmail: String,
    @Json(name = "customer_address") val customerAddress: String,
    @Json(name = "customer_city") val customerCity: String,
    @Json(name = "customer_pin") val customerPin: String,
    @Json(name = "customer_state") val customerState: String,
    @Json(name = "payment_mode") val paymentMode: String,
    @Json(name = "payment_ref") val paymentRef: String,
    @Json(name = "premium_amount") val premiumAmount: Double
)

@JsonClass(generateAdapter = true)
data class GuestRenewInsuranceResponse(
    val success: Boolean = false,
    @Json(name = "policy_number") val policyNumber: String = "",
    @Json(name = "start_date") val startDate: String = "",
    @Json(name = "end_date") val endDate: String = "",
    @Json(name = "pdf_url") val pdfUrl: String = "",
    @Json(name = "pdf_token") val pdfToken: String = "",
    @Json(name = "renewal_id") val renewalId: String? = null,
    @Json(name = "order_id") val orderId: Int? = null,
    @Json(name = "razorpay_payment_id") val razorpayPaymentId: String? = null,
    val message: String? = null,
    val error: String? = null
)

// Media & Docs Downloads Center (/downloads.php)
@JsonClass(generateAdapter = true)
data class DownloadItem(
    val id: Int = 0,
    val title: String = "",
    val description: String = "",
    val category: String = "Brochure", // Video, Brochure, PDF Manual
    @Json(name = "file_type") val fileType: String = "pdf",
    @Json(name = "file_url") val fileUrl: String = "",
    @Json(name = "file_size") val fileSize: String = "",
    @Json(name = "thumbnail_url") val thumbnailUrl: String? = null,
    @Json(name = "created_at") val createdAt: String = ""
)

@JsonClass(generateAdapter = true)
data class DownloadsResponse(
    val success: Boolean = false,
    val data: List<DownloadItem> = emptyList(),
    val message: String? = null
)

// Read-only Distributor Network Users (/users.php)
@JsonClass(generateAdapter = true)
data class UsersResponse(
    val success: Boolean = false,
    val data: List<UserProfile> = emptyList(),
    val message: String? = null
)

// Background GPS Telemetry (/locations.php)
@JsonClass(generateAdapter = true)
data class LocationPingRequest(
    val latitude: Double,
    val longitude: Double,
    @Json(name = "accuracy_meters") val accuracyMeters: Float,
    val city: String,
    val state: String,
    @Json(name = "address_label") val addressLabel: String,
    @Json(name = "activity_type") val activityType: String,
    @Json(name = "device_info") val deviceInfo: String,
    @Json(name = "battery_pct") val batteryPct: Int
)

@JsonClass(generateAdapter = true)
data class LocationPingRecord(
    val id: Int = 0,
    @Json(name = "user_id") val userId: Int? = null,
    @Json(name = "user_name") val userName: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    @Json(name = "accuracy_meters") val accuracyMeters: Float? = null,
    val city: String = "",
    val state: String = "",
    @Json(name = "address_label") val addressLabel: String = "",
    @Json(name = "activity_type") val activityType: String = "CheckIn",
    @Json(name = "last_seen_at") val lastSeenAt: String? = null,
    @Json(name = "created_at") val createdAt: String? = null
) {
    val effectiveTimestamp: String
        get() = lastSeenAt?.trim()?.takeIf { it.isNotEmpty() }
            ?: createdAt?.trim().orEmpty()
}

@JsonClass(generateAdapter = true)
data class LocationsResponse(
    val success: Boolean = false,
    val data: List<LocationPingRecord> = emptyList(),
    val message: String? = null
)

// Public AI Knowledge Base (/knowledge.php)
@JsonClass(generateAdapter = true)
data class KnowledgeItem(
    val id: Int = 0,
    val title: String = "",
    val answer: String = "",
    val category: String = "",
    val lang: String = "en",
    @Json(name = "source_url") val sourceUrl: String = "https://magiclockdc.com"
)

@JsonClass(generateAdapter = true)
data class KnowledgeResponse(
    val success: Boolean = false,
    val data: List<KnowledgeItem> = emptyList(),
    val message: String? = null
)

// Broadcast Alerts (/broadcasts.php)
@JsonClass(generateAdapter = true)
data class BroadcastItem(
    val id: Int = 0,
    val title: String = "",
    val message: String = "",
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "link_url") val linkUrl: String? = null,
    @Json(name = "link_label") val linkLabel: String? = null,
    val priority: String = "Normal",
    @Json(name = "is_read") val isRead: Boolean = false,
    @Json(name = "created_at") val createdAt: String = ""
)

@JsonClass(generateAdapter = true)
data class BroadcastsResponse(
    val success: Boolean = false,
    val data: List<BroadcastItem> = emptyList(),
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class ReadBroadcastRequest(
    @Json(name = "broadcast_id") val broadcastId: Int
)

// Telecaller CRM Lead UI model (populated from /b2b_leads.php?action=my_leads)
@JsonClass(generateAdapter = true)
data class LeadTimelineEvent(
    val id: Int = 0,
    @Json(name = "event_type") val eventType: String = "",
    val summary: String = "",
    @Json(name = "created_at") val createdAt: String = "",
    @Json(name = "actor_name") val actorName: String = ""
)

@JsonClass(generateAdapter = true)
data class LeadItem(
    val id: Int = 0,
    @Json(name = "lead_code") val leadCode: String = "",
    val name: String = "",
    val phone: String = "",
    @Json(name = "customer_phone") val customerPhone: String = "",
    val mobile: String = "",
    @Json(name = "phone_number") val phoneNumber: String = "",
    val city: String = "",
    val state: String = "",
    @Json(name = "ad_campaign") val adCampaign: String = "",
    @Json(name = "ad_set") val adSet: String = "",
    @Json(name = "source_tag") val sourceTag: String = "B2B Lead",
    val status: String = "New",
    val priority: String = "Low / Normal",
    @Json(name = "deal_amount") val dealAmount: Double = 0.0,
    @Json(name = "call_attempted") val callAttempted: Boolean = false,
    @Json(name = "call_count") val callCount: Int = 0,
    @Json(name = "last_call_at") val lastCallAt: String = "",
    @Json(name = "whatsapp_sent") val whatsappSent: Boolean = false,
    @Json(name = "whatsapp_count") val whatsappCount: Int = 0,
    @Json(name = "last_whatsapp_at") val lastWhatsappAt: String = "",
    @Json(name = "next_followup_at") val nextFollowupAt: String = "",
    val notes: String = "",
    @Json(name = "created_at") val createdAt: String = "",
    val timeline: List<LeadTimelineEvent> = emptyList()
) {
    val effectivePhone: String
        get() = phone.ifBlank { customerPhone }.ifBlank { mobile }.ifBlank { phoneNumber }
}

@JsonClass(generateAdapter = true)
data class LeadsResponse(
    val success: Boolean = false,
    val data: List<LeadItem> = emptyList(),
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class LeadSingleResponse(
    val success: Boolean = false,
    val data: LeadItem? = null,
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class LogLeadInteractionRequest(
    @Json(name = "lead_id") val leadId: Int,
    @Json(name = "interaction_type") val interactionType: String,
    val timestamp: String
)

@JsonClass(generateAdapter = true)
data class UpdateLeadRequest(
    @Json(name = "lead_id") val leadId: Int,
    val status: String,
    @Json(name = "next_followup_at") val nextFollowupAt: String,
    val notes: String
)

// Distributor Add Dealer (/auth.php?action=create_dealer)
@JsonClass(generateAdapter = true)
data class CreateDealerRequest(
    @Json(name = "full_name") val fullName: String,
    val aadhaar: String,
    val email: String,
    val phone: String,
    val password: String,
    @Json(name = "pin_code") val pinCode: String,
    val pincode: String = pinCode,
    val district: String,
    val city: String = district,
    val state: String,
    val role: String = "Dealer",
    @Json(name = "parent_id") val parentId: Int? = null,
    @Json(name = "send_welcome_email") val sendWelcomeEmail: Boolean = true
)

@JsonClass(generateAdapter = true)
data class CreateDealerResponse(
    val success: Boolean = false,
    val user: UserProfile? = null,
    val dealer: UserProfile? = null,
    val data: UserProfile? = null,
    @Json(name = "email_sent") val emailSent: Boolean? = null,
    val message: String? = null,
    val error: String? = null
) {
    val createdUser: UserProfile?
        get() = dealer ?: user ?: data
}

// Telecaller / Assigned B2B Leads (/b2b_leads.php)
@JsonClass(generateAdapter = true)
data class B2bLeadItem(
    val id: Int = 0,
    @Json(name = "lead_code") val leadCode: String? = null,
    @Json(name = "lead_id") val leadIdText: String? = null,
    val name: String? = null,
    @Json(name = "full_name") val fullName: String? = null,
    @Json(name = "contact_name") val contactName: String? = null,
    @Json(name = "company_name") val companyName: String? = null,
    val phone: String? = null,
    @Json(name = "customer_phone") val customerPhone: String? = null,
    val mobile: String? = null,
    @Json(name = "phone_number") val phoneNumber: String? = null,
    val email: String? = null,
    val city: String? = null,
    val state: String? = null,
    @Json(name = "detected_state") val detectedState: String? = null,
    @Json(name = "routing_label") val routingLabel: String? = null,
    @Json(name = "routing_type") val routingType: String? = null,
    @Json(name = "routing_source") val routingSource: String? = null,
    @Json(name = "source_label") val sourceLabel: String? = null,
    @Json(name = "budget_slab") val budgetSlab: String? = null,
    val budget: String? = null,
    val status: String? = null,
    val priority: String? = null,
    @Json(name = "deal_amount") val dealAmount: Double? = null,
    val amount: Double? = null,
    val notes: String? = null,
    @Json(name = "ad_campaign") val adCampaign: String? = null,
    @Json(name = "next_followup_at") val nextFollowupAt: String? = null,
    @Json(name = "created_at") val createdAt: String? = null,
    @Json(name = "lead_date") val leadDate: String? = null,
    @Json(name = "updated_at") val updatedAt: String? = null
) {
    val displayCode: String
        get() = leadCode.orEmpty().ifBlank { leadIdText.orEmpty() }.ifBlank { "B2B-${id.coerceAtLeast(1)}" }

    val displayName: String
        get() = fullName.orEmpty().ifBlank { name.orEmpty() }.ifBlank { contactName.orEmpty() }.ifBlank { "B2B Prospect" }

    val displayPhone: String
        get() = phone.orEmpty()
            .ifBlank { customerPhone.orEmpty() }
            .ifBlank { mobile.orEmpty() }
            .ifBlank { phoneNumber.orEmpty() }

    val normalizedPriority: String
        get() = com.example.util.LeadPriority.normalize(priority)

    val displayState: String
        get() = detectedState.orEmpty().ifBlank { state.orEmpty() }.ifBlank { city.orEmpty() }

    val displayRoutingLabel: String
        get() {
            val raw = routingLabel.orEmpty()
                .ifBlank { routingType.orEmpty() }
                .ifBlank { routingSource.orEmpty() }
                .ifBlank { sourceLabel.orEmpty() }
                .trim()
            return when {
                raw.contains("personal", true) || raw.contains("referral", true) || raw.contains("link", true) -> "Personal Link"
                raw.contains("pool", true) || raw.contains("universal", true) || raw.contains("open", true) -> "Universal Pool"
                raw.contains("state", true) || raw.contains("auto", true) -> "State Auto"
                raw.isNotBlank() -> raw
                else -> "State Auto"
            }
        }

    val displayBudgetSlab: String
        get() = budgetSlab.orEmpty().ifBlank { budget.orEmpty() }

    val displayDealAmount: Double
        get() {
            val primary = dealAmount?.takeIf { it.isFinite() && it > 0.0 }
            val secondary = amount?.takeIf { it.isFinite() && it > 0.0 }
            return primary ?: secondary ?: 0.0
        }

    val displayDateTime: String
        get() = createdAt.orEmpty().ifBlank { leadDate.orEmpty() }.ifBlank { updatedAt.orEmpty() }

    val normalizedStatus: String
        get() {
            val clean = status.orEmpty().trim()
            return when (clean.lowercase()) {
                "new", "unattended", "" -> "New"
                "contacted", "attended" -> "Contacted"
                "follow-up", "follow up", "followup", "follow_up", "follow-up due" -> "Follow-Up"
                "closed won", "closed_won", "won", "closed" -> "Closed Won"
                "lost", "closed lost", "closed_lost", "rejected" -> "Lost"
                else -> clean
            }
        }

    fun toCrmLeadItem(): LeadItem = LeadItem(
        id = id,
        leadCode = displayCode,
        name = displayName,
        phone = displayPhone,
        customerPhone = customerPhone.orEmpty(),
        mobile = mobile.orEmpty(),
        phoneNumber = phoneNumber.orEmpty(),
        city = city.orEmpty().ifBlank { displayState },
        state = displayState,
        adCampaign = adCampaign.orEmpty().ifBlank { displayBudgetSlab },
        adSet = displayRoutingLabel,
        sourceTag = displayRoutingLabel,
        status = normalizedStatus,
        priority = normalizedPriority,
        dealAmount = displayDealAmount,
        callAttempted = normalizedStatus != "New",
        callCount = if (normalizedStatus != "New") 1 else 0,
        nextFollowupAt = nextFollowupAt.orEmpty(),
        notes = notes.orEmpty(),
        createdAt = displayDateTime
    )
}

@JsonClass(generateAdapter = true)
data class B2bLeadsResponse(
    val success: Boolean = false,
    val data: List<B2bLeadItem> = emptyList(),
    val leads: List<B2bLeadItem> = emptyList(),
    val message: String? = null,
    val error: String? = null
) {
    val items: List<B2bLeadItem>
        get() = if (data.isNotEmpty()) data else leads
}

@JsonClass(generateAdapter = true)
data class UpdateB2bLeadStatusRequest(
    @Json(name = "lead_id") val leadId: Int,
    val status: String,
    @Json(name = "deal_amount") val dealAmount: Double = 0.0,
    val notes: String = "",
    @Json(name = "next_followup_at") val nextFollowupAt: String? = null,
    val priority: String? = null
)

@JsonClass(generateAdapter = true)
data class B2bLeadSingleResponse(
    val success: Boolean = false,
    val data: B2bLeadItem? = null,
    val lead: B2bLeadItem? = null,
    val message: String? = null,
    val error: String? = null
) {
    val item: B2bLeadItem?
        get() = data ?: lead
}

// 11. Razorpay Insurance Renewal Payments (/razorpay.php)
@JsonClass(generateAdapter = true)
data class RazorpayCreateOrderRequest(
    val amount: Int = 149,
    @Json(name = "amount_paise") val amountPaise: Int = 14900,
    val currency: String = "INR",
    @Json(name = "order_id") val orderId: Int? = null,
    @Json(name = "renewal_id") val renewalId: String? = null,
    val purpose: String = "insurance_renewal",
    @Json(name = "customer_name") val customerName: String = "",
    @Json(name = "customer_email") val customerEmail: String = "",
    @Json(name = "customer_phone") val customerPhone: String = "",
    @Json(name = "policy_number") val policyNumber: String = "",
    val source: String = "android_app"
)

@JsonClass(generateAdapter = true)
data class RazorpayOrderPayload(
    @Json(name = "key_id") val keyId: String? = null,
    @Json(name = "razorpay_key_id") val razorpayKeyId: String? = null,
    val key: String? = null,
    @Json(name = "razorpay_order_id") val razorpayOrderId: String? = null,
    @Json(name = "order_id") val orderId: String? = null,
    val id: String? = null,
    @Json(name = "amount_paise") val amountPaise: Int? = null,
    val amount: Int? = null,
    val currency: String? = null,
    @Json(name = "renewal_id") val renewalId: String? = null
)

@JsonClass(generateAdapter = true)
data class RazorpayCreateOrderResponse(
    val ok: Boolean? = null,
    val success: Boolean = false,
    @Json(name = "key_id") val keyId: String? = null,
    @Json(name = "razorpay_key_id") val razorpayKeyId: String? = null,
    val key: String? = null,
    @Json(name = "razorpay_order_id") val razorpayOrderId: String? = null,
    @Json(name = "order_id") val orderId: String? = null,
    @Json(name = "amount_paise") val amountPaise: Int? = null,
    val amount: Int? = null,
    val currency: String? = null,
    @Json(name = "renewal_id") val renewalId: String? = null,
    val data: RazorpayOrderPayload? = null,
    val message: String? = null,
    val error: String? = null
) {
    val effectiveIsSuccess: Boolean
        get() = when {
            ok == false -> false
            ok == true -> true
            success -> true
            else -> effectiveKeyId.isNotBlank() && effectiveRazorpayOrderId.isNotBlank()
        }

    val effectiveKeyId: String
        get() = listOf(keyId, razorpayKeyId, key, data?.keyId, data?.razorpayKeyId, data?.key)
            .mapNotNull { it?.trim() }
            .firstOrNull { it.isNotEmpty() }
            .orEmpty()

    val effectiveRazorpayOrderId: String
        get() = listOf(
            razorpayOrderId,
            data?.razorpayOrderId,
            orderId?.takeIf { it.startsWith("order_", ignoreCase = true) },
            data?.orderId?.takeIf { it.startsWith("order_", ignoreCase = true) },
            data?.id?.takeIf { it.startsWith("order_", ignoreCase = true) },
            orderId,
            data?.orderId,
            data?.id
        ).mapNotNull { it?.trim() }
            .firstOrNull { it.isNotEmpty() }
            .orEmpty()

    val effectiveAmountPaise: Int
        get() {
            val paise = amountPaise ?: data?.amountPaise
            if (paise != null && paise > 0) return paise
            val raw = amount ?: data?.amount
            if (raw != null && raw > 0) {
                return if (raw >= 1000) raw else raw * 100
            }
            return 14900
        }

    val effectiveCurrency: String
        get() = (currency ?: data?.currency)?.trim()?.ifEmpty { "INR" } ?: "INR"

    val effectiveRenewalId: String?
        get() = (renewalId ?: data?.renewalId)?.trim()?.takeIf { it.isNotEmpty() }
}

@JsonClass(generateAdapter = true)
data class RazorpayVerifyPaymentRequest(
    @Json(name = "order_id") val orderId: Int? = null,
    @Json(name = "renewal_id") val renewalId: String? = null,
    @Json(name = "razorpay_order_id") val razorpayOrderId: String,
    @Json(name = "razorpay_payment_id") val razorpayPaymentId: String,
    @Json(name = "razorpay_signature") val razorpaySignature: String,
    @Json(name = "customer_email") val customerEmail: String? = null,
    val purpose: String = "insurance_renewal"
)

@JsonClass(generateAdapter = true)
data class RazorpayVerifyData(
    @Json(name = "payment_status") val paymentStatus: String? = null,
    @Json(name = "razorpay_payment_id") val razorpayPaymentId: String? = null,
    @Json(name = "policy_number") val policyNumber: String? = null,
    @Json(name = "end_date") val endDate: String? = null,
    @Json(name = "pdf_url") val pdfUrl: String? = null,
    @Json(name = "pdf_token") val pdfToken: String? = null
)

@JsonClass(generateAdapter = true)
data class RazorpayVerifyPaymentResponse(
    val ok: Boolean? = null,
    val success: Boolean = false,
    val verified: Boolean? = null,
    @Json(name = "payment_status") val paymentStatus: String? = null,
    @Json(name = "razorpay_payment_id") val razorpayPaymentId: String? = null,
    @Json(name = "policy_number") val policyNumber: String? = null,
    @Json(name = "end_date") val endDate: String? = null,
    @Json(name = "pdf_url") val pdfUrl: String? = null,
    @Json(name = "pdf_token") val pdfToken: String? = null,
    val data: RazorpayVerifyData? = null,
    val message: String? = null,
    val error: String? = null
) {
    val isVerified: Boolean
        get() = when {
            ok == false || verified == false -> false
            ok == true || success -> true
            verified == true -> true
            else -> false
        }

    val effectivePaymentId: String
        get() = (razorpayPaymentId ?: data?.razorpayPaymentId)?.trim().orEmpty()

    val effectivePaymentStatus: String
        get() = (paymentStatus ?: data?.paymentStatus)?.trim()?.ifEmpty { "Paid" } ?: "Paid"

    val effectivePolicyNumber: String
        get() = (policyNumber ?: data?.policyNumber)?.trim().orEmpty()

    val effectiveEndDate: String
        get() = (endDate ?: data?.endDate)?.trim().orEmpty()

    val effectivePdfUrl: String
        get() = (pdfUrl ?: data?.pdfUrl)?.trim().orEmpty()

    val effectivePdfToken: String
        get() = (pdfToken ?: data?.pdfToken)?.trim().orEmpty()
}



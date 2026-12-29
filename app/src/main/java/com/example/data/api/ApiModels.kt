package com.example.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LoginRequest(
    val email: String,
    val password: String,
    @Json(name = "device_name") val deviceName: String,
    @Json(name = "fcm_token") val fcmToken: String = ""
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
    @Json(name = "parent_name") val parentName: String? = null,
    val state: String = "",
    val city: String = "",
    val aadhaar: String = "",
    val address: String = "",
    @Json(name = "pin_code") val pinCode: String = "",
    @Json(name = "dob") val dob: String = "",
    @Json(name = "blood_group") val bloodGroup: String = "",
    @Json(name = "avatar_url") val avatarUrl: String? = null
)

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
data class LoginResponse(
    val success: Boolean = false,
    val message: String? = null,
    val auth: AuthToken? = null,
    val user: UserProfile? = null
)

@JsonClass(generateAdapter = true)
data class MeResponse(
    val success: Boolean = false,
    val user: UserProfile? = null,
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class GenericResponse(
    val success: Boolean = false,
    val message: String? = null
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
    @Json(name = "pdf_url") val pdfUrl: String = ""
)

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
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class RenewOrderRequest(
    @Json(name = "order_id") val orderId: Int,
    @Json(name = "gateway_name") val gatewayName: String,
    @Json(name = "gateway_txn_id") val gatewayTxnId: String,
    @Json(name = "premium_amount") val premiumAmount: Double
)

@JsonClass(generateAdapter = true)
data class RenewOrderResponse(
    val success: Boolean = false,
    @Json(name = "policy_number") val policyNumber: String = "",
    @Json(name = "insurance_type") val insuranceType: String = "Renewed",
    @Json(name = "start_date") val startDate: String = "",
    @Json(name = "end_date") val endDate: String = "",
    @Json(name = "pdf_url") val pdfUrl: String = "",
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class UsersResponse(
    val success: Boolean = false,
    val data: List<UserProfile> = emptyList(),
    val message: String? = null
)

@JsonClass(generateAdapter = true)
data class CreateDealerRequest(
    @Json(name = "full_name") val fullName: String,
    val email: String,
    val phone: String,
    @Json(name = "aadhaar_number") val aadhaarNumber: String,
    val address: String,
    val city: String,
    val state: String,
    @Json(name = "pin_code") val pinCode: String
)

@JsonClass(generateAdapter = true)
data class CreateDealerResponse(
    val success: Boolean = false,
    val user: UserProfile? = null,
    val message: String? = null
)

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
    @Json(name = "user_name") val userName: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    @Json(name = "accuracy_meters") val accuracyMeters: Float = 0f,
    val city: String = "",
    val state: String = "",
    @Json(name = "address_label") val addressLabel: String = "",
    @Json(name = "activity_type") val activityType: String = "CheckIn",
    @Json(name = "created_at") val createdAt: String = ""
)

@JsonClass(generateAdapter = true)
data class LocationsResponse(
    val success: Boolean = false,
    val data: List<LocationPingRecord> = emptyList(),
    val message: String? = null
)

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

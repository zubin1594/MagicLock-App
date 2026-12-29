package com.example.data.repo

import android.os.Build
import com.example.data.api.ApiClient
import com.example.data.api.BroadcastItem
import com.example.data.api.CreateOrderRequest
import com.example.data.api.CreateOrderResponse
import com.example.data.api.KnowledgeItem
import com.example.data.api.LocationPingRequest
import com.example.data.api.LoginRequest
import com.example.data.api.OrderItem
import com.example.data.api.ProductItem
import com.example.data.api.ReadBroadcastRequest
import com.example.data.api.RenewOrderRequest
import com.example.data.api.RenewOrderResponse
import com.example.data.api.UpdateProfileRequest
import com.example.data.api.UserProfile
import com.example.data.local.SessionStore
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MagicLockRepository(
    private val apiClient: ApiClient,
    private val sessionStore: SessionStore,
    private val aiRepository: AiRepository,
    private val demoModeProvider: () -> Boolean,
    private val baseUrlProvider: () -> String
) {
    private val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private fun api() = apiClient.service(baseUrlProvider())

    suspend fun login(email: String, password: String): Result<Pair<String, UserProfile>> {
        if (demoModeProvider()) {
            delay(420)
            val normalized = email.trim().lowercase(Locale.US)
            val matched = when {
                normalized.contains("dealer") -> DemoData.demoDealer
                normalized.contains("tele") -> DemoData.demoTelecaller
                else -> DemoData.demoDistributor
            }
            val token = "demo_bearer_${matched.id}_${System.currentTimeMillis()}"
            sessionStore.saveSession(token, "2027-12-31 23:59:59", matched)
            return Result.success(token to matched)
        }
        return runCatching {
            val res = api().login(
                LoginRequest(
                    email = email.trim(),
                    password = password,
                    deviceName = "${Build.MANUFACTURER} ${Build.MODEL}",
                    fcmToken = ""
                )
            )
            if (!res.success || res.auth?.token.isNullOrBlank() || res.user == null) {
                error(res.message ?: "Invalid email or password.")
            }
            sessionStore.saveSession(res.auth.token, res.auth.expiresAt, res.user)
            res.auth.token to res.user
        }
    }

    suspend fun updateProfile(
        currentUser: UserProfile,
        request: UpdateProfileRequest
    ): Result<UserProfile> {
        if (demoModeProvider()) {
            delay(320)
            val updated = currentUser.copy(
                fullName = request.fullName.ifBlank { currentUser.fullName },
                email = request.email.ifBlank { currentUser.email },
                phone = request.phone.ifBlank { currentUser.phone },
                dob = request.dob,
                bloodGroup = request.bloodGroup,
                address = request.address,
                state = request.state.ifBlank { currentUser.state }
            )
            sessionStore.updateUser(updated)
            return Result.success(updated)
        }
        return runCatching {
            val res = api().updateProfile(request)
            if (!res.success) error(res.message ?: "Failed to update profile")
            val updated = res.user ?: currentUser.copy(
                fullName = request.fullName,
                email = request.email,
                phone = request.phone,
                dob = request.dob,
                bloodGroup = request.bloodGroup,
                address = request.address,
                state = request.state
            )
            sessionStore.updateUser(updated)
            updated
        }
    }

    suspend fun fetchMe(): Result<UserProfile> {
        if (demoModeProvider()) {
            return Result.success(DemoData.demoDistributor)
        }
        return runCatching {
            val res = api().me()
            if (!res.success || res.user == null) error(res.message ?: "Unable to fetch profile")
            sessionStore.updateUser(res.user)
            res.user
        }
    }

    suspend fun logout() {
        if (!demoModeProvider()) {
            runCatching { api().logout() }
        }
        sessionStore.clearSession()
    }

    suspend fun getProducts(category: String = "", query: String = ""): Result<List<ProductItem>> {
        if (demoModeProvider()) {
            delay(200)
            val q = query.trim().lowercase(Locale.US)
            val filtered = DemoData.products.filter { item ->
                (category.isBlank() || item.category.equals(category, ignoreCase = true)) &&
                    (q.isBlank() || item.name.lowercase(Locale.US).contains(q) || item.sku.lowercase(Locale.US).contains(q))
            }
            return Result.success(filtered)
        }
        return runCatching {
            val res = api().getProducts(category = category, query = query)
            if (!res.success) error(res.message ?: "Failed to load products")
            res.data
        }
    }

    suspend fun getOrders(
        insuranceType: String? = null,
        state: String? = null,
        paymentStatus: String? = null,
        limit: Int = 50
    ): Result<List<OrderItem>> {
        if (demoModeProvider()) {
            delay(200)
            val list = DemoData.orders.filter { o ->
                (insuranceType.isNullOrBlank() || insuranceType == "All" || o.insuranceType.equals(insuranceType, true)) &&
                    (state.isNullOrBlank() || state == "All" || o.customerState.equals(state, true)) &&
                    (paymentStatus.isNullOrBlank() || paymentStatus == "All" || o.paymentStatus.equals(paymentStatus, true))
            }.take(limit)
            return Result.success(list)
        }
        return runCatching {
            val res = api().getOrders(
                insuranceType = insuranceType?.takeIf { it != "All" && it.isNotBlank() },
                state = state?.takeIf { it != "All" && it.isNotBlank() },
                paymentStatus = paymentStatus?.takeIf { it != "All" && it.isNotBlank() },
                limit = limit
            )
            if (!res.success) error(res.message ?: "Failed to load orders")
            res.data
        }
    }

    suspend fun createOrder(
        request: CreateOrderRequest,
        productName: String,
        sku: String,
        coverAmount: Double,
        warrantyMonths: Int,
        creator: UserProfile
    ): Result<CreateOrderResponse> {
        if (demoModeProvider()) {
            delay(450)
            val nextId = (DemoData.orders.maxOfOrNull { it.id } ?: 5000) + 1
            val orderNo = "ML-2026-$nextId"
            val policyNo = "NIA-ML-26-${89000 + nextId % 999}"
            val today = dateFmt.format(Date())
            val masked = if (request.customerAadhaar.length >= 4) {
                "XXXX XXXX ${request.customerAadhaar.takeLast(4)}"
            } else "XXXX XXXX 0000"
            val item = OrderItem(
                id = nextId,
                orderNumber = orderNo,
                productName = productName,
                sku = sku,
                amountCharged = request.amountCharged,
                orderDate = today,
                createdBy = creator.id,
                createdByName = creator.fullName,
                createdByRole = creator.role,
                customerName = request.customerName,
                customerPhone = request.customerPhone,
                customerEmail = request.customerEmail,
                customerAddress = request.customerAddress,
                customerCity = request.customerCity,
                customerPin = request.customerPin,
                customerState = request.customerState,
                customerAadhaarMasked = masked,
                paymentMode = request.paymentMode,
                paymentStatus = request.paymentStatus,
                policyNumber = policyNo,
                insuranceType = "Regular",
                coverageAmount = coverAmount,
                startDate = today,
                endDate = "2027-12-29",
                warrantyEndDate = "${2026 + (warrantyMonths / 12)}-12-29",
                pdfUrl = "${baseUrlProvider()}insurance_pdf.php?id=$nextId"
            )
            DemoData.orders.add(0, item)
            return Result.success(
                CreateOrderResponse(
                    success = true,
                    orderId = nextId,
                    orderNumber = orderNo,
                    policyNumber = policyNo,
                    insuranceType = "Regular",
                    amountCharged = request.amountCharged,
                    pdfUrl = item.pdfUrl,
                    message = "Order created and insurance issued."
                )
            )
        }
        return runCatching {
            val res = api().createOrder(request)
            if (!res.success) error(res.message ?: "Order creation failed")
            res
        }
    }

    suspend fun renewOrder(
        orderId: Int,
        gatewayName: String,
        gatewayTxnId: String,
        premiumAmount: Double
    ): Result<RenewOrderResponse> {
        if (demoModeProvider()) {
            delay(400)
            val idx = DemoData.orders.indexOfFirst { it.id == orderId }
            val newPolicy = "NIA-ML-RN-${System.currentTimeMillis() % 90000 + 10000}"
            val today = dateFmt.format(Date())
            if (idx >= 0) {
                val old = DemoData.orders[idx]
                DemoData.orders[idx] = old.copy(
                    insuranceType = "Renewed",
                    policyNumber = newPolicy,
                    startDate = today,
                    endDate = "2027-12-29",
                    paymentStatus = "Paid"
                )
            }
            return Result.success(
                RenewOrderResponse(
                    success = true,
                    policyNumber = newPolicy,
                    insuranceType = "Renewed",
                    startDate = today,
                    endDate = "2027-12-29",
                    pdfUrl = "${baseUrlProvider()}insurance_pdf.php?id=$orderId",
                    message = "Policy renewed successfully."
                )
            )
        }
        return runCatching {
            val res = api().renewOrder(
                RenewOrderRequest(
                    orderId = orderId,
                    gatewayName = gatewayName,
                    gatewayTxnId = gatewayTxnId,
                    premiumAmount = premiumAmount
                )
            )
            if (!res.success) error(res.message ?: "Policy renewal failed")
            res
        }
    }

    /**
     * Read-only sub-dealer network list for Distributors.
     * Dealer creation happens strictly in Hostinger cPanel backend.
     */
    suspend fun getDealers(): Result<List<UserProfile>> {
        if (demoModeProvider()) {
            delay(180)
            return Result.success(DemoData.dealers.toList())
        }
        return runCatching {
            val res = api().getUsers()
            if (!res.success) error(res.message ?: "Failed to load sub-dealers")
            res.data
        }
    }

    suspend fun postLocation(request: LocationPingRequest): Result<Unit> {
        if (demoModeProvider()) {
            delay(200)
            return Result.success(Unit)
        }
        return runCatching {
            val res = api().postLocation(request)
            if (!res.success) error(res.message ?: "Location ping failed")
        }
    }

    suspend fun getBroadcasts(): Result<List<BroadcastItem>> {
        if (demoModeProvider()) {
            delay(180)
            return Result.success(DemoData.broadcasts.toList())
        }
        return runCatching {
            val res = api().getBroadcasts()
            if (!res.success) error(res.message ?: "Failed to load broadcasts")
            res.data
        }
    }

    suspend fun markBroadcastRead(id: Int): Result<Unit> {
        if (demoModeProvider()) {
            val idx = DemoData.broadcasts.indexOfFirst { it.id == id }
            if (idx >= 0) {
                DemoData.broadcasts[idx] = DemoData.broadcasts[idx].copy(isRead = true)
            }
            return Result.success(Unit)
        }
        return runCatching {
            val res = api().markBroadcastRead(ReadBroadcastRequest(broadcastId = id))
            if (!res.success) error(res.message ?: "Could not mark read")
        }
    }

    suspend fun searchKnowledge(query: String, langCode: String): List<KnowledgeItem> {
        val tokens = query.lowercase(Locale.US)
            .split(Regex("[^a-z0-9]+"))
            .filter { it.length >= 3 }

        if (demoModeProvider()) {
            return matchDemoKnowledge(tokens)
        }

        return runCatching {
            val res = api().searchKnowledge(query = query, lang = langCode, limit = 5)
            if (res.success && res.data.isNotEmpty()) res.data else matchDemoKnowledge(tokens)
        }.getOrElse {
            matchDemoKnowledge(tokens)
        }
    }

    private fun matchDemoKnowledge(tokens: List<String>): List<KnowledgeItem> {
        if (tokens.isEmpty()) return DemoData.knowledgeBase.take(3)
        val scored = DemoData.knowledgeBase.map { item ->
            val haystack = "${item.title} ${item.answer} ${item.category}".lowercase(Locale.US)
            val hits = tokens.count { haystack.contains(it) }
            item to hits
        }.filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }
        return if (scored.isNotEmpty()) scored.take(3) else DemoData.knowledgeBase.take(2)
    }

    suspend fun askAssistant(
        query: String,
        langCode: String,
        langLabel: String,
        kbMatches: List<KnowledgeItem>
    ): AiReplyResult {
        return aiRepository.generateReply(
            query = query,
            languageCode = langCode,
            languageLabel = langLabel,
            kbMatches = kbMatches
        )
    }
}

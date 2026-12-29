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

/**
 * 100% Live Hostinger PHP REST API v1 Repository.
 * Zero demo data, zero mock records, zero offline preview stubs.
 */
class MagicLockRepository(
    private val apiClient: ApiClient,
    private val sessionStore: SessionStore,
    private val aiRepository: AiRepository,
    private val baseUrlProvider: () -> String
) {
    private fun api() = apiClient.service(baseUrlProvider())

    suspend fun login(email: String, password: String): Result<Pair<String, UserProfile>> {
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
        return runCatching {
            val res = api().me()
            if (!res.success || res.user == null) error(res.message ?: "Unable to fetch profile")
            sessionStore.updateUser(res.user)
            res.user
        }
    }

    suspend fun logout() {
        runCatching { api().logout() }
        sessionStore.clearSession()
    }

    suspend fun getProducts(category: String = "", query: String = ""): Result<List<ProductItem>> {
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
        }
    }

    suspend fun createOrder(request: CreateOrderRequest): Result<CreateOrderResponse> {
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

    suspend fun getDealers(): Result<List<UserProfile>> {
        return runCatching {
            val res = api().getUsers()
            if (!res.success) error(res.message ?: "Failed to load sub-dealers")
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
            if (!res.success) error(res.message ?: "Could not mark read")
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

package com.example.ui.state

import android.app.Application
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.ApiClient
import com.example.data.api.BroadcastItem
import com.example.data.api.CreateOrderRequest
import com.example.data.api.CreateOrderResponse
import com.example.data.api.KnowledgeItem
import com.example.data.api.LocationPingRequest
import com.example.data.api.OrderItem
import com.example.data.api.ProductItem
import com.example.data.api.UpdateProfileRequest
import com.example.data.api.UserProfile
import com.example.data.local.SessionStore
import com.example.data.local.StoredSession
import com.example.data.repo.GeminiRestAiRepository
import com.example.data.repo.MagicLockRepository
import com.example.util.PlatformUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val TEMP_PREVIEW_TOKEN = "TEMP_LOCAL_PREVIEW_TOKEN"

data class AiLanguageOption(val code: String, val label: String, val nativeName: String)

val SUPPORTED_AI_LANGUAGES = listOf(
    AiLanguageOption("en", "English", "EN"),
    AiLanguageOption("hi", "Hindi", "हिन्दी"),
    AiLanguageOption("mr", "Marathi", "मराठी"),
    AiLanguageOption("gu", "Gujarati", "ગુજરાતી"),
    AiLanguageOption("ta", "Tamil", "தமிழ்"),
    AiLanguageOption("hinglish", "Hinglish", "HINGLISH")
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val sources: List<KnowledgeItem> = emptyList(),
    val isLoading: Boolean = false,
    val statusNote: String? = null
)

data class MainUiState(
    val session: StoredSession = StoredSession(),
    val isBootstrapped: Boolean = false,
    val isGuestMode: Boolean = false,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val authError: String? = null,
    val dataError: String? = null,
    val toastMessage: String? = null,
    val showSocialGate: Boolean = false,
    val igStepDone: Boolean = false,
    val ytStepDone: Boolean = false,
    val products: List<ProductItem> = emptyList(),
    val orders: List<OrderItem> = emptyList(),
    val dealers: List<UserProfile> = emptyList(),
    val broadcasts: List<BroadcastItem> = emptyList(),
    val scopeFilter: String = "ALL", // ALL, DIRECT, or dealer userId string
    val lastCreatedOrder: CreateOrderResponse? = null,
    val selectedAiLanguage: AiLanguageOption = SUPPORTED_AI_LANGUAGES.first(),
    val isAiThinking: Boolean = false,
    val chatMessages: List<ChatMessage> = listOf(
        ChatMessage(
            id = "welcome",
            isUser = false,
            text = "MAGIC LOCK AI ONLINE. Ask about New India Assurance policies, warranty claims, installations, or orders in English, Hindi, Marathi, Gujarati, Tamil, or Hinglish."
        )
    )
) {
    val user: UserProfile? get() = session.user
    val isTempPreview: Boolean get() = session.token == TEMP_PREVIEW_TOKEN
    val isAuthenticated: Boolean get() = !session.token.isNullOrBlank() && session.user != null
    val isDistributorOrAdmin: Boolean
        get() = user?.role.equals("Distributor", true) || user?.role.equals("Admin", true)
    val unreadBroadcastCount: Int get() = broadcasts.count { !it.isRead }
    val scopedOrders: List<OrderItem>
        get() = when {
            !isDistributorOrAdmin || scopeFilter == "ALL" -> orders
            scopeFilter == "DIRECT" -> orders.filter { it.createdBy == user?.id }
            else -> scopeFilter.toIntOrNull()?.let { id -> orders.filter { it.createdBy == id } } ?: orders
        }

    /**
     * Computes real monthly sales series directly from live orders returned by the API.
     */
    val liveMonthlySales: List<Pair<String, Float>>
        get() {
            if (scopedOrders.isEmpty()) return emptyList()
            val inputFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val labelFmt = SimpleDateFormat("MMM", Locale.US)
            return scopedOrders
                .groupBy { order ->
                    runCatching {
                        val d = inputFmt.parse(order.orderDate.take(10))
                        if (d != null) labelFmt.format(d).uppercase(Locale.US) else order.orderDate.take(7)
                    }.getOrDefault(order.orderDate.take(7).ifBlank { "NOW" })
                }
                .entries
                .take(6)
                .map { (month, list) -> month to list.sumOf { it.amountCharged }.toFloat() }
        }
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val sessionStore = SessionStore(application.applicationContext)
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val apiClient = ApiClient(
        tokenProvider = { _uiState.value.session.token?.takeUnless { it == TEMP_PREVIEW_TOKEN } },
        onUnauthorized = {
            if (_uiState.value.isTempPreview) return@ApiClient
            viewModelScope.launch {
                sessionStore.clearSession()
                _uiState.update {
                    it.copy(
                        isGuestMode = false,
                        orders = emptyList(),
                        dealers = emptyList(),
                        broadcasts = emptyList(),
                        toastMessage = "Session expired. Please sign in again."
                    )
                }
            }
        },
        baseUrlProvider = { _uiState.value.session.baseUrl }
    )

    private val repository = MagicLockRepository(
        apiClient = apiClient,
        sessionStore = sessionStore,
        aiRepository = GeminiRestAiRepository(),
        baseUrlProvider = { _uiState.value.session.baseUrl }
    )

    init {
        viewModelScope.launch {
            sessionStore.sessionFlow.collect { stored ->
                val wasAuth = _uiState.value.isAuthenticated
                _uiState.update { it.copy(session = stored, isBootstrapped = true) }
                val nowAuth = !stored.token.isNullOrBlank() && stored.user != null
                val isTemp = stored.token == TEMP_PREVIEW_TOKEN
                if (nowAuth && !wasAuth && stored.user != null) {
                    if (isTemp) {
                        _uiState.update {
                            it.copy(
                                igStepDone = true,
                                ytStepDone = true,
                                showSocialGate = false
                            )
                        }
                        refreshAllData()
                    } else {
                        val (igDone, ytDone) = sessionStore.getSocialGateState(stored.user.id)
                        _uiState.update {
                            it.copy(
                                igStepDone = igDone,
                                ytStepDone = ytDone,
                                showSocialGate = !(igDone && ytDone)
                            )
                        }
                        refreshAllData()
                    }
                }
            }
        }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun enterGuestMode() {
        _uiState.update { it.copy(isGuestMode = true, authError = null) }
        viewModelScope.launch {
            repository.getProducts().onSuccess { list ->
                _uiState.update { it.copy(products = list) }
            }
        }
    }

    fun exitGuestMode() {
        _uiState.update { it.copy(isGuestMode = false) }
    }

    fun login(email: String, password: String) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(authError = "ENTER REGISTERED EMAIL AND PASSWORD.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, authError = null) }
            val result = repository.login(cleanEmail, password)
            result.onSuccess { (_, user) ->
                val (igDone, ytDone) = sessionStore.getSocialGateState(user.id)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isGuestMode = false,
                        igStepDone = igDone,
                        ytStepDone = ytDone,
                        showSocialGate = !(igDone && ytDone),
                        toastMessage = "WELCOME, ${user.fullName.substringBefore(" ").uppercase(Locale.US)}"
                    )
                }
                refreshAllData()
                syncPreciseGpsAutomatically("Login")
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        authError = err.message ?: "LOGIN FAILED. CHECK CREDENTIALS OR NETWORK."
                    )
                }
            }
        }
    }

    /**
     * Explicit temporary local test login requested by user so all screens can be previewed
     * without waiting for live Hostinger credentials. Marked clearly in UI.
     */
    fun loginTemporary(role: String) {
        val isDistributor = role.equals("Distributor", ignoreCase = true)
        val tempUser = UserProfile(
            id = if (isDistributor) 9001 else 9002,
            fullName = if (isDistributor) "Temp Distributor" else "Temp Dealer",
            email = if (isDistributor) "distributor.temp@magiclockdc.com" else "dealer.temp@magiclockdc.com",
            phone = "9999999999",
            role = if (isDistributor) "Distributor" else "Dealer",
            state = "Maharashtra",
            city = "Mumbai",
            address = "Temporary Preview Account",
            dob = "1995-01-01",
            bloodGroup = "O+",
            parentName = if (isDistributor) "" else "Magic Lock HQ"
        )
        viewModelScope.launch {
            sessionStore.saveSession(
                token = TEMP_PREVIEW_TOKEN,
                expiresAt = "TEMP_SESSION",
                user = tempUser
            )
            _uiState.update {
                it.copy(
                    isLoading = false,
                    isGuestMode = false,
                    authError = null,
                    dataError = null,
                    igStepDone = true,
                    ytStepDone = true,
                    showSocialGate = false,
                    toastMessage = "TEMP ${tempUser.role.uppercase(Locale.US)} LOGIN ACTIVE"
                )
            }
            refreshAllData()
            syncPreciseGpsAutomatically("TempLogin")
        }
    }

    fun markInstagramDone() {
        val uid = _uiState.value.user?.id ?: return
        viewModelScope.launch {
            val ytDone = _uiState.value.ytStepDone
            sessionStore.setSocialStep(uid, instagramDone = true, youtubeDone = ytDone)
            _uiState.update {
                it.copy(igStepDone = true, showSocialGate = !(true && ytDone))
            }
        }
    }

    fun markYouTubeDone() {
        val uid = _uiState.value.user?.id ?: return
        viewModelScope.launch {
            val igDone = _uiState.value.igStepDone
            sessionStore.setSocialStep(uid, instagramDone = igDone, youtubeDone = true)
            _uiState.update {
                it.copy(
                    ytStepDone = true,
                    showSocialGate = !(igDone && true),
                    toastMessage = if (igDone) "ONBOARDING COMPLETE" else null
                )
            }
        }
    }

    fun refreshAllData(syncGps: Boolean = true) {
        viewModelScope.launch {
            if (_uiState.value.isTempPreview) {
                // Keep temp session free of 401 notices; still try public products catalog.
                val productsRes = repository.getProducts()
                _uiState.update { state ->
                    state.copy(
                        isRefreshing = false,
                        dataError = null,
                        products = productsRes.getOrDefault(state.products).ifEmpty {
                            listOf(
                                ProductItem(
                                    id = 1,
                                    sku = "ML-BIO-X9",
                                    name = "Magic Lock Biometric Pro X9",
                                    category = "Smart Door Locks",
                                    description = "Preview catalog item for temporary test login.",
                                    price = 12999.0,
                                    mrp = 15999.0,
                                    warrantyMonths = 24,
                                    insuranceCoverAmount = 100000.0,
                                    stockQty = 15
                                ),
                                ProductItem(
                                    id = 2,
                                    sku = "ML-SH-500",
                                    name = "Magic Lock Shutter Guard Pro",
                                    category = "Shutter Locks",
                                    description = "Preview catalog item for temporary test login.",
                                    price = 8499.0,
                                    mrp = 10999.0,
                                    warrantyMonths = 12,
                                    insuranceCoverAmount = 75000.0,
                                    stockQty = 20
                                )
                            )
                        }
                    )
                }
                if (syncGps) syncPreciseGpsAutomatically("HeaderRefresh")
                return@launch
            }
            _uiState.update { it.copy(isRefreshing = true, dataError = null) }
            val productsRes = repository.getProducts()
            val ordersRes = repository.getOrders(limit = 100)
            val dealersRes = if (_uiState.value.isDistributorOrAdmin) repository.getDealers() else Result.success(emptyList())
            val broadcastsRes = repository.getBroadcasts()
            val firstError = listOfNotNull(
                ordersRes.exceptionOrNull()?.message,
                productsRes.exceptionOrNull()?.message
            ).firstOrNull()
            _uiState.update { state ->
                state.copy(
                    isRefreshing = false,
                    dataError = firstError,
                    products = productsRes.getOrDefault(state.products),
                    orders = ordersRes.getOrDefault(state.orders),
                    dealers = dealersRes.getOrDefault(state.dealers),
                    broadcasts = broadcastsRes.getOrDefault(state.broadcasts)
                )
            }
            if (syncGps && _uiState.value.isAuthenticated) {
                syncPreciseGpsAutomatically("HeaderRefresh")
            }
        }
    }

    fun refreshProductsOnly() {
        viewModelScope.launch {
            repository.getProducts()
                .onSuccess { list -> _uiState.update { it.copy(products = list) } }
                .onFailure { err -> _uiState.update { it.copy(toastMessage = err.message ?: "Failed to load products") } }
        }
    }

    fun setScopeFilter(filter: String) {
        _uiState.update { it.copy(scopeFilter = filter) }
    }

    fun submitOrder(
        product: ProductItem,
        quantity: Int,
        amountCharged: Double,
        customerName: String,
        customerPhone: String,
        customerEmail: String,
        customerAddress: String,
        customerCity: String,
        customerPin: String,
        customerState: String,
        customerAadhaar: String,
        paymentMode: String,
        paymentStatus: String,
        paymentRef: String,
        serialNumber: String,
        notes: String,
        onComplete: (CreateOrderResponse) -> Unit
    ) {
        if (_uiState.value.isTempPreview) {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
            val num = (1000..9999).random()
            val orderNo = "TEMP-$num"
            val policyNo = "POL-TEMP-$num"
            val created = CreateOrderResponse(
                success = true,
                orderId = num,
                orderNumber = orderNo,
                policyNumber = policyNo,
                message = "Saved in temporary local session"
            )
            val localOrder = OrderItem(
                id = num,
                orderNumber = orderNo,
                productName = product.name,
                sku = product.sku,
                amountCharged = amountCharged,
                orderDate = today,
                createdBy = _uiState.value.user?.id ?: 0,
                createdByName = _uiState.value.user?.fullName ?: "Temp User",
                createdByRole = _uiState.value.user?.role ?: "Dealer",
                customerName = customerName.trim(),
                customerPhone = customerPhone.trim(),
                customerEmail = customerEmail.trim(),
                customerAddress = customerAddress.trim(),
                customerCity = customerCity.trim(),
                customerPin = customerPin.trim(),
                customerState = customerState.trim(),
                customerAadhaarMasked = "XXXX-XXXX-${customerAadhaar.takeLast(4)}",
                paymentMode = paymentMode,
                paymentStatus = paymentStatus,
                policyNumber = policyNo,
                insuranceType = "Regular",
                coverageAmount = product.insuranceCoverAmount,
                startDate = today,
                endDate = today,
                pdfUrl = ""
            )
            _uiState.update { state ->
                state.copy(
                    isLoading = false,
                    lastCreatedOrder = created,
                    orders = listOf(localOrder) + state.orders,
                    toastMessage = "TEMP ORDER $orderNo SAVED LOCALLY"
                )
            }
            onComplete(created)
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val res = repository.createOrder(
                CreateOrderRequest(
                    productId = product.id,
                    quantity = quantity,
                    customerName = customerName.trim(),
                    customerPhone = customerPhone.trim(),
                    customerEmail = customerEmail.trim(),
                    customerAddress = customerAddress.trim(),
                    customerCity = customerCity.trim(),
                    customerPin = customerPin.trim(),
                    customerState = customerState.trim(),
                    customerAadhaar = customerAadhaar.trim(),
                    unitPrice = product.price,
                    amountCharged = amountCharged,
                    paymentMode = paymentMode,
                    paymentStatus = paymentStatus,
                    paymentRef = paymentRef.trim(),
                    serialNumber = serialNumber.trim(),
                    notes = notes.trim()
                )
            )
            res.onSuccess { created ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        lastCreatedOrder = created,
                        toastMessage = "ORDER ${created.orderNumber} CREATED"
                    )
                }
                refreshAllData(syncGps = false)
                syncPreciseGpsAutomatically("OrderPunch")
                onComplete(created)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, toastMessage = err.message ?: "Order submission failed")
                }
            }
        }
    }

    fun renewPolicy(
        orderId: Int,
        gatewayName: String,
        txnId: String,
        premiumAmount: Double,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val res = repository.renewOrder(orderId, gatewayName, txnId, premiumAmount)
            res.onSuccess { renewed ->
                _uiState.update {
                    it.copy(isLoading = false, toastMessage = "POLICY RENEWED: ${renewed.policyNumber}")
                }
                refreshAllData(syncGps = false)
                onSuccess(renewed.policyNumber)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, toastMessage = err.message ?: "Renewal failed")
                }
            }
        }
    }

    fun markBroadcastRead(id: Int) {
        viewModelScope.launch {
            repository.markBroadcastRead(id).onSuccess {
                _uiState.update { state ->
                    state.copy(
                        broadcasts = state.broadcasts.map { if (it.id == id) it.copy(isRead = true) else it }
                    )
                }
            }
        }
    }

    fun updateWidgetVisibility(graph: Boolean, orders: Boolean, topProduct: Boolean, pending: Boolean) {
        viewModelScope.launch {
            sessionStore.updateWidgets(graph, orders, topProduct, pending)
            _uiState.update { it.copy(toastMessage = "DASHBOARD LAYOUT SAVED") }
        }
    }

    fun saveAvatarUri(uriString: String) {
        viewModelScope.launch {
            sessionStore.setAvatarUri(uriString)
            _uiState.update { it.copy(toastMessage = "PROFILE PHOTO UPDATED") }
        }
    }

    fun updateProfileFull(
        fullName: String,
        email: String,
        phone: String,
        dob: String,
        bloodGroup: String,
        address: String,
        state: String,
        newPhotoUri: String?,
        onDone: () -> Unit
    ) {
        val current = _uiState.value.user ?: return
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            if (!newPhotoUri.isNullOrBlank()) {
                sessionStore.setAvatarUri(newPhotoUri)
            }
            if (_uiState.value.isTempPreview) {
                val updated = current.copy(
                    fullName = fullName.trim().ifBlank { current.fullName },
                    email = email.trim().ifBlank { current.email },
                    phone = phone.trim().ifBlank { current.phone },
                    dob = dob.trim(),
                    bloodGroup = bloodGroup.trim(),
                    address = address.trim(),
                    state = state.trim().ifBlank { current.state }
                )
                sessionStore.updateUser(updated)
                _uiState.update { it.copy(isLoading = false, toastMessage = "TEMP PROFILE UPDATED LOCALLY") }
                onDone()
                return@launch
            }
            val photoBase64 = PlatformUtils.encodeUriToBase64(ctx, newPhotoUri ?: _uiState.value.session.avatarUri)
            val res = repository.updateProfile(
                currentUser = current,
                request = UpdateProfileRequest(
                    fullName = fullName.trim().ifBlank { current.fullName },
                    email = email.trim().ifBlank { current.email },
                    phone = phone.trim().ifBlank { current.phone },
                    dob = dob.trim(),
                    bloodGroup = bloodGroup.trim(),
                    address = address.trim(),
                    state = state.trim().ifBlank { current.state },
                    profilePhotoBase64 = photoBase64
                )
            )
            res.onSuccess {
                _uiState.update { it.copy(isLoading = false, toastMessage = "PROFILE UPDATED") }
                onDone()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, toastMessage = err.message ?: "Profile update failed")
                }
            }
        }
    }

    /**
     * Automatically traces and syncs precise GPS coordinates to POST /api/v1/locations.php
     * on login, header refresh, and order punch (no manual button needed).
     */
    fun syncPreciseGpsAutomatically(activityType: String = "CheckIn") {
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            val loc = PlatformUtils.fetchCurrentLocation(ctx) ?: return@launch
            val nowLabel = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
            val coordsLabel = "${String.format(Locale.US, "%.4f", loc.latitude)}, ${String.format(Locale.US, "%.4f", loc.longitude)}"
            sessionStore.saveLastGps(nowLabel, coordsLabel, loc.city, loc.state, loc.latitude, loc.longitude)
            if (_uiState.value.isAuthenticated && !_uiState.value.isTempPreview) {
                val battery = PlatformUtils.batteryPercent(ctx)
                repository.postLocation(
                    LocationPingRequest(
                        latitude = loc.latitude,
                        longitude = loc.longitude,
                        accuracyMeters = loc.accuracyMeters,
                        city = loc.city,
                        state = loc.state,
                        addressLabel = loc.addressLabel,
                        activityType = activityType,
                        deviceInfo = "${Build.MANUFACTURER} ${Build.MODEL}",
                        batteryPct = battery
                    )
                )
            }
        }
    }

    fun selectAiLanguage(option: AiLanguageOption) {
        _uiState.update { it.copy(selectedAiLanguage = option) }
    }

    fun sendAiMessage(rawQuery: String) {
        val query = rawQuery.trim()
        if (query.isEmpty() || _uiState.value.isAiThinking) return
        val lang = _uiState.value.selectedAiLanguage
        val userMsg = ChatMessage(id = "u_${System.currentTimeMillis()}", isUser = true, text = query)
        val aiMsgId = "a_${System.currentTimeMillis() + 1}"
        val loadingPlaceholder = ChatMessage(id = aiMsgId, isUser = false, text = "", isLoading = true)
        _uiState.update {
            it.copy(
                isAiThinking = true,
                chatMessages = it.chatMessages + userMsg + loadingPlaceholder
            )
        }
        viewModelScope.launch {
            val kbMatches = repository.searchKnowledge(query, lang.code)
            val reply = repository.askAssistant(
                query = query,
                langCode = lang.code,
                langLabel = lang.label,
                kbMatches = kbMatches
            )
            _uiState.update { state ->
                state.copy(
                    isAiThinking = false,
                    chatMessages = state.chatMessages.map { msg ->
                        if (msg.id == aiMsgId) {
                            msg.copy(
                                text = reply.text,
                                sources = kbMatches,
                                isLoading = false,
                                statusNote = reply.statusNote
                            )
                        } else msg
                    }
                )
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _uiState.update {
                it.copy(
                    isGuestMode = false,
                    showSocialGate = false,
                    scopeFilter = "ALL",
                    orders = emptyList(),
                    dealers = emptyList(),
                    broadcasts = emptyList(),
                    products = emptyList(),
                    toastMessage = "SIGNED OUT"
                )
            }
        }
    }
}

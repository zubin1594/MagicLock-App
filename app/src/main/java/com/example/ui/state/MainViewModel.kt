package com.example.ui.state

import android.app.Application
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.ApiClient
import com.example.data.api.BroadcastItem
import com.example.data.api.CreateDealerRequest
import com.example.data.api.CreateOrderRequest
import com.example.data.api.CreateOrderResponse
import com.example.data.api.KnowledgeItem
import com.example.data.api.LocationPingRequest
import com.example.data.api.OrderItem
import com.example.data.api.ProductItem
import com.example.data.api.UserProfile
import com.example.data.local.SessionStore
import com.example.data.local.StoredSession
import com.example.data.repo.FirebaseAiRepository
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

data class AiLanguageOption(val code: String, val label: String, val nativeName: String)

val SUPPORTED_AI_LANGUAGES = listOf(
    AiLanguageOption("en", "English", "English"),
    AiLanguageOption("hi", "Hindi", "हिन्दी"),
    AiLanguageOption("mr", "Marathi", "मराठी"),
    AiLanguageOption("gu", "Gujarati", "ગુજરાતી"),
    AiLanguageOption("ta", "Tamil", "தமிழ்"),
    AiLanguageOption("hinglish", "Hinglish", "Hinglish")
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val sources: List<KnowledgeItem> = emptyList(),
    val isStreaming: Boolean = false,
    val isError: Boolean = false,
    val retryQuery: String? = null
)

data class MainUiState(
    val session: StoredSession = StoredSession(),
    val isBootstrapped: Boolean = false,
    val isGuestMode: Boolean = false,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val authError: String? = null,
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
            text = "Namaste! I'm the Magic Lock Gemini AI assistant. Ask me about New India Assurance policies, warranty claims, product installation, or partner orders in English, Hindi, Marathi, Gujarati, Tamil, or Hinglish."
        )
    )
) {
    val user: UserProfile? get() = session.user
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
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val sessionStore = SessionStore(application.applicationContext)
    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val apiClient = ApiClient(
        tokenProvider = { _uiState.value.session.token },
        onUnauthorized = {
            viewModelScope.launch {
                sessionStore.clearSession()
                _uiState.update {
                    it.copy(
                        isGuestMode = false,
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
        aiRepository = FirebaseAiRepository(),
        demoModeProvider = { _uiState.value.session.demoMode },
        baseUrlProvider = { _uiState.value.session.baseUrl }
    )

    init {
        viewModelScope.launch {
            sessionStore.sessionFlow.collect { stored ->
                val wasAuth = _uiState.value.isAuthenticated
                _uiState.update { it.copy(session = stored, isBootstrapped = true) }
                val nowAuth = !stored.token.isNullOrBlank() && stored.user != null
                if (nowAuth && !wasAuth && stored.user != null) {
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

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun clearAuthError() {
        _uiState.update { it.copy(authError = null) }
    }

    fun setDemoMode(enabled: Boolean) {
        viewModelScope.launch {
            sessionStore.setDemoMode(enabled)
            _uiState.update {
                it.copy(toastMessage = if (enabled) "Demo / Offline Preview enabled" else "Live Hostinger API mode active")
            }
            if (_uiState.value.isAuthenticated) refreshAllData()
        }
    }

    fun setBaseUrl(url: String) {
        viewModelScope.launch {
            sessionStore.setBaseUrl(url)
            _uiState.update { it.copy(toastMessage = "API endpoint saved") }
        }
    }

    fun enterGuestMode() {
        _uiState.update { it.copy(isGuestMode = true, authError = null) }
        viewModelScope.launch {
            val productsRes = repository.getProducts()
            productsRes.getOrNull()?.let { list ->
                _uiState.update { it.copy(products = list) }
            }
        }
    }

    fun exitGuestMode() {
        _uiState.update { it.copy(isGuestMode = false) }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _uiState.update { it.copy(authError = "Please enter email and password.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, authError = null) }
            val result = repository.login(email, password)
            result.onSuccess { (_, user) ->
                val (igDone, ytDone) = sessionStore.getSocialGateState(user.id)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isGuestMode = false,
                        igStepDone = igDone,
                        ytStepDone = ytDone,
                        showSocialGate = !(igDone && ytDone),
                        toastMessage = "Welcome back, ${user.fullName.substringBefore(" ")}!"
                    )
                }
                refreshAllData()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        authError = err.message ?: "Login failed. Check credentials or API URL."
                    )
                }
            }
        }
    }

    fun markInstagramDone() {
        val uid = _uiState.value.user?.id ?: return
        viewModelScope.launch {
            val ytDone = _uiState.value.ytStepDone
            sessionStore.setSocialStep(uid, instagramDone = true, youtubeDone = ytDone)
            _uiState.update {
                it.copy(
                    igStepDone = true,
                    showSocialGate = !(true && ytDone)
                )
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
                    toastMessage = if (igDone) "Onboarding complete! Welcome to Magic Lock." else null
                )
            }
        }
    }

    fun refreshAllData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            val productsRes = repository.getProducts()
            val ordersRes = repository.getOrders(limit = 50)
            val dealersRes = if (_uiState.value.isDistributorOrAdmin) repository.getDealers() else Result.success(emptyList())
            val broadcastsRes = repository.getBroadcasts()
            _uiState.update { state ->
                state.copy(
                    isRefreshing = false,
                    products = productsRes.getOrDefault(state.products),
                    orders = ordersRes.getOrDefault(state.orders),
                    dealers = dealersRes.getOrDefault(state.dealers),
                    broadcasts = broadcastsRes.getOrDefault(state.broadcasts)
                )
            }
        }
    }

    fun setScopeFilter(filter: String) {
        _uiState.update { it.copy(scopeFilter = filter) }
    }

    fun clearLastCreatedOrder() {
        _uiState.update { it.copy(lastCreatedOrder = null) }
    }

    fun submitOrder(
        product: ProductItem,
        quantity: Int,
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
        val creator = _uiState.value.user ?: return
        val subtotal = product.price * quantity
        val gst = subtotal * (product.gstPercent / 100.0)
        val total = subtotal + gst
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val res = repository.createOrder(
                request = CreateOrderRequest(
                    productId = product.id,
                    quantity = quantity,
                    customerName = customerName,
                    customerPhone = customerPhone,
                    customerEmail = customerEmail,
                    customerAddress = customerAddress,
                    customerCity = customerCity,
                    customerPin = customerPin,
                    customerState = customerState,
                    customerAadhaar = customerAadhaar,
                    unitPrice = product.price,
                    amountCharged = total,
                    paymentMode = paymentMode,
                    paymentStatus = paymentStatus,
                    paymentRef = paymentRef,
                    serialNumber = serialNumber,
                    notes = notes
                ),
                productName = product.name,
                sku = product.sku,
                coverAmount = product.insuranceCoverAmount,
                warrantyMonths = product.warrantyMonths,
                creator = creator
            )
            res.onSuccess { created ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        lastCreatedOrder = created,
                        toastMessage = "Order ${created.orderNumber} created!"
                    )
                }
                refreshAllData()
                pingGpsLocation(activityType = "OrderPunch")
                onComplete(created)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, toastMessage = err.message ?: "Failed to create order")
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
                    it.copy(
                        isLoading = false,
                        toastMessage = "Policy renewed: ${renewed.policyNumber}"
                    )
                }
                refreshAllData()
                onSuccess(renewed.policyNumber)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, toastMessage = err.message ?: "Renewal failed")
                }
            }
        }
    }

    fun addSubDealer(request: CreateDealerRequest, onDone: () -> Unit) {
        val parent = _uiState.value.user ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val res = repository.createDealer(request, parent)
            res.onSuccess { dealer ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        toastMessage = "Sub-dealer ${dealer.fullName} added!"
                    )
                }
                refreshAllData()
                onDone()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, toastMessage = err.message ?: "Could not add dealer")
                }
            }
        }
    }

    fun markBroadcastRead(id: Int) {
        viewModelScope.launch {
            repository.markBroadcastRead(id)
            _uiState.update { state ->
                state.copy(
                    broadcasts = state.broadcasts.map { if (it.id == id) it.copy(isRead = true) else it }
                )
            }
        }
    }

    fun updateWidgetVisibility(graph: Boolean, orders: Boolean, topProduct: Boolean, pending: Boolean) {
        viewModelScope.launch {
            sessionStore.updateWidgets(graph, orders, topProduct, pending)
            _uiState.update { it.copy(toastMessage = "Dashboard layout updated") }
        }
    }

    fun saveAvatarUri(uriString: String) {
        viewModelScope.launch {
            sessionStore.setAvatarUri(uriString)
            _uiState.update { it.copy(toastMessage = "Profile photo updated") }
        }
    }

    fun updateProfileLocally(name: String, phone: String, city: String, state: String) {
        val current = _uiState.value.user ?: return
        viewModelScope.launch {
            val updated = current.copy(
                fullName = name.ifBlank { current.fullName },
                phone = phone.ifBlank { current.phone },
                city = city.ifBlank { current.city },
                state = state.ifBlank { current.state }
            )
            sessionStore.updateUser(updated)
            _uiState.update { it.copy(toastMessage = "Profile updated") }
        }
    }

    fun pingGpsLocation(activityType: String = "CheckIn", manual: Boolean = false) {
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            val loc = PlatformUtils.fetchCurrentLocation(ctx)
            if (loc == null) {
                if (manual) _uiState.update { it.copy(toastMessage = "Enable Location permission to capture GPS") }
                return@launch
            }
            val nowLabel = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
            val coordsLabel = "${String.format(Locale.US, "%.4f", loc.latitude)}, ${String.format(Locale.US, "%.4f", loc.longitude)}"
            sessionStore.saveLastGps(nowLabel, coordsLabel)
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
            if (manual) {
                _uiState.update { it.copy(toastMessage = "GPS synced ($coordsLabel)") }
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
        val streamingPlaceholder = ChatMessage(
            id = aiMsgId,
            isUser = false,
            text = "",
            isStreaming = true
        )
        _uiState.update {
            it.copy(
                isAiThinking = true,
                chatMessages = it.chatMessages + userMsg + streamingPlaceholder
            )
        }
        viewModelScope.launch {
            val kbMatches = repository.searchKnowledge(query, lang.code)
            val result = repository.askGeminiStream(
                query = query,
                langCode = lang.code,
                langLabel = lang.label,
                kbMatches = kbMatches,
                onChunk = { accumulated ->
                    _uiState.update { state ->
                        state.copy(
                            chatMessages = state.chatMessages.map { msg ->
                                if (msg.id == aiMsgId) {
                                    msg.copy(text = accumulated, sources = kbMatches, isStreaming = true)
                                } else msg
                            }
                        )
                    }
                }
            )
            result.onSuccess { finalText ->
                _uiState.update { state ->
                    state.copy(
                        isAiThinking = false,
                        chatMessages = state.chatMessages.map { msg ->
                            if (msg.id == aiMsgId) {
                                msg.copy(text = finalText, sources = kbMatches, isStreaming = false, isError = false)
                            } else msg
                        }
                    )
                }
            }.onFailure { err ->
                val errorText = err.message?.takeIf { it.isNotBlank() }
                    ?: "Gemini could not respond right now. Please check your connection and try again."
                _uiState.update { state ->
                    state.copy(
                        isAiThinking = false,
                        chatMessages = state.chatMessages.map { msg ->
                            if (msg.id == aiMsgId) {
                                msg.copy(
                                    text = errorText,
                                    isStreaming = false,
                                    isError = true,
                                    retryQuery = query
                                )
                            } else msg
                        }
                    )
                }
            }
        }
    }

    fun retryAiMessage(errorMsgId: String, query: String) {
        _uiState.update { state ->
            state.copy(chatMessages = state.chatMessages.filterNot { it.id == errorMsgId })
        }
        sendAiMessage(query)
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _uiState.update {
                it.copy(
                    isGuestMode = false,
                    showSocialGate = false,
                    scopeFilter = "ALL",
                    toastMessage = "Signed out securely"
                )
            }
        }
    }
}

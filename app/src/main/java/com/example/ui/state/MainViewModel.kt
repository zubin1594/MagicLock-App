package com.example.ui.state

import android.app.Application
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.ApiClient
import com.example.data.api.BroadcastItem
import com.example.data.api.CreateOrderRequest
import com.example.data.api.CreateOrderResponse
import com.example.data.api.CreateServiceRequest
import com.example.data.api.GuestRenewInsuranceRequest
import com.example.data.api.GuestRenewInsuranceResponse
import com.example.data.api.GuestWarrantyRequest
import com.example.data.api.GuestWarrantyResponse
import com.example.data.api.KnowledgeItem
import com.example.data.api.LeadItem
import com.example.data.api.LocationPingRequest
import com.example.data.api.OrderItem
import com.example.data.api.ProductItem
import com.example.data.api.RenewOrderResponse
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

data class AiLanguageOption(val code: String, val label: String, val nativeName: String)

val SUPPORTED_AI_LANGUAGES = listOf(
    AiLanguageOption("en", "English", "EN"),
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
    val leads: List<LeadItem> = emptyList(),
    val scopeFilter: String = "ALL", // ALL, DIRECT, or dealer userId string
    val lastCreatedOrder: CreateOrderResponse? = null,
    val selectedAiLanguage: AiLanguageOption = SUPPORTED_AI_LANGUAGES.first(),
    val isAiThinking: Boolean = false,
    val chatMessages: List<ChatMessage> = listOf(
        ChatMessage(
            id = "welcome",
            isUser = false,
            text = "Hello! I am the Magic Lock AI Assistant grounded in magiclockdc.com Knowledge Base. Ask about products, warranty registration, New India Assurance policies, or installation in English, Hindi, Marathi, Gujarati, Tamil, or Hinglish."
        )
    )
) {
    val user: UserProfile? get() = session.user
    val isAuthenticated: Boolean get() = !session.token.isNullOrBlank() && session.user != null
    val isTelecaller: Boolean get() = user?.role.equals("Telecaller", ignoreCase = true)
    val isDistributorOrAdmin: Boolean
        get() = user?.role.equals("Distributor", true) || user?.role.equals("Admin", true)
    val unreadBroadcastCount: Int get() = broadcasts.count { !it.isRead }

    val scopedOrders: List<OrderItem>
        get() = when {
            !isDistributorOrAdmin || scopeFilter == "ALL" -> orders
            scopeFilter == "DIRECT" -> orders.filter { it.createdBy == user?.id }
            else -> scopeFilter.toIntOrNull()?.let { id -> orders.filter { it.createdBy == id } } ?: orders
        }

    val liveMonthlySales: List<Pair<String, Float>>
        get() {
            if (scopedOrders.isEmpty()) return emptyList()
            val inputFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val labelFmt = SimpleDateFormat("MMM", Locale.US)
            return scopedOrders
                .groupBy { order ->
                    runCatching {
                        val d = inputFmt.parse(order.orderDate.take(10))
                        if (d != null) labelFmt.format(d) else order.orderDate.take(7)
                    }.getOrDefault(order.orderDate.take(7).ifBlank { "Now" })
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
        tokenProvider = { _uiState.value.session.token },
        onUnauthorized = {
            viewModelScope.launch {
                sessionStore.clearSession()
                _uiState.update {
                    it.copy(
                        isGuestMode = false,
                        orders = emptyList(),
                        dealers = emptyList(),
                        broadcasts = emptyList(),
                        leads = emptyList(),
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
                if (nowAuth && !wasAuth && stored.user != null) {
                    val (igDone, ytDone) = sessionStore.getSocialGateState(stored.user.id)
                    _uiState.update {
                        it.copy(
                            igStepDone = igDone,
                            ytStepDone = ytDone,
                            showSocialGate = !(igDone && ytDone)
                        )
                    }
                    // Verify live session via /auth.php?action=me and hydrate role workspace
                    launch { repository.fetchMe() }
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
        if (cleanEmail.isBlank() || !cleanEmail.contains("@") || password.isBlank()) {
            _uiState.update { it.copy(authError = "Please enter a valid registered email and password.") }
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
                        toastMessage = "Welcome, ${user.fullName.substringBefore(" ")}"
                    )
                }
                refreshAllData()
                syncPreciseGpsAutomatically("Login")
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        authError = err.message ?: "Sign in failed. Please check credentials or server connection."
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
                    toastMessage = if (igDone) "Welcome to Magic Lock!" else null
                )
            }
        }
    }

    fun refreshAllData(syncGps: Boolean = true) {
        viewModelScope.launch {
            if (!_uiState.value.isAuthenticated) return@launch
            _uiState.update { it.copy(isRefreshing = true, dataError = null) }

            if (_uiState.value.isTelecaller) {
                val leadsRes = repository.getLeads()
                val broadcastsRes = repository.getBroadcasts()
                _uiState.update { state ->
                    state.copy(
                        isRefreshing = false,
                        dataError = leadsRes.exceptionOrNull()?.message,
                        leads = leadsRes.getOrDefault(state.leads),
                        broadcasts = broadcastsRes.getOrDefault(state.broadcasts)
                    )
                }
            } else {
                val productsRes = repository.getProducts()
                val ordersRes = repository.getOrders(limit = 100)
                val dealersRes = if (_uiState.value.isDistributorOrAdmin) {
                    repository.getDealers()
                } else {
                    Result.success(emptyList())
                }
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
            }

            if (syncGps && _uiState.value.isAuthenticated) {
                syncPreciseGpsAutomatically("AutoSync")
            }
        }
    }

    fun refreshProductsOnly() {
        viewModelScope.launch {
            repository.getProducts()
                .onSuccess { list -> _uiState.update { it.copy(products = list) } }
                .onFailure { err -> _uiState.update { it.copy(toastMessage = err.message ?: "Unable to load products") } }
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
                        toastMessage = "Order ${created.orderNumber} punched successfully"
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
        onSuccess: (RenewOrderResponse) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val res = repository.renewOrder(orderId, gatewayName, txnId, premiumAmount)
            res.onSuccess { renewed ->
                _uiState.update {
                    it.copy(isLoading = false, toastMessage = "Policy renewed: ${renewed.policyNumber}")
                }
                refreshAllData(syncGps = false)
                onSuccess(renewed)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, toastMessage = err.message ?: "Renewal failed")
                }
            }
        }
    }

    fun submitServiceTicket(
        requestType: String,
        orderOrSerial: String,
        customerName: String,
        customerPhone: String,
        customerCity: String,
        customerState: String,
        issue: String,
        extensionYears: Int = 0,
        onSuccess: (String) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val res = repository.createService(
                CreateServiceRequest(
                    requestType = requestType,
                    orderOrSerial = orderOrSerial.trim(),
                    customerName = customerName.trim(),
                    customerPhone = customerPhone.trim(),
                    customerCity = customerCity.trim(),
                    customerState = customerState.trim(),
                    issue = issue.trim(),
                    extensionYears = extensionYears
                )
            )
            res.onSuccess { created ->
                val ref = created.ticketNumber.ifBlank { orderOrSerial }
                _uiState.update {
                    it.copy(isLoading = false, toastMessage = "Submitted successfully: $ref")
                }
                onSuccess(ref)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, toastMessage = err.message ?: "Request submission failed")
                }
            }
        }
    }

    // Guest Public Endpoints (/guest_warranty.php)
    fun submitGuestWarranty(
        request: GuestWarrantyRequest,
        onSuccess: (GuestWarrantyResponse) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val res = repository.registerGuestWarranty(request)
            res.onSuccess { created ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        toastMessage = "Warranty registered: ${created.warrantyCode.ifBlank { "Confirmed" }}"
                    )
                }
                onSuccess(created)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, toastMessage = err.message ?: "Warranty registration failed")
                }
            }
        }
    }

    fun submitGuestInsuranceRenewal(
        request: GuestRenewInsuranceRequest,
        onSuccess: (GuestRenewInsuranceResponse) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val res = repository.renewGuestInsurance(request)
            res.onSuccess { renewed ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        toastMessage = "Insurance renewed: ${renewed.policyNumber}"
                    )
                }
                onSuccess(renewed)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, toastMessage = err.message ?: "Insurance renewal failed")
                }
            }
        }
    }

    // Telecaller Meta Ads CRM (/leads.php)
    fun refreshLeads(status: String? = null, query: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, dataError = null) }
            val res = repository.getLeads(status = status, query = query)
            res.onSuccess { list ->
                _uiState.update { it.copy(isRefreshing = false, leads = list) }
            }.onFailure { err ->
                _uiState.update { it.copy(isRefreshing = false, dataError = err.message ?: "Unable to fetch leads") }
            }
        }
    }

    fun logLeadInteraction(leadId: Int, interactionType: String) {
        val timestamp = PlatformUtils.nowIsoTimestamp()
        viewModelScope.launch {
            val res = repository.logLeadInteraction(leadId, interactionType, timestamp)
            res.onSuccess { updatedLead ->
                _uiState.update { state ->
                    val newList = if (updatedLead != null) {
                        state.leads.map { if (it.id == leadId) updatedLead else it }
                    } else {
                        state.leads.map { lead ->
                            if (lead.id != leadId) lead
                            else if (interactionType == "call_attempted") {
                                lead.copy(
                                    callAttempted = true,
                                    callCount = lead.callCount + 1,
                                    lastCallAt = timestamp,
                                    status = if (lead.status.equals("Unattended", true)) "Attended" else lead.status
                                )
                            } else {
                                lead.copy(
                                    whatsappSent = true,
                                    whatsappCount = lead.whatsappCount + 1,
                                    lastWhatsappAt = timestamp,
                                    status = if (lead.status.equals("Unattended", true)) "Attended" else lead.status
                                )
                            }
                        }
                    }
                    state.copy(
                        leads = newList,
                        toastMessage = if (interactionType == "call_attempted") {
                            "Call logged at ${PlatformUtils.nowDisplayTime()}"
                        } else {
                            "WhatsApp interaction logged"
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(toastMessage = err.message ?: "Unable to sync interaction log")
                }
            }
        }
    }

    fun updateLeadDetails(
        leadId: Int,
        status: String,
        nextFollowupAt: String,
        notes: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val res = repository.updateLead(leadId, status, nextFollowupAt.trim(), notes.trim())
            res.onSuccess { updatedLead ->
                _uiState.update { state ->
                    val updatedList = if (updatedLead != null) {
                        state.leads.map { if (it.id == leadId) updatedLead else it }
                    } else {
                        state.leads.map { lead ->
                            if (lead.id == leadId) {
                                lead.copy(
                                    status = status,
                                    nextFollowupAt = nextFollowupAt.trim(),
                                    notes = notes.trim()
                                )
                            } else lead
                        }
                    }
                    state.copy(
                        isLoading = false,
                        leads = updatedList,
                        toastMessage = "Follow-up summary updated"
                    )
                }
                onDone()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, toastMessage = err.message ?: "Could not update lead")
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

    fun saveAvatarUri(uriString: String) {
        viewModelScope.launch {
            sessionStore.setAvatarUri(uriString)
            _uiState.update { it.copy(toastMessage = "Profile photo updated") }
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
                _uiState.update { it.copy(isLoading = false, toastMessage = "Profile saved") }
                onDone()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, toastMessage = err.message ?: "Profile update failed")
                }
            }
        }
    }

    fun changePassword(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val res = repository.changePassword(currentPassword, newPassword, confirmPassword)
            res.onSuccess { msg ->
                _uiState.update { it.copy(isLoading = false, toastMessage = msg) }
                onDone()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, toastMessage = err.message ?: "Could not change password")
                }
            }
        }
    }

    /**
     * Silent background GPS telemetry synced automatically to /locations.php
     * on login, app resume, refresh, and order punch (no manual sync button).
     */
    fun syncPreciseGpsAutomatically(activityType: String = "CheckIn") {
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            val loc = PlatformUtils.fetchCurrentLocation(ctx) ?: return@launch
            val nowLabel = SimpleDateFormat("hh:mm a", Locale.US).format(Date())
            val coordsLabel = "${String.format(Locale.US, "%.4f", loc.latitude)}, ${String.format(Locale.US, "%.4f", loc.longitude)}"
            sessionStore.saveLastGps(nowLabel, coordsLabel, loc.city, loc.state, loc.latitude, loc.longitude)
            if (_uiState.value.isAuthenticated) {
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
                    leads = emptyList(),
                    toastMessage = "Signed out"
                )
            }
        }
    }
}

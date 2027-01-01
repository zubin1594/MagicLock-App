package com.example.ui.state

import android.app.Application
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.ApiClient
import com.example.data.api.ApiConfig
import com.example.data.api.BroadcastItem
import com.example.data.api.CreateOrderRequest
import com.example.data.api.CreateOrderResponse
import com.example.data.api.DownloadItem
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
import com.example.data.local.PasscodeCrypto
import com.example.data.local.SessionStore
import com.example.data.local.StoredSession
import com.example.data.repo.BackendAiRepository
import com.example.data.repo.MagicLockRepository
import com.example.util.PlatformUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class AiLanguageOption(
    val code: String,
    val label: String,
    val nativeName: String,
    val bcp47Locale: String
)

val SUPPORTED_AI_LANGUAGES = listOf(
    AiLanguageOption("en", "English", "EN", "en-IN"),
    AiLanguageOption("hi", "Hindi", "हिन्दी", "hi-IN"),
    AiLanguageOption("mr", "Marathi", "मराठी", "mr-IN"),
    AiLanguageOption("gu", "Gujarati", "ગુજરાતી", "gu-IN"),
    AiLanguageOption("ta", "Tamil", "தமிழ்", "ta-IN"),
    AiLanguageOption("hinglish", "Hinglish", "Hinglish", "en-IN")
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val sources: List<KnowledgeItem> = emptyList(),
    val isLoading: Boolean = false,
    val statusNote: String? = null,
    val autoSpeak: Boolean = false
)

data class MainUiState(
    val session: StoredSession = StoredSession(),
    val isBootstrapped: Boolean = false,
    val isGuestMode: Boolean = false,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val authError: String? = null,
    val orderSubmitError: String? = null,
    val dataError: String? = null,
    val toastMessage: String? = null,
    val showSocialGate: Boolean = false,
    val igStepDone: Boolean = false,
    val ytStepDone: Boolean = false,
    val isAppLocked: Boolean = false,
    val forcePasswordLogin: Boolean = false,
    val isSendingEmailPdf: Boolean = false,
    val products: List<ProductItem> = emptyList(),
    val orders: List<OrderItem> = emptyList(),
    val dealers: List<UserProfile> = emptyList(),
    val broadcasts: List<BroadcastItem> = emptyList(),
    val downloads: List<DownloadItem> = emptyList(),
    val isLoadingDownloads: Boolean = false,
    val leads: List<LeadItem> = emptyList(),
    val scopeFilter: String = "ALL",
    val lastCreatedOrder: CreateOrderResponse? = null,
    val selectedAiLanguage: AiLanguageOption = SUPPORTED_AI_LANGUAGES.first(),
    val isAiThinking: Boolean = false,
    val chatMessages: List<ChatMessage> = listOf(
        ChatMessage(
            id = "welcome",
            isUser = false,
            text = "Namaste! I am Ask Suraksha!!!, your Magic Lock AI Assistant. Tap the mic to speak or type your question about products, warranty, New India Assurance policies, or orders in English, Hindi, Marathi, Gujarati, Tamil, or Hinglish."
        )
    )
) {
    val user: UserProfile? get() = session.user
    val isDarkMode: Boolean get() = session.isDarkMode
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

    val liveWeeklySales: List<Pair<String, Float>>
        get() {
            val currentOrders = scopedOrders
            if (currentOrders.isEmpty()) return emptyList()
            val inputFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val dayFmt = SimpleDateFormat("EEE", Locale.US)
            val totals = linkedMapOf(
                "Mon" to 0.0, "Tue" to 0.0, "Wed" to 0.0, "Thu" to 0.0,
                "Fri" to 0.0, "Sat" to 0.0, "Sun" to 0.0
            )
            currentOrders.forEach { order ->
                val rawDate = order.orderDate.trim()
                val day = runCatching {
                    if (rawDate.length >= 10) {
                        inputFmt.parse(rawDate.take(10))?.let { dayFmt.format(it) } ?: "Mon"
                    } else "Mon"
                }.getOrDefault("Mon")
                val safeAmt = order.amountCharged.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
                totals[day] = (totals[day] ?: 0.0) + safeAmt
            }
            return totals.entries.map { (k, v) ->
                val f = v.toFloat()
                k to (if (f.isFinite() && f >= 0f) f else 0f)
            }
        }

    val liveMonthlySales: List<Pair<String, Float>>
        get() {
            val currentOrders = scopedOrders
            if (currentOrders.isEmpty()) return emptyList()
            val inputFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val labelFmt = SimpleDateFormat("MMM", Locale.US)
            val buckets = linkedMapOf<String, Pair<String, Double>>()
            currentOrders.forEach { order ->
                val rawDate = order.orderDate.trim()
                val sortKey = if (rawDate.length >= 7) rawDate.take(7) else "0000-00"
                val label = runCatching {
                    if (rawDate.length >= 10) {
                        inputFmt.parse(rawDate.take(10))?.let { labelFmt.format(it) }
                    } else if (rawDate.length >= 7) {
                        SimpleDateFormat("yyyy-MM", Locale.US).parse(rawDate.take(7))?.let { labelFmt.format(it) }
                    } else null
                }.getOrNull()?.takeIf { it.isNotBlank() } ?: sortKey.takeLast(5).ifBlank { "Now" }
                val safeAmt = order.amountCharged.takeIf { it.isFinite() && it >= 0.0 } ?: 0.0
                val prev = buckets[sortKey]
                buckets[sortKey] = label to ((prev?.second ?: 0.0) + safeAmt)
            }
            return buckets.entries
                .sortedBy { it.key }
                .takeLast(7)
                .map { (_, pair) ->
                    val f = pair.second.toFloat()
                    pair.first to (if (f.isFinite() && f >= 0f) f else 0f)
                }
        }

    val liveWeeklyUnits: List<Int>
        get() {
            val currentOrders = scopedOrders
            if (currentOrders.isEmpty()) return emptyList()
            val inputFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val dayFmt = SimpleDateFormat("EEE", Locale.US)
            val counts = linkedMapOf(
                "Mon" to 0, "Tue" to 0, "Wed" to 0, "Thu" to 0,
                "Fri" to 0, "Sat" to 0, "Sun" to 0
            )
            currentOrders.forEach { order ->
                val rawDate = order.orderDate.trim()
                val day = runCatching {
                    if (rawDate.length >= 10) {
                        inputFmt.parse(rawDate.take(10))?.let { dayFmt.format(it) } ?: "Mon"
                    } else "Mon"
                }.getOrDefault("Mon")
                counts[day] = (counts[day] ?: 0) + order.quantity.coerceAtLeast(1)
            }
            return counts.values.toList()
        }

    val liveMonthlyUnits: List<Int>
        get() {
            val currentOrders = scopedOrders
            if (currentOrders.isEmpty()) return emptyList()
            val buckets = linkedMapOf<String, Int>()
            currentOrders.forEach { order ->
                val rawDate = order.orderDate.trim()
                val sortKey = if (rawDate.length >= 7) rawDate.take(7) else "0000-00"
                buckets[sortKey] = (buckets[sortKey] ?: 0) + order.quantity.coerceAtLeast(1)
            }
            return buckets.entries
                .sortedBy { it.key }
                .takeLast(7)
                .map { it.value }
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
                sessionStore.clearSessionAndQuickAuthToken()
                unlockedThisLaunch = false
                _uiState.update {
                    it.copy(
                        isGuestMode = false,
                        isAppLocked = false,
                        forcePasswordLogin = true,
                        orders = emptyList(),
                        dealers = emptyList(),
                        broadcasts = emptyList(),
                        leads = emptyList(),
                        downloads = emptyList(),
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
        aiRepository = BackendAiRepository(
            baseUrlProvider = { _uiState.value.session.baseUrl },
            tokenProvider = { _uiState.value.session.token }
        ),
        baseUrlProvider = { _uiState.value.session.baseUrl }
    )

    private var initialBootstrapHandled = false
    private var unlockedThisLaunch = false

    init {
        viewModelScope.launch {
            sessionStore.sessionFlow.collect { stored ->
                val wasAuth = _uiState.value.isAuthenticated
                val isFirstEmission = !initialBootstrapHandled
                initialBootstrapHandled = true

                val nowAuth = !stored.token.isNullOrBlank() && stored.user != null
                val hasLockReady = (nowAuth || stored.hasQuickAuthCredentials) && stored.hasAppLockConfigured
                val shouldLockOnOpen = isFirstEmission && hasLockReady && !unlockedThisLaunch

                _uiState.update {
                    it.copy(
                        session = stored,
                        isBootstrapped = true,
                        isAppLocked = if (shouldLockOnOpen) true else it.isAppLocked
                    )
                }

                // Do NOT call protected APIs (fetchMe / refreshAllData) while locked on cold start,
                // so Biometrics/PIN always unlocks straight into Dashboard without premature 401 wipes.
                if (nowAuth && !wasAuth && stored.user != null) {
                    val gateDone = sessionStore.isSocialGateDone(stored.user)
                    val (igDone, ytDone) = if (gateDone) true to true else sessionStore.getSocialGateState(stored.user)
                    _uiState.update {
                        it.copy(
                            igStepDone = igDone,
                            ytStepDone = ytDone,
                            showSocialGate = !gateDone && !(igDone && ytDone)
                        )
                    }
                    if (!shouldLockOnOpen) {
                        launch { repository.fetchMe() }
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

    fun clearOrderSubmitError() {
        _uiState.update { it.copy(orderSubmitError = null) }
    }

    fun toggleDarkMode(enabled: Boolean) {
        _uiState.update { it.copy(session = it.session.copy(isDarkMode = enabled)) }
        viewModelScope.launch {
            sessionStore.setDarkMode(enabled)
        }
    }

    fun setAppLanguage(langCode: String) {
        val safe = if (langCode == "hi") "hi" else "en"
        val matchingAi = SUPPORTED_AI_LANGUAGES.firstOrNull { it.code == safe }
        _uiState.update { state ->
            state.copy(
                session = state.session.copy(appLanguage = safe),
                selectedAiLanguage = matchingAi ?: state.selectedAiLanguage
            )
        }
        viewModelScope.launch {
            sessionStore.setAppLanguage(safe)
        }
    }

    fun setBiometricEnabled(enabled: Boolean) {
        viewModelScope.launch {
            sessionStore.setBiometricEnabled(enabled)
            _uiState.update {
                it.copy(toastMessage = if (enabled) "Biometric unlock enabled" else "Biometric unlock disabled")
            }
        }
    }

    fun enablePasscode(pin: String) {
        if (pin.length != 4 || !pin.all { it.isDigit() }) {
            _uiState.update { it.copy(toastMessage = "Passcode must be exactly 4 digits") }
            return
        }
        viewModelScope.launch {
            sessionStore.enablePasscode(pin)
            _uiState.update { it.copy(toastMessage = "4-digit passcode lock enabled") }
        }
    }

    fun disablePasscode() {
        viewModelScope.launch {
            sessionStore.disablePasscode()
            _uiState.update { it.copy(toastMessage = "4-digit passcode lock disabled") }
        }
    }

    fun lockApp() {
        val s = _uiState.value.session
        if ((_uiState.value.isAuthenticated || s.hasQuickAuthCredentials) && s.hasAppLockConfigured) {
            unlockedThisLaunch = false
            _uiState.update {
                it.copy(
                    isAppLocked = true,
                    forcePasswordLogin = false,
                    authError = null,
                    toastMessage = "App locked"
                )
            }
        } else {
            _uiState.update {
                it.copy(toastMessage = "Enable Biometric Unlock or 4-Digit Passcode first to lock the app.")
            }
        }
    }

    fun unlockApp() {
        unlockedThisLaunch = true
        val hadData = _uiState.value.orders.isNotEmpty() || _uiState.value.products.isNotEmpty()
        _uiState.update { state ->
            val restoredSession = if (state.session.token.isNullOrBlank() && state.session.hasQuickAuthCredentials) {
                state.session.copy(
                    token = state.session.quickAuthToken,
                    expiresAt = state.session.quickAuthExpiresAt,
                    user = state.session.quickAuthUser
                )
            } else state.session
            state.copy(
                session = restoredSession,
                isAppLocked = false,
                forcePasswordLogin = false,
                authError = null
            )
        }
        viewModelScope.launch {
            if (_uiState.value.session.token.isNullOrBlank() && _uiState.value.session.hasQuickAuthCredentials) {
                sessionStore.restoreSessionFromQuickAuth()
            }
            launch { repository.fetchMe() }
            if (!hadData) {
                refreshAllData()
            }
        }
    }

    fun verifyPasscode(pin: String): Boolean {
        val session = _uiState.value.session
        val ok = PasscodeCrypto.verifyPin(pin, session.passcodeSalt, session.passcodeHash)
        if (ok) {
            if (_uiState.value.isAuthenticated) {
                unlockApp()
            } else if (session.hasQuickAuthCredentials) {
                unlockedThisLaunch = true
                viewModelScope.launch {
                    val restored = sessionStore.restoreSessionFromQuickAuth()
                    if (restored) {
                        _uiState.update {
                            it.copy(
                                isAppLocked = false,
                                forcePasswordLogin = false,
                                authError = null,
                                session = it.session.copy(
                                    token = it.session.quickAuthToken,
                                    expiresAt = it.session.quickAuthExpiresAt,
                                    user = it.session.quickAuthUser
                                )
                            )
                        }
                        refreshAllData()
                    } else {
                        _uiState.update {
                            it.copy(toastMessage = "Passcode verified. Sign in with Email & Password once to start a new session.")
                        }
                    }
                }
            } else {
                _uiState.update {
                    it.copy(toastMessage = "Passcode verified. Sign in with Email & Password once to start a new session.")
                }
            }
        }
        return ok
    }

    fun bypassLockToPasswordLogin() {
        _uiState.update { it.copy(forcePasswordLogin = true, authError = null) }
    }

    fun returnToAppLock() {
        val s = _uiState.value.session
        if ((_uiState.value.isAuthenticated || s.hasQuickAuthCredentials) && s.hasAppLockConfigured) {
            _uiState.update { it.copy(forcePasswordLogin = false, isAppLocked = true, authError = null) }
        }
    }

    fun handleBiometricUnlockedFromLogin() {
        val session = _uiState.value.session
        if (_uiState.value.isAuthenticated) {
            unlockApp()
        } else if (session.hasQuickAuthCredentials) {
            unlockedThisLaunch = true
            viewModelScope.launch {
                val restored = sessionStore.restoreSessionFromQuickAuth()
                if (restored) {
                    _uiState.update {
                        it.copy(
                            isAppLocked = false,
                            forcePasswordLogin = false,
                            authError = null,
                            session = it.session.copy(
                                token = it.session.quickAuthToken,
                                expiresAt = it.session.quickAuthExpiresAt,
                                user = it.session.quickAuthUser
                            )
                        )
                    }
                    refreshAllData()
                } else {
                    _uiState.update {
                        it.copy(toastMessage = "Biometrics verified. Sign in with Email & Password once to start a new session.")
                    }
                }
            }
        } else {
            _uiState.update {
                it.copy(toastMessage = "Biometrics verified. Sign in with Email & Password once to start a new session.")
            }
        }
    }

    fun updateDashboardWidgets(isTelecallerRole: Boolean, widgets: List<String>) {
        viewModelScope.launch {
            if (isTelecallerRole) {
                sessionStore.setTelecallerWidgets(widgets)
            } else {
                sessionStore.setDealerWidgets(widgets)
            }
            _uiState.update { it.copy(toastMessage = "Dashboard layout saved (${widgets.size} widgets)") }
        }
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
                unlockedThisLaunch = true
                val gateDone = sessionStore.isSocialGateDone(user)
                val (igDone, ytDone) = if (gateDone) true to true else sessionStore.getSocialGateState(user)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isGuestMode = false,
                        isAppLocked = false,
                        forcePasswordLogin = false,
                        igStepDone = igDone,
                        ytStepDone = ytDone,
                        showSocialGate = !gateDone && !(igDone && ytDone),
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

    fun forgotPassword(email: String, onResult: (success: Boolean, message: String) -> Unit) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            onResult(false, "Please enter a valid registered email address.")
            return
        }
        viewModelScope.launch {
            val res = repository.forgotPassword(cleanEmail)
            res.onSuccess { msg ->
                _uiState.update { it.copy(toastMessage = msg) }
                onResult(true, msg)
            }.onFailure { err ->
                val msg = err.message ?: "Unable to send OTP request."
                onResult(false, msg)
            }
        }
    }

    fun resetPassword(
        email: String,
        otp: String,
        newPassword: String,
        confirmPassword: String,
        onResult: (success: Boolean, message: String) -> Unit
    ) {
        val cleanEmail = email.trim()
        val cleanOtp = otp.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            onResult(false, "Please enter a valid registered email address.")
            return
        }
        if (cleanOtp.length != 6 || !cleanOtp.all { it.isDigit() }) {
            onResult(false, "Please enter the 6-digit OTP sent to your email.")
            return
        }
        if (newPassword.length < 6) {
            onResult(false, "New password must be at least 6 characters.")
            return
        }
        if (newPassword != confirmPassword) {
            onResult(false, "New password and Confirm password do not match.")
            return
        }
        viewModelScope.launch {
            val res = repository.resetPassword(cleanEmail, cleanOtp, newPassword)
            res.onSuccess { msg ->
                _uiState.update { it.copy(toastMessage = msg, authError = null) }
                onResult(true, msg)
            }.onFailure { err ->
                val msg = err.message ?: "Unable to reset password."
                onResult(false, msg)
            }
        }
    }

    fun markInstagramDone() {
        val currentUser = _uiState.value.user ?: return
        val ytDone = _uiState.value.ytStepDone
        sessionStore.setSocialStep(currentUser, instagramDone = true, youtubeDone = ytDone)
        _uiState.update {
            it.copy(
                igStepDone = true,
                showSocialGate = !(true && ytDone),
                toastMessage = if (ytDone) "Welcome to Magic Lock!" else null
            )
        }
    }

    fun markYouTubeDone() {
        val currentUser = _uiState.value.user ?: return
        val igDone = _uiState.value.igStepDone
        sessionStore.setSocialStep(currentUser, instagramDone = igDone, youtubeDone = true)
        _uiState.update {
            it.copy(
                ytStepDone = true,
                showSocialGate = !(igDone && true),
                toastMessage = if (igDone) "Welcome to Magic Lock!" else null
            )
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

    fun loadDownloads() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingDownloads = true) }
            val res = repository.getDownloads()
            res.onSuccess { list ->
                _uiState.update { it.copy(isLoadingDownloads = false, downloads = list) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoadingDownloads = false,
                        toastMessage = err.message ?: "Unable to load downloads"
                    )
                }
            }
        }
    }

    fun setScopeFilter(filter: String) {
        _uiState.update { it.copy(scopeFilter = filter) }
    }

    /**
     * Step 4 Order Submission:
     * Directly POSTs to `${BASE_URL}/orders.php?action=create` with Bearer token, full KYC,
     * payment_mode (Cash/UPI), and custom amount_charged, while simultaneously firing
     * background GPS ping (`activity_type: "OrderPunch"`).
     */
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
            _uiState.update { it.copy(isLoading = true, orderSubmitError = null) }
            // Fire background GPS ping simultaneously with order punch
            launch { syncPreciseGpsAutomatically("OrderPunch") }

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
                val shortOrd = PlatformUtils.shortNumericOrderId(created.orderNumber, created.orderId)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        orderSubmitError = null,
                        lastCreatedOrder = created,
                        toastMessage = "Order #$shortOrd punched · PDF emailed to ${customerEmail.trim()}"
                    )
                }
                // Fire automated email PDF delivery endpoint in background
                val resolvedPdf = ApiConfig.insurancePdfUrl(created.pdfUrl, created.pdfToken, _uiState.value.session.baseUrl)
                if (PlatformUtils.isValidEmail(customerEmail)) {
                    launch {
                        repository.sendEmailPdf(
                            orderId = created.orderId,
                            orderNumber = created.orderNumber,
                            policyNumber = created.policyNumber,
                            customerEmail = customerEmail.trim(),
                            pdfUrl = resolvedPdf,
                            pdfToken = created.pdfToken,
                            documentType = "invoice_and_insurance"
                        )
                    }
                }
                refreshAllData(syncGps = false)
                onComplete(created)
            }.onFailure { err ->
                val msg = err.message ?: "Order submission failed. Please verify connection and retry."
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        orderSubmitError = msg,
                        toastMessage = msg
                    )
                }
            }
        }
    }

    /**
     * Supports punching one or multiple selected products in a single order wizard flow.
     * Allocates totalAmount proportionally across line items (last item absorbs rounding diff).
     */
    fun submitMultiProductOrder(
        items: List<Pair<ProductItem, Int>>,
        totalAmount: Double,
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
        if (items.isEmpty()) return
        if (items.size == 1) {
            val (prod, qty) = items.first()
            submitOrder(
                product = prod,
                quantity = qty,
                amountCharged = totalAmount,
                customerName = customerName,
                customerPhone = customerPhone,
                customerEmail = customerEmail,
                customerAddress = customerAddress,
                customerCity = customerCity,
                customerPin = customerPin,
                customerState = customerState,
                customerAadhaar = customerAadhaar,
                paymentMode = paymentMode,
                paymentStatus = paymentStatus,
                paymentRef = paymentRef,
                serialNumber = serialNumber,
                notes = notes,
                onComplete = onComplete
            )
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, orderSubmitError = null) }
            launch { syncPreciseGpsAutomatically("OrderPunch") }

            val catalogSum = items.sumOf { (p, q) -> p.price * q }.takeIf { it > 0.0 } ?: 1.0
            var allocated = 0.0
            val createdList = mutableListOf<CreateOrderResponse>()
            var failureMessage: String? = null

            items.forEachIndexed { idx, (product, qty) ->
                val isLast = idx == items.lastIndex
                val lineAmount = if (isLast) {
                    (totalAmount - allocated).coerceAtLeast(1.0)
                } else {
                    val share = Math.round((totalAmount * ((product.price * qty) / catalogSum))).toDouble()
                        .coerceAtLeast(1.0)
                    allocated += share
                    share
                }
                val itemNote = buildString {
                    if (notes.isNotBlank()) append(notes.trim()).append(" · ")
                    append("Multi-item ${idx + 1}/${items.size}")
                }
                val res = repository.createOrder(
                    CreateOrderRequest(
                        productId = product.id,
                        quantity = qty,
                        customerName = customerName.trim(),
                        customerPhone = customerPhone.trim(),
                        customerEmail = customerEmail.trim(),
                        customerAddress = customerAddress.trim(),
                        customerCity = customerCity.trim(),
                        customerPin = customerPin.trim(),
                        customerState = customerState.trim(),
                        customerAadhaar = customerAadhaar.trim(),
                        unitPrice = product.price,
                        amountCharged = lineAmount,
                        paymentMode = paymentMode,
                        paymentStatus = paymentStatus,
                        paymentRef = paymentRef.trim(),
                        serialNumber = serialNumber.trim(),
                        notes = itemNote
                    )
                )
                res.onSuccess { created ->
                    createdList.add(created)
                    val resolvedPdf = ApiConfig.insurancePdfUrl(created.pdfUrl, created.pdfToken, _uiState.value.session.baseUrl)
                    if (PlatformUtils.isValidEmail(customerEmail)) {
                        launch {
                            repository.sendEmailPdf(
                                orderId = created.orderId,
                                orderNumber = created.orderNumber,
                                policyNumber = created.policyNumber,
                                customerEmail = customerEmail.trim(),
                                pdfUrl = resolvedPdf,
                                pdfToken = created.pdfToken,
                                documentType = "invoice_and_insurance"
                            )
                        }
                    }
                }.onFailure { err ->
                    if (failureMessage == null) {
                        failureMessage = err.message ?: "Failed to punch ${product.name}."
                    }
                }
            }

            if (createdList.isNotEmpty()) {
                val primary = createdList.first()
                val shortOrd = PlatformUtils.shortNumericOrderId(primary.orderNumber, primary.orderId)
                val partialNote = if (failureMessage != null) " (${createdList.size}/${items.size} punched)" else " (${createdList.size} items)"
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        orderSubmitError = failureMessage,
                        lastCreatedOrder = primary,
                        toastMessage = "Order #$shortOrd punched$partialNote · PDF emailed to ${customerEmail.trim()}"
                    )
                }
                refreshAllData(syncGps = false)
                onComplete(primary)
            } else {
                val msg = failureMessage ?: "Order submission failed. Please verify connection and retry."
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        orderSubmitError = msg,
                        toastMessage = msg
                    )
                }
            }
        }
    }

    fun renewPolicy(
        orderId: Int,
        gatewayName: String,
        txnId: String,
        premiumAmount: Double,
        customerEmail: String,
        onSuccess: (RenewOrderResponse) -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val res = repository.renewOrder(orderId, gatewayName, txnId, premiumAmount, customerEmail)
            res.onSuccess { renewed ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        toastMessage = "Policy renewed · PDF emailed to ${customerEmail.trim()}"
                    )
                }
                if (PlatformUtils.isValidEmail(customerEmail)) {
                    val resolvedPdf = ApiConfig.insurancePdfUrl(renewed.pdfUrl, renewed.pdfToken, _uiState.value.session.baseUrl)
                    launch {
                        repository.sendEmailPdf(
                            orderId = orderId,
                            policyNumber = renewed.policyNumber,
                            customerEmail = customerEmail.trim(),
                            pdfUrl = resolvedPdf,
                            pdfToken = renewed.pdfToken,
                            documentType = "insurance_renewal"
                        )
                    }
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

    fun sendOrderPdfByEmail(
        orderId: Int = 0,
        orderNumber: String = "",
        policyNumber: String = "",
        customerEmail: String,
        pdfUrl: String = "",
        pdfToken: String = "",
        documentType: String = "invoice_and_insurance"
    ) {
        val cleanEmail = customerEmail.trim()
        if (!PlatformUtils.isValidEmail(cleanEmail)) {
            _uiState.update { it.copy(toastMessage = "Valid customer email is required to send PDF.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSendingEmailPdf = true) }
            val res = repository.sendEmailPdf(
                orderId = orderId,
                orderNumber = orderNumber,
                policyNumber = policyNumber,
                customerEmail = cleanEmail,
                pdfUrl = pdfUrl,
                pdfToken = pdfToken,
                documentType = documentType
            )
            res.onSuccess { msg ->
                _uiState.update { it.copy(isSendingEmailPdf = false, toastMessage = msg) }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isSendingEmailPdf = false, toastMessage = err.message ?: "Could not email PDF")
                }
            }
        }
    }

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
        val current = _uiState.value.user ?: return
        val ctx = getApplication<Application>()
        viewModelScope.launch {
            // Immediate optimistic local preview while uploading via update_profile
            sessionStore.setAvatarUri(uriString)
            _uiState.update { it.copy(isLoading = true, toastMessage = "Saving profile photo...") }
            val res = repository.uploadProfilePhoto(
                context = ctx,
                imageUri = android.net.Uri.parse(uriString),
                currentUser = current
            )
            res.onSuccess { (resolvedUrl, updatedUser) ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        session = state.session.copy(
                            user = updatedUser,
                            avatarUri = if (resolvedUrl.isNotBlank()) null else uriString
                        ),
                        toastMessage = if (resolvedUrl.isNotBlank()) {
                            "Profile photo saved to cloud"
                        } else {
                            "Profile updated on server"
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        toastMessage = err.message ?: "Photo upload failed. Please try again."
                    )
                }
            }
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
            val isNewLocalPhoto = !newPhotoUri.isNullOrBlank() &&
                !newPhotoUri.startsWith("http://", ignoreCase = true) &&
                !newPhotoUri.startsWith("https://", ignoreCase = true)
            if (isNewLocalPhoto) {
                sessionStore.setAvatarUri(newPhotoUri)
            }
            val photoBase64 = if (isNewLocalPhoto) {
                runCatching {
                    repository.encodeCompressedProfilePhotoBase64(ctx, android.net.Uri.parse(newPhotoUri))
                }.getOrElse {
                    PlatformUtils.encodeUriToBase64(ctx, newPhotoUri)
                }
            } else {
                null
            }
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
            res.onSuccess { updatedUser ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        session = state.session.copy(
                            user = updatedUser,
                            avatarUri = if (!updatedUser.effectivePhotoUrl.isNullOrBlank()) null else state.session.avatarUri
                        ),
                        toastMessage = "Profile saved"
                    )
                }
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

    fun sendAiMessage(rawQuery: String, viaVoice: Boolean = false) {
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
            val reply = repository.askAssistant(
                query = query,
                langCode = lang.code
            )
            var finalText = reply.text
            var finalSources: List<KnowledgeItem> = emptyList()
            var statusNote: String? = null

            if (reply.isError && reply.isHighVolume) {
                val kbRes = runCatching { repository.searchKnowledge(query, lang.code) }.getOrDefault(emptyList())
                if (kbRes.isNotEmpty()) {
                    val top = kbRes.first()
                    finalText = "${top.title}\n\n${top.answer}".trim()
                    finalSources = kbRes.take(3)
                    statusNote = "AI busy — answered from Magic Lock Knowledge Base"
                } else {
                    finalText = if (_uiState.value.session.appLanguage == "hi") {
                        "सुरक्षा AI पर अभी बहुत अधिक ट्रैफ़िक है। कृपया कुछ सेकंड बाद दोबारा प्रयास करें।"
                    } else {
                        "Ask Suraksha!!! is experiencing high volume right now. We retried automatically—please tap send again in a few seconds."
                    }
                    statusNote = "High volume · please retry shortly"
                }
            }

            _uiState.update { state ->
                state.copy(
                    isAiThinking = false,
                    chatMessages = state.chatMessages.map { msg ->
                        if (msg.id == aiMsgId) {
                            msg.copy(
                                text = finalText,
                                sources = finalSources,
                                isLoading = false,
                                statusNote = statusNote,
                                autoSpeak = viaVoice && (!reply.isError || finalSources.isNotEmpty())
                            )
                        } else msg
                    }
                )
            }
        }
    }

    fun consumeAutoSpeak(messageId: String) {
        _uiState.update { state ->
            state.copy(
                chatMessages = state.chatMessages.map { msg ->
                    if (msg.id == messageId) msg.copy(autoSpeak = false) else msg
                }
            )
        }
    }

    fun logout() {
        unlockedThisLaunch = false
        val keepQuickAuthToken = _uiState.value.session.hasAppLockConfigured &&
            _uiState.value.session.hasQuickAuthCredentials
        viewModelScope.launch {
            repository.logout(preserveServerToken = keepQuickAuthToken)
            _uiState.update {
                it.copy(
                    isGuestMode = false,
                    isAppLocked = false,
                    forcePasswordLogin = false,
                    showSocialGate = false,
                    scopeFilter = "ALL",
                    orders = emptyList(),
                    dealers = emptyList(),
                    broadcasts = emptyList(),
                    products = emptyList(),
                    downloads = emptyList(),
                    leads = emptyList(),
                    toastMessage = "Signed out"
                )
            }
        }
    }
}

package com.example.ui.state

import android.app.Application
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.api.ApiClient
import com.example.data.api.ApiConfig
import com.example.data.api.B2bLeadItem
import com.example.data.api.BroadcastItem
import com.example.data.api.CreateDealerRequest
import com.example.data.api.CreateDealerResponse
import com.example.data.api.CreateOrderRequest
import com.example.data.api.CreateOrderResponse
import com.example.data.api.DownloadItem
import com.example.data.api.GuestRenewInsuranceRequest
import com.example.data.api.GuestRenewInsuranceResponse
import com.example.data.api.GuestWarrantyRequest
import com.example.data.api.GuestWarrantyResponse
import com.example.data.api.KnowledgeItem
import com.example.data.api.LeadItem
import com.example.data.api.LocationPingRecord
import com.example.data.api.LocationPingRequest
import com.example.data.api.OrderItem
import com.example.data.api.ProductItem
import com.example.data.api.RazorpayCreateOrderRequest
import com.example.data.api.RazorpayVerifyPaymentRequest
import com.example.data.api.RenewOrderResponse
import com.example.data.api.UpdateProfileRequest
import com.example.data.api.UserProfile
import com.example.data.local.PasscodeCrypto
import com.example.data.local.SessionStore
import com.example.data.local.StoredSession
import com.example.data.repo.BackendAiRepository
import com.example.data.repo.MagicLockRepository
import android.content.Context
import com.example.util.FollowupNotificationScheduler
import com.example.util.LeadPriority
import com.example.util.LeadTimeUtils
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
    val dealerLocations: List<LocationPingRecord> = emptyList(),
    val broadcasts: List<BroadcastItem> = emptyList(),
    val downloads: List<DownloadItem> = emptyList(),
    val isLoadingDownloads: Boolean = false,
    val leads: List<LeadItem> = emptyList(),
    val b2bLeads: List<B2bLeadItem> = emptyList(),
    val isLoadingB2bLeads: Boolean = false,
    val scopeFilter: String = "ALL",
    val lastCreatedOrder: CreateOrderResponse? = null,
    val razorpayState: RazorpayUiState = RazorpayUiState.Idle,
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

    /**
     * Sub-dealers strictly excluding the logged-in Distributor/Admin themselves
     * (prevents duplicate filter chips like showing distributor's own name beside "My Direct").
     */
    val subDealers: List<UserProfile>
        get() {
            val me = user
            return dealers.filter { candidate ->
                val sameId = me != null && candidate.id > 0 && candidate.id == me.id
                val sameEmail = me != null && me.email.isNotBlank() && candidate.email.equals(me.email, ignoreCase = true)
                val sameCode = me != null && me.userCode.isNotBlank() && candidate.userCode.equals(me.userCode, ignoreCase = true)
                !sameId && !sameEmail && !sameCode
            }
        }

    val hasAssignedB2bLeads: Boolean
        get() = isTelecaller || b2bLeads.isNotEmpty()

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
    private val leadMetaPrefs = application.applicationContext.getSharedPreferences("magic_lock_lead_meta", Context.MODE_PRIVATE)
    private val _uiState = MutableStateFlow(
        MainUiState(
            session = StoredSession(isDarkMode = sessionStore.getSavedDarkModeSync(true))
        )
    )
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private fun saveLocalLeadMeta(leadId: Int, priority: String?, nextFollowupAt: String?) {
        val editor = leadMetaPrefs.edit()
        if (!priority.isNullOrBlank()) {
            editor.putString("priority_$leadId", LeadPriority.normalize(priority))
        }
        if (nextFollowupAt != null) {
            val clean = nextFollowupAt.trim()
            if (clean.isBlank()) {
                editor.remove("followup_$leadId")
            } else {
                editor.putString("followup_$leadId", clean)
            }
        }
        editor.apply()
    }

    private fun applyLocalLeadOverride(item: B2bLeadItem): B2bLeadItem {
        val localPriority = leadMetaPrefs.getString("priority_${item.id}", null)
        val localFollowup = leadMetaPrefs.getString("followup_${item.id}", null)
        val effectivePriority = item.priority?.takeIf { it.isNotBlank() } ?: localPriority
        val effectiveFollowup = item.nextFollowupAt?.takeIf { it.isNotBlank() } ?: localFollowup
        return item.copy(
            priority = effectivePriority,
            nextFollowupAt = effectiveFollowup
        )
    }

    private fun applyLocalLeadOverrides(list: List<B2bLeadItem>): List<B2bLeadItem> =
        list.map { applyLocalLeadOverride(it) }

    private fun isHindi(): Boolean = _uiState.value.session.appLanguage.equals("hi", ignoreCase = true)
    private fun tr(en: String, hi: String): String = if (isHindi()) hi else en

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
                        dealerLocations = emptyList(),
                        broadcasts = emptyList(),
                        leads = emptyList(),
                        b2bLeads = emptyList(),
                        downloads = emptyList(),
                        toastMessage = tr("Session expired. Please sign in again.", "सत्र समाप्त हो गया। कृपया पुनः साइन इन करें।")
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
    private var pendingRazorpayContext: RazorpayPendingContext? = null
    private var razorpayLaunchCounter: Long = 0L

    init {
        viewModelScope.launch {
            sessionStore.sessionFlow.collect { stored ->
                val wasAuth = _uiState.value.isAuthenticated
                val isFirstEmission = !initialBootstrapHandled
                initialBootstrapHandled = true

                val nowAuth = !stored.token.isNullOrBlank() && stored.user != null
                val hasLockReady = (nowAuth || stored.hasQuickAuthCredentials) && stored.hasAppLockConfigured
                val shouldLockOnOpen = isFirstEmission && hasLockReady && !unlockedThisLaunch

                val welcomeMsg = if (stored.appLanguage.equals("hi", ignoreCase = true)) {
                    "नमस्ते! मैं Ask Suraksha!!! हूँ, आपकी मैजिक लॉक AI सहायक। उत्पाद, वारंटी, न्यू इंडिया एश्योरेंस पॉलिसी या ऑर्डर से जुड़ा कोई भी सवाल बोलकर या लिखकर पूछें।"
                } else {
                    "Namaste! I am Ask Suraksha!!!, your Magic Lock AI Assistant. Tap the mic to speak or type your question about products, warranty, New India Assurance policies, or orders in English, Hindi, Marathi, Gujarati, Tamil, or Hinglish."
                }

                _uiState.update {
                    it.copy(
                        session = stored,
                        isBootstrapped = true,
                        isAppLocked = if (shouldLockOnOpen) true else it.isAppLocked,
                        chatMessages = it.chatMessages.map { m ->
                            if (m.id == "welcome") m.copy(text = welcomeMsg) else m
                        }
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
        sessionStore.setDarkModeSync(enabled)
        _uiState.update { it.copy(session = it.session.copy(isDarkMode = enabled)) }
        viewModelScope.launch {
            sessionStore.setDarkMode(enabled)
        }
    }

    fun setAppLanguage(langCode: String) {
        val safe = if (langCode == "hi") "hi" else "en"
        val matchingAi = SUPPORTED_AI_LANGUAGES.firstOrNull { it.code == safe }
        val welcomeText = if (safe == "hi") {
            "नमस्ते! मैं Ask Suraksha!!! हूँ, आपकी मैजिक लॉक AI सहायक। उत्पाद, वारंटी, न्यू इंडिया एश्योरेंस पॉलिसी या ऑर्डर से जुड़ा कोई भी सवाल बोलकर या लिखकर पूछें।"
        } else {
            "Namaste! I am Ask Suraksha!!!, your Magic Lock AI Assistant. Tap the mic to speak or type your question about products, warranty, New India Assurance policies, or orders in English, Hindi, Marathi, Gujarati, Tamil, or Hinglish."
        }
        _uiState.update { state ->
            state.copy(
                session = state.session.copy(appLanguage = safe),
                selectedAiLanguage = matchingAi ?: state.selectedAiLanguage,
                chatMessages = state.chatMessages.map { msg ->
                    if (msg.id == "welcome") msg.copy(text = welcomeText) else msg
                }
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
                it.copy(
                    toastMessage = if (enabled) {
                        tr("Biometric unlock enabled", "बायोमेट्रिक अनलॉक चालू हो गया")
                    } else {
                        tr("Biometric unlock disabled", "बायोमेट्रिक अनलॉक बंद हो गया")
                    }
                )
            }
        }
    }

    fun enablePasscode(pin: String) {
        if (pin.length != 4 || !pin.all { it.isDigit() }) {
            _uiState.update { it.copy(toastMessage = tr("Passcode must be exactly 4 digits", "पासकोड ठीक 4 अंकों का होना चाहिए")) }
            return
        }
        viewModelScope.launch {
            sessionStore.enablePasscode(pin)
            _uiState.update { it.copy(toastMessage = tr("4-digit passcode lock enabled", "4-अंकों का पासकोड लॉक चालू हो गया")) }
        }
    }

    fun disablePasscode() {
        viewModelScope.launch {
            sessionStore.disablePasscode()
            _uiState.update { it.copy(toastMessage = tr("4-digit passcode lock disabled", "4-अंकों का पासकोड लॉक बंद हो गया")) }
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
                    toastMessage = tr("App locked", "ऐप लॉक हो गया")
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    toastMessage = tr(
                        "Enable Biometric Unlock or 4-Digit Passcode first to lock the app.",
                        "ऐप लॉक करने से पहले बायोमेट्रिक अनलॉक या 4-अंकों का पासकोड चालू करें।"
                    )
                )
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
                            it.copy(
                                toastMessage = tr(
                                    "Passcode verified. Sign in with Email & Password once to start a new session.",
                                    "पासकोड सत्यापित हुआ। नया सत्र शुरू करने के लिए एक बार ईमेल और पासवर्ड से साइन इन करें।"
                                )
                            )
                        }
                    }
                }
            } else {
                _uiState.update {
                    it.copy(
                        toastMessage = tr(
                            "Passcode verified. Sign in with Email & Password once to start a new session.",
                            "पासकोड सत्यापित हुआ। नया सत्र शुरू करने के लिए एक बार ईमेल और पासवर्ड से साइन इन करें।"
                        )
                    )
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
                        it.copy(
                            toastMessage = tr(
                                "Biometrics verified. Sign in with Email & Password once to start a new session.",
                                "बायोमेट्रिक सत्यापित हुआ। नया सत्र शुरू करने के लिए एक बार ईमेल और पासवर्ड से साइन इन करें।"
                            )
                        )
                    }
                }
            }
        } else {
            _uiState.update {
                it.copy(
                    toastMessage = tr(
                        "Biometrics verified. Sign in with Email & Password once to start a new session.",
                        "बायोमेट्रिक सत्यापित हुआ। नया सत्र शुरू करने के लिए एक बार ईमेल और पासवर्ड से साइन इन करें।"
                    )
                )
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
            _uiState.update {
                it.copy(
                    toastMessage = tr(
                        "Dashboard layout saved (${widgets.size} widgets)",
                        "डैशबोर्ड लेआउट सहेजा गया (${widgets.size} विजेट)"
                    )
                )
            }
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
            _uiState.update {
                it.copy(
                    authError = tr(
                        "Please enter a valid registered email and password.",
                        "कृपया मान्य पंजीकृत ईमेल और पासवर्ड दर्ज करें।"
                    )
                )
            }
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
                        toastMessage = tr(
                            "Welcome, ${user.fullName.substringBefore(" ")}",
                            "स्वागत है, ${user.fullName.substringBefore(" ")}"
                        )
                    )
                }
                refreshAllData()
                syncPreciseGpsAutomatically("Login")
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        authError = err.message ?: tr(
                            "Sign in failed. Please check credentials or server connection.",
                            "साइन इन विफल रहा। कृपया लॉगिन विवरण या सर्वर कनेक्शन जांचें।"
                        )
                    )
                }
            }
        }
    }

    fun forgotPassword(email: String, onResult: (success: Boolean, message: String) -> Unit) {
        val cleanEmail = email.trim()
        if (cleanEmail.isBlank() || !cleanEmail.contains("@")) {
            onResult(
                false,
                tr("Please enter a valid registered email address.", "कृपया मान्य पंजीकृत ईमेल पता दर्ज करें।")
            )
            return
        }
        viewModelScope.launch {
            val res = repository.forgotPassword(cleanEmail)
            res.onSuccess { msg ->
                _uiState.update { it.copy(toastMessage = msg) }
                onResult(true, msg)
            }.onFailure { err ->
                val msg = err.message ?: tr("Unable to send OTP request.", "OTP अनुरोध नहीं भेजा जा सका।")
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
            onResult(false, tr("Please enter a valid registered email address.", "कृपया मान्य पंजीकृत ईमेल पता दर्ज करें।"))
            return
        }
        if (cleanOtp.length != 6 || !cleanOtp.all { it.isDigit() }) {
            onResult(false, tr("Please enter the 6-digit OTP sent to your email.", "कृपया अपने ईमेल पर भेजा गया 6-अंकों का OTP दर्ज करें।"))
            return
        }
        if (newPassword.length < 6) {
            onResult(false, tr("New password must be at least 6 characters.", "नया पासवर्ड कम से कम 6 अक्षरों का होना चाहिए।"))
            return
        }
        if (newPassword != confirmPassword) {
            onResult(false, tr("New password and Confirm password do not match.", "नया पासवर्ड और पुष्टि पासवर्ड मेल नहीं खाते।"))
            return
        }
        viewModelScope.launch {
            val res = repository.resetPassword(cleanEmail, cleanOtp, newPassword)
            res.onSuccess { msg ->
                _uiState.update { it.copy(toastMessage = msg, authError = null) }
                onResult(true, msg)
            }.onFailure { err ->
                val msg = err.message ?: tr("Unable to reset password.", "पासवर्ड रीसेट नहीं हो सका।")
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
                toastMessage = if (ytDone) tr("Welcome to Magic Lock!", "मैजिक लॉक में आपका स्वागत है!") else null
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
                toastMessage = if (igDone) tr("Welcome to Magic Lock!", "मैजिक लॉक में आपका स्वागत है!") else null
            )
        }
    }

    fun refreshAllData(syncGps: Boolean = true) {
        viewModelScope.launch {
            if (!_uiState.value.isAuthenticated) return@launch
            _uiState.update { it.copy(isRefreshing = true, dataError = null) }

            if (_uiState.value.isTelecaller) {
                val b2bLeadsRes = repository.getMyB2bLeads()
                val broadcastsRes = repository.getBroadcasts()
                _uiState.update { state ->
                    val freshB2b = applyLocalLeadOverrides(b2bLeadsRes.getOrDefault(state.b2bLeads))
                    val freshCrm = if (b2bLeadsRes.isSuccess) {
                        freshB2b.map { it.toCrmLeadItem() }
                    } else {
                        state.leads
                    }
                    state.copy(
                        isRefreshing = false,
                        dataError = b2bLeadsRes.exceptionOrNull()?.message,
                        leads = freshCrm,
                        b2bLeads = freshB2b,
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
                val locationsRes = if (_uiState.value.isDistributorOrAdmin) {
                    repository.getLocations()
                } else {
                    Result.success(emptyList())
                }
                val b2bLeadsRes = repository.getMyB2bLeads()
                val broadcastsRes = repository.getBroadcasts()
                val firstError = listOfNotNull(
                    ordersRes.exceptionOrNull()?.message,
                    productsRes.exceptionOrNull()?.message
                ).firstOrNull()
                _uiState.update { state ->
                    val freshB2b = applyLocalLeadOverrides(b2bLeadsRes.getOrDefault(state.b2bLeads))
                    state.copy(
                        isRefreshing = false,
                        dataError = firstError,
                        products = productsRes.getOrDefault(state.products),
                        orders = ordersRes.getOrDefault(state.orders),
                        dealers = dealersRes.getOrDefault(state.dealers),
                        dealerLocations = locationsRes.getOrDefault(state.dealerLocations),
                        b2bLeads = freshB2b,
                        leads = freshB2b.map { it.toCrmLeadItem() },
                        broadcasts = broadcastsRes.getOrDefault(state.broadcasts)
                    )
                }
            }

            if (syncGps && _uiState.value.isAuthenticated) {
                syncPreciseGpsAutomatically("AutoSync")
            }
        }
    }

    fun refreshB2bLeads() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingB2bLeads = true, dataError = null) }
            val res = repository.getMyB2bLeads()
            res.onSuccess { rawList ->
                val list = applyLocalLeadOverrides(rawList)
                _uiState.update {
                    it.copy(
                        isLoadingB2bLeads = false,
                        b2bLeads = list,
                        leads = list.map { item -> item.toCrmLeadItem() }
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoadingB2bLeads = false,
                        dataError = err.message ?: tr("Unable to load assigned leads", "असाइन लीड्स लोड नहीं हो सकीं"),
                        toastMessage = err.message ?: tr("Unable to load assigned leads", "असाइन लीड्स लोड नहीं हो सकीं")
                    )
                }
            }
        }
    }

    fun updateB2bLeadStatus(
        leadId: Int,
        status: String,
        dealAmount: Double,
        notes: String,
        nextFollowupAt: String = "",
        priority: String = LeadPriority.LOW,
        onDone: () -> Unit
    ) {
        updateLeadDetails(
            leadId = leadId,
            status = status,
            nextFollowupAt = nextFollowupAt,
            notes = notes,
            dealAmount = dealAmount,
            priority = priority,
            onDone = onDone
        )
    }

    private var isCreatingDealer = false

    fun createDealer(
        fullName: String,
        aadhaarNumber: String,
        email: String,
        phone: String,
        password: String,
        pincode: String,
        district: String,
        state: String,
        onDone: (CreateDealerResponse) -> Unit,
        onError: (String) -> Unit = {}
    ) {
        if (isCreatingDealer) return
        val cleanPassword = password
        if (cleanPassword.length < 6) {
            val msg = tr("Password must be at least 6 characters.", "पासवर्ड कम से कम 6 अक्षरों का होना चाहिए।")
            _uiState.update { it.copy(toastMessage = msg) }
            onError(msg)
            return
        }
        isCreatingDealer = true
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true) }
                val res = repository.createDealer(
                    CreateDealerRequest(
                        fullName = fullName.trim(),
                        aadhaar = aadhaarNumber.trim(),
                        email = email.trim(),
                        phone = phone.trim(),
                        password = cleanPassword,
                        pinCode = pincode.trim(),
                        pincode = pincode.trim(),
                        district = district.trim(),
                        city = district.trim(),
                        state = state.trim(),
                        parentId = _uiState.value.user?.id,
                        sendWelcomeEmail = true
                    )
                )
                res.onSuccess { created ->
                    val newDealer = created.createdUser
                    _uiState.update { state ->
                        val updatedDealers = if (newDealer != null && state.dealers.none { it.id == newDealer.id && newDealer.id > 0 }) {
                            listOf(newDealer) + state.dealers
                        } else {
                            state.dealers
                        }
                        state.copy(
                            isLoading = false,
                            dealers = updatedDealers,
                            toastMessage = created.message.orEmpty().ifBlank {
                                tr(
                                    "Dealer added & welcome email sent to ${email.trim()}",
                                    "डीलर जुड़ गया और ${email.trim()} पर वेलकम ईमेल भेजा गया"
                                )
                            }
                        )
                    }
                    refreshAllData(syncGps = false)
                    onDone(created)
                }.onFailure { err ->
                    val msg = err.message?.takeIf { it.isNotBlank() }
                        ?: tr("Unable to add dealer. Please verify details.", "डीलर नहीं जोड़ा जा सका। कृपया विवरण जांचें।")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            toastMessage = msg
                        )
                    }
                    onError(msg)
                }
            } finally {
                isCreatingDealer = false
            }
        }
    }

    fun refreshProductsOnly() {
        viewModelScope.launch {
            repository.getProducts()
                .onSuccess { list -> _uiState.update { it.copy(products = list) } }
                .onFailure { err -> _uiState.update { it.copy(toastMessage = err.message ?: tr("Unable to load products", "उत्पाद लोड नहीं हो सके")) } }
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
                        toastMessage = err.message ?: tr("Unable to load downloads", "डाउनलोड्स लोड नहीं हो सके")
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
                        toastMessage = tr(
                            "Order #$shortOrd punched · PDF emailed to ${customerEmail.trim()}",
                            "ऑर्डर #$shortOrd पंच हो गया · ${customerEmail.trim()} पर PDF भेजी गई"
                        )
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
                val msg = err.message ?: tr(
                    "Order submission failed. Please verify connection and retry.",
                    "ऑर्डर सबमिट नहीं हो सका। कृपया कनेक्शन जांचें और पुनः प्रयास करें।"
                )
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
                        failureMessage = err.message ?: tr(
                            "Failed to punch ${product.name}.",
                            "${product.name} पंच करने में विफल।"
                        )
                    }
                }
            }

            if (createdList.isNotEmpty()) {
                val primary = createdList.first()
                val shortOrd = PlatformUtils.shortNumericOrderId(primary.orderNumber, primary.orderId)
                val partialNote = if (failureMessage != null) {
                    tr(" (${createdList.size}/${items.size} punched)", " (${createdList.size}/${items.size} पंच)")
                } else {
                    tr(" (${createdList.size} items)", " (${createdList.size} आइटम)")
                }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        orderSubmitError = failureMessage,
                        lastCreatedOrder = primary,
                        toastMessage = tr(
                            "Order #$shortOrd punched$partialNote · PDF emailed to ${customerEmail.trim()}",
                            "ऑर्डर #$shortOrd पंच हो गया$partialNote · ${customerEmail.trim()} पर PDF भेजी गई"
                        )
                    )
                }
                refreshAllData(syncGps = false)
                onComplete(primary)
            } else {
                val msg = failureMessage ?: tr(
                    "Order submission failed. Please verify connection and retry.",
                    "ऑर्डर सबमिट नहीं हो सका। कृपया कनेक्शन जांचें और पुनः प्रयास करें।"
                )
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
                        toastMessage = tr(
                            "Policy renewed · PDF emailed to ${customerEmail.trim()}",
                            "पॉलिसी नवीनीकृत हो गई · ${customerEmail.trim()} पर PDF भेजी गई"
                        )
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
                    it.copy(isLoading = false, toastMessage = err.message ?: tr("Renewal failed", "नवीनीकरण विफल रहा"))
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
            _uiState.update {
                it.copy(
                    toastMessage = tr(
                        "Valid customer email is required to send PDF.",
                        "PDF भेजने के लिए मान्य ग्राहक ईमेल आवश्यक है।"
                    )
                )
            }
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
                    it.copy(isSendingEmailPdf = false, toastMessage = err.message ?: tr("Could not email PDF", "PDF ईमेल नहीं हो सकी"))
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
                        toastMessage = tr(
                            "Warranty registered: ${created.warrantyCode.ifBlank { "Confirmed" }}",
                            "वारंटी पंजीकृत: ${created.warrantyCode.ifBlank { "पुष्ट" }}"
                        )
                    )
                }
                onSuccess(created)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        toastMessage = err.message ?: tr("Warranty registration failed", "वारंटी पंजीकरण विफल रहा")
                    )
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
                        toastMessage = tr(
                            "Insurance renewed: ${renewed.policyNumber}",
                            "बीमा नवीनीकृत: ${renewed.policyNumber}"
                        )
                    )
                }
                onSuccess(renewed)
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        toastMessage = err.message ?: tr("Insurance renewal failed", "बीमा नवीनीकरण विफल रहा")
                    )
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // Razorpay Insurance Renewal Checkout & Server-Side Verification (/razorpay.php)
    // -------------------------------------------------------------------------

    fun showAlreadyActiveInsuranceDialog(order: OrderItem) {
        val eligibility = InsuranceEligibilityChecker.evaluate(order)
        _uiState.update {
            it.copy(
                isLoading = false,
                razorpayState = RazorpayUiState.AlreadyActiveInsurance(
                    origin = RazorpayFlowOrigin.DEALER,
                    customerName = order.customerName,
                    policyNumber = order.policyNumber,
                    validUntil = eligibility.validUntilDisplay,
                    eligibleDate = eligibility.eligibleDateDisplay
                )
            )
        }
    }

    fun startDealerInsuranceRenewalPayment(
        order: OrderItem,
        customerEmail: String
    ) {
        // Enforce 1 full year (365 days) eligibility check before invoking any payment API
        val eligibility = InsuranceEligibilityChecker.evaluate(order)
        if (!eligibility.isEligible) {
            showAlreadyActiveInsuranceDialog(order)
            return
        }

        val cleanEmail = customerEmail.trim()
        if (!PlatformUtils.isValidEmail(cleanEmail)) {
            _uiState.update {
                it.copy(
                    razorpayState = RazorpayUiState.Error(
                        origin = RazorpayFlowOrigin.DEALER,
                        message = tr(
                            "Please enter a valid customer email address before continuing to payment.",
                            "भुगतान जारी रखने से पहले कृपया मान्य ग्राहक ईमेल पता दर्ज करें।"
                        ),
                        canRetry = false
                    )
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    razorpayState = RazorpayUiState.CreatingOrder(RazorpayFlowOrigin.DEALER)
                )
            }

            // 1. Save pending renewal record on the backend (fixed ₹149, Razorpay)
            val savedRenewal = repository.renewOrder(
                orderId = order.id,
                gatewayName = "Razorpay",
                gatewayTxnId = "PENDING",
                premiumAmount = FIXED_INSURANCE_RENEWAL_AMOUNT_INR.toDouble(),
                customerEmail = cleanEmail
            ).getOrNull()

            val customerPhone = order.customerPhone.ifBlank { _uiState.value.user?.phone.orEmpty() }
            val resolvedPolicy = savedRenewal?.policyNumber?.takeIf { it.isNotBlank() } ?: order.policyNumber
            val resolvedRenewalId = savedRenewal?.renewalId?.takeIf { it.isNotBlank() } ?: "ORD-${order.id}"

            val baseContext = RazorpayPendingContext(
                origin = RazorpayFlowOrigin.DEALER,
                orderId = savedRenewal?.orderId ?: order.id,
                renewalId = resolvedRenewalId,
                policyNumber = resolvedPolicy,
                orderDate = order.orderDate,
                endDate = savedRenewal?.endDate?.takeIf { it.isNotBlank() } ?: order.endDate,
                pdfUrl = savedRenewal?.pdfUrl?.takeIf { it.isNotBlank() } ?: order.pdfUrl,
                pdfToken = savedRenewal?.pdfToken?.takeIf { it.isNotBlank() } ?: order.pdfToken,
                customerName = order.customerName.ifBlank { _uiState.value.user?.fullName.orEmpty() },
                customerEmail = cleanEmail,
                customerPhone = customerPhone
            )
            pendingRazorpayContext = baseContext

            // 2. Create Razorpay order on backend (fixed ₹149 / 14900 paise)
            createAndLaunchRazorpayOrder(baseContext)
        }
    }

    fun startGuestInsuranceRenewalPayment(request: GuestRenewInsuranceRequest) {
        val cleanEmail = request.customerEmail.trim()
        if (!PlatformUtils.isValidEmail(cleanEmail)) {
            _uiState.update {
                it.copy(
                    razorpayState = RazorpayUiState.Error(
                        origin = RazorpayFlowOrigin.GUEST,
                        message = tr(
                            "Please enter a valid email address before continuing to payment.",
                            "भुगतान जारी रखने से पहले कृपया मान्य ईमेल पता दर्ज करें।"
                        ),
                        canRetry = false
                    )
                )
            }
            return
        }

        val enforcedRequest = request.copy(
            customerEmail = cleanEmail,
            paymentMode = "Razorpay",
            paymentRef = "PENDING",
            premiumAmount = FIXED_INSURANCE_RENEWAL_AMOUNT_INR.toDouble()
        )

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    razorpayState = RazorpayUiState.CreatingOrder(RazorpayFlowOrigin.GUEST)
                )
            }

            // 1. Save pending guest renewal record on the backend (fixed ₹149, Razorpay)
            val savedGuest = repository.renewGuestInsurance(enforcedRequest).getOrNull()

            val resolvedPolicy = savedGuest?.policyNumber?.takeIf { it.isNotBlank() }
                ?: enforcedRequest.existingPolicyOrOrder.trim()
            val resolvedRenewalId = savedGuest?.renewalId?.takeIf { it.isNotBlank() }
                ?: enforcedRequest.existingPolicyOrOrder.trim()

            val baseContext = RazorpayPendingContext(
                origin = RazorpayFlowOrigin.GUEST,
                orderId = savedGuest?.orderId,
                renewalId = resolvedRenewalId,
                policyNumber = resolvedPolicy,
                endDate = savedGuest?.endDate.orEmpty(),
                pdfUrl = savedGuest?.pdfUrl.orEmpty(),
                pdfToken = savedGuest?.pdfToken.orEmpty(),
                customerName = enforcedRequest.customerName.trim(),
                customerEmail = cleanEmail,
                customerPhone = enforcedRequest.customerPhone.filter { it.isDigit() }
            )
            pendingRazorpayContext = baseContext

            // 2. Create Razorpay order on backend (fixed ₹149 / 14900 paise)
            createAndLaunchRazorpayOrder(baseContext)
        }
    }

    fun retryRazorpayPayment() {
        val ctx = pendingRazorpayContext ?: run {
            _uiState.update { it.copy(razorpayState = RazorpayUiState.Idle) }
            return
        }
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    razorpayState = RazorpayUiState.CreatingOrder(ctx.origin)
                )
            }
            createAndLaunchRazorpayOrder(ctx)
        }
    }

    private suspend fun createAndLaunchRazorpayOrder(ctx: RazorpayPendingContext) {
        val createReq = RazorpayCreateOrderRequest(
            amount = FIXED_INSURANCE_RENEWAL_AMOUNT_INR,
            amountPaise = FIXED_INSURANCE_RENEWAL_AMOUNT_PAISE,
            currency = "INR",
            orderId = ctx.orderId,
            renewalId = ctx.renewalId,
            purpose = "insurance_renewal",
            customerName = ctx.customerName,
            customerEmail = ctx.customerEmail,
            customerPhone = ctx.customerPhone,
            policyNumber = ctx.policyNumber,
            source = if (ctx.origin == RazorpayFlowOrigin.GUEST) "guest" else "dealer"
        )
        val res = repository.createRazorpayOrder(createReq)
        res.onSuccess { orderRes ->
            val updatedContext = ctx.copy(
                razorpayOrderId = orderRes.effectiveRazorpayOrderId,
                renewalId = orderRes.effectiveRenewalId ?: ctx.renewalId
            )
            pendingRazorpayContext = updatedContext
            razorpayLaunchCounter += 1L
            val payload = RazorpayCheckoutPayload(
                launchId = razorpayLaunchCounter,
                keyId = orderRes.effectiveKeyId,
                razorpayOrderId = orderRes.effectiveRazorpayOrderId,
                amountPaise = orderRes.effectiveAmountPaise,
                currency = orderRes.effectiveCurrency,
                customerName = updatedContext.customerName,
                customerEmail = updatedContext.customerEmail,
                customerPhone = updatedContext.customerPhone,
                description = tr(
                    "Magic Lock Insurance Renewal (₹149)",
                    "मैजिक लॉक बीमा नवीनीकरण (₹149)"
                )
            )
            _uiState.update {
                it.copy(
                    isLoading = false,
                    razorpayState = RazorpayUiState.ReadyToLaunch(payload)
                )
            }
        }.onFailure { err ->
            val exactMessage = err.message?.takeIf { it.isNotBlank() }
                ?: err::class.java.simpleName
            if (InsuranceEligibilityChecker.isAlreadyActiveServerError(exactMessage)) {
                val matchedOrder = ctx.orderId?.let { id -> _uiState.value.orders.firstOrNull { it.id == id } }
                val eligibility = matchedOrder?.let { InsuranceEligibilityChecker.evaluate(it) }
                val validUntil = eligibility?.validUntilDisplay?.takeIf { it.isNotBlank() }
                    ?: InsuranceEligibilityChecker.formatIsoToDisplay(ctx.endDate)
                val eligibleDate = eligibility?.eligibleDateDisplay?.takeIf { it.isNotBlank() }
                    ?: validUntil
                pendingRazorpayContext = null
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        razorpayState = RazorpayUiState.AlreadyActiveInsurance(
                            origin = ctx.origin,
                            customerName = ctx.customerName,
                            policyNumber = ctx.policyNumber,
                            validUntil = validUntil,
                            eligibleDate = eligibleDate
                        )
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        razorpayState = RazorpayUiState.Error(
                            origin = ctx.origin,
                            message = exactMessage,
                            canRetry = true,
                            statusBadge = "PENDING"
                        )
                    )
                }
            }
        }
    }

    fun markRazorpayCheckoutLaunched() {
        _uiState.update { state ->
            val current = state.razorpayState
            if (current is RazorpayUiState.ReadyToLaunch) {
                val origin = pendingRazorpayContext?.origin ?: RazorpayFlowOrigin.DEALER
                state.copy(razorpayState = RazorpayUiState.AwaitingCheckout(origin))
            } else {
                state
            }
        }
    }

    fun onRazorpayLaunchError(message: String) {
        val origin = pendingRazorpayContext?.origin ?: RazorpayFlowOrigin.DEALER
        _uiState.update {
            it.copy(
                isLoading = false,
                razorpayState = RazorpayUiState.Error(
                    origin = origin,
                    message = message.ifBlank {
                        tr("Could not open payment screen. Please retry.", "भुगतान स्क्रीन नहीं खुल सकी। कृपया पुनः प्रयास करें।")
                    },
                    canRetry = pendingRazorpayContext != null,
                    statusBadge = "FAILED"
                )
            )
        }
    }

    fun onRazorpayPaymentSuccess(
        paymentId: String?,
        paymentOrderId: String?,
        signature: String?
    ) {
        val ctx = pendingRazorpayContext
        val origin = ctx?.origin ?: RazorpayFlowOrigin.DEALER
        val cleanPaymentId = paymentId?.trim().orEmpty()
        val cleanOrderId = paymentOrderId?.trim()?.ifEmpty { ctx?.razorpayOrderId.orEmpty() }
            ?: ctx?.razorpayOrderId.orEmpty()
        val cleanSignature = signature?.trim().orEmpty()

        if (cleanPaymentId.isBlank() || cleanOrderId.isBlank() || cleanSignature.isBlank()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    razorpayState = RazorpayUiState.Error(
                        origin = origin,
                        message = tr(
                            "Payment confirmation details were incomplete. Please retry or contact support.",
                            "भुगतान सत्यापन विवरण अधूरे हैं। कृपया पुनः प्रयास करें या सहायता से संपर्क करें।"
                        ),
                        canRetry = ctx != null,
                        statusBadge = "PENDING"
                    )
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    razorpayState = RazorpayUiState.Verifying(origin = origin, paymentId = cleanPaymentId)
                )
            }

            val verifyRes = repository.verifyRazorpayPayment(
                RazorpayVerifyPaymentRequest(
                    orderId = ctx?.orderId,
                    renewalId = ctx?.renewalId,
                    razorpayOrderId = cleanOrderId,
                    razorpayPaymentId = cleanPaymentId,
                    razorpaySignature = cleanSignature,
                    customerEmail = ctx?.customerEmail?.takeIf { it.isNotBlank() },
                    purpose = "insurance_renewal"
                )
            )

            verifyRes.onSuccess { verified ->
                val resolvedPaymentId = verified.effectivePaymentId.ifBlank { cleanPaymentId }
                val resolvedPolicy = verified.effectivePolicyNumber.ifBlank { ctx?.policyNumber.orEmpty() }
                val resolvedEndDate = verified.effectiveEndDate.ifBlank { ctx?.endDate.orEmpty() }
                val resolvedPdfUrl = verified.effectivePdfUrl.ifBlank { ctx?.pdfUrl.orEmpty() }
                val resolvedPdfToken = verified.effectivePdfToken.ifBlank { ctx?.pdfToken.orEmpty() }

                val receipt = RazorpayVerifiedReceipt(
                    origin = origin,
                    orderId = ctx?.orderId,
                    renewalId = ctx?.renewalId,
                    razorpayPaymentId = resolvedPaymentId,
                    paymentStatus = "PAID",
                    amountInr = FIXED_INSURANCE_RENEWAL_AMOUNT_INR,
                    policyNumber = resolvedPolicy,
                    endDate = resolvedEndDate,
                    customerName = ctx?.customerName.orEmpty(),
                    customerEmail = ctx?.customerEmail.orEmpty(),
                    pdfUrl = resolvedPdfUrl,
                    pdfToken = resolvedPdfToken
                )

                // Immediately reflect PAID status + Razorpay Payment ID on matching order card
                val targetOrderId = ctx?.orderId
                _uiState.update { state ->
                    val updatedOrders = if (targetOrderId != null && targetOrderId > 0) {
                        state.orders.map { ord ->
                            if (ord.id == targetOrderId) {
                                ord.copy(
                                    paymentStatus = "Paid",
                                    paymentMode = "Razorpay",
                                    insuranceType = "Renewed",
                                    razorpayPaymentId = resolvedPaymentId,
                                    paymentRef = resolvedPaymentId,
                                    policyNumber = resolvedPolicy.ifBlank { ord.policyNumber },
                                    endDate = resolvedEndDate.ifBlank { ord.endDate },
                                    pdfUrl = resolvedPdfUrl.ifBlank { ord.pdfUrl },
                                    pdfToken = resolvedPdfToken.ifBlank { ord.pdfToken }
                                )
                            } else {
                                ord
                            }
                        }
                    } else {
                        state.orders
                    }
                    state.copy(
                        isLoading = false,
                        orders = updatedOrders,
                        razorpayState = RazorpayUiState.Success(receipt),
                        toastMessage = tr(
                            "Payment verified (ID: $resolvedPaymentId)",
                            "भुगतान सत्यापित (ID: $resolvedPaymentId)"
                        )
                    )
                }

                // Trigger PDF email delivery when logged in and email is valid
                val email = ctx?.customerEmail.orEmpty()
                if (origin == RazorpayFlowOrigin.DEALER && PlatformUtils.isValidEmail(email)) {
                    val resolvedFullPdf = ApiConfig.insurancePdfUrl(
                        resolvedPdfUrl,
                        resolvedPdfToken,
                        _uiState.value.session.baseUrl
                    )
                    launch {
                        repository.sendEmailPdf(
                            orderId = targetOrderId ?: 0,
                            policyNumber = resolvedPolicy,
                            customerEmail = email,
                            pdfUrl = resolvedFullPdf,
                            pdfToken = resolvedPdfToken,
                            documentType = "insurance_renewal"
                        )
                    }
                }
                if (_uiState.value.isAuthenticated) {
                    refreshAllData(syncGps = false)
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        razorpayState = RazorpayUiState.Error(
                            origin = origin,
                            message = err.message ?: tr(
                                "Payment received but server verification failed. Please retry or contact support with ID $cleanPaymentId.",
                                "भुगतान प्राप्त हुआ लेकिन सत्यापन विफल रहा। कृपया पुनः प्रयास करें या ID $cleanPaymentId के साथ संपर्क करें।"
                            ),
                            canRetry = ctx != null,
                            statusBadge = "PENDING"
                        )
                    )
                }
            }
        }
    }

    fun onRazorpayPaymentError(code: Int, rawResponse: String?) {
        val ctx = pendingRazorpayContext
        val origin = ctx?.origin ?: RazorpayFlowOrigin.DEALER
        val isHi = _uiState.value.session.appLanguage == "hi"
        val friendlyMessage = RazorpayCheckoutLauncher.parseErrorMessage(code, rawResponse, isHindi = isHi)
        _uiState.update {
            it.copy(
                isLoading = false,
                razorpayState = RazorpayUiState.Error(
                    origin = origin,
                    message = friendlyMessage,
                    canRetry = ctx != null,
                    statusBadge = "FAILED"
                )
            )
        }
    }

    fun dismissRazorpayDialog() {
        val current = _uiState.value.razorpayState
        if (current is RazorpayUiState.Success) {
            pendingRazorpayContext = null
        }
        _uiState.update { it.copy(razorpayState = RazorpayUiState.Idle) }
    }

    // Telecaller CRM (/b2b_leads.php?action=my_leads & update_lead_status)
    fun refreshLeads(status: String? = null, query: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, dataError = null) }
            val res = repository.getMyB2bLeads()
            res.onSuccess { rawList ->
                val b2bList = applyLocalLeadOverrides(rawList)
                val crmList = b2bList.map { it.toCrmLeadItem() }
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        b2bLeads = b2bList,
                        leads = crmList
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        dataError = err.message ?: tr("Unable to fetch leads", "लीड्स लोड नहीं हो सकीं")
                    )
                }
            }
        }
    }

    fun logLeadInteraction(leadId: Int, interactionType: String) {
        val timestamp = LeadTimeUtils.nowIstStorageTimestamp()
        val displayIst = LeadTimeUtils.nowIstDisplay()
        val existingLead = _uiState.value.leads.firstOrNull { it.id == leadId }
        val existingStatus = existingLead?.status ?: "New"
        val existingDeal = existingLead?.dealAmount ?: 0.0
        viewModelScope.launch {
            val res = repository.logLeadInteraction(
                leadId = leadId,
                interactionType = interactionType,
                timestamp = displayIst,
                currentStatus = existingStatus,
                currentDealAmount = existingDeal
            )
            res.onSuccess { updatedB2b ->
                val mergedUpdated = updatedB2b?.let { applyLocalLeadOverride(it) }
                _uiState.update { state ->
                    val nextB2b = if (mergedUpdated != null) {
                        state.b2bLeads.map { if (it.id == leadId) mergedUpdated else it }
                    } else {
                        state.b2bLeads.map { item ->
                            if (item.id == leadId && item.normalizedStatus == "New") {
                                item.copy(status = "Contacted")
                            } else item
                        }
                    }
                    val newList = state.leads.map { lead ->
                        if (lead.id != leadId) lead
                        else {
                            val nextStatus = mergedUpdated?.normalizedStatus
                                ?: if (lead.status.equals("New", true) || lead.status.equals("Unattended", true)) "Contacted" else lead.status
                            if (interactionType == "call_attempted") {
                                lead.copy(
                                    callAttempted = true,
                                    callCount = lead.callCount + 1,
                                    lastCallAt = timestamp,
                                    status = nextStatus
                                )
                            } else {
                                lead.copy(
                                    whatsappSent = true,
                                    whatsappCount = lead.whatsappCount + 1,
                                    lastWhatsappAt = timestamp,
                                    status = nextStatus
                                )
                            }
                        }
                    }
                    state.copy(
                        b2bLeads = nextB2b,
                        leads = newList,
                        toastMessage = if (interactionType == "call_attempted") {
                            tr("Call logged at $displayIst", "$displayIst पर कॉल दर्ज हुई")
                        } else {
                            tr("WhatsApp interaction logged ($displayIst)", "व्हाट्सएप संपर्क दर्ज हुआ ($displayIst)")
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(toastMessage = err.message ?: tr("Unable to sync interaction log", "संपर्क लॉग सिंक नहीं हो सका"))
                }
            }
        }
    }

    fun updateLeadDetails(
        leadId: Int,
        status: String,
        nextFollowupAt: String,
        notes: String,
        dealAmount: Double = 0.0,
        priority: String = LeadPriority.LOW,
        onDone: () -> Unit
    ) {
        val cleanPriority = LeadPriority.normalize(priority)
        val cleanFollowup = nextFollowupAt.trim()
        val cleanNotes = notes.trim()
        // Save local metadata right away so priority/follow-up persist reliably across refreshes
        saveLocalLeadMeta(leadId, cleanPriority, cleanFollowup)

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val res = repository.updateLead(
                leadId = leadId,
                status = status,
                nextFollowupAt = cleanFollowup,
                notes = cleanNotes,
                dealAmount = dealAmount,
                priority = cleanPriority
            )
            res.onSuccess { updatedB2b ->
                val targetLeadBefore = _uiState.value.b2bLeads.firstOrNull { it.id == leadId }
                val leadName = updatedB2b?.displayName ?: targetLeadBefore?.displayName ?: "CRM Lead"
                val leadPhone = updatedB2b?.displayPhone?.ifBlank { targetLeadBefore?.displayPhone.orEmpty() }
                    ?: targetLeadBefore?.displayPhone.orEmpty()
                val leadLocation = listOf(
                    updatedB2b?.city.orEmpty().ifBlank { targetLeadBefore?.city.orEmpty() },
                    updatedB2b?.displayState.orEmpty().ifBlank { targetLeadBefore?.displayState.orEmpty() }
                ).filter { it.isNotBlank() }.distinct().joinToString(", ")

                // Schedule or cancel local follow-up notification
                val ctx = getApplication<Application>().applicationContext
                val reminderScheduled = if (cleanFollowup.isNotBlank() && status != "Closed Won" && status != "Lost") {
                    FollowupNotificationScheduler.scheduleFollowupReminder(
                        context = ctx,
                        leadId = leadId,
                        leadName = leadName,
                        leadPhone = leadPhone,
                        leadLocation = leadLocation,
                        followupRaw = cleanFollowup
                    )
                } else {
                    FollowupNotificationScheduler.cancelFollowupReminder(ctx, leadId)
                    false
                }

                _uiState.update { state ->
                    val nextB2b = if (updatedB2b != null) {
                        val merged = updatedB2b.copy(
                            priority = cleanPriority,
                            nextFollowupAt = cleanFollowup.ifBlank { null },
                            notes = cleanNotes.ifBlank { updatedB2b.notes }
                        )
                        state.b2bLeads.map { if (it.id == leadId) merged else it }
                    } else {
                        state.b2bLeads.map { item ->
                            if (item.id == leadId) {
                                item.copy(
                                    status = status,
                                    priority = cleanPriority,
                                    dealAmount = dealAmount,
                                    amount = dealAmount,
                                    notes = cleanNotes,
                                    nextFollowupAt = cleanFollowup.takeIf { it.isNotBlank() }
                                )
                            } else item
                        }
                    }
                    val updatedList = state.leads.map { lead ->
                        if (lead.id == leadId) {
                            updatedB2b?.toCrmLeadItem()?.copy(
                                priority = cleanPriority,
                                callAttempted = lead.callAttempted,
                                callCount = lead.callCount,
                                lastCallAt = lead.lastCallAt,
                                whatsappSent = lead.whatsappSent,
                                whatsappCount = lead.whatsappCount,
                                lastWhatsappAt = lead.lastWhatsappAt,
                                nextFollowupAt = cleanFollowup,
                                notes = cleanNotes.ifBlank { updatedB2b.notes.orEmpty() }
                            ) ?: lead.copy(
                                status = status,
                                priority = cleanPriority,
                                dealAmount = dealAmount,
                                nextFollowupAt = cleanFollowup,
                                notes = cleanNotes
                            )
                        } else lead
                    }
                    val toastMsg = if (reminderScheduled) {
                        tr(
                            "Lead updated & reminder set for ${LeadTimeUtils.formatFollowupToIst(cleanFollowup)}",
                            "लीड अपडेट हुई और रिमाइंडर सेट हुआ (${LeadTimeUtils.formatFollowupToIst(cleanFollowup)})"
                        )
                    } else {
                        tr("Lead updated successfully", "लीड सफलतापूर्वक अपडेट हो गई")
                    }
                    state.copy(
                        isLoading = false,
                        b2bLeads = nextB2b,
                        leads = updatedList,
                        toastMessage = toastMsg
                    )
                }
                onDone()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, toastMessage = err.message ?: tr("Could not update lead", "लीड अपडेट नहीं हो सकी"))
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
            _uiState.update { it.copy(isLoading = true, toastMessage = tr("Saving profile photo...", "प्रोफ़ाइल फ़ोटो सहेजी जा रही है...")) }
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
                            tr("Profile photo saved to cloud", "प्रोफ़ाइल फ़ोटो क्लाउड पर सहेजी गई")
                        } else {
                            tr("Profile updated on server", "सर्वर पर प्रोफ़ाइल अपडेट हो गई")
                        }
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        toastMessage = err.message ?: tr("Photo upload failed. Please try again.", "फ़ोटो अपलोड विफल रहा। कृपया पुनः प्रयास करें।")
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
                        toastMessage = tr("Profile saved", "प्रोफ़ाइल सहेजी गई")
                    )
                }
                onDone()
            }.onFailure { err ->
                _uiState.update {
                    it.copy(isLoading = false, toastMessage = err.message ?: tr("Profile update failed", "प्रोफ़ाइल अपडेट विफल रहा"))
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
                    it.copy(isLoading = false, toastMessage = err.message ?: tr("Could not change password", "पासवर्ड बदला नहीं जा सका"))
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
                    statusNote = tr(
                        "AI busy — answered from Magic Lock Knowledge Base",
                        "AI व्यस्त है — मैजिक लॉक नॉलेज बेस से उत्तर दिया गया"
                    )
                } else {
                    finalText = if (_uiState.value.session.appLanguage == "hi") {
                        "सुरक्षा AI पर अभी बहुत अधिक ट्रैफ़िक है। कृपया कुछ सेकंड बाद दोबारा प्रयास करें।"
                    } else {
                        "Ask Suraksha!!! is experiencing high volume right now. We retried automatically—please tap send again in a few seconds."
                    }
                    statusNote = tr("High volume · please retry shortly", "अधिक ट्रैफ़िक · कृपया कुछ देर बाद प्रयास करें")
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
                    dealerLocations = emptyList(),
                    broadcasts = emptyList(),
                    products = emptyList(),
                    downloads = emptyList(),
                    leads = emptyList(),
                    b2bLeads = emptyList(),
                    toastMessage = tr("Signed out", "साइन आउट हो गया")
                )
            }
        }
    }
}

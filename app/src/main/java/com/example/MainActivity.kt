package com.example

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.api.OrderItem
import com.example.ui.components.AccentGradientIconBadge
import com.example.ui.components.ApplyDialogBlurEffect
import com.example.ui.components.ClayCanvasBackdrop
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayHeroShape
import com.example.ui.components.ClayPillShape
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.FirstLaunchPermissionsDialog
import com.example.ui.components.FrostedModalDefaults
import com.example.ui.components.FrostedModalDialog
import com.example.ui.components.MagicLockLogoTile
import com.example.ui.components.RazorpayPaymentStatusDialog
import com.example.ui.i18n.AppLocale
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.appStringsFor
import com.example.ui.screens.AddDealerScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AlertsCenterScreen
import com.example.ui.screens.AppLockScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.B2bLeadsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DealersNetworkScreen
import com.example.ui.screens.DownloadsCenterScreen
import com.example.ui.screens.EditProfileScreen
import com.example.ui.screens.GuestHomeScreen
import com.example.ui.screens.LeadDetailScreen
import com.example.ui.screens.NewOrderScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuickAction
import com.example.ui.screens.QuickActionSheet
import com.example.ui.screens.RenewPolicySheet
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SocialOnboardingGateDialog
import com.example.ui.screens.TelecallerCrmScreen
import com.example.ui.state.InsuranceEligibilityChecker
import com.example.ui.state.MainViewModel
import com.example.ui.state.RazorpayCheckoutLauncher
import com.example.ui.state.RazorpayFlowOrigin
import com.example.ui.state.RazorpayUiState
import com.example.ui.theme.BrandBrightTeal
import com.example.ui.theme.BrandDeepTeal
import com.example.ui.theme.BrandMutedTeal
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.MagicLockTheme
import com.example.util.CrashLogger
import com.example.util.FollowupNotificationScheduler
import com.example.util.SavedCrashReport
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

private enum class DealerTab { HOME, DEALERS, REPORTS, PROFILE }
private enum class TelecallerTab { B2B_LEADS, LEADS, FOLLOWUPS, PROFILE }

private data class FollowupNotificationDeepLink(
    val openTelecallerCrm: Boolean,
    val leadId: Int?,
    val eventId: Long = System.currentTimeMillis()
)

class MainActivity : FragmentActivity(), PaymentResultWithDataListener {
    private val mainViewModel: MainViewModel by viewModels()
    private val _notificationDeepLink = MutableStateFlow<FollowupNotificationDeepLink?>(null)
    private val notificationDeepLink: StateFlow<FollowupNotificationDeepLink?> = _notificationDeepLink.asStateFlow()

    override fun onCreate(savedInstanceState: Bundle?) {
        CrashLogger.install(applicationContext)
        FollowupNotificationScheduler.ensureChannel(applicationContext)
        super.onCreate(savedInstanceState)
        handleNotificationIntent(intent)
        enableEdgeToEdge()
        setContent {
            val deepLink by notificationDeepLink.collectAsStateWithLifecycle()
            MagicLockAppEntry(
                viewModel = mainViewModel,
                deepLink = deepLink,
                onConsumeDeepLink = { _notificationDeepLink.value = null }
            )
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        if (intent == null) return
        val openCrm = intent.getBooleanExtra(FollowupNotificationScheduler.EXTRA_OPEN_TELECALLER_CRM, false)
        val leadId = intent.getIntExtra(FollowupNotificationScheduler.EXTRA_LEAD_ID, 0).takeIf { it > 0 }
        if (openCrm || leadId != null) {
            _notificationDeepLink.value = FollowupNotificationDeepLink(
                openTelecallerCrm = openCrm,
                leadId = leadId
            )
        }
    }

    override fun onPaymentSuccess(razorpayPaymentId: String?, paymentData: PaymentData?) {
        mainViewModel.onRazorpayPaymentSuccess(
            paymentId = paymentData?.paymentId ?: razorpayPaymentId,
            paymentOrderId = paymentData?.orderId,
            signature = paymentData?.signature
        )
    }

    override fun onPaymentError(code: Int, response: String?, paymentData: PaymentData?) {
        mainViewModel.onRazorpayPaymentError(code = code, rawResponse = response)
    }
}

@Composable
private fun MagicLockAppEntry(
    viewModel: MainViewModel = viewModel(),
    deepLink: FollowupNotificationDeepLink? = null,
    onConsumeDeepLink: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(uiState.session.appLanguage) { appStringsFor(uiState.session.appLanguage) }
    CompositionLocalProvider(LocalAppStrings provides strings) {
        MagicLockTheme(darkTheme = uiState.isDarkMode) {
            MagicLockRootApp(
                viewModel = viewModel,
                deepLink = deepLink,
                onConsumeDeepLink = onConsumeDeepLink
            )
        }
    }
}

@Composable
private fun MagicLockRootApp(
    viewModel: MainViewModel,
    deepLink: FollowupNotificationDeepLink? = null,
    onConsumeDeepLink: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }

    var dealerTab by remember { mutableStateOf(DealerTab.HOME) }
    var reportsInitialFilter by remember { mutableStateOf("All") }
    var telecallerTab by remember { mutableStateOf(TelecallerTab.B2B_LEADS) }
    var activeLeadDetailId by remember { mutableStateOf<Int?>(null) }
    var showAlerts by remember { mutableStateOf(false) }
    var showDownloads by remember { mutableStateOf(false) }
    var showEditProfileScreen by remember { mutableStateOf(false) }
    var showQuickActions by remember { mutableStateOf(false) }
    var showNewOrderScreen by remember { mutableStateOf(false) }
    var showAddDealerScreen by remember { mutableStateOf(false) }
    var showB2bLeadsOverlay by remember { mutableStateOf(false) }
    var showAskSurakshaPopup by remember { mutableStateOf(false) }
    var renewTargetOrder by remember { mutableStateOf<OrderItem?>(null) }
    var showRenewSheet by remember { mutableStateOf(false) }
    var pendingCrash by remember { mutableStateOf<SavedCrashReport?>(null) }

    LaunchedEffect(deepLink, uiState.isAuthenticated, uiState.isTelecaller) {
        val link = deepLink ?: return@LaunchedEffect
        if (uiState.isAuthenticated) {
            if (uiState.isTelecaller) {
                telecallerTab = TelecallerTab.LEADS
            } else {
                showB2bLeadsOverlay = true
            }
            viewModel.refreshLeads()
            if (link.leadId != null && link.leadId > 0) {
                activeLeadDetailId = link.leadId
            }
            onConsumeDeepLink()
        }
    }
    LaunchedEffect(Unit) {
        pendingCrash = withContext(Dispatchers.IO) {
            CrashLogger.getPendingCrash(context)
        }
    }

    // Play-Policy-compliant First-Launch Runtime Permissions Rationale (Location, Camera, Microphone)
    val appPrefs = remember(context) {
        context.getSharedPreferences("magic_lock_prefs", Context.MODE_PRIVATE)
    }
    var showFirstLaunchPermissions by remember { mutableStateOf(false) }

    // Mandatory ACCESS_FINE_LOCATION gate for authenticated sessions
    var hasFineLocation by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val firstLaunchPermissionsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val fineGranted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        hasFineLocation = fineGranted
        if (fineGranted && uiState.isAuthenticated && !uiState.isAppLocked) {
            viewModel.syncPreciseGpsAutomatically("FirstLaunchPermissionGranted")
        }
    }

    LaunchedEffect(uiState.isBootstrapped) {
        if (uiState.isBootstrapped) {
            val alreadyPrompted = appPrefs.getBoolean("permissions_requested_once", false)
            if (!alreadyPrompted) {
                val missingAny = listOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.CAMERA,
                    Manifest.permission.RECORD_AUDIO
                ).any { perm ->
                    ContextCompat.checkSelfPermission(context, perm) != PackageManager.PERMISSION_GRANTED
                }
                if (missingAny) {
                    showFirstLaunchPermissions = true
                } else {
                    appPrefs.edit().putBoolean("permissions_requested_once", true).apply()
                }
            }
        }
    }

    val fineLocationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasFineLocation = granted
        if (granted && !uiState.isAppLocked) {
            viewModel.syncPreciseGpsAutomatically("PermissionGranted")
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val nowGranted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                hasFineLocation = nowGranted
                if (nowGranted && uiState.isAuthenticated && !uiState.isAppLocked) {
                    viewModel.syncPreciseGpsAutomatically("Resume")
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(uiState.isAuthenticated, uiState.isAppLocked) {
        if (uiState.isAuthenticated && !uiState.isAppLocked) {
            if (!hasFineLocation) {
                runCatching { fineLocationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }
            } else {
                viewModel.syncPreciseGpsAutomatically("Login")
            }
        }
    }

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearToast()
    }

    // Launch Razorpay Checkout safely whenever backend order creation completes
    val checkoutThemeColor = MaterialTheme.colorScheme.primary
    LaunchedEffect(uiState.razorpayState) {
        val ready = uiState.razorpayState as? RazorpayUiState.ReadyToLaunch ?: return@LaunchedEffect
        viewModel.markRazorpayCheckoutLaunched()
        val activity = RazorpayCheckoutLauncher.findActivity(context)
        if (activity == null) {
            viewModel.onRazorpayLaunchError("Unable to access payment screen: Activity context is null.")
        } else {
            try {
                val result = RazorpayCheckoutLauncher.openCheckout(
                    activity = activity,
                    payload = ready.payload,
                    themeColor = checkoutThemeColor
                )
                result.onFailure { err ->
                    viewModel.onRazorpayLaunchError(
                        err.message?.takeIf { it.isNotBlank() } ?: err::class.java.simpleName
                    )
                }
            } catch (e: Exception) {
                viewModel.onRazorpayLaunchError(
                    e.message?.takeIf { it.isNotBlank() } ?: e::class.java.simpleName
                )
            }
        }
    }

    ClayCanvasBackdrop {
        when {
            !uiState.isBootstrapped -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MagicLockLogoTile(size = 104.dp)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = s.appName,
                        style = MaterialTheme.typography.headlineLarge,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    CircularProgressIndicator(color = BrandBrightTeal, strokeWidth = 3.dp)
                }
            }

            uiState.isGuestMode -> {
                GuestHomeScreen(
                    uiState = uiState,
                    onBackToLogin = { viewModel.exitGuestMode() },
                    onSubmitGuestWarranty = { req, done -> viewModel.submitGuestWarranty(req, done) },
                    onPayGuestRenewal = { req -> viewModel.startGuestInsuranceRenewalPayment(req) },
                    onSendAiMessage = { q, viaVoice -> viewModel.sendAiMessage(q, viaVoice) },
                    onConsumeAutoSpeak = { viewModel.consumeAutoSpeak(it) },
                    onSelectLanguage = { viewModel.selectAiLanguage(it) },
                    onToast = { viewModel.showToast(it) }
                )
            }

            uiState.isAppLocked && !uiState.forcePasswordLogin && (uiState.isAuthenticated || uiState.session.hasQuickAuthCredentials) -> {
                AppLockScreen(
                    userName = (uiState.user ?: uiState.session.quickAuthUser)?.fullName.orEmpty(),
                    isBiometricEnabled = uiState.session.isBiometricEnabled,
                    isPasscodeEnabled = uiState.session.isPasscodeEnabled,
                    onVerifyPasscode = { pin -> viewModel.verifyPasscode(pin) },
                    onBiometricUnlocked = { viewModel.unlockApp() },
                    onFallbackPasswordLogin = { viewModel.bypassLockToPasswordLogin() }
                )
            }

            !uiState.isAuthenticated || uiState.forcePasswordLogin -> {
                AuthScreen(
                    isLoading = uiState.isLoading,
                    errorMessage = uiState.authError,
                    isDarkMode = uiState.isDarkMode,
                    onToggleDarkMode = { viewModel.toggleDarkMode(it) },
                    isBiometricEnabled = uiState.session.isBiometricEnabled,
                    isPasscodeEnabled = uiState.session.isPasscodeEnabled,
                    hasActiveSessionForQuickUnlock = (uiState.isAuthenticated || uiState.session.hasQuickAuthCredentials) && uiState.session.hasAppLockConfigured,
                    onBiometricUnlocked = { viewModel.handleBiometricUnlockedFromLogin() },
                    onOpenPasscodeLogin = { viewModel.returnToAppLock() },
                    onVerifyPasscode = { pin -> viewModel.verifyPasscode(pin) },
                    onToast = { viewModel.showToast(it) },
                    onLogin = { email, pass -> viewModel.login(email, pass) },
                    onForgotPassword = { email, cb -> viewModel.forgotPassword(email, cb) },
                    onResetPassword = { email, otp, newPass, confirmPass, cb ->
                        viewModel.resetPassword(email, otp, newPass, confirmPass, cb)
                    },
                    onEnterGuestMode = { viewModel.enterGuestMode() }
                )
            }

            !hasFineLocation -> {
                MandatoryLocationGate(
                    onGrantClick = {
                        runCatching { fineLocationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }
                    },
                    onOpenSettingsClick = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        runCatching { context.startActivity(intent) }
                    }
                )
            }

            else -> {
                val statusPad = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                val isTelecaller = uiState.isTelecaller
                val isDistributor = uiState.isDistributorOrAdmin
                val isFullScreenOverlay = showAlerts || showDownloads || showNewOrderScreen || showEditProfileScreen || showB2bLeadsOverlay || showAddDealerScreen || activeLeadDetailId != null

                // Return smoothly to the primary tab on system Back from secondary tabs
                BackHandler(
                    enabled = !isFullScreenOverlay && !showAskSurakshaPopup && !showQuickActions && !showRenewSheet && (
                        (isTelecaller && telecallerTab != TelecallerTab.B2B_LEADS) ||
                            (!isTelecaller && dealerTab != DealerTab.HOME)
                        )
                ) {
                    if (isTelecaller) {
                        telecallerTab = TelecallerTab.B2B_LEADS
                    } else {
                        dealerTab = DealerTab.HOME
                    }
                }

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = statusPad)
                ) {
                    val useNavRail = maxWidth >= 840.dp

                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useNavRail && !isFullScreenOverlay) {
                            if (isTelecaller) {
                                TelecallerNavigationRail(
                                    activeTab = telecallerTab,
                                    isSurakshaOpen = showAskSurakshaPopup,
                                    onSelect = { telecallerTab = it },
                                    onSurakshaClick = { showAskSurakshaPopup = true }
                                )
                            } else {
                                DealerNavigationRail(
                                    activeTab = dealerTab,
                                    isDistributor = isDistributor,
                                    isSurakshaOpen = showAskSurakshaPopup,
                                    onSelect = { dealerTab = it },
                                    onSurakshaClick = { showAskSurakshaPopup = true },
                                    onPlusClick = { showQuickActions = true }
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            val activeUser = uiState.user
                            when {
                                activeLeadDetailId != null -> {
                                    val targetId = activeLeadDetailId ?: 0
                                    LeadDetailScreen(
                                        b2bLead = uiState.b2bLeads.firstOrNull { it.id == targetId },
                                        crmLead = uiState.leads.firstOrNull { it.id == targetId },
                                        isSaving = uiState.isLoading,
                                        onBack = { activeLeadDetailId = null },
                                        onLogInteraction = { id, type -> viewModel.logLeadInteraction(id, type) },
                                        onSave = { id, st, prio, nextFollowup, dealAmt, notes, done ->
                                            viewModel.updateLeadDetails(
                                                leadId = id,
                                                status = st,
                                                nextFollowupAt = nextFollowup,
                                                notes = notes,
                                                dealAmount = dealAmt,
                                                priority = prio,
                                                onDone = done
                                            )
                                        }
                                    )
                                }
                                showEditProfileScreen && activeUser != null -> {
                                    EditProfileScreen(
                                        user = activeUser,
                                        currentAvatarUri = uiState.session.avatarUri,
                                        isLoading = uiState.isLoading,
                                        onBack = { showEditProfileScreen = false },
                                        onSave = { n, e, p, dob, bg, addr, st, uri ->
                                            viewModel.updateProfileFull(n, e, p, dob, bg, addr, st, uri) {
                                                showEditProfileScreen = false
                                            }
                                        }
                                    )
                                }
                                showAddDealerScreen -> {
                                    AddDealerScreen(
                                        distributorState = uiState.user?.state.orEmpty(),
                                        isLoading = uiState.isLoading,
                                        onBack = { showAddDealerScreen = false },
                                        onCreateDealer = { fullName, aadhaar, email, phone, password, pin, district, state, onSuccess, onError ->
                                            viewModel.createDealer(
                                                fullName = fullName,
                                                aadhaarNumber = aadhaar,
                                                email = email,
                                                phone = phone,
                                                password = password,
                                                pincode = pin,
                                                district = district,
                                                state = state,
                                                onDone = onSuccess,
                                                onError = onError
                                            )
                                        }
                                    )
                                }
                                showNewOrderScreen -> {
                                    NewOrderScreen(
                                        products = uiState.products,
                                        defaultState = uiState.user?.state ?: "Maharashtra",
                                        baseUrl = uiState.session.baseUrl,
                                        authToken = uiState.session.token,
                                        isLoading = uiState.isLoading,
                                        isSendingEmailPdf = uiState.isSendingEmailPdf,
                                        submitError = uiState.orderSubmitError,
                                        onClearError = { viewModel.clearOrderSubmitError() },
                                        onClose = {
                                            viewModel.clearOrderSubmitError()
                                            showNewOrderScreen = false
                                        },
                                        onRefreshProducts = { viewModel.refreshProductsOnly() },
                                        onToast = { viewModel.showToast(it) },
                                        onSendEmailPdf = { oid, ordNum, polNum, email, pdfUrl, pdfToken ->
                                            viewModel.sendOrderPdfByEmail(
                                                orderId = oid,
                                                orderNumber = ordNum,
                                                policyNumber = polNum,
                                                customerEmail = email,
                                                pdfUrl = pdfUrl,
                                                pdfToken = pdfToken,
                                                documentType = "invoice_and_insurance"
                                            )
                                        },
                                        onCreateMultiOrder = { items, totalAmt, name, phone, email, addr, city, pin, state, aadhaar, mode, status, ref, serial, notes, done ->
                                            viewModel.submitMultiProductOrder(
                                                items, totalAmt, name, phone, email, addr, city, pin, state, aadhaar,
                                                mode, status, ref, serial, notes, done
                                            )
                                        }
                                    )
                                }
                                showDownloads -> {
                                    DownloadsCenterScreen(
                                        downloads = uiState.downloads,
                                        isLoading = uiState.isLoadingDownloads,
                                        authToken = uiState.session.token,
                                        onRefresh = { viewModel.loadDownloads() },
                                        onToast = { viewModel.showToast(it) },
                                        onBack = { showDownloads = false }
                                    )
                                }
                                showB2bLeadsOverlay -> {
                                    B2bLeadsScreen(
                                        uiState = uiState,
                                        onOpenAlerts = { showAlerts = true },
                                        onRefresh = { viewModel.refreshB2bLeads() },
                                        onOpenLeadDetail = { leadId -> activeLeadDetailId = leadId },
                                        onLogInteraction = { id, type -> viewModel.logLeadInteraction(id, type) },
                                        onBack = { showB2bLeadsOverlay = false }
                                    )
                                }
                                showAlerts -> {
                                    AlertsCenterScreen(
                                        broadcasts = uiState.broadcasts,
                                        onMarkRead = { viewModel.markBroadcastRead(it) },
                                        onBack = { showAlerts = false }
                                    )
                                }
                                isTelecaller -> {
                                    when (telecallerTab) {
                                        TelecallerTab.B2B_LEADS -> B2bLeadsScreen(
                                            uiState = uiState,
                                            onOpenAlerts = { showAlerts = true },
                                            onRefresh = { viewModel.refreshB2bLeads() },
                                            onOpenLeadDetail = { leadId -> activeLeadDetailId = leadId },
                                            onLogInteraction = { id, type -> viewModel.logLeadInteraction(id, type) }
                                        )
                                        TelecallerTab.LEADS -> TelecallerCrmScreen(
                                            uiState = uiState,
                                            followUpsOnly = false,
                                            onOpenAlerts = { showAlerts = true },
                                            onRefreshLeads = { viewModel.refreshLeads() },
                                            onOpenLeadDetail = { leadId -> activeLeadDetailId = leadId },
                                            onLogInteraction = { id, type -> viewModel.logLeadInteraction(id, type) }
                                        )
                                        TelecallerTab.FOLLOWUPS -> TelecallerCrmScreen(
                                            uiState = uiState,
                                            followUpsOnly = true,
                                            onOpenAlerts = { showAlerts = true },
                                            onRefreshLeads = { viewModel.refreshLeads() },
                                            onOpenLeadDetail = { leadId -> activeLeadDetailId = leadId },
                                            onLogInteraction = { id, type -> viewModel.logLeadInteraction(id, type) }
                                        )
                                        TelecallerTab.PROFILE -> ProfileScreen(
                                            uiState = uiState,
                                            onOpenAlerts = { showAlerts = true },
                                            onOpenDownloads = {
                                                viewModel.loadDownloads()
                                                showDownloads = true
                                            },
                                            onOpenEditProfile = { showEditProfileScreen = true },
                                            onToggleDarkMode = { viewModel.toggleDarkMode(it) },
                                            onSelectAppLanguage = { viewModel.setAppLanguage(it) },
                                            onToggleBiometric = { viewModel.setBiometricEnabled(it) },
                                            onEnablePasscode = { viewModel.enablePasscode(it) },
                                            onDisablePasscode = { viewModel.disablePasscode() },
                                            onUpdateDashboardWidgets = { tc, list -> viewModel.updateDashboardWidgets(tc, list) },
                                            onAvatarPicked = { viewModel.saveAvatarUri(it) },
                                            onChangePassword = { c, n, cf, done ->
                                                viewModel.changePassword(c, n, cf, done)
                                            },
                                            onToast = { viewModel.showToast(it) },
                                            onLockApp = { viewModel.lockApp() },
                                            onLogout = { viewModel.logout() }
                                        )
                                    }
                                }
                                else -> {
                                    when (dealerTab) {
                                        DealerTab.HOME -> DashboardScreen(
                                            uiState = uiState,
                                            onOpenAlerts = { showAlerts = true },
                                            onSelectScope = { viewModel.setScopeFilter(it) },
                                            onRefresh = { viewModel.refreshAllData() },
                                            onNavigateToReports = { filter ->
                                                reportsInitialFilter = filter
                                                dealerTab = DealerTab.REPORTS
                                            },
                                            onOpenB2bLeads = {
                                                viewModel.refreshB2bLeads()
                                                showB2bLeadsOverlay = true
                                            },
                                            onRenewOrder = { order ->
                                                if (!InsuranceEligibilityChecker.evaluate(order).isEligible) {
                                                    viewModel.showAlreadyActiveInsuranceDialog(order)
                                                } else {
                                                    renewTargetOrder = order
                                                    showRenewSheet = true
                                                }
                                            },
                                            onSendEmailPdf = { order, pdfUrl ->
                                                viewModel.sendOrderPdfByEmail(
                                                    orderId = order.id,
                                                    orderNumber = order.orderNumber,
                                                    policyNumber = order.policyNumber,
                                                    customerEmail = order.customerEmail,
                                                    pdfUrl = pdfUrl,
                                                    pdfToken = order.pdfToken,
                                                    documentType = "invoice_and_insurance"
                                                )
                                            },
                                            onToast = { viewModel.showToast(it) }
                                        )
                                        DealerTab.DEALERS -> DealersNetworkScreen(
                                            uiState = uiState,
                                            onOpenAlerts = { showAlerts = true },
                                            onRefresh = { viewModel.refreshAllData() },
                                            onOpenAddDealer = { showAddDealerScreen = true },
                                            onRenewOrder = { order ->
                                                if (!InsuranceEligibilityChecker.evaluate(order).isEligible) {
                                                    viewModel.showAlreadyActiveInsuranceDialog(order)
                                                } else {
                                                    renewTargetOrder = order
                                                    showRenewSheet = true
                                                }
                                            },
                                            onSendEmailPdf = { order, pdfUrl ->
                                                viewModel.sendOrderPdfByEmail(
                                                    orderId = order.id,
                                                    orderNumber = order.orderNumber,
                                                    policyNumber = order.policyNumber,
                                                    customerEmail = order.customerEmail,
                                                    pdfUrl = pdfUrl,
                                                    pdfToken = order.pdfToken,
                                                    documentType = "invoice_and_insurance"
                                                )
                                            },
                                            onToast = { viewModel.showToast(it) }
                                        )
                                        DealerTab.REPORTS -> ReportsScreen(
                                            uiState = uiState,
                                            initialFilter = reportsInitialFilter,
                                            onOpenAlerts = { showAlerts = true },
                                            onRenewOrder = { order ->
                                                if (!InsuranceEligibilityChecker.evaluate(order).isEligible) {
                                                    viewModel.showAlreadyActiveInsuranceDialog(order)
                                                } else {
                                                    renewTargetOrder = order
                                                    showRenewSheet = true
                                                }
                                            },
                                            onToast = { viewModel.showToast(it) }
                                        )
                                        DealerTab.PROFILE -> ProfileScreen(
                                            uiState = uiState,
                                            onOpenAlerts = { showAlerts = true },
                                            onOpenDownloads = {
                                                viewModel.loadDownloads()
                                                showDownloads = true
                                            },
                                            onOpenEditProfile = { showEditProfileScreen = true },
                                            onToggleDarkMode = { viewModel.toggleDarkMode(it) },
                                            onSelectAppLanguage = { viewModel.setAppLanguage(it) },
                                            onToggleBiometric = { viewModel.setBiometricEnabled(it) },
                                            onEnablePasscode = { viewModel.enablePasscode(it) },
                                            onDisablePasscode = { viewModel.disablePasscode() },
                                            onUpdateDashboardWidgets = { tc, list -> viewModel.updateDashboardWidgets(tc, list) },
                                            onAvatarPicked = { viewModel.saveAvatarUri(it) },
                                            onChangePassword = { c, n, cf, done ->
                                                viewModel.changePassword(c, n, cf, done)
                                            },
                                            onToast = { viewModel.showToast(it) },
                                            onLockApp = { viewModel.lockApp() },
                                            onLogout = { viewModel.logout() }
                                        )
                                    }
                                }
                            }

                            // Floating Peeled-Glass Pill Bar + Sliding Active Indicator + Dual Side FABs
                            if (!useNavRail && !isFullScreenOverlay) {
                                if (isTelecaller) {
                                    val activeIndex = when (telecallerTab) {
                                        TelecallerTab.B2B_LEADS -> 0
                                        TelecallerTab.LEADS -> 1
                                        TelecallerTab.FOLLOWUPS -> 2
                                        TelecallerTab.PROFILE -> 3
                                    }
                                    FloatingPillWithDualFabs(
                                        activeTabIndex = activeIndex,
                                        tabCount = 4,
                                        isSurakshaSelected = showAskSurakshaPopup,
                                        showPlusFab = false,
                                        onSurakshaClick = { showAskSurakshaPopup = true },
                                        onPlusClick = {},
                                        modifier = Modifier.align(Alignment.BottomCenter)
                                    ) {
                                        ClayNavItem(
                                            label = s.navMyB2bLeads,
                                            icon = Icons.Rounded.WorkOutline,
                                            selected = telecallerTab == TelecallerTab.B2B_LEADS,
                                            tag = "nav_b2b_leads",
                                            onClick = { telecallerTab = TelecallerTab.B2B_LEADS },
                                            modifier = Modifier.weight(1f)
                                        )
                                        ClayNavItem(
                                            label = s.navLeads,
                                            icon = Icons.Rounded.Groups,
                                            selected = telecallerTab == TelecallerTab.LEADS,
                                            tag = "nav_leads",
                                            onClick = { telecallerTab = TelecallerTab.LEADS },
                                            modifier = Modifier.weight(1f)
                                        )
                                        ClayNavItem(
                                            label = s.navFollowUps,
                                            icon = Icons.Rounded.Schedule,
                                            selected = telecallerTab == TelecallerTab.FOLLOWUPS,
                                            tag = "nav_followups",
                                            onClick = { telecallerTab = TelecallerTab.FOLLOWUPS },
                                            modifier = Modifier.weight(1f)
                                        )
                                        ClayNavItem(
                                            label = s.navProfile,
                                            icon = Icons.Rounded.Person,
                                            selected = telecallerTab == TelecallerTab.PROFILE,
                                            tag = "nav_profile",
                                            onClick = { telecallerTab = TelecallerTab.PROFILE },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                } else {
                                    val visibleTabs = if (isDistributor) {
                                        listOf(DealerTab.HOME, DealerTab.DEALERS, DealerTab.REPORTS, DealerTab.PROFILE)
                                    } else {
                                        listOf(DealerTab.HOME, DealerTab.REPORTS, DealerTab.PROFILE)
                                    }
                                    val effectiveTab = if (!isDistributor && dealerTab == DealerTab.DEALERS) DealerTab.HOME else dealerTab
                                    val activeIndex = visibleTabs.indexOf(effectiveTab).coerceAtLeast(0)
                                    FloatingPillWithDualFabs(
                                        activeTabIndex = activeIndex,
                                        tabCount = visibleTabs.size,
                                        isSurakshaSelected = showAskSurakshaPopup,
                                        onSurakshaClick = { showAskSurakshaPopup = true },
                                        onPlusClick = { showQuickActions = true },
                                        modifier = Modifier.align(Alignment.BottomCenter)
                                    ) {
                                        ClayNavItem(
                                            label = s.navHome,
                                            icon = Icons.Rounded.Home,
                                            selected = effectiveTab == DealerTab.HOME,
                                            tag = "nav_home",
                                            onClick = { dealerTab = DealerTab.HOME },
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (isDistributor) {
                                            ClayNavItem(
                                                label = s.navDealers,
                                                icon = Icons.Rounded.Storefront,
                                                selected = effectiveTab == DealerTab.DEALERS,
                                                tag = "nav_dealers",
                                                onClick = { dealerTab = DealerTab.DEALERS },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        ClayNavItem(
                                            label = s.navReports,
                                            icon = Icons.Rounded.Assessment,
                                            selected = effectiveTab == DealerTab.REPORTS,
                                            tag = "nav_reports",
                                            onClick = {
                                                reportsInitialFilter = "All"
                                                dealerTab = DealerTab.REPORTS
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                        ClayNavItem(
                                            label = s.navProfile,
                                            icon = Icons.Rounded.Person,
                                            selected = effectiveTab == DealerTab.PROFILE,
                                            tag = "nav_profile",
                                            onClick = { dealerTab = DealerTab.PROFILE },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Compulsory Strictly One-Time First-Login Social Gate (keyed per user.id)
                val gateUser = uiState.user
                if (uiState.showSocialGate && gateUser != null) {
                    SocialOnboardingGateDialog(
                        userName = gateUser.fullName,
                        igDone = uiState.igStepDone,
                        ytDone = uiState.ytStepDone,
                        onIgConfirmed = { viewModel.markInstagramDone() },
                        onYtConfirmed = { viewModel.markYouTubeDone() }
                    )
                }

                // Quick Action Menu (New Order, Renew Insurance + Add Dealer for Distributors — never shown for Telecallers)
                if (showQuickActions && !isTelecaller) {
                    QuickActionSheet(
                        isDistributor = uiState.isDistributorOrAdmin,
                        onDismiss = { showQuickActions = false },
                        onSelect = { action ->
                            showQuickActions = false
                            when (action) {
                                QuickAction.NEW_ORDER -> {
                                    viewModel.clearOrderSubmitError()
                                    viewModel.refreshProductsOnly()
                                    showNewOrderScreen = true
                                }
                                QuickAction.RENEW_INSURANCE -> {
                                    renewTargetOrder = uiState.orders.firstOrNull()
                                    showRenewSheet = true
                                }
                                QuickAction.ADD_DEALER -> {
                                    showAddDealerScreen = true
                                }
                            }
                        }
                    )
                }

                // Animated Floating Popup Modal for Ask Suraksha!!! AI
                if (showAskSurakshaPopup) {
                    AskSurakshaPopupDialog(
                        onDismiss = { showAskSurakshaPopup = false }
                    ) {
                        AiAssistantScreen(
                            uiState = uiState,
                            isPopup = true,
                            onClose = { showAskSurakshaPopup = false },
                            onOpenAlerts = {
                                showAskSurakshaPopup = false
                                showAlerts = true
                            },
                            onSendMessage = { q, viaVoice -> viewModel.sendAiMessage(q, viaVoice) },
                            onConsumeAutoSpeak = { viewModel.consumeAutoSpeak(it) },
                            onSelectLanguage = { viewModel.selectAiLanguage(it) },
                            onToast = { viewModel.showToast(it) }
                        )
                    }
                }

                if (showRenewSheet) {
                    RenewPolicySheet(
                        orders = uiState.orders,
                        preselected = renewTargetOrder,
                        isLoading = uiState.isLoading ||
                            uiState.razorpayState is RazorpayUiState.CreatingOrder ||
                            uiState.razorpayState is RazorpayUiState.Verifying,
                        onDismiss = { showRenewSheet = false },
                        onContinueToPay = { order, email ->
                            viewModel.startDealerInsuranceRenewalPayment(order, email)
                        }
                    )
                }
            }
        }

        // Floating Monochrome Peeled-Glass Snackbar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 108.dp, start = 20.dp, end = 20.dp)
        ) { data ->
            Snackbar(
                shape = RoundedCornerShape(18.dp),
                containerColor = if (palette.isDark) Color(0xFF141414) else Color(0xFF111111),
                contentColor = Color.White,
                modifier = Modifier.border(1.dp, palette.accentRing, RoundedCornerShape(18.dp))
            ) {
                Text(
                    text = data.visuals.message,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

        val crashReport = pendingCrash
        if (crashReport != null) {
            CrashDiagnosticDialog(
                report = crashReport,
                onCopy = {
                    runCatching {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("Magic Lock Crash Log", crashReport.formatForCopy()))
                        viewModel.showToast(s.copied)
                    }
                },
                onDismiss = {
                    CrashLogger.clearPendingCrash(context)
                    pendingCrash = null
                }
            )
        }

        // Unified Frosted Razorpay Payment Status / Receipt / Retry Dialog (Guest & Dealer)
        RazorpayPaymentStatusDialog(
            state = uiState.razorpayState,
            baseUrl = uiState.session.baseUrl,
            authToken = uiState.session.token,
            isSendingEmailPdf = uiState.isSendingEmailPdf,
            onRetry = { viewModel.retryRazorpayPayment() },
            onDismiss = { viewModel.dismissRazorpayDialog() },
            onSuccessDismissed = { receipt ->
                if (receipt.origin == RazorpayFlowOrigin.DEALER) {
                    showRenewSheet = false
                }
                viewModel.dismissRazorpayDialog()
            },
            onSendEmailPdf = { oid, polNum, email, pdfUrl, pdfToken ->
                viewModel.sendOrderPdfByEmail(
                    orderId = oid,
                    policyNumber = polNum,
                    customerEmail = email,
                    pdfUrl = pdfUrl,
                    pdfToken = pdfToken,
                    documentType = "insurance_renewal"
                )
            },
            onToast = { viewModel.showToast(it) }
        )

        // First-launch Runtime Permissions Rationale Dialog (shown once after bootstrap)
        if (showFirstLaunchPermissions && pendingCrash == null) {
            FirstLaunchPermissionsDialog(
                onAllowClick = {
                    appPrefs.edit().putBoolean("permissions_requested_once", true).apply()
                    showFirstLaunchPermissions = false
                    runCatching {
                        firstLaunchPermissionsLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.CAMERA,
                                Manifest.permission.RECORD_AUDIO
                            )
                        )
                    }
                },
                onNotNowClick = {
                    appPrefs.edit().putBoolean("permissions_requested_once", true).apply()
                    showFirstLaunchPermissions = false
                }
            )
        }
    }
}

@Composable
private fun CrashDiagnosticDialog(
    report: SavedCrashReport,
    onCopy: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = ClayTheme.colors
    FrostedModalDialog(
        onDismissRequest = onDismiss,
        maxWidth = 480.dp,
        testTag = "crash_diagnostic_dialog"
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AccentGradientIconBadge(icon = Icons.Rounded.BugReport, size = 40.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Previous Crash Detected",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.inkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    if (report.timestamp.isNotBlank()) {
                        Text(
                            text = report.timestamp,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.inkSecondary
                        )
                    }
                }
            }

            Text(
                text = report.exceptionType,
                style = MaterialTheme.typography.labelLarge,
                color = palette.errorText,
                fontWeight = FontWeight.Bold
            )

            if (report.topLocation.isNotBlank()) {
                Text(
                    text = "At: ${report.topLocation}",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.accentPrimary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (report.message.isNotBlank()) {
                Text(
                    text = report.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.inkPrimary
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 180.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(palette.inputSurface)
                    .border(1.dp, palette.rimBorder, RoundedCornerShape(14.dp))
                    .verticalScroll(rememberScrollState())
                    .padding(10.dp)
            ) {
                Text(
                    text = report.stackTrace.ifBlank { "No stack trace captured." },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp
                    ),
                    color = palette.inkSecondary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ClaySecondaryButton(
                    text = "Copy Log",
                    icon = Icons.Rounded.ContentCopy,
                    onClick = onCopy,
                    modifier = Modifier.weight(1f),
                    testTag = "crash_copy_button"
                )
                ClayPrimaryButton(
                    text = "Dismiss",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    testTag = "crash_dismiss_button"
                )
            }
        }
    }
}

/**
 * Floating Bottom Dock with:
 * - Left Floating Orb: Ask Suraksha!!! AI with Dark Yellow -> Lime -> Neon ring + floating tooltip popup
 * - Center Floating Pill Bar: Smooth sliding/morphing active pill transition animation
 * - Right Floating Orb: `+` Quick Action Button (Dark Yellow -> Lime -> Neon gradient)
 */
@Composable
private fun FloatingPillWithDualFabs(
    activeTabIndex: Int,
    tabCount: Int,
    isSurakshaSelected: Boolean,
    showPlusFab: Boolean = true,
    onSurakshaClick: () -> Unit,
    onPlusClick: () -> Unit,
    modifier: Modifier = Modifier,
    pillTabs: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
) {
    val palette = ClayTheme.colors
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val aiInteraction = remember { MutableInteractionSource() }
    val aiPressed by aiInteraction.collectIsPressedAsState()
    val aiScale by animateFloatAsState(
        targetValue = if (aiPressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "surakshaOrbScale"
    )

    val plusInteraction = remember { MutableInteractionSource() }
    val plusPressed by plusInteraction.collectIsPressedAsState()
    val plusScale by animateFloatAsState(
        targetValue = if (plusPressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "plusFabScale"
    )

    // Subtle floating bob animation on the "Ask Suraksha!!!" tooltip badge (deferred to draw/layer phase)
    val tipAnim = rememberInfiniteTransition(label = "askSurakshaTooltip")
    val tipBobState = tipAnim.animateFloat(
        initialValue = 0f,
        targetValue = -3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "askSurakshaBob"
    )

    val s = AppLocale.strings
    val accentBrush = Brush.linearGradient(
        0f to BrandDeepTeal,
        0.55f to BrandMutedTeal,
        1f to BrandBrightTeal
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = navPad + 12.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Floating Tooltip / Label Popup above the left AI Orb
            if (!isSurakshaSelected) {
                Box(
                    modifier = Modifier
                        .graphicsLayer { translationY = tipBobState.value.dp.toPx() }
                        .shadow(
                            elevation = 8.dp,
                            shape = ClayPillShape,
                            ambientColor = palette.accentGlow,
                            spotColor = palette.accentGlow
                        )
                        .clip(ClayPillShape)
                        .background(BrandDeepTeal)
                        .clickable(onClick = onSurakshaClick)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("ask_suraksha_tooltip")
                ) {
                    Text(
                        text = s.askSurakshaTitle,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Left Floating Ask Suraksha!!! AI Orb with Dark Yellow -> Lime -> Neon ring
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(56.dp)
                        .graphicsLayer {
                            scaleX = aiScale
                            scaleY = aiScale
                        }
                        .shadow(
                            elevation = 16.dp,
                            shape = CircleShape,
                            ambientColor = palette.accentGlow,
                            spotColor = palette.accentGlow,
                            clip = false
                        )
                        .clip(CircleShape)
                        .background(accentBrush)
                        .padding(2.5.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSurakshaSelected) accentBrush
                            else Brush.linearGradient(listOf(palette.surfaceSheet, palette.surfaceSheet))
                        )
                        .clickable(
                            interactionSource = aiInteraction,
                            indication = null,
                            onClick = onSurakshaClick
                        )
                        .testTag("left_suraksha_fab"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = s.askSurakshaTitle,
                        tint = if (isSurakshaSelected) Color.White else palette.accentPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Center Floating Peeled-Glass Pill Bar with Sliding/Morphing Active Indicator
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(1f)
                        .shadow(
                            elevation = 18.dp,
                            shape = ClayPillShape,
                            ambientColor = palette.shadowAmbient,
                            spotColor = palette.shadowSpot,
                            clip = false
                        )
                        .clip(ClayPillShape)
                        .background(palette.dockSurface)
                        .border(width = 1.dp, color = palette.rimBorder, shape = ClayPillShape)
                        .drawBehind {
                            drawLine(
                                color = palette.innerTopHighlight,
                                start = Offset(28f, 1.2f),
                                end = Offset(size.width - 28f, 1.2f),
                                strokeWidth = 1.2f
                            )
                        }
                        .padding(horizontal = 6.dp, vertical = 6.dp)
                ) {
                    val slotWidth = (maxWidth / tabCount.coerceAtLeast(1))
                    val targetOffset = if (activeTabIndex >= 0) slotWidth * activeTabIndex else 0.dp
                    val indicatorOffset by animateDpAsState(
                        targetValue = targetOffset,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "navPillSlide"
                    )
                    val indicatorAlpha by animateFloatAsState(
                        targetValue = if (activeTabIndex >= 0) 1f else 0f,
                        animationSpec = tween(durationMillis = 200),
                        label = "navPillAlpha"
                    )

                    if (indicatorAlpha > 0.01f) {
                        Box(
                            modifier = Modifier
                                .offset(x = indicatorOffset)
                                .width(slotWidth)
                                .height(48.dp)
                                .graphicsLayer { alpha = indicatorAlpha }
                                .shadow(
                                    elevation = 8.dp,
                                    shape = ClayPillShape,
                                    ambientColor = palette.accentGlow,
                                    spotColor = palette.accentGlow
                                )
                                .clip(ClayPillShape)
                                .background(accentBrush)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        content = pillTabs
                    )
                }

                // Right Floating Button: + Quick Actions (hidden for Telecaller role; unchanged for Dealers/Distributors)
                if (showPlusFab) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(56.dp)
                            .graphicsLayer {
                                scaleX = plusScale
                                scaleY = plusScale
                            }
                            .shadow(
                                elevation = 16.dp,
                                shape = CircleShape,
                                ambientColor = palette.accentGlow,
                                spotColor = palette.accentGlow,
                                clip = false
                            )
                            .clip(CircleShape)
                            .background(accentBrush)
                            .border(width = 1.dp, color = Color.White.copy(alpha = 0.28f), shape = CircleShape)
                            .clickable(
                                interactionSource = plusInteraction,
                                indication = null,
                                onClick = onPlusClick
                            )
                            .testTag("right_plus_fab"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Quick actions menu",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MandatoryLocationGate(
    onGrantClick: () -> Unit,
    onOpenSettingsClick: () -> Unit
) {
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvas)
            .padding(horizontal = 20.dp, vertical = 24.dp)
            .padding(bottom = navPad),
        contentAlignment = Alignment.Center
    ) {
        ClayCard(
            shape = ClayHeroShape,
            contentPadding = PaddingValues(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                MagicLockLogoTile(size = 64.dp)
                AccentGradientIconBadge(
                    icon = Icons.Rounded.LocationOn,
                    size = 56.dp
                )
                Text(
                    text = s.locationRequiredTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.inkPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = s.locationRequiredBody,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                ClayPrimaryButton(
                    text = s.allowPreciseLocation,
                    onClick = onGrantClick,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "grant_location_gate_button"
                )
                ClaySecondaryButton(
                    text = s.openAppSettings,
                    icon = Icons.Rounded.Settings,
                    onClick = onOpenSettingsClick,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "open_settings_gate_button"
                )
            }
        }
    }
}

@Composable
private fun ClayNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = ClayTheme.colors
    val tint by animateColorAsState(
        targetValue = if (selected) Color.White else palette.inkSecondary,
        animationSpec = tween(durationMillis = 220),
        label = "navItemTint"
    )
    val itemScale by animateFloatAsState(
        targetValue = if (selected) 1.05f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "navItemScale"
    )
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .clip(ClayPillShape)
            .clickable(onClick = onClick)
            .graphicsLayer {
                scaleX = itemScale
                scaleY = itemScale
            }
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = tint,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun AskSurakshaPopupDialog(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    val palette = ClayTheme.colors
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }

    val scale by animateFloatAsState(
        targetValue = if (entered) 1f else 0.88f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "askSurakshaPopupScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (entered) 1f else 0f,
        animationSpec = tween(durationMillis = 200),
        label = "askSurakshaPopupAlpha"
    )

    val isDark = palette.isDark
    val surfaceColor = FrostedModalDefaults.surfaceColor(isDark)
    val sheenBrush = remember(isDark, palette.cornerGlint, palette.accentSoftBg) {
        FrostedModalDefaults.sheenBrush(isDark, palette.cornerGlint, palette.accentSoftBg)
    }
    val borderBrush = remember(isDark, palette.accentRing, palette.frameBorder) {
        FrostedModalDefaults.borderBrush(isDark, palette.accentRing, palette.frameBorder, useAccentBorder = true)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        ApplyDialogBlurEffect()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FrostedModalDefaults.ScrimColor)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .padding(horizontal = 14.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .fillMaxHeight(0.86f)
                    .graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                        this.alpha = alpha
                    }
                    .shadow(
                        elevation = 24.dp,
                        shape = FrostedModalDefaults.DialogShape,
                        ambientColor = Color.Black.copy(alpha = if (isDark) 0.72f else 0.24f),
                        spotColor = Color.Black.copy(alpha = if (isDark) 0.72f else 0.24f)
                    )
                    .clip(FrostedModalDefaults.DialogShape)
                    .background(surfaceColor)
                    .background(sheenBrush)
                    .border(
                        width = 1.25.dp,
                        brush = borderBrush,
                        shape = FrostedModalDefaults.DialogShape
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {}
                    )
                    .testTag("ask_suraksha_popup_dialog")
            ) {
                CompositionLocalProvider(LocalContentColor provides palette.inkPrimary) {
                    content()
                }
            }
        }
    }
}

@Composable
private fun DealerNavigationRail(
    activeTab: DealerTab,
    isDistributor: Boolean,
    isSurakshaOpen: Boolean,
    onSelect: (DealerTab) -> Unit,
    onSurakshaClick: () -> Unit,
    onPlusClick: () -> Unit
) {
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    NavigationRail(
        containerColor = palette.surfaceSheet,
        header = {
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(BrandDeepTeal, BrandMutedTeal, BrandBrightTeal)))
                    .clickable(onClick = onPlusClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, contentDescription = s.quickActionsTitle, tint = Color.White)
            }
        }
    ) {
        val colors = NavigationRailItemDefaults.colors(
            selectedIconColor = Color.White,
            selectedTextColor = palette.accentPrimary,
            indicatorColor = BrandDeepTeal,
            unselectedIconColor = palette.inkSecondary,
            unselectedTextColor = palette.inkSecondary
        )
        NavigationRailItem(selected = activeTab == DealerTab.HOME, onClick = { onSelect(DealerTab.HOME) }, icon = { Icon(Icons.Rounded.Home, s.navHome) }, label = { Text(s.navHome) }, colors = colors)
        if (isDistributor) {
            NavigationRailItem(selected = activeTab == DealerTab.DEALERS, onClick = { onSelect(DealerTab.DEALERS) }, icon = { Icon(Icons.Rounded.Storefront, s.navDealers) }, label = { Text(s.navDealers) }, colors = colors)
        }
        NavigationRailItem(selected = activeTab == DealerTab.REPORTS, onClick = { onSelect(DealerTab.REPORTS) }, icon = { Icon(Icons.Rounded.Assessment, s.navReports) }, label = { Text(s.navReports) }, colors = colors)
        NavigationRailItem(selected = isSurakshaOpen, onClick = onSurakshaClick, icon = { Icon(Icons.Rounded.AutoAwesome, s.askSurakshaTitle) }, label = { Text(s.askSurakshaTitle) }, colors = colors)
        NavigationRailItem(selected = activeTab == DealerTab.PROFILE, onClick = { onSelect(DealerTab.PROFILE) }, icon = { Icon(Icons.Rounded.Person, s.navProfile) }, label = { Text(s.navProfile) }, colors = colors)
    }
}

@Composable
private fun TelecallerNavigationRail(
    activeTab: TelecallerTab,
    isSurakshaOpen: Boolean,
    onSelect: (TelecallerTab) -> Unit,
    onSurakshaClick: () -> Unit
) {
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    NavigationRail(
        containerColor = palette.surfaceSheet
    ) {
        val colors = NavigationRailItemDefaults.colors(
            selectedIconColor = Color.White,
            selectedTextColor = palette.accentPrimary,
            indicatorColor = BrandDeepTeal,
            unselectedIconColor = palette.inkSecondary,
            unselectedTextColor = palette.inkSecondary
        )
        NavigationRailItem(selected = activeTab == TelecallerTab.B2B_LEADS, onClick = { onSelect(TelecallerTab.B2B_LEADS) }, icon = { Icon(Icons.Rounded.WorkOutline, s.navMyB2bLeads) }, label = { Text(s.navMyB2bLeads) }, colors = colors)
        NavigationRailItem(selected = activeTab == TelecallerTab.LEADS, onClick = { onSelect(TelecallerTab.LEADS) }, icon = { Icon(Icons.Rounded.Groups, s.navLeads) }, label = { Text(s.navLeads) }, colors = colors)
        NavigationRailItem(selected = activeTab == TelecallerTab.FOLLOWUPS, onClick = { onSelect(TelecallerTab.FOLLOWUPS) }, icon = { Icon(Icons.Rounded.Schedule, s.navFollowUps) }, label = { Text(s.navFollowUps) }, colors = colors)
        NavigationRailItem(selected = isSurakshaOpen, onClick = onSurakshaClick, icon = { Icon(Icons.Rounded.AutoAwesome, s.askSurakshaTitle) }, label = { Text(s.askSurakshaTitle) }, colors = colors)
        NavigationRailItem(selected = activeTab == TelecallerTab.PROFILE, onClick = { onSelect(TelecallerTab.PROFILE) }, icon = { Icon(Icons.Rounded.Person, s.navProfile) }, label = { Text(s.navProfile) }, colors = colors)
    }
}

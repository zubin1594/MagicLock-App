package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import com.example.ui.components.ClayCanvasBackdrop
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayHeroShape
import com.example.ui.components.ClayPillShape
import com.example.ui.components.ClayPrimaryButton
import androidx.compose.material3.LocalContentColor
import com.example.ui.components.ApplyDialogBlurEffect
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.FrostedModalDefaults
import com.example.ui.components.MagicLockLogoTile
import com.example.ui.i18n.AppLocale
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.i18n.appStringsFor
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AlertsCenterScreen
import com.example.ui.screens.AppLockScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DownloadsCenterScreen
import com.example.ui.screens.EditProfileScreen
import com.example.ui.screens.GuestHomeScreen
import com.example.ui.screens.NewOrderScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuickAction
import com.example.ui.screens.QuickActionSheet
import com.example.ui.screens.RenewPolicySheet
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.SocialOnboardingGateDialog
import com.example.ui.screens.TelecallerCrmScreen
import com.example.ui.state.MainViewModel
import com.example.ui.theme.BrandBrightTeal
import com.example.ui.theme.BrandDeepTeal
import com.example.ui.theme.BrandMutedTeal
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.MagicLockTheme

private enum class DealerTab { HOME, REPORTS, PROFILE }
private enum class TelecallerTab { LEADS, FOLLOWUPS, PROFILE }

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MagicLockAppEntry()
        }
    }
}

@Composable
private fun MagicLockAppEntry(viewModel: MainViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(uiState.session.appLanguage) { appStringsFor(uiState.session.appLanguage) }
    CompositionLocalProvider(LocalAppStrings provides strings) {
        MagicLockTheme(darkTheme = uiState.isDarkMode) {
            MagicLockRootApp(viewModel = viewModel)
        }
    }
}

@Composable
private fun MagicLockRootApp(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = ClayTheme.colors
    val s = AppLocale.strings
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }

    var dealerTab by remember { mutableStateOf(DealerTab.HOME) }
    var reportsInitialFilter by remember { mutableStateOf("All") }
    var telecallerTab by remember { mutableStateOf(TelecallerTab.LEADS) }
    var showAlerts by remember { mutableStateOf(false) }
    var showDownloads by remember { mutableStateOf(false) }
    var showEditProfileScreen by remember { mutableStateOf(false) }
    var showQuickActions by remember { mutableStateOf(false) }
    var showNewOrderScreen by remember { mutableStateOf(false) }
    var showAskSurakshaPopup by remember { mutableStateOf(false) }
    var renewTargetOrder by remember { mutableStateOf<OrderItem?>(null) }
    var showRenewSheet by remember { mutableStateOf(false) }

    // Mandatory ACCESS_FINE_LOCATION gate for authenticated sessions
    var hasFineLocation by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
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
                fineLocationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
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
                        text = "Magic Lock",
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
                    onSubmitGuestRenewal = { req, done -> viewModel.submitGuestInsuranceRenewal(req, done) },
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
                        fineLocationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                    },
                    onOpenSettingsClick = {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        context.startActivity(intent)
                    }
                )
            }

            else -> {
                val statusPad = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                val isTelecaller = uiState.isTelecaller
                val isFullScreenOverlay = showAlerts || showDownloads || showNewOrderScreen || showEditProfileScreen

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
                                    onSurakshaClick = { showAskSurakshaPopup = true },
                                    onPlusClick = { showQuickActions = true }
                                )
                            } else {
                                DealerNavigationRail(
                                    activeTab = dealerTab,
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
                            when {
                                showEditProfileScreen && uiState.user != null -> {
                                    EditProfileScreen(
                                        user = uiState.user!!,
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
                                showAlerts -> {
                                    AlertsCenterScreen(
                                        broadcasts = uiState.broadcasts,
                                        onMarkRead = { viewModel.markBroadcastRead(it) },
                                        onBack = { showAlerts = false }
                                    )
                                }
                                isTelecaller -> {
                                    when (telecallerTab) {
                                        TelecallerTab.LEADS -> TelecallerCrmScreen(
                                            uiState = uiState,
                                            followUpsOnly = false,
                                            onOpenAlerts = { showAlerts = true },
                                            onRefreshLeads = { viewModel.refreshLeads() },
                                            onLogInteraction = { id, type -> viewModel.logLeadInteraction(id, type) },
                                            onUpdateLead = { id, st, next, notes, done ->
                                                viewModel.updateLeadDetails(id, st, next, notes, done)
                                            }
                                        )
                                        TelecallerTab.FOLLOWUPS -> TelecallerCrmScreen(
                                            uiState = uiState,
                                            followUpsOnly = true,
                                            onOpenAlerts = { showAlerts = true },
                                            onRefreshLeads = { viewModel.refreshLeads() },
                                            onLogInteraction = { id, type -> viewModel.logLeadInteraction(id, type) },
                                            onUpdateLead = { id, st, next, notes, done ->
                                                viewModel.updateLeadDetails(id, st, next, notes, done)
                                            }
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
                                            onRenewOrder = { order ->
                                                renewTargetOrder = order
                                                showRenewSheet = true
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
                                                renewTargetOrder = order
                                                showRenewSheet = true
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
                                        TelecallerTab.LEADS -> 0
                                        TelecallerTab.FOLLOWUPS -> 1
                                        TelecallerTab.PROFILE -> 2
                                    }
                                    FloatingPillWithDualFabs(
                                        activeTabIndex = activeIndex,
                                        tabCount = 3,
                                        isSurakshaSelected = showAskSurakshaPopup,
                                        onSurakshaClick = { showAskSurakshaPopup = true },
                                        onPlusClick = { showQuickActions = true },
                                        modifier = Modifier.align(Alignment.BottomCenter)
                                    ) {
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
                                    val activeIndex = when (dealerTab) {
                                        DealerTab.HOME -> 0
                                        DealerTab.REPORTS -> 1
                                        DealerTab.PROFILE -> 2
                                    }
                                    FloatingPillWithDualFabs(
                                        activeTabIndex = activeIndex,
                                        tabCount = 3,
                                        isSurakshaSelected = showAskSurakshaPopup,
                                        onSurakshaClick = { showAskSurakshaPopup = true },
                                        onPlusClick = { showQuickActions = true },
                                        modifier = Modifier.align(Alignment.BottomCenter)
                                    ) {
                                        ClayNavItem(
                                            label = s.navHome,
                                            icon = Icons.Rounded.Home,
                                            selected = dealerTab == DealerTab.HOME,
                                            tag = "nav_home",
                                            onClick = { dealerTab = DealerTab.HOME },
                                            modifier = Modifier.weight(1f)
                                        )
                                        ClayNavItem(
                                            label = s.navReports,
                                            icon = Icons.Rounded.Assessment,
                                            selected = dealerTab == DealerTab.REPORTS,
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
                                            selected = dealerTab == DealerTab.PROFILE,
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
                if (uiState.showSocialGate && uiState.user != null) {
                    SocialOnboardingGateDialog(
                        userName = uiState.user!!.fullName,
                        igDone = uiState.igStepDone,
                        ytDone = uiState.ytStepDone,
                        onIgConfirmed = { viewModel.markInstagramDone() },
                        onYtConfirmed = { viewModel.markYouTubeDone() }
                    )
                }

                // Clean 2-Option Quick Action Menu (ONLY New Order & Renew Insurance)
                if (showQuickActions) {
                    QuickActionSheet(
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
                        baseUrl = uiState.session.baseUrl,
                        authToken = uiState.session.token,
                        isLoading = uiState.isLoading,
                        isSendingEmailPdf = uiState.isSendingEmailPdf,
                        onDismiss = { showRenewSheet = false },
                        onToast = { viewModel.showToast(it) },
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
                        onRenew = { oid, mode, txn, amt, email, done ->
                            viewModel.renewPolicy(oid, mode, txn, amt, email, done)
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

    // Subtle floating bob animation on the "Ask Suraksha!!!" tooltip badge
    val tipAnim = rememberInfiniteTransition(label = "askSurakshaTooltip")
    val tipBobDp by tipAnim.animateFloat(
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
                        .offset(y = tipBobDp.dp)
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

                // Right Floating Button: + Quick Actions (Dark Yellow -> Lime -> Neon gradient)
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

@Composable
private fun MandatoryLocationGate(
    onGrantClick: () -> Unit,
    onOpenSettingsClick: () -> Unit
) {
    val palette = ClayTheme.colors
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
                    text = "Location Access Required",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.inkPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Magic Lock requires Precise Location (ACCESS_FINE_LOCATION) on login to sync field territory check-ins automatically in the background.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.inkSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                ClayPrimaryButton(
                    text = "Allow Precise Location",
                    onClick = onGrantClick,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "grant_location_gate_button"
                )
                ClaySecondaryButton(
                    text = "Open App Settings",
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
                Icon(Icons.Rounded.Add, contentDescription = "Quick actions", tint = Color.White)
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
                Icon(Icons.Rounded.Add, contentDescription = "Quick actions", tint = Color.White)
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
        NavigationRailItem(selected = activeTab == TelecallerTab.LEADS, onClick = { onSelect(TelecallerTab.LEADS) }, icon = { Icon(Icons.Rounded.Groups, s.navLeads) }, label = { Text(s.navLeads) }, colors = colors)
        NavigationRailItem(selected = activeTab == TelecallerTab.FOLLOWUPS, onClick = { onSelect(TelecallerTab.FOLLOWUPS) }, icon = { Icon(Icons.Rounded.Schedule, s.navFollowUps) }, label = { Text(s.navFollowUps) }, colors = colors)
        NavigationRailItem(selected = isSurakshaOpen, onClick = onSurakshaClick, icon = { Icon(Icons.Rounded.AutoAwesome, s.askSurakshaTitle) }, label = { Text(s.askSurakshaTitle) }, colors = colors)
        NavigationRailItem(selected = activeTab == TelecallerTab.PROFILE, onClick = { onSelect(TelecallerTab.PROFILE) }, icon = { Icon(Icons.Rounded.Person, s.navProfile) }, label = { Text(s.navProfile) }, colors = colors)
    }
}

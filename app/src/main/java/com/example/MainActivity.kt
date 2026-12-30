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
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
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
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.MagicLockLogoTile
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
import com.example.ui.theme.AccentCrimson
import com.example.ui.theme.AccentDeepRed
import com.example.ui.theme.AccentOrange
import com.example.ui.theme.ClayTheme
import com.example.ui.theme.MagicLockTheme

private enum class DealerTab { HOME, REPORTS, SURAKSHA, PROFILE }
private enum class TelecallerTab { LEADS, FOLLOWUPS, SURAKSHA, PROFILE }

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
    MagicLockTheme(darkTheme = uiState.isDarkMode) {
        MagicLockRootApp(viewModel = viewModel)
    }
}

@Composable
private fun MagicLockRootApp(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val palette = ClayTheme.colors
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }

    var dealerTab by remember { mutableStateOf(DealerTab.HOME) }
    var telecallerTab by remember { mutableStateOf(TelecallerTab.LEADS) }
    var showAlerts by remember { mutableStateOf(false) }
    var showDownloads by remember { mutableStateOf(false) }
    var showEditProfileScreen by remember { mutableStateOf(false) }
    var showQuickActions by remember { mutableStateOf(false) }
    var showNewOrderScreen by remember { mutableStateOf(false) }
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
                    CircularProgressIndicator(color = AccentOrange, strokeWidth = 3.dp)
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

            !uiState.isAuthenticated -> {
                AuthScreen(
                    isLoading = uiState.isLoading,
                    errorMessage = uiState.authError,
                    onLogin = { email, pass -> viewModel.login(email, pass) },
                    onForgotPassword = { email, cb -> viewModel.forgotPassword(email, cb) },
                    onEnterGuestMode = { viewModel.enterGuestMode() }
                )
            }

            uiState.isAppLocked -> {
                AppLockScreen(
                    userName = uiState.user?.fullName.orEmpty(),
                    isBiometricEnabled = uiState.session.isBiometricEnabled,
                    isPasscodeEnabled = uiState.session.isPasscodeEnabled,
                    onVerifyPasscode = { pin -> viewModel.verifyPasscode(pin) },
                    onBiometricUnlocked = { viewModel.unlockApp() },
                    onFallbackPasswordLogin = { viewModel.bypassLockToPasswordLogin() }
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
                                    onSelect = { telecallerTab = it },
                                    onPlusClick = { showQuickActions = true }
                                )
                            } else {
                                DealerNavigationRail(
                                    activeTab = dealerTab,
                                    onSelect = { dealerTab = it },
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
                                        onCreateOrder = { prod, qty, amt, name, phone, email, addr, city, pin, state, aadhaar, mode, status, ref, serial, notes, done ->
                                            viewModel.submitOrder(
                                                prod, qty, amt, name, phone, email, addr, city, pin, state, aadhaar,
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
                                        TelecallerTab.SURAKSHA -> AiAssistantScreen(
                                            uiState = uiState,
                                            onOpenAlerts = { showAlerts = true },
                                            onSendMessage = { q, viaVoice -> viewModel.sendAiMessage(q, viaVoice) },
                                            onConsumeAutoSpeak = { viewModel.consumeAutoSpeak(it) },
                                            onSelectLanguage = { viewModel.selectAiLanguage(it) },
                                            onToast = { viewModel.showToast(it) }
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
                                            onToggleBiometric = { viewModel.setBiometricEnabled(it) },
                                            onEnablePasscode = { viewModel.enablePasscode(it) },
                                            onDisablePasscode = { viewModel.disablePasscode() },
                                            onUpdateDashboardWidgets = { tc, list -> viewModel.updateDashboardWidgets(tc, list) },
                                            onAvatarPicked = { viewModel.saveAvatarUri(it) },
                                            onChangePassword = { c, n, cf, done ->
                                                viewModel.changePassword(c, n, cf, done)
                                            },
                                            onToast = { viewModel.showToast(it) },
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
                                            onOpenAlerts = { showAlerts = true },
                                            onRenewOrder = { order ->
                                                renewTargetOrder = order
                                                showRenewSheet = true
                                            },
                                            onToast = { viewModel.showToast(it) }
                                        )
                                        DealerTab.SURAKSHA -> AiAssistantScreen(
                                            uiState = uiState,
                                            onOpenAlerts = { showAlerts = true },
                                            onSendMessage = { q, viaVoice -> viewModel.sendAiMessage(q, viaVoice) },
                                            onConsumeAutoSpeak = { viewModel.consumeAutoSpeak(it) },
                                            onSelectLanguage = { viewModel.selectAiLanguage(it) },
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
                                            onToggleBiometric = { viewModel.setBiometricEnabled(it) },
                                            onEnablePasscode = { viewModel.enablePasscode(it) },
                                            onDisablePasscode = { viewModel.disablePasscode() },
                                            onUpdateDashboardWidgets = { tc, list -> viewModel.updateDashboardWidgets(tc, list) },
                                            onAvatarPicked = { viewModel.saveAvatarUri(it) },
                                            onChangePassword = { c, n, cf, done ->
                                                viewModel.changePassword(c, n, cf, done)
                                            },
                                            onToast = { viewModel.showToast(it) },
                                            onLogout = { viewModel.logout() }
                                        )
                                    }
                                }
                            }

                            // Floating Peeled-Glass Pill Bar + Dual Side FABs (Left: Suraksha AI orb ring, Right: +)
                            if (!useNavRail && !isFullScreenOverlay) {
                                if (isTelecaller) {
                                    FloatingPillWithDualFabs(
                                        isSurakshaSelected = telecallerTab == TelecallerTab.SURAKSHA,
                                        onSurakshaClick = { telecallerTab = TelecallerTab.SURAKSHA },
                                        onPlusClick = { showQuickActions = true },
                                        modifier = Modifier.align(Alignment.BottomCenter)
                                    ) {
                                        ClayNavItem(
                                            label = "Leads",
                                            icon = Icons.Rounded.Groups,
                                            selected = telecallerTab == TelecallerTab.LEADS,
                                            tag = "nav_leads",
                                            onClick = { telecallerTab = TelecallerTab.LEADS },
                                            modifier = Modifier.weight(1f)
                                        )
                                        ClayNavItem(
                                            label = "Follow-ups",
                                            icon = Icons.Rounded.Schedule,
                                            selected = telecallerTab == TelecallerTab.FOLLOWUPS,
                                            tag = "nav_followups",
                                            onClick = { telecallerTab = TelecallerTab.FOLLOWUPS },
                                            modifier = Modifier.weight(1f)
                                        )
                                        ClayNavItem(
                                            label = "Profile",
                                            icon = Icons.Rounded.Person,
                                            selected = telecallerTab == TelecallerTab.PROFILE,
                                            tag = "nav_profile",
                                            onClick = { telecallerTab = TelecallerTab.PROFILE },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                } else {
                                    FloatingPillWithDualFabs(
                                        isSurakshaSelected = dealerTab == DealerTab.SURAKSHA,
                                        onSurakshaClick = { dealerTab = DealerTab.SURAKSHA },
                                        onPlusClick = { showQuickActions = true },
                                        modifier = Modifier.align(Alignment.BottomCenter)
                                    ) {
                                        ClayNavItem(
                                            label = "Home",
                                            icon = Icons.Rounded.Home,
                                            selected = dealerTab == DealerTab.HOME,
                                            tag = "nav_home",
                                            onClick = { dealerTab = DealerTab.HOME },
                                            modifier = Modifier.weight(1f)
                                        )
                                        ClayNavItem(
                                            label = "Reports",
                                            icon = Icons.Rounded.Assessment,
                                            selected = dealerTab == DealerTab.REPORTS,
                                            tag = "nav_reports",
                                            onClick = { dealerTab = DealerTab.REPORTS },
                                            modifier = Modifier.weight(1f)
                                        )
                                        ClayNavItem(
                                            label = "Profile",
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
 * Floating Bottom Dock (Exact match to uploaded HTML):
 * - Left Floating Orb: Suraksha AI with fiery orange -> dark red `.ai-orb-ring`
 * - Center Floating Pill Bar: `.peeled-pill` glass dock with fiery orange -> dark red `.pill-active`
 * - Right Floating Orb: `+` Quick Action Button (fiery orange -> dark red gradient)
 */
@Composable
private fun FloatingPillWithDualFabs(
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

    val accentBrush = Brush.linearGradient(
        0f to AccentOrange,
        0.58f to AccentCrimson,
        1f to AccentDeepRed
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = navPad + 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Left Floating Suraksha AI Orb with fiery orange -> dark red ring (`.ai-orb-ring`)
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
                    contentDescription = "Open Suraksha AI",
                    tint = if (isSurakshaSelected) Color.White else AccentOrange,
                    modifier = Modifier.size(24.dp)
                )
            }

            // Center Floating Peeled-Glass Pill Bar
            Row(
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
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                content = pillTabs
            )

            // Right Floating Button: + Quick Actions (Fiery Orange -> Dark Red gradient)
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
                    .border(width = 1.dp, color = Color.White.copy(alpha = 0.16f), shape = CircleShape)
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
    val activeBrush = Brush.linearGradient(
        0f to AccentOrange,
        0.58f to AccentCrimson,
        1f to AccentDeepRed
    )
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .then(
                if (selected) {
                    Modifier.shadow(
                        elevation = 8.dp,
                        shape = ClayPillShape,
                        ambientColor = palette.accentGlow,
                        spotColor = palette.accentGlow
                    )
                } else Modifier
            )
            .clip(ClayPillShape)
            .background(
                brush = if (selected) activeBrush
                else Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
            )
            .clickable(onClick = onClick)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) Color.White else palette.inkSecondary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = if (selected) Color.White else palette.inkSecondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun DealerNavigationRail(
    activeTab: DealerTab,
    onSelect: (DealerTab) -> Unit,
    onPlusClick: () -> Unit
) {
    val palette = ClayTheme.colors
    NavigationRail(
        containerColor = palette.surfaceSheet,
        header = {
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(AccentOrange, AccentCrimson, AccentDeepRed)))
                    .clickable(onClick = onPlusClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Quick actions", tint = Color.White)
            }
        }
    ) {
        val colors = NavigationRailItemDefaults.colors(
            selectedIconColor = Color.White,
            selectedTextColor = AccentOrange,
            indicatorColor = AccentCrimson,
            unselectedIconColor = palette.inkSecondary,
            unselectedTextColor = palette.inkSecondary
        )
        NavigationRailItem(selected = activeTab == DealerTab.HOME, onClick = { onSelect(DealerTab.HOME) }, icon = { Icon(Icons.Rounded.Home, "Home") }, label = { Text("Home") }, colors = colors)
        NavigationRailItem(selected = activeTab == DealerTab.REPORTS, onClick = { onSelect(DealerTab.REPORTS) }, icon = { Icon(Icons.Rounded.Assessment, "Reports") }, label = { Text("Reports") }, colors = colors)
        NavigationRailItem(selected = activeTab == DealerTab.SURAKSHA, onClick = { onSelect(DealerTab.SURAKSHA) }, icon = { Icon(Icons.Rounded.AutoAwesome, "Suraksha") }, label = { Text("Suraksha") }, colors = colors)
        NavigationRailItem(selected = activeTab == DealerTab.PROFILE, onClick = { onSelect(DealerTab.PROFILE) }, icon = { Icon(Icons.Rounded.Person, "Profile") }, label = { Text("Profile") }, colors = colors)
    }
}

@Composable
private fun TelecallerNavigationRail(
    activeTab: TelecallerTab,
    onSelect: (TelecallerTab) -> Unit,
    onPlusClick: () -> Unit
) {
    val palette = ClayTheme.colors
    NavigationRail(
        containerColor = palette.surfaceSheet,
        header = {
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(listOf(AccentOrange, AccentCrimson, AccentDeepRed)))
                    .clickable(onClick = onPlusClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Quick actions", tint = Color.White)
            }
        }
    ) {
        val colors = NavigationRailItemDefaults.colors(
            selectedIconColor = Color.White,
            selectedTextColor = AccentOrange,
            indicatorColor = AccentCrimson,
            unselectedIconColor = palette.inkSecondary,
            unselectedTextColor = palette.inkSecondary
        )
        NavigationRailItem(selected = activeTab == TelecallerTab.LEADS, onClick = { onSelect(TelecallerTab.LEADS) }, icon = { Icon(Icons.Rounded.Groups, "Leads") }, label = { Text("Leads") }, colors = colors)
        NavigationRailItem(selected = activeTab == TelecallerTab.FOLLOWUPS, onClick = { onSelect(TelecallerTab.FOLLOWUPS) }, icon = { Icon(Icons.Rounded.Schedule, "Follow-ups") }, label = { Text("Follow-ups") }, colors = colors)
        NavigationRailItem(selected = activeTab == TelecallerTab.SURAKSHA, onClick = { onSelect(TelecallerTab.SURAKSHA) }, icon = { Icon(Icons.Rounded.AutoAwesome, "Suraksha") }, label = { Text("Suraksha") }, colors = colors)
        NavigationRailItem(selected = activeTab == TelecallerTab.PROFILE, onClick = { onSelect(TelecallerTab.PROFILE) }, icon = { Icon(Icons.Rounded.Person, "Profile") }, label = { Text("Profile") }, colors = colors)
    }
}

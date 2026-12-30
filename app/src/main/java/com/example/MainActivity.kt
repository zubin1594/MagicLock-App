package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.api.OrderItem
import com.example.ui.components.ClayCanvasBackdrop
import com.example.ui.components.ClayCard
import com.example.ui.components.ClayHeroShape
import com.example.ui.components.ClayIconBadge
import com.example.ui.components.ClayPillShape
import com.example.ui.components.ClayPrimaryButton
import com.example.ui.components.ClaySecondaryButton
import com.example.ui.components.MagicLockLogoTile
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AlertsCenterScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.GuestHomeScreen
import com.example.ui.screens.NewOrderWizardSheet
import com.example.ui.screens.OrdersTabScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.QuickAction
import com.example.ui.screens.QuickActionSheet
import com.example.ui.screens.RenewPolicySheet
import com.example.ui.screens.ReportsScreen
import com.example.ui.screens.ServiceTicketSheet
import com.example.ui.screens.SocialOnboardingGateDialog
import com.example.ui.screens.TelecallerCrmScreen
import com.example.ui.state.MainViewModel
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.ClayCanvas
import com.example.ui.theme.ClayCardTop
import com.example.ui.theme.DeepTeal
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MagicLockTheme
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SoftBlueTint

private enum class DealerTab { HOME, REPORTS, AI, PROFILE }
private enum class TelecallerTab { LEADS, FOLLOWUPS, AI, PROFILE }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MagicLockTheme {
                MagicLockRootApp()
            }
        }
    }
}

@Composable
private fun MagicLockRootApp(viewModel: MainViewModel = viewModel()) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val snackbarHostState = remember { SnackbarHostState() }

    var dealerTab by remember { mutableStateOf(DealerTab.HOME) }
    var telecallerTab by remember { mutableStateOf(TelecallerTab.LEADS) }
    var showAlerts by remember { mutableStateOf(false) }
    var showCatalog by remember { mutableStateOf(false) }
    var showQuickActions by remember { mutableStateOf(false) }
    var showNewOrderWizard by remember { mutableStateOf(false) }
    var showServiceSheet by remember { mutableStateOf(false) }
    var showExtendWarrantySheet by remember { mutableStateOf(false) }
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
        if (granted) {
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
                if (nowGranted && uiState.isAuthenticated) {
                    viewModel.syncPreciseGpsAutomatically("Resume")
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Prompt mandatory GPS permission immediately once logged in
    LaunchedEffect(uiState.isAuthenticated) {
        if (uiState.isAuthenticated && !hasFineLocation) {
            fineLocationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        } else if (uiState.isAuthenticated && hasFineLocation) {
            viewModel.syncPreciseGpsAutomatically("Login")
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
                // Splash Screen with Magic Lock Logo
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
                        color = RoyalNavy,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                    CircularProgressIndicator(color = RoyalNavy, strokeWidth = 3.dp)
                }
            }

            uiState.isGuestMode -> {
                GuestHomeScreen(
                    uiState = uiState,
                    onBackToLogin = { viewModel.exitGuestMode() },
                    onSubmitGuestWarranty = { req, done -> viewModel.submitGuestWarranty(req, done) },
                    onSubmitGuestRenewal = { req, done -> viewModel.submitGuestInsuranceRenewal(req, done) },
                    onSendAiMessage = { viewModel.sendAiMessage(it) },
                    onSelectLanguage = { viewModel.selectAiLanguage(it) }
                )
            }

            !uiState.isAuthenticated -> {
                AuthScreen(
                    isLoading = uiState.isLoading,
                    errorMessage = uiState.authError,
                    onLogin = { email, pass -> viewModel.login(email, pass) },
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

                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = statusPad)
                ) {
                    val useNavRail = maxWidth >= 840.dp

                    Row(modifier = Modifier.fillMaxSize()) {
                        if (useNavRail && !showAlerts && !showCatalog) {
                            if (isTelecaller) {
                                TelecallerNavigationRail(
                                    activeTab = telecallerTab,
                                    onSelect = { telecallerTab = it }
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
                                showAlerts -> {
                                    AlertsCenterScreen(
                                        broadcasts = uiState.broadcasts,
                                        onMarkRead = { viewModel.markBroadcastRead(it) },
                                        onBack = { showAlerts = false }
                                    )
                                }
                                showCatalog && !isTelecaller -> {
                                    OrdersTabScreen(
                                        products = uiState.products,
                                        onBack = { showCatalog = false },
                                        onRefresh = { viewModel.refreshProductsOnly() },
                                        onQuickOrder = {
                                            showCatalog = false
                                            viewModel.refreshProductsOnly()
                                            showNewOrderWizard = true
                                        }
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
                                        TelecallerTab.AI -> AiAssistantScreen(
                                            uiState = uiState,
                                            onOpenAlerts = { showAlerts = true },
                                            onSendMessage = { viewModel.sendAiMessage(it) },
                                            onSelectLanguage = { viewModel.selectAiLanguage(it) }
                                        )
                                        TelecallerTab.PROFILE -> ProfileScreen(
                                            uiState = uiState,
                                            onOpenAlerts = { showAlerts = true },
                                            onAvatarPicked = { viewModel.saveAvatarUri(it) },
                                            onUpdateProfileFull = { n, e, p, dob, bg, addr, st, uri, done ->
                                                viewModel.updateProfileFull(n, e, p, dob, bg, addr, st, uri, done)
                                            },
                                            onChangePassword = { c, n, cf, done ->
                                                viewModel.changePassword(c, n, cf, done)
                                            },
                                            onLogout = { viewModel.logout() }
                                        )
                                    }
                                }
                                else -> {
                                    when (dealerTab) {
                                        DealerTab.HOME -> DashboardScreen(
                                            uiState = uiState,
                                            onOpenAlerts = { showAlerts = true },
                                            onOpenCatalog = { showCatalog = true },
                                            onPunchOrderClick = {
                                                viewModel.refreshProductsOnly()
                                                showNewOrderWizard = true
                                            },
                                            onSelectScope = { viewModel.setScopeFilter(it) },
                                            onRefresh = { viewModel.refreshAllData() },
                                            onRenewOrder = { order ->
                                                renewTargetOrder = order
                                                showRenewSheet = true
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
                                        DealerTab.AI -> AiAssistantScreen(
                                            uiState = uiState,
                                            onOpenAlerts = { showAlerts = true },
                                            onSendMessage = { viewModel.sendAiMessage(it) },
                                            onSelectLanguage = { viewModel.selectAiLanguage(it) }
                                        )
                                        DealerTab.PROFILE -> ProfileScreen(
                                            uiState = uiState,
                                            onOpenAlerts = { showAlerts = true },
                                            onAvatarPicked = { viewModel.saveAvatarUri(it) },
                                            onUpdateProfileFull = { n, e, p, dob, bg, addr, st, uri, done ->
                                                viewModel.updateProfileFull(n, e, p, dob, bg, addr, st, uri, done)
                                            },
                                            onChangePassword = { c, n, cf, done ->
                                                viewModel.changePassword(c, n, cf, done)
                                            },
                                            onLogout = { viewModel.logout() }
                                        )
                                    }
                                }
                            }

                            // Floating Tactile Clay Bottom Navigation Dock on Phone / Compact
                            if (!useNavRail && !showAlerts && !showCatalog) {
                                if (isTelecaller) {
                                    TelecallerClayBottomBar(
                                        activeTab = telecallerTab,
                                        onSelectTab = { telecallerTab = it },
                                        modifier = Modifier.align(Alignment.BottomCenter)
                                    )
                                } else {
                                    DealerClayBottomBar(
                                        activeTab = dealerTab,
                                        onSelectTab = { dealerTab = it },
                                        onCenterPlusClick = { showQuickActions = true },
                                        modifier = Modifier.align(Alignment.BottomCenter)
                                    )
                                }
                            }
                        }
                    }
                }

                // Compulsory First-Login Social Gate (Instagram + YouTube)
                if (uiState.showSocialGate && uiState.user != null) {
                    SocialOnboardingGateDialog(
                        userName = uiState.user!!.fullName,
                        igDone = uiState.igStepDone,
                        ytDone = uiState.ytStepDone,
                        onIgConfirmed = { viewModel.markInstagramDone() },
                        onYtConfirmed = { viewModel.markYouTubeDone() }
                    )
                }

                // Dealer / Distributor Quick Action Modals
                if (showQuickActions) {
                    QuickActionSheet(
                        onDismiss = { showQuickActions = false },
                        onSelect = { action ->
                            showQuickActions = false
                            when (action) {
                                QuickAction.NEW_ORDER -> {
                                    viewModel.refreshProductsOnly()
                                    showNewOrderWizard = true
                                }
                                QuickAction.NEW_SERVICE -> showServiceSheet = true
                                QuickAction.RENEW_INSURANCE -> {
                                    renewTargetOrder = uiState.orders.firstOrNull()
                                    showRenewSheet = true
                                }
                                QuickAction.EXTEND_WARRANTY -> showExtendWarrantySheet = true
                            }
                        }
                    )
                }

                if (showNewOrderWizard) {
                    NewOrderWizardSheet(
                        products = uiState.products,
                        defaultState = uiState.user?.state ?: "Maharashtra",
                        baseUrl = uiState.session.baseUrl,
                        isLoading = uiState.isLoading,
                        onDismiss = { showNewOrderWizard = false },
                        onRefreshProducts = { viewModel.refreshProductsOnly() },
                        onCreateOrder = { prod, qty, amt, name, phone, email, addr, city, pin, state, aadhaar, mode, status, ref, serial, notes, done ->
                            viewModel.submitOrder(
                                prod, qty, amt, name, phone, email, addr, city, pin, state, aadhaar,
                                mode, status, ref, serial, notes, done
                            )
                        }
                    )
                }

                if (showRenewSheet) {
                    RenewPolicySheet(
                        orders = uiState.orders,
                        preselected = renewTargetOrder,
                        baseUrl = uiState.session.baseUrl,
                        isLoading = uiState.isLoading,
                        onDismiss = { showRenewSheet = false },
                        onRenew = { oid, mode, txn, amt, done ->
                            viewModel.renewPolicy(oid, mode, txn, amt, done)
                        }
                    )
                }

                if (showServiceSheet) {
                    ServiceTicketSheet(
                        isExtendWarranty = false,
                        defaultState = uiState.user?.state ?: "Maharashtra",
                        isLoading = uiState.isLoading,
                        onDismiss = { showServiceSheet = false },
                        onSubmit = { type, ref, name, phone, city, state, issue, yrs, done ->
                            viewModel.submitServiceTicket(type, ref, name, phone, city, state, issue, yrs) {
                                done()
                            }
                        }
                    )
                }

                if (showExtendWarrantySheet) {
                    ServiceTicketSheet(
                        isExtendWarranty = true,
                        defaultState = uiState.user?.state ?: "Maharashtra",
                        isLoading = uiState.isLoading,
                        onDismiss = { showExtendWarrantySheet = false },
                        onSubmit = { type, ref, name, phone, city, state, issue, yrs, done ->
                            viewModel.submitServiceTicket(type, ref, name, phone, city, state, issue, yrs) {
                                done()
                            }
                        }
                    )
                }
            }
        }

        // Floating Tactile Clay Snackbar
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 104.dp, start = 20.dp, end = 20.dp)
        ) { data ->
            Snackbar(
                shape = RoundedCornerShape(18.dp),
                containerColor = RoyalNavy,
                contentColor = Color.White
            ) {
                Text(
                    text = data.visuals.message,
                    style = MaterialTheme.typography.labelLarge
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
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ClayCanvas)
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
                ClayIconBadge(
                    icon = Icons.Rounded.LocationOn,
                    backgroundColor = DeepTeal,
                    size = 56.dp
                )
                Text(
                    text = "Location Access Required",
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Magic Lock requires Precise Location (ACCESS_FINE_LOCATION) on login to sync field territory check-ins automatically in the background.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = InkSecondary,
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

/**
 * Dealer / Distributor Tactile Clay Floating Bottom Bar:
 * Home | Reports | + | AI | Profile
 */
@Composable
private fun DealerClayBottomBar(
    activeTab: DealerTab,
    onSelectTab: (DealerTab) -> Unit,
    onCenterPlusClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val plusInteraction = remember { MutableInteractionSource() }
    val plusPressed by plusInteraction.collectIsPressedAsState()
    val plusScale by animateFloatAsState(
        targetValue = if (plusPressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "dealerPlusScale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = navPad + 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .shadow(
                    elevation = 18.dp,
                    shape = RoundedCornerShape(30.dp),
                    ambientColor = RoyalNavy.copy(alpha = 0.16f),
                    spotColor = RoyalNavy.copy(alpha = 0.20f),
                    clip = false
                )
                .clip(RoundedCornerShape(30.dp))
                .background(ClayCardTop.copy(alpha = 0.97f))
                .padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ClayNavItem(
                label = "Home",
                icon = Icons.Rounded.Home,
                selected = activeTab == DealerTab.HOME,
                tag = "nav_home",
                onClick = { onSelectTab(DealerTab.HOME) },
                modifier = Modifier.weight(1f)
            )
            ClayNavItem(
                label = "Reports",
                icon = Icons.Rounded.Assessment,
                selected = activeTab == DealerTab.REPORTS,
                tag = "nav_reports",
                onClick = { onSelectTab(DealerTab.REPORTS) },
                modifier = Modifier.weight(1f)
            )

            // Center Tactile Clay (+) Pill Button
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .minimumInteractiveComponentSize()
                    .size(52.dp)
                    .graphicsLayer {
                        scaleX = plusScale
                        scaleY = plusScale
                    }
                    .shadow(
                        elevation = 12.dp,
                        shape = CircleShape,
                        ambientColor = RoyalNavy.copy(alpha = 0.35f),
                        spotColor = RoyalNavy.copy(alpha = 0.45f),
                        clip = false
                    )
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(BrandNavy, RoyalNavy)))
                    .clickable(
                        interactionSource = plusInteraction,
                        indication = null,
                        onClick = onCenterPlusClick
                    )
                    .testTag("center_plus_fab"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Quick actions menu",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            ClayNavItem(
                label = "AI",
                icon = Icons.Rounded.AutoAwesome,
                selected = activeTab == DealerTab.AI,
                tag = "nav_ai",
                onClick = { onSelectTab(DealerTab.AI) },
                modifier = Modifier.weight(1f)
            )
            ClayNavItem(
                label = "Profile",
                icon = Icons.Rounded.Person,
                selected = activeTab == DealerTab.PROFILE,
                tag = "nav_profile",
                onClick = { onSelectTab(DealerTab.PROFILE) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

/**
 * Telecaller Tactile Clay Floating Bottom Bar:
 * Leads | Follow-ups | AI | Profile
 */
@Composable
private fun TelecallerClayBottomBar(
    activeTab: TelecallerTab,
    onSelectTab: (TelecallerTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = navPad + 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .shadow(
                    elevation = 18.dp,
                    shape = RoundedCornerShape(30.dp),
                    ambientColor = RoyalNavy.copy(alpha = 0.16f),
                    spotColor = RoyalNavy.copy(alpha = 0.20f),
                    clip = false
                )
                .clip(RoundedCornerShape(30.dp))
                .background(ClayCardTop.copy(alpha = 0.97f))
                .padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            ClayNavItem(
                label = "Leads",
                icon = Icons.Rounded.Groups,
                selected = activeTab == TelecallerTab.LEADS,
                tag = "nav_leads",
                onClick = { onSelectTab(TelecallerTab.LEADS) },
                modifier = Modifier.weight(1f)
            )
            ClayNavItem(
                label = "Follow-ups",
                icon = Icons.Rounded.Schedule,
                selected = activeTab == TelecallerTab.FOLLOWUPS,
                tag = "nav_followups",
                onClick = { onSelectTab(TelecallerTab.FOLLOWUPS) },
                modifier = Modifier.weight(1f)
            )
            ClayNavItem(
                label = "AI",
                icon = Icons.Rounded.AutoAwesome,
                selected = activeTab == TelecallerTab.AI,
                tag = "nav_ai",
                onClick = { onSelectTab(TelecallerTab.AI) },
                modifier = Modifier.weight(1f)
            )
            ClayNavItem(
                label = "Profile",
                icon = Icons.Rounded.Person,
                selected = activeTab == TelecallerTab.PROFILE,
                tag = "nav_profile",
                onClick = { onSelectTab(TelecallerTab.PROFILE) },
                modifier = Modifier.weight(1f)
            )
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
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(50.dp)
            .clip(ClayPillShape)
            .background(if (selected) SoftBlueTint else Color.Transparent)
            .clickable(onClick = onClick)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) RoyalNavy else InkSecondary,
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = if (selected) RoyalNavy else InkSecondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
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
    NavigationRail(
        containerColor = ClayCardTop,
        header = {
            Spacer(Modifier.height(12.dp))
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(RoyalNavy)
                    .clickable(onClick = onPlusClick),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Quick actions", tint = Color.White)
            }
        }
    ) {
        val colors = NavigationRailItemDefaults.colors(
            selectedIconColor = RoyalNavy,
            selectedTextColor = RoyalNavy,
            indicatorColor = SoftBlueTint,
            unselectedIconColor = InkSecondary,
            unselectedTextColor = InkSecondary
        )
        NavigationRailItem(selected = activeTab == DealerTab.HOME, onClick = { onSelect(DealerTab.HOME) }, icon = { Icon(Icons.Rounded.Home, "Home") }, label = { Text("Home") }, colors = colors)
        NavigationRailItem(selected = activeTab == DealerTab.REPORTS, onClick = { onSelect(DealerTab.REPORTS) }, icon = { Icon(Icons.Rounded.Assessment, "Reports") }, label = { Text("Reports") }, colors = colors)
        NavigationRailItem(selected = activeTab == DealerTab.AI, onClick = { onSelect(DealerTab.AI) }, icon = { Icon(Icons.Rounded.AutoAwesome, "AI") }, label = { Text("AI") }, colors = colors)
        NavigationRailItem(selected = activeTab == DealerTab.PROFILE, onClick = { onSelect(DealerTab.PROFILE) }, icon = { Icon(Icons.Rounded.Person, "Profile") }, label = { Text("Profile") }, colors = colors)
    }
}

@Composable
private fun TelecallerNavigationRail(
    activeTab: TelecallerTab,
    onSelect: (TelecallerTab) -> Unit
) {
    NavigationRail(containerColor = ClayCardTop) {
        val colors = NavigationRailItemDefaults.colors(
            selectedIconColor = RoyalNavy,
            selectedTextColor = RoyalNavy,
            indicatorColor = SoftBlueTint,
            unselectedIconColor = InkSecondary,
            unselectedTextColor = InkSecondary
        )
        NavigationRailItem(selected = activeTab == TelecallerTab.LEADS, onClick = { onSelect(TelecallerTab.LEADS) }, icon = { Icon(Icons.Rounded.Groups, "Leads") }, label = { Text("Leads") }, colors = colors)
        NavigationRailItem(selected = activeTab == TelecallerTab.FOLLOWUPS, onClick = { onSelect(TelecallerTab.FOLLOWUPS) }, icon = { Icon(Icons.Rounded.Schedule, "Follow-ups") }, label = { Text("Follow-ups") }, colors = colors)
        NavigationRailItem(selected = activeTab == TelecallerTab.AI, onClick = { onSelect(TelecallerTab.AI) }, icon = { Icon(Icons.Rounded.AutoAwesome, "AI") }, label = { Text("AI") }, colors = colors)
        NavigationRailItem(selected = activeTab == TelecallerTab.PROFILE, onClick = { onSelect(TelecallerTab.PROFILE) }, icon = { Icon(Icons.Rounded.Person, "Profile") }, label = { Text("Profile") }, colors = colors)
    }
}

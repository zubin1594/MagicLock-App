package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.api.OrderItem
import com.example.ui.components.GlassBackdrop
import com.example.ui.components.MagicLockLogoMark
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
import com.example.ui.screens.SimpleTicketSheet
import com.example.ui.screens.SocialOnboardingGateDialog
import com.example.ui.state.MainViewModel
import com.example.ui.theme.AccentAqua
import com.example.ui.theme.BerryRose
import com.example.ui.theme.BrandTeal
import com.example.ui.theme.ElectricViolet
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.MagicLockTheme
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SunsetCoral

private enum class AppTab { HOME, REPORTS, AI, PROFILE }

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
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTab by remember { mutableStateOf(AppTab.HOME) }
    var showAlerts by remember { mutableStateOf(false) }
    var showCatalog by remember { mutableStateOf(false) }
    var showQuickActions by remember { mutableStateOf(false) }
    var showNewOrderWizard by remember { mutableStateOf(false) }
    var showServiceSheet by remember { mutableStateOf(false) }
    var showExtendWarrantySheet by remember { mutableStateOf(false) }
    var renewTargetOrder by remember { mutableStateOf<OrderItem?>(null) }
    var showRenewSheet by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.pingGpsLocation(activityType = "CheckIn", manual = true)
        } else {
            viewModel.showToast("Location permission denied — GPS sync skipped")
        }
    }

    fun requestGpsPing() {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fine || coarse) {
            viewModel.pingGpsLocation(activityType = "CheckIn", manual = true)
        } else {
            locationPermissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearToast()
    }

    GlassBackdrop {
        when {
            !uiState.isBootstrapped -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MagicLockLogoMark(size = 96.dp)
                    Box(modifier = Modifier.height(20.dp))
                    CircularProgressIndicator(color = BrandTeal, strokeWidth = 3.dp)
                }
            }
            uiState.isGuestMode -> {
                GuestHomeScreen(
                    uiState = uiState,
                    onBackToLogin = { viewModel.exitGuestMode() },
                    onSendAiMessage = { viewModel.sendAiMessage(it) },
                    onSelectLanguage = { viewModel.selectAiLanguage(it) },
                    onToast = { viewModel.showToast(it) }
                )
            }
            !uiState.isAuthenticated -> {
                AuthScreen(
                    demoMode = uiState.session.demoMode,
                    baseUrl = uiState.session.baseUrl,
                    isLoading = uiState.isLoading,
                    errorMessage = uiState.authError,
                    onLogin = { email, pass -> viewModel.login(email, pass) },
                    onToggleDemo = { viewModel.setDemoMode(it) },
                    onSaveBaseUrl = { viewModel.setBaseUrl(it) },
                    onEnterGuestMode = { viewModel.enterGuestMode() }
                )
            }
            else -> {
                val statusPad = WindowInsets.statusBars.asPaddingValues()
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = statusPad.calculateTopPadding())
                ) {
                    when {
                        showAlerts -> {
                            AlertsCenterScreen(
                                broadcasts = uiState.broadcasts,
                                onMarkRead = { viewModel.markBroadcastRead(it) },
                                onBack = { showAlerts = false }
                            )
                        }
                        showCatalog -> {
                            OrdersTabScreen(
                                products = uiState.products,
                                onBack = { showCatalog = false },
                                onQuickOrder = {
                                    showCatalog = false
                                    viewModel.refreshProductsOnly()
                                    showNewOrderWizard = true
                                }
                            )
                        }
                        else -> {
                            when (activeTab) {
                                AppTab.HOME -> DashboardScreen(
                                    uiState = uiState,
                                    onOpenAlerts = { showAlerts = true },
                                    onOpenCatalog = { showCatalog = true },
                                    onSelectScope = { viewModel.setScopeFilter(it) },
                                    onRenewOrder = { order ->
                                        renewTargetOrder = order
                                        showRenewSheet = true
                                    }
                                )
                                AppTab.REPORTS -> ReportsScreen(
                                    uiState = uiState,
                                    onRenewOrder = { order ->
                                        renewTargetOrder = order
                                        showRenewSheet = true
                                    },
                                    onToast = { viewModel.showToast(it) }
                                )
                                AppTab.AI -> AiAssistantScreen(
                                    uiState = uiState,
                                    onSendMessage = { viewModel.sendAiMessage(it) },
                                    onSelectLanguage = { viewModel.selectAiLanguage(it) }
                                )
                                AppTab.PROFILE -> ProfileScreen(
                                    uiState = uiState,
                                    onAvatarPicked = { viewModel.saveAvatarUri(it) },
                                    onUpdateProfileFull = { n, e, p, dob, bg, addr, st, uri, done ->
                                        viewModel.updateProfileFull(n, e, p, dob, bg, addr, st, uri, done)
                                    },
                                    onUpdateWidgets = { g, o, t, p ->
                                        viewModel.updateWidgetVisibility(g, o, t, p)
                                    },
                                    onToggleDemo = { viewModel.setDemoMode(it) },
                                    onSaveBaseUrl = { viewModel.setBaseUrl(it) },
                                    onGpsPing = { requestGpsPing() },
                                    onToast = { viewModel.showToast(it) },
                                    onLogout = { viewModel.logout() }
                                )
                            }
                        }
                    }

                    // Instagram-Style Floating Glass Pill Bottom Navigation
                    if (!showAlerts && !showCatalog) {
                        FloatingGlassPillNav(
                            activeTab = activeTab,
                            onSelectTab = { activeTab = it },
                            onCenterFabClick = { showQuickActions = true },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }

                if (uiState.showSocialGate && uiState.user != null) {
                    SocialOnboardingGateDialog(
                        userName = uiState.user!!.fullName,
                        igDone = uiState.igStepDone,
                        ytDone = uiState.ytStepDone,
                        onIgConfirmed = { viewModel.markInstagramDone() },
                        onYtConfirmed = { viewModel.markYouTubeDone() }
                    )
                }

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
                                QuickAction.SERVICE_REQUEST -> showServiceSheet = true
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
                        onDismiss = { showNewOrderWizard = false },
                        onCreateOrder = { prod, qty, name, phone, email, addr, city, pin, state, aadhaar, mode, status, ref, serial, notes, done ->
                            viewModel.submitOrder(
                                prod, qty, name, phone, email, addr, city, pin, state, aadhaar,
                                mode, status, ref, serial, notes, done
                            )
                        }
                    )
                }

                if (showRenewSheet) {
                    RenewPolicySheet(
                        orders = uiState.orders,
                        preselected = renewTargetOrder,
                        onDismiss = { showRenewSheet = false },
                        onRenew = { oid, gw, txn, amt ->
                            viewModel.renewPolicy(oid, gw, txn, amt) { showRenewSheet = false }
                        }
                    )
                }

                if (showServiceSheet) {
                    SimpleTicketSheet(
                        title = "New Service Request",
                        accent = SunsetCoral,
                        buttonLabel = "Submit Service Ticket",
                        defaultState = uiState.user?.state ?: "Maharashtra",
                        onDismiss = { showServiceSheet = false },
                        onSubmit = { ref ->
                            showServiceSheet = false
                            viewModel.showToast("Service ticket logged for $ref")
                        }
                    )
                }

                if (showExtendWarrantySheet) {
                    SimpleTicketSheet(
                        title = "Extend Warranty Cover",
                        accent = ElectricViolet,
                        buttonLabel = "Activate Extension",
                        defaultState = uiState.user?.state ?: "Maharashtra",
                        onDismiss = { showExtendWarrantySheet = false },
                        onSubmit = { ref ->
                            showExtendWarrantySheet = false
                            viewModel.showToast("Warranty extension requested for $ref")
                        }
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 104.dp, start = 16.dp, end = 16.dp)
        )
    }
}

/**
 * Instagram-style floating glass pill navigation bar with exact 5 items:
 * Home, Reports, (+) Center teal-to-aqua glowing circle, AI, Profile.
 */
@Composable
private fun FloatingGlassPillNav(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    onCenterFabClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navInsets = WindowInsets.navigationBars.asPaddingValues()
    val fabInteraction = remember { MutableInteractionSource() }
    val fabPressed by fabInteraction.collectIsPressedAsState()
    val fabScale by animateFloatAsState(
        targetValue = if (fabPressed) 0.91f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "fabScale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = 16.dp,
                end = 16.dp,
                bottom = navInsets.calculateBottomPadding() + 14.dp
            )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(66.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = RoundedCornerShape(999.dp),
                    ambientColor = BrandTeal.copy(alpha = 0.22f),
                    spotColor = Color.Black.copy(alpha = 0.16f)
                ),
            shape = RoundedCornerShape(999.dp),
            color = Color.White.copy(alpha = 0.86f),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.92f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                GlassNavItem(
                    label = "Home",
                    icon = Icons.Rounded.Home,
                    selected = activeTab == AppTab.HOME,
                    activeColor = BrandTeal,
                    tag = "nav_home",
                    onClick = { onSelectTab(AppTab.HOME) },
                    modifier = Modifier.weight(1f)
                )
                GlassNavItem(
                    label = "Reports",
                    icon = Icons.Rounded.Assessment,
                    selected = activeTab == AppTab.REPORTS,
                    activeColor = RoyalBlue,
                    tag = "nav_reports",
                    onClick = { onSelectTab(AppTab.REPORTS) },
                    modifier = Modifier.weight(1f)
                )

                // Center (+) Teal-to-Aqua Gradient Quick-Action Button
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .graphicsLayer {
                            scaleX = fabScale
                            scaleY = fabScale
                        }
                        .shadow(10.dp, CircleShape, ambientColor = AccentAqua.copy(alpha = 0.45f), spotColor = BrandTeal.copy(alpha = 0.45f))
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                listOf(BrandTeal, AccentAqua)
                            )
                        )
                        .clickable(
                            interactionSource = fabInteraction,
                            indication = null,
                            onClick = onCenterFabClick
                        )
                        .testTag("center_plus_fab"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Open quick actions",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }

                GlassNavItem(
                    label = "AI",
                    icon = Icons.Rounded.AutoAwesome,
                    selected = activeTab == AppTab.AI,
                    activeColor = ElectricViolet,
                    tag = "nav_ai",
                    onClick = { onSelectTab(AppTab.AI) },
                    modifier = Modifier.weight(1f)
                )
                GlassNavItem(
                    label = "Profile",
                    icon = Icons.Rounded.Person,
                    selected = activeTab == AppTab.PROFILE,
                    activeColor = BerryRose,
                    tag = "nav_profile",
                    onClick = { onSelectTab(AppTab.PROFILE) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun GlassNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    activeColor: Color,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "navScale"
    )

    Column(
        modifier = modifier
            .height(52.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(RoundedCornerShape(999.dp))
            .background(if (selected) activeColor.copy(alpha = 0.12f) else Color.Transparent)
            .clickable(
                interactionSource = interaction,
                indication = null,
                onClick = onClick
            )
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) activeColor else InkSecondary,
            modifier = Modifier.size(21.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) activeColor else InkSecondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1
        )
    }
}

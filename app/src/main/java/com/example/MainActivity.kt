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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.ui.components.BentoCard
import com.example.ui.components.GlassBackdrop
import com.example.ui.components.GlossyRedButton
import com.example.ui.components.MagicLockLogoMark
import com.example.ui.components.SquareShape2
import com.example.ui.components.neoBrutalShadow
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
import com.example.ui.theme.BrutalBorderStrong
import com.example.ui.theme.CharcoalHigh
import com.example.ui.theme.CharcoalSurface
import com.example.ui.theme.CoolGrey
import com.example.ui.theme.GlossyRed
import com.example.ui.theme.GlossyRedBottom
import com.example.ui.theme.GlossyRedSoft
import com.example.ui.theme.GlossyRedTop
import com.example.ui.theme.MagicLockTheme
import com.example.ui.theme.NeonAqua
import com.example.ui.theme.NeonAquaBright
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite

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
    val lifecycleOwner = LocalLifecycleOwner.current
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

    // Mandatory Precise Location (ACCESS_FINE_LOCATION) Gate
    var hasFineLocation by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var requestedOnce by remember { mutableStateOf(false) }

    val fineLocationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasFineLocation = granted
        if (granted) {
            viewModel.syncPreciseGpsAutomatically("Launch")
        }
    }

    // Re-check permission whenever returning from Android App Settings
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val nowGranted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                val unlockedNow = nowGranted && !hasFineLocation
                hasFineLocation = nowGranted
                if (unlockedNow || (nowGranted && uiState.isAuthenticated)) {
                    viewModel.syncPreciseGpsAutomatically("Resume")
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Automatically request ACCESS_FINE_LOCATION once on app launch
    LaunchedEffect(Unit) {
        if (!hasFineLocation && !requestedOnce) {
            requestedOnce = true
            fineLocationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        } else if (hasFineLocation) {
            viewModel.syncPreciseGpsAutomatically("Launch")
        }
    }

    LaunchedEffect(uiState.toastMessage) {
        val msg = uiState.toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearToast()
    }

    GlassBackdrop {
        when {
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
            !uiState.isBootstrapped -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MagicLockLogoMark(size = 96.dp)
                    Spacer(modifier = Modifier.height(22.dp))
                    CircularProgressIndicator(color = NeonAqua, strokeWidth = 3.dp)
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
                    isLoading = uiState.isLoading,
                    errorMessage = uiState.authError,
                    onLogin = { email, pass -> viewModel.login(email, pass) },
                    onTempLogin = { role -> viewModel.loginTemporary(role) },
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
                                    onToast = { viewModel.showToast(it) },
                                    onLogout = { viewModel.logout() }
                                )
                            }
                        }
                    }

                    // Sharp Boxy Neo-Brutalist Square Bottom Dock (5 items)
                    if (!showAlerts && !showCatalog) {
                        BrutalSquareBottomDock(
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
                        onCreateOrder = { prod, qty, amountCharged, name, phone, email, addr, city, pin, state, aadhaar, mode, status, ref, serial, notes, done ->
                            viewModel.submitOrder(
                                prod, qty, amountCharged, name, phone, email, addr, city, pin, state, aadhaar,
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
                        accent = GlossyRed,
                        buttonLabel = "Submit Service Ticket",
                        defaultState = uiState.user?.state ?: "Maharashtra",
                        onDismiss = { showServiceSheet = false },
                        onSubmit = { ref ->
                            showServiceSheet = false
                            viewModel.showToast("SERVICE TICKET LOGGED: $ref")
                        }
                    )
                }

                if (showExtendWarrantySheet) {
                    SimpleTicketSheet(
                        title = "Extend Warranty Cover",
                        accent = NeonAqua,
                        buttonLabel = "Activate Extension",
                        defaultState = uiState.user?.state ?: "Maharashtra",
                        onDismiss = { showExtendWarrantySheet = false },
                        onSubmit = { ref ->
                            showExtendWarrantySheet = false
                            viewModel.showToast("WARRANTY EXTENSION REQUESTED: $ref")
                        }
                    )
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 102.dp, start = 16.dp, end = 16.dp)
        ) { data ->
            Snackbar(
                shape = SquareShape2,
                containerColor = CharcoalSurface,
                contentColor = PureWhite,
                modifier = Modifier.border(2.dp, NeonAqua, SquareShape2)
            ) {
                Text(
                    data.visuals.message,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Blocking Dark Neo-Brutalist permission gate enforcing mandatory ACCESS_FINE_LOCATION.
 */
@Composable
private fun MandatoryLocationGate(
    onGrantClick: () -> Unit,
    onOpenSettingsClick: () -> Unit
) {
    val navPad = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
            .padding(horizontal = 20.dp, vertical = 24.dp)
            .padding(bottom = navPad),
        contentAlignment = Alignment.Center
    ) {
        BentoCard(
            borderColor = GlossyRed,
            shadowColor = Color.Black,
            shadowOffset = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                MagicLockLogoMark(size = 64.dp)

                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .background(GlossyRedSoft, SquareShape2)
                        .border(2.dp, GlossyRed, SquareShape2),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Rounded.LocationOff,
                        contentDescription = "Precise GPS required",
                        tint = GlossyRedTop,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Text(
                    "PRECISE GPS REQUIRED",
                    style = MaterialTheme.typography.headlineSmall,
                    color = PureWhite,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    textAlign = TextAlign.Center
                )

                Text(
                    "Magic Lock requires mandatory Precise Location (ACCESS_FINE_LOCATION) to verify dealer territory, live mini-map coordinates, and order audit trails.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = CoolGrey,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(4.dp))

                GlossyRedButton(
                    text = "GRANT PRECISE LOCATION",
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "grant_location_gate_button",
                    onClick = onGrantClick
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clickable(onClick = onOpenSettingsClick)
                        .testTag("open_settings_gate_button"),
                    shape = SquareShape2,
                    color = CharcoalHigh,
                    border = BorderStroke(2.dp, NeonAqua)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            Icons.Rounded.Settings,
                            contentDescription = null,
                            tint = NeonAqua,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "OPEN APP SETTINGS",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonAqua,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Sharp, boxy Neo-Brutalist Square Bottom Dock inset 12.dp horizontally with 2.dp Neon Aqua border,
 * hard offset shadow, and exact 5 rectangular/square items:
 * HOME, REPORTS, Square Glossy Red (+) Button, AI, PROFILE.
 */
@Composable
private fun BrutalSquareBottomDock(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
    onCenterFabClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navInsets = WindowInsets.navigationBars.asPaddingValues()
    val fabInteraction = remember { MutableInteractionSource() }
    val fabPressed by fabInteraction.collectIsPressedAsState()
    val fabScale by animateFloatAsState(
        targetValue = if (fabPressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "brutalFabScale"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = 12.dp,
                end = 12.dp,
                bottom = navInsets.calculateBottomPadding() + 10.dp
            )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .padding(end = 4.dp, bottom = 4.dp)
                .neoBrutalShadow(offsetX = 4.dp, offsetY = 4.dp, color = Color.Black),
            shape = SquareShape2,
            color = CharcoalSurface,
            border = BorderStroke(2.dp, NeonAqua)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BrutalDockItem(
                    label = "HOME",
                    icon = Icons.Rounded.Home,
                    selected = activeTab == AppTab.HOME,
                    tag = "nav_home",
                    onClick = { onSelectTab(AppTab.HOME) },
                    modifier = Modifier.weight(1f)
                )
                BrutalDockItem(
                    label = "REPORTS",
                    icon = Icons.Rounded.Assessment,
                    selected = activeTab == AppTab.REPORTS,
                    tag = "nav_reports",
                    onClick = { onSelectTab(AppTab.REPORTS) },
                    modifier = Modifier.weight(1f)
                )

                // Square Glossy Red (+) Center Quick-Action Button
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .graphicsLayer {
                            scaleX = fabScale
                            scaleY = fabScale
                        }
                        .neoBrutalShadow(2.dp, 2.dp, Color.Black)
                        .border(2.dp, PureWhite.copy(alpha = 0.35f), SquareShape2)
                        .background(
                            Brush.verticalGradient(listOf(GlossyRedTop, GlossyRedBottom)),
                            SquareShape2
                        )
                        .clickable(
                            interactionSource = fabInteraction,
                            indication = null,
                            onClick = onCenterFabClick
                        )
                        .testTag("center_plus_fab"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.dp)
                            .align(Alignment.TopCenter)
                            .background(PureWhite.copy(alpha = 0.45f))
                    )
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Open quick actions",
                        tint = PureWhite,
                        modifier = Modifier.size(30.dp)
                    )
                }

                BrutalDockItem(
                    label = "AI",
                    icon = Icons.Rounded.AutoAwesome,
                    selected = activeTab == AppTab.AI,
                    tag = "nav_ai",
                    onClick = { onSelectTab(AppTab.AI) },
                    modifier = Modifier.weight(1f)
                )
                BrutalDockItem(
                    label = "PROFILE",
                    icon = Icons.Rounded.Person,
                    selected = activeTab == AppTab.PROFILE,
                    tag = "nav_profile",
                    onClick = { onSelectTab(AppTab.PROFILE) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BrutalDockItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    tag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .height(50.dp)
            .background(
                if (selected) NeonAqua.copy(alpha = 0.16f) else Color.Transparent,
                SquareShape2
            )
            .border(
                width = if (selected) 2.dp else 0.dp,
                color = if (selected) NeonAqua else Color.Transparent,
                shape = SquareShape2
            )
            .clickable(onClick = onClick)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) NeonAquaBright else CoolGrey,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
            color = if (selected) PureWhite else CoolGrey,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Bold,
            letterSpacing = 0.4.sp,
            maxLines = 1
        )
    }
}

package com.example

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.AltRoute
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.UserPreferencesRepository
import com.example.model.JourneyStatus
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.AppTab
import com.example.viewmodel.SheRouteViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: SheRouteViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (uiState.appAppearance) {
                "Dark Mode" -> true
                "Light Mode" -> false
                "High Contrast SheRoute Theme" -> true
                else -> systemDark
            }
            MyApplicationTheme(darkTheme = darkTheme) {
                SheRouteApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun SheRouteApp(viewModel: SheRouteViewModel = viewModel()) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val alerts by viewModel.alerts.collectAsStateWithLifecycle()
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()

    // System runtime location permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val fineGranted = permissions[android.Manifest.permission.ACCESS_FINE_LOCATION] ?: false
        val coarseGranted = permissions[android.Manifest.permission.ACCESS_COARSE_LOCATION] ?: false
        viewModel.setLocationPermissionGranted(fineGranted || coarseGranted)
    }

    // Initialize DataStore preferences & check initial location permission on launch
    LaunchedEffect(Unit) {
        viewModel.initializePreferences(UserPreferencesRepository(context.applicationContext))

        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        viewModel.setLocationPermissionGranted(fineGranted || coarseGranted)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SheRouteBackground)
    ) {
        if (uiState.showSettingsScreen) {
            // Dedicated Settings Screen
            SettingsScreen(
                currentCity = uiState.currentCity,
                onUpdateCity = { viewModel.updateCurrentCity(it) },
                safetyAlertsEnabled = uiState.mapFilterIncidents,
                onToggleSafetyAlerts = { viewModel.toggleMapFilter("incidents") },
                cctvEnabled = uiState.mapFilterCctv,
                onToggleCctv = { viewModel.toggleMapFilter("cctv") },
                lightingEnabled = uiState.mapFilterLighting,
                onToggleLighting = { viewModel.toggleMapFilter("lighting") },
                footTrafficEnabled = uiState.mapFilterFootTraffic,
                onToggleFootTraffic = { viewModel.toggleMapFilter("footTraffic") },
                metroEnabled = uiState.mapFilterSafeHavens,
                onToggleMetro = { viewModel.toggleMapFilter("safeHavens") },
                notificationsEnabled = uiState.safetyNotificationsEnabled,
                onToggleNotifications = { viewModel.toggleSafetyNotifications(it) },
                appUpdatesEnabled = uiState.appUpdatesEnabled,
                onToggleAppUpdates = { viewModel.toggleAppUpdates(it) },
                appAppearance = uiState.appAppearance,
                onSelectAppearance = { viewModel.setAppAppearance(it) },
                onRequestLocationPermissions = {
                    val permissionsList = mutableListOf(
                        android.Manifest.permission.ACCESS_FINE_LOCATION,
                        android.Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionsList.add(android.Manifest.permission.POST_NOTIFICATIONS)
                    }
                    permissionLauncher.launch(permissionsList.toTypedArray())
                },
                isLocationPermissionGranted = uiState.isLocationPermissionGranted,
                onBack = { viewModel.openSettingsScreen(false) }
            )
        } else if (!uiState.isLoggedIn) {
            // Authentication Pop-up Flow (Login / Sign Up / Forgot Password)
            AuthContainerScreen(
                currentAuthScreen = uiState.authScreenState,
                onNavigateAuthScreen = { viewModel.setAuthScreenState(it) },
                onLoginSuccess = { name, emailOrPhone, rememberMe ->
                    viewModel.loginUser(name, emailOrPhone, rememberMe)
                }
            )
        } else {
            // Logged-in App Flow
            AnimatedContent(
                targetState = uiState.isFrontScreenVisible,
                transitionSpec = {
                    if (!targetState) {
                        (slideInVertically(animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.82f, stiffness = 350f)) { it / 3 } + fadeIn(animationSpec = androidx.compose.animation.core.tween(450)))
                            .togetherWith(
                                slideOutVertically(animationSpec = androidx.compose.animation.core.tween(350)) { -it / 4 } + fadeOut(animationSpec = androidx.compose.animation.core.tween(300))
                            )
                    } else {
                        (slideInVertically(animationSpec = androidx.compose.animation.core.spring(dampingRatio = 0.82f, stiffness = 350f)) { -it / 3 } + fadeIn(animationSpec = androidx.compose.animation.core.tween(450)))
                            .togetherWith(
                                slideOutVertically(animationSpec = androidx.compose.animation.core.tween(350)) { it / 4 } + fadeOut(animationSpec = androidx.compose.animation.core.tween(300))
                            )
                    }
                },
                label = "front_screen_cross_fade"
            ) { isFrontVisible ->
                if (isFrontVisible) {
                    SheRouteFrontScreen(
                        userName = uiState.userName,
                        onSelectMode = { mode ->
                            viewModel.selectTravelMode(mode)
                        },
                        onOpenProfile = {
                            viewModel.showFrontScreen(show = false)
                            viewModel.setTab(AppTab.PROFILE)
                        }
                    )
                } else {
                    Scaffold(
                        bottomBar = {
                            SheRouteBottomNavBar(
                                currentTab = uiState.currentTab
                            ) { viewModel.setTab(it) }
                        },
                        containerColor = SheRouteBackground,
                        contentWindowInsets = WindowInsets.safeDrawing
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            when (uiState.currentTab) {
                                AppTab.HOME -> {
                                    HomeScreen(
                                        uiState = uiState,
                                        alerts = alerts,
                                        onNavigateTab = { viewModel.setTab(it) },
                                        onOpenExplainableScore = { viewModel.toggleExplainableScoreDialog(show = true) },
                                        onOpenTimeRisk = { viewModel.toggleTimeRiskDialog(show = true) },
                                        onStartSharing = { viewModel.startLiveJourney() },
                                        onOpenReportDialog = { viewModel.toggleReportDialog(show = true) },
                                        onOpenFrontScreen = { viewModel.showFrontScreen(show = true) }
                                    )
                                }
                                AppTab.ROUTES -> {
                                    RoutesScreen(
                                        uiState = uiState,
                                        onSelectRoute = { viewModel.selectRoute(it) },
                                        onSelectMode = { viewModel.selectTravelMode(it) },
                                        onStartNavigation = { route ->
                                            viewModel.startLiveJourney(route)
                                        },
                                        onOpenExplainableScore = { viewModel.toggleExplainableScoreDialog(true) },
                                        onOpenTimeRisk = { viewModel.toggleTimeRiskDialog(true) },
                                        onUpdateLocations = { origin, dest ->
                                            viewModel.setLocations(origin, dest)
                                        },
                                        onOpenFrontScreen = { viewModel.showFrontScreen(show = true) }
                                    )
                                }
                                AppTab.MAP -> {
                                    SafetyMapScreen(
                                        uiState = uiState,
                                        alerts = alerts,
                                        onToggleFilter = { viewModel.toggleMapFilter(it) },
                                        onSelectPin = { viewModel.selectMapPin(it) },
                                        onStartNavigationToHaven = { haven ->
                                            viewModel.setLocations(uiState.originLocation, haven.name)
                                            viewModel.setTab(AppTab.ROUTES)
                                        }
                                    )
                                }
                                AppTab.AI_CHAT -> {
                                    AiChatScreen(
                                        uiState = uiState,
                                        onSendMessage = { viewModel.sendChatMessage(it) }
                                    )
                                }
                                AppTab.PROFILE -> {
                                    ProfileScreen(
                                        uiState = uiState,
                                        contacts = contacts,
                                        onAddContact = { name, rel, phone ->
                                            viewModel.addEmergencyContact(name, rel, phone)
                                        },
                                        onEditContact = { id, name, rel, phone ->
                                            viewModel.editEmergencyContact(id, name, rel, phone)
                                        },
                                        onRemoveContact = { id ->
                                            viewModel.removeEmergencyContact(id)
                                        },
                                        onTriggerSos = { viewModel.triggerSosAlert("Manual SOS dispatched from Profile") },
                                        onUpdateUserName = { newName ->
                                            viewModel.setUserName(newName)
                                        },
                                        onOpenSettings = {
                                            viewModel.openSettingsScreen(true)
                                        },
                                        onLogout = { viewModel.logoutUser() }
                                    )
                                }
                            }

                            // Floating Live Journey Banner/Sheet when tracking is active
                            AnimatedVisibility(
                                visible = uiState.liveJourney.status != JourneyStatus.IDLE,
                                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                                modifier = Modifier.align(Alignment.BottomCenter)
                            ) {
                                LiveJourneySimulationSheet(
                                    journeyState = uiState.liveJourney,
                                    onSimulateDeviation = { viewModel.triggerSimulatedDeviation() },
                                    onCancelDeviation = { viewModel.cancelDeviationAlert() },
                                    onTriggerSos = { viewModel.triggerSosAlert("Emergency Triggered during Live Trip") },
                                    onTriggerFakeCall = { viewModel.toggleFakeCall(true) },
                                    onEndJourney = { viewModel.stopLiveJourney() }
                                )
                            }
                        }
                    }
                }
            }

            // --- Dialogs and Overlays ---
            if (uiState.showExplainableScoreDialog) {
                ExplainableRiskDialog(
                    score = uiState.currentSafetyScore,
                    factors = uiState.explainableFactors,
                    onDismiss = { viewModel.toggleExplainableScoreDialog(false) }
                )
            }

            if (uiState.showTimeRiskDialog) {
                TimeRiskDialog(
                    predictions = uiState.hourlyPredictions,
                    selectedHour = uiState.selectedHour,
                    onHourSelected = { viewModel.selectHour(it) },
                    onDismiss = { viewModel.toggleTimeRiskDialog(false) }
                )
            }

            if (uiState.showReportDialog) {
                ReportIncidentDialog(
                    onDismiss = { viewModel.toggleReportDialog(false) },
                    onSubmit = { title, location, riskLevel, type, description ->
                        viewModel.submitReport(title, location, riskLevel, type, description)
                    }
                )
            }

            if (uiState.showFakeCallScreen) {
                FakeCallScreen(
                    callerName = "Dad",
                    onDismiss = { viewModel.toggleFakeCall(false) }
                )
            }

            if (uiState.showSosSuccessDialog) {
                AlertDialog(
                    onDismissRequest = { viewModel.dismissSosDialog() },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Sos,
                            contentDescription = null,
                            tint = Color(0xFFE53935),
                            modifier = Modifier.size(36.dp)
                        )
                    },
                    title = {
                        Text(
                            text = "Emergency SOS Dispatched!",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC62828)
                        )
                    },
                    text = {
                        Text(
                            text = uiState.lastDispatchedSosMessage ?: "Emergency SOS alert and live GPS tracking link dispatched to your trusted contacts and local police hotline (112).",
                            fontSize = 13.5.sp,
                            color = TextDark,
                            lineHeight = 18.sp
                        )
                    },
                    confirmButton = {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    try {
                                        val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                                            data = Uri.parse("tel:112")
                                        }
                                        context.startActivity(dialIntent)
                                    } catch (e: Exception) { }
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFC62828)),
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE53935))
                            ) {
                                Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Call 112")
                            }
                            Button(
                                onClick = { viewModel.dismissSosDialog() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                            ) {
                                Text("Close")
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun SheRouteBottomNavBar(
    currentTab: AppTab,
    onTabSelected: (AppTab) -> Unit
) {
    Surface(
        color = Color.White,
        shadowElevation = 8.dp,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SheRouteNavItem(
                icon = Icons.Default.Home,
                label = "Home",
                isSelected = currentTab == AppTab.HOME,
                onClick = { onTabSelected(AppTab.HOME) },
                testTag = "nav_home"
            )
            SheRouteNavItem(
                icon = Icons.AutoMirrored.Filled.AltRoute,
                label = "Routes",
                isSelected = currentTab == AppTab.ROUTES,
                onClick = { onTabSelected(AppTab.ROUTES) },
                testTag = "nav_routes"
            )
            SheRouteNavItem(
                icon = Icons.Default.Map,
                label = "Map",
                isSelected = currentTab == AppTab.MAP,
                onClick = { onTabSelected(AppTab.MAP) },
                testTag = "nav_map"
            )
            SheRouteNavItem(
                icon = Icons.Default.Security,
                label = "Safety Tips",
                isSelected = currentTab == AppTab.AI_CHAT,
                onClick = { onTabSelected(AppTab.AI_CHAT) },
                testTag = "nav_ai_chat"
            )
            SheRouteNavItem(
                icon = Icons.Default.PersonOutline,
                label = "Profile",
                isSelected = currentTab == AppTab.PROFILE,
                onClick = { onTabSelected(AppTab.PROFILE) },
                testTag = "nav_profile"
            )
        }
    }
}

@Composable
private fun SheRouteNavItem(
    icon: ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val tintColor = if (isSelected) SheRoutePrimary else Color(0xFF9E9E9E)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tintColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = tintColor
        )
    }
}

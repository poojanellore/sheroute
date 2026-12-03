package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SheRouteBackground
import com.example.ui.theme.SheRouteCardPink
import com.example.ui.theme.SheRoutePrimary
import com.example.ui.theme.SheRoutePrimaryDark
import com.example.ui.theme.TextDark
import com.example.ui.theme.TextMuted

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    currentCity: String = "Chennai, Tamil Nadu",
    onUpdateCity: (String) -> Unit = {},
    safetyAlertsEnabled: Boolean = true,
    onToggleSafetyAlerts: (Boolean) -> Unit = {},
    cctvEnabled: Boolean = true,
    onToggleCctv: (Boolean) -> Unit = {},
    lightingEnabled: Boolean = true,
    onToggleLighting: (Boolean) -> Unit = {},
    footTrafficEnabled: Boolean = true,
    onToggleFootTraffic: (Boolean) -> Unit = {},
    metroEnabled: Boolean = true,
    onToggleMetro: (Boolean) -> Unit = {},
    notificationsEnabled: Boolean = true,
    onToggleNotifications: (Boolean) -> Unit = {},
    appUpdatesEnabled: Boolean = false,
    onToggleAppUpdates: (Boolean) -> Unit = {},
    appAppearance: String = "Dark Mode (System Default)",
    onSelectAppearance: (String) -> Unit = {},
    onRequestLocationPermissions: () -> Unit = {},
    isLocationPermissionGranted: Boolean = false,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var showCityDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showAppearanceDialog by remember { mutableStateOf(false) }
    var selectedLanguage by remember { mutableStateOf("English") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SheRouteBackground)
            .statusBarsPadding()
    ) {
        // --- Top Bar: Back Arrow, "Settings", Subtitle ---
        Surface(
            color = Color.White,
            shadowElevation = 1.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = TextDark
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Settings",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                }
                Text(
                    text = "Customize your experience for a safer ${currentCity.substringBefore(",")}.",
                    fontSize = 12.5.sp,
                    color = TextMuted,
                    modifier = Modifier.padding(start = 48.dp)
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 16.dp)
        ) {
            // --- Current City Banner Card ---
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF0F5)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFD9E4)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(SheRouteCardPink),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = null,
                            tint = SheRoutePrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Current City",
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Text(
                            text = currentCity,
                            fontSize = 12.5.sp,
                            color = TextMuted
                        )
                    }

                    OutlinedButton(
                        onClick = { showCityDialog = true },
                        shape = RoundedCornerShape(20.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SheRoutePrimary),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFF80AB)),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Change", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                                contentDescription = null,
                                modifier = Modifier.size(10.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- SAFETY PREFERENCES SECTION ---
            SettingsSectionHeader(title = "SAFETY PREFERENCES")

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    SettingsToggleItem(
                        icon = Icons.Default.Shield,
                        iconBg = Color(0xFFFFEBEE),
                        iconTint = SheRoutePrimary,
                        title = "Safety Alerts",
                        subtitle = "Get notified about unsafe areas",
                        checked = safetyAlertsEnabled,
                        onCheckedChange = onToggleSafetyAlerts
                    )
                    HorizontalDivider(color = Color(0xFFF5EBF0))

                    SettingsToggleItem(
                        icon = Icons.Default.PhotoCamera,
                        iconBg = Color(0xFFE3F2FD),
                        iconTint = Color(0xFF1976D2),
                        title = "CCTV Locations",
                        subtitle = "Show CCTV cameras on map",
                        checked = cctvEnabled,
                        onCheckedChange = onToggleCctv
                    )
                    HorizontalDivider(color = Color(0xFFF5EBF0))

                    SettingsToggleItem(
                        icon = Icons.Default.Lightbulb,
                        iconBg = Color(0xFFFFF8E1),
                        iconTint = Color(0xFFFFA000),
                        title = "Street Lighting",
                        subtitle = "Show well-lit streets on map",
                        checked = lightingEnabled,
                        onCheckedChange = onToggleLighting
                    )
                    HorizontalDivider(color = Color(0xFFF5EBF0))

                    SettingsToggleItem(
                        icon = Icons.Default.Groups,
                        iconBg = Color(0xFFEDE7F6),
                        iconTint = Color(0xFF512DA8),
                        title = "Foot Traffic",
                        subtitle = "Show live foot traffic levels",
                        checked = footTrafficEnabled,
                        onCheckedChange = onToggleFootTraffic
                    )
                    HorizontalDivider(color = Color(0xFFF5EBF0))

                    SettingsToggleItem(
                        icon = Icons.Default.DirectionsSubway,
                        iconBg = Color(0xFFE8F5E9),
                        iconTint = Color(0xFF388E3C),
                        title = "Metro / Railway",
                        subtitle = "Show metro and railway stations",
                        checked = metroEnabled,
                        onCheckedChange = onToggleMetro
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- NOTIFICATIONS SECTION ---
            SettingsSectionHeader(title = "NOTIFICATIONS")

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    SettingsToggleItem(
                        icon = Icons.Default.Notifications,
                        iconBg = Color(0xFFFFEBEE),
                        iconTint = Color(0xFFD32F2F),
                        title = "Safety Notifications",
                        subtitle = "Get alerts about high risk areas",
                        checked = notificationsEnabled,
                        onCheckedChange = onToggleNotifications
                    )
                    HorizontalDivider(color = Color(0xFFF5EBF0))

                    SettingsToggleItem(
                        icon = Icons.Default.Campaign,
                        iconBg = Color(0xFFE1F5FE),
                        iconTint = Color(0xFF0288D1),
                        title = "App Updates",
                        subtitle = "Get notified about new features",
                        checked = appUpdatesEnabled,
                        onCheckedChange = onToggleAppUpdates
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // --- APP SETTINGS SECTION ---
            SettingsSectionHeader(title = "APP SETTINGS")

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    SettingsNavigationItem(
                        icon = Icons.Default.Language,
                        iconBg = Color(0xFFF3E5F5),
                        iconTint = Color(0xFF7B1FA2),
                        title = "Language",
                        subtitle = selectedLanguage,
                        onClick = { showLanguageDialog = true }
                    )
                    HorizontalDivider(color = Color(0xFFF5EBF0))

                    SettingsNavigationItem(
                        icon = Icons.Default.Bedtime,
                        iconBg = Color(0xFFFFF3E0),
                        iconTint = Color(0xFFF57C00),
                        title = "Appearance",
                        subtitle = appAppearance,
                        onClick = { showAppearanceDialog = true }
                    )
                    HorizontalDivider(color = Color(0xFFF5EBF0))

                    SettingsNavigationItem(
                        icon = Icons.Default.NearMe,
                        iconBg = Color(0xFFE8F5E9),
                        iconTint = Color(0xFF2E7D32),
                        title = "Location Permissions",
                        subtitle = if (isLocationPermissionGranted) "Access Granted • Tap for Phone Settings" else "Allow location access for better routes",
                        onClick = {
                            onRequestLocationPermissions()
                            // Also offer direct button to open phone system settings
                            try {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                                context.startActivity(intent)
                            } catch (e: Exception) { }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(30.dp))
        }
    }

    // --- City Selector Dialog ---
    if (showCityDialog) {
        AlertDialog(
            onDismissRequest = { showCityDialog = false },
            title = { Text("Select Your City", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    listOf(
                        "Chennai, Tamil Nadu",
                        "Bengaluru, Karnataka",
                        "Mumbai, Maharashtra",
                        "Delhi NCR",
                        "Hyderabad, Telangana"
                    ).forEach { city ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onUpdateCity(city)
                                    showCityDialog = false
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp)
                        ) {
                            Text(
                                text = city,
                                fontSize = 14.sp,
                                fontWeight = if (city == currentCity) FontWeight.Bold else FontWeight.Normal,
                                color = if (city == currentCity) SheRoutePrimary else TextDark,
                                modifier = Modifier.weight(1f)
                            )
                            if (city == currentCity) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = SheRoutePrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        HorizontalDivider(color = Color(0xFFF0E0E8))
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showCityDialog = false }) {
                    Text("Close", color = TextMuted)
                }
            }
        )
    }

    // --- Language Selector Dialog ---
    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            title = { Text("App Language", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    listOf("English", "Tamil (தமிழ்)", "Hindi (हिंदी)", "Telugu (తెలుగు)").forEach { lang ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedLanguage = lang
                                    showLanguageDialog = false
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp)
                        ) {
                            Text(
                                text = lang,
                                fontSize = 14.sp,
                                color = TextDark,
                                modifier = Modifier.weight(1f)
                            )
                            if (lang.startsWith("English")) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = SheRoutePrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showLanguageDialog = false }) { Text("Cancel", color = TextMuted) }
            }
        )
    }

    // --- Appearance Selector Dialog ---
    if (showAppearanceDialog) {
        AlertDialog(
            onDismissRequest = { showAppearanceDialog = false },
            title = { Text("App Appearance", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    listOf("Light Mode", "Dark Mode", "Dark Mode (System Default)", "High Contrast SheRoute Theme").forEach { mode ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectAppearance(mode)
                                    showAppearanceDialog = false
                                }
                                .padding(vertical = 10.dp, horizontal = 8.dp)
                        ) {
                            Text(
                                text = mode,
                                fontSize = 14.sp,
                                color = TextDark,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showAppearanceDialog = false }) { Text("Cancel", color = TextMuted) }
            }
        )
    }
}

@Composable
private fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        color = SheRoutePrimaryDark,
        letterSpacing = 0.8.sp,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsToggleItem(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            Text(
                text = subtitle,
                fontSize = 11.5.sp,
                color = TextMuted
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = SheRoutePrimary,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = Color(0xFFE0E0E0)
            )
        )
    }
}

@Composable
private fun SettingsNavigationItem(
    icon: ImageVector,
    iconBg: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextDark
            )
            Text(
                text = subtitle,
                fontSize = 11.5.sp,
                color = TextMuted
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
            contentDescription = null,
            tint = TextMuted,
            modifier = Modifier.size(14.dp)
        )
    }
}

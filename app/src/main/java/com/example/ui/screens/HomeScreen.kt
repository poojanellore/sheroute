package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.SafetyAlert
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.AppTab
import com.example.viewmodel.UiState

@Composable
fun HomeScreen(
    uiState: UiState,
    alerts: List<SafetyAlert>,
    onNavigateTab: (AppTab) -> Unit,
    onOpenExplainableScore: () -> Unit,
    onOpenTimeRisk: () -> Unit,
    onStartSharing: () -> Unit,
    onOpenReportDialog: () -> Unit,
    onOpenFrontScreen: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SheRouteBackground)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // --- Top Bar matching Page 2 UI ---
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, bottom = 12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onOpenFrontScreen() }
            ) {
                SheRouteLogo(logoSize = 46.dp)
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "SheRoute",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = SheRoutePrimary
                    )
                    Text(
                        text = "Your Safety. Our Priority.",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Mode selector pill
                Surface(
                    color = SheRouteCardPink,
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFDDE6)),
                    modifier = Modifier
                        .clickable { onOpenFrontScreen() }
                        .padding(end = 8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Mode: ${uiState.selectedTravelMode.title}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = SheRoutePrimary
                        )
                    }
                }

                IconButton(
                    onClick = { onNavigateTab(AppTab.PROFILE) },
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .testTag("profile_top_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.PersonOutline,
                        contentDescription = "Profile",
                        tint = TextDark,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // --- Alert Banner: Stay Aware ---
        Surface(
            color = SheRouteCardPink,
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFDDE6)),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenTimeRisk() }
                .testTag("stay_aware_banner")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFF80AB)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PriorityHigh,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Stay Aware",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = TextDark
                    )
                    Text(
                        text = "Safety conditions change with time.\nCheck the safest route before you go.",
                        fontSize = 12.sp,
                        color = TextMuted,
                        lineHeight = 16.sp
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForwardIos,
                    contentDescription = "Open Time Advice",
                    tint = TextMuted,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- 4 Quick Action Cards in a horizontal row ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QuickActionButton(
                icon = Icons.Default.LocationOn,
                iconTint = Color(0xFFE91E63),
                iconBg = Color(0xFFFFF0F4),
                label = "Find\nSafe Route",
                onClick = { onNavigateTab(AppTab.ROUTES) },
                modifier = Modifier.weight(1f),
                testTag = "quick_action_find_route"
            )
            QuickActionButton(
                icon = Icons.Default.Schedule,
                iconTint = Color(0xFF5E35B1),
                iconBg = Color(0xFFEDE7F6),
                label = "Best Time\nto Travel",
                onClick = onOpenTimeRisk,
                modifier = Modifier.weight(1f),
                testTag = "quick_action_best_time"
            )
            QuickActionButton(
                icon = Icons.Default.Shield,
                iconTint = Color(0xFF673AB7),
                iconBg = Color(0xFFEDE7F6),
                label = "Safety\nScore Map",
                onClick = { onNavigateTab(AppTab.MAP) },
                modifier = Modifier.weight(1f),
                testTag = "quick_action_score_map"
            )
            QuickActionButton(
                icon = Icons.Default.Share,
                iconTint = Color(0xFFE91E63),
                iconBg = Color(0xFFFFF0F4),
                label = "Journey\nShare",
                onClick = onStartSharing,
                modifier = Modifier.weight(1f),
                testTag = "quick_action_journey_share"
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- Your Safety Score Card ---
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onOpenExplainableScore() }
                .testTag("safety_score_card")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(16.dp)
            ) {
                // Circular score badge
                SafetyScoreDial(score = uiState.currentSafetyScore, size = 62.dp)

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1.2f)) {
                    Text(
                        text = "Your Safety Score",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "${uiState.currentSafetyScore}/100",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        ScoreStatusBadge(status = uiState.safetyScoreRating)
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = uiState.safetyScoreSubtitle,
                        fontSize = 11.5.sp,
                        color = TextMuted
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.weight(0.9f)
                ) {
                    Icon(
                        imageVector = Icons.Default.SignalCellularAlt,
                        contentDescription = null,
                        tint = SafetyScorePurple,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiState.safetyPercentileText,
                        fontSize = 11.sp,
                        color = TextMuted,
                        lineHeight = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // --- AI Recommendation Card ---
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SheRouteCardPurple),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ai_recommendation_card")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEDE7F6)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = SafetyScorePurple,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI Recommendation",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Leave by 7:15 PM for the safest journey.\nRisk increases after 8:30 PM.",
                        fontSize = 12.sp,
                        color = TextMuted,
                        lineHeight = 16.sp
                    )
                }
                TextButton(
                    onClick = onOpenTimeRisk,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                    modifier = Modifier.testTag("ai_view_details_button")
                ) {
                    Text(
                        text = "View Details >",
                        color = SheRoutePrimary,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // --- Live Journey Protection Card ---
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("live_journey_protection_card")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFFEBEE)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = null,
                        tint = SheRoutePrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Live Journey Protection",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Share your live location and get alerts if you deviate or face delays.",
                        fontSize = 12.sp,
                        color = TextMuted,
                        lineHeight = 16.sp
                    )
                }
                Button(
                    onClick = onStartSharing,
                    colors = ButtonDefaults.buttonColors(containerColor = SheRoutePrimary),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(36.dp)
                        .testTag("start_sharing_button")
                ) {
                    Text(
                        text = "Start Sharing",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // --- Recent Safety Updates Section ---
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Recent Safety Updates",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = TextDark
            )
            TextButton(
                onClick = onOpenReportDialog,
                contentPadding = PaddingValues(0.dp),
                modifier = Modifier.testTag("view_all_updates_button")
            ) {
                Text(
                    text = "Report Incident +",
                    color = SheRoutePrimary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        alerts.take(4).forEach { alert ->
            SafetyUpdateItem(alert = alert, onClick = { onNavigateTab(AppTab.MAP) })
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(80.dp))
    }
}

@Composable
private fun QuickActionButton(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier
            .height(98.dp)
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = TextDark,
                lineHeight = 13.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun SafetyUpdateItem(
    alert: SafetyAlert,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            val (icon, iconBg, iconTint) = when (alert.type) {
                "CRIME" -> Triple(Icons.Default.Notifications, Color(0xFFFFEBEE), Color(0xFFE53935))
                "LIGHTING" -> Triple(Icons.Default.Lightbulb, Color(0xFFFFF3E0), Color(0xFFFB8C00))
                "CROWD" -> Triple(Icons.Default.Groups, Color(0xFFEDE7F6), SafetyScorePurple)
                else -> Triple(Icons.Default.Shield, Color(0xFFE8F5E9), Color(0xFF43A047))
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = alert.title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = TextDark
                )
                Text(
                    text = alert.location,
                    fontSize = 11.5.sp,
                    color = TextMuted
                )
            }

            RiskLevelBadge(riskLevel = alert.riskLevel)
        }
    }
}
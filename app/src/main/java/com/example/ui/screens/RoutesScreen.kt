package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RiskLevel
import com.example.model.RouteOption
import com.example.model.RouteSegment
import com.example.ui.components.RiskLevelBadge
import com.example.ui.components.SafetyScoreDial
import com.example.ui.theme.*
import com.example.model.TravelMode
import com.example.viewmodel.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutesScreen(
    uiState: UiState,
    onSelectRoute: (RouteOption) -> Unit,
    onSelectMode: (TravelMode) -> Unit = {},
    onStartNavigation: (RouteOption) -> Unit,
    onOpenExplainableScore: () -> Unit,
    onOpenTimeRisk: () -> Unit,
    onUpdateLocations: (String, String) -> Unit,
    onOpenFrontScreen: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var originText by remember(uiState.originLocation) { mutableStateOf(uiState.originLocation) }
    var destText by remember(uiState.destinationLocation) { mutableStateOf(uiState.destinationLocation) }
    var showSegmentDetails by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SheRouteBackground)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 90.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Safest Route Navigation",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    Text(
                        text = "Optimized for personal safety, visibility, and foot traffic",
                        fontSize = 12.5.sp,
                        color = TextMuted
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SheRouteCardPink,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFFDDE6)),
                    modifier = Modifier.clickable { onOpenFrontScreen() }
                ) {
                    Text(
                        text = "Front Screen ↩",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = SheRoutePrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Transport Mode Selection Bar (Cab, Auto, Public Bus, Bike)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TravelMode.entries.forEach { mode ->
                    val isSelected = uiState.selectedTravelMode == mode
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (isSelected) SheRoutePrimary else Color.White,
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isSelected) SheRoutePrimary else Color(0xFFFFD9E4)
                        ),
                        shadowElevation = if (isSelected) 2.dp else 0.5.dp,
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { onSelectMode(mode) }
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text(
                                text = mode.title,
                                fontSize = 12.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) Color.White else TextDark
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Location Input Box
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.TripOrigin,
                            contentDescription = null,
                            tint = Color(0xFF43A047),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        OutlinedTextField(
                            value = originText,
                            onValueChange = {
                                originText = it
                                onUpdateLocations(originText, destText)
                            },
                            placeholder = { Text("Starting location", fontSize = 13.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SheRoutePrimary,
                                unfocusedBorderColor = Color(0xFFE0E0E0)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("origin_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Place,
                            contentDescription = null,
                            tint = SheRoutePrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        OutlinedTextField(
                            value = destText,
                            onValueChange = {
                                destText = it
                                onUpdateLocations(originText, destText)
                            },
                            placeholder = { Text("Destination", fontSize = 13.sp) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SheRoutePrimary,
                                unfocusedBorderColor = Color(0xFFE0E0E0)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("destination_input")
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Departure timing button
                    Surface(
                        color = SheRouteCardPink,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenTimeRisk() }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = null,
                                tint = SheRoutePrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Departure: 7:15 PM (AI Recommended Window)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SheRoutePrimaryDark
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Text("Change", fontSize = 11.5.sp, color = SheRoutePrimary)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Route Options (${uiState.routes.size} found)",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = TextDark
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        // Route Options List
        items(uiState.routes) { route ->
            val isSelected = uiState.selectedRoute?.id == route.id
            RouteOptionCard(
                route = route,
                isSelected = isSelected,
                onSelect = { onSelectRoute(route) },
                onStartNav = { onStartNavigation(route) },
                onOpenExplainable = onOpenExplainableScore
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Selected Route Segment Breakdown
        if (uiState.selectedRoute != null) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Safety Breakdown by Street Segment",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextDark
                    )
                    TextButton(onClick = { showSegmentDetails = !showSegmentDetails }) {
                        Text(
                            text = if (showSegmentDetails) "Hide" else "Show",
                            color = SheRoutePrimary,
                            fontSize = 12.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
            }

            if (showSegmentDetails) {
                items(uiState.selectedRoute.segments) { segment ->
                    SegmentSafetyItem(segment = segment)
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun RouteOptionCard(
    route: RouteOption,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onStartNav: () -> Unit,
    onOpenExplainable: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = if (isSelected) androidx.compose.foundation.BorderStroke(2.dp, SheRoutePrimary) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 3.dp else 1.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect() }
            .testTag("route_option_${route.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Route Tag badge
                Surface(
                    color = if (route.tag == "AI RECOMMENDED") SheRouteCardPink else if (route.tag == "FASTEST") Color(0xFFFFF3E0) else Color(0xFFEDE7F6),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = route.tag,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (route.tag == "AI RECOMMENDED") SheRoutePrimaryDark else if (route.tag == "FASTEST") Color(0xFFE65100) else SafetyScorePurple,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }

                RiskLevelBadge(riskLevel = route.riskLevel)
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                SafetyScoreDial(score = route.safetyScore, size = 52.dp)
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = route.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = TextDark
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${route.durationMinutes} min • ${route.distanceKm} km",
                        fontSize = 13.sp,
                        color = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Advantages / Warnings
            route.mainAdvantages.forEach { adv ->
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF43A047),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = adv, fontSize = 12.sp, color = TextDark)
                }
            }

            route.riskWarnings.forEach { warn ->
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.padding(vertical = 2.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = null,
                        tint = Color(0xFFE53935),
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = warn, fontSize = 12.sp, color = Color(0xFFC62828))
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onOpenExplainable,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SheRoutePrimary),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Insights,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Risk Factors", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = {
                        onStartNav()
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SheRoutePrimary),
                    modifier = Modifier
                        .weight(1.2f)
                        .height(42.dp)
                        .testTag("start_nav_button_${route.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Navigation,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Start Safe Trip", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun SegmentSafetyItem(segment: RouteSegment) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = segment.streetName,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.5.sp,
                    color = TextDark,
                    modifier = Modifier.weight(1f)
                )
                RiskLevelBadge(riskLevel = segment.riskLevel)
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("💡 ${segment.lightingRating}", fontSize = 11.5.sp, color = TextMuted)
                Text("🚶 Foot traffic: ${segment.footTrafficLevel}", fontSize = 11.5.sp, color = TextMuted)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("🛡️ ${segment.historicalIncidentRate}", fontSize = 11.sp, color = if (segment.riskLevel == RiskLevel.HIGH) Color(0xFFC62828) else Color(0xFF2E7D32))
        }
    }
}
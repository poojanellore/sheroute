package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.SafeHaven
import com.example.model.SafetyAlert
import com.example.ui.components.RiskLevelBadge
import com.example.ui.theme.*
import com.example.viewmodel.UiState
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*

fun launchGoogleMapsNavigation(context: Context, origin: String, destination: String) {
    val cleanOrigin = origin.ifBlank { "Guindy, Chennai" }
    val cleanDest = destination.ifBlank { "Valluvar Kottam, Chennai" }
    val mapsUrl = "https://www.google.com/maps/dir/?api=1&origin=${Uri.encode(cleanOrigin)}&destination=${Uri.encode(cleanDest)}&travelmode=walking"
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(mapsUrl)).apply {
            setPackage("com.google.android.apps.maps")
        }
        context.startActivity(intent)
    } catch (e: Exception) {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(mapsUrl)))
    }
}

@Composable
fun SafetyMapScreen(
    uiState: UiState,
    alerts: List<SafetyAlert>,
    onToggleFilter: (String) -> Unit,
    onSelectPin: (String?) -> Unit,
    onStartNavigationToHaven: (SafeHaven) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var searchText by remember { mutableStateOf("") }
    var useGoogleMapsSdk by remember { mutableStateOf(false) }

    // Map Transform state for pinch-zoom and pan
    var zoomScale by remember { mutableFloatStateOf(1.0f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    val selectedHaven = uiState.safeHavens.find { it.id == uiState.selectedMapPinId }
    val selectedAlert = alerts.find { it.id == uiState.selectedMapPinId }
    val primaryRoute = uiState.selectedRoute ?: uiState.routes.firstOrNull()

    // Google Maps State
    val chennaiCenter = remember { LatLng(13.0450, 80.2400) }
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(chennaiCenter, 12f)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFEBF2F7))
    ) {
        if (useGoogleMapsSdk) {
            // Live Google Maps Compose View
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(isMyLocationEnabled = false),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = false,
                    compassEnabled = true,
                    mapToolbarEnabled = false
                )
            ) {
                if (uiState.mapFilterSafeHavens) {
                    uiState.safeHavens.forEach { haven ->
                        val pos = haven.latLng ?: LatLng(13.0531, 80.2415)
                        Marker(
                            state = MarkerState(position = pos),
                            title = haven.name,
                            snippet = "${haven.type} • 24/7 Protected",
                            onClick = {
                                onSelectPin(haven.id)
                                true
                            }
                        )
                    }
                }

                if (uiState.mapFilterIncidents) {
                    alerts.forEach { alert ->
                        val pos = alert.latLng ?: LatLng(13.0600, 80.2500)
                        Marker(
                            state = MarkerState(position = pos),
                            title = alert.title,
                            snippet = alert.location,
                            onClick = {
                                onSelectPin(alert.id)
                                true
                            }
                        )
                    }
                }

                val route = primaryRoute
                if (route != null && route.latLngPoints.isNotEmpty()) {
                    Polyline(
                        points = route.latLngPoints,
                        color = Color(0xFFE53935),
                        width = 12f
                    )
                }
            }
        } else {
            // Light, HD Realistic Interactive Chennai Safety Map View
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newZoom = (zoomScale * zoom).coerceIn(0.85f, 4.5f)
                            val newPan = Offset(panOffset.x + pan.x, panOffset.y + pan.y)
                            zoomScale = newZoom
                            panOffset = newPan
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures { tapOffset ->
                            val w = size.width
                            val h = size.height
                            val tappedHaven = uiState.safeHavens.firstOrNull { haven ->
                                val px = (haven.coordinate.first * w) * zoomScale + panOffset.x
                                val py = (haven.coordinate.second * h) * zoomScale + panOffset.y
                                kotlin.math.hypot(tapOffset.x - px, tapOffset.y - py) < 80f
                            }
                            if (tappedHaven != null) {
                                onSelectPin(tappedHaven.id)
                            } else {
                                val tappedAlert = alerts.firstOrNull { alert ->
                                    alert.coordinates?.let {
                                        val px = (it.first * w) * zoomScale + panOffset.x
                                        val py = (it.second * h) * zoomScale + panOffset.y
                                        kotlin.math.hypot(tapOffset.x - px, tapOffset.y - py) < 80f
                                    } ?: false
                                }
                                onSelectPin(tappedAlert?.id)
                            }
                        }
                    }
            ) {
                // Layer 1: High-Definition Detailed Map Graphic
                Image(
                    painter = painterResource(id = R.drawable.chennai_detailed_map),
                    contentDescription = "Chennai High-Definition Safety Map",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = zoomScale,
                            scaleY = zoomScale,
                            translationX = panOffset.x,
                            translationY = panOffset.y
                        )
                )

                // Layer 2: Safety Overlays, Route Polyline & Markers
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer(
                            scaleX = zoomScale,
                            scaleY = zoomScale,
                            translationX = panOffset.x,
                            translationY = panOffset.y
                        )
                ) {
                    val w = size.width
                    val h = size.height

                    // Safe Havens Pulsing Circles
                    if (uiState.mapFilterSafeHavens) {
                        uiState.safeHavens.forEach { haven ->
                            val cx = haven.coordinate.first * w
                            val cy = haven.coordinate.second * h
                            drawCircle(
                                color = Color(0xFF43A047).copy(alpha = 0.20f),
                                radius = 45f,
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                color = Color(0xFF43A047),
                                radius = 8f,
                                center = Offset(cx, cy)
                            )
                        }
                    }

                    // Risk Zones Red Circles
                    if (uiState.mapFilterIncidents) {
                        alerts.forEach { alert ->
                            alert.coordinates?.let { (rx, ry) ->
                                val cx = rx * w
                                val cy = ry * h
                                drawCircle(
                                    color = Color(0xFFE53935).copy(alpha = 0.25f),
                                    radius = 60f,
                                    center = Offset(cx, cy)
                                )
                                drawCircle(
                                    color = Color(0xFFE53935),
                                    radius = 6f,
                                    center = Offset(cx, cy)
                                )
                            }
                        }
                    }

                    // Route Polyline (Red Path Line)
                    if (primaryRoute != null && primaryRoute.polylinePoints.size >= 2) {
                        val points = primaryRoute.polylinePoints.map { Offset(it.first * w, it.second * h) }
                        for (i in 0 until points.size - 1) {
                            drawLine(
                                color = Color(0xFFE53935),
                                start = points[i],
                                end = points[i + 1],
                                strokeWidth = 12f,
                                cap = StrokeCap.Round
                            )
                        }
                        // Start point (Blue pulsing marker)
                        drawCircle(
                            color = Color(0xFF1E88E5).copy(alpha = 0.35f),
                            radius = 24f,
                            center = points.first()
                        )
                        drawCircle(
                            color = Color(0xFF1E88E5),
                            radius = 12f,
                            center = points.first()
                        )
                        // End point (Pink pin)
                        drawCircle(
                            color = SheRoutePrimary,
                            radius = 14f,
                            center = points.last()
                        )
                    }
                }
            }
        }

        // --- Top Search Bar & Filter Chips (Image 3 Design) ---
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            // Search Bar
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        placeholder = { Text("Search a place in Chennai", fontSize = 13.5.sp, color = TextMuted) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    )
                    IconButton(
                        onClick = {
                            zoomScale = 1.0f
                            panOffset = Offset.Zero
                        },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = "My Location",
                            tint = TextDark,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Filter Chips (Safety View, Lighting, Foot Traffic, CCTV)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = true,
                        onClick = { },
                        label = { Text("🛡️ Safety View", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFFFEBF0),
                            selectedLabelColor = SheRoutePrimary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = true,
                            borderColor = Color(0xFFFFC1D0)
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.mapFilterLighting,
                        onClick = { onToggleFilter("lighting") },
                        label = { Text("💡 Lighting", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFFFF3E0),
                            selectedLabelColor = Color(0xFFE65100),
                            containerColor = Color.White,
                            labelColor = TextDark
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = uiState.mapFilterLighting,
                            borderColor = Color(0xFFFFE0B2)
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.mapFilterFootTraffic,
                        onClick = { onToggleFilter("footTraffic") },
                        label = { Text("👥 Foot Traffic", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFE8F5E9),
                            selectedLabelColor = Color(0xFF2E7D32),
                            containerColor = Color.White,
                            labelColor = TextDark
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = uiState.mapFilterFootTraffic,
                            borderColor = Color(0xFFC8E6C9)
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = uiState.mapFilterCctv,
                        onClick = { onToggleFilter("cctv") },
                        label = { Text("📷 CCTV", fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFE3F2FD),
                            selectedLabelColor = Color(0xFF1565C0),
                            containerColor = Color.White,
                            labelColor = TextDark
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = uiState.mapFilterCctv,
                            borderColor = Color(0xFFBBDEFB)
                        )
                    )
                }
            }
        }

        // --- Map Legend Card (Top-Left Overlay matching Image 3) ---
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color.White.copy(alpha = 0.94f),
            shadowElevation = 3.dp,
            modifier = Modifier
                .padding(top = 135.dp, start = 14.dp)
                .align(Alignment.TopStart)
        ) {
            Column(modifier = Modifier.padding(10.dp)) {
                LegendItem(color = Color(0xFF43A047), text = "Safer Area")
                LegendItem(color = Color(0xFFFFB300), text = "Caution")
                LegendItem(color = Color(0xFFE53935), text = "High Risk Area")
                LegendItem(color = Color(0xFF2E7D32), text = "Safe Haven")
                LegendItem(color = Color(0xFF1E88E5), text = "CCTV Cameras")
                LegendItem(color = Color(0xFF7E57C2), text = "Metro / Railway")
            }
        }

        // --- Floating Map Controls (Right Side) ---
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable { useGoogleMapsSdk = !useGoogleMapsSdk }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Layers, contentDescription = "Layers", tint = TextDark, modifier = Modifier.size(18.dp))
                }
            }

            Surface(
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable {
                        zoomScale = 1.0f
                        panOffset = Offset.Zero
                    }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.NearMe, contentDescription = "My Location", tint = SheRoutePrimary, modifier = Modifier.size(18.dp))
                }
            }

            Surface(
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable { zoomScale = (zoomScale * 1.3f).coerceAtMost(4.5f) }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Add, contentDescription = "Zoom In", tint = TextDark, modifier = Modifier.size(18.dp))
                }
            }

            Surface(
                shape = CircleShape,
                color = Color.White,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable { zoomScale = (zoomScale / 1.3f).coerceAtLeast(0.85f) }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Remove, contentDescription = "Zoom Out", tint = TextDark, modifier = Modifier.size(18.dp))
                }
            }
        }

        // --- Bottom Selected Route Card (Image 3 Design) ---
        if (primaryRoute != null && selectedHaven == null && selectedAlert == null) {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 60.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Selected Route",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${primaryRoute.durationMinutes} min • ${primaryRoute.distanceKm} km",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        RiskLevelBadge(riskLevel = primaryRoute.riskLevel)
                    }

                    Text(
                        text = "Well-lit roads with good foot traffic",
                        fontSize = 12.5.sp,
                        color = TextMuted
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = {
                                launchGoogleMapsNavigation(context, uiState.originLocation, uiState.destinationLocation)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SheRoutePrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                        ) {
                            Icon(Icons.Default.Navigation, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Start Route (Google Maps)", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // --- Selected Haven/Alert Details Sheet ---
        if (selectedHaven != null) {
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 60.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = selectedHaven.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = TextDark
                        )
                        IconButton(onClick = { onSelectPin(null) }) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = TextMuted)
                        }
                    }
                    Text(
                        text = "${selectedHaven.type} • ${selectedHaven.distanceMeters}m away",
                        fontSize = 12.5.sp,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            launchGoogleMapsNavigation(context, uiState.originLocation, selectedHaven.name)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SheRoutePrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Get Directions", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendItem(color: Color, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 2.5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = text, fontSize = 10.5.sp, color = TextDark)
    }
}

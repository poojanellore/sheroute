package com.example.model

import com.google.android.gms.maps.model.LatLng

enum class RiskLevel(val label: String) {
    LOW("Low Risk"),
    MODERATE("Moderate Risk"),
    HIGH("High Risk")
}

enum class TravelMode(
    val id: String,
    val title: String,
    val description: String,
    val speedKmh: Float,
    val safetyBonus: Int
) {
    CAB("cab", "Cab", "Verified drivers, real-time GPS tracking & panic assist", 28.0f, 6),
    AUTO("auto", "Auto", "Open cabin, well-lit main corridors & meter compliance", 22.0f, 3),
    PUBLIC_BUS("bus", "Public Bus", "CCTV bus stops, high crowd density & scheduled transit", 18.0f, 8),
    BIKE("bike", "Bike", "High visibility gear, well-paved roads & active police checkposts", 24.0f, 2)
}

data class SafetyFactorScore(
    val factorName: String,
    val score: Int, // 0 to 100
    val weight: Float,
    val description: String,
    val iconName: String,
    val positive: Boolean
)

data class RouteSegment(
    val id: String,
    val streetName: String,
    val lengthMeters: Int,
    val safetyScore: Int,
    val riskLevel: RiskLevel,
    val lightingRating: String, // e.g. "98% Well-lit LED", "Dim / 40% Coverage", "No Streetlights"
    val footTrafficLevel: String, // "High", "Moderate", "Isolated"
    val cctvCoverage: Boolean,
    val openBusinessesCount: Int,
    val historicalIncidentRate: String // "0 incidents in 90 days", "2 incidents reported"
)

data class RouteOption(
    val id: String,
    val name: String,
    val tag: String, // "AI RECOMMENDED", "FASTEST", "WELL-LIT"
    val safetyScore: Int, // 0 - 100
    val durationMinutes: Int,
    val distanceKm: Double,
    val riskLevel: RiskLevel,
    val mainAdvantages: List<String>,
    val riskWarnings: List<String>,
    val segments: List<RouteSegment>,
    val lightingScore: Int,
    val footTrafficScore: Int,
    val cctvPoliceScore: Int,
    val incidentFreeScore: Int,
    val polylinePoints: List<Pair<Float, Float>>, // Normalized canvas points for map rendering
    val latLngPoints: List<LatLng> = emptyList(),
    val travelMode: TravelMode = TravelMode.CAB
)

data class TimeSafetyPrediction(
    val hour: Int, // 0 - 23
    val timeLabel: String, // "2:00 PM", "7:15 PM", "10:00 PM"
    val safetyScore: Int,
    val riskLevel: RiskLevel,
    val reason: String
)

data class SafeHaven(
    val id: String,
    val name: String,
    val type: String, // "Police Station", "24/7 Pharmacy", "Metro Station", "Open Cafe", "Women Help Booth"
    val address: String,
    val distanceMeters: Int,
    val isOpen24x7: Boolean,
    val phone: String,
    val coordinate: Pair<Float, Float>, // normalized map position
    val latLng: LatLng? = null
)

data class SafetyAlert(
    val id: String,
    val title: String,
    val location: String,
    val timeAgo: String,
    val riskLevel: RiskLevel,
    val type: String, // "CRIME", "LIGHTING", "CROWD", "ROAD_BLOCK"
    val description: String,
    val verifiedCount: Int,
    val coordinates: Pair<Float, Float>? = null,
    val latLng: LatLng? = null
)

data class EmergencyContact(
    val id: String,
    val name: String,
    val relationship: String,
    val phone: String,
    val isPrimary: Boolean = false,
    val autoShareOnNightTrip: Boolean = true
)

data class RiskZoneOverlay(
    val id: String,
    val title: String,
    val center: LatLng,
    val radiusMeters: Double,
    val riskLevel: RiskLevel,
    val filterType: String,
    val startHour: Int,
    val description: String
)

enum class JourneyStatus {
    IDLE,
    ACTIVE_TRACKING,
    DEVIATION_DETECTED,
    STANDSTILL_ALERT,
    SOS_TRIGGERED,
    COMPLETED
}

data class LiveJourneyState(
    val status: JourneyStatus = JourneyStatus.IDLE,
    val selectedRoute: RouteOption? = null,
    val progressPercent: Float = 0f,
    val currentStreet: String = "",
    val speedKmh: Float = 0f,
    val etaMinutesRemaining: Int = 0,
    val isSharingWithContacts: Boolean = false,
    val batteryPercent: Int = 88,
    val deviationDistanceMeters: Int = 0,
    val countdownSecondsRemaining: Int = 15,
    val lastAlertMessage: String? = null
)

enum class ChatSender {
    USER,
    AI_SHEROUTE
}

data class ChatMessage(
    val id: String,
    val text: String,
    val sender: ChatSender,
    val timestamp: Long = System.currentTimeMillis(),
    val actionChips: List<String> = emptyList(),
    val isRouteRecommendation: Boolean = false,
    val routeOptionId: String? = null
)
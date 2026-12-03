package com.example.data

import com.google.android.gms.maps.model.LatLng
import com.example.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.*

class SheRouteRepository {

    private val _alerts = MutableStateFlow<List<SafetyAlert>>(getInitialAlerts())
    val alerts: StateFlow<List<SafetyAlert>> = _alerts.asStateFlow()

    private val _contacts = MutableStateFlow<List<EmergencyContact>>(getInitialContacts())
    val contacts: StateFlow<List<EmergencyContact>> = _contacts.asStateFlow()

    fun getInitialAlerts(): List<SafetyAlert> {
        return listOf(
            SafetyAlert(
                id = "alert-1",
                title = "High Risk Area Reported",
                location = "Near Pulal Lake Bypass, updated 30 min ago",
                timeAgo = "30 min ago",
                riskLevel = RiskLevel.HIGH,
                type = "CRIME",
                description = "Low visibility and minimal foot traffic reported along the outer Pulal bypass after 8:30 PM.",
                verifiedCount = 19,
                coordinates = Pair(0.28f, 0.28f),
                latLng = LatLng(13.1500, 80.1900)
            ),
            SafetyAlert(
                id = "alert-2",
                title = "Low Lighting Area",
                location = "Poonamallee High Road, avoid after 9 PM",
                timeAgo = "2 hours ago",
                riskLevel = RiskLevel.MODERATE,
                type = "LIGHTING",
                description = "Streetlight maintenance ongoing near Kilpauk intersection. Reduced illumination between 4th and 8th street.",
                verifiedCount = 32,
                coordinates = Pair(0.40f, 0.42f),
                latLng = LatLng(13.0780, 80.2400)
            ),
            SafetyAlert(
                id = "alert-3",
                title = "Crowded Safe Corridor",
                location = "T. Nagar Ranganathan St & Anna Salai",
                timeAgo = "1 hour ago",
                riskLevel = RiskLevel.LOW,
                type = "CROWD",
                description = "High pedestrian volume, open commercial stores, and active police patrol booth make this a designated safe corridor.",
                verifiedCount = 64,
                coordinates = Pair(0.46f, 0.68f),
                latLng = LatLng(13.0418, 80.2341)
            ),
            SafetyAlert(
                id = "alert-4",
                title = "Safe Haven Active",
                location = "Apollo 24/7 Greams Road & Thousand Lights Metro",
                timeAgo = "Live",
                riskLevel = RiskLevel.LOW,
                type = "SAFE_HAVEN",
                description = "24-hour illuminated premises with security guards, CCTV surveillance, and women help desk.",
                verifiedCount = 112,
                coordinates = Pair(0.48f, 0.54f),
                latLng = LatLng(13.0602, 80.2541)
            )
        )
    }

    fun getInitialContacts(): List<EmergencyContact> {
        return listOf(
            EmergencyContact(
                id = "c-1",
                name = "Mom",
                relationship = "Parent",
                phone = "+91 98765 43210",
                isPrimary = true,
                autoShareOnNightTrip = true
            ),
            EmergencyContact(
                id = "c-2",
                name = "Kavitha (Best Friend)",
                relationship = "Friend / Roommate",
                phone = "+91 98410 12345",
                isPrimary = false,
                autoShareOnNightTrip = true
            ),
            EmergencyContact(
                id = "c-3",
                name = "Tamil Nadu Women Helpline",
                relationship = "Emergency Hotline (181 / 112)",
                phone = "181",
                isPrimary = false,
                autoShareOnNightTrip = false
            )
        )
    }

    fun setContacts(newContacts: List<EmergencyContact>) {
        if (newContacts.isNotEmpty()) {
            _contacts.value = newContacts
        }
    }

    fun addContact(name: String, relation: String, phone: String) {
        val newContact = EmergencyContact(
            id = "c-${System.currentTimeMillis()}",
            name = name,
            relationship = relation,
            phone = phone,
            isPrimary = false,
            autoShareOnNightTrip = true
        )
        _contacts.value += newContact
    }

    fun editContact(id: String, name: String, relation: String, phone: String) {
        _contacts.value = _contacts.value.map { c ->
            if (c.id == id) {
                c.copy(name = name, relationship = relation, phone = phone)
            } else c
        }
    }

    fun removeContact(id: String) {
        _contacts.value = _contacts.value.filter { it.id != id }
    }

    fun reportIncident(title: String, location: String, riskLevel: RiskLevel, type: String, description: String) {
        val newAlert = SafetyAlert(
            id = "user-alert-${System.currentTimeMillis()}",
            title = title,
            location = "$location, reported just now",
            timeAgo = "Just now",
            riskLevel = riskLevel,
            type = type,
            description = description,
            verifiedCount = 1,
            coordinates = Pair(0.45f, 0.50f),
            latLng = LatLng(13.0550, 80.2450)
        )
        _alerts.value = listOf(newAlert) + _alerts.value
    }

    fun getSafeHavens(): List<SafeHaven> {
        return listOf(
            SafeHaven(
                id = "sh-1",
                name = "Thousand Lights Police Station",
                type = "Police Station",
                address = "Anna Salai, Mount Road, Chennai",
                distanceMeters = 320,
                isOpen24x7 = true,
                phone = "112 / 044-23452655",
                coordinate = Pair(0.52f, 0.48f),
                latLng = LatLng(13.0610, 80.2520)
            ),
            SafeHaven(
                id = "sh-2",
                name = "Apollo 24/7 Pharmacy & Hospital",
                type = "24/7 Pharmacy",
                address = "21 Greams Lane, Thousand Lights",
                distanceMeters = 180,
                isOpen24x7 = true,
                phone = "+91 44 2829 0200",
                coordinate = Pair(0.48f, 0.54f),
                latLng = LatLng(13.0602, 80.2541)
            ),
            SafeHaven(
                id = "sh-3",
                name = "Chennai Central Metro Station",
                type = "Metro Transit Hub",
                address = "Gate 3 Women Security Post, Central",
                distanceMeters = 550,
                isOpen24x7 = true,
                phone = "+91 44 2530 0000",
                coordinate = Pair(0.60f, 0.38f),
                latLng = LatLng(13.0827, 80.2750)
            ),
            SafeHaven(
                id = "sh-4",
                name = "Starbucks 24h Cafe & Safe Spot",
                type = "Open Cafe Hub",
                address = "Nungambakkam High Road",
                distanceMeters = 420,
                isOpen24x7 = true,
                phone = "+91 44 4855 1234",
                coordinate = Pair(0.40f, 0.58f),
                latLng = LatLng(13.0600, 80.2400)
            )
        )
    }

    fun getRiskZones(): List<RiskZoneOverlay> {
        return listOf(
            RiskZoneOverlay(
                id = "rz-1",
                title = "Pulal Lake Bypass Outer",
                center = LatLng(13.1500, 80.1900),
                radiusMeters = 450.0,
                riskLevel = RiskLevel.HIGH,
                filterType = "incidents",
                startHour = 19,
                description = "High Risk Zone: Low foot traffic, dark stretch near bypass reservoir, 3 incidents reported in past 60 days."
            ),
            RiskZoneOverlay(
                id = "rz-2",
                title = "Poonamallee High Road Cut",
                center = LatLng(13.0780, 80.2400),
                radiusMeters = 300.0,
                riskLevel = RiskLevel.MODERATE,
                filterType = "lighting",
                startHour = 20,
                description = "Moderate Risk: Streetlight maintenance ongoing, reduced visibility after 9 PM."
            ),
            RiskZoneOverlay(
                id = "rz-3",
                title = "T. Nagar Commercial Boulevard",
                center = LatLng(13.0418, 80.2341),
                radiusMeters = 400.0,
                riskLevel = RiskLevel.LOW,
                filterType = "footTraffic",
                startHour = 12,
                description = "Safe Corridor: High pedestrian volume, active storefronts, and continuous Chennai Police CCTV coverage."
            )
        )
    }

    fun getHourlyPredictions(): List<TimeSafetyPrediction> {
        return listOf(
            TimeSafetyPrediction(14, "2:00 PM", 96, RiskLevel.LOW, "Peak daylight, heavy Chennai metro foot traffic, active shops, all CCTV operational."),
            TimeSafetyPrediction(16, "4:00 PM", 94, RiskLevel.LOW, "Busy student & office commute hours, optimal street visibility."),
            TimeSafetyPrediction(18, "6:00 PM", 90, RiskLevel.LOW, "Evening commute rush on Anna Salai & Marina beach road, brightly lit."),
            TimeSafetyPrediction(19, "7:15 PM", 86, RiskLevel.LOW, "Optimal departure window recommended by SheRoute AI before retail shutters down."),
            TimeSafetyPrediction(20, "8:30 PM", 75, RiskLevel.MODERATE, "Secondary alleys experience reduced foot traffic; streetlights active."),
            TimeSafetyPrediction(21, "9:30 PM", 66, RiskLevel.MODERATE, "Shops closing, lighting dips on outer bypass roads."),
            TimeSafetyPrediction(22, "10:30 PM", 53, RiskLevel.HIGH, "Isolated corridors in peripheral areas, prefer main arterial roads."),
            TimeSafetyPrediction(23, "11:30 PM", 43, RiskLevel.HIGH, "High risk after midnight. Prefer live ride tracking or police-patrolled routes.")
        )
    }

    fun getSampleRoutes(
        fromLocation: String = "Chennai Airport / Guindy Tech Park",
        toLocation: String = "Valluvar Kottam, Nungambakkam",
        travelMode: TravelMode = TravelMode.CAB
    ): List<RouteOption> {
        val speedFactor = when (travelMode) {
            TravelMode.CAB -> 1.0f
            TravelMode.AUTO -> 1.22f
            TravelMode.PUBLIC_BUS -> 1.50f
            TravelMode.BIKE -> 1.12f
        }

        val modeAdvantage = when (travelMode) {
            TravelMode.CAB -> "Verified Chennai cab GPS ride monitoring & emergency dispatch"
            TravelMode.AUTO -> "Open cabin transit along regulated meter corridors on Anna Salai"
            TravelMode.PUBLIC_BUS -> "MTC bus with women safety marshals & CCTV at depot"
            TravelMode.BIKE -> "Dedicated well-lit cycling/bike lanes & active police checkposts"
        }

        val safestSegments = listOf(
            RouteSegment(
                id = "seg-1",
                streetName = "Anna Salai (Mount Road) Arterial",
                lengthMeters = 1800,
                safetyScore = 97,
                riskLevel = RiskLevel.LOW,
                lightingRating = "100% High-Luminance LED",
                footTrafficLevel = "High / Continuous",
                cctvCoverage = true,
                openBusinessesCount = 28,
                historicalIncidentRate = "0 incidents in past 180 days"
            ),
            RouteSegment(
                id = "seg-2",
                streetName = "Nungambakkam High Road & Police Station",
                lengthMeters = 1200,
                safetyScore = 95,
                riskLevel = RiskLevel.LOW,
                lightingRating = "95% Streetlit",
                footTrafficLevel = "High",
                cctvCoverage = true,
                openBusinessesCount = 16,
                historicalIncidentRate = "0 incidents reported"
            ),
            RouteSegment(
                id = "seg-3",
                streetName = "Valluvar Kottam High Road Entrance",
                lengthMeters = 600,
                safetyScore = 92,
                riskLevel = RiskLevel.LOW,
                lightingRating = "90% Streetlit",
                footTrafficLevel = "Moderate-High",
                cctvCoverage = true,
                openBusinessesCount = 8,
                historicalIncidentRate = "0 incidents reported"
            )
        )

        val fastestSegments = listOf(
            RouteSegment(
                id = "fseg-1",
                streetName = "Industrial Bypass & Inner Cut",
                lengthMeters = 1100,
                safetyScore = 50,
                riskLevel = RiskLevel.HIGH,
                lightingRating = "Poor / 30% Non-functional",
                footTrafficLevel = "Isolated / Low",
                cctvCoverage = false,
                openBusinessesCount = 0,
                historicalIncidentRate = "3 harassment/theft incidents reported in past 60 days"
            ),
            RouteSegment(
                id = "fseg-2",
                streetName = "Kodambakkam Railway Backroad",
                lengthMeters = 1300,
                safetyScore = 60,
                riskLevel = RiskLevel.MODERATE,
                lightingRating = "Intermittent / Dim",
                footTrafficLevel = "Low",
                cctvCoverage = false,
                openBusinessesCount = 2,
                historicalIncidentRate = "1 incident reported"
            ),
            RouteSegment(
                id = "fseg-3",
                streetName = "Nungambakkam West Gate",
                lengthMeters = 900,
                safetyScore = 88,
                riskLevel = RiskLevel.LOW,
                lightingRating = "90% Streetlit",
                footTrafficLevel = "Moderate",
                cctvCoverage = true,
                openBusinessesCount = 6,
                historicalIncidentRate = "0 incidents reported"
            )
        )

        val wellLitSegments = listOf(
            RouteSegment(
                id = "wseg-1",
                streetName = "Kamarajar Salai / Marina Promenade",
                lengthMeters = 2200,
                safetyScore = 93,
                riskLevel = RiskLevel.LOW,
                lightingRating = "100% Floodlit Commercial",
                footTrafficLevel = "High",
                cctvCoverage = true,
                openBusinessesCount = 30,
                historicalIncidentRate = "0 incidents reported"
            ),
            RouteSegment(
                id = "wseg-2",
                streetName = "Cathedral Road & Gemini Flyover Corridor",
                lengthMeters = 1800,
                safetyScore = 89,
                riskLevel = RiskLevel.LOW,
                lightingRating = "95% Streetlit",
                footTrafficLevel = "Moderate-High",
                cctvCoverage = true,
                openBusinessesCount = 14,
                historicalIncidentRate = "0 incidents reported"
            )
        )

        // Real Google Map coordinates for Chennai Routes (Airport/Guindy -> Valluvar Kottam)
        val safestLatLngs = listOf(
            LatLng(12.9941, 80.1709), // Chennai Airport
            LatLng(13.0067, 80.2033), // Kathipara / Guindy
            LatLng(13.0300, 80.2200), // Saidapet / Anna Salai
            LatLng(13.0418, 80.2341), // T. Nagar
            LatLng(13.0531, 80.2415)  // Valluvar Kottam Destination
        )

        val fastestLatLngs = listOf(
            LatLng(12.9941, 80.1709), // Chennai Airport
            LatLng(13.0150, 80.1950), // Direct Cut
            LatLng(13.0350, 80.2150), // Kodambakkam backroad
            LatLng(13.0531, 80.2415)  // Valluvar Kottam Destination
        )

        val wellLitLatLngs = listOf(
            LatLng(12.9941, 80.1709), // Chennai Airport
            LatLng(13.0100, 80.2400), // Adyar Estuary
            LatLng(13.0400, 80.2650), // Marina Beach / Santhome
            LatLng(13.0531, 80.2415)  // Valluvar Kottam Destination
        )

        return listOf(
            RouteOption(
                id = "route-safest",
                name = "Safest ${travelMode.title} Route ($fromLocation to $toLocation)",
                tag = "AI RECOMMENDED",
                safetyScore = (94 + travelMode.safetyBonus).coerceAtMost(99),
                durationMinutes = (20 * speedFactor).toInt(),
                distanceKm = 5.2,
                riskLevel = RiskLevel.LOW,
                mainAdvantages = listOf(
                    "98% well-lit streets along corridor from $fromLocation",
                    modeAdvantage,
                    "High pedestrian density connecting to $toLocation",
                    "Continuous Greater Chennai Police CCTV coverage"
                ),
                riskWarnings = emptyList(),
                segments = safestSegments,
                lightingScore = 96,
                footTrafficScore = 93,
                cctvPoliceScore = 95,
                incidentFreeScore = 98,
                polylinePoints = listOf(
                    Pair(0.12f, 0.94f), // Airport
                    Pair(0.22f, 0.82f), // Guindy
                    Pair(0.35f, 0.72f), // Anna Salai
                    Pair(0.42f, 0.65f)  // Valluvar Kottam
                ),
                latLngPoints = safestLatLngs,
                travelMode = travelMode
            ),
            RouteOption(
                id = "route-fastest",
                name = "Fastest Route (Direct Cut)",
                tag = "FASTEST",
                safetyScore = 67,
                durationMinutes = (15 * speedFactor).toInt(),
                distanceKm = 4.4,
                riskLevel = RiskLevel.MODERATE,
                mainAdvantages = listOf(
                    "Saves ~5 minutes of transit time",
                    "Fewer traffic signals"
                ),
                riskWarnings = listOf(
                    "Cuts through isolated bypass road with broken streetlights",
                    "Dark stretch with 0 open businesses after 8:30 PM",
                    "3 incidents reported in past 60 days"
                ),
                segments = fastestSegments,
                lightingScore = 52,
                footTrafficScore = 46,
                cctvPoliceScore = 40,
                incidentFreeScore = 65,
                polylinePoints = listOf(
                    Pair(0.12f, 0.94f),
                    Pair(0.24f, 0.76f),
                    Pair(0.36f, 0.68f),
                    Pair(0.42f, 0.65f)
                ),
                latLngPoints = fastestLatLngs,
                travelMode = travelMode
            ),
            RouteOption(
                id = "route-welllit",
                name = "Coastal Marina Route",
                tag = "WELL-LIT",
                safetyScore = (90 + (travelMode.safetyBonus / 2)).coerceAtMost(96),
                durationMinutes = (24 * speedFactor).toInt(),
                distanceKm = 6.1,
                riskLevel = RiskLevel.LOW,
                mainAdvantages = listOf(
                    "100% floodlit coastal boulevard along Marina",
                    "High density of open late-night convenience spots",
                    "Active police patrol checkpoints"
                ),
                riskWarnings = listOf(
                    "Adds ~4 minutes due to coastal scenic diversion"
                ),
                segments = wellLitSegments,
                lightingScore = 98,
                footTrafficScore = 88,
                cctvPoliceScore = 86,
                incidentFreeScore = 93,
                polylinePoints = listOf(
                    Pair(0.12f, 0.94f),
                    Pair(0.45f, 0.88f),
                    Pair(0.56f, 0.72f),
                    Pair(0.42f, 0.65f)
                ),
                latLngPoints = wellLitLatLngs,
                travelMode = travelMode
            )
        )
    }

    fun calculateSafetyScoreFactors(score: Int = 88): List<SafetyFactorScore> {
        val factorScale = (score.toFloat() / 88.0f).coerceIn(0.2f, 1.2f)

        return listOf(
            SafetyFactorScore(
                factorName = "Street Lighting & Luminance",
                score = (94 * factorScale).toInt().coerceIn(10, 100),
                weight = 0.30f,
                description = if (score < 60) "Reduced illumination and blindspots reported along this route segment." else "96% of this route along Anna Salai has active LED illumination without blindspots.",
                iconName = "lightbulb",
                positive = score >= 60
            ),
            SafetyFactorScore(
                factorName = "Foot Traffic & Open Venues",
                score = (88 * factorScale).toInt().coerceIn(10, 100),
                weight = 0.25f,
                description = if (score < 60) "Low pedestrian volume and closed storefronts at this hour." else "24 open businesses and verified pedestrian activity active until 10:30 PM.",
                iconName = "groups",
                positive = score >= 60
            ),
            SafetyFactorScore(
                factorName = "CCTV & Police Patrol Density",
                score = (90 * factorScale).toInt().coerceIn(10, 100),
                weight = 0.25f,
                description = if (score < 60) "Sparse police presence and limited public surveillance camera coverage." else "Passes 3 Greater Chennai Police checkpoints and 18 integrated surveillance cameras.",
                iconName = "local_police",
                positive = score >= 60
            ),
            SafetyFactorScore(
                factorName = "Crowdsourced Incident Index",
                score = (96 * factorScale).toInt().coerceIn(10, 100),
                weight = 0.20f,
                description = if (score < 60) "Recent crowd-reported incidents and safety concerns flagged along this corridor." else "0 reported safety incidents along this corridor over the past 180 days.",
                iconName = "security",
                positive = score >= 60
            )
        )
    }
}

suspend fun fetchRouteSafetyScore(origin: String, destination: String): Int = withContext(Dispatchers.IO) {
    try {
        // 10.0.2.2 points to your PC's localhost from the Android Emulator
        val url = URL("http://10.0.2.2:8001/api/get-route")
        val conn = url.openConnection() as HttpURLConnection
        conn.requestMethod = "POST"
        conn.setRequestProperty("Content-Type", "application/json; charset=utf-8")
        conn.doOutput = true

        val jsonInput = JSONObject().apply {
            put("origin", origin)
            put("destination", destination)
        }

        conn.outputStream.use { os ->
            os.write(jsonInput.toString().toByteArray(Charsets.UTF_8))
        }

        if (conn.responseCode == 200) {
            val responseText = conn.inputStream.bufferedReader().use { it.readText() }
            val jsonResponse = JSONObject(responseText)
            return@withContext jsonResponse.optDouble("safety_score", jsonResponse.optJSONArray("routes")?.optJSONObject(0)?.optDouble("safetyScore", 88.0) ?: 88.0).toInt()
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return@withContext 88 // Default fall-back score if backend isn't reachable
}

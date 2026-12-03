package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.SheRouteAiService
import com.example.data.SheRouteRepository
import com.example.data.UserPreferencesRepository
import com.example.data.deserializeContacts
import com.example.data.fetchRouteSafetyScore
import com.example.data.serializeContacts
import com.example.model.*
import com.example.ui.screens.AuthScreenState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class AppTab(val title: String) {
    HOME("Home"),
    ROUTES("Routes"),
    MAP("Map"),
    AI_CHAT("AI Chat"),
    PROFILE("Profile")
}

data class UiState(
    val currentTab: AppTab = AppTab.HOME,
    val isFrontScreenVisible: Boolean = true,
    val isLoggedIn: Boolean = false,
    val authScreenState: AuthScreenState = AuthScreenState.LOGIN,
    val userName: String = "Priya",
    val userEmailOrPhone: String = "",
    val currentCity: String = "Chennai, Tamil Nadu",
    val showSettingsScreen: Boolean = false,
    val isLocationPermissionGranted: Boolean = false,
    val safetyNotificationsEnabled: Boolean = true,
    val appUpdatesEnabled: Boolean = false,
    val selectedTravelMode: TravelMode = TravelMode.CAB,
    val originLocation: String = "Tech Park Main Gate",
    val destinationLocation: String = "Rose Residency, Green Ave",
    val routes: List<RouteOption> = emptyList(),
    val selectedRoute: RouteOption? = null,
    val selectedHour: Int = 19, // 7:15 PM
    val hourlyPredictions: List<TimeSafetyPrediction> = emptyList(),
    val currentSafetyScore: Int = 85,
    val safetyScoreRating: String = "Good",
    val safetyScoreSubtitle: String = "Route is generally safe",
    val safetyPercentileText: String = "Safer than 82% of routes at this time",
    val explainableFactors: List<SafetyFactorScore> = emptyList(),
    val safeHavens: List<SafeHaven> = emptyList(),
    val liveJourney: LiveJourneyState = LiveJourneyState(),
    val chatMessages: List<ChatMessage> = emptyList(),
    val isAiThinking: Boolean = false,
    val showExplainableScoreDialog: Boolean = false,
    val showTimeRiskDialog: Boolean = false,
    val showReportDialog: Boolean = false,
    val showFakeCallScreen: Boolean = false,
    val showSosSuccessDialog: Boolean = false,
    val appAppearance: String = "Dark Mode (System Default)",
    val mapFilterLighting: Boolean = true,
    val mapFilterFootTraffic: Boolean = true,
    val mapFilterSafeHavens: Boolean = true,
    val mapFilterIncidents: Boolean = true,
    val mapFilterCctv: Boolean = true,
    val selectedMapPinId: String? = null,
    val lastDispatchedSosMessage: String? = null
)

class SheRouteViewModel(
    private val repository: SheRouteRepository = SheRouteRepository(),
    private val aiService: SheRouteAiService = SheRouteAiService()
) : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    val alerts = repository.alerts
    val contacts = repository.contacts

    private var preferencesRepository: UserPreferencesRepository? = null
    private var trackingJob: Job? = null
    private var countdownJob: Job? = null

    init {
        loadInitialData()
    }

    fun initializePreferences(prefRepo: UserPreferencesRepository) {
        this.preferencesRepository = prefRepo
        viewModelScope.launch {
            prefRepo.userPreferencesFlow.collect { prefs ->
                _uiState.update { current ->
                    current.copy(
                        isLoggedIn = prefs.isLoggedIn,
                        userName = prefs.userName,
                        userEmailOrPhone = prefs.userEmailOrPhone
                    )
                }
                if (prefs.contactsJson.isNotBlank()) {
                    val savedContacts = deserializeContacts(prefs.contactsJson)
                    if (savedContacts.isNotEmpty()) {
                        repository.setContacts(savedContacts)
                    }
                } else {
                    val initialJson = serializeContacts(repository.contacts.value)
                    prefRepo.saveContactsJson(initialJson)
                }
                updateAiGreeting(prefs.userName)
            }
        }
    }

    private fun loadInitialData() {
        val sampleRoutes = repository.getSampleRoutes(travelMode = TravelMode.CAB)
        val factors = repository.calculateSafetyScoreFactors(85)
        val predictions = repository.getHourlyPredictions()
        val havens = repository.getSafeHavens()

        val initialChat = listOf(
            ChatMessage(
                id = "msg-1",
                text = "Hello ${_uiState.value.userName}! I am your SheRoute AI Safety Assistant. I analyze lighting, crowd density, CCTV, and time-aware risk to keep your journey safe. How can I assist you today?",
                sender = ChatSender.AI_SHEROUTE,
                actionChips = listOf(
                    "Is MG Road safe after 9 PM?",
                    "What's the best time to leave?",
                    "Safest route to Green Ave",
                    "How does deviation alert work?"
                )
            )
        )

        _uiState.update {
            it.copy(
                routes = sampleRoutes,
                selectedRoute = sampleRoutes.firstOrNull(),
                explainableFactors = factors,
                hourlyPredictions = predictions,
                safeHavens = havens,
                chatMessages = initialChat
            )
        }

        viewModelScope.launch {
            val liveScore = fetchRouteSafetyScore(_uiState.value.originLocation, _uiState.value.destinationLocation)
            val factors = repository.calculateSafetyScoreFactors(liveScore)
            _uiState.update { state ->
                val updatedRoutes = state.routes.map { r ->
                    if (r.id == "route-safest") r.copy(safetyScore = liveScore) else r
                }
                val primaryRoute = updatedRoutes.firstOrNull()
                state.copy(
                    routes = updatedRoutes,
                    selectedRoute = primaryRoute,
                    currentSafetyScore = liveScore,
                    explainableFactors = factors,
                    safetyScoreRating = if (liveScore >= 80) "Good" else if (liveScore >= 60) "Moderate" else "Caution",
                    safetyScoreSubtitle = if (liveScore >= 80) "Route is generally safe" else "Low safety index - exercise caution"
                )
            }
        }
    }

    fun loginUser(name: String, emailOrPhone: String, rememberMe: Boolean) {
        val finalName = name.ifBlank { "Priya" }
        _uiState.update {
            it.copy(
                isLoggedIn = true,
                userName = finalName,
                userEmailOrPhone = emailOrPhone,
                isFrontScreenVisible = true
            )
        }
        updateAiGreeting(finalName)
        viewModelScope.launch {
            preferencesRepository?.saveLoginState(
                isLoggedIn = rememberMe,
                userName = finalName,
                emailOrPhone = emailOrPhone,
                rememberMe = rememberMe
            )
        }
    }

    fun logoutUser() {
        _uiState.update {
            it.copy(
                isLoggedIn = false,
                authScreenState = AuthScreenState.LOGIN,
                showSettingsScreen = false
            )
        }
        viewModelScope.launch {
            preferencesRepository?.clearLoginState()
        }
    }

    fun setAuthScreenState(screen: AuthScreenState) {
        _uiState.update { it.copy(authScreenState = screen) }
    }

    fun openSettingsScreen(show: Boolean = true) {
        _uiState.update { it.copy(showSettingsScreen = show) }
    }

    fun updateCurrentCity(city: String) {
        _uiState.update { it.copy(currentCity = city) }
    }

    fun setLocationPermissionGranted(granted: Boolean) {
        _uiState.update { it.copy(isLocationPermissionGranted = granted) }
    }

    fun toggleSafetyNotifications(enabled: Boolean) {
        _uiState.update { it.copy(safetyNotificationsEnabled = enabled) }
    }

    fun toggleAppUpdates(enabled: Boolean) {
        _uiState.update { it.copy(appUpdatesEnabled = enabled) }
    }

    private fun updateAiGreeting(userName: String) {
        _uiState.update { state ->
            val updatedMessages = state.chatMessages.mapIndexed { index, msg ->
                if (index == 0 && msg.sender == ChatSender.AI_SHEROUTE) {
                    msg.copy(
                        text = "Hello $userName! I am your SheRoute AI Safety Assistant. I analyze lighting, crowd density, CCTV, and time-aware risk to keep your journey safe. How can I assist you today?"
                    )
                } else {
                    msg
                }
            }
            state.copy(chatMessages = updatedMessages)
        }
    }

    fun showFrontScreen(show: Boolean = true) {
        _uiState.update { it.copy(isFrontScreenVisible = show) }
    }

    fun setUserName(name: String) {
        val finalName = name.ifBlank { "Priya" }
        _uiState.update { it.copy(userName = finalName) }
        updateAiGreeting(finalName)
        viewModelScope.launch {
            preferencesRepository?.updateUserName(finalName)
        }
    }

    fun selectTravelMode(mode: TravelMode) {
        val newRoutes = repository.getSampleRoutes(
            fromLocation = _uiState.value.originLocation,
            toLocation = _uiState.value.destinationLocation,
            travelMode = mode
        )
        val primaryRoute = newRoutes.firstOrNull()
        _uiState.update {
            it.copy(
                selectedTravelMode = mode,
                isFrontScreenVisible = false,
                currentTab = AppTab.ROUTES,
                routes = newRoutes,
                selectedRoute = primaryRoute,
                currentSafetyScore = primaryRoute?.safetyScore ?: it.currentSafetyScore,
                safetyScoreRating = if ((primaryRoute?.safetyScore ?: 0) >= 80) "Good" else if ((primaryRoute?.safetyScore ?: 0) >= 60) "Moderate" else "Caution"
            )
        }

        viewModelScope.launch {
            val liveScore = fetchRouteSafetyScore(_uiState.value.originLocation, _uiState.value.destinationLocation)
            val factors = repository.calculateSafetyScoreFactors(liveScore)
            _uiState.update { state ->
                val updatedRoutes = state.routes.map { r ->
                    if (r.id == "route-safest") r.copy(safetyScore = liveScore) else r
                }
                val primaryRoute = updatedRoutes.firstOrNull()
                state.copy(
                    routes = updatedRoutes,
                    selectedRoute = primaryRoute,
                    currentSafetyScore = liveScore,
                    explainableFactors = factors,
                    safetyScoreRating = if (liveScore >= 80) "Good" else if (liveScore >= 60) "Moderate" else "Caution",
                    safetyScoreSubtitle = if (liveScore >= 80) "Route is generally safe" else "Low safety index - exercise caution"
                )
            }
        }
    }

    fun setTab(tab: AppTab) {
        _uiState.update { it.copy(currentTab = tab, showSettingsScreen = false) }
    }

    fun setLocations(origin: String, destination: String) {
        val cleanOrigin = origin.ifBlank { "Tech Park Main Gate" }
        val cleanDestination = destination.ifBlank { "Rose Residency, Green Ave" }

        _uiState.update {
            val newRoutes = repository.getSampleRoutes(
                fromLocation = cleanOrigin,
                toLocation = cleanDestination,
                travelMode = it.selectedTravelMode
            )
            val primaryRoute = newRoutes.firstOrNull()
            it.copy(
                originLocation = origin,
                destinationLocation = destination,
                routes = newRoutes,
                selectedRoute = primaryRoute,
                currentSafetyScore = primaryRoute?.safetyScore ?: it.currentSafetyScore
            )
        }

        viewModelScope.launch {
            val liveScore = fetchRouteSafetyScore(_uiState.value.originLocation, _uiState.value.destinationLocation)
            val factors = repository.calculateSafetyScoreFactors(liveScore)
            _uiState.update { state ->
                val updatedRoutes = state.routes.map { r ->
                    if (r.id == "route-safest") r.copy(safetyScore = liveScore) else r
                }
                val primaryRoute = updatedRoutes.firstOrNull()
                state.copy(
                    routes = updatedRoutes,
                    selectedRoute = primaryRoute,
                    currentSafetyScore = liveScore,
                    explainableFactors = factors,
                    safetyScoreRating = if (liveScore >= 80) "Good" else if (liveScore >= 60) "Moderate" else "Caution",
                    safetyScoreSubtitle = if (liveScore >= 80) "Route is generally safe" else "Low safety index - exercise caution"
                )
            }
        }
    }

    fun selectRoute(route: RouteOption) {
        _uiState.update {
            it.copy(
                selectedRoute = route,
                currentSafetyScore = route.safetyScore,
                safetyScoreRating = if (route.safetyScore >= 80) "Good" else if (route.safetyScore >= 60) "Moderate" else "Caution",
                safetyScoreSubtitle = if (route.safetyScore >= 80) "Route is generally safe" else "Review risk warnings carefully"
            )
        }
    }

    fun selectHour(hour: Int) {
        val prediction = _uiState.value.hourlyPredictions.find { it.hour == hour }
        _uiState.update {
            it.copy(
                selectedHour = hour,
                currentSafetyScore = prediction?.safetyScore ?: it.currentSafetyScore
            )
        }
    }

    fun toggleExplainableScoreDialog(show: Boolean) {
        _uiState.update { it.copy(showExplainableScoreDialog = show) }
    }

    fun toggleTimeRiskDialog(show: Boolean) {
        _uiState.update { it.copy(showTimeRiskDialog = show) }
    }

    fun toggleReportDialog(show: Boolean) {
        _uiState.update { it.copy(showReportDialog = show) }
    }

    fun toggleFakeCall(show: Boolean) {
        _uiState.update { it.copy(showFakeCallScreen = show) }
    }

    fun dismissSosDialog() {
        _uiState.update { it.copy(showSosSuccessDialog = false) }
    }

    // --- Live Journey Protection & Deviation System ---
    fun startLiveJourney(route: RouteOption? = null) {
        val targetRoute = route ?: _uiState.value.selectedRoute ?: _uiState.value.routes.firstOrNull()
        if (targetRoute == null) return

        trackingJob?.cancel()
        countdownJob?.cancel()

        _uiState.update {
            it.copy(
                liveJourney = LiveJourneyState(
                    status = JourneyStatus.ACTIVE_TRACKING,
                    selectedRoute = targetRoute,
                    progressPercent = 0.05f,
                    currentStreet = targetRoute.segments.firstOrNull()?.streetName ?: "Starting Point",
                    speedKmh = targetRoute.travelMode.speedKmh,
                    etaMinutesRemaining = targetRoute.durationMinutes,
                    isSharingWithContacts = true,
                    batteryPercent = 88,
                    deviationDistanceMeters = 0,
                    countdownSecondsRemaining = 15
                )
            )
        }

        // Simulate real-time GPS progression
        trackingJob = viewModelScope.launch {
            while (_uiState.value.liveJourney.status == JourneyStatus.ACTIVE_TRACKING) {
                delay(2500)
                val currentProgress = _uiState.value.liveJourney.progressPercent
                if (currentProgress >= 0.95f) {
                    _uiState.update {
                        it.copy(
                            liveJourney = it.liveJourney.copy(
                                status = JourneyStatus.COMPLETED,
                                progressPercent = 1.0f,
                                currentStreet = "Destination Reached Safely",
                                etaMinutesRemaining = 0
                            )
                        )
                    }
                    break
                } else {
                    val nextProgress = (currentProgress + 0.12f).coerceAtMost(0.95f)
                    val segments = targetRoute.segments
                    val segIndex = ((nextProgress * segments.size).toInt()).coerceIn(0, segments.size - 1)
                    val remainingEta = ((1.0f - nextProgress) * targetRoute.durationMinutes).toInt().coerceAtLeast(1)

                    _uiState.update {
                        it.copy(
                            liveJourney = it.liveJourney.copy(
                                progressPercent = nextProgress,
                                currentStreet = segments[segIndex].streetName,
                                etaMinutesRemaining = remainingEta
                            )
                        )
                    }
                }
            }
        }
    }

    fun stopLiveJourney() {
        trackingJob?.cancel()
        countdownJob?.cancel()
        _uiState.update {
            it.copy(
                liveJourney = LiveJourneyState(status = JourneyStatus.IDLE)
            )
        }
    }

    fun triggerSimulatedDeviation() {
        if (_uiState.value.liveJourney.status != JourneyStatus.ACTIVE_TRACKING) {
            startLiveJourney()
        }

        _uiState.update {
            it.copy(
                liveJourney = it.liveJourney.copy(
                    status = JourneyStatus.DEVIATION_DETECTED,
                    deviationDistanceMeters = 160,
                    countdownSecondsRemaining = 15,
                    lastAlertMessage = "Route Deviation Warning: You are 160m away from the recommended safe corridor."
                )
            )
        }

        // 15-second safety countdown before auto-notifying emergency contacts
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            for (i in 15 downTo 1) {
                if (_uiState.value.liveJourney.status != JourneyStatus.DEVIATION_DETECTED) break
                _uiState.update {
                    it.copy(
                        liveJourney = it.liveJourney.copy(countdownSecondsRemaining = i)
                    )
                }
                delay(1000)
            }
            if (_uiState.value.liveJourney.status == JourneyStatus.DEVIATION_DETECTED) {
                triggerSosAlert("Automated Deviation Trigger: Traveled off-course by 160m without response.")
            }
        }
    }

    fun cancelDeviationAlert() {
        countdownJob?.cancel()
        _uiState.update {
            it.copy(
                liveJourney = it.liveJourney.copy(
                    status = JourneyStatus.ACTIVE_TRACKING,
                    deviationDistanceMeters = 0,
                    lastAlertMessage = null
                )
            )
        }
    }

    fun triggerSosAlert(customReason: String = "Manual SOS Button Pressed") {
        countdownJob?.cancel()
        val primaryContact = repository.contacts.value.firstOrNull { it.isPrimary } ?: repository.contacts.value.firstOrNull()
        val contactName = primaryContact?.name ?: "Emergency Circle"
        val msg = "🚨 EMERGENCY ALERT sent to $contactName & Police Dispatch (112) with Live GPS Coordinates and SheRoute tracking link. $customReason"

        _uiState.update {
            it.copy(
                liveJourney = it.liveJourney.copy(
                    status = JourneyStatus.SOS_TRIGGERED,
                    lastAlertMessage = msg
                ),
                showSosSuccessDialog = true,
                lastDispatchedSosMessage = msg
            )
        }
    }

    // --- AI Chatbot ---
    fun sendChatMessage(text: String) {
        if (text.isBlank()) return

        val userMessage = ChatMessage(
            id = "msg-user-${System.currentTimeMillis()}",
            text = text,
            sender = ChatSender.USER
        )

        _uiState.update {
            it.copy(
                chatMessages = it.chatMessages + userMessage,
                isAiThinking = true
            )
        }

        viewModelScope.launch {
            val context = "Active route: ${_uiState.value.selectedRoute?.name ?: "Safest Route"}, current safety score: ${_uiState.value.currentSafetyScore}/100, origin: ${_uiState.value.originLocation}, destination: ${_uiState.value.destinationLocation}."
            val aiResponse = aiService.queryAi(text, context)

            val aiMsg = ChatMessage(
                id = "msg-ai-${System.currentTimeMillis()}",
                text = aiResponse,
                sender = ChatSender.AI_SHEROUTE,
                actionChips = listOf("Show safest detour", "Check safe havens nearby", "Share live journey")
            )

            _uiState.update {
                it.copy(
                    chatMessages = it.chatMessages + aiMsg,
                    isAiThinking = false
                )
            }
        }
    }

    // --- Incident Reporting ---
    fun submitReport(title: String, location: String, riskLevel: RiskLevel, type: String, description: String) {
        repository.reportIncident(title, location, riskLevel, type, description)
        _uiState.update { it.copy(showReportDialog = false) }
    }

    // --- Emergency Contacts ---
    fun addEmergencyContact(name: String, relation: String, phone: String) {
        repository.addContact(name, relation, phone)
        saveContactsToPreferences()
    }

    fun editEmergencyContact(id: String, name: String, relation: String, phone: String) {
        repository.editContact(id, name, relation, phone)
        saveContactsToPreferences()
    }

    fun removeEmergencyContact(id: String) {
        repository.removeContact(id)
        saveContactsToPreferences()
    }

    private fun saveContactsToPreferences() {
        val json = serializeContacts(repository.contacts.value)
        viewModelScope.launch {
            preferencesRepository?.saveContactsJson(json)
        }
    }

    // --- Map Filters ---
    fun toggleMapFilter(filter: String) {
        _uiState.update {
            when (filter) {
                "lighting" -> it.copy(mapFilterLighting = !it.mapFilterLighting)
                "footTraffic" -> it.copy(mapFilterFootTraffic = !it.mapFilterFootTraffic)
                "safeHavens" -> it.copy(mapFilterSafeHavens = !it.mapFilterSafeHavens)
                "incidents" -> it.copy(mapFilterIncidents = !it.mapFilterIncidents)
                "cctv" -> it.copy(mapFilterCctv = !it.mapFilterCctv)
                else -> it
            }
        }
    }

    fun selectMapPin(pinId: String?) {
        _uiState.update { it.copy(selectedMapPinId = pinId) }
    }

    fun setAppAppearance(appearance: String) {
        _uiState.update { it.copy(appAppearance = appearance) }
    }
}

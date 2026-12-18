package com.example

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.auth.attemptAutoSignIn
import com.example.data.auth.signOutUser
import com.example.data.model.Booking
import com.example.data.model.PlatformConfig
import com.example.data.model.Tractor
import com.example.data.model.UserRole
import com.example.data.remote.TractorNanbanRepository
import com.example.data.remote.WeatherService
import com.example.ui.screens.AddEditTractorScreen
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthWelcomeScreen
import com.example.ui.screens.BookingChatScreen
import com.example.ui.screens.BookingDetailAndTrackingScreen
import com.example.ui.screens.BookingWizardScreen
import com.example.ui.screens.ComplaintDialog
import com.example.ui.screens.FarmerBookingsScreen
import com.example.ui.screens.FarmerHomeScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.OwnerDashboardScreen
import com.example.ui.screens.OwnerFleetScreen
import com.example.ui.screens.OwnerMaintenanceScreen
import com.example.ui.screens.OwnerRequestsScreen
import com.example.ui.screens.ProfileAndSupportScreen
import com.example.ui.screens.RoleAndProfileSetupScreen
import com.example.ui.screens.SmartAgriToolsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TractorDetailScreen
import com.example.ui.screens.TractorDiscoveryScreen
import com.example.ui.theme.TractorNanbanTheme
import com.example.util.LocalAppStrings
import com.example.util.stringsForLanguage
import com.example.viewmodel.MainViewModel
import com.example.viewmodel.UiState
import com.google.android.gms.location.LocationServices
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private const val BOOTSTRAPPED_ADMIN_EMAIL = "prasathnesa1@gmail.com"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TractorNanbanRoot()
        }
    }
}

private data class NavTabItem(
    val id: String,
    val label: String,
    val icon: ImageVector
)

private sealed interface SubScreen {
    data object None : SubScreen
    data class TractorDetails(val tractor: Tractor) : SubScreen
    data class BookingWizard(val tractor: Tractor, val emergency: Boolean) : SubScreen
    data class BookingDetails(val bookingId: String, val isOwnerView: Boolean) : SubScreen
    data class BookingChat(val booking: Booking) : SubScreen
    data class AddEditTractor(val existing: Tractor?) : SubScreen
    data object OwnerMaintenance : SubScreen
    data object Notifications : SubScreen
}

@Composable
fun TractorNanbanRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var showSplash by remember { mutableStateOf(true) }
    var preAuthLang by remember { mutableStateOf("en") }
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = {},
            scope = scope
        )
    }

    val preAuthStrings = remember(preAuthLang) { stringsForLanguage(preAuthLang) }

    if (showSplash) {
        TractorNanbanTheme(isTamil = preAuthLang == "ta") {
            SplashScreen(onFinished = { showSplash = false })
        }
        return
    }

    val user = currentUser
    if (user == null) {
        CompositionLocalProvider(LocalAppStrings provides preAuthStrings) {
            TractorNanbanTheme(isTamil = preAuthLang == "ta") {
                AuthWelcomeScreen(
                    languageCode = preAuthLang,
                    onLanguageChange = { preAuthLang = it },
                    onAuthSuccess = { currentUser = Firebase.auth.currentUser }
                )
            }
        }
    } else {
        val uid = user.uid
        val isVerifiedAdmin = user.email.equals(BOOTSTRAPPED_ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
        key(uid) {
            val viewModel: MainViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY])
                        val dbId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(dbId)
                        MainViewModel(
                            repository = TractorNanbanRepository(db),
                            weatherService = WeatherService(),
                            currentUserId = uid,
                            currentUserEmail = user.email ?: "",
                            currentUserDisplayName = user.displayName ?: "Farmer",
                            isVerifiedAdmin = isVerifiedAdmin
                        )
                    }
                }
            )
            AuthenticatedAppShell(
                viewModel = viewModel,
                onSignOut = {
                    signOutUser(credentialManager, scope) {
                        currentUser = null
                    }
                }
            )
        }
    }
}

@SuppressLint("MissingPermission")
@Composable
private fun AuthenticatedAppShell(
    viewModel: MainViewModel,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val langCode by viewModel.languageCode.collectAsStateWithLifecycle()
    val strings = remember(langCode) { stringsForLanguage(langCode) }
    val activeRole by viewModel.activeRole.collectAsStateWithLifecycle()
    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val location by viewModel.location.collectAsStateWithLifecycle()
    val weatherState by viewModel.weatherState.collectAsStateWithLifecycle()
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val showDemo by viewModel.showDemoShowcase.collectAsStateWithLifecycle()
    val marketplaceTractors by viewModel.marketplaceTractors.collectAsStateWithLifecycle()
    val filteredTractors by viewModel.filteredTractors.collectAsStateWithLifecycle()
    val ownerTractorsState by viewModel.ownerTractorsState.collectAsStateWithLifecycle()
    val farmerBookingsState by viewModel.farmerBookingsState.collectAsStateWithLifecycle()
    val ownerBookingsState by viewModel.ownerBookingsState.collectAsStateWithLifecycle()
    val reviewsState by viewModel.publicReviewsState.collectAsStateWithLifecycle()
    val maintenanceState by viewModel.maintenanceState.collectAsStateWithLifecycle()
    val notificationsState by viewModel.notificationsState.collectAsStateWithLifecycle()
    val complaintsState by viewModel.userComplaintsState.collectAsStateWithLifecycle()
    val configState by viewModel.platformConfigState.collectAsStateWithLifecycle()
    val adminUsersState by viewModel.adminAllUsersState.collectAsStateWithLifecycle()
    val adminTractorsState by viewModel.adminAllTractorsState.collectAsStateWithLifecycle()
    val adminBookingsState by viewModel.adminAllBookingsState.collectAsStateWithLifecycle()
    val adminComplaintsState by viewModel.adminAllComplaintsState.collectAsStateWithLifecycle()
    val chatMessagesState by viewModel.activeChatMessages.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(snackbarMsg) {
        if (snackbarMsg != null) {
            snackbarHostState.showSnackbar(snackbarMsg!!)
            viewModel.consumeSnackbar()
        }
    }

    // Real GPS FusedLocationProviderClient handler
    fun fetchRealGpsLocation() {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!hasFine && !hasCoarse) return
        val client = LocationServices.getFusedLocationProviderClient(context)
        client.lastLocation.addOnSuccessListener { loc ->
            if (loc != null) {
                viewModel.updateLocation(
                    label = String.format("Live GPS (%.2f, %.2f)", loc.latitude, loc.longitude),
                    lat = loc.latitude,
                    lon = loc.longitude,
                    isGpsLive = true
                )
                viewModel.showMessage("GPS location updated")
            } else {
                viewModel.showMessage("GPS fix unavailable right now — using selected district.")
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        if (perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            fetchRealGpsLocation()
        } else {
            viewModel.showMessage("Location permission denied — choose your district manually.")
        }
    }

    val requestLiveGps: () -> Unit = {
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasFine || hasCoarse) {
            fetchRealGpsLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    CompositionLocalProvider(LocalAppStrings provides strings) {
        TractorNanbanTheme(isTamil = langCode == "ta") {
            when (val pState = profileState) {
                UiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is UiState.Error -> {
                    RoleAndProfileSetupScreen(
                        uid = viewModel.currentUserId,
                        defaultName = viewModel.currentUserDisplayName,
                        defaultEmail = viewModel.currentUserEmail,
                        currentLang = langCode,
                        onLanguageChange = viewModel::setLanguage,
                        onSaveProfile = { viewModel.saveProfile(it, isNew = true) }
                    )
                }
                is UiState.Success -> {
                    val profile = pState.data
                    if (profile == null) {
                        RoleAndProfileSetupScreen(
                            uid = viewModel.currentUserId,
                            defaultName = viewModel.currentUserDisplayName,
                            defaultEmail = viewModel.currentUserEmail,
                            currentLang = langCode,
                            onLanguageChange = viewModel::setLanguage,
                            onSaveProfile = { viewModel.saveProfile(it, isNew = true) }
                        )
                    } else {
                        var selectedTabId by remember(activeRole) {
                            mutableStateOf(
                                when (activeRole) {
                                    UserRole.FARMER -> "home"
                                    UserRole.OWNER -> "owner_dash"
                                    UserRole.ADMIN -> "admin_dash"
                                }
                            )
                        }
                        var toolsInitialTab by remember { mutableIntStateOf(0) }
                        var subScreen by remember { mutableStateOf<SubScreen>(SubScreen.None) }
                        var reportTarget by remember { mutableStateOf<Triple<String, String?, String?>?>(null) }

                        val ownerTractors = (ownerTractorsState as? UiState.Success)?.data.orEmpty()
                        val farmerBookings = (farmerBookingsState as? UiState.Success)?.data.orEmpty()
                        val ownerBookings = (ownerBookingsState as? UiState.Success)?.data.orEmpty()
                        val reviews = (reviewsState as? UiState.Success)?.data.orEmpty()
                        val maintenance = (maintenanceState as? UiState.Success)?.data.orEmpty()
                        val notifications = (notificationsState as? UiState.Success)?.data.orEmpty()
                        val userComplaints = (complaintsState as? UiState.Success)?.data.orEmpty()
                        val platformConfig = (configState as? UiState.Success)?.data ?: PlatformConfig()
                        val unreadNotifs = notifications.count { !it.readStatus }

                        val navTabs = remember(activeRole, strings) {
                            when (activeRole) {
                                UserRole.FARMER -> listOf(
                                    NavTabItem("home", strings.navHome, Icons.Rounded.Home),
                                    NavTabItem("explore", strings.navExplore, Icons.Rounded.Explore),
                                    NavTabItem("bookings", strings.navBookings, Icons.Rounded.CalendarMonth),
                                    NavTabItem("tools", strings.navTools, Icons.Rounded.Handyman),
                                    NavTabItem("profile", strings.navProfile, Icons.Rounded.Person)
                                )
                                UserRole.OWNER -> listOf(
                                    NavTabItem("owner_dash", strings.navOwnerDash, Icons.Rounded.Dashboard),
                                    NavTabItem("owner_fleet", strings.navFleet, Icons.Rounded.Agriculture),
                                    NavTabItem("owner_requests", strings.navRequests, Icons.Rounded.Inbox),
                                    NavTabItem("profile", strings.navProfile, Icons.Rounded.Person)
                                )
                                UserRole.ADMIN -> listOf(
                                    NavTabItem("admin_dash", strings.navAdminDash, Icons.Rounded.AdminPanelSettings),
                                    NavTabItem("profile", strings.navProfile, Icons.Rounded.Person)
                                )
                            }
                        }

                        // Full-screen SubScreen handling
                        when (val currentSub = subScreen) {
                            is SubScreen.TractorDetails -> {
                                TractorDetailScreen(
                                    tractor = currentSub.tractor,
                                    location = location,
                                    reviews = reviews,
                                    isSaved = currentSub.tractor.id in profile.savedTractorIds,
                                    isFavouriteOwner = currentSub.tractor.ownerId in profile.favouriteOwnerIds,
                                    onBack = { subScreen = SubScreen.None },
                                    onToggleSave = { viewModel.toggleSavedTractor(currentSub.tractor.id) },
                                    onToggleFavOwner = { viewModel.toggleFavouriteOwner(currentSub.tractor.ownerId) },
                                    onReportOwner = {
                                        reportTarget = Triple(currentSub.tractor.ownerName, currentSub.tractor.ownerId, null)
                                    },
                                    onBookNow = { subScreen = SubScreen.BookingWizard(currentSub.tractor, false) }
                                )
                            }
                            is SubScreen.BookingWizard -> {
                                BookingWizardScreen(
                                    tractor = currentSub.tractor,
                                    profile = profile,
                                    location = location,
                                    platformConfig = platformConfig,
                                    initialEmergency = currentSub.emergency,
                                    hasConflict = viewModel::hasBookingConflict,
                                    onRequestLiveGps = requestLiveGps,
                                    onBack = { subScreen = SubScreen.None },
                                    onConfirmBooking = { booking ->
                                        viewModel.createBooking(booking) { createdId ->
                                            subScreen = SubScreen.BookingDetails(createdId, isOwnerView = false)
                                        }
                                    }
                                )
                            }
                            is SubScreen.BookingDetails -> {
                                val allBookings = farmerBookings + ownerBookings
                                val liveBooking = allBookings.firstOrNull { it.id == currentSub.bookingId }
                                if (liveBooking != null) {
                                    BookingDetailAndTrackingScreen(
                                        booking = liveBooking,
                                        isOwnerView = currentSub.isOwnerView,
                                        onBack = { subScreen = SubScreen.None },
                                        onOpenChat = {
                                            viewModel.openChatForBooking(liveBooking.id)
                                            subScreen = SubScreen.BookingChat(liveBooking)
                                        },
                                        onCancelBooking = { viewModel.farmerCancelBooking(liveBooking) },
                                        onRescheduleBooking = { d, t, r -> viewModel.farmerRescheduleBooking(liveBooking, d, t, r) },
                                        onPayBooking = { method -> viewModel.recordDemoPayment(liveBooking, method) },
                                        onSubmitReview = { rating, comment -> viewModel.submitReview(liveBooking, rating, comment) },
                                        onRepeatBooking = {
                                            val matching = marketplaceTractors.firstOrNull { it.id == liveBooking.tractorId }
                                            if (matching != null) subScreen = SubScreen.BookingWizard(matching, false)
                                            else subScreen = SubScreen.None
                                        },
                                        onReportDispute = {
                                            reportTarget = Triple(
                                                if (currentSub.isOwnerView) liveBooking.farmerName else liveBooking.ownerName,
                                                if (currentSub.isOwnerView) liveBooking.farmerId else liveBooking.ownerId,
                                                liveBooking.id
                                            )
                                        },
                                        onOwnerAdvanceStatus = { next -> viewModel.ownerUpdateBookingStatus(liveBooking, next) }
                                    )
                                } else {
                                    subScreen = SubScreen.None
                                }
                            }
                            is SubScreen.BookingChat -> {
                                val msgs = (chatMessagesState as? UiState.Success)?.data.orEmpty()
                                BookingChatScreen(
                                    booking = currentSub.booking,
                                    currentUserId = viewModel.currentUserId,
                                    messages = msgs,
                                    onBack = {
                                        viewModel.openChatForBooking(null)
                                        subScreen = SubScreen.BookingDetails(
                                            currentSub.booking.id,
                                            isOwnerView = activeRole == UserRole.OWNER
                                        )
                                    },
                                    onSendMessage = { text -> viewModel.sendChatMessage(currentSub.booking, text) }
                                )
                            }
                            is SubScreen.AddEditTractor -> {
                                AddEditTractorScreen(
                                    existingTractor = currentSub.existing,
                                    profile = profile,
                                    location = location,
                                    onBack = { subScreen = SubScreen.None },
                                    onSave = { t ->
                                        if (currentSub.existing == null) {
                                            viewModel.addTractor(t) { subScreen = SubScreen.None }
                                        } else {
                                            viewModel.updateTractor(currentSub.existing.id, t) { subScreen = SubScreen.None }
                                        }
                                    }
                                )
                            }
                            SubScreen.OwnerMaintenance -> {
                                OwnerMaintenanceScreen(
                                    tractors = ownerTractors,
                                    records = maintenance,
                                    onBack = { subScreen = SubScreen.None },
                                    onAddRecord = { viewModel.addMaintenanceRecord(it) },
                                    onMarkDone = { viewModel.markMaintenanceDone(it) }
                                )
                            }
                            SubScreen.Notifications -> {
                                NotificationsScreen(
                                    notifications = notifications,
                                    onBack = { subScreen = SubScreen.None },
                                    onNotificationClick = { notif ->
                                        if (!notif.readStatus) viewModel.markNotificationRead(notif.id)
                                        if (!notif.relatedBookingId.isNullOrBlank()) {
                                            subScreen = SubScreen.BookingDetails(
                                                notif.relatedBookingId,
                                                isOwnerView = activeRole == UserRole.OWNER
                                            )
                                        }
                                    }
                                )
                            }
                            SubScreen.None -> {
                                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                                    val useNavRail = maxWidth >= 600.dp
                                    Scaffold(
                                        contentWindowInsets = WindowInsets.safeDrawing,
                                        snackbarHost = { SnackbarHost(snackbarHostState) },
                                        bottomBar = {
                                            if (!useNavRail) {
                                                NavigationBar {
                                                    navTabs.forEach { tab ->
                                                        NavigationBarItem(
                                                            selected = selectedTabId == tab.id,
                                                            onClick = { selectedTabId = tab.id },
                                                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                                                            label = { Text(tab.label, maxLines = 1) }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    ) { innerPadding ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(innerPadding)
                                        ) {
                                            if (useNavRail) {
                                                NavigationRail {
                                                    navTabs.forEach { tab ->
                                                        NavigationRailItem(
                                                            selected = selectedTabId == tab.id,
                                                            onClick = { selectedTabId = tab.id },
                                                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                                                            label = { Text(tab.label) }
                                                        )
                                                    }
                                                }
                                            }

                                            Box(modifier = Modifier.weight(1f)) {
                                                when (selectedTabId) {
                                                    "home" -> FarmerHomeScreen(
                                                        profile = profile,
                                                        location = location,
                                                        weatherState = weatherState,
                                                        platformConfig = platformConfig,
                                                        tractors = filteredTractors,
                                                        bookings = farmerBookings,
                                                        unreadNotifications = unreadNotifs,
                                                        languageCode = langCode,
                                                        onLanguageChange = viewModel::setLanguage,
                                                        onRequestLiveGps = requestLiveGps,
                                                        onSelectDistrict = { label, lat, lon ->
                                                            viewModel.updateLocation(label, lat, lon, isGpsLive = false)
                                                        },
                                                        onOpenNotifications = { subScreen = SubScreen.Notifications },
                                                        onSearchQuery = { q ->
                                                            viewModel.updateFilters { it.copy(query = q) }
                                                            selectedTabId = "explore"
                                                        },
                                                        onSelectService = { svc ->
                                                            viewModel.updateFilters { it.copy(selectedService = svc.name) }
                                                            selectedTabId = "explore"
                                                        },
                                                        onOpenDiscovery = { selectedTabId = "explore" },
                                                        onOpenWeather = {
                                                            toolsInitialTab = 1
                                                            selectedTabId = "tools"
                                                        },
                                                        onEmergencyBooking = {
                                                            val nearest = filteredTractors.firstOrNull { it.availableNow }
                                                                ?: marketplaceTractors.firstOrNull()
                                                            if (nearest != null) {
                                                                subScreen = SubScreen.BookingWizard(nearest, emergency = true)
                                                            } else {
                                                                viewModel.showMessage("No available tractors to dispatch right now.")
                                                            }
                                                        },
                                                        onTractorClick = { subScreen = SubScreen.TractorDetails(it) },
                                                        onBookingClick = { subScreen = SubScreen.BookingDetails(it.id, isOwnerView = false) }
                                                    )
                                                    "explore" -> TractorDiscoveryScreen(
                                                        tractors = filteredTractors,
                                                        filters = filters,
                                                        location = location,
                                                        showDemoShowcase = showDemo,
                                                        onToggleDemoShowcase = viewModel::toggleDemoShowcase,
                                                        onUpdateFilters = viewModel::updateFilters,
                                                        onResetFilters = viewModel::resetFilters,
                                                        onRequestLiveGps = requestLiveGps,
                                                        onTractorClick = { subScreen = SubScreen.TractorDetails(it) }
                                                    )
                                                    "bookings" -> FarmerBookingsScreen(
                                                        bookings = farmerBookings,
                                                        savedTractors = marketplaceTractors.filter { it.id in profile.savedTractorIds },
                                                        onBookingClick = { subScreen = SubScreen.BookingDetails(it.id, isOwnerView = false) },
                                                        onSavedTractorClick = { subScreen = SubScreen.TractorDetails(it) },
                                                        onExploreClick = { selectedTabId = "explore" }
                                                    )
                                                    "tools" -> SmartAgriToolsScreen(
                                                        weatherState = weatherState,
                                                        tractors = marketplaceTractors,
                                                        bookings = farmerBookings,
                                                        initialTab = toolsInitialTab,
                                                        onRefreshWeather = viewModel::refreshWeather,
                                                        onOpenBookingsForReschedule = { selectedTabId = "bookings" },
                                                        onSelectEquipmentAttachment = { att ->
                                                            viewModel.updateFilters { it.copy(selectedAttachment = att.name) }
                                                            selectedTabId = "explore"
                                                        }
                                                    )
                                                    "owner_dash" -> OwnerDashboardScreen(
                                                        profile = profile,
                                                        tractors = ownerTractors,
                                                        bookings = ownerBookings,
                                                        reviews = reviews,
                                                        maintenanceRecords = maintenance,
                                                        onAddTractor = { subScreen = SubScreen.AddEditTractor(null) },
                                                        onEditTractor = { subScreen = SubScreen.AddEditTractor(it) },
                                                        onToggleAvailability = { t, avail -> viewModel.toggleTractorAvailability(t.id, avail) },
                                                        onOpenBooking = { subScreen = SubScreen.BookingDetails(it.id, isOwnerView = true) },
                                                        onOpenMaintenance = { subScreen = SubScreen.OwnerMaintenance },
                                                        onOpenRequests = { selectedTabId = "owner_requests" }
                                                    )
                                                    "owner_fleet" -> OwnerFleetScreen(
                                                        tractors = ownerTractors,
                                                        onAddTractor = { subScreen = SubScreen.AddEditTractor(null) },
                                                        onEditTractor = { subScreen = SubScreen.AddEditTractor(it) },
                                                        onToggleAvailability = { t, avail -> viewModel.toggleTractorAvailability(t.id, avail) },
                                                        onDeleteTractor = { viewModel.deleteTractor(it.id) }
                                                    )
                                                    "owner_requests" -> OwnerRequestsScreen(
                                                        bookings = ownerBookings,
                                                        onOpenBooking = { subScreen = SubScreen.BookingDetails(it.id, isOwnerView = true) },
                                                        onAccept = { viewModel.ownerUpdateBookingStatus(it, com.example.data.model.BookingStatus.ACCEPTED) },
                                                        onReject = { viewModel.ownerUpdateBookingStatus(it, com.example.data.model.BookingStatus.REJECTED) }
                                                    )
                                                    "admin_dash" -> AdminDashboardScreen(
                                                        users = (adminUsersState as? UiState.Success)?.data.orEmpty(),
                                                        tractors = (adminTractorsState as? UiState.Success)?.data.orEmpty(),
                                                        bookings = (adminBookingsState as? UiState.Success)?.data.orEmpty(),
                                                        complaints = (adminComplaintsState as? UiState.Success)?.data.orEmpty(),
                                                        platformConfig = platformConfig,
                                                        onVerifyTractor = viewModel::adminVerifyTractor,
                                                        onProcessRefund = viewModel::adminProcessRefund,
                                                        onResolveComplaint = viewModel::adminResolveComplaint,
                                                        onUpdateConfig = viewModel::adminUpdatePlatformConfig
                                                    )
                                                    else -> ProfileAndSupportScreen(
                                                        profile = profile,
                                                        activeRole = activeRole,
                                                        isVerifiedAdmin = viewModel.isVerifiedAdmin,
                                                        languageCode = langCode,
                                                        complaints = userComplaints,
                                                        onLanguageChange = viewModel::setLanguage,
                                                        onSwitchRole = viewModel::switchRole,
                                                        onUpdateProfile = { viewModel.saveProfile(it, isNew = false) },
                                                        onSubmitComplaint = viewModel::submitComplaint,
                                                        onSignOut = onSignOut
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Contextual Report / Dispute dialog
                        reportTarget?.let { (targetName, targetUid, bookingId) ->
                            ComplaintDialog(
                                defaultTargetName = targetName,
                                onDismiss = { reportTarget = null },
                                onSubmit = { name, cat, desc ->
                                    viewModel.submitComplaint(name, targetUid, bookingId, cat, desc)
                                    reportTarget = null
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

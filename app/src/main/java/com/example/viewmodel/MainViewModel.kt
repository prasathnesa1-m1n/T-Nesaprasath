package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppNotification
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.ChatMessage
import com.example.data.model.Complaint
import com.example.data.model.DemoCatalog
import com.example.data.model.MaintenanceRecord
import com.example.data.model.PlatformConfig
import com.example.data.model.Review
import com.example.data.model.Tractor
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.data.model.WeatherSnapshot
import com.example.data.remote.TractorNanbanRepository
import com.example.data.remote.WeatherService
import com.example.util.GeoUtils
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class LocationState(
    val label: String = "Thanjavur, Tamil Nadu",
    val latitude: Double = 10.7870,
    val longitude: Double = 79.1378,
    val isGpsLive: Boolean = false
)

enum class TractorSortOption { NEAREST, LOWEST_PRICE, HIGHEST_RATING, EARLIEST_AVAILABLE }

data class DiscoveryFilters(
    val query: String = "",
    val selectedService: String? = null,
    val selectedAttachment: String? = null,
    val selectedBrand: String? = null,
    val maxPricePerHour: Double = 3000.0,
    val minHorsepower: Int = 20,
    val maxDistanceKm: Double = 150.0,
    val minRating: Double = 0.0,
    val availableOnly: Boolean = false,
    val operatorOnly: Boolean = false,
    val sortOption: TractorSortOption = TractorSortOption.NEAREST
)

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: TractorNanbanRepository,
    private val weatherService: WeatherService,
    val currentUserId: String,
    val currentUserEmail: String,
    val currentUserDisplayName: String,
    val isVerifiedAdmin: Boolean
) : ViewModel() {

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MS = 5000L
    }

    private fun <T> Flow<T>.toSafeUiState(defaultMsg: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, defaultMsg, rootError)
                emit(UiState.Error(rootError.localizedMessage ?: defaultMsg))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = UiState.Loading
            )

    // --- UI & Preferences State ---
    private val _languageCode = MutableStateFlow("en")
    val languageCode: StateFlow<String> = _languageCode.asStateFlow()

    private val _activeRole = MutableStateFlow(UserRole.FARMER)
    val activeRole: StateFlow<UserRole> = _activeRole.asStateFlow()

    private val _location = MutableStateFlow(LocationState())
    val location: StateFlow<LocationState> = _location.asStateFlow()

    private val _weatherState = MutableStateFlow<UiState<WeatherSnapshot>>(UiState.Loading)
    val weatherState: StateFlow<UiState<WeatherSnapshot>> = _weatherState.asStateFlow()

    private val _filters = MutableStateFlow(DiscoveryFilters())
    val filters: StateFlow<DiscoveryFilters> = _filters.asStateFlow()

    private val _showDemoShowcase = MutableStateFlow(true)
    val showDemoShowcase: StateFlow<Boolean> = _showDemoShowcase.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _activeChatBookingId = MutableStateFlow<String?>(null)

    // --- Firestore Real-Time Streams ---
    val userProfileState: StateFlow<UiState<UserProfile?>> =
        repository.observeUserProfile(currentUserId)
            .toSafeUiState("Unable to load profile")

    val approvedTractorsState: StateFlow<UiState<List<Tractor>>> =
        repository.observeApprovedTractors(currentUserId)
            .toSafeUiState("Unable to load marketplace tractors")

    val ownerTractorsState: StateFlow<UiState<List<Tractor>>> =
        repository.observeOwnerTractors(currentUserId)
            .toSafeUiState("Unable to load your fleet")

    val farmerBookingsState: StateFlow<UiState<List<Booking>>> =
        repository.observeFarmerBookings(currentUserId)
            .toSafeUiState("Unable to load your bookings")

    val ownerBookingsState: StateFlow<UiState<List<Booking>>> =
        repository.observeOwnerBookings(currentUserId)
            .toSafeUiState("Unable to load booking requests")

    val publicReviewsState: StateFlow<UiState<List<Review>>> =
        repository.observePublicReviews(currentUserId)
            .toSafeUiState("Unable to load reviews")

    val maintenanceState: StateFlow<UiState<List<MaintenanceRecord>>> =
        repository.observeMaintenanceRecords(currentUserId)
            .toSafeUiState("Unable to load maintenance logs")

    val notificationsState: StateFlow<UiState<List<AppNotification>>> =
        repository.observeNotifications(currentUserId)
            .toSafeUiState("Unable to load notifications")

    val userComplaintsState: StateFlow<UiState<List<Complaint>>> =
        repository.observeUserComplaints(currentUserId)
            .toSafeUiState("Unable to load reports")

    val platformConfigState: StateFlow<UiState<PlatformConfig>> =
        repository.observePlatformConfig(currentUserId)
            .toSafeUiState("Unable to load platform config")

    // Admin-only streams (gated strictly by isVerifiedAdmin to avoid PERMISSION_DENIED)
    val adminAllTractorsState: StateFlow<UiState<List<Tractor>>> =
        (if (isVerifiedAdmin) repository.observeAllTractorsForAdmin(currentUserId) else flowOf(emptyList()))
            .toSafeUiState("Unable to load admin tractors")

    val adminAllUsersState: StateFlow<UiState<List<UserProfile>>> =
        (if (isVerifiedAdmin) repository.observeAllUsersForAdmin(currentUserId) else flowOf(emptyList()))
            .toSafeUiState("Unable to load users")

    val adminAllBookingsState: StateFlow<UiState<List<Booking>>> =
        (if (isVerifiedAdmin) repository.observeAllBookingsForAdmin(currentUserId) else flowOf(emptyList()))
            .toSafeUiState("Unable to load platform bookings")

    val adminAllComplaintsState: StateFlow<UiState<List<Complaint>>> =
        (if (isVerifiedAdmin) repository.observeAllComplaintsForAdmin(currentUserId) else flowOf(emptyList()))
            .toSafeUiState("Unable to load complaints")

    val activeChatMessages: StateFlow<UiState<List<ChatMessage>>> =
        _activeChatBookingId.flatMapLatest { bookingId ->
            if (bookingId.isNullOrBlank()) flowOf(emptyList())
            else repository.observeBookingMessages(bookingId, currentUserId)
        }.toSafeUiState("Unable to load chat messages")

    // Combined marketplace list (Live Firestore approved tractors + clearly badged Demo samples when enabled)
    val marketplaceTractors: StateFlow<List<Tractor>> = combine(
        approvedTractorsState,
        showDemoShowcase
    ) { state, includeDemo ->
        val live = (state as? UiState.Success)?.data?.filter { it.activeListing } ?: emptyList()
        if (includeDemo) {
            val liveIds = live.map { it.id }.toSet()
            live + DemoCatalog.sampleTractors.filterNot { it.id in liveIds }
        } else {
            live
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), DemoCatalog.sampleTractors)

    val filteredTractors: StateFlow<List<Tractor>> = combine(
        marketplaceTractors,
        filters,
        location
    ) { tractors, f, loc ->
        val q = f.query.trim().lowercase()
        tractors.filter { t ->
            val dist = GeoUtils.distanceKm(loc.latitude, loc.longitude, t.latitude, t.longitude)
            val matchesQuery = q.isBlank() ||
                t.brand.lowercase().contains(q) ||
                t.model.lowercase().contains(q) ||
                t.village.lowercase().contains(q) ||
                t.district.lowercase().contains(q) ||
                t.ownerName.lowercase().contains(q) ||
                t.services.any { it.lowercase().replace("_", " ").contains(q) } ||
                t.attachments.any { it.lowercase().replace("_", " ").contains(q) }
            val matchesService = f.selectedService == null || f.selectedService in t.services
            val matchesAttachment = f.selectedAttachment == null || f.selectedAttachment in t.attachments
            val matchesBrand = f.selectedBrand == null || t.brand.equals(f.selectedBrand, ignoreCase = true)
            val matchesPrice = t.hourlyRate <= f.maxPricePerHour
            val matchesHp = t.horsepower >= f.minHorsepower
            val matchesDist = dist <= f.maxDistanceKm || !loc.isGpsLive
            val matchesRating = t.ratingAvg >= f.minRating
            val matchesAvail = !f.availableOnly || t.availableNow
            val matchesOp = !f.operatorOnly || t.operatorAvailable
            matchesQuery && matchesService && matchesAttachment && matchesBrand &&
                matchesPrice && matchesHp && matchesDist && matchesRating && matchesAvail && matchesOp
        }.let { list ->
            when (f.sortOption) {
                TractorSortOption.NEAREST -> list.sortedBy {
                    GeoUtils.distanceKm(loc.latitude, loc.longitude, it.latitude, it.longitude)
                }
                TractorSortOption.LOWEST_PRICE -> list.sortedBy { it.hourlyRate }
                TractorSortOption.HIGHEST_RATING -> list.sortedByDescending { it.ratingAvg }
                TractorSortOption.EARLIEST_AVAILABLE -> list.sortedByDescending { it.availableNow }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS), emptyList())

    init {
        refreshWeather()
        viewModelScope.launch {
            userProfileState.collect { state ->
                val profile = (state as? UiState.Success)?.data
                if (profile != null) {
                    _languageCode.value = profile.preferredLanguage
                    if (_activeRole.value != UserRole.ADMIN) {
                        _activeRole.value = profile.roleEnum()
                    }
                }
            }
        }
    }

    fun consumeSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    fun setLanguage(lang: String) {
        _languageCode.value = if (lang == "ta") "ta" else "en"
        val existing = (userProfileState.value as? UiState.Success)?.data ?: return
        if (existing.preferredLanguage != _languageCode.value) {
            saveProfile(existing.copy(preferredLanguage = _languageCode.value), isNew = false, silent = true)
        }
    }

    fun switchRole(role: UserRole) {
        if (role == UserRole.ADMIN && !isVerifiedAdmin) {
            showMessage("Admin access is restricted to verified platform administrators.")
            return
        }
        _activeRole.value = role
    }

    fun toggleDemoShowcase(enabled: Boolean) {
        _showDemoShowcase.value = enabled
    }

    fun updateFilters(transform: (DiscoveryFilters) -> DiscoveryFilters) {
        _filters.value = transform(_filters.value)
    }

    fun resetFilters() {
        _filters.value = DiscoveryFilters()
    }

    fun updateLocation(label: String, lat: Double, lon: Double, isGpsLive: Boolean) {
        _location.value = LocationState(label = label, latitude = lat, longitude = lon, isGpsLive = isGpsLive)
        refreshWeather()
    }

    fun refreshWeather() {
        val loc = _location.value
        viewModelScope.launch {
            _weatherState.value = UiState.Loading
            val result = weatherService.fetchWeather(loc.latitude, loc.longitude, loc.label)
            _weatherState.value = result.fold(
                onSuccess = { UiState.Success(it) },
                onFailure = { UiState.Error(it.localizedMessage ?: "Weather service offline. Check internet.") }
            )
        }
    }

    fun openChatForBooking(bookingId: String?) {
        _activeChatBookingId.value = bookingId
    }

    // --- MUTATIONS ---
    fun saveProfile(profile: UserProfile, isNew: Boolean, silent: Boolean = false) {
        viewModelScope.launch {
            val res = repository.saveUserProfile(profile, isNew)
            if (res.isSuccess) {
                _languageCode.value = profile.preferredLanguage
                if (profile.role == "OWNER") _activeRole.value = UserRole.OWNER
                else if (_activeRole.value != UserRole.ADMIN) _activeRole.value = UserRole.FARMER
                if (!silent) showMessage(if (isNew) "Welcome to Tractor Nanban!" else "Profile updated")
            } else {
                showMessage(res.exceptionOrNull()?.localizedMessage ?: "Failed to save profile")
            }
        }
    }

    fun toggleSavedTractor(tractorId: String) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.toggleSavedTractor(currentUserId, profile.savedTractorIds, tractorId)
                .onFailure { showMessage(it.localizedMessage ?: "Failed to update saved list") }
        }
    }

    fun toggleFavouriteOwner(ownerId: String) {
        val profile = (userProfileState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.toggleFavouriteOwner(currentUserId, profile.favouriteOwnerIds, ownerId)
                .onFailure { showMessage(it.localizedMessage ?: "Failed to update favourites") }
        }
    }

    fun addTractor(tractor: Tractor, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.addTractor(tractor, isAdmin = isVerifiedAdmin).fold(
                onSuccess = {
                    val msg = if (isVerifiedAdmin && tractor.verificationStatus == "APPROVED") {
                        "Tractor published to marketplace!"
                    } else {
                        "Tractor submitted! Awaiting Admin verification."
                    }
                    showMessage(msg)
                    onSuccess()
                },
                onFailure = { showMessage(it.localizedMessage ?: "Could not register tractor") }
            )
        }
    }

    fun updateTractor(tractorId: String, tractor: Tractor, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.updateTractor(tractorId, tractor).fold(
                onSuccess = {
                    showMessage("Tractor listing updated")
                    onSuccess()
                },
                onFailure = { showMessage(it.localizedMessage ?: "Failed to update tractor") }
            )
        }
    }

    fun toggleTractorAvailability(tractorId: String, available: Boolean) {
        viewModelScope.launch {
            repository.toggleTractorAvailability(tractorId, available).fold(
                onSuccess = { showMessage(if (available) "Tractor marked Available" else "Tractor marked Busy/Offline") },
                onFailure = { showMessage(it.localizedMessage ?: "Failed to update availability") }
            )
        }
    }

    fun deleteTractor(tractorId: String) {
        viewModelScope.launch {
            repository.deleteTractor(tractorId).fold(
                onSuccess = { showMessage("Tractor listing removed") },
                onFailure = { showMessage(it.localizedMessage ?: "Failed to remove tractor") }
            )
        }
    }

    fun hasBookingConflict(tractorId: String, date: String, startTime: String): Boolean {
        val myBookings = (farmerBookingsState.value as? UiState.Success)?.data.orEmpty()
        val ownerBookings = (ownerBookingsState.value as? UiState.Success)?.data.orEmpty()
        val all = (myBookings + ownerBookings).distinctBy { it.id }
        val activeStatuses = setOf(
            BookingStatus.PENDING.name,
            BookingStatus.ACCEPTED.name,
            BookingStatus.CONFIRMED.name,
            BookingStatus.OWNER_TRAVELLING.name,
            BookingStatus.WORK_STARTED.name
        )
        return all.any {
            it.tractorId == tractorId &&
                it.bookingDate == date &&
                it.startTime == startTime &&
                it.status in activeStatuses
        }
    }

    fun createBooking(booking: Booking, onCreated: (String) -> Unit = {}) {
        if (hasBookingConflict(booking.tractorId, booking.bookingDate, booking.startTime)) {
            showMessage("Schedule conflict: this tractor already has a booking on ${booking.bookingDate} at ${booking.startTime}.")
            return
        }
        viewModelScope.launch {
            repository.createBooking(booking).fold(
                onSuccess = { bookingId ->
                    // Send in-app notification to owner (and confirmation to farmer)
                    val targetOwner = if (booking.ownerId.startsWith("demo_")) currentUserId else booking.ownerId
                    repository.sendNotification(
                        recipientId = targetOwner,
                        title = if (booking.emergencyRequest) "EMERGENCY Tractor Request!" else "New Booking Request",
                        body = "${booking.farmerName} requested ${booking.tractorTitle} on ${booking.bookingDate} (${booking.startTime})",
                        category = if (booking.emergencyRequest) "EMERGENCY" else "BOOKING",
                        relatedBookingId = bookingId
                    )
                    if (targetOwner != currentUserId) {
                        repository.sendNotification(
                            recipientId = currentUserId,
                            title = "Booking Request Sent",
                            body = "Your request for ${booking.tractorTitle} is awaiting owner acceptance.",
                            category = "BOOKING",
                            relatedBookingId = bookingId
                        )
                    }
                    showMessage("Booking request submitted!")
                    onCreated(bookingId)
                },
                onFailure = { showMessage(it.localizedMessage ?: "Booking creation failed") }
            )
        }
    }

    fun ownerUpdateBookingStatus(booking: Booking, nextStatus: BookingStatus) {
        viewModelScope.launch {
            repository.updateBookingStatus(booking.id, nextStatus.name, booking.statusHistory).fold(
                onSuccess = {
                    repository.sendNotification(
                        recipientId = booking.farmerId,
                        title = "Booking ${nextStatus.name.replace('_', ' ')}",
                        body = "${booking.tractorTitle}: status updated to ${nextStatus.name.replace('_', ' ')}.",
                        category = "BOOKING",
                        relatedBookingId = booking.id
                    )
                    showMessage("Booking marked ${nextStatus.name.replace('_', ' ')}")
                },
                onFailure = { showMessage(it.localizedMessage ?: "Status update failed") }
            )
        }
    }

    fun farmerCancelBooking(booking: Booking) {
        val needsRefund = booking.paymentStatus == "PAID" || booking.paymentStatus == "DEMO_PAID"
        val nextStatus = if (needsRefund) BookingStatus.REFUND_PENDING else BookingStatus.CANCELLED
        viewModelScope.launch {
            repository.updateFarmerBookingAction(
                bookingId = booking.id,
                newStatus = nextStatus.name,
                currentHistory = booking.statusHistory,
                paymentStatus = if (needsRefund) "REFUND_PENDING" else booking.paymentStatus
            ).fold(
                onSuccess = {
                    val notifyTarget = if (booking.ownerId.startsWith("demo_")) currentUserId else booking.ownerId
                    repository.sendNotification(
                        recipientId = notifyTarget,
                        title = "Booking Cancelled",
                        body = "${booking.farmerName} cancelled ${booking.tractorTitle} on ${booking.bookingDate}.",
                        category = "BOOKING",
                        relatedBookingId = booking.id
                    )
                    showMessage(if (needsRefund) "Cancelled — Refund requested" else "Booking cancelled")
                },
                onFailure = { showMessage(it.localizedMessage ?: "Failed to cancel booking") }
            )
        }
    }

    fun farmerRescheduleBooking(booking: Booking, newDate: String, newTime: String, reason: String) {
        viewModelScope.launch {
            repository.updateFarmerBookingAction(
                bookingId = booking.id,
                newStatus = BookingStatus.PENDING.name,
                currentHistory = booking.statusHistory,
                bookingDate = newDate,
                startTime = newTime,
                rescheduleNote = reason
            ).fold(
                onSuccess = {
                    showMessage("Rescheduled to $newDate at $newTime")
                },
                onFailure = { showMessage(it.localizedMessage ?: "Failed to reschedule") }
            )
        }
    }

    fun recordDemoPayment(booking: Booking, method: String) {
        val ref = "DEMO-TXN-${System.currentTimeMillis().toString().takeLast(6)}"
        viewModelScope.launch {
            repository.updateFarmerBookingAction(
                bookingId = booking.id,
                newStatus = BookingStatus.CONFIRMED.name,
                currentHistory = booking.statusHistory,
                paymentMethod = method,
                paymentStatus = if (method == "CASH") "UNPAID" else "DEMO_PAID",
                paymentRef = ref
            ).fold(
                onSuccess = {
                    repository.sendNotification(
                        recipientId = currentUserId,
                        title = if (method == "CASH") "Cash Booking Confirmed" else "Demo Payment Recorded",
                        body = "Ref $ref for ${booking.tractorTitle} (${GeoUtils.formatInr(booking.totalAmount)})",
                        category = "PAYMENT",
                        relatedBookingId = booking.id
                    )
                    showMessage(if (method == "CASH") "Confirmed with Pay on Field (Cash)" else "Demo payment recorded ($ref)")
                },
                onFailure = { showMessage(it.localizedMessage ?: "Payment update failed") }
            )
        }
    }

    fun sendChatMessage(booking: Booking, text: String) {
        val profile = (userProfileState.value as? UiState.Success)?.data
        val senderName = profile?.fullName?.ifBlank { currentUserDisplayName } ?: currentUserDisplayName
        viewModelScope.launch {
            repository.sendChatMessage(booking, senderName, text)
                .onFailure { showMessage(it.localizedMessage ?: "Message failed to send") }
        }
    }

    fun submitReview(booking: Booking, rating: Int, comment: String) {
        val profile = (userProfileState.value as? UiState.Success)?.data
        viewModelScope.launch {
            repository.addReview(
                Review(
                    tractorId = booking.tractorId,
                    bookingId = booking.id,
                    farmerId = currentUserId,
                    farmerName = profile?.fullName?.ifBlank { currentUserDisplayName } ?: currentUserDisplayName,
                    ownerId = booking.ownerId,
                    rating = rating.toLong(),
                    comment = comment,
                    visible = true
                )
            ).fold(
                onSuccess = { showMessage("Thank you! Review published.") },
                onFailure = { showMessage(it.localizedMessage ?: "Could not submit review") }
            )
        }
    }

    fun addMaintenanceRecord(record: MaintenanceRecord, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.addMaintenanceRecord(record).fold(
                onSuccess = {
                    showMessage("Maintenance reminder saved")
                    onDone()
                },
                onFailure = { showMessage(it.localizedMessage ?: "Failed to save maintenance record") }
            )
        }
    }

    fun markMaintenanceDone(recordId: String) {
        viewModelScope.launch {
            repository.markMaintenanceCompleted(recordId).fold(
                onSuccess = { showMessage("Maintenance marked completed") },
                onFailure = { showMessage(it.localizedMessage ?: "Failed to update record") }
            )
        }
    }

    fun markNotificationRead(notifId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notifId)
        }
    }

    fun submitComplaint(targetName: String, targetUserId: String?, bookingId: String?, category: String, description: String) {
        val profile = (userProfileState.value as? UiState.Success)?.data
        viewModelScope.launch {
            repository.submitComplaint(
                Complaint(
                    reporterId = currentUserId,
                    reporterName = profile?.fullName?.ifBlank { currentUserDisplayName } ?: currentUserDisplayName,
                    targetUserId = targetUserId,
                    targetName = targetName,
                    bookingId = bookingId,
                    category = category,
                    description = description
                )
            ).fold(
                onSuccess = { showMessage("Report filed with Trust & Safety team.") },
                onFailure = { showMessage(it.localizedMessage ?: "Could not submit complaint") }
            )
        }
    }

    // --- ADMIN ACTIONS ---
    fun adminVerifyTractor(tractor: Tractor, approve: Boolean) {
        val status = if (approve) "APPROVED" else "REJECTED"
        viewModelScope.launch {
            repository.adminVerifyTractor(tractor.id, status).fold(
                onSuccess = {
                    repository.sendNotification(
                        recipientId = tractor.ownerId,
                        title = if (approve) "Tractor Approved!" else "Tractor Verification Update",
                        body = "${tractor.displayTitle()} (${tractor.registrationNumber}) has been marked $status.",
                        category = "VERIFICATION"
                    )
                    showMessage("Tractor $status")
                },
                onFailure = { showMessage(it.localizedMessage ?: "Verification failed") }
            )
        }
    }

    fun adminProcessRefund(booking: Booking) {
        viewModelScope.launch {
            repository.updateFarmerBookingAction(
                bookingId = booking.id,
                newStatus = BookingStatus.REFUNDED.name,
                currentHistory = booking.statusHistory,
                paymentStatus = "REFUNDED"
            ).fold(
                onSuccess = {
                    repository.sendNotification(
                        recipientId = booking.farmerId,
                        title = "Refund Processed",
                        body = "Refund for ${booking.tractorTitle} (${GeoUtils.formatInr(booking.totalAmount)}) completed.",
                        category = "PAYMENT",
                        relatedBookingId = booking.id
                    )
                    showMessage("Booking refunded")
                },
                onFailure = { showMessage(it.localizedMessage ?: "Refund update failed") }
            )
        }
    }

    fun adminResolveComplaint(complaintId: String, status: String, resolution: String) {
        viewModelScope.launch {
            repository.resolveComplaint(complaintId, status, resolution).fold(
                onSuccess = { showMessage("Complaint marked $status") },
                onFailure = { showMessage(it.localizedMessage ?: "Failed to update complaint") }
            )
        }
    }

    fun adminUpdatePlatformConfig(config: PlatformConfig) {
        viewModelScope.launch {
            repository.updatePlatformConfig(config).fold(
                onSuccess = { showMessage("Platform configuration saved") },
                onFailure = { showMessage(it.localizedMessage ?: "Failed to update config") }
            )
        }
    }
}

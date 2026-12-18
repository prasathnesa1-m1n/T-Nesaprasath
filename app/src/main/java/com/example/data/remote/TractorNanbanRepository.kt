package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.AppNotification
import com.example.data.model.Booking
import com.example.data.model.ChatMessage
import com.example.data.model.Complaint
import com.example.data.model.MaintenanceRecord
import com.example.data.model.PlatformConfig
import com.example.data.model.Review
import com.example.data.model.Tractor
import com.example.data.model.UserProfile
import com.example.util.OperationType
import com.example.util.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class TractorNanbanRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun <T> Flow<T>.logAndRethrow(uid: String, op: OperationType, path: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val toLog = firestoreError ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    // --- 1. USER PROFILE ---
    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        require(uid.isNotBlank()) { "UID cannot be blank" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid).snapshots()
                .map { snap ->
                    if (snap.exists()) snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    else null
                }
                .logAndRethrow(uid, OperationType.GET, path)
        )
    }

    suspend fun saveUserProfile(profile: UserProfile, isNew: Boolean): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val path = "users/$uid"
        return try {
            require(profile.fullName.trim().length in 2..100) { "Full name must be 2-100 characters" }
            val safeRole = if (profile.role == "OWNER") "OWNER" else "FARMER"
            val safeLang = if (profile.preferredLanguage == "ta") "ta" else "en"
            val docRef = db.collection("users").document(uid)

            if (isNew) {
                val payload = mapOf(
                    "userId" to uid,
                    "fullName" to profile.fullName.trim(),
                    "mobileNumber" to profile.mobileNumber.trim().take(20),
                    "email" to profile.email.trim().take(150),
                    "village" to profile.village.trim().take(100),
                    "district" to profile.district.trim().take(100),
                    "state" to profile.state.trim().ifBlank { "Tamil Nadu" }.take(100),
                    "preferredLanguage" to safeLang,
                    "role" to safeRole,
                    "avatarUri" to profile.avatarUri?.take(1000),
                    "savedTractorIds" to profile.savedTractorIds.take(50),
                    "favouriteOwnerIds" to profile.favouriteOwnerIds.take(50),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(payload).await()
            } else {
                val payload = mapOf(
                    "fullName" to profile.fullName.trim(),
                    "mobileNumber" to profile.mobileNumber.trim().take(20),
                    "village" to profile.village.trim().take(100),
                    "district" to profile.district.trim().take(100),
                    "state" to profile.state.trim().ifBlank { "Tamil Nadu" }.take(100),
                    "preferredLanguage" to safeLang,
                    "role" to safeRole,
                    "avatarUri" to profile.avatarUri?.take(1000),
                    "savedTractorIds" to profile.savedTractorIds.take(50),
                    "favouriteOwnerIds" to profile.favouriteOwnerIds.take(50),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleSavedTractor(uid: String, currentSaved: List<String>, tractorId: String): Result<Unit> {
        val path = "users/$uid"
        return try {
            require(requireUserId() == uid)
            val updated = if (tractorId in currentSaved) currentSaved - tractorId else (currentSaved + tractorId).take(50)
            db.collection("users").document(uid).update(
                mapOf(
                    "savedTractorIds" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleFavouriteOwner(uid: String, currentFavs: List<String>, ownerId: String): Result<Unit> {
        val path = "users/$uid"
        return try {
            require(requireUserId() == uid)
            val updated = if (ownerId in currentFavs) currentFavs - ownerId else (currentFavs + ownerId).take(50)
            db.collection("users").document(uid).update(
                mapOf(
                    "favouriteOwnerIds" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- 2. TRACTORS MARKETPLACE ---
    fun observeApprovedTractors(uid: String): Flow<List<Tractor>> = flow {
        emitAll(
            db.collection("tractors")
                .whereEqualTo("verificationStatus", "APPROVED")
                .snapshots()
                .map { snap -> snap.toObjects(Tractor::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, "tractors")
        )
    }

    fun observeOwnerTractors(ownerId: String): Flow<List<Tractor>> = flow {
        emitAll(
            db.collection("tractors")
                .whereEqualTo("ownerId", ownerId)
                .snapshots()
                .map { snap -> snap.toObjects(Tractor::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(ownerId, OperationType.LIST, "tractors")
        )
    }

    fun observeAllTractorsForAdmin(uid: String): Flow<List<Tractor>> = flow {
        emitAll(
            db.collection("tractors")
                .snapshots()
                .map { snap -> snap.toObjects(Tractor::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, "tractors")
        )
    }

    suspend fun addTractor(tractor: Tractor, isAdmin: Boolean): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val docRef = db.collection("tractors").document()
        return try {
            require(tractor.brand.trim().length in 2..60) { "Brand must be 2-60 characters" }
            require(tractor.model.trim().length in 1..80) { "Model is required" }
            require(tractor.registrationNumber.trim().length in 4..30) { "Registration number is required" }
            val verification = if (isAdmin && tractor.verificationStatus == "APPROVED") "APPROVED" else "PENDING"
            val payload = mapOf(
                "ownerId" to uid,
                "ownerName" to tractor.ownerName.trim().ifBlank { "Tractor Owner" }.take(100),
                "brand" to tractor.brand.trim().take(60),
                "model" to tractor.model.trim().take(80),
                "manufacturingYear" to tractor.manufacturingYear.coerceIn(1980L, 2035L),
                "horsepower" to tractor.horsepower.coerceIn(10L, 200L),
                "registrationNumber" to tractor.registrationNumber.trim().uppercase().take(30),
                "village" to tractor.village.trim().ifBlank { "Village" }.take(100),
                "district" to tractor.district.trim().ifBlank { "Thanjavur" }.take(100),
                "state" to tractor.state.trim().ifBlank { "Tamil Nadu" }.take(100),
                "latitude" to tractor.latitude.coerceIn(-90.0, 90.0),
                "longitude" to tractor.longitude.coerceIn(-180.0, 180.0),
                "serviceRadiusKm" to tractor.serviceRadiusKm.coerceIn(1L, 300L),
                "services" to tractor.services.take(20),
                "attachments" to tractor.attachments.take(20),
                "hourlyRate" to tractor.hourlyRate.coerceIn(0.0, 50000.0),
                "halfDayRate" to tractor.halfDayRate.coerceIn(0.0, 100000.0),
                "fullDayRate" to tractor.fullDayRate.coerceIn(0.0, 200000.0),
                "perAcreRate" to tractor.perAcreRate.coerceIn(0.0, 100000.0),
                "fuelIncluded" to tractor.fuelIncluded,
                "operatorAvailable" to tractor.operatorAvailable,
                "transportAvailable" to tractor.transportAvailable,
                "operatorChargePerHour" to tractor.operatorChargePerHour.coerceIn(0.0, 10000.0),
                "fuelChargePerHour" to tractor.fuelChargePerHour.coerceIn(0.0, 10000.0),
                "transportFlatFee" to tractor.transportFlatFee.coerceIn(0.0, 50000.0),
                "workingHours" to tractor.workingHours.trim().take(60),
                "availableNow" to tractor.availableNow,
                "activeListing" to tractor.activeListing,
                "demoListing" to tractor.demoListing,
                "verificationStatus" to verification,
                "ratingAvg" to 0.0,
                "ratingCount" to 0L,
                "photoUri" to tractor.photoUri?.take(1000),
                "rcDocLabel" to tractor.rcDocLabel?.take(200),
                "idProofLabel" to tractor.idProofLabel?.take(200),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateTractor(tractorId: String, tractor: Tractor): Result<Unit> {
        val path = "tractors/$tractorId"
        return try {
            requireUserId()
            require(tractorId.isNotBlank())
            val payload = mapOf(
                "ownerName" to tractor.ownerName.trim().ifBlank { "Tractor Owner" }.take(100),
                "brand" to tractor.brand.trim().take(60),
                "model" to tractor.model.trim().take(80),
                "manufacturingYear" to tractor.manufacturingYear.coerceIn(1980L, 2035L),
                "horsepower" to tractor.horsepower.coerceIn(10L, 200L),
                "registrationNumber" to tractor.registrationNumber.trim().uppercase().take(30),
                "village" to tractor.village.trim().ifBlank { "Village" }.take(100),
                "district" to tractor.district.trim().ifBlank { "Thanjavur" }.take(100),
                "state" to tractor.state.trim().ifBlank { "Tamil Nadu" }.take(100),
                "latitude" to tractor.latitude.coerceIn(-90.0, 90.0),
                "longitude" to tractor.longitude.coerceIn(-180.0, 180.0),
                "serviceRadiusKm" to tractor.serviceRadiusKm.coerceIn(1L, 300L),
                "services" to tractor.services.take(20),
                "attachments" to tractor.attachments.take(20),
                "hourlyRate" to tractor.hourlyRate.coerceIn(0.0, 50000.0),
                "halfDayRate" to tractor.halfDayRate.coerceIn(0.0, 100000.0),
                "fullDayRate" to tractor.fullDayRate.coerceIn(0.0, 200000.0),
                "perAcreRate" to tractor.perAcreRate.coerceIn(0.0, 100000.0),
                "fuelIncluded" to tractor.fuelIncluded,
                "operatorAvailable" to tractor.operatorAvailable,
                "transportAvailable" to tractor.transportAvailable,
                "operatorChargePerHour" to tractor.operatorChargePerHour.coerceIn(0.0, 10000.0),
                "fuelChargePerHour" to tractor.fuelChargePerHour.coerceIn(0.0, 10000.0),
                "transportFlatFee" to tractor.transportFlatFee.coerceIn(0.0, 50000.0),
                "workingHours" to tractor.workingHours.trim().take(60),
                "availableNow" to tractor.availableNow,
                "activeListing" to tractor.activeListing,
                "photoUri" to tractor.photoUri?.take(1000),
                "rcDocLabel" to tractor.rcDocLabel?.take(200),
                "idProofLabel" to tractor.idProofLabel?.take(200),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            db.collection("tractors").document(tractorId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleTractorAvailability(tractorId: String, availableNow: Boolean): Result<Unit> {
        val path = "tractors/$tractorId"
        return try {
            requireUserId()
            db.collection("tractors").document(tractorId).update(
                mapOf(
                    "availableNow" to availableNow,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTractor(tractorId: String): Result<Unit> {
        val path = "tractors/$tractorId"
        return try {
            requireUserId()
            db.collection("tractors").document(tractorId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun adminVerifyTractor(tractorId: String, status: String): Result<Unit> {
        val path = "tractors/$tractorId"
        return try {
            requireUserId()
            db.collection("tractors").document(tractorId).update(
                mapOf(
                    "verificationStatus" to status,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- 3. BOOKINGS ---
    fun observeFarmerBookings(farmerId: String): Flow<List<Booking>> = flow {
        emitAll(
            db.collection("bookings")
                .whereEqualTo("farmerId", farmerId)
                .snapshots()
                .map { snap -> snap.toObjects(Booking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(farmerId, OperationType.LIST, "bookings")
        )
    }

    fun observeOwnerBookings(ownerId: String): Flow<List<Booking>> = flow {
        emitAll(
            db.collection("bookings")
                .whereEqualTo("ownerId", ownerId)
                .snapshots()
                .map { snap -> snap.toObjects(Booking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(ownerId, OperationType.LIST, "bookings")
        )
    }

    fun observeAllBookingsForAdmin(uid: String): Flow<List<Booking>> = flow {
        emitAll(
            db.collection("bookings")
                .snapshots()
                .map { snap -> snap.toObjects(Booking::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, "bookings")
        )
    }

    suspend fun createBooking(booking: Booking): Result<String> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val docRef = db.collection("bookings").document()
        return try {
            val payload = mapOf(
                "farmerId" to uid,
                "farmerName" to booking.farmerName.trim().ifBlank { "Farmer" }.take(100),
                "ownerId" to booking.ownerId.trim().take(128),
                "ownerName" to booking.ownerName.trim().ifBlank { "Owner" }.take(100),
                "tractorId" to booking.tractorId.trim().take(128),
                "tractorTitle" to booking.tractorTitle.trim().take(150),
                "serviceType" to booking.serviceType.take(80),
                "attachments" to booking.attachments.take(15),
                "tractorCount" to booking.tractorCount.coerceIn(1L, 10L),
                "emergencyRequest" to booking.emergencyRequest,
                "pricingModel" to booking.pricingModel,
                "landSizeAcres" to booking.landSizeAcres.coerceIn(0.0, 5000.0),
                "durationHours" to booking.durationHours.coerceIn(1L, 720L),
                "bookingDate" to booking.bookingDate.trim().take(30),
                "startTime" to booking.startTime.trim().take(20),
                "fieldAddress" to booking.fieldAddress.trim().ifBlank { "Farm Field" }.take(300),
                "fieldLatitude" to booking.fieldLatitude.coerceIn(-90.0, 90.0),
                "fieldLongitude" to booking.fieldLongitude.coerceIn(-180.0, 180.0),
                "operatorRequested" to booking.operatorRequested,
                "specialInstructions" to booking.specialInstructions?.take(500),
                "baseAmount" to booking.baseAmount.coerceAtLeast(0.0),
                "fuelCharge" to booking.fuelCharge.coerceAtLeast(0.0),
                "operatorCharge" to booking.operatorCharge.coerceAtLeast(0.0),
                "equipmentCharge" to booking.equipmentCharge.coerceAtLeast(0.0),
                "transportCharge" to booking.transportCharge.coerceAtLeast(0.0),
                "platformFee" to booking.platformFee.coerceAtLeast(0.0),
                "taxAmount" to booking.taxAmount.coerceAtLeast(0.0),
                "totalAmount" to booking.totalAmount.coerceAtLeast(0.0),
                "status" to "PENDING",
                "paymentMethod" to booking.paymentMethod,
                "paymentStatus" to booking.paymentStatus,
                "paymentRef" to booking.paymentRef?.take(100),
                "statusHistory" to listOf("PENDING"),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun updateBookingStatus(
        bookingId: String,
        newStatus: String,
        currentHistory: List<String>
    ): Result<Unit> {
        val path = "bookings/$bookingId"
        return try {
            requireUserId()
            val updatedHistory = (currentHistory + newStatus).takeLast(25)
            db.collection("bookings").document(bookingId).update(
                mapOf(
                    "status" to newStatus,
                    "statusHistory" to updatedHistory,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateFarmerBookingAction(
        bookingId: String,
        newStatus: String,
        currentHistory: List<String>,
        paymentMethod: String? = null,
        paymentStatus: String? = null,
        paymentRef: String? = null,
        bookingDate: String? = null,
        startTime: String? = null,
        rescheduleNote: String? = null
    ): Result<Unit> {
        val path = "bookings/$bookingId"
        return try {
            requireUserId()
            val updatedHistory = (currentHistory + newStatus).takeLast(25)
            val updates = mutableMapOf<String, Any>(
                "status" to newStatus,
                "statusHistory" to updatedHistory,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            paymentMethod?.let { updates["paymentMethod"] = it }
            paymentStatus?.let { updates["paymentStatus"] = it }
            paymentRef?.let { updates["paymentRef"] = it.take(100) }
            bookingDate?.let { updates["bookingDate"] = it.take(30) }
            startTime?.let { updates["startTime"] = it.take(20) }
            rescheduleNote?.let { updates["rescheduleNote"] = it.take(300) }
            db.collection("bookings").document(bookingId).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- 4. BOOKING CHAT MESSAGES ---
    fun observeBookingMessages(bookingId: String, uid: String): Flow<List<ChatMessage>> = flow {
        val path = "bookings/$bookingId/messages"
        emitAll(
            db.collection("bookings").document(bookingId).collection("messages")
                .whereArrayContains("participantUids", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .logAndRethrow(uid, OperationType.LIST, path)
        )
    }

    suspend fun sendChatMessage(
        booking: Booking,
        senderName: String,
        text: String
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val docRef = db.collection("bookings").document(booking.id).collection("messages").document()
        return try {
            val clean = text.trim()
            require(clean.isNotEmpty() && clean.length <= 1000) { "Message must be 1-1000 characters" }
            val participants = listOf(booking.farmerId, booking.ownerId).distinct().take(2)
            val payload = mapOf(
                "bookingId" to booking.id,
                "participantUids" to participants,
                "senderId" to uid,
                "senderName" to senderName.trim().ifBlank { "User" }.take(100),
                "text" to clean,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- 5. REVIEWS ---
    fun observePublicReviews(uid: String): Flow<List<Review>> = flow {
        emitAll(
            db.collection("reviews")
                .whereEqualTo("visible", true)
                .snapshots()
                .map { snap -> snap.toObjects(Review::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, "reviews")
        )
    }

    suspend fun addReview(review: Review): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val docRef = db.collection("reviews").document()
        return try {
            val payload = mapOf(
                "tractorId" to review.tractorId.take(128),
                "bookingId" to review.bookingId.take(128),
                "farmerId" to uid,
                "farmerName" to review.farmerName.trim().ifBlank { "Farmer" }.take(100),
                "ownerId" to review.ownerId.take(128),
                "rating" to review.rating.coerceIn(1L, 5L),
                "comment" to review.comment.trim().take(500),
                "visible" to true,
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    // --- 6. MAINTENANCE MANAGER (Owner Subcollection) ---
    fun observeMaintenanceRecords(ownerId: String): Flow<List<MaintenanceRecord>> = flow {
        val path = "users/$ownerId/maintenance"
        emitAll(
            db.collection("users").document(ownerId).collection("maintenance")
                .snapshots()
                .map { snap -> snap.toObjects(MaintenanceRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(ownerId, OperationType.LIST, path)
        )
    }

    suspend fun addMaintenanceRecord(record: MaintenanceRecord): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val docRef = db.collection("users").document(uid).collection("maintenance").document()
        return try {
            val payload = mapOf(
                "ownerId" to uid,
                "tractorId" to record.tractorId.take(128),
                "tractorTitle" to record.tractorTitle.trim().take(150),
                "serviceTitle" to record.serviceTitle.trim().take(120),
                "serviceDate" to record.serviceDate.trim().take(30),
                "nextDueDate" to record.nextDueDate.trim().take(30),
                "costAmount" to record.costAmount.coerceIn(0.0, 1000000.0),
                "notes" to record.notes?.take(500),
                "status" to record.status,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun markMaintenanceCompleted(recordId: String): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val path = "users/$uid/maintenance/$recordId"
        return try {
            db.collection("users").document(uid).collection("maintenance").document(recordId)
                .update(
                    mapOf(
                        "status" to "COMPLETED",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- 7. NOTIFICATIONS ---
    fun observeNotifications(uid: String): Flow<List<AppNotification>> = flow {
        emitAll(
            db.collection("notifications")
                .whereEqualTo("recipientId", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(AppNotification::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .logAndRethrow(uid, OperationType.LIST, "notifications")
        )
    }

    suspend fun sendNotification(
        recipientId: String,
        title: String,
        body: String,
        category: String,
        relatedBookingId: String? = null
    ): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val docRef = db.collection("notifications").document()
        return try {
            val payload = mapOf(
                "recipientId" to recipientId.take(128),
                "senderId" to uid,
                "title" to title.trim().take(120),
                "body" to body.trim().take(500),
                "category" to category,
                "readStatus" to false,
                "relatedBookingId" to relatedBookingId?.take(128),
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun markNotificationRead(notifId: String): Result<Unit> {
        val path = "notifications/$notifId"
        return try {
            requireUserId()
            db.collection("notifications").document(notifId).update(mapOf("readStatus" to true)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- 8. COMPLAINTS & DISPUTES ---
    fun observeUserComplaints(uid: String): Flow<List<Complaint>> = flow {
        emitAll(
            db.collection("complaints")
                .whereEqualTo("reporterId", uid)
                .snapshots()
                .map { snap -> snap.toObjects(Complaint::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, "complaints")
        )
    }

    fun observeAllComplaintsForAdmin(uid: String): Flow<List<Complaint>> = flow {
        emitAll(
            db.collection("complaints")
                .snapshots()
                .map { snap -> snap.toObjects(Complaint::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, "complaints")
        )
    }

    suspend fun submitComplaint(complaint: Complaint): Result<Unit> {
        val uid = auth.currentUser?.uid ?: return Result.failure(IllegalStateException("Unauthenticated"))
        val docRef = db.collection("complaints").document()
        return try {
            require(complaint.description.trim().length in 5..1000) { "Please provide at least 5 characters." }
            val payload = mapOf(
                "reporterId" to uid,
                "reporterName" to complaint.reporterName.trim().ifBlank { "User" }.take(100),
                "targetUserId" to complaint.targetUserId?.take(128),
                "targetName" to complaint.targetName.trim().ifBlank { "Account" }.take(100),
                "bookingId" to complaint.bookingId?.take(128),
                "category" to complaint.category,
                "description" to complaint.description.trim().take(1000),
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            Result.failure(e)
        }
    }

    suspend fun resolveComplaint(complaintId: String, status: String, resolution: String): Result<Unit> {
        val path = "complaints/$complaintId"
        return try {
            requireUserId()
            db.collection("complaints").document(complaintId).update(
                mapOf(
                    "status" to status,
                    "adminResolution" to resolution.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- 9. ADMIN USERS & PLATFORM CONFIG ---
    fun observeAllUsersForAdmin(uid: String): Flow<List<UserProfile>> = flow {
        emitAll(
            db.collection("users")
                .snapshots()
                .map { snap -> snap.toObjects(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                .logAndRethrow(uid, OperationType.LIST, "users")
        )
    }

    fun observePlatformConfig(uid: String): Flow<PlatformConfig> = flow {
        emitAll(
            db.collection("platformConfig").document("default").snapshots()
                .map { snap ->
                    snap.toObject(PlatformConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        ?: PlatformConfig()
                }
                .logAndRethrow(uid, OperationType.GET, "platformConfig/default")
        )
    }

    suspend fun updatePlatformConfig(config: PlatformConfig): Result<Unit> {
        val path = "platformConfig/default"
        return try {
            requireUserId()
            val payload = mapOf(
                "commissionPercent" to config.commissionPercent.coerceIn(0.0, 40.0),
                "taxPercent" to config.taxPercent.coerceIn(0.0, 30.0),
                "promoBannerTitle" to config.promoBannerTitle.trim().take(120),
                "promoBannerSubtitle" to config.promoBannerSubtitle.trim().take(250),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("platformConfig").document("default").set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}

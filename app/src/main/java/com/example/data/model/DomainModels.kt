package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class UserRole { FARMER, OWNER, ADMIN }

enum class VerificationStatus { PENDING, APPROVED, REJECTED }

enum class PricingModel { HOURLY, HALF_DAY, FULL_DAY, PER_ACRE, CUSTOM }

enum class BookingStatus {
    PENDING,
    ACCEPTED,
    REJECTED,
    CONFIRMED,
    OWNER_TRAVELLING,
    WORK_STARTED,
    WORK_COMPLETED,
    CANCELLED,
    REFUND_PENDING,
    REFUNDED
}

enum class PaymentMethod { UPI, DEBIT_CARD, CREDIT_CARD, NET_BANKING, CASH }

enum class PaymentStatus { UNPAID, PAID, DEMO_PAID, REFUND_PENDING, REFUNDED }

enum class NotificationCategory { BOOKING, PAYMENT, WEATHER, VERIFICATION, EMERGENCY, SYSTEM }

enum class ComplaintCategory { NO_SHOW, PRICING_DISPUTE, SAFETY, DAMAGE, FRAUD, OTHER }

enum class ComplaintStatus { OPEN, IN_REVIEW, RESOLVED, DISMISSED }

enum class MaintenanceStatus { SCHEDULED, COMPLETED }

enum class AgriServiceType(
    val titleEn: String,
    val titleTa: String,
    val defaultPerAcreRate: Double,
    val avgHoursPerAcre: Double
) {
    LAND_PLOUGHING("Land Ploughing", "நிலம் உழுதல்", 1200.0, 1.5),
    ROTAVATOR("Rotavator", "ரோட்டாவேட்டர்", 1450.0, 1.4),
    CULTIVATOR("Cultivator", "கல்டிவேட்டர்", 1100.0, 1.2),
    HARROWING("Harrowing", "பலுகு அடித்தல்", 1250.0, 1.3),
    LAND_LEVELLING("Land Levelling", "நிலம் சமன் செய்தல்", 1800.0, 2.0),
    TRAILER_TRANSPORT("Trailer Transport", "டிரெய்லர் போக்குவரத்து", 950.0, 1.5),
    SEED_DRILLING("Seed Drilling", "விதை விதைப்பு", 1300.0, 1.2),
    SPRAYING("Spraying", "மருந்து தெளிப்பு", 850.0, 0.8),
    HARVESTING_ASSIST("Harvesting Assist", "அறுவடை உதவி", 2400.0, 2.2),
    EARTHMOVING("Earthmoving", "மண் எடுத்தல்", 2100.0, 2.0),
    AGRI_GOODS_TRANSPORT("Agri Goods Transport", "வேளாண் பொருள் போக்குவரத்து", 1050.0, 1.5),
    WATER_TANKER("Water Tanker", "நீர் டேங்கர்", 900.0, 1.2),
    CUSTOM_FARMING("Custom Farming", "தனிப்பயன் வேளாண் சேவை", 1350.0, 1.5);

    companion object {
        fun fromNameSafe(raw: String): AgriServiceType =
            entries.firstOrNull { it.name == raw } ?: CUSTOM_FARMING
    }
}

enum class EquipmentAttachment(
    val titleEn: String,
    val titleTa: String,
    val extraChargePerJob: Double
) {
    ROTAVATOR_BLADE("6ft Rotavator", "6 அடி ரோட்டாவேட்டர்", 350.0),
    MB_PLOUGH("MB Plough", "எம்பி கலப்பை", 250.0),
    DISC_HARROW("Disc Harrow", "வட்டு கலப்பை", 300.0),
    CULTIVATOR_TINES("9-Tine Cultivator", "9 கொழு கல்டிவேட்டர்", 200.0),
    LASER_LEVELLER("Laser Land Leveller", "லேசர் சமன் கருவி", 600.0),
    HYDRAULIC_TRAILER("Hydraulic Tipping Trailer", "ஹைட்ராலிக் டிரெய்லர்", 400.0),
    SEED_DRILL("Multi-Crop Seed Drill", "விதைப்பு கருவி", 350.0),
    BOOM_SPRAYER("Boom Sprayer Tank", "மருந்து தெளிப்பான்", 300.0),
    WATER_TANKER_4000L("4000L Water Tanker", "4000L நீர் டேங்கர்", 350.0),
    FRONT_LOADER("Front Earth Loader", "மண் அள்ளும் லோடர்", 550.0);

    companion object {
        fun fromNameSafe(raw: String): EquipmentAttachment? =
            entries.firstOrNull { it.name == raw }
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val fullName: String = "",
    val mobileNumber: String = "",
    val email: String = "",
    val village: String = "",
    val district: String = "",
    val state: String = "Tamil Nadu",
    val preferredLanguage: String = "en",
    val role: String = "FARMER",
    val avatarUri: String? = null,
    val savedTractorIds: List<String> = emptyList(),
    val favouriteOwnerIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun roleEnum(): UserRole =
        UserRole.entries.firstOrNull { it.name == role } ?: UserRole.FARMER
}

@Keep
@IgnoreExtraProperties
data class Tractor(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val brand: String = "",
    val model: String = "",
    val manufacturingYear: Long = 2022L,
    val horsepower: Long = 45L,
    val registrationNumber: String = "",
    val village: String = "",
    val district: String = "",
    val state: String = "Tamil Nadu",
    val latitude: Double = 10.7870,
    val longitude: Double = 79.1378,
    val serviceRadiusKm: Long = 25L,
    val services: List<String> = emptyList(),
    val attachments: List<String> = emptyList(),
    val hourlyRate: Double = 800.0,
    val halfDayRate: Double = 2800.0,
    val fullDayRate: Double = 5200.0,
    val perAcreRate: Double = 1350.0,
    val fuelIncluded: Boolean = true,
    val operatorAvailable: Boolean = true,
    val transportAvailable: Boolean = true,
    val operatorChargePerHour: Double = 150.0,
    val fuelChargePerHour: Double = 180.0,
    val transportFlatFee: Double = 250.0,
    val workingHours: String = "06:00 AM - 07:00 PM",
    val availableNow: Boolean = true,
    val activeListing: Boolean = true,
    val demoListing: Boolean = false,
    val verificationStatus: String = "PENDING",
    val ratingAvg: Double = 0.0,
    val ratingCount: Long = 0L,
    val photoUri: String? = null,
    val rcDocLabel: String? = null,
    val idProofLabel: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun displayTitle(): String = "$brand $model".trim()
    fun verificationEnum(): VerificationStatus =
        VerificationStatus.entries.firstOrNull { it.name == verificationStatus }
            ?: VerificationStatus.PENDING
}

@Keep
@IgnoreExtraProperties
data class Booking(
    @DocumentId val id: String = "",
    val farmerId: String = "",
    val farmerName: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val tractorId: String = "",
    val tractorTitle: String = "",
    val serviceType: String = "LAND_PLOUGHING",
    val attachments: List<String> = emptyList(),
    val tractorCount: Long = 1L,
    val emergencyRequest: Boolean = false,
    val pricingModel: String = "PER_ACRE",
    val landSizeAcres: Double = 2.0,
    val durationHours: Long = 3L,
    val bookingDate: String = "",
    val startTime: String = "07:00 AM",
    val fieldAddress: String = "",
    val fieldLatitude: Double = 10.7870,
    val fieldLongitude: Double = 79.1378,
    val operatorRequested: Boolean = true,
    val specialInstructions: String? = null,
    val baseAmount: Double = 0.0,
    val fuelCharge: Double = 0.0,
    val operatorCharge: Double = 0.0,
    val equipmentCharge: Double = 0.0,
    val transportCharge: Double = 0.0,
    val platformFee: Double = 0.0,
    val taxAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    val status: String = "PENDING",
    val paymentMethod: String = "UPI",
    val paymentStatus: String = "UNPAID",
    val paymentRef: String? = null,
    val rescheduleNote: String? = null,
    val statusHistory: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun statusEnum(): BookingStatus =
        BookingStatus.entries.firstOrNull { it.name == status } ?: BookingStatus.PENDING

    fun paymentStatusEnum(): PaymentStatus =
        PaymentStatus.entries.firstOrNull { it.name == paymentStatus } ?: PaymentStatus.UNPAID

    fun paymentMethodEnum(): PaymentMethod =
        PaymentMethod.entries.firstOrNull { it.name == paymentMethod } ?: PaymentMethod.UPI
}

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val bookingId: String = "",
    val participantUids: List<String> = emptyList(),
    val senderId: String = "",
    val senderName: String = "",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Review(
    @DocumentId val id: String = "",
    val tractorId: String = "",
    val bookingId: String = "",
    val farmerId: String = "",
    val farmerName: String = "",
    val ownerId: String = "",
    val rating: Long = 5L,
    val comment: String = "",
    val visible: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MaintenanceRecord(
    @DocumentId val id: String = "",
    val ownerId: String = "",
    val tractorId: String = "",
    val tractorTitle: String = "",
    val serviceTitle: String = "",
    val serviceDate: String = "",
    val nextDueDate: String = "",
    val costAmount: Double = 0.0,
    val notes: String? = null,
    val status: String = "SCHEDULED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppNotification(
    @DocumentId val id: String = "",
    val recipientId: String = "",
    val senderId: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "BOOKING",
    val readStatus: Boolean = false,
    val relatedBookingId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Complaint(
    @DocumentId val id: String = "",
    val reporterId: String = "",
    val reporterName: String = "",
    val targetUserId: String? = null,
    val targetName: String = "",
    val bookingId: String? = null,
    val category: String = "OTHER",
    val description: String = "",
    val status: String = "OPEN",
    val adminResolution: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class PlatformConfig(
    @DocumentId val id: String = "default",
    val commissionPercent: Double = 5.0,
    val taxPercent: Double = 5.0,
    val promoBannerTitle: String = "Kuruvai Harvest Offer",
    val promoBannerSubtitle: String = "Transparent pricing with verified village tractor owners",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class DailyWeather(
    val date: String,
    val maxTempC: Double,
    val minTempC: Double,
    val rainProbabilityPct: Int,
    val rainMm: Double,
    val weatherCode: Int
)

data class WeatherSnapshot(
    val locationLabel: String,
    val temperatureC: Double,
    val windSpeedKmh: Double,
    val rainProbabilityPct: Int,
    val weatherCode: Int,
    val rainAlertActive: Boolean,
    val farmingAdvisoryEn: String,
    val farmingAdvisoryTa: String,
    val forecast: List<DailyWeather>,
    val isLiveApi: Boolean = true
)

data class ServiceDirectoryItem(
    val name: String,
    val categoryEn: String,
    val categoryTa: String,
    val district: String,
    val specialization: String,
    val verifiedBadge: Boolean,
    val demoListing: Boolean = true
)

object DemoCatalog {
    val sampleTractors: List<Tractor> = listOf(
        Tractor(
            id = "demo_tractor_1",
            ownerId = "demo_owner_1",
            ownerName = "Senthil Agro Works (Demo)",
            brand = "Mahindra",
            model = "575 DI XP Plus",
            manufacturingYear = 2024L,
            horsepower = 47L,
            registrationNumber = "TN-49-DEMO-01",
            village = "Orathanadu",
            district = "Thanjavur",
            state = "Tamil Nadu",
            latitude = 10.6319,
            longitude = 79.2557,
            serviceRadiusKm = 30L,
            services = listOf("LAND_PLOUGHING", "ROTAVATOR", "CULTIVATOR", "LAND_LEVELLING"),
            attachments = listOf("ROTAVATOR_BLADE", "CULTIVATOR_TINES", "MB_PLOUGH"),
            hourlyRate = 850.0,
            halfDayRate = 3100.0,
            fullDayRate = 5800.0,
            perAcreRate = 1400.0,
            fuelIncluded = true,
            operatorAvailable = true,
            transportAvailable = true,
            operatorChargePerHour = 150.0,
            fuelChargePerHour = 0.0,
            transportFlatFee = 200.0,
            workingHours = "05:30 AM - 07:30 PM",
            availableNow = true,
            activeListing = true,
            demoListing = true,
            verificationStatus = "APPROVED",
            ratingAvg = 4.8,
            ratingCount = 34L,
            rcDocLabel = "Demo RC Verified",
            idProofLabel = "Demo Owner KYC"
        ),
        Tractor(
            id = "demo_tractor_2",
            ownerId = "demo_owner_2",
            ownerName = "Cauvery Agri Rentals (Demo)",
            brand = "John Deere",
            model = "5310 GearPro 4WD",
            manufacturingYear = 2023L,
            horsepower = 55L,
            registrationNumber = "TN-68-DEMO-02",
            village = "Kumbakonam",
            district = "Thanjavur",
            state = "Tamil Nadu",
            latitude = 10.9601,
            longitude = 79.3845,
            serviceRadiusKm = 40L,
            services = listOf("ROTAVATOR", "HARROWING", "HARVESTING_ASSIST", "EARTHMOVING", "SEED_DRILLING"),
            attachments = listOf("ROTAVATOR_BLADE", "DISC_HARROW", "LASER_LEVELLER", "FRONT_LOADER"),
            hourlyRate = 1050.0,
            halfDayRate = 3900.0,
            fullDayRate = 7200.0,
            perAcreRate = 1750.0,
            fuelIncluded = true,
            operatorAvailable = true,
            transportAvailable = true,
            operatorChargePerHour = 180.0,
            fuelChargePerHour = 0.0,
            transportFlatFee = 300.0,
            workingHours = "06:00 AM - 08:00 PM",
            availableNow = true,
            activeListing = true,
            demoListing = true,
            verificationStatus = "APPROVED",
            ratingAvg = 4.9,
            ratingCount = 52L,
            rcDocLabel = "Demo RC Verified",
            idProofLabel = "Demo Owner KYC"
        ),
        Tractor(
            id = "demo_tractor_3",
            ownerId = "demo_owner_3",
            ownerName = "Kongu Farm Fleet (Demo)",
            brand = "TAFE",
            model = "Massey Ferguson 241 DI",
            manufacturingYear = 2022L,
            horsepower = 42L,
            registrationNumber = "TN-33-DEMO-03",
            village = "Gobichettipalayam",
            district = "Erode",
            state = "Tamil Nadu",
            latitude = 11.4549,
            longitude = 77.4422,
            serviceRadiusKm = 25L,
            services = listOf("TRAILER_TRANSPORT", "AGRI_GOODS_TRANSPORT", "WATER_TANKER", "SPRAYING", "CULTIVATOR"),
            attachments = listOf("HYDRAULIC_TRAILER", "WATER_TANKER_4000L", "BOOM_SPRAYER"),
            hourlyRate = 720.0,
            halfDayRate = 2600.0,
            fullDayRate = 4900.0,
            perAcreRate = 1150.0,
            fuelIncluded = false,
            operatorAvailable = true,
            transportAvailable = true,
            operatorChargePerHour = 130.0,
            fuelChargePerHour = 210.0,
            transportFlatFee = 180.0,
            workingHours = "06:00 AM - 06:30 PM",
            availableNow = true,
            activeListing = true,
            demoListing = true,
            verificationStatus = "APPROVED",
            ratingAvg = 4.6,
            ratingCount = 19L,
            rcDocLabel = "Demo RC Verified",
            idProofLabel = "Demo Owner KYC"
        ),
        Tractor(
            id = "demo_tractor_4",
            ownerId = "demo_owner_4",
            ownerName = "Vaigai Kisan Services (Demo)",
            brand = "Sonalika",
            model = "Tiger DI 50",
            manufacturingYear = 2024L,
            horsepower = 52L,
            registrationNumber = "TN-58-DEMO-04",
            village = "Melur",
            district = "Madurai",
            state = "Tamil Nadu",
            latitude = 10.0315,
            longitude = 78.3388,
            serviceRadiusKm = 35L,
            services = listOf("LAND_PLOUGHING", "ROTAVATOR", "SEED_DRILLING", "CUSTOM_FARMING", "LAND_LEVELLING"),
            attachments = listOf("ROTAVATOR_BLADE", "SEED_DRILL", "MB_PLOUGH"),
            hourlyRate = 920.0,
            halfDayRate = 3400.0,
            fullDayRate = 6400.0,
            perAcreRate = 1550.0,
            fuelIncluded = true,
            operatorAvailable = true,
            transportAvailable = true,
            operatorChargePerHour = 160.0,
            fuelChargePerHour = 0.0,
            transportFlatFee = 220.0,
            workingHours = "05:30 AM - 07:00 PM",
            availableNow = true,
            activeListing = true,
            demoListing = true,
            verificationStatus = "APPROVED",
            ratingAvg = 4.7,
            ratingCount = 28L,
            rcDocLabel = "Demo RC Verified",
            idProofLabel = "Demo Owner KYC"
        )
    )

    val serviceDirectory: List<ServiceDirectoryItem> = listOf(
        ServiceDirectoryItem(
            name = "Sri Murugan Tractor Diesel Works",
            categoryEn = "Certified Mechanic & Pump Service",
            categoryTa = "அங்கீகரிக்கப்பட்ட மெக்கானிக் & பம்ப் சர்வீஸ்",
            district = "Thanjavur",
            specialization = "Mahindra, TAFE, Sonalika engine & hydraulic overhaul",
            verifiedBadge = true
        ),
        ServiceDirectoryItem(
            name = "Cauvery Implements & Rotavator Blades",
            categoryEn = "Agricultural Equipment Repair",
            categoryTa = "வேளாண் கருவிகள் பழுதுபார்ப்பு",
            district = "Kumbakonam",
            specialization = "Rotavator blade sharpening, gearbox & PTO shaft repair",
            verifiedBadge = true
        ),
        ServiceDirectoryItem(
            name = "Kongu Tractor Tyres & Spares",
            categoryEn = "Tyre & Genuine Spare Parts",
            categoryTa = "டயர் & அசல் உதிரிபாகங்கள்",
            district = "Erode",
            specialization = "Heavy-lug farm tyres, clutch plates, batteries & oil filters",
            verifiedBadge = true
        ),
        ServiceDirectoryItem(
            name = "Vaigai Mobile Field Rescue Unit",
            categoryEn = "24x7 Field Breakdown Mechanic",
            categoryTa = "24x7 வயல்வெளி அவசர பழுதுநீக்கம்",
            district = "Madurai",
            specialization = "On-field breakdown assistance for tractors & harvesters",
            verifiedBadge = true
        )
    )
}

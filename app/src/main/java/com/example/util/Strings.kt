package com.example.util

import androidx.compose.runtime.compositionLocalOf
import com.example.data.model.AgriServiceType
import com.example.data.model.BookingStatus
import com.example.data.model.EquipmentAttachment
import com.example.data.model.PricingModel

data class AppStrings(
    val isTamil: Boolean,
    val brandName: String,
    val taglineTamil: String,
    val taglineEnglish: String,
    val welcomeTitle: String,
    val welcomeSubtitle: String,
    val signInWithGoogle: String,
    val selectRoleTitle: String,
    val farmerRoleTitle: String,
    val farmerRoleDesc: String,
    val ownerRoleTitle: String,
    val ownerRoleDesc: String,
    val adminRoleTitle: String,
    val navHome: String,
    val navExplore: String,
    val navBookings: String,
    val navTools: String,
    val navProfile: String,
    val navOwnerDash: String,
    val navFleet: String,
    val navRequests: String,
    val navAdminDash: String,
    val navApprovals: String,
    val navUsers: String,
    val searchHint: String,
    val voiceSearchTip: String,
    val emergencyBooking: String,
    val emergencySubtitle: String,
    val nearbyTractors: String,
    val popularServices: String,
    val upcomingBookings: String,
    val specialOffer: String,
    val weatherAssistant: String,
    val bookNow: String,
    val viewDetails: String,
    val mapView: String,
    val listView: String,
    val verifiedOwner: String,
    val demoListing: String,
    val pendingApproval: String,
    val addTractor: String,
    val saveProfile: String,
    val perHour: String,
    val perAcre: String,
    val fullDay: String,
    val halfDay: String,
    val totalEstimate: String,
    val confirmBooking: String,
    val noHiddenFees: String,
    val accept: String,
    val reject: String,
    val cancelBooking: String,
    val reschedule: String,
    val chatWithOwner: String,
    val digitalInvoice: String,
    val rateService: String,
    val reportIssue: String,
    val signOut: String,
    val notifications: String,
    val maintenanceManager: String,
    val serviceDirectory: String,
    val perAcreCalculator: String,
    val seasonalInsights: String,
    val equipmentRental: String
) {
    fun serviceLabel(service: AgriServiceType): String =
        if (isTamil) service.titleTa else service.titleEn

    fun attachmentLabel(att: EquipmentAttachment): String =
        if (isTamil) att.titleTa else att.titleEn

    fun pricingLabel(model: PricingModel): String = when (model) {
        PricingModel.HOURLY -> if (isTamil) "மணி நேர வாடகை" else "Hourly Rental"
        PricingModel.HALF_DAY -> if (isTamil) "அரை நாள்" else "Half-Day (4 hrs)"
        PricingModel.FULL_DAY -> if (isTamil) "முழு நாள்" else "Full-Day (8 hrs)"
        PricingModel.PER_ACRE -> if (isTamil) "ஏக்கர் கணக்கு" else "Per-Acre Rate"
        PricingModel.CUSTOM -> if (isTamil) "பேரம் பேசிய விலை" else "Custom Negotiated"
    }

    fun statusLabel(status: BookingStatus): String = when (status) {
        BookingStatus.PENDING -> if (isTamil) "ஒப்புதல் காத்திருக்கிறது" else "Pending Approval"
        BookingStatus.ACCEPTED -> if (isTamil) "ஏற்றுக்கொள்ளப்பட்டது" else "Accepted"
        BookingStatus.REJECTED -> if (isTamil) "நிராகரிக்கப்பட்டது" else "Rejected"
        BookingStatus.CONFIRMED -> if (isTamil) "உறுதி செய்யப்பட்டது" else "Confirmed"
        BookingStatus.OWNER_TRAVELLING -> if (isTamil) "டிராக்டர் வருகிறது" else "Owner Travelling"
        BookingStatus.WORK_STARTED -> if (isTamil) "பணி தொடங்கியது" else "Work Started"
        BookingStatus.WORK_COMPLETED -> if (isTamil) "பணி முடிந்தது" else "Work Completed"
        BookingStatus.CANCELLED -> if (isTamil) "ரத்து செய்யப்பட்டது" else "Cancelled"
        BookingStatus.REFUND_PENDING -> if (isTamil) "பணம் திரும்பும் நிலை" else "Refund Pending"
        BookingStatus.REFUNDED -> if (isTamil) "பணம் திரும்பப்பெறப்பட்டது" else "Refunded"
    }
}

val EnglishStrings = AppStrings(
    isTamil = false,
    brandName = "TRACTOR NANBAN",
    taglineTamil = "உழவனின் நம்பிக்கையான நண்பன்",
    taglineEnglish = "Your Trusted Partner in Farming",
    welcomeTitle = "Smart Tractor Booking for Every Village",
    welcomeSubtitle = "Find verified tractors, rotavators & harvesters near your field with transparent per-acre and hourly pricing.",
    signInWithGoogle = "Continue with Google",
    selectRoleTitle = "Choose Your Role",
    farmerRoleTitle = "Farmer / Customer",
    farmerRoleDesc = "Book tractors, implements, weather alerts & transparent field pricing",
    ownerRoleTitle = "Tractor Owner",
    ownerRoleDesc = "List tractors, manage bookings, track earnings & maintenance",
    adminRoleTitle = "Platform Admin",
    navHome = "Home",
    navExplore = "Discover",
    navBookings = "Bookings",
    navTools = "Smart Tools",
    navProfile = "Profile",
    navOwnerDash = "Dashboard",
    navFleet = "My Fleet",
    navRequests = "Requests",
    navAdminDash = "Overview",
    navApprovals = "Approvals",
    navUsers = "Users",
    searchHint = "Search ploughing, rotavator, harvester...",
    voiceSearchTip = "Tap mic for Tamil or English voice search",
    emergencyBooking = "Emergency Tractor Needed?",
    emergencySubtitle = "Broadcast urgent request to nearby available owners right away",
    nearbyTractors = "Nearby Available Tractors",
    popularServices = "Agricultural Services",
    upcomingBookings = "Upcoming Bookings",
    specialOffer = "Seasonal Offer",
    weatherAssistant = "Field Weather Assistant",
    bookNow = "Book Now",
    viewDetails = "View Details",
    mapView = "Map",
    listView = "List",
    verifiedOwner = "Verified Owner",
    demoListing = "Demo Sample",
    pendingApproval = "Pending Admin Review",
    addTractor = "Add Tractor",
    saveProfile = "Save Profile",
    perHour = "/hr",
    perAcre = "/acre",
    fullDay = "Full Day",
    halfDay = "Half Day",
    totalEstimate = "Total Estimated Amount",
    confirmBooking = "Confirm Booking Request",
    noHiddenFees = "100% transparent pricing — zero hidden charges",
    accept = "Accept",
    reject = "Reject",
    cancelBooking = "Cancel Booking",
    reschedule = "Reschedule",
    chatWithOwner = "In-App Chat",
    digitalInvoice = "Digital Receipt",
    rateService = "Rate & Review",
    reportIssue = "Report / Dispute",
    signOut = "Sign Out",
    notifications = "Notifications",
    maintenanceManager = "Maintenance Manager",
    serviceDirectory = "Mechanic Directory",
    perAcreCalculator = "Per-Acre Calculator",
    seasonalInsights = "Seasonal Demand",
    equipmentRental = "Equipment Rental"
)

val TamilStrings = AppStrings(
    isTamil = true,
    brandName = "டிராக்டர் நண்பன்",
    taglineTamil = "உழவனின் நம்பிக்கையான நண்பன்",
    taglineEnglish = "Your Trusted Partner in Farming",
    welcomeTitle = "ஒவ்வொரு கிராமத்திற்கும் ஸ்மார்ட் டிராக்டர் முன்பதிவு",
    welcomeSubtitle = "உங்கள் வயலுக்கு அருகிலுள்ள அங்கீகரிக்கப்பட்ட டிராக்டர்கள் மற்றும் வேளாண் கருவிகளை வெளிப்படையான விலையில் முன்பதிவு செய்யுங்கள்.",
    signInWithGoogle = "Google மூலம் தொடரவும்",
    selectRoleTitle = "உங்கள் பங்கைத் தேர்ந்தெடுக்கவும்",
    farmerRoleTitle = "விவசாயி / வாடிக்கையாளர்",
    farmerRoleDesc = "டிராக்டர், கருவிகள் முன்பதிவு, வானிலை எச்சரிக்கை & ஏக்கர் கணக்கு",
    ownerRoleTitle = "டிராக்டர் உரிமையாளர்",
    ownerRoleDesc = "டிராக்டர்களைச் சேர்க்கவும், முன்பதிவுகள், வருமானம் & பராமரிப்பை நிர்வகிக்கவும்",
    adminRoleTitle = "தள நிர்வாகி",
    navHome = "முகப்பு",
    navExplore = "தேடு",
    navBookings = "முன்பதிவு",
    navTools = "கருவிகள்",
    navProfile = "சுயவிவரம்",
    navOwnerDash = "டாஷ்போர்டு",
    navFleet = "என் டிராக்டர்",
    navRequests = "கோரிக்கைகள்",
    navAdminDash = "நிர்வாகம்",
    navApprovals = "ஒப்புதல்",
    navUsers = "பயனர்கள்",
    searchHint = "உழவு, ரோட்டாவேட்டர், அறுவடை தேடவும்...",
    voiceSearchTip = "தமிழ் குரல் தேடலுக்கு மைக்கை அழுத்தவும்",
    emergencyBooking = "அவசர டிராக்டர் தேவையா?",
    emergencySubtitle = "அருகிலுள்ள உரிமையாளர்களுக்கு உடனடி அவசர கோரிக்கை அனுப்பவும்",
    nearbyTractors = "அருகிலுள்ள டிராக்டர்கள்",
    popularServices = "வேளாண் சேவைகள்",
    upcomingBookings = "வரவிருக்கும் முன்பதிவுகள்",
    specialOffer = "பருவகால சலுகை",
    weatherAssistant = "வயல் வானிலை உதவியாளர்",
    bookNow = "முன்பதிவு செய்க",
    viewDetails = "விவரம் காண்க",
    mapView = "வரைபடம்",
    listView = "பட்டியல்",
    verifiedOwner = "சரிபார்க்கப்பட்டவர்",
    demoListing = "மாதிரி பதிவு",
    pendingApproval = "நிர்வாக ஒப்புதலில்",
    addTractor = "டிராக்டர் சேர்",
    saveProfile = "சுயவிவரம் சேமி",
    perHour = "/மணி",
    perAcre = "/ஏக்கர்",
    fullDay = "முழு நாள்",
    halfDay = "அரை நாள்",
    totalEstimate = "மொத்த மதிப்பீடு",
    confirmBooking = "முன்பதிவை உறுதி செய்க",
    noHiddenFees = "மறைமுகக் கட்டணம் இல்லை — 100% வெளிப்படையான விலை",
    accept = "ஏற்கவும்",
    reject = "நிராகரி",
    cancelBooking = "ரத்து செய்க",
    reschedule = "நேரம் மாற்று",
    chatWithOwner = "உரையாடல்",
    digitalInvoice = "டிஜிட்டல் ரசீது",
    rateService = "மதிப்பீடு செய்க",
    reportIssue = "புகார் அளி",
    signOut = "வெளியேறு",
    notifications = "அறிவிப்புகள்",
    maintenanceManager = "பராமரிப்பு மேலாளர்",
    serviceDirectory = "மெக்கானிக் வழிகாட்டி",
    perAcreCalculator = "ஏக்கர் செலவு கணக்கிடு",
    seasonalInsights = "பருவகால தேவை",
    equipmentRental = "கருவி வாடகை"
)

fun stringsForLanguage(langCode: String): AppStrings =
    if (langCode == "ta") TamilStrings else EnglishStrings

val LocalAppStrings = compositionLocalOf { EnglishStrings }

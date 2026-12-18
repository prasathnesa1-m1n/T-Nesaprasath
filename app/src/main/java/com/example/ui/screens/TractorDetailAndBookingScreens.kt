package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AgriServiceType
import com.example.data.model.Booking
import com.example.data.model.EquipmentAttachment
import com.example.data.model.PaymentMethod
import com.example.data.model.PlatformConfig
import com.example.data.model.PricingModel
import com.example.data.model.Review
import com.example.data.model.Tractor
import com.example.data.model.UserProfile
import com.example.ui.components.RatingPill
import com.example.ui.components.TractorListingImage
import com.example.ui.components.TractorStatusBadge
import com.example.ui.components.TransparentPriceRow
import com.example.ui.components.VerifiedCheckLine
import com.example.ui.theme.EmergencyContainer
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.GoldenHarvest
import com.example.ui.theme.HarvestContainer
import com.example.ui.theme.OnHarvestContainer
import com.example.util.GeoUtils
import com.example.util.LocalAppStrings
import com.example.util.PriceCalculator
import com.example.viewmodel.LocationState
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TractorDetailScreen(
    tractor: Tractor,
    location: LocationState,
    reviews: List<Review>,
    isSaved: Boolean,
    isFavouriteOwner: Boolean,
    onBack: () -> Unit,
    onToggleSave: () -> Unit,
    onToggleFavOwner: () -> Unit,
    onReportOwner: () -> Unit,
    onBookNow: () -> Unit
) {
    BackHandler(onBack = onBack)
    val strings = LocalAppStrings.current
    val distKm = GeoUtils.distanceKm(location.latitude, location.longitude, tractor.latitude, tractor.longitude)
    val etaMin = GeoUtils.estimateArrivalMinutes(distKm)
    val tractorReviews = remember(reviews, tractor.id) { reviews.filter { it.tractorId == tractor.id } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(tractor.displayTitle(), maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = onToggleSave) {
                        Icon(
                            imageVector = if (isSaved) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Save tractor",
                            tint = if (isSaved) EmergencyRed else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onToggleFavOwner) {
                        Icon(
                            imageVector = if (isFavouriteOwner) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                            contentDescription = "Favourite owner",
                            tint = if (isFavouriteOwner) GoldenHarvest else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = onReportOwner) {
                        Icon(Icons.Rounded.Flag, contentDescription = strings.reportIssue)
                    }
                }
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${GeoUtils.formatInr(tractor.hourlyRate)}${strings.perHour}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${GeoUtils.formatInr(tractor.perAcreRate)}${strings.perAcre}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Button(
                        onClick = onBookNow,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("detail_book_now_button")
                    ) {
                        Text(strings.bookNow, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        ) {
            TractorListingImage(
                photoUri = tractor.photoUri,
                contentDescription = tractor.displayTitle(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            )

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TractorStatusBadge(tractor)
                    RatingPill(rating = tractor.ratingAvg, count = tractor.ratingCount)
                }

                Column {
                    Text(
                        text = "${tractor.displayTitle()} (${tractor.manufacturingYear})",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Owner: ${tractor.ownerName} • Reg: ${tractor.registrationNumber}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${tractor.village}, ${tractor.district} • ${GeoUtils.formatDistance(distKm)}" +
                                (if (location.isGpsLive && etaMin != null) " • ETA ~$etaMin min" else ""),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Spec Chips Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpecTile(Icons.Rounded.Speed, "${tractor.horsepower} HP", "Power", Modifier.weight(1f))
                    SpecTile(Icons.Rounded.LocalGasStation, if (tractor.fuelIncluded) "Included" else "Extra", "Diesel", Modifier.weight(1f))
                    SpecTile(Icons.Rounded.Person, if (tractor.operatorAvailable) "Ready" else "No", "Operator", Modifier.weight(1f))
                    SpecTile(Icons.Rounded.LocalShipping, "${tractor.serviceRadiusKm} km", "Radius", Modifier.weight(1f))
                }

                // Transparent Rate Card
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Transparent Rental Rates", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        TransparentPriceRow("Hourly Rental", GeoUtils.formatInr(tractor.hourlyRate))
                        TransparentPriceRow("Half-Day (4 Hours)", GeoUtils.formatInr(tractor.halfDayRate))
                        TransparentPriceRow("Full-Day (8 Hours)", GeoUtils.formatInr(tractor.fullDayRate))
                        TransparentPriceRow("Per-Acre Rate", GeoUtils.formatInr(tractor.perAcreRate))
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        TransparentPriceRow("Working Hours", tractor.workingHours)
                        TransparentPriceRow("Operator Charge", if (tractor.operatorAvailable) "${GeoUtils.formatInr(tractor.operatorChargePerHour)}/hr" else "Not offered")
                        TransparentPriceRow("Transport Delivery Fee", if (tractor.transportAvailable) GeoUtils.formatInr(tractor.transportFlatFee) else "Self pickup")
                    }
                }

                // Services & Attachments
                Column {
                    Text("Supported Agricultural Services", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        tractor.services.forEach { raw ->
                            val svc = AgriServiceType.fromNameSafe(raw)
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = strings.serviceLabel(svc),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }

                if (tractor.attachments.isNotEmpty()) {
                    Column {
                        Text("Available Equipment & Attachments", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            tractor.attachments.forEach { raw ->
                                val att = EquipmentAttachment.fromNameSafe(raw)
                                Surface(
                                    shape = CircleShape,
                                    color = HarvestContainer
                                ) {
                                    Text(
                                        text = if (att != null) "${strings.attachmentLabel(att)} (+${GeoUtils.formatInr(att.extraChargePerJob)})" else raw,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = OnHarvestContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Trust & Verification Card
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Trust & Verification", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        VerifiedCheckLine("RC Document: ${tractor.rcDocLabel ?: "Submitted"}")
                        VerifiedCheckLine("Owner Identity: ${tractor.idProofLabel ?: "Submitted"}")
                        VerifiedCheckLine("Private phone numbers are protected via in-app chat")
                    }
                }

                // Customer Reviews
                Column {
                    Text("Farmer Reviews (${tractorReviews.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    if (tractorReviews.isEmpty()) {
                        Text(
                            text = "No verified reviews yet for this listing.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        tractorReviews.forEach { review ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(review.farmerName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                                        Text("${review.rating} ★", color = GoldenHarvest, fontWeight = FontWeight.Bold)
                                    }
                                    if (review.comment.isNotBlank()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(review.comment, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpecTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingWizardScreen(
    tractor: Tractor,
    profile: UserProfile?,
    location: LocationState,
    platformConfig: PlatformConfig,
    initialEmergency: Boolean,
    hasConflict: (String, String, String) -> Boolean,
    onRequestLiveGps: () -> Unit,
    onBack: () -> Unit,
    onConfirmBooking: (Booking) -> Unit
) {
    BackHandler(onBack = onBack)
    val strings = LocalAppStrings.current

    val defaultDate = remember {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, if (initialEmergency) 0 else 1)
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    var selectedService by remember { mutableStateOf(tractor.services.firstOrNull() ?: AgriServiceType.LAND_PLOUGHING.name) }
    var pricingModel by remember { mutableStateOf(PricingModel.PER_ACRE) }
    var landSizeInput by remember { mutableStateOf("2.5") }
    var durationHours by remember { mutableIntStateOf(4) }
    var tractorCount by remember { mutableIntStateOf(1) }
    var customAmountInput by remember { mutableStateOf("2500") }
    var bookingDate by remember { mutableStateOf(defaultDate) }
    var startTime by remember { mutableStateOf("06:30 AM") }
    var fieldAddress by remember {
        mutableStateOf(
            listOfNotNull(profile?.village?.takeIf { it.isNotBlank() }, profile?.district?.takeIf { it.isNotBlank() })
                .joinToString(", ")
                .ifBlank { location.label }
        )
    }
    var operatorRequested by remember { mutableStateOf(tractor.operatorAvailable) }
    var emergencyRequest by remember { mutableStateOf(initialEmergency) }
    var selectedAttachments by remember { mutableStateOf(tractor.attachments.take(1)) }
    var specialInstructions by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf(PaymentMethod.UPI) }

    val landAcres = landSizeInput.toDoubleOrNull()?.coerceAtLeast(0.25) ?: 1.0
    val customBase = customAmountInput.toDoubleOrNull() ?: 2500.0

    val breakdown = remember(
        tractor, pricingModel, durationHours, landAcres, tractorCount,
        operatorRequested, selectedAttachments, customBase, platformConfig
    ) {
        PriceCalculator.calculate(
            tractor = tractor,
            pricingModel = pricingModel,
            durationHours = durationHours,
            landSizeAcres = landAcres,
            tractorCount = tractorCount,
            operatorRequested = operatorRequested,
            selectedAttachments = selectedAttachments,
            customNegotiatedBase = customBase,
            commissionPercent = platformConfig.commissionPercent,
            taxPercent = platformConfig.taxPercent
        )
    }

    val conflictExists = remember(tractor.id, bookingDate, startTime) {
        hasConflict(tractor.id, bookingDate, startTime)
    }

    val timeSlots = listOf("05:30 AM", "06:30 AM", "08:00 AM", "10:00 AM", "02:00 PM", "04:00 PM")

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (emergencyRequest) "Emergency Booking" else "Book ${tractor.displayTitle()}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Emergency Mode Switch
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (emergencyRequest) EmergencyContainer else MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, if (emergencyRequest) EmergencyRed else MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.Bolt, contentDescription = null, tint = EmergencyRed)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("Urgent / Emergency Request", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                            Text("Prioritizes alert to tractor owner", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Switch(checked = emergencyRequest, onCheckedChange = { emergencyRequest = it })
                }
            }

            // Step 1: Agricultural Service
            Text("1. Select Agricultural Service", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val options = tractor.services.ifEmpty { AgriServiceType.entries.map { it.name } }
                options.forEach { raw ->
                    val svc = AgriServiceType.fromNameSafe(raw)
                    FilterChip(
                        selected = selectedService == raw,
                        onClick = { selectedService = raw },
                        label = { Text(strings.serviceLabel(svc)) }
                    )
                }
            }

            // Step 2: Field Location & Land Area
            Text("2. Field Location & Land Size", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = fieldAddress,
                onValueChange = { fieldAddress = it },
                label = { Text("Field Location / Village Landmark *") },
                trailingIcon = {
                    IconButton(onClick = {
                        onRequestLiveGps()
                        fieldAddress = location.label
                    }) {
                        Icon(Icons.Rounded.MyLocation, contentDescription = "Use GPS")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = landSizeInput,
                    onValueChange = { landSizeInput = it },
                    label = { Text("Land Size (Acres)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = tractorCount.toString(),
                    onValueChange = { tractorCount = (it.toIntOrNull() ?: 1).coerceIn(1, 10) },
                    label = { Text("Tractors (1-10)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            // Step 3: Schedule Date & Time
            Text("3. Booking Date & Start Time", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = bookingDate,
                onValueChange = { bookingDate = it },
                label = { Text("Date (YYYY-MM-DD)") },
                leadingIcon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                timeSlots.forEach { slot ->
                    FilterChip(
                        selected = startTime == slot,
                        onClick = { startTime = slot },
                        label = { Text(slot) },
                        leadingIcon = { Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                }
            }
            if (conflictExists) {
                Surface(shape = MaterialTheme.shapes.small, color = EmergencyContainer) {
                    Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Warning, contentDescription = null, tint = EmergencyRed)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Schedule conflict detected on $bookingDate at $startTime. Choose another time slot.",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmergencyRed
                        )
                    }
                }
            }

            // Step 4: Pricing Model, Operator & Attachments
            Text("4. Pricing Plan, Operator & Attachments", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PricingModel.entries.forEach { pm ->
                    FilterChip(
                        selected = pricingModel == pm,
                        onClick = { pricingModel = pm },
                        label = { Text(strings.pricingLabel(pm)) }
                    )
                }
            }

            if (pricingModel == PricingModel.HOURLY) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Hours: $durationHours hrs", fontWeight = FontWeight.Bold)
                    OutlinedButton(onClick = { durationHours = (durationHours - 1).coerceAtLeast(1) }) { Text("-") }
                    OutlinedButton(onClick = { durationHours = (durationHours + 1).coerceAtMost(24) }) { Text("+") }
                }
            } else if (pricingModel == PricingModel.CUSTOM) {
                OutlinedTextField(
                    value = customAmountInput,
                    onValueChange = { customAmountInput = it },
                    label = { Text("Negotiated Base Price (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (tractor.operatorAvailable) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Include Experienced Operator (+${GeoUtils.formatInr(tractor.operatorChargePerHour)}/hr)")
                    Switch(checked = operatorRequested, onCheckedChange = { operatorRequested = it })
                }
            }

            if (tractor.attachments.isNotEmpty()) {
                Text("Select Attachments", style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    tractor.attachments.forEach { raw ->
                        val att = EquipmentAttachment.fromNameSafe(raw)
                        val picked = raw in selectedAttachments
                        FilterChip(
                            selected = picked,
                            onClick = {
                                selectedAttachments = if (picked) selectedAttachments - raw else selectedAttachments + raw
                            },
                            label = { Text(att?.let { strings.attachmentLabel(it) } ?: raw) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = specialInstructions,
                onValueChange = { specialInstructions = it },
                label = { Text("Field Details & Special Instructions") },
                placeholder = { Text("e.g., Wet clay paddy soil, narrow canal bridge entrance") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            // Step 5: Payment Method Selection (Transparent Demo Gateway Notice)
            Text("5. Preferred Payment Method", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaymentMethod.entries.forEach { method ->
                    FilterChip(
                        selected = paymentMethod == method,
                        onClick = { paymentMethod = method },
                        label = { Text(method.name.replace('_', ' ')) }
                    )
                }
            }
            Text(
                text = "Online Indian payment gateway (UPI/Cards/NetBanking) runs in transparent Demo Mode until merchant keys are connected. No card numbers are stored.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Step 6: Complete Transparent Price Breakdown
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Price Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(strings.noHiddenFees, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    Spacer(modifier = Modifier.height(10.dp))
                    TransparentPriceRow("Base Rental (x$tractorCount)", GeoUtils.formatInr(breakdown.baseAmount))
                    TransparentPriceRow("Fuel Charges", if (tractor.fuelIncluded) "Included (₹0)" else GeoUtils.formatInr(breakdown.fuelCharge))
                    TransparentPriceRow("Operator Charges", GeoUtils.formatInr(breakdown.operatorCharge))
                    TransparentPriceRow("Equipment / Attachments", GeoUtils.formatInr(breakdown.equipmentCharge))
                    TransparentPriceRow("Transport / Delivery", GeoUtils.formatInr(breakdown.transportCharge))
                    TransparentPriceRow("Platform Fee (${platformConfig.commissionPercent}%)", GeoUtils.formatInr(breakdown.platformFee))
                    TransparentPriceRow("GST / Taxes (${platformConfig.taxPercent}%)", GeoUtils.formatInr(breakdown.taxAmount))
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    TransparentPriceRow(
                        label = strings.totalEstimate,
                        value = GeoUtils.formatInr(breakdown.totalAmount),
                        bold = true,
                        accent = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Button(
                onClick = {
                    onConfirmBooking(
                        Booking(
                            farmerName = profile?.fullName?.ifBlank { "Farmer" } ?: "Farmer",
                            ownerId = tractor.ownerId,
                            ownerName = tractor.ownerName,
                            tractorId = tractor.id,
                            tractorTitle = tractor.displayTitle(),
                            serviceType = selectedService,
                            attachments = selectedAttachments,
                            tractorCount = tractorCount.toLong(),
                            emergencyRequest = emergencyRequest,
                            pricingModel = pricingModel.name,
                            landSizeAcres = landAcres,
                            durationHours = durationHours.toLong(),
                            bookingDate = bookingDate,
                            startTime = startTime,
                            fieldAddress = fieldAddress.ifBlank { location.label },
                            fieldLatitude = location.latitude,
                            fieldLongitude = location.longitude,
                            operatorRequested = operatorRequested,
                            specialInstructions = specialInstructions.takeIf { it.isNotBlank() },
                            baseAmount = breakdown.baseAmount,
                            fuelCharge = breakdown.fuelCharge,
                            operatorCharge = breakdown.operatorCharge,
                            equipmentCharge = breakdown.equipmentCharge,
                            transportCharge = breakdown.transportCharge,
                            platformFee = breakdown.platformFee,
                            taxAmount = breakdown.taxAmount,
                            totalAmount = breakdown.totalAmount,
                            paymentMethod = paymentMethod.name,
                            paymentStatus = "UNPAID"
                        )
                    )
                },
                enabled = !conflictExists && fieldAddress.isNotBlank(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (emergencyRequest) EmergencyRed else MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("confirm_booking_button")
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${strings.confirmBooking} • ${GeoUtils.formatInr(breakdown.totalAmount)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

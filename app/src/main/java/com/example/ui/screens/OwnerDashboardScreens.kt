package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AgriServiceType
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.EquipmentAttachment
import com.example.data.model.MaintenanceRecord
import com.example.data.model.Review
import com.example.data.model.Tractor
import com.example.data.model.UserProfile
import com.example.ui.components.BookingStatusBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.TractorListingImage
import com.example.ui.components.TractorStatusBadge
import com.example.ui.components.TransparentPriceRow
import com.example.ui.theme.AgricultureGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.GoldenHarvest
import com.example.ui.theme.MonsoonSky
import com.example.util.GeoUtils
import com.example.util.LocalAppStrings
import com.example.viewmodel.LocationState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OwnerDashboardScreen(
    profile: UserProfile?,
    tractors: List<Tractor>,
    bookings: List<Booking>,
    reviews: List<Review>,
    maintenanceRecords: List<MaintenanceRecord>,
    onAddTractor: () -> Unit,
    onEditTractor: (Tractor) -> Unit,
    onToggleAvailability: (Tractor, Boolean) -> Unit,
    onOpenBooking: (Booking) -> Unit,
    onOpenMaintenance: () -> Unit,
    onOpenRequests: () -> Unit
) {
    val strings = LocalAppStrings.current
    val todayStr = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
    val monthPrefix = remember { todayStr.take(7) }

    val availableCount = tractors.count { it.availableNow && it.activeListing }
    val pendingBookings = bookings.filter { it.statusEnum() == BookingStatus.PENDING }
    val acceptedBookings = bookings.filter {
        it.statusEnum() in setOf(BookingStatus.ACCEPTED, BookingStatus.CONFIRMED, BookingStatus.OWNER_TRAVELLING, BookingStatus.WORK_STARTED)
    }
    val completedBookings = bookings.filter { it.statusEnum() == BookingStatus.WORK_COMPLETED }
    val todayBookings = bookings.count { it.bookingDate == todayStr }

    val totalRevenue = completedBookings.sumOf { it.totalAmount - it.platformFee - it.taxAmount }
    val monthlyRevenue = completedBookings
        .filter { it.bookingDate.startsWith(monthPrefix) }
        .sumOf { it.totalAmount - it.platformFee - it.taxAmount }
    val dailyRevenue = completedBookings
        .filter { it.bookingDate == todayStr }
        .sumOf { it.totalAmount - it.platformFee - it.taxAmount }

    val ownerReviews = remember(reviews, profile) {
        reviews.filter { it.ownerId == profile?.userId }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (strings.isTamil) "உரிமையாளர் டாஷ்போர்டு" else "Owner Dashboard",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = profile?.fullName ?: "Tractor Partner",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onAddTractor,
                    modifier = Modifier.testTag("owner_add_tractor_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.addTractor)
                }
            }
        }

        // KPI Grid Row 1 & 2
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiMetricCard("Total Fleet", "${tractors.size}", Icons.Rounded.Agriculture, DeepForestGreen, Modifier.weight(1f))
                KpiMetricCard("Available Now", "$availableCount", Icons.Rounded.CheckCircle, AgricultureGreen, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiMetricCard("Pending Req", "${pendingBookings.size}", Icons.Rounded.HourglassTop, GoldenHarvest, Modifier.weight(1f))
                KpiMetricCard("Completed", "${completedBookings.size}", Icons.Rounded.TaskAlt, MonsoonSky, Modifier.weight(1f))
            }
        }

        // Earnings & Payout Summary Card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = DeepForestGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Earnings & Payouts", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    TransparentPriceRow("Today's Earnings", GeoUtils.formatInr(dailyRevenue))
                    TransparentPriceRow("Monthly Earnings", GeoUtils.formatInr(monthlyRevenue))
                    TransparentPriceRow("Total Net Revenue", GeoUtils.formatInr(totalRevenue), bold = true, accent = DeepForestGreen)
                    TransparentPriceRow("Today's Scheduled Jobs", "$todayBookings booking(s)")
                    TransparentPriceRow("Active Accepted Jobs", "${acceptedBookings.size}")
                }
            }
        }

        // Quick Fleet Availability Switches
        item {
            SectionHeader(
                title = "Quick Availability Switch",
                actionText = strings.maintenanceManager,
                onActionClick = onOpenMaintenance
            )
        }
        if (tractors.isEmpty()) {
            item {
                EmptyStateCard(
                    title = "No tractors registered yet",
                    subtitle = "Add your tractor details, hourly/acre rates, and RC verification to start receiving farmer bookings.",
                    actionLabel = strings.addTractor,
                    onAction = onAddTractor
                )
            }
        } else {
            items(tractors, key = { "dash_${it.id}" }) { tractor ->
                Card(
                    onClick = { onEditTractor(tractor) },
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            TractorStatusBadge(tractor)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(tractor.displayTitle(), fontWeight = FontWeight.Bold)
                            Text(
                                "${tractor.registrationNumber} • ${GeoUtils.formatInr(tractor.hourlyRate)}/hr",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Switch(
                                checked = tractor.availableNow,
                                onCheckedChange = { onToggleAvailability(tractor, it) },
                                modifier = Modifier.testTag("availability_switch_${tractor.id}")
                            )
                            Text(
                                text = if (tractor.availableNow) "ONLINE" else "OFFLINE",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (tractor.availableNow) AgricultureGreen else EmergencyRed,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Pending Requests Preview
        if (pendingBookings.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Pending Booking Requests (${pendingBookings.size})",
                    actionText = "View All",
                    onActionClick = onOpenRequests
                )
            }
            items(pendingBookings.take(3), key = { "req_${it.id}" }) { booking ->
                BookingSummaryCard(booking = booking, onClick = { onOpenBooking(booking) })
            }
        }

        // Maintenance Reminders Preview
        item {
            Card(
                onClick = onOpenMaintenance,
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Build, contentDescription = null, tint = DeepForestGreen)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.maintenanceManager, fontWeight = FontWeight.Bold)
                        Text(
                            "${maintenanceRecords.count { it.status == "SCHEDULED" }} upcoming service reminder(s)",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Text("Open", color = DeepForestGreen, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (ownerReviews.isNotEmpty()) {
            item {
                Text("Recent Customer Reviews (${ownerReviews.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(ownerReviews.take(3), key = { it.id }) { rev ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("${rev.farmerName} • ${rev.rating} ★", fontWeight = FontWeight.Bold)
                        Text(rev.comment, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun OwnerFleetScreen(
    tractors: List<Tractor>,
    onAddTractor: () -> Unit,
    onEditTractor: (Tractor) -> Unit,
    onToggleAvailability: (Tractor, Boolean) -> Unit,
    onDeleteTractor: (Tractor) -> Unit
) {
    val strings = LocalAppStrings.current
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddTractor,
                containerColor = DeepForestGreen,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = strings.addTractor)
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("My Tractor Fleet (${tractors.size})", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    "New listings require Admin document verification before appearing to farmers.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (tractors.isEmpty()) {
                item {
                    EmptyStateCard(
                        title = "Add your first tractor",
                        subtitle = "Register multiple tractors with custom hourly, daily, and per-acre pricing.",
                        actionLabel = strings.addTractor,
                        onAction = onAddTractor
                    )
                }
            } else {
                items(tractors, key = { it.id }) { tractor ->
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column {
                            TractorListingImage(
                                photoUri = tractor.photoUri,
                                contentDescription = tractor.displayTitle(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                            )
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TractorStatusBadge(tractor)
                                    Switch(
                                        checked = tractor.availableNow,
                                        onCheckedChange = { onToggleAvailability(tractor, it) }
                                    )
                                }
                                Text("${tractor.displayTitle()} • ${tractor.horsepower} HP", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${tractor.registrationNumber} • ${tractor.village}, ${tractor.district}", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    "${GeoUtils.formatInr(tractor.hourlyRate)}/hr • ${GeoUtils.formatInr(tractor.perAcreRate)}/acre • ${GeoUtils.formatInr(tractor.fullDayRate)}/day",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DeepForestGreen,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(onClick = { onEditTractor(tractor) }, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Edit")
                                    }
                                    OutlinedButton(
                                        onClick = { onDeleteTractor(tractor) },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EmergencyRed),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Delete")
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTractorScreen(
    existingTractor: Tractor?,
    profile: UserProfile?,
    location: LocationState,
    onBack: () -> Unit,
    onSave: (Tractor) -> Unit
) {
    BackHandler(onBack = onBack)
    val strings = LocalAppStrings.current

    var ownerName by remember { mutableStateOf(existingTractor?.ownerName ?: profile?.fullName ?: "") }
    var brand by remember { mutableStateOf(existingTractor?.brand ?: "Mahindra") }
    var model by remember { mutableStateOf(existingTractor?.model ?: "") }
    var year by remember { mutableStateOf((existingTractor?.manufacturingYear ?: 2024L).toString()) }
    var hp by remember { mutableStateOf((existingTractor?.horsepower ?: 47L).toString()) }
    var regNumber by remember { mutableStateOf(existingTractor?.registrationNumber ?: "TN-") }
    var village by remember { mutableStateOf(existingTractor?.village ?: profile?.village ?: "") }
    var district by remember { mutableStateOf(existingTractor?.district ?: profile?.district ?: "Thanjavur") }
    var stateName by remember { mutableStateOf(existingTractor?.state ?: profile?.state ?: "Tamil Nadu") }
    var lat by remember { mutableStateOf(existingTractor?.latitude ?: location.latitude) }
    var lon by remember { mutableStateOf(existingTractor?.longitude ?: location.longitude) }
    var radiusKm by remember { mutableStateOf((existingTractor?.serviceRadiusKm ?: 25L).toString()) }
    var hourlyRate by remember { mutableStateOf((existingTractor?.hourlyRate ?: 850.0).toInt().toString()) }
    var halfDayRate by remember { mutableStateOf((existingTractor?.halfDayRate ?: 3000.0).toInt().toString()) }
    var fullDayRate by remember { mutableStateOf((existingTractor?.fullDayRate ?: 5600.0).toInt().toString()) }
    var perAcreRate by remember { mutableStateOf((existingTractor?.perAcreRate ?: 1400.0).toInt().toString()) }
    var operatorCharge by remember { mutableStateOf((existingTractor?.operatorChargePerHour ?: 150.0).toInt().toString()) }
    var fuelCharge by remember { mutableStateOf((existingTractor?.fuelChargePerHour ?: 180.0).toInt().toString()) }
    var transportFee by remember { mutableStateOf((existingTractor?.transportFlatFee ?: 250.0).toInt().toString()) }
    var workingHours by remember { mutableStateOf(existingTractor?.workingHours ?: "06:00 AM - 07:00 PM") }
    var fuelIncluded by remember { mutableStateOf(existingTractor?.fuelIncluded ?: true) }
    var operatorAvailable by remember { mutableStateOf(existingTractor?.operatorAvailable ?: true) }
    var transportAvailable by remember { mutableStateOf(existingTractor?.transportAvailable ?: true) }
    var availableNow by remember { mutableStateOf(existingTractor?.availableNow ?: true) }
    var selectedServices by remember {
        mutableStateOf(existingTractor?.services ?: listOf("LAND_PLOUGHING", "ROTAVATOR"))
    }
    var selectedAttachments by remember {
        mutableStateOf(existingTractor?.attachments ?: listOf("ROTAVATOR_BLADE"))
    }
    var photoUri by remember { mutableStateOf(existingTractor?.photoUri) }
    var rcDocLabel by remember { mutableStateOf(existingTractor?.rcDocLabel ?: "") }
    var idProofLabel by remember { mutableStateOf(existingTractor?.idProofLabel ?: "") }
    var districtExpanded by remember { mutableStateOf(false) }
    var validationErr by remember { mutableStateOf<String?>(null) }

    val tractorPhotoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) photoUri = uri.toString()
    }
    val rcDocPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) rcDocLabel = "RC Uploaded (${uri.lastPathSegment?.takeLast(14) ?: "Image"})"
    }
    val idDocPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) idProofLabel = "ID Uploaded (${uri.lastPathSegment?.takeLast(14) ?: "Image"})"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (existingTractor == null) "Add Your Tractor" else "Edit Tractor") },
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Tractor Photo Picker
            Card(
                onClick = { tractorPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    TractorListingImage(photoUri, "Tractor photo", Modifier.fillMaxSize())
                    Surface(shape = RoundedCornerShape(12.dp), color = DeepForestGreen.copy(alpha = 0.85f)) {
                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.CameraAlt, contentDescription = null, tint = GoldenHarvest, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Select Tractor Photo", color = MaterialTheme.colorScheme.onPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            OutlinedTextField(value = ownerName, onValueChange = { ownerName = it }, label = { Text("Tractor Owner Name *") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = brand, onValueChange = { brand = it }, label = { Text("Brand *") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = model, onValueChange = { model = it }, label = { Text("Model *") }, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = year, onValueChange = { year = it }, label = { Text("Mfg Year") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                OutlinedTextField(value = hp, onValueChange = { hp = it }, label = { Text("Horsepower (HP)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = regNumber, onValueChange = { regNumber = it }, label = { Text("Registration Number (e.g. TN-49-AB-1234) *") }, modifier = Modifier.fillMaxWidth())

            // Location & Radius
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = village, onValueChange = { village = it }, label = { Text("Village *") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = radiusKm, onValueChange = { radiusKm = it }, label = { Text("Radius (km)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(0.7f))
            }
            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = "$district, $stateName",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Base District") },
                    trailingIcon = {
                        IconButton(onClick = { districtExpanded = true }) {
                            Icon(Icons.Rounded.MyLocation, contentDescription = "Select district")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { districtExpanded = true }
                )
                DropdownMenu(expanded = districtExpanded, onDismissRequest = { districtExpanded = false }) {
                    GeoUtils.districtPresets.forEach { preset ->
                        DropdownMenuItem(
                            text = { Text("${preset.name}, ${preset.state}") },
                            onClick = {
                                district = preset.name
                                stateName = preset.state
                                lat = preset.latitude
                                lon = preset.longitude
                                districtExpanded = false
                            }
                        )
                    }
                }
            }

            // Pricing Section
            Text("Rental Pricing (₹)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = hourlyRate, onValueChange = { hourlyRate = it }, label = { Text("Hourly") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                OutlinedTextField(value = perAcreRate, onValueChange = { perAcreRate = it }, label = { Text("Per Acre") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = halfDayRate, onValueChange = { halfDayRate = it }, label = { Text("Half Day") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                OutlinedTextField(value = fullDayRate, onValueChange = { fullDayRate = it }, label = { Text("Full Day") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = operatorCharge, onValueChange = { operatorCharge = it }, label = { Text("Op/hr") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                OutlinedTextField(value = fuelCharge, onValueChange = { fuelCharge = it }, label = { Text("Fuel/hr") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                OutlinedTextField(value = transportFee, onValueChange = { transportFee = it }, label = { Text("Transport") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = workingHours, onValueChange = { workingHours = it }, label = { Text("Working Hours") }, modifier = Modifier.fillMaxWidth())

            // Switches
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Fuel Included in Base Rate")
                Switch(checked = fuelIncluded, onCheckedChange = { fuelIncluded = it })
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Trained Operator Available")
                Switch(checked = operatorAvailable, onCheckedChange = { operatorAvailable = it })
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Tractor Transport / Delivery Available")
                Switch(checked = transportAvailable, onCheckedChange = { transportAvailable = it })
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Available Now for Bookings")
                Switch(checked = availableNow, onCheckedChange = { availableNow = it })
            }

            // Services & Attachments Multi-select
            Text("Services Offered", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                AgriServiceType.entries.forEach { svc ->
                    val chosen = svc.name in selectedServices
                    FilterChip(
                        selected = chosen,
                        onClick = { selectedServices = if (chosen) selectedServices - svc.name else selectedServices + svc.name },
                        label = { Text(strings.serviceLabel(svc)) }
                    )
                }
            }

            Text("Equipment Attachments", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                EquipmentAttachment.entries.forEach { att ->
                    val chosen = att.name in selectedAttachments
                    FilterChip(
                        selected = chosen,
                        onClick = { selectedAttachments = if (chosen) selectedAttachments - att.name else selectedAttachments + att.name },
                        label = { Text(strings.attachmentLabel(att)) }
                    )
                }
            }

            // Document Verification Uploads (Zero-permission Photo Picker)
            Text("Verification Documents (Required for Admin Approval)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { rcDocPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (rcDocLabel.isBlank()) "Upload RC Book" else "✓ RC Attached", maxLines = 1)
                }
                OutlinedButton(
                    onClick = { idDocPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (idProofLabel.isBlank()) "Upload Owner ID" else "✓ ID Attached", maxLines = 1)
                }
            }

            if (validationErr != null) {
                Text(validationErr!!, color = EmergencyRed, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    when {
                        brand.trim().length < 2 -> validationErr = "Enter tractor brand (e.g. Mahindra, John Deere)."
                        model.trim().isBlank() -> validationErr = "Enter tractor model."
                        regNumber.trim().length < 4 -> validationErr = "Enter valid registration number."
                        village.trim().isBlank() -> validationErr = "Enter village name."
                        selectedServices.isEmpty() -> validationErr = "Select at least one agricultural service."
                        else -> {
                            validationErr = null
                            onSave(
                                Tractor(
                                    id = existingTractor?.id ?: "",
                                    ownerName = ownerName.ifBlank { profile?.fullName ?: "Owner" },
                                    brand = brand.trim(),
                                    model = model.trim(),
                                    manufacturingYear = year.toLongOrNull() ?: 2023L,
                                    horsepower = hp.toLongOrNull() ?: 45L,
                                    registrationNumber = regNumber.trim().uppercase(),
                                    village = village.trim(),
                                    district = district,
                                    state = stateName,
                                    latitude = lat,
                                    longitude = lon,
                                    serviceRadiusKm = radiusKm.toLongOrNull() ?: 25L,
                                    services = selectedServices,
                                    attachments = selectedAttachments,
                                    hourlyRate = hourlyRate.toDoubleOrNull() ?: 800.0,
                                    halfDayRate = halfDayRate.toDoubleOrNull() ?: 2800.0,
                                    fullDayRate = fullDayRate.toDoubleOrNull() ?: 5200.0,
                                    perAcreRate = perAcreRate.toDoubleOrNull() ?: 1350.0,
                                    fuelIncluded = fuelIncluded,
                                    operatorAvailable = operatorAvailable,
                                    transportAvailable = transportAvailable,
                                    operatorChargePerHour = operatorCharge.toDoubleOrNull() ?: 150.0,
                                    fuelChargePerHour = fuelCharge.toDoubleOrNull() ?: 180.0,
                                    transportFlatFee = transportFee.toDoubleOrNull() ?: 250.0,
                                    workingHours = workingHours.trim(),
                                    availableNow = availableNow,
                                    activeListing = true,
                                    demoListing = false,
                                    verificationStatus = existingTractor?.verificationStatus ?: "PENDING",
                                    photoUri = photoUri,
                                    rcDocLabel = rcDocLabel.ifBlank { "RC Declared by Owner" },
                                    idProofLabel = idProofLabel.ifBlank { "Owner ID Declared" }
                                )
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_tractor_button")
            ) {
                Text(
                    if (existingTractor == null) "Submit Tractor for Verification" else "Update Tractor Listing",
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun OwnerRequestsScreen(
    bookings: List<Booking>,
    onOpenBooking: (Booking) -> Unit,
    onAccept: (Booking) -> Unit,
    onReject: (Booking) -> Unit
) {
    val strings = LocalAppStrings.current
    var tab by remember { mutableIntStateOf(0) }
    val pending = bookings.filter { it.statusEnum() == BookingStatus.PENDING }
    val active = bookings.filter {
        it.statusEnum() in setOf(BookingStatus.ACCEPTED, BookingStatus.CONFIRMED, BookingStatus.OWNER_TRAVELLING, BookingStatus.WORK_STARTED)
    }
    val done = bookings.filter {
        it.statusEnum() in setOf(BookingStatus.WORK_COMPLETED, BookingStatus.CANCELLED, BookingStatus.REJECTED, BookingStatus.REFUNDED)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabRow(selectedTabIndex = tab) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Pending (${pending.size})") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Schedule (${active.size})") })
            Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Completed (${done.size})") })
        }

        val shown = when (tab) {
            0 -> pending
            1 -> active
            else -> done
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (shown.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.EventNote,
                        title = "No bookings in this tab",
                        subtitle = "Incoming farmer booking requests and scheduled jobs appear here in real time."
                    )
                }
            } else {
                items(shown, key = { it.id }) { booking ->
                    Card(
                        onClick = { onOpenBooking(booking) },
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(booking.tractorTitle, fontWeight = FontWeight.Bold)
                                BookingStatusBadge(booking.statusEnum())
                            }
                            Text("Farmer: ${booking.farmerName} • ${booking.landSizeAcres} acres", style = MaterialTheme.typography.bodySmall)
                            Text("${booking.bookingDate} at ${booking.startTime} • ${booking.fieldAddress}", style = MaterialTheme.typography.bodySmall)
                            Text(GeoUtils.formatInr(booking.totalAmount), color = DeepForestGreen, fontWeight = FontWeight.Bold)
                            if (booking.statusEnum() == BookingStatus.PENDING) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(onClick = { onAccept(booking) }, modifier = Modifier.weight(1f)) { Text(strings.accept) }
                                    OutlinedButton(
                                        onClick = { onReject(booking) },
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = EmergencyRed),
                                        modifier = Modifier.weight(1f)
                                    ) { Text(strings.reject) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerMaintenanceScreen(
    tractors: List<Tractor>,
    records: List<MaintenanceRecord>,
    onBack: () -> Unit,
    onAddRecord: (MaintenanceRecord) -> Unit,
    onMarkDone: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tractor Maintenance Manager") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddDialog = true },
                containerColor = DeepForestGreen,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Add Maintenance Reminder")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (records.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Build,
                        title = "No maintenance logs yet",
                        subtitle = "Schedule engine oil changes, hydraulic checks, and rotavator blade servicing.",
                        actionLabel = "Schedule Service",
                        onAction = { showAddDialog = true }
                    )
                }
            } else {
                items(records, key = { it.id }) { rec ->
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(rec.serviceTitle, fontWeight = FontWeight.Bold)
                                Text(
                                    rec.status,
                                    color = if (rec.status == "COMPLETED") AgricultureGreen else GoldenHarvest,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            Text(rec.tractorTitle, style = MaterialTheme.typography.bodySmall)
                            Text("Service: ${rec.serviceDate} • Next Due: ${rec.nextDueDate}", style = MaterialTheme.typography.bodySmall)
                            Text("Cost: ${GeoUtils.formatInr(rec.costAmount)}", fontWeight = FontWeight.SemiBold, color = DeepForestGreen)
                            if (rec.status != "COMPLETED") {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(onClick = { onMarkDone(rec.id) }) {
                                    Text("Mark Completed")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        val defaultTractor = tractors.firstOrNull()
        var serviceTitle by remember { mutableStateOf("Engine Oil & Hydraulic Filter Service") }
        var serviceDate by remember { mutableStateOf("2026-12-10") }
        var nextDueDate by remember { mutableStateOf("2027-03-10") }
        var costStr by remember { mutableStateOf("2500") }
        var notes by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Schedule Tractor Maintenance") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = serviceTitle, onValueChange = { serviceTitle = it }, label = { Text("Service Name") })
                    OutlinedTextField(value = serviceDate, onValueChange = { serviceDate = it }, label = { Text("Service Date") })
                    OutlinedTextField(value = nextDueDate, onValueChange = { nextDueDate = it }, label = { Text("Next Due Date") })
                    OutlinedTextField(value = costStr, onValueChange = { costStr = it }, label = { Text("Cost (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAddRecord(
                        MaintenanceRecord(
                            tractorId = defaultTractor?.id ?: "general_fleet",
                            tractorTitle = defaultTractor?.displayTitle() ?: "Fleet Tractor",
                            serviceTitle = serviceTitle.ifBlank { "Routine Service" },
                            serviceDate = serviceDate,
                            nextDueDate = nextDueDate,
                            costAmount = costStr.toDoubleOrNull() ?: 0.0,
                            notes = notes.takeIf { it.isNotBlank() },
                            status = "SCHEDULED"
                        )
                    )
                    showAddDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel") } }
        )
    }
}

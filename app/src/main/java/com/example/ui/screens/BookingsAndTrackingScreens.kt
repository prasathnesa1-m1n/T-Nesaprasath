package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Payment
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AgriServiceType
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.ChatMessage
import com.example.data.model.PaymentMethod
import com.example.data.model.Tractor
import com.example.ui.components.BookingStatusBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.TransparentPriceRow
import com.example.ui.theme.AgricultureGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.GoldenHarvest
import com.example.util.GeoUtils
import com.example.util.LocalAppStrings

@Composable
fun FarmerBookingsScreen(
    bookings: List<Booking>,
    savedTractors: List<Tractor>,
    onBookingClick: (Booking) -> Unit,
    onSavedTractorClick: (Tractor) -> Unit,
    onExploreClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Active", "History", "Saved (${savedTractors.size})")

    val activeBookings = remember(bookings) {
        bookings.filter {
            it.statusEnum() !in setOf(
                BookingStatus.WORK_COMPLETED,
                BookingStatus.CANCELLED,
                BookingStatus.REJECTED,
                BookingStatus.REFUNDED
            )
        }.sortedByDescending { it.createdAt?.seconds ?: 0L }
    }
    val pastBookings = remember(bookings) {
        bookings.filter {
            it.statusEnum() in setOf(
                BookingStatus.WORK_COMPLETED,
                BookingStatus.CANCELLED,
                BookingStatus.REJECTED,
                BookingStatus.REFUNDED
            )
        }.sortedByDescending { it.createdAt?.seconds ?: 0L }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, fontWeight = FontWeight.SemiBold) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    if (activeBookings.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No active bookings",
                                subtitle = "Book a nearby verified tractor for ploughing, rotavator, or transport.",
                                actionLabel = strings.navExplore,
                                onAction = onExploreClick
                            )
                        }
                    } else {
                        items(activeBookings, key = { it.id }) { booking ->
                            BookingSummaryCard(booking = booking, onClick = { onBookingClick(booking) })
                        }
                    }
                }
                1 -> {
                    if (pastBookings.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No booking history yet",
                                subtitle = "Completed, cancelled, and refunded jobs with digital receipts appear here."
                            )
                        }
                    } else {
                        items(pastBookings, key = { it.id }) { booking ->
                            BookingSummaryCard(booking = booking, onClick = { onBookingClick(booking) })
                        }
                    }
                }
                2 -> {
                    if (savedTractors.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No saved tractors",
                                subtitle = "Tap the heart icon on any tractor to save it for quick repeat booking.",
                                actionLabel = strings.navExplore,
                                onAction = onExploreClick
                            )
                        }
                    } else {
                        items(savedTractors, key = { it.id }) { tractor ->
                            Card(
                                onClick = { onSavedTractorClick(tractor) },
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
                                    Column {
                                        Text(tractor.displayTitle(), fontWeight = FontWeight.Bold)
                                        Text(
                                            "${tractor.village}, ${tractor.district} • ${GeoUtils.formatInr(tractor.hourlyRate)}/hr",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Button(onClick = { onSavedTractorClick(tractor) }) {
                                        Text(strings.bookNow)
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
fun BookingSummaryCard(
    booking: Booking,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val svc = AgriServiceType.fromNameSafe(booking.serviceType)
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("booking_card_${booking.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = booking.tractorTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                BookingStatusBadge(booking.statusEnum())
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "${strings.serviceLabel(svc)} • ${booking.landSizeAcres} acres • ${booking.tractorCount} tractor(s)",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "${booking.bookingDate} at ${booking.startTime} • ${booking.fieldAddress}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = GeoUtils.formatInr(booking.totalAmount),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Payment: ${booking.paymentStatus.replace('_', ' ')} (${booking.paymentMethod})",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingDetailAndTrackingScreen(
    booking: Booking,
    isOwnerView: Boolean,
    onBack: () -> Unit,
    onOpenChat: () -> Unit,
    onCancelBooking: () -> Unit,
    onRescheduleBooking: (String, String, String) -> Unit,
    onPayBooking: (String) -> Unit,
    onSubmitReview: (Int, String) -> Unit,
    onRepeatBooking: () -> Unit,
    onReportDispute: () -> Unit,
    onOwnerAdvanceStatus: (BookingStatus) -> Unit
) {
    BackHandler(onBack = onBack)
    val strings = LocalAppStrings.current
    var showInvoiceDialog by remember { mutableStateOf(false) }
    var showRescheduleDialog by remember { mutableStateOf(false) }
    var showReviewDialog by remember { mutableStateOf(false) }
    var showPaymentDialog by remember { mutableStateOf(false) }

    val status = booking.statusEnum()
    val timelineSteps = listOf(
        BookingStatus.PENDING,
        BookingStatus.ACCEPTED,
        BookingStatus.CONFIRMED,
        BookingStatus.OWNER_TRAVELLING,
        BookingStatus.WORK_STARTED,
        BookingStatus.WORK_COMPLETED
    )
    val currentStepIndex = timelineSteps.indexOf(status)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Booking #${booking.id.takeLast(6).uppercase()}") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showInvoiceDialog = true }) {
                        Icon(Icons.Rounded.Receipt, contentDescription = strings.digitalInvoice)
                    }
                    IconButton(onClick = onReportDispute) {
                        Icon(Icons.Rounded.Flag, contentDescription = strings.reportIssue)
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
            // Status Hero Card
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(booking.tractorTitle, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        BookingStatusBadge(status)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Owner: ${booking.ownerName} • Farmer: ${booking.farmerName}", style = MaterialTheme.typography.bodySmall)
                    Text("Field: ${booking.fieldAddress}", style = MaterialTheme.typography.bodyMedium)
                    Text("Schedule: ${booking.bookingDate} at ${booking.startTime}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)

                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Live Progress Timeline", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    timelineSteps.forEachIndexed { idx, step ->
                        val reached = currentStepIndex >= idx
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(if (reached) AgricultureGreen else MaterialTheme.colorScheme.outline),
                                contentAlignment = Alignment.Center
                            ) {
                                if (reached) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = strings.statusLabel(step),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (reached) FontWeight.Bold else FontWeight.Normal,
                                color = if (reached) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenChat,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_booking_chat_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.chatWithOwner)
                }
                OutlinedButton(
                    onClick = { showInvoiceDialog = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Receipt, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.digitalInvoice)
                }
            }

            // Role-specific Workflow Actions
            if (isOwnerView) {
                when (status) {
                    BookingStatus.PENDING -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onOwnerAdvanceStatus(BookingStatus.ACCEPTED) },
                                modifier = Modifier.weight(1f)
                            ) { Text(strings.accept) }
                            OutlinedButton(
                                onClick = { onOwnerAdvanceStatus(BookingStatus.REJECTED) },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = EmergencyRed),
                                modifier = Modifier.weight(1f)
                            ) { Text(strings.reject) }
                        }
                    }
                    BookingStatus.ACCEPTED, BookingStatus.CONFIRMED -> {
                        Button(
                            onClick = { onOwnerAdvanceStatus(BookingStatus.OWNER_TRAVELLING) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Mark Tractor On The Way") }
                    }
                    BookingStatus.OWNER_TRAVELLING -> {
                        Button(
                            onClick = { onOwnerAdvanceStatus(BookingStatus.WORK_STARTED) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Start Field Work") }
                    }
                    BookingStatus.WORK_STARTED -> {
                        Button(
                            onClick = { onOwnerAdvanceStatus(BookingStatus.WORK_COMPLETED) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Mark Work Completed") }
                    }
                    else -> Unit
                }
            } else {
                // Farmer actions
                if (status in setOf(BookingStatus.PENDING, BookingStatus.ACCEPTED) && booking.paymentStatus == "UNPAID") {
                    Button(
                        onClick = { showPaymentDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pay_booking_button")
                    ) {
                        Icon(Icons.Rounded.Payment, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Confirm Payment (${GeoUtils.formatInr(booking.totalAmount)})")
                    }
                }
                if (status in setOf(BookingStatus.PENDING, BookingStatus.ACCEPTED, BookingStatus.CONFIRMED)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { showRescheduleDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.reschedule)
                        }
                        OutlinedButton(
                            onClick = onCancelBooking,
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EmergencyRed),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Cancel, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.cancelBooking)
                        }
                    }
                }
                if (status == BookingStatus.WORK_COMPLETED) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { showReviewDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Star, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.rateService)
                        }
                        OutlinedButton(
                            onClick = onRepeatBooking,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Repeat, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Book Again")
                        }
                    }
                }
            }

            // Transparent Financial Summary
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Cost Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    TransparentPriceRow("Base Rental", GeoUtils.formatInr(booking.baseAmount))
                    TransparentPriceRow("Fuel Charges", GeoUtils.formatInr(booking.fuelCharge))
                    TransparentPriceRow("Operator Charges", GeoUtils.formatInr(booking.operatorCharge))
                    TransparentPriceRow("Attachments", GeoUtils.formatInr(booking.equipmentCharge))
                    TransparentPriceRow("Transport", GeoUtils.formatInr(booking.transportCharge))
                    TransparentPriceRow("Platform Fee", GeoUtils.formatInr(booking.platformFee))
                    TransparentPriceRow("Tax", GeoUtils.formatInr(booking.taxAmount))
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    TransparentPriceRow("Total", GeoUtils.formatInr(booking.totalAmount), bold = true, accent = DeepForestGreen)
                    if (!booking.paymentRef.isNullOrBlank()) {
                        TransparentPriceRow("Payment Ref", booking.paymentRef)
                    }
                }
            }
        }
    }

    if (showInvoiceDialog) {
        AlertDialog(
            onDismissRequest = { showInvoiceDialog = false },
            title = { Text("Digital Receipt — Tractor Nanban") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Booking ID: #${booking.id.takeLast(8).uppercase()}", fontWeight = FontWeight.Bold)
                    Text("Tractor: ${booking.tractorTitle}")
                    Text("Owner: ${booking.ownerName}")
                    Text("Farmer: ${booking.farmerName}")
                    Text("Date: ${booking.bookingDate} • ${booking.startTime}")
                    HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                    TransparentPriceRow("Total Amount", GeoUtils.formatInr(booking.totalAmount), bold = true)
                    TransparentPriceRow("Payment Method", booking.paymentMethod)
                    TransparentPriceRow("Status", booking.paymentStatus)
                    booking.paymentRef?.let { TransparentPriceRow("Reference", it) }
                }
            },
            confirmButton = {
                TextButton(onClick = { showInvoiceDialog = false }) { Text("Close") }
            }
        )
    }

    if (showRescheduleDialog) {
        var newDate by remember { mutableStateOf(booking.bookingDate) }
        var newTime by remember { mutableStateOf(booking.startTime) }
        var reason by remember { mutableStateOf("Rain / field moisture adjustment") }
        AlertDialog(
            onDismissRequest = { showRescheduleDialog = false },
            title = { Text(strings.reschedule) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = newDate, onValueChange = { newDate = it }, label = { Text("New Date (YYYY-MM-DD)") })
                    OutlinedTextField(value = newTime, onValueChange = { newTime = it }, label = { Text("New Start Time") })
                    OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Reason") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onRescheduleBooking(newDate, newTime, reason)
                    showRescheduleDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showRescheduleDialog = false }) { Text("Cancel") } }
        )
    }

    if (showPaymentDialog) {
        var chosenMethod by remember { mutableStateOf(booking.paymentMethodEnum()) }
        AlertDialog(
            onDismissRequest = { showPaymentDialog = false },
            title = { Text("Payment & Confirmation (Demo Mode)") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "No live payment gateway API key is configured. Choose UPI/Card/NetBanking to test Demo Payment Mode, or choose Cash on Field.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    PaymentMethod.entries.forEach { method ->
                        OutlinedButton(
                            onClick = { chosenMethod = method },
                            border = BorderStroke(
                                if (chosenMethod == method) 2.dp else 1.dp,
                                if (chosenMethod == method) DeepForestGreen else MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(method.name.replace('_', ' '))
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onPayBooking(chosenMethod.name)
                    showPaymentDialog = false
                }) {
                    Text("Confirm ${GeoUtils.formatInr(booking.totalAmount)}")
                }
            },
            dismissButton = { TextButton(onClick = { showPaymentDialog = false }) { Text("Cancel") } }
        )
    }

    if (showReviewDialog) {
        var rating by remember { mutableIntStateOf(5) }
        var comment by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = { Text(strings.rateService) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { rating = star }) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = "$star stars",
                                    tint = if (star <= rating) GoldenHarvest else MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text("Share your farming experience") },
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onSubmitReview(rating, comment)
                    showReviewDialog = false
                }) { Text("Submit Review") }
            },
            dismissButton = { TextButton(onClick = { showReviewDialog = false }) { Text("Cancel") } }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingChatScreen(
    booking: Booking,
    currentUserId: String,
    messages: List<ChatMessage>,
    onBack: () -> Unit,
    onSendMessage: (String) -> Unit
) {
    BackHandler(onBack = onBack)
    var text by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(booking.tractorTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            "Privacy-protected in-app chat",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            Surface(shadowElevation = 6.dp, color = MaterialTheme.colorScheme.surface) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = text,
                        onValueChange = { text = it },
                        placeholder = { Text("Type message about field location, timing...") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (text.isNotBlank()) {
                                onSendMessage(text)
                                text = ""
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(DeepForestGreen)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = Color.White)
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (messages.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.AutoMirrored.Rounded.Chat,
                        title = "Start coordination",
                        subtitle = "Share canal landmarks, field entry tips, or arrival timing securely without exposing private numbers."
                    )
                }
            } else {
                items(messages, key = { it.id }) { msg ->
                    val mine = msg.senderId == currentUserId
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start
                    ) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (mine) DeepForestGreen else MaterialTheme.colorScheme.surface,
                            border = if (mine) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                Text(
                                    text = msg.senderName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (mine) GoldenHarvest else MaterialTheme.colorScheme.secondary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (mine) Color.White else MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

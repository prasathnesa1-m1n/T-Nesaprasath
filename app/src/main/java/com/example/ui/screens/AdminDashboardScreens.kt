package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AgriServiceType
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.Complaint
import com.example.data.model.PlatformConfig
import com.example.data.model.Tractor
import com.example.data.model.UserProfile
import com.example.data.model.VerificationStatus
import com.example.ui.components.BookingStatusBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KpiMetricCard
import com.example.ui.components.TractorStatusBadge
import com.example.ui.components.TransparentPriceRow
import com.example.ui.theme.AgricultureGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.GoldenHarvest
import com.example.ui.theme.MonsoonSky
import com.example.util.GeoUtils

@Composable
fun AdminDashboardScreen(
    users: List<UserProfile>,
    tractors: List<Tractor>,
    bookings: List<Booking>,
    complaints: List<Complaint>,
    platformConfig: PlatformConfig,
    onVerifyTractor: (Tractor, Boolean) -> Unit,
    onProcessRefund: (Booking) -> Unit,
    onResolveComplaint: (String, String, String) -> Unit,
    onUpdateConfig: (PlatformConfig) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val pendingApprovals = tractors.filter { it.verificationEnum() == VerificationStatus.PENDING }
    val openComplaints = complaints.filter { it.status == "OPEN" || it.status == "IN_REVIEW" }
    val refundPendingBookings = bookings.filter { it.statusEnum() == BookingStatus.REFUND_PENDING }

    val tabs = listOf(
        "Overview",
        "Approvals (${pendingApprovals.size})",
        "Users (${users.size})",
        "Bookings (${bookings.size})",
        "Disputes (${openComplaints.size})",
        "Config"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(label, fontWeight = FontWeight.SemiBold) }
                )
            }
        }

        when (selectedTab) {
            0 -> AdminOverviewAnalyticsTab(users, tractors, bookings, openComplaints.size)
            1 -> AdminTractorApprovalsTab(tractors, onVerifyTractor)
            2 -> AdminUsersTab(users)
            3 -> AdminBookingsAndRefundsTab(bookings, refundPendingBookings, onProcessRefund)
            4 -> AdminDisputesTab(complaints, onResolveComplaint)
            5 -> AdminPlatformConfigTab(platformConfig, onUpdateConfig)
        }
    }
}

@Composable
private fun AdminOverviewAnalyticsTab(
    users: List<UserProfile>,
    tractors: List<Tractor>,
    bookings: List<Booking>,
    openDisputesCount: Int
) {
    val totalRevenue = bookings.filter { it.statusEnum() == BookingStatus.WORK_COMPLETED }.sumOf { it.totalAmount }
    val platformCommission = bookings.filter { it.statusEnum() == BookingStatus.WORK_COMPLETED }.sumOf { it.platformFee }
    val completedCount = bookings.count { it.statusEnum() == BookingStatus.WORK_COMPLETED }
    val successRate = if (bookings.isNotEmpty()) (completedCount * 100) / bookings.size else 0

    val serviceCounts = remember(bookings) {
        AgriServiceType.entries.take(5).map { svc ->
            svc.titleEn.split(" ").first() to bookings.count { it.serviceType == svc.name }
        }
    }
    val districtCounts = remember(tractors) {
        tractors.groupingBy { it.district.ifBlank { "Other" } }.eachCount().entries.sortedByDescending { it.value }.take(5)
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Platform Admin Command Center", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Live verified metrics across Farmers, Tractor Owners & Marketplace Operations", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiMetricCard("Total Users", "${users.size}", Icons.Rounded.Group, DeepForestGreen, Modifier.weight(1f))
                KpiMetricCard("Tractors", "${tractors.size}", Icons.Rounded.Agriculture, AgricultureGreen, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                KpiMetricCard("GMV Revenue", GeoUtils.formatInr(totalRevenue), Icons.Rounded.AccountBalance, MonsoonSky, Modifier.weight(1f))
                KpiMetricCard("Success Rate", "$successRate%", Icons.Rounded.CheckCircle, GoldenHarvest, Modifier.weight(1f))
            }
        }
        item {
            Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.BarChart, contentDescription = null, tint = DeepForestGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Most Popular Services", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    val maxVal = (serviceCounts.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                    Canvas(modifier = Modifier.fillMaxWidth().height(130.dp)) {
                        val gap = 14.dp.toPx()
                        val w = ((size.width - gap * (serviceCounts.size - 1)) / serviceCounts.size).coerceAtLeast(14f)
                        serviceCounts.forEachIndexed { idx, (_, c) ->
                            val frac = (c.toFloat() / maxVal).coerceAtLeast(0.12f)
                            val h = size.height * frac
                            drawRoundRect(
                                color = if (idx % 2 == 0) DeepForestGreen else GoldenHarvest,
                                topLeft = Offset(idx * (w + gap), size.height - h),
                                size = Size(w, h),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    serviceCounts.forEach { (label, c) ->
                        TransparentPriceRow(label, "$c booking(s)")
                    }
                }
            }
        }
        item {
            Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("District-wise Fleet Coverage & Revenue", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    TransparentPriceRow("Commission Earned", GeoUtils.formatInr(platformCommission), bold = true, accent = DeepForestGreen)
                    TransparentPriceRow("Open Disputes / Fraud Alerts", "$openDisputesCount")
                    districtCounts.forEach { (district, count) ->
                        TransparentPriceRow(district, "$count tractor(s)")
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminTractorApprovalsTab(
    tractors: List<Tractor>,
    onVerify: (Tractor, Boolean) -> Unit
) {
    val ordered = remember(tractors) {
        tractors.sortedBy {
            when (it.verificationEnum()) {
                VerificationStatus.PENDING -> 0
                VerificationStatus.REJECTED -> 1
                VerificationStatus.APPROVED -> 2
            }
        }
    }
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (ordered.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.GppGood,
                    title = "No tractor submissions",
                    subtitle = "When tractor owners register tractors and upload RC/ID documents, they appear here for review."
                )
            }
        } else {
            items(ordered, key = { it.id }) { t ->
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(t.displayTitle(), fontWeight = FontWeight.Bold)
                            TractorStatusBadge(t)
                        }
                        Text("Owner: ${t.ownerName} • Reg: ${t.registrationNumber} • ${t.horsepower} HP", style = MaterialTheme.typography.bodySmall)
                        Text("Location: ${t.village}, ${t.district}", style = MaterialTheme.typography.bodySmall)
                        Text("RC Doc: ${t.rcDocLabel ?: "None"} • ID: ${t.idProofLabel ?: "None"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onVerify(t, true) },
                                enabled = t.verificationEnum() != VerificationStatus.APPROVED,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_approve_${t.id}")
                            ) { Text("Approve & Publish") }
                            OutlinedButton(
                                onClick = { onVerify(t, false) },
                                enabled = t.verificationEnum() != VerificationStatus.REJECTED,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = EmergencyRed),
                                modifier = Modifier.weight(1f)
                            ) { Text("Reject") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUsersTab(users: List<UserProfile>) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            val farmers = users.count { it.role == "FARMER" }
            val owners = users.count { it.role == "OWNER" }
            Text("Farmers: $farmers  •  Tractor Owners: $owners", fontWeight = FontWeight.Bold)
        }
        items(users, key = { it.id }) { u ->
            Card(shape = MaterialTheme.shapes.medium, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(u.fullName, fontWeight = FontWeight.Bold)
                        Text(u.role, color = DeepForestGreen, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                    }
                    Text("${u.village}, ${u.district}, ${u.state}", style = MaterialTheme.typography.bodySmall)
                    Text("${u.email} • ${u.mobileNumber}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun AdminBookingsAndRefundsTab(
    bookings: List<Booking>,
    refundPending: List<Booking>,
    onProcessRefund: (Booking) -> Unit
) {
    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (refundPending.isNotEmpty()) {
            item {
                Text("Refunds Awaiting Action (${refundPending.size})", fontWeight = FontWeight.Bold, color = EmergencyRed)
            }
        }
        items(bookings, key = { it.id }) { b ->
            Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(b.tractorTitle, fontWeight = FontWeight.Bold)
                        BookingStatusBadge(b.statusEnum())
                    }
                    Text("Farmer: ${b.farmerName} -> Owner: ${b.ownerName}", style = MaterialTheme.typography.bodySmall)
                    Text("${b.bookingDate} • ${GeoUtils.formatInr(b.totalAmount)} • ${b.paymentStatus}", style = MaterialTheme.typography.bodySmall)
                    if (b.statusEnum() == BookingStatus.REFUND_PENDING) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { onProcessRefund(b) }) {
                            Text("Approve & Complete Refund")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminDisputesTab(
    complaints: List<Complaint>,
    onResolve: (String, String, String) -> Unit
) {
    var resolvingComplaint by remember { mutableStateOf<Complaint?>(null) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (complaints.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Rounded.ReportProblem,
                    title = "No open complaints",
                    subtitle = "Trust & Safety reports from farmers or tractor owners appear here."
                )
            }
        } else {
            items(complaints, key = { it.id }) { c ->
                Card(shape = MaterialTheme.shapes.large, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(c.category.replace('_', ' '), fontWeight = FontWeight.Bold, color = EmergencyRed)
                            Text(c.status, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                        }
                        Text("Reporter: ${c.reporterName} -> Target: ${c.targetName}", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(c.description, style = MaterialTheme.typography.bodyMedium)
                        c.adminResolution?.let {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Resolution: $it", style = MaterialTheme.typography.bodySmall, color = AgricultureGreen)
                        }
                        if (c.status == "OPEN" || c.status == "IN_REVIEW") {
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(onClick = { resolvingComplaint = c }) { Text("Resolve Dispute") }
                        }
                    }
                }
            }
        }
    }

    resolvingComplaint?.let { comp ->
        var resolutionNote by remember { mutableStateOf("Reviewed details and mediated with both parties.") }
        AlertDialog(
            onDismissRequest = { resolvingComplaint = null },
            title = { Text("Resolve Complaint") },
            text = {
                OutlinedTextField(
                    value = resolutionNote,
                    onValueChange = { resolutionNote = it },
                    label = { Text("Admin Resolution Note") },
                    minLines = 2
                )
            },
            confirmButton = {
                Button(onClick = {
                    onResolve(comp.id, "RESOLVED", resolutionNote)
                    resolvingComplaint = null
                }) { Text("Mark Resolved") }
            },
            dismissButton = {
                TextButton(onClick = {
                    onResolve(comp.id, "DISMISSED", resolutionNote)
                    resolvingComplaint = null
                }) { Text("Dismiss") }
            }
        )
    }
}

@Composable
private fun AdminPlatformConfigTab(
    config: PlatformConfig,
    onUpdateConfig: (PlatformConfig) -> Unit
) {
    var commission by remember(config) { mutableStateOf(config.commissionPercent.toString()) }
    var tax by remember(config) { mutableStateOf(config.taxPercent.toString()) }
    var promoTitle by remember(config) { mutableStateOf(config.promoBannerTitle) }
    var promoSub by remember(config) { mutableStateOf(config.promoBannerSubtitle) }

    LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Text("Platform Commission & Offers", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        item {
            OutlinedTextField(
                value = commission,
                onValueChange = { commission = it },
                label = { Text("Platform Commission (%)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = tax,
                onValueChange = { tax = it },
                label = { Text("GST / Tax Rate (%)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = promoTitle,
                onValueChange = { promoTitle = it },
                label = { Text("Farmer Home Special Offer Title") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = promoSub,
                onValueChange = { promoSub = it },
                label = { Text("Special Offer Description") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    onUpdateConfig(
                        PlatformConfig(
                            commissionPercent = commission.toDoubleOrNull() ?: 5.0,
                            taxPercent = tax.toDoubleOrNull() ?: 5.0,
                            promoBannerTitle = promoTitle.ifBlank { "Seasonal Offer" },
                            promoBannerSubtitle = promoSub.ifBlank { "Transparent farming rentals" }
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Platform Settings", fontWeight = FontWeight.Bold)
            }
        }
    }
}

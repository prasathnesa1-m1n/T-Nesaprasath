package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Handyman
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AgriServiceType
import com.example.data.model.Booking
import com.example.data.model.DemoCatalog
import com.example.data.model.EquipmentAttachment
import com.example.data.model.Tractor
import com.example.data.model.WeatherSnapshot
import com.example.ui.components.BadgePill
import com.example.ui.components.TransparentPriceRow
import com.example.ui.theme.AgricultureGreen
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.ForestContainer
import com.example.ui.theme.GoldenHarvest
import com.example.ui.theme.HarvestContainer
import com.example.ui.theme.MonsoonContainer
import com.example.ui.theme.MonsoonSky
import com.example.ui.theme.OnHarvestContainer
import com.example.ui.theme.VerifiedEmerald
import com.example.util.GeoUtils
import com.example.util.LocalAppStrings
import com.example.viewmodel.UiState

@Composable
fun SmartAgriToolsScreen(
    weatherState: UiState<WeatherSnapshot>,
    tractors: List<Tractor>,
    bookings: List<Booking>,
    initialTab: Int = 0,
    onRefreshWeather: () -> Unit,
    onOpenBookingsForReschedule: () -> Unit,
    onSelectEquipmentAttachment: (EquipmentAttachment) -> Unit
) {
    val strings = LocalAppStrings.current
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) }
    val tabs = listOf(
        strings.perAcreCalculator,
        strings.weatherAssistant,
        strings.equipmentRental,
        strings.serviceDirectory,
        strings.seasonalInsights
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
            0 -> PerAcreCalculatorTab()
            1 -> WeatherAssistantTab(
                weatherState = weatherState,
                onRefresh = onRefreshWeather,
                onOpenReschedule = onOpenBookingsForReschedule
            )
            2 -> EquipmentRentalTab(
                tractors = tractors,
                onSelectEquipment = onSelectEquipmentAttachment
            )
            3 -> ServiceDirectoryTab()
            4 -> SeasonalInsightsTab(bookings = bookings)
        }
    }
}

@Composable
private fun PerAcreCalculatorTab() {
    val strings = LocalAppStrings.current
    var selectedService by remember { mutableStateOf(AgriServiceType.ROTAVATOR) }
    var acresText by remember { mutableStateOf("3.0") }
    var customRateText by remember { mutableStateOf(selectedService.defaultPerAcreRate.toInt().toString()) }
    var dieselExtraText by remember { mutableStateOf("0") }
    var passes by remember { mutableIntStateOf(1) }

    val acres = acresText.toDoubleOrNull()?.coerceAtLeast(0.25) ?: 1.0
    val perAcreRate = customRateText.toDoubleOrNull()?.coerceAtLeast(100.0) ?: selectedService.defaultPerAcreRate
    val dieselExtra = dieselExtraText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val baseCost = acres * perAcreRate * passes
    val estHours = acres * selectedService.avgHoursPerAcre * passes
    val platformFee = baseCost * 0.05
    val total = baseCost + dieselExtra + platformFee

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Calculate, contentDescription = null, tint = DeepForestGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.perAcreCalculator, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "Estimate fair farming costs before booking based on your exact acreage, passes, and agricultural operation.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AgriServiceType.entries.forEach { svc ->
                    FilterChip(
                        selected = selectedService == svc,
                        onClick = {
                            selectedService = svc
                            customRateText = svc.defaultPerAcreRate.toInt().toString()
                        },
                        label = { Text(strings.serviceLabel(svc)) }
                    )
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = acresText,
                    onValueChange = { acresText = it },
                    label = { Text("Land Size (Acres)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = customRateText,
                    onValueChange = { customRateText = it },
                    label = { Text("Rate / Acre (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = dieselExtraText,
                    onValueChange = { dieselExtraText = it },
                    label = { Text("Extra Fuel / Transport (₹)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = passes.toString(),
                    onValueChange = { passes = (it.toIntOrNull() ?: 1).coerceIn(1, 5) },
                    label = { Text("Passes (1-5)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.5.dp, DeepForestGreen)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Estimated Field Cost", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    TransparentPriceRow("Operation", strings.serviceLabel(selectedService))
                    TransparentPriceRow("Estimated Tractor Time", String.format("%.1f hours", estHours))
                    TransparentPriceRow("Field Work (${acres} ac × $passes)", GeoUtils.formatInr(baseCost))
                    TransparentPriceRow("Fuel / Transport", GeoUtils.formatInr(dieselExtra))
                    TransparentPriceRow("Est. Platform Fee (5%)", GeoUtils.formatInr(platformFee))
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    TransparentPriceRow("Estimated Total", GeoUtils.formatInr(total), bold = true, accent = DeepForestGreen)
                }
            }
        }
    }
}

@Composable
private fun WeatherAssistantTab(
    weatherState: UiState<WeatherSnapshot>,
    onRefresh: () -> Unit,
    onOpenReschedule: () -> Unit
) {
    val strings = LocalAppStrings.current
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Cloud, contentDescription = null, tint = MonsoonSky)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.weatherAssistant, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                IconButton(onClick = onRefresh) {
                    Icon(Icons.Rounded.Refresh, contentDescription = "Refresh weather")
                }
            }
        }
        when (weatherState) {
            UiState.Loading -> item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Fetching live Open-Meteo agricultural forecast...")
                }
            }
            is UiState.Error -> item {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Weather Unavailable", fontWeight = FontWeight.Bold)
                        Text(weatherState.message, style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = onRefresh) { Text("Retry") }
                    }
                }
            }
            is UiState.Success -> {
                val w = weatherState.data
                item {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = if (w.rainAlertActive) MonsoonContainer else MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, if (w.rainAlertActive) MonsoonSky else MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(w.locationLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                                    Text("${w.temperatureC.toInt()}°C", style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold)
                                    Text("Wind: ${w.windSpeedKmh} km/h • Rain Chance: ${w.rainProbabilityPct}%", style = MaterialTheme.typography.bodySmall)
                                }
                                Icon(
                                    imageVector = if (w.rainAlertActive) Icons.Rounded.Thunderstorm else Icons.Rounded.Cloud,
                                    contentDescription = null,
                                    tint = MonsoonSky,
                                    modifier = Modifier.size(54.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = if (strings.isTamil) w.farmingAdvisoryTa else w.farmingAdvisoryEn,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            if (w.rainAlertActive) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(onClick = onOpenReschedule) {
                                    Text("Review & Reschedule Bookings")
                                }
                            }
                        }
                    }
                }
                item {
                    Text("5-Day Field Forecast (Open-Meteo Live)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                items(w.forecast) { day ->
                    Card(
                        shape = MaterialTheme.shapes.medium,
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
                                Text(day.date, fontWeight = FontWeight.Bold)
                                Text("Rain: ${day.rainProbabilityPct}% (${day.rainMm} mm)", style = MaterialTheme.typography.bodySmall, color = MonsoonSky)
                            }
                            Text(
                                text = "${day.maxTempC.toInt()}° / ${day.minTempC.toInt()}°C",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EquipmentRentalTab(
    tractors: List<Tractor>,
    onSelectEquipment: (EquipmentAttachment) -> Unit
) {
    val strings = LocalAppStrings.current
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Handyman, contentDescription = null, tint = DeepForestGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.equipmentRental, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "Rent specialized agricultural implements and attachments directly from verified nearby tractor owners.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(EquipmentAttachment.entries) { attachment ->
            val availableCount = tractors.count { attachment.name in it.attachments }
            Card(
                onClick = { onSelectEquipment(attachment) },
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.attachmentLabel(attachment), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "$availableCount compatible tractor(s) nearby • +${GeoUtils.formatInr(attachment.extraChargePerJob)} / job",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(onClick = { onSelectEquipment(attachment) }) {
                        Text("Find")
                    }
                }
            }
        }
    }
}

@Composable
private fun ServiceDirectoryTab() {
    val strings = LocalAppStrings.current
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Build, contentDescription = null, tint = DeepForestGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.serviceDirectory, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "Trusted tractor mechanics, implement workshops, spare parts dealers & breakdown rescue teams.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(DemoCatalog.serviceDirectory) { item ->
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        BadgePill(
                            text = if (item.demoListing) "Sample Partner" else "Verified",
                            icon = Icons.Rounded.Verified,
                            bg = if (item.demoListing) HarvestContainer else ForestContainer,
                            fg = if (item.demoListing) OnHarvestContainer else VerifiedEmerald
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (strings.isTamil) item.categoryTa else item.categoryEn,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(item.specialization, style = MaterialTheme.typography.bodySmall)
                    Text("District: ${item.district}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun SeasonalInsightsTab(bookings: List<Booking>) {
    val strings = LocalAppStrings.current
    val demandMap = remember(bookings) {
        val counts = bookings.groupingBy { it.serviceType }.eachCount()
        AgriServiceType.entries.take(6).map { svc ->
            svc to (counts[svc.name] ?: 0)
        }
    }
    val maxCount = (demandMap.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = DeepForestGreen)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.seasonalInsights, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "Live booking demand observed across your Tractor Nanban account and Tamil Nadu crop seasons.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Service Demand (Live Platform Bookings: ${bookings.size})", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(12.dp))
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        val barCount = demandMap.size
                        val spacing = 14.dp.toPx()
                        val barWidth = ((size.width - spacing * (barCount - 1)) / barCount).coerceAtLeast(12f)
                        demandMap.forEachIndexed { idx, (_, count) ->
                            val frac = if (bookings.isEmpty()) 0.12f else (count.toFloat() / maxCount).coerceAtLeast(0.12f)
                            val barH = size.height * frac
                            drawRoundRect(
                                color = if (idx % 2 == 0) DeepForestGreen else AgricultureGreen,
                                topLeft = Offset(idx * (barWidth + spacing), size.height - barH),
                                size = Size(barWidth, barH),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    demandMap.forEach { (svc, count) ->
                        TransparentPriceRow(strings.serviceLabel(svc), "$count booking(s)")
                    }
                }
            }
        }
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = HarvestContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Tamil Nadu Crop Season Guide", fontWeight = FontWeight.Bold, color = OnHarvestContainer)
                    Text("• Kuruvai (Jun–Sep): Peak Rotavator & Land Ploughing demand in Cauvery Delta.", style = MaterialTheme.typography.bodySmall, color = OnHarvestContainer)
                    Text("• Samba / Thaladi (Aug–Jan): High Laser Levelling, Seed Drilling & Harvesting Assist demand.", style = MaterialTheme.typography.bodySmall, color = OnHarvestContainer)
                    Text("• Navarai (Dec–Apr): Elevated Water Tanker, Spraying & Trailer Transport bookings.", style = MaterialTheme.typography.bodySmall, color = OnHarvestContainer)
                }
            }
        }
    }
}

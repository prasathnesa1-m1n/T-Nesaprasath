package com.example.ui.screens

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.AgriServiceType
import com.example.data.model.Booking
import com.example.data.model.BookingStatus
import com.example.data.model.EquipmentAttachment
import com.example.data.model.PlatformConfig
import com.example.data.model.Tractor
import com.example.data.model.UserProfile
import com.example.data.model.WeatherSnapshot
import com.example.ui.components.BookingStatusBadge
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.RatingPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.TractorListingImage
import com.example.ui.components.TractorStatusBadge
import com.example.ui.theme.AgricultureGreen
import com.example.ui.theme.DeepForestDark
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmergencyContainer
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.GoldenHarvest
import com.example.ui.theme.HarvestContainer
import com.example.ui.theme.MonsoonContainer
import com.example.ui.theme.MonsoonSky
import com.example.ui.theme.OnHarvestContainer
import com.example.ui.theme.WarmCream
import com.example.util.GeoUtils
import com.example.util.LocalAppStrings
import com.example.viewmodel.DiscoveryFilters
import com.example.viewmodel.LocationState
import com.example.viewmodel.TractorSortOption
import com.example.viewmodel.UiState

@Composable
fun FarmerHomeScreen(
    profile: UserProfile?,
    location: LocationState,
    weatherState: UiState<WeatherSnapshot>,
    platformConfig: PlatformConfig,
    tractors: List<Tractor>,
    bookings: List<Booking>,
    unreadNotifications: Int,
    languageCode: String,
    onLanguageChange: (String) -> Unit,
    onRequestLiveGps: () -> Unit,
    onSelectDistrict: (String, Double, Double) -> Unit,
    onOpenNotifications: () -> Unit,
    onSearchQuery: (String) -> Unit,
    onSelectService: (AgriServiceType) -> Unit,
    onOpenDiscovery: () -> Unit,
    onOpenWeather: () -> Unit,
    onEmergencyBooking: () -> Unit,
    onTractorClick: (Tractor) -> Unit,
    onBookingClick: (Booking) -> Unit
) {
    val strings = LocalAppStrings.current
    var searchText by remember { mutableStateOf("") }
    var locationMenuExpanded by remember { mutableStateOf(false) }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
            if (!spoken.isNullOrBlank()) {
                searchText = spoken
                onSearchQuery(spoken)
            }
        }
    }

    val upcomingBookings = remember(bookings) {
        bookings.filter {
            it.statusEnum() !in setOf(
                BookingStatus.WORK_COMPLETED,
                BookingStatus.CANCELLED,
                BookingStatus.REJECTED,
                BookingStatus.REFUNDED
            )
        }
    }
    val recentBookedTractorIds = remember(bookings) {
        bookings.map { it.tractorId }.distinct()
    }
    val recentTractors = remember(tractors, recentBookedTractorIds) {
        tractors.filter { it.id in recentBookedTractorIds }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        // 1. Editorial Hero Header with Paddy Field Photography
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_paddy_tractor_1796884365864),
                    contentDescription = "Sunlit South Indian paddy field with tractor",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    DeepForestDark.copy(alpha = 0.72f),
                                    DeepForestGreen.copy(alpha = 0.45f),
                                    DeepForestDark.copy(alpha = 0.90f)
                                )
                            )
                        )
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top Greeting & Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (strings.isTamil) "வணக்கம், ${profile?.fullName?.split(" ")?.firstOrNull() ?: "விவசாயி"}"
                                else "Vanakkam, ${profile?.fullName?.split(" ")?.firstOrNull() ?: "Farmer"}",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Box {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { locationMenuExpanded = true }
                                        .padding(vertical = 2.dp)
                                        .testTag("home_location_chip")
                                ) {
                                    Icon(
                                        imageVector = if (location.isGpsLive) Icons.Rounded.GpsFixed else Icons.Rounded.LocationOn,
                                        contentDescription = "Current location",
                                        tint = GoldenHarvest,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = location.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = WarmCream
                                    )
                                }
                                DropdownMenu(
                                    expanded = locationMenuExpanded,
                                    onDismissRequest = { locationMenuExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Use Live GPS Location", fontWeight = FontWeight.Bold) },
                                        leadingIcon = { Icon(Icons.Rounded.MyLocation, contentDescription = null) },
                                        onClick = {
                                            locationMenuExpanded = false
                                            onRequestLiveGps()
                                        }
                                    )
                                    GeoUtils.districtPresets.forEach { preset ->
                                        DropdownMenuItem(
                                            text = { Text("${preset.name}, ${preset.state}") },
                                            onClick = {
                                                locationMenuExpanded = false
                                                onSelectDistrict(
                                                    "${preset.name}, ${preset.state}",
                                                    preset.latitude,
                                                    preset.longitude
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            LanguageTogglePill(currentLang = languageCode, onToggle = onLanguageChange)
                            Spacer(modifier = Modifier.width(6.dp))
                            IconButton(
                                onClick = onOpenNotifications,
                                modifier = Modifier.testTag("notifications_bell_button")
                            ) {
                                BadgedBox(
                                    badge = {
                                        if (unreadNotifications > 0) {
                                            Badge(containerColor = GoldenHarvest, contentColor = DeepForestDark) {
                                                Text(unreadNotifications.toString())
                                            }
                                        }
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Notifications,
                                        contentDescription = strings.notifications,
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // Tagline + Search Bar with Tamil Voice Input
                    Column {
                        Text(
                            text = strings.taglineTamil,
                            style = MaterialTheme.typography.labelLarge,
                            color = GoldenHarvest,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = searchText,
                            onValueChange = { searchText = it },
                            placeholder = { Text(strings.searchHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            leadingIcon = {
                                IconButton(onClick = { onSearchQuery(searchText) }) {
                                    Icon(Icons.Rounded.Search, contentDescription = "Search", tint = DeepForestGreen)
                                }
                            },
                            trailingIcon = {
                                IconButton(
                                    onClick = {
                                        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                                            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (strings.isTamil) "ta-IN" else "en-IN")
                                            putExtra(RecognizerIntent.EXTRA_PROMPT, strings.voiceSearchTip)
                                        }
                                        runCatching { voiceLauncher.launch(intent) }
                                    },
                                    modifier = Modifier.testTag("tamil_voice_search_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Mic,
                                        contentDescription = strings.voiceSearchTip,
                                        tint = AgricultureGreen
                                    )
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = GoldenHarvest,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("home_search_input")
                        )
                    }
                }
            }
        }

        // 2. Live Field Weather Card + Emergency Quick Action
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WeatherHomeBanner(weatherState = weatherState, onClick = onOpenWeather)

                // Emergency Booking Banner
                Card(
                    onClick = onEmergencyBooking,
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = EmergencyContainer),
                    border = BorderStroke(1.dp, EmergencyRed.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("emergency_booking_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(EmergencyRed),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = strings.emergencyBooking,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.emergencyBooking,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = EmergencyRed
                            )
                            Text(
                                text = strings.emergencySubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Special Seasonal Offer Card
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = HarvestContainer),
                    border = BorderStroke(1.dp, GoldenHarvest),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalOffer,
                            contentDescription = strings.specialOffer,
                            tint = OnHarvestContainer,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = platformConfig.promoBannerTitle,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = OnHarvestContainer
                            )
                            Text(
                                text = platformConfig.promoBannerSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = OnHarvestContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }

        // 3. Popular Agricultural Services (All 13 services)
        item {
            SectionHeader(
                title = strings.popularServices,
                actionText = strings.viewDetails,
                onActionClick = onOpenDiscovery,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(AgriServiceType.entries) { service ->
                    Card(
                        onClick = { onSelectService(service) },
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .width(142.dp)
                            .testTag("service_chip_${service.name.lowercase()}")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Agriculture,
                                    contentDescription = strings.serviceLabel(service),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = strings.serviceLabel(service),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${GeoUtils.formatInr(service.defaultPerAcreRate)}${strings.perAcre}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }

        // 4. Upcoming Bookings
        if (upcomingBookings.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                SectionHeader(
                    title = strings.upcomingBookings,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
            items(upcomingBookings.take(2), key = { it.id }) { booking ->
                Card(
                    onClick = { onBookingClick(booking) },
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 5.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = booking.tractorTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${booking.bookingDate} • ${booking.startTime} • ${booking.landSizeAcres} ac",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        BookingStatusBadge(booking.statusEnum())
                    }
                }
            }
        }

        // 5. Recently Booked Tractors
        if (recentTractors.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(14.dp))
                SectionHeader(
                    title = if (strings.isTamil) "சமீபத்தில் முன்பதிவு செய்தவை" else "Recently Booked Tractors",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(recentTractors, key = { "recent_${it.id}" }) { tractor ->
                        Card(
                            onClick = { onTractorClick(tractor) },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.width(200.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(tractor.displayTitle(), fontWeight = FontWeight.Bold, maxLines = 1)
                                Text(
                                    "${GeoUtils.formatInr(tractor.hourlyRate)}${strings.perHour}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                    }
                }
            }
        }

        // 6. Nearby Available Tractors
        item {
            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader(
                title = strings.nearbyTractors,
                actionText = strings.mapView,
                onActionClick = onOpenDiscovery,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
        }

        if (tractors.isEmpty()) {
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    EmptyStateCard(
                        title = if (strings.isTamil) "டிராக்டர்கள் எதுவும் இல்லை" else "No tractors found nearby",
                        subtitle = if (strings.isTamil) "வடிகட்டிகளை மாற்றி மீண்டும் தேடவும்" else "Adjust your location or enable demo showcase listings to preview.",
                        actionLabel = strings.navExplore,
                        onAction = onOpenDiscovery
                    )
                }
            }
        } else {
            items(tractors.take(5), key = { it.id }) { tractor ->
                val distKm = GeoUtils.distanceKm(location.latitude, location.longitude, tractor.latitude, tractor.longitude)
                TractorMarketplaceCard(
                    tractor = tractor,
                    distanceKm = distKm,
                    isGpsLive = location.isGpsLive,
                    onClick = { onTractorClick(tractor) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun WeatherHomeBanner(
    weatherState: UiState<WeatherSnapshot>,
    onClick: () -> Unit
) {
    val strings = LocalAppStrings.current
    val snapshot = (weatherState as? UiState.Success)?.data
    val containerColor = if (snapshot?.rainAlertActive == true) MonsoonContainer else MaterialTheme.colorScheme.surface
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, if (snapshot?.rainAlertActive == true) MonsoonSky else MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_weather_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = when {
                    snapshot?.rainAlertActive == true -> Icons.Rounded.Thunderstorm
                    snapshot != null && snapshot.weatherCode == 0 -> Icons.Rounded.WbSunny
                    else -> Icons.Rounded.Cloud
                },
                contentDescription = strings.weatherAssistant,
                tint = if (snapshot?.rainAlertActive == true) MonsoonSky else GoldenHarvest,
                modifier = Modifier.size(34.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (snapshot != null) {
                        "${snapshot.temperatureC.toInt()}°C • ${snapshot.rainProbabilityPct}% Rain • ${snapshot.locationLabel}"
                    } else if (weatherState is UiState.Error) {
                        weatherState.message
                    } else {
                        "${strings.weatherAssistant}..."
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (snapshot != null) {
                    Text(
                        text = if (strings.isTamil) snapshot.farmingAdvisoryTa else snapshot.farmingAdvisoryEn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun TractorDiscoveryScreen(
    tractors: List<Tractor>,
    filters: DiscoveryFilters,
    location: LocationState,
    showDemoShowcase: Boolean,
    onToggleDemoShowcase: (Boolean) -> Unit,
    onUpdateFilters: ((DiscoveryFilters) -> DiscoveryFilters) -> Unit,
    onResetFilters: () -> Unit,
    onRequestLiveGps: () -> Unit,
    onTractorClick: (Tractor) -> Unit
) {
    val strings = LocalAppStrings.current
    var isMapView by remember { mutableStateOf(false) }
    var showFiltersPanel by remember { mutableStateOf(false) }
    var selectedMapTractor by remember { mutableStateOf<Tractor?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Top Search & Controls Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 2.dp
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = filters.query,
                        onValueChange = { q -> onUpdateFilters { it.copy(query = q) } },
                        placeholder = { Text(strings.searchHint, maxLines = 1) },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { showFiltersPanel = !showFiltersPanel },
                        modifier = Modifier.testTag("toggle_filters_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FilterList,
                            contentDescription = "Filters",
                            tint = if (showFiltersPanel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(
                        onClick = { isMapView = !isMapView },
                        modifier = Modifier.testTag("toggle_map_list_button")
                    ) {
                        Icon(
                            imageVector = if (isMapView) Icons.Rounded.List else Icons.Rounded.Map,
                            contentDescription = if (isMapView) strings.listView else strings.mapView,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Sort Chips & Live GPS Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = location.isGpsLive,
                        onClick = onRequestLiveGps,
                        label = { Text(if (location.isGpsLive) "GPS Live" else "Enable GPS") },
                        leadingIcon = { Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp)) }
                    )
                    TractorSortOption.entries.forEach { sort ->
                        val label = when (sort) {
                            TractorSortOption.NEAREST -> if (strings.isTamil) "அருகில்" else "Nearest"
                            TractorSortOption.LOWEST_PRICE -> if (strings.isTamil) "குறைந்த விலை" else "Lowest Price"
                            TractorSortOption.HIGHEST_RATING -> if (strings.isTamil) "சிறந்த மதிப்பீடு" else "Top Rated"
                            TractorSortOption.EARLIEST_AVAILABLE -> if (strings.isTamil) "உடனடி கிடைப்பு" else "Available Now"
                        }
                        FilterChip(
                            selected = filters.sortOption == sort,
                            onClick = { onUpdateFilters { it.copy(sortOption = sort) } },
                            label = { Text(label) }
                        )
                    }
                }

                // Expandable Advanced Filters Panel
                if (showFiltersPanel) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Filters", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Reset All",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { onResetFilters() }
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Max Hourly Rate: ${GeoUtils.formatInr(filters.maxPricePerHour)}", style = MaterialTheme.typography.labelMedium)
                            Slider(
                                value = filters.maxPricePerHour.toFloat(),
                                onValueChange = { v -> onUpdateFilters { it.copy(maxPricePerHour = v.toDouble()) } },
                                valueRange = 400f..3000f
                            )

                            Text("Minimum Horsepower: ${filters.minHorsepower} HP", style = MaterialTheme.typography.labelMedium)
                            Slider(
                                value = filters.minHorsepower.toFloat(),
                                onValueChange = { v -> onUpdateFilters { it.copy(minHorsepower = v.toInt()) } },
                                valueRange = 20f..80f
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Available Now Only", style = MaterialTheme.typography.bodySmall)
                                Switch(
                                    checked = filters.availableOnly,
                                    onCheckedChange = { c -> onUpdateFilters { it.copy(availableOnly = c) } }
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Operator Available", style = MaterialTheme.typography.bodySmall)
                                Switch(
                                    checked = filters.operatorOnly,
                                    onCheckedChange = { c -> onUpdateFilters { it.copy(operatorOnly = c) } }
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Include Clearly-Badged Demo Samples", style = MaterialTheme.typography.bodySmall)
                                Switch(
                                    checked = showDemoShowcase,
                                    onCheckedChange = onToggleDemoShowcase
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text("Service Filter", style = MaterialTheme.typography.labelMedium)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = filters.selectedService == null,
                                    onClick = { onUpdateFilters { it.copy(selectedService = null) } },
                                    label = { Text("All") }
                                )
                                AgriServiceType.entries.forEach { svc ->
                                    FilterChip(
                                        selected = filters.selectedService == svc.name,
                                        onClick = { onUpdateFilters { it.copy(selectedService = svc.name) } },
                                        label = { Text(strings.serviceLabel(svc)) }
                                    )
                                }
                            }

                            Text("Attachment Filter", style = MaterialTheme.typography.labelMedium)
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = filters.selectedAttachment == null,
                                    onClick = { onUpdateFilters { it.copy(selectedAttachment = null) } },
                                    label = { Text("Any") }
                                )
                                EquipmentAttachment.entries.forEach { att ->
                                    FilterChip(
                                        selected = filters.selectedAttachment == att.name,
                                        onClick = { onUpdateFilters { it.copy(selectedAttachment = att.name) } },
                                        label = { Text(strings.attachmentLabel(att)) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isMapView) {
            NearbyTractorsRadarMap(
                location = location,
                tractors = tractors,
                selectedTractor = selectedMapTractor ?: tractors.firstOrNull(),
                onSelectPin = { selectedMapTractor = it },
                onBookTractor = onTractorClick
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Text(
                        text = "${tractors.size} tractors matching • ${location.label}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (tractors.isEmpty()) {
                    item {
                        EmptyStateCard(
                            title = "No matching tractors",
                            subtitle = "Try clearing filters or increasing your distance/price range.",
                            actionLabel = "Reset Filters",
                            onAction = onResetFilters
                        )
                    }
                } else {
                    items(tractors, key = { it.id }) { tractor ->
                        val distKm = GeoUtils.distanceKm(location.latitude, location.longitude, tractor.latitude, tractor.longitude)
                        TractorMarketplaceCard(
                            tractor = tractor,
                            distanceKm = distKm,
                            isGpsLive = location.isGpsLive,
                            onClick = { onTractorClick(tractor) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NearbyTractorsRadarMap(
    location: LocationState,
    tractors: List<Tractor>,
    selectedTractor: Tractor?,
    onSelectPin: (Tractor) -> Unit,
    onBookTractor: (Tractor) -> Unit
) {
    val strings = LocalAppStrings.current
    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color(0xFFE5F0E3))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val maxR = size.minDimension * 0.44f

                // Field grid lines
                val gridStep = 48.dp.toPx()
                var x = 0f
                while (x < size.width) {
                    drawLine(Color(0xFFCCE0CB), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                    x += gridStep
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(Color(0xFFCCE0CB), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    y += gridStep
                }

                // Distance rings
                listOf(0.35f, 0.7f, 1.0f).forEach { factor ->
                    drawCircle(
                        color = AgricultureGreen.copy(alpha = 0.35f),
                        radius = maxR * factor,
                        center = Offset(cx, cy),
                        style = Stroke(width = 2f)
                    )
                }

                // Farmer live GPS center pulse
                drawCircle(color = MonsoonSky.copy(alpha = 0.22f), radius = 26.dp.toPx(), center = Offset(cx, cy))
                drawCircle(color = MonsoonSky, radius = 9.dp.toPx(), center = Offset(cx, cy))
                drawCircle(color = Color.White, radius = 4.dp.toPx(), center = Offset(cx, cy))

                // Tractor pins plotted by relative lat/lon delta
                tractors.forEachIndexed { idx, t ->
                    val dLat = (t.latitude - location.latitude).coerceIn(-0.8, 0.8)
                    val dLon = (t.longitude - location.longitude).coerceIn(-0.8, 0.8)
                    val px = (cx + (dLon / 0.8 * maxR).toFloat()).coerceIn(36f, size.width - 36f)
                    val py = (cy - (dLat / 0.8 * maxR).toFloat()).coerceIn(36f, size.height - 36f)
                    val isSelected = selectedTractor?.id == t.id
                    drawCircle(
                        color = if (isSelected) GoldenHarvest else DeepForestGreen,
                        radius = if (isSelected) 16.dp.toPx() else 12.dp.toPx(),
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = if (isSelected) DeepForestDark else Color.White,
                        radius = 5.dp.toPx(),
                        center = Offset(px, py)
                    )
                }
            }

            // Legend chip
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = if (location.isGpsLive) "Live GPS Radar • ${location.label}" else "District Map • ${location.label}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }

            // Interactive pin selector pills along bottom of map
            LazyRow(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tractors, key = { "pin_${it.id}" }) { t ->
                    val active = selectedTractor?.id == t.id
                    Surface(
                        onClick = { onSelectPin(t) },
                        shape = CircleShape,
                        color = if (active) DeepForestGreen else Color.White,
                        border = BorderStroke(1.dp, if (active) GoldenHarvest else DeepForestGreen)
                    ) {
                        Text(
                            text = "${t.brand} • ${GeoUtils.formatInr(t.hourlyRate)}/h",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) Color.White else DeepForestGreen,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }

        if (selectedTractor != null) {
            val dist = GeoUtils.distanceKm(location.latitude, location.longitude, selectedTractor.latitude, selectedTractor.longitude)
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        TractorStatusBadge(selectedTractor)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${selectedTractor.displayTitle()} (${selectedTractor.horsepower} HP)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${selectedTractor.village}, ${selectedTractor.district} • ${GeoUtils.formatDistance(dist)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(onClick = { onBookTractor(selectedTractor) }) {
                        Text(strings.viewDetails)
                    }
                }
            }
        }
    }
}

@Composable
fun TractorMarketplaceCard(
    tractor: Tractor,
    distanceKm: Double,
    isGpsLive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val etaMin = GeoUtils.estimateArrivalMinutes(distanceKm)

    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("tractor_card_${tractor.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(164.dp)
            ) {
                TractorListingImage(
                    photoUri = tractor.photoUri,
                    contentDescription = tractor.displayTitle(),
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp)
                ) {
                    TractorStatusBadge(tractor)
                }
                Surface(
                    shape = CircleShape,
                    color = if (tractor.availableNow) DeepForestGreen.copy(alpha = 0.92f) else EmergencyRed.copy(alpha = 0.92f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp)
                ) {
                    Text(
                        text = if (tractor.availableNow) "Available" else "Busy",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = tractor.displayTitle(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    RatingPill(rating = tractor.ratingAvg, count = tractor.ratingCount)
                }

                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.width(3.dp))
                        Text("${tractor.horsepower} HP", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "${tractor.village} • ${GeoUtils.formatDistance(distanceKm)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (isGpsLive && etaMin != null && distanceKm <= 100.0) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("~$etaMin min", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "${GeoUtils.formatInr(tractor.hourlyRate)}${strings.perHour}  •  ${GeoUtils.formatInr(tractor.perAcreRate)}${strings.perAcre}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${strings.fullDay}: ${GeoUtils.formatInr(tractor.fullDayRate)} • ${if (tractor.operatorAvailable) "Operator Ready" else "Tractor Only"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = onClick,
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(strings.bookNow, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.auth.GoogleSignInButton
import com.example.data.model.UserProfile
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.VerifiedCheckLine
import com.example.ui.theme.AgricultureGreen
import com.example.ui.theme.DeepForestDark
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.GoldenHarvest
import com.example.ui.theme.WarmCream
import com.example.util.GeoUtils
import com.example.util.LocalAppStrings
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visible = true
        delay(1200)
        onFinished()
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(DeepForestDark, DeepForestGreen, AgricultureGreen)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(visible = visible, enter = fadeIn()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(32.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = DeepForestGreen,
                    shadowElevation = 12.dp,
                    border = BorderStroke(2.dp, GoldenHarvest),
                    modifier = Modifier.size(116.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_tractor_nanban_logo_1796884362830),
                        contentDescription = "Tractor Nanban Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.height(22.dp))
                Text(
                    text = "TRACTOR NANBAN",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = WarmCream
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "உழவனின் நம்பிக்கையான நண்பன்",
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldenHarvest,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Your Trusted Partner in Farming",
                    style = MaterialTheme.typography.bodyMedium,
                    color = WarmCream.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
fun AuthWelcomeScreen(
    languageCode: String,
    onLanguageChange: (String) -> Unit,
    onAuthSuccess: () -> Unit
) {
    val strings = LocalAppStrings.current
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        // Editorial Agricultural Hero
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(370.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_welcome_harvest_1796884369933),
                contentDescription = "Indian farmer with tractor in sunlit paddy fields",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                DeepForestDark.copy(alpha = 0.45f),
                                Color.Transparent,
                                DeepForestDark.copy(alpha = 0.88f)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = DeepForestGreen.copy(alpha = 0.9f),
                    border = BorderStroke(1.dp, GoldenHarvest.copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Agriculture,
                            contentDescription = null,
                            tint = GoldenHarvest,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "TRACTOR NANBAN",
                            style = MaterialTheme.typography.labelLarge,
                            color = WarmCream,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                LanguageTogglePill(
                    currentLang = languageCode,
                    onToggle = onLanguageChange
                )
            }

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(20.dp)
            ) {
                Text(
                    text = strings.taglineTamil,
                    style = MaterialTheme.typography.titleMedium,
                    color = GoldenHarvest,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.taglineEnglish,
                    style = MaterialTheme.typography.labelLarge,
                    color = WarmCream.copy(alpha = 0.9f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = strings.welcomeTitle,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Text(
                text = strings.welcomeSubtitle,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    VerifiedCheckLine(
                        if (strings.isTamil) "அருகிலுள்ள GPS டிராக்டர் தேடல் & வெளிப்படையான ஏக்கர் விலை"
                        else "GPS tractor discovery with transparent hourly & per-acre pricing"
                    )
                    VerifiedCheckLine(
                        if (strings.isTamil) "நேரடி வானிலை & மழை எச்சரிக்கை + தமிழ் குரல் தேடல்"
                        else "Live field weather alerts, Tamil voice search & emergency dispatch"
                    )
                    VerifiedCheckLine(
                        if (strings.isTamil) "விவசாயிகள், டிராக்டர் உரிமையாளர்கள் & நிர்வாகிகளுக்கான முழுமையான தளம்"
                        else "Complete platform for Farmers, Tractor Owners & Verified Admins"
                    )
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            GoogleSignInButton(
                label = strings.signInWithGoogle,
                onAuthSuccess = onAuthSuccess,
                onAuthError = { errorMessage = it }
            )

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = errorMessage!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.VerifiedUser,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (strings.isTamil) {
                        "Google பாதுகாப்புடன் உங்கள் கணக்கு & மொபைல் எண் பாதுகாக்கப்படுகிறது"
                    } else {
                        "Secured by Google Sign-In • Add your village & mobile number next"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun RoleAndProfileSetupScreen(
    uid: String,
    defaultName: String,
    defaultEmail: String,
    currentLang: String,
    onLanguageChange: (String) -> Unit,
    onSaveProfile: (UserProfile) -> Unit
) {
    val strings = LocalAppStrings.current
    var selectedRole by remember { mutableStateOf("FARMER") }
    var fullName by remember { mutableStateOf(defaultName.ifBlank { "" }) }
    var mobileNumber by remember { mutableStateOf("+91 ") }
    var village by remember { mutableStateOf("") }
    var district by remember { mutableStateOf("Thanjavur") }
    var stateName by remember { mutableStateOf("Tamil Nadu") }
    var avatarUri by remember { mutableStateOf<String?>(null) }
    var districtMenuExpanded by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) avatarUri = uri.toString()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = strings.selectRoleTitle,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = defaultEmail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            LanguageTogglePill(currentLang = currentLang, onToggle = onLanguageChange)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            RoleChoiceCard(
                title = strings.farmerRoleTitle,
                subtitle = strings.farmerRoleDesc,
                icon = Icons.Rounded.Agriculture,
                selected = selectedRole == "FARMER",
                onClick = { selectedRole = "FARMER" },
                modifier = Modifier
                    .weight(1f)
                    .testTag("role_farmer_card")
            )
            RoleChoiceCard(
                title = strings.ownerRoleTitle,
                subtitle = strings.ownerRoleDesc,
                icon = Icons.Rounded.Engineering,
                selected = selectedRole == "OWNER",
                onClick = { selectedRole = "OWNER" },
                modifier = Modifier
                    .weight(1f)
                    .testTag("role_owner_card")
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Avatar Picker (Zero-permission Photo Picker)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                contentAlignment = Alignment.Center
            ) {
                if (avatarUri != null) {
                    AsyncImage(
                        model = avatarUri,
                        contentDescription = "Profile photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = "Pick profile photo",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = if (strings.isTamil) "சுயவிவரப் படம் (விருப்பம்)" else "Profile Photo (Optional)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(if (strings.isTamil) "புகைப்படம் தேர்ந்தெடு" else "Choose Photo")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = fullName,
            onValueChange = { fullName = it },
            label = { Text(if (strings.isTamil) "முழு பெயர் *" else "Full Name *") },
            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_fullname_input")
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = mobileNumber,
            onValueChange = { mobileNumber = it },
            label = { Text(if (strings.isTamil) "மொபைல் எண் *" else "Mobile Number *") },
            leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_mobile_input")
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = village,
            onValueChange = { village = it },
            label = { Text(if (strings.isTamil) "கிராமம் / ஊர் *" else "Village / Town *") },
            leadingIcon = { Icon(Icons.Rounded.LocationOn, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_village_input")
        )
        Spacer(modifier = Modifier.height(10.dp))

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = "$district, $stateName",
                onValueChange = {},
                readOnly = true,
                label = { Text(if (strings.isTamil) "மாவட்டம் & மாநிலம்" else "District & State") },
                trailingIcon = {
                    Text(
                        text = "Change",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { districtMenuExpanded = true }
                            .padding(end = 12.dp)
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { districtMenuExpanded = true }
            )
            DropdownMenu(
                expanded = districtMenuExpanded,
                onDismissRequest = { districtMenuExpanded = false }
            ) {
                GeoUtils.districtPresets.forEach { preset ->
                    DropdownMenuItem(
                        text = { Text("${preset.name}, ${preset.state}") },
                        onClick = {
                            district = preset.name
                            stateName = preset.state
                            districtMenuExpanded = false
                        }
                    )
                }
            }
        }

        if (validationError != null) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = validationError!!,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Spacer(modifier = Modifier.height(22.dp))
        Button(
            onClick = {
                when {
                    fullName.trim().length < 2 -> validationError = "Please enter your full name (at least 2 letters)."
                    mobileNumber.filter { it.isDigit() }.length < 10 -> validationError = "Please enter a valid 10-digit mobile number."
                    village.trim().isEmpty() -> validationError = "Please enter your village or town name."
                    else -> {
                        validationError = null
                        onSaveProfile(
                            UserProfile(
                                userId = uid,
                                fullName = fullName.trim(),
                                mobileNumber = mobileNumber.trim(),
                                email = defaultEmail,
                                village = village.trim(),
                                district = district,
                                state = stateName,
                                preferredLanguage = currentLang,
                                role = selectedRole,
                                avatarUri = avatarUri
                            )
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("complete_registration_button"),
            shape = MaterialTheme.shapes.medium
        ) {
            Text(
                text = strings.saveProfile,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun RoleChoiceCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(28.dp)
                )
                if (selected) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "Selected",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

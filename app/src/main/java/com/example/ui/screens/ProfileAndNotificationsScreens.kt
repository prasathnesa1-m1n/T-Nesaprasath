package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Agriculture
import androidx.compose.material.icons.rounded.Engineering
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Help
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppNotification
import com.example.data.model.Complaint
import com.example.data.model.ComplaintCategory
import com.example.data.model.UserProfile
import com.example.data.model.UserRole
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.LanguageTogglePill
import com.example.ui.theme.DeepForestGreen
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.ForestContainer
import com.example.util.LocalAppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(
    notifications: List<AppNotification>,
    onBack: () -> Unit,
    onNotificationClick: (AppNotification) -> Unit
) {
    BackHandler(onBack = onBack)
    val strings = LocalAppStrings.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(strings.notifications) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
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
            if (notifications.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Rounded.Notifications,
                        title = "You're all caught up",
                        subtitle = "Booking confirmations, payment receipts, emergency dispatches, and verification alerts appear here."
                    )
                }
            } else {
                items(notifications, key = { it.id }) { notif ->
                    Card(
                        onClick = { onNotificationClick(notif) },
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = if (notif.readStatus) MaterialTheme.colorScheme.surface else ForestContainer
                        ),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(notif.title, fontWeight = FontWeight.Bold)
                                Text(notif.category, style = MaterialTheme.typography.labelSmall, color = DeepForestGreen, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(notif.body, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileAndSupportScreen(
    profile: UserProfile?,
    activeRole: UserRole,
    isVerifiedAdmin: Boolean,
    languageCode: String,
    complaints: List<Complaint>,
    onLanguageChange: (String) -> Unit,
    onSwitchRole: (UserRole) -> Unit,
    onUpdateProfile: (UserProfile) -> Unit,
    onSubmitComplaint: (String, String?, String?, String, String) -> Unit,
    onSignOut: () -> Unit
) {
    val strings = LocalAppStrings.current
    var showEditDialog by remember { mutableStateOf(false) }
    var showComplaintDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Profile Header
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(profile?.fullName ?: "Tractor Nanban User", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(profile?.email ?: "", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${profile?.village ?: ""}, ${profile?.district ?: ""}, ${profile?.state ?: ""}", style = MaterialTheme.typography.bodySmall)
                            Text("Mobile: ${profile?.mobileNumber ?: "Not set"}", style = MaterialTheme.typography.labelMedium, color = DeepForestGreen)
                        }
                        LanguageTogglePill(currentLang = languageCode, onToggle = onLanguageChange)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(onClick = { showEditDialog = true }, modifier = Modifier.fillMaxWidth()) {
                        Text("Edit Profile Details")
                    }
                }
            }
        }

        // Workspace Role Switcher
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Switch Workspace Role", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        FilterChip(
                            selected = activeRole == UserRole.FARMER,
                            onClick = { onSwitchRole(UserRole.FARMER) },
                            label = { Text("Farmer") },
                            leadingIcon = { Icon(Icons.Rounded.Agriculture, contentDescription = null) },
                            modifier = Modifier.testTag("switch_role_farmer")
                        )
                        FilterChip(
                            selected = activeRole == UserRole.OWNER,
                            onClick = { onSwitchRole(UserRole.OWNER) },
                            label = { Text("Owner") },
                            leadingIcon = { Icon(Icons.Rounded.Engineering, contentDescription = null) },
                            modifier = Modifier.testTag("switch_role_owner")
                        )
                        if (isVerifiedAdmin) {
                            FilterChip(
                                selected = activeRole == UserRole.ADMIN,
                                onClick = { onSwitchRole(UserRole.ADMIN) },
                                label = { Text("Admin") },
                                leadingIcon = { Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null) },
                                modifier = Modifier.testTag("switch_role_admin")
                            )
                        }
                    }
                }
            }
        }

        // Help, Support & Cancellation Policy
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Help, contentDescription = null, tint = DeepForestGreen)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Help, Safety & Refund Policies", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text("• Free cancellation before tractor dispatch (OWNER_TRAVELLING).", style = MaterialTheme.typography.bodySmall)
                    Text("• Weather rescheduling is supported at zero extra fee.", style = MaterialTheme.typography.bodySmall)
                    Text("• Refunds for prepaid bookings are tracked transparently under Admin review.", style = MaterialTheme.typography.bodySmall)
                    Text("• Private phone numbers stay masked through in-app booking chat.", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { showComplaintDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Flag, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Report an Issue or Dispute")
                    }
                }
            }
        }

        if (complaints.isNotEmpty()) {
            item {
                Text("My Support Reports (${complaints.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            items(complaints, key = { it.id }) { c ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("${c.category.replace('_', ' ')} • ${c.status}", fontWeight = FontWeight.Bold)
                        Text(c.description, style = MaterialTheme.typography.bodySmall)
                        c.adminResolution?.let { Text("Admin: $it", style = MaterialTheme.typography.labelSmall, color = DeepForestGreen) }
                    }
                }
            }
        }

        item {
            Button(
                onClick = onSignOut,
                colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.signOut, fontWeight = FontWeight.Bold)
            }
        }
    }

    if (showEditDialog && profile != null) {
        var name by remember { mutableStateOf(profile.fullName) }
        var mobile by remember { mutableStateOf(profile.mobileNumber) }
        var village by remember { mutableStateOf(profile.village) }
        var district by remember { mutableStateOf(profile.district) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") })
                    OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile Number") })
                    OutlinedTextField(value = village, onValueChange = { village = it }, label = { Text("Village") })
                    OutlinedTextField(value = district, onValueChange = { district = it }, label = { Text("District") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateProfile(profile.copy(fullName = name, mobileNumber = mobile, village = village, district = district))
                    showEditDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showEditDialog = false }) { Text("Cancel") } }
        )
    }

    if (showComplaintDialog) {
        ComplaintDialog(
            defaultTargetName = "Platform / Booking Support",
            onDismiss = { showComplaintDialog = false },
            onSubmit = { target, cat, desc ->
                onSubmitComplaint(target, null, null, cat, desc)
                showComplaintDialog = false
            }
        )
    }
}

@Composable
fun ComplaintDialog(
    defaultTargetName: String,
    onDismiss: () -> Unit,
    onSubmit: (targetName: String, category: String, description: String) -> Unit
) {
    var targetName by remember { mutableStateOf(defaultTargetName) }
    var category by remember { mutableStateOf(ComplaintCategory.PRICING_DISPUTE) }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Report Issue / Dispute") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = targetName, onValueChange = { targetName = it }, label = { Text("Owner / Farmer / Listing Name") })
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ComplaintCategory.entries.take(3).forEach { c ->
                        FilterChip(
                            selected = category == c,
                            onClick = { category = c },
                            label = { Text(c.name.replace('_', ' '), style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Describe the issue (min 5 chars)") },
                    minLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                enabled = description.trim().length >= 5,
                onClick = { onSubmit(targetName.ifBlank { defaultTargetName }, category.name, description) }
            ) { Text("Submit Report") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

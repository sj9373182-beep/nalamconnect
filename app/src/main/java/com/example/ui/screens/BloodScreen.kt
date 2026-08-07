package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BloodListing
import com.example.data.BloodRequest
import com.example.data.LocationAndSeedHelper
import com.example.ui.components.CallAndNavigateButtons
import com.example.ui.components.NalamBottomNavBar
import com.example.ui.components.NalamTopAppBar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.StatusRed
import com.example.viewmodel.NalamViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BloodScreen(
    viewModel: NalamViewModel,
    onNavigate: (String) -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val locationName by viewModel.locationName.collectAsState()
    val selectedRadiusKm by viewModel.selectedRadiusKm.collectAsState()

    val bloodListings by viewModel.bloodListings.collectAsState()
    val bloodRequests by viewModel.bloodRequests.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    val userLat = userProfile?.latitude ?: 0.0
    val userLng = userProfile?.longitude ?: 0.0

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabTitles = listOf("Nearby Donors", "Blood Requests", "My Availability")

    var selectedBloodGroupFilter by remember { mutableStateOf("ALL") }
    var showRequestModal by remember { mutableStateOf(false) }
    var preselectedDonorId by remember { mutableStateOf<String?>(null) }

    val unreadNotifications = notifications.count { !it.isRead }

    Scaffold(
        topBar = {
            NalamTopAppBar(
                locationName = locationName,
                unreadNotificationCount = unreadNotifications,
                isAdmin = userProfile?.role == "admin",
                onNotificationClick = { onNavigate("NOTIFICATIONS") },
                onAdminClick = { onNavigate("ADMIN") }
            )
        },
        bottomBar = {
            NalamBottomNavBar(
                currentScreen = "BLOOD",
                onNavigate = onNavigate
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    preselectedDonorId = null
                    showRequestModal = true
                },
                containerColor = CrimsonPrimary,
                contentColor = Color.White,
                modifier = Modifier
                    .padding(bottom = 16.dp)
                    .testTag("request_blood_fab")
            ) {
                Row(modifier = Modifier.padding(horizontal = 12.dp)) {
                    Icon(Icons.Default.Add, contentDescription = "Request Blood")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Request Blood", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Live GPS Status Banner
            Surface(
                color = if (userLat != 0.0 && userLng != 0.0) Color(0xFFE8F5E9) else Color(0xFFFFF3E0),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Location Status",
                        tint = if (userLat != 0.0 && userLng != 0.0) Color(0xFF2E7D32) else Color(0xFFE65100),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            userLat != 0.0 && userLng != 0.0 -> "📍 Using your current location ($locationName)"
                            userProfile?.isGpsGranted == false -> "Location permission is required to find nearby donors."
                            else -> "📍 Detecting your location..."
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (userLat != 0.0 && userLng != 0.0) Color(0xFF2E7D32) else Color(0xFFE65100)
                    )
                }
            }

            // Medical Disclaimer Banner
            Surface(
                color = Color(0xFFFAFAFA),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Notice",
                        tint = Color(0xFF757575),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Donation eligibility & timing should be confirmed with a qualified medical professional.",
                        fontSize = 11.sp,
                        color = Color(0xFF616161),
                        lineHeight = 14.sp
                    )
                }
            }

            // Tab Navigation Row
            ScrollableTabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = MaterialTheme.colorScheme.surface,
                edgePadding = 16.dp
            ) {
                tabTitles.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp) },
                        selectedContentColor = CrimsonPrimary,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            when (selectedTabIndex) {
                0 -> {
                    // TAB 1: NEARBY DONORS
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Blood Group & Radius Filters
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(vertical = 4.dp)
                        ) {
                            // Blood Group Filter Chips
                            LazyRow(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val groups = listOf("ALL", "O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-")
                                items(groups) { bg ->
                                    FilterChip(
                                        selected = selectedBloodGroupFilter == bg,
                                        onClick = { selectedBloodGroupFilter = bg },
                                        label = { Text(bg, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = CrimsonPrimary,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }

                            // Radius Selector
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Radius:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.width(8.dp))
                                listOf(5, 10, 25, 50).forEach { radius ->
                                    FilterChip(
                                        selected = selectedRadiusKm == radius,
                                        onClick = { viewModel.setRadius(radius) },
                                        label = { Text("${radius} km", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = CrimsonPrimary,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.padding(end = 4.dp)
                                    )
                                }
                            }
                        }

                        // Filter active available donors by blood group and radius
                        val availableDonors = bloodListings.filter { listing ->
                            // Only show Available donors
                            val isAvailable = listing.availabilityStatus.equals("Available", ignoreCase = true)
                            val matchGroup = selectedBloodGroupFilter == "ALL" || listing.bloodGroup.equals(selectedBloodGroupFilter, ignoreCase = true)
                            val dist = if (userLat != 0.0 && userLng != 0.0 && listing.latitude != 0.0) {
                                LocationAndSeedHelper.calculateDistanceKm(userLat, userLng, listing.latitude, listing.longitude)
                            } else 0.0
                            isAvailable && matchGroup && (dist <= selectedRadiusKm || selectedRadiusKm >= 50)
                        }.sortedBy {
                            if (userLat != 0.0 && userLng != 0.0 && it.latitude != 0.0) {
                                LocationAndSeedHelper.calculateDistanceKm(userLat, userLng, it.latitude, it.longitude)
                            } else 0.0
                        }

                        if (availableDonors.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "🩸 No nearby donors found.",
                                        fontSize = 16.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Try increasing your search radius.",
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Button(
                                        onClick = { viewModel.setRadius(50) },
                                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
                                    ) {
                                        Text("Expand Radius to 50 km")
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 88.dp)
                            ) {
                                items(availableDonors) { donor ->
                                    val dist = if (userLat != 0.0 && userLng != 0.0 && donor.latitude != 0.0) {
                                        LocationAndSeedHelper.calculateDistanceKm(userLat, userLng, donor.latitude, donor.longitude)
                                    } else 0.0
                                    DonorCard(
                                        donor = donor,
                                        distanceKm = dist,
                                        onRequestClick = {
                                            preselectedDonorId = donor.id
                                            showRequestModal = true
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // TAB 2: BLOOD REQUESTS
                    val sortedRequests = bloodRequests.sortedWith(
                        compareByDescending<BloodRequest> { it.isEmergency }
                            .thenByDescending { it.createdAt }
                    )

                    if (sortedRequests.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("No active blood requests nearby", fontSize = 14.sp)
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 88.dp)
                        ) {
                            items(sortedRequests) { request ->
                                val dist = if (userLat != 0.0 && userLng != 0.0 && request.latitude != 0.0) {
                                    LocationAndSeedHelper.calculateDistanceKm(userLat, userLng, request.latitude, request.longitude)
                                } else 0.0
                                BloodRequestCard(
                                    request = request,
                                    distanceKm = dist,
                                    onAcceptClick = { viewModel.respondToBloodRequest(request.id, "Accepted") },
                                    onDeclineClick = { viewModel.respondToBloodRequest(request.id, "Declined") }
                                )
                            }
                        }
                    }
                }

                2 -> {
                    // TAB 3: MY DONOR AVAILABILITY
                    MyAvailabilityScreen(viewModel = viewModel)
                }
            }
        }
    }

    if (showRequestModal) {
        CreateBloodRequestDialog(
            viewModel = viewModel,
            onDismiss = { showRequestModal = false }
        )
    }
}

@Composable
fun DonorCard(
    donor: BloodListing,
    distanceKm: Double,
    onRequestClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = CrimsonPrimary,
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = donor.bloodGroup,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = donor.donorName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, contentDescription = null, tint = CrimsonPrimary, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "%.1f km away • %s".format(distanceKm, donor.locationName),
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                StatusBadge(status = donor.availabilityStatus)
            }

            if (donor.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "\"${donor.note}\"",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onRequestClick,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("request_donor_button_${donor.id}")
                ) {
                    Text("Request Blood", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun BloodRequestCard(
    request: BloodRequest,
    distanceKm: Double,
    onAcceptClick: () -> Unit,
    onDeclineClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (request.isEmergency) Color(0xFFFFEBEE) else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (request.isEmergency) {
                    Surface(
                        color = StatusRed,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "🚨 EMERGENCY",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                } else {
                    StatusBadge(status = request.status)
                }

                Text(
                    text = "📍 %.1f km away".format(distanceKm),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CrimsonPrimary
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = CrimsonPrimary,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(request.bloodGroup, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Patient: ${request.patientName} (${request.units} Unit required)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = request.hospitalName,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Required: ${request.requiredDate} at ${request.requiredTime}",
                        fontSize = 12.sp,
                        color = CrimsonPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            if (request.message.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "\"${request.message}\"",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (request.status == "Accepted") {
                CallAndNavigateButtons(
                    phone = request.contactNumber,
                    lat = request.latitude,
                    lng = request.longitude,
                    destinationName = request.hospitalName
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDeclineClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Decline", fontSize = 13.sp)
                    }
                    Button(
                        onClick = onAcceptClick,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Accept & Help", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun MyAvailabilityScreen(
    viewModel: NalamViewModel
) {
    val userProfile by viewModel.userProfile.collectAsState()

    var bloodGroup by remember(userProfile) { mutableStateOf(userProfile?.bloodGroup?.ifBlank { "O+" } ?: "O+") }
    var availability by remember { mutableStateOf("Available") }
    var lastDonationDate by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("Ready to donate for emergency blood requests") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Publish My Donor Availability", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = CrimsonPrimary)
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Select Your Blood Group:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    val groups = listOf("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-")
                    items(groups) { bg ->
                        FilterChip(
                            selected = bloodGroup == bg,
                            onClick = { bloodGroup = bg },
                            label = { Text(bg, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CrimsonPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Availability Status:", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val statuses = listOf("Available", "Unavailable", "Recently Donated")
                    statuses.forEach { st ->
                        FilterChip(
                            selected = availability == st,
                            onClick = { availability = st },
                            label = { Text(st, fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = when(st) {
                                    "Available" -> Color(0xFF2E7D32)
                                    "Recently Donated" -> CrimsonPrimary
                                    else -> Color.Gray
                                },
                                selectedLabelColor = Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = lastDonationDate,
                    onValueChange = { lastDonationDate = it },
                    label = { Text("Last Donation Date (e.g., 2026-01-15)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Optional Note for Requesters") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        viewModel.publishBloodAvailability(bloodGroup, availability, lastDonationDate, note)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Publish Donor Profile to Firestore", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun CreateBloodRequestDialog(
    viewModel: NalamViewModel,
    onDismiss: () -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()

    var patientName by remember(userProfile) { mutableStateOf(userProfile?.name ?: "") }
    var bloodGroup by remember(userProfile) { mutableStateOf(userProfile?.bloodGroup?.ifBlank { "O+" } ?: "O+") }
    var unitsStr by remember { mutableStateOf("1") }
    var hospitalName by remember { mutableStateOf("") }
    var hospitalAddress by remember { mutableStateOf("") }
    var requiredDate by remember { mutableStateOf("Today") }
    var requiredTime by remember { mutableStateOf("Immediate") }
    var isEmergency by remember { mutableStateOf(true) }
    var contactNumber by remember(userProfile) { mutableStateOf(userProfile?.phone ?: "") }
    var message by remember { mutableStateOf("Urgent blood requirement") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Request Blood", fontWeight = FontWeight.Bold, color = CrimsonPrimary) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = patientName,
                    onValueChange = { patientName = it },
                    label = { Text("Patient / Requester Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bloodGroup,
                        onValueChange = { bloodGroup = it },
                        label = { Text("Blood Group") },
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = unitsStr,
                        onValueChange = { unitsStr = it },
                        label = { Text("Units") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = hospitalName,
                    onValueChange = { hospitalName = it },
                    label = { Text("Hospital Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = hospitalAddress,
                    onValueChange = { hospitalAddress = it },
                    label = { Text("Hospital Address") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = contactNumber,
                    onValueChange = { contactNumber = it },
                    label = { Text("Contact Phone Number") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isEmergency, onCheckedChange = { isEmergency = it })
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("🚨 Mark as Emergency Request", fontWeight = FontWeight.Bold, color = StatusRed, fontSize = 13.sp)
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it },
                    label = { Text("Message / Additional Info") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val units = unitsStr.toIntOrNull() ?: 1
                    viewModel.createBloodRequest(
                        patientName = patientName,
                        bloodGroup = bloodGroup,
                        units = units,
                        hospitalName = hospitalName.ifBlank { "Local Hospital" },
                        hospitalAddress = hospitalAddress.ifBlank { "Nearby City" },
                        requiredDate = requiredDate,
                        requiredTime = requiredTime,
                        isEmergency = isEmergency,
                        contact = contactNumber,
                        message = message
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonPrimary)
            ) {
                Text("Broadcast Request", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

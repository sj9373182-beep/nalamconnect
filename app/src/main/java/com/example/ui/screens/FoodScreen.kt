package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Timer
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FoodClaim
import com.example.data.FoodListing
import com.example.data.LocationAndSeedHelper
import com.example.ui.components.NalamBottomNavBar
import com.example.ui.components.NalamTopAppBar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.AmberTertiary
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.viewmodel.NalamViewModel
import kotlin.math.cos
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FoodScreen(
    viewModel: NalamViewModel,
    onNavigate: (String) -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val locationName by viewModel.locationName.collectAsState()
    val selectedRadiusKm by viewModel.selectedRadiusKm.collectAsState()

    val foodListings by viewModel.foodListings.collectAsState()
    val foodClaims by viewModel.foodClaims.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    val userLat = userProfile?.latitude ?: 9.9252
    val userLng = userProfile?.longitude ?: 78.1198
    val currentUserUid = userProfile?.uid ?: ""

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabTitles = listOf("🍱 Nearby Surplus Food", "➕ Post Availability", "👤 Org Hub", "📦 My Claims")

    var isMapView by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedFoodType by remember { mutableStateOf("All") } // "All", "Veg", "Non-Veg"
    var selectedOrgType by remember { mutableStateOf("All") } // "All", "NGO / Charity", "Restaurant / Hotel", "Wedding / Event", "Community"

    var selectedFoodToClaim by remember { mutableStateOf<FoodListing?>(null) }
    var selectedFoodDetails by remember { mutableStateOf<FoodListing?>(null) }
    var foodToEdit by remember { mutableStateOf<FoodListing?>(null) }
    var foodToDelete by remember { mutableStateOf<FoodListing?>(null) }

    val unreadNotifications = notifications.count { !it.isRead }
    val currentTime = System.currentTimeMillis()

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
                currentScreen = "FOOD",
                onNavigate = onNavigate
            )
        },
        floatingActionButton = {
            if (selectedTabIndex == 0 || selectedTabIndex == 2) {
                FloatingActionButton(
                    onClick = { selectedTabIndex = 1 },
                    containerColor = AmberTertiary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("share_food_fab")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Post Surplus Availability")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Post Availability", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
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
            // Header Location & GPS Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            Icons.Default.LocationOn,
                            contentDescription = "GPS Location",
                            tint = AmberTertiary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Column {
                            Text(
                                text = "🍱 Surplus Food Distributions",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "📍 Live GPS: $locationName",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { viewModel.refreshGpsLocation() },
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.testTag("update_location_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("GPS Refresh", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Tab Navigation Bar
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
                        selectedContentColor = AmberTertiary,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            when (selectedTabIndex) {
                0 -> {
                    // TAB 0: NEARBY SURPLUS FOOD LISTINGS & MAP
                    val activeWithinRadiusListings = foodListings.filter { listing ->
                        val dist = LocationAndSeedHelper.calculateDistanceKm(userLat, userLng, listing.latitude, listing.longitude)
                        val isWithinRadius = dist <= selectedRadiusKm
                        val isNotExpired = currentTime <= listing.safePickupTimeMillis && listing.status != "Expired"
                        val isAvailable = listing.remainingQuantity > 0 && listing.status == "Available"
                        isWithinRadius && isNotExpired && isAvailable
                    }

                    val totalAvailableMeals = activeWithinRadiusListings.sumOf { it.remainingQuantity }
                    val activeOrgCount = activeWithinRadiusListings.map { it.organizationName.ifBlank { it.ownerName } }.distinct().size
                    val expiringSoonCount = activeWithinRadiusListings.count {
                        (it.safePickupTimeMillis - currentTime) in 1..7200000 // Expiring within 2 hours
                    }

                    Column(modifier = Modifier.fillMaxSize()) {
                        // Real-Time Inventory Summary Header Card
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = AmberTertiary.copy(alpha = 0.12f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Inventory, contentDescription = null, tint = AmberTertiary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("$totalAvailableMeals", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = AmberTertiary)
                                    }
                                    Text("Available Meals", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Business, contentDescription = null, tint = AmberTertiary, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("$activeOrgCount", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = AmberTertiary)
                                    }
                                    Text("Active Hubs", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Timer, contentDescription = null, tint = StatusRed, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("$expiringSoonCount", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = StatusRed)
                                    }
                                    Text("Expiring < 2h", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }

                        // Search & View Toggle Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                label = { Text("🔎 Search meals, NGOs, hotels, cities...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("search_food_input"),
                                shape = RoundedCornerShape(12.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            IconButton(
                                onClick = { isMapView = !isMapView },
                                modifier = Modifier
                                    .background(AmberTertiary.copy(alpha = 0.18f), RoundedCornerShape(12.dp))
                                    .testTag("toggle_map_view_button")
                            ) {
                                Icon(
                                    imageVector = if (isMapView) Icons.Default.List else Icons.Default.Map,
                                    contentDescription = if (isMapView) "List View" else "Map View",
                                    tint = AmberTertiary
                                )
                            }
                        }

                        // Filter Chips Row 1: Radius & Food Type
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            item {
                                Text("Radius:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            items(listOf(5, 10, 25, 50)) { radius ->
                                FilterChip(
                                    selected = selectedRadiusKm == radius,
                                    onClick = { viewModel.setRadiusKm(radius) },
                                    label = { Text("$radius km") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AmberTertiary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                            item {
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Dietary:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            items(listOf("All", "Veg", "Non-Veg")) { type ->
                                FilterChip(
                                    selected = selectedFoodType == type,
                                    onClick = { selectedFoodType = type },
                                    label = { Text(type) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AmberTertiary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        // Filter Chips Row 2: Organization Type
                        LazyRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            item {
                                Text("Org Type:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            items(listOf("All", "NGO / Charity", "Restaurant / Hotel", "Wedding / Event", "Community")) { org ->
                                FilterChip(
                                    selected = selectedOrgType == org,
                                    onClick = { selectedOrgType = org },
                                    label = { Text(org) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = AmberTertiary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        // Filter food listings based on search, radius, type, and org
                        val filteredListings = foodListings.filter { listing ->
                            val dist = LocationAndSeedHelper.calculateDistanceKm(userLat, userLng, listing.latitude, listing.longitude)
                            val isWithinRadius = dist <= selectedRadiusKm
                            val orgDisplayName = listing.organizationName.ifBlank { listing.ownerName }
                            val matchesSearch = searchQuery.isBlank() ||
                                    listing.foodName.contains(searchQuery, ignoreCase = true) ||
                                    orgDisplayName.contains(searchQuery, ignoreCase = true) ||
                                    listing.description.contains(searchQuery, ignoreCase = true) ||
                                    listing.locationName.contains(searchQuery, ignoreCase = true)
                            val matchesType = when (selectedFoodType) {
                                "Veg" -> listing.isVeg
                                "Non-Veg" -> !listing.isVeg
                                else -> true
                            }
                            val matchesOrg = when (selectedOrgType) {
                                "All" -> true
                                else -> listing.organizationType.contains(selectedOrgType, ignoreCase = true) ||
                                        (selectedOrgType == "NGO / Charity" && listing.organizationType.contains("NGO", ignoreCase = true)) ||
                                        (selectedOrgType == "Restaurant / Hotel" && listing.organizationType.contains("Restaurant", ignoreCase = true)) ||
                                        (selectedOrgType == "Wedding / Event" && listing.organizationType.contains("Event", ignoreCase = true)) ||
                                        (selectedOrgType == "Community" && listing.organizationType.contains("Community", ignoreCase = true))
                            }
                            val isNotExpired = currentTime <= listing.safePickupTimeMillis && listing.status != "Expired"
                            val isAvailable = listing.remainingQuantity > 0 && listing.status == "Available"
                            isWithinRadius && matchesSearch && matchesType && matchesOrg && isNotExpired && isAvailable
                        }.sortedBy { LocationAndSeedHelper.calculateDistanceKm(userLat, userLng, it.latitude, it.longitude) }

                        if (isMapView) {
                            // MAP VIEW OF SURPLUS FOOD DISTRIBUTIONS
                            FoodMapView(
                                userLat = userLat,
                                userLng = userLng,
                                listings = filteredListings,
                                onSelectFood = { selectedFoodDetails = it },
                                onClaimFood = { selectedFoodToClaim = it }
                            )
                        } else {
                            // LIST VIEW OF SURPLUS FOOD DISTRIBUTIONS
                            if (filteredListings.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(24.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Fastfood,
                                            contentDescription = null,
                                            tint = AmberTertiary,
                                            modifier = Modifier.size(56.dp)
                                        )
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text(
                                            text = "🍱 No surplus food distributions found nearby ($selectedRadiusKm km)",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Try increasing your radius or post surplus availability as an organization or donor!",
                                            fontSize = 12.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(
                                                onClick = { viewModel.setRadiusKm(25) },
                                                colors = ButtonDefaults.buttonColors(containerColor = AmberTertiary)
                                            ) {
                                                Text("Expand to 25 km")
                                            }
                                            Button(
                                                onClick = { viewModel.setRadiusKm(50) },
                                                colors = ButtonDefaults.buttonColors(containerColor = AmberTertiary)
                                            ) {
                                                Text("Expand to 50 km")
                                            }
                                        }
                                    }
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(horizontal = 16.dp, vertical = 4.dp)
                                ) {
                                    items(filteredListings) { food ->
                                        val dist = LocationAndSeedHelper.calculateDistanceKm(userLat, userLng, food.latitude, food.longitude)
                                        FoodCard(
                                            food = food,
                                            distanceKm = dist,
                                            isOwner = food.ownerUid == currentUserUid,
                                            onViewDetails = { selectedFoodDetails = food },
                                            onClaimClick = { selectedFoodToClaim = food }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // TAB 1: POST FOOD AVAILABILITY (ORGANIZATION & DONOR FORM)
                    UploadFoodScreen(
                        viewModel = viewModel,
                        onPublished = { selectedTabIndex = 0 }
                    )
                }

                2 -> {
                    // TAB 2: MY FOOD (ORGANIZATION DASHBOARD & REAL-TIME INVENTORY MANAGEMENT)
                    MyFoodOwnerScreen(
                        viewModel = viewModel,
                        currentUserUid = currentUserUid,
                        foodListings = foodListings,
                        foodClaims = foodClaims,
                        onEdit = { foodToEdit = it },
                        onDelete = { foodToDelete = it }
                    )
                }

                3 -> {
                    // TAB 3: MY CLAIMS (CLAIMANT DASHBOARD & GPS PICKUP)
                    MyClaimsScreen(
                        viewModel = viewModel,
                        currentUserUid = currentUserUid,
                        foodClaims = foodClaims,
                        foodListings = foodListings
                    )
                }
            }
        }
    }

    // Interactive Dialogs
    if (selectedFoodToClaim != null) {
        ClaimFoodDialog(
            food = selectedFoodToClaim!!,
            viewModel = viewModel,
            onDismiss = { selectedFoodToClaim = null }
        )
    }

    if (selectedFoodDetails != null) {
        FoodDetailsDialog(
            food = selectedFoodDetails!!,
            userLat = userLat,
            userLng = userLng,
            onClaimClick = {
                val f = selectedFoodDetails!!
                selectedFoodDetails = null
                selectedFoodToClaim = f
            },
            onDismiss = { selectedFoodDetails = null }
        )
    }

    if (foodToEdit != null) {
        EditFoodDialog(
            food = foodToEdit!!,
            viewModel = viewModel,
            onDismiss = { foodToEdit = null }
        )
    }

    if (foodToDelete != null) {
        AlertDialog(
            onDismissRequest = { foodToDelete = null },
            title = { Text("Delete Distribution Listing?", fontWeight = FontWeight.Bold, color = StatusRed) },
            text = { Text("Are you sure you want to delete '${foodToDelete?.foodName}'? This action will remove it from the live distribution map.") },
            confirmButton = {
                Button(
                    onClick = {
                        foodToDelete?.let { viewModel.deleteOwnFoodListing(it.id) }
                        foodToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusRed)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { foodToDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun FoodCard(
    food: FoodListing,
    distanceKm: Double,
    isOwner: Boolean,
    onViewDetails: () -> Unit,
    onClaimClick: () -> Unit
) {
    val currentTime = System.currentTimeMillis()
    val isExpired = currentTime > food.safePickupTimeMillis
    val isFullyClaimed = food.remainingQuantity <= 0
    val orgDisplayName = food.organizationName.ifBlank { food.ownerName }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .clickable { onViewDetails() }
            .testTag("food_card_${food.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Organization Tag & Status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = AmberTertiary.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Business, contentDescription = null, tint = AmberTertiary, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = food.organizationType.ifBlank { "Community / NGO" },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = AmberTertiary
                        )
                    }
                }

                StatusBadge(
                    status = when {
                        isExpired -> "Expired"
                        isFullyClaimed -> "Fully Claimed"
                        else -> "Available"
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Food Name & Org Name
            Text(
                text = food.foodName,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = "Host / Org: $orgDisplayName",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Real-time Inventory Progress Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = if (food.isVeg) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (food.isVeg) "🟢 VEG" else "🔴 NON-VEG",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (food.isVeg) StatusGreen else StatusRed,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Text(
                    text = "📦 Real-Time Stock: ${food.remainingQuantity} / ${food.totalQuantity} Left",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    color = AmberTertiary
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Stock Bar Gauge
            val progressFraction = (food.remainingQuantity.toFloat() / food.totalQuantity.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = { progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = if (progressFraction > 0.3f) AmberTertiary else StatusRed,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Location & Safe Pickup Window
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = AmberTertiary, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "%.1f km away • %s".format(distanceKm, food.locationName),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                Icon(Icons.Default.Schedule, contentDescription = null, tint = AmberTertiary, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Safe Pickup: ${food.safePickupTimeFormatted}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AmberTertiary
                )
            }

            if (food.description.isNotBlank()) {
                Text(
                    text = "\"${food.description}\"",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onViewDetails,
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("View Details", fontSize = 12.sp)
                }

                if (!isExpired && !isFullyClaimed && !isOwner) {
                    Button(
                        onClick = onClaimClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp)
                            .testTag("claim_food_button_${food.id}"),
                        colors = ButtonDefaults.buttonColors(containerColor = AmberTertiary),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Claim Portion", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                } else if (isOwner) {
                    Surface(
                        color = AmberTertiary.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Text("Your Hub Listing", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AmberTertiary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FoodMapView(
    userLat: Double,
    userLng: Double,
    listings: List<FoodListing>,
    onSelectFood: (FoodListing) -> Unit,
    onClaimFood: (FoodListing) -> Unit
) {
    var selectedMarkerFood by remember { mutableStateOf<FoodListing?>(listings.firstOrNull()) }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E242B))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val centerX = size.width / 2
                    val centerY = size.height / 2
                    val radiusStep = size.width.coerceAtMost(size.height) / 8

                    // Radar grid circles
                    for (i in 1..3) {
                        drawCircle(
                            color = Color.Gray.copy(alpha = 0.2f),
                            radius = radiusStep * i * 1.2f,
                            center = Offset(centerX, centerY)
                        )
                    }

                    // User GPS Center Dot
                    drawCircle(
                        color = Color(0xFF2196F3),
                        radius = 12f,
                        center = Offset(centerX, centerY)
                    )

                    // Food distribution markers
                    listings.forEachIndexed { index, food ->
                        val angle = (index * (360.0 / listings.size.coerceAtLeast(1))) * (Math.PI / 180.0)
                        val distKm = LocationAndSeedHelper.calculateDistanceKm(userLat, userLng, food.latitude, food.longitude)
                        val distPixels = (distKm * 20.0).coerceIn(40.0, (radiusStep * 3.5).toDouble()).toFloat()

                        val markerX = centerX + (distPixels * cos(angle)).toFloat()
                        val markerY = centerY + (distPixels * sin(angle)).toFloat()

                        val markerColor = if (food.isVeg) StatusGreen else StatusRed
                        drawCircle(
                            color = markerColor,
                            radius = if (selectedMarkerFood?.id == food.id) 22f else 16f,
                            center = Offset(markerX, markerY)
                        )
                    }
                }

                // Map Overlay Banner
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .background(Color.Black.copy(alpha = 0.75f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "📍 Live Distribution Radar (${listings.size} hubs)",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Distribution Hub selector chips at bottom of canvas
                if (listings.isNotEmpty()) {
                    LazyRow(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(listings) { food ->
                            val orgDisplayName = food.organizationName.ifBlank { food.ownerName }
                            Surface(
                                color = if (selectedMarkerFood?.id == food.id) AmberTertiary else Color.Black.copy(alpha = 0.8f),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.clickable { selectedMarkerFood = food }
                            ) {
                                Text(
                                    text = "🍱 $orgDisplayName (${food.remainingQuantity} Left)",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Selected marker action detail card
        selectedMarkerFood?.let { food ->
            val dist = LocationAndSeedHelper.calculateDistanceKm(userLat, userLng, food.latitude, food.longitude)
            val orgDisplayName = food.organizationName.ifBlank { food.ownerName }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(food.foodName, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("🏢 $orgDisplayName • %.1f km away".format(dist), fontSize = 12.sp, color = AmberTertiary, fontWeight = FontWeight.SemiBold)
                        }

                        Surface(
                            color = AmberTertiary.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "📦 ${food.remainingQuantity} Left",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = AmberTertiary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onSelectFood(food) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Details", fontSize = 11.sp)
                        }

                        Button(
                            onClick = {
                                val uri = Uri.parse("google.navigation:q=${food.latitude},${food.longitude}")
                                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                                    setPackage("com.google.android.apps.maps")
                                }
                                context.startActivity(intent)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Navigation, contentDescription = null, modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Navigate", fontSize = 11.sp)
                        }

                        Button(
                            onClick = { onClaimFood(food) },
                            colors = ButtonDefaults.buttonColors(containerColor = AmberTertiary),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Claim", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun UploadFoodScreen(
    viewModel: NalamViewModel,
    onPublished: () -> Unit = {}
) {
    var organizationName by remember { mutableStateOf("Madurai Community Food Bank") }
    var organizationType by remember { mutableStateOf("NGO / Charity") }
    var foodName by remember { mutableStateOf("Fresh Sambar Rice & Poriyal Meals") }
    var quantityStr by remember { mutableStateOf("25") }
    var isVeg by remember { mutableStateOf(true) }
    var preparedTime by remember { mutableStateOf("12:30 PM Today") }
    var safeHoursStr by remember { mutableStateOf("4") }
    var description by remember { mutableStateOf("Freshly prepared surplus meals in sealed, hygienic thermal boxes. Ready for immediate distribution.") }

    var isSubmitting by remember { mutableStateOf(false) }

    val orgTypeOptions = listOf("NGO / Charity", "Restaurant / Hotel", "Wedding / Event", "Community / Individual", "Bakery / Outlet")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Add, contentDescription = null, tint = AmberTertiary, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Post Surplus Food Availability", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AmberTertiary)
        }
        Text(
            text = "Organizations, caterers, hotels, wedding halls, and individual donors can post surplus food distributions to reach people in real-time.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Food Safety Guidelines Banner
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = AmberTertiary.copy(alpha = 0.1f))
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Shield, contentDescription = null, tint = AmberTertiary, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Ensure all posted surplus food is fresh, hygienically packaged, and stored safely within the declared pickup window.",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Organization & Host Info", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AmberTertiary)
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = organizationName,
                    onValueChange = { organizationName = it },
                    label = { Text("Organization / Host Name") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upload_org_name_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text("Organization Type:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    items(orgTypeOptions) { type ->
                        FilterChip(
                            selected = organizationType == type,
                            onClick = { organizationType = type },
                            label = { Text(type, fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AmberTertiary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text("Surplus Food Details", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AmberTertiary)
                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = foodName,
                    onValueChange = { foodName = it },
                    label = { Text("Food Item Name (e.g. Veg Meals, Rice & Curry, Chapatis)") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upload_food_name_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = quantityStr,
                        onValueChange = { quantityStr = it },
                        label = { Text("Total Servings / Meals") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("upload_food_qty_input"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = safeHoursStr,
                        onValueChange = { safeHoursStr = it },
                        label = { Text("Safe Pickup Window (Hrs)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("upload_food_safe_hrs_input"),
                        singleLine = true
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Checkbox(
                        checked = isVeg,
                        onCheckedChange = { isVeg = it },
                        modifier = Modifier.testTag("upload_food_veg_checkbox")
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isVeg) "🟢 Vegetarian Food" else "🔴 Non-Vegetarian Food",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = if (isVeg) StatusGreen else StatusRed
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = preparedTime,
                    onValueChange = { preparedTime = it },
                    label = { Text("Prepared Time") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Packaging & Container / Pickup Instructions") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(18.dp))

                Button(
                    onClick = {
                        if (foodName.isNotBlank()) {
                            isSubmitting = true
                            viewModel.uploadFood(
                                foodName = foodName,
                                quantity = quantityStr.toIntOrNull() ?: 15,
                                isVeg = isVeg,
                                preparedTime = preparedTime,
                                safeHoursRemaining = safeHoursStr.toIntOrNull() ?: 4,
                                description = description,
                                organizationName = organizationName,
                                organizationType = organizationType
                            )
                            isSubmitting = false
                            onPublished()
                        }
                    },
                    enabled = foodName.isNotBlank() && !isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("publish_food_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = AmberTertiary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(if (isSubmitting) "Posting..." else "➕ Post Food Availability", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
fun MyFoodOwnerScreen(
    viewModel: NalamViewModel,
    currentUserUid: String,
    foodListings: List<FoodListing>,
    foodClaims: List<FoodClaim>,
    onEdit: (FoodListing) -> Unit,
    onDelete: (FoodListing) -> Unit
) {
    val myFoodListings = foodListings.filter { it.ownerUid == currentUserUid }
    val myIncomingClaims = foodClaims.filter { claim ->
        myFoodListings.any { listing -> listing.id == claim.listingId }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            Text("🏢 Organization Food Hub", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AmberTertiary)
            Text("Manage your posted surplus distributions, adjust live inventory counts, and accept claim requests.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Section 1: Incoming Claims for Owner
        if (myIncomingClaims.isNotEmpty()) {
            item {
                Text("📩 Incoming Claim Requests (${myIncomingClaims.size})", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Spacer(modifier = Modifier.height(6.dp))
            }

            items(myIncomingClaims) { claim ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(claim.foodName, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            StatusBadge(status = claim.status)
                        }
                        Text("Claimer: ${claim.claimerName} • ${claim.quantityClaimed} meals", fontSize = 12.sp)
                        if (claim.pickupNotes.isNotBlank()) {
                            Text("Note: \"${claim.pickupNotes}\"", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        if (claim.status == "Pending") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { viewModel.acceptFoodClaim(claim) },
                                    colors = ButtonDefaults.buttonColors(containerColor = StatusGreen),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Accept Claim", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.rejectFoodClaim(claim) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Decline", fontSize = 12.sp, color = StatusRed)
                                }
                            }
                        } else if (claim.status == "Accepted") {
                            Text("✅ Claim Accepted! Claimer can call & navigate for pickup.", fontSize = 11.sp, color = StatusGreen, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Section 2: Owner Listings & Live Stock Control
        item {
            Text("🍱 Posted Distributions & Live Stock Control (${myFoodListings.size})", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Spacer(modifier = Modifier.height(6.dp))
        }

        if (myFoodListings.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("You haven't posted any surplus food distributions yet.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            items(myFoodListings) { food ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(food.foodName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            StatusBadge(status = food.status)
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Live Stock: ${food.remainingQuantity} / ${food.totalQuantity} Meals", fontSize = 13.sp, color = AmberTertiary, fontWeight = FontWeight.ExtraBold)
                        Text("Safe Pickup: ${food.safePickupTimeFormatted}", fontSize = 11.sp)

                        Spacer(modifier = Modifier.height(8.dp))

                        // Real-Time Inventory Control Buttons
                        Text("Quick Inventory Adjustment:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val newRem = (food.remainingQuantity - 5).coerceAtLeast(0)
                                    val newStatus = if (newRem <= 0) "Fully Claimed" else "Available"
                                    viewModel.updateFoodListing(food.copy(remainingQuantity = newRem, status = newStatus))
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("-5", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = {
                                    val newRem = (food.remainingQuantity - 1).coerceAtLeast(0)
                                    val newStatus = if (newRem <= 0) "Fully Claimed" else "Available"
                                    viewModel.updateFoodListing(food.copy(remainingQuantity = newRem, status = newStatus))
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("-1", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = {
                                    val newRem = food.remainingQuantity + 1
                                    viewModel.updateFoodListing(food.copy(remainingQuantity = newRem, status = "Available"))
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("+1", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            OutlinedButton(
                                onClick = {
                                    val newRem = food.remainingQuantity + 5
                                    viewModel.updateFoodListing(food.copy(remainingQuantity = newRem, status = "Available"))
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("+5", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(onClick = { onEdit(food) }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = AmberTertiary)
                            }
                            IconButton(onClick = { onDelete(food) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = StatusRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MyClaimsScreen(
    viewModel: NalamViewModel,
    currentUserUid: String,
    foodClaims: List<FoodClaim>,
    foodListings: List<FoodListing>
) {
    val myClaims = foodClaims.filter { it.claimerUid == currentUserUid }
    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        item {
            Text("📦 My Food Claims", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = AmberTertiary)
            Text("Track food claims you requested from surplus food distributions.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(12.dp))
        }

        if (myClaims.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("You haven't claimed any food yet.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            items(myClaims) { claim ->
                val listing = foodListings.find { it.id == claim.listingId }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🍱 ${claim.foodName}", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            StatusBadge(status = claim.status)
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Requested Quantity: ${claim.quantityClaimed} meals", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)

                        if (listing != null) {
                            val orgDisplayName = listing.organizationName.ifBlank { listing.ownerName }
                            Text("Host / Org: $orgDisplayName • ${listing.locationName}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }

                        // Unlock donor contact & GPS navigation upon claim acceptance
                        if (claim.status == "Accepted") {
                            Spacer(modifier = Modifier.height(10.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                colors = CardDefaults.cardColors(containerColor = StatusGreen.copy(alpha = 0.1f))
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("✅ Claim Accepted! Contact Organization for Pickup:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = StatusGreen)
                                    if (listing != null && listing.phone.isNotBlank()) {
                                        Text("📞 Phone: ${listing.phone}", fontSize = 12.sp)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (listing != null && listing.phone.isNotBlank()) {
                                    Button(
                                        onClick = {
                                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${listing.phone}"))
                                            context.startActivity(intent)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = AmberTertiary),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Call Host", fontSize = 11.sp)
                                    }
                                }

                                if (listing != null) {
                                    Button(
                                        onClick = {
                                            val uri = Uri.parse("google.navigation:q=${listing.latitude},${listing.longitude}")
                                            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                                                setPackage("com.google.android.apps.maps")
                                            }
                                            context.startActivity(intent)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Default.Navigation, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Navigate", fontSize = 11.sp)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Button(
                                onClick = { viewModel.markFoodClaimCollected(claim) },
                                colors = ButtonDefaults.buttonColors(containerColor = StatusGreen),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Mark as Collected", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            }
                        } else if (claim.status == "Pending") {
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedButton(
                                onClick = { viewModel.cancelFoodClaim(claim) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Cancel Claim Request", fontSize = 12.sp, color = StatusRed)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FoodDetailsDialog(
    food: FoodListing,
    userLat: Double,
    userLng: Double,
    onClaimClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val dist = LocationAndSeedHelper.calculateDistanceKm(userLat, userLng, food.latitude, food.longitude)
    val orgDisplayName = food.organizationName.ifBlank { food.ownerName }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(food.foodName, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("🏢 $orgDisplayName (${food.organizationType.ifBlank { "Community" }})", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Surface(
                    color = if (food.isVeg) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = if (food.isVeg) "🟢 Vegetarian" else "🔴 Non-Vegetarian",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (food.isVeg) StatusGreen else StatusRed,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text("🍱 Real-Time Stock: ${food.remainingQuantity} / ${food.totalQuantity} Meals Available", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = AmberTertiary)
                Text("📍 Location: %.1f km away (%s)".format(dist, food.locationName), fontSize = 12.sp)
                Text("⏰ Prepared Time: ${food.preparedTime}", fontSize = 12.sp)
                Text("⏳ Safe Pickup Window: ${food.safePickupTimeFormatted}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AmberTertiary)

                Spacer(modifier = Modifier.height(10.dp))

                if (food.description.isNotBlank()) {
                    Text("Packaging & Pickup Instructions:", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Text(food.description, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                Spacer(modifier = Modifier.height(12.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Info, contentDescription = null, tint = AmberTertiary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Direct phone number and GPS route will be unlocked immediately upon claim acceptance by the organization.",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (food.remainingQuantity > 0 && food.status == "Available") {
                Button(
                    onClick = onClaimClick,
                    colors = ButtonDefaults.buttonColors(containerColor = AmberTertiary)
                ) {
                    Text("Claim Portion", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun ClaimFoodDialog(
    food: FoodListing,
    viewModel: NalamViewModel,
    onDismiss: () -> Unit
) {
    var quantityStr by remember { mutableStateOf("2") }
    var pickupNotes by remember { mutableStateOf("I will arrive in 20 minutes to pick up.") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    val orgDisplayName = food.organizationName.ifBlank { food.ownerName }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Claim Surplus Food", fontWeight = FontWeight.Bold, color = AmberTertiary) },
        text = {
            Column {
                Text("Meal: ${food.foodName}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("Host: $orgDisplayName", fontSize = 12.sp)
                Text("Available Real-Time Stock: ${food.remainingQuantity} Meals", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = AmberTertiary)

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = quantityStr,
                    onValueChange = {
                        quantityStr = it
                        errorMsg = null
                    },
                    label = { Text("Number of Meals to Claim") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("claim_quantity_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = pickupNotes,
                    onValueChange = { pickupNotes = it },
                    label = { Text("Pickup Note / Arrival Time") },
                    modifier = Modifier.fillMaxWidth()
                )

                errorMsg?.let {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(it, color = StatusRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val requested = quantityStr.toIntOrNull() ?: 0
                    if (requested <= 0) {
                        errorMsg = "Please enter a valid meal quantity."
                    } else if (requested > food.remainingQuantity) {
                        errorMsg = "Cannot claim more than ${food.remainingQuantity} available meals."
                    } else {
                        viewModel.claimFood(food, requested, pickupNotes)
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = AmberTertiary),
                modifier = Modifier.testTag("confirm_claim_button")
            ) {
                Text("Confirm Claim", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun EditFoodDialog(
    food: FoodListing,
    viewModel: NalamViewModel,
    onDismiss: () -> Unit
) {
    var organizationName by remember { mutableStateOf(food.organizationName.ifBlank { food.ownerName }) }
    var foodName by remember { mutableStateOf(food.foodName) }
    var remainingStr by remember { mutableStateOf(food.remainingQuantity.toString()) }
    var description by remember { mutableStateOf(food.description) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Distribution Listing", fontWeight = FontWeight.Bold, color = AmberTertiary) },
        text = {
            Column {
                OutlinedTextField(
                    value = organizationName,
                    onValueChange = { organizationName = it },
                    label = { Text("Organization / Host Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = foodName,
                    onValueChange = { foodName = it },
                    label = { Text("Food Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = remainingStr,
                    onValueChange = { remainingStr = it },
                    label = { Text("Remaining Stock / Meals") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Packaging & Instructions") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val rem = remainingStr.toIntOrNull() ?: food.remainingQuantity
                    val newStatus = if (rem <= 0) "Fully Claimed" else "Available"
                    viewModel.updateFoodListing(
                        food.copy(
                            organizationName = organizationName,
                            foodName = foodName,
                            remainingQuantity = rem,
                            description = description,
                            status = newStatus
                        )
                    )
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = AmberTertiary)
            ) {
                Text("Save Changes", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

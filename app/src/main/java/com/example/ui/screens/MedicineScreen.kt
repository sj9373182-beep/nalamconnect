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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocationAndSeedHelper
import com.example.data.Medicine
import com.example.data.Pharmacy
import com.example.ui.components.CallAndNavigateButtons
import com.example.ui.components.NalamBottomNavBar
import com.example.ui.components.NalamTopAppBar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.EmeraldSecondary
import com.example.viewmodel.NalamViewModel

@Composable
fun MedicineScreen(
    viewModel: NalamViewModel,
    onNavigate: (String) -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val locationName by viewModel.locationName.collectAsState()
    val selectedRadiusKm by viewModel.selectedRadiusKm.collectAsState()

    val pharmacies by viewModel.pharmacies.collectAsState()
    val medicines by viewModel.medicines.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    val userLat = userProfile?.latitude ?: 9.9252
    val userLng = userProfile?.longitude ?: 78.1198

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabTitles = listOf("Search Medicine", "Nearby Pharmacies", "Register Pharmacy")

    var searchQuery by remember { mutableStateOf("") }
    var showRegisterPharmacyDialog by remember { mutableStateOf(false) }
    var selectedMedicineToOrder by remember { mutableStateOf<Medicine?>(null) }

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
                currentScreen = "MEDICINE",
                onNavigate = onNavigate
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showRegisterPharmacyDialog = true },
                containerColor = EmeraldSecondary,
                contentColor = Color.White,
                modifier = Modifier.testTag("register_pharmacy_fab")
            ) {
                Row(modifier = Modifier.padding(horizontal = 12.dp)) {
                    Icon(Icons.Default.Add, contentDescription = "Add Pharmacy")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Register Pharmacy", fontWeight = FontWeight.Bold)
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
                        selectedContentColor = EmeraldSecondary,
                        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            when (selectedTabIndex) {
                0 -> {
                    // TAB 1: SEARCH MEDICINE
                    Column(modifier = Modifier.fillMaxSize()) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search medicine (e.g. Paracetamol, Dolo 650, Amoxicillin)...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .testTag("medicine_search_input"),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )

                        val filteredMeds = medicines.filter { med ->
                            val matchSearch = searchQuery.isBlank() || med.medicineName.contains(searchQuery, ignoreCase = true)
                            val dist = LocationAndSeedHelper.calculateDistanceKm(userLat, userLng, med.latitude, med.longitude)
                            matchSearch && dist <= selectedRadiusKm
                        }.sortedBy { LocationAndSeedHelper.calculateDistanceKm(userLat, userLng, it.latitude, it.longitude) }

                        if (filteredMeds.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("💊 No matching medicines in stock nearby ($selectedRadiusKm km radius)", fontSize = 14.sp)
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp)
                            ) {
                                items(filteredMeds) { med ->
                                    val dist = LocationAndSeedHelper.calculateDistanceKm(userLat, userLng, med.latitude, med.longitude)
                                    val pharmacy = pharmacies.find { it.id == med.pharmacyId }
                                    val isOpenNow = if (pharmacy != null) viewModel.isPharmacyOpenNow(pharmacy.openTime, pharmacy.closeTime) else true

                                    MedicineCard(
                                        medicine = med,
                                        distanceKm = dist,
                                        isOpenNow = isOpenNow,
                                        onRequestClick = { selectedMedicineToOrder = med }
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // TAB 2: NEARBY PHARMACIES
                    val filteredPharmacies = pharmacies.filter { pharm ->
                        val dist = LocationAndSeedHelper.calculateDistanceKm(userLat, userLng, pharm.latitude, pharm.longitude)
                        dist <= selectedRadiusKm
                    }.sortedBy { LocationAndSeedHelper.calculateDistanceKm(userLat, userLng, it.latitude, it.longitude) }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        items(filteredPharmacies) { pharm ->
                            val dist = LocationAndSeedHelper.calculateDistanceKm(userLat, userLng, pharm.latitude, pharm.longitude)
                            val isOpenNow = viewModel.isPharmacyOpenNow(pharm.openTime, pharm.closeTime)
                            PharmacyCard(pharmacy = pharm, distanceKm = dist, isOpenNow = isOpenNow)
                        }
                    }
                }

                2 -> {
                    // TAB 3: REGISTER PHARMACY FORM
                    RegisterPharmacyScreen(viewModel = viewModel)
                }
            }
        }
    }

    if (showRegisterPharmacyDialog) {
        RegisterPharmacyDialog(viewModel = viewModel, onDismiss = { showRegisterPharmacyDialog = false })
    }

    if (selectedMedicineToOrder != null) {
        OrderMedicineDialog(
            medicine = selectedMedicineToOrder!!,
            viewModel = viewModel,
            onDismiss = { selectedMedicineToOrder = null }
        )
    }
}

@Composable
fun MedicineCard(
    medicine: Medicine,
    distanceKm: Double,
    isOpenNow: Boolean,
    onRequestClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "💊 ${medicine.medicineName}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "₹${medicine.price}",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp,
                    color = EmeraldSecondary
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🏥 ${medicine.pharmacyName}", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.width(6.dp))
                StatusBadge(status = if (isOpenNow) "Open Now" else "Closed Now")
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.LocationOn, contentDescription = null, tint = EmeraldSecondary, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = "$distanceKm km away • Stock: ${medicine.stockQuantity} units",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (medicine.isPrescriptionRequired) {
                Surface(
                    color = Color(0xFFFFF8E1),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.padding(top = 6.dp)
                ) {
                    Text(
                        text = "⚠️ Prescription Required - Follow medical guidance",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF57F17),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onRequestClick,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Request Medicine", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            CallAndNavigateButtons(
                phone = medicine.phone,
                lat = medicine.latitude,
                lng = medicine.longitude,
                destinationName = medicine.pharmacyName
            )
        }
    }
}

@Composable
fun PharmacyCard(
    pharmacy: Pharmacy,
    distanceKm: Double,
    isOpenNow: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🏥 ${pharmacy.pharmacyName}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                StatusBadge(status = if (isOpenNow) "Open Now" else "Closed Now")
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text("Owner: ${pharmacy.ownerName} • Rating ⭐ ${pharmacy.rating}", fontSize = 12.sp)
            Text("📍 $distanceKm km away • ${pharmacy.address}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("⏰ Hours: ${pharmacy.openTime} - ${pharmacy.closeTime}", fontSize = 12.sp, color = EmeraldSecondary)

            CallAndNavigateButtons(
                phone = pharmacy.phone,
                lat = pharmacy.latitude,
                lng = pharmacy.longitude,
                destinationName = pharmacy.pharmacyName
            )
        }
    }
}

@Composable
fun RegisterPharmacyScreen(
    viewModel: NalamViewModel
) {
    var pharmacyName by remember { mutableStateOf("") }
    var ownerName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("+91 452 255 6677") }
    var address by remember { mutableStateOf("Bypass Road, Madurai, Tamil Nadu") }
    var openTime by remember { mutableStateOf("08:00") }
    var closeTime by remember { mutableStateOf("22:00") }
    var licenseNumber by remember { mutableStateOf("TN-MDU-2024-9988") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text("Pharmacy Registration", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = EmeraldSecondary)
        Text("Register your pharmacy to list active medicine inventory for nearby patients.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                OutlinedTextField(
                    value = pharmacyName,
                    onValueChange = { pharmacyName = it },
                    label = { Text("Pharmacy Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = ownerName,
                    onValueChange = { ownerName = it },
                    label = { Text("Owner / Manager Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Pharmacy Phone Number") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("Pharmacy Address") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = openTime,
                        onValueChange = { openTime = it },
                        label = { Text("Opening Time (HH:mm)") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = closeTime,
                        onValueChange = { closeTime = it },
                        label = { Text("Closing Time (HH:mm)") },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = licenseNumber,
                    onValueChange = { licenseNumber = it },
                    label = { Text("Drug License / Registration No.") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        viewModel.registerPharmacy(pharmacyName, ownerName, phone, address, openTime, closeTime, licenseNumber)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Submit Registration", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun RegisterPharmacyDialog(
    viewModel: NalamViewModel,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Register Pharmacy", fontWeight = FontWeight.Bold, color = EmeraldSecondary) },
        text = { RegisterPharmacyScreen(viewModel = viewModel) },
        confirmButton = {
            Button(onClick = onDismiss, colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary)) {
                Text("Close")
            }
        }
    )
}

@Composable
fun OrderMedicineDialog(
    medicine: Medicine,
    viewModel: NalamViewModel,
    onDismiss: () -> Unit
) {
    var quantityStr by remember { mutableStateOf("1") }
    var notes by remember { mutableStateOf("Please keep order ready for pickup") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Request Medicine", fontWeight = FontWeight.Bold, color = EmeraldSecondary) },
        text = {
            Column {
                Text("Medicine: ${medicine.medicineName}", fontWeight = FontWeight.Bold)
                Text("Pharmacy: ${medicine.pharmacyName}")
                Text("Price: ₹${medicine.price} / unit")

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = quantityStr,
                    onValueChange = { quantityStr = it },
                    label = { Text("Quantity") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Order Notes") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.requestMedicine(medicine, quantityStr.toIntOrNull() ?: 1, notes)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary)
            ) {
                Text("Send Request", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

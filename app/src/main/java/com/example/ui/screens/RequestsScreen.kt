package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.NalamBottomNavBar
import com.example.ui.components.NalamTopAppBar
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CrimsonPrimary
import com.example.viewmodel.NalamViewModel

@Composable
fun RequestsScreen(
    viewModel: NalamViewModel,
    onNavigate: (String) -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val locationName by viewModel.locationName.collectAsState()

    val bloodRequests by viewModel.bloodRequests.collectAsState()
    val medicineRequests by viewModel.medicineRequests.collectAsState()
    val foodClaims by viewModel.foodClaims.collectAsState()
    val notifications by viewModel.notifications.collectAsState()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val tabTitles = listOf("Blood Requests", "Medicine Orders", "Food Claims")

    Scaffold(
        topBar = {
            NalamTopAppBar(
                locationName = locationName,
                unreadNotificationCount = notifications.count { !it.isRead },
                isAdmin = userProfile?.role == "admin",
                onNotificationClick = { onNavigate("NOTIFICATIONS") },
                onAdminClick = { onNavigate("ADMIN") }
            )
        },
        bottomBar = {
            NalamBottomNavBar(currentScreen = "REQUESTS", onNavigate = onNavigate)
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
                        selectedContentColor = CrimsonPrimary
                    )
                }
            }

            when (selectedTabIndex) {
                0 -> {
                    if (bloodRequests.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No blood requests found", fontSize = 14.sp)
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                            items(bloodRequests) { req ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text("🩸 ${req.bloodGroup} Blood Request - ${req.patientName}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("Hospital: ${req.hospitalName}", fontSize = 13.sp)
                                        StatusBadge(status = req.status)
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (medicineRequests.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No medicine orders found", fontSize = 14.sp)
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                            items(medicineRequests) { medReq ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text("💊 ${medReq.medicineName}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("Pharmacy: ${medReq.pharmacyName}", fontSize = 13.sp)
                                        Text("Quantity: ${medReq.quantity}", fontSize = 12.sp)
                                        StatusBadge(status = medReq.status)
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    if (foodClaims.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No food claims found", fontSize = 14.sp)
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                            items(foodClaims) { claim ->
                                Card(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                                    shape = RoundedCornerShape(14.dp)
                                ) {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Text("🍱 ${claim.foodName}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        Text("Claimer: ${claim.claimerName}", fontSize = 13.sp)
                                        Text("Quantity: ${claim.quantityClaimed}", fontSize = 12.sp)
                                        StatusBadge(status = claim.status)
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

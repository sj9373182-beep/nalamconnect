package com.example.ui.components

import android.content.Intent
import android.net.Uri
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.LocalPharmacy
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BloodListing
import com.example.data.FoodListing
import com.example.data.LocationAndSeedHelper
import com.example.data.Pharmacy
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.EmeraldSecondary
import com.example.ui.theme.StatusGreen
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusYellow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NalamTopAppBar(
    locationName: String,
    unreadNotificationCount: Int,
    isAdmin: Boolean,
    onNotificationClick: () -> Unit,
    onAdminClick: () -> Unit
) {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = CrimsonPrimary,
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "❤️",
                            fontSize = 18.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "NalamConnect",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Location",
                            tint = CrimsonPrimary,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = locationName,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        },
        actions = {
            if (isAdmin) {
                IconButton(
                    onClick = onAdminClick,
                    modifier = Modifier.testTag("admin_dashboard_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = "Admin Dashboard",
                        tint = CrimsonPrimary
                    )
                }
            }
            IconButton(
                onClick = onNotificationClick,
                modifier = Modifier.testTag("notification_bell_button")
            ) {
                BadgedBox(
                    badge = {
                        if (unreadNotificationCount > 0) {
                            Badge { Text(unreadNotificationCount.toString()) }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Notifications"
                    )
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
fun NalamBottomNavBar(
    currentScreen: String,
    onNavigate: (String) -> Unit
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        NavigationBarItem(
            selected = currentScreen == "HOME",
            onClick = { onNavigate("HOME") },
            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
            label = { Text("Home", fontSize = 11.sp) },
            modifier = Modifier.testTag("nav_home")
        )
        NavigationBarItem(
            selected = currentScreen == "BLOOD",
            onClick = { onNavigate("BLOOD") },
            icon = { Icon(Icons.Default.LocalHospital, contentDescription = "Blood") },
            label = { Text("Blood", fontSize = 11.sp) },
            modifier = Modifier.testTag("nav_blood")
        )
        NavigationBarItem(
            selected = currentScreen == "MEDICINE",
            onClick = { onNavigate("MEDICINE") },
            icon = { Icon(Icons.Default.LocalPharmacy, contentDescription = "Medicine") },
            label = { Text("Medicine", fontSize = 11.sp) },
            modifier = Modifier.testTag("nav_medicine")
        )
        NavigationBarItem(
            selected = currentScreen == "FOOD",
            onClick = { onNavigate("FOOD") },
            icon = { Icon(Icons.Default.Fastfood, contentDescription = "Food") },
            label = { Text("Food", fontSize = 11.sp) },
            modifier = Modifier.testTag("nav_food")
        )
        NavigationBarItem(
            selected = currentScreen == "PROFILE",
            onClick = { onNavigate("PROFILE") },
            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
            label = { Text("Profile", fontSize = 11.sp) },
            modifier = Modifier.testTag("nav_profile")
        )
    }
}

@Composable
fun RadiusFilterRow(
    selectedRadiusKm: Int,
    onRadiusSelected: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Radius:",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        listOf(5, 10, 25, 50).forEach { radius ->
            val isSelected = selectedRadiusKm == radius
            FilterChip(
                selected = isSelected,
                onClick = { onRadiusSelected(radius) },
                label = { Text("${radius} km", fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = CrimsonPrimary,
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.testTag("radius_chip_$radius")
            )
        }
    }
}

@Composable
fun StatusBadge(status: String) {
    val (bgColor, textColor, label) = when (status.lowercase()) {
        "available", "verified", "open now" -> Triple(
            Color(0xFFE8F5E9),
            StatusGreen,
            "🟢 $status"
        )
        "recently donated", "pending", "closed now" -> Triple(
            Color(0xFFFFF8E1),
            StatusYellow,
            "🟡 $status"
        )
        "unavailable", "out of stock", "expired", "rejected" -> Triple(
            Color(0xFFFFEBEE),
            StatusRed,
            "🔴 $status"
        )
        "accepted" -> Triple(
            Color(0xFFE3F2FD),
            Color(0xFF1976D2),
            "🔵 Accepted"
        )
        "completed" -> Triple(
            Color(0xFFF5F5F5),
            Color(0xFF616161),
            "⚫ Completed"
        )
        else -> Triple(
            MaterialTheme.colorScheme.surfaceVariant,
            MaterialTheme.colorScheme.onSurfaceVariant,
            status
        )
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.padding(2.dp)
    ) {
        Text(
            text = label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun CallAndNavigateButtons(
    phone: String,
    lat: Double,
    lng: Double,
    destinationName: String
) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(
            onClick = {
                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
                context.startActivity(intent)
            },
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = CrimsonPrimary)
        ) {
            Icon(Icons.Default.Call, contentDescription = "Call", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Call", fontSize = 12.sp)
        }

        Button(
            onClick = {
                val gmmIntentUri = Uri.parse("google.navigation:q=$lat,$lng($destinationName)")
                val mapIntent = Intent(Intent.ACTION_VIEW, gmmIntentUri)
                mapIntent.setPackage("com.google.android.apps.maps")
                if (mapIntent.resolveActivity(context.packageManager) != null) {
                    context.startActivity(mapIntent)
                } else {
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$lat,$lng"))
                    context.startActivity(browserIntent)
                }
            },
            modifier = Modifier.weight(1f),
            colors = ButtonDefaults.buttonColors(containerColor = EmeraldSecondary)
        ) {
            Icon(Icons.Default.Directions, contentDescription = "Navigate", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Navigate", fontSize = 12.sp)
        }
    }
}

@Composable
fun InteractiveMapView(
    userLat: Double,
    userLng: Double,
    selectedRadiusKm: Int,
    bloodListings: List<BloodListing>,
    pharmacies: List<Pharmacy>,
    foodListings: List<FoodListing>,
    modifier: Modifier = Modifier
) {
    var selectedMarkerInfo by remember { mutableStateOf<String?>(null) }
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseRadius by infiniteTransition.animateFloat(
        initialValue = 15f,
        targetValue = 30f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(240.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFE8ECEF))
            ) {
                val center = Offset(size.width / 2f, size.height / 2f)

                // Grid background representing map tiles
                val step = 40f
                var x = 0f
                while (x < size.width) {
                    drawLine(Color(0xFFD0D7DE), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                    x += step
                }
                var y = 0f
                while (y < size.height) {
                    drawLine(Color(0xFFD0D7DE), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                    y += step
                }

                // Radius Circle
                val radiusPx = (selectedRadiusKm * 3.5f).coerceIn(40f, size.width / 2.2f)
                drawCircle(
                    color = CrimsonPrimary.copy(alpha = 0.12f),
                    radius = radiusPx,
                    center = center
                )
                drawCircle(
                    color = CrimsonPrimary.copy(alpha = 0.4f),
                    radius = radiusPx,
                    center = center,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
                )

                // User Pulsing Pin
                drawCircle(
                    color = CrimsonPrimary.copy(alpha = 0.3f),
                    radius = pulseRadius,
                    center = center
                )
                drawCircle(
                    color = Color.White,
                    radius = 9f,
                    center = center
                )
                drawCircle(
                    color = CrimsonPrimary,
                    radius = 6f,
                    center = center
                )

                // Plot Nearby Blood Donors
                bloodListings.take(6).forEachIndexed { i, b ->
                    val dist = LocationAndSeedHelper.calculateDistanceKm(userLat, userLng, b.latitude, b.longitude)
                    if (dist <= selectedRadiusKm) {
                        val angle = (i * 60.0) * (Math.PI / 180.0)
                        val offsetDist = (dist / selectedRadiusKm) * (radiusPx - 15)
                        val px = center.x + (offsetDist * cos(angle)).toFloat()
                        val py = center.y + (offsetDist * sin(angle)).toFloat()
                        drawCircle(Color(0xFFD32F2F), 8f, Offset(px, py))
                    }
                }

                // Plot Nearby Pharmacies
                pharmacies.take(6).forEachIndexed { i, p ->
                    val dist = LocationAndSeedHelper.calculateDistanceKm(userLat, userLng, p.latitude, p.longitude)
                    if (dist <= selectedRadiusKm) {
                        val angle = ((i * 60.0) + 30) * (Math.PI / 180.0)
                        val offsetDist = (dist / selectedRadiusKm) * (radiusPx - 15)
                        val px = center.x + (offsetDist * cos(angle)).toFloat()
                        val py = center.y + (offsetDist * sin(angle)).toFloat()
                        drawCircle(EmeraldSecondary, 8f, Offset(px, py))
                    }
                }

                // Plot Nearby Food
                foodListings.take(6).forEachIndexed { i, f ->
                    val dist = LocationAndSeedHelper.calculateDistanceKm(userLat, userLng, f.latitude, f.longitude)
                    if (dist <= selectedRadiusKm) {
                        val angle = ((i * 60.0) + 45) * (Math.PI / 180.0)
                        val offsetDist = (dist / selectedRadiusKm) * (radiusPx - 15)
                        val px = center.x + (offsetDist * cos(angle)).toFloat()
                        val py = center.y + (offsetDist * sin(angle)).toFloat()
                        drawCircle(Color(0xFFE65100), 8f, Offset(px, py))
                    }
                }
            }

            // Map Overlay Badges
            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(CrimsonPrimary))
                Spacer(modifier = Modifier.width(4.dp))
                Text("You", fontSize = 10.sp, fontWeight = FontWeight.Bold)

                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFD32F2F)))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Blood", fontSize = 10.sp)

                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(EmeraldSecondary))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Pharmacy", fontSize = 10.sp)

                Spacer(modifier = Modifier.width(8.dp))
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFE65100)))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Food", fontSize = 10.sp)
            }

            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp),
                shape = RoundedCornerShape(12.dp),
                color = CrimsonPrimary,
                shadowElevation = 2.dp
            ) {
                Text(
                    text = "Live GPS Active ($selectedRadiusKm km)",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

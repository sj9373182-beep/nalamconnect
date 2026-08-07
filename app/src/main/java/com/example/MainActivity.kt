package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.BloodScreen
import com.example.ui.screens.FoodScreen
import com.example.ui.screens.GpsPermissionScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MedicineScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileCompleteScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RequestsScreen
import com.example.ui.screens.SignupScreen
import com.example.ui.screens.UploadsScreen
import com.example.ui.theme.CrimsonPrimary
import com.example.ui.theme.NalamConnectTheme
import com.example.viewmodel.AuthState
import com.example.viewmodel.NalamViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NalamConnectTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NalamMainApp()
                }
            }
        }
    }
}

@Composable
fun NalamMainApp(viewModel: NalamViewModel = viewModel()) {
    val authState by viewModel.authState.collectAsState()
    var currentScreen by remember { mutableStateOf("HOME") }
    var authMode by remember { mutableStateOf("LOGIN") } // LOGIN vs SIGNUP

    when (authState) {
        AuthState.INITIALIZING -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = CrimsonPrimary)
            }
        }

        AuthState.UNAUTHENTICATED -> {
            if (authMode == "LOGIN") {
                LoginScreen(
                    viewModel = viewModel,
                    onNavigateToSignup = { authMode = "SIGNUP" }
                )
            } else {
                SignupScreen(
                    viewModel = viewModel,
                    onNavigateToLogin = { authMode = "LOGIN" }
                )
            }
        }

        AuthState.PROFILE_INCOMPLETE -> {
            ProfileCompleteScreen(viewModel = viewModel)
        }

        AuthState.GPS_PERMISSION_NEEDED -> {
            GpsPermissionScreen(viewModel = viewModel)
        }

        AuthState.AUTHENTICATED -> {
            when (currentScreen) {
                "HOME" -> HomeScreen(viewModel = viewModel, onNavigate = { currentScreen = it })
                "BLOOD" -> BloodScreen(viewModel = viewModel, onNavigate = { currentScreen = it })
                "MEDICINE" -> MedicineScreen(viewModel = viewModel, onNavigate = { currentScreen = it })
                "FOOD" -> FoodScreen(viewModel = viewModel, onNavigate = { currentScreen = it })
                "REQUESTS" -> RequestsScreen(viewModel = viewModel, onNavigate = { currentScreen = it })
                "UPLOADS" -> UploadsScreen(viewModel = viewModel, onNavigate = { currentScreen = it })
                "NOTIFICATIONS" -> NotificationsScreen(viewModel = viewModel, onNavigate = { currentScreen = it })
                "ADMIN" -> AdminScreen(viewModel = viewModel, onNavigate = { currentScreen = it })
                "PROFILE" -> ProfileScreen(viewModel = viewModel, onNavigate = { currentScreen = it })
                else -> HomeScreen(viewModel = viewModel, onNavigate = { currentScreen = it })
            }
        }
    }
}


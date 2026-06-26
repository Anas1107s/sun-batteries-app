package com.anas.sunbatteries

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.anas.sunbatteries.data.local.LocalDatabaseHelper
import com.anas.sunbatteries.ui.auth.AuthScreen
import com.anas.sunbatteries.ui.auth.AuthState
import com.anas.sunbatteries.ui.auth.AuthViewModel
import com.anas.sunbatteries.ui.auth.AuthViewModelFactory
import com.anas.sunbatteries.ui.home.HomeScreen
import com.anas.sunbatteries.ui.home.HomeViewModel
import com.anas.sunbatteries.ui.home.HomeViewModelFactory
import com.anas.sunbatteries.ui.theme.AppTheme
import com.anas.sunbatteries.ui.theme.SunBatteriesTheme
import com.anas.sunbatteries.ui.theme.ThemePreference

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Load saved theme preference before first frame
        ThemePreference.load(this)
        enableEdgeToEdge()
        setContent {
            // ThemePreference.current is backed by mutableStateOf —
            // the whole tree recomposes instantly when theme changes
            SunBatteriesTheme(appTheme = ThemePreference.current) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val context = LocalContext.current
                    val dbHelper = LocalDatabaseHelper(context)
                    val authViewModel: AuthViewModel = viewModel(
                        factory = AuthViewModelFactory(dbHelper)
                    )
                    val homeViewModel: HomeViewModel = viewModel(
                        factory = HomeViewModelFactory(dbHelper)
                    )
                    val authState by authViewModel.authState.collectAsState()

                    when (val state = authState) {
                        is AuthState.Success -> {
                            HomeScreen(
                                authViewModel  = authViewModel,
                                homeViewModel  = homeViewModel,
                                userDisplayName = state.user.displayName,
                                userEmail       = state.user.email,
                                userUid         = state.user.uid,
                                modifier        = Modifier.fillMaxSize()
                            )
                        }
                        is AuthState.Guest -> {
                            HomeScreen(
                                authViewModel  = authViewModel,
                                homeViewModel  = homeViewModel,
                                userDisplayName = "Guest User",
                                userEmail       = "guest@sunbatteries.com",
                                userUid         = "guest_uid",
                                modifier        = Modifier.fillMaxSize()
                            )
                        }
                        else -> {
                            AuthScreen(
                                viewModel = authViewModel,
                                modifier  = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }
}
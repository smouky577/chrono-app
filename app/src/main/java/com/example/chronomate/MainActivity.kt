package com.example.chronomate

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.chronomate.model.Screen
import com.example.chronomate.ui.components.AppTopBar
import com.example.chronomate.ui.components.connectionColor
import com.example.chronomate.ui.screens.DashboardScreen
import com.example.chronomate.ui.screens.HistoryScreen
import com.example.chronomate.ui.screens.HomeScreen
import com.example.chronomate.ui.screens.SettingsScreen
import com.example.chronomate.ui.screens.ExportScreen
import com.example.chronomate.ui.theme.ChronoMateTheme
import com.example.chronomate.viewmodel.ChronoViewModel
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Load and apply language before super.onCreate and setContent
        val prefs = getSharedPreferences("chrono_prefs", Context.MODE_PRIVATE)
        val lang = prefs.getString("language", "en") ?: "en"
        
        // Handle potential legacy codes and convert to proper language tag
        val languageTag = when(lang) {
            "zh-rTW" -> "zh-TW"
            "zh-rCN" -> "zh-CN"
            else -> lang.replace("-r", "-")
        }
        
        val locale = Locale.forLanguageTag(languageTag)
        Locale.setDefault(locale)
        
        val config = resources.configuration
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        resources.updateConfiguration(config, resources.displayMetrics)

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = LocalContext.current
            val viewModel: ChronoViewModel = viewModel(factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    @Suppress("UNCHECKED_CAST")
                    return ChronoViewModel(context) as T
                }
            })
            val data by viewModel.uiState.collectAsStateWithLifecycle()

            ChronoMateTheme(darkTheme = data.isDarkMode) {
                val permissionLauncher = rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
                ) { results ->
                    val allGranted = results.values.all { it }
                    if (!allGranted) {
                        Toast.makeText(context, context.getString(R.string.permissions_required_msg), Toast.LENGTH_LONG).show()
                    }
                }

                // A recreated activity (language switch, rotation) gets a new window without the flag.
                LaunchedEffect(data.keepScreenOn) {
                    viewModel.applyKeepScreenOn(context, data.keepScreenOn)
                }

                // Status bar icons must follow the in-app theme, not the system one.
                SideEffect {
                    WindowCompat.getInsetsController(window, window.decorView)
                        .isAppearanceLightStatusBars = !data.isDarkMode
                }

                LaunchedEffect(Unit) {
                    val requiredPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        arrayOf(
                            Manifest.permission.NEARBY_WIFI_DEVICES,
                            Manifest.permission.ACCESS_WIFI_STATE,
                            Manifest.permission.CHANGE_WIFI_STATE,
                            Manifest.permission.CHANGE_NETWORK_STATE
                        )
                    } else {
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                            Manifest.permission.ACCESS_WIFI_STATE,
                            Manifest.permission.CHANGE_WIFI_STATE,
                            Manifest.permission.CHANGE_NETWORK_STATE
                        )
                    }
                    
                    val allGranted = requiredPermissions.all {
                        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
                    }

                    if (!allGranted) {
                        permissionLauncher.launch(requiredPermissions)
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ChronoApp(viewModel)
                }
            }
        }
    }
}

private const val HOME_ROUTE = "home"

@Composable
fun ChronoApp(viewModel: ChronoViewModel) {
    val data by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var currentRoute by rememberSaveable { mutableStateOf(HOME_ROUTE) }

    val screens = listOf(
        Screen.Dashboard,
        Screen.History,
        Screen.Export,
        Screen.Settings
    )
    // null = the main page
    val currentScreen = screens.find { it.route == currentRoute }
    val goHome = { currentRoute = HOME_ROUTE }

    // Back leads to the main page; only from there it leaves the app.
    BackHandler(enabled = currentScreen != null) { goHome() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column(modifier = Modifier.statusBarsPadding().padding(horizontal = 16.dp)) {
                AppTopBar(
                    bulgarian = data.language == "bg",
                    onToggleLanguage = {
                        viewModel.setLanguage(context, if (data.language == "bg") "en" else "bg")
                    }
                )
                if (currentScreen != null) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = goHome, modifier = Modifier.offset(x = (-12).dp)) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.history_back)
                            )
                        }
                        Text(
                            text = stringResource(currentScreen.titleResId),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f).offset(x = (-8).dp)
                        )
                        // Only a status here; the connect button is on the main page.
                        if (currentScreen == Screen.Dashboard) {
                            Text(
                                text = stringResource(data.connectionState.labelResId),
                                style = MaterialTheme.typography.labelMedium,
                                color = connectionColor(data.connectionState)
                            )
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues).fillMaxSize()) {
            when (currentScreen) {
                null -> HomeScreen(
                    data = data,
                    screens = screens,
                    onConnect = { viewModel.connectToChronoWifi(context) },
                    onOpen = { currentRoute = it.route }
                )
                Screen.Dashboard -> DashboardScreen(data)
                Screen.History -> HistoryScreen(data, viewModel)
                Screen.Export -> ExportScreen(data, viewModel)
                Screen.Settings -> SettingsScreen(data, viewModel)
            }
        }
    }
}

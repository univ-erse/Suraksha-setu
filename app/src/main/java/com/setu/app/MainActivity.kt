package com.setu.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.setu.app.service.EmergencyManager
import com.setu.app.ui.screens.AlertActiveScreen
import com.setu.app.ui.screens.CircleScreen
import com.setu.app.ui.screens.HomeScreen
import com.setu.app.ui.screens.OnboardingScreen
import com.setu.app.ui.screens.SettingsScreen
import com.setu.app.ui.screens.VolunteerScreen
import com.setu.app.ui.theme.SetuTheme
import com.setu.app.util.Permissions
import com.setu.app.viewmodel.SetuViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: SetuViewModel by viewModels()

    private val permissionsLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* Result reflected by recompose via Permissions.hasAllCritical */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val openVolunteer = intent?.getBooleanExtra(EXTRA_OPEN_VOLUNTEER, false) == true

        setContent {
            SetuTheme {
                Box(
                    Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    SetuApp(
                        viewModel = viewModel,
                        startOnVolunteer = openVolunteer,
                        onAskPermissions = { permissionsLauncher.launch(Permissions.onboardingPermissions()) },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }

    companion object {
        const val EXTRA_OPEN_VOLUNTEER = "extra_open_volunteer"
    }
}

private sealed class Tab(val route: String, val title: String) {
    data object Home : Tab("home", "Home")
    data object Circle : Tab("circle", "Circle")
    data object Volunteer : Tab("volunteer", "Volunteer")
    data object Settings : Tab("settings", "Settings")
}

private val TABS = listOf(Tab.Home, Tab.Circle, Tab.Volunteer, Tab.Settings)

@Composable
private fun SetuApp(
    viewModel: SetuViewModel,
    startOnVolunteer: Boolean,
    onAskPermissions: () -> Unit,
) {
    val onboarded by viewModel.onboarded.collectAsStateWithLifecycle()
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val isVolunteer by viewModel.isVolunteer.collectAsStateWithLifecycle()
    val protection by viewModel.protectionEnabled.collectAsStateWithLifecycle()
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val emergency by viewModel.emergencyState.collectAsStateWithLifecycle()
    val recentAlerts by viewModel.recentAlerts.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(startOnVolunteer, onboarded) {
        if (onboarded && startOnVolunteer) {
            navController.navigate(Tab.Volunteer.route) { launchSingleTop = true }
        }
    }

    if (!onboarded) {
        OnboardingScreen(
            onContinue = { name, vol ->
                viewModel.completeOnboarding(name, vol)
                onAskPermissions()
            },
        )
        return
    }

    val showAlert = emergency.phase != EmergencyManager.Phase.Idle
    if (showAlert) {
        AlertActiveScreen(
            state = emergency,
            onCancel = { viewModel.cancelSos() },
            onAcknowledge = { viewModel.acknowledgeSos() },
        )
        return
    }

    Scaffold(
        bottomBar = {
            BottomBar(navController)
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Tab.Home.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            composable(Tab.Home.route) {
                HomeScreen(
                    userName = userName,
                    contactCount = contacts.size,
                    protectionEnabled = protection,
                    onProtectionToggle = { value ->
                        if (value && !Permissions.hasAllCritical(context)) {
                            onAskPermissions()
                            return@HomeScreen
                        }
                        viewModel.setProtectionEnabled(value)
                    },
                    onSosLongPress = { viewModel.raiseSos() },
                    onAddContacts = {
                        navController.navigate(Tab.Circle.route) { launchSingleTop = true }
                    },
                )
            }
            composable(Tab.Circle.route) {
                CircleScreen(
                    contacts = contacts,
                    onAdd = { n, p, r -> viewModel.addContact(n, p, r) },
                    onDelete = { viewModel.deleteContact(it) },
                )
            }
            composable(Tab.Volunteer.route) {
                VolunteerScreen(
                    isVolunteer = isVolunteer,
                    onToggleVolunteer = { viewModel.setVolunteerMode(it) },
                    nearbyAlerts = recentAlerts,
                )
            }
            composable(Tab.Settings.route) {
                SettingsScreen(
                    userName = userName,
                    isVolunteer = isVolunteer,
                    locationGranted = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED,
                    micGranted = ContextCompat.checkSelfPermission(
                        context, Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED,
                    notifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                        ContextCompat.checkSelfPermission(
                            context, Manifest.permission.POST_NOTIFICATIONS
                        ) == PackageManager.PERMISSION_GRANTED
                    else true,
                    onRequestPermissions = onAskPermissions,
                )
            }
        }
    }
}

@Composable
private fun BottomBar(navController: androidx.navigation.NavHostController) {
    val backStack by navController.currentBackStackEntryAsState()
    val current = backStack?.destination

    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        TABS.forEach { tab ->
            val selected = current?.hierarchy?.any { it.route == tab.route } == true
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navController.navigate(tab.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Icon(
                        imageVector = when (tab) {
                            Tab.Home -> Icons.Outlined.Shield
                            Tab.Circle -> Icons.Outlined.Group
                            Tab.Volunteer -> Icons.Outlined.Verified
                            Tab.Settings -> Icons.Outlined.Settings
                        },
                        contentDescription = tab.title,
                    )
                },
                label = { Text(tab.title) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}

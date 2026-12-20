package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.auth.signOut
import com.example.data.ClearARRepository
import com.example.firebase.configureAppCheck
import com.example.ui.components.ClearARMonogram
import com.example.ui.components.LiquidGlassBackdrop
import com.example.ui.screens.AnalystScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.WorkspaceScreen
import com.example.ui.theme.ChampagneSoft
import com.example.ui.theme.ClearARTheme
import com.example.ui.theme.EmeraldDeep
import com.example.ui.theme.LocalClearARColors
import com.example.viewmodel.ClearARViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

private const val ROUTE_LEDGER = "ledger"
private const val ROUTE_STUDIO = "studio"
private const val ROUTE_ANALYST = "analyst"
private const val ROUTE_SETTINGS = "settings"

private data class ClearARDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val selectedIcon: ImageVector
)

private val DESTINATIONS = listOf(
    ClearARDestination(ROUTE_LEDGER, "Ledger", Icons.Outlined.Dashboard, Icons.Filled.Dashboard),
    ClearARDestination(ROUTE_STUDIO, "Studio", Icons.AutoMirrored.Outlined.Send, Icons.AutoMirrored.Filled.Send),
    ClearARDestination(ROUTE_ANALYST, "Analyst", Icons.Outlined.AutoAwesome, Icons.Filled.AutoAwesome),
    ClearARDestination(ROUTE_SETTINGS, "Settings", Icons.Outlined.Settings, Icons.Filled.Settings)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or Firebase operations.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            ClearARAppRoot()
        }
    }
}

@Composable
private fun ClearARAppRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    if (currentUser == null) {
        ClearARTheme(darkTheme = true) {
            AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
        }
    } else {
        val uid = currentUser!!.uid
        key(uid) {
            AuthenticatedClearARShell(uid = uid)
        }
    }
}

@Composable
private fun AuthenticatedClearARShell(uid: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val viewModel: ClearARViewModel = viewModel(
        key = uid,
        factory = viewModelFactory {
            initializer {
                ClearARViewModel(
                    uid = uid,
                    repository = ClearARRepository(context.applicationContext)
                )
            }
        }
    )

    val darkTheme by viewModel.darkTheme.collectAsStateWithLifecycle()
    val glassIntensity by viewModel.glassIntensity.collectAsStateWithLifecycle()
    val enriched by viewModel.enrichedInvoices.collectAsStateWithLifecycle()

    ClearARTheme(darkTheme = darkTheme, glassIntensity = glassIntensity) {
        val palette = LocalClearARColors.current
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: ROUTE_LEDGER
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(Unit) {
            viewModel.toastMessages.collect { msg ->
                snackbarHostState.showSnackbar(msg)
            }
        }

        val navigateTo: (String) -> Unit = { route ->
            if (currentRoute != route) {
                navController.navigate(route) {
                    popUpTo(ROUTE_LEDGER) { saveState = true }
                    launchSingleTop = true
                    restoreState = true
                }
            }
        }

        LiquidGlassBackdrop {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 700.dp

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (!useRail) {
                            NavigationBar(
                                containerColor = if (palette.isDark) Color(0xE0090D0C) else Color(0xEBFFFFFF),
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets.navigationBars
                            ) {
                                DESTINATIONS.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTo(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.icon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = { Text(dest.label, style = MaterialTheme.typography.labelMedium) },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = ChampagneSoft,
                                            selectedTextColor = if (palette.isDark) ChampagneSoft else EmeraldDeep,
                                            indicatorColor = EmeraldDeep,
                                            unselectedIconColor = palette.mutedText,
                                            unselectedTextColor = palette.mutedText
                                        ),
                                        modifier = Modifier.testTag("nav_${dest.route}")
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (useRail) {
                            NavigationRail(
                                containerColor = if (palette.isDark) Color(0xCC090D0C) else Color(0xE6FFFFFF),
                                header = {
                                    ClearARMonogram(size = 36.dp)
                                },
                                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                            ) {
                                DESTINATIONS.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateTo(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.icon,
                                                contentDescription = dest.label
                                            )
                                        },
                                        label = { Text(dest.label) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = ChampagneSoft,
                                            selectedTextColor = if (palette.isDark) ChampagneSoft else EmeraldDeep,
                                            indicatorColor = EmeraldDeep,
                                            unselectedIconColor = palette.mutedText,
                                            unselectedTextColor = palette.mutedText
                                        ),
                                        modifier = Modifier.testTag("nav_${dest.route}")
                                    )
                                }
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = ROUTE_LEDGER,
                            modifier = Modifier.weight(1f).fillMaxSize()
                        ) {
                            composable(ROUTE_LEDGER) {
                                WorkspaceScreen(
                                    viewModel = viewModel,
                                    onEscalateInvoice = { invId ->
                                        viewModel.selectInvoice(invId)
                                        navigateTo(ROUTE_STUDIO)
                                    }
                                )
                            }
                            composable(ROUTE_STUDIO) {
                                StudioScreen(
                                    viewModel = viewModel,
                                    onShowMessage = { msg ->
                                        scope.launch { snackbarHostState.showSnackbar(msg) }
                                    }
                                )
                            }
                            composable(ROUTE_ANALYST) {
                                AnalystScreen(
                                    viewModel = viewModel,
                                    onJumpToInvoiceCode = { code ->
                                        val match = enriched.firstOrNull { it.invoice.invoiceCode == code }
                                        if (match != null) {
                                            viewModel.selectInvoice(match.invoice.id)
                                            navigateTo(ROUTE_STUDIO)
                                        }
                                    }
                                )
                            }
                            composable(ROUTE_SETTINGS) {
                                SettingsScreen(
                                    viewModel = viewModel,
                                    onSignOut = { signOut(credentialManager, scope) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.northfield.bayscope

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.northfield.bayscope.ui.components.ProPaywallBottomSheet
import com.northfield.bayscope.ui.screens.BayAtlasScreen
import com.northfield.bayscope.ui.screens.BayTriageAndProScreen
import com.northfield.bayscope.ui.screens.CommandDeckScreen
import com.northfield.bayscope.ui.screens.GarageLogScreen
import com.northfield.bayscope.ui.theme.BayScopeTheme



enum class CommandDeckDestination(
    val route: String,
    @StringRes val labelRes: Int,
    val icon: ImageVector,
    val tag: String,
) {
    DECK("deck", R.string.nav_deck, Icons.Default.Speed, "nav_deck"),
    ATLAS("atlas", R.string.nav_atlas, Icons.Default.Build, "nav_atlas"),
    LOG("log", R.string.nav_log, Icons.Default.History, "nav_log"),
    TRIAGE("triage", R.string.nav_triage, Icons.Default.AutoAwesome, "nav_triage"),
}

class MainActivity : ComponentActivity() {

    private val viewModel: BayScopeViewModel by viewModels {
        BayScopeViewModelFactory(application as BayScopeApplication)
    }

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val initialRoute = intent?.getStringExtra(EXTRA_DESTINATION)
        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val windowSizeClass = calculateWindowSizeClass(this)

            LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
                viewModel.dispatch(BayScopeAction.RefreshPurchasesOnResume)
            }

            BayScopeTheme(
                themeMode = uiState.preferences.themeMode,
                dynamicColor = uiState.preferences.dynamicColor,
            ) {
                BayScopeCommandDeckApp(
                    state = uiState,
                    onAction = viewModel::dispatch,
                    onBuildBackupJson = viewModel::buildBackupJson,
                    useRail = windowSizeClass.widthSizeClass != WindowWidthSizeClass.Compact,
                    initialRoute = initialRoute,
                )
            }
        }
    }

    companion object {
        const val EXTRA_DESTINATION = "extra_destination"
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun BayScopeCommandDeckApp(
    state: BayScopeUiState,
    onAction: (BayScopeAction) -> Unit,
    onBuildBackupJson: () -> String,
    useRail: Boolean,
    initialRoute: String? = null,
) {
    var activeDestination by rememberSaveable {
        mutableStateOf(
            CommandDeckDestination.entries.firstOrNull { it.route == initialRoute }
                ?: CommandDeckDestination.DECK,
        )
    }
    val snackbarHostState = remember { SnackbarHostState() }
    val activity = LocalActivity.current

    LaunchedEffect(state.bannerMessage) {
        val msg = state.bannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onAction(BayScopeAction.ClearBanner)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize().semantics { testTagsAsResourceId = true },
        topBar = {
            BayScopeTopBar(
                vehicleName = state.activeVehicle?.name ?: stringResource(R.string.default_vehicle_bay),
                isPro = state.entitlement.isPro,
                onOpenPaywall = { onAction(BayScopeAction.OpenPaywall) },
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            if (!useRail) {
                BayScopeBottomBar(activeDestination = activeDestination, onSelect = { activeDestination = it })
            }
        },
    ) { innerPadding ->
        Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (useRail) {
                BayScopeNavRail(activeDestination = activeDestination, onSelect = { activeDestination = it })
            }
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                BayScopeDestinationHost(
                    activeDestination = activeDestination,
                    state = state,
                    onAction = onAction,
                    onBuildBackupJson = onBuildBackupJson,
                    onNavigateToDeck = { activeDestination = CommandDeckDestination.DECK },
                )
            }
        }
    }

    if (state.showPaywall) {
        ProPaywallBottomSheet(
            entitlement = state.entitlement,
            onSelectPlan = { plan ->
                activity?.let { onAction(BayScopeAction.LaunchBillingPurchase(it, plan)) }
            },
            onRestorePurchases = { onAction(BayScopeAction.RestorePurchases) },
            onToggleDebugPreview = { onAction(BayScopeAction.SetDebugProPreview(it)) },
            onDismiss = { onAction(BayScopeAction.DismissPaywall) },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BayScopeTopBar(
    vehicleName: String,
    isPro: Boolean,
    onOpenPaywall: () -> Unit,
) {
    TopAppBar(
        title = {
            Column {
                Text(text = stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge)
                Text(
                    text = vehicleName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        actions = {
            Surface(
                color = if (isPro) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                },
                shape = MaterialTheme.shapes.small,
                onClick = onOpenPaywall,
                modifier = Modifier.padding(end = 12.dp).testTag("top_tier_badge"),
            ) {
                Text(
                    text = stringResource(if (isPro) R.string.tier_badge_pro else R.string.tier_badge_free),
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isPro) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
    )
}

@Composable
private fun BayScopeBottomBar(
    activeDestination: CommandDeckDestination,
    onSelect: (CommandDeckDestination) -> Unit,
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        CommandDeckDestination.entries.forEach { dest ->
            val label = stringResource(dest.labelRes)
            NavigationBarItem(
                selected = activeDestination == dest,
                onClick = { onSelect(dest) },
                icon = { Icon(dest.icon, contentDescription = label) },
                label = { Text(label, softWrap = true) },
                modifier = Modifier.testTag(dest.tag),
            )
        }
    }
}

@Composable
private fun BayScopeNavRail(
    activeDestination: CommandDeckDestination,
    onSelect: (CommandDeckDestination) -> Unit,
) {
    NavigationRail(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 12.dp),
        ) {
            CommandDeckDestination.entries.forEach { dest ->
                val label = stringResource(dest.labelRes)
                NavigationRailItem(
                    selected = activeDestination == dest,
                    onClick = { onSelect(dest) },
                    icon = { Icon(dest.icon, contentDescription = label) },
                    label = { Text(label) },
                    modifier = Modifier.testTag(dest.tag),
                )
            }
        }
    }
}

@Composable
private fun BayScopeDestinationHost(
    activeDestination: CommandDeckDestination,
    state: BayScopeUiState,
    onAction: (BayScopeAction) -> Unit,
    onBuildBackupJson: () -> String,
    onNavigateToDeck: () -> Unit,
) {
    when (activeDestination) {
        CommandDeckDestination.DECK -> CommandDeckScreen(state = state, onAction = onAction)
        CommandDeckDestination.ATLAS -> BayAtlasScreen(
            state = state,
            onAction = onAction,
            onJumpToDtc = { code ->
                onAction(BayScopeAction.SelectPresetDtc(code))
                onNavigateToDeck()
            },
        )
        CommandDeckDestination.LOG -> GarageLogScreen(
            state = state,
            onAction = onAction,
            onBuildBackupJson = onBuildBackupJson,
        )
        CommandDeckDestination.TRIAGE -> BayTriageAndProScreen(state = state, onAction = onAction)
    }
}

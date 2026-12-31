package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.ChampionCatalog
import com.example.ui.components.MetaSyncSettingsSheet
import com.example.ui.screens.BuildForgeScreen
import com.example.ui.screens.ChampionDetailScreen
import com.example.ui.screens.ChampionsScreen
import com.example.ui.screens.DraftLabScreen
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RiftAtlasTheme
import com.example.viewmodel.RiftAtlasViewModel

private const val ROUTE_CHAMPIONS = "champions"
private const val ROUTE_BUILDS = "builds"
private const val ROUTE_DRAFT = "draft"
private const val ROUTE_CHAMPION_DETAIL = "champion_detail/{championId}"

private data class TopLevelDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topLevelDestinations = listOf(
    TopLevelDestination(
        route = ROUTE_CHAMPIONS,
        labelRes = R.string.nav_champions,
        selectedIcon = Icons.Filled.Shield,
        unselectedIcon = Icons.Outlined.Shield,
        testTag = "nav_tab_champions"
    ),
    TopLevelDestination(
        route = ROUTE_BUILDS,
        labelRes = R.string.nav_builds,
        selectedIcon = Icons.Filled.Build,
        unselectedIcon = Icons.Outlined.Build,
        testTag = "nav_tab_builds"
    ),
    TopLevelDestination(
        route = ROUTE_DRAFT,
        labelRes = R.string.nav_draft,
        selectedIcon = Icons.Filled.Groups,
        unselectedIcon = Icons.Outlined.Groups,
        testTag = "nav_tab_draft"
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(ObsidianVoid.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(ObsidianVoid.toArgb())
        )
        setContent {
            RiftAtlasTheme(darkTheme = true) {
                RiftAtlasApp()
            }
        }
    }
}

@Composable
fun RiftAtlasApp(
    viewModel: RiftAtlasViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val snackbarHostState = remember { SnackbarHostState() }
    var showSyncSettingsSheet by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.consumeSnackbar()
        }
    }

    val isTopLevel = currentRoute in setOf(ROUTE_CHAMPIONS, ROUTE_BUILDS, ROUTE_DRAFT)

    val navigateToTopLevel: (String) -> Unit = { targetRoute ->
        navController.navigate(targetRoute) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavigationRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (isTopLevel && !useNavigationRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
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
                if (isTopLevel && useNavigationRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        topLevelDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateToTopLevel(dest.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_CHAMPIONS,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 840.dp)
                    ) {
                        composable(ROUTE_CHAMPIONS) {
                            ChampionsScreen(
                                uiState = uiState,
                                onChampionClick = { champId ->
                                    navController.navigate("champion_detail/$champId")
                                },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onSyncNow = { viewModel.syncLatestMeta(userInitiated = true) },
                                onOpenSyncSettings = { showSyncSettingsSheet = true }
                            )
                        }

                        composable(
                            route = ROUTE_CHAMPION_DETAIL,
                            arguments = listOf(navArgument("championId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val champId = backStackEntry.arguments?.getString("championId")
                            val champion = ChampionCatalog.findById(champId) ?: uiState.champions.first()
                            ChampionDetailScreen(
                                champion = champion,
                                meta = uiState.liveMeta[champion.id],
                                isFavorite = champion.id in uiState.favoriteIds,
                                onBack = { navController.popBackStack() },
                                onToggleFavorite = { viewModel.toggleFavorite(champion.id) },
                                onOpenInBuildForge = {
                                    viewModel.selectBuildChampion(champion.id, loadLiveMeta = true)
                                    navigateToTopLevel(ROUTE_BUILDS)
                                },
                                onJumpToChampion = { targetId ->
                                    navController.navigate("champion_detail/$targetId")
                                }
                            )
                        }

                        composable(ROUTE_BUILDS) {
                            BuildForgeScreen(
                                uiState = uiState,
                                onSelectChampion = { viewModel.selectBuildChampion(it, loadLiveMeta = true) },
                                onSetLevel = viewModel::setBuildChampionLevel,
                                onSelectSlot = viewModel::selectBuildSlot,
                                onEquipItem = viewModel::equipItemInActiveSlot,
                                onClearSlot = viewModel::clearBuildSlot,
                                onLoadLiveMeta = viewModel::loadLatestMetaBuildForCurrentChampion,
                                onLoadVariant = viewModel::loadBuildVariant,
                                onClearAll = viewModel::clearAllBuildSlots,
                                onSaveBuild = viewModel::saveCurrentBuild,
                                onLoadSavedBuild = viewModel::loadSavedBuild,
                                onDeleteSavedBuild = viewModel::deleteSavedBuild,
                                onSyncNow = { viewModel.syncLatestMeta(userInitiated = true) },
                                onOpenSyncSettings = { showSyncSettingsSheet = true }
                            )
                        }

                        composable(ROUTE_DRAFT) {
                            DraftLabScreen(
                                uiState = uiState,
                                onSetPick = viewModel::setDraftPick,
                                onClearPick = viewModel::clearDraftPick,
                                onAddBan = viewModel::addDraftBan,
                                onRemoveBan = viewModel::removeDraftBan,
                                onAutoFillSample = viewModel::autoFillSampleDraft,
                                onResetDraft = viewModel::resetDraft
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSyncSettingsSheet) {
        MetaSyncSettingsSheet(
            metaSync = uiState.metaSync,
            onDismiss = { showSyncSettingsSheet = false },
            onSaveSettings = viewModel::updateMetaSyncSettings
        )
    }
}

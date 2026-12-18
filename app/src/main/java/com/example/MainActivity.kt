package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.ConfirmationNumber
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ArenaDatabase
import com.example.data.ArenaRepository
import com.example.data.MatchEntity
import com.example.ui.ArenaTab
import com.example.ui.ArenaViewModel
import com.example.ui.components.GameRulesSheet
import com.example.ui.components.JoinMatchDialog
import com.example.ui.screens.ArenaHomeScreen
import com.example.ui.screens.MatchDetailScreen
import com.example.ui.screens.MyMatchesScreen
import com.example.ui.screens.ProfileHostScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.ApexArenaTheme
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.VoltLime
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ApexArenaTheme {
                ApexArenaApp()
            }
        }
    }
}

private data class NavItem(
    val tab: ArenaTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
fun ApexArenaApp() {
    val context = LocalContext.current
    val repository = remember(context) {
        val db = ArenaDatabase.getInstance(context)
        ArenaRepository(db)
    }
    val viewModel: ArenaViewModel = viewModel(factory = ArenaViewModel.factory(repository))
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(ArenaTab.ARENA) }
    var matchPendingJoin by remember { mutableStateOf<MatchEntity?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.snackbarMessage) {
        val msg = state.snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val navItems = remember {
        listOf(
            NavItem(
                tab = ArenaTab.ARENA,
                labelRes = R.string.nav_arena,
                selectedIcon = Icons.Filled.SportsEsports,
                unselectedIcon = Icons.Outlined.SportsEsports,
                testTag = "nav_arena"
            ),
            NavItem(
                tab = ArenaTab.MY_MATCHES,
                labelRes = R.string.nav_matches,
                selectedIcon = Icons.Filled.ConfirmationNumber,
                unselectedIcon = Icons.Outlined.ConfirmationNumber,
                testTag = "nav_matches"
            ),
            NavItem(
                tab = ArenaTab.WALLET,
                labelRes = R.string.nav_wallet,
                selectedIcon = Icons.Filled.AccountBalanceWallet,
                unselectedIcon = Icons.Outlined.AccountBalanceWallet,
                testTag = "nav_wallet"
            ),
            NavItem(
                tab = ArenaTab.PROFILE,
                labelRes = R.string.nav_profile,
                selectedIcon = Icons.Filled.Person,
                unselectedIcon = Icons.Outlined.Person,
                testTag = "nav_profile"
            )
        )
    }

    val showToast: (String) -> Unit = { msg ->
        scope.launch { snackbarHostState.showSnackbar(msg) }
    }

    val activeMatch = state.activeMatch
    if (activeMatch != null) {
        val reg = state.registrations.firstOrNull { it.matchId == activeMatch.id }
        val gameRules = state.rules.filter { it.gameId == activeMatch.gameId }
        val results = state.matchResults.filter { it.matchId == activeMatch.id }

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            MatchDetailScreen(
                match = activeMatch,
                registration = reg,
                rules = gameRules,
                results = results,
                onBack = { viewModel.openMatchDetail(null) },
                onJoinClick = { matchPendingJoin = activeMatch },
                onCancelEntry = { viewModel.cancelRegistration(activeMatch.id) },
                onCopiedMessage = showToast,
                modifier = Modifier.padding(innerPadding)
            )
        }
    } else {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                contentWindowInsets = WindowInsets.safeDrawing,
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            navItems.forEach { item ->
                                val selected = currentTab == item.tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = item.tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = stringResource(id = item.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(id = item.labelRes)) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ObsidianBg,
                                        selectedTextColor = VoltLime,
                                        indicatorColor = VoltLime,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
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
                            containerColor = MaterialTheme.colorScheme.surface,
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            navItems.forEach { item ->
                                val selected = currentTab == item.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { currentTab = item.tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                            contentDescription = stringResource(id = item.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(id = item.labelRes)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ObsidianBg,
                                        selectedTextColor = VoltLime,
                                        indicatorColor = VoltLime,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }

                    if (state.isLoading) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            CircularProgressIndicator(color = VoltLime)
                        }
                    } else {
                        when (currentTab) {
                            ArenaTab.ARENA -> ArenaHomeScreen(
                                state = state,
                                onWalletClick = { currentTab = ArenaTab.WALLET },
                                onSelectGame = viewModel::selectGameFilter,
                                onSelectStatus = viewModel::selectStatusFilter,
                                onOpenRules = viewModel::openRulesForGame,
                                onOpenMatch = { viewModel.openMatchDetail(it.id) },
                                onQuickJoin = { matchPendingJoin = it }
                            )
                            ArenaTab.MY_MATCHES -> MyMatchesScreen(
                                state = state,
                                onOpenMatch = { viewModel.openMatchDetail(it.id) },
                                onCancelEntry = viewModel::cancelRegistration,
                                onBrowseArena = { currentTab = ArenaTab.ARENA },
                                onCopiedMessage = showToast
                            )
                            ArenaTab.WALLET -> WalletScreen(
                                state = state,
                                onSelectTxFilter = viewModel::selectTxFilter,
                                onAddCoins = viewModel::addCoins,
                                onRedeemCoins = viewModel::redeemCoins
                            )
                            ArenaTab.PROFILE -> ProfileHostScreen(
                                state = state,
                                onUpdateProfile = viewModel::updateProfile,
                                onClaimReferral = viewModel::claimReferral,
                                onHostMatch = viewModel::hostMatch,
                                onDeclareWinner = viewModel::declareWinner
                            )
                        }
                    }
                }
            }
        }
    }

    val joiningMatch = matchPendingJoin
    if (joiningMatch != null) {
        JoinMatchDialog(
            match = joiningMatch,
            defaultInGameName = state.user?.username ?: "",
            defaultInGameId = state.user?.inGameTag ?: "",
            currentCoins = state.user?.totalCoins ?: 0,
            onDismiss = { matchPendingJoin = null },
            onConfirmJoin = { ign, gameId ->
                matchPendingJoin = null
                viewModel.joinMatch(joiningMatch.id, ign, gameId)
            }
        )
    }

    val rulesGameId = state.activeRulesGameId
    if (rulesGameId != null) {
        val game = state.games.firstOrNull { it.id == rulesGameId }
        if (game != null) {
            GameRulesSheet(
                game = game,
                rules = state.rules.filter { it.gameId == game.id },
                onDismiss = { viewModel.openRulesForGame(null) }
            )
        }
    }
}

package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.AppContainer
import com.example.data.local.AlertCondition
import com.example.ui.screens.AlertsScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.NewsScreen
import com.example.ui.screens.PortfolioScreen
import com.example.ui.viewmodel.AlertsViewModel
import com.example.ui.viewmodel.LearnSectionTab
import com.example.ui.viewmodel.LearnViewModel
import com.example.ui.viewmodel.NewsViewModel
import com.example.ui.viewmodel.PortfolioViewModel
import com.example.util.Formatters

const val ROUTE_PORTFOLIO = "portfolio"
const val ROUTE_ALERTS = "alerts"
const val ROUTE_NEWS = "news"
const val ROUTE_LEARN = "learn"

private data class NavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val topDestinations = listOf(
    NavDestination(
        route = ROUTE_PORTFOLIO,
        labelRes = R.string.nav_portfolio,
        selectedIcon = Icons.Rounded.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet
    ),
    NavDestination(
        route = ROUTE_ALERTS,
        labelRes = R.string.nav_alerts,
        selectedIcon = Icons.Rounded.Notifications,
        unselectedIcon = Icons.Outlined.Notifications
    ),
    NavDestination(
        route = ROUTE_NEWS,
        labelRes = R.string.nav_news,
        selectedIcon = Icons.Rounded.Newspaper,
        unselectedIcon = Icons.Outlined.Newspaper
    ),
    NavDestination(
        route = ROUTE_LEARN,
        labelRes = R.string.nav_learn,
        selectedIcon = Icons.Rounded.School,
        unselectedIcon = Icons.Outlined.School
    )
)

@Composable
fun CoinPathApp(container: AppContainer) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_PORTFOLIO
    val snackbarHostState = remember { SnackbarHostState() }

    val portfolioVm: PortfolioViewModel = viewModel(
        factory = PortfolioViewModel.Factory(
            appContext = container.appContext,
            marketRepository = container.marketRepository,
            portfolioRepository = container.portfolioRepository,
            alertRepository = container.alertRepository
        )
    )
    val alertsVm: AlertsViewModel = viewModel(
        factory = AlertsViewModel.Factory(
            appContext = container.appContext,
            alertRepository = container.alertRepository,
            marketRepository = container.marketRepository
        )
    )
    val newsVm: NewsViewModel = viewModel(
        factory = NewsViewModel.Factory(newsRepository = container.newsRepository)
    )
    val learnVm: LearnViewModel = viewModel(
        factory = LearnViewModel.Factory(learnRepository = container.learnRepository)
    )

    val portfolioState by portfolioVm.uiState.collectAsStateWithLifecycle()
    val alertsState by alertsVm.uiState.collectAsStateWithLifecycle()
    val newsState by newsVm.uiState.collectAsStateWithLifecycle()
    val learnState by learnVm.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(portfolioVm) {
        portfolioVm.triggeredEvents.collect { event ->
            val dir = if (event.alert.alertCondition == AlertCondition.ABOVE) "crossed above" else "dropped below"
            snackbarHostState.showSnackbar(
                "${event.alert.symbol} $dir ${Formatters.formatInr(event.alert.targetPriceInr)}!"
            )
        }
    }

    val navigateTo: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        topDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    NavIconWithBadge(
                                        dest = dest,
                                        selected = selected,
                                        triggeredCount = alertsState.triggeredCount
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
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
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        topDestinations.forEach { dest ->
                            val selected = currentRoute == dest.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTo(dest.route) },
                                icon = {
                                    NavIconWithBadge(
                                        dest = dest,
                                        selected = selected,
                                        triggeredCount = alertsState.triggeredCount
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag("rail_${dest.route}")
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_PORTFOLIO,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (useRail) Modifier.widthIn(max = 760.dp) else Modifier)
                    ) {
                        composable(ROUTE_PORTFOLIO) {
                            PortfolioScreen(
                                uiState = portfolioState,
                                onRefresh = { portfolioVm.refreshMarkets(force = true) },
                                onSearchChange = portfolioVm::updateSearchQuery,
                                onSaveHolding = portfolioVm::saveHolding,
                                onDeleteHolding = portfolioVm::deleteHolding
                            )
                        }
                        composable(ROUTE_ALERTS) {
                            AlertsScreen(
                                uiState = alertsState,
                                onCreateAlert = alertsVm::createAlert,
                                onToggleAlert = alertsVm::toggleAlert,
                                onResetAlert = alertsVm::resetAlert,
                                onDeleteAlert = alertsVm::deleteAlert,
                                onCheckPrices = alertsVm::checkPricesNow
                            )
                        }
                        composable(ROUTE_NEWS) {
                            NewsScreen(
                                uiState = newsState,
                                onRefresh = { newsVm.refreshNews(force = true) },
                                onSelectCategory = newsVm::selectCategory,
                                onToggleBookmark = newsVm::toggleBookmark,
                                onOpenSarkariSchemes = {
                                    learnVm.selectTab(LearnSectionTab.SCHEMES)
                                    navigateTo(ROUTE_LEARN)
                                }
                            )
                        }
                        composable(ROUTE_LEARN) {
                            LearnScreen(
                                uiState = learnState,
                                onSelectTab = learnVm::selectTab,
                                onGlossaryQueryChange = learnVm::updateGlossaryQuery,
                                onSelectGlossaryCategory = learnVm::selectGlossaryCategory,
                                onSchemeQueryChange = learnVm::updateSchemeQuery,
                                onSelectSchemeCategory = learnVm::selectSchemeCategory,
                                onStartQuiz = learnVm::startQuiz,
                                onSelectAnswer = learnVm::selectAnswer,
                                onAdvanceQuiz = learnVm::advanceQuiz,
                                onRetryQuiz = learnVm::retryQuiz,
                                onCloseQuiz = learnVm::closeQuiz
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavIconWithBadge(
    dest: NavDestination,
    selected: Boolean,
    triggeredCount: Int
) {
    val icon = if (selected) dest.selectedIcon else dest.unselectedIcon
    val label = stringResource(dest.labelRes)
    if (dest.route == ROUTE_ALERTS && triggeredCount > 0) {
        BadgedBox(
            badge = {
                Badge { Text(triggeredCount.toString()) }
            }
        ) {
            Icon(imageVector = icon, contentDescription = label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = label)
    }
}

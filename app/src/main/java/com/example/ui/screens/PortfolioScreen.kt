package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.MarketCoinEntity
import com.example.ui.components.AllocationDonutChart
import com.example.ui.components.AllocationSlice
import com.example.ui.components.ChangeBadge
import com.example.ui.components.CoinAvatar
import com.example.ui.components.EducationalBanner
import com.example.ui.components.SparklineChart
import com.example.ui.theme.LocalCoinPathColors
import com.example.ui.viewmodel.DailyMarketSummary
import com.example.ui.viewmodel.EnrichedHolding
import com.example.ui.viewmodel.PortfolioUiState
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortfolioScreen(
    uiState: PortfolioUiState,
    onRefresh: () -> Unit,
    onSearchChange: (String) -> Unit,
    onSaveHolding: (existingId: Long?, coin: MarketCoinEntity, qty: Double, avgBuyInr: Double) -> Unit,
    onDeleteHolding: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var showHoldingSheet by remember { mutableStateOf(false) }
    var editingHolding by remember { mutableStateOf<EnrichedHolding?>(null) }
    var preselectedCoin by remember { mutableStateOf<MarketCoinEntity?>(null) }
    var expandedHoldingId by remember { mutableStateOf<Long?>(null) }
    var showCompareSheet by remember { mutableStateOf(false) }
    var compareCoinAId by remember { mutableStateOf<String?>(null) }
    var compareCoinBId by remember { mutableStateOf<String?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    editingHolding = null
                    preselectedCoin = uiState.allMarketCoins.firstOrNull()
                    showHoldingSheet = true
                },
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text(stringResource(R.string.portfolio_add_holding)) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.testTag("add_holding_fab")
            )
        }
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = onRefresh,
            modifier = Modifier
                .fillMaxSize()
                .padding(top = innerPadding.calculateTopPadding())
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 12.dp,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "header") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = stringResource(R.string.portfolio_title),
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = uiState.lastUpdatedMillis?.let {
                                    "INR prices · Updated ${Formatters.formatRelativeTime(it)}"
                                } ?: "Live INR markets · CoinGecko",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = {
                                    compareCoinAId = uiState.allMarketCoins.firstOrNull()?.id
                                    compareCoinBId = uiState.allMarketCoins.getOrNull(1)?.id
                                    showCompareSheet = true
                                },
                                modifier = Modifier.testTag("open_compare_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CompareArrows,
                                    contentDescription = "Compare coins",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = onRefresh,
                                modifier = Modifier.testTag("refresh_markets_button")
                            ) {
                                if (uiState.isRefreshing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = stringResource(R.string.action_refresh),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                item(key = "summary_card") {
                    PortfolioHeroCard(uiState = uiState)
                }

                if (uiState.marketSummary != null) {
                    item(key = "daily_market_summary") {
                        DailyMarketSummaryCard(
                            summary = uiState.marketSummary,
                            onCompareClick = {
                                compareCoinAId = uiState.allMarketCoins.firstOrNull()?.id
                                compareCoinBId = uiState.allMarketCoins.getOrNull(1)?.id
                                showCompareSheet = true
                            },
                            onCompareMovers = {
                                compareCoinAId = uiState.marketSummary.topGainer?.id
                                compareCoinBId = uiState.marketSummary.topLoser?.id
                                showCompareSheet = true
                            }
                        )
                    }
                }

                if (uiState.statusMessage != null) {
                    item(key = "status_banner") {
                        EducationalBanner(text = uiState.statusMessage)
                    }
                }

                if (uiState.holdings.isEmpty()) {
                    item(key = "empty_holdings") {
                        EmptyPortfolioCard(
                            onAddFirst = {
                                editingHolding = null
                                preselectedCoin = uiState.marketCoins.firstOrNull()
                                showHoldingSheet = true
                            }
                        )
                    }
                } else {
                    item(key = "allocation_card") {
                        AllocationBreakdownCard(uiState = uiState)
                    }

                    item(key = "holdings_heading") {
                        Text(
                            text = "Simulated Holdings (${uiState.holdings.size})",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    items(uiState.holdings, key = { "holding_${it.holding.id}" }) { item ->
                        HoldingCard(
                            item = item,
                            expanded = expandedHoldingId == item.holding.id,
                            onToggleExpand = {
                                expandedHoldingId = if (expandedHoldingId == item.holding.id) null else item.holding.id
                            },
                            onEdit = {
                                editingHolding = item
                                preselectedCoin = uiState.marketCoins.find { it.id == item.holding.coinId }
                                showHoldingSheet = true
                            },
                            onDelete = { onDeleteHolding(item.holding.id) }
                        )
                    }
                }

                item(key = "markets_heading") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.portfolio_live_markets),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Tap coin to simulate",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = onSearchChange,
                            placeholder = { Text("Search coins (BTC, ETH, SOL...)") },
                            leadingIcon = {
                                Icon(Icons.Rounded.Search, contentDescription = null)
                            },
                            trailingIcon = {
                                if (uiState.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchChange("") }) {
                                        Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                                focusedContainerColor = MaterialTheme.colorScheme.surface,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("market_search_input")
                        )
                    }
                }

                if (uiState.marketCoins.isEmpty()) {
                    item(key = "market_loading_empty") {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                if (uiState.isRefreshing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(28.dp),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "Loading live INR market prices...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    Text(
                                        text = if (uiState.searchQuery.isNotBlank()) {
                                            "No coins match \"${uiState.searchQuery}\"."
                                        } else {
                                            "Market prices are temporarily unavailable."
                                        },
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    FilledTonalButton(onClick = onRefresh) {
                                        Text(stringResource(R.string.action_retry))
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(uiState.marketCoins, key = { "mkt_${it.id}" }) { coin ->
                        MarketCoinRow(
                            coin = coin,
                            onClick = {
                                editingHolding = null
                                preselectedCoin = coin
                                showHoldingSheet = true
                            }
                        )
                    }
                }

                item(key = "bottom_disclaimer") {
                    Text(
                        text = stringResource(R.string.disclaimer_short),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp, bottom = 12.dp)
                    )
                }
            }
        }
    }

    if (showHoldingSheet) {
        AddEditHoldingSheet(
            marketCoins = uiState.allMarketCoins.ifEmpty { uiState.marketCoins },
            editingHolding = editingHolding,
            preselectedCoin = preselectedCoin,
            onDismiss = { showHoldingSheet = false },
            onSave = { coin, qty, buyPrice ->
                onSaveHolding(editingHolding?.holding?.id, coin, qty, buyPrice)
                showHoldingSheet = false
            },
            onDelete = editingHolding?.let { target ->
                {
                    onDeleteHolding(target.holding.id)
                    showHoldingSheet = false
                }
            }
        )
    }

    if (showCompareSheet) {
        CoinComparisonSheet(
            coins = uiState.allMarketCoins.ifEmpty { uiState.marketCoins },
            initialCoinAId = compareCoinAId,
            initialCoinBId = compareCoinBId,
            onDismiss = { showCompareSheet = false }
        )
    }
}

@Composable
private fun DailyMarketSummaryCard(
    summary: DailyMarketSummary,
    onCompareClick: () -> Unit,
    onCompareMovers: () -> Unit
) {
    val ext = LocalCoinPathColors.current
    val sentimentColor = when (summary.sentimentLabel) {
        "Bullish" -> ext.gain
        "Cautious" -> ext.loss
        else -> ext.warning
    }
    val sentimentBg = when (summary.sentimentLabel) {
        "Bullish" -> ext.gainContainer
        "Cautious" -> ext.lossContainer
        else -> ext.warningContainer
    }
    val advRatio = (summary.advancersCount.toFloat() / summary.trackedCount.coerceAtLeast(1).toFloat())
        .coerceIn(0.05f, 0.95f)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_market_summary_card"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Daily Market Summary",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Top ${summary.trackedCount} coins · Cap ${Formatters.formatInrCompact(summary.totalMarketCapInr)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = sentimentBg
                ) {
                    Text(
                        text = summary.sentimentLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = sentimentColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // Market breadth bar
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${summary.advancersCount} up (24h)",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.gain
                    )
                    Text(
                        text = "Avg ${Formatters.formatPercent(summary.avgChange24h)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (summary.avgChange24h >= 0) ext.gain else ext.loss
                    )
                    Text(
                        text = "${summary.declinersCount} down",
                        style = MaterialTheme.typography.labelSmall,
                        color = ext.loss
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(99.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .weight(advRatio)
                            .height(7.dp)
                            .background(ext.gain)
                    )
                    Box(
                        modifier = Modifier
                            .weight((1f - advRatio).coerceAtLeast(0.05f))
                            .height(7.dp)
                            .background(ext.loss)
                    )
                }
            }

            // Top Gainer & Loser mini cards
            if (summary.topGainer != null && summary.topLoser != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MoverMiniTile(
                        label = "Top Gainer",
                        coin = summary.topGainer,
                        accent = ext.gain,
                        bg = ext.gainContainer.copy(alpha = 0.55f),
                        onClick = onCompareMovers,
                        modifier = Modifier.weight(1f)
                    )
                    MoverMiniTile(
                        label = "Top Loser",
                        coin = summary.topLoser,
                        accent = ext.loss,
                        bg = ext.lossContainer.copy(alpha = 0.55f),
                        onClick = onCompareMovers,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            FilledTonalButton(
                onClick = onCompareClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("summary_compare_coins_button")
            ) {
                Icon(Icons.Rounded.CompareArrows, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Compare Any Two Coins")
            }
        }
    }
}

@Composable
private fun MoverMiniTile(
    label: String,
    coin: MarketCoinEntity,
    accent: androidx.compose.ui.graphics.Color,
    bg: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = bg
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = coin.symbol,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = Formatters.formatPercent(coin.priceChangePercentage24h),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = accent
                )
            }
            Text(
                text = Formatters.formatInr(coin.currentPriceInr),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun PortfolioHeroCard(uiState: PortfolioUiState) {
    val ext = LocalCoinPathColors.current
    val gradient = Brush.linearGradient(
        colors = listOf(
            MaterialTheme.colorScheme.primaryContainer,
            MaterialTheme.colorScheme.surface
        )
    )
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient)
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(99.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = stringResource(R.string.paper_badge),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.portfolio_total_label),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text(
                    text = Formatters.formatInr(uiState.totalValueInr),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val pnlPositive = uiState.totalPnlInr >= 0.0
                    val pnlPrefix = if (pnlPositive) "+" else ""
                    Column {
                        Text(
                            text = "Unrealized P&L",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "$pnlPrefix${Formatters.formatInr(uiState.totalPnlInr)}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = if (pnlPositive) ext.gain else ext.loss
                        )
                    }
                    ChangeBadge(percentage = uiState.totalPnlPercent)
                }

                if (uiState.totalCostInr > 0.0) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                    Text(
                        text = "Simulated cost basis: ${Formatters.formatInr(uiState.totalCostInr)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyPortfolioCard(onAddFirst: () -> Unit) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_portfolio_empty_1798521217489)
    } else null

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AsyncImage(
                model = R.drawable.img_portfolio_empty_1798521217489,
                contentDescription = "Paper portfolio illustration",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(16.dp))
            )
            Text(
                text = stringResource(R.string.portfolio_empty_title),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stringResource(R.string.portfolio_empty_body),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onAddFirst,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("empty_add_holding_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add First Simulated Holding")
            }
        }
    }
}

@Composable
private fun AllocationBreakdownCard(uiState: PortfolioUiState) {
    val ext = LocalCoinPathColors.current
    val total = uiState.totalValueInr.coerceAtLeast(1.0)
    val slices = remember(uiState.holdings, ext.chartPalette) {
        uiState.holdings.take(5).mapIndexed { index, item ->
            AllocationSlice(
                label = item.holding.symbol,
                valueInr = item.currentValueInr,
                fraction = (item.currentValueInr / total).toFloat(),
                color = ext.chartPalette[index % ext.chartPalette.size]
            )
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AllocationDonutChart(
                slices = slices,
                centerLabel = "Assets",
                centerValue = "${uiState.holdings.size}"
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Allocation Mix",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                slices.forEach { slice ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(slice.color)
                            )
                            Text(
                                text = slice.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "${(slice.fraction * 100f).toInt()}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HoldingCard(
    item: EnrichedHolding,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = LocalCoinPathColors.current
    val isPositive = item.pnlInr >= 0.0

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleExpand),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CoinAvatar(imageUrl = item.holding.imageUrl, symbol = item.holding.symbol)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.holding.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${Formatters.formatQuantity(item.holding.quantity)} ${item.holding.symbol}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = Formatters.formatInr(item.currentValueInr),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${if (isPositive) "+" else ""}${Formatters.formatInr(item.pnlInr)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isPositive) ext.gain else ext.loss
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Avg. Entry", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(Formatters.formatInr(item.holding.avgBuyPriceInr), style = MaterialTheme.typography.labelLarge)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Live Price", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(Formatters.formatInr(item.livePriceInr), style = MaterialTheme.typography.labelLarge)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Return", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                Formatters.formatPercent(item.pnlPercent),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isPositive) ext.gain else ext.loss
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FilledTonalButton(
                            onClick = onEdit,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit")
                        }
                        OutlinedButton(
                            onClick = onDelete,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                Icons.Rounded.DeleteOutline,
                                contentDescription = null,
                                tint = ext.loss,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Remove", color = ext.loss)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MarketCoinRow(
    coin: MarketCoinEntity,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.5.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CoinAvatar(imageUrl = coin.imageUrl, symbol = coin.symbol, size = 38.dp)
            Column(modifier = Modifier.weight(1.1f)) {
                Text(
                    text = coin.symbol,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "#${coin.marketCapRank} · ${coin.name}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            SparklineChart(
                points = coin.sparklinePoints(),
                isPositive = coin.priceChangePercentage24h >= 0.0,
                modifier = Modifier
                    .width(60.dp)
                    .height(28.dp)
            )
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = Formatters.formatInr(coin.currentPriceInr),
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(3.dp))
                ChangeBadge(percentage = coin.priceChangePercentage24h)
            }
        }
    }
}

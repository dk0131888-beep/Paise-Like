package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.MarketCoinEntity
import com.example.ui.components.CoinAvatar
import com.example.ui.components.EducationalBanner
import com.example.ui.theme.LocalCoinPathColors
import com.example.util.Formatters

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoinComparisonSheet(
    coins: List<MarketCoinEntity>,
    initialCoinAId: String? = null,
    initialCoinBId: String? = null,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val ext = LocalCoinPathColors.current

    val defaultA = remember(coins, initialCoinAId) {
        coins.find { it.id == initialCoinAId } ?: coins.firstOrNull()
    }
    val defaultB = remember(coins, initialCoinBId, defaultA) {
        coins.find { it.id == initialCoinBId && it.id != defaultA?.id }
            ?: coins.firstOrNull { it.id != defaultA?.id }
            ?: defaultA
    }

    var coinA by remember(defaultA) { mutableStateOf(defaultA) }
    var coinB by remember(defaultB) { mutableStateOf(defaultB) }
    var pickingSlot by remember { mutableStateOf<String?>(null) } // "A" or "B"

    val colorA = MaterialTheme.colorScheme.primary
    val colorB = MaterialTheme.colorScheme.tertiary

    val topGainer = remember(coins) { coins.maxByOrNull { it.priceChangePercentage24h } }
    val topLoser = remember(coins) { coins.minByOrNull { it.priceChangePercentage24h } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CompareArrows,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Coin Comparison",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close comparison")
                }
            }

            if (coins.size < 2 || coinA == null || coinB == null) {
                EducationalBanner(text = "Load at least two live coins on the Portfolio tab to compare performance.")
                return@Column
            }

            // Quick presets
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                val btc = coins.find { it.symbol.equals("BTC", ignoreCase = true) }
                val eth = coins.find { it.symbol.equals("ETH", ignoreCase = true) }
                val sol = coins.find { it.symbol.equals("SOL", ignoreCase = true) }
                val presets = buildList {
                    if (btc != null && eth != null) add(Triple("BTC vs ETH", btc, eth))
                    if (btc != null && sol != null) add(Triple("BTC vs SOL", btc, sol))
                    if (eth != null && sol != null) add(Triple("ETH vs SOL", eth, sol))
                    if (topGainer != null && topLoser != null && topGainer.id != topLoser.id) {
                        add(Triple("Gainer vs Loser", topGainer, topLoser))
                    }
                }
                items(presets, key = { it.first }) { (label, a, b) ->
                    val selected = coinA?.id == a.id && coinB?.id == b.id
                    FilterChip(
                        selected = selected,
                        onClick = {
                            coinA = a
                            coinB = b
                            pickingSlot = null
                        },
                        label = { Text(label) }
                    )
                }
            }

            // Dual coin pickers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CoinSelectorCard(
                    coin = coinA!!,
                    badgeColor = colorA,
                    label = "Coin A",
                    onClick = { pickingSlot = if (pickingSlot == "A") null else "A" },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("compare_pick_a")
                )
                CoinSelectorCard(
                    coin = coinB!!,
                    badgeColor = colorB,
                    label = "Coin B",
                    onClick = { pickingSlot = if (pickingSlot == "B") null else "B" },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("compare_pick_b")
                )
            }

            if (pickingSlot != null) {
                val selectedId = if (pickingSlot == "A") coinA?.id else coinB?.id
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 220.dp)
                ) {
                    LazyColumn {
                        items(coins, key = { "cmp_${it.id}" }) { candidate ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (pickingSlot == "A") coinA = candidate else coinB = candidate
                                        pickingSlot = null
                                    }
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CoinAvatar(imageUrl = candidate.imageUrl, symbol = candidate.symbol, size = 30.dp)
                                Text(
                                    text = "${candidate.name} (${candidate.symbol})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = Formatters.formatInr(candidate.currentPriceInr),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (candidate.id == selectedId) {
                                    Icon(
                                        Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        }
                    }
                }
            }

            // Normalized 7-day overlaid performance chart
            val aReturnSeries = remember(coinA) { normalizeToPercent(coinA!!.sparklinePoints()) }
            val bReturnSeries = remember(coinB) { normalizeToPercent(coinB!!.sparklinePoints()) }
            val a7dPct = aReturnSeries.lastOrNull() ?: 0.0
            val b7dPct = bReturnSeries.lastOrNull() ?: 0.0

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "7-Day Relative Performance (%)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        LegendChip(symbol = coinA!!.symbol, pct = a7dPct, color = colorA)
                        LegendChip(symbol = coinB!!.symbol, pct = b7dPct, color = colorB)
                    }
                    NormalizedComparisonChart(
                        seriesA = aReturnSeries,
                        seriesB = bReturnSeries,
                        colorA = colorA,
                        colorB = colorB,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                    )
                    Text(
                        text = "Normalized from 0% at the start of the 7-day window so high- and low-priced coins compare fairly.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Side-by-side matrix
            val aSwing = computeSwingPercent(coinA!!.sparklinePoints())
            val bSwing = computeSwingPercent(coinB!!.sparklinePoints())

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.5.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Metric", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1.1f))
                        Text(coinA!!.symbol, style = MaterialTheme.typography.labelLarge, color = colorA, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                        Text(coinB!!.symbol, style = MaterialTheme.typography.labelLarge, color = colorB, textAlign = TextAlign.End, modifier = Modifier.weight(1f))
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ComparisonRow("Price (INR)", Formatters.formatInr(coinA!!.currentPriceInr), Formatters.formatInr(coinB!!.currentPriceInr))
                    ComparisonRow(
                        "24h Change",
                        Formatters.formatPercent(coinA!!.priceChangePercentage24h),
                        Formatters.formatPercent(coinB!!.priceChangePercentage24h),
                        colorAVal = if (coinA!!.priceChangePercentage24h >= 0) ext.gain else ext.loss,
                        colorBVal = if (coinB!!.priceChangePercentage24h >= 0) ext.gain else ext.loss
                    )
                    ComparisonRow("Rank", "#${coinA!!.marketCapRank}", "#${coinB!!.marketCapRank}")
                    ComparisonRow("Market Cap", Formatters.formatInrCompact(coinA!!.marketCapInr), Formatters.formatInrCompact(coinB!!.marketCapInr))
                    ComparisonRow("24h High", Formatters.formatInr(coinA!!.high24hInr), Formatters.formatInr(coinB!!.high24hInr))
                    ComparisonRow("24h Low", Formatters.formatInr(coinA!!.low24hInr), Formatters.formatInr(coinB!!.low24hInr))
                    ComparisonRow("7d Swing", "%.1f%%".format(aSwing), "%.1f%%".format(bSwing), showDivider = false)
                }
            }

            // Educational takeaway
            val sizeTakeaway = when {
                coinA!!.marketCapInr > coinB!!.marketCapInr * 1.15 ->
                    "${coinA!!.symbol} has a larger total market cap than ${coinB!!.symbol}."
                coinB!!.marketCapInr > coinA!!.marketCapInr * 1.15 ->
                    "${coinB!!.symbol} has a larger total market cap than ${coinA!!.symbol}."
                else -> "Both coins have a relatively similar market size."
            }
            val volTakeaway = when {
                aSwing > bSwing * 1.2 -> "${coinA!!.symbol} showed wider 7-day price swings (higher recent volatility)."
                bSwing > aSwing * 1.2 -> "${coinB!!.symbol} showed wider 7-day price swings (higher recent volatility)."
                else -> "Both assets moved in a comparable 7-day volatility band."
            }
            EducationalBanner(
                text = "Educational Snapshot: $sizeTakeaway $volTakeaway Past moves do not predict future returns."
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun CoinSelectorCard(
    coin: MarketCoinEntity,
    badgeColor: Color,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .border(1.5.dp, badgeColor.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CoinAvatar(imageUrl = coin.imageUrl, symbol = coin.symbol, size = 30.dp)
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(badgeColor)
                    )
                    Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(
                    text = coin.symbol,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.Rounded.ArrowDropDown, contentDescription = "Select $label", modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun LegendChip(symbol: String, pct: Double, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = "$symbol (${Formatters.formatPercent(pct)})",
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun ComparisonRow(
    label: String,
    valueA: String,
    valueB: String,
    colorAVal: Color? = null,
    colorBVal: Color? = null,
    showDivider: Boolean = true
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1.1f)
        )
        Text(
            text = valueA,
            style = MaterialTheme.typography.labelLarge,
            color = colorAVal ?: MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = valueB,
            style = MaterialTheme.typography.labelLarge,
            color = colorBVal ?: MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )
    }
    if (showDivider) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
    }
}

@Composable
private fun NormalizedComparisonChart(
    seriesA: List<Double>,
    seriesB: List<Double>,
    colorA: Color,
    colorB: Color,
    modifier: Modifier = Modifier
) {
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Canvas(modifier = modifier) {
        val allValues = (seriesA + seriesB + 0.0)
        val minVal = allValues.minOrNull() ?: -1.0
        val maxVal = allValues.maxOrNull() ?: 1.0
        val range = (maxVal - minVal).takeIf { it > 0.0 } ?: 1.0
        val padY = size.height * 0.1f
        val drawH = size.height - (padY * 2f)

        fun mapY(v: Double): Float {
            val norm = ((v - minVal) / range).toFloat()
            return (size.height - padY) - (norm * drawH)
        }

        // Zero baseline dashed line
        val zeroY = mapY(0.0)
        drawLine(
            color = gridColor,
            start = Offset(0f, zeroY),
            end = Offset(size.width, zeroY),
            strokeWidth = 1.2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        )

        fun drawSeries(series: List<Double>, color: Color) {
            if (series.size < 2) return
            val stepX = size.width / (series.size - 1).coerceAtLeast(1)
            val path = Path()
            series.forEachIndexed { idx, value ->
                val x = idx * stepX
                val y = mapY(value)
                if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = color,
                style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )
        }

        drawSeries(seriesA, colorA)
        drawSeries(seriesB, colorB)
    }
}

private fun normalizeToPercent(prices: List<Double>): List<Double> {
    val first = prices.firstOrNull()?.takeIf { it > 0.0 } ?: return emptyList()
    return prices.map { ((it - first) / first) * 100.0 }
}

private fun computeSwingPercent(prices: List<Double>): Double {
    val min = prices.minOrNull() ?: return 0.0
    val max = prices.maxOrNull() ?: return 0.0
    if (min <= 0.0) return 0.0
    return ((max - min) / min) * 100.0
}

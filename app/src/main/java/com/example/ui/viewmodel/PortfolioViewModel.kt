package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.HoldingEntity
import com.example.data.local.MarketCoinEntity
import com.example.data.repository.AlertRepository
import com.example.data.repository.MarketRepository
import com.example.data.repository.PortfolioRepository
import com.example.data.repository.SyncResult
import com.example.data.repository.TriggeredAlertEvent
import com.example.util.NotificationHelper
import android.content.Context
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EnrichedHolding(
    val holding: HoldingEntity,
    val livePriceInr: Double,
    val currentValueInr: Double,
    val costBasisInr: Double,
    val pnlInr: Double,
    val pnlPercent: Double,
    val sparkline: List<Double>,
    val change24h: Double
)

data class DailyMarketSummary(
    val trackedCount: Int,
    val advancersCount: Int,
    val declinersCount: Int,
    val avgChange24h: Double,
    val totalMarketCapInr: Double,
    val topGainer: MarketCoinEntity?,
    val topLoser: MarketCoinEntity?,
    val sentimentLabel: String
)

data class PortfolioUiState(
    val holdings: List<EnrichedHolding> = emptyList(),
    val marketCoins: List<MarketCoinEntity> = emptyList(),
    val allMarketCoins: List<MarketCoinEntity> = emptyList(),
    val marketSummary: DailyMarketSummary? = null,
    val totalValueInr: Double = 0.0,
    val totalCostInr: Double = 0.0,
    val totalPnlInr: Double = 0.0,
    val totalPnlPercent: Double = 0.0,
    val lastUpdatedMillis: Long? = null,
    val isRefreshing: Boolean = false,
    val statusMessage: String? = null,
    val searchQuery: String = ""
)

class PortfolioViewModel(
    private val appContext: Context,
    private val marketRepository: MarketRepository,
    private val portfolioRepository: PortfolioRepository,
    private val alertRepository: AlertRepository
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)
    private val statusMessage = MutableStateFlow<String?>(null)
    private val searchQuery = MutableStateFlow("")

    private val _triggeredEvents = MutableSharedFlow<TriggeredAlertEvent>(extraBufferCapacity = 4)
    val triggeredEvents: SharedFlow<TriggeredAlertEvent> = _triggeredEvents.asSharedFlow()

    val uiState: StateFlow<PortfolioUiState> = combine(
        marketRepository.coins,
        portfolioRepository.holdings,
        isRefreshing,
        statusMessage,
        searchQuery
    ) { coins, holdings, refreshing, status, query ->
        val coinMap = coins.associateBy { it.id }
        val enriched = holdings.map { h ->
            val liveCoin = coinMap[h.coinId]
            val livePrice = liveCoin?.currentPriceInr ?: h.avgBuyPriceInr
            val currentValue = h.quantity * livePrice
            val costBasis = h.quantity * h.avgBuyPriceInr
            val pnl = currentValue - costBasis
            val pnlPct = if (costBasis > 0.0) (pnl / costBasis) * 100.0 else 0.0
            EnrichedHolding(
                holding = h,
                livePriceInr = livePrice,
                currentValueInr = currentValue,
                costBasisInr = costBasis,
                pnlInr = pnl,
                pnlPercent = pnlPct,
                sparkline = liveCoin?.sparklinePoints().orEmpty(),
                change24h = liveCoin?.priceChangePercentage24h ?: 0.0
            )
        }.sortedByDescending { it.currentValueInr }

        val totalVal = enriched.sumOf { it.currentValueInr }
        val totalCost = enriched.sumOf { it.costBasisInr }
        val totalPnl = totalVal - totalCost
        val totalPnlPct = if (totalCost > 0.0) (totalPnl / totalCost) * 100.0 else 0.0

        val summary = if (coins.isNotEmpty()) {
            val advancers = coins.count { it.priceChangePercentage24h >= 0.0 }
            val decliners = coins.size - advancers
            val avgChange = coins.map { it.priceChangePercentage24h }.average()
            val totalCap = coins.sumOf { it.marketCapInr }
            val topGainer = coins.maxByOrNull { it.priceChangePercentage24h }
            val topLoser = coins.minByOrNull { it.priceChangePercentage24h }
            val ratio = advancers.toDouble() / coins.size.toDouble()
            val sentiment = when {
                ratio >= 0.65 && avgChange >= 0.5 -> "Bullish"
                ratio <= 0.35 && avgChange <= -0.5 -> "Cautious"
                else -> "Mixed"
            }
            DailyMarketSummary(
                trackedCount = coins.size,
                advancersCount = advancers,
                declinersCount = decliners,
                avgChange24h = avgChange,
                totalMarketCapInr = totalCap,
                topGainer = topGainer,
                topLoser = topLoser,
                sentimentLabel = sentiment
            )
        } else null

        val filteredMarkets = if (query.isBlank()) {
            coins
        } else {
            val q = query.trim().lowercase()
            coins.filter { it.name.lowercase().contains(q) || it.symbol.lowercase().contains(q) }
        }

        PortfolioUiState(
            holdings = enriched,
            marketCoins = filteredMarkets,
            allMarketCoins = coins,
            marketSummary = summary,
            totalValueInr = totalVal,
            totalCostInr = totalCost,
            totalPnlInr = totalPnl,
            totalPnlPercent = totalPnlPct,
            lastUpdatedMillis = coins.maxOfOrNull { it.updatedAtMillis },
            isRefreshing = refreshing,
            statusMessage = status,
            searchQuery = query
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PortfolioUiState()
    )

    init {
        refreshMarkets(force = false)
    }

    fun refreshMarkets(force: Boolean = true) {
        if (isRefreshing.value) return
        viewModelScope.launch {
            isRefreshing.value = true
            statusMessage.value = null
            when (val result = marketRepository.refreshMarkets(force)) {
                is SyncResult.Success -> {
                    val freshCoins = marketRepository.getCachedCoins()
                    val triggered = alertRepository.evaluateAlerts(freshCoins)
                    triggered.forEach { event ->
                        NotificationHelper.notifyAlertTriggered(appContext, event.alert, event.livePriceInr)
                        _triggeredEvents.tryEmit(event)
                    }
                    statusMessage.value = null
                }
                is SyncResult.Cached -> statusMessage.value = null
                is SyncResult.Error -> statusMessage.value = result.message
            }
            isRefreshing.value = false
        }
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun clearStatusMessage() {
        statusMessage.value = null
    }

    fun saveHolding(
        existingId: Long?,
        coin: MarketCoinEntity,
        quantity: Double,
        avgBuyPriceInr: Double
    ) {
        viewModelScope.launch {
            portfolioRepository.saveHolding(existingId, coin, quantity, avgBuyPriceInr)
        }
    }

    fun deleteHolding(id: Long) {
        viewModelScope.launch {
            portfolioRepository.deleteHolding(id)
        }
    }

    class Factory(
        private val appContext: Context,
        private val marketRepository: MarketRepository,
        private val portfolioRepository: PortfolioRepository,
        private val alertRepository: AlertRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PortfolioViewModel(appContext, marketRepository, portfolioRepository, alertRepository) as T
        }
    }
}

package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.AlertCondition
import com.example.data.local.MarketCoinEntity
import com.example.data.local.PriceAlertEntity
import com.example.data.repository.AlertRepository
import com.example.data.repository.MarketRepository
import com.example.data.repository.SyncResult
import com.example.util.NotificationHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class EnrichedAlert(
    val alert: PriceAlertEntity,
    val livePriceInr: Double?,
    val progressToTarget: Float,
    val distancePercent: Double?
)

data class AlertsUiState(
    val alerts: List<EnrichedAlert> = emptyList(),
    val marketCoins: List<MarketCoinEntity> = emptyList(),
    val activeCount: Int = 0,
    val triggeredCount: Int = 0,
    val isRefreshing: Boolean = false,
    val statusMessage: String? = null
)

class AlertsViewModel(
    private val appContext: Context,
    private val alertRepository: AlertRepository,
    private val marketRepository: MarketRepository
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)
    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<AlertsUiState> = combine(
        alertRepository.alerts,
        marketRepository.coins,
        isRefreshing,
        statusMessage
    ) { alerts, coins, refreshing, status ->
        val coinMap = coins.associateBy { it.id }
        val enriched = alerts.map { a ->
            val live = coinMap[a.coinId]?.currentPriceInr
            val distancePct = if (live != null && live > 0.0) {
                ((a.targetPriceInr - live) / live) * 100.0
            } else null

            val progress = when {
                a.isTriggered -> 1f
                live == null -> 0f
                a.alertCondition == AlertCondition.ABOVE -> {
                    val denom = (a.targetPriceInr - a.baselinePriceInr).takeIf { it > 0.0 }
                    if (denom == null) if (live >= a.targetPriceInr) 1f else 0f
                    else ((live - a.baselinePriceInr) / denom).toFloat().coerceIn(0f, 1f)
                }
                else -> {
                    val denom = (a.baselinePriceInr - a.targetPriceInr).takeIf { it > 0.0 }
                    if (denom == null) if (live <= a.targetPriceInr) 1f else 0f
                    else ((a.baselinePriceInr - live) / denom).toFloat().coerceIn(0f, 1f)
                }
            }

            EnrichedAlert(
                alert = a,
                livePriceInr = live,
                progressToTarget = progress,
                distancePercent = distancePct
            )
        }

        AlertsUiState(
            alerts = enriched,
            marketCoins = coins,
            activeCount = alerts.count { it.isEnabled && !it.isTriggered },
            triggeredCount = alerts.count { it.isTriggered },
            isRefreshing = refreshing,
            statusMessage = status
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AlertsUiState()
    )

    fun createAlert(coin: MarketCoinEntity, condition: AlertCondition, targetPriceInr: Double) {
        viewModelScope.launch {
            alertRepository.createAlert(coin, condition, targetPriceInr)
            val triggered = alertRepository.evaluateAlerts(listOf(coin))
            triggered.forEach { event ->
                NotificationHelper.notifyAlertTriggered(appContext, event.alert, event.livePriceInr)
            }
        }
    }

    fun toggleAlert(id: Long, enabled: Boolean) {
        viewModelScope.launch {
            alertRepository.setEnabled(id, enabled)
        }
    }

    fun resetAlert(id: Long) {
        viewModelScope.launch {
            alertRepository.resetAlert(id)
        }
    }

    fun deleteAlert(id: Long) {
        viewModelScope.launch {
            alertRepository.deleteAlert(id)
        }
    }

    fun checkPricesNow() {
        if (isRefreshing.value) return
        viewModelScope.launch {
            isRefreshing.value = true
            statusMessage.value = null
            when (val result = marketRepository.refreshMarkets(force = true)) {
                is SyncResult.Success -> {
                    val fresh = marketRepository.getCachedCoins()
                    val triggered = alertRepository.evaluateAlerts(fresh)
                    if (triggered.isNotEmpty()) {
                        triggered.forEach { event ->
                            NotificationHelper.notifyAlertTriggered(appContext, event.alert, event.livePriceInr)
                        }
                        statusMessage.value = "${triggered.size} price alert(s) triggered!"
                    } else {
                        statusMessage.value = "All active alerts checked against live INR prices."
                    }
                }
                is SyncResult.Cached -> statusMessage.value = "Prices checked."
                is SyncResult.Error -> statusMessage.value = result.message
            }
            isRefreshing.value = false
        }
    }

    fun clearStatusMessage() {
        statusMessage.value = null
    }

    class Factory(
        private val appContext: Context,
        private val alertRepository: AlertRepository,
        private val marketRepository: MarketRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AlertsViewModel(appContext, alertRepository, marketRepository) as T
        }
    }
}

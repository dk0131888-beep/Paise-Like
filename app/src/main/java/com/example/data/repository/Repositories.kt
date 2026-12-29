package com.example.data.repository

import com.example.data.local.AlertCondition
import com.example.data.local.HoldingDao
import com.example.data.local.HoldingEntity
import com.example.data.local.MarketCoinDao
import com.example.data.local.MarketCoinEntity
import com.example.data.local.NewsArticleDao
import com.example.data.local.NewsArticleEntity
import com.example.data.local.PriceAlertDao
import com.example.data.local.PriceAlertEntity
import com.example.data.local.QuizProgressDao
import com.example.data.local.QuizProgressEntity
import com.example.data.remote.CoinGeckoApi
import com.example.data.remote.RssNewsService
import kotlinx.coroutines.flow.Flow

sealed interface SyncResult {
    data object Success : SyncResult
    data object Cached : SyncResult
    data class Error(val message: String) : SyncResult
}

data class TriggeredAlertEvent(
    val alert: PriceAlertEntity,
    val livePriceInr: Double
)

class MarketRepository(
    private val dao: MarketCoinDao,
    private val api: CoinGeckoApi
) {
    val coins: Flow<List<MarketCoinEntity>> = dao.observeAll()

    suspend fun getCachedCoins(): List<MarketCoinEntity> = dao.getAll()

    suspend fun refreshMarkets(force: Boolean = false): SyncResult {
        val lastUpdated = dao.getLastUpdatedMillis() ?: 0L
        val ageMillis = System.currentTimeMillis() - lastUpdated
        if (!force && lastUpdated > 0L && ageMillis < CACHE_STALE_MS) {
            return SyncResult.Cached
        }
        return try {
            val remote = api.getMarketsInr()
            val now = System.currentTimeMillis()
            val mapped = remote.mapNotNull { dto ->
                val price = dto.currentPrice ?: return@mapNotNull null
                val sparkline = dto.sparklineIn7d?.price
                    ?.takeLast(48)
                    ?.joinToString(",") { "%.4f".format(java.util.Locale.US, it) }
                    .orEmpty()
                MarketCoinEntity(
                    id = dto.id,
                    symbol = dto.symbol.uppercase(),
                    name = dto.name,
                    imageUrl = dto.image.orEmpty(),
                    currentPriceInr = price,
                    marketCapRank = dto.marketCapRank ?: 999,
                    marketCapInr = dto.marketCap ?: 0.0,
                    priceChangePercentage24h = dto.priceChangePercentage24h ?: 0.0,
                    high24hInr = dto.high24h ?: price,
                    low24hInr = dto.low24h ?: price,
                    sparklineCsv = sparkline,
                    updatedAtMillis = now
                )
            }
            if (mapped.isNotEmpty()) {
                dao.upsertAll(mapped)
                SyncResult.Success
            } else {
                SyncResult.Error("No market prices returned right now.")
            }
        } catch (e: Exception) {
            val hasCache = lastUpdated > 0L
            val msg = if (hasCache) {
                "Showing last cached INR prices. Pull to retry."
            } else {
                "Could not load live INR prices. Check connection and retry."
            }
            SyncResult.Error(msg)
        }
    }

    companion object {
        private const val CACHE_STALE_MS = 5 * 60 * 1000L
    }
}

class PortfolioRepository(private val dao: HoldingDao) {
    val holdings: Flow<List<HoldingEntity>> = dao.observeAll()

    suspend fun saveHolding(
        existingId: Long?,
        coin: MarketCoinEntity,
        quantity: Double,
        avgBuyPriceInr: Double
    ) {
        val now = System.currentTimeMillis()
        if (existingId != null && existingId > 0L) {
            dao.upsert(
                HoldingEntity(
                    id = existingId,
                    coinId = coin.id,
                    symbol = coin.symbol,
                    name = coin.name,
                    imageUrl = coin.imageUrl,
                    quantity = quantity,
                    avgBuyPriceInr = avgBuyPriceInr,
                    updatedAtMillis = now
                )
            )
        } else {
            val existingByCoin = dao.findByCoinId(coin.id)
            if (existingByCoin != null) {
                val totalQty = existingByCoin.quantity + quantity
                val weightedAvg = if (totalQty > 0.0) {
                    ((existingByCoin.quantity * existingByCoin.avgBuyPriceInr) + (quantity * avgBuyPriceInr)) / totalQty
                } else avgBuyPriceInr
                dao.update(
                    existingByCoin.copy(
                        quantity = totalQty,
                        avgBuyPriceInr = weightedAvg,
                        imageUrl = coin.imageUrl.ifBlank { existingByCoin.imageUrl },
                        updatedAtMillis = now
                    )
                )
            } else {
                dao.upsert(
                    HoldingEntity(
                        coinId = coin.id,
                        symbol = coin.symbol,
                        name = coin.name,
                        imageUrl = coin.imageUrl,
                        quantity = quantity,
                        avgBuyPriceInr = avgBuyPriceInr,
                        updatedAtMillis = now
                    )
                )
            }
        }
    }

    suspend fun deleteHolding(id: Long) = dao.deleteById(id)
}

class AlertRepository(private val dao: PriceAlertDao) {
    val alerts: Flow<List<PriceAlertEntity>> = dao.observeAll()

    suspend fun createAlert(
        coin: MarketCoinEntity,
        condition: AlertCondition,
        targetPriceInr: Double
    ): Long {
        return dao.insert(
            PriceAlertEntity(
                coinId = coin.id,
                symbol = coin.symbol,
                coinName = coin.name,
                imageUrl = coin.imageUrl,
                condition = condition.name,
                targetPriceInr = targetPriceInr,
                baselinePriceInr = coin.currentPriceInr,
                isEnabled = true,
                isTriggered = false,
                createdAtMillis = System.currentTimeMillis()
            )
        )
    }

    suspend fun setEnabled(id: Long, enabled: Boolean) = dao.setEnabled(id, enabled)

    suspend fun resetAlert(id: Long) = dao.resetAlert(id)

    suspend fun deleteAlert(id: Long) = dao.deleteById(id)

    suspend fun evaluateAlerts(coins: List<MarketCoinEntity>): List<TriggeredAlertEvent> {
        if (coins.isEmpty()) return emptyList()
        val priceMap = coins.associateBy { it.id }
        val active = dao.getActiveAlerts()
        val triggered = mutableListOf<TriggeredAlertEvent>()
        val now = System.currentTimeMillis()

        for (alert in active) {
            val live = priceMap[alert.coinId]?.currentPriceInr ?: continue
            val hit = when (alert.alertCondition) {
                AlertCondition.ABOVE -> live >= alert.targetPriceInr
                AlertCondition.BELOW -> live <= alert.targetPriceInr
            }
            if (hit) {
                dao.markTriggered(alert.id, now)
                triggered += TriggeredAlertEvent(alert = alert.copy(isTriggered = true, triggeredAtMillis = now), livePriceInr = live)
            }
        }
        return triggered
    }
}

class NewsRepository(
    private val dao: NewsArticleDao,
    private val rssNewsService: RssNewsService
) {
    val articles: Flow<List<NewsArticleEntity>> = dao.observeAll()
    private var lastFetchAttemptMs: Long = 0L

    suspend fun refreshNews(force: Boolean = false): SyncResult {
        val count = dao.count()
        val age = System.currentTimeMillis() - lastFetchAttemptMs
        if (!force && count > 0 && lastFetchAttemptMs > 0L && age < NEWS_STALE_MS) {
            return SyncResult.Cached
        }
        lastFetchAttemptMs = System.currentTimeMillis()
        return try {
            val bookmarked = dao.getBookmarkedIds().toSet()
            val fetched = rssNewsService.fetchLatestNews()
            if (fetched.isNotEmpty()) {
                val merged = fetched.map { article ->
                    article.copy(isBookmarked = article.id in bookmarked)
                }
                dao.upsertAll(merged)
                SyncResult.Success
            } else {
                if (count > 0) SyncResult.Error("Could not refresh headlines. Showing cached stories.")
                else SyncResult.Error("Unable to load crypto news right now. Check connection and retry.")
            }
        } catch (e: Exception) {
            if (count > 0) SyncResult.Error("Offline mode: showing saved crypto headlines.")
            else SyncResult.Error("Unable to load crypto news right now.")
        }
    }

    suspend fun toggleBookmark(article: NewsArticleEntity) {
        dao.setBookmarked(article.id, !article.isBookmarked)
    }

    companion object {
        private const val NEWS_STALE_MS = 15 * 60 * 1000L
    }
}

class LearnRepository(private val dao: QuizProgressDao) {
    val progressList: Flow<List<QuizProgressEntity>> = dao.observeAll()

    suspend fun recordQuizAttempt(trackId: String, score: Int, totalQuestions: Int) {
        val existing = dao.getByTrackId(trackId)
        val best = maxOf(existing?.bestScore ?: 0, score)
        val attempts = (existing?.attempts ?: 0) + 1
        val passed = best >= (totalQuestions * 0.6).toInt().coerceAtLeast(1)
        dao.upsert(
            QuizProgressEntity(
                trackId = trackId,
                bestScore = best,
                totalQuestions = totalQuestions,
                attempts = attempts,
                isCompleted = (existing?.isCompleted == true) || passed,
                lastCompletedAtMillis = System.currentTimeMillis()
            )
        )
    }
}

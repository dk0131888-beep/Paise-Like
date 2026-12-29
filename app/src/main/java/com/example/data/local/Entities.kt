package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "market_coins")
data class MarketCoinEntity(
    @PrimaryKey val id: String,
    val symbol: String,
    val name: String,
    val imageUrl: String,
    val currentPriceInr: Double,
    val marketCapRank: Int,
    val marketCapInr: Double,
    val priceChangePercentage24h: Double,
    val high24hInr: Double,
    val low24hInr: Double,
    /** Comma-separated 7-day sparkline prices stored locally for offline Canvas charts. */
    val sparklineCsv: String,
    val updatedAtMillis: Long
) {
    fun sparklinePoints(): List<Double> {
        if (sparklineCsv.isBlank()) return emptyList()
        return sparklineCsv.split(",").mapNotNull { it.toDoubleOrNull() }
    }
}

@Entity(tableName = "simulated_holdings")
data class HoldingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val coinId: String,
    val symbol: String,
    val name: String,
    val imageUrl: String,
    val quantity: Double,
    val avgBuyPriceInr: Double,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

enum class AlertCondition {
    ABOVE,
    BELOW
}

@Entity(tableName = "price_alerts")
data class PriceAlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val coinId: String,
    val symbol: String,
    val coinName: String,
    val imageUrl: String,
    val condition: String, // AlertCondition.name
    val targetPriceInr: Double,
    val baselinePriceInr: Double,
    val isEnabled: Boolean = true,
    val isTriggered: Boolean = false,
    val triggeredAtMillis: Long? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    val alertCondition: AlertCondition
        get() = runCatching { AlertCondition.valueOf(condition) }.getOrDefault(AlertCondition.ABOVE)
}

@Entity(tableName = "news_articles")
data class NewsArticleEntity(
    @PrimaryKey val id: String,
    val title: String,
    val summary: String,
    val source: String,
    val linkUrl: String,
    val category: String,
    val publishedAtMillis: Long,
    val imageUrl: String? = null,
    val isBookmarked: Boolean = false
)

@Entity(tableName = "quiz_progress")
data class QuizProgressEntity(
    @PrimaryKey val trackId: String,
    val bestScore: Int,
    val totalQuestions: Int,
    val attempts: Int,
    val isCompleted: Boolean,
    val lastCompletedAtMillis: Long
)

package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MarketCoinDao {
    @Query("SELECT * FROM market_coins ORDER BY marketCapRank ASC")
    fun observeAll(): Flow<List<MarketCoinEntity>>

    @Query("SELECT * FROM market_coins ORDER BY marketCapRank ASC")
    suspend fun getAll(): List<MarketCoinEntity>

    @Query("SELECT MAX(updatedAtMillis) FROM market_coins")
    suspend fun getLastUpdatedMillis(): Long?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(coins: List<MarketCoinEntity>)
}

@Dao
interface HoldingDao {
    @Query("SELECT * FROM simulated_holdings ORDER BY updatedAtMillis DESC")
    fun observeAll(): Flow<List<HoldingEntity>>

    @Query("SELECT * FROM simulated_holdings WHERE coinId = :coinId LIMIT 1")
    suspend fun findByCoinId(coinId: String): HoldingEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(holding: HoldingEntity): Long

    @Update
    suspend fun update(holding: HoldingEntity)

    @Query("DELETE FROM simulated_holdings WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface PriceAlertDao {
    @Query("SELECT * FROM price_alerts ORDER BY isTriggered DESC, isEnabled DESC, createdAtMillis DESC")
    fun observeAll(): Flow<List<PriceAlertEntity>>

    @Query("SELECT * FROM price_alerts WHERE isEnabled = 1 AND isTriggered = 0")
    suspend fun getActiveAlerts(): List<PriceAlertEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(alert: PriceAlertEntity): Long

    @Query("UPDATE price_alerts SET isEnabled = :enabled WHERE id = :id")
    suspend fun setEnabled(id: Long, enabled: Boolean)

    @Query("UPDATE price_alerts SET isTriggered = 1, triggeredAtMillis = :triggeredAtMillis WHERE id = :id")
    suspend fun markTriggered(id: Long, triggeredAtMillis: Long)

    @Query("UPDATE price_alerts SET isTriggered = 0, triggeredAtMillis = NULL, isEnabled = 1 WHERE id = :id")
    suspend fun resetAlert(id: Long)

    @Query("DELETE FROM price_alerts WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface NewsArticleDao {
    @Query("SELECT * FROM news_articles ORDER BY publishedAtMillis DESC")
    fun observeAll(): Flow<List<NewsArticleEntity>>

    @Query("SELECT id FROM news_articles WHERE isBookmarked = 1")
    suspend fun getBookmarkedIds(): List<String>

    @Query("SELECT MAX(publishedAtMillis) FROM news_articles")
    suspend fun getNewestArticleTime(): Long?

    @Query("SELECT COUNT(*) FROM news_articles")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(articles: List<NewsArticleEntity>)

    @Query("UPDATE news_articles SET isBookmarked = :bookmarked WHERE id = :id")
    suspend fun setBookmarked(id: String, bookmarked: Boolean)
}

@Dao
interface QuizProgressDao {
    @Query("SELECT * FROM quiz_progress")
    fun observeAll(): Flow<List<QuizProgressEntity>>

    @Query("SELECT * FROM quiz_progress WHERE trackId = :trackId LIMIT 1")
    suspend fun getByTrackId(trackId: String): QuizProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: QuizProgressEntity)
}

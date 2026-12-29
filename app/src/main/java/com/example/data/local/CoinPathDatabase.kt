package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        MarketCoinEntity::class,
        HoldingEntity::class,
        PriceAlertEntity::class,
        NewsArticleEntity::class,
        QuizProgressEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CoinPathDatabase : RoomDatabase() {
    abstract fun marketCoinDao(): MarketCoinDao
    abstract fun holdingDao(): HoldingDao
    abstract fun priceAlertDao(): PriceAlertDao
    abstract fun newsArticleDao(): NewsArticleDao
    abstract fun quizProgressDao(): QuizProgressDao

    companion object {
        @Volatile
        private var INSTANCE: CoinPathDatabase? = null

        fun getInstance(context: Context): CoinPathDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CoinPathDatabase::class.java,
                    "coinpath_local.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

package com.example.data

import android.content.Context
import com.example.data.local.CoinPathDatabase
import com.example.data.remote.CoinGeckoApi
import com.example.data.remote.RssNewsService
import com.example.data.repository.AlertRepository
import com.example.data.repository.LearnRepository
import com.example.data.repository.MarketRepository
import com.example.data.repository.NewsRepository
import com.example.data.repository.PortfolioRepository
import com.squareup.moshi.Moshi
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(context: Context) {
    val appContext: Context = context.applicationContext

    private val database: CoinPathDatabase by lazy {
        CoinPathDatabase.getInstance(appContext)
    }

    private val okHttpClient: OkHttpClient by lazy {
        val logger = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(logger)
            .build()
    }

    private val moshi: Moshi by lazy {
        Moshi.Builder().build()
    }

    private val coinGeckoApi: CoinGeckoApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.coingecko.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(CoinGeckoApi::class.java)
    }

    private val rssNewsService: RssNewsService by lazy {
        RssNewsService(okHttpClient)
    }

    val marketRepository: MarketRepository by lazy {
        MarketRepository(database.marketCoinDao(), coinGeckoApi)
    }

    val portfolioRepository: PortfolioRepository by lazy {
        PortfolioRepository(database.holdingDao())
    }

    val alertRepository: AlertRepository by lazy {
        AlertRepository(database.priceAlertDao())
    }

    val newsRepository: NewsRepository by lazy {
        NewsRepository(database.newsArticleDao(), rssNewsService)
    }

    val learnRepository: LearnRepository by lazy {
        LearnRepository(database.quizProgressDao())
    }
}

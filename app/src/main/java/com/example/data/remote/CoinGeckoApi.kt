package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class CoinGeckoMarketDto(
    @Json(name = "id") val id: String,
    @Json(name = "symbol") val symbol: String,
    @Json(name = "name") val name: String,
    @Json(name = "image") val image: String? = null,
    @Json(name = "current_price") val currentPrice: Double? = null,
    @Json(name = "market_cap") val marketCap: Double? = null,
    @Json(name = "market_cap_rank") val marketCapRank: Int? = null,
    @Json(name = "high_24h") val high24h: Double? = null,
    @Json(name = "low_24h") val low24h: Double? = null,
    @Json(name = "price_change_percentage_24h") val priceChangePercentage24h: Double? = null,
    @Json(name = "sparkline_in_7d") val sparklineIn7d: SparklineDto? = null
)

@JsonClass(generateAdapter = true)
data class SparklineDto(
    @Json(name = "price") val price: List<Double>? = null
)

interface CoinGeckoApi {
    @GET("api/v3/coins/markets")
    suspend fun getMarketsInr(
        @Query("vs_currency") vsCurrency: String = "inr",
        @Query("order") order: String = "market_cap_desc",
        @Query("per_page") perPage: Int = 30,
        @Query("page") page: Int = 1,
        @Query("sparkline") sparkline: Boolean = true,
        @Query("price_change_percentage") priceChangePercentage: String = "24h"
    ): List<CoinGeckoMarketDto>
}

package com.example.data.remote

import com.example.data.local.NewsArticleEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.StringReader
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

class RssNewsService(private val okHttpClient: OkHttpClient) {

    private val feeds = listOf(
        "CoinDesk" to "https://www.coindesk.com/arc/outboundfeeds/rss/?outputType=xml",
        "Cointelegraph" to "https://cointelegraph.com/rss"
    )

    suspend fun fetchLatestNews(): List<NewsArticleEntity> = withContext(Dispatchers.IO) {
        val results = mutableListOf<NewsArticleEntity>()
        for ((source, url) in feeds) {
            runCatching {
                val request = Request.Builder()
                    .url(url)
                    .header("User-Agent", "CoinPathAndroid/1.0")
                    .header("Accept", "application/rss+xml, application/xml, text/xml")
                    .build()
                okHttpClient.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val body = response.body?.string().orEmpty()
                        if (body.isNotBlank()) {
                            results += parseRss(body, source)
                        }
                    }
                }
            }
        }
        results
            .distinctBy { it.id }
            .sortedByDescending { it.publishedAtMillis }
            .take(40)
    }

    private fun parseRss(xml: String, source: String): List<NewsArticleEntity> {
        val articles = mutableListOf<NewsArticleEntity>()
        val factory = XmlPullParserFactory.newInstance().apply {
            isNamespaceAware = false
        }
        val parser = factory.newPullParser()
        parser.setInput(StringReader(xml))

        var insideItem = false
        var title = ""
        var link = ""
        var description = ""
        var pubDate = ""
        var imageUrl: String? = null
        var eventType = parser.eventType

        while (eventType != XmlPullParser.END_DOCUMENT) {
            val tagName = parser.name?.lowercase(Locale.ROOT) ?: ""
            when (eventType) {
                XmlPullParser.START_TAG -> {
                    if (tagName == "item") {
                        insideItem = true
                        title = ""
                        link = ""
                        description = ""
                        pubDate = ""
                        imageUrl = null
                    } else if (insideItem) {
                        when (tagName) {
                            "title" -> title = safeNextText(parser)
                            "link" -> link = safeNextText(parser)
                            "description", "content:encoded" -> {
                                if (description.isBlank()) {
                                    description = safeNextText(parser)
                                }
                            }
                            "pubdate", "dc:date" -> {
                                if (pubDate.isBlank()) {
                                    pubDate = safeNextText(parser)
                                }
                            }
                            "media:content", "media:thumbnail", "enclosure" -> {
                                val candidate = parser.getAttributeValue(null, "url")
                                if (imageUrl == null && !candidate.isNullOrBlank() && candidate.startsWith("http")) {
                                    imageUrl = candidate
                                }
                            }
                        }
                    }
                }
                XmlPullParser.END_TAG -> {
                    if (tagName == "item" && insideItem) {
                        val cleanTitle = cleanText(title)
                        val cleanLink = link.trim()
                        val cleanSummary = cleanText(description).take(260)
                        if (cleanTitle.isNotBlank() && isValidWebUrl(cleanLink)) {
                            val timestamp = parseDate(pubDate)
                            val category = classifyCategory(cleanTitle, cleanSummary)
                            val extractedImg = imageUrl ?: extractImgFromHtml(description)
                            articles += NewsArticleEntity(
                                id = hashId("$source|$cleanLink"),
                                title = cleanTitle,
                                summary = if (cleanSummary.isBlank()) "Tap to read the full report on $source." else cleanSummary,
                                source = source,
                                linkUrl = cleanLink,
                                category = category,
                                publishedAtMillis = timestamp,
                                imageUrl = extractedImg,
                                isBookmarked = false
                            )
                        }
                        insideItem = false
                    }
                }
            }
            eventType = parser.next()
        }
        return articles
    }

    private fun safeNextText(parser: XmlPullParser): String {
        return runCatching { parser.nextText() }.getOrDefault("")
    }

    private fun cleanText(raw: String): String {
        if (raw.isBlank()) return ""
        val withoutTags = raw.replace(Regex("<[^>]*>"), " ")
        return withoutTags
            .replace("&amp;", "&")
            .replace("&quot;", "\"")
            .replace("&#39;", "'")
            .replace("&apos;", "'")
            .replace("&nbsp;", " ")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace(Regex("&#(\\d+);")) { match ->
                match.groupValues[1].toIntOrNull()?.toChar()?.toString() ?: " "
            }
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    private fun extractImgFromHtml(raw: String): String? {
        val match = Regex("""<img[^>]+src=["']([^"']+)["']""", RegexOption.IGNORE_CASE).find(raw)
        val url = match?.groupValues?.getOrNull(1)
        return if (url != null && isValidWebUrl(url)) url else null
    }

    private fun isValidWebUrl(url: String): Boolean {
        return url.startsWith("https://") || url.startsWith("http://")
    }

    private fun classifyCategory(title: String, summary: String): String {
        val haystack = "$title $summary".lowercase(Locale.ROOT)
        return when {
            listOf("regulation", "sec", "tax", "rbi", "policy", "law", "ban", "fiu", "india", "compliance", "etf").any { it in haystack } -> "Policy"
            listOf("bitcoin", "btc", "halving", "lightning").any { it in haystack } -> "Bitcoin"
            listOf("ethereum", "eth", "layer 2", "rollup", "arbitrum", "vitalik").any { it in haystack } -> "Ethereum"
            listOf("defi", "dex", "staking", "yield", "aave", "uniswap", "lending", "stablecoin").any { it in haystack } -> "DeFi"
            else -> "Market"
        }
    }

    private fun parseDate(raw: String): Long {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return System.currentTimeMillis()
        val formats = listOf(
            "EEE, dd MMM yyyy HH:mm:ss Z",
            "EEE, dd MMM yyyy HH:mm:ss zzz",
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            "yyyy-MM-dd'T'HH:mm:ssXXX"
        )
        for (pattern in formats) {
            val sdf = SimpleDateFormat(pattern, Locale.ENGLISH).apply {
                timeZone = TimeZone.getTimeZone("UTC")
                isLenient = true
            }
            val parsed = runCatching { sdf.parse(trimmed)?.time }.getOrNull()
            if (parsed != null) return parsed
        }
        return System.currentTimeMillis()
    }

    private fun hashId(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return digest.take(12).joinToString("") { "%02x".format(it) }
    }
}

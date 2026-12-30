package com.example.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

private const val TAG = "CoverSearchService"
const val POLKA_USER_AGENT = "PolkaLibraryAndroid/1.1 (https://polka.app; library@polka.app)"

data class WebCoverMatch(
    val coverUrl: String = "",
    val coverCandidates: List<String> = emptyList(),
    val description: String = "",
    val year: String = ""
)

class CoverSearchService {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .followRedirects(true)
        .build()

    suspend fun findCoverAndSummary(
        title: String,
        creator: String,
        category: MediaCategory,
        englishTitle: String = ""
    ): WebCoverMatch = withContext(Dispatchers.IO) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return@withContext WebCoverMatch()

        val candidates = linkedSetOf<String>()
        var foundDescription = ""
        var foundYear = ""

        coroutineScope {
            val googleDeferred = if (category == MediaCategory.BOOK) {
                async { queryGoogleBooks(cleanTitle, creator) }
            } else null

            val googleEnDeferred = if (category == MediaCategory.BOOK && englishTitle.isNotBlank()) {
                async { queryGoogleBooks(englishTitle, creator) }
            } else null

            val itunesDeferred = if (category != MediaCategory.RECIPE) {
                async { queryItunes(cleanTitle, creator, category) }
            } else null

            val itunesEnDeferred = if (category != MediaCategory.RECIPE && englishTitle.isNotBlank()) {
                async { queryItunes(englishTitle, creator, category) }
            } else null

            val olDeferred = if (category == MediaCategory.BOOK) {
                async { queryOpenLibrary(englishTitle.ifBlank { cleanTitle }, creator) }
            } else null

            val wikiRuDeferred = async { queryWikipedia("ru", cleanTitle, creator, category) }
            val wikiEnDeferred = if (englishTitle.isNotBlank()) {
                async { queryWikipedia("en", englishTitle, creator, category) }
            } else null

            googleDeferred?.await()?.let { res ->
                candidates.addAll(res.coverCandidates)
                if (foundDescription.isBlank()) foundDescription = res.description
                if (foundYear.isBlank()) foundYear = res.year
            }
            itunesDeferred?.await()?.let { res ->
                candidates.addAll(res.coverCandidates)
                if (foundDescription.isBlank()) foundDescription = res.description
                if (foundYear.isBlank()) foundYear = res.year
            }
            wikiRuDeferred.await().let { res ->
                candidates.addAll(res.coverCandidates)
                if (foundDescription.isBlank()) foundDescription = res.description
            }
            googleEnDeferred?.await()?.let { candidates.addAll(it.coverCandidates) }
            itunesEnDeferred?.await()?.let { candidates.addAll(it.coverCandidates) }
            olDeferred?.await()?.let { res ->
                candidates.addAll(res.coverCandidates)
                if (foundYear.isBlank()) foundYear = res.year
            }
            wikiEnDeferred?.await()?.let { candidates.addAll(it.coverCandidates) }
        }

        val finalList = candidates
            .map { normalizeHttps(it) }
            .filter { it.startsWith("https://") && !it.endsWith(".svg", ignoreCase = true) }
            .distinct()
            .take(8)

        Log.d(TAG, "Found ${finalList.size} cover candidates for '$cleanTitle' ($category)")
        WebCoverMatch(
            coverUrl = finalList.firstOrNull().orEmpty(),
            coverCandidates = finalList,
            description = foundDescription,
            year = foundYear
        )
    }

    private fun queryGoogleBooks(title: String, creator: String): WebCoverMatch {
        return try {
            val qParts = buildString {
                append(title)
                if (creator.isNotBlank()) append(" ").append(creator)
            }
            val encoded = URLEncoder.encode(qParts, "UTF-8")
            val url = "https://www.googleapis.com/books/v1/volumes?q=$encoded&maxResults=5&printType=books"
            val raw = executeGet(url) ?: return WebCoverMatch()
            val items = JSONObject(raw).optJSONArray("items") ?: return WebCoverMatch()
            val covers = mutableListOf<String>()
            var desc = ""
            var year = ""
            for (i in 0 until items.length()) {
                val info = items.getJSONObject(i).optJSONObject("volumeInfo") ?: continue
                val links = info.optJSONObject("imageLinks")
                val rawImg = links?.optString("extraLarge").orEmpty()
                    .ifBlank { links?.optString("large").orEmpty() }
                    .ifBlank { links?.optString("medium").orEmpty() }
                    .ifBlank { links?.optString("thumbnail").orEmpty() }
                    .ifBlank { links?.optString("smallThumbnail").orEmpty() }
                if (rawImg.isNotBlank()) {
                    val upgraded = normalizeHttps(rawImg)
                        .replace("&edge=curl", "")
                        .replace("zoom=1", "zoom=2")
                    covers.add(upgraded)
                }
                if (desc.isBlank()) desc = info.optString("description").orEmpty()
                if (year.isBlank()) year = info.optString("publishedDate").take(4)
            }
            WebCoverMatch(
                coverUrl = covers.firstOrNull().orEmpty(),
                coverCandidates = covers,
                description = desc,
                year = year
            )
        } catch (e: Exception) {
            Log.w(TAG, "Google Books lookup failed: ${e.message}")
            WebCoverMatch()
        }
    }

    private fun queryItunes(title: String, creator: String, category: MediaCategory): WebCoverMatch {
        return try {
            val media = when (category) {
                MediaCategory.BOOK -> "ebook"
                MediaCategory.MOVIE -> "movie"
                MediaCategory.SERIES -> "tvShow"
                MediaCategory.RECIPE -> return WebCoverMatch()
            }
            val term = URLEncoder.encode(listOf(title, creator).filter { it.isNotBlank() }.joinToString(" "), "UTF-8")
            val url = "https://itunes.apple.com/search?term=$term&country=ru&media=$media&limit=5"
            val raw = executeGet(url) ?: return WebCoverMatch()
            val results = JSONObject(raw).optJSONArray("results") ?: return WebCoverMatch()
            val covers = mutableListOf<String>()
            var desc = ""
            var year = ""
            for (i in 0 until results.length()) {
                val obj = results.getJSONObject(i)
                val art = obj.optString("artworkUrl100").orEmpty()
                if (art.isNotBlank()) {
                    val hiRes = normalizeHttps(art.replace("100x100bb", "600x600bb"))
                    covers.add(hiRes)
                }
                if (desc.isBlank()) {
                    desc = obj.optString("longDescription").ifBlank { obj.optString("description") }
                }
                if (year.isBlank()) {
                    year = obj.optString("releaseDate").take(4)
                }
            }
            WebCoverMatch(
                coverUrl = covers.firstOrNull().orEmpty(),
                coverCandidates = covers,
                description = desc,
                year = year
            )
        } catch (e: Exception) {
            Log.w(TAG, "iTunes lookup failed: ${e.message}")
            WebCoverMatch()
        }
    }

    private fun queryWikipedia(
        lang: String,
        title: String,
        creator: String,
        category: MediaCategory
    ): WebCoverMatch {
        return try {
            val hint = if (lang == "ru") {
                when (category) {
                    MediaCategory.BOOK -> "книга"
                    MediaCategory.MOVIE -> "фильм"
                    MediaCategory.SERIES -> "сериал"
                    MediaCategory.RECIPE -> "блюдо"
                }
            } else {
                when (category) {
                    MediaCategory.BOOK -> "novel"
                    MediaCategory.MOVIE -> "film"
                    MediaCategory.SERIES -> "tv series"
                    MediaCategory.RECIPE -> "dish"
                }
            }
            val searchQuery = listOf(title, creator, hint)
                .filter { it.isNotBlank() }
                .joinToString(" ")
            val encodedSearch = URLEncoder.encode(searchQuery, "UTF-8")
            val searchUrl = "https://$lang.wikipedia.org/w/api.php?action=query&list=search&srsearch=$encodedSearch&srlimit=3&format=json"
            val searchJson = executeGet(searchUrl) ?: return WebCoverMatch()
            val results = JSONObject(searchJson).optJSONObject("query")?.optJSONArray("search")
                ?: return WebCoverMatch()
            val covers = mutableListOf<String>()
            var extract = ""
            for (i in 0 until minOf(results.length(), 2)) {
                val pageTitle = results.getJSONObject(i).optString("title")
                if (pageTitle.isBlank()) continue
                val encodedPage = URLEncoder.encode(pageTitle.replace(" ", "_"), "UTF-8")
                val summaryUrl = "https://$lang.wikipedia.org/api/rest_v1/page/summary/$encodedPage"
                val summaryJson = executeGet(summaryUrl) ?: continue
                val obj = JSONObject(summaryJson)
                val thumbImg = obj.optJSONObject("thumbnail")?.optString("source").orEmpty()
                val originalImg = obj.optJSONObject("originalimage")?.optString("source").orEmpty()
                // Prefer thumbnail if original is huge SVG/diagram
                val picked = when {
                    thumbImg.isNotBlank() -> thumbImg
                    originalImg.isNotBlank() -> originalImg
                    else -> ""
                }
                if (picked.isNotBlank()) covers.add(normalizeHttps(picked))
                if (extract.isBlank()) extract = obj.optString("extract").orEmpty()
            }
            WebCoverMatch(
                coverUrl = covers.firstOrNull().orEmpty(),
                coverCandidates = covers,
                description = extract
            )
        } catch (e: Exception) {
            Log.w(TAG, "Wikipedia ($lang) lookup failed: ${e.message}")
            WebCoverMatch()
        }
    }

    private fun queryOpenLibrary(title: String, creator: String): WebCoverMatch {
        return try {
            val q = URLEncoder.encode(listOf(title, creator).filter { it.isNotBlank() }.joinToString(" "), "UTF-8")
            val url = "https://openlibrary.org/search.json?q=$q&limit=5&fields=title,author_name,first_publish_year,cover_i"
            val raw = executeGet(url) ?: return WebCoverMatch()
            val docs = JSONObject(raw).optJSONArray("docs") ?: return WebCoverMatch()
            val covers = mutableListOf<String>()
            var year = ""
            for (i in 0 until docs.length()) {
                val doc = docs.getJSONObject(i)
                val coverId = doc.optLong("cover_i", 0L)
                if (coverId > 0L) {
                    covers.add("https://covers.openlibrary.org/b/id/$coverId-L.jpg?default=false")
                    if (year.isBlank()) {
                        year = doc.optInt("first_publish_year", 0).takeIf { it > 0 }?.toString().orEmpty()
                    }
                }
            }
            WebCoverMatch(
                coverUrl = covers.firstOrNull().orEmpty(),
                coverCandidates = covers,
                year = year
            )
        } catch (e: Exception) {
            Log.w(TAG, "Open Library lookup failed: ${e.message}")
            WebCoverMatch()
        }
    }

    private fun normalizeHttps(url: String): String =
        url.trim().replaceFirst(Regex("^http://"), "https://")

    private fun executeGet(url: String): String? {
        val request = Request.Builder()
            .url(url)
            .header("User-Agent", POLKA_USER_AGENT)
            .build()
        client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return null
            return response.body?.string()
        }
    }
}

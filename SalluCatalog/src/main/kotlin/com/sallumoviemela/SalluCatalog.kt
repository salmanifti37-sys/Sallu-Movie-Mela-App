package com.sallumoviemela

import com.lagradost.cloudstream3.LoadResponse
import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.SearchResponse
import com.lagradost.cloudstream3.SubtitleFile
import com.lagradost.cloudstream3.TvType
import com.lagradost.cloudstream3.newMovieLoadResponse
import com.lagradost.cloudstream3.newMovieSearchResponse
import com.lagradost.cloudstream3.newTvSeriesLoadResponse
import com.lagradost.cloudstream3.newTvSeriesSearchResponse
import com.lagradost.cloudstream3.utils.ExtractorLink
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

/**
 * Sallu Movie Mela metadata catalog.
 * TMDB supplies discovery metadata only. This provider intentionally does not
 * extract or expose unlicensed video streams or download files.
 */
class SalluCatalog : MainAPI() {
    override var mainUrl = "https://api.themoviedb.org"
    override var name = "Sallu Movie Mela"
    override var lang = "en"
    override val hasMainPage = false
    override val supportedTypes = setOf(
        TvType.Movie,
        TvType.TvSeries,
        TvType.Anime,
        TvType.AnimeMovie
    )

    private val functionUrl =
        "https://qpuwijmxxxiofedbgrih.supabase.co/functions/v1/tmdb-public-search"
    private val publicKey = "sb_publishable_Xpu9kwQTdZyJL0CRIJCPzQ_ycERNb6A"

    private suspend fun request(body: JSONObject): JSONObject {
        val requestBody = body.toString().toRequestBody("application/json; charset=utf-8".toMediaType())
        val response = app.post(
            functionUrl,
            requestBody = requestBody,
            headers = mapOf(
                "apikey" to publicKey,
                "Accept" to "application/json"
            )
        )
        val result = JSONObject(response.text)
        if (result.optBoolean("success", false).not()) {
            throw IllegalStateException(result.optString("error", "Catalog request failed"))
        }
        return result
    }

    private fun poster(path: String?): String? =
        path?.takeIf { it.startsWith("/") }?.let { "https://image.tmdb.org/t/p/w500$it" }

    override suspend fun search(query: String): List<SearchResponse> {
        if (query.trim().length < 2) return emptyList()
        val result = request(JSONObject().put("action", "search").put("query", query.trim()))
        val items = result.optJSONArray("results") ?: return emptyList()
        val output = ArrayList<SearchResponse>()

        for (i in 0 until items.length()) {
            val item = items.optJSONObject(i) ?: continue
            val id = item.optInt("id", 0)
            val media = item.optString("media_type", "")
            val title = item.optString("title", "").ifBlank { item.optString("name", "") }
            if (id <= 0 || title.isBlank() || media !in listOf("movie", "tv")) continue

            val release = item.optString("release_date", "")
            val year = release.take(4).toIntOrNull()
            val url = "$media/$id"
            val image = poster(item.optString("poster_path").takeIf { it != "null" && it.isNotBlank() })

            if (media == "movie") {
                output.add(newMovieSearchResponse(title, url, TvType.Movie, fix = false) {
                    posterUrl = image
                    this.year = year
                    this.id = id
                })
            } else {
                output.add(newTvSeriesSearchResponse(title, url, TvType.TvSeries, fix = false) {
                    posterUrl = image
                    this.year = year
                    this.id = id
                })
            }
        }
        return output
    }

    override suspend fun load(url: String): LoadResponse? {
        val parts = url.split("/")
        if (parts.size != 2) return null
        val media = parts[0]
        val id = parts[1].toIntOrNull() ?: return null
        if (media !in listOf("movie", "tv") || id <= 0) return null

        val result = request(
            JSONObject()
                .put("action", "details")
                .put("media_type", media)
                .put("id", id)
        )

        val title = result.optString("title", "Untitled")
        val release = result.optString("release_date", "")
        val year = release.take(4).toIntOrNull()
        val posterUrl = poster(result.optString("poster_path").takeIf { it != "null" && it.isNotBlank() })
        val backdropUrl = poster(result.optString("backdrop_path").takeIf { it != "null" && it.isNotBlank() })
        val overview = result.optString("overview", "")
        val genresArray = result.optJSONArray("genres")
        val genres = if (genresArray == null) emptyList() else
            (0 until genresArray.length()).mapNotNull { genresArray.optString(it).takeIf(String::isNotBlank) }

        return if (media == "movie") {
            newMovieLoadResponse(title, url, TvType.Movie, dataUrl = url) {
                this.year = year
                this.plot = overview
                this.posterUrl = posterUrl
                this.backgroundPosterUrl = backdropUrl
                this.tags = genres
            }
        } else {
            newTvSeriesLoadResponse(title, url, TvType.TvSeries, episodes = emptyList()) {
                this.year = year
                this.plot = overview
                this.posterUrl = posterUrl
                this.backgroundPosterUrl = backdropUrl
                this.tags = genres
            }
        }
    }

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean = false
}

package com.sallumoviemela

import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.ObjectMapper
import com.lagradost.cloudstream3.LoadResponse
import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.SearchResponse
import com.lagradost.cloudstream3.SubtitleFile
import com.lagradost.cloudstream3.TvType
import com.lagradost.cloudstream3.app
import com.lagradost.cloudstream3.newMovieLoadResponse
import com.lagradost.cloudstream3.newMovieSearchResponse
import com.lagradost.cloudstream3.newTvSeriesLoadResponse
import com.lagradost.cloudstream3.newTvSeriesSearchResponse
import com.lagradost.cloudstream3.utils.*
import java.net.URLEncoder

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
    private val mapper = ObjectMapper()

    private suspend fun request(params: String): JsonNode {
        val response = app.get(
            "$functionUrl?$params",
            headers = mapOf(
                "apikey" to publicKey,
                "Accept" to "application/json"
            )
        )
        val result = mapper.readTree(response.text)
        if (!result.path("success").asBoolean(false)) {
            throw com.lagradost.cloudstream3.ErrorLoadingException(result.path("error").asText("Catalog request failed"))
        }
        return result
    }

    private fun poster(path: String?): String? =
        path?.takeIf { it.startsWith("/") }?.let { "https://image.tmdb.org/t/p/w500$it" }

    private fun encode(value: String): String = URLEncoder.encode(value, "UTF-8")

    override suspend fun search(query: String): List<SearchResponse> {
        val cleanQuery = query.trim()
        if (cleanQuery.length < 2) return emptyList()
        val result = request("action=search&query=${encode(cleanQuery)}")
        val items = result.path("results")
        if (!items.isArray) return emptyList()
        val output = ArrayList<SearchResponse>()

        for (item in items) {
            val id = item.path("id").asInt(0)
            val media = item.path("media_type").asText("")
            val title = item.path("title").asText("").ifBlank { item.path("name").asText("") }
            if (id <= 0 || title.isBlank() || media !in listOf("movie", "tv")) continue

            val release = item.path("release_date").asText("")
            val year = release.take(4).toIntOrNull()
            val url = "$media/$id"
            val image = poster(item.path("poster_path").asText("").takeIf { it.isNotBlank() })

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

        val result = request("action=details&media_type=$media&id=$id")
        val title = result.path("title").asText("Untitled")
        val release = result.path("release_date").asText("")
        val year = release.take(4).toIntOrNull()
        val posterUrl = poster(result.path("poster_path").asText("").takeIf { it.isNotBlank() })
        val backdropUrl = poster(result.path("backdrop_path").asText("").takeIf { it.isNotBlank() })
        val overviewBase = result.path("overview").asText("")
        val providerInfo = try {
            request("action=watch-providers&media_type=$media&id=$id&region=BD")
        } catch (_: Exception) {
            null
        }
        val providerGroups = listOf("flatrate", "free", "ads", "rent", "buy")
        val providerNames = providerGroups.flatMap { group ->
            val entries = providerInfo?.path("providers")?.path(group)
            if (entries != null && entries.isArray) {
                entries.map { it.path("provider_name").asText("") }
            } else {
                emptyList()
            }
        }.filter { it.isNotBlank() }.distinct()
        val providerLink = providerInfo?.path("link")?.asText("")?.takeIf { it.startsWith("https://") }
        val overview = buildString {
            append(overviewBase)
            if (providerNames.isNotEmpty()) {
                append("\\n\\nBangladesh availability (provider listing only): ")
                append(providerNames.joinToString(", "))
            }
            if (providerLink != null) {
                append("\\nCheck official availability: ")
                append(providerLink)
            }
        }
        val genresNode = result.path("genres")
        val genres = if (genresNode.isArray) genresNode.map { it.asText() }.filter { it.isNotBlank() } else emptyList()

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

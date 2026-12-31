package com.sallumoviemela

import com.lagradost.cloudstream3.ErrorLoadingException
import com.lagradost.cloudstream3.LoadResponse
import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.SearchResponse
import com.lagradost.cloudstream3.SubtitleFile
import com.lagradost.cloudstream3.TvType
import com.lagradost.cloudstream3.utils.ExtractorLink

/**
 * Starter provider for Sallu Movie Mela.
 *
 * This initial version intentionally exposes no streaming or download sources.
 * TMDB metadata and approved source integrations will be connected separately.
 */
class SalluCatalog : MainAPI() {
    override var mainUrl = "https://www.themoviedb.org"
    override var name = "Sallu Movie Mela"
    override var lang = "en"
    override val hasMainPage = false
    override val supportedTypes = setOf(
        TvType.Movie,
        TvType.TvSeries,
        TvType.Anime,
        TvType.AnimeMovie
    )

    override suspend fun search(query: String): List<SearchResponse>? {
        // TODO: Connect to the Sallu Movie Mela metadata backend.
        return emptyList()
    }

    override suspend fun load(url: String): LoadResponse {
        throw ErrorLoadingException("Sallu Movie Mela metadata service is not connected yet.")
    }

    override suspend fun loadLinks(
        data: String,
        isCasting: Boolean,
        subtitleCallback: (SubtitleFile) -> Unit,
        callback: (ExtractorLink) -> Unit
    ): Boolean = false
}

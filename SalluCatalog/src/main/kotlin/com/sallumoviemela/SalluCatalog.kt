package com.sallumoviemela

import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.SearchResponse
import com.lagradost.cloudstream3.TvType

/**
 * Starter provider for Sallu Movie Mela.
 *
 * This initial version intentionally does not scrape or expose unlicensed
 * streaming/download sources. TMDB metadata and approved source integrations
 * will be connected in a later implementation.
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

    override suspend fun search(query: String): List<SearchResponse> {
        // TODO: Connect to the user's authorized metadata backend.
        return emptyList()
    }
}

package com.example.playlistmaker.data.network

import retrofit2.http.GET
import retrofit2.http.Query

/** iTunes Search API: https://itunes.apple.com/search?entity=song&term=... */
interface ITunesApi {

    @GET("/search?entity=song")
    suspend fun search(@Query("term") text: String): SearchResponse
}

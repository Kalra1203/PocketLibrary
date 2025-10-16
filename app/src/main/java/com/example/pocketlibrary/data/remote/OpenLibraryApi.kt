package com.example.pocketlibrary.data.remote

import com.squareup.moshi.Json
import retrofit2.http.GET
import retrofit2.http.Query

data class OpenLibraryDoc(
    @Json(name = "key") val key: String?,
    @Json(name = "title") val title: String?,
    @Json(name = "author_name") val author_name: List<String>?,
    @Json(name = "first_publish_year") val first_publish_year: Int?,
    @Json(name = "cover_i") val cover_i: Int?
)

data class OpenLibrarySearchResponse(
    val docs: List<OpenLibraryDoc> = emptyList()
)

interface OpenLibraryApi {
    @GET("search.json")
    suspend fun search(
        @Query("q") q: String,
        @Query("limit") limit: Int = 20
    ): OpenLibrarySearchResponse
}

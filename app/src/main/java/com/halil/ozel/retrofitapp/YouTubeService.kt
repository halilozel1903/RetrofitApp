package com.halil.ozel.retrofitapp

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

/** The part of the YouTube Data API that this app uses. Retrofit writes the code for it. */
interface YouTubeService {
    @GET("playlists?part=snippet,contentDetails")
    suspend fun playlists(
        @Query("channelId") channelId: String,
        @Query("maxResults") limit: Int = 20,
        @Query("pageToken") page: String? = null,
    ): PlaylistPage

    companion object {
        private val json = Json { ignoreUnknownKeys = true }

        fun create(apiKey: String, baseUrl: String = "https://www.googleapis.com/youtube/v3/"): YouTubeService {
            // Adds the key to every request. A header does not end up in logs of addresses.
            val client = OkHttpClient.Builder()
                .addInterceptor { chain ->
                    chain.proceed(chain.request().newBuilder().header("X-Goog-Api-Key", apiKey).build())
                }
                .build()
            return Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
                .create(YouTubeService::class.java)
        }
    }
}

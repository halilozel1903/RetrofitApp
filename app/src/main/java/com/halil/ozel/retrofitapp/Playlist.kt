package com.halil.ozel.retrofitapp

import kotlinx.serialization.Serializable

@Serializable
data class PlaylistPage(val items: List<Playlist> = emptyList(), val nextPageToken: String? = null)

@Serializable
data class Playlist(val id: String, val snippet: Snippet, val contentDetails: Details = Details()) {
    @Serializable
    data class Snippet(
        val title: String,
        val channelTitle: String = "",
        val thumbnails: Map<String, Thumbnail> = emptyMap(),
    )

    @Serializable
    data class Thumbnail(val url: String, val width: Int = 0)

    @Serializable
    data class Details(val itemCount: Int = 0)

    val url: String get() = "https://www.youtube.com/playlist?list=$id"

    /** The widest picture. Not every playlist has every size. */
    val imageUrl: String? get() = snippet.thumbnails.values.maxByOrNull(Thumbnail::width)?.url
}

package com.halil.ozel.retrofitapp

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

/** The channel of Android Developers. */
private const val CHANNEL_ID = "UCVHFbqXqoYvEWM1Ddxl0QDg"

data class PlaylistsState(
    val playlists: List<Playlist> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val hasMore: Boolean = true,
)

class PlaylistsViewModel(
    private val apiKey: String = BuildConfig.YOUTUBE_API_KEY,
    private val service: YouTubeService = YouTubeService.create(apiKey),
) : ViewModel() {
    private val _state = MutableStateFlow(PlaylistsState())
    val state = _state.asStateFlow()

    private var nextPage: String? = null

    init {
        loadMore()
    }

    fun loadMore() {
        if (_state.value.isLoading || !_state.value.hasMore) return
        if (apiKey.isBlank()) {
            _state.update { it.copy(error = "Add YOUTUBE_API_KEY to local.properties and build the app again.") }
            return
        }
        _state.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            try {
                val page = service.playlists(CHANNEL_ID, page = nextPage)
                nextPage = page.nextPageToken
                _state.update {
                    it.copy(playlists = it.playlists + page.items, isLoading = false, hasMore = nextPage != null)
                }
            } catch (_: IOException) {
                _state.update { it.copy(isLoading = false, error = "No connection. Check the internet and try again.") }
            } catch (error: HttpException) {
                _state.update { it.copy(isLoading = false, error = message(error.code())) }
            }
        }
    }

    private fun message(status: Int) = when (status) {
        400, 401, 403 -> "YouTube refused the request. Check the key and its daily quota."
        else -> "YouTube answered with error $status."
    }
}

# Retrofit App

[![CI](https://github.com/halilozel1903/RetrofitApp/actions/workflows/ci.yml/badge.svg)](https://github.com/halilozel1903/RetrofitApp/actions/workflows/ci.yml)

![Retrofit in Kotlin](docs/retrofit-in-kotlin.jpg)

An Android app that shows the playlists of a YouTube channel. It is a small, complete example of [Retrofit](https://square.github.io/retrofit/) with coroutines, kotlinx.serialization and Jetpack Compose.

## Retrofit in three steps

**1. Describe the API as an interface.** Retrofit writes the code for it.

```kotlin
interface YouTubeService {
    @GET("playlists?part=snippet,contentDetails")
    suspend fun playlists(
        @Query("channelId") channelId: String,
        @Query("maxResults") limit: Int = 20,
        @Query("pageToken") page: String? = null,
    ): PlaylistPage
}
```

**2. Describe the answer as data classes.** Fields the app does not need can be left out.

**3. Call it from a coroutine.** A failed connection is an `IOException`, and an answer with an error is an `HttpException`.

The whole service is in [`YouTubeService`](app/src/main/java/com/halil/ozel/retrofitapp/YouTubeService.kt). [`PlaylistsViewModel`](app/src/main/java/com/halil/ozel/retrofitapp/PlaylistsViewModel.kt) loads the next page when the list comes to its end.

## Set up the API key

1. Turn on the YouTube Data API v3 in the [Google Cloud console](https://console.cloud.google.com/apis/library/youtube.googleapis.com) and create an API key.
2. Limit the key to that API.
3. Add it to `local.properties` in the root of the project. Git ignores this file, so the key stays on your computer:

   ```properties
   YOUTUBE_API_KEY=your_key
   ```

An environment variable with the same name works too. Without a key, the app starts and says what is missing. The [tests](app/src/test/java/com/halil/ozel/retrofitapp/YouTubeServiceTest.kt) use a local web server and need no key.

## Run it

Open the project in a current Android Studio and run the `app` configuration, or build it from the command line with JDK 21:

```bash
git clone https://github.com/halilozel1903/RetrofitApp.git
cd RetrofitApp
./gradlew installDebug
```

## Support

If this project helped you, you can [buy me a coffee](https://www.buymeacoffee.com/halilozel1903).

## License

MIT, see [LICENSE](LICENSE).

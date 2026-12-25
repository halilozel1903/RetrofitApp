package com.halil.ozel.retrofitapp

import kotlinx.coroutines.runBlocking
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import retrofit2.HttpException

class YouTubeServiceTest {
    private val server = MockWebServer()
    private lateinit var service: YouTubeService

    @Before
    fun start() {
        server.start()
        service = YouTubeService.create("test-key", server.url("/").toString())
    }

    @After
    fun stop() = server.close()

    @Test
    fun `asks for a page with the key in a header`() = runBlocking {
        server.enqueue(MockResponse(body = """{"items":[]}"""))

        service.playlists("channel", page = "abc")

        val request = server.takeRequest()
        assertEquals("test-key", request.headers["X-Goog-Api-Key"])
        assertEquals("channel", request.url.queryParameter("channelId"))
        assertEquals("abc", request.url.queryParameter("pageToken"))
        assertNull(request.url.queryParameter("key"))
    }

    @Test
    fun `reads playlists and picks the widest picture`() = runBlocking {
        server.enqueue(
            MockResponse(
                body = """{"kind":"youtube#playlistListResponse","nextPageToken":"n","items":[{"id":"PL1","snippet":
                    {"title":"Compose","thumbnails":{"high":{"url":"h","width":480},"default":{"url":"d","width":120}}},
                    "contentDetails":{"itemCount":7}}]}""",
            ),
        )

        val page = service.playlists("channel")

        assertEquals("n", page.nextPageToken)
        assertEquals("h", page.items.single().imageUrl)
        assertEquals(7, page.items.single().contentDetails.itemCount)
    }

    @Test
    fun `a refused key is an HttpException`() {
        server.enqueue(MockResponse(code = 403))

        val error = assertThrows(HttpException::class.java) { runBlocking { service.playlists("channel") } }
        assertEquals(403, error.code())
    }
}

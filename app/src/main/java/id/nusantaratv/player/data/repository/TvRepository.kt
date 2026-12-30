package id.nusantaratv.player.data.repository

import android.content.Context
import id.nusantaratv.player.data.local.TvPreferences
import id.nusantaratv.player.data.model.PlaylistSource
import id.nusantaratv.player.data.model.TvChannel
import id.nusantaratv.player.data.parser.M3uParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class TvRepository(private val context: Context) {

    val preferences = TvPreferences(context)

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    suspend fun loadLocalChannels(playlist: PlaylistSource): List<TvChannel> = withContext(Dispatchers.IO) {
        val raw = preferences.readPlaylistCache(playlist.id)
            ?: if (playlist.isDefault) readDefaultAsset() else ""
        mergeWithUserData(M3uParser.parse(raw))
    }

    suspend fun refreshPlaylist(playlist: PlaylistSource): Result<List<TvChannel>> = withContext(Dispatchers.IO) {
        runCatching {
            val request = Request.Builder()
                .url(playlist.url)
                .header("User-Agent", "NusantaraTV/1.0 (Android)")
                .build()

            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("Server mengembalikan kode ${response.code}")
                }
                val body = response.body?.string().orEmpty()
                if (body.isBlank() || (!body.contains("#EXTINF", ignoreCase = true) && !body.contains("http", ignoreCase = true))) {
                    error("Format playlist M3U tidak valid")
                }
                val parsed = M3uParser.parse(body)
                if (parsed.isEmpty()) {
                    error("Tidak ditemukan saluran yang dapat diputar dalam playlist ini")
                }
                preferences.savePlaylistCache(playlist.id, body)
                mergeWithUserData(parsed)
            }
        }
    }

    fun mergeWithUserData(parsedChannels: List<TvChannel>): List<TvChannel> {
        val favorites = preferences.getFavoriteIds()
        val custom = preferences.getCustomChannels()
        return (custom + parsedChannels).map { ch ->
            ch.copy(isFavorite = favorites.contains(ch.id))
        }
    }

    private fun readDefaultAsset(): String {
        return runCatching {
            context.assets.open("default_channels.m3u").bufferedReader().use { it.readText() }
        }.getOrDefault("")
    }
}

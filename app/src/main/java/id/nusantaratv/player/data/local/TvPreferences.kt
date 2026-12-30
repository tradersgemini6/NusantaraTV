package id.nusantaratv.player.data.local

import android.content.Context
import id.nusantaratv.player.data.model.PlaylistSource
import id.nusantaratv.player.data.model.TvChannel
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class TvPreferences(private val context: Context) {

    private val prefs = context.getSharedPreferences("nusantara_tv_prefs", Context.MODE_PRIVATE)

    fun getFavoriteIds(): Set<String> {
        return prefs.getStringSet(KEY_FAVORITES, emptySet())?.toSet() ?: emptySet()
    }

    fun toggleFavorite(channelId: String): Set<String> {
        val updated = getFavoriteIds().toMutableSet()
        if (!updated.add(channelId)) {
            updated.remove(channelId)
        }
        prefs.edit().putStringSet(KEY_FAVORITES, updated).apply()
        return updated
    }

    fun getRecentIds(): List<String> {
        val raw = prefs.getString(KEY_RECENT, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { id -> id.isNotBlank() } }
        }.getOrDefault(emptyList())
    }

    fun recordRecent(channelId: String): List<String> {
        val list = getRecentIds().toMutableList()
        list.remove(channelId)
        list.add(0, channelId)
        val trimmed = list.take(MAX_RECENT)
        val arr = JSONArray()
        trimmed.forEach { arr.put(it) }
        prefs.edit().putString(KEY_RECENT, arr.toString()).apply()
        return trimmed
    }

    fun clearRecent() {
        prefs.edit().remove(KEY_RECENT).apply()
    }

    fun isGridView(): Boolean = prefs.getBoolean(KEY_GRID_VIEW, true)

    fun setGridView(isGrid: Boolean) {
        prefs.edit().putBoolean(KEY_GRID_VIEW, isGrid).apply()
    }

    fun isHideGeoBlocked(): Boolean = prefs.getBoolean(KEY_HIDE_GEO, false)

    fun setHideGeoBlocked(hide: Boolean) {
        prefs.edit().putBoolean(KEY_HIDE_GEO, hide).apply()
    }

    fun getActivePlaylistId(): String {
        // One-time migration on v1.2.0 to drop cached DRM SCTV playlist & load fresh in-app channels
        if (!prefs.getBoolean(KEY_MIGRATED_V120, false)) {
            prefs.edit().putBoolean(KEY_MIGRATED_V120, true).apply()
            val dir = File(context.filesDir, "playlists")
            if (dir.exists()) {
                File(dir, "${PlaylistSource.DEFAULT_ID}.m3u").delete()
            }
            setActivePlaylistId(PlaylistSource.DEFAULT_ID)
            return PlaylistSource.DEFAULT_ID
        }
        return prefs.getString(KEY_ACTIVE_PLAYLIST, PlaylistSource.DEFAULT_ID)
            ?: PlaylistSource.DEFAULT_ID
    }

    fun setActivePlaylistId(id: String) {
        prefs.edit().putString(KEY_ACTIVE_PLAYLIST, id).apply()
    }

    fun getPlaylists(): List<PlaylistSource> {
        val presetIds = PlaylistSource.PRESETS.map { it.id }.toSet()
        val list = PlaylistSource.PRESETS.toMutableList()
        val raw = prefs.getString(KEY_CUSTOM_PLAYLISTS, null) ?: return list
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val id = obj.optString("id")
                val name = obj.optString("name")
                val url = obj.optString("url")
                if (id.isNotBlank() && name.isNotBlank() && url.isNotBlank() && id !in presetIds) {
                    list.add(PlaylistSource(id = id, name = name, url = url, isDefault = false))
                }
            }
        }
        return list
    }

    fun saveCustomPlaylists(allPlaylists: List<PlaylistSource>) {
        val presetIds = PlaylistSource.PRESETS.map { it.id }.toSet()
        val arr = JSONArray()
        allPlaylists.filterNot { it.isDefault || it.id in presetIds }.forEach { pl ->
            arr.put(
                JSONObject().apply {
                    put("id", pl.id)
                    put("name", pl.name)
                    put("url", pl.url)
                }
            )
        }
        prefs.edit().putString(KEY_CUSTOM_PLAYLISTS, arr.toString()).apply()
    }

    fun getCustomChannels(): List<TvChannel> {
        val raw = prefs.getString(KEY_CUSTOM_CHANNELS, null) ?: return emptyList()
        val results = mutableListOf<TvChannel>()
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val id = obj.optString("id")
                val name = obj.optString("name")
                val url = obj.optString("url")
                val category = obj.optString("category", "Lainnya")
                if (id.isNotBlank() && name.isNotBlank() && url.isNotBlank()) {
                    results.add(
                        TvChannel(
                            id = id,
                            name = name,
                            logoUrl = obj.optString("logo").takeIf { it.isNotBlank() },
                            category = category,
                            streamUrl = url,
                            isCustom = true,
                        )
                    )
                }
            }
        }
        return results
    }

    fun saveCustomChannels(channels: List<TvChannel>) {
        val arr = JSONArray()
        channels.forEach { ch ->
            arr.put(
                JSONObject().apply {
                    put("id", ch.id)
                    put("name", ch.name)
                    put("url", ch.streamUrl)
                    put("category", ch.category)
                    put("logo", ch.logoUrl.orEmpty())
                }
            )
        }
        prefs.edit().putString(KEY_CUSTOM_CHANNELS, arr.toString()).apply()
    }

    fun savePlaylistCache(playlistId: String, m3uContent: String) {
        val dir = File(context.filesDir, "playlists").apply { mkdirs() }
        val safeName = playlistId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        File(dir, "$safeName.m3u").writeText(m3uContent, Charsets.UTF_8)
        prefs.edit().putLong("cache_time_$safeName", System.currentTimeMillis()).apply()
    }

    fun readPlaylistCache(playlistId: String): String? {
        val safeName = playlistId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val file = File(context.filesDir, "playlists/$safeName.m3u")
        return if (file.exists() && file.length() > 20) file.readText(Charsets.UTF_8) else null
    }

    fun getLastUpdatedMillis(playlistId: String): Long {
        val safeName = playlistId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return prefs.getLong("cache_time_$safeName", 0L)
    }

    companion object {
        private const val KEY_FAVORITES = "favorite_ids"
        private const val KEY_RECENT = "recent_ids"
        private const val KEY_GRID_VIEW = "grid_view"
        private const val KEY_HIDE_GEO = "hide_geo_blocked"
        private const val KEY_ACTIVE_PLAYLIST = "active_playlist_id"
        private const val KEY_CUSTOM_PLAYLISTS = "custom_playlists"
        private const val KEY_CUSTOM_CHANNELS = "custom_channels"
        private const val KEY_MIGRATED_V120 = "migrated_v120_inapp_sctv_fix"
        private const val MAX_RECENT = 12
    }
}

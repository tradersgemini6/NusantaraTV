package id.nusantaratv.player.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.nusantaratv.player.data.model.PlaylistSource
import id.nusantaratv.player.data.model.TvChannel
import id.nusantaratv.player.data.repository.TvRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class TvUiState(
    val allChannels: List<TvChannel> = emptyList(),
    val recentIds: List<String> = emptyList(),
    val playlists: List<PlaylistSource> = listOf(PlaylistSource.DEFAULT),
    val activePlaylist: PlaylistSource = PlaylistSource.DEFAULT,
    val selectedCategory: String = CATEGORY_ALL,
    val searchQuery: String = "",
    val isGridView: Boolean = true,
    val hideGeoBlocked: Boolean = false,
    val isRefreshing: Boolean = false,
    val isInitialLoading: Boolean = true,
    val lastUpdatedMillis: Long = 0L,
    val statusMessage: String? = null,
    val activeChannel: TvChannel? = null,
    val activeWebMode: Boolean = false,
    val showPlaylistSheet: Boolean = false,
) {
    val visibleChannels: List<TvChannel>
        get() = allChannels.filter { ch ->
            if (hideGeoBlocked && ch.isGeoBlocked) return@filter false
            val matchesCategory = when (selectedCategory) {
                CATEGORY_ALL -> true
                CATEGORY_FAVORITE -> ch.isFavorite
                else -> ch.category.equals(selectedCategory, ignoreCase = true)
            }
            if (!matchesCategory) return@filter false
            val query = searchQuery.trim()
            if (query.isEmpty()) true
            else ch.name.contains(query, ignoreCase = true) ||
                ch.category.contains(query, ignoreCase = true)
        }

    val recentChannels: List<TvChannel>
        get() = recentIds.mapNotNull { id -> allChannels.find { it.id == id } }

    val availableCategories: List<String>
        get() {
            val base = mutableListOf(CATEGORY_ALL, CATEGORY_FAVORITE)
            val ordered = listOf("Nasional", "Berita", "Bisnis", "Hiburan", "Olahraga", "Religi", "Pendidikan", "Daerah", "Lainnya")
            val present = allChannels
                .filter { !hideGeoBlocked || !it.isGeoBlocked }
                .map { it.category }
                .toSet()
            base.addAll(ordered.filter { it in present })
            return base
        }

    companion object {
        const val CATEGORY_ALL = "Semua"
        const val CATEGORY_FAVORITE = "Favorit"
    }
}

class TvViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TvRepository(application.applicationContext)
    private val prefs = repository.preferences

    private val _uiState = MutableStateFlow(TvUiState())
    val uiState: StateFlow<TvUiState> = _uiState.asStateFlow()

    init {
        loadInitial()
    }

    private fun loadInitial() {
        val playlists = prefs.getPlaylists()
        val activeId = prefs.getActivePlaylistId()
        val activePlaylist = playlists.find { it.id == activeId } ?: PlaylistSource.DEFAULT
        val recentIds = prefs.getRecentIds()
        val isGrid = prefs.isGridView()
        val hideGeo = prefs.isHideGeoBlocked()

        _uiState.update {
            it.copy(
                playlists = playlists,
                activePlaylist = activePlaylist,
                recentIds = recentIds,
                isGridView = isGrid,
                hideGeoBlocked = hideGeo,
                lastUpdatedMillis = prefs.getLastUpdatedMillis(activePlaylist.id),
            )
        }

        viewModelScope.launch {
            val localChannels = repository.loadLocalChannels(activePlaylist)
            _uiState.update {
                it.copy(
                    allChannels = localChannels,
                    isInitialLoading = false,
                )
            }
            // Refresh silently in background if cache is older than 6 hours or empty
            val cacheAgeMs = System.currentTimeMillis() - prefs.getLastUpdatedMillis(activePlaylist.id)
            if (localChannels.isEmpty() || cacheAgeMs > 6L * 60L * 60L * 1000L) {
                refreshActivePlaylist(silent = localChannels.isNotEmpty())
            }
        }
    }

    fun refreshActivePlaylist(silent: Boolean = false) {
        val active = _uiState.value.activePlaylist
        if (_uiState.value.isRefreshing) return
        _uiState.update { it.copy(isRefreshing = true) }

        viewModelScope.launch {
            val result = repository.refreshPlaylist(active)
            result.onSuccess { channels ->
                _uiState.update {
                    it.copy(
                        allChannels = channels,
                        isRefreshing = false,
                        lastUpdatedMillis = prefs.getLastUpdatedMillis(active.id),
                        statusMessage = if (silent) null else "Berhasil memperbarui ${channels.size} saluran",
                    )
                }
            }.onFailure { err ->
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        statusMessage = if (silent) null else "Gagal memperbarui playlist: ${err.message ?: "Periksa koneksi internet"}",
                    )
                }
            }
        }
    }

    fun selectCategory(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun toggleGridView() {
        val newGrid = !_uiState.value.isGridView
        prefs.setGridView(newGrid)
        _uiState.update { it.copy(isGridView = newGrid) }
    }

    fun setHideGeoBlocked(hide: Boolean) {
        prefs.setHideGeoBlocked(hide)
        _uiState.update { it.copy(hideGeoBlocked = hide) }
    }

    fun toggleFavorite(channelId: String) {
        val favorites = prefs.toggleFavorite(channelId)
        _uiState.update { state ->
            state.copy(
                allChannels = state.allChannels.map { ch ->
                    ch.copy(isFavorite = favorites.contains(ch.id))
                },
                activeChannel = state.activeChannel?.let { active ->
                    if (active.id == channelId) active.copy(isFavorite = favorites.contains(channelId)) else active
                },
            )
        }
    }

    fun playChannel(channel: TvChannel) {
        val recent = prefs.recordRecent(channel.id)
        _uiState.update {
            it.copy(
                activeChannel = channel,
                activeWebMode = channel.isWebOnly,
                recentIds = recent,
            )
        }
    }

    fun switchToInAppWeb() {
        _uiState.update { state ->
            if (state.activeChannel?.officialWebUrl.isNullOrBlank()) state
            else state.copy(activeWebMode = true)
        }
    }

    fun closePlayer() {
        _uiState.update { it.copy(activeChannel = null, activeWebMode = false) }
    }

    fun playAdjacentChannel(offset: Int) {
        val state = _uiState.value
        val current = state.activeChannel ?: return
        val pool = state.visibleChannels.ifEmpty { state.allChannels }
        if (pool.isEmpty()) return
        val idx = pool.indexOfFirst { it.id == current.id }
        val nextIdx = if (idx < 0) 0 else (idx + offset + pool.size) % pool.size
        playChannel(pool[nextIdx])
    }

    fun setShowPlaylistSheet(show: Boolean) {
        _uiState.update { it.copy(showPlaylistSheet = show) }
    }

    fun selectPlaylist(playlist: PlaylistSource) {
        prefs.setActivePlaylistId(playlist.id)
        _uiState.update {
            it.copy(
                activePlaylist = playlist,
                selectedCategory = TvUiState.CATEGORY_ALL,
                lastUpdatedMillis = prefs.getLastUpdatedMillis(playlist.id),
            )
        }
        viewModelScope.launch {
            val local = repository.loadLocalChannels(playlist)
            _uiState.update { it.copy(allChannels = local) }
            refreshActivePlaylist(silent = false)
        }
    }

    fun addPlaylist(name: String, url: String) {
        val cleanName = name.trim()
        val cleanUrl = url.trim()
        if (cleanName.isBlank() || (!cleanUrl.startsWith("http://", true) && !cleanUrl.startsWith("https://", true))) {
            _uiState.update { it.copy(statusMessage = "Nama dan URL http/https playlist wajib diisi") }
            return
        }
        val newPlaylist = PlaylistSource(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            url = cleanUrl,
            isDefault = false,
        )
        val updated = _uiState.value.playlists + newPlaylist
        prefs.saveCustomPlaylists(updated)
        _uiState.update { it.copy(playlists = updated) }
        selectPlaylist(newPlaylist)
    }

    fun deletePlaylist(playlist: PlaylistSource) {
        if (PlaylistSource.PRESETS.any { it.id == playlist.id }) return
        val updated = _uiState.value.playlists.filterNot { it.id == playlist.id }
        prefs.saveCustomPlaylists(updated)
        _uiState.update { it.copy(playlists = updated) }
        if (_uiState.value.activePlaylist.id == playlist.id) {
            selectPlaylist(PlaylistSource.DEFAULT)
        }
    }

    fun addCustomChannel(name: String, streamUrl: String, category: String) {
        val cleanName = name.trim()
        val cleanUrl = streamUrl.trim()
        if (cleanName.isBlank() || (!cleanUrl.startsWith("http://", true) && !cleanUrl.startsWith("https://", true))) {
            _uiState.update { it.copy(statusMessage = "Nama saluran dan URL stream http/https wajib diisi") }
            return
        }
        val newChannel = TvChannel(
            id = "ch_custom_${UUID.randomUUID().toString().take(8)}",
            name = cleanName,
            logoUrl = null,
            category = category.ifBlank { "Lainnya" },
            streamUrl = cleanUrl,
            isCustom = true,
        )
        val currentCustom = prefs.getCustomChannels()
        prefs.saveCustomChannels(listOf(newChannel) + currentCustom)
        val merged = listOf(newChannel) + _uiState.value.allChannels
        _uiState.update {
            it.copy(
                allChannels = merged,
                statusMessage = "Saluran \"$cleanName\" ditambahkan",
            )
        }
    }

    fun deleteCustomChannel(channel: TvChannel) {
        if (!channel.isCustom) return
        val updatedCustom = prefs.getCustomChannels().filterNot { it.id == channel.id }
        prefs.saveCustomChannels(updatedCustom)
        _uiState.update { state ->
            state.copy(
                allChannels = state.allChannels.filterNot { it.id == channel.id },
                activeChannel = if (state.activeChannel?.id == channel.id) null else state.activeChannel,
                statusMessage = "Saluran \"${channel.name}\" dihapus",
            )
        }
    }

    fun clearWatchHistory() {
        prefs.clearRecent()
        _uiState.update {
            it.copy(
                recentIds = emptyList(),
                statusMessage = "Riwayat tontonan dibersihkan",
            )
        }
    }

    fun consumeStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }
}

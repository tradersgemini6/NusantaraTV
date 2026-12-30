package id.nusantaratv.player

import android.app.PictureInPictureParams
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import id.nusantaratv.player.ui.home.HomeScreen
import id.nusantaratv.player.ui.home.TvViewModel
import id.nusantaratv.player.ui.player.PlayerScreen
import id.nusantaratv.player.ui.player.WebPlayerScreen
import id.nusantaratv.player.ui.settings.PlaylistSheet
import id.nusantaratv.player.ui.theme.NusantaraTvTheme

class MainActivity : ComponentActivity() {

    private val viewModel: TvViewModel by viewModels()
    private var isInPipMode by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            NusantaraTvTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                val activeChannel = uiState.activeChannel
                val channelPool = uiState.visibleChannels.ifEmpty { uiState.allChannels }

                if (activeChannel != null) {
                    val useWebPlayer = (activeChannel.isWebOnly || uiState.activeWebMode) &&
                        !activeChannel.officialWebUrl.isNullOrBlank()

                    if (useWebPlayer) {
                        WebPlayerScreen(
                            title = activeChannel.name,
                            url = activeChannel.officialWebUrl.orEmpty(),
                            logoUrl = activeChannel.logoUrl,
                            initials = activeChannel.initials,
                            category = activeChannel.category,
                            isFavorite = activeChannel.isFavorite,
                            channels = channelPool,
                            currentChannelId = activeChannel.id,
                            onBack = { viewModel.closePlayer() },
                            onToggleFavorite = { viewModel.toggleFavorite(activeChannel.id) },
                            onSelectChannel = { viewModel.playChannel(it) },
                            onPrevChannel = { viewModel.playAdjacentChannel(-1) },
                            onNextChannel = { viewModel.playAdjacentChannel(1) },
                        )
                    } else {
                        PlayerScreen(
                            channel = activeChannel,
                            channels = channelPool,
                            isInPipMode = isInPipMode,
                            onBack = { viewModel.closePlayer() },
                            onSelectChannel = { viewModel.playChannel(it) },
                            onPrevChannel = { viewModel.playAdjacentChannel(-1) },
                            onNextChannel = { viewModel.playAdjacentChannel(1) },
                            onToggleFavorite = { viewModel.toggleFavorite(it) },
                            onEnterPip = { enterPipIfSupported() },
                            onOpenInAppWeb = { viewModel.switchToInAppWeb() },
                        )
                    }
                } else {
                    HomeScreen(
                        uiState = uiState,
                        onSelectCategory = { viewModel.selectCategory(it) },
                        onSearchChange = { viewModel.updateSearchQuery(it) },
                        onToggleGridView = { viewModel.toggleGridView() },
                        onRefresh = { viewModel.refreshActivePlaylist(silent = false) },
                        onPlayChannel = { viewModel.playChannel(it) },
                        onToggleFavorite = { viewModel.toggleFavorite(it) },
                        onDeleteCustomChannel = { viewModel.deleteCustomChannel(it) },
                        onOpenSettings = { viewModel.setShowPlaylistSheet(true) },
                        onConsumeMessage = { viewModel.consumeStatusMessage() },
                    )

                    if (uiState.showPlaylistSheet) {
                        PlaylistSheet(
                            uiState = uiState,
                            onDismiss = { viewModel.setShowPlaylistSheet(false) },
                            onSelectPlaylist = { viewModel.selectPlaylist(it) },
                            onAddPlaylist = { name, url -> viewModel.addPlaylist(name, url) },
                            onDeletePlaylist = { viewModel.deletePlaylist(it) },
                            onAddCustomChannel = { name, url, cat -> viewModel.addCustomChannel(name, url, cat) },
                            onToggleHideGeo = { viewModel.setHideGeoBlocked(it) },
                            onClearHistory = { viewModel.clearWatchHistory() },
                        )
                    }
                }
            }
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        val state = viewModel.uiState.value
        if (state.activeChannel != null && !state.activeWebMode && !state.activeChannel.isWebOnly) {
            enterPipIfSupported()
        }
    }

    override fun onPictureInPictureModeChanged(
        isInPictureInPictureMode: Boolean,
        newConfig: Configuration,
    ) {
        super.onPictureInPictureModeChanged(isInPictureInPictureMode, newConfig)
        isInPipMode = isInPictureInPictureMode
    }

    private fun enterPipIfSupported() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching {
                val params = PictureInPictureParams.Builder()
                    .setAspectRatio(Rational(16, 9))
                    .build()
                enterPictureInPictureMode(params)
            }
        }
    }
}

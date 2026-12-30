package id.nusantaratv.player.ui.player

import android.app.Activity
import android.content.pm.ActivityInfo
import android.view.ViewGroup
import android.view.WindowManager
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SignalWifiOff
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.Tracks
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import id.nusantaratv.player.data.model.TvChannel
import id.nusantaratv.player.ui.components.ChannelLogo
import id.nusantaratv.player.ui.theme.CrimsonAccent
import id.nusantaratv.player.ui.theme.GoldFavorite
import id.nusantaratv.player.ui.theme.LiveEmerald
import id.nusantaratv.player.ui.theme.ObsidianBg
import id.nusantaratv.player.ui.theme.SurfaceCard
import id.nusantaratv.player.ui.theme.TextPrimary
import id.nusantaratv.player.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import okhttp3.OkHttpClient
import okhttp3.Protocol
import java.util.concurrent.TimeUnit

private val RESIZE_MODES = listOf(
    AspectRatioFrameLayout.RESIZE_MODE_FIT to "Normal",
    AspectRatioFrameLayout.RESIZE_MODE_FILL to "Penuh",
    AspectRatioFrameLayout.RESIZE_MODE_ZOOM to "Zoom",
)

private const val DEFAULT_USER_AGENT =
    "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    channel: TvChannel,
    channels: List<TvChannel>,
    isInPipMode: Boolean,
    onBack: () -> Unit,
    onSelectChannel: (TvChannel) -> Unit,
    onPrevChannel: () -> Unit,
    onNextChannel: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onEnterPip: () -> Unit,
    onOpenInAppWeb: () -> Unit,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val lifecycleOwner = LocalLifecycleOwner.current

    val sources = remember(channel.id, channel.streamUrl, channel.backupSources) {
        channel.allSources
    }

    var sourceIndex by remember(channel.id) { mutableIntStateOf(0) }
    var useHttp11Fallback by remember(channel.id) { mutableStateOf(false) }
    var isBuffering by remember(channel.id) { mutableStateOf(true) }
    var statusNotice by remember(channel.id) { mutableStateOf<String?>(null) }
    var errorMessage by remember(channel.id) { mutableStateOf<String?>(null) }
    var controlsVisible by remember { mutableStateOf(true) }
    var showChannelDrawer by remember { mutableStateOf(false) }
    var isFullscreen by remember { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(false) }
    var resizeIndex by remember { mutableIntStateOf(0) }
    var retryToken by remember(channel.id) { mutableIntStateOf(0) }
    var hasVideoTrack by remember(channel.id) { mutableStateOf(false) }
    var hasAudioTrack by remember(channel.id) { mutableStateOf(false) }
    var streamResolution by remember(channel.id) { mutableStateOf<String?>(null) }
    var failedSourceCount by remember(channel.id) { mutableIntStateOf(0) }

    val okHttpDefault = remember {
        OkHttpClient.Builder()
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .retryOnConnectionFailure(true)
            .build()
    }

    val okHttpHttp11 = remember {
        OkHttpClient.Builder()
            .protocols(listOf(Protocol.HTTP_1_1))
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .followRedirects(true)
            .followSslRedirects(true)
            .retryOnConnectionFailure(true)
            .build()
    }

    val trackSelector = remember {
        DefaultTrackSelector(context).apply {
            setParameters(
                buildUponParameters()
                    .setForceLowestBitrate(false)
                    .setPreferredAudioLanguages("id", "en")
            )
        }
    }

    val exoPlayer = remember {
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(12_000, 45_000, 2_000, 4_000)
            .build()

        ExoPlayer.Builder(context)
            .setTrackSelector(trackSelector)
            .setLoadControl(loadControl)
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(C.AUDIO_CONTENT_TYPE_MOVIE)
                    .setUsage(C.USAGE_MEDIA)
                    .build(),
                true,
            )
            .build()
            .apply {
                playWhenReady = true
                volume = 1f
            }
    }

    fun tryNextSourceOrFail(reason: String) {
        if (!useHttp11Fallback) {
            // Try HTTP/1.1 first for CDNs with HTTP/2 PROTOCOL_ERROR (e.g., detik/transmedia)
            useHttp11Fallback = true
            statusNotice = "Mencoba koneksi kompatibel (HTTP/1.1)..."
            retryToken++
            return
        }
        val nextFailed = failedSourceCount + 1
        failedSourceCount = nextFailed
        if (sources.size > 1 && nextFailed < sources.size) {
            useHttp11Fallback = false
            sourceIndex = (sourceIndex + 1) % sources.size
            statusNotice = "Beralih ke server cadangan (${sourceIndex + 1}/${sources.size})..."
            retryToken++
        } else {
            isBuffering = false
            statusNotice = null
            errorMessage = reason
        }
    }

    // Load stream whenever channel, mirror index, HTTP mode, or retry changes
    LaunchedEffect(channel.id, sourceIndex, useHttp11Fallback, retryToken) {
        val activeSource = sources.getOrElse(sourceIndex) { sources.first() }
        isBuffering = true
        errorMessage = null
        hasVideoTrack = false
        hasAudioTrack = false
        streamResolution = null

        val headers = mutableMapOf(
            "Accept" to "*/*",
            "Accept-Language" to "id-ID,id;q=0.9,en-US;q=0.8,en;q=0.7",
        )
        if (!activeSource.referrer.isNullOrBlank()) {
            headers["Referer"] = activeSource.referrer
        }
        if (!activeSource.origin.isNullOrBlank()) {
            headers["Origin"] = activeSource.origin
        }

        val ua = activeSource.userAgent?.takeIf { it.isNotBlank() } ?: DEFAULT_USER_AGENT
        val client = if (useHttp11Fallback) okHttpHttp11 else okHttpDefault

        val dataSourceFactory = OkHttpDataSource.Factory(client)
            .setUserAgent(ua)
            .setDefaultRequestProperties(headers)

        val liveConfig = MediaItem.LiveConfiguration.Builder()
            .setTargetOffsetMs(6_000L)
            .build()

        val mediaItemBuilder = MediaItem.Builder()
            .setUri(activeSource.url)
            .setLiveConfiguration(liveConfig)

        val isHls = activeSource.url.contains(".m3u8", ignoreCase = true) ||
            activeSource.url.contains("hls", ignoreCase = true) ||
            activeSource.url.contains("smil:", ignoreCase = true)

        val mediaSource = if (isHls) {
            mediaItemBuilder.setMimeType(MimeTypes.APPLICATION_M3U8)
            HlsMediaSource.Factory(dataSourceFactory)
                .setAllowChunklessPreparation(false)
                .createMediaSource(mediaItemBuilder.build())
        } else {
            DefaultMediaSourceFactory(dataSourceFactory)
                .createMediaSource(mediaItemBuilder.build())
        }

        exoPlayer.stop()
        exoPlayer.clearMediaItems()
        exoPlayer.volume = if (isMuted) 0f else 1f
        exoPlayer.setMediaSource(mediaSource)
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

    // Stall watchdog: if buffering lasts >12s with no error, auto-failover to next server
    LaunchedEffect(isBuffering, errorMessage, sourceIndex, useHttp11Fallback, retryToken) {
        if (isBuffering && errorMessage == null) {
            delay(12_000L)
            if (isBuffering && errorMessage == null) {
                tryNextSourceOrFail("Server terlalu lama merespons. Silakan coba lagi atau pilih saluran lain.")
            }
        }
    }

    // Clear temporary failover notice after a few seconds once playing
    LaunchedEffect(statusNotice, isBuffering) {
        if (statusNotice != null && !isBuffering) {
            delay(2_500L)
            statusNotice = null
        }
    }

    // Listener for buffering, video+audio tracks, and automatic mirror failover
    DisposableEffect(exoPlayer, channel.id, sources) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                when (playbackState) {
                    Player.STATE_BUFFERING -> isBuffering = true
                    Player.STATE_READY -> {
                        isBuffering = false
                        errorMessage = null
                        failedSourceCount = 0
                    }
                    Player.STATE_ENDED -> {
                        tryNextSourceOrFail("Siaran berakhir atau terputus dari server.")
                    }
                    Player.STATE_IDLE -> Unit
                }
            }

            override fun onTracksChanged(tracks: Tracks) {
                var foundVideo = false
                var foundAudio = false
                for (group in tracks.groups) {
                    if (group.isSelected) {
                        when (group.type) {
                            C.TRACK_TYPE_VIDEO -> foundVideo = true
                            C.TRACK_TYPE_AUDIO -> foundAudio = true
                        }
                    }
                }
                hasVideoTrack = foundVideo
                hasAudioTrack = foundAudio
            }

            override fun onVideoSizeChanged(videoSize: VideoSize) {
                if (videoSize.width > 0 && videoSize.height > 0) {
                    streamResolution = "${videoSize.height}p"
                    hasVideoTrack = true
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                val friendlyReason = when {
                    channel.isGeoBlocked ->
                        "Saluran ini kemungkinan dibatasi wilayah (geo-blocked) atau server sedang penuh."
                    error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED ||
                        error.errorCode == PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ->
                        "Koneksi ke server siaran terputus atau waktu habis."
                    error.errorCode == PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS ->
                        "Server siaran sedang tidak tersedia (HTTP error)."
                    else ->
                        "Saluran sedang offline atau format siaran tidak didukung perangkat."
                }
                tryNextSourceOrFail(friendlyReason)
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            exoPlayer.removeListener(listener)
        }
    }

    // Release player once when leaving PlayerScreen
    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    // Lifecycle awareness (pause when backgrounded unless in PiP)
    DisposableEffect(lifecycleOwner, isInPipMode) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    if (activity?.isInPictureInPictureMode != true) {
                        exoPlayer.playWhenReady = false
                    }
                }
                Lifecycle.Event.ON_START -> {
                    exoPlayer.playWhenReady = true
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Keep screen on & handle immersive fullscreen orientation
    DisposableEffect(activity, isFullscreen) {
        val window = activity?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, window.decorView)
            if (isFullscreen) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                controller.hide(WindowInsetsCompat.Type.systemBars())
            } else {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                controller.show(WindowInsetsCompat.Type.systemBars())
            }
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            if (activity != null) {
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                WindowCompat.getInsetsController(activity.window, activity.window.decorView)
                    .show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    // Auto-hide controls while playing
    LaunchedEffect(controlsVisible, isBuffering, errorMessage, showChannelDrawer) {
        if (controlsVisible && !isBuffering && errorMessage == null && !showChannelDrawer) {
            delay(4500L)
            controlsVisible = false
        }
    }

    BackHandler {
        when {
            showChannelDrawer -> showChannelDrawer = false
            isFullscreen -> isFullscreen = false
            else -> onBack()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                if (!isInPipMode) {
                    if (showChannelDrawer) {
                        showChannelDrawer = false
                    } else {
                        controlsVisible = !controlsVisible
                    }
                }
            },
    ) {
        // Video surface
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                    keepScreenOn = true
                    layoutParams = FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                    )
                }
            },
            update = { view ->
                view.resizeMode = RESIZE_MODES[resizeIndex].first
            },
            modifier = Modifier.fillMaxSize(),
        )

        // Buffering indicator
        if (isBuffering && errorMessage == null) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        color = CrimsonAccent,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(44.dp),
                    )
                    if (!isInPipMode) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = statusNotice ?: "Memuat siaran ${channel.name}...",
                            color = TextPrimary,
                            fontSize = 13.sp,
                        )
                    }
                }
            }
        }

        // Brief failover pill when already ready
        if (!isBuffering && statusNotice != null && !isInPipMode && errorMessage == null) {
            Surface(
                color = Color.Black.copy(alpha = 0.72f),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 68.dp),
            ) {
                Text(
                    text = statusNotice.orEmpty(),
                    color = GoldFavorite,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                )
            }
        }

        // Error overlay
        if (errorMessage != null && !isInPipMode) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(ObsidianBg.copy(alpha = 0.90f)),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 32.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SignalWifiOff,
                        contentDescription = null,
                        tint = CrimsonAccent,
                        modifier = Modifier.size(52.dp),
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Gagal Memutar Siaran",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = errorMessage.orEmpty(),
                        color = TextSecondary,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = {
                                failedSourceCount = 0
                                useHttp11Fallback = false
                                sourceIndex = 0
                                retryToken++
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonAccent),
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Coba Lagi")
                        }
                        OutlinedButton(onClick = onNextChannel) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Berikutnya", color = TextPrimary)
                        }
                    }
                    if (!channel.officialWebUrl.isNullOrBlank()) {
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(onClick = onOpenInAppWeb) {
                            Icon(Icons.Rounded.Language, contentDescription = null, tint = GoldFavorite, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Buka Pemutar Web In-App", color = GoldFavorite)
                        }
                    }
                }
            }
        }

        // Sleek Player Overlay Controls
        AnimatedVisibility(
            visible = controlsVisible && !isInPipMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize(),
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                // Top gradient bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.85f), Color.Transparent)
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = {
                        if (isFullscreen) isFullscreen = false else onBack()
                    }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Kembali",
                            tint = Color.White,
                        )
                    }

                    ChannelLogo(
                        name = channel.name,
                        initials = channel.initials,
                        logoUrl = channel.logoUrl,
                        modifier = Modifier.size(38.dp),
                        cornerRadius = 8.dp,
                        fontSize = 12.sp,
                    )

                    Spacer(Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = channel.name,
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(if (errorMessage == null) LiveEmerald else CrimsonAccent),
                            )
                            Text(
                                text = "LIVE • ${channel.category}",
                                color = Color.White.copy(alpha = 0.8f),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                            )
                            val badgeText = buildString {
                                val res = streamResolution ?: channel.quality
                                if (!res.isNullOrBlank()) append(res)
                                if (hasVideoTrack && hasAudioTrack) {
                                    if (isNotEmpty()) append(" • ")
                                    append("V+A")
                                }
                            }
                            if (badgeText.isNotBlank()) {
                                Surface(
                                    color = if (hasVideoTrack && hasAudioTrack) LiveEmerald.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(4.dp),
                                ) {
                                    Text(
                                        text = badgeText,
                                        color = Color.White,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                    )
                                }
                            }
                        }
                    }

                    if (!channel.officialWebUrl.isNullOrBlank()) {
                        IconButton(onClick = onOpenInAppWeb) {
                            Icon(
                                imageVector = Icons.Rounded.Language,
                                contentDescription = "Mode Web In-App",
                                tint = LiveEmerald,
                            )
                        }
                    }

                    IconButton(onClick = { onToggleFavorite(channel.id) }) {
                        Icon(
                            imageVector = if (channel.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorit",
                            tint = if (channel.isFavorite) GoldFavorite else Color.White,
                        )
                    }

                    IconButton(onClick = { showChannelDrawer = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.FormatListBulleted,
                            contentDescription = "Daftar Saluran",
                            tint = Color.White,
                        )
                    }
                }

                // Bottom gradient controls
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f))
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        IconButton(onClick = onPrevChannel) {
                            Icon(
                                Icons.Rounded.SkipPrevious,
                                contentDescription = "Saluran Sebelumnya",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        IconButton(onClick = {
                            failedSourceCount = 0
                            retryToken++
                        }) {
                            Icon(
                                Icons.Rounded.Refresh,
                                contentDescription = "Muat Ulang",
                                tint = Color.White,
                            )
                        }
                        IconButton(onClick = onNextChannel) {
                            Icon(
                                Icons.Rounded.SkipNext,
                                contentDescription = "Saluran Berikutnya",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp),
                            )
                        }

                        if (sources.size > 1) {
                            Spacer(Modifier.width(4.dp))
                            Surface(
                                color = Color.White.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.clickable {
                                    failedSourceCount = 0
                                    useHttp11Fallback = false
                                    sourceIndex = (sourceIndex + 1) % sources.size
                                    statusNotice = "Server ${sourceIndex + 1}/${sources.size}"
                                },
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        Icons.Rounded.Dns,
                                        contentDescription = "Ganti Server",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = "S${sourceIndex + 1}/${sources.size}",
                                        color = Color.White,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        IconButton(onClick = {
                            isMuted = !isMuted
                            exoPlayer.volume = if (isMuted) 0f else 1f
                        }) {
                            Icon(
                                imageVector = if (isMuted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = "Suara",
                                tint = Color.White,
                            )
                        }

                        Surface(
                            color = Color.White.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.clickable {
                                resizeIndex = (resizeIndex + 1) % RESIZE_MODES.size
                            },
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    Icons.Rounded.AspectRatio,
                                    contentDescription = "Rasio",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp),
                                )
                                Text(
                                    text = RESIZE_MODES[resizeIndex].second,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            }
                        }

                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                            IconButton(onClick = onEnterPip) {
                                Icon(
                                    Icons.Rounded.PictureInPictureAlt,
                                    contentDescription = "Picture-in-Picture",
                                    tint = Color.White,
                                )
                            }
                        }

                        IconButton(onClick = { isFullscreen = !isFullscreen }) {
                            Icon(
                                imageVector = if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                contentDescription = "Layar Penuh",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }
            }
        }

        // Slide-over quick channel switcher drawer
        AnimatedVisibility(
            visible = showChannelDrawer && !isInPipMode,
            enter = slideInHorizontally(initialOffsetX = { it }),
            exit = slideOutHorizontally(targetOffsetX = { it }),
            modifier = Modifier.align(Alignment.CenterEnd),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .widthIn(min = 260.dp, max = 320.dp)
                    .background(ObsidianBg.copy(alpha = 0.95f))
                    .statusBarsPadding()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Ganti Saluran (${channels.size})",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                    )
                    IconButton(onClick = { showChannelDrawer = false }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Tutup", tint = TextSecondary)
                    }
                }

                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    items(channels, key = { it.id }) { item ->
                        val isCurrent = item.id == channel.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isCurrent) CrimsonAccent.copy(alpha = 0.22f) else SurfaceCard
                                )
                                .clickable {
                                    onSelectChannel(item)
                                    showChannelDrawer = false
                                }
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            ChannelLogo(
                                name = item.name,
                                initials = item.initials,
                                logoUrl = item.logoUrl,
                                modifier = Modifier.size(34.dp),
                                cornerRadius = 6.dp,
                                fontSize = 11.sp,
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.name,
                                    color = if (isCurrent) Color.White else TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = buildString {
                                        append(item.category)
                                        if (item.backupSources.isNotEmpty()) {
                                            append(" • ${item.allSources.size} server")
                                        }
                                    },
                                    color = TextSecondary,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                )
                            }
                            if (isCurrent) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(LiveEmerald),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

package id.nusantaratv.player.ui.home

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.nusantaratv.player.data.model.TvChannel
import id.nusantaratv.player.ui.components.ChannelLogo
import id.nusantaratv.player.ui.theme.CrimsonAccent
import id.nusantaratv.player.ui.theme.GoldFavorite
import id.nusantaratv.player.ui.theme.LiveEmerald
import id.nusantaratv.player.ui.theme.ObsidianBg
import id.nusantaratv.player.ui.theme.SurfaceBorder
import id.nusantaratv.player.ui.theme.SurfaceCard
import id.nusantaratv.player.ui.theme.SurfaceElevated
import id.nusantaratv.player.ui.theme.TextMuted
import id.nusantaratv.player.ui.theme.TextPrimary
import id.nusantaratv.player.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    uiState: TvUiState,
    onSelectCategory: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleGridView: () -> Unit,
    onRefresh: () -> Unit,
    onPlayChannel: (TvChannel) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDeleteCustomChannel: (TvChannel) -> Unit,
    onOpenSettings: () -> Unit,
    onConsumeMessage: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var searchExpanded by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.statusMessage) {
        val msg = uiState.statusMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        onConsumeMessage()
    }

    Scaffold(
        containerColor = ObsidianBg,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            // Header bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(listOf(CrimsonAccent, Color(0xFF991B1B)))
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LiveTv,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Nusantara TV",
                        color = TextPrimary,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(LiveEmerald),
                        )
                        Text(
                            text = "${uiState.visibleChannels.size} saluran gratis • ${uiState.activePlaylist.name}",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                IconButton(onClick = { searchExpanded = !searchExpanded; if (!searchExpanded) onSearchChange("") }) {
                    Icon(
                        imageVector = if (searchExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                        contentDescription = "Cari",
                        tint = TextPrimary,
                    )
                }
                IconButton(onClick = onToggleGridView) {
                    Icon(
                        imageVector = if (uiState.isGridView) Icons.AutoMirrored.Rounded.ViewList else Icons.Rounded.GridView,
                        contentDescription = "Ubah Tampilan",
                        tint = TextPrimary,
                    )
                }
                IconButton(onClick = onRefresh, enabled = !uiState.isRefreshing) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Segarkan Playlist",
                        tint = if (uiState.isRefreshing) TextMuted else TextPrimary,
                    )
                }
                IconButton(onClick = onOpenSettings) {
                    Icon(
                        imageVector = Icons.Rounded.Settings,
                        contentDescription = "Playlist & Pengaturan",
                        tint = TextPrimary,
                    )
                }
            }

            // Refresh indicator
            if (uiState.isRefreshing) {
                LinearProgressIndicator(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp),
                    color = CrimsonAccent,
                    trackColor = SurfaceElevated,
                )
            }

            // Expandable Search bar
            AnimatedVisibility(visible = searchExpanded) {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Cari saluran TV (mis. TVRI, CNN, Kompas...)", fontSize = 13.sp, color = TextMuted) },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = TextSecondary) },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Hapus", tint = TextSecondary)
                            }
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CrimsonAccent,
                        unfocusedBorderColor = SurfaceBorder,
                        focusedContainerColor = SurfaceCard,
                        unfocusedContainerColor = SurfaceCard,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                )
            }

            // Category chips
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(uiState.availableCategories, key = { it }) { category ->
                    val selected = category == uiState.selectedCategory
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectCategory(category) },
                        label = {
                            Text(
                                text = category,
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            )
                        },
                        leadingIcon = if (category == TvUiState.CATEGORY_FAVORITE) {
                            {
                                Icon(
                                    Icons.Rounded.Favorite,
                                    contentDescription = null,
                                    modifier = Modifier.size(15.dp),
                                    tint = if (selected) Color.White else GoldFavorite,
                                )
                            }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SurfaceCard,
                            labelColor = TextSecondary,
                            selectedContainerColor = CrimsonAccent,
                            selectedLabelColor = Color.White,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = SurfaceBorder,
                            selectedBorderColor = CrimsonAccent,
                        ),
                    )
                }
            }

            // Body content
            when {
                uiState.isInitialLoading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = CrimsonAccent)
                    }
                }

                uiState.visibleChannels.isEmpty() -> {
                    EmptyState(
                        selectedCategory = uiState.selectedCategory,
                        searchQuery = uiState.searchQuery,
                        onReset = {
                            onSelectCategory(TvUiState.CATEGORY_ALL)
                            onSearchChange("")
                        },
                    )
                }

                uiState.isGridView -> {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 156.dp),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        // Show Recently Watched strip when browsing All without search
                        if (uiState.recentChannels.isNotEmpty() &&
                            uiState.selectedCategory == TvUiState.CATEGORY_ALL &&
                            uiState.searchQuery.isBlank()
                        ) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                RecentChannelsRow(
                                    recentChannels = uiState.recentChannels,
                                    onPlayChannel = onPlayChannel,
                                )
                            }
                        }

                        // Highlight Banner for first national channel
                        if (uiState.selectedCategory == TvUiState.CATEGORY_ALL &&
                            uiState.searchQuery.isBlank() &&
                            uiState.visibleChannels.isNotEmpty()
                        ) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                FeaturedBanner(
                                    channel = uiState.visibleChannels.first(),
                                    onPlay = { onPlayChannel(uiState.visibleChannels.first()) },
                                )
                            }
                        }

                        // Official free web portals for token-gated national broadcasters
                        if ((uiState.selectedCategory == TvUiState.CATEGORY_ALL ||
                                uiState.selectedCategory == "Nasional") &&
                            uiState.searchQuery.isBlank()
                        ) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                OfficialPortalsRow()
                            }
                        }

                        items(uiState.visibleChannels, key = { it.id }) { channel ->
                            ChannelGridCard(
                                channel = channel,
                                onClick = { onPlayChannel(channel) },
                                onToggleFavorite = { onToggleFavorite(channel.id) },
                                onDeleteCustom = if (channel.isCustom) ({ onDeleteCustomChannel(channel) }) else null,
                            )
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        if (uiState.recentChannels.isNotEmpty() &&
                            uiState.selectedCategory == TvUiState.CATEGORY_ALL &&
                            uiState.searchQuery.isBlank()
                        ) {
                            item {
                                RecentChannelsRow(
                                    recentChannels = uiState.recentChannels,
                                    onPlayChannel = onPlayChannel,
                                )
                            }
                        }

                        if ((uiState.selectedCategory == TvUiState.CATEGORY_ALL ||
                                uiState.selectedCategory == "Nasional") &&
                            uiState.searchQuery.isBlank()
                        ) {
                            item {
                                OfficialPortalsRow()
                            }
                        }

                        items(uiState.visibleChannels, key = { it.id }) { channel ->
                            ChannelListRow(
                                channel = channel,
                                onClick = { onPlayChannel(channel) },
                                onToggleFavorite = { onToggleFavorite(channel.id) },
                                onDeleteCustom = if (channel.isCustom) ({ onDeleteCustomChannel(channel) }) else null,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FeaturedBanner(
    channel: TvChannel,
    onPlay: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onPlay),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, CrimsonAccent.copy(alpha = 0.45f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF2B0E14), SurfaceCard, Color(0xFF131D2E))
                    )
                )
                .padding(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ChannelLogo(
                    name = channel.name,
                    initials = channel.initials,
                    logoUrl = channel.logoUrl,
                    modifier = Modifier.size(64.dp),
                    cornerRadius = 14.dp,
                    fontSize = 18.sp,
                )
                Spacer(Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Surface(
                            color = CrimsonAccent,
                            shape = RoundedCornerShape(4.dp),
                        ) {
                            Text(
                                text = "SIARAN LANGSUNG",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                        if (!channel.quality.isNullOrBlank()) {
                            Text(
                                text = channel.quality,
                                color = GoldFavorite,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = channel.name,
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "Ketuk untuk langsung menonton gratis",
                        color = TextSecondary,
                        fontSize = 12.sp,
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(CrimsonAccent),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Tonton",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentChannelsRow(
    recentChannels: List<TvChannel>,
    onPlayChannel: (TvChannel) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(bottom = 8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.History,
                contentDescription = null,
                tint = GoldFavorite,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = "Baru Ditonton",
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(recentChannels, key = { "recent_${it.id}" }) { ch ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, SurfaceBorder),
                    modifier = Modifier
                        .width(104.dp)
                        .clickable { onPlayChannel(ch) },
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        ChannelLogo(
                            name = ch.name,
                            initials = ch.initials,
                            logoUrl = ch.logoUrl,
                            modifier = Modifier.size(44.dp),
                            cornerRadius = 8.dp,
                            fontSize = 13.sp,
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = ch.name,
                            color = TextPrimary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChannelGridCard(
    channel: TvChannel,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDeleteCustom: (() -> Unit)?,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, SurfaceBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f),
            ) {
                ChannelLogo(
                    name = channel.name,
                    initials = channel.initials,
                    logoUrl = channel.logoUrl,
                    modifier = Modifier.fillMaxSize(),
                    cornerRadius = 10.dp,
                    fontSize = 18.sp,
                )

                // Top-left LIVE / Quality badge
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.72f),
                        shape = RoundedCornerShape(5.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(5.dp)
                                    .clip(CircleShape)
                                    .background(if (channel.isGeoBlocked) GoldFavorite else LiveEmerald),
                            )
                            Text(
                                text = channel.quality ?: "LIVE",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                // Top-right favorite button
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable(onClick = onToggleFavorite),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = if (channel.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                        contentDescription = "Favorit",
                        tint = if (channel.isFavorite) GoldFavorite else Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = channel.name,
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = channel.category,
                            color = TextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                        )
                        if (channel.backupSources.isNotEmpty()) {
                            Text(
                                text = "• ${channel.allSources.size} srv",
                                color = LiveEmerald,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        } else if (channel.isGeoBlocked) {
                            Text(
                                text = "• Geo",
                                color = GoldFavorite,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        } else if (channel.isNot247) {
                            Text(
                                text = "• Jadwal",
                                color = TextMuted,
                                fontSize = 10.sp,
                            )
                        }
                    }
                }
                if (onDeleteCustom != null) {
                    IconButton(onClick = onDeleteCustom, modifier = Modifier.size(28.dp)) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Hapus",
                            tint = TextMuted,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ChannelListRow(
    channel: TvChannel,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDeleteCustom: (() -> Unit)?,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, SurfaceBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ChannelLogo(
                name = channel.name,
                initials = channel.initials,
                logoUrl = channel.logoUrl,
                modifier = Modifier.size(50.dp),
                cornerRadius = 10.dp,
                fontSize = 14.sp,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = channel.name,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (channel.isGeoBlocked) GoldFavorite else LiveEmerald),
                    )
                    Text(
                        text = channel.category,
                        color = TextSecondary,
                        fontSize = 11.sp,
                    )
                    if (!channel.quality.isNullOrBlank()) {
                        Surface(
                            color = SurfaceElevated,
                            shape = RoundedCornerShape(4.dp),
                        ) {
                            Text(
                                text = channel.quality,
                                color = TextPrimary,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                            )
                        }
                    }
                    if (channel.isGeoBlocked) {
                        Text(
                            text = "Geo",
                            color = GoldFavorite,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
            if (onDeleteCustom != null) {
                IconButton(onClick = onDeleteCustom) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        contentDescription = "Hapus",
                        tint = TextMuted,
                    )
                }
            }
            IconButton(onClick = onToggleFavorite) {
                Icon(
                    imageVector = if (channel.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = "Favorit",
                    tint = if (channel.isFavorite) GoldFavorite else TextSecondary,
                )
            }
        }
    }
}

@Composable
private fun EmptyState(
    selectedCategory: String,
    searchQuery: String,
    onReset: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                imageVector = if (selectedCategory == TvUiState.CATEGORY_FAVORITE) Icons.Rounded.FavoriteBorder else Icons.Rounded.LiveTv,
                contentDescription = null,
                tint = TextMuted,
                modifier = Modifier.size(56.dp),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                text = when {
                    searchQuery.isNotBlank() -> "Tidak ada hasil untuk \"$searchQuery\""
                    selectedCategory == TvUiState.CATEGORY_FAVORITE -> "Belum ada saluran favorit"
                    else -> "Saluran tidak ditemukan"
                },
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = if (selectedCategory == TvUiState.CATEGORY_FAVORITE) {
                    "Ketuk ikon hati pada saluran TV untuk menyimpannya di sini."
                } else {
                    "Coba kata kunci lain atau tampilkan semua kategori."
                },
                color = TextSecondary,
                fontSize = 13.sp,
            )
            Spacer(Modifier.height(16.dp))
            Surface(
                color = CrimsonAccent,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.clickable(onClick = onReset),
            ) {
                Text(
                    text = "Tampilkan Semua Saluran",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                )
            }
        }
    }
}

private data class OfficialPortal(val name: String, val url: String)

private val OFFICIAL_PORTALS = listOf(
    OfficialPortal("RCTI / MNCTV / GTV", "https://www.rctiplus.com/tv/rcti"),
    OfficialPortal("Trans TV", "https://www.transtv.co.id/live"),
    OfficialPortal("Trans7", "https://www.trans7.co.id/live"),
    OfficialPortal("CNN Indonesia", "https://www.cnnindonesia.com/tv"),
    OfficialPortal("CNBC Indonesia", "https://www.cnbcindonesia.com/tv"),
    OfficialPortal("ANTV", "https://www.antvklik.com/livestream"),
    OfficialPortal("RTV", "https://www.rtv.co.id/"),
    OfficialPortal("BeritaSatu", "https://www.beritasatu.com/beritasatu-live-streaming"),
)

@Composable
private fun OfficialPortalsRow() {
    val context = LocalContext.current
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(bottom = 8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.OpenInBrowser,
                contentDescription = null,
                tint = LiveEmerald,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = "Web Resmi Gratis (Token/Geo)",
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(OFFICIAL_PORTALS, key = { it.name }) { portal ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, SurfaceBorder),
                    modifier = Modifier.clickable {
                        runCatching {
                            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(portal.url)))
                        }
                    },
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(LiveEmerald),
                        )
                        Text(
                            text = portal.name,
                            color = TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
        }
    }
}


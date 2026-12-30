package id.nusantaratv.player.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import id.nusantaratv.player.data.model.PlaylistSource
import id.nusantaratv.player.ui.home.TvUiState
import id.nusantaratv.player.ui.theme.CrimsonAccent
import id.nusantaratv.player.ui.theme.LiveEmerald
import id.nusantaratv.player.ui.theme.ObsidianBg
import id.nusantaratv.player.ui.theme.SurfaceBorder
import id.nusantaratv.player.ui.theme.SurfaceCard
import id.nusantaratv.player.ui.theme.SurfaceElevated
import id.nusantaratv.player.ui.theme.TextMuted
import id.nusantaratv.player.ui.theme.TextPrimary
import id.nusantaratv.player.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlaylistSheet(
    uiState: TvUiState,
    onDismiss: () -> Unit,
    onSelectPlaylist: (PlaylistSource) -> Unit,
    onAddPlaylist: (name: String, url: String) -> Unit,
    onDeletePlaylist: (PlaylistSource) -> Unit,
    onAddCustomChannel: (name: String, url: String, category: String) -> Unit,
    onToggleHideGeo: (Boolean) -> Unit,
    onClearHistory: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var playlistName by remember { mutableStateOf("") }
    var playlistUrl by remember { mutableStateOf("") }
    var channelName by remember { mutableStateOf("") }
    var channelUrl by remember { mutableStateOf("") }
    var channelCategory by remember { mutableStateOf("Nasional") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = CrimsonAccent,
        unfocusedBorderColor = SurfaceBorder,
        focusedContainerColor = SurfaceElevated,
        unfocusedContainerColor = SurfaceElevated,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ObsidianBg,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = "Playlist & Pengaturan",
                color = TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
            )

            // Active playlists
            Text(
                text = "Sumber Playlist M3U",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                uiState.playlists.forEach { playlist ->
                    val isActive = playlist.id == uiState.activePlaylist.id
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isActive) CrimsonAccent.copy(alpha = 0.14f) else SurfaceCard,
                        border = BorderStroke(1.dp, if (isActive) CrimsonAccent else SurfaceBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectPlaylist(playlist) },
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = if (isActive) Icons.Rounded.CheckCircle else Icons.AutoMirrored.Rounded.PlaylistPlay,
                                contentDescription = null,
                                tint = if (isActive) LiveEmerald else TextSecondary,
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = playlist.name,
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = playlist.url,
                                    color = TextMuted,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (PlaylistSource.PRESETS.none { it.id == playlist.id }) {
                                IconButton(onClick = { onDeletePlaylist(playlist) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Hapus", tint = TextMuted)
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = SurfaceBorder)

            // Add custom M3U playlist
            Text(
                text = "Tambah Playlist M3U Baru",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
            OutlinedTextField(
                value = playlistName,
                onValueChange = { playlistName = it },
                label = { Text("Nama Playlist", fontSize = 12.sp) },
                placeholder = { Text("Contoh: TV Regional Jawa", fontSize = 12.sp) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = playlistUrl,
                onValueChange = { playlistUrl = it },
                label = { Text("URL Playlist (.m3u / .m3u8)", fontSize = 12.sp) },
                placeholder = { Text("https://.../playlist.m3u", fontSize = 12.sp) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = {
                    onAddPlaylist(playlistName, playlistUrl)
                    playlistName = ""
                    playlistUrl = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = CrimsonAccent),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Tambah & Muat Playlist")
            }

            HorizontalDivider(color = SurfaceBorder)

            // Add single custom channel
            Text(
                text = "Tambah Saluran Manual",
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
            OutlinedTextField(
                value = channelName,
                onValueChange = { channelName = it },
                label = { Text("Nama Saluran", fontSize = 12.sp) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = channelUrl,
                onValueChange = { channelUrl = it },
                label = { Text("URL Stream (.m3u8)", fontSize = 12.sp) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = channelCategory,
                onValueChange = { channelCategory = it },
                label = { Text("Kategori (mis. Nasional, Berita, Daerah)", fontSize = 12.sp) },
                singleLine = true,
                colors = fieldColors,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedButton(
                onClick = {
                    onAddCustomChannel(channelName, channelUrl, channelCategory)
                    channelName = ""
                    channelUrl = ""
                },
                border = BorderStroke(1.dp, SurfaceBorder),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = TextPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Simpan Saluran", color = TextPrimary)
            }

            HorizontalDivider(color = SurfaceBorder)

            // Preferences
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Sembunyikan saluran Geo-blocked", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Text("Berguna jika menonton di luar wilayah Indonesia", color = TextMuted, fontSize = 11.sp)
                }
                Switch(
                    checked = uiState.hideGeoBlocked,
                    onCheckedChange = onToggleHideGeo,
                    colors = SwitchDefaults.colors(checkedTrackColor = CrimsonAccent, checkedThumbColor = Color.White),
                )
            }

            OutlinedButton(
                onClick = onClearHistory,
                border = BorderStroke(1.dp, SurfaceBorder),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
            ) {
                Icon(Icons.Rounded.History, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Bersihkan Riwayat Tontonan", color = TextSecondary)
            }

            Surface(
                color = SurfaceCard,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, SurfaceBorder),
            ) {
                Text(
                    text = "Catatan: Aplikasi ini hanya berperan sebagai pemutar playlist M3U publik/resmi (seperti iptv-org Indonesia) dan tidak menyimpan atau menayangkan ulang siaran video di server sendiri.",
                    color = TextMuted,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
    }
}

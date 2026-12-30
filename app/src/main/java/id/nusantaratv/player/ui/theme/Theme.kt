package id.nusantaratv.player.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val ObsidianBg = Color(0xFF0B0E14)
val SurfaceCard = Color(0xFF141923)
val SurfaceElevated = Color(0xFF1C2331)
val SurfaceBorder = Color(0xFF263042)
val CrimsonAccent = Color(0xFFE50914)
val CrimsonSoft = Color(0xFFFF4D58)
val GoldFavorite = Color(0xFFF59E0B)
val LiveEmerald = Color(0xFF22C55E)
val TextPrimary = Color(0xFFF8FAFC)
val TextSecondary = Color(0xFF94A3B8)
val TextMuted = Color(0xFF64748B)

private val NusantaraDarkScheme = darkColorScheme(
    primary = CrimsonAccent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3F0D12),
    onPrimaryContainer = Color(0xFFFFD8DA),
    secondary = GoldFavorite,
    onSecondary = Color(0xFF1C1917),
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = SurfaceBorder,
)

@Composable
fun NusantaraTvTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NusantaraDarkScheme,
        content = content,
    )
}

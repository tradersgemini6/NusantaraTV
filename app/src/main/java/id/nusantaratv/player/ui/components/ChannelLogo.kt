package id.nusantaratv.player.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import kotlin.math.abs

private val MONOGRAM_PALETTES = listOf(
    Color(0xFFB91C1C) to Color(0xFF7F1D1D),
    Color(0xFF1D4ED8) to Color(0xFF1E3A8A),
    Color(0xFF047857) to Color(0xFF064E3B),
    Color(0xFF6D28D9) to Color(0xFF4C1D95),
    Color(0xFFB45309) to Color(0xFF78350F),
    Color(0xFF0F766E) to Color(0xFF134E4A),
    Color(0xFFBE185D) to Color(0xFF831843),
)

@Composable
fun ChannelLogo(
    name: String,
    initials: String,
    logoUrl: String?,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 10.dp,
    fontSize: TextUnit = 16.sp,
) {
    val palette = MONOGRAM_PALETTES[abs(name.hashCode()) % MONOGRAM_PALETTES.size]
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .clip(shape)
            .background(Color(0xFF1E2636)),
        contentAlignment = Alignment.Center,
    ) {
        if (!logoUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(logoUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = name,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF1F5F9).copy(alpha = 0.94f))
                    .padding(6.dp),
                loading = {
                    MonogramFallback(initials = initials, palette = palette, fontSize = fontSize)
                },
                error = {
                    MonogramFallback(initials = initials, palette = palette, fontSize = fontSize)
                },
            )
        } else {
            MonogramFallback(initials = initials, palette = palette, fontSize = fontSize)
        }
    }
}

@Composable
private fun MonogramFallback(
    initials: String,
    palette: Pair<Color, Color>,
    fontSize: TextUnit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(listOf(palette.first, palette.second))),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            color = Color.White,
            fontSize = fontSize,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp,
        )
    }
}

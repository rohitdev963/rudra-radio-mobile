package com.rudra.radio.ui.components

import android.os.Build
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import com.rudra.radio.R
import com.rudra.radio.ui.theme.JakartaFamily
import com.rudra.radio.ui.theme.RudraColors
import com.rudra.radio.ui.theme.RudraMotion
import java.util.Locale

/**
 * Full-bleed Apple Music-inspired obsidian backdrop.
 * Blurs artwork only on API 31+ high-RAM devices; low-RAM TVs get a zero-cost gradient.
 */
@Composable
fun ObsidianArtworkBackdrop(
    artworkUrl: String?,
    isLiveRadio: Boolean,
    lowRamMode: Boolean,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(RudraColors.ObsidianDeep),
    ) {
        if (!lowRamMode && !artworkUrl.isNullOrBlank()) {
            Crossfade(
                targetState = artworkUrl,
                animationSpec = tween(durationMillis = RudraMotion.BACKDROP_MS, easing = RudraMotion.EaseOut),
                label = "backdropArt",
            ) { url ->
                val blurMod = if (Build.VERSION.SDK_INT >= 31) Modifier.blur(18.dp) else Modifier
                AsyncImage(
                    model = url,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurMod)
                        .alpha(0.28f),
                )
            }
        }

        val accentRight = if (isLiveRadio) RudraColors.AmberLive else RudraColors.SkyAccent
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(RudraColors.CyanMint.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(280f, 220f),
                        radius = 780f,
                    )
                )
                .background(
                    Brush.radialGradient(
                        colors = listOf(accentRight.copy(alpha = 0.13f), Color.Transparent),
                        center = Offset(1200f, 820f),
                        radius = 860f,
                    )
                )
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            RudraColors.Obsidian.copy(alpha = 0.56f),
                            RudraColors.Obsidian.copy(alpha = 0.80f),
                            RudraColors.ObsidianDeep.copy(alpha = 0.96f),
                        )
                    )
                ),
        )
    }
}

/**
 * Universal touch + D-pad interactive container.
 * Uses standard Foundation `clickable` + `onFocusChanged` so both phone finger taps
 * and Android TV D-pad OK/Enter work reliably (fixes tv-material Surface touch bug).
 */
@Composable
fun InteractiveGlassBox(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(999.dp),
    containerColor: Color = RudraColors.GlassSurface.copy(alpha = 0.78f),
    focusedContainerColor: Color = RudraColors.GlassFocusFill,
    borderColor: Color = RudraColors.GlassHairline,
    focusedBorderColor: Color = RudraColors.CyanMint,
    focusedBorderWidth: Dp = 2.dp,
    borderWidth: Dp = 1.dp,
    focusedScale: Float = 1.04f,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable (focused: Boolean) -> Unit,
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused) focusedScale else 1f,
        animationSpec = tween(durationMillis = RudraMotion.FOCUS_MS, easing = RudraMotion.EaseOut),
        label = "interactiveScale",
    )
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(if (focused) focusedContainerColor else containerColor, shape)
            .border(if (focused) focusedBorderWidth else borderWidth, if (focused) focusedBorderColor else borderColor, shape)
            .onFocusChanged { focused = it.isFocused }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = contentAlignment,
    ) {
        content(focused)
    }
}

@Composable
fun LiveEqBars(
    active: Boolean,
    lowRamMode: Boolean,
    color: Color = RudraColors.CyanMint,
    barHeight: Dp = 18.dp,
    modifier: Modifier = Modifier,
) {
    val animate = active && !lowRamMode
    val infinite = if (animate) rememberInfiniteTransition(label = "eq") else null
    val phases = listOf(0.45f to 1.0f, 0.9f to 0.35f, 0.3f to 0.95f, 0.8f to 0.4f, 0.55f to 0.88f)
    val durations = listOf(520, 410, 610, 460, 560)

    Row(
        modifier = modifier.height(barHeight),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        phases.forEachIndexed { idx, (from, to) ->
            val scaleY = if (infinite != null) {
                val anim by infinite.animateFloat(
                    initialValue = from,
                    targetValue = to,
                    animationSpec = infiniteRepeatable(
                        animation = tween(durationMillis = durations[idx], easing = LinearEasing),
                        repeatMode = RepeatMode.Reverse,
                    ),
                    label = "eqBar$idx",
                )
                anim
            } else {
                if (active) 0.62f else 0.25f
            }
            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(barHeight)
                    .graphicsLayer {
                        this.scaleY = scaleY
                        transformOrigin = TransformOrigin(0.5f, 1f)
                    }
                    .background(color, RoundedCornerShape(999.dp)),
            )
        }
    }
}

@Composable
fun GlassPillButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    selected: Boolean = false,
    accent: Color = RudraColors.CyanMint,
    iconOnly: Boolean = false,
) {
    val baseFill = if (selected) accent.copy(alpha = 0.22f) else RudraColors.GlassSurface.copy(alpha = 0.78f)
    val baseBorder = if (selected) accent.copy(alpha = 0.68f) else RudraColors.GlassHairline

    InteractiveGlassBox(
        onClick = onClick,
        modifier = modifier,
        containerColor = baseFill,
        focusedContainerColor = accent,
        borderColor = baseBorder,
        focusedBorderColor = Color.White,
        focusedScale = 1.045f,
    ) { focused ->
        val fg = when {
            focused -> Color(0xFF04151C)
            selected -> accent
            else -> RudraColors.Ink
        }
        Row(
            modifier = Modifier.padding(
                horizontal = if (iconOnly) 12.dp else 15.dp,
                vertical = if (iconOnly) 11.dp else 10.dp,
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = if (iconOnly) label else null,
                    tint = fg,
                    modifier = Modifier.size(18.dp),
                )
            }
            if (!iconOnly) {
                Text(
                    text = label,
                    fontFamily = JakartaFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = fg,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun FallbackArtworkImage(isLiveRadio: Boolean, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                colors = if (isLiveRadio) {
                    listOf(Color(0xFF0B2230), Color(0xFF0B1626))
                } else {
                    listOf(Color(0xFF141B34), Color(0xFF0B1222))
                }
            )
        ),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(if (isLiveRadio) R.drawable.ic_3d_radio else R.drawable.ic_3d_headphone),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize(0.66f),
        )
    }
}

fun formatDuration(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSec = ms / 1000L
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return if (h > 0L) String.format(Locale.ROOT, "%d:%02d:%02d", h, m, s)
    else String.format(Locale.ROOT, "%d:%02d", m, s)
}

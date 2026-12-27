package com.rudra.radio.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import coil.compose.SubcomposeAsyncImage
import com.rudra.radio.data.AudioItem
import com.rudra.radio.data.PlayerMode
import com.rudra.radio.ui.PlayerUiState
import com.rudra.radio.ui.theme.JakartaFamily
import com.rudra.radio.ui.theme.JetBrainsMonoFamily
import com.rudra.radio.ui.theme.OutfitFamily
import com.rudra.radio.ui.theme.RudraColors

@Composable
fun DiscoveryShelf(
    state: PlayerUiState,
    isPortrait: Boolean,
    onSelectPreset: (String) -> Unit,
    onPlayItem: (AudioItem) -> Unit,
    onScanLocal: () -> Unit,
    onAddFolder: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val visibleItems = if (state.mode == PlayerMode.LOCAL && state.searchQuery.isNotBlank()) {
        val q = state.searchQuery.trim()
        state.items.filter { it.title.contains(q, true) || it.subtitle.contains(q, true) }
    } else {
        state.items
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (state.mode == PlayerMode.RADIO) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp),
            ) {
                items(state.presets, key = { it.id }) { preset ->
                    GlassPillButton(
                        label = preset.label,
                        selected = preset.id == state.activePreset && state.searchQuery.isBlank(),
                        onClick = { onSelectPreset(preset.id) },
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "${visibleItems.size} Tracks",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 12.sp,
                    color = RudraColors.InkMuted,
                )
                Spacer(Modifier.weight(1f))
                GlassPillButton(label = "Rescan", icon = Icons.Rounded.LibraryMusic, onClick = onScanLocal)
                GlassPillButton(
                    label = "Folder",
                    icon = Icons.Rounded.CreateNewFolder,
                    selected = state.hasCustomFolder,
                    onClick = onAddFolder,
                )
            }
        }

        if (state.isLoadingList) {
            Box(
                modifier = Modifier.fillMaxWidth().height(120.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = if (state.mode == PlayerMode.RADIO) "Tuning stations…" else "Scanning local audio…",
                    fontFamily = OutfitFamily,
                    fontSize = 15.sp,
                    color = RudraColors.InkMuted,
                )
            }
        } else if (visibleItems.isEmpty()) {
            EmptyShelfCard(
                mode = state.mode,
                preset = state.activePreset,
                onScanLocal = onScanLocal,
                onAddFolder = onAddFolder,
                onBrowseIndia = { onSelectPreset("india") },
            )
        } else if (isPortrait) {
            // Vertical touch-friendly list rows in portrait phone mode
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                visibleItems.forEach { item ->
                    val isCurrent = state.currentItem?.id == item.id
                    MediaListRow(
                        item = item,
                        isCurrent = isCurrent,
                        isPlaying = isCurrent && state.isPlaying,
                        isFavorite = item.id in state.favoriteIds,
                        lowRamMode = state.lowRamMode,
                        onClick = { onPlayItem(item) },
                    )
                }
            }
        } else {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(horizontal = 2.dp, vertical = 4.dp),
            ) {
                items(visibleItems, key = { it.id }) { item ->
                    val isCurrent = state.currentItem?.id == item.id
                    MediaTileCard(
                        item = item,
                        isCurrent = isCurrent,
                        isPlaying = isCurrent && state.isPlaying,
                        isFavorite = item.id in state.favoriteIds,
                        lowRamMode = state.lowRamMode,
                        onClick = { onPlayItem(item) },
                    )
                }
            }
        }
    }
}

@Composable
private fun MediaListRow(
    item: AudioItem,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isFavorite: Boolean,
    lowRamMode: Boolean,
    onClick: () -> Unit,
) {
    InteractiveGlassBox(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        containerColor = if (isCurrent) RudraColors.CyanMintSoft else RudraColors.GlassSurface.copy(alpha = 0.68f),
        focusedContainerColor = RudraColors.GlassFocusFill,
        borderColor = if (isCurrent) RudraColors.CyanMint else RudraColors.GlassHairline,
        focusedBorderColor = RudraColors.CyanMint,
        focusedScale = 1.02f,
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)),
            ) {
                if (item.artworkUrl.isNullOrBlank()) {
                    FallbackArtworkImage(isLiveRadio = item.isLiveRadio, modifier = Modifier.fillMaxSize())
                } else {
                    SubcomposeAsyncImage(
                        model = item.artworkUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        loading = { FallbackArtworkImage(isLiveRadio = item.isLiveRadio, modifier = Modifier.fillMaxSize()) },
                        error = { FallbackArtworkImage(isLiveRadio = item.isLiveRadio, modifier = Modifier.fillMaxSize()) },
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.title,
                    fontFamily = JakartaFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = if (isCurrent) RudraColors.CyanMint else RudraColors.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (item.isLiveRadio && item.bitrateKbps > 0) "${item.country.ifBlank { item.codec }} · ${item.bitrateKbps}k"
                    else item.subtitle,
                    fontFamily = OutfitFamily,
                    fontSize = 12.sp,
                    color = RudraColors.InkDim,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (isPlaying) {
                LiveEqBars(active = true, lowRamMode = lowRamMode, barHeight = 14.dp)
            }
            if (isFavorite) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = "Saved",
                    tint = RudraColors.AmberLive,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun MediaTileCard(
    item: AudioItem,
    isCurrent: Boolean,
    isPlaying: Boolean,
    isFavorite: Boolean,
    lowRamMode: Boolean,
    onClick: () -> Unit,
) {
    InteractiveGlassBox(
        onClick = onClick,
        modifier = Modifier.width(156.dp),
        shape = RoundedCornerShape(18.dp),
        containerColor = if (isCurrent) RudraColors.CyanMintSoft else RudraColors.GlassSurface.copy(alpha = 0.70f),
        focusedContainerColor = RudraColors.GlassFocusFill,
        borderColor = if (isCurrent) RudraColors.CyanMint else RudraColors.GlassHairline,
        focusedBorderColor = RudraColors.CyanMint,
        borderWidth = if (isCurrent) 1.5.dp else 1.dp,
        focusedScale = 1.045f,
        contentAlignment = Alignment.TopStart,
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(
                modifier = Modifier.fillMaxWidth().height(104.dp).clip(RoundedCornerShape(12.dp)),
            ) {
                if (item.artworkUrl.isNullOrBlank()) {
                    FallbackArtworkImage(isLiveRadio = item.isLiveRadio, modifier = Modifier.fillMaxSize())
                } else {
                    SubcomposeAsyncImage(
                        model = item.artworkUrl,
                        contentDescription = item.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                        loading = { FallbackArtworkImage(isLiveRadio = item.isLiveRadio, modifier = Modifier.fillMaxSize()) },
                        error = { FallbackArtworkImage(isLiveRadio = item.isLiveRadio, modifier = Modifier.fillMaxSize()) },
                    )
                }
                if (isPlaying) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp)
                            .background(Color(0xB8040812), RoundedCornerShape(8.dp))
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                    ) {
                        LiveEqBars(active = true, lowRamMode = lowRamMode, barHeight = 12.dp)
                    }
                }
                if (isFavorite) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = "Saved",
                        tint = RudraColors.AmberLive,
                        modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(15.dp),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.title,
                    fontFamily = JakartaFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    color = if (isCurrent) RudraColors.CyanMint else RudraColors.Ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (item.isLiveRadio && item.bitrateKbps > 0) "${item.country.ifBlank { item.codec }} · ${item.bitrateKbps}k"
                    else item.subtitle,
                    fontFamily = OutfitFamily,
                    fontSize = 11.sp,
                    color = RudraColors.InkDim,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun EmptyShelfCard(
    mode: PlayerMode,
    preset: String,
    onScanLocal: () -> Unit,
    onAddFolder: () -> Unit,
    onBrowseIndia: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(RudraColors.GlassSurface.copy(alpha = 0.72f), RoundedCornerShape(20.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = when {
                mode == PlayerMode.LOCAL -> "No local music loaded yet"
                preset == "saved" -> "No saved stations yet"
                preset == "recent" -> "No recently played stations"
                else -> "No matching stations"
            },
            fontFamily = JakartaFamily,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            color = RudraColors.Ink,
        )
        Text(
            text = if (mode == PlayerMode.LOCAL) {
                "Grant audio permission to auto-scan, or choose any custom music folder."
            } else {
                "Switch to India or try a live search to start listening."
            },
            fontFamily = OutfitFamily,
            fontSize = 13.sp,
            color = RudraColors.InkMuted,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (mode == PlayerMode.LOCAL) {
                GlassPillButton(label = "Scan Music", icon = Icons.Rounded.LibraryMusic, selected = true, onClick = onScanLocal)
                GlassPillButton(label = "Add Folder", icon = Icons.Rounded.CreateNewFolder, onClick = onAddFolder)
            } else {
                GlassPillButton(label = "Browse India", selected = true, onClick = onBrowseIndia)
            }
        }
    }
}

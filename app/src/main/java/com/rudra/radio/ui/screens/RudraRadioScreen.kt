package com.rudra.radio.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LibraryMusic
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Text
import com.rudra.radio.R
import com.rudra.radio.data.PlayerMode
import com.rudra.radio.ui.PlayerUiState
import com.rudra.radio.ui.PlayerViewModel
import com.rudra.radio.ui.components.AudioSettingsOverlay
import com.rudra.radio.ui.components.DiscoveryShelf
import com.rudra.radio.ui.components.GlassPillButton
import com.rudra.radio.ui.components.NowPlayingStage
import com.rudra.radio.ui.components.ObsidianArtworkBackdrop
import com.rudra.radio.ui.components.QueueDrawer
import com.rudra.radio.ui.components.ScreenOffOverlay
import com.rudra.radio.ui.components.SearchOverlay
import com.rudra.radio.ui.theme.JakartaFamily
import com.rudra.radio.ui.theme.OutfitFamily
import com.rudra.radio.ui.theme.RudraColors

@Composable
fun RudraRadioScreen(
    state: PlayerUiState,
    vm: PlayerViewModel,
    onRequestAudioPermission: () -> Unit,
    onPickMusicFolder: () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isPortrait = maxWidth < maxHeight || maxWidth < 600.dp

        BackHandler(enabled = state.screenOffActive || state.showQueueDrawer || state.showSearchDialog || state.showSettingsDialog) {
            when {
                state.screenOffActive -> vm.setScreenOff(false)
                state.showQueueDrawer -> vm.setQueueDrawerVisible(false)
                state.showSearchDialog -> vm.setSearchVisible(false)
                state.showSettingsDialog -> vm.setSettingsVisible(false)
            }
        }

        ObsidianArtworkBackdrop(
            artworkUrl = state.currentItem?.artworkUrl,
            isLiveRadio = state.currentItem?.isLiveRadio ?: (state.mode == PlayerMode.RADIO),
            lowRamMode = state.lowRamMode,
        )

        val contentModifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .then(if (isPortrait) Modifier.verticalScroll(rememberScrollState()) else Modifier)
            .padding(
                horizontal = if (isPortrait) 16.dp else 32.dp,
                vertical = if (isPortrait) 14.dp else 20.dp,
            )

        Column(
            modifier = contentModifier,
            verticalArrangement = Arrangement.spacedBy(if (isPortrait) 14.dp else 18.dp),
        ) {
            if (isPortrait) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BrandLockup()
                    Spacer(Modifier.weight(1f))
                    GlassPillButton(
                        label = "Search",
                        icon = Icons.Rounded.Search,
                        selected = state.searchQuery.isNotBlank(),
                        onClick = { vm.setSearchVisible(true) },
                        iconOnly = true,
                    )
                    GlassPillButton(
                        label = "Screen Off",
                        icon = Icons.Rounded.DarkMode,
                        onClick = { vm.setScreenOff(true) },
                        iconOnly = true,
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(RudraColors.GlassSurface.copy(alpha = 0.78f), RoundedCornerShape(999.dp))
                        .border(1.dp, RudraColors.GlassHairline, RoundedCornerShape(999.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    GlassPillButton(
                        label = "Live Radio",
                        icon = Icons.Rounded.Radio,
                        selected = state.mode == PlayerMode.RADIO,
                        onClick = { vm.switchMode(PlayerMode.RADIO) },
                        modifier = Modifier.weight(1f),
                    )
                    GlassPillButton(
                        label = "Local Music",
                        icon = Icons.Rounded.LibraryMusic,
                        selected = state.mode == PlayerMode.LOCAL,
                        onClick = {
                            vm.switchMode(PlayerMode.LOCAL)
                            if (!state.hasAudioPermission && !state.hasCustomFolder) {
                                onRequestAudioPermission()
                            }
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BrandLockup()
                    Spacer(Modifier.width(10.dp))
                    Row(
                        modifier = Modifier
                            .background(RudraColors.GlassSurface.copy(alpha = 0.78f), RoundedCornerShape(999.dp))
                            .border(1.dp, RudraColors.GlassHairline, RoundedCornerShape(999.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        GlassPillButton(
                            label = "Live Radio",
                            icon = Icons.Rounded.Radio,
                            selected = state.mode == PlayerMode.RADIO,
                            onClick = { vm.switchMode(PlayerMode.RADIO) },
                        )
                        GlassPillButton(
                            label = "Local Music",
                            icon = Icons.Rounded.LibraryMusic,
                            selected = state.mode == PlayerMode.LOCAL,
                            onClick = {
                                vm.switchMode(PlayerMode.LOCAL)
                                if (!state.hasAudioPermission && !state.hasCustomFolder) {
                                    onRequestAudioPermission()
                                }
                            },
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    GlassPillButton(
                        label = if (state.searchQuery.isBlank()) "Search" else state.searchQuery,
                        icon = Icons.Rounded.Search,
                        selected = state.searchQuery.isNotBlank(),
                        onClick = { vm.setSearchVisible(true) },
                    )
                    GlassPillButton(
                        label = "Screen Off",
                        icon = Icons.Rounded.DarkMode,
                        onClick = { vm.setScreenOff(true) },
                    )
                }
            }

            NowPlayingStage(
                state = state,
                isPortrait = isPortrait,
                onPlayPause = vm::togglePlayPause,
                onPrev = vm::skipPrevious,
                onNext = vm::skipNext,
                onSeekBy = vm::seekBy,
                onSeekTo = vm::seekTo,
                onToggleFavorite = { vm.toggleFavorite() },
                onToggleShuffle = vm::toggleShuffle,
                onCycleRepeat = vm::cycleRepeat,
                onOpenSettings = { vm.setSettingsVisible(true) },
                onOpenQueue = { vm.setQueueDrawerVisible(true) },
            )

            state.errorMessage?.let { msg ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(RudraColors.Danger.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
                        .border(1.dp, RudraColors.Danger.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = msg,
                        fontFamily = OutfitFamily,
                        fontSize = 13.sp,
                        color = Color(0xFFFFDCE2),
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(Modifier.width(8.dp))
                    GlassPillButton(label = "Dismiss", onClick = vm::clearError)
                }
            }

            DiscoveryShelf(
                state = state,
                isPortrait = isPortrait,
                onSelectPreset = vm::selectRadioPreset,
                onPlayItem = { vm.playItem(it) },
                onScanLocal = {
                    if (!state.hasAudioPermission) onRequestAudioPermission() else vm.refreshLocalMusic()
                },
                onAddFolder = onPickMusicFolder,
            )
        }

        QueueDrawer(
            visible = state.showQueueDrawer,
            queue = state.queue,
            currentId = state.currentItem?.id,
            onPlay = { vm.playItem(it, state.queue); vm.setQueueDrawerVisible(false) },
            onRemove = vm::removeFromQueue,
            onDismiss = { vm.setQueueDrawerVisible(false) },
        )

        SearchOverlay(
            visible = state.showSearchDialog,
            mode = state.mode,
            query = state.searchQuery,
            onQueryChange = vm::updateSearchQuery,
            onDismiss = { vm.setSearchVisible(false) },
        )

        AudioSettingsOverlay(
            visible = state.showSettingsDialog,
            state = state,
            onSelectEq = vm::selectEqPreset,
            onSelectSleep = vm::setSleepTimer,
            onAddFolder = {
                vm.setSettingsVisible(false)
                onPickMusicFolder()
            },
            onDismiss = { vm.setSettingsVisible(false) },
        )

        ScreenOffOverlay(
            visible = state.screenOffActive,
            onWake = { vm.setScreenOff(false) },
        )
    }
}

@Composable
private fun BrandLockup() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Image(
            painter = painterResource(R.drawable.detox_brand_mark),
            contentDescription = "Rudra",
            contentScale = ContentScale.Fit,
            modifier = Modifier.size(34.dp),
        )
        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
            Text(
                text = "● RADIO & MUSIC",
                fontFamily = JakartaFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 9.sp,
                letterSpacing = 0.16.em,
                color = RudraColors.CyanMint,
            )
            Image(
                painter = painterResource(R.drawable.detox_wordmark),
                contentDescription = "RUDRA",
                contentScale = ContentScale.Fit,
                modifier = Modifier.width(114.dp),
            )
        }
    }
}

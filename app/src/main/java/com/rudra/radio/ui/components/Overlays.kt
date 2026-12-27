package com.rudra.radio.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import com.rudra.radio.data.AudioItem
import com.rudra.radio.data.EqPreset
import com.rudra.radio.data.PlayerMode
import com.rudra.radio.ui.PlayerUiState
import com.rudra.radio.ui.theme.JakartaFamily
import com.rudra.radio.ui.theme.JetBrainsMonoFamily
import com.rudra.radio.ui.theme.OutfitFamily
import com.rudra.radio.ui.theme.RudraColors
import com.rudra.radio.ui.theme.RudraMotion
import kotlinx.coroutines.delay

@Composable
fun QueueDrawer(
    visible: Boolean,
    queue: List<AudioItem>,
    currentId: String?,
    onPlay: (AudioItem) -> Unit,
    onRemove: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(180)),
        exit = fadeOut(tween(150)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x88000000))
                .clickable(onClick = onDismiss),
        )
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally(
            animationSpec = tween(RudraMotion.SHEET_MS, easing = RudraMotion.EaseDrawer),
            initialOffsetX = { it },
        ),
        exit = slideOutHorizontally(
            animationSpec = tween(200, easing = RudraMotion.EaseOut),
            targetOffsetX = { it },
        ),
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.CenterEnd) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .widthIn(max = 360.dp)
                    .fillMaxHeight()
                    .background(RudraColors.GlassSurfaceStrong)
                    .border(1.dp, RudraColors.GlassHairline)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Up Next · ${queue.size}",
                        fontFamily = JakartaFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = RudraColors.Ink,
                    )
                    GlassPillButton(label = "Close", icon = Icons.Rounded.Close, onClick = onDismiss, iconOnly = true)
                }

                if (queue.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Queue is empty",
                            fontFamily = OutfitFamily,
                            fontSize = 14.sp,
                            color = RudraColors.InkDim,
                        )
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(queue, key = { idx, it -> "${it.id}_$idx" }) { index, item ->
                            val isCurrent = item.id == currentId
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                InteractiveGlassBox(
                                    onClick = { onPlay(item) },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    containerColor = if (isCurrent) RudraColors.CyanMintSoft else Color.White.copy(alpha = 0.05f),
                                    focusedContainerColor = RudraColors.GlassFocusFill,
                                    borderColor = if (isCurrent) RudraColors.CyanMint.copy(alpha = 0.45f) else Color.Transparent,
                                    focusedBorderColor = RudraColors.CyanMint,
                                    focusedBorderWidth = 1.5.dp,
                                    focusedScale = 1.02f,
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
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
                                            text = item.subtitle,
                                            fontFamily = OutfitFamily,
                                            fontSize = 11.sp,
                                            color = RudraColors.InkDim,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                GlassPillButton(
                                    label = "Remove",
                                    icon = Icons.Rounded.DeleteOutline,
                                    onClick = { onRemove(index) },
                                    iconOnly = true,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchOverlay(
    visible: Boolean,
    mode: PlayerMode,
    query: String,
    onQueryChange: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    if (!visible) return
    val focusRequester = remember { FocusRequester() }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xA603060C))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(top = 48.dp, start = 16.dp, end = 16.dp)
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .background(RudraColors.GlassSurfaceStrong, RoundedCornerShape(22.dp))
                .border(1.dp, RudraColors.CyanMint.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                .clickable(enabled = false) {}
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (mode == PlayerMode.RADIO) "Search Live Radio" else "Filter Local Music",
                    fontFamily = JakartaFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = RudraColors.Ink,
                )
                GlassPillButton(label = "Done", onClick = onDismiss, selected = true)
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                    .border(1.dp, RudraColors.GlassHairline, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = RudraColors.CyanMint,
                    modifier = Modifier.size(20.dp),
                )
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    cursorBrush = SolidColor(RudraColors.CyanMint),
                    textStyle = TextStyle(
                        fontFamily = OutfitFamily,
                        fontSize = 16.sp,
                        color = RudraColors.Ink,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .focusRequester(focusRequester),
                    decorationBox = { inner ->
                        if (query.isEmpty()) {
                            Text(
                                text = if (mode == PlayerMode.RADIO) "e.g. Retro Bollywood, BBC, Lo-Fi…" else "Type song or artist…",
                                fontFamily = OutfitFamily,
                                fontSize = 15.sp,
                                color = RudraColors.InkDim,
                            )
                        }
                        inner()
                    },
                )
                if (query.isNotEmpty()) {
                    GlassPillButton(
                        label = "Clear",
                        icon = Icons.Rounded.Close,
                        onClick = { onQueryChange("") },
                        iconOnly = true,
                    )
                }
            }
        }
    }
}

@Composable
fun AudioSettingsOverlay(
    visible: Boolean,
    state: PlayerUiState,
    onSelectEq: (EqPreset) -> Unit,
    onSelectSleep: (Int) -> Unit,
    onAddFolder: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (!visible) return
    val sleepOptions = listOf(0, 15, 30, 45, 60)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xA603060C))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 16.dp)
                .fillMaxWidth()
                .widthIn(max = 620.dp)
                .background(RudraColors.GlassSurfaceStrong, RoundedCornerShape(24.dp))
                .border(1.dp, RudraColors.GlassHairline, RoundedCornerShape(24.dp))
                .clickable(enabled = false) {}
                .verticalScroll(rememberScrollState())
                .padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Hi-Fi Audio & Sleep Timer",
                    fontFamily = JakartaFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = RudraColors.Ink,
                )
                GlassPillButton(label = "Close", icon = Icons.Rounded.Close, onClick = onDismiss, iconOnly = true)
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "EQUALIZER PRESET",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = RudraColors.InkDim,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(EqPreset.entries, key = { it.name }) { preset ->
                        GlassPillButton(
                            label = preset.label,
                            selected = state.eqPreset == preset,
                            onClick = { onSelectEq(preset) },
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "SLEEP TIMER",
                    fontFamily = JetBrainsMonoFamily,
                    fontSize = 11.sp,
                    color = RudraColors.InkDim,
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(sleepOptions, key = { it }) { mins ->
                        val active = state.sleepPresetMinutes == mins
                        GlassPillButton(
                            label = if (mins == 0) "Off" else "${mins}m",
                            selected = active,
                            accent = RudraColors.AmberLive,
                            onClick = { onSelectSleep(mins) },
                        )
                    }
                }
            }

            Spacer(Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (state.lowRamMode) "Calm Low-RAM mode active" else "Full Obsidian Blur active",
                    fontFamily = OutfitFamily,
                    fontSize = 12.sp,
                    color = RudraColors.InkDim,
                    modifier = Modifier.weight(1f),
                    maxLines = 2,
                )
                GlassPillButton(label = "Choose Music Folder", onClick = onAddFolder)
            }
        }
    }
}

@Composable
fun ScreenOffOverlay(
    visible: Boolean,
    onWake: () -> Unit,
) {
    if (!visible) return
    var showHint by remember { mutableStateOf(true) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
        delay(2600L)
        showHint = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(focusRequester)
            .focusable()
            .onKeyEvent { event ->
                if (event.key == Key.VolumeUp || event.key == Key.VolumeDown || event.key == Key.VolumeMute) {
                    return@onKeyEvent false
                }
                if (event.type == KeyEventType.KeyDown) {
                    onWake()
                    true
                } else false
            }
            .clickable(onClick = onWake),
        contentAlignment = Alignment.BottomCenter,
    ) {
        AnimatedVisibility(visible = showHint, enter = fadeIn(), exit = fadeOut(tween(500))) {
            Text(
                text = "Screen Off · Audio continues · Press any key to wake",
                fontFamily = OutfitFamily,
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.55f),
                modifier = Modifier.padding(bottom = 36.dp),
            )
        }
    }
}

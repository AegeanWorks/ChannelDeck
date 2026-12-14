package com.m3u.tv

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.tv.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.Player
import androidx.media3.ui.compose.PlayerSurface
import androidx.media3.ui.compose.SURFACE_TYPE_TEXTURE_VIEW
import com.m3u.data.database.model.Channel
import com.m3u.i18n.R.string
import kotlinx.coroutines.delay
import kotlinx.coroutines.yield

private const val CONTROLS_HIDE_DELAY_MS = 4_000L
private const val CHANNEL_NUMBER_COMMIT_DELAY_MS = 1_200L
private const val CHANNEL_NUMBER_MAX_DIGITS = 3

@Composable
fun TvPlayerScreen(
    player: Player?,
    channel: Channel?,
    channelPosition: Pair<Int, Int>?,
    isPlaying: Boolean,
    isFavorite: Boolean,
    playbackState: Int,
    onPlayPause: () -> Unit,
    onNextChannel: () -> Unit,
    onPreviousChannel: () -> Unit,
    onToggleFavorite: () -> Unit,
    onChannelNumber: (Int) -> Boolean,
    onBack: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onBack)
    val playPauseFocusRequester = remember { FocusRequester() }

    var controlsVisible by remember { mutableStateOf(true) }
    var interactionVersion by remember { mutableIntStateOf(0) }
    var channelNumber by remember { mutableStateOf("") }
    var rejectedChannelNumber by remember { mutableStateOf<Int?>(null) }
    var swallowConfirmKeyUp by remember { mutableStateOf(false) }
    val controlsAlpha by animateFloatAsState(
        targetValue = if (controlsVisible) 1f else 0f,
        label = "tv-player-controls-alpha"
    )

    LaunchedEffect(Unit) {
        yield()
        playPauseFocusRequester.requestFocus()
    }

    LaunchedEffect(controlsVisible, interactionVersion) {
        if (controlsVisible) {
            delay(CONTROLS_HIDE_DELAY_MS)
            controlsVisible = false
        }
    }

    LaunchedEffect(channel?.id) {
        controlsVisible = true
        interactionVersion++
    }

    LaunchedEffect(channelNumber) {
        if (channelNumber.isNotEmpty()) {
            delay(CHANNEL_NUMBER_COMMIT_DELAY_MS)
            val requested = channelNumber.toIntOrNull()
            channelNumber = ""
            if (requested != null) {
                val handled = onChannelNumber(requested)
                if (!handled) {
                    rejectedChannelNumber = requested
                    controlsVisible = true
                    interactionVersion++
                }
            }
        }
    }

    LaunchedEffect(rejectedChannelNumber) {
        if (rejectedChannelNumber != null) {
            delay(2_500)
            rejectedChannelNumber = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyUp) {
                    if (swallowConfirmKeyUp) {
                        swallowConfirmKeyUp = false
                        true
                    } else {
                        false
                    }
                } else if (event.type != KeyEventType.KeyDown) {
                    false
                } else {
                    val digit = digitForKey(event.key)
                    when {
                        event.key == Key.Back -> false
                        digit != null -> {
                            rejectedChannelNumber = null
                            if (channelNumber.length < CHANNEL_NUMBER_MAX_DIGITS) {
                                channelNumber += digit.toString()
                            }
                            true
                        }

                        event.key == Key.ChannelUp -> {
                            onNextChannel()
                            true
                        }

                        event.key == Key.ChannelDown -> {
                            onPreviousChannel()
                            true
                        }

                        !controlsVisible -> {
                            controlsVisible = true
                            interactionVersion++
                            swallowConfirmKeyUp = event.key.isConfirmKey()
                            true
                        }

                        else -> {
                            interactionVersion++
                            false
                        }
                    }
                }
            }
    ) {
        if (player != null) {
            PlayerSurface(
                player = player,
                surfaceType = SURFACE_TYPE_TEXTURE_VIEW,
                modifier = Modifier.fillMaxSize()
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .height(196.dp)
                .graphicsLayer { alpha = controlsAlpha }
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        1f to Color.Black.copy(alpha = 0.72f)
                    )
                )
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 32.dp, bottom = 32.dp)
                .graphicsLayer { alpha = controlsAlpha }
                .clip(RoundedCornerShape(28.dp))
                .background(Color.Black.copy(alpha = 0.85f))
                .border(
                    BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                    RoundedCornerShape(28.dp)
                )
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .focusGroup()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.widthIn(min = 220.dp, max = 360.dp)
            ) {
                Text(
                    text = channel?.displayTitle().orEmpty(),
                    color = TvColors.TextPrimary,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = TvFonts.Body,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOfNotNull(
                        channelPosition?.let { (index, total) ->
                            stringResource(string.tv_channel_position, index, total)
                        },
                        bufferingLabel(playbackState)
                    ).joinToString(separator = "  -  "),
                    color = TvColors.TextSecondary,
                    fontSize = 13.sp,
                    fontFamily = TvFonts.Body,
                    maxLines = 1
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TvIconActionButton(
                    icon = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = stringResource(string.tv_action_next_channel),
                    onClick = onNextChannel
                )
                TvIconActionButton(
                    icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) {
                        stringResource(string.tv_action_pause)
                    } else {
                        stringResource(string.tv_action_play)
                    },
                    onClick = onPlayPause,
                    focusRequester = playPauseFocusRequester
                )
                TvIconActionButton(
                    icon = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = stringResource(string.tv_action_previous_channel),
                    onClick = onPreviousChannel
                )
                TvIconActionButton(
                    icon = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = if (isFavorite) {
                        stringResource(string.tv_action_unfavorite_channel)
                    } else {
                        stringResource(string.tv_action_favorite_channel)
                    },
                    onClick = onToggleFavorite
                )
                TvIconActionButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = stringResource(string.tv_action_close_player),
                    onClick = onClose
                )
            }
        }
        AnimatedVisibility(
            visible = channelNumber.isNotEmpty() || rejectedChannelNumber != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 32.dp, end = 40.dp)
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.82f))
                    .border(
                        BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
                        RoundedCornerShape(20.dp)
                    )
                    .padding(horizontal = 28.dp, vertical = 16.dp)
            ) {
                val rejected = rejectedChannelNumber
                if (rejected != null) {
                    Text(
                        text = stringResource(
                            string.tv_channel_number_out_of_range,
                            rejected,
                            channelPosition?.second ?: 0
                        ),
                        color = TvColors.TextPrimary,
                        fontSize = 16.sp,
                        fontFamily = TvFonts.Body,
                        maxLines = 2
                    )
                } else {
                    Text(
                        text = channelNumber,
                        color = TvColors.TextPrimary,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = TvFonts.Accent,
                        maxLines = 1
                    )
                    Text(
                        text = stringResource(string.tv_channel_number_hint),
                        color = TvColors.TextSecondary,
                        fontSize = 12.sp,
                        fontFamily = TvFonts.Body,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

private fun digitForKey(key: Key): Int? = when (key) {
    Key.Zero, Key.NumPad0 -> 0
    Key.One, Key.NumPad1 -> 1
    Key.Two, Key.NumPad2 -> 2
    Key.Three, Key.NumPad3 -> 3
    Key.Four, Key.NumPad4 -> 4
    Key.Five, Key.NumPad5 -> 5
    Key.Six, Key.NumPad6 -> 6
    Key.Seven, Key.NumPad7 -> 7
    Key.Eight, Key.NumPad8 -> 8
    Key.Nine, Key.NumPad9 -> 9
    else -> null
}

private fun Key.isConfirmKey(): Boolean =
    this == Key.DirectionCenter || this == Key.Enter || this == Key.NumPadEnter

@Composable
private fun bufferingLabel(playbackState: Int): String? = when (playbackState) {
    Player.STATE_BUFFERING -> stringResource(string.feat_channel_playback_state_buffering)
    else -> null
}

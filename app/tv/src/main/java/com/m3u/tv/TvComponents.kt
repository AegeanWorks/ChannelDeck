package com.m3u.tv

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.PlaylistPlay
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Tv
import androidx.tv.material3.Icon
import androidx.tv.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.onClick as semanticsOnClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.m3u.core.foundation.util.basic.title
import com.m3u.data.database.model.Channel
import com.m3u.data.database.model.Playlist
import com.m3u.data.database.model.isSeries
import com.m3u.data.database.model.isVod
import com.m3u.i18n.R.plurals
import com.m3u.i18n.R.string
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun TvBackdrop(channel: Channel?) {
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val context = LocalContext.current
    val backdropModel = remember(channel?.cover, context) {
        ImageRequest.Builder(context)
            .data(channel?.cover)
            .size(128)
            .build()
    }
    Box(Modifier.fillMaxSize()) {
        AsyncImage(
            model = backdropModel,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .blur(48.dp)
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.78f))
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        *tvLeadingGradientColorStops(
                            isRtl = isRtl,
                            leading = TvColors.Background,
                            middle = TvColors.Background.copy(alpha = 0.92f),
                            trailing = TvColors.Background.copy(alpha = 0.72f),
                            middlePosition = 0.58f,
                        ).toTypedArray()
                    )
                )
        )
    }
}

@Composable
fun TvNavigationRail(
    selected: TvDestination,
    onSelect: (TvDestination) -> Unit
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(112.dp)
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.28f))
    ) {
        TvDestination.entries.forEach { destination ->
            RailItem(
                destination = destination,
                selected = destination == selected,
                onClick = { onSelect(destination) }
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun RailItem(
    destination: TvDestination,
    selected: Boolean,
    onClick: () -> Unit
) {
    FocusFrame(
        onClick = onClick,
        selected = selected,
        selectionState = selected,
        semanticsLabel = destination.label(),
        shape = RoundedCornerShape(16.dp),
        semanticRole = Role.Tab,
        modifier = Modifier
            .width(80.dp)
            .height(64.dp)
    ) { focused ->
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.align(Alignment.Center)
        ) {
            Icon(
                imageVector = destination.icon,
                contentDescription = null,
                tint = if (selected || focused) TvColors.OnFocus else TvColors.TextSecondary,
                modifier = Modifier.size(24.dp)
            )
            Text(
                text = destination.label(),
                color = if (selected || focused) TvColors.OnFocus else TvColors.TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = TvFonts.Body,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun TvDestination.label(): String = when (this) {
    TvDestination.Home -> stringResource(string.tv_destination_home)
    TvDestination.Library -> stringResource(string.tv_library_title)
    TvDestination.Favorites -> stringResource(string.tv_favorites_title)
    TvDestination.Status -> stringResource(string.tv_destination_settings)
}

@Composable
fun FocusFrame(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    selectionState: Boolean? = null,
    enabled: Boolean = true,
    focusableWhenDisabled: Boolean = false,
    shape: RoundedCornerShape = RoundedCornerShape(8.dp),
    focusRequester: FocusRequester? = null,
    focusedScale: Float = 1.08f,
    focusedBorderWidth: Dp = 4.dp,
    focusedBorderColor: Color = Color.White,
    selectedBackground: Color = TvColors.Focus.copy(alpha = 0.72f),
    selectedBorderWidth: Dp = 1.dp,
    semanticRole: Role? = Role.Button,
    semanticsLabel: String? = null,
    semanticsError: String? = null,
    toggleState: ToggleableState? = null,
    onFocus: () -> Unit = {},
    onKey: (KeyEvent) -> Boolean = { false },
    onLongClick: (() -> Unit)? = null,
    content: @Composable BoxScope.(focused: Boolean) -> Unit
) {
    var focused by remember { mutableStateOf(false) }
    val viewConfiguration = LocalViewConfiguration.current
    val scope = rememberCoroutineScope()
    var longPressJob by remember { mutableStateOf<Job?>(null) }
    var longPressFired by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (focused && enabled) focusedScale else 1f,
        label = "tv-focus-scale"
    )
    Box(
        modifier = modifier
            .zIndex(if (focused) 1f else 0f)
            .scale(scale)
            .shadow(
                elevation = if (focused && enabled) 18.dp else 0.dp,
                shape = shape,
                clip = false
            )
            .clip(shape)
            .background(
                when {
                    focused && enabled -> TvColors.Focus
                    selected && enabled -> selectedBackground
                    else -> TvColors.Surface.copy(alpha = 0.86f)
                }
            )
            .border(
                BorderStroke(
                    width = when {
                        focused -> focusedBorderWidth
                        selected -> selectedBorderWidth
                        else -> 1.dp
                    },
                    color = when {
                        focused -> focusedBorderColor
                        selected -> TvColors.Focus
                        else -> Color.White.copy(alpha = 0.08f)
                    }
                ),
                shape = shape
            )
            .then(focusRequester?.let { Modifier.focusRequester(it) } ?: Modifier)
            .onFocusChanged {
                focused = it.isFocused
                if (it.isFocused) {
                    onFocus()
                } else {
                    longPressJob?.cancel()
                    longPressJob = null
                    longPressFired = false
                }
            }
            .then(
                if (enabled) {
                    Modifier
                        .then(
                            if (onLongClick != null) {
                                Modifier.onPreviewKeyEvent { event ->
                                    when {
                                        event.type == KeyEventType.KeyDown &&
                                            event.key.isDpadConfirmKey() -> {
                                            if (longPressJob == null) {
                                                longPressFired = false
                                                longPressJob = scope.launch {
                                                    delay(viewConfiguration.longPressTimeoutMillis)
                                                    longPressFired = true
                                                    onLongClick()
                                                }
                                            }
                                            true
                                        }

                                        event.type == KeyEventType.KeyUp &&
                                            event.key.isDpadConfirmKey() -> {
                                            longPressJob?.cancel()
                                            longPressJob = null
                                            if (!longPressFired) {
                                                onClick()
                                            }
                                            longPressFired = false
                                            true
                                        }

                                        else -> false
                                    }
                                }
                            } else {
                                Modifier
                            }
                        )
                        .onKeyEvent { event ->
                            when {
                                onKey(event) -> true
                                event.type == KeyEventType.KeyUp && event.key.isDpadConfirmKey() -> {
                                    onClick()
                                    true
                                }
                                else -> false
                            }
                        }
                        .clickable(
                            role = null,
                            onClick = onClick,
                        )
                        .focusable()
                } else if (focusableWhenDisabled) {
                    Modifier.focusable()
                } else {
                    Modifier
                }
            )
            .then(
                if (semanticRole != null && semanticsLabel != null) {
                    Modifier.clearAndSetSemantics {
                        contentDescription = semanticsLabel
                        selectionState?.let { isSelected ->
                            this.selected = isSelected
                        }
                        toggleState?.let { state ->
                            toggleableState = state
                        }
                        semanticsError?.let { message ->
                            error(message)
                        }
                        role = semanticRole
                        if (enabled) {
                            semanticsOnClick {
                                onClick()
                                true
                            }
                        } else {
                            disabled()
                        }
                    }
                } else if (semanticRole != null) {
                    Modifier.semantics(mergeDescendants = true) {
                        selectionState?.let { isSelected ->
                            this.selected = isSelected
                        }
                        toggleState?.let { state ->
                            toggleableState = state
                        }
                        semanticsError?.let { message ->
                            error(message)
                        }
                        role = semanticRole
                        if (!enabled) {
                            disabled()
                        }
                    }
                } else {
                    Modifier
                }
            )
    ) {
        content(focused)
    }
}

@Composable
fun TvIconActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    toggleState: ToggleableState? = null
) {
    FocusFrame(
        onClick = onClick,
        shape = RoundedCornerShape(28.dp),
        focusRequester = focusRequester,
        semanticsLabel = contentDescription,
        toggleState = toggleState,
        modifier = modifier.size(56.dp)
    ) { focused ->
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (focused) TvColors.OnFocus else TvColors.TextPrimary,
            modifier = Modifier
                .align(Alignment.Center)
                .size(28.dp)
        )
    }
}

@Composable
fun TvActionButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    focusableWhenDisabled: Boolean = false,
    focusRequester: FocusRequester? = null,
    showTextWhenUnfocused: Boolean = true,
    selected: Boolean? = null,
    checked: Boolean? = null,
    semanticRole: Role = Role.Button,
    semanticsLabel: String? = null,
    semanticsError: String? = null,
    supportingText: String? = null,
) {
    FocusFrame(
        onClick = onClick,
        selected = selected == true || checked == true,
        selectionState = selected.takeIf { checked == null },
        enabled = enabled,
        focusableWhenDisabled = focusableWhenDisabled,
        shape = RoundedCornerShape(24.dp),
        focusRequester = focusRequester,
        focusedScale = 1.04f,
        semanticRole = semanticRole,
        semanticsLabel = semanticsLabel ?: listOfNotNull(text, supportingText)
            .joinToString(separator = ". "),
        semanticsError = semanticsError,
        toggleState = checked?.let { isChecked ->
            if (isChecked) ToggleableState.On else ToggleableState.Off
        },
        modifier = modifier.heightIn(min = 48.dp),
    ) { focused ->
        val showText = focused || showTextWhenUnfocused
        val active = focused || selected == true || checked == true
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(
                    horizontal = if (showText) 16.dp else 12.dp,
                    vertical = 8.dp,
                )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = when {
                    !enabled -> TvColors.TextMuted
                    active -> TvColors.OnFocus
                    else -> TvColors.TextPrimary
                },
                modifier = Modifier.size(24.dp)
            )
            if (showText) {
                val primaryColor = when {
                    !enabled -> TvColors.TextMuted
                    active -> TvColors.OnFocus
                    else -> TvColors.TextPrimary
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = text,
                        color = primaryColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = TvFonts.Body,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.clearAndSetSemantics {},
                    )
                    supportingText?.let { supportingLabel ->
                        Text(
                            text = supportingLabel,
                            color = when {
                                !enabled -> TvColors.TextMuted
                                active -> TvColors.OnFocus.copy(alpha = 0.78f)
                                else -> TvColors.TextSecondary
                            },
                            fontSize = 12.sp,
                            fontFamily = TvFonts.Body,
                            maxLines = 1,
                            overflow = TextOverflow.MiddleEllipsis,
                            modifier = Modifier.clearAndSetSemantics {},
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SectionTitle(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
    ) {
        Text(
            text = title,
            color = TvColors.TextPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = TvFonts.Body,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = subtitle,
            color = TvColors.TextSecondary,
            fontSize = 14.sp,
            fontFamily = TvFonts.Body,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ChannelCard(
    channel: Channel,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    onFocused: () -> Unit = {},
    compact: Boolean = false,
    position: Int? = null,
    showCategory: Boolean = true,
    isFavorite: Boolean = false,
    onLongClick: (() -> Unit)? = null
) {
    FocusFrame(
        onClick = onPlay,
        onLongClick = onLongClick,
        modifier = modifier,
        focusRequester = focusRequester,
        onFocus = onFocused,
        shape = RoundedCornerShape(12.dp)
    ) { focused ->
        val primaryTextColor = if (focused) TvColors.OnFocus else TvColors.TextPrimary
        val secondaryTextColor = if (focused) TvColors.OnFocus.copy(alpha = 0.78f) else TvColors.TextSecondary
        if (compact) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                Box(
                    modifier = Modifier.weight(1f)
                ) {
                    PosterArt(
                        model = channel.cover,
                        fallbackText = channel.displayTitle(),
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(8.dp))
                    )
                    ChannelPositionBadge(position)
                    if (isFavorite) {
                        ChannelFavoriteBadge(focused = focused, compact = true)
                    }
                }
                Box(
                    contentAlignment = Alignment.CenterStart,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 32.dp)
                ) {
                    Text(
                        text = channel.displayTitle(),
                        color = primaryTextColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = TvFonts.Body,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        } else {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Box {
                    PosterArt(
                        model = channel.cover,
                        fallbackText = channel.displayTitle(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 10f)
                            .clip(RoundedCornerShape(8.dp))
                    )
                    ChannelPositionBadge(position)
                    if (isFavorite) {
                        ChannelFavoriteBadge(focused = focused)
                    }
                }
                Text(
                    text = channel.displayTitle(),
                    color = primaryTextColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = TvFonts.Body,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (showCategory && channel.category.isNotBlank()) {
                    Text(
                        text = channel.category,
                        color = secondaryTextColor,
                        fontSize = 12.sp,
                        fontFamily = TvFonts.Body,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun ChannelListRow(
    channel: Channel,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier,
    position: Int? = null,
    isFavorite: Boolean = false,
    showCategory: Boolean = true,
    highlighted: Boolean = false,
    highlightedLabel: String? = null,
    focusRequester: FocusRequester? = null,
    onLongClick: (() -> Unit)? = null
) {
    FocusFrame(
        onClick = onPlay,
        onLongClick = onLongClick,
        selected = highlighted,
        selectionState = highlighted,
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp),
        focusRequester = focusRequester,
        shape = RoundedCornerShape(12.dp),
        focusedScale = 1.02f,
        selectedBackground = TvColors.Focus.copy(alpha = 0.20f),
        selectedBorderWidth = 2.dp
    ) { focused ->
        val primaryTextColor = if (focused) TvColors.OnFocus else TvColors.TextPrimary
        val secondaryTextColor = if (focused) TvColors.OnFocus.copy(alpha = 0.72f) else TvColors.TextSecondary
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = position?.toString().orEmpty(),
                color = secondaryTextColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = TvFonts.Accent,
                maxLines = 1,
                modifier = Modifier.width(48.dp)
            )
            PosterArt(
                model = channel.cover,
                fallbackText = channel.displayTitle(),
                contentScale = ContentScale.Fit,
                fitPadding = 6.dp,
                modifier = Modifier
                    .width(76.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Column(Modifier.weight(1f)) {
                Text(
                    text = channel.displayTitle(),
                    color = primaryTextColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = TvFonts.Body,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (highlighted && highlightedLabel != null) {
                    Text(
                        text = highlightedLabel,
                        color = if (focused) TvColors.OnFocus else TvColors.Accent,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        fontFamily = TvFonts.Body,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else if (showCategory && channel.category.isNotBlank()) {
                    Text(
                        text = channel.category,
                        color = secondaryTextColor,
                        fontSize = 12.sp,
                        fontFamily = TvFonts.Body,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (isFavorite) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = stringResource(string.ui_title_favourite),
                    tint = if (focused) TvColors.OnFocus else TvColors.Accent,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun BoxScope.ChannelFavoriteBadge(
    focused: Boolean,
    compact: Boolean = false,
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .align(Alignment.TopEnd)
            .padding(if (compact) 4.dp else 6.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(
                if (focused) {
                    TvColors.Focus
                } else {
                    Color.Black.copy(alpha = 0.66f)
                }
            )
            .padding(3.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Favorite,
            contentDescription = stringResource(string.ui_title_favourite),
            tint = if (focused) TvColors.OnFocus else TvColors.Accent,
            modifier = Modifier.size(if (compact) 12.dp else 16.dp)
        )
    }
}

@Composable
private fun BoxScope.ChannelPositionBadge(position: Int?) {
    if (position == null) return
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .align(Alignment.TopStart)
            .padding(6.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color.Black.copy(alpha = 0.66f))
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = position.toString(),
            color = TvColors.TextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            fontFamily = TvFonts.Body,
            maxLines = 1
        )
    }
}

@Composable
fun PlaylistCard(
    playlist: Playlist,
    count: Int,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null
) {
    val largeTextLayout = tvLargeTextLayout(LocalDensity.current.fontScale)
    FocusFrame(
        onClick = onClick,
        selected = selected,
        selectionState = selected,
        modifier = modifier.heightIn(min = largeTextLayout.playlistCardMinHeightDp.dp),
        focusRequester = focusRequester,
        shape = RoundedCornerShape(12.dp)
    ) { focused ->
        val active = selected || focused
        val primaryTextColor = if (active) TvColors.OnFocus else TvColors.TextPrimary
        val secondaryTextColor = if (active) TvColors.OnFocus.copy(alpha = 0.72f) else TvColors.TextSecondary
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (active) TvColors.OnFocus else TvColors.Focus)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.PlaylistPlay,
                    contentDescription = null,
                    tint = if (active) TvColors.Focus else TvColors.OnFocus,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = playlist.title.title(),
                    color = primaryTextColor,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = TvFonts.Body,
                    maxLines = if (largeTextLayout.stackEmptyLibrary) 2 else 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = playlistLabel(playlist, count),
                    color = secondaryTextColor,
                    fontSize = 12.sp,
                    fontFamily = TvFonts.Body,
                    maxLines = if (largeTextLayout.stackEmptyLibrary) 2 else 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun MetricTile(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    FocusFrame(
        onClick = {},
        enabled = false,
        semanticRole = null,
        modifier = modifier,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = TvColors.Focus,
                modifier = Modifier.size(32.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = value,
                    color = TvColors.TextPrimary,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = TvFonts.Accent,
                    maxLines = 1
                )
                Text(
                    text = title,
                    color = TvColors.TextSecondary,
                    fontSize = 13.sp,
                    fontFamily = TvFonts.Body,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun PosterArt(
    model: String?,
    modifier: Modifier = Modifier,
    fallbackText: String? = null,
    contentScale: ContentScale = ContentScale.Fit,
    fitPadding: Dp = 12.dp
) {
    val trimmedModel = model?.trim().orEmpty()
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.background(TvColors.SurfaceRaised)
    ) {
        if (trimmedModel.isEmpty()) {
            PosterFallback(fallbackText)
        } else {
            var loaded by remember(trimmedModel) { mutableStateOf(false) }
            var failed by remember(trimmedModel) { mutableStateOf(false) }
            if (!loaded || failed) {
                PosterFallback(fallbackText, dimmed = !failed)
            }
            AsyncImage(
                model = trimmedModel,
                contentDescription = null,
                contentScale = contentScale,
                onSuccess = { loaded = true },
                onError = { failed = true },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (contentScale == ContentScale.Fit) fitPadding else 0.dp)
            )
        }
    }
}

@Composable
private fun PosterFallback(
    fallbackText: String?,
    dimmed: Boolean = false
) {
    val initial = fallbackText
        ?.trim()
        ?.firstOrNull { it.isLetterOrDigit() }
        ?.uppercaseChar()
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize()
    ) {
        if (initial != null) {
            Text(
                text = initial.toString(),
                color = if (dimmed) TvColors.TextMuted.copy(alpha = 0.45f) else TvColors.TextMuted,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = TvFonts.Accent,
                maxLines = 1
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Tv,
                contentDescription = null,
                tint = TvColors.TextMuted,
                modifier = Modifier.size(40.dp)
            )
        }
    }
}

@Composable
fun InfoPill(
    text: String,
    modifier: Modifier = Modifier,
    minHeight: Dp = 40.dp
) {
    Box(
        contentAlignment = Alignment.CenterStart,
        modifier = modifier
            .heightIn(min = minHeight)
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Text(
            text = text,
            color = TvColors.TextSecondary,
            fontSize = 13.sp,
            fontFamily = TvFonts.Body,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun Key.isDpadConfirmKey(): Boolean = this == Key.DirectionCenter ||
    this == Key.Enter ||
    this == Key.NumPadEnter

@Composable
fun playlistLabel(playlist: Playlist, count: Int): String {
    val type = when {
        playlist.isSeries -> stringResource(string.tv_playlist_type_series)
        playlist.isVod -> stringResource(string.tv_playlist_type_vod)
        else -> stringResource(playlist.source.resId)
    }
    return pluralStringResource(plurals.tv_playlist_label, count, type, count)
}

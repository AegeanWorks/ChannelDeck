package com.m3u.tv

import android.content.Intent
import android.view.KeyEvent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.tv.material3.Text
import com.m3u.core.foundation.architecture.preferences.rememberAppliedAppLanguage
import com.m3u.data.database.model.Channel
import com.m3u.data.tv.model.RemoteDirection
import com.m3u.data.tv.model.keyCode
import com.m3u.i18n.R.string
import kotlinx.coroutines.delay

@Composable
fun App(
    viewModel: TvHomeViewModel = hiltViewModel()
) {
    rememberAppliedAppLanguage()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val player by viewModel.player.collectAsStateWithLifecycle()
    val currentChannel by viewModel.currentChannel.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val playbackException by viewModel.playbackException.collectAsStateWithLifecycle()
    val remoteControlCode by viewModel.remoteControlCode.collectAsStateWithLifecycle()
    val view = LocalView.current
    val localeTag = LocalConfiguration.current.locales[0].toLanguageTag()
    val context = LocalContext.current
    val diagnosticsShareTitle = stringResource(string.feat_setting_extension_diagnostics_share_title)
    val currentDiagnosticsShareTitle by rememberUpdatedState(diagnosticsShareTitle)
    var destination by rememberSaveable { mutableStateOf(TvDestination.Home) }
    var surface by rememberSaveable { mutableStateOf(TvSurface.Browse) }
    var focusManualM3u by remember { mutableStateOf(false) }
    LaunchedEffect(destination) {
        if (destination != TvDestination.Status) {
            focusManualM3u = false
        }
    }
    val backDispatcher = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
    var channelLayout by rememberSaveable { mutableStateOf(TvChannelLayout.Grid) }
    var favoriteNotice by remember { mutableStateOf<String?>(null) }
    val addedToFavoritesLabel = stringResource(string.tv_favorite_added)
    val removedFromFavoritesLabel = stringResource(string.tv_favorite_removed)
    LaunchedEffect(favoriteNotice) {
        if (favoriteNotice != null) {
            delay(2_000)
            favoriteNotice = null
        }
    }
    val toggleFavoriteWithNotice: (Channel) -> Unit = { channel ->
        val wasFavorite = state.favorites.any { it.id == channel.id }
        viewModel.toggleFavorite(channel)
        favoriteNotice = if (wasFavorite) {
            removedFromFavoritesLabel
        } else {
            addedToFavoritesLabel
        }
    }
    val closePlayer = {
        viewModel.releasePlayer()
        surface = TvSurface.Browse
    }

    val backTarget = tvAppBackTarget(
        playerVisible = surface == TvSurface.Player,
        providerSubscriptionVisible = state.providerSubscriptionForm != null,
        extensionSettingsVisible = state.extensionSettings != null,
    )
    val browseBackToHome =
        backTarget == TvAppBackTarget.ACTIVITY && destination != TvDestination.Home
    BackHandler(enabled = backTarget != TvAppBackTarget.ACTIVITY || browseBackToHome) {
        when (backTarget) {
            TvAppBackTarget.PLAYER -> closePlayer()
            TvAppBackTarget.PROVIDER_SUBSCRIPTION -> viewModel.closeProviderSubscription()
            TvAppBackTarget.EXTENSION_SETTINGS -> viewModel.closeExtensionSettings()
            TvAppBackTarget.ACTIVITY -> if (browseBackToHome) {
                destination = TvDestination.Home
            }
        }
    }

    LaunchedEffect(view, backDispatcher) {
        viewModel.remoteDirections.collect { direction ->
            if (direction == RemoteDirection.EXIT) {
                backDispatcher?.onBackPressed()
            } else {
                view.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, direction.keyCode))
                view.dispatchKeyEvent(KeyEvent(KeyEvent.ACTION_UP, direction.keyCode))
            }
        }
    }
    LaunchedEffect(viewModel, localeTag) {
        viewModel.updateLocale(localeTag)
    }
    DisposableEffect(surface) {
        if (surface == TvSurface.Player) {
            TvChannelZapper.onNext = { viewModel.playNextChannel() }
            TvChannelZapper.onPrevious = { viewModel.playPreviousChannel() }
            onDispose {
                TvChannelZapper.onNext = null
                TvChannelZapper.onPrevious = null
            }
        } else {
            TvChannelZapper.onNext = null
            TvChannelZapper.onPrevious = null
            onDispose {}
        }
    }
    LaunchedEffect(viewModel, context) {
        viewModel.extensionDiagnostics.collect { payload ->
            context.startActivity(
                Intent.createChooser(
                    Intent(Intent.ACTION_SEND).apply {
                        type = "application/json"
                        putExtra(Intent.EXTRA_TEXT, payload)
                    },
                    currentDiagnosticsShareTitle,
                )
            )
        }
    }

    LaunchedEffect(state.channels) {
        val coverUrls = state.channels.mapNotNull { channel ->
            channel.cover?.takeIf(String::isNotBlank)
        }
        if (coverUrls.isNotEmpty()) {
            AppImageLoader.prefetchLogos(
                context = context,
                urls = coverUrls,
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(TvColors.Background)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        if (surface != TvSurface.Player) {
            TvBackdrop(channel = currentChannel ?: state.heroChannel)
        Row(Modifier.fillMaxSize()) {
            TvNavigationRail(
                selected = destination,
                onSelect = { destination = it }
            )
            TvBrowsePane(
                destination = destination,
                state = state,
                remoteControlCode = remoteControlCode,
                channelLayout = channelLayout,
                onToggleChannelLayout = {
                    channelLayout = if (channelLayout == TvChannelLayout.Grid) {
                        TvChannelLayout.List
                    } else {
                        TvChannelLayout.Grid
                    }
                },
                onOpenLibrary = { destination = TvDestination.Library },
                onPlaylist = {
                    viewModel.selectPlaylist(it)
                    destination = TvDestination.Library
                },
                onRefresh = viewModel::refreshSelectedPlaylist,
                onOpenStatus = {
                    focusManualM3u = true
                    destination = TvDestination.Status
                },
                focusManualM3u = focusManualM3u,
                onManualM3uFocusHandled = { focusManualM3u = false },
                onPlay = {
                    viewModel.play(it)
                    surface = TvSurface.Player
                },
                onPlayRecent = {
                    viewModel.playRecent()
                    surface = TvSurface.Player
                },
                onToggleFavorite = toggleFavoriteWithNotice,
                onExternalExtensionsEnabled = viewModel::setExternalExtensionsEnabled,
                onPlayerChannelListEnabled = viewModel::setPlayerChannelListEnabled,
                onEnableExtension = viewModel::enableExtensionPlugin,
                onReauthorizeExtension = viewModel::reauthorizeExtensionPlugin,
                onDisableExtension = viewModel::disableExtensionPlugin,
                onRevokeExtension = viewModel::revokeExtensionPlugin,
                onClearExtensionData = viewModel::clearExtensionData,
                onExportExtensionDiagnostics = viewModel::exportExtensionDiagnostics,
                onOpenExtensionSettings = { extensionId ->
                    viewModel.openExtensionSettings(extensionId, localeTag)
                },
                onCloseExtensionSettings = viewModel::closeExtensionSettings,
                onUpdateExtensionSetting = { sectionId, fieldKey, editToken, value ->
                    viewModel.updateExtensionSetting(
                        sectionId,
                        fieldKey,
                        editToken,
                        value,
                        localeTag,
                    )
                },
                onRefreshProviders = viewModel::refreshSubscriptionProviders,
                onOpenProviderSubscription = viewModel::openProviderSubscription,
                onReauthenticateProvider = viewModel::reauthenticateProviderAccount,
                onCloseProviderSubscription = viewModel::closeProviderSubscription,
                onUpdateProviderTitle = viewModel::updateProviderSubscriptionTitle,
                onSelectProviderKind = viewModel::selectProviderKind,
                onUpdateProviderSetting = viewModel::updateProviderSetting,
                onSubmitProviderSubscription = viewModel::submitProviderSubscription,
                onUpdateManualM3uTitle = viewModel::updateManualM3uTitle,
                onUpdateManualM3uUrl = viewModel::updateManualM3uUrl,
                onSubmitManualM3u = viewModel::submitManualM3uSubscription,
            )
        }
        }

        AnimatedVisibility(
            visible = surface == TvSurface.Player,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            TvPlayerScreen(
                player = player,
                channel = currentChannel,
                channelPosition = remember(currentChannel?.id, state.channels) {
                    viewModel.channelPosition(currentChannel)
                },
                isPlaying = isPlaying,
                isFavorite = state.favorites.any { it.id == currentChannel?.id },
                playbackState = playbackState,
                playbackError = playbackException,
                channels = state.channels,
                favoriteIds = remember(state.favorites) {
                    state.favorites.map { it.id }.toSet()
                },
                playerChannelListEnabled = state.playerChannelListEnabled,
                onSelectChannel = { channel ->
                    viewModel.play(channel)
                },
                onPlayPause = { viewModel.pauseOrContinue(!isPlaying) },
                onNextChannel = viewModel::playNextChannel,
                onPreviousChannel = viewModel::playPreviousChannel,
                onToggleFavorite = {
                    currentChannel?.let(toggleFavoriteWithNotice)
                },
                onChannelNumber = viewModel::playChannelAt,
                onRetry = viewModel::replay,
                onBack = closePlayer,
                onClose = closePlayer
            )
        }

        AnimatedVisibility(
            visible = favoriteNotice != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 24.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.Black.copy(alpha = 0.82f))
                    .border(
                        BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                        RoundedCornerShape(24.dp)
                    )
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Text(
                    text = favoriteNotice.orEmpty(),
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

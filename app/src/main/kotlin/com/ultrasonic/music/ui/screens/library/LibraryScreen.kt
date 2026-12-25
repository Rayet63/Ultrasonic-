/**
 * Ultrasonic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.ultrasonic.music.ui.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.ultrasonic.music.LocalPlayerAwareWindowInsets
import com.ultrasonic.music.R
import com.ultrasonic.music.constants.AlbumSortDescendingKey
import com.ultrasonic.music.constants.AlbumSortType
import com.ultrasonic.music.constants.AlbumSortTypeKey
import com.ultrasonic.music.constants.ArtistSortDescendingKey
import com.ultrasonic.music.constants.ArtistSortType
import com.ultrasonic.music.constants.ArtistSortTypeKey
import com.ultrasonic.music.constants.ChipSortTypeKey
import com.ultrasonic.music.constants.LibraryBackgroundMode
import com.ultrasonic.music.constants.LibraryBackgroundModeKey
import com.ultrasonic.music.constants.LibraryFilter
import com.ultrasonic.music.constants.MixSortDescendingKey
import com.ultrasonic.music.constants.MixSortType
import com.ultrasonic.music.constants.MixSortTypeKey
import com.ultrasonic.music.constants.PlaylistSortDescendingKey
import com.ultrasonic.music.constants.PlaylistSortType
import com.ultrasonic.music.constants.PlaylistSortTypeKey
import com.ultrasonic.music.constants.SongSortDescendingKey
import com.ultrasonic.music.constants.SongSortType
import com.ultrasonic.music.constants.SongSortTypeKey
import com.ultrasonic.music.ui.component.ChipsRow
import com.ultrasonic.music.ui.component.CreatePlaylistDialog
import com.ultrasonic.music.ui.component.HomeImageBackground
import com.ultrasonic.music.ui.component.hasCustomHomeBackground
import com.ultrasonic.music.ui.component.LocalAppBackdrop
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.ultrasonic.music.ui.component.backdrop.backdrops.layerBackdrop
import com.ultrasonic.music.ui.component.backdrop.backdrops.rememberBackdropFreeze
import com.ultrasonic.music.ui.component.backdrop.backdrops.rememberLayerBackdrop
import com.ultrasonic.music.utils.rememberEnumPreference
import com.ultrasonic.music.utils.rememberPreference

@Composable
fun LibraryScreen(navController: NavController) {
    var filterType by rememberEnumPreference(ChipSortTypeKey, LibraryFilter.LIBRARY)
    val backgroundMode by rememberEnumPreference(LibraryBackgroundModeKey, LibraryBackgroundMode.PLAIN)
    val headerViewModel: LibraryHeaderViewModel = hiltViewModel()
    val stats by headerViewModel.stats.collectAsState()

    val (mixSort, onMixSortChange) = rememberEnumPreference(MixSortTypeKey, MixSortType.CREATE_DATE)
    val (mixDesc, onMixDescChange) = rememberPreference(MixSortDescendingKey, true)
    val (playlistSort, onPlaylistSortChange) = rememberEnumPreference(PlaylistSortTypeKey, PlaylistSortType.CREATE_DATE)
    val (playlistDesc, onPlaylistDescChange) = rememberPreference(PlaylistSortDescendingKey, true)
    val (albumSort, onAlbumSortChange) = rememberEnumPreference(AlbumSortTypeKey, AlbumSortType.CREATE_DATE)
    val (albumDesc, onAlbumDescChange) = rememberPreference(AlbumSortDescendingKey, true)
    val (songSort, onSongSortChange) = rememberEnumPreference(SongSortTypeKey, SongSortType.CREATE_DATE)
    val (songDesc, onSongDescChange) = rememberPreference(SongSortDescendingKey, true)
    val (artistSort, onArtistSortChange) = rememberEnumPreference(ArtistSortTypeKey, ArtistSortType.CREATE_DATE)
    val (artistDesc, onArtistDescChange) = rememberPreference(ArtistSortDescendingKey, true)

    var showCreatePlaylistDialog by rememberSaveable { mutableStateOf(false) }
    var showSortDialog by rememberSaveable { mutableStateOf(false) }
    var headerHeightPx by remember { mutableIntStateOf(0) }
    val headerHeight = with(LocalDensity.current) { headerHeightPx.toDp() }

    val filterContent = @Composable {
        Row {
            ChipsRow(
                chips = listOf(
                    LibraryFilter.PLAYLISTS to stringResource(R.string.filter_playlists),
                    LibraryFilter.SONGS to stringResource(R.string.filter_songs),
                    LibraryFilter.ALBUMS to stringResource(R.string.filter_albums),
                ),
                currentValue = filterType,
                onValueUpdate = {
                    filterType = if (filterType == it) LibraryFilter.LIBRARY else it
                },
                modifier = Modifier.weight(1f),
            )
        }
    }

    val baseInsets = LocalPlayerAwareWindowInsets.current.asPaddingValues()
    val layoutDirection = LocalLayoutDirection.current
    val libraryContentPadding = remember(baseInsets, headerHeight) {
        PaddingValues(
            start = baseInsets.calculateLeftPadding(layoutDirection),
            top = headerHeight,
            end = baseInsets.calculateRightPadding(layoutDirection),
            bottom = baseInsets.calculateBottomPadding(),
        )
    }

    val baseBg = if (backgroundMode == LibraryBackgroundMode.PLAIN) Color.Black else MaterialTheme.colorScheme.background
    val hasCustomBg = hasCustomHomeBackground()
    val libraryBackdrop = rememberLayerBackdrop(
        onDraw = remember(baseBg) {
            val bg = baseBg
            { drawRect(bg); drawContent() }
        }
    )
    val libraryBackdropFreeze = rememberBackdropFreeze()

    val sortTitle = stringResource(R.string.sort_by)
    val sortOptions: List<Pair<String, () -> Unit>> = when (filterType) {
        LibraryFilter.PLAYLISTS -> listOf(
            stringResource(R.string.sort_by_create_date) to { onPlaylistSortChange(PlaylistSortType.CREATE_DATE) },
            stringResource(R.string.sort_by_name) to { onPlaylistSortChange(PlaylistSortType.NAME) },
            stringResource(R.string.sort_by_last_updated) to { onPlaylistSortChange(PlaylistSortType.LAST_UPDATED) },
        )
        LibraryFilter.SONGS -> listOf(
            stringResource(R.string.sort_by_create_date) to { onSongSortChange(SongSortType.CREATE_DATE) },
            stringResource(R.string.sort_by_name) to { onSongSortChange(SongSortType.NAME) },
            stringResource(R.string.sort_by_artist) to { onSongSortChange(SongSortType.ARTIST) },
            stringResource(R.string.sort_by_play_time) to { onSongSortChange(SongSortType.PLAY_TIME) },
        )
        LibraryFilter.ALBUMS -> listOf(
            stringResource(R.string.sort_by_create_date) to { onAlbumSortChange(AlbumSortType.CREATE_DATE) },
            stringResource(R.string.sort_by_name) to { onAlbumSortChange(AlbumSortType.NAME) },
            stringResource(R.string.sort_by_artist) to { onAlbumSortChange(AlbumSortType.ARTIST) },
            stringResource(R.string.sort_by_year) to { onAlbumSortChange(AlbumSortType.YEAR) },
        )
        LibraryFilter.ARTISTS -> listOf(
            stringResource(R.string.sort_by_create_date) to { onArtistSortChange(ArtistSortType.CREATE_DATE) },
            stringResource(R.string.sort_by_name) to { onArtistSortChange(ArtistSortType.NAME) },
        )
        else -> listOf(
            stringResource(R.string.sort_by_create_date) to { onMixSortChange(MixSortType.CREATE_DATE) },
            stringResource(R.string.sort_by_name) to { onMixSortChange(MixSortType.NAME) },
            stringResource(R.string.sort_by_last_updated) to { onMixSortChange(MixSortType.LAST_UPDATED) },
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(baseBg),
    ) {
        // Custom background takes priority: render it regardless of LibraryBackgroundMode.
        // Only fall back to mode-specific rendering when no custom background is set.
        val hasCustomBg = hasCustomHomeBackground()
        if (hasCustomBg) {
            HomeImageBackground(withGradient = true)
        } else {
            when (backgroundMode) {
                LibraryBackgroundMode.THUMBNAIL_BLUR -> HomeImageBackground(withGradient = true)
                LibraryBackgroundMode.THEME -> Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                    MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                                    MaterialTheme.colorScheme.background,
                                )
                            )
                        )
                )
                LibraryBackgroundMode.PLAIN -> Unit
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(libraryBackdropFreeze.connection)
                .graphicsLayer()
                .layerBackdrop(libraryBackdrop, frozen = libraryBackdropFreeze.frozen)
        ) {
            CompositionLocalProvider(LocalLibraryContentPadding provides libraryContentPadding) {
                val emptyFilter: @Composable () -> Unit = {}
                when (filterType) {
                    LibraryFilter.LIBRARY -> LibraryMixScreen(navController, emptyFilter)
                    LibraryFilter.PLAYLISTS -> LibraryPlaylistsScreen(navController, emptyFilter)
                    LibraryFilter.SONGS -> LibrarySongsScreen(
                        navController,
                        { filterType = LibraryFilter.LIBRARY })

                    LibraryFilter.ALBUMS -> LibraryAlbumsScreen(
                        navController,
                        { filterType = LibraryFilter.LIBRARY })

                    LibraryFilter.ARTISTS -> LibraryMixScreen(navController, emptyFilter)
                }
            }
        }

        CompositionLocalProvider(LocalAppBackdrop provides libraryBackdrop) {
            LibraryGlassHeader(
                stats = stats,
                onCreateClick = { showCreatePlaylistDialog = true },
                onSortClick = { showSortDialog = true },
                filterContent = filterContent,
                onHeightChanged = { headerHeightPx = it },
                modifier = Modifier
                    .align(androidx.compose.ui.Alignment.TopCenter)
                    .padding(top = 8.dp),
            )
        }


        if (showCreatePlaylistDialog) {
            CreatePlaylistDialog(
                onDismiss = { showCreatePlaylistDialog = false },
                onPlaylistCreated = { playlistId ->
                    showCreatePlaylistDialog = false
                    navController.navigate("local_playlist/$playlistId")
                },
            )
        }
        if (showSortDialog) {
            val (descending, onDescendingChange) = when (filterType) {
                LibraryFilter.PLAYLISTS -> playlistDesc to onPlaylistDescChange
                LibraryFilter.SONGS -> songDesc to onSongDescChange
                LibraryFilter.ALBUMS -> albumDesc to onAlbumDescChange
                LibraryFilter.ARTISTS -> artistDesc to onArtistDescChange
                else -> mixDesc to onMixDescChange
            }
            LibrarySortDialog(
                title = sortTitle,
                options = sortOptions,
                descending = descending,
                onDescendingChange = onDescendingChange,
                onDismiss = { showSortDialog = false },
            )
        }
    }
}

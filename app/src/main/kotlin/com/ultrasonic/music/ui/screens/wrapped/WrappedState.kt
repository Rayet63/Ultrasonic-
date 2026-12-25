/**
 * Ultrasonic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.ultrasonic.music.ui.screens.wrapped

import com.music.innertube.models.AccountInfo
import com.ultrasonic.music.db.entities.Album
import com.ultrasonic.music.db.entities.Artist
import com.ultrasonic.music.db.entities.SongWithStats

data class WrappedState(
    val accountInfo: AccountInfo? = null,
    val totalMinutes: Long = 0,
    val topSongs: List<SongWithStats> = emptyList(),
    val topArtists: List<Artist> = emptyList(),
    val top5Albums: List<Album> = emptyList(),
    val topAlbum: Album? = null,
    val uniqueSongCount: Int = 0,
    val uniqueArtistCount: Int = 0,
    val totalAlbums: Int = 0,
    val isDataReady: Boolean = false,
    val periodTitle: String = "Ultrasonic Wrapped",
    val trackMap: Map<WrappedScreenType, String?> = emptyMap(),
    val playlistCreationState: PlaylistCreationState = PlaylistCreationState.Idle
)

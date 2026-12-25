/**
 * Ultrasonic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.ultrasonic.music.playback.queues

import androidx.media3.common.MediaItem
import com.ultrasonic.music.extensions.metadata
import com.ultrasonic.music.models.MediaMetadata

interface Queue {
    val preloadItem: MediaMetadata?

    suspend fun getInitialStatus(): Status

    fun hasNextPage(): Boolean

    suspend fun nextPage(): List<MediaItem>

    data class Status(
        val title: String?,
        val items: List<MediaItem>,
        val mediaItemIndex: Int,
        val position: Long = 0L,
    ) {
        private fun filtered(predicate: (MediaItem) -> Boolean): Status {
            val selectedId = items.getOrNull(mediaItemIndex)?.mediaId
            val filteredItems = items.filter(predicate)
            val preservedIndex = selectedId?.let { id ->
                filteredItems.indexOfFirst { it.mediaId == id }.takeIf { it >= 0 }
            } ?: mediaItemIndex.coerceIn(0, (filteredItems.size - 1).coerceAtLeast(0))
            return copy(items = filteredItems, mediaItemIndex = preservedIndex)
        }

        fun filterExplicit(enabled: Boolean = true) =
            if (enabled) filtered { it.metadata?.explicit != true } else this

        fun filterVideoSongs(disableVideos: Boolean = false) =
            if (disableVideos) filtered { it.metadata?.isVideoSong != true } else this
    }
}

fun List<MediaItem>.filterExplicit(enabled: Boolean = true) =
    if (enabled) {
        filterNot {
            it.metadata?.explicit == true
        }
    } else {
        this
    }

fun List<MediaItem>.filterVideoSongs(disableVideos: Boolean = false) =
    if (disableVideos) {
        filterNot { it.metadata?.isVideoSong == true }
    } else {
        this
    }

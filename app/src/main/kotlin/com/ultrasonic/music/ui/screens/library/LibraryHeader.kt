package com.ultrasonic.music.ui.screens.library

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ultrasonic.music.R
import com.ultrasonic.music.constants.PlaylistSortType
import com.ultrasonic.music.db.MusicDatabase
import com.ultrasonic.music.ui.component.GlassComponent
import com.ultrasonic.music.ui.component.LocalGlassEffectConfig
import com.ultrasonic.music.ui.component.isGlassAllowed
import com.ultrasonic.music.ui.component.liquidGlass
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

val LocalLibraryContentPadding = staticCompositionLocalOf { PaddingValues(0.dp) }

data class LibraryHeaderStats(val playlists: Int = 0, val tracks: Int = 0)

@HiltViewModel
class LibraryHeaderViewModel @Inject constructor(
    database: MusicDatabase,
) : ViewModel() {
    val stats = combine(
        database.playlists(PlaylistSortType.CREATE_DATE, true),
        database.allSongs(),
    ) { playlists, songs ->
        LibraryHeaderStats(playlists = playlists.size, tracks = songs.size)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), LibraryHeaderStats())
}

private val LibraryCardShape = RoundedCornerShape(26.dp)
private val LibrarySortShape = RoundedCornerShape(24.dp)

/**
 * Pinned translucent Library header: no color of its own, it samples the
 * scrolling library list beneath it. Includes the title, real library counts,
 * create (+) and sort actions, with the Playlists/Songs/Albums filter chips
 * sitting directly below the glass card.
 */
@Composable
fun LibraryGlassHeader(
    stats: LibraryHeaderStats,
    onCreateClick: () -> Unit,
    onSortClick: () -> Unit,
    filterContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    onHeightChanged: (Int) -> Unit = {},
) {
    val glassConfig = LocalGlassEffectConfig.current
    val useGlass = glassConfig.isEnabledFor(GlassComponent.NAV_BAR) && isGlassAllowed()
    val fallback = Color.Black.copy(alpha = 0.36f)
    val cardModifier = if (useGlass) {
        Modifier.liquidGlass(
            config = glassConfig,
            shape = LibraryCardShape,
            highlightAlpha = 0.20f,
            blurRadiusDp = 22f,
        )
    } else {
        Modifier.clip(LibraryCardShape).background(fallback)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { onHeightChanged(it.height) }
            .windowInsetsPadding(
                WindowInsets.systemBars.only(WindowInsetsSides.Horizontal)
            )
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(horizontal = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .then(cardModifier)
                .padding(start = 20.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.filter_library),
                    style = MaterialTheme.typography.headlineLarge.copy(fontSize = 32.sp),
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${stats.playlists} Playlists · ${stats.tracks} Tracks",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.72f),
                    maxLines = 1,
                )
            }
            Row(
                modifier = Modifier
                    .height(44.dp)
                    .clip(LibrarySortShape)
                    .background(Color.White.copy(alpha = 0.10f))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), LibrarySortShape)
                    .clickable(onClick = onSortClick)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_sort),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = stringResource(R.string.sort_by),
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
            }
        }
        Box(modifier = Modifier.fillMaxWidth()) {
            filterContent()
        }
    }
}

@Composable
fun LibrarySortDialog(
    title: String,
    options: List<Pair<String, () -> Unit>>,
    descending: Boolean,
    onDescendingChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                options.forEach { (label, action) ->
                    Text(
                        text = label,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                action()
                                onDismiss()
                            }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                    )
                }
                TextButton(onClick = { onDescendingChange(!descending) }) {
                    Text(if (descending) "Descending ✓" else "Ascending ✓")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.ok)) }
        },
    )
}

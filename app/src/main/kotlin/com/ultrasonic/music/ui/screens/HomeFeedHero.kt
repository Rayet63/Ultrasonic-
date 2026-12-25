/**
 * Ultrasonic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.ultrasonic.music.ui.screens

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import coil3.request.CachePolicy
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.music.innertube.pages.HomePage
import com.music.innertube.pages.MoodAndGenres
import com.ultrasonic.music.R
import com.ultrasonic.music.ui.component.GlassComponent
import com.ultrasonic.music.ui.component.LocalGlassEffectConfig
import com.ultrasonic.music.ui.component.isGlassAllowed
import com.ultrasonic.music.ui.component.liquidGlass
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val HeaderCardShape = RoundedCornerShape(26.dp)
private val ChipStripShape = RoundedCornerShape(30.dp)
private val AvatarShape = CircleShape
private val HeroCardShape = RoundedCornerShape(24.dp)
private val QuickCardShape = RoundedCornerShape(20.dp)
private val QuickIconShape = RoundedCornerShape(16.dp)
private val SkyAccent = Color(0xFF41D8F5)

/**
 * Pinned Home header matching the reference design: a translucent glass title
 * card ("Ultrasonic" + profile avatar) and a separate rounded mood-chip strip
 * underneath. The header has no baked-in color; it sits as a sibling over the
 * scrolling feed and samples the moving content underneath, so the glass picks
 * up the feed's colors as cards pass behind it. Height is reported so the list
 * reserves exactly that amount as top content padding while later content
 * scrolls beneath the glass.
 */
@Composable
internal fun UltrasonicFeedHeader(
    avatarUrl: String?,
    moodChips: List<HomePage.Chip>?,
    selectedChip: HomePage.Chip?,
    onChipClick: (HomePage.Chip?) -> Unit,
    onAccountClick: () -> Unit,
    modifier: Modifier = Modifier,
    onHeightChanged: (Int) -> Unit = {},
) {
    val glassConfig = LocalGlassEffectConfig.current
    val useGlass = glassConfig.isEnabledFor(GlassComponent.NAV_BAR) && isGlassAllowed()
    val fallbackColor = Color.Black.copy(alpha = 0.34f)

    @Composable
    fun glass(shape: RoundedCornerShape): Modifier =
        if (useGlass) {
            Modifier.liquidGlass(
                config = glassConfig,
                shape = shape,
                highlightAlpha = 0.20f,
                blurRadiusDp = 22f,
            )
        } else {
            Modifier.clip(shape).background(fallbackColor)
        }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { onHeightChanged(it.height) }
            .windowInsetsPadding(
                WindowInsets.systemBars.only(WindowInsetsSides.Horizontal)
            )
            .padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Translucent title card over the scrolling feed.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(104.dp)
                .then(glass(HeaderCardShape))
                .padding(start = 22.dp, end = 18.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 34.sp),
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).offset(y = 8.dp),
            )
            Box(
                modifier = Modifier
                    .offset(y = 8.dp)
                    .size(44.dp)
                    .clip(AvatarShape)
                    .background(Color.White.copy(alpha = 0.10f))
                    .border(1.5.dp, SkyAccent.copy(alpha = 0.85f), AvatarShape)
                    .clickable(onClick = onAccountClick),
                contentAlignment = Alignment.Center,
            ) {
                if (!avatarUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(avatarUrl)
                            .diskCachePolicy(CachePolicy.ENABLED)
                            .crossfade(true)
                            .build(),
                        contentDescription = stringResource(R.string.account),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(AvatarShape),
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.person),
                        contentDescription = stringResource(R.string.account),
                        tint = Color.White,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }

        // Separate rounded chip strip.
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .then(glass(ChipStripShape))
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                contentPadding = PaddingValues(horizontal = 2.dp),
            ) {
                item(key = "all_chip") {
                    val selected = selectedChip == null
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (selected) Color(0xFF006B80) else Color.Transparent
                            )
                            .clickable { if (selectedChip != null) onChipClick(null) }
                            .padding(horizontal = 22.dp, vertical = 11.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.filter_all),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.82f),
                            maxLines = 1,
                        )
                    }
                }
                items(moodChips.orEmpty(), key = { it.title }) { chip ->
                    val selected = selectedChip == chip
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (selected) Color(0xFF006B80) else Color.Transparent
                            )
                            .clickable { onChipClick(if (selected) null else chip) }
                            .padding(horizontal = 22.dp, vertical = 11.dp),
                    ) {
                        Text(
                            text = chip.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) Color.White else Color.White.copy(alpha = 0.82f),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun FeedGreetingHeader(
    localOnly: Boolean,
    modifier: Modifier = Modifier,
) {
    val calendar = remember { Calendar.getInstance() }
    val hour = calendar.get(Calendar.HOUR_OF_DAY)
    val dateLabel = remember {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault())
            .format(Date())
            .uppercase(Locale.getDefault())
    }
    val greeting = when {
        localOnly -> stringResource(R.string.filter_local)
        hour in 5..11 -> stringResource(R.string.good_morning)
        hour in 12..16 -> stringResource(R.string.good_afternoon)
        hour in 17..21 -> stringResource(R.string.good_evening)
        else -> stringResource(R.string.good_night)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
    ) {
        Text(
            text = greeting,
            style = MaterialTheme.typography.headlineLarge.copy(
                fontSize = 30.sp,
                letterSpacing = (-0.6).sp,
            ),
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = if (localOnly) "OFFLINE COLLECTION" else dateLabel,
            style = MaterialTheme.typography.labelMedium.copy(letterSpacing = 0.9.sp),
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.62f),
            maxLines = 1,
        )
    }
}

private data class QuickAccessItem(
    val title: String,
    val subtitle: String,
    val iconRes: Int,
    val cardColor: Color,
    val iconGradient: List<Color>,
    val iconTint: Color,
    val onClick: () -> Unit,
)

@Composable
internal fun QuickAccessSection(
    onLikedClick: () -> Unit,
    onDownloadedClick: () -> Unit,
    onDiscoverClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = listOf(
        QuickAccessItem(
            title = stringResource(R.string.liked),
            subtitle = "Your collection",
            iconRes = R.drawable.favorite,
            cardColor = Color(0xFF064663),
            iconGradient = listOf(Color(0xFF086788), Color(0xFF81D4FA)),
            iconTint = Color(0xFFE1F5FE),
            onClick = onLikedClick,
        ),
        QuickAccessItem(
            title = stringResource(R.string.offline),
            subtitle = "Saved on device",
            iconRes = R.drawable.thumb_up_like,
            cardColor = Color(0xFF05445E),
            iconGradient = listOf(Color(0xFF0C5F7D), Color(0xFF64B5F6)),
            iconTint = Color(0xFFE3F2FD),
            onClick = onDownloadedClick,
        ),
        QuickAccessItem(
            title = "Discover",
            subtitle = "Made for you",
            iconRes = R.drawable.explore_outlined,
            cardColor = Color(0xFF4A4266),
            iconGradient = listOf(Color(0xFF6D638E), Color(0xFFC5BBE3)),
            iconTint = Color(0xFFF3F0FA),
            onClick = onDiscoverClick,
        ),
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Quick access",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(items, key = { it.title }) { item ->
                Column(
                    modifier = Modifier
                        .width(142.dp)
                        .clip(QuickCardShape)
                        .background(item.cardColor)
                        .clickable(onClick = item.onClick)
                        .padding(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(QuickIconShape)
                            .background(Brush.linearGradient(item.iconGradient)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            painter = painterResource(item.iconRes),
                            contentDescription = item.title,
                            tint = item.iconTint,
                            modifier = Modifier.size(38.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = item.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.72f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
internal fun MyGenresSection(
    genres: List<MoodAndGenres.Item>,
    onSeeAllClick: () -> Unit,
    onGenreClick: (MoodAndGenres.Item) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (genres.isEmpty()) return
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "My genres",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Tap a vibe to start instant radio",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.65f),
                )
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF0A3D52))
                    .clickable(onClick = onSeeAllClick),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.arrow_forward),
                    contentDescription = "See all genres",
                    tint = SkyAccent,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(genres, key = { it.title }) { genre ->
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f))
                        .border(0.6.dp, Color.White.copy(alpha = 0.12f), CircleShape)
                        .clickable { onGenreClick(genre) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(SkyAccent),
                    )
                    Text(
                        text = genre.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/**
 * Ultrasonic Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.ultrasonic.music.ui.screens.settings

import android.content.Context
import android.media.AudioDeviceInfo
import android.media.AudioManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Format
import com.ultrasonic.music.extensions.audioFormat
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.navigation.NavController
import com.ultrasonic.music.LocalPlayerAwareWindowInsets
import com.ultrasonic.music.LocalPlayerConnection
import com.ultrasonic.music.R
import com.ultrasonic.music.constants.AudioQuality
import com.ultrasonic.music.constants.AudioQualityKey
import com.ultrasonic.music.constants.SpatialAudioEnabledKey
import com.ultrasonic.music.constants.SpatialAudioStrengthKey
import com.ultrasonic.music.db.entities.FormatEntity
import com.ultrasonic.music.playback.audio.SpatialAudioProcessor
import com.ultrasonic.music.ui.component.IconButton
import com.ultrasonic.music.ui.component.Material3SettingsGroup
import com.ultrasonic.music.ui.component.Material3SettingsItem
import com.ultrasonic.music.ui.component.ModernSwitch
import com.ultrasonic.music.ui.utils.appTopBarWindowInsets
import com.ultrasonic.music.ui.utils.backToMain
import com.ultrasonic.music.utils.rememberEnumPreference
import com.ultrasonic.music.utils.rememberPreference
import kotlinx.coroutines.flow.MutableStateFlow

private data class ActualPlaybackInfo(
    val codec: String?,
    val bitrateBps: Int?,
    val sampleRateHz: Int?,
    val bitDepth: Int?,
    val isLossless: Boolean,
    val isAtmosStream: Boolean,
)

private fun codecLabel(mime: String?, codecs: String?): String? {
    val m = mime?.lowercase().orEmpty()
    val c = codecs?.lowercase().orEmpty()
    return when {
        m.contains("flac") || c.contains("flac") -> "FLAC"
        m.contains("opus") || c.contains("opus") -> "OPUS"
        m.contains("mp4a") || m.contains("aac") || c.contains("mp4a") || c.contains("aac") -> "AAC"
        m.contains("mp3") || m.contains("mpeg") || c.contains("mp3") || c.contains("mpeg") -> "MP3"
        m.contains("vorbis") || c.contains("vorbis") -> "OGG VORBIS"
        m.contains("eac3") || m.contains("e-ac-3") || c.contains("eac3") -> "E-AC-3"
        m.contains("ac4") || m.contains("ac-4") || c.contains("ac-4") -> "AC-4"
        m.contains("webm") || m.contains("webm") -> "WEBM"
        else -> null
    }
}

private fun buildActualPlaybackInfo(
    currentFormat: FormatEntity?,
    playerFormat: Format?,
): ActualPlaybackInfo? {
    if (currentFormat == null && playerFormat == null) return null
    val mime = playerFormat?.sampleMimeType ?: currentFormat?.mimeType
    val codecs = playerFormat?.codecs ?: currentFormat?.codecs
    val codec = codecLabel(mime, codecs)
    val sampleRate = playerFormat?.sampleRate?.takeIf { it > 0 }
        ?: currentFormat?.sampleRate?.takeIf { it > 0 }
    val bitrate = playerFormat?.bitrate?.takeIf { it > 0 }
        ?: playerFormat?.averageBitrate?.takeIf { it > 0 }
        ?: currentFormat?.bitrate?.takeIf { it > 0 }
    val isLossless = codec == "FLAC" ||
        mime?.contains("flac", ignoreCase = true) == true ||
        currentFormat?.mimeType?.contains("flac", ignoreCase = true) == true
    val bitDepth = if (isLossless && sampleRate != null && bitrate != null) {
        (bitrate.toFloat() / (sampleRate * 2f)).toInt().takeIf { it in 16..32 }
    } else null
    val lower = "${mime.orEmpty()} ${codecs.orEmpty()} ${currentFormat?.codecs.orEmpty()}".lowercase()
    val isAtmos = lower.contains("atmos") || lower.contains("eac3") || lower.contains("e-ac-3") ||
        lower.contains("ac-4") || lower.contains("ec-3")
    return ActualPlaybackInfo(
        codec = codec,
        bitrateBps = bitrate,
        sampleRateHz = sampleRate,
        bitDepth = bitDepth,
        isLossless = isLossless,
        isAtmosStream = isAtmos,
    )
}

private fun hasAtmosCapableOutput(context: Context): Boolean = runCatching {
    val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return false
    audioManager.getDevices(AudioManager.GET_DEVICES_OUTPUTS).any { device ->
        device.type == AudioDeviceInfo.TYPE_HDMI ||
            device.type == AudioDeviceInfo.TYPE_HDMI_ARC ||
            device.type == AudioDeviceInfo.TYPE_HDMI_EARC ||
            device.type == AudioDeviceInfo.TYPE_USB_HEADSET ||
            device.type == AudioDeviceInfo.TYPE_USB_DEVICE
    }
}.getOrDefault(false)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AudioQualityScreen(
    navController: NavController,
    scrollBehavior: TopAppBarScrollBehavior,
) {
    val context = LocalContext.current
    val playerConnection = LocalPlayerConnection.current
    val (audioQuality, onAudioQualityChange) = rememberEnumPreference(
        AudioQualityKey,
        defaultValue = AudioQuality.AUTO,
    )
    val (spatialEnabled, onSpatialEnabledChange) = rememberPreference(
        SpatialAudioEnabledKey,
        defaultValue = false,
    )
    val (spatialStrength, onSpatialStrengthChange) = rememberPreference(
        SpatialAudioStrengthKey,
        defaultValue = SpatialAudioProcessor.DEFAULT_STRENGTH,
    )

    val fallbackFormatFlow = remember { MutableStateFlow<FormatEntity?>(null) }
    val formatFlow = playerConnection?.currentFormat ?: fallbackFormatFlow
    val currentFormat by formatFlow.collectAsStateWithLifecycle(initialValue = null)

    val fallbackPlayerFlow = remember { MutableStateFlow<ExoPlayer?>(null) }
    val playerFlow = playerConnection?.service?.playerFlow ?: fallbackPlayerFlow
    val activePlayer by playerFlow.collectAsStateWithLifecycle(initialValue = null)

    var playerFormat by remember(activePlayer) { mutableStateOf<Format?>(activePlayer?.audioFormat) }
    DisposableEffect(activePlayer) {
        val target = activePlayer
        if (target == null) {
            playerFormat = null
            onDispose { }
        } else {
            playerFormat = target.audioFormat
            val listener = object : Player.Listener {
                override fun onEvents(player: Player, events: Player.Events) {
                    if (events.contains(Player.EVENT_TRACKS_CHANGED) ||
                        events.contains(Player.EVENT_POSITION_DISCONTINUITY) ||
                        events.contains(Player.EVENT_IS_PLAYING_CHANGED)
                    ) {
                        playerFormat = player.audioFormat
                    }
                }
            }
            target.addListener(listener)
            onDispose { target.removeListener(listener) }
        }
    }

    val actual = buildActualPlaybackInfo(currentFormat, playerFormat)
    val atmosOutput = remember(context) { hasAtmosCapableOutput(context) }

    Column(
        Modifier
            .windowInsetsPadding(
                LocalPlayerAwareWindowInsets.current.only(
                    WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom
                )
            )
            .padding(horizontal = 16.dp)
    ) {
        LazyColumn {
            item {
                Spacer(
                    Modifier.windowInsetsPadding(
                        LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Top)
                    )
                )
            }

            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, bottom = 20.dp),
                ) {
                    Column(Modifier.padding(20.dp)) {
                        Text(
                            text = "NOW PLAYING",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.height(8.dp))
                        if (actual == null) {
                            Text(
                                text = "Nothing playing",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Start a track to see its actual codec, bitrate, sample rate and bit depth.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        } else {
                            val headline = buildList {
                                add(actual.codec ?: "UNKNOWN")
                                if (actual.bitDepth != null) add("${actual.bitDepth}-bit")
                                if (actual.sampleRateHz != null) {
                                    val khz = actual.sampleRateHz / 1000f
                                    add(if (actual.sampleRateHz % 1000 == 0) "${actual.sampleRateHz / 1000} kHz" else "%.1f kHz".format(khz))
                                }
                            }.joinToString(" · ")
                            Text(
                                text = headline,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = if (actual.isLossless) "Lossless stream — actual decoded quality" else "Lossy stream — actual decoded quality",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(12.dp))
                            HorizontalDivider()
                            Spacer(Modifier.height(12.dp))
                            Row(Modifier.fillMaxWidth()) {
                                StatColumn("Codec", actual.codec ?: "—", Modifier.weight(1f))
                                StatColumn(
                                    "Bitrate",
                                    actual.bitrateBps?.let { "${it / 1000} kbps" } ?: "—",
                                    Modifier.weight(1f),
                                )
                                StatColumn(
                                    "Sample rate",
                                    actual.sampleRateHz?.let { "${it / 1000f} kHz" } ?: "—",
                                    Modifier.weight(1f),
                                )
                                StatColumn(
                                    "Bit depth",
                                    actual.bitDepth?.let { "$it-bit" } ?: "—",
                                    Modifier.weight(1f),
                                )
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = when {
                                    actual.isLossless && actual.bitDepth != null && (actual.bitDepth > 16 || (actual.sampleRateHz ?: 0) > 48000) ->
                                        "Playing hi-res lossless FLAC."
                                    actual.isLossless -> "Playing CD-quality lossless FLAC."
                                    currentFormat?.let { it.mimeType.contains("mp4a") || it.mimeType.contains("webm") || it.mimeType.contains("aac") || it.mimeType.contains("opus") } == true ->
                                        "This track is only available lossily (AAC/Opus). It stays honestly marked lossy."
                                    else -> "Playing the best lossy stream available for this track."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item {
                Material3SettingsGroup(
                    title = "Streaming quality",
                    items = AudioQuality.entries.map { tier ->
                        Material3SettingsItem(
                            leadingContent = {
                                RadioButton(
                                    selected = audioQuality == tier,
                                    onClick = null,
                                )
                            },
                            title = { Text(tier.tierLabel()) },
                            description = {
                                Text(
                                    when (tier) {
                                        AudioQuality.AUTO -> "Best available for your connection. Falls back automatically."
                                        AudioQuality.HI_RES_LOSSLESS -> "Up to 24-bit / 192 kHz FLAC. Falls back Lossless → High → Data Saver."
                                        AudioQuality.LOSSLESS -> "16-bit / 44.1 kHz CD-quality FLAC."
                                        AudioQuality.HIGH -> "Up to 256 kbps AAC / Opus. YouTube-only tracks stay lossy."
                                        AudioQuality.LOW -> "Data Saver — lower bitrate to save mobile data."
                                    }
                                )
                            },
                            onClick = { onAudioQualityChange(tier) },
                        )
                    },
                )
            }

            item {
                Text(
                    text = "Fallback chain: Hi-Res Lossless → Lossless → High → Data Saver. The badge always shows what is actually playing, so lossy YouTube-only tracks are never mislabelled.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                )
            }

            item {
                Material3SettingsGroup(
                    title = "Spatial Audio",
                    items = buildList {
                        add(
                            Material3SettingsItem(
                                icon = painterResource(R.drawable.graphic_eq),
                                title = { Text("Spatial Audio") },
                                description = {
                                    Text(
                                        "On-device stereo virtualization for a wider headphone soundstage. True Dolby Atmos passthrough is used only when both your output device and the actual stream support it."
                                    )
                                },
                                trailingContent = {
                                    ModernSwitch(
                                        checked = spatialEnabled,
                                        onCheckedChange = onSpatialEnabledChange,
                                    )
                                },
                                onClick = { onSpatialEnabledChange(!spatialEnabled) },
                            )
                        )
                        if (spatialEnabled) {
                            add(
                                Material3SettingsItem(
                                    icon = painterResource(R.drawable.graphic_eq),
                                    title = { Text("Virtualization strength") },
                                    description = {
                                        Column {
                                            Text("${(spatialStrength * 100).toInt()}%")
                                            Slider(
                                                value = spatialStrength,
                                                onValueChange = onSpatialStrengthChange,
                                                valueRange = 0f..1f,
                                            )
                                        }
                                    },
                                )
                            )
                        }
                        add(
                            Material3SettingsItem(
                                title = { Text("Dolby Atmos status") },
                                description = {
                                    Text(
                                        when {
                                            actual?.isAtmosStream == true && atmosOutput ->
                                                "Atmos stream detected and a compatible output is connected. Passthrough is used when the device allows it."
                                            actual?.isAtmosStream == true ->
                                                "Atmos stream detected, but this output cannot carry Atmos passthrough. Playing spatialized stereo instead."
                                            atmosOutput ->
                                                "Compatible output connected. No native Atmos stream is playing, so stereo tracks use on-device virtualization."
                                            else ->
                                                "No native Atmos stream playing and no passthrough-capable output detected. Stereo tracks use on-device virtualization — no simulated Atmos badge."
                                        }
                                    )
                                },
                            )
                        )
                    },
                )
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    TopAppBar(
        windowInsets = appTopBarWindowInsets(),
        title = { Text("Audio Quality") },
        navigationIcon = {
            IconButton(
                onClick = navController::navigateUp,
                onLongClick = navController::backToMain,
            ) {
                Icon(
                    painter = painterResource(R.drawable.arrow_back),
                    contentDescription = null,
                )
            }
        },
        scrollBehavior = scrollBehavior,
    )
}

@Composable
private fun StatColumn(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

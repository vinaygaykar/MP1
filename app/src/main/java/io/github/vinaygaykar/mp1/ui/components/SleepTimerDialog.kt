package io.github.vinaygaykar.mp1.ui.components

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.vinaygaykar.mp1.ui.theme.MusicPlayerTheme

enum class SleepTimerType {
    TIME,
    TRACK
}

sealed interface SleepTimerOption {
    data class TimeBased(val minutes: Int) : SleepTimerOption
    data class TrackBased(val count: Int) : SleepTimerOption
}

/**
 * Multi-page dialog for setting a sleep timer (2 Steps: Select timer type -> Select time duration / number of tracks -> DONE).
 */
@Composable
fun SleepTimerDialog(
    onDismissRequest: () -> Unit,
    onStartTimer: (SleepTimerOption) -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(28.dp)),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
        ) {
            SleepTimerDialogContent(
                onDismissRequest = onDismissRequest,
                onStartTimer = onStartTimer,
            )
        }
    }
}

@Composable
fun SleepTimerDialogContent(
    onDismissRequest: () -> Unit,
    onStartTimer: (SleepTimerOption) -> Unit,
) {
    var currentPage by remember { mutableIntStateOf(1) }
    var selectedType by remember { mutableStateOf(SleepTimerType.TIME) }
    var selectedMinutes by remember { mutableIntStateOf(30) }
    var selectedTracks by remember { mutableIntStateOf(3) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Top Bar: Title & Back Navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            if (currentPage > 1) {
                IconButton(onClick = { currentPage -= 1 }) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            } else {
                Spacer(modifier = Modifier.size(48.dp))
            }

            Text(
                text = when (currentPage) {
                    1 -> "Select timer type"
                    else -> if (selectedType == SleepTimerType.TIME) "Select time duration" else "Select number of tracks"
                },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.size(48.dp))
        }

        // 2-Step Page Indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            repeat(2) { step ->
                val pageNum = step + 1
                val isActive = pageNum == currentPage
                val isCompleted = pageNum < currentPage

                Box(
                    modifier = Modifier
                        .size(if (isActive) 28.dp else 22.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isActive -> MaterialTheme.colorScheme.primary
                                isCompleted -> MaterialTheme.colorScheme.primaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    if (isCompleted) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(14.dp),
                        )
                    } else {
                        Text(
                            text = "$pageNum",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (step < 1) {
                    Box(
                        modifier = Modifier
                            .width(48.dp)
                            .height(3.dp)
                            .padding(horizontal = 4.dp)
                            .clip(CircleShape)
                            .background(
                                if (step + 1 < currentPage) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.surfaceVariant
                            )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Animated Multi-page Transition Container
        AnimatedContent(
            targetState = currentPage,
            transitionSpec = {
                val forward = targetState > initialState
                if (forward) {
                    (slideInHorizontally { width -> width } + fadeIn()).togetherWith(
                        slideOutHorizontally { width -> -width } + fadeOut()
                    )
                } else {
                    (slideInHorizontally { width -> -width } + fadeIn()).togetherWith(
                        slideOutHorizontally { width -> width } + fadeOut()
                    )
                }.using(SizeTransform(clip = false))
            },
            label = "SleepTimerPageTransition",
        ) { page ->
            when (page) {
                1 -> PageOneTypeSelection(
                    selectedType = selectedType,
                    onSelectType = { type ->
                        selectedType = type
                        currentPage = 2
                    },
                    onDismissRequest = onDismissRequest,
                )
                else -> if (selectedType == SleepTimerType.TIME) {
                    PageTwoTimeSelection(
                        minutes = selectedMinutes,
                        onMinutesChange = { selectedMinutes = it },
                        onDone = {
                            onStartTimer(SleepTimerOption.TimeBased(selectedMinutes))
                            onDismissRequest()
                        },
                        onDismissRequest = onDismissRequest,
                    )
                } else {
                    PageTwoTrackSelection(
                        tracks = selectedTracks,
                        onTracksChange = { selectedTracks = it },
                        onDone = {
                            onStartTimer(SleepTimerOption.TrackBased(selectedTracks))
                            onDismissRequest()
                        },
                        onDismissRequest = onDismissRequest,
                    )
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// PAGE 1: Select Timer Type
// -----------------------------------------------------------------------------
@Composable
private fun PageOneTypeSelection(
    selectedType: SleepTimerType,
    onSelectType: (SleepTimerType) -> Unit,
    onDismissRequest: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Choose how you want the timer to stop playback:",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )

        TimerTypeCard(
            title = "Time-based Timer",
            subtitle = "Stop music automatically after a set duration (e.g. 15, 30, 45 minutes)",
            icon = Icons.Rounded.Timer,
            isSelected = selectedType == SleepTimerType.TIME,
            onClick = { onSelectType(SleepTimerType.TIME) },
        )

        TimerTypeCard(
            title = "Track-based Timer",
            subtitle = "Stop music automatically after completing a set number of songs",
            icon = Icons.Rounded.MusicNote,
            isSelected = selectedType == SleepTimerType.TRACK,
            onClick = { onSelectType(SleepTimerType.TRACK) },
        )

        Spacer(modifier = Modifier.height(4.dp))

        OutlinedButton(
            onClick = onDismissRequest,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text("Cancel")
        }
    }
}

@Composable
private fun TimerTypeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val borderColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent
    val backgroundColor = if (isSelected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    }

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, borderColor, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        color = backgroundColor,
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(24.dp),
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

// -----------------------------------------------------------------------------
// PAGE 2: Time Duration Selection
// -----------------------------------------------------------------------------
@Composable
private fun PageTwoTimeSelection(
    minutes: Int,
    onMinutesChange: (Int) -> Unit,
    onDone: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    val presets = listOf(15, 30, 45, 60, 90, 120)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Large Number Display with +/- Controls
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth(),
        ) {
            IconButton(
                onClick = { if (minutes > 5) onMinutesChange(minutes - 5) },
                enabled = minutes > 5,
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Decrease time")
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                Text(
                    text = "$minutes",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = if (minutes == 1) "minute" else "minutes",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            IconButton(
                onClick = { if (minutes < 180) onMinutesChange(minutes + 5) },
                enabled = minutes < 180,
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Increase time")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Custom Slider
        Slider(
            value = minutes.toFloat(),
            onValueChange = { onMinutesChange(it.toInt()) },
            valueRange = 5f..120f,
            steps = 22, // Steps of 5 min from 5 to 120
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Preset Chips
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            presets.forEach { preset ->
                FilterChip(
                    selected = minutes == preset,
                    onClick = { onMinutesChange(preset) },
                    label = { Text("$preset min") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
        ) {
            Icon(Icons.Rounded.Check, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("DONE", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onDismissRequest,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text("Cancel")
        }
    }
}

// -----------------------------------------------------------------------------
// PAGE 2 (Alt): Track Count Selection
// -----------------------------------------------------------------------------
@Composable
private fun PageTwoTrackSelection(
    tracks: Int,
    onTracksChange: (Int) -> Unit,
    onDone: () -> Unit,
    onDismissRequest: () -> Unit,
) {
    val presets = listOf(1, 2, 3, 5, 10, 15)

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Large Number Display with +/- Controls
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth(),
        ) {
            IconButton(
                onClick = { if (tracks > 1) onTracksChange(tracks - 1) },
                enabled = tracks > 1,
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Decrease tracks")
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                Text(
                    text = "$tracks",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = if (tracks == 1) "track" else "tracks",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            IconButton(
                onClick = { if (tracks < 25) onTracksChange(tracks + 1) },
                enabled = tracks < 25,
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Increase tracks")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Custom Slider
        Slider(
            value = tracks.toFloat(),
            onValueChange = { onTracksChange(it.toInt()) },
            valueRange = 1f..20f,
            steps = 18,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier.fillMaxWidth(),
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Preset Chips
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            presets.forEach { preset ->
                FilterChip(
                    selected = tracks == preset,
                    onClick = { onTracksChange(preset) },
                    label = { Text(if (preset == 1) "1 song" else "$preset songs") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
        ) {
            Icon(Icons.Rounded.Check, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("DONE", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onDismissRequest,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text("Cancel")
        }
    }
}

// -----------------------------------------------------------------------------
// ACTIVE TIMER CANCELLATION DIALOG
// -----------------------------------------------------------------------------
/**
 * Dialog to cancel an active sleep timer, displaying active timer details.
 */
@Composable
fun CancelSleepTimerDialog(
    activeTimerDescription: String,
    onDismissRequest: () -> Unit,
    onCancelTimer: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(28.dp)),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
        ) {
            CancelSleepTimerDialogContent(
                activeTimerDescription = activeTimerDescription,
                onDismissRequest = onDismissRequest,
                onCancelTimer = onCancelTimer,
            )
        }
    }
}

@Composable
fun CancelSleepTimerDialogContent(
    activeTimerDescription: String,
    onDismissRequest: () -> Unit,
    onCancelTimer: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.errorContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.Timer,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(28.dp),
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Active Sleep Timer",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = activeTimerDescription,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                onCancelTimer()
                onDismissRequest()
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error,
                contentColor = MaterialTheme.colorScheme.onError,
            ),
        ) {
            Icon(Icons.Rounded.Close, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Cancel Sleep Timer", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onDismissRequest,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
        ) {
            Text("Cancel")
        }
    }
}

// -----------------------------------------------------------------------------
// COMPOSE PREVIEWS
// -----------------------------------------------------------------------------
@Preview(name = "Page 1: Type Selection", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun SleepTimerDialogPageOnePreview() {
    MusicPlayerTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            SleepTimerDialogContent(
                onDismissRequest = {},
                onStartTimer = {},
            )
        }
    }
}

@Preview(name = "Page 2: Time Duration Selection", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun SleepTimerDialogPageTwoTimePreview() {
    MusicPlayerTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Box(modifier = Modifier.padding(24.dp)) {
                PageTwoTimeSelection(
                    minutes = 30,
                    onMinutesChange = {},
                    onDone = {},
                    onDismissRequest = {},
                )
            }
        }
    }
}

@Preview(name = "Page 2: Track Count Selection", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun SleepTimerDialogPageTwoTrackPreview() {
    MusicPlayerTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Box(modifier = Modifier.padding(24.dp)) {
                PageTwoTrackSelection(
                    tracks = 3,
                    onTracksChange = {},
                    onDone = {},
                    onDismissRequest = {},
                )
            }
        }
    }
}

@Preview(name = "Cancel Active Timer Dialog", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun CancelSleepTimerDialogPreview() {
    MusicPlayerTheme {
        Surface(color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            CancelSleepTimerDialogContent(
                activeTimerDescription = "Time-based timer: 14 minutes remaining",
                onDismissRequest = {},
                onCancelTimer = {},
            )
        }
    }
}

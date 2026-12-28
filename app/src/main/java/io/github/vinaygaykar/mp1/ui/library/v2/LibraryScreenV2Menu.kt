package io.github.vinaygaykar.mp1.ui.library.v2

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.vinaygaykar.mp1.R
import io.github.vinaygaykar.mp1.ui.components.utils.rememberWindowLayoutInfo
import io.github.vinaygaykar.mp1.ui.theme.MusicPlayerTheme

/**
 * Reusable category item component for Level 1 Category Menu.
 */
@Composable
internal fun CategoryCardItem(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    horizontalPadding: Dp = 4.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = horizontalPadding),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

/**
 * Level 1 Screen: Category Selection Menu.
 */
@Composable
internal fun CategoryMenuScreen(
    detailProgress: Float,
    screenWidthPx: Float,
    onOpenCategory: (LibraryCategory) -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
    isUpdateAvailable: Boolean = false,
    onUpdateClick: () -> Unit = {}
) {
    val (isWideWindow, isCompactHeight) = rememberWindowLayoutInfo()

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                translationX = -(detailProgress * screenWidthPx / 3f)
            }
    ) {
        when {
            isWideWindow -> {
                CategoryMenuLandscapeContent(
                    onOpenCategory = onOpenCategory,
                    onSettingsClick = onSettingsClick,
                    isUpdateAvailable = isUpdateAvailable,
                    onUpdateClick = onUpdateClick
                )
            }
            isCompactHeight -> {
                CategoryMenuCompactContent(
                    onOpenCategory = onOpenCategory,
                    onSettingsClick = onSettingsClick,
                    isUpdateAvailable = isUpdateAvailable,
                    onUpdateClick = onUpdateClick
                )
            }
            else -> {
                CategoryMenuPortraitContent(
                    onOpenCategory = onOpenCategory,
                    onSettingsClick = onSettingsClick,
                    isUpdateAvailable = isUpdateAvailable,
                    onUpdateClick = onUpdateClick
                )
            }
        }
    }
}

@Composable
private fun CategoryMenuCompactContent(
    onOpenCategory: (LibraryCategory) -> Unit,
    onSettingsClick: () -> Unit,
    isUpdateAvailable: Boolean,
    onUpdateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .displayCutoutPadding()
            .verticalScroll(scrollState)
    ) {
        // Child root with current padding
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Spacer(modifier = Modifier.height(16.dp))

            // Header Row: App Icon on left, Search, Settings & Update (if available) on right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_icon_og),
                    contentDescription = "App Icon",
                    modifier = Modifier.size(64.dp)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { onOpenCategory(LibraryCategory.SEARCH) },
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        onClick = onSettingsClick,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (isUpdateAvailable) {
                        Surface(
                            onClick = onUpdateClick,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.tertiaryContainer,
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = "Update Available",
                                    tint = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                            }
                        }
                    }
                }
            }

            // Category List Content
            CategoryCardItem(
                title = LibraryCategory.PLAYLISTS.title,
                onClick = { onOpenCategory(LibraryCategory.PLAYLISTS) }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            CategoryCardItem(
                title = LibraryCategory.SONGS.title,
                onClick = { onOpenCategory(LibraryCategory.SONGS) }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            CategoryCardItem(
                title = LibraryCategory.ALBUMS.title,
                onClick = { onOpenCategory(LibraryCategory.ALBUMS) }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            CategoryCardItem(
                title = LibraryCategory.ARTISTS.title,
                onClick = { onOpenCategory(LibraryCategory.ARTISTS) }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            CategoryCardItem(
                title = LibraryCategory.GENRES.title,
                onClick = { onOpenCategory(LibraryCategory.GENRES) }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun CategoryMenuPortraitContent(
    onOpenCategory: (LibraryCategory) -> Unit,
    onSettingsClick: () -> Unit,
    isUpdateAvailable: Boolean,
    onUpdateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(bottom = 48.dp)
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            val titleColor = MaterialTheme.colorScheme.onSurfaceVariant

            // Hero Header Space containing MP.1 Title + App Icon aligned to top
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, bottom = 12.dp, top = 16.dp),
                contentAlignment = Alignment.TopStart
            ) {
                val maxW = this.maxWidth
                val fontSize = minOf(maxW.value * 0.22f, 76f).sp

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "MP.1",
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = fontSize,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        color = titleColor,
                        maxLines = 1,
                        softWrap = false
                    )
                    Image(
                        painter = painterResource(id = R.drawable.ic_icon_og),
                        contentDescription = "App Icon",
                        modifier = Modifier.size(72.dp)
                    )
                }
            }
        }

        // Category List Content + Search, Settings & Update Buttons
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 8.dp)
            ) {
                Surface(
                    onClick = { onOpenCategory(LibraryCategory.SEARCH) },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    onClick = onSettingsClick,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (isUpdateAvailable) {
                    Surface(
                        onClick = onUpdateClick,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Update Available",
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }

            CategoryCardItem(
                title = LibraryCategory.PLAYLISTS.title,
                onClick = { onOpenCategory(LibraryCategory.PLAYLISTS) },
                horizontalPadding = 20.dp
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            CategoryCardItem(
                title = LibraryCategory.SONGS.title,
                onClick = { onOpenCategory(LibraryCategory.SONGS) },
                horizontalPadding = 20.dp
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            CategoryCardItem(
                title = LibraryCategory.ALBUMS.title,
                onClick = { onOpenCategory(LibraryCategory.ALBUMS) },
                horizontalPadding = 20.dp
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            CategoryCardItem(
                title = LibraryCategory.ARTISTS.title,
                onClick = { onOpenCategory(LibraryCategory.ARTISTS) },
                horizontalPadding = 20.dp
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            CategoryCardItem(
                title = LibraryCategory.GENRES.title,
                onClick = { onOpenCategory(LibraryCategory.GENRES) },
                horizontalPadding = 20.dp
            )
        }
    }
}

@Composable
private fun CategoryMenuLandscapeContent(
    onOpenCategory: (LibraryCategory) -> Unit,
    onSettingsClick: () -> Unit,
    isUpdateAvailable: Boolean,
    onUpdateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = modifier
            .fillMaxSize()
            .displayCutoutPadding()
    ) {
        val titleColor = MaterialTheme.colorScheme.onSurfaceVariant

        // 1st Pane: MP.1 Title on left, Logo on right occupying complete width of parent
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .weight(1f)
                .padding(start = 24.dp, end = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                Spacer(modifier = Modifier.height(16.dp))
                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.TopStart
                ) {
                    val maxW = this.maxWidth
                    val maxH = this.maxHeight
                    val fontSize = minOf(maxW.value * 0.22f, maxH.value * 0.45f, 76f).sp

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "MP.1",
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = fontSize,
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            ),
                            color = titleColor,
                            maxLines = 1,
                            softWrap = false
                        )
                        Image(
                            painter = painterResource(id = R.drawable.ic_icon_og),
                            contentDescription = "App Icon",
                            modifier = Modifier.size(72.dp)
                        )
                    }
                }
            }

            // Search, Settings & Update Buttons at bottom right of 1st Pane
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Surface(
                    onClick = { onOpenCategory(LibraryCategory.SEARCH) },
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    onClick = onSettingsClick,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (isUpdateAvailable) {
                    Surface(
                        onClick = onUpdateClick,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Update Available",
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }
                }
            }
        }

        // 2nd Pane: Category List Content
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .weight(1f)
                .padding(start = 12.dp, end = 12.dp)
                .verticalScroll(scrollState),
            verticalArrangement = Arrangement.Bottom
        ) {
            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Spacer(modifier = Modifier.height(16.dp))

            // Category List Content
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                CategoryCardItem(
                    title = LibraryCategory.PLAYLISTS.title,
                    onClick = { onOpenCategory(LibraryCategory.PLAYLISTS) }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                CategoryCardItem(
                    title = LibraryCategory.SONGS.title,
                    onClick = { onOpenCategory(LibraryCategory.SONGS) }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                CategoryCardItem(
                    title = LibraryCategory.ALBUMS.title,
                    onClick = { onOpenCategory(LibraryCategory.ALBUMS) }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                CategoryCardItem(
                    title = LibraryCategory.ARTISTS.title,
                    onClick = { onOpenCategory(LibraryCategory.ARTISTS) }
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                CategoryCardItem(
                    title = LibraryCategory.GENRES.title,
                    onClick = { onOpenCategory(LibraryCategory.GENRES) }
                )
            }
        }
    }
}

@Preview(
    name = "Category Menu - Portrait Light",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Category Menu - Portrait Dark",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Category Menu - Landscape Light",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Category Menu - Landscape Dark",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Category Menu - Compact Light",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Category Menu - Compact Dark",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun CategoryMenuScreenPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            CategoryMenuScreen(
                detailProgress = 0f,
                screenWidthPx = 1080f,
                onOpenCategory = {},
                onSettingsClick = {},
                isUpdateAvailable = true
            )
        }
    }
}

package io.github.vinaygaykar.mp1.ui.library.v2

import android.app.Activity
import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.vinaygaykar.mp1.R
import io.github.vinaygaykar.mp1.domain.models.Playlist
import io.github.vinaygaykar.mp1.ui.components.NoticeBanner
import io.github.vinaygaykar.mp1.ui.theme.MusicPlayerTheme

/**
 * Reusable category item component for Level 1 Category Menu.
 */
@Composable
internal fun CategoryCardItem(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 4.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * Level 1 Screen: Category Selection Menu.
 */
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
internal fun CategoryMenuScreen(
    uiState: LibraryUiState,
    displayFolder: String?,
    detailProgress: Float,
    screenWidthPx: Float,
    onOpenCategory: (LibraryCategory) -> Unit,
    onSettingsClick: () -> Unit,
    onOpenScanLocations: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val windowSizeClass = activity?.let { calculateWindowSizeClass(it) }

    val widthClass = windowSizeClass?.widthSizeClass
    val heightClass = windowSizeClass?.heightSizeClass

    val isWideWindow = if (widthClass != null) {
        widthClass != WindowWidthSizeClass.Compact
    } else {
        val configuration = LocalConfiguration.current
        configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    }

    val isCompactHeight = if (heightClass != null) {
        heightClass == WindowHeightSizeClass.Compact
    } else {
        val configuration = LocalConfiguration.current
        configuration.screenHeightDp < 500
    }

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
                    uiState = uiState,
                    displayFolder = displayFolder,
                    onOpenCategory = onOpenCategory,
                    onSettingsClick = onSettingsClick,
                    onOpenScanLocations = onOpenScanLocations
                )
            }
            isCompactHeight -> {
                CategoryMenuCompactContent(
                    uiState = uiState,
                    displayFolder = displayFolder,
                    onOpenCategory = onOpenCategory,
                    onSettingsClick = onSettingsClick,
                    onOpenScanLocations = onOpenScanLocations
                )
            }
            else -> {
                CategoryMenuPortraitContent(
                    uiState = uiState,
                    displayFolder = displayFolder,
                    onOpenCategory = onOpenCategory,
                    onSettingsClick = onSettingsClick,
                    onOpenScanLocations = onOpenScanLocations
                )
            }
        }
    }
}

@Composable
private fun CategoryMenuCompactContent(
    uiState: LibraryUiState,
    displayFolder: String?,
    onOpenCategory: (LibraryCategory) -> Unit,
    onSettingsClick: () -> Unit,
    onOpenScanLocations: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .displayCutoutPadding()
            .verticalScroll(scrollState)
    ) {
        // Scan Notice Banner
        AnimatedVisibility(
            visible = uiState.isScanning,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        ) {
            NoticeBanner(
                title = "Library scan in progress...",
                subtitle = if (!displayFolder.isNullOrBlank()) "Scanning $displayFolder" else null,
                onClick = onOpenScanLocations,
                trailingContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Scan Directories",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )
        }

        // Child root with current padding
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Spacer(modifier = Modifier.height(16.dp))

            // Header Row: App Icon on left, Search & Settings on right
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
                                tint = MaterialTheme.colorScheme.onSurface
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
                                tint = MaterialTheme.colorScheme.onSurface
                            )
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
        }

        Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun CategoryMenuPortraitContent(
    uiState: LibraryUiState,
    displayFolder: String?,
    onOpenCategory: (LibraryCategory) -> Unit,
    onSettingsClick: () -> Unit,
    onOpenScanLocations: () -> Unit,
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
            // Scan Notice Banner (edge-to-edge horizontally)
            AnimatedVisibility(
                visible = uiState.isScanning,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
                modifier = Modifier.fillMaxWidth()
            ) {
                NoticeBanner(
                    title = "Library scan in progress...",
                    subtitle = if (!displayFolder.isNullOrBlank()) "Scanning $displayFolder" else null,
                    onClick = onOpenScanLocations,
                    trailingContent = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open Scan Directories",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                )
            }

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
                            fontWeight = FontWeight.ExtraBold,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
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

        // Category List Content + Search & Settings Buttons
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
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
                            tint = MaterialTheme.colorScheme.onSurface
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
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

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
        }
    }
}

@Composable
private fun CategoryMenuLandscapeContent(
    uiState: LibraryUiState,
    displayFolder: String?,
    onOpenCategory: (LibraryCategory) -> Unit,
    onSettingsClick: () -> Unit,
    onOpenScanLocations: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .displayCutoutPadding()
    ) {
        Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))

        // Scan Notice Banner (edge-to-edge horizontally)
        AnimatedVisibility(
            visible = uiState.isScanning,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
            modifier = Modifier.fillMaxWidth()
        ) {
            NoticeBanner(
                title = "Library scan in progress...",
                subtitle = if (!displayFolder.isNullOrBlank()) "Scanning $displayFolder" else null,
                onClick = onOpenScanLocations,
                trailingContent = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Scan Directories",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            // 1st Pane: MP.1 Title on left, Logo on right occupying complete width of parent
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f)
                    .padding(start = 24.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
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
                                    fontWeight = FontWeight.ExtraBold,
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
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

                // Search & Settings Buttons at bottom right of 1st Pane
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
                                tint = MaterialTheme.colorScheme.onSurface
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
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }

            // 2nd Pane: Category List Content
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f)
                    .padding(start = 12.dp, end = 12.dp, bottom = 24.dp)
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.Bottom
            ) {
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
                }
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
                uiState = LibraryUiState(
                    playlists = listOf(Playlist(id = 1L, name = "Favorites", songCount = 12)),
                    isScanning = false
                ),
                displayFolder = null,
                detailProgress = 0f,
                screenWidthPx = 1080f,
                onOpenCategory = {},
                onSettingsClick = {},
                onOpenScanLocations = {}
            )
        }
    }
}

@Preview(
    name = "Category Menu - Notice Bar Portrait",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Category Menu - Notice Bar Landscape",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Category Menu - Notice Bar Compact",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun CategoryMenuScreenScanningPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            CategoryMenuScreen(
                uiState = LibraryUiState(
                    playlists = listOf(Playlist(id = 1L, name = "Favorites", songCount = 12)),
                    isScanning = true
                ),
                displayFolder = "Music/Downloads",
                detailProgress = 0f,
                screenWidthPx = 1080f,
                onOpenCategory = {},
                onSettingsClick = {},
                onOpenScanLocations = {}
            )
        }
    }
}
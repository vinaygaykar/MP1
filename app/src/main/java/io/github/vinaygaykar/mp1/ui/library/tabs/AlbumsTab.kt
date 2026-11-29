package io.github.vinaygaykar.mp1.ui.library.tabs

import android.app.Activity
import android.content.res.Configuration
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import io.github.vinaygaykar.mp1.domain.models.Album
import io.github.vinaygaykar.mp1.ui.components.EmptyState
import io.github.vinaygaykar.mp1.ui.theme.MusicPlayerTheme

private const val EMPTY_STATE_MESSAGE = "No Albums found.\nScan a folder from Settings."

@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun AlbumsTab(
    albums: List<Album>,
    onAlbumClick: (Album) -> Unit = {},
    contentPadding: PaddingValues = PaddingValues(),
    onSearchClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    detailProgress: Float = 1f,
    categoryKey: Any? = null,
    isSplashActive: Boolean = false,
    isCategoryEntranceComplete: Boolean = false
) {
    if (albums.isEmpty()) {
        EmptyState(
            message = EMPTY_STATE_MESSAGE,
            modifier = Modifier.padding(contentPadding)
        )
        return
    }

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

    when {
        isWideWindow -> {
            AlbumsTabLandscape(
                albums = albums,
                onAlbumClick = onAlbumClick,
                contentPadding = contentPadding,
                detailProgress = detailProgress,
                categoryKey = categoryKey,
                isSplashActive = isSplashActive,
                isCategoryEntranceComplete = isCategoryEntranceComplete
            )
        }
        isCompactHeight -> {
            AlbumsTabCompact(
                albums = albums,
                onAlbumClick = onAlbumClick,
                contentPadding = contentPadding,
                detailProgress = detailProgress,
                categoryKey = categoryKey,
                isSplashActive = isSplashActive,
                isCategoryEntranceComplete = isCategoryEntranceComplete
            )
        }
        else -> {
            AlbumsTabPortrait(
                albums = albums,
                onAlbumClick = onAlbumClick,
                contentPadding = contentPadding,
                detailProgress = detailProgress,
                categoryKey = categoryKey,
                isSplashActive = isSplashActive,
                isCategoryEntranceComplete = isCategoryEntranceComplete
            )
        }
    }
}

@Composable
private fun AlbumsTabPortrait(
    albums: List<Album>,
    onAlbumClick: (Album) -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
    detailProgress: Float = 1f,
    categoryKey: Any? = null,
    isSplashActive: Boolean = false,
    isCategoryEntranceComplete: Boolean = false
) {
    AlbumGridPunk2(
        albums = albums,
        onAlbumClick = onAlbumClick,
        contentPadding = contentPadding,
        detailProgress = detailProgress,
        categoryKey = categoryKey,
        isSplashActive = isSplashActive,
        isCategoryEntranceComplete = isCategoryEntranceComplete
    )
}

@Composable
private fun AlbumsTabCompact(
    albums: List<Album>,
    onAlbumClick: (Album) -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
    detailProgress: Float = 1f,
    categoryKey: Any? = null,
    isSplashActive: Boolean = false,
    isCategoryEntranceComplete: Boolean = false
) {
    AlbumGridClean(
        albums = albums,
        onAlbumClick = { album, _, _ -> onAlbumClick(album) },
        contentPadding = contentPadding,
        detailProgress = detailProgress,
        categoryKey = categoryKey,
        isSplashActive = isSplashActive,
        isCategoryEntranceComplete = isCategoryEntranceComplete
    )
}

@Composable
private fun AlbumsTabLandscape(
    albums: List<Album>,
    onAlbumClick: (Album) -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
    detailProgress: Float = 1f,
    categoryKey: Any? = null,
    isSplashActive: Boolean = false,
    isCategoryEntranceComplete: Boolean = false
) {
    AlbumGridCompact(
        albums = albums,
        onAlbumClick = onAlbumClick,
        contentPadding = contentPadding,
        detailProgress = detailProgress,
        categoryKey = categoryKey,
        isSplashActive = isSplashActive,
        isCategoryEntranceComplete = isCategoryEntranceComplete
    )
}

private val sampleAlbums = listOf(
    Album(
        id = "1",
        name = "Abbey Road",
        artist = "The Beatles",
        year = 1969,
        artworkUri = null,
        trackCount = 17
    ),
    Album(
        id = "2",
        name = "Back in Black",
        artist = "AC/DC",
        year = 1980,
        artworkUri = null,
        trackCount = 10
    ),
    Album(
        id = "3",
        name = "Dark Side of the Moon",
        artist = "Pink Floyd",
        year = 1973,
        artworkUri = null,
        trackCount = 10
    ),
    Album(
        id = "4",
        name = "Hotel California",
        artist = "Eagles",
        year = 1976,
        artworkUri = null,
        trackCount = 9
    )
)

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 1: Albums Tab - Content
// -----------------------------------------------------------------------------

@Preview(
    name = "Portrait Light",
    group = "1. Albums Tab - Content",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    group = "1. Albums Tab - Content",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Landscape Light",
    group = "1. Albums Tab - Content",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Dark",
    group = "1. Albums Tab - Content",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Portrait Split",
    group = "1. Albums Tab - Content",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Split",
    group = "1. Albums Tab - Content",
    showBackground = true,
    device = "spec:width=445dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun AlbumsTabContentPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            AlbumsTab(
                albums = sampleAlbums
            )
        }
    }
}

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 2: Albums Tab - Empty State
// -----------------------------------------------------------------------------

@Preview(
    name = "Portrait Light",
    group = "2. Albums Tab - Empty State",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    group = "2. Albums Tab - Empty State",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Landscape Light",
    group = "2. Albums Tab - Empty State",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Dark",
    group = "2. Albums Tab - Empty State",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Portrait Split",
    group = "2. Albums Tab - Empty State",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Split",
    group = "2. Albums Tab - Empty State",
    showBackground = true,
    device = "spec:width=445dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Composable
private fun AlbumsTabEmptyStatePreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            AlbumsTab(
                albums = emptyList()
            )
        }
    }
}


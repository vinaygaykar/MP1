package io.github.vinaygaykar.mp1.ui.library.tabs

import android.content.res.Configuration
import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import io.github.vinaygaykar.mp1.domain.models.Song
import io.github.vinaygaykar.mp1.ui.components.EmptyState
import io.github.vinaygaykar.mp1.ui.components.SimpleScrollBar
import io.github.vinaygaykar.mp1.ui.components.SongListItem
import io.github.vinaygaykar.mp1.ui.components.StaggeredItemWrapper
import io.github.vinaygaykar.mp1.ui.theme.MusicPlayerTheme

private const val EMPTY_STATE_MESSAGE = "No Songs found.\nScan a folder from Settings."

@Composable
fun SongList(
    songs: List<Song>,
    onSongClick: (Song) -> Unit,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    selectedSongIds: Set<String> = emptySet(),
    isSelectionMode: Boolean = false,
    onSongLongClick: (Song) -> Unit = {},
    onSongMoreClick: ((Song, Offset, IntSize) -> Unit)? = null,
    detailProgress: Float = 1f,
    categoryKey: Any? = null,
    isSplashActive: Boolean = false,
    isCategoryEntranceComplete: Boolean = false,
    nestedScrollConnection: NestedScrollConnection? = null,
    state: LazyListState = rememberLazyListState()
) {
    if (songs.isEmpty()) {
        EmptyState(
            message = EMPTY_STATE_MESSAGE,
            modifier = Modifier.padding(contentPadding)
        )
    } else {
        val layoutDirection = LocalLayoutDirection.current
        val cutoutPadding = WindowInsets.displayCutout.asPaddingValues()
        val cutoutStart = cutoutPadding.calculateStartPadding(layoutDirection)
        val cutoutEnd = cutoutPadding.calculateEndPadding(layoutDirection)

        val mergedContentPadding = PaddingValues(
            start = cutoutStart,
            top = contentPadding.calculateTopPadding(),
            end = cutoutEnd,
            bottom = contentPadding.calculateBottomPadding()
        )

        val listState = state
        Box(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (nestedScrollConnection != null) {
                            Modifier.nestedScroll(nestedScrollConnection)
                        } else Modifier
                    ),
                contentPadding = mergedContentPadding
            ) {
                itemsIndexed(songs, key = { _, song -> song.id }) { index, song ->
                    val isSelected = selectedSongIds.contains(song.id)
                    val onClickLambda = remember(song.id, isSelectionMode) {
                        { onSongClick(song) }
                    }
                    val onLongClickLambda = remember(song.id) {
                        { onSongLongClick(song) }
                    }
                    val onMoreClickLambda = remember(song.id, onSongMoreClick) {
                        { offset: Offset, size: IntSize ->
                            onSongMoreClick?.invoke(song, offset, size)
                            Unit
                        }
                    }
                    StaggeredItemWrapper(
                        index = index,
                        categoryKey = categoryKey,
                        detailProgress = detailProgress,
                        isSplashActive = isSplashActive,
                        isCategoryEntranceComplete = isCategoryEntranceComplete
                    ) {
                        SongListItem(
                            song = song,
                            onClick = onClickLambda,
                            isSelected = isSelected,
                            isSelectionMode = isSelectionMode,
                            onLongClick = onLongClickLambda,
                            onMoreClick = onMoreClickLambda
                        )
                    }
                }
            }
            SimpleScrollBar(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .zIndex(100f)
                    .padding(
                        top = contentPadding.calculateTopPadding(),
                        bottom = contentPadding.calculateBottomPadding(),
                        end = cutoutEnd
                    ),
                listState = listState
            )
        }
    }
}

private val sampleSongs = listOf(
    Song(
        id = "1",
        uri = Uri.EMPTY,
        title = "Lorem ipsum dolor sit amet",
        artist = "Consectetur adipiscing",
        album = "Sed do eiusmod tempor",
        durationMs = 243000L,
        trackNumber = 1,
        discNumber = 1,
        year = 2021,
        artworkUri = null,
        fileName = "lorem_ipsum_1.mp3",
        lastModified = 0L,
        artistsDisplayString = "Consectetur adipiscing"
    ),
    Song(
        id = "2",
        uri = Uri.EMPTY,
        title = "Incididunt ut labore et dolore",
        artist = "Magna aliqua",
        album = "Ut enim ad minim veniam",
        durationMs = 230000L,
        trackNumber = 2,
        discNumber = 1,
        year = 2022,
        artworkUri = null,
        fileName = "lorem_ipsum_2.mp3",
        lastModified = 0L,
        artistsDisplayString = "Magna aliqua, Quis nostrud"
    ),
    Song(
        id = "3",
        uri = Uri.EMPTY,
        title = "Excepteur sint occaecat",
        artist = "Cupidatat non proident",
        album = "Sunt in culpa qui officia",
        durationMs = 248000L,
        trackNumber = 3,
        discNumber = 1,
        year = 2023,
        artworkUri = null,
        fileName = "lorem_ipsum_3.mp3",
        lastModified = 0L,
        artistsDisplayString = "Cupidatat non proident"
    )
)

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 1: Songs Tab - Content
// -----------------------------------------------------------------------------

@Preview(
    name = "Portrait Light",
    group = "1. Songs Tab - Content",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    group = "1. Songs Tab - Content",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Landscape Light",
    group = "1. Songs Tab - Content",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Dark",
    group = "1. Songs Tab - Content",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
internal fun SongsTabContentPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            SongList(
                songs = sampleSongs,
                onSongClick = {}
            )
        }
    }
}

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 2: Songs Tab - Empty State
// -----------------------------------------------------------------------------

@Preview(
    name = "Portrait Light",
    group = "2. Songs Tab - Empty State",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Portrait Dark",
    group = "2. Songs Tab - Empty State",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(
    name = "Landscape Light",
    group = "2. Songs Tab - Empty State",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO
)
@Preview(
    name = "Landscape Dark",
    group = "2. Songs Tab - Empty State",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Composable
private fun SongsTabEmptyStatePreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            SongList(
                songs = emptyList(),
                onSongClick = {}
            )
        }
    }
}

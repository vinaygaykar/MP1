package io.github.vinaygaykar.mp1.ui.settings

import android.app.Activity
import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.displayCutoutPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.hilt.navigation.compose.hiltViewModel
import io.github.vinaygaykar.mp1.data.local.entities.ScanFolderEntity
import io.github.vinaygaykar.mp1.playback.PlayerViewModel
import io.github.vinaygaykar.mp1.ui.components.NoticeBanner
import io.github.vinaygaykar.mp1.ui.components.SimpleScrollBar
import io.github.vinaygaykar.mp1.ui.theme.MusicPlayerTheme

@Composable
fun ScanLocationScreen(
    onBack: () -> Unit,
    onContinueInBackground: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel(),
    playerViewModel: PlayerViewModel = hiltViewModel(),
    isOnboarding: Boolean = false,
) {
    val context = LocalContext.current
    val folders by viewModel.scanFolders.collectAsState()
    val isScanning by viewModel.isScanning.collectAsState()
    val currentFolder by viewModel.currentScanningFolder.collectAsState()
    val playbackState by playerViewModel.playbackState.collectAsState()
    val queueState by playerViewModel.queueState.collectAsState()

    val showNotice = playbackState.isPlaying || queueState.items.isNotEmpty()

    BackHandler {
        if (isOnboarding) {
            (context as? Activity)?.finish()
        } else {
            onBack()
        }
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { uri: Uri? ->
        uri?.let {
            context.contentResolver.takePersistableUriPermission(
                it,
                Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION,
            )
            viewModel.addFolder(it.toString(), it.lastPathSegment ?: "Music Folder")
        }
    }

    ScanLocationContent(
        folders = folders,
        isScanning = isScanning,
        currentFolder = currentFolder,
        showNotice = showNotice,
        onBack = {
            if (isOnboarding) {
                (context as? Activity)?.finish()
            } else {
                onBack()
            }
        },
        onStartScan = { viewModel.startScan() },
        onAddFolderClick = { launcher.launch(null) },
        onRemoveFolder = { viewModel.removeFolder(it) },
        onContinueInBackground = onContinueInBackground,
        isOnboarding = isOnboarding,
    )
}

@Composable
fun ScanLocationContent(
    folders: List<ScanFolderEntity>,
    isScanning: Boolean,
    currentFolder: String?,
    showNotice: Boolean,
    onBack: () -> Unit,
    onStartScan: () -> Unit = {},
    onAddFolderClick: () -> Unit = {},
    onRemoveFolder: (String) -> Unit = {},
    onContinueInBackground: () -> Unit = {},
    isOnboarding: Boolean = false,
    initialShowScanDialog: Boolean = true,
) {
    var showScanDialog by remember { mutableStateOf(initialShowScanDialog) }

    val displayFolder = remember(currentFolder) {
        currentFolder
            ?.removePrefix("primary:")
            ?.removePrefix("primary")
            ?.trim()
            ?.takeIf { it.isNotBlank() }
            ?.replace("/", "/\u200B")
            ?.replace(":", ":\u200B")
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val listState = rememberLazyListState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.surface,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(if (isLandscape) Modifier.displayCutoutPadding() else Modifier),
        ) {
            if (isScanning && folders.isNotEmpty() && showScanDialog && !isOnboarding) {
                AlertDialog(
                    onDismissRequest = {
                        showScanDialog = false
                        onContinueInBackground()
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showScanDialog = false
                                onContinueInBackground()
                            }
                        ) {
                            Text("Continue in background")
                        }
                    },
                    title = { Text("Scanning Library") },
                    text = {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.Start,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .padding(vertical = 8.dp),
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = displayFolder ?: "Please wait while we index your music...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Start,
                                minLines = 2,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    },
                )
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
            ) {
                // Top status bar space (content scrolls below status bar)
                item {
                    Spacer(modifier = Modifier.statusBarsPadding())
                }

                // Simulated expanded big top bar title (scrolls with content, does not collapse)
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 64.dp, bottom = 8.dp, start = 16.dp, end = 16.dp),
                    ) {
                        Text(
                            text = if (isOnboarding) "Select Music Folder" else "Scan Directories",
                            style = MaterialTheme.typography.headlineLarge,
                            lineHeight = 1.5.em,
                        )
                    }
                }

                if (showNotice) {
                    item {
                        NoticeBanner(
                            title = "Any changes on this screen will stop current song and clear your current playing queue.",
                            showBottomDivider = isScanning,
                        )
                    }
                }

                if (isScanning) {
                    item {
                        NoticeBanner(
                            title = "Library scan in progress...",
                            subtitle = if (!displayFolder.isNullOrBlank()) "Scanning $displayFolder" else null,
                            trailingContent = {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            },
                        )
                    }
                }

                if (folders.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Folder,
                                    contentDescription = null,
                                    modifier = Modifier.size(64.dp),
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = if (isOnboarding) "Welcome! Choose a folder to begin." else "No scan directories added.",
                                    style = MaterialTheme.typography.titleMedium,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Tap the + button below to add a folder containing your music.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                } else {
                    items(folders, key = { it.id }) { folder ->
                        ExpressiveSettingsItem(
                            title = folder.displayName
                                .removePrefix("primary:")
                                .removePrefix("primary"),
                            icon = Icons.Default.Folder,
                            iconContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            iconContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            trailingContent = {
                                IconButton(
                                    onClick = {
                                        if (!isScanning) {
                                            onRemoveFolder(folder.id)
                                        }
                                    },
                                    enabled = !isScanning,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Remove",
                                        tint = if (isScanning) {
                                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    )
                                }
                            },
                        )
                    }
                }

                // Bottom navigation bar space (content scrolls below navigation bar)
                item {
                    Spacer(
                        modifier = Modifier
                            .navigationBarsPadding()
                            .height(80.dp),
                    )
                }
            }

            // Floating Top Controls (Back and Refresh buttons)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FilledIconButton(
                    onClick = onBack,
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                    )
                }

                FilledIconButton(
                    onClick = {
                        if (!isScanning && folders.isNotEmpty()) {
                            showScanDialog = true
                            onStartScan()
                        }
                    },
                    enabled = !isScanning && folders.isNotEmpty(),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Scan Now",
                    )
                }
            }

            // Floating Action Button (Add Folder)
            FloatingActionButton(
                onClick = {
                    if (!isScanning) {
                        showScanDialog = true
                        onAddFolderClick()
                    }
                },
                containerColor = if (isScanning) {
                    MaterialTheme.colorScheme.surfaceContainerHigh
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                contentColor = if (isScanning) {
                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(bottom = 16.dp, end = 16.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Folder",
                )
            }

            SimpleScrollBar(
                listState = listState,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .statusBarsPadding()
                    .padding(
                        top = 56.dp,
                        bottom = 80.dp,
                    ),
                paddingEnd = 4.dp,
            )
        }
    }
}

@Composable
private fun ExpressiveSettingsItem(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    icon: ImageVector? = null,
    painter: Painter? = null,
    iconContainerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    iconContentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    titleIcon: (@Composable () -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
            )
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        Surface(
            color = iconContainerColor,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.size(44.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (painter != null) {
                    Icon(
                        painter = painter,
                        contentDescription = null,
                        tint = iconContentColor,
                        modifier = Modifier.fillMaxSize(),
                    )
                } else if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconContentColor,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(
            modifier = Modifier.weight(1f),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                titleIcon?.invoke()
            }
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (trailingContent != null) {
            Spacer(modifier = Modifier.width(12.dp))
            trailingContent()
        }
    }
}

private val samplePreviewFolders = listOf(
    ScanFolderEntity(
        id = "1",
        treeUri = "content://com.android.externalstorage.documents/tree/primary%3AMusic",
        displayName = "primary:Music",
        dateAdded = System.currentTimeMillis(),
        lastScanned = null,
        isActive = true,
    ),
    ScanFolderEntity(
        id = "2",
        treeUri = "content://com.android.externalstorage.documents/tree/primary%3ADownloads",
        displayName = "primary:Downloads",
        dateAdded = System.currentTimeMillis(),
        lastScanned = null,
        isActive = true,
    ),
)

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 2: Scan Location Screen - Banners Active
// -----------------------------------------------------------------------------

@Preview(
    name = "Portrait Light",
    group = "1. Scan Location Screen - Folders & Banners Active",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Portrait Dark",
    group = "1. Scan Location Screen - Folders & Banners Active",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Landscape Light",
    group = "1. Scan Location Screen - Folders & Banners Active",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Landscape Dark",
    group = "1. Scan Location Screen - Folders & Banners Active",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Portrait Split",
    group = "1. Scan Location Screen - Folders & Banners Active",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Landscape Split",
    group = "1. Scan Location Screen - Folders & Banners Active",
    showBackground = true,
    device = "spec:width=445dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Composable
private fun ScanLocationScreenWithBannersPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            ScanLocationContent(
                folders = samplePreviewFolders,
                isScanning = true,
                currentFolder = "/storage/emulated/0/Music",
                showNotice = true,
                initialShowScanDialog = false,
                onBack = {},
            )
        }
    }
}

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 3: Scan Location Screen - Empty State
// -----------------------------------------------------------------------------

@Preview(
    name = "Portrait Light",
    group = "3. Scan Location Screen - Empty State",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Portrait Dark",
    group = "3. Scan Location Screen - Empty State",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Landscape Light",
    group = "3. Scan Location Screen - Empty State",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Landscape Dark",
    group = "3. Scan Location Screen - Empty State",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Portrait Split",
    group = "3. Scan Location Screen - Empty State",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Landscape Split",
    group = "3. Scan Location Screen - Empty State",
    showBackground = true,
    device = "spec:width=445dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Composable
private fun ScanLocationScreenEmptyPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            ScanLocationContent(
                folders = emptyList(),
                isScanning = false,
                currentFolder = null,
                showNotice = false,
                initialShowScanDialog = false,
                onBack = {},
            )
        }
    }
}

// -----------------------------------------------------------------------------
// PREVIEW CATEGORY 4: Scan Location Screen - Scanning Dialog Active
// -----------------------------------------------------------------------------

@Preview(
    name = "Portrait Light",
    group = "4. Scan Location Screen - Scanning Dialog Active",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Portrait Dark",
    group = "4. Scan Location Screen - Scanning Dialog Active",
    showBackground = true,
    device = "spec:width=411dp,height=891dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Landscape Light",
    group = "4. Scan Location Screen - Scanning Dialog Active",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Landscape Dark",
    group = "4. Scan Location Screen - Scanning Dialog Active",
    showBackground = true,
    device = "spec:width=891dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_YES,
)
@Preview(
    name = "Portrait Split",
    group = "4. Scan Location Screen - Scanning Dialog Active",
    showBackground = true,
    device = "spec:width=411dp,height=445dp,orientation=portrait",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Preview(
    name = "Landscape Split",
    group = "4. Scan Location Screen - Scanning Dialog Active",
    showBackground = true,
    device = "spec:width=445dp,height=411dp,orientation=landscape",
    uiMode = Configuration.UI_MODE_NIGHT_NO,
)
@Composable
private fun ScanLocationScreenScanningDialogPreview() {
    MusicPlayerTheme(dynamicColor = false) {
        Surface(modifier = Modifier.fillMaxSize()) {
            ScanLocationContent(
                folders = samplePreviewFolders,
                isScanning = true,
                currentFolder = "/storage/emulated/0/Music",
                showNotice = true,
                initialShowScanDialog = true,
                onBack = {},
            )
        }
    }
}


package io.github.vinaygaykar.mp1.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.Dp
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import io.github.vinaygaykar.mp1.Routes
import io.github.vinaygaykar.mp1.Screen
import io.github.vinaygaykar.mp1.ui.album.AlbumDetailScreen
import io.github.vinaygaykar.mp1.ui.artist.ArtistDetailScreen
import io.github.vinaygaykar.mp1.ui.components.LocalAnimatedVisibilityScope
import io.github.vinaygaykar.mp1.ui.genre.GenreDetailScreen
import io.github.vinaygaykar.mp1.ui.library.v2.LibraryScreenV2
import io.github.vinaygaykar.mp1.ui.nowplaying.NowPlayingVisibilityController
import io.github.vinaygaykar.mp1.ui.playlist.PlaylistDetailScreen
import io.github.vinaygaykar.mp1.ui.search.SearchScreen
import io.github.vinaygaykar.mp1.ui.settings.ScanLocationScreen
import io.github.vinaygaykar.mp1.ui.settings.SettingsScreen
import io.github.vinaygaykar.mp1.ui.tutorial.TutorialScreen

private val slideEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(350)) + fadeIn(tween(350))
}
private val slideExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    slideOutHorizontally(targetOffsetX = { -it / 3 }, animationSpec = tween(350)) + fadeOut(tween(350))
}
private val slidePopEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    slideInHorizontally(initialOffsetX = { -it / 3 }, animationSpec = tween(350)) + fadeIn(tween(350))
}
private val slidePopExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(350)) + fadeOut(tween(350))
}

private val sharedElementEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    if (initialState.destination.route == Screen.Library.route) {
        fadeIn(animationSpec = tween(durationMillis = 200, delayMillis = 150))
    } else {
        fadeIn(tween(350))
    }
}
private val fadeExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    fadeOut(tween(350))
}
private val fadePopEnter: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    fadeIn(tween(350))
}
private val sharedElementPopExit: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    if (targetState.destination.route == Screen.Library.route) {
        fadeOut(tween(350))
    } else {
        slideOutHorizontally(
            targetOffsetX = { it },
            animationSpec = tween(350)
        ) + fadeOut(tween(350))
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
fun NavGraphBuilder.libraryDestination(
    bottomPadding: () -> Dp,
    isSplashActive: () -> Boolean,
    isNowPlayingExpanded: () -> Boolean,
    navController: NavHostController,
    nowPlayingController: NowPlayingVisibilityController,
    onMiniPlayerCollapseChange: (Boolean) -> Unit
) {
    composable(
        route = Screen.Library.route,
        exitTransition = {
            if (targetState.destination.route == Routes.ARTIST_DETAIL ||
                targetState.destination.route == Routes.ALBUM_DETAIL ||
                targetState.destination.route == Routes.PLAYLIST_DETAIL
            ) {
                ExitTransition.KeepUntilTransitionsFinished
            } else {
                slideOutHorizontally(
                    targetOffsetX = { -it / 3 },
                    animationSpec = tween(350)
                ) + fadeOut(tween(350))
            }
        },
        popEnterTransition = {
            if (initialState.destination.route == Routes.ARTIST_DETAIL ||
                initialState.destination.route == Routes.ALBUM_DETAIL ||
                initialState.destination.route == Routes.PLAYLIST_DETAIL
            ) {
                EnterTransition.None
            } else {
                slideInHorizontally(
                    initialOffsetX = { -it / 3 },
                    animationSpec = tween(350)
                ) + fadeIn(tween(350))
            }
        }
    ) {
        CompositionLocalProvider(
            LocalAnimatedVisibilityScope provides this@composable
        ) {
            LibraryScreenV2(
                bottomPadding = bottomPadding(),
                isSplashActive = isSplashActive(),
                isNowPlayingExpanded = isNowPlayingExpanded(),
                onSearchClick = { filter -> navController.navigate(Screen.Search.createRoute(filter)) },
                onSettingsClick = { navController.navigate(Screen.Settings.route) },
                onOpenScanLocations = { navController.navigate("scan_locations") },
                onAlbumClick = { id, artworkUri -> navController.navigate(Routes.albumDetail(id, artworkUri)) },
                onArtistClick = { id, imageUrl -> navController.navigate(Routes.artistDetail(id, imageUrl)) },
                onPlaylistClick = { id, name -> navController.navigate(Routes.playlistDetail(id, name)) },
                onGenreClick = { id, name -> navController.navigate(Routes.genreDetail(id, name)) },
                onMiniPlayerCollapseChange = onMiniPlayerCollapseChange,
                onHideNowPlayingView = { nowPlayingController.hide() },
                onShowNowPlayingView = { nowPlayingController.show() }
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
fun NavGraphBuilder.searchDestination(
    bottomPadding: () -> Dp,
    navController: NavHostController,
    nowPlayingController: NowPlayingVisibilityController
) {
    composable(
        route = Screen.Search.route,
        arguments = listOf(
            navArgument("filter") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        ),
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(350)
            ) + fadeIn(tween(350))
        },
        exitTransition = {
            if (targetState.destination.route == Routes.ARTIST_DETAIL || targetState.destination.route == Routes.ALBUM_DETAIL) {
                fadeOut(tween(350))
            } else {
                slideOutHorizontally(
                    targetOffsetX = { -it / 3 },
                    animationSpec = tween(350)
                ) + fadeOut(tween(350))
            }
        },
        popEnterTransition = {
            if (initialState.destination.route == Routes.ARTIST_DETAIL || initialState.destination.route == Routes.ALBUM_DETAIL) {
                fadeIn(tween(350))
            } else {
                slideInHorizontally(
                    initialOffsetX = { -it / 3 },
                    animationSpec = tween(350)
                ) + fadeIn(tween(350))
            }
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(350)
            ) + fadeOut(tween(350))
        }
    ) {
        CompositionLocalProvider(
            LocalAnimatedVisibilityScope provides this@composable
        ) {
            SearchScreen(
                bottomPadding = bottomPadding(),
                onBack = { navController.popBackStack() },
                onAlbumClick = { navController.navigate(Routes.albumDetail(it)) },
                onArtistClick = { navController.navigate(Routes.artistDetail(it)) },
                onHideNowPlayingView = { nowPlayingController.hide() },
                onShowNowPlayingView = { nowPlayingController.show() }
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
fun NavGraphBuilder.albumDetailDestination(
    navController: NavHostController,
    nowPlayingController: NowPlayingVisibilityController,
    onMiniPlayerCollapseChange: (Boolean) -> Unit
) {
    composable(
        route = Routes.ALBUM_DETAIL,
        arguments = listOf(
            navArgument("albumId") { type = NavType.StringType },
            navArgument("artworkUri") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        ),
        enterTransition = sharedElementEnter,
        exitTransition = fadeExit,
        popEnterTransition = fadePopEnter,
        popExitTransition = sharedElementPopExit
    ) {
        CompositionLocalProvider(
            LocalAnimatedVisibilityScope provides this@composable
        ) {
            AlbumDetailScreen(
                onBack = { navController.popBackStack() },
                onArtistClick = { id, imageUrl -> navController.navigate(Routes.artistDetail(id, imageUrl)) },
                onMiniPlayerCollapseChange = onMiniPlayerCollapseChange,
                onHideNowPlayingView = { nowPlayingController.hide() },
                onShowNowPlayingView = { nowPlayingController.show() }
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
fun NavGraphBuilder.artistDetailDestination(
    navController: NavHostController,
    nowPlayingController: NowPlayingVisibilityController,
    onMiniPlayerCollapseChange: (Boolean) -> Unit
) {
    composable(
        route = Routes.ARTIST_DETAIL,
        arguments = listOf(
            navArgument("artistId") { type = NavType.StringType },
            navArgument("imageUrl") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        ),
        enterTransition = sharedElementEnter,
        exitTransition = fadeExit,
        popEnterTransition = fadePopEnter,
        popExitTransition = sharedElementPopExit
    ) {
        CompositionLocalProvider(
            LocalAnimatedVisibilityScope provides this@composable
        ) {
            ArtistDetailScreen(
                onBack = { navController.popBackStack() },
                onAlbumClick = { id, artworkUri -> navController.navigate(Routes.albumDetail(id, artworkUri)) },
                onArtistClick = { id, imageUrl -> navController.navigate(Routes.artistDetail(id, imageUrl)) },
                onMiniPlayerCollapseChange = onMiniPlayerCollapseChange,
                onHideNowPlayingView = { nowPlayingController.hide() },
                onShowNowPlayingView = { nowPlayingController.show() }
            )
        }
    }
}

@OptIn(ExperimentalSharedTransitionApi::class)
fun NavGraphBuilder.playlistDetailDestination(
    navController: NavHostController,
    nowPlayingController: NowPlayingVisibilityController,
    onMiniPlayerCollapseChange: (Boolean) -> Unit
) {
    composable(
        route = Routes.PLAYLIST_DETAIL,
        arguments = listOf(
            navArgument("playlistId") { type = NavType.LongType },
            navArgument("playlistName") {
                type = NavType.StringType
                defaultValue = ""
            }
        ),
        enterTransition = sharedElementEnter,
        exitTransition = fadeExit,
        popEnterTransition = fadePopEnter,
        popExitTransition = sharedElementPopExit
    ) {
        CompositionLocalProvider(
            LocalAnimatedVisibilityScope provides this@composable
        ) {
            PlaylistDetailScreen(
                onBack = { navController.popBackStack() },
                onMiniPlayerCollapseChange = onMiniPlayerCollapseChange,
                onHideNowPlayingView = { nowPlayingController.hide() },
                onShowNowPlayingView = { nowPlayingController.show() }
            )
        }
    }
}

fun NavGraphBuilder.genreDetailDestination(
    navController: NavHostController,
    nowPlayingController: NowPlayingVisibilityController,
    onMiniPlayerCollapseChange: (Boolean) -> Unit
) {
    composable(
        route = Routes.GENRE_DETAIL,
        arguments = listOf(
            navArgument("extra_genre_id") { type = NavType.StringType },
            navArgument("extra_genre_name") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        ),
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(350)
            ) + fadeIn(tween(350))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it / 3 },
                animationSpec = tween(350)
            ) + fadeOut(tween(350))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it / 3 },
                animationSpec = tween(350)
            ) + fadeIn(tween(350))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(350)
            ) + fadeOut(tween(350))
        }
    ) {
        GenreDetailScreen(
            onBack = { navController.popBackStack() },
            onAlbumClick = { id, artworkUri -> navController.navigate(Routes.albumDetail(id, artworkUri)) },
            onMiniPlayerCollapseChange = onMiniPlayerCollapseChange,
            onHideNowPlayingView = { nowPlayingController.hide() },
            onShowNowPlayingView = { nowPlayingController.show() }
        )
    }
}

fun NavGraphBuilder.settingsDestination(
    navController: NavHostController
) {
    composable(
        route = Screen.Settings.route,
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(350)
            ) + fadeIn(tween(350))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it / 3 },
                animationSpec = tween(350)
            ) + fadeOut(tween(350))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it / 3 },
                animationSpec = tween(350)
            ) + fadeIn(tween(350))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(350)
            ) + fadeOut(tween(350))
        }
    ) {
        SettingsScreen(
            onBack = { navController.popBackStack() },
            onNavigateToScanLocations = { navController.navigate("scan_locations") },
            onNavigateToTutorial = { navController.navigate("tutorial") }
        )
    }
}

fun NavGraphBuilder.tutorialDestination(
    navController: NavHostController
) {
    composable(
        route = "tutorial",
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(350)
            ) + fadeIn(tween(350))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it / 3 },
                animationSpec = tween(350)
            ) + fadeOut(tween(350))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it / 3 },
                animationSpec = tween(350)
            ) + fadeIn(tween(350))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(350)
            ) + fadeOut(tween(350))
        }
    ) {
        TutorialScreen(
            onFinish = { navController.popBackStack() },
            onSkip = { navController.popBackStack() }
        )
    }
    composable(
        route = "onboarding_tutorial",
        enterTransition = {
            slideInHorizontally(
                initialOffsetX = { it },
                animationSpec = tween(350)
            ) + fadeIn(tween(350))
        },
        exitTransition = {
            slideOutHorizontally(
                targetOffsetX = { -it / 3 },
                animationSpec = tween(350)
            ) + fadeOut(tween(350))
        },
        popEnterTransition = {
            slideInHorizontally(
                initialOffsetX = { -it / 3 },
                animationSpec = tween(350)
            ) + fadeIn(tween(350))
        },
        popExitTransition = {
            slideOutHorizontally(
                targetOffsetX = { it },
                animationSpec = tween(350)
            ) + fadeOut(tween(350))
        }
    ) {
        TutorialScreen(
            onFinish = {
                navController.navigate(Screen.Library.route) {
                    popUpTo("onboarding_tutorial") { inclusive = true }
                }
            },
            onSkip = {
                navController.navigate(Screen.Library.route) {
                    popUpTo("onboarding_tutorial") { inclusive = true }
                }
            }
        )
    }
}

fun NavGraphBuilder.scanLocationsDestinations(
    navController: NavHostController,
    onFinishActivity: () -> Unit
) {
    composable("scan_locations") {
        ScanLocationScreen(
            onBack = { navController.popBackStack() },
            isOnboarding = false
        )
    }
    composable("onboarding_scan_locations") {
        ScanLocationScreen(
            onBack = onFinishActivity,
            onContinueInBackground = {
                navController.navigate(Screen.Library.route) {
                    popUpTo("onboarding_scan_locations") { inclusive = true }
                }
            },
            isOnboarding = true
        )
    }
}

package com.example.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.content.AppStrings
import com.example.core.model.CompanionCharacter
import com.example.core.model.WorldId
import com.example.ui.components.CelebrationToast
import com.example.ui.screens.AbcGardenScreen
import com.example.ui.screens.AnimalKingdomScreen
import com.example.ui.screens.BrainGamesScreen
import com.example.ui.screens.Class1Screen
import com.example.ui.screens.CreativeWorldScreen
import com.example.ui.screens.DailyLifeScreen
import com.example.ui.screens.GardenScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LanguageSelectionScreen
import com.example.ui.screens.NumberLandScreen
import com.example.ui.screens.ParentDashboardScreen
import com.example.ui.screens.RestAndLimitScreen
import com.example.ui.screens.SongsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StoriesScreen
import com.example.ui.theme.CocoaInk
import com.example.ui.theme.CreamBackground
import com.example.ui.theme.SkyBlueLight
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.viewmodel.MittuUiState
import com.example.ui.viewmodel.MittuViewModel

object Routes {
    const val SPLASH = "splash"
    const val LANGUAGE = "language"
    const val HOME = "home"
    const val CLASS1 = "class1"
    const val STORIES = "stories"
    const val SONGS = "songs"
    const val GARDEN = "garden"
    const val ABC = "abc"
    const val MATH = "math"
    const val ANIMALS = "animals"
    const val CREATIVE = "creative"
    const val GAMES = "games"
    const val DAILY = "daily"
    const val PARENT = "parent"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

@Composable
fun MittuAppScaffold(
    state: MittuUiState,
    viewModel: MittuViewModel,
    onToggleLockTask: (Boolean) -> Unit
) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route ?: Routes.SPLASH
    val lang = state.settings.language

    // Gentle bedtime or daily screen-time rest screen (parent can unlock via Parent Dashboard)
    if ((state.isBedtimeBlocked || state.isScreenLimitReached) && currentRoute != Routes.PARENT) {
        RestAndLimitScreen(
            isBedtime = state.isBedtimeBlocked,
            language = lang,
            onParentUnlock = {
                viewModel.grantParentOverrideToday()
                navController.navigate(Routes.PARENT)
            }
        )
        return
    }

    val topLevelRoutes = setOf(Routes.HOME, Routes.CLASS1, Routes.STORIES, Routes.SONGS, Routes.GARDEN)
    val showBottomBar = currentRoute in topLevelRoutes

    val bottomTabs = listOf(
        BottomTab(Routes.HOME, AppStrings.navWorlds.get(lang), Icons.Rounded.Explore, "nav_worlds"),
        BottomTab(Routes.CLASS1, AppStrings.navClass1.get(lang), Icons.Rounded.School, "nav_class1"),
        BottomTab(Routes.STORIES, AppStrings.navStories.get(lang), Icons.AutoMirrored.Rounded.MenuBook, "nav_stories"),
        BottomTab(Routes.SONGS, AppStrings.navSongs.get(lang), Icons.Rounded.MusicNote, "nav_songs"),
        BottomTab(Routes.GARDEN, AppStrings.navGarden.get(lang), Icons.Rounded.LocalFlorist, "nav_garden")
    )

    Scaffold(
        containerColor = CreamBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = Color.White) {
                    bottomTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                viewModel.playTap()
                                if (currentRoute == Routes.SONGS && tab.route != Routes.SONGS) {
                                    viewModel.stopSong()
                                }
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = {
                                Text(
                                    tab.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = SkyBluePrimary,
                                selectedTextColor = SkyBluePrimary,
                                indicatorColor = SkyBlueLight,
                                unselectedIconColor = CocoaInk.copy(alpha = 0.6f),
                                unselectedTextColor = CocoaInk.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.testTag(tab.testTag)
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = Routes.SPLASH
            ) {
                composable(Routes.SPLASH) {
                    SplashScreen(
                        language = lang,
                        isMuted = state.settings.quietMode,
                        onPlayWelcome = { viewModel.playWelcomeSequence() },
                        onToggleMute = { viewModel.toggleQuickMute() },
                        onFinished = {
                            val next = if (state.settings.onboardingDone) Routes.HOME else Routes.LANGUAGE
                            navController.navigate(next) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Routes.LANGUAGE) {
                    LanguageSelectionScreen(
                        selectedLanguage = lang,
                        onSelectLanguage = {
                            viewModel.playTap()
                            viewModel.setLanguage(it)
                        },
                        onConfirm = {
                            viewModel.playTap()
                            viewModel.completeOnboarding()
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.LANGUAGE) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Routes.HOME) {
                    HomeScreen(
                        state = state,
                        onOpenWorld = { target ->
                            viewModel.playTap()
                            navController.navigate(target)
                        },
                        onOpenLanguage = {
                            viewModel.playTap()
                            navController.navigate(Routes.LANGUAGE)
                        },
                        onOpenParent = {
                            viewModel.playTap()
                            navController.navigate(Routes.PARENT)
                        },
                        onToggleMute = { viewModel.toggleQuickMute() },
                        onSpeakGreeting = {
                            viewModel.speak(AppStrings.welcomeGreeting.get(lang), CompanionCharacter.MITTU)
                        }
                    )
                }
                composable(Routes.ABC) {
                    AbcGardenScreen(
                        state = state,
                        onBack = { viewModel.clearVoiceListenState(); navController.popBackStack() },
                        onToggleMute = { viewModel.toggleQuickMute() },
                        onSpeak = { text, ch -> viewModel.speak(text, ch) },
                        onSfx = { viewModel.playSfx(it) },
                        onComplete = { lessonId, stars -> viewModel.completeActivity(WorldId.ABC_GARDEN, lessonId, stars = stars) },
                        onStartVoice = { onMatch -> viewModel.startOptionalVoiceListen(onMatch) },
                        onClearVoice = { viewModel.clearVoiceListenState() }
                    )
                }
                composable(Routes.MATH) {
                    NumberLandScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onToggleMute = { viewModel.toggleQuickMute() },
                        onSpeak = { text, ch -> viewModel.speak(text, ch) },
                        onSfx = { viewModel.playSfx(it) },
                        onComplete = { lessonId, stars -> viewModel.completeActivity(WorldId.NUMBER_LAND, lessonId, stars = stars) }
                    )
                }
                composable(Routes.ANIMALS) {
                    AnimalKingdomScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onToggleMute = { viewModel.toggleQuickMute() },
                        onSpeak = { text, ch -> viewModel.speak(text, ch) },
                        onSfx = { viewModel.playSfx(it) },
                        onComplete = { lessonId, stars -> viewModel.completeActivity(WorldId.ANIMAL_KINGDOM, lessonId, stars = stars) }
                    )
                }
                composable(Routes.CREATIVE) {
                    CreativeWorldScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onToggleMute = { viewModel.toggleQuickMute() },
                        onSpeak = { text, ch -> viewModel.speak(text, ch) },
                        onSfx = { viewModel.playSfx(it) },
                        onSaveBitmap = { bmp, title, tmpl -> viewModel.saveDrawing(bmp, title, tmpl) },
                        onDeleteDrawing = { viewModel.deleteDrawing(it) },
                        onComplete = { lessonId, stars -> viewModel.completeActivity(WorldId.CREATIVE_WORLD, lessonId, stars = stars) }
                    )
                }
                composable(Routes.GAMES) {
                    BrainGamesScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onToggleMute = { viewModel.toggleQuickMute() },
                        onSpeak = { text, ch -> viewModel.speak(text, ch) },
                        onSfx = { viewModel.playSfx(it) },
                        onComplete = { lessonId, stars -> viewModel.completeActivity(WorldId.BRAIN_GAMES, lessonId, stars = stars) }
                    )
                }
                composable(Routes.DAILY) {
                    DailyLifeScreen(
                        state = state,
                        onBack = { navController.popBackStack() },
                        onToggleMute = { viewModel.toggleQuickMute() },
                        onSpeak = { text, ch -> viewModel.speak(text, ch) },
                        onSfx = { viewModel.playSfx(it) },
                        onComplete = { lessonId, stars -> viewModel.completeActivity(WorldId.DAILY_LIFE, lessonId, stars = stars) }
                    )
                }
                composable(Routes.CLASS1) {
                    Class1Screen(
                        state = state,
                        onSpeak = { text, ch -> viewModel.speak(text, ch) },
                        onSfx = { viewModel.playSfx(it) },
                        onComplete = { lessonId, stars -> viewModel.completeActivity(WorldId.CLASS_1, lessonId, stars = stars) }
                    )
                }
                composable(Routes.STORIES) {
                    StoriesScreen(
                        state = state,
                        onSpeak = { text, ch -> viewModel.speak(text, ch) },
                        onSfx = { viewModel.playSfx(it) },
                        onStartStoryMusic = { viewModel.startStoryMusic() },
                        onStopMusic = { viewModel.stopSong() },
                        onComplete = { lessonId, stars -> viewModel.completeActivity(WorldId.STORIES, lessonId, stars = stars) }
                    )
                }
                composable(Routes.SONGS) {
                    SongsScreen(
                        state = state,
                        onPlaySong = { id, melody -> viewModel.playSong(id, melody) },
                        onSpeakLyrics = { text, ch -> viewModel.speak(text, ch) }
                    )
                }
                composable(Routes.GARDEN) {
                    GardenScreen(
                        state = state,
                        onPlantFlower = { viewModel.plantFlower(it) },
                        onWaterFlower = { viewModel.waterFlower(it) }
                    )
                }
                composable(Routes.PARENT) {
                    ParentDashboardScreen(
                        state = state,
                        viewModel = viewModel,
                        onBack = { navController.popBackStack() },
                        onToggleLockTask = onToggleLockTask
                    )
                }
            }

            CelebrationToast(
                message = state.celebrationText,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

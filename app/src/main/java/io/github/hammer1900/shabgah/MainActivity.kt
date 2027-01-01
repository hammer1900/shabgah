package io.github.hammer1900.shabgah

import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import io.github.hammer1900.shabgah.domain.AlKahfEngine
import io.github.hammer1900.shabgah.domain.AppState
import io.github.hammer1900.shabgah.domain.ContinueEntryDecision
import io.github.hammer1900.shabgah.domain.DuaText
import io.github.hammer1900.shabgah.domain.HadithText
import io.github.hammer1900.shabgah.domain.JuzPages
import io.github.hammer1900.shabgah.domain.MotionPolicy
import io.github.hammer1900.shabgah.domain.TourPolicy
import io.github.hammer1900.shabgah.reader.ReaderRoute
import io.github.hammer1900.shabgah.reader.ReaderTrack
import io.github.hammer1900.shabgah.ui.AboutScreen
import io.github.hammer1900.shabgah.ui.AppScreen
import io.github.hammer1900.shabgah.ui.BackNavigationPolicy
import io.github.hammer1900.shabgah.ui.ChooseJuzScreen
import io.github.hammer1900.shabgah.ui.LicencesScreen
import io.github.hammer1900.shabgah.ui.HomeScreen
import io.github.hammer1900.shabgah.ui.ProgressScreen
import io.github.hammer1900.shabgah.ui.ShabgahTheme
import io.github.hammer1900.shabgah.ui.Tokens
import io.github.hammer1900.shabgah.ui.DuaDetailScreen
import io.github.hammer1900.shabgah.ui.DuasScreen
import io.github.hammer1900.shabgah.ui.HadithScreen
import io.github.hammer1900.shabgah.ui.WitrScreen
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as ShabgahApplication
        setContent {
            ShabgahTheme {
                val stateFlow by app.repository.state.collectAsState()
                val tourSeen by app.repository.tourSeen.collectAsState()
                var screenName by rememberSaveable { mutableStateOf(AppScreen.HOME.name) }
                var readerPage by rememberSaveable { mutableIntStateOf(-1) }
                var guideRequested by rememberSaveable { mutableStateOf(false) }
                var forceReadingModeOn by rememberSaveable { mutableStateOf(false) }
                val state = stateFlow
                val screen = BackNavigationPolicy.restore(screenName)

                BackHandler(
                    enabled = BackNavigationPolicy.handlesSystemBack(screen),
                ) {
                    val target = BackNavigationPolicy.backTarget(screen)
                    if (target != null) {
                        screenName = target.name
                    }
                }

                if (state == null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Tokens.Ground),
                    )
                    return@ShabgahTheme
                }

                val view = LocalView.current
                val appWindow = this@MainActivity.window
                val controller = remember(appWindow, view) {
                    WindowCompat.getInsetsController(appWindow, view)
                }
                val readerActive = screen == AppScreen.READER || screen == AppScreen.AL_KAHF
                val keepAwake = readerActive || screen == AppScreen.WITR ||
                    screen == AppScreen.LAYLATUL_QADR || screen == AppScreen.TAHAJJUD ||
                    screen == AppScreen.WITR_HADITH || screen == AppScreen.LAYLATUL_QADR_HADITH ||
                    screen == AppScreen.TAHAJJUD_HADITH
                val animatorScale = remember(screen) {
                    Settings.Global.getFloat(
                        contentResolver,
                        Settings.Global.ANIMATOR_DURATION_SCALE,
                        1f,
                    )
                }
                val transitionDuration = MotionPolicy.transitionDurationMillis(animatorScale)

                DisposableEffect(Unit) {
                    onDispose {
                        appWindow.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                        controller?.show(WindowInsetsCompat.Type.systemBars())
                    }
                }
                DisposableEffect(keepAwake) {
                    if (keepAwake) {
                        appWindow.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    } else {
                        appWindow.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                    onDispose { }
                }
                // Hold hidden bars through the fade out of the reader, then restore.
                LaunchedEffect(readerActive, controller) {
                    if (controller == null) return@LaunchedEffect
                    if (readerActive) {
                        controller.systemBarsBehavior =
                            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                        controller.hide(WindowInsetsCompat.Type.systemBars())
                    } else {
                        delay(transitionDuration.toLong())
                        controller.show(WindowInsetsCompat.Type.systemBars())
                    }
                }

                Crossfade(
                    targetState = screen,
                    animationSpec = tween(durationMillis = transitionDuration),
                    label = "screenTransition",
                ) { current ->
                    when (current) {
                        AppScreen.HOME -> HomeScreen(
                            state = state,
                            pageRepository = app.pageRepository,
                            onOpenReader = {
                                when (TourPolicy.continueEntryDecision(tourSeen)) {
                                    ContinueEntryDecision.WAIT -> Unit
                                    ContinueEntryDecision.START_TOUR -> {
                                        guideRequested = true
                                        forceReadingModeOn = false
                                        readerPage = -1
                                        screenName = AppScreen.READER.name
                                    }
                                    ContinueEntryDecision.OPEN_READING_MODE_ON -> {
                                        guideRequested = false
                                        forceReadingModeOn = true
                                        readerPage = -1
                                        screenName = AppScreen.READER.name
                                    }
                                }
                            },
                            onChooseJuz = { screenName = AppScreen.CHOOSE_JUZ.name },
                            onAlKahf = { screenName = AppScreen.AL_KAHF.name },
                            onProgress = { screenName = AppScreen.PROGRESS.name },
                            onDuas = { screenName = AppScreen.DUAS.name },
                            onAbout = { screenName = AppScreen.ABOUT.name },
                        )

                        AppScreen.READER -> {
                            val startPage = if (readerPage in 1..JuzPages.PAGE_COUNT) readerPage else state.place.page
                            val startOffset = if (readerPage in 1..JuzPages.PAGE_COUNT) 0 else state.place.offset
                            ReaderRoute(
                                state = state,
                                track = ReaderTrack.MAIN,
                                initialPage = startPage,
                                initialOffset = startOffset,
                                pageRepository = app.pageRepository,
                                onPersist = app.repository::persist,
                                onExit = {
                                    readerPage = -1
                                    screenName = AppScreen.HOME.name
                                },
                                preferEndMark = readerPage !in 1..JuzPages.PAGE_COUNT,
                                startTourOnOpen = guideRequested,
                                forceReadingModeOn = forceReadingModeOn,
                                onForceReadingModeConsumed = { forceReadingModeOn = false },
                                onTourStarted = { guideRequested = false },
                                onTourSeen = app.repository::markTourSeen,
                            )
                        }

                        AppScreen.AL_KAHF -> ReaderRoute(
                            state = state,
                            track = ReaderTrack.AL_KAHF,
                            initialPage = AlKahfEngine.clampPage(state.alKahfPlace.page),
                            initialOffset = state.alKahfPlace.offset,
                            pageRepository = app.pageRepository,
                            onPersist = app.repository::persist,
                            onExit = { screenName = AppScreen.HOME.name },
                            preferEndMark = true,
                        )

                        AppScreen.CHOOSE_JUZ -> ChooseJuzScreen(
                            state = state,
                            onHome = { screenName = AppScreen.HOME.name },
                            onSelectJuz = { juz ->
                                forceReadingModeOn = false
                                readerPage = JuzPages.range(juz).firstPage
                                screenName = AppScreen.READER.name
                            },
                        )

                        AppScreen.PROGRESS -> ProgressScreen(
                            state = state,
                            onHome = { screenName = AppScreen.HOME.name },
                            onPersist = app.repository::persist,
                        )

                        AppScreen.ABOUT -> AboutScreen(
                            onHome = { screenName = AppScreen.HOME.name },
                            onHowToUse = {
                                guideRequested = true
                                forceReadingModeOn = false
                                readerPage = -1
                                screenName = AppScreen.READER.name
                            },
                            onLicences = { screenName = AppScreen.LICENCES.name },
                        )

                        AppScreen.LICENCES -> LicencesScreen(
                            backLabel = "About Shabgah",
                            onBack = { screenName = AppScreen.ABOUT.name },
                        )

                        AppScreen.DUAS -> DuasScreen(
                            onHome = { screenName = AppScreen.HOME.name },
                            onTahajjud = { screenName = AppScreen.TAHAJJUD.name },
                            onWitrQunoot = { screenName = AppScreen.WITR.name },
                            onLaylatulQadr = { screenName = AppScreen.LAYLATUL_QADR.name },
                        )

                        AppScreen.WITR -> WitrScreen(
                            state = state,
                            onHome = { screenName = AppScreen.DUAS.name },
                            backLabel = "Duas",
                            referenceLabel = HadithText.WITR.referenceLabel,
                            onOpenHadith = { screenName = AppScreen.WITR_HADITH.name },
                        )

                        AppScreen.LAYLATUL_QADR -> DuaDetailScreen(
                            state = state,
                            title = "Laylatul Qadr Dua",
                            bodyText = DuaText.LAYLATUL_QADR,
                            backLabel = "Duas",
                            onBack = { screenName = AppScreen.DUAS.name },
                            referenceLabel = HadithText.LAYLATUL_QADR.referenceLabel,
                            onReferenceClick = { screenName = AppScreen.LAYLATUL_QADR_HADITH.name },
                        )

                        AppScreen.TAHAJJUD -> DuaDetailScreen(
                            state = state,
                            title = "Tahajjud Dua",
                            bodyText = DuaText.TAHAJJUD,
                            backLabel = "Duas",
                            onBack = { screenName = AppScreen.DUAS.name },
                            referenceLabel = HadithText.TAHAJJUD.referenceLabel,
                            onReferenceClick = { screenName = AppScreen.TAHAJJUD_HADITH.name },
                        )

                        AppScreen.WITR_HADITH -> HadithScreen(
                            entry = HadithText.WITR,
                            backLabel = "Witr Qunoot",
                            onBack = { screenName = AppScreen.WITR.name },
                        )

                        AppScreen.LAYLATUL_QADR_HADITH -> HadithScreen(
                            entry = HadithText.LAYLATUL_QADR,
                            backLabel = "Laylatul Qadr Dua",
                            onBack = { screenName = AppScreen.LAYLATUL_QADR.name },
                        )

                        AppScreen.TAHAJJUD_HADITH -> HadithScreen(
                            entry = HadithText.TAHAJJUD,
                            backLabel = "Tahajjud Dua",
                            onBack = { screenName = AppScreen.TAHAJJUD.name },
                        )
                    }
                }
            }
        }
    }
}

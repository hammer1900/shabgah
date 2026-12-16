package io.github.hammer1900.shabgah

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import io.github.hammer1900.shabgah.domain.AlKahfEngine
import io.github.hammer1900.shabgah.domain.AppState
import io.github.hammer1900.shabgah.domain.JuzPages
import io.github.hammer1900.shabgah.reader.ReaderRoute
import io.github.hammer1900.shabgah.reader.ReaderTrack
import io.github.hammer1900.shabgah.ui.ChooseJuzScreen
import io.github.hammer1900.shabgah.ui.CreditsScreen
import io.github.hammer1900.shabgah.ui.HomeScreen
import io.github.hammer1900.shabgah.ui.ProgressScreen
import io.github.hammer1900.shabgah.ui.ShabgahTheme
import io.github.hammer1900.shabgah.ui.Tokens

private enum class Screen { HOME, READER, AL_KAHF, CHOOSE_JUZ, PROGRESS, CREDITS }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as ShabgahApplication
        setContent {
            ShabgahTheme {
                val stateFlow by app.repository.state.collectAsState()
                var screenName by rememberSaveable { mutableStateOf(Screen.HOME.name) }
                var readerPage by rememberSaveable { mutableIntStateOf(-1) }
                val state = stateFlow
                val screen = Screen.valueOf(screenName)

                BackHandler(
                    enabled = screen != Screen.HOME &&
                        screen != Screen.READER &&
                        screen != Screen.AL_KAHF,
                ) {
                    screenName = when (screen) {
                        Screen.CREDITS -> Screen.PROGRESS.name
                        else -> Screen.HOME.name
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

                when (screen) {
                    Screen.HOME -> HomeScreen(
                        state = state,
                        onOpenReader = {
                            readerPage = -1
                            screenName = Screen.READER.name
                        },
                        onChooseJuz = { screenName = Screen.CHOOSE_JUZ.name },
                        onAlKahf = { screenName = Screen.AL_KAHF.name },
                        onProgress = { screenName = Screen.PROGRESS.name },
                    )

                    Screen.READER -> {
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
                                screenName = Screen.HOME.name
                            },
                        )
                    }

                    Screen.AL_KAHF -> ReaderRoute(
                        state = state,
                        track = ReaderTrack.AL_KAHF,
                        initialPage = AlKahfEngine.clampPage(state.alKahfPlace.page),
                        initialOffset = state.alKahfPlace.offset,
                        pageRepository = app.pageRepository,
                        onPersist = app.repository::persist,
                        onExit = { screenName = Screen.HOME.name },
                    )

                    Screen.CHOOSE_JUZ -> ChooseJuzScreen(
                        state = state,
                        onHome = { screenName = Screen.HOME.name },
                        onSelectJuz = { juz ->
                            readerPage = JuzPages.range(juz).firstPage
                            screenName = Screen.READER.name
                        },
                    )

                    Screen.PROGRESS -> ProgressScreen(
                        state = state,
                        onHome = { screenName = Screen.HOME.name },
                        onPersist = app.repository::persist,
                        onOpenCredits = { screenName = Screen.CREDITS.name },
                    )

                    Screen.CREDITS -> CreditsScreen(
                        onBack = { screenName = Screen.PROGRESS.name },
                    )
                }
            }
        }
    }
}

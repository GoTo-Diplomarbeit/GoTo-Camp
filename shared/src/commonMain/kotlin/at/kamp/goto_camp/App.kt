package at.kamp.goto_camp

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import at.kamp.goto_camp.i18n.LanguageState
import at.kamp.goto_camp.i18n.LocalLanguage
import at.kamp.goto_camp.screens.HomeScreen
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.transitions.SlideTransition

@Composable
fun App() {
    val language = remember { LanguageState(LanguageState.initial()) }

    CompositionLocalProvider(LocalLanguage provides language) {
        // Compose can't observe the locale, so rebuild the UI when it changes.
        // This also resets navigation to HomeScreen, which is where the toggle lives.
        key(language.current) {
            MaterialTheme {
                Navigator(HomeScreen()) { navigator ->
                    SlideTransition(navigator)
                }
            }
        }
    }
}

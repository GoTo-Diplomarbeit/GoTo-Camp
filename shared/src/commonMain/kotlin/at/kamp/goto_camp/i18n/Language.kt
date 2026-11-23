package at.kamp.goto_camp.i18n

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf

/** Languages the app ships strings for. [code] must match a `values-<code>` folder (German is the default `values/`). */
enum class AppLanguage(val code: String) {
    DE("de"),
    EN("en"),
}

/** Holds the selected language. Changing [current] re-renders the whole UI with the new strings. */
class LanguageState(initial: AppLanguage) {
    var current: AppLanguage by mutableStateOf(initial)
        private set

    init {
        applyLocale(initial.code)
    }

    fun select(language: AppLanguage) {
        if (language == current) return
        applyLocale(language.code)
        saveLanguage(language.code)
        current = language
    }

    companion object {
        /** Saved choice first, then the browser language, falling back to German. */
        fun initial(): AppLanguage {
            val code = savedLanguage() ?: systemLanguage()
            return AppLanguage.entries.firstOrNull { code?.startsWith(it.code) == true } ?: AppLanguage.DE
        }
    }
}

val LocalLanguage = staticCompositionLocalOf<LanguageState> {
    error("LanguageState not provided")
}

/** Makes Compose resources resolve strings for [code]. */
internal expect fun applyLocale(code: String)

internal expect fun saveLanguage(code: String)

internal expect fun savedLanguage(): String?

/** The browser's preferred language, ignoring any override from [applyLocale]. */
internal expect fun systemLanguage(): String?

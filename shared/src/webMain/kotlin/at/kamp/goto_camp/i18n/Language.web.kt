package at.kamp.goto_camp.i18n

// Implemented by the script in webApp's index.html.
private external fun gotoSetLocale(code: String)
private external fun gotoSystemLanguage(): String?

private external object localStorage {
    fun getItem(key: String): String?
    fun setItem(key: String, value: String)
}

private const val STORAGE_KEY = "goto-camp.language"

internal actual fun applyLocale(code: String) = gotoSetLocale(code)

internal actual fun saveLanguage(code: String) {
    // Storage can be blocked (private mode etc.); the choice then just isn't remembered.
    runCatching { localStorage.setItem(STORAGE_KEY, code) }
}

internal actual fun savedLanguage(): String? = runCatching { localStorage.getItem(STORAGE_KEY) }.getOrNull()

internal actual fun systemLanguage(): String? = gotoSystemLanguage()

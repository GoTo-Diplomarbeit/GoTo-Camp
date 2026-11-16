package at.kamp.goto_camp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
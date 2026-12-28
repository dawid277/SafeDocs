package pl.uczelnia.safedocs_wersja2

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
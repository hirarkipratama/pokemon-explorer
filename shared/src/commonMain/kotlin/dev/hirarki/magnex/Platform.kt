package dev.hirarki.magnex

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

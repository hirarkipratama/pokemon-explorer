package dev.hirarki.magnex.feature.home.domain

import dev.hirarki.magnex.Platform

class PlatformGreetingRepository(private val platform: Platform) : GreetingRepository {
    override suspend fun greeting(): String = "Hello, ${platform.name}!"
}

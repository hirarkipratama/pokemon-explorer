package dev.hirarki.magnex.feature.home

import dev.hirarki.magnex.getPlatform

class Greeting {
    private val platform = getPlatform()

    fun greet(): String {
        return sayHello(platform.name)
    }
}

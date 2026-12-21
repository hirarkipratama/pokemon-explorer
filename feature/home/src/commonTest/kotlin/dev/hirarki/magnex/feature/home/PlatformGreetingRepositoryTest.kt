package dev.hirarki.magnex.feature.home

import dev.hirarki.magnex.Platform
import dev.hirarki.magnex.feature.home.domain.PlatformGreetingRepository
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class PlatformGreetingRepositoryTest {
    @Test
    fun repositoryIncludesPlatformName() {
        val repository =
            PlatformGreetingRepository(
                object : Platform {
                    override val name = "Test Platform"
                },
            )

        runTest {
            assertEquals("Hello, Test Platform!", repository.greeting())
        }
    }
}

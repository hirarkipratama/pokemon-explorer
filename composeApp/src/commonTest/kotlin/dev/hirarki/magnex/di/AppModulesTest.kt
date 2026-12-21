package dev.hirarki.magnex.di

import dev.hirarki.magnex.core.config.AppConfig
import dev.hirarki.magnex.feature.home.domain.GreetingRepository
import dev.hirarki.magnex.feature.home.presentation.GreetingViewModel
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import kotlin.test.Test
import kotlin.test.assertNotNull

class AppModulesTest {
    @Test
    fun appGraphResolvesHomeViewModel() {
        val application =
            koinApplication {
                allowOverride(true)
                modules(
                    createAppModules(AppConfig.from("uat", "https://uat.example.com/"), module {}) +
                        module {
                            single<GreetingRepository> { FakeGreetingRepository }
                        },
                )
            }

        assertNotNull(application.koin.get<GreetingViewModel>())
    }

    private object FakeGreetingRepository : GreetingRepository {
        override suspend fun greeting() = "Hello from test"
    }
}

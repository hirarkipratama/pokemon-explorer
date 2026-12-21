package dev.hirarki.magnex.core.config

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class AppConfigTest {
    @Test
    fun createsConfigFromSupportedEnvironment() {
        val config = AppConfig.from("uat", "https://uat.example.com/")

        assertEquals(AppEnvironment.UAT, config.environment)
        assertEquals(true, config.enableDebugLogging)
    }

    @Test
    fun rejectsUnknownEnvironment() {
        assertFailsWith<IllegalArgumentException> {
            AppConfig.from("preview", "https://api.example.com/")
        }
    }

    @Test
    fun rejectsMalformedBaseUrl() {
        assertFailsWith<IllegalArgumentException> {
            AppConfig.from("production", "")
        }
    }

    @Test
    fun rejectsInsecureProductionBaseUrl() {
        assertFailsWith<IllegalArgumentException> {
            AppConfig.from("production", "http://api.example.com/")
        }
    }
}

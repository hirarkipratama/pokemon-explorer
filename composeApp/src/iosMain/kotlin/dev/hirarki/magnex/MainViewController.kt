package dev.hirarki.magnex

import androidx.compose.ui.window.ComposeUIViewController
import app.cash.sqldelight.db.SqlDriver
import dev.hirarki.magnex.core.config.AppConfig
import dev.hirarki.magnex.core.database.DatabaseDriverFactory
import dev.hirarki.magnex.di.initializeApp
import org.koin.dsl.module

fun mainViewController(
    environmentId: String,
    apiBaseUrl: String,
) = run {
    val config = AppConfig.from(environmentId, apiBaseUrl)
    initializeApp(
        config = config,
        platformModule =
            module {
                single<SqlDriver> { DatabaseDriverFactory().createDriver() }
            },
    )
    ComposeUIViewController { App() }
}

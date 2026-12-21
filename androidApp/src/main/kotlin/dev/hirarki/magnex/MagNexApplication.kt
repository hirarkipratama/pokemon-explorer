package dev.hirarki.magnex

import android.app.Application
import app.cash.sqldelight.db.SqlDriver
import dev.hirarki.magnex.core.config.AppConfig
import dev.hirarki.magnex.core.database.DatabaseDriverFactory
import dev.hirarki.magnex.di.initializeApp
import org.koin.dsl.module

class MagNexApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initializeApp(
            config = AppConfig.from(BuildConfig.ENVIRONMENT, BuildConfig.API_BASE_URL),
            platformModule =
                module {
                    single<SqlDriver> { DatabaseDriverFactory(this@MagNexApplication).createDriver() }
                },
        )
    }
}

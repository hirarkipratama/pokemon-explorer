package dev.hirarki.magnex.core.database

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import dev.hirarki.magnex.database.MagNexDatabase

actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver =
        NativeSqliteDriver(
            schema = MagNexDatabase.Schema,
            name = "magnex.db",
        )
}

package dev.hirarki.magnex.core.database

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import dev.hirarki.magnex.database.MagNexDatabase

actual class DatabaseDriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver =
        AndroidSqliteDriver(
            schema = MagNexDatabase.Schema,
            context = context,
            name = "magnex.db",
        )
}

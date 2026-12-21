package dev.hirarki.magnex.core.di

import app.cash.sqldelight.db.SqlDriver
import dev.hirarki.magnex.Platform
import dev.hirarki.magnex.core.network.NetworkClient
import dev.hirarki.magnex.database.MagNexDatabase
import dev.hirarki.magnex.getPlatform
import org.koin.core.module.Module
import org.koin.dsl.module

fun sharedModule(): Module =
    module {
        single<Platform> { getPlatform() }
        single { NetworkClient.create(get()) }
        single { MagNexDatabase(get<SqlDriver>()) }
    }

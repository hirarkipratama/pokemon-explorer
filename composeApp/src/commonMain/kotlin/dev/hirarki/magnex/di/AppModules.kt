package dev.hirarki.magnex.di

import dev.hirarki.magnex.core.config.AppConfig
import dev.hirarki.magnex.core.di.sharedModule
import dev.hirarki.magnex.feature.home.di.homeModule
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin
import org.koin.core.module.Module
import org.koin.dsl.module

fun createAppModules(
    config: AppConfig,
    platformModule: Module,
): List<Module> =
    listOf(
        module { single { config } },
        sharedModule(),
        homeModule,
        platformModule,
    )

fun initializeApp(
    config: AppConfig,
    platformModule: Module,
): KoinApplication =
    startKoin {
        modules(createAppModules(config, platformModule))
    }

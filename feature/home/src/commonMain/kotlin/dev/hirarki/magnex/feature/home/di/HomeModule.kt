package dev.hirarki.magnex.feature.home.di

import dev.hirarki.magnex.feature.home.domain.GreetingRepository
import dev.hirarki.magnex.feature.home.domain.PlatformGreetingRepository
import dev.hirarki.magnex.feature.home.presentation.GreetingViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val homeModule: Module =
    module {
        singleOf(::PlatformGreetingRepository) bind GreetingRepository::class
        viewModelOf(::GreetingViewModel)
    }

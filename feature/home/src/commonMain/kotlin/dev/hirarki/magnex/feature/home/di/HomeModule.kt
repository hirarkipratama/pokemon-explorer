package dev.hirarki.magnex.feature.home.di

import dev.hirarki.magnex.feature.home.data.PasswordHasher
import dev.hirarki.magnex.feature.home.data.PlatformPasswordHasher
import dev.hirarki.magnex.feature.home.data.remote.PokemonApi
import dev.hirarki.magnex.feature.home.data.repository.AuthenticationRepositoryImpl
import dev.hirarki.magnex.feature.home.data.repository.PokemonRepositoryImpl
import dev.hirarki.magnex.feature.home.domain.AuthenticationRepository
import dev.hirarki.magnex.feature.home.domain.GetCurrentUserUseCase
import dev.hirarki.magnex.feature.home.domain.GetPokemonByNameUseCase
import dev.hirarki.magnex.feature.home.domain.GetPokemonPageUseCase
import dev.hirarki.magnex.feature.home.domain.GreetingRepository
import dev.hirarki.magnex.feature.home.domain.LoginUseCase
import dev.hirarki.magnex.feature.home.domain.LogoutUseCase
import dev.hirarki.magnex.feature.home.domain.ObserveAuthenticationStateUseCase
import dev.hirarki.magnex.feature.home.domain.ObserveCachedPokemonDetailUseCase
import dev.hirarki.magnex.feature.home.domain.ObserveCachedPokemonUseCase
import dev.hirarki.magnex.feature.home.domain.PlatformGreetingRepository
import dev.hirarki.magnex.feature.home.domain.PokemonRepository
import dev.hirarki.magnex.feature.home.domain.RegisterUseCase
import dev.hirarki.magnex.feature.home.domain.SearchPokemonUseCase
import dev.hirarki.magnex.feature.home.presentation.AuthenticationViewModel
import dev.hirarki.magnex.feature.home.presentation.DetailViewModel
import dev.hirarki.magnex.feature.home.presentation.GreetingViewModel
import dev.hirarki.magnex.feature.home.presentation.HomeViewModel
import dev.hirarki.magnex.feature.home.presentation.SearchViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.bind
import org.koin.dsl.module

val homeModule: Module =
    module {
        singleOf(::PlatformGreetingRepository) bind GreetingRepository::class
        singleOf(::PlatformPasswordHasher) bind PasswordHasher::class
        singleOf(::AuthenticationRepositoryImpl) bind AuthenticationRepository::class
        singleOf(::PokemonApi)
        singleOf(::PokemonRepositoryImpl) bind PokemonRepository::class
        singleOf(::RegisterUseCase)
        singleOf(::LoginUseCase)
        singleOf(::LogoutUseCase)
        singleOf(::GetCurrentUserUseCase)
        singleOf(::ObserveAuthenticationStateUseCase)
        singleOf(::GetPokemonPageUseCase)
        singleOf(::GetPokemonByNameUseCase)
        singleOf(::SearchPokemonUseCase)
        singleOf(::ObserveCachedPokemonUseCase)
        singleOf(::ObserveCachedPokemonDetailUseCase)
        viewModelOf(::GreetingViewModel)
        viewModelOf(::AuthenticationViewModel)
        viewModelOf(::HomeViewModel)
        viewModelOf(::SearchViewModel)
        viewModelOf(::DetailViewModel)
    }

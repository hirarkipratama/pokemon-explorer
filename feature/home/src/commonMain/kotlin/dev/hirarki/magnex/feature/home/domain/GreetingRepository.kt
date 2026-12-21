package dev.hirarki.magnex.feature.home.domain

interface GreetingRepository {
    suspend fun greeting(): String
}

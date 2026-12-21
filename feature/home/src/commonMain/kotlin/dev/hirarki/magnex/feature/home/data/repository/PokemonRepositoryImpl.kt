package dev.hirarki.magnex.feature.home.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import dev.hirarki.magnex.database.MagNexDatabase
import dev.hirarki.magnex.database.Pokemon
import dev.hirarki.magnex.feature.home.data.remote.PokemonApi
import dev.hirarki.magnex.feature.home.data.remote.PokemonDetailDto
import dev.hirarki.magnex.feature.home.domain.PokemonAbility
import dev.hirarki.magnex.feature.home.domain.PokemonError
import dev.hirarki.magnex.feature.home.domain.PokemonPage
import dev.hirarki.magnex.feature.home.domain.PokemonRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import dev.hirarki.magnex.feature.home.domain.Pokemon as PokemonDomain

class PokemonRepositoryImpl(
    private val api: PokemonApi,
    private val database: MagNexDatabase,
) : PokemonRepository {
    private val pageRequests = Mutex()
    private val activePageOffsets = mutableSetOf<Int>()

    override suspend fun getPage(
        offset: Int,
        limit: Int,
    ): PokemonPage {
        val duplicate =
            pageRequests.withLock {
                if (!activePageOffsets.add(offset)) true else false
            }
        if (duplicate) {
            return cachedPage(offset)
        }

        return try {
            val response = api.getPage(limit, offset)
            val items =
                response.results.mapIndexed { index, dto ->
                    val id = idFromUrl(dto.url)
                    PokemonDomain(id.toInt(), dto.name, dto.url)
                }

            database.transaction {
                database.pokemonQueries.deletePageItems(offset.toLong())
                items.forEachIndexed { index, pokemon ->
                    val url = response.results[index].url
                    database.pokemonQueries.upsertPokemon(pokemon.id.toLong(), pokemon.name, url, 0L)
                    database.pokemonQueries.updatePokemonFromPage(pokemon.name, url, 0L, pokemon.id.toLong())
                    database.pokemonQueries.insertPageItem(offset.toLong(), index.toLong(), pokemon.id.toLong())
                }
                val hasNext = response.next != null
                database.pokemonQueries.upsertPageMetadata(offset.toLong(), if (hasNext) 1L else 0L, 0L)
            }

            PokemonPage(items, offset, response.next != null)
        } catch (error: PokemonError) {
            val cached = cachedPage(offset)
            if (cached.items.isNotEmpty()) return cached
            throw if (error is PokemonError.NotFound) PokemonError.Network else error
        } catch (_: Exception) {
            val cached = cachedPage(offset)
            if (cached.items.isNotEmpty()) return cached
            throw PokemonError.Offline
        } finally {
            pageRequests.withLock { activePageOffsets.remove(offset) }
        }
    }

    override suspend fun getByName(name: String): PokemonDomain {
        val normalized = name.trim().lowercase()
        val cached = cachedDetail(normalized)
        return try {
            val detail = api.getDetail(normalized)
            persistDetail(detail)
            detail.toDomain()
        } catch (error: PokemonError) {
            cached ?: throw error
        } catch (_: Exception) {
            cached ?: throw PokemonError.Offline
        }
    }

    override suspend fun search(name: String): PokemonDomain = getByName(name)

    override fun observeCachedPokemon(): Flow<List<PokemonDomain>> =
        database.pokemonQueries.observePokemonList()
            .asFlow()
            .mapToList(Dispatchers.Default)
            .map { rows -> rows.map(::mapPokemonRow) }

    override fun observeCachedPokemonDetail(name: String): Flow<PokemonDomain?> =
        database.pokemonQueries.observePokemonDetail(name.trim().lowercase())
            .asFlow()
            .mapToOneOrNull(Dispatchers.Default)
            .map { row -> row?.let(::mapPokemonRow) }

    private fun cachedPage(offset: Int): PokemonPage {
        val rows = database.pokemonQueries.selectPagedPokemon(offset.toLong()).executeAsList()
        val items = rows.map(::mapPokemonRow)
        val metadata = database.pokemonQueries.selectPageMetadata(offset.toLong()).executeAsOneOrNull()
        return PokemonPage(items, offset, metadata?.hasNext?.toInt() == 1, isFromCache = true)
    }

    private fun cachedDetail(name: String): PokemonDomain? {
        val row = database.pokemonQueries.selectPokemonByName(name).executeAsOneOrNull() ?: return null
        return mapPokemonRow(row)
    }

    private fun mapPokemonRow(row: Pokemon): PokemonDomain {
        val abilities =
            database.pokemonQueries.selectPokemonAbilities(row.id)
                .executeAsList()
                .map { PokemonAbility(it) }
        return PokemonDomain(row.id.toInt(), row.name, row.apiUrl, abilities, row.cachedAt, isFromCache = true)
    }

    private fun persistDetail(detail: PokemonDetailDto) {
        database.transaction {
            database.pokemonQueries.insertPokemonIfAbsent(detail.id.toLong(), detail.name, null, 0L)
            database.pokemonQueries.updatePokemonFromDetail(detail.name, null, 0L, detail.id.toLong())
            database.pokemonQueries.replaceAbilities(detail.id.toLong())
            detail.abilities.forEach { ability ->
                database.pokemonQueries.insertAbility(detail.id.toLong(), ability.ability.name)
            }
        }
    }

    private fun PokemonDetailDto.toDomain(): PokemonDomain =
        PokemonDomain(
            id = id,
            name = name,
            abilities = abilities.map { PokemonAbility(it.ability.name) },
        )

    private fun idFromUrl(url: String): Long {
        val id = url.trimEnd('/').substringAfterLast('/').toLongOrNull()
        return id ?: 0L
    }
}

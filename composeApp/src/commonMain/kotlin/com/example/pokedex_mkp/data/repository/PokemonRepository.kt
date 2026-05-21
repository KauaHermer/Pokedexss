package com.example.pokedex_mkp.data.repository

import com.example.pokedex_mkp.data.api.PokeApiService
import com.example.pokedex_mkp.data.api.dto.PokemonDetailResponse
import com.example.pokedex_mkp.data.db.FavoritePokemonDao
import com.example.pokedex_mkp.data.db.FavoritePokemonEntity
import com.example.pokedex_mkp.data.db.PokemonCacheDao
import com.example.pokedex_mkp.data.db.PokemonCacheEntity
import kotlinx.coroutines.flow.Flow

class PokemonRepository(
    private val cacheDao: PokemonCacheDao,
    private val favoriteDao: FavoritePokemonDao,
    private val apiService: PokeApiService
) {

    // ─── Sincronização Inicial (Offline-First) ───────────────────────────────
    // Na primeira inicialização:
    //   1. Busca todos os Pokémons (nomes + IDs) — 1 chamada à API
    //   2. Busca os tipos de cada categoria (18 chamadas) e atualiza o banco
    // Nas inicializações seguintes, usa apenas o banco local.
    suspend fun syncIfNeeded() {
        if (cacheDao.count() > 0) return

        // Passo 1: salva lista completa com nome + imagem
        val listResponse = apiService.getPokemonList(limit = 10000)
        val entities = listResponse.results.mapNotNull { item ->
            val id = item.id
            if (id <= 0) null
            else PokemonCacheEntity(
                id = id,
                name = item.name,
                imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/$id.png"
            )
        }
        cacheDao.insertAll(entities)

        // Passo 2: busca os 18 tipos e monta o mapa id → tipos
        val allTypes = listOf(
            "normal", "fire", "water", "electric", "grass", "ice",
            "fighting", "poison", "ground", "flying", "psychic", "bug",
            "rock", "ghost", "dragon", "dark", "steel", "fairy"
        )
        val typeMap = mutableMapOf<Int, MutableList<String>>()

        for (typeName in allTypes) {
            try {
                val typeResponse = apiService.getPokemonByType(typeName)
                for (slot in typeResponse.pokemon) {
                    val id = slot.pokemon.id
                    if (id > 0) {
                        typeMap.getOrPut(id) { mutableListOf() }.add(typeName)
                    }
                }
            } catch (_: Exception) {
                // Continua se um tipo falhar
            }
        }

        // Passo 3: atualiza tipos no banco em lote
        for ((id, types) in typeMap) {
            cacheDao.updateTypes(id, types.joinToString(","))
        }
    }

    // ─── Paginação + Filtros (consulta SQL dinâmica na tabela local) ──────────
    suspend fun getPokemons(
        page: Int,
        pageSize: Int = 20,
        nameQuery: String = "",
        typeFilter: String = ""
    ): List<PokemonCacheEntity> = cacheDao.getPage(
        name = nameQuery.trim(),
        type = typeFilter.trim(),
        limit = pageSize,
        offset = page * pageSize
    )

    // ─── Detalhe em Tempo Real (HTTP direto à PokeAPI) ───────────────────────
    suspend fun getPokemonDetail(idOrName: String): PokemonDetailResponse {
        val detail = apiService.getPokemonDetail(idOrName)
        // Atualiza tipos no cache local conforme dados chegam da API
        val types = detail.typeNames.joinToString(",")
        cacheDao.updateTypes(detail.id, types)
        return detail
    }

    // ─── Favoritos ───────────────────────────────────────────────────────────
    fun getFavorites(): Flow<List<FavoritePokemonEntity>> = favoriteDao.getAll()

    suspend fun isFavorite(id: Int): Boolean = favoriteDao.isFavorite(id)

    suspend fun addFavorite(detail: PokemonDetailResponse, captureLocation: String) {
        favoriteDao.insert(
            FavoritePokemonEntity(
                id = detail.id,
                name = detail.name,
                imageUrl = detail.imageUrl,
                types = detail.typeNames.joinToString(","),
                height = detail.height,
                weight = detail.weight,
                captureLocation = captureLocation
            )
        )
    }

    suspend fun removeFavorite(id: Int) = favoriteDao.deleteById(id)
}

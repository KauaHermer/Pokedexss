package com.example.pokedex_mkp.data.api

import com.example.pokedex_mkp.data.api.dto.PokemonDetailResponse
import com.example.pokedex_mkp.data.api.dto.PokemonListResponse
import com.example.pokedex_mkp.data.api.dto.TypeListResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get

class PokeApiService(private val client: HttpClient) {

    private val baseUrl = "https://pokeapi.co/api/v2"

    suspend fun getPokemonList(limit: Int = 10000, offset: Int = 0): PokemonListResponse =
        client.get("$baseUrl/pokemon?limit=$limit&offset=$offset").body()

    suspend fun getPokemonDetail(idOrName: String): PokemonDetailResponse =
        client.get("$baseUrl/pokemon/$idOrName").body()

    suspend fun getPokemonByType(typeName: String): TypeListResponse =
        client.get("$baseUrl/type/$typeName").body()
}

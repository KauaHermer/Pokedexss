package com.example.pokedex_mkp.data.api.dto

import kotlinx.serialization.Serializable

@Serializable
data class PokemonListResponse(
    val count: Int,
    val results: List<PokemonListItem>
)

@Serializable
data class PokemonListItem(
    val name: String,
    val url: String
) {
    // Extrai o ID da URL: "https://pokeapi.co/api/v2/pokemon/1/"
    val id: Int
        get() = url.trimEnd('/').split('/').lastOrNull()?.toIntOrNull() ?: 0
}

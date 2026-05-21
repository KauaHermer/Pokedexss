package com.example.pokedex_mkp.data.api.dto

import kotlinx.serialization.Serializable

@Serializable
data class TypeListResponse(
    val pokemon: List<TypePokemonSlot>
)

@Serializable
data class TypePokemonSlot(
    val pokemon: TypePokemonInfo,
    val slot: Int = 1
)

@Serializable
data class TypePokemonInfo(
    val name: String,
    val url: String
) {
    val id: Int
        get() = url.trimEnd('/').split('/').lastOrNull()?.toIntOrNull() ?: 0
}

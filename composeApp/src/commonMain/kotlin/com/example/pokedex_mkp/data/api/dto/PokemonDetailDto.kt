package com.example.pokedex_mkp.data.api.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PokemonDetailResponse(
    val id: Int,
    val name: String,
    val height: Int,
    val weight: Int,
    val types: List<TypeSlot>,
    val stats: List<StatSlot>,
    val sprites: Sprites
) {
    val imageUrl: String
        get() = sprites.other?.officialArtwork?.frontDefault
            ?: sprites.frontDefault
            ?: "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/$id.png"

    val typeNames: List<String>
        get() = types.map { it.type.name }
}

@Serializable
data class TypeSlot(
    val slot: Int = 0,
    val type: TypeInfo
)

@Serializable
data class TypeInfo(val name: String)

@Serializable
data class StatSlot(
    @SerialName("base_stat") val baseStat: Int,
    val stat: StatInfo
)

@Serializable
data class StatInfo(val name: String)

@Serializable
data class Sprites(
    @SerialName("front_default") val frontDefault: String? = null,
    val other: OtherSprites? = null
)

@Serializable
data class OtherSprites(
    @SerialName("official-artwork") val officialArtwork: OfficialArtwork? = null
)

@Serializable
data class OfficialArtwork(
    @SerialName("front_default") val frontDefault: String? = null
)

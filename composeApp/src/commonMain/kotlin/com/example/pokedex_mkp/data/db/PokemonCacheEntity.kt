package com.example.pokedex_mkp.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pokemon_cache")
data class PokemonCacheEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val imageUrl: String,
    val types: String = "" // separado por vírgula: "grass,poison"
)

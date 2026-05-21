package com.example.pokedex_mkp.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PokemonCacheDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(pokemons: List<PokemonCacheEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pokemon: PokemonCacheEntity)

    @Query("SELECT COUNT(*) FROM pokemon_cache")
    suspend fun count(): Int

    // Paginação + filtros dinâmicos via WHERE/LIKE/LIMIT/OFFSET
    @Query("""
        SELECT * FROM pokemon_cache
        WHERE (:name = '' OR name LIKE '%' || :name || '%')
        AND   (:type = '' OR types LIKE '%' || :type || '%')
        ORDER BY id
        LIMIT :limit OFFSET :offset
    """)
    suspend fun getPage(
        name: String = "",
        type: String = "",
        limit: Int = 20,
        offset: Int = 0
    ): List<PokemonCacheEntity>

    @Query("UPDATE pokemon_cache SET types = :types WHERE id = :id")
    suspend fun updateTypes(id: Int, types: String)
}

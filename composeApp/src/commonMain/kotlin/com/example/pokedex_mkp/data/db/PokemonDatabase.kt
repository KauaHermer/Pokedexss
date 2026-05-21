package com.example.pokedex_mkp.data.db

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers

@Database(
    entities = [PokemonCacheEntity::class, FavoritePokemonEntity::class],
    version = 2
)
@ConstructedBy(PokemonDatabaseConstructor::class)
abstract class PokemonDatabase : RoomDatabase() {
    abstract fun pokemonCacheDao(): PokemonCacheDao
    abstract fun favoritePokemonDao(): FavoritePokemonDao
}

@Suppress("KotlinNoActualForExpect")
expect object PokemonDatabaseConstructor : RoomDatabaseConstructor<PokemonDatabase> {
    override fun initialize(): PokemonDatabase
}

fun getRoomDatabase(builder: RoomDatabase.Builder<PokemonDatabase>): PokemonDatabase {
    return builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .fallbackToDestructiveMigration(dropAllTables = true) // recria banco em nova versão
        .build()
}

@Suppress("KotlinNoActualForExpect")
expect fun getDatabaseBuilder(context: Any? = null): RoomDatabase.Builder<PokemonDatabase>

package com.example.pokedex_mkp.data.db

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

actual fun getDatabaseBuilder(context: Any?): RoomDatabase.Builder<PokemonDatabase> {
    val appContext = (context as Context).applicationContext
    val dbFile = appContext.getDatabasePath("pokedex.db")
    return Room.databaseBuilder<PokemonDatabase>(
        context = appContext,
        name = dbFile.absolutePath
    )
}

package com.example.pokeapi.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.pokeapi.data.local.dao.FavoriteDao
import com.example.pokeapi.data.local.entity.FavoritePokemon

@Database(entities = [FavoritePokemon::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
}

package com.example.pokeapi.data.repository

import android.content.Context
import androidx.room.Room
import com.example.pokeapi.data.local.AppDatabase
import com.example.pokeapi.data.local.entity.FavoritePokemon
import com.example.pokeapi.data.remote.RetrofitClient
import com.example.pokeapi.domain.model.PokemonDetail
import com.example.pokeapi.domain.model.PokemonItem
import com.example.pokeapi.domain.model.Stat
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow

class PokemonRepository(context: Context) {
    private val api = RetrofitClient.api
    private val db = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java, "pokemon-db"
    ).build()
    private val favoriteDao = db.favoriteDao()

    private val typeTranslations = mapOf(
        "normal" to "Normal",
        "fire" to "Fuego",
        "water" to "Agua",
        "electric" to "Eléctrico",
        "grass" to "Planta",
        "ice" to "Hielo",
        "fighting" to "Lucha",
        "poison" to "Veneno",
        "ground" to "Tierra",
        "flying" to "Volador",
        "psychic" to "Psíquico",
        "bug" to "Bicho",
        "rock" to "Roca",
        "ghost" to "Fantasma",
        "dragon" to "Dragón",
        "dark" to "Siniestro",
        "steel" to "Acero",
        "fairy" to "Hada"
    )

    private val statTranslations = mapOf(
        "hp" to "PS",
        "attack" to "Ataque",
        "defense" to "Defensa",
        "special-attack" to "At. Esp.",
        "special-defense" to "Def. Esp.",
        "speed" to "Velocidad"
    )

    suspend fun getPokemonList(limit: Int, offset: Int): List<PokemonItem> = coroutineScope {
        val response = api.getPokemonList(limit, offset)
        
        // Para obtener los tipos (necesario para el color y búsqueda avanzada), 
        // cargamos los detalles de cada Pokémon de la página actual en paralelo.
        response.results.map { entry ->
            async {
                val id = entry.url.trimEnd('/').split("/").last().toInt()
                try {
                    val detail = api.getPokemonDetail(id)
                    PokemonItem(
                        id = id,
                        name = entry.name.replaceFirstChar { it.uppercase() },
                        imageUrl = "https://raw.githubusercontent.com/PokeAPI/" +
                                "sprites/master/sprites/pokemon/" +
                                "other/official-artwork/$id.png",
                        types = detail.types.map { it.type.name }
                    )
                } catch (e: Exception) {
                    PokemonItem(
                        id = id,
                        name = entry.name.replaceFirstChar { it.uppercase() },
                        imageUrl = "",
                        types = emptyList()
                    )
                }
            }
        }.awaitAll()
    }

    suspend fun getPokemonDetail(id: Int): PokemonDetail =
        coroutineScope {
            val detailDeferred = async { api.getPokemonDetail(id) }
            val speciesDeferred = async { api.getPokemonSpecies(id) }
            val response = detailDeferred.await()
            val species = speciesDeferred.await()

            val spanishName = species.names
                .firstOrNull { it.language.name == "es" }?.name
                ?: response.name.replaceFirstChar { it.uppercase() }

            val genus = species.genera
                .firstOrNull { it.language.name == "es" }?.genus
                ?: ""

            val description = species.flavorTextEntries
                .lastOrNull { it.language.name == "es" }
                ?.flavorText
                ?.replace("\n", " ")
                ?.replace("\u000c", " ")
                ?: ""

            PokemonDetail(
                id = response.id,
                name = spanishName,
                height = response.height,
                weight = response.weight,
                types = response.types.map { typeSlot ->
                    typeTranslations[typeSlot.type.name]
                        ?: typeSlot.type.name
                            .replaceFirstChar { it.uppercase() }
                },
                imageUrl = response.sprites.other
                    ?.officialArtwork?.frontDefault
                    ?: response.sprites.frontDefault ?: "",
                stats = response.stats.map { statSlot ->
                    Stat(
                        name = statTranslations[statSlot.stat.name]
                            ?: statSlot.stat.name,
                        value = statSlot.baseStat
                    )
                },
                genus = genus,
                description = description
            )
        }

    // Favoritos
    fun getFavorites(): Flow<List<FavoritePokemon>> = favoriteDao.getAllFavorites()
    
    suspend fun toggleFavorite(pokemon: PokemonItem) {
        val isFav = favoriteDao.isFavorite(pokemon.id)
        val entity = FavoritePokemon(pokemon.id, pokemon.name, pokemon.imageUrl)
        if (isFav) {
            favoriteDao.deleteFavorite(entity)
        } else {
            favoriteDao.insertFavorite(entity)
        }
    }

    suspend fun isFavorite(id: Int): Boolean = favoriteDao.isFavorite(id)
}

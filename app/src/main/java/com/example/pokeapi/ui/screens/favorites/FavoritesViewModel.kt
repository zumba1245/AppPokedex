package com.example.pokeapi.ui.screens.favorites

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.pokeapi.data.repository.PokemonRepository

class FavoritesViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PokemonRepository(application)
    val favorites = repository.getFavorites()
}

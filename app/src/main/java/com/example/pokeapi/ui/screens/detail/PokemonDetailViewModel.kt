package com.example.pokeapi.ui.screens.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokeapi.data.repository.PokemonRepository
import com.example.pokeapi.domain.model.PokemonItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PokemonDetailViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PokemonRepository(application)
    
    private val _uiState = MutableStateFlow<PokemonDetailUiState>(PokemonDetailUiState.Loading)
    val uiState: StateFlow<PokemonDetailUiState> = _uiState

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite = _isFavorite.asStateFlow()

    fun loadPokemon(id: Int) {
        viewModelScope.launch {
            _uiState.value = PokemonDetailUiState.Loading
            try {
                val detail = repository.getPokemonDetail(id)
                _isFavorite.value = repository.isFavorite(id)
                _uiState.value = PokemonDetailUiState.Success(detail)
            } catch (e: Exception) {
                _uiState.value = PokemonDetailUiState.Error(
                    e.message ?: "Error desconocido"
                )
            }
        }
    }

    fun toggleFavorite() {
        val currentState = _uiState.value
        if (currentState is PokemonDetailUiState.Success) {
            viewModelScope.launch {
                val detail = currentState.pokemon
                // Convertimos PokemonDetail a PokemonItem para el repositorio
                val pokemonItem = PokemonItem(
                    id = detail.id,
                    name = detail.name,
                    imageUrl = detail.imageUrl
                )
                repository.toggleFavorite(pokemonItem)
                _isFavorite.value = repository.isFavorite(detail.id)
            }
        }
    }
}

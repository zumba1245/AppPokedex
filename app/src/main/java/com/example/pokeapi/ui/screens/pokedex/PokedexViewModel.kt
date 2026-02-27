package com.example.pokeapi.ui.screens.pokedex

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokeapi.data.repository.PokemonRepository
import com.example.pokeapi.domain.model.PokemonItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PokedexViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PokemonRepository(application)
    
    private val _pokemonList = MutableStateFlow<List<PokemonItem>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    val filteredPokemon = combine(_pokemonList, _searchQuery) { list, query ->
        if (query.isBlank()) {
            list
        } else {
            list.filter { pokemon ->
                pokemon.name.contains(query, ignoreCase = true) ||
                pokemon.id.toString() == query ||
                pokemon.types.any { it.contains(query, ignoreCase = true) }
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _uiState = MutableStateFlow<PokedexUiState>(PokedexUiState.Loading)
    val uiState: StateFlow<PokedexUiState> = _uiState

    private val _currentPage = MutableStateFlow(1)
    val currentPage: StateFlow<Int> = _currentPage

    private val pageSize = 20
    private val maxPokemon = 151
    val totalPages = 8 // (151 / 20) + 1

    init {
        loadPage(1)
    }

    fun loadPage(page: Int) {
        if (page < 1 || page > totalPages) return
        
        _currentPage.value = page
        viewModelScope.launch {
            _uiState.value = PokedexUiState.Loading
            _pokemonList.value = emptyList() // Limpiamos para mostrar carga
            
            try {
                val offset = (page - 1) * pageSize
                val limit = if (offset + pageSize > maxPokemon) {
                    maxPokemon - offset
                } else {
                    pageSize
                }

                if (limit > 0) {
                    val items = repository.getPokemonList(limit, offset)
                    _pokemonList.value = items
                    _uiState.value = PokedexUiState.Success(items)
                }
            } catch (e: Exception) {
                _uiState.value = PokedexUiState.Error(e.message ?: "Error de conexión")
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun retry() {
        loadPage(_currentPage.value)
    }
}

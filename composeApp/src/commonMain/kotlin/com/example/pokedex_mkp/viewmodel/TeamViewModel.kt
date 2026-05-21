package com.example.pokedex_mkp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex_mkp.data.db.FavoritePokemonEntity
import com.example.pokedex_mkp.data.repository.PokemonRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TeamViewModel(private val repository: PokemonRepository) : ViewModel() {

    val team: StateFlow<List<FavoritePokemonEntity>> = repository
        .getFavorites()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun removeFromTeam(pokemonId: Int) {
        viewModelScope.launch {
            repository.removeFavorite(pokemonId)
        }
    }
}

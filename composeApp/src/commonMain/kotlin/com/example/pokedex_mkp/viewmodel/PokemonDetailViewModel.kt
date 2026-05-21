package com.example.pokedex_mkp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex_mkp.UiState
import com.example.pokedex_mkp.data.api.dto.PokemonDetailResponse
import com.example.pokedex_mkp.data.repository.PokemonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PokemonDetailViewModel(private val repository: PokemonRepository) : ViewModel() {

    private val _detailState = MutableStateFlow<UiState<PokemonDetailResponse>>(UiState.Loading)
    val detailState: StateFlow<UiState<PokemonDetailResponse>> = _detailState.asStateFlow()

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite.asStateFlow()

    // Requisição HTTP em tempo real para o endpoint da PokeAPI
    fun loadDetail(idOrName: String) {
        viewModelScope.launch {
            _detailState.value = UiState.Loading
            try {
                val detail = repository.getPokemonDetail(idOrName)
                _detailState.value = UiState.Success(detail)
                _isFavorite.value = repository.isFavorite(detail.id)
            } catch (e: Exception) {
                _detailState.value = UiState.Error(e.message ?: "Erro ao carregar detalhes do Pokémon")
            }
        }
    }

    // Regra de negócio: favoritar persiste o local de captura no banco
    fun addFavorite(captureLocation: String) {
        val state = _detailState.value as? UiState.Success ?: return
        viewModelScope.launch {
            try {
                repository.addFavorite(state.data, captureLocation.trim())
                _isFavorite.value = true
            } catch (e: Exception) {
                // Silently ignore (poderia expor estado de erro se necessário)
            }
        }
    }

    fun removeFavorite() {
        val state = _detailState.value as? UiState.Success ?: return
        viewModelScope.launch {
            try {
                repository.removeFavorite(state.data.id)
                _isFavorite.value = false
            } catch (e: Exception) { }
        }
    }
}

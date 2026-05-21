package com.example.pokedex_mkp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex_mkp.UiState
import com.example.pokedex_mkp.data.db.PokemonCacheEntity
import com.example.pokedex_mkp.data.repository.PokemonRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PokedexViewModel(private val repository: PokemonRepository) : ViewModel() {

    private val _syncState = MutableStateFlow<UiState<Unit>>(UiState.Loading)
    val syncState: StateFlow<UiState<Unit>> = _syncState.asStateFlow()

    private val _pokemons = MutableStateFlow<List<PokemonCacheEntity>>(emptyList())
    val pokemons: StateFlow<List<PokemonCacheEntity>> = _pokemons.asStateFlow()

    private val _isLoadingMore = MutableStateFlow(false)
    val isLoadingMore: StateFlow<Boolean> = _isLoadingMore.asStateFlow()

    val nameQuery = MutableStateFlow("")
    val typeFilter = MutableStateFlow("")

    private var currentPage = 0
    private var hasMore = true
    private val pageSize = 20

    init {
        syncAndLoad()
    }

    private fun syncAndLoad() {
        viewModelScope.launch {
            _syncState.value = UiState.Loading
            try {
                // Offline-First: sincroniza somente se banco estiver vazio
                repository.syncIfNeeded()
                _syncState.value = UiState.Success(Unit)
                loadFirstPage()
            } catch (e: Exception) {
                _syncState.value = UiState.Error(e.message ?: "Erro ao sincronizar com a PokeAPI")
            }
        }
    }

    fun loadFirstPage() {
        viewModelScope.launch {
            currentPage = 0
            hasMore = true
            val items = repository.getPokemons(
                page = 0,
                pageSize = pageSize,
                nameQuery = nameQuery.value,
                typeFilter = typeFilter.value
            )
            _pokemons.value = items
            hasMore = items.size == pageSize
            currentPage = 1
        }
    }

    // Paginação sob demanda — chamado quando o usuário rola até o fim da lista
    fun loadNextPage() {
        if (_isLoadingMore.value || !hasMore) return
        viewModelScope.launch {
            _isLoadingMore.value = true
            try {
                val items = repository.getPokemons(
                    page = currentPage,
                    pageSize = pageSize,
                    nameQuery = nameQuery.value,
                    typeFilter = typeFilter.value
                )
                if (items.isEmpty()) {
                    hasMore = false
                } else {
                    _pokemons.value = _pokemons.value + items
                    hasMore = items.size == pageSize
                    currentPage++
                }
            } finally {
                _isLoadingMore.value = false
            }
        }
    }

    fun onSearch(query: String) {
        nameQuery.value = query
        loadFirstPage()
    }

    fun onTypeFilter(type: String) {
        typeFilter.value = type
        loadFirstPage()
    }

    fun retry() = syncAndLoad()
}

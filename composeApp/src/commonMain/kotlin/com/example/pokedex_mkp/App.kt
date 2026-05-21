package com.example.pokedex_mkp

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.pokedex_mkp.data.api.PokeApiService
import com.example.pokedex_mkp.data.api.createHttpClient
import com.example.pokedex_mkp.data.db.getDatabaseBuilder
import com.example.pokedex_mkp.data.db.getRoomDatabase
import com.example.pokedex_mkp.data.repository.PokemonRepository
import com.example.pokedex_mkp.navigation.HomeRoute
import com.example.pokedex_mkp.navigation.PokedexRoute
import com.example.pokedex_mkp.navigation.PokemonDetailRoute
import com.example.pokedex_mkp.navigation.TeamRoute
import com.example.pokedex_mkp.ui.HomeScreen
import com.example.pokedex_mkp.ui.PokedexGridScreen
import com.example.pokedex_mkp.ui.PokemonDetailScreen
import com.example.pokedex_mkp.ui.TeamScreen
import com.example.pokedex_mkp.viewmodel.PokedexViewModel
import com.example.pokedex_mkp.viewmodel.PokemonDetailViewModel
import com.example.pokedex_mkp.viewmodel.TeamViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(context: Any? = null) {
    MaterialTheme {
        val httpClient = remember { createHttpClient() }

        val database = remember(context) {
            getRoomDatabase(getDatabaseBuilder(context))
        }

        val repository = remember(database, httpClient) {
            PokemonRepository(
                cacheDao = database.pokemonCacheDao(),
                favoriteDao = database.favoritePokemonDao(),
                apiService = PokeApiService(httpClient)
            )
        }

        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route ?: ""

        // Título e visibilidade do botão voltar por rota
        val screenTitle = when {
            currentRoute.contains("HomeRoute")          -> "Pokédex KMP"
            currentRoute.contains("PokedexRoute")       -> "Pokédex"
            currentRoute.contains("PokemonDetailRoute") -> "Detalhes"
            currentRoute.contains("TeamRoute")          -> "Meu Time"
            else                                        -> "Pokédex KMP"
        }
        val showBack = !currentRoute.contains("HomeRoute")

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = screenTitle,
                            style = MaterialTheme.typography.titleLarge
                        )
                    },
                    navigationIcon = {
                        if (showBack) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(
                                    imageVector = Icons.Default.ArrowBack,
                                    contentDescription = "Voltar"
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        titleContentColor = MaterialTheme.colorScheme.onPrimary,
                        navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = HomeRoute,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable<HomeRoute> {
                    HomeScreen(
                        onVerPokedexClick = { navController.navigate(PokedexRoute) },
                        onVerTimeClick = { navController.navigate(TeamRoute) }
                    )
                }

                composable<PokedexRoute> {
                    val viewModel = viewModel { PokedexViewModel(repository) }
                    PokedexGridScreen(
                        viewModel = viewModel,
                        onPokemonClick = { pokemonId ->
                            navController.navigate(PokemonDetailRoute(pokemonId))
                        }
                    )
                }

                composable<PokemonDetailRoute> { backStackEntry ->
                    val route = backStackEntry.toRoute<PokemonDetailRoute>()
                    val viewModel = viewModel { PokemonDetailViewModel(repository) }
                    LaunchedEffect(route.pokemonId) {
                        viewModel.loadDetail(route.pokemonId.toString())
                    }
                    PokemonDetailScreen(viewModel = viewModel)
                }

                composable<TeamRoute> {
                    val viewModel = viewModel { TeamViewModel(repository) }
                    TeamScreen(
                        viewModel = viewModel,
                        onPokemonClick = { pokemonId ->
                            navController.navigate(PokemonDetailRoute(pokemonId))
                        }
                    )
                }
            }
        }
    }
}

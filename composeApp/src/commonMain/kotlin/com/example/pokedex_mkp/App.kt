package com.example.pokedex_mkp

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.pokedex_mkp.data.Pokemon
import com.example.pokedex_mkp.data.PokemonMock
import com.example.pokedex_mkp.navigation.HomeRoute
import com.example.pokedex_mkp.navigation.PokedexRoute
import com.example.pokedex_mkp.navigation.PokemonDetailRoute
import com.example.pokedex_mkp.navigation.TeamRoute
import com.example.pokedex_mkp.ui.HomeScreen
import com.example.pokedex_mkp.ui.PokedexGridScreen
import com.example.pokedex_mkp.ui.PokemonDetailScreen
import com.example.pokedex_mkp.ui.TeamBuilderScreen

private data class BottomItem(
    val label: String,
    val emoji: String,
    val route: Any
)

private val PokedexLightColors = lightColorScheme(
    primary = Color(0xFFEF5350),
    secondary = Color(0xFF5C6BC0),
    tertiary = Color(0xFFFFCA28),
    background = Color(0xFFF7F8FC),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFF3F4F8)
)

private val PokedexDarkColors = darkColorScheme(
    primary = Color(0xFFFF8A80),
    secondary = Color(0xFF9FA8DA),
    tertiary = Color(0xFFFFE082)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun App() {
    val colorScheme = if (isSystemInDarkTheme()) PokedexDarkColors else PokedexLightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MaterialTheme.typography.copy(
            headlineLarge = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 31.sp,
                lineHeight = 34.sp
            ),
            headlineMedium = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 28.sp,
                lineHeight = 32.sp
            ),
            titleLarge = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp
            )
        )
    ) {
        val navController = rememberNavController()
        val team = remember { mutableStateListOf<Pokemon>() }
        val bottomItems = listOf(
            BottomItem("Pokédex", "📘", PokedexRoute),
            BottomItem("Meu time", "👥", TeamRoute)
        )

        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val destination = navBackStackEntry?.destination
        val isHome = destination?.hasRoute<HomeRoute>() == true

        val title = when {
            destination?.hasRoute<PokedexRoute>() == true -> "Pokédex"
            destination?.hasRoute<TeamRoute>() == true -> "Meu Time"
            destination?.hasRoute<PokemonDetailRoute>() == true -> "Detalhes do Pokémon"
            else -> "Pokédex Multiplatform"
        }

        Scaffold(
            topBar = {
                if (!isHome) {
                    TopAppBar(
                        title = {
                            Text(
                                text = title,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    )
                }
            },
            bottomBar = {
                if (!isHome) {
                    NavigationBar {
                        bottomItems.forEach { item ->
                            val selected = when (item.route) {
                                PokedexRoute -> destination?.hasRoute<PokedexRoute>() == true || destination?.hasRoute<PokemonDetailRoute>() == true
                                TeamRoute -> destination?.hasRoute<TeamRoute>() == true
                                else -> false
                            }

                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = { Text(item.emoji) },
                                label = { Text(item.label) }
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = HomeRoute,
                modifier = Modifier.padding(paddingValues)
            ) {
                composable<HomeRoute> {
                    HomeScreen(
                        onAccessPokedex = {
                            navController.navigate(PokedexRoute) {
                                popUpTo(HomeRoute) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    )
                }

                composable<PokedexRoute> {
                    PokedexGridScreen(
                        pokemons = PokemonMock.pokedex,
                        onPokemonClick = { pokemonId ->
                            navController.navigate(PokemonDetailRoute(pokemonId))
                        }
                    )
                }

                composable<PokemonDetailRoute> { backStackEntry ->
                    val route = backStackEntry.toRoute<PokemonDetailRoute>()
                    val pokemon = PokemonMock.findById(route.pokemonId)

                    PokemonDetailScreen(
                        pokemon = pokemon,
                        isOnTeam = pokemon?.let { selected -> team.any { it.id == selected.id } } == true,
                        onAddToTeamClick = {
                            if (pokemon != null && team.none { it.id == pokemon.id }) {
                                team.add(pokemon)
                            }
                        }
                    )
                }

                composable<TeamRoute> {
                    TeamBuilderScreen(
                        team = team,
                        onRemovePokemon = { pokemon ->
                            team.removeAll { it.id == pokemon.id }
                        }
                    )
                }
            }
        }
    }
}

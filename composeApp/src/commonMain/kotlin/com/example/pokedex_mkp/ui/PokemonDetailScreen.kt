package com.example.pokedex_mkp.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.pokedex_mkp.UiState
import com.example.pokedex_mkp.data.api.dto.PokemonDetailResponse
import com.example.pokedex_mkp.viewmodel.PokemonDetailViewModel

@Composable
fun PokemonDetailScreen(
    viewModel: PokemonDetailViewModel
) {
    val detailState by viewModel.detailState.collectAsState()
    val isFavorite by viewModel.isFavorite.collectAsState()

    var showCaptureDialog by remember { mutableStateOf(false) }
    var captureLocation by remember { mutableStateOf("") }

    // Diálogo para inserir local de captura ao adicionar ao time
    if (showCaptureDialog) {
        AlertDialog(
            onDismissRequest = { showCaptureDialog = false },
            title = { Text("Onde foi capturado?") },
            text = {
                Column {
                    Text(
                        "Informe onde você capturou este Pokémon:",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    OutlinedTextField(
                        value = captureLocation,
                        onValueChange = { captureLocation = it },
                        label = { Text("Local de captura") },
                        placeholder = { Text("Ex: Viridian Forest") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (captureLocation.isNotBlank()) {
                            viewModel.addFavorite(captureLocation)
                            showCaptureDialog = false
                            captureLocation = ""
                        }
                    },
                    enabled = captureLocation.isNotBlank()
                ) { Text("Adicionar ao Time") }
            },
            dismissButton = {
                TextButton(onClick = { showCaptureDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        when (val state = detailState) {
            is UiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Buscando na PokeAPI...")
                    }
                }
            }

            is UiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Erro: ${state.message}",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            is UiState.Success -> {
                PokemonDetailContent(
                    pokemon = state.data,
                    isFavorite = isFavorite,
                    onAddToTeam = { showCaptureDialog = true },
                    onRemoveFromTeam = { viewModel.removeFavorite() }
                )
            }
        }
    }
}

@Composable
private fun PokemonDetailContent(
    pokemon: PokemonDetailResponse,
    isFavorite: Boolean,
    onAddToTeam: () -> Unit,
    onRemoveFromTeam: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Card principal com imagem e info
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = pokemon.id.formatPokemonNumber(),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = pokemon.name.capitalizePokemonName(),
                    style = MaterialTheme.typography.headlineMedium
                )

                // Imagem oficial em alta resolução da PokeAPI
                AsyncImage(
                    model = pokemon.imageUrl,
                    contentDescription = pokemon.name,
                    modifier = Modifier.size(200.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pokemon.typeNames.forEach { type ->
                        AssistChip(
                            onClick = {},
                            label = { Text(type.capitalizePokemonName()) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Altura", style = MaterialTheme.typography.labelMedium)
                        Text(
                            "${pokemon.height / 10.0} m",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Peso", style = MaterialTheme.typography.labelMedium)
                        Text(
                            "${pokemon.weight / 10.0} kg",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }

        // Botão de time — destaque visual
        if (isFavorite) {
            OutlinedButton(
                onClick = onRemoveFromTeam,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color.Red
                )
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = null,
                    tint = Color.Red,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text("Remover do Time", style = MaterialTheme.typography.titleSmall)
            }
        } else {
            Button(
                onClick = onAddToTeam,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.FavoriteBorder,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text("Adicionar ao Time", style = MaterialTheme.typography.titleSmall)
            }
        }

        // Card de Stats
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Stats", style = MaterialTheme.typography.titleMedium)
                pokemon.stats.forEach { stat ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            stat.stat.name.capitalizePokemonName(),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Text(
                            stat.baseStat.toString(),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

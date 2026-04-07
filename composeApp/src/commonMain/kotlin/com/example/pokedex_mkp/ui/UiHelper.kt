package com.example.pokedex_mkp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

fun String.capitalizePokemonName(): String =
    replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }

fun Int.formatPokemonNumber(): String = "#${toString().padStart(3, '0')}"

fun pokemonTypeColor(type: String): Color = when (type.lowercase()) {
    "grass" -> Color(0xFF4CAF50)
    "poison" -> Color(0xFF9C27B0)
    "fire" -> Color(0xFFFF7043)
    "water" -> Color(0xFF42A5F5)
    "electric" -> Color(0xFFFFCA28)
    "normal" -> Color(0xFF8D8D8D)
    "fairy" -> Color(0xFFEC6CB9)
    "ghost" -> Color(0xFF7E57C2)
    else -> Color(0xFF5C6BC0)
}

fun pokemonTypeGradient(types: List<String>): Brush {
    val first = pokemonTypeColor(types.firstOrNull() ?: "normal")
    val second = pokemonTypeColor(types.getOrNull(1) ?: types.firstOrNull() ?: "normal").copy(alpha = 0.82f)
    return Brush.linearGradient(listOf(first, second))
}

fun pokemonCardBackground(types: List<String>): Color =
    pokemonTypeColor(types.firstOrNull() ?: "normal").copy(alpha = 0.12f)

fun statProgress(value: Int): Float = (value.coerceIn(0, 120) / 120f)

fun pokemonEmoji(type: String): String = when (type.lowercase()) {
    "grass" -> "🌿"
    "poison" -> "🟣"
    "fire" -> "🔥"
    "water" -> "💧"
    "electric" -> "⚡"
    "normal" -> "⭐"
    "fairy" -> "✨"
    "ghost" -> "👻"
    else -> "🎯"
}

@Composable
fun TypeBadge(type: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(pokemonTypeColor(type).copy(alpha = 0.16f))
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Text(
            text = "${pokemonEmoji(type)} ${type.capitalizePokemonName()}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = pokemonTypeColor(type)
        )
    }
}

@Composable
fun PokemonNumberBadge(number: String) {
    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.9f))
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(
            text = number,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F1F1F)
        )
    }
}

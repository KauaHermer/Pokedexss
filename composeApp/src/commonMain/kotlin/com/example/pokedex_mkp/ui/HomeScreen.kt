package com.example.pokedex_mkp.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun HomeScreen(
    onAccessPokedex: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            contentAlignment = Alignment.Center
        ) {
            Canvas(
                modifier = Modifier
                    .size(180.dp)
                    .offset(y = 24.dp)
            ) {
                drawCircle(
                    color = Color(0xFFE7EEF8),
                    style = Stroke(width = 6f)
                )
                drawLine(
                    color = Color(0xFFE7EEF8),
                    start = Offset(0f, size.height / 2),
                    end = Offset(size.width, size.height / 2),
                    strokeWidth = 6f
                )
                drawCircle(
                    color = Color(0xFFE7EEF8),
                    radius = size.minDimension * 0.12f,
                    style = Stroke(width = 6f),
                    center = center
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PokeballIcon()

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Pokédex",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF202C2A)
                )

                Text(
                    text = "Multiplatform",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF378ADD),
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Explore, descubra e monte seu time\ncom os seus Pokémons favoritos.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF6B7280),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = onAccessPokedex,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFE24B4A)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
        ) {
            Text(
                text = "Acessar Pokédex",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Kotlin Multiplatform · Compose",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF9CA3AF)
        )
    }
}

@Composable
private fun PokeballIcon() {
    Box(
        modifier = Modifier.size(72.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .background(Color.White, shape = CircleShape)
        )

        Canvas(modifier = Modifier.size(72.dp)) {
            drawCircle(
                color = Color(0xFF2B2B2B),
                style = Stroke(width = 4f)
            )

            drawArc(
                color = Color(0xFFE24B4A),
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true
            )

            drawLine(
                color = Color(0xFF2B2B2B),
                start = Offset(0f, size.height / 2),
                end = Offset(size.width, size.height / 2),
                strokeWidth = 4f
            )

            drawCircle(
                color = Color.White,
                radius = size.minDimension * 0.16f,
                center = center
            )

            drawCircle(
                color = Color(0xFF2B2B2B),
                radius = size.minDimension * 0.16f,
                center = center,
                style = Stroke(width = 4f)
            )
        }
    }
}
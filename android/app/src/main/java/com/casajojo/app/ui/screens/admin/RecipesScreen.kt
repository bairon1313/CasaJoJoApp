package com.casajojo.app.ui.screens.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.casajojo.app.data.remote.dto.RecipeDto
import com.casajojo.app.ui.theme.DarkBackground
import com.casajojo.app.ui.theme.DarkSurface
import com.casajojo.app.ui.theme.ErrorRed
import com.casajojo.app.ui.theme.TextMuted
import com.casajojo.app.ui.theme.TextWhite
import com.casajojo.app.ui.theme.YellowLogo
import com.casajojo.app.viewmodel.RecipeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipesScreen(
    onVolverClick: () -> Unit,
    recipeViewModel: RecipeViewModel = viewModel()
) {

    val recetas by recipeViewModel.recetas.collectAsState()
    val cargando by recipeViewModel.cargando.collectAsState()
    val error by recipeViewModel.error.collectAsState()

    Scaffold(
        containerColor = DarkBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Inspiración de Recetas",
                        color = YellowLogo,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVolverClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = YellowLogo
                        )
                    }
                },
                actions = {

                    // Actualiza las recetas desde la API externa.
                    IconButton(
                        onClick = {
                            recipeViewModel.cargarRecetas()
                        },
                        enabled = !cargando
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Actualizar recetas",
                            tint = YellowLogo
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkSurface
                )
            )
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // Información sobre la API externa.
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = DarkSurface
                ),
                shape = RoundedCornerShape(12.dp)
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector = Icons.Default.Restaurant,
                            contentDescription = null,
                            tint = YellowLogo
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = "Ideas para nuevas minutas",
                            color = YellowLogo,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }

                    Text(
                        text = "Explora recetas internacionales para inspirar los próximos menús de La Casa de JoJo.",
                        color = TextMuted,
                        fontSize = 13.sp
                    )

                    HorizontalDivider(
                        color = TextMuted.copy(alpha = 0.2f)
                    )

                    Text(
                        text = "Fuente: DummyJSON Recipes API",
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }
            }

            when {

                // Estado de carga.
                cargando -> {

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            CircularProgressIndicator(
                                color = YellowLogo
                            )

                            Text(
                                text = "Cargando recetas...",
                                color = TextMuted
                            )
                        }
                    }
                }

                // Estado de error.
                error != null -> {

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {

                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = ErrorRed,
                                modifier = Modifier.size(48.dp)
                            )

                            Text(
                                text = error.orEmpty(),
                                color = ErrorRed,
                                textAlign = TextAlign.Center,
                                fontSize = 14.sp
                            )

                            Button(
                                onClick = {
                                    recipeViewModel.cargarRecetas()
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = YellowLogo,
                                    contentColor = DarkBackground
                                )
                            ) {
                                Text("Reintentar")
                            }
                        }
                    }
                }

                // Respuesta sin recetas.
                recetas.isEmpty() -> {

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {

                        Text(
                            text = "No hay recetas disponibles.",
                            color = TextMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Recetas recuperadas correctamente.
                else -> {

                    Text(
                        text = "Recetas disponibles (${recetas.size})",
                        color = TextWhite,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp)
                    ) {

                        items(
                            items = recetas,
                            key = { it.id }
                        ) { receta ->

                            TarjetaReceta(receta)
                        }
                    }
                }
            }
        }
    }
}

// Tarjeta reutilizable para mostrar cada receta.
@Composable
private fun TarjetaReceta(
    receta: RecipeDto
) {

    val dificultad = when (receta.difficulty) {
        "Easy" -> "Fácil"
        "Medium" -> "Intermedia"
        "Hard" -> "Difícil"
        else -> receta.difficulty
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = DarkSurface
        ),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(
            width = 1.dp,
            color = YellowLogo.copy(alpha = 0.2f)
        )
    ) {

        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            // Nombre y valoración.
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = receta.name,
                    color = TextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "Valoración",
                    tint = YellowLogo,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(modifier = Modifier.width(4.dp))

                Text(
                    text = receta.rating.toString(),
                    color = YellowLogo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }

            // Tipo de cocina y dificultad.
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                EtiquetaReceta(receta.cuisine)
                EtiquetaReceta(dificultad)
            }

            HorizontalDivider(
                color = TextMuted.copy(alpha = 0.2f)
            )

            // Tiempo de preparación.
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    imageVector = Icons.Default.AccessTime,
                    contentDescription = null,
                    tint = YellowLogo,
                    modifier = Modifier.size(16.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = "Preparación: ${receta.prepTimeMinutes} minutos",
                    color = TextMuted,
                    fontSize = 13.sp
                )
            }

            // Información nutricional.
            Text(
                text = "Calorías por porción: ${receta.caloriesPerServing} kcal",
                color = TextMuted,
                fontSize = 13.sp
            )
        }
    }
}

// Etiqueta para la categoría y dificultad.
@Composable
private fun EtiquetaReceta(
    texto: String
) {

    Surface(
        color = YellowLogo.copy(alpha = 0.15f),
        shape = RoundedCornerShape(6.dp)
    ) {

        Text(
            text = texto,
            color = YellowLogo,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(
                horizontal = 8.dp,
                vertical = 4.dp
            )
        )
    }
}
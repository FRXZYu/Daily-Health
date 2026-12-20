package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AvisoMedicoCard
import com.example.ui.theme.LocalSaludColors
import com.example.ui.theme.SaludThemeTokens
import com.example.viewmodel.SaludUiState

@Composable
fun ConsejosScreen(
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onVolver() }
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(
                start = SaludThemeTokens.ScreenMargin,
                end = SaludThemeTokens.ScreenMargin,
                top = topInset + 14.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SubScreenHeader(titulo = "Consejos", onVolver = onVolver)
            }
            item {
                AvisoMedicoCard(
                    texto = "Estos son hábitos generales de organización. Ante cualquier duda, consulta siempre a tu médico o farmacia."
                )
            }
            item {
                ConsejoCard(
                    titulo = "Usa un lugar fijo",
                    texto = "Guarda tu pastillero y un vaso en un lugar visible y fresco, lejos de la humedad.",
                    icon = Icons.Rounded.LocalDrink
                )
            }
            item {
                ConsejoCard(
                    titulo = "Lleva tu lista a consulta",
                    texto = "Mostrar tus medicinas y tus lecturas de presión ayuda a que tu médico tenga toda la información clara.",
                    icon = Icons.Rounded.CalendarMonth
                )
            }
            item {
                ConsejoCard(
                    titulo = "Toma tu presión con calma",
                    texto = "Anota la hora y el brazo donde mediste, después de unos minutos en reposo.",
                    icon = Icons.Rounded.Favorite
                )
            }
        }
    }
}

@Composable
fun ProgresoScreen(
    uiState: SaludUiState,
    onVolver: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onVolver() }
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val saludColors = LocalSaludColors.current
    val avance = if (uiState.totalTomasHoy > 0) {
        uiState.tomasTomadasHoy.toFloat() / uiState.totalTomasHoy.toFloat()
    } else 0f

    val ultimos7 = uiState.registrosPresion.take(7)
    val promedioSis = if (ultimos7.isNotEmpty()) ultimos7.map { it.sistolica }.average().toInt() else null
    val promedioDia = if (ultimos7.isNotEmpty()) ultimos7.map { it.diastolica }.average().toInt() else null

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp),
            contentPadding = PaddingValues(
                start = SaludThemeTokens.ScreenMargin,
                end = SaludThemeTokens.ScreenMargin,
                top = topInset + 14.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                SubScreenHeader(titulo = "Progreso", onVolver = onVolver)
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = saludColors.success,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "Tomas de hoy",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "${uiState.tomasTomadasHoy} de ${uiState.totalTomasHoy} pastillas registradas",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        LinearProgressIndicator(
                            progress = { avance.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(50)),
                            color = saludColors.success,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                            strokeCap = StrokeCap.Round
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ResumenStatCard(
                        etiqueta = "Medicinas activas",
                        valor = uiState.medicamentos.size.toString(),
                        icon = Icons.Rounded.Medication,
                        modifier = Modifier.weight(1f)
                    )
                    ResumenStatCard(
                        etiqueta = "Lecturas guardadas",
                        valor = uiState.registrosPresion.size.toString(),
                        icon = Icons.Rounded.Favorite,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Promedio reciente (últimas ${ultimos7.size} lecturas)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (promedioSis != null && promedioDia != null) {
                                "$promedioSis / $promedioDia mmHg"
                            } else {
                                "Sin lecturas todavía"
                            },
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            item {
                AvisoMedicoCard(
                    texto = "Comparte este resumen con tu médico para revisar tus metas personales."
                )
            }
        }
    }
}

@Composable
private fun SubScreenHeader(titulo: String, onVolver: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        IconButton(onClick = onVolver) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Volver",
                modifier = Modifier.size(28.dp)
            )
        }
        Text(
            text = titulo,
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun ConsejoCard(
    titulo: String,
    texto: String,
    icon: ImageVector
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.outline)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = texto,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ResumenStatCard(
    etiqueta: String,
    valor: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
            Text(
                text = valor,
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 16.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

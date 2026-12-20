package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.InMemorySaludData
import com.example.data.model.EstadoToma
import com.example.data.model.MomentoDia
import com.example.ui.components.EstadoTomaChip
import com.example.ui.components.PastilleroVacioIllustration
import com.example.ui.components.PillIcon
import com.example.ui.components.formatFechaCompletaEs
import com.example.ui.components.formatHoraEs
import com.example.ui.theme.LocalSaludColors
import com.example.ui.theme.MiSaludDiariaTheme
import com.example.ui.theme.NightOnSurface
import com.example.ui.theme.NightOnSurfaceMuted
import com.example.ui.theme.SaludThemeTokens
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.SaludUiState
import com.example.viewmodel.TomaConMedicamento
import java.time.Duration
import java.time.LocalDate
import java.time.LocalTime

@Composable
fun HoyScreen(
    uiState: SaludUiState,
    onMarcarTomada: (String) -> Unit,
    onCambiarEstadoToma: (String, EstadoToma) -> Unit,
    onIrAAgregarMedicina: () -> Unit,
    onDismissPospuesto: () -> Unit,
    isDarkTheme: Boolean = false,
    modifier: Modifier = Modifier
) {
    var tomaSeleccionada by remember { mutableStateOf<TomaConMedicamento?>(null) }

    val momentoActual = remember(uiState.horaActual) {
        MomentoDia.desdeHora(uiState.horaActual)
    }
    val tomasPorMomento = remember(uiState.tomasDetalladas) {
        uiState.tomasDetalladas.groupBy { MomentoDia.desdeHora(it.toma.hora) }
    }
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
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item(key = "header") {
                HoyGradientHeader(
                    nombreUsuario = uiState.nombreUsuario,
                    fecha = uiState.fechaActual,
                    momento = momentoActual,
                    tomadas = uiState.tomasTomadasHoy,
                    total = uiState.totalTomasHoy,
                    isDarkTheme = isDarkTheme,
                    topInset = topInset
                )
            }

            if (uiState.avisoPospuestoMinutos != null) {
                item(key = "snooze_banner") {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = SaludThemeTokens.ScreenMargin),
                        shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
                        color = LocalSaludColors.current.pendingContainer,
                        border = BorderStroke(SaludThemeTokens.BorderWidth, LocalSaludColors.current.pending)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = LocalSaludColors.current.onPending,
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = "Recordatorio pospuesto ${uiState.avisoPospuestoMinutos} minutos",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = onDismissPospuesto,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Listo", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (uiState.tomasDetalladas.isEmpty()) {
                item(key = "empty_state") {
                    HoyEmptyState(
                        onAgregarPrimeraMedicina = onIrAAgregarMedicina,
                        modifier = Modifier.padding(horizontal = SaludThemeTokens.ScreenMargin)
                    )
                }
            } else {
                uiState.proximaToma?.let { proxima ->
                    item(key = "proxima_toma") {
                        ProximaTomaCard(
                            item = proxima,
                            horaActual = uiState.horaActual,
                            onMarcarTomada = { onMarcarTomada(proxima.toma.id) },
                            modifier = Modifier.padding(horizontal = SaludThemeTokens.ScreenMargin)
                        )
                    }
                } ?: item(key = "todo_listo") {
                    TodoTomadoCard(
                        modifier = Modifier.padding(horizontal = SaludThemeTokens.ScreenMargin)
                    )
                }

                MomentoDia.entries.forEach { momento ->
                    val lista = tomasPorMomento[momento].orEmpty()
                    if (lista.isNotEmpty()) {
                        item(key = "seccion_${momento.name}") {
                            SeccionMomentoHeader(
                                momento = momento,
                                modifier = Modifier.padding(
                                    start = SaludThemeTokens.ScreenMargin,
                                    end = SaludThemeTokens.ScreenMargin,
                                    top = 4.dp
                                )
                            )
                        }
                        items(
                            items = lista,
                            key = { it.toma.id }
                        ) { item ->
                            TomaCard(
                                item = item,
                                onClick = { tomaSeleccionada = item },
                                modifier = Modifier.padding(horizontal = SaludThemeTokens.ScreenMargin)
                            )
                        }
                    }
                }
            }
        }
    }

    tomaSeleccionada?.let { seleccionada ->
        CambiarEstadoDialog(
            item = seleccionada,
            onDismiss = { tomaSeleccionada = null },
            onSelectEstado = { nuevoEstado ->
                onCambiarEstadoToma(seleccionada.toma.id, nuevoEstado)
                tomaSeleccionada = null
            }
        )
    }
}

@Composable
private fun HoyGradientHeader(
    nombreUsuario: String,
    fecha: LocalDate,
    momento: MomentoDia,
    tomadas: Int,
    total: Int,
    isDarkTheme: Boolean,
    topInset: androidx.compose.ui.unit.Dp
) {
    val saludColors = LocalSaludColors.current
    val (startColor, endColor, icon, saludo) = when (momento) {
        MomentoDia.MANANA -> HeaderConfig(
            saludColors.morningStart,
            saludColors.morningEnd,
            Icons.Rounded.WbSunny,
            "Buenos días"
        )
        MomentoDia.TARDE -> HeaderConfig(
            saludColors.afternoonStart,
            saludColors.afternoonEnd,
            Icons.Rounded.WbTwilight,
            "Buenas tardes"
        )
        MomentoDia.NOCHE -> HeaderConfig(
            saludColors.nightStart,
            saludColors.nightEnd,
            Icons.Rounded.Bedtime,
            "Buenas noches"
        )
    }

    val useLightText = momento == MomentoDia.NOCHE || isDarkTheme
    val titleColor = if (useLightText) NightOnSurface else TextPrimary
    val subtitleColor = if (useLightText) NightOnSurfaceMuted else TextSecondary
    val ringTrack = if (useLightText) Color.White.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.12f)
    val ringProgress = if (useLightText) Color(0xFF9BE6BD) else saludColors.success

    val targetFraction = if (total > 0) tomadas.toFloat() / total.toFloat() else 0f
    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 550),
        label = "anillo_progreso"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(
                Brush.linearGradient(colors = listOf(startColor, endColor))
            )
            .padding(
                start = SaludThemeTokens.ScreenMargin,
                end = SaludThemeTokens.ScreenMargin,
                top = topInset + 20.dp,
                bottom = 26.dp
            )
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(
                            if (useLightText) Color.White.copy(alpha = 0.16f)
                            else Color.White.copy(alpha = 0.65f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (useLightText) Color(0xFFFFE3B3) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "$saludo, $nombreUsuario",
                        style = MaterialTheme.typography.headlineMedium,
                        color = titleColor
                    )
                    Text(
                        text = formatFechaCompletaEs(fecha),
                        style = MaterialTheme.typography.bodyMedium,
                        color = subtitleColor
                    )
                }
            }

            // Anillo de progreso del día
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
                color = if (useLightText) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.72f),
                border = BorderStroke(
                    SaludThemeTokens.BorderWidth,
                    if (useLightText) Color.White.copy(alpha = 0.28f) else Color.Black.copy(alpha = 0.08f)
                ),
                tonalElevation = 0.dp,
                shadowElevation = 0.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .semantics {
                                contentDescription = "$tomadas de $total pastillas tomadas hoy"
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 11.dp.toPx()
                            drawArc(
                                color = ringTrack,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                            if (animatedFraction > 0f) {
                                drawArc(
                                    color = ringProgress,
                                    startAngle = -90f,
                                    sweepAngle = animatedFraction * 360f,
                                    useCenter = false,
                                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                                )
                            }
                        }
                        Text(
                            text = if (total > 0) "$tomadas/$total" else "0",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = titleColor
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (total == 0) {
                                "Sin pastillas aún"
                            } else {
                                "$tomadas de $total pastillas hoy"
                            },
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = titleColor
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val mensaje = when {
                            total == 0 -> "Agrega tus medicinas para comenzar"
                            tomadas >= total -> "¡Completaste todas tus tomas de hoy!"
                            else -> "Te faltan ${total - tomadas} para terminar el día"
                        }
                        Text(
                            text = mensaje,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 18.sp, lineHeight = 24.sp),
                            color = subtitleColor
                        )
                    }
                }
            }
        }
    }
}

private data class HeaderConfig(
    val start: Color,
    val end: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val saludo: String
)

@Composable
private fun ProximaTomaCard(
    item: TomaConMedicamento,
    horaActual: LocalTime,
    onMarcarTomada: () -> Unit,
    modifier: Modifier = Modifier
) {
    val saludColors = LocalSaludColors.current
    val cuentaRegresiva = remember(item.toma.hora, horaActual) {
        calcularCuentaRegresiva(horaActual, item.toma.hora)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("proxima_toma_card"),
        shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Próxima toma",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = saludColors.pending,
                    tonalElevation = 0.dp,
                    shadowElevation = 0.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = saludColors.onPending,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = formatHoraEs(item.toma.hora),
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = saludColors.onPending
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        PillIcon(
                            color = item.medicamento.color,
                            forma = item.medicamento.forma,
                            size = 44.dp
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.medicamento.nombre,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = item.medicamento.dosis,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = cuentaRegresiva,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (item.medicamento.nota.isNotBlank()) {
                Text(
                    text = "Nota: ${item.medicamento.nota}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 18.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = onMarcarTomada,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = SaludThemeTokens.PrimaryButtonHeight)
                    .testTag("marcar_tomada_principal_button"),
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = saludColors.success,
                    contentColor = saludColors.onSuccess
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp
                )
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Ya la tomé",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 22.sp)
                )
            }
        }
    }
}

@Composable
private fun TodoTomadoCard(modifier: Modifier = Modifier) {
    val saludColors = LocalSaludColors.current
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
        color = saludColors.successContainer,
        border = BorderStroke(SaludThemeTokens.BorderWidth, saludColors.success),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = saludColors.success,
                modifier = Modifier.size(44.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "¡Muy bien!",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "No tienes tomas pendientes por hoy.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SeccionMomentoHeader(
    momento: MomentoDia,
    modifier: Modifier = Modifier
) {
    val icon = when (momento) {
        MomentoDia.MANANA -> Icons.Rounded.WbSunny
        MomentoDia.TARDE -> Icons.Rounded.WbTwilight
        MomentoDia.NOCHE -> Icons.Rounded.Bedtime
    }
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(26.dp)
        )
        Text(
            text = momento.titulo,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun TomaCard(
    item: TomaConMedicamento,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = SaludThemeTokens.DoseCardMinHeight)
            .clip(RoundedCornerShape(SaludThemeTokens.CardRadius))
            .clickable(onClick = onClick)
            .testTag("toma_card_${item.toma.id}"),
        shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.outline),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier.size(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    PillIcon(
                        color = item.medicamento.color,
                        forma = item.medicamento.forma,
                        size = 38.dp
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.medicamento.nombre,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${formatHoraEs(item.toma.hora)} · ${item.medicamento.dosis}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 17.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                EstadoTomaChip(estado = item.toma.estado)
            }
        }
    }
}

@Composable
private fun HoyEmptyState(
    onAgregarPrimeraMedicina: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.outline),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PastilleroVacioIllustration()
            Text(
                text = "Aún no tienes medicinas",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Agrega tus pastillas para ver aquí tus horarios de cada día con claridad.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = onAgregarPrimeraMedicina,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = SaludThemeTokens.PrimaryButtonHeight)
                    .testTag("agregar_primera_medicina_button"),
                shape = RoundedCornerShape(20.dp),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
            ) {
                Icon(imageVector = Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(28.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Agregar mi primera medicina",
                    style = MaterialTheme.typography.labelLarge,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun CambiarEstadoDialog(
    item: TomaConMedicamento,
    onDismiss: () -> Unit,
    onSelectEstado: (EstadoToma) -> Unit
) {
    val saludColors = LocalSaludColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Column {
                Text(
                    text = item.medicamento.nombre,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "${formatHoraEs(item.toma.hora)} · ${item.medicamento.dosis}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 18.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = { onSelectEstado(EstadoToma.TOMADA) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = SaludThemeTokens.ButtonHeight),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = saludColors.success,
                        contentColor = saludColors.onSuccess
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                    Spacer(Modifier.width(10.dp))
                    Text("Tomada", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = { onSelectEstado(EstadoToma.PENDIENTE) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = SaludThemeTokens.ButtonHeight),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(SaludThemeTokens.BorderWidth, saludColors.pending)
                ) {
                    Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Pendiente",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                OutlinedButton(
                    onClick = { onSelectEstado(EstadoToma.OMITIDA) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = SaludThemeTokens.ButtonHeight),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(SaludThemeTokens.BorderWidth, saludColors.alert)
                ) {
                    Icon(Icons.Rounded.Cancel, contentDescription = null, tint = saludColors.alert)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Omitida",
                        style = MaterialTheme.typography.labelLarge,
                        color = saludColors.alert
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cerrar", style = MaterialTheme.typography.labelLarge)
            }
        }
    )
}

private fun calcularCuentaRegresiva(ahora: LocalTime, objetivo: LocalTime): String {
    val diff = Duration.between(ahora, objetivo).toMinutes()
    return when {
        diff in -15..5 -> "Es momento de tomarla"
        diff < -15 -> "Programada a las ${formatHoraEs(objetivo)}"
        diff < 60 -> "En $diff min"
        else -> {
            val h = diff / 60
            val m = diff % 60
            if (m == 0L) "En $h h" else "En $h h $m min"
        }
    }
}

@Preview(showBackground = true, widthDp = 412, heightDp = 915)
@Composable
fun HoyScreenPreview() {
    val meds = InMemorySaludData.medicamentosIniciales()
    val tomas = InMemorySaludData.tomasIniciales(meds)
    MiSaludDiariaTheme {
        HoyScreen(
            uiState = SaludUiState(
                nombreUsuario = "Papá",
                medicamentos = meds,
                tomasHoy = tomas,
                fechaActual = LocalDate.of(2026, 12, 19),
                horaActual = LocalTime.of(10, 30)
            ),
            onMarcarTomada = {},
            onCambiarEstadoToma = { _, _ -> },
            onIrAAgregarMedicina = {},
            onDismissPospuesto = {}
        )
    }
}

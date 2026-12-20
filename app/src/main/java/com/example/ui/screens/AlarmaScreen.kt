package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBars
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
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.EstadoToma
import com.example.ui.components.PillIcon
import com.example.ui.components.formatHoraEs
import com.example.ui.theme.LocalSaludColors
import com.example.ui.theme.SaludThemeTokens
import com.example.viewmodel.TomaConMedicamento
import kotlinx.coroutines.delay
import java.time.LocalTime

@Composable
fun AlarmaScreen(
    tomas: List<TomaConMedicamento>,
    horaActual: LocalTime,
    onConfirmarTodas: (List<String>) -> Unit,
    onPosponer10Min: () -> Unit,
    onCerrar: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onCerrar() }

    val itemsAMostrar = remember(tomas) {
        val pendientes = tomas.filter { it.toma.estado == EstadoToma.PENDIENTE }
        if (pendientes.isNotEmpty()) pendientes else tomas
    }
    val seleccionados = remember(itemsAMostrar) {
        mutableStateMapOf<String, Boolean>().apply {
            itemsAMostrar.forEach { put(it.toma.id, true) }
        }
    }
    var confirmado by remember { mutableStateOf(false) }

    LaunchedEffect(confirmado) {
        if (confirmado) {
            delay(1300L)
            val ids = itemsAMostrar.filter { seleccionados[it.toma.id] == true }.map { it.toma.id }
            onConfirmarTodas(ids.ifEmpty { itemsAMostrar.map { it.toma.id } })
            onCerrar()
        }
    }

    val saludColors = LocalSaludColors.current
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val bottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        saludColors.morningStart.copy(alpha = 0.72f),
                        MaterialTheme.colorScheme.background
                    )
                )
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedContent(
            targetState = confirmado,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "alarma_estado"
        ) { yaConfirmado ->
            if (yaConfirmado) {
                ConfirmacionAnimadaAlarma()
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp)
                        .padding(
                            start = SaludThemeTokens.ScreenMargin,
                            end = SaludThemeTokens.ScreenMargin,
                            top = topInset + 16.dp,
                            bottom = bottomInset + 20.dp
                        ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        IconButton(
                            onClick = onCerrar,
                            modifier = Modifier.testTag("alarma_cerrar_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Cerrar alarma",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.primary),
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Alarm,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = formatHoraEs(horaActual),
                            style = MaterialTheme.typography.displayLarge.copy(
                                fontSize = 54.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Es hora de tus medicinas",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center
                        )
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(items = itemsAMostrar, key = { it.toma.id }) { item ->
                            val marcado = seleccionados[item.toma.id] == true
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(SaludThemeTokens.CardRadius))
                                    .clickable { seleccionados[item.toma.id] = !marcado },
                                shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    if (marcado) 2.dp else SaludThemeTokens.BorderWidth,
                                    if (marcado) saludColors.success else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    PillIcon(
                                        color = item.medicamento.color,
                                        forma = item.medicamento.forma,
                                        size = 46.dp
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.medicamento.nombre,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = item.medicamento.dosis,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (item.medicamento.nota.isNotBlank()) {
                                            Text(
                                                text = item.medicamento.nota,
                                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 17.sp),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                    Checkbox(
                                        checked = marcado,
                                        onCheckedChange = { seleccionados[item.toma.id] = it },
                                        colors = CheckboxDefaults.colors(
                                            checkedColor = saludColors.success,
                                            checkmarkColor = saludColors.onSuccess
                                        ),
                                        modifier = Modifier.size(48.dp)
                                    )
                                }
                            }
                        }
                    }

                    Button(
                        onClick = { confirmado = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = SaludThemeTokens.PrimaryButtonHeight)
                            .testTag("alarma_tome_todas_button"),
                        shape = RoundedCornerShape(22.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = saludColors.success,
                            contentColor = saludColors.onSuccess
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            modifier = Modifier.size(30.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Ya las tomé todas ✓",
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 22.sp)
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            onPosponer10Min()
                            onCerrar()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = SaludThemeTokens.ButtonHeight)
                            .testTag("alarma_posponer_button"),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Snooze,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Recuérdame en 10 min",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ConfirmacionAnimadaAlarma() {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }
    val scale by animateFloatAsState(
        targetValue = if (visible) 1f else 0.4f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "check_scale"
    )
    val saludColors = LocalSaludColors.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Rounded.CheckCircle,
            contentDescription = "Pastillas registradas",
            tint = saludColors.success,
            modifier = Modifier
                .size(136.dp)
                .scale(scale)
        )
        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "¡Muy bien!",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Tus pastillas quedaron anotadas como tomadas.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

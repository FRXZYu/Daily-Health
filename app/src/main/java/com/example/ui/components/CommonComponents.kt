package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.MoreHoriz
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.EstadoToma
import com.example.ui.theme.LocalSaludColors
import com.example.ui.theme.SaludThemeTokens
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun EstadoTomaChip(
    estado: EstadoToma,
    modifier: Modifier = Modifier
) {
    val saludColors = LocalSaludColors.current
    val (bg, fg, icon, label) = when (estado) {
        EstadoToma.TOMADA -> Quad(
            saludColors.successContainer,
            saludColors.success,
            Icons.Rounded.CheckCircle,
            "Tomada"
        )
        EstadoToma.PENDIENTE -> Quad(
            saludColors.pending,
            saludColors.onPending,
            Icons.Rounded.Schedule,
            "Pendiente"
        )
        EstadoToma.OMITIDA -> Quad(
            saludColors.alertContainer,
            saludColors.alert,
            Icons.Rounded.Cancel,
            "Omitida"
        )
    }

    Surface(
        modifier = modifier.semantics { contentDescription = "Estado: $label" },
        shape = RoundedCornerShape(50),
        color = bg,
        border = if (estado == EstadoToma.PENDIENTE) null else BorderStroke(1.dp, fg.copy(alpha = 0.35f)),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = fg,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun AvisoMedicoCard(
    texto: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.outline),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
            Text(
                text = texto,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 17.sp,
                    lineHeight = 23.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

enum class SaludTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    HOY("hoy", "Hoy", Icons.Rounded.Home, Icons.Outlined.Home, "tab_hoy"),
    MEDICINAS("medicinas", "Medicinas", Icons.Rounded.Medication, Icons.Outlined.Medication, "tab_medicinas"),
    PRESION("presion", "Presión", Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder, "tab_presion"),
    MAS("mas", "Más", Icons.Rounded.MoreHoriz, Icons.Outlined.MoreHoriz, "tab_mas")
}

@Composable
fun SaludBottomBar(
    currentRoute: String?,
    onSelectTab: (SaludTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            HorizontalDivider(
                thickness = SaludThemeTokens.BorderWidth,
                color = MaterialTheme.colorScheme.outline
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(SaludThemeTokens.BottomBarHeight)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SaludTab.entries.forEach { tab ->
                    val isSelected = currentRoute == tab.route ||
                        (tab == SaludTab.MAS && (currentRoute == "consejos" || currentRoute == "progreso"))
                    val interactionSource = remember { MutableInteractionSource() }
                    val contentColor = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(16.dp))
                            .testTag(tab.testTag)
                            .semantics {
                                selected = isSelected
                                contentDescription = tab.label
                            }
                            .clickable(
                                interactionSource = interactionSource,
                                indication = ripple(bounded = true),
                                role = Role.Tab,
                                onClick = { onSelectTab(tab) }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                        else Color.Transparent
                                    )
                                    .padding(horizontal = 18.dp, vertical = 5.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = null,
                                    tint = contentColor,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 15.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = contentColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PastilleroVacioIllustration(
    modifier: Modifier = Modifier
) {
    val primary = MaterialTheme.colorScheme.primary
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val surface = MaterialTheme.colorScheme.surface
    val pending = LocalSaludColors.current.pending
    val success = LocalSaludColors.current.success

    Canvas(
        modifier = modifier
            .size(width = 240.dp, height = 140.dp)
            .semantics { contentDescription = "Ilustración de un pastillero vacío esperando tus medicinas" }
    ) {
        val w = size.width
        val h = size.height

        // Sombra suave plana en base
        drawRoundRect(
            color = primary.copy(alpha = 0.08f),
            topLeft = Offset(w * 0.08f, h * 0.72f),
            size = Size(w * 0.84f, h * 0.14f),
            cornerRadius = CornerRadius(24f, 24f)
        )

        // Cuerpo principal del pastillero
        val boxLeft = w * 0.10f
        val boxTop = h * 0.28f
        val boxW = w * 0.80f
        val boxH = h * 0.46f
        drawRoundRect(
            color = surfaceVariant,
            topLeft = Offset(boxLeft, boxTop),
            size = Size(boxW, boxH),
            cornerRadius = CornerRadius(28f, 28f)
        )
        drawRoundRect(
            color = primary,
            topLeft = Offset(boxLeft, boxTop),
            size = Size(boxW, boxH),
            cornerRadius = CornerRadius(28f, 28f),
            style = Stroke(width = 5f)
        )

        // Tapa levantada del primer compartimento
        val lidW = boxW / 4f - 6f
        drawRoundRect(
            color = pending.copy(alpha = 0.35f),
            topLeft = Offset(boxLeft + 8f, h * 0.10f),
            size = Size(lidW, h * 0.16f),
            cornerRadius = CornerRadius(14f, 14f)
        )
        drawRoundRect(
            color = primary,
            topLeft = Offset(boxLeft + 8f, h * 0.10f),
            size = Size(lidW, h * 0.16f),
            cornerRadius = CornerRadius(14f, 14f),
            style = Stroke(width = 4f)
        )

        // 4 compartimentos internos
        val cellW = boxW / 4f
        for (i in 0 until 4) {
            val cx = boxLeft + i * cellW + 10f
            val cw = cellW - 20f
            drawRoundRect(
                color = surface,
                topLeft = Offset(cx, boxTop + 14f),
                size = Size(cw, boxH - 28f),
                cornerRadius = CornerRadius(16f, 16f)
            )
            if (i < 3) {
                val sepX = boxLeft + (i + 1) * cellW
                drawLine(
                    color = primary.copy(alpha = 0.45f),
                    start = Offset(sepX, boxTop + 8f),
                    end = Offset(sepX, boxTop + boxH - 8f),
                    strokeWidth = 3.5f,
                    cap = StrokeCap.Round
                )
            }
        }

        // Destellos cálidos
        drawCircle(
            color = pending,
            radius = 8f,
            center = Offset(w * 0.86f, h * 0.16f)
        )
        drawCircle(
            color = success.copy(alpha = 0.7f),
            radius = 6f,
            center = Offset(w * 0.76f, h * 0.10f)
        )
        drawCircle(
            color = primary.copy(alpha = 0.45f),
            radius = 5f,
            center = Offset(w * 0.92f, h * 0.25f)
        )
    }
}

private val localeEs = Locale("es", "ES")

fun formatHoraEs(hora: LocalTime): String {
    val formatter = DateTimeFormatter.ofPattern("h:mm a", localeEs)
    return hora.format(formatter)
        .replace("AM", "a. m.")
        .replace("PM", "p. m.")
        .lowercase(localeEs)
}

fun formatFechaCompletaEs(fecha: LocalDate): String {
    val formatter = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", localeEs)
    val texto = fecha.format(formatter)
    return texto.replaceFirstChar { if (it.isLowerCase()) it.titlecase(localeEs) else it.toString() }
}

fun formatDiaCortoEs(dia: DayOfWeek): String = when (dia) {
    DayOfWeek.MONDAY -> "L"
    DayOfWeek.TUESDAY -> "M"
    DayOfWeek.WEDNESDAY -> "X"
    DayOfWeek.THURSDAY -> "J"
    DayOfWeek.FRIDAY -> "V"
    DayOfWeek.SATURDAY -> "S"
    DayOfWeek.SUNDAY -> "D"
}

fun formatDiaNombreCortoEs(dia: DayOfWeek): String = when (dia) {
    DayOfWeek.MONDAY -> "Lun"
    DayOfWeek.TUESDAY -> "Mar"
    DayOfWeek.WEDNESDAY -> "Mié"
    DayOfWeek.THURSDAY -> "Jue"
    DayOfWeek.FRIDAY -> "Vie"
    DayOfWeek.SATURDAY -> "Sáb"
    DayOfWeek.SUNDAY -> "Dom"
}

fun resumenDiasEs(dias: Set<DayOfWeek>): String = when {
    dias.size == 7 -> "Todos los días"
    dias == setOf(
        DayOfWeek.MONDAY,
        DayOfWeek.TUESDAY,
        DayOfWeek.WEDNESDAY,
        DayOfWeek.THURSDAY,
        DayOfWeek.FRIDAY
    ) -> "Lunes a viernes"
    else -> DayOfWeek.entries.filter { it in dias }.joinToString(" · ") { formatDiaNombreCortoEs(it) }
}

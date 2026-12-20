package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PriorityHigh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.BrazoMedicion
import com.example.data.model.ClasificacionAHA
import com.example.data.model.RegistroPresion
import com.example.ui.components.AvisoMedicoCard
import com.example.ui.components.formatHoraEs
import com.example.ui.theme.LocalSaludColors
import com.example.ui.theme.SaludThemeTokens
import java.time.format.DateTimeFormatter
import java.util.Locale

private enum class CampoPresion { SIS, DIA, PULSO }

@Composable
fun PresionScreen(
    registros: List<RegistroPresion>,
    ultimoGuardado: RegistroPresion?,
    onGuardarLectura: (sistolica: Int, diastolica: Int, pulso: Int, brazo: BrazoMedicion, nota: String) -> Unit,
    onCerrarConfirmacion: () -> Unit,
    modifier: Modifier = Modifier
) {
    var sisTexto by remember { mutableStateOf("120") }
    var diaTexto by remember { mutableStateOf("80") }
    var pulsoTexto by remember { mutableStateOf("72") }
    var campoActivo by remember { mutableStateOf(CampoPresion.SIS) }
    var brazo by remember { mutableStateOf(BrazoMedicion.IZQUIERDO) }
    var nota by remember { mutableStateOf("") }

    val sisInt = sisTexto.toIntOrNull()
    val diaInt = diaTexto.toIntOrNull()
    val pulsoInt = pulsoTexto.toIntOrNull()
    val clasificacionEnVivo = if (sisInt != null && diaInt != null && sisInt in 40..280 && diaInt in 30..200) {
        ClasificacionAHA.clasificar(sisInt, diaInt)
    } else {
        null
    }
    val puedeGuardar = clasificacionEnVivo != null

    fun agregarDigito(d: String) {
        when (campoActivo) {
            CampoPresion.SIS -> if (sisTexto.length < 3) sisTexto += d
            CampoPresion.DIA -> if (diaTexto.length < 3) diaTexto += d
            CampoPresion.PULSO -> if (pulsoTexto.length < 3) pulsoTexto += d
        }
    }

    fun borrarDigito() {
        when (campoActivo) {
            CampoPresion.SIS -> sisTexto = sisTexto.dropLast(1)
            CampoPresion.DIA -> diaTexto = diaTexto.dropLast(1)
            CampoPresion.PULSO -> pulsoTexto = pulsoTexto.dropLast(1)
        }
    }

    fun siguienteCampo() {
        campoActivo = when (campoActivo) {
            CampoPresion.SIS -> CampoPresion.DIA
            CampoPresion.DIA -> CampoPresion.PULSO
            CampoPresion.PULSO -> CampoPresion.SIS
        }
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
            contentPadding = PaddingValues(
                start = SaludThemeTokens.ScreenMargin,
                end = SaludThemeTokens.ScreenMargin,
                top = topInset + 20.dp,
                bottom = 28.dp
            ),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item(key = "titulo") {
                Text(
                    text = "Mi presión",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item(key = "aviso") {
                AvisoMedicoCard(texto = "Pregunta a tu médico cuáles son tus metas personales")
            }

            item(key = "guardado_banner") {
                AnimatedVisibility(visible = ultimoGuardado != null) {
                    ultimoGuardado?.let { saved ->
                        val cat = ClasificacionAHA.clasificar(saved.sistolica, saved.diastolica)
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("resultado_guardado_card"),
                            shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
                            color = LocalSaludColors.current.successContainer,
                            border = BorderStroke(SaludThemeTokens.BorderWidth, LocalSaludColors.current.success)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = LocalSaludColors.current.success,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Text(
                                        text = "Lectura guardada",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Text(
                                    text = "${saved.sistolica} / ${saved.diastolica} mmHg  ·  Pulso ${saved.pulso} lpm",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                ClasificacionAHAChip(clasificacion = cat)
                                Button(
                                    onClick = onCerrarConfirmacion,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 52.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = LocalSaludColors.current.success,
                                        contentColor = LocalSaludColors.current.onSuccess
                                    ),
                                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                                ) {
                                    Text("Entendido", style = MaterialTheme.typography.labelLarge)
                                }
                            }
                        }
                    }
                }
            }

            item(key = "captura_card") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.outline)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Campos grandes SIS / DIA con "/" de 56sp
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            NumeroCampoBox(
                                etiqueta = "SIS",
                                subetiqueta = "Alta",
                                valor = sisTexto,
                                activo = campoActivo == CampoPresion.SIS,
                                onClick = { campoActivo = CampoPresion.SIS },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("campo_sis")
                            )
                            Text(
                                text = "/",
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 56.sp,
                                    fontWeight = FontWeight.Normal
                                ),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            NumeroCampoBox(
                                etiqueta = "DIA",
                                subetiqueta = "Baja",
                                valor = diaTexto,
                                activo = campoActivo == CampoPresion.DIA,
                                onClick = { campoActivo = CampoPresion.DIA },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("campo_dia")
                            )
                        }

                        // Campo pulso
                        NumeroCampoBox(
                            etiqueta = "PULSO",
                            subetiqueta = "Latidos por minuto (lpm)",
                            valor = pulsoTexto,
                            activo = campoActivo == CampoPresion.PULSO,
                            onClick = { campoActivo = CampoPresion.PULSO },
                            horizontal = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("campo_pulso")
                        )

                        // Chip de clasificación AHA en vivo
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            if (clasificacionEnVivo != null) {
                                ClasificacionAHAChip(
                                    clasificacion = clasificacionEnVivo,
                                    mostrarDetalle = true
                                )
                            } else {
                                Text(
                                    text = "Escribe SIS y DIA para ver la categoría",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 17.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        // Selector de brazo
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            BrazoMedicion.entries.forEach { opcion ->
                                val selected = brazo == opcion
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { brazo = opcion },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(
                                        SaludThemeTokens.BorderWidth,
                                        if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                    )
                                ) {
                                    Box(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (opcion == BrazoMedicion.IZQUIERDO) "Izquierdo" else "Derecho",
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        // Teclado numérico propio de 72dp
                        TecladoNumericoPresion(
                            onDigit = ::agregarDigito,
                            onDelete = ::borrarDigito,
                            onNext = ::siguienteCampo
                        )

                        OutlinedTextField(
                            value = nota,
                            onValueChange = { nota = it },
                            label = { Text("Nota (opcional)", style = MaterialTheme.typography.bodyMedium) },
                            placeholder = { Text("Ej. En reposo") },
                            textStyle = MaterialTheme.typography.bodyLarge,
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                if (sisInt != null && diaInt != null) {
                                    onGuardarLectura(
                                        sisInt,
                                        diaInt,
                                        pulsoInt ?: 70,
                                        brazo,
                                        nota
                                    )
                                    nota = ""
                                }
                            },
                            enabled = puedeGuardar,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = SaludThemeTokens.PrimaryButtonHeight)
                                .testTag("guardar_presion_button"),
                            shape = RoundedCornerShape(20.dp),
                            elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                        ) {
                            Icon(Icons.Rounded.Favorite, contentDescription = null, modifier = Modifier.size(26.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Guardar lectura",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 22.sp)
                            )
                        }
                    }
                }
            }

            if (registros.isNotEmpty()) {
                item(key = "grafica") {
                    GraficaPresion7DiasCard(registros = registros)
                }

                item(key = "historial_header") {
                    Text(
                        text = "Historial reciente",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                items(items = registros, key = { it.id }) { registro ->
                    RegistroPresionCard(registro = registro)
                }
            }
        }
    }
}

@Composable
private fun NumeroCampoBox(
    etiqueta: String,
    subetiqueta: String,
    valor: String,
    activo: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    horizontal: Boolean = false
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .semantics { contentDescription = "$etiqueta: ${valor.ifEmpty { "vacío" }}" },
        shape = RoundedCornerShape(20.dp),
        color = if (activo) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        else MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(
            if (activo) 2.5.dp else SaludThemeTokens.BorderWidth,
            if (activo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
        )
    ) {
        if (horizontal) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = etiqueta,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = subetiqueta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = valor.ifEmpty { "—" },
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp, horizontal = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$etiqueta · $subetiqueta",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = valor.ifEmpty { "—" },
                    style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun TecladoNumericoPresion(
    onDigit: (String) -> Unit,
    onDelete: () -> Unit,
    onNext: () -> Unit
) {
    val filas = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9")
    )
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        filas.forEach { fila ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                fila.forEach { digito ->
                    TeclaNumerica(
                        texto = digito,
                        onClick = { onDigit(digito) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("key_$digito")
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(72.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onDelete)
                    .testTag("key_borrar")
                    .semantics { contentDescription = "Borrar número" },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.outline)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Backspace,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
            TeclaNumerica(
                texto = "0",
                onClick = { onDigit("0") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("key_0")
            )
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(72.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onNext)
                    .testTag("key_siguiente")
                    .semantics { contentDescription = "Siguiente campo" },
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.primary)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Sig.",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TeclaNumerica(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .height(72.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.outline)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = texto,
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun ClasificacionAHAChip(
    clasificacion: ClasificacionAHA,
    mostrarDetalle: Boolean = false,
    modifier: Modifier = Modifier
) {
    val saludColors = LocalSaludColors.current
    val (bg, fg, icon) = when (clasificacion) {
        ClasificacionAHA.NORMAL -> Triple(
            saludColors.successContainer,
            saludColors.success,
            Icons.Rounded.CheckCircle
        )
        ClasificacionAHA.ELEVADA -> Triple(
            saludColors.pending,
            saludColors.onPending,
            Icons.Rounded.Info
        )
        ClasificacionAHA.ETAPA_1 -> Triple(
            Color(0xFFFDE1C8),
            Color(0xFF7D3300),
            Icons.Rounded.WarningAmber
        )
        ClasificacionAHA.ETAPA_2 -> Triple(
            saludColors.alertContainer,
            saludColors.alert,
            Icons.Rounded.ErrorOutline
        )
        ClasificacionAHA.CRISIS -> Triple(
            saludColors.alert,
            saludColors.onAlert,
            Icons.Rounded.PriorityHigh
        )
    }

    Surface(
        modifier = modifier.testTag("aha_chip_${clasificacion.name.lowercase()}"),
        shape = RoundedCornerShape(18.dp),
        color = bg,
        border = BorderStroke(1.5.dp, fg.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = fg,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "AHA: ${clasificacion.etiqueta}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = fg
                )
            }
            if (mostrarDetalle) {
                Text(
                    text = clasificacion.detalle,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 15.sp),
                    color = fg,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun GraficaPresion7DiasCard(registros: List<RegistroPresion>) {
    val ultimos7 = remember(registros) {
        registros.sortedBy { it.fechaHora }.takeLast(7)
    }
    val sisColor = MaterialTheme.colorScheme.primary
    val diaColor = LocalSaludColors.current.success
    val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
    val localeEs = remember { Locale("es", "ES") }
    val dayFmt = remember { DateTimeFormatter.ofPattern("d/M", localeEs) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Últimos 7 días",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                LeyendaLinea(color = sisColor, etiqueta = "Sistólica (alta)")
                LeyendaLinea(color = diaColor, etiqueta = "Diastólica (baja)")
            }

            if (ultimos7.size >= 2) {
                val minVal = (ultimos7.minOf { it.diastolica } - 10).coerceAtLeast(40)
                val maxVal = (ultimos7.maxOf { it.sistolica } + 10).coerceAtMost(220)
                val range = (maxVal - minVal).coerceAtLeast(20).toFloat()

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .semantics {
                            contentDescription = "Gráfica de presión arterial de los últimos ${ultimos7.size} registros"
                        }
                ) {
                    val leftPad = 12.dp.toPx()
                    val rightPad = 12.dp.toPx()
                    val topPad = 14.dp.toPx()
                    val bottomPad = 14.dp.toPx()
                    val chartW = size.width - leftPad - rightPad
                    val chartH = size.height - topPad - bottomPad

                    // Líneas guía horizontales
                    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
                    for (step in 0..3) {
                        val y = topPad + chartH * (step / 3f)
                        drawLine(
                            color = gridColor,
                            start = Offset(leftPad, y),
                            end = Offset(size.width - rightPad, y),
                            strokeWidth = 2f,
                            pathEffect = dash
                        )
                    }

                    val stepX = chartW / (ultimos7.size - 1).coerceAtLeast(1)

                    fun pointFor(index: Int, value: Int): Offset {
                        val x = leftPad + stepX * index
                        val norm = (value - minVal) / range
                        val y = topPad + chartH * (1f - norm)
                        return Offset(x, y)
                    }

                    val sisPath = Path()
                    val diaPath = Path()

                    ultimos7.forEachIndexed { idx, reg ->
                        val pSis = pointFor(idx, reg.sistolica)
                        val pDia = pointFor(idx, reg.diastolica)
                        if (idx == 0) {
                            sisPath.moveTo(pSis.x, pSis.y)
                            diaPath.moveTo(pDia.x, pDia.y)
                        } else {
                            sisPath.lineTo(pSis.x, pSis.y)
                            diaPath.lineTo(pDia.x, pDia.y)
                        }
                    }

                    drawPath(
                        path = sisPath,
                        color = sisColor,
                        style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    drawPath(
                        path = diaPath,
                        color = diaColor,
                        style = Stroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )

                    ultimos7.forEachIndexed { idx, reg ->
                        val pSis = pointFor(idx, reg.sistolica)
                        val pDia = pointFor(idx, reg.diastolica)
                        drawCircle(color = sisColor, radius = 9f, center = pSis)
                        drawCircle(color = Color.White, radius = 4f, center = pSis)
                        drawCircle(color = diaColor, radius = 9f, center = pDia)
                        drawCircle(color = Color.White, radius = 4f, center = pDia)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ultimos7.forEach { reg ->
                        Text(
                            text = reg.fechaHora.format(dayFmt),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = "Rango mostrado: $minVal–$maxVal mmHg",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "Guarda al menos 2 lecturas para ver la tendencia.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LeyendaLinea(color: Color, etiqueta: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(14.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun RegistroPresionCard(registro: RegistroPresion) {
    val clasificacion = remember(registro.sistolica, registro.diastolica) {
        ClasificacionAHA.clasificar(registro.sistolica, registro.diastolica)
    }
    val localeEs = remember { Locale("es", "ES") }
    val fechaFmt = remember { DateTimeFormatter.ofPattern("d MMM", localeEs) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${registro.sistolica} / ${registro.diastolica}",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                ClasificacionAHAChip(clasificacion = clasificacion)
            }
            Text(
                text = "Pulso ${registro.pulso} lpm  ·  ${registro.fechaHora.format(fechaFmt)}, ${formatHoraEs(registro.fechaHora.toLocalTime())}",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 17.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = registro.brazo.etiqueta + if (registro.nota.isNotBlank()) "  ·  ${registro.nota}" else "",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 16.sp),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

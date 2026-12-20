package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.InMemorySaludData
import com.example.data.model.Medicamento
import com.example.data.model.PillColor
import com.example.data.model.PillShape
import com.example.ui.components.AvisoMedicoCard
import com.example.ui.components.PillIcon
import com.example.ui.components.formatDiaCortoEs
import com.example.ui.components.formatHoraEs
import com.example.ui.theme.LocalSaludColors
import com.example.ui.theme.SaludThemeTokens
import java.time.DayOfWeek
import java.time.LocalTime

@Composable
fun MedicinasScreen(
    medicamentos: List<Medicamento>,
    onGuardarMedicamento: (
        idExistente: String?,
        nombre: String,
        dosis: String,
        paraQue: String,
        horarios: List<LocalTime>,
        dias: Set<DayOfWeek>,
        color: PillColor,
        forma: PillShape,
        nota: String
    ) -> Unit,
    onEliminarMedicamento: (String) -> Unit,
    openAddFormInitially: Boolean = false,
    onAddFormConsumed: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var mostrarFormulario by remember { mutableStateOf(openAddFormInitially) }
    var medEnEdicion by remember { mutableStateOf<Medicamento?>(null) }
    var medAEliminar by remember { mutableStateOf<Medicamento?>(null) }

    if (openAddFormInitially) {
        onAddFormConsumed()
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "header") {
                Text(
                    text = "Mis medicinas",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            item(key = "aviso") {
                AvisoMedicoCard(texto = "Verifica estos horarios con tu médico o farmacia")
            }

            item(key = "btn_agregar") {
                Button(
                    onClick = {
                        medEnEdicion = null
                        mostrarFormulario = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = SaludThemeTokens.ButtonHeight)
                        .testTag("agregar_medicina_button"),
                    shape = RoundedCornerShape(20.dp),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "+ Agregar medicina",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            if (medicamentos.isEmpty()) {
                item(key = "empty") {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Lista vacía",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Usa el botón de arriba para anotar tu primera medicina.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(items = medicamentos, key = { it.id }) { med ->
                    MedicamentoCard(
                        medicamento = med,
                        onEditar = {
                            medEnEdicion = med
                            mostrarFormulario = true
                        },
                        onEliminar = { medAEliminar = med }
                    )
                }
            }
        }
    }

    if (mostrarFormulario) {
        MedicamentoFormDialog(
            inicial = medEnEdicion,
            onDismiss = { mostrarFormulario = false },
            onGuardar = { nombre, dosis, paraQue, horarios, dias, color, forma, nota ->
                onGuardarMedicamento(
                    medEnEdicion?.id,
                    nombre,
                    dosis,
                    paraQue,
                    horarios,
                    dias,
                    color,
                    forma,
                    nota
                )
                mostrarFormulario = false
            }
        )
    }

    medAEliminar?.let { med ->
        AlertDialog(
            onDismissRequest = { medAEliminar = null },
            shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = "¿Eliminar ${med.nombre}?",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Esta medicina ya no aparecerá en tu lista de hoy.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onEliminarMedicamento(med.id)
                        medAEliminar = null
                    },
                    modifier = Modifier.heightIn(min = 52.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LocalSaludColors.current.alert,
                        contentColor = LocalSaludColors.current.onAlert
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                ) {
                    Text("Eliminar", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { medAEliminar = null },
                    modifier = Modifier.heightIn(min = 52.dp)
                ) {
                    Text("Cancelar", style = MaterialTheme.typography.labelLarge)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MedicamentoCard(
    medicamento: Medicamento,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("medicamento_card_${medicamento.id}"),
        shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.outline),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(58.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        PillIcon(
                            color = medicamento.color,
                            forma = medicamento.forma,
                            size = 40.dp
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = medicamento.nombre,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = medicamento.dosis,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onEditar,
                    modifier = Modifier.testTag("editar_med_${medicamento.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Editar ${medicamento.nombre}",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }
                IconButton(
                    onClick = onEliminar,
                    modifier = Modifier.testTag("eliminar_med_${medicamento.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Eliminar ${medicamento.nombre}",
                        tint = LocalSaludColors.current.alert,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            // Horarios resumidos
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = medicamento.horarios.sorted().joinToString("  ·  ") { formatHoraEs(it) },
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Chips de días
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DayOfWeek.entries.forEach { dia ->
                    val activo = dia in medicamento.dias
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (activo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.dp,
                            if (activo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier.size(width = 36.dp, height = 36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = formatDiaCortoEs(dia),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (activo) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (medicamento.nota.isNotBlank()) {
                Text(
                    text = "Nota: ${medicamento.nota}",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 18.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MedicamentoFormDialog(
    inicial: Medicamento?,
    onDismiss: () -> Unit,
    onGuardar: (
        nombre: String,
        dosis: String,
        paraQue: String,
        horarios: List<LocalTime>,
        dias: Set<DayOfWeek>,
        color: PillColor,
        forma: PillShape,
        nota: String
    ) -> Unit
) {
    var nombre by remember { mutableStateOf(inicial?.nombre.orEmpty()) }
    var dosis by remember { mutableStateOf(inicial?.dosis.orEmpty()) }
    var paraQue by remember { mutableStateOf(inicial?.paraQue.orEmpty()) }
    var nota by remember { mutableStateOf(inicial?.nota.orEmpty()) }
    var colorSeleccionado by remember { mutableStateOf(inicial?.color ?: PillColor.BLANCO) }
    var formaSeleccionada by remember { mutableStateOf(inicial?.forma ?: PillShape.REDONDA) }
    val horarios = remember {
        mutableStateListOf<LocalTime>().apply {
            if (inicial != null && inicial.horarios.isNotEmpty()) {
                addAll(inicial.horarios.sorted())
            } else {
                add(LocalTime.of(8, 0))
            }
        }
    }
    var diasSeleccionados by remember {
        mutableStateOf(inicial?.dias ?: InMemorySaludData.todosLosDias)
    }
    var mostrarSelectorHora by remember { mutableStateOf(false) }
    var errorNombre by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = SaludThemeTokens.ScreenMargin, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (inicial == null) "Nueva medicina" else "Editar medicina",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar formulario",
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                // Vista previa de la pastilla
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        PillIcon(color = colorSeleccionado, forma = formaSeleccionada, size = 56.dp)
                        Column {
                            Text(
                                text = nombre.ifBlank { "Tu medicina" },
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${formaSeleccionada.etiqueta} · ${colorSeleccionado.etiqueta}",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 18.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = nombre,
                    onValueChange = {
                        nombre = it
                        if (it.isNotBlank()) errorNombre = false
                    },
                    label = { Text("Nombre de la medicina", style = MaterialTheme.typography.bodyMedium) },
                    placeholder = { Text("Ej. Losartán") },
                    isError = errorNombre,
                    supportingText = if (errorNombre) {
                        { Text("Escribe el nombre de la medicina") }
                    } else null,
                    textStyle = MaterialTheme.typography.bodyLarge,
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("form_med_nombre")
                )

                OutlinedTextField(
                    value = dosis,
                    onValueChange = { dosis = it },
                    label = { Text("Dosis", style = MaterialTheme.typography.bodyMedium) },
                    placeholder = { Text("Ej. 50 mg · 1 tableta") },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("form_med_dosis")
                )

                OutlinedTextField(
                    value = paraQue,
                    onValueChange = { paraQue = it },
                    label = { Text("Para qué (opcional)", style = MaterialTheme.typography.bodyMedium) },
                    placeholder = { Text("Ej. Presión arterial") },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Horarios
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Horarios",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        horarios.sorted().forEach { hora ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.primary)
                            ) {
                                Row(
                                    modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = formatHoraEs(hora),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (horarios.size > 1) {
                                        IconButton(onClick = { horarios.remove(hora) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "Quitar hora ${formatHoraEs(hora)}",
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.width(10.dp))
                                    }
                                }
                            }
                        }
                    }
                    OutlinedButton(
                        onClick = { mostrarSelectorHora = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = SaludThemeTokens.ButtonHeight),
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Agregar horario", style = MaterialTheme.typography.labelLarge)
                    }
                }

                // Días
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Días",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        TextButton(
                            onClick = { diasSeleccionados = InMemorySaludData.todosLosDias },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text("Todos los días", fontWeight = FontWeight.Bold)
                        }
                    }
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DayOfWeek.entries.forEach { dia ->
                            val activo = dia in diasSeleccionados
                            Surface(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable {
                                        diasSeleccionados = if (activo && diasSeleccionados.size > 1) {
                                            diasSeleccionados - dia
                                        } else {
                                            diasSeleccionados + dia
                                        }
                                    },
                                shape = RoundedCornerShape(14.dp),
                                color = if (activo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    SaludThemeTokens.BorderWidth,
                                    if (activo) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = formatDiaCortoEs(dia),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (activo) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // Color de pastilla (8 colores)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Color",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PillColor.entries.forEach { pillColor ->
                            val seleccionado = pillColor == colorSeleccionado
                            Surface(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { colorSeleccionado = pillColor },
                                shape = RoundedCornerShape(16.dp),
                                color = if (seleccionado) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    if (seleccionado) 2.5.dp else SaludThemeTokens.BorderWidth,
                                    if (seleccionado) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = pillColor.color,
                                        border = BorderStroke(1.5.dp, pillColor.borde),
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        if (seleccionado) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = if (pillColor == PillColor.BLANCO || pillColor == PillColor.AMARILLO) {
                                                        Color(0xFF1E2A35)
                                                    } else {
                                                        Color.White
                                                    },
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = pillColor.etiqueta,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 16.sp,
                                            fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // Forma de pastilla (5 formas)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Forma",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PillShape.entries.forEach { forma ->
                            val seleccionada = forma == formaSeleccionada
                            Surface(
                                modifier = Modifier
                                    .heightIn(min = 56.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { formaSeleccionada = forma },
                                shape = RoundedCornerShape(16.dp),
                                color = if (seleccionada) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    if (seleccionada) 2.5.dp else SaludThemeTokens.BorderWidth,
                                    if (seleccionada) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    PillIcon(color = colorSeleccionado, forma = forma, size = 34.dp)
                                    Text(
                                        text = forma.etiqueta,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 16.sp,
                                            fontWeight = if (seleccionada) FontWeight.Bold else FontWeight.Normal
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = nota,
                    onValueChange = { nota = it },
                    label = { Text("Nota personal (opcional)", style = MaterialTheme.typography.bodyMedium) },
                    placeholder = { Text("Ej. Con el desayuno") },
                    textStyle = MaterialTheme.typography.bodyLarge,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = {
                        if (nombre.isBlank()) {
                            errorNombre = true
                        } else {
                            onGuardar(
                                nombre,
                                dosis.ifBlank { "1 toma" },
                                paraQue,
                                horarios.toList(),
                                diasSeleccionados,
                                colorSeleccionado,
                                formaSeleccionada,
                                nota
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = SaludThemeTokens.PrimaryButtonHeight)
                        .testTag("form_med_guardar"),
                    shape = RoundedCornerShape(20.dp),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                ) {
                    Text("Guardar medicina", style = MaterialTheme.typography.labelLarge.copy(fontSize = 22.sp))
                }

                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = SaludThemeTokens.ButtonHeight),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.outline)
                ) {
                    Text("Cancelar", style = MaterialTheme.typography.labelLarge)
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    if (mostrarSelectorHora) {
        SelectorHoraSimpleDialog(
            onDismiss = { mostrarSelectorHora = false },
            onSeleccionar = { nuevaHora ->
                if (nuevaHora !in horarios) horarios.add(nuevaHora)
                mostrarSelectorHora = false
            }
        )
    }
}

@Composable
private fun SelectorHoraSimpleDialog(
    onDismiss: () -> Unit,
    onSeleccionar: (LocalTime) -> Unit
) {
    var hora by remember { mutableIntStateOf(12) }
    var minuto by remember { mutableIntStateOf(0) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Elegir horario", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = formatHoraEs(LocalTime.of(hora, minuto)),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Hora", style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                onClick = { hora = if (hora == 0) 23 else hora - 1 },
                                modifier = Modifier
                                    .size(48.dp)
                                    .semantics { contentDescription = "Restar una hora" },
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = null)
                            }
                            Text(
                                text = hora.toString().padStart(2, '0'),
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            OutlinedButton(
                                onClick = { hora = (hora + 1) % 24 },
                                modifier = Modifier
                                    .size(48.dp)
                                    .semantics { contentDescription = "Sumar una hora" },
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                            }
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Minutos", style = MaterialTheme.typography.labelMedium)
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                onClick = { minuto = if (minuto < 15) 45 else minuto - 15 },
                                modifier = Modifier
                                    .size(48.dp)
                                    .semantics { contentDescription = "Restar 15 minutos" },
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = null)
                            }
                            Text(
                                text = minuto.toString().padStart(2, '0'),
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            )
                            OutlinedButton(
                                onClick = { minuto = (minuto + 15) % 60 },
                                modifier = Modifier
                                    .size(48.dp)
                                    .semantics { contentDescription = "Sumar 15 minutos" },
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSeleccionar(LocalTime.of(hora, minuto)) },
                modifier = Modifier.heightIn(min = 52.dp),
                shape = RoundedCornerShape(16.dp),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
            ) {
                Text("Agregar", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 52.dp)
            ) {
                Text("Cancelar", style = MaterialTheme.typography.labelLarge)
            }
        }
    )
}

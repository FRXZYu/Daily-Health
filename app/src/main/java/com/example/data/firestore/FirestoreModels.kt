package com.example.data.firestore

import androidx.annotation.Keep
import com.example.data.model.BrazoMedicion
import com.example.data.model.EstadoToma
import com.example.data.model.Medicamento
import com.example.data.model.PillColor
import com.example.data.model.PillShape
import com.example.data.model.RegistroPresion
import com.example.data.model.TamanoLetra
import com.example.data.model.Toma
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Keep
@IgnoreExtraProperties
data class UserProfileDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val nombreUsuario: String = "Papá",
    val modoOscuro: Boolean = false,
    val tamanoLetra: String = TamanoLetra.NORMAL.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MedicamentoDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val nombre: String = "",
    val dosis: String = "",
    val paraQue: String = "",
    val horarios: List<String> = emptyList(),
    val dias: List<String> = emptyList(),
    val color: String = PillColor.BLANCO.name,
    val forma: String = PillShape.REDONDA.name,
    val nota: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TomaDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val medicamentoId: String = "",
    val fecha: String = "",
    val hora: String = "",
    val estado: String = EstadoToma.PENDIENTE.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RegistroPresionDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sistolica: Long = 120L,
    val diastolica: Long = 80L,
    val pulso: Long = 70L,
    val fechaHoraIso: String = "",
    val brazo: String = BrazoMedicion.IZQUIERDO.name,
    val nota: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

private val horaFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

fun LocalTime.toFirestoreHora(): String = this.format(horaFmt)

fun String.parseLocalTimeSafe(): LocalTime = runCatching {
    LocalTime.parse(this, horaFmt)
}.getOrDefault(LocalTime.of(8, 0))

fun MedicamentoDoc.toDomain(): Medicamento {
    val parsedHorarios = horarios.map { it.parseLocalTimeSafe() }.distinct().sorted()
        .ifEmpty { listOf(LocalTime.of(8, 0)) }
    val parsedDias = dias.mapNotNull { raw ->
        DayOfWeek.entries.firstOrNull { it.name == raw }
    }.toSet().ifEmpty { DayOfWeek.entries.toSet() }
    val parsedColor = PillColor.entries.firstOrNull { it.name == color } ?: PillColor.BLANCO
    val parsedForma = PillShape.entries.firstOrNull { it.name == forma } ?: PillShape.REDONDA
    return Medicamento(
        id = id,
        nombre = nombre,
        dosis = dosis,
        paraQue = paraQue,
        horarios = parsedHorarios,
        dias = parsedDias,
        color = parsedColor,
        forma = parsedForma,
        nota = nota
    )
}

fun TomaDoc.toDomain(): Toma {
    val parsedEstado = EstadoToma.entries.firstOrNull { it.name == estado } ?: EstadoToma.PENDIENTE
    return Toma(
        id = id,
        medicamentoId = medicamentoId,
        hora = hora.parseLocalTimeSafe(),
        estado = parsedEstado
    )
}

fun RegistroPresionDoc.toDomain(): RegistroPresion {
    val parsedFecha = runCatching {
        LocalDateTime.parse(fechaHoraIso)
    }.getOrDefault(LocalDateTime.now())
    val parsedBrazo = BrazoMedicion.entries.firstOrNull { it.name == brazo } ?: BrazoMedicion.IZQUIERDO
    return RegistroPresion(
        id = id,
        sistolica = sistolica.toInt(),
        diastolica = diastolica.toInt(),
        pulso = pulso.toInt(),
        fechaHora = parsedFecha,
        brazo = parsedBrazo,
        nota = nota
    )
}

fun parseTamanoLetraSafe(raw: String): TamanoLetra =
    TamanoLetra.entries.firstOrNull { it.name == raw } ?: TamanoLetra.NORMAL

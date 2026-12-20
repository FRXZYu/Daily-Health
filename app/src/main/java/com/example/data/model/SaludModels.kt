package com.example.data.model

import androidx.compose.ui.graphics.Color
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.LocalTime

enum class PillColor(
    val etiqueta: String,
    val color: Color,
    val borde: Color,
    val secondaryColor: Color = Color(0xFFFFF8F0)
) {
    BLANCO("Blanco", Color(0xFFFFFFFF), Color(0xFFB5A89A), Color(0xFFDDEAF6)),
    AMARILLO("Amarillo", Color(0xFFF6C945), Color(0xFFC29518), Color(0xFFFFF8E1)),
    NARANJA("Naranja", Color(0xFFF2913A), Color(0xFFBC6316), Color(0xFFFFEBD6)),
    ROSA("Rosa", Color(0xFFF29CB8), Color(0xFFC26483), Color(0xFFFFE6EE)),
    ROJO("Rojo", Color(0xFFD64545), Color(0xFF9C2424), Color(0xFFFBE0E0)),
    AZUL("Azul", Color(0xFF3E84C6), Color(0xFF1F4E79), Color(0xFFDDEAF6)),
    VERDE("Verde", Color(0xFF3A946C), Color(0xFF1E5C40), Color(0xFFDFF2E9)),
    CAFE("Café", Color(0xFF9A6A46), Color(0xFF6B4427), Color(0xFFF0E2D5))
}

enum class PillShape(val etiqueta: String) {
    REDONDA("Redonda"),
    OVALADA("Ovalada"),
    CAPSULA_BICOLOR("Cápsula bicolor"),
    CUADRADA("Cuadrada"),
    GOTA("Gota")
}

enum class EstadoToma(val etiqueta: String) {
    PENDIENTE("Pendiente"),
    TOMADA("Tomada"),
    OMITIDA("Omitida")
}

enum class MomentoDia(val titulo: String) {
    MANANA("Mañana"),
    TARDE("Tarde"),
    NOCHE("Noche");

    companion object {
        fun desdeHora(hora: LocalTime): MomentoDia = when {
            hora.hour in 5..11 -> MANANA
            hora.hour in 12..18 -> TARDE
            else -> NOCHE
        }
    }
}

enum class BrazoMedicion(val etiqueta: String) {
    IZQUIERDO("Brazo izquierdo"),
    DERECHO("Brazo derecho")
}

enum class TamanoLetra(val etiqueta: String, val multiplicador: Float) {
    NORMAL("Normal", 1.0f),
    GRANDE("Grande", 1.15f),
    MUY_GRANDE("Muy grande", 1.3f)
}

data class Medicamento(
    val id: String,
    val nombre: String,
    val dosis: String,
    val paraQue: String,
    val horarios: List<LocalTime>,
    val dias: Set<DayOfWeek>,
    val color: PillColor,
    val forma: PillShape,
    val nota: String = ""
)

data class Toma(
    val id: String,
    val medicamentoId: String,
    val hora: LocalTime,
    val estado: EstadoToma = EstadoToma.PENDIENTE
)

data class RegistroPresion(
    val id: String,
    val sistolica: Int,
    val diastolica: Int,
    val pulso: Int,
    val fechaHora: LocalDateTime,
    val brazo: BrazoMedicion = BrazoMedicion.IZQUIERDO,
    val nota: String = ""
)

enum class ClasificacionAHA(
    val etiqueta: String,
    val detalle: String
) {
    NORMAL("Normal", "Menor a 120 / 80 mmHg"),
    ELEVADA("Elevada", "120–129 y menor a 80 mmHg"),
    ETAPA_1("Etapa 1", "130–139 o 80–89 mmHg"),
    ETAPA_2("Etapa 2", "140 o más, o 90 o más mmHg"),
    CRISIS("Crisis", "Mayor a 180 o mayor a 120 mmHg");

    companion object {
        fun clasificar(sistolica: Int, diastolica: Int): ClasificacionAHA = when {
            sistolica > 180 || diastolica > 120 -> CRISIS
            sistolica >= 140 || diastolica >= 90 -> ETAPA_2
            sistolica in 130..139 || diastolica in 80..89 -> ETAPA_1
            sistolica in 120..129 && diastolica < 80 -> ELEVADA
            else -> NORMAL
        }
    }
}

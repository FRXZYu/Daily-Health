package com.example.data

import com.example.data.model.BrazoMedicion
import com.example.data.model.EstadoToma
import com.example.data.model.Medicamento
import com.example.data.model.PillColor
import com.example.data.model.PillShape
import com.example.data.model.RegistroPresion
import com.example.data.model.Toma
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * Fuente de datos en memoria para prototipo inicial.
 * Preparada para reemplazarse fácilmente por una implementación con Room.
 */
object InMemorySaludData {
    val todosLosDias: Set<DayOfWeek> = DayOfWeek.entries.toSet()

    fun medicamentosIniciales(): List<Medicamento> = listOf(
        Medicamento(
            id = "med-1",
            nombre = "Losartán",
            dosis = "50 mg · 1 tableta",
            paraQue = "Presión arterial",
            horarios = listOf(LocalTime.of(8, 0), LocalTime.of(20, 0)),
            dias = todosLosDias,
            color = PillColor.BLANCO,
            forma = PillShape.OVALADA,
            nota = "Con un vaso de agua"
        ),
        Medicamento(
            id = "med-2",
            nombre = "Amlodipino",
            dosis = "5 mg · 1 tableta",
            paraQue = "Presión arterial",
            horarios = listOf(LocalTime.of(14, 0)),
            dias = todosLosDias,
            color = PillColor.AMARILLO,
            forma = PillShape.REDONDA,
            nota = "Después de comer"
        ),
        Medicamento(
            id = "med-3",
            nombre = "Atorvastatina",
            dosis = "20 mg · 1 cápsula",
            paraQue = "Cuidado diario",
            horarios = listOf(LocalTime.of(21, 0)),
            dias = setOf(
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY,
                DayOfWeek.SATURDAY
            ),
            color = PillColor.AZUL,
            forma = PillShape.CAPSULA_BICOLOR,
            nota = "Antes de dormir"
        )
    )

    fun tomasIniciales(medicamentos: List<Medicamento>): List<Toma> {
        val tomas = mutableListOf<Toma>()
        var idx = 1
        medicamentos.forEach { med ->
            med.horarios.sorted().forEach { hora ->
                val estadoInicial = when {
                    med.id == "med-1" && hora.hour == 8 -> EstadoToma.TOMADA
                    else -> EstadoToma.PENDIENTE
                }
                tomas.add(
                    Toma(
                        id = "toma-${med.id}-${hora.hour}-${hora.minute}-${idx++}",
                        medicamentoId = med.id,
                        hora = hora,
                        estado = estadoInicial
                    )
                )
            }
        }
        return tomas.sortedBy { it.hora }
    }

    fun registrosPresionIniciales(): List<RegistroPresion> {
        val hoy = LocalDate.now()
        return listOf(
            RegistroPresion(
                id = "pres-7",
                sistolica = 122,
                diastolica = 78,
                pulso = 69,
                fechaHora = LocalDateTime.of(hoy.minusDays(0), LocalTime.of(8, 25)),
                brazo = BrazoMedicion.IZQUIERDO,
                nota = "En reposo, antes del desayuno"
            ),
            RegistroPresion(
                id = "pres-6",
                sistolica = 128,
                diastolica = 81,
                pulso = 72,
                fechaHora = LocalDateTime.of(hoy.minusDays(1), LocalTime.of(9, 10)),
                brazo = BrazoMedicion.IZQUIERDO,
                nota = "Tranquilo en casa"
            ),
            RegistroPresion(
                id = "pres-5",
                sistolica = 119,
                diastolica = 76,
                pulso = 68,
                fechaHora = LocalDateTime.of(hoy.minusDays(2), LocalTime.of(8, 40)),
                brazo = BrazoMedicion.IZQUIERDO
            ),
            RegistroPresion(
                id = "pres-4",
                sistolica = 132,
                diastolica = 83,
                pulso = 75,
                fechaHora = LocalDateTime.of(hoy.minusDays(3), LocalTime.of(19, 15)),
                brazo = BrazoMedicion.DERECHO,
                nota = "Después de caminar"
            ),
            RegistroPresion(
                id = "pres-3",
                sistolica = 125,
                diastolica = 79,
                pulso = 71,
                fechaHora = LocalDateTime.of(hoy.minusDays(4), LocalTime.of(8, 30)),
                brazo = BrazoMedicion.IZQUIERDO
            ),
            RegistroPresion(
                id = "pres-2",
                sistolica = 127,
                diastolica = 80,
                pulso = 70,
                fechaHora = LocalDateTime.of(hoy.minusDays(5), LocalTime.of(9, 0)),
                brazo = BrazoMedicion.IZQUIERDO
            ),
            RegistroPresion(
                id = "pres-1",
                sistolica = 135,
                diastolica = 85,
                pulso = 76,
                fechaHora = LocalDateTime.of(hoy.minusDays(6), LocalTime.of(8, 45)),
                brazo = BrazoMedicion.IZQUIERDO,
                nota = "Inicio de semana"
            )
        )
    }
}

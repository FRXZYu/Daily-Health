package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.firestore.MedicamentoDoc
import com.example.data.firestore.RegistroPresionDoc
import com.example.data.firestore.SaludFirestoreRepository
import com.example.data.firestore.TomaDoc
import com.example.data.firestore.UserProfileDoc
import com.example.data.firestore.parseTamanoLetraSafe
import com.example.data.firestore.toDomain
import com.example.data.firestore.toFirestoreHora
import com.example.data.model.BrazoMedicion
import com.example.data.model.EstadoToma
import com.example.data.model.Medicamento
import com.example.data.model.PillColor
import com.example.data.model.PillShape
import com.example.data.model.RegistroPresion
import com.example.data.model.TamanoLetra
import com.example.data.model.Toma
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

data class TomaConMedicamento(
    val toma: Toma,
    val medicamento: Medicamento
)

data class SaludUiState(
    val nombreUsuario: String = "Papá",
    val modoOscuro: Boolean = false,
    val tamanoLetra: TamanoLetra = TamanoLetra.NORMAL,
    val medicamentos: List<Medicamento> = emptyList(),
    val tomasHoy: List<Toma> = emptyList(),
    val registrosPresion: List<RegistroPresion> = emptyList(),
    val ultimoRegistroGuardado: RegistroPresion? = null,
    val fechaActual: LocalDate = LocalDate.now(),
    val horaActual: LocalTime = LocalTime.now(),
    val avisoPospuestoMinutos: Int? = null,
    val cargando: Boolean = false,
    val mensajeError: String? = null
) {
    val tomasDetalladas: List<TomaConMedicamento>
        get() {
            val mapMeds = medicamentos.associateBy { it.id }
            return tomasHoy
                .mapNotNull { toma ->
                    val med = mapMeds[toma.medicamentoId] ?: return@mapNotNull null
                    TomaConMedicamento(toma = toma, medicamento = med)
                }
                .sortedWith(compareBy({ it.toma.hora }, { it.medicamento.nombre }))
        }

    val totalTomasHoy: Int get() = tomasDetalladas.size
    val tomasTomadasHoy: Int get() = tomasDetalladas.count { it.toma.estado == EstadoToma.TOMADA }
    val tomasPendientesHoy: Int get() = tomasDetalladas.count { it.toma.estado == EstadoToma.PENDIENTE }

    val proximaToma: TomaConMedicamento?
        get() {
            val pendientes = tomasDetalladas.filter { it.toma.estado == EstadoToma.PENDIENTE }
            if (pendientes.isEmpty()) return null
            return pendientes.firstOrNull { !it.toma.hora.isBefore(horaActual) } ?: pendientes.first()
        }
}

class SaludViewModel(
    private val repository: SaludFirestoreRepository,
    private val currentUserId: String,
    private val nombreInicial: String = "Papá"
) : ViewModel() {

    private val fechaHoyIso = LocalDate.now().toString()
    private var medsDocsCache: List<MedicamentoDoc> = emptyList()
    private var tomasDocsCache: List<TomaDoc> = emptyList()

    private val _uiState = MutableStateFlow(
        SaludUiState(
            nombreUsuario = nombreInicial.trim().ifEmpty { "Papá" },
            cargando = true
        )
    )
    val uiState: StateFlow<SaludUiState> = _uiState.asStateFlow()

    init {
        inicializarYSuscribir()
    }

    private fun inicializarYSuscribir() {
        viewModelScope.launch {
            val seedResult = repository.asegurarPerfilYSemillaSiEsNuevo(
                userId = currentUserId,
                nombreInicial = nombreInicial
            )
            seedResult.onFailure { error ->
                mostrarError("No pudimos preparar tu respaldo en la nube: ${error.localizedMessage ?: "revisa tu conexión."}")
            }
            _uiState.update { it.copy(cargando = false) }
        }

        repository.observeProfile(currentUserId)
            .catch { error -> manejarErrorStream("perfil", error) }
            .onEach { doc: UserProfileDoc? ->
                if (doc != null) {
                    _uiState.update {
                        it.copy(
                            nombreUsuario = doc.nombreUsuario.ifBlank { "Papá" },
                            modoOscuro = doc.modoOscuro,
                            tamanoLetra = parseTamanoLetraSafe(doc.tamanoLetra),
                            cargando = false
                        )
                    }
                }
            }
            .launchIn(viewModelScope)

        repository.observeMedicamentos(currentUserId)
            .catch { error -> manejarErrorStream("medicamentos", error) }
            .onEach { docs ->
                medsDocsCache = docs
                recomputarAgendaHoy()
            }
            .launchIn(viewModelScope)

        repository.observeTomasPorFecha(currentUserId, fechaHoyIso)
            .catch { error -> manejarErrorStream("tomas", error) }
            .onEach { docs ->
                tomasDocsCache = docs
                recomputarAgendaHoy()
            }
            .launchIn(viewModelScope)

        repository.observeRegistrosPresion(currentUserId)
            .catch { error -> manejarErrorStream("registros_presion", error) }
            .onEach { docs: List<RegistroPresionDoc> ->
                _uiState.update {
                    it.copy(
                        registrosPresion = docs.map { d -> d.toDomain() },
                        cargando = false
                    )
                }
            }
            .launchIn(viewModelScope)
    }

    private fun manejarErrorStream(seccion: String, error: Throwable) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val rootError = firestoreError ?: error
        Log.w(TAG, "Error observando $seccion", rootError)
        mostrarError("Sin conexión con tus datos ($seccion). Revisa internet e intenta de nuevo.")
    }

    private fun recomputarAgendaHoy() {
        val meds = medsDocsCache.map { it.toDomain() }
        val tomasGuardadasPorClave = tomasDocsCache
            .map { it.toDomain() }
            .associateBy { "${it.medicamentoId}_${it.hora.toFirestoreHora()}" }

        val tomasHoy = mutableListOf<Toma>()
        meds.forEach { med ->
            med.horarios.sorted().forEach { hora ->
                val horaIso = hora.toFirestoreHora()
                val clave = "${med.id}_$horaIso"
                val guardada = tomasGuardadasPorClave[clave]
                val docId = SaludFirestoreRepository.buildTomaDocId(fechaHoyIso, med.id, horaIso)
                tomasHoy.add(
                    guardada ?: Toma(
                        id = docId,
                        medicamentoId = med.id,
                        hora = hora,
                        estado = EstadoToma.PENDIENTE
                    )
                )
            }
        }

        _uiState.update {
            it.copy(
                medicamentos = meds,
                tomasHoy = tomasHoy.sortedBy { t -> t.hora },
                cargando = false
            )
        }
    }

    fun limpiarError() {
        _uiState.update { it.copy(mensajeError = null) }
    }

    private fun mostrarError(mensaje: String) {
        _uiState.update { it.copy(mensajeError = mensaje, cargando = false) }
    }

    fun actualizarNombreUsuario(nuevoNombre: String) {
        val limpio = nuevoNombre.trim().ifEmpty { "Papá" }.take(50)
        _uiState.update { it.copy(nombreUsuario = limpio) }
        val state = _uiState.value
        viewModelScope.launch {
            repository.actualizarPerfil(
                userId = currentUserId,
                nombreUsuario = limpio,
                modoOscuro = state.modoOscuro,
                tamanoLetra = state.tamanoLetra
            ).onFailure { mostrarError("No se pudo guardar tu nombre en la nube.") }
        }
    }

    fun cambiarModoOscuro(activo: Boolean) {
        _uiState.update { it.copy(modoOscuro = activo) }
        val state = _uiState.value
        viewModelScope.launch {
            repository.actualizarPerfil(
                userId = currentUserId,
                nombreUsuario = state.nombreUsuario,
                modoOscuro = activo,
                tamanoLetra = state.tamanoLetra
            ).onFailure { mostrarError("No se pudo guardar el modo oscuro.") }
        }
    }

    fun cambiarTamanoLetra(tamano: TamanoLetra) {
        _uiState.update { it.copy(tamanoLetra = tamano) }
        val state = _uiState.value
        viewModelScope.launch {
            repository.actualizarPerfil(
                userId = currentUserId,
                nombreUsuario = state.nombreUsuario,
                modoOscuro = state.modoOscuro,
                tamanoLetra = tamano
            ).onFailure { mostrarError("No se pudo guardar el tamaño de letra.") }
        }
    }

    fun refrescarHoraActual() {
        _uiState.update {
            it.copy(
                fechaActual = LocalDate.now(),
                horaActual = LocalTime.now()
            )
        }
    }

    fun cambiarEstadoToma(tomaId: String, nuevoEstado: EstadoToma) {
        val target = _uiState.value.tomasHoy.firstOrNull { it.id == tomaId } ?: return
        _uiState.update { state ->
            state.copy(
                tomasHoy = state.tomasHoy.map { toma ->
                    if (toma.id == tomaId) toma.copy(estado = nuevoEstado) else toma
                }
            )
        }
        viewModelScope.launch {
            repository.guardarEstadoToma(
                userId = currentUserId,
                medicamentoId = target.medicamentoId,
                fechaIso = fechaHoyIso,
                hora = target.hora,
                estado = nuevoEstado
            ).onFailure { mostrarError("No se pudo actualizar esta toma en la nube.") }
        }
    }

    fun marcarTomaComoTomada(tomaId: String) {
        cambiarEstadoToma(tomaId, EstadoToma.TOMADA)
    }

    fun marcarTodasAlarmaTomadas(tomaIds: List<String>) {
        val targets = _uiState.value.tomasHoy.filter { it.id in tomaIds.toSet() }
        if (targets.isEmpty()) return
        val idsSet = tomaIds.toSet()
        _uiState.update { state ->
            state.copy(
                tomasHoy = state.tomasHoy.map { toma ->
                    if (toma.id in idsSet) toma.copy(estado = EstadoToma.TOMADA) else toma
                },
                avisoPospuestoMinutos = null
            )
        }
        viewModelScope.launch {
            targets.forEach { target ->
                repository.guardarEstadoToma(
                    userId = currentUserId,
                    medicamentoId = target.medicamentoId,
                    fechaIso = fechaHoyIso,
                    hora = target.hora,
                    estado = EstadoToma.TOMADA
                ).onFailure { mostrarError("Algunas tomas no pudieron sincronizarse.") }
            }
        }
    }

    fun posponerAlarmaDiezMinutos() {
        _uiState.update { it.copy(avisoPospuestoMinutos = 10) }
    }

    fun limpiarAvisoPospuesto() {
        _uiState.update { it.copy(avisoPospuestoMinutos = null) }
    }

    fun guardarMedicamento(
        idExistente: String?,
        nombre: String,
        dosis: String,
        paraQue: String,
        horarios: List<LocalTime>,
        dias: Set<DayOfWeek>,
        color: PillColor,
        forma: PillShape,
        nota: String
    ) {
        viewModelScope.launch {
            repository.guardarMedicamento(
                userId = currentUserId,
                idExistente = idExistente,
                nombre = nombre,
                dosis = dosis,
                paraQue = paraQue,
                horarios = horarios,
                dias = dias,
                color = color,
                forma = forma,
                nota = nota
            ).onFailure {
                mostrarError("No se pudo guardar la medicina. Revisa tu conexión.")
            }
        }
    }

    fun eliminarMedicamento(medicamentoId: String) {
        viewModelScope.launch {
            repository.eliminarMedicamento(currentUserId, medicamentoId)
                .onFailure { mostrarError("No se pudo eliminar la medicina.") }
        }
    }

    fun guardarRegistroPresion(
        sistolica: Int,
        diastolica: Int,
        pulso: Int,
        brazo: BrazoMedicion,
        nota: String
    ) {
        val ahora = LocalDateTime.now()
        viewModelScope.launch {
            val result = repository.guardarRegistroPresion(
                userId = currentUserId,
                sistolica = sistolica,
                diastolica = diastolica,
                pulso = pulso,
                fechaHora = ahora,
                brazo = brazo,
                nota = nota
            )
            result.onSuccess { docId ->
                val registro = RegistroPresion(
                    id = docId,
                    sistolica = sistolica,
                    diastolica = diastolica,
                    pulso = pulso,
                    fechaHora = ahora,
                    brazo = brazo,
                    nota = nota.trim()
                )
                _uiState.update { it.copy(ultimoRegistroGuardado = registro) }
            }.onFailure {
                mostrarError("No se pudo guardar la lectura de presión.")
            }
        }
    }

    fun limpiarUltimoRegistro() {
        _uiState.update { it.copy(ultimoRegistroGuardado = null) }
    }

    private companion object {
        const val TAG = "SaludViewModel"
    }
}

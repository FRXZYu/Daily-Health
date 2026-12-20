package com.example.data.firestore

import android.content.Context
import com.example.R
import com.example.data.InMemorySaludData
import com.example.data.model.BrazoMedicion
import com.example.data.model.EstadoToma
import com.example.data.model.PillColor
import com.example.data.model.PillShape
import com.example.data.model.TamanoLetra
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.UUID

class SaludFirestoreRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "Debes iniciar sesión con Google para guardar tus datos." }
        return uid
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeProfile(userId: String): Flow<UserProfileDoc?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "La sesión cambió; evitando lectura cruzada." }
        val docRef = userDoc(uid)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfileDoc::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    fun observeMedicamentos(userId: String): Flow<List<MedicamentoDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "La sesión cambió; evitando lectura cruzada." }
        val path = "users/$uid/medicamentos"
        emitAll(
            userDoc(uid).collection("medicamentos")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        MedicamentoDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.nombre.lowercase() }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeTomasPorFecha(userId: String, fechaIso: String): Flow<List<TomaDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "La sesión cambió; evitando lectura cruzada." }
        val path = "users/$uid/tomas"
        emitAll(
            userDoc(uid).collection("tomas")
                .whereEqualTo("fecha", fechaIso)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TomaDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeRegistrosPresion(userId: String): Flow<List<RegistroPresionDoc>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "La sesión cambió; evitando lectura cruzada." }
        val path = "users/$uid/registros_presion"
        emitAll(
            userDoc(uid).collection("registros_presion")
                .orderBy("fechaHoraIso", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        RegistroPresionDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun asegurarPerfilYSemillaSiEsNuevo(
        userId: String,
        nombreInicial: String
    ): Result<Unit> {
        var docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "La sesión cambió; cancelando inicialización." }
            val profileRef = userDoc(uid)
            docPath = profileRef.path
            val snapshot = profileRef.get().await()
            if (!snapshot.exists()) {
                val safeName = nombreInicial.trim().ifEmpty { "Papá" }.take(50)
                profileRef.set(
                    mapOf(
                        "userId" to uid,
                        "nombreUsuario" to safeName,
                        "modoOscuro" to false,
                        "tamanoLetra" to TamanoLetra.NORMAL.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()

                // Cargar datos iniciales de ejemplo una sola vez para la nueva cuenta
                val batch = db.batch()
                val hoyIso = LocalDate.now().toString()
                val meds = InMemorySaludData.medicamentosIniciales()
                meds.forEach { med ->
                    val medRef = profileRef.collection("medicamentos").document(med.id)
                    batch.set(
                        medRef,
                        mapOf(
                            "userId" to uid,
                            "nombre" to med.nombre.take(100),
                            "dosis" to med.dosis.take(100),
                            "paraQue" to med.paraQue.take(120),
                            "horarios" to med.horarios.sorted().map { it.toFirestoreHora() },
                            "dias" to DayOfWeek.entries.filter { it in med.dias }.map { it.name },
                            "color" to med.color.name,
                            "forma" to med.forma.name,
                            "nota" to med.nota.take(250),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                // Primera toma de ejemplo marcada como tomada
                val primeraHora = "08:00"
                val tomaId = buildTomaDocId(hoyIso, "med-1", primeraHora)
                batch.set(
                    profileRef.collection("tomas").document(tomaId),
                    mapOf(
                        "userId" to uid,
                        "medicamentoId" to "med-1",
                        "fecha" to hoyIso,
                        "hora" to primeraHora,
                        "estado" to EstadoToma.TOMADA.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                // Historial de ejemplo de 7 días de presión arterial
                InMemorySaludData.registrosPresionIniciales().forEach { reg ->
                    val regRef = profileRef.collection("registros_presion").document(reg.id)
                    batch.set(
                        regRef,
                        mapOf(
                            "userId" to uid,
                            "sistolica" to reg.sistolica,
                            "diastolica" to reg.diastolica,
                            "pulso" to reg.pulso,
                            "fechaHoraIso" to reg.fechaHora.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                            "brazo" to reg.brazo.name,
                            "nota" to reg.nota.take(250),
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun actualizarPerfil(
        userId: String,
        nombreUsuario: String,
        modoOscuro: Boolean,
        tamanoLetra: TamanoLetra
    ): Result<Unit> {
        var docPath = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "La sesión cambió; evitando escritura cruzada." }
            val safeName = nombreUsuario.trim().ifEmpty { "Papá" }.take(50)
            val docRef = userDoc(uid)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "nombreUsuario" to safeName,
                    "modoOscuro" to modoOscuro,
                    "tamanoLetra" to tamanoLetra.name,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun guardarMedicamento(
        userId: String,
        idExistente: String?,
        nombre: String,
        dosis: String,
        paraQue: String,
        horarios: List<LocalTime>,
        dias: Set<DayOfWeek>,
        color: PillColor,
        forma: PillShape,
        nota: String
    ): Result<Unit> {
        val cleanId = idExistente?.takeIf { it.isNotBlank() } ?: "med-${UUID.randomUUID()}"
        var docPath = "users/$userId/medicamentos/$cleanId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "La sesión cambió; evitando escritura cruzada." }
            val cleanNombre = nombre.trim().take(100)
            require(cleanNombre.isNotEmpty()) { "Escribe el nombre de la medicina." }
            val cleanDosis = dosis.trim().ifEmpty { "1 toma" }.take(100)
            val cleanParaQue = paraQue.trim().take(120)
            val cleanNota = nota.trim().take(250)
            val cleanHorarios = horarios.distinct().sorted().take(12)
                .ifEmpty { listOf(LocalTime.of(8, 0)) }
                .map { it.toFirestoreHora() }
            val cleanDias = DayOfWeek.entries.filter { it in dias }
                .ifEmpty { DayOfWeek.entries }
                .map { it.name }

            val docRef = userDoc(uid).collection("medicamentos").document(cleanId)
            docPath = docRef.path

            if (idExistente == null) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "nombre" to cleanNombre,
                        "dosis" to cleanDosis,
                        "paraQue" to cleanParaQue,
                        "horarios" to cleanHorarios,
                        "dias" to cleanDias,
                        "color" to color.name,
                        "forma" to forma.name,
                        "nota" to cleanNota,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "nombre" to cleanNombre,
                        "dosis" to cleanDosis,
                        "paraQue" to cleanParaQue,
                        "horarios" to cleanHorarios,
                        "dias" to cleanDias,
                        "color" to color.name,
                        "forma" to forma.name,
                        "nota" to cleanNota,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(
                e,
                if (idExistente == null) OperationType.CREATE else OperationType.UPDATE,
                docPath
            )
            Result.failure(e)
        }
    }

    suspend fun eliminarMedicamento(userId: String, medicamentoId: String): Result<Unit> {
        var docPath = "users/$userId/medicamentos/$medicamentoId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "La sesión cambió; evitando eliminación cruzada." }
            require(medicamentoId.isNotBlank()) { "ID de medicina inválido." }
            val docRef = userDoc(uid).collection("medicamentos").document(medicamentoId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun guardarEstadoToma(
        userId: String,
        medicamentoId: String,
        fechaIso: String,
        hora: LocalTime,
        estado: EstadoToma
    ): Result<Unit> {
        val horaIso = hora.toFirestoreHora()
        val docId = buildTomaDocId(fechaIso, medicamentoId, horaIso)
        var docPath = "users/$userId/tomas/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "La sesión cambió; evitando escritura cruzada." }
            val docRef = userDoc(uid).collection("tomas").document(docId)
            docPath = docRef.path
            val exists = docRef.get().await().exists()
            if (exists) {
                docRef.update(
                    mapOf(
                        "estado" to estado.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "medicamentoId" to medicamentoId,
                        "fecha" to fechaIso,
                        "hora" to horaIso,
                        "estado" to estado.name,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun guardarRegistroPresion(
        userId: String,
        sistolica: Int,
        diastolica: Int,
        pulso: Int,
        fechaHora: LocalDateTime,
        brazo: BrazoMedicion,
        nota: String
    ): Result<String> {
        val docId = "pres-${UUID.randomUUID()}"
        var docPath = "users/$userId/registros_presion/$docId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "La sesión cambió; evitando escritura cruzada." }
            require(sistolica in 40..300) { "La presión sistólica debe estar entre 40 y 300." }
            require(diastolica in 20..220) { "La presión diastólica debe estar entre 20 y 220." }
            require(pulso in 25..250) { "El pulso debe estar entre 25 y 250." }
            val cleanNota = nota.trim().take(250)
            val docRef = userDoc(uid).collection("registros_presion").document(docId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "sistolica" to sistolica,
                    "diastolica" to diastolica,
                    "pulso" to pulso,
                    "fechaHoraIso" to fechaHora.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                    "brazo" to brazo.name,
                    "nota" to cleanNota,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        fun buildTomaDocId(fechaIso: String, medicamentoId: String, horaIso: String): String {
            val safeMed = medicamentoId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_")
            val safeHora = horaIso.replace(":", "")
            return "${fechaIso}_${safeMed}_${safeHora}".take(128)
        }
    }
}

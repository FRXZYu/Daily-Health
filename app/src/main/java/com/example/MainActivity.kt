package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.firestore.SaludFirestoreRepository
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOut
import com.example.ui.components.SaludBottomBar
import com.example.ui.components.SaludTab
import com.example.ui.screens.AlarmaScreen
import com.example.ui.screens.ConsejosScreen
import com.example.ui.screens.HoyScreen
import com.example.ui.screens.MasScreen
import com.example.ui.screens.MedicinasScreen
import com.example.ui.screens.PresionScreen
import com.example.ui.screens.ProgresoScreen
import com.example.ui.theme.LocalSaludColors
import com.example.ui.theme.MiSaludDiariaTheme
import com.example.ui.theme.SaludThemeTokens
import com.example.viewmodel.SaludViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

object SaludRoutes {
    const val HOY = "hoy"
    const val MEDICINAS = "medicinas"
    const val PRESION = "presion"
    const val MAS = "mas"
    const val ALARMA = "alarma"
    const val CONSEJOS = "consejos"
    const val PROGRESO = "progreso"
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MiSaludDiariaRoot()
        }
    }
}

@Composable
fun MiSaludDiariaRoot() {
    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        MiSaludDiariaTheme {
            AuthScreen(
                onAuthSuccess = { currentUser = Firebase.auth.currentUser }
            )
        }
    } else {
        val uid = user.uid
        val initialDisplayName = user.displayName
            ?.split(" ")
            ?.firstOrNull()
            ?.takeIf { it.isNotBlank() }
            ?: "Papá"

        key(uid) {
            val saludViewModel: SaludViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        SaludViewModel(
                            repository = SaludFirestoreRepository(db = db, auth = Firebase.auth),
                            currentUserId = uid,
                            nombreInicial = initialDisplayName
                        )
                    }
                }
            )
            MiSaludDiariaApp(
                saludViewModel = saludViewModel,
                emailUsuario = user.email
            )
        }
    }
}

@Composable
fun MiSaludDiariaApp(
    saludViewModel: SaludViewModel,
    emailUsuario: String?
) {
    val uiState by saludViewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    var abrirFormularioMedicina by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val mostrarBarraInferior = currentRoute != SaludRoutes.ALARMA

    MiSaludDiariaTheme(
        darkTheme = uiState.modoOscuro,
        userFontScaleMultiplier = uiState.tamanoLetra.multiplicador
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (mostrarBarraInferior) {
                    SaludBottomBar(
                        currentRoute = currentRoute,
                        onSelectTab = { tab: SaludTab ->
                            saludViewModel.refrescarHoraActual()
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = SaludRoutes.HOY,
                    modifier = Modifier.fillMaxSize()
                ) {
                    composable(SaludRoutes.HOY) {
                        HoyScreen(
                            uiState = uiState,
                            onMarcarTomada = { saludViewModel.marcarTomaComoTomada(it) },
                            onCambiarEstadoToma = { id, estado ->
                                saludViewModel.cambiarEstadoToma(id, estado)
                            },
                            onIrAAgregarMedicina = {
                                abrirFormularioMedicina = true
                                navController.navigate(SaludRoutes.MEDICINAS) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            onDismissPospuesto = { saludViewModel.limpiarAvisoPospuesto() },
                            isDarkTheme = uiState.modoOscuro
                        )
                    }

                    composable(SaludRoutes.MEDICINAS) {
                        MedicinasScreen(
                            medicamentos = uiState.medicamentos,
                            onGuardarMedicamento = { id, nombre, dosis, paraQue, horarios, dias, color, forma, nota ->
                                saludViewModel.guardarMedicamento(
                                    idExistente = id,
                                    nombre = nombre,
                                    dosis = dosis,
                                    paraQue = paraQue,
                                    horarios = horarios,
                                    dias = dias,
                                    color = color,
                                    forma = forma,
                                    nota = nota
                                )
                            },
                            onEliminarMedicamento = { saludViewModel.eliminarMedicamento(it) },
                            openAddFormInitially = abrirFormularioMedicina,
                            onAddFormConsumed = { abrirFormularioMedicina = false }
                        )
                    }

                    composable(SaludRoutes.PRESION) {
                        PresionScreen(
                            registros = uiState.registrosPresion,
                            ultimoGuardado = uiState.ultimoRegistroGuardado,
                            onGuardarLectura = { sis, dia, pulso, brazo, nota ->
                                saludViewModel.guardarRegistroPresion(sis, dia, pulso, brazo, nota)
                            },
                            onCerrarConfirmacion = { saludViewModel.limpiarUltimoRegistro() }
                        )
                    }

                    composable(SaludRoutes.MAS) {
                        MasScreen(
                            nombreUsuario = uiState.nombreUsuario,
                            emailUsuario = emailUsuario,
                            modoOscuro = uiState.modoOscuro,
                            tamanoLetra = uiState.tamanoLetra,
                            onCambiarNombre = { saludViewModel.actualizarNombreUsuario(it) },
                            onCambiarModoOscuro = { saludViewModel.cambiarModoOscuro(it) },
                            onCambiarTamanoLetra = { saludViewModel.cambiarTamanoLetra(it) },
                            onProbarAlarma = {
                                saludViewModel.refrescarHoraActual()
                                navController.navigate(SaludRoutes.ALARMA)
                            },
                            onIrAConsejos = { navController.navigate(SaludRoutes.CONSEJOS) },
                            onIrAProgreso = { navController.navigate(SaludRoutes.PROGRESO) },
                            onCerrarSesion = {
                                signOut(credentialManager = credentialManager, scope = scope)
                            }
                        )
                    }

                    composable(SaludRoutes.ALARMA) {
                        AlarmaScreen(
                            tomas = uiState.tomasDetalladas,
                            horaActual = uiState.horaActual,
                            onConfirmarTodas = { ids -> saludViewModel.marcarTodasAlarmaTomadas(ids) },
                            onPosponer10Min = { saludViewModel.posponerAlarmaDiezMinutos() },
                            onCerrar = { navController.popBackStack() }
                        )
                    }

                    composable(SaludRoutes.CONSEJOS) {
                        ConsejosScreen(onVolver = { navController.popBackStack() })
                    }

                    composable(SaludRoutes.PROGRESO) {
                        ProgresoScreen(
                            uiState = uiState,
                            onVolver = { navController.popBackStack() }
                        )
                    }
                }

                if (uiState.cargando) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.outline)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.padding(24.dp),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                uiState.mensajeError?.let { errorMsg ->
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = LocalSaludColors.current.alertContainer,
                        border = BorderStroke(SaludThemeTokens.BorderWidth, LocalSaludColors.current.alert)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = errorMsg,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = LocalSaludColors.current.alert,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { saludViewModel.limpiarError() },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Ok", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

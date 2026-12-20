package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.theme.LocalSaludColors
import com.example.ui.theme.SaludThemeTokens
import com.example.update.GitHubUpdateChecker
import com.example.update.UpdateCheckState
import com.example.update.UpdatePreferences
import kotlinx.coroutines.launch

@Composable
fun ActualizacionesCard(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val saludColors = LocalSaludColors.current

    var repoTexto by remember { mutableStateOf(UpdatePreferences.getRepository(context)) }
    var estado by remember { mutableStateOf<UpdateCheckState>(UpdateCheckState.Idle) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(SaludThemeTokens.CardRadius),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(SaludThemeTokens.BorderWidth, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Column {
                    Text(
                        text = "Actualizaciones",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Versión actual: ${BuildConfig.VERSION_NAME} (compilación ${BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 16.sp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedTextField(
                value = repoTexto,
                onValueChange = { repoTexto = it },
                label = { Text("Repositorio GitHub", style = MaterialTheme.typography.bodyMedium) },
                placeholder = { Text("usuario/repositorio") },
                textStyle = MaterialTheme.typography.bodyLarge,
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("github_repo_input")
            )

            Button(
                onClick = {
                    val savedRepo = UpdatePreferences.saveRepository(context, repoTexto)
                    repoTexto = savedRepo
                    estado = UpdateCheckState.Checking
                    scope.launch {
                        estado = GitHubUpdateChecker.buscarActualizacion(savedRepo)
                    }
                },
                enabled = estado !is UpdateCheckState.Checking,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = SaludThemeTokens.ButtonHeight)
                    .testTag("buscar_actualizacion_button"),
                shape = RoundedCornerShape(18.dp),
                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
            ) {
                if (estado is UpdateCheckState.Checking) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 3.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Revisando…", style = MaterialTheme.typography.labelLarge)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Buscar actualizaciones", style = MaterialTheme.typography.labelLarge)
                }
            }

            when (val current = estado) {
                is UpdateCheckState.UpToDate -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = saludColors.successContainer,
                        border = BorderStroke(1.dp, saludColors.success)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = saludColors.success,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = "Tienes la versión más reciente (${current.versionRemota}).",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                is UpdateCheckState.UpdateAvailable -> {
                    val release = current.release
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = saludColors.pendingContainer,
                        border = BorderStroke(SaludThemeTokens.BorderWidth, saludColors.pending)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = null,
                                    tint = saludColors.onPending,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "Nueva versión disponible: ${release.tagName}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            if (release.apkNombre != null) {
                                Text(
                                    text = "Archivo: ${release.apkNombre}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 16.sp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (release.notas.isNotBlank()) {
                                Text(
                                    text = release.notas.take(280),
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 16.sp),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Button(
                                onClick = {
                                    GitHubUpdateChecker.abrirEnNavegador(
                                        context = context,
                                        url = release.apkUrl ?: release.htmlUrl
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = SaludThemeTokens.ButtonHeight)
                                    .testTag("descargar_actualizacion_button"),
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = saludColors.success,
                                    contentColor = saludColors.onSuccess
                                ),
                                elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Download,
                                    contentDescription = null,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Descargar actualización",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }

                is UpdateCheckState.Error -> {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = saludColors.alertContainer,
                        border = BorderStroke(1.dp, saludColors.alert)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = saludColors.alert,
                                modifier = Modifier.size(24.dp)
                            )
                            Text(
                                text = current.mensaje,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 16.sp),
                                color = saludColors.alert
                            )
                        }
                    }
                }

                UpdateCheckState.Idle, UpdateCheckState.Checking -> Unit
            }
        }
    }
}

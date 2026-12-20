package com.example.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class GitHubReleaseInfo(
    val tagName: String,
    val versionClean: String,
    val releaseName: String,
    val notas: String,
    val htmlUrl: String,
    val apkUrl: String?,
    val apkNombre: String?,
    val hayActualizacion: Boolean
)

sealed interface UpdateCheckState {
    data object Idle : UpdateCheckState
    data object Checking : UpdateCheckState
    data class UpToDate(val versionActual: String, val versionRemota: String) : UpdateCheckState
    data class UpdateAvailable(val release: GitHubReleaseInfo) : UpdateCheckState
    data class Error(val mensaje: String) : UpdateCheckState
}

object UpdatePreferences {
    private const val PREFS_NAME = "mi_salud_update_prefs"
    private const val KEY_GITHUB_REPO = "github_repo"

    fun getRepository(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(KEY_GITHUB_REPO, null)?.trim()
        return if (!saved.isNullOrEmpty()) saved else BuildConfig.GITHUB_REPO
    }

    fun saveRepository(context: Context, repoInput: String): String {
        val normalized = normalizeRepo(repoInput)
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_GITHUB_REPO, normalized).apply()
        return normalized
    }

    /**
     * Acepta tanto "usuario/repositorio" como "https://github.com/usuario/repositorio".
     */
    fun normalizeRepo(raw: String): String {
        return raw.trim()
            .removePrefix("https://github.com/")
            .removePrefix("http://github.com/")
            .removePrefix("github.com/")
            .trim('/')
            .removeSuffix(".git")
    }
}

object GitHubUpdateChecker {

    suspend fun buscarActualizacion(repoInput: String): UpdateCheckState =
        withContext(Dispatchers.IO) {
            val repo = UpdatePreferences.normalizeRepo(repoInput)
            val repoRegex = Regex("^[A-Za-z0-9_.\\-]+/[A-Za-z0-9_.\\-]+$")
            if (!repoRegex.matches(repo)) {
                return@withContext UpdateCheckState.Error(
                    "Escribe el repositorio con el formato usuario/repositorio."
                )
            }

            var connection: HttpURLConnection? = null
            try {
                val apiUrl = URL("https://api.github.com/repos/$repo/releases/latest")
                connection = (apiUrl.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 10_000
                    setRequestProperty("Accept", "application/vnd.github+json")
                    setRequestProperty("User-Agent", "MiSaludDiaria-Android/${BuildConfig.VERSION_NAME}")
                }

                val code = connection.responseCode
                when (code) {
                    200 -> {
                        val body = connection.inputStream.bufferedReader().use { it.readText() }
                        val json = JSONObject(body)
                        val tag = json.optString("tag_name").trim()
                        val name = json.optString("name").ifBlank { tag }
                        val notes = json.optString("body").trim()
                        val htmlUrl = json.optString("html_url").ifBlank {
                            "https://github.com/$repo/releases/latest"
                        }

                        var apkUrl: String? = null
                        var apkNombre: String? = null
                        val assets = json.optJSONArray("assets")
                        if (assets != null) {
                            for (i in 0 until assets.length()) {
                                val asset = assets.optJSONObject(i) ?: continue
                                val assetName = asset.optString("name")
                                val downloadUrl = asset.optString("browser_download_url")
                                if (assetName.endsWith(".apk", ignoreCase = true) && downloadUrl.isNotBlank()) {
                                    apkUrl = downloadUrl
                                    apkNombre = assetName
                                    break
                                }
                            }
                        }

                        val remoteVersion = cleanVersion(tag)
                        val currentVersion = cleanVersion(BuildConfig.VERSION_NAME)
                        val isNewer = isRemoteNewer(remoteVersion, currentVersion)

                        if (isNewer) {
                            UpdateCheckState.UpdateAvailable(
                                GitHubReleaseInfo(
                                    tagName = tag,
                                    versionClean = remoteVersion,
                                    releaseName = name,
                                    notas = notes,
                                    htmlUrl = htmlUrl,
                                    apkUrl = apkUrl,
                                    apkNombre = apkNombre,
                                    hayActualizacion = true
                                )
                            )
                        } else {
                            UpdateCheckState.UpToDate(
                                versionActual = BuildConfig.VERSION_NAME,
                                versionRemota = tag.ifBlank { remoteVersion }
                            )
                        }
                    }
                    404 -> UpdateCheckState.Error(
                        "No se encontró una versión publicada en '$repo'. Verifica el nombre o haz un push a main."
                    )
                    403 -> UpdateCheckState.Error(
                        "GitHub limitó temporalmente las consultas. Intenta de nuevo en unos minutos."
                    )
                    else -> UpdateCheckState.Error(
                        "No fue posible revisar actualizaciones (código $code)."
                    )
                }
            } catch (_: Exception) {
                UpdateCheckState.Error(
                    "No pudimos conectarnos a GitHub. Revisa tu conexión a internet."
                )
            } finally {
                connection?.disconnect()
            }
        }

    fun abrirEnNavegador(context: Context, url: String) {
        val safeUrl = if (url.startsWith("https://")) url else return
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(safeUrl)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    internal fun cleanVersion(raw: String): String {
        return raw.trim().removePrefix("v").removePrefix("V")
    }

    internal fun isRemoteNewer(remote: String, current: String): Boolean {
        val rParts = remote.split(".").map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
        val cParts = current.split(".").map { it.takeWhile(Char::isDigit).toIntOrNull() ?: 0 }
        val maxLen = maxOf(rParts.size, cParts.size)
        for (i in 0 until maxLen) {
            val r = rParts.getOrElse(i) { 0 }
            val c = cParts.getOrElse(i) { 0 }
            if (r != c) return r > c
        }
        return false
    }
}

package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.example.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Actualizaciones desde GitHub Releases.
 *
 * La app compara su versionName con la del ultimo release publicado y, si hay
 * una mas nueva, descarga el APK en cache y abre el instalador del sistema.
 * Android no permite instalar sin intervencion del usuario: la primera vez hay
 * que conceder "instalar apps desconocidas" a FitCasa.
 */
object AppUpdater {

  private const val RELEASES_API = "https://api.github.com/repos/70ngas/FitCasa/releases/latest"
  private const val APK_ASSET_NAME = "FitCasa-debug.apk"
  private const val USER_AGENT = "FitCasa-Updater"
  private const val CONNECT_TIMEOUT_MS = 10_000
  private const val READ_TIMEOUT_MS = 20_000

  /** Versión publicada con su APK. */
  data class Update(
    val versionName: String,
    val apkUrl: String,
    val sizeBytes: Long,
    val notes: String
  )

  sealed interface CheckResult {
    data class Available(val update: Update) : CheckResult
    data object UpToDate : CheckResult
    data class Failed(@StringRes val messageRes: Int, val arg: Int? = null) : CheckResult
  }

  val installedVersion: String
    get() = BuildConfig.VERSION_NAME

  /** Consulta el ultimo release y decide si hay algo nuevo. */
  suspend fun check(): CheckResult = withContext(Dispatchers.IO) {
    try {
      val connection = openConnection(RELEASES_API)
      try {
        if (connection.responseCode != HttpURLConnection.HTTP_OK) {
          return@withContext CheckResult.Failed(R.string.update_error_http, connection.responseCode)
        }
        val body = connection.inputStream.bufferedReader().use { it.readText() }
        parseRelease(body)
      } finally {
        connection.disconnect()
      }
    } catch (e: java.io.IOException) {
      CheckResult.Failed(R.string.update_error_offline)
    } catch (e: Exception) {
      CheckResult.Failed(R.string.update_error_generic)
    }
  }

  private fun parseRelease(body: String): CheckResult {
    val json = JSONObject(body)
    val version = json.optString("tag_name").removePrefix("v").trim()
    if (version.isEmpty()) return CheckResult.Failed(R.string.update_error_no_version)

    val assets = json.optJSONArray("assets") ?: return CheckResult.Failed(R.string.update_error_no_assets)
    var apkUrl: String? = null
    var size = 0L
    for (index in 0 until assets.length()) {
      val asset = assets.getJSONObject(index)
      if (asset.optString("name") == APK_ASSET_NAME) {
        apkUrl = asset.optString("browser_download_url").ifEmpty { null }
        size = asset.optLong("size")
      }
    }
    if (apkUrl == null) return CheckResult.Failed(R.string.update_error_no_apk)

    if (compareVersions(version, installedVersion) <= 0) return CheckResult.UpToDate
    return CheckResult.Available(
      Update(
        versionName = version,
        apkUrl = apkUrl,
        sizeBytes = size,
        notes = json.optString("body").trim()
      )
    )
  }

  /** Descarga el APK en cache/updates. Reutiliza la descarga anterior si existe. */
  suspend fun download(
    context: Context,
    update: Update,
    onProgress: (Int) -> Unit = {}
  ): Result<File> = withContext(Dispatchers.IO) {
    try {
      val dir = File(context.cacheDir, "updates").apply { mkdirs() }
      val target = File(dir, "FitCasa-${update.versionName}.apk")
      if (target.length() > 0) {
        onProgress(100)
        return@withContext Result.success(target)
      }

      val partial = File(dir, target.name + ".part")
      val connection = openConnection(update.apkUrl)
      try {
        if (connection.responseCode != HttpURLConnection.HTTP_OK) {
          return@withContext Result.failure(IllegalStateException("HTTP ${connection.responseCode}"))
        }
        val total = connection.contentLengthLong.takeIf { it > 0 } ?: update.sizeBytes
        connection.inputStream.use { input ->
          partial.outputStream().use { output ->
            val buffer = ByteArray(64 * 1024)
            var copied = 0L
            var lastPercent = -1
            while (true) {
              val read = input.read(buffer)
              if (read < 0) break
              output.write(buffer, 0, read)
              copied += read
              if (total > 0) {
                val percent = ((copied * 100) / total).toInt().coerceIn(0, 100)
                if (percent != lastPercent) {
                  lastPercent = percent
                  onProgress(percent)
                }
              }
            }
            output.flush()
          }
        }
      } finally {
        connection.disconnect()
      }

      if (partial.length() == 0L) {
        partial.delete()
        return@withContext Result.failure(IllegalStateException("empty download"))
      }
      if (target.exists()) target.delete()
      if (!partial.renameTo(target)) {
        partial.delete()
        return@withContext Result.failure(IllegalStateException("could not save the APK"))
      }
      onProgress(100)
      Result.success(target)
    } catch (e: Exception) {
      Result.failure(e)
    }
  }

  /** ¿El sistema deja a FitCasa instalar APKs? (Android 8+). */
  fun canInstall(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.O || context.packageManager.canRequestPackageInstalls()

  /** Abre los ajustes para permitir instalar apps desconocidas a esta app. */
  fun openInstallPermission(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val intent = Intent(
      Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
      Uri.parse("package:${context.packageName}")
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
  }

  /** Abre el instalador del sistema con el APK descargado. */
  fun install(context: Context, apk: File) {
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.updates", apk)
    val intent = Intent(Intent.ACTION_VIEW)
      .setDataAndType(uri, "application/vnd.android.package-archive")
      .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
    context.startActivity(intent)
  }

  /** Borra los APK descargados que ya no hacen falta. */
  fun clearDownloads(context: Context) {
    File(context.cacheDir, "updates").listFiles()?.forEach { it.delete() }
  }

  private fun openConnection(url: String): HttpURLConnection =
    (URL(url).openConnection() as HttpURLConnection).apply {
      connectTimeout = CONNECT_TIMEOUT_MS
      readTimeout = READ_TIMEOUT_MS
      instanceFollowRedirects = true
      setRequestProperty("Accept", "application/vnd.github+json")
      setRequestProperty("User-Agent", USER_AGENT)
    }

  /** Compara "0.8.2" con "0.8.1" por partes numéricas. */
  internal fun compareVersions(a: String, b: String): Int {
    val left = versionParts(a)
    val right = versionParts(b)
    val size = maxOf(left.size, right.size)
    for (index in 0 until size) {
      val l = left.getOrElse(index) { 0 }
      val r = right.getOrElse(index) { 0 }
      if (l != r) return if (l > r) 1 else -1
    }
    return 0
  }

  private fun versionParts(version: String): List<Int> =
    version
      .removePrefix("v")
      .split('.', '-', '+')
      .mapNotNull { part -> part.takeWhile { it.isDigit() }.toIntOrNull() }
}

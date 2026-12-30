package com.arbdevai.gemasrush.update

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.arbdevai.gemasrush.BuildConfig
import com.arbdevai.gemasrush.core.SemVer
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.File
import java.util.concurrent.TimeUnit

data class ReleaseInfo(val tag: String, val version: String, val apkUrl: String, val apkSize: Long, val notes: String)

object Updater {
    private const val LATEST =
        "https://api.github.com/repos/arbdevai/gemas-rush/releases/latest"

    private val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    fun checkLatest(): ReleaseInfo? {
        val req = Request.Builder().url(LATEST)
            .header("Accept", "application/vnd.github+json")
            .header("User-Agent", "GemasRush/${BuildConfig.VERSION_NAME}")
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return null
            val body = resp.body?.string() ?: return null
            val json = JSONObject(body)
            val tag = json.optString("tag_name")
            val version = tag.removePrefix("v")
            if (SemVer.compare(version, BuildConfig.VERSION_NAME) <= 0) return null
            val assets = json.optJSONArray("assets") ?: return null
            var best: ReleaseInfo? = null
            for (i in 0 until assets.length()) {
                val a = assets.optJSONObject(i) ?: continue
                val name = a.optString("name")
                if (!name.endsWith(".apk")) continue
                val abi = Build.SUPPORTED_ABIS.firstOrNull() ?: ""
                val score = when {
                    name.contains("universal") -> 2
                    abi.isNotEmpty() && name.contains(abi) -> 3
                    else -> 1
                }
                val candidate = ReleaseInfo(
                    tag, version, a.optString("browser_download_url"),
                    a.optLong("size"), json.optString("body")
                )
                if (best == null || score >= 2) best = candidate
            }
            return best
        }
    }

    fun download(context: Context, info: ReleaseInfo, onProgress: (Int) -> Unit): File {
        val dir = File(context.cacheDir, "updates").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val part = File(dir, "GemasRush-${info.tag}.apk.part")
        val target = File(dir, "GemasRush-${info.tag}.apk")
        val req = Request.Builder().url(info.apkUrl)
            .header("User-Agent", "GemasRush/${BuildConfig.VERSION_NAME}")
            .build()
        try {
            client.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("Unduhan gagal: HTTP ${resp.code}")
                val body = resp.body ?: error("Unduhan kosong")
                val total = if (info.apkSize > 0) info.apkSize else body.contentLength()
                body.byteStream().use { input ->
                    part.outputStream().use { output ->
                        val buffer = ByteArray(64 * 1024)
                        var done = 0L
                        while (true) {
                            val read = input.read(buffer)
                            if (read < 0) break
                            output.write(buffer, 0, read)
                            done += read
                            if (total > 0) onProgress(((done * 100) / total).toInt())
                        }
                    }
                }
            }
        } catch (e: Exception) {
            part.delete()
            throw e
        }
        if (!isApkValid(context, part, info.apkSize)) {
            part.delete()
            error("File update tidak valid, coba lagi")
        }
        if (!part.renameTo(target)) {
            part.copyTo(target, overwrite = true)
            part.delete()
        }
        return target
    }

    fun isApkValid(context: Context, apkFile: File, expectedBytes: Long = 0L): Boolean {
        if (!apkFile.exists() || !apkFile.isFile || apkFile.length() < 2_000_000) return false
        if (expectedBytes > 0L && kotlin.math.abs(apkFile.length() - expectedBytes) > 2048L) return false
        return try {
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                PackageManager.GET_SIGNING_CERTIFICATES or PackageManager.GET_ACTIVITIES
            } else {
                @Suppress("DEPRECATION")
                PackageManager.GET_SIGNATURES or PackageManager.GET_ACTIVITIES
            }
            val pkg = context.packageManager.getPackageArchiveInfo(apkFile.absolutePath, flags)
                ?: return false
            if (pkg.packageName != context.packageName) return false
            val remoteVersionCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkg.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pkg.versionCode.toLong()
            }
            remoteVersionCode > BuildConfig.VERSION_CODE
        } catch (e: Exception) {
            false
        }
    }

    fun install(context: Context, apkFile: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                data = Uri.parse("package:${context.packageName}")
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
            return
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", apkFile)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/vnd.android.package-archive")
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION
        }
        context.startActivity(intent)
    }
}

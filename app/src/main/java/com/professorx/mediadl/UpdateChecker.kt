package com.professorx.mediadl

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object UpdateChecker {
    private const val LATEST_API = "https://api.github.com/repos/itsprofessorX/MediaDown/releases/latest"
    private const val FALLBACK_APK = "https://github.com/itsprofessorX/MediaDown/releases/latest/download/MediaDown.apk"
    private const val FALLBACK_PAGE = "https://github.com/itsprofessorX/MediaDown/releases/latest"

    fun checkLatest(currentVersion: String): Result<AppUpdateInfo> {
        return try {
            val conn = (URL(LATEST_API).openConnection() as HttpURLConnection).apply {
                connectTimeout = 10_000
                readTimeout = 10_000
                setRequestProperty("Accept", "application/vnd.github+json")
                setRequestProperty("User-Agent", "MediaDown-Android")
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                return Result.failure(IllegalStateException("GitHub returned HTTP $code"))
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            val tag = json.optString("tag_name").ifBlank { currentVersion }
            val title = json.optString("name").ifBlank { "MediaDown $tag" }
            val notes = json.optString("body").trim()
            val htmlUrl = json.optString("html_url").ifBlank { FALLBACK_PAGE }

            var apkUrl = FALLBACK_APK
            val assets = json.optJSONArray("assets")
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name").lowercase()
                    val dl = asset.optString("browser_download_url")
                    if (name.endsWith(".apk") && dl.startsWith("http")) {
                        apkUrl = dl
                        break
                    }
                }
            }

            Result.success(
                AppUpdateInfo(
                    latestTag = tag,
                    title = title,
                    notes = notes,
                    apkDownloadUrl = apkUrl,
                    releasePageUrl = htmlUrl,
                    isUpdateAvailable = isNewerVersion(tag, currentVersion)
                )
            )
        } catch (e: Throwable) {
            Result.failure(e)
        }
    }

    fun isNewerVersion(remoteTag: String, currentVersion: String): Boolean {
        val remoteParts = remoteTag.trim().removePrefix("v").removePrefix("V")
            .split(".", "-", "_").mapNotNull { it.toIntOrNull() }
        val localParts = currentVersion.trim().removePrefix("v").removePrefix("V")
            .split(".", "-", "_").mapNotNull { it.toIntOrNull() }
        val maxLen = maxOf(remoteParts.size, localParts.size)
        for (i in 0 until maxLen) {
            val r = remoteParts.getOrElse(i) { 0 }
            val l = localParts.getOrElse(i) { 0 }
            if (r > l) return true
            if (r < l) return false
        }
        return false
    }
}

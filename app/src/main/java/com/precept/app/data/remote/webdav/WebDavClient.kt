package com.precept.app.data.remote.webdav

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WebDavClient @Inject constructor() {

    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    data class ConnectionResult(
        val success: Boolean,
        val message: String
    )

    fun testConnection(url: String, username: String, password: String): ConnectionResult {
        try {
            val normalizedUrl = normalizeUrl(url)
            val auth = okhttp3.Credentials.basic(username, password)
            val request = Request.Builder()
                .url(normalizedUrl)
                .method("PROPFIND", "".toRequestBody("application/xml".toMediaType()))
                .header("Authorization", auth)
                .header("Depth", "0")
                .header("User-Agent", "Precept/1.0")
                .build()
            val response = client.newCall(request).execute()
            response.close()
            return when (response.code) {
                in 200..299 -> ConnectionResult(true, "连接成功 ✓")
                401 -> ConnectionResult(false, "认证失败，请检查用户名和密码")
                404 -> ConnectionResult(false, "路径不存在，请检查服务器地址")
                405 -> ConnectionResult(false, "服务器不支持 WebDAV")
                else -> ConnectionResult(false, "连接失败 (HTTP ${response.code})")
            }
        } catch (e: java.net.UnknownHostException) {
            return ConnectionResult(false, "无法解析服务器地址")
        } catch (e: java.net.SocketTimeoutException) {
            return ConnectionResult(false, "连接超时")
        } catch (e: java.net.ConnectException) {
            return ConnectionResult(false, "无法连接到服务器")
        } catch (e: javax.net.ssl.SSLException) {
            return ConnectionResult(false, "SSL 连接失败: ${e.message}")
        } catch (e: Exception) {
            return ConnectionResult(false, "连接失败: ${e.message}")
        }
    }

    fun upload(url: String, username: String, password: String, remotePath: String, data: ByteArray): ConnectionResult {
        try {
            val normalizedUrl = normalizeUrl(url)
            val auth = okhttp3.Credentials.basic(username, password)
            ensureDirectory(normalizedUrl + remotePath.substringBeforeLast("/") + "/", auth)
            val fileUrl = normalizedUrl + remotePath
            val request = Request.Builder()
                .url(fileUrl)
                .put(data.toRequestBody("application/json".toMediaType()))
                .header("Authorization", auth)
                .header("User-Agent", "Precept/1.0")
                .build()
            val response = client.newCall(request).execute()
            response.close()
            return when (response.code) {
                in 200..299 -> ConnectionResult(true, "备份成功 ✓")
                else -> ConnectionResult(false, "备份失败 (HTTP ${response.code})")
            }
        } catch (e: Exception) {
            return ConnectionResult(false, "备份失败: ${e.message}")
        }
    }

    fun download(url: String, username: String, password: String, remotePath: String): Pair<ConnectionResult, String?> {
        try {
            val normalizedUrl = normalizeUrl(url)
            val auth = okhttp3.Credentials.basic(username, password)
            val request = Request.Builder()
                .url(normalizedUrl + remotePath)
                .get()
                .header("Authorization", auth)
                .header("User-Agent", "Precept/1.0")
                .build()
            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: ""
            response.close()
            return when (response.code) {
                in 200..299 -> Pair(ConnectionResult(true, "恢复成功 ✓"), body)
                404 -> Pair(ConnectionResult(false, "未找到备份文件"), null)
                else -> Pair(ConnectionResult(false, "恢复失败 (HTTP ${response.code})"), null)
            }
        } catch (e: Exception) {
            return Pair(ConnectionResult(false, "恢复失败: ${e.message}"), null)
        }
    }

    fun listFiles(url: String, username: String, password: String, remotePath: String = ""): List<String> {
        try {
            val normalizedUrl = normalizeUrl(url)
            val auth = okhttp3.Credentials.basic(username, password)
            val propfindBody = """<?xml version="1.0" encoding="utf-8"?><D:propfind xmlns:D="DAV:"><D:prop><D:displayname/><D:resourcetype/></D:prop></D:propfind>"""
            val request = Request.Builder()
                .url(normalizedUrl + remotePath)
                .method("PROPFIND", propfindBody.toRequestBody("application/xml".toMediaType()))
                .header("Authorization", auth)
                .header("Depth", "1")
                .header("User-Agent", "Precept/1.0")
                .build()
            val response = client.newCall(request).execute()
            val body = response.body?.string() ?: ""
            response.close()
            if (response.code !in 200..299) return emptyList()

            val files = mutableListOf<String>()

            val displayNameRegexPatterns = listOf(
                Regex("<D:displayname[^>]*>([^<]+)</D:displayname>"),
                Regex("<d:displayname[^>]*>([^<]+)</d:displayname>"),
                Regex("<displayname[^>]*>([^<]+)</displayname>")
            )

            val hrefRegexPatterns = listOf(
                Regex("<D:href>([^<]+)</D:href>"),
                Regex("<d:href>([^<]+)</d:href>"),
                Regex("<href>([^<]+)</href>")
            )

            val responseBlocks = when {
                body.contains("<D:response>") -> body.split("<D:response>").drop(1)
                body.contains("<d:response>") -> body.split("<d:response>").drop(1)
                body.contains("<response>") -> body.split("<response>").drop(1)
                else -> emptyList()
            }

            for (block in responseBlocks) {
                val isCollection = block.contains("<D:collection/>") ||
                    block.contains("<D:collection />") ||
                    block.contains("<d:collection/>") ||
                    block.contains("<d:collection />") ||
                    block.contains("<collection/>") ||
                    block.contains("<collection />")
                if (isCollection) continue

                var displayName: String? = null
                for (regex in displayNameRegexPatterns) {
                    displayName = regex.find(block)?.groupValues?.get(1)
                    if (displayName != null) break
                }

                if (displayName != null && displayName.isNotBlank()) {
                    files.add(displayName)
                    continue
                }

                var href: String? = null
                for (regex in hrefRegexPatterns) {
                    href = regex.find(block)?.groupValues?.get(1)
                    if (href != null) break
                }

                if (href != null) {
                    val decoded = java.net.URLDecoder.decode(href, "UTF-8")
                    val name = decoded.trimEnd(Char(47)).substringAfterLast(Char(47))
                    if (name.isNotBlank() && !name.startsWith(".")) {
                        files.add(name)
                    }
                }
            }
            return files
        } catch (e: Exception) {
            return emptyList()
        }
    }

    private fun ensureDirectory(url: String, auth: String) {
        try {
            val request = Request.Builder()
                .url(url)
                .method("MKCOL", null)
                .header("Authorization", auth)
                .header("User-Agent", "Precept/1.0")
                .build()
            val response = client.newCall(request).execute()
            response.close()
        } catch (_: Exception) {}
    }

    private fun normalizeUrl(url: String): String {
        var normalized = url.trim()
        if (!normalized.endsWith("/")) normalized += "/"
        return normalized
    }
}
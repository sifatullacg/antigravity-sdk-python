package com.example.morrow.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URISyntaxException
import java.net.URL

object AssistantClient {
    internal fun chatUrl(endpoint: String): String {
        val base = endpoint.trim().trimEnd('/')
        val uri = try {
            URI(base)
        } catch (error: URISyntaxException) {
            throw IOException("Enter a valid HTTPS server address.", error)
        }
        if (
            uri.scheme != "https" ||
            uri.host.isNullOrBlank() ||
            uri.userInfo != null ||
            uri.rawQuery != null ||
            uri.rawFragment != null
        ) {
            throw IOException("The AI server address must use HTTPS and cannot include credentials or query parameters.")
        }
        return "$base/v1/chat"
    }

    suspend fun reply(endpoint: String, prompt: String, memories: List<Memory>): String =
        withContext(Dispatchers.IO) {
            val context = JSONArray().apply {
                memories.take(50).forEach { put(it.text) }
            }
            val payload = JSONObject()
                .put("message", prompt)
                .put("memories", context)
            val connection = (URL(chatUrl(endpoint)).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 12_000
                readTimeout = 45_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                setRequestProperty("Accept", "application/json")
            }

            try {
                connection.outputStream.bufferedWriter(Charsets.UTF_8).use { it.write(payload.toString()) }
                val status = connection.responseCode
                val stream = if (status in 200..299) connection.inputStream else connection.errorStream
                val body = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
                if (status !in 200..299) {
                    throw IOException("AI server returned HTTP $status.")
                }
                try {
                    JSONObject(body).optString("reply").takeIf(String::isNotBlank)
                        ?: throw IOException("AI server response is missing a non-empty \"reply\".")
                } catch (error: JSONException) {
                    throw IOException("Could not read the AI server response.", error)
                }
            } finally {
                connection.disconnect()
            }
        }
}

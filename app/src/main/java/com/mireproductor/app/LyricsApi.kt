package com.mireproductor.app

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class LyricResult(val artist: String, val title: String, val lyrics: String)

object LyricsApi {
    private const val BASE = "https://lrclib.net/api/search"
    private val TIMESTAMP = Regex("""\[\d{1,2}:\d{2}(?:[.:]\d{1,3})?]""")

    suspend fun search(artist: String, track: String): List<LyricResult> =
        withContext(Dispatchers.IO) {
            val params = buildList {
                if (track.isNotBlank()) add("track_name=" + enc(track))
                if (artist.isNotBlank() && artist != "Desconocido") add("artist_name=" + enc(artist))
            }
            if (params.isEmpty()) return@withContext emptyList()
            val body = httpGet("$BASE?${params.joinToString("&")}")
            val arr = JSONArray(body)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val text = o.optString("plainLyrics").ifBlank { o.optString("syncedLyrics").replace(TIMESTAMP, "").trim() }
                    if (text.isNotBlank()) add(LyricResult(o.optString("artistName"), o.optString("trackName"), text))
                }
            }
        }

    private fun httpGet(url: String): String {
        val conn = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000; readTimeout = 15_000
            setRequestProperty("User-Agent", "MusicPro/1.0")
        }
        try {
            if (conn.responseCode !in 200..299) throw IOException("HTTP ${conn.responseCode}")
            return conn.inputStream.bufferedReader().use { it.readText() }
        } finally { conn.disconnect() }
    }
    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")
}

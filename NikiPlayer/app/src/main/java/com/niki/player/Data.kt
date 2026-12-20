package com.niki.player

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

data class Channel(val name: String, val url: String, val group: String, val logo: String?)
data class PlaylistRef(val name: String, val url: String)

object M3uParser {
    private val attrRegex = Regex("""([\w-]+)="([^"]*)"""")

    fun parse(text: String): List<Channel> {
        val out = mutableListOf<Channel>()
        var name: String? = null
        var group = ""
        var logo: String? = null
        for (raw in text.lineSequence()) {
            val line = raw.trim()
            if (line.startsWith("#EXTINF")) {
                val attrs = attrRegex.findAll(line).associate { it.groupValues[1].lowercase() to it.groupValues[2] }
                group = attrs["group-title"].orEmpty()
                logo = attrs["tvg-logo"]?.ifBlank { null }
                val title = line.substringAfterLast(",", "").trim()
                name = title.ifBlank { attrs["tvg-name"] ?: "Kanal" }
            } else if (line.isNotEmpty() && !line.startsWith("#")) {
                out.add(Channel(name ?: line, line, group.ifBlank { "Të tjera" }, logo))
                name = null
                group = ""
                logo = null
            }
        }
        return out
    }
}

const val UA = "VLC/3.0.18 LibVLC/3.0.18"

object Net {
    suspend fun load(url: String): List<Channel> = withContext(Dispatchers.IO) {
        var last: Exception = IOException("Gabim i panjohur")
        for (attempt in 1..2) {
            try {
                return@withContext fetch(url)
            } catch (e: Exception) {
                last = e
            }
        }
        throw last
    }

    private fun fetch(url: String): List<Channel> {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 30000
        c.readTimeout = 180000
        c.instanceFollowRedirects = true
        c.setRequestProperty("User-Agent", UA)
        c.setRequestProperty("Accept", "*/*")
        c.setRequestProperty("Connection", "close")
        try {
            val code = c.responseCode
            if (code !in 200..299) throw IOException("HTTP $code")
            val text = c.inputStream.bufferedReader().use { it.readText() }
            val list = M3uParser.parse(text)
            if (list.isEmpty()) throw IOException("Playlista është bosh ose e pavlefshme")
            return list
        } finally {
            c.disconnect()
        }
    }
}

fun xtreamUrl(server: String, user: String, pass: String): String {
    var s = server.trim().trimEnd('/')
    if (!s.startsWith("http")) s = "http://$s"
    return "$s/get.php?username=${Uri.encode(user.trim())}&password=${Uri.encode(pass.trim())}&type=m3u_plus&output=ts"
}

class Store(ctx: Context) {
    private val p = ctx.getSharedPreferences("niki", Context.MODE_PRIVATE)

    fun playlists(): List<PlaylistRef> {
        val arr = JSONArray(p.getString("pl", "[]"))
        return (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            PlaylistRef(o.getString("name"), o.getString("url"))
        }
    }

    fun savePlaylists(list: List<PlaylistRef>) {
        val arr = JSONArray()
        list.forEach { arr.put(JSONObject().put("name", it.name).put("url", it.url)) }
        p.edit().putString("pl", arr.toString()).apply()
    }

    fun favorites(): Set<String> = (p.getStringSet("fav", emptySet()) ?: emptySet()).toSet()

    fun toggleFav(url: String): Set<String> {
        val s = favorites().toMutableSet()
        if (!s.add(url)) s.remove(url)
        p.edit().putStringSet("fav", s).apply()
        return s
    }
}

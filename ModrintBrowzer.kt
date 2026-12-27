package com.abir.launcher.mods

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class ModItem(
    val id: String,
    val title: String,
    val description: String,
    val downloads: Int,
    val iconUrl: String?,
    val projectType: String
)

object ModrinthBrowser {

    fun search(query: String, type: String): List<ModItem> {
        // type = "mod" or "resourcepack"
        val facets = """[["project_type:$type"]]"""
        val url = "https://api.modrinth.com/v2/search" +
            "?query=${URLEncoder.encode(query, "UTF-8")}" +
            "&facets=${URLEncoder.encode(facets, "UTF-8")}" +
            "&limit=20"

        val connection = URL(url).openConnection() as HttpURLConnection
        connection.setRequestProperty("User-Agent", "AbirLauncher/1.0")
        connection.connectTimeout = 10000
        connection.readTimeout = 10000

        val response = connection.inputStream.bufferedReader().readText()
        val hits = JSONObject(response).getJSONArray("hits")

        val result = mutableListOf<ModItem>()
        for (i in 0 until hits.length()) {
            val item = hits.getJSONObject(i)
            result.add(
                ModItem(
                    id = item.getString("project_id"),
                    title = item.getString("title"),
                    description = item.getString("description"),
                    downloads = item.getInt("downloads"),
                    iconUrl = item.optString("icon_url").ifEmpty { null },
                    projectType = item.getString("project_type")
                )
            )
        }
        return result
    }

    fun searchMods(query: String) = search(query, "mod")
    fun searchResourcePacks(query: String) = search(query, "resourcepack")
}

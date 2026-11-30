package me.bmax.apatch.util

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.bmax.apatch.apApp
import okhttp3.Request
import org.json.JSONArray
import java.io.IOException
import java.util.Locale

private const val TAG = "FolkModuleRepo"

/**
 * A module published on the FolkLite community module catalogue.
 *
 * Unlike the official [ModuleRepo] catalogue, entries here already carry a direct
 * download address and a one-line description; there is no per-module document
 * to read before installing.
 */
data class FolkOnlineModule(
    val id: String,
    val name: String,
    val version: String,
    val url: String,
    val description: String,
    /** Raw control argument flag from the catalogue: "0" = NoControl, "1" = Control. */
    val parameter: String,
    val kpm: Boolean,
)

/**
 * Client for the FolkLite community module catalogue (https://folk.mysqil.com).
 *
 * This is the source the FolkLite app lists its online APM/KPM modules from; it
 * is kept alongside the official [ModuleRepo] catalogue rather than replacing it.
 */
object FolkModuleRepo {
    private const val BASE_URL = "https://folk.mysqil.com/api/modules.php"

    /** Reads the catalogue for the APM ([kpm] false) or KPM ([kpm] true) section. */
    suspend fun listModules(kpm: Boolean): List<FolkOnlineModule> =
        withContext(Dispatchers.IO) {
            val language = Locale.getDefault().language
            val lang = if (language == "zh") "zh" else "en"
            val type = if (kpm) "kpm" else "apm"

            val body = get("$BASE_URL?type=$type&lang=$lang")
                ?: throw IOException("FolkLite catalogue unreachable")

            val array = runCatching { JSONArray(body) }.getOrElse {
                Log.w(TAG, "parse FolkLite catalogue failed", it)
                return@withContext emptyList()
            }

            (0 until array.length()).mapNotNull { index ->
                val obj = array.optJSONObject(index) ?: return@mapNotNull null
                val name = obj.optString("name")
                if (name.isBlank()) return@mapNotNull null

                val description = if (lang == "zh") {
                    obj.optString("description")
                } else {
                    obj.optString("description_en").ifBlank { obj.optString("description") }
                }

                FolkOnlineModule(
                    id = obj.optString("id").ifBlank { name },
                    name = name,
                    version = obj.optString("version"),
                    url = obj.optString("download_url").ifBlank { obj.optString("url") },
                    description = description,
                    parameter = obj.optString("parameter"),
                    kpm = kpm,
                )
            }
        }

    private fun get(url: String): String? = runCatching {
        apApp.okhttpClient.newCall(Request.Builder().url(url).build()).execute().use { response ->
            if (!response.isSuccessful) {
                Log.w(TAG, "GET $url -> ${response.code}")
                null
            } else {
                response.body?.string()
            }
        }
    }.onFailure { Log.w(TAG, "GET $url failed", it) }.getOrNull()
}

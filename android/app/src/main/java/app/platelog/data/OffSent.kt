package app.platelog.data

import org.json.JSONArray
import org.json.JSONObject

/** A product this phone sent to Open Food Facts, listed on the Open Food Facts page. Holds no password. */
data class OffSent(val user: String, val code: String, val name: String, val brand: String, val date: String)

private const val MAX_SENT = 200

/** The stored list with [item] on top; sending the same product again moves it up instead of repeating it. */
fun addSent(stored: String?, item: OffSent): String {
    val all = listOf(item) + readSent(stored).filterNot { it.code == item.code && it.user.equals(item.user, true) }
    return JSONArray(all.take(MAX_SENT).map {
        JSONObject().put("user", it.user).put("code", it.code).put("name", it.name).put("brand", it.brand).put("date", it.date)
    }).toString()
}

/** Newest first. Damaged data reads as an empty list. */
fun readSent(stored: String?): List<OffSent> = runCatching {
    val array = JSONArray(stored ?: "[]")
    (0 until array.length()).mapNotNull { array.optJSONObject(it) }
        .map { OffSent(it.optString("user"), it.optString("code"), it.optString("name"), it.optString("brand"), it.optString("date")) }
        .filter { it.code.isNotEmpty() }
}.getOrDefault(emptyList())

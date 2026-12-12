package com.example.morrow.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

data class Memory(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val createdAt: Long = System.currentTimeMillis(),
)

data class Automation(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val instruction: String,
    val enabled: Boolean = true,
)

class HubStore(context: Context) {
    private val preferences = context.getSharedPreferences("morrow", Context.MODE_PRIVATE)

    fun memories(): List<Memory> =
        readArray("memories") { item ->
            Memory(
                id = item.getString("id"),
                text = item.getString("text"),
                createdAt = item.getLong("createdAt"),
            )
        }

    fun saveMemories(items: List<Memory>) {
        writeArray("memories", items) { item ->
            JSONObject()
                .put("id", item.id)
                .put("text", item.text)
                .put("createdAt", item.createdAt)
        }
    }

    fun automations(): List<Automation> =
        readArray("automations") { item ->
            Automation(
                id = item.getString("id"),
                title = item.getString("title"),
                instruction = item.getString("instruction"),
                enabled = item.optBoolean("enabled", true),
            )
        }

    fun saveAutomations(items: List<Automation>) {
        writeArray("automations", items) { item ->
            JSONObject()
                .put("id", item.id)
                .put("title", item.title)
                .put("instruction", item.instruction)
                .put("enabled", item.enabled)
        }
    }

    fun endpoint(): String = preferences.getString("ai_endpoint", "").orEmpty()

    fun saveEndpoint(value: String) {
        preferences.edit().putString("ai_endpoint", value.trim()).apply()
    }

    private inline fun <T> readArray(key: String, decode: (JSONObject) -> T): List<T> {
        val source = preferences.getString(key, "[]") ?: "[]"
        val array = JSONArray(source)
        return List(array.length()) { index -> decode(array.getJSONObject(index)) }
    }

    private inline fun <T> writeArray(key: String, items: List<T>, encode: (T) -> JSONObject) {
        val array = JSONArray()
        items.forEach { array.put(encode(it)) }
        preferences.edit().putString(key, array.toString()).apply()
    }
}

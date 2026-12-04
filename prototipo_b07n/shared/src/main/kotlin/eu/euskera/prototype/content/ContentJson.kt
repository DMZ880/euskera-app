package eu.euskera.prototype.content

import eu.euskera.prototype.strictJson
import kotlinx.serialization.json.*
import java.nio.ByteBuffer
import java.text.Normalizer
import java.time.Instant
import java.security.MessageDigest

internal fun digest(bytes: ByteArray): String = MessageDigest.getInstance("SHA-256").digest(bytes)
    .joinToString("") { (it.toInt() and 255).toString(16).padStart(2, '0') }

/** Strict UTF-8/JSON, duplicate keys and bounded depth checked BEFORE decoding content. */
internal fun contentJson(bytes: ByteArray): JsonObject {
    val text = Charsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString()
    val value = strictJson(text)
    fun strings(v: JsonElement) {
        when (v) {
            is JsonObject -> v.forEach { (k, child) -> strings(JsonPrimitive(k)); strings(child) }
            is JsonArray -> v.forEach(::strings)
            is JsonPrimitive -> if (v.isString) {
                val s = v.content
                require(Normalizer.isNormalized(s, Normalizer.Form.NFC)) { "JSON_NFC" }
                var i = 0
                while (i < s.length) {
                    val c = s[i++]
                    if (c.isHighSurrogate()) require(i < s.length && s[i++].isLowSurrogate()) { "JSON_UNICODE" }
                    else require(!c.isLowSurrogate()) { "JSON_UNICODE" }
                    require(c.code >= 32 || c in "\n\r\t") { "JSON_CONTROL" }
                }
            }
        }
    }
    strings(value)
    return value.jsonObject
}

internal fun JsonObject.fields(vararg names: String) { require(keys == names.toSet()) { "FIELDS" } }
internal fun JsonObject.text(name: String): String = getValue(name).jsonPrimitive
    .also { require(it.isString && it.content.isNotBlank()) { "TEXT:$name" } }.content
internal fun JsonObject.list(name: String): JsonArray = getValue(name).jsonArray
internal fun JsonObject.flag(name: String): Boolean = getValue(name).jsonPrimitive
    .also { require(!it.isString) }.boolean
internal fun JsonObject.strings(name: String): List<String> = list(name).map {
    it.jsonPrimitive.also { p -> require(p.isString && p.content.isNotBlank()) }.content
}
internal fun exactDate(value: String) {
    require(Regex("[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}Z").matches(value)) { "DATE" }
    require(Instant.parse(value).toString() == value) { "DATE" }
}

/** Only the keywords used by the frozen B09 schema; not a general JSON Schema engine. */
internal fun validateSchema(v: JsonElement, s: JsonObject) {
    s["anyOf"]?.let { choices ->
        require(choices.jsonArray.any { runCatching { validateSchema(v, it.jsonObject) }.isSuccess }) { "SCHEMA_ANY" }
        return
    }
    when (s.text("type")) {
        "object" -> {
            val o = v.jsonObject
            val properties = s.getValue("properties").jsonObject
            require(o.keys == properties.keys) { "SCHEMA_FIELDS" }
            properties.forEach { (key, spec) -> validateSchema(o.getValue(key), spec.jsonObject) }
        }
        "array" -> {
            val a = v.jsonArray
            require(a.size >= s.getValue("minItems").jsonPrimitive.int && a.distinct().size == a.size) { "SCHEMA_ARRAY" }
            a.forEach { validateSchema(it, s.getValue("items").jsonObject) }
        }
        "string" -> {
            val p = v.jsonPrimitive
            require(p.isString && p.content.isNotBlank()) { "SCHEMA_STRING" }
            s["pattern"]?.let { require(Regex(it.jsonPrimitive.content).matches(p.content)) { "SCHEMA_PATTERN" } }
        }
        "integer" -> {
            val p = v.jsonPrimitive
            require(!p.isString && p.longOrNull != null) { "SCHEMA_INTEGER" }
            require(p.long in s.getValue("minimum").jsonPrimitive.long..s.getValue("maximum").jsonPrimitive.long) { "SCHEMA_RANGE" }
        }
        "null" -> require(v == JsonNull) { "SCHEMA_NULL" }
        else -> error("SCHEMA_UNSUPPORTED")
    }
    s["enum"]?.let { require(v in it.jsonArray) { "SCHEMA_ENUM" } }
}

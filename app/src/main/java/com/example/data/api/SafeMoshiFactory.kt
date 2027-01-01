package com.example.data.api

import com.squareup.moshi.JsonAdapter
import com.squareup.moshi.JsonReader
import com.squareup.moshi.JsonWriter
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.lang.reflect.Type

/**
 * Null-tolerant and type-coercing Moshi configuration for PHP/MySQL REST backends.
 *
 * PHP endpoints routinely return explicit JSON `null`, empty strings `""`, or stringified
 * numbers/booleans (`"0"`, `"1"`, `"12500.50"`, `"true"`). Without this factory, Moshi
 * codegen throws `JsonDataException` on any non-null Kotlin field receiving `null`.
 */
object SafeMoshiFactory {

    fun build(): Moshi {
        return Moshi.Builder()
            .add(NullSafePrimitivesAdapterFactory)
            .add(NullSafeListAdapterFactory)
            .addLast(KotlinJsonAdapterFactory())
            .build()
    }
}

private object NullSafePrimitivesAdapterFactory : JsonAdapter.Factory {
    override fun create(
        type: Type,
        annotations: MutableSet<out Annotation>,
        moshi: Moshi
    ): JsonAdapter<*>? {
        if (annotations.isNotEmpty()) return null
        return when (type) {
            String::class.java -> SafeStringAdapter
            Int::class.java, java.lang.Integer::class.java -> SafeIntAdapter
            Double::class.java, java.lang.Double::class.java -> SafeDoubleAdapter
            Float::class.java, java.lang.Float::class.java -> SafeFloatAdapter
            Boolean::class.java, java.lang.Boolean::class.java -> SafeBooleanAdapter
            else -> null
        }
    }
}

private object SafeStringAdapter : JsonAdapter<String>() {
    override fun fromJson(reader: JsonReader): String {
        return when (reader.peek()) {
            JsonReader.Token.NULL -> {
                reader.nextNull<Unit>()
                ""
            }
            JsonReader.Token.STRING -> reader.nextString()
            JsonReader.Token.NUMBER -> reader.nextString()
            JsonReader.Token.BOOLEAN -> reader.nextBoolean().toString()
            else -> {
                reader.skipValue()
                ""
            }
        }
    }

    override fun toJson(writer: JsonWriter, value: String?) {
        writer.value(value)
    }
}

private object SafeIntAdapter : JsonAdapter<Int>() {
    override fun fromJson(reader: JsonReader): Int {
        return when (reader.peek()) {
            JsonReader.Token.NULL -> {
                reader.nextNull<Unit>()
                0
            }
            JsonReader.Token.NUMBER -> {
                runCatching { reader.nextInt() }.getOrElse {
                    runCatching { reader.nextDouble().toInt() }.getOrDefault(0)
                }
            }
            JsonReader.Token.STRING -> {
                val raw = reader.nextString().trim()
                raw.toIntOrNull() ?: raw.toDoubleOrNull()?.toInt() ?: 0
            }
            JsonReader.Token.BOOLEAN -> if (reader.nextBoolean()) 1 else 0
            else -> {
                reader.skipValue()
                0
            }
        }
    }

    override fun toJson(writer: JsonWriter, value: Int?) {
        writer.value(value)
    }
}

private object SafeDoubleAdapter : JsonAdapter<Double>() {
    override fun fromJson(reader: JsonReader): Double {
        return when (reader.peek()) {
            JsonReader.Token.NULL -> {
                reader.nextNull<Unit>()
                0.0
            }
            JsonReader.Token.NUMBER -> {
                val d = runCatching { reader.nextDouble() }.getOrDefault(0.0)
                if (d.isFinite()) d else 0.0
            }
            JsonReader.Token.STRING -> {
                val raw = reader.nextString().trim().replace(",", "")
                raw.toDoubleOrNull()?.takeIf { it.isFinite() } ?: 0.0
            }
            JsonReader.Token.BOOLEAN -> if (reader.nextBoolean()) 1.0 else 0.0
            else -> {
                reader.skipValue()
                0.0
            }
        }
    }

    override fun toJson(writer: JsonWriter, value: Double?) {
        writer.value(value)
    }
}

private object SafeFloatAdapter : JsonAdapter<Float>() {
    override fun fromJson(reader: JsonReader): Float {
        return when (reader.peek()) {
            JsonReader.Token.NULL -> {
                reader.nextNull<Unit>()
                0f
            }
            JsonReader.Token.NUMBER -> {
                val f = runCatching { reader.nextDouble().toFloat() }.getOrDefault(0f)
                if (f.isFinite()) f else 0f
            }
            JsonReader.Token.STRING -> {
                val raw = reader.nextString().trim().replace(",", "")
                raw.toFloatOrNull()?.takeIf { it.isFinite() } ?: 0f
            }
            JsonReader.Token.BOOLEAN -> if (reader.nextBoolean()) 1f else 0f
            else -> {
                reader.skipValue()
                0f
            }
        }
    }

    override fun toJson(writer: JsonWriter, value: Float?) {
        writer.value(value)
    }
}

private object SafeBooleanAdapter : JsonAdapter<Boolean>() {
    override fun fromJson(reader: JsonReader): Boolean {
        return when (reader.peek()) {
            JsonReader.Token.NULL -> {
                reader.nextNull<Unit>()
                false
            }
            JsonReader.Token.BOOLEAN -> reader.nextBoolean()
            JsonReader.Token.NUMBER -> runCatching { reader.nextInt() != 0 }.getOrDefault(false)
            JsonReader.Token.STRING -> {
                val raw = reader.nextString().trim().lowercase()
                raw == "true" || raw == "1" || raw == "yes"
            }
            else -> {
                reader.skipValue()
                false
            }
        }
    }

    override fun toJson(writer: JsonWriter, value: Boolean?) {
        writer.value(value)
    }
}

/**
 * Prevents `JsonDataException` when a PHP backend returns `"data": null`, `"leads": null`,
 * or `"timeline": null` for a `List<T>` field, and silently skips corrupt null elements.
 */
private object NullSafeListAdapterFactory : JsonAdapter.Factory {
    override fun create(
        type: Type,
        annotations: MutableSet<out Annotation>,
        moshi: Moshi
    ): JsonAdapter<*>? {
        if (annotations.isNotEmpty()) return null
        val rawType = Types.getRawType(type)
        if (rawType != List::class.java && rawType != Collection::class.java) return null
        val elementType = Types.collectionElementType(type, Collection::class.java)
        val elementAdapter = moshi.adapter<Any>(elementType)
        return NullSafeListAdapter(elementAdapter)
    }

    private class NullSafeListAdapter<T>(
        private val elementAdapter: JsonAdapter<T>
    ) : JsonAdapter<List<T>>() {
        override fun fromJson(reader: JsonReader): List<T> {
            return when (reader.peek()) {
                JsonReader.Token.NULL -> {
                    reader.nextNull<Unit>()
                    emptyList()
                }
                JsonReader.Token.BEGIN_ARRAY -> {
                    val result = mutableListOf<T>()
                    reader.beginArray()
                    while (reader.hasNext()) {
                        if (reader.peek() == JsonReader.Token.NULL) {
                            reader.nextNull<Unit>()
                        } else {
                            val item = runCatching { elementAdapter.fromJson(reader) }.getOrNull()
                            if (item != null) {
                                result.add(item)
                            }
                        }
                    }
                    reader.endArray()
                    result
                }
                else -> {
                    reader.skipValue()
                    emptyList()
                }
            }
        }

        override fun toJson(writer: JsonWriter, value: List<T>?) {
            if (value == null) {
                writer.nullValue()
                return
            }
            writer.beginArray()
            for (item in value) {
                elementAdapter.toJson(writer, item)
            }
            writer.endArray()
        }
    }
}

package com.example.wordguessing.data

import android.content.Context
import android.net.Uri
import android.util.Log
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException

enum class ImportError { UNREADABLE, TOO_BIG, INVALID }

sealed interface ImportResult {
    data class Success(val topics: List<Topic>) : ImportResult
    data class Failure(val reason: ImportError) : ImportResult
}

/** The outcome of adding imported topics to the current ones. */
data class MergeResult(
    val topics: List<Topic>,
    val newTopics: Int,       // topics that didn't exist before
    val updatedTopics: Int,   // existing topics that received extra words
    val newWords: Int         // total words added
) {
    val hasChanges: Boolean get() = newTopics > 0 || newWords > 0
}

private const val SAVED_FILE = "topics.json"
/** The default topics of each language are in assets, as words-<language>.json (words-es.json...). */
private const val FALLBACK_LANGUAGE = "en"
private const val MAX_IMPORT_BYTES = 2 * 1024 * 1024

class WordRepository(private val context: Context) {

    /** The topics saved on the phone, or the bundled ones if nothing has been imported. */
    /** The topics that can be played: the ones with at least one word. */
    fun loadTopics(): List<Topic> = loadAllTopics().filter { it.words.isNotEmpty() }

    /** Every topic in use, including empty ones. Used by the editor. */
    fun loadAllTopics(): List<Topic> {
        readSaved()?.let { return it }
        return loadDefaults()
    }

    /** The bundled topics in the language the app is showing, or in English if there are none. */
    private fun loadDefaults(): List<Topic> {
        val language = context.resources.configuration.locales[0].language
        for (code in listOf(language, FALLBACK_LANGUAGE).distinct()) {
            val name = "words-$code.json"
            try {
                val text = context.assets.open(name).bufferedReader().use { it.readText() }
                val topics = parseTopics(text)
                if (!topics.isNullOrEmpty()) return topics
                Log.e("WordRepository", "$name has no usable topics")
            } catch (e: IOException) {
                // There's no file for this language: try the next one.
            }
        }
        return emptyList()
    }

    /** Reads and validates a file chosen with the file picker. Nothing is saved yet. */
    fun readTopicsFromUri(uri: Uri): ImportResult {
        return try {
            val input = context.contentResolver.openInputStream(uri)
                ?: return ImportResult.Failure(ImportError.UNREADABLE)
            val out = ByteArrayOutputStream()
            input.use {
                val buffer = ByteArray(8192)
                var total = 0
                while (true) {
                    val read = it.read(buffer)
                    if (read < 0) break
                    total += read
                    if (total > MAX_IMPORT_BYTES) return ImportResult.Failure(ImportError.TOO_BIG)
                    out.write(buffer, 0, read)
                }
            }
            val text = String(out.toByteArray(), Charsets.UTF_8)
            val topics = parseTopics(text)
            if (topics == null) ImportResult.Failure(ImportError.INVALID)
            else ImportResult.Success(topics)
        } catch (e: IOException) {
            Log.e("WordRepository", "Could not read the imported file", e)
            ImportResult.Failure(ImportError.UNREADABLE)
        } catch (e: SecurityException) {
            Log.e("WordRepository", "No access to the imported file", e)
            ImportResult.Failure(ImportError.UNREADABLE)
        }
    }

    /** Replaces everything saved on the phone with [topics]. Returns false if saving failed. */
    fun saveTopics(topics: List<Topic>): Boolean {
        return try {
            val target = File(context.filesDir, SAVED_FILE)
            val temp = File(context.filesDir, "$SAVED_FILE.tmp")
            temp.writeText(toJson(topics), Charsets.UTF_8)
            // Written to a temporary file first, so a failure never leaves a half-written file.
            if (target.exists()) target.delete()
            temp.renameTo(target)
        } catch (e: IOException) {
            Log.e("WordRepository", "Could not save topics", e)
            false
        }
    }

    /** Writes the topics in use to a temporary file for sharing. Null if there's nothing to share. */
    fun createShareFile(): File? {
        val topics = loadTopics()
        if (topics.isEmpty()) return null
        return try {
            val dir = File(context.cacheDir, "shared").apply { mkdirs() }
            val file = File(dir, "word-guessing-topics.json")
            file.writeText(toJson(topics), Charsets.UTF_8)
            file
        } catch (e: IOException) {
            Log.e("WordRepository", "Could not create the file to share", e)
            null
        }
    }

    private fun readSaved(): List<Topic>? {
        val file = File(context.filesDir, SAVED_FILE)
        if (!file.exists()) return null
        return try {
            parseTopics(file.readText(Charsets.UTF_8), keepEmpty = true)
        } catch (e: IOException) {
            Log.e("WordRepository", "Could not read $SAVED_FILE", e)
            null
        }
    }

    private fun toJson(topics: List<Topic>): String {
        val array = JSONArray()
        topics.forEach { topic ->
            array.put(
                JSONObject()
                    .put("topic", topic.name)
                    .put("description", topic.description)
                    .put("words", JSONArray(topic.words))
            )
        }
        return array.toString(2)
    }

    /**
     * Turns the text of a topics file into topics, or null if it isn't valid.
     * Blank words are dropped, repeated words are removed, topics with the same name are merged
     * and topics left without words are skipped.
     */
    private fun parseTopics(text: String, keepEmpty: Boolean = false): List<Topic>? {
        return try {
            val array = JSONArray(text.removePrefix("\uFEFF").trim())
            val merged = LinkedHashMap<String, Topic>()
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val name = obj.getString("topic").trim().uppercase()
                if (name.isEmpty()) return null
                val wordsArray = obj.getJSONArray("words")
                val words = List(wordsArray.length()) { wordsArray.getString(it).trim().uppercase() }
                    .filter { it.isNotEmpty() }
                val description =
                    if (obj.isNull("description")) "" else obj.optString("description", "").trim()

                val existing = merged[name]
                merged[name] = if (existing == null) {
                    Topic(name = name, words = words.distinct(), description = description)
                } else {
                    existing.copy(
                        words = (existing.words + words).distinct(),
                        description = existing.description.ifEmpty { description }
                    )
                }
            }
            val all = merged.values.toList()
            if (keepEmpty) all else all.filter { it.words.isNotEmpty() }.ifEmpty { null }
        } catch (e: JSONException) {
            Log.e("WordRepository", "Invalid topics file", e)
            null
        }
    }

    /** Adds [incoming] to the topics currently in use. Nothing is saved yet. */
    fun mergeWithCurrent(incoming: List<Topic>): MergeResult {
        val merged = LinkedHashMap<String, Topic>()
        loadAllTopics().forEach { merged[it.name] = it }

        var newTopics = 0
        var updatedTopics = 0
        var newWords = 0
        incoming.forEach { topic ->
            val existing = merged[topic.name]
            if (existing == null) {
                merged[topic.name] = topic
                newTopics++
                newWords += topic.words.size
            } else {
                val added = topic.words.filter { it !in existing.words }
                if (added.isNotEmpty()) {
                    updatedTopics++
                    newWords += added.size
                }
                merged[topic.name] = existing.copy(
                    words = existing.words + added,
                    description = existing.description.ifEmpty { topic.description }
                )
            }
        }
        return MergeResult(merged.values.toList(), newTopics, updatedTopics, newWords)
    }

    /** True if topics were imported or added, so the bundled ones are no longer in use. */
    fun hasSavedTopics(): Boolean = File(context.filesDir, SAVED_FILE).exists()

    /** Deletes the saved topics so the bundled ones are used again. Returns false if it failed. */
    fun restoreDefaults(): Boolean {
        val file = File(context.filesDir, SAVED_FILE)
        return !file.exists() || file.delete()
    }
}
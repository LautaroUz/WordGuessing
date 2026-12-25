package com.example.wordguessing.data

import android.content.Context
import android.net.Uri
import android.util.Log
import com.example.wordguessing.R
import org.json.JSONArray
import org.json.JSONException
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException

/** A game can have up to 4 teams, so the list always needs at least 4 names. */
const val MIN_TEAM_NAMES = 4
const val MAX_TEAM_NAME_LENGTH = 24

private const val TEAM_NAMES_FILE = "team_names.json"
private const val MAX_NAMES_IMPORT_BYTES = 256 * 1024

sealed interface NamesImportResult {
    data class Success(val names: List<String>) : NamesImportResult
    data class Failure(val reason: ImportError) : NamesImportResult
}

/** The outcome of adding imported names to the current ones. */
data class NamesMergeResult(
    val names: List<String>,
    val added: Int
) {
    val hasChanges: Boolean get() = added > 0
}

class TeamNamesRepository(private val context: Context) {

    /** The premade names, in the language the app is using. */
    fun defaultNames(): List<String> =
        clean(context.resources.getStringArray(R.array.team_names).toList())

    /** The saved names, or the premade ones if nothing has been saved. */
    fun loadNames(): List<String> = readSaved() ?: defaultNames()

    /** True if the player has changed the list, so the premade names are no longer in use. */
    fun hasSavedNames(): Boolean = File(context.filesDir, TEAM_NAMES_FILE).exists()

    /** Saves [names]. Returns false if there are fewer than 4 valid ones or saving failed. */
    fun saveNames(names: List<String>): Boolean {
        val cleaned = clean(names)
        if (cleaned.size < MIN_TEAM_NAMES) return false
        return try {
            val target = File(context.filesDir, TEAM_NAMES_FILE)
            val temp = File(context.filesDir, "$TEAM_NAMES_FILE.tmp")
            // Written to a temporary file first, so a failure never leaves a half-written file.
            temp.writeText(JSONArray(cleaned).toString(2), Charsets.UTF_8)
            if (target.exists()) target.delete()
            temp.renameTo(target)
        } catch (e: IOException) {
            Log.e("TeamNamesRepository", "Could not save team names", e)
            false
        }
    }

    /** Deletes the saved list so the premade names are used again. Returns false if it failed. */
    fun restoreDefaults(): Boolean {
        val file = File(context.filesDir, TEAM_NAMES_FILE)
        return !file.exists() || file.delete()
    }

    /** Reads and validates a file chosen with the file picker. Nothing is saved yet. */
    fun readNamesFromUri(uri: Uri): NamesImportResult {
        return try {
            val input = context.contentResolver.openInputStream(uri)
                ?: return NamesImportResult.Failure(ImportError.UNREADABLE)
            val out = ByteArrayOutputStream()
            input.use {
                val buffer = ByteArray(8192)
                var total = 0
                while (true) {
                    val read = it.read(buffer)
                    if (read < 0) break
                    total += read
                    if (total > MAX_NAMES_IMPORT_BYTES) {
                        return NamesImportResult.Failure(ImportError.TOO_BIG)
                    }
                    out.write(buffer, 0, read)
                }
            }
            val names = parseNames(String(out.toByteArray(), Charsets.UTF_8))
            if (names == null) NamesImportResult.Failure(ImportError.INVALID)
            else NamesImportResult.Success(names)
        } catch (e: IOException) {
            Log.e("TeamNamesRepository", "Could not read the imported file", e)
            NamesImportResult.Failure(ImportError.UNREADABLE)
        } catch (e: SecurityException) {
            Log.e("TeamNamesRepository", "No access to the imported file", e)
            NamesImportResult.Failure(ImportError.UNREADABLE)
        }
    }

    /** Adds [incoming] to the names currently in use. Nothing is saved yet. */
    fun mergeWithCurrent(incoming: List<String>): NamesMergeResult {
        val current = loadNames()
        val seen = current.map { it.lowercase() }.toHashSet()
        val added = incoming.filter { seen.add(it.lowercase()) }
        return NamesMergeResult(current + added, added.size)
    }

    /** Writes the names in use to a temporary file for sharing. Null if it failed. */
    fun createShareFile(): File? {
        return try {
            val dir = File(context.cacheDir, "shared").apply { mkdirs() }
            val file = File(dir, "word-guessing-team-names.json")
            file.writeText(JSONArray(loadNames()).toString(2), Charsets.UTF_8)
            file
        } catch (e: IOException) {
            Log.e("TeamNamesRepository", "Could not create the file to share", e)
            null
        }
    }

    private fun readSaved(): List<String>? {
        val file = File(context.filesDir, TEAM_NAMES_FILE)
        if (!file.exists()) return null
        return try {
            val names = parseNames(file.readText(Charsets.UTF_8))
            if (names != null && names.size >= MIN_TEAM_NAMES) names else null
        } catch (e: IOException) {
            Log.e("TeamNamesRepository", "Could not read $TEAM_NAMES_FILE", e)
            null
        }
    }

    /**
     * Turns the text of a names file into names, or null if it isn't a list of text values.
     * A topics file or a list of numbers is rejected.
     */
    private fun parseNames(text: String): List<String>? {
        val raw = ArrayList<String>()
        try {
            val array = JSONArray(text.removePrefix("\uFEFF").trim())
            for (i in 0 until array.length()) {
                val value = array.get(i)
                if (value !is String) return null
                raw.add(value)
            }
        } catch (e: JSONException) {
            Log.e("TeamNamesRepository", "Invalid names file", e)
            return null
        }
        return clean(raw).ifEmpty { null }
    }

    /** Trims, shortens, drops empty names and repeated ones (ignoring case). Keeps the typing. */
    private fun clean(names: List<String>): List<String> {
        val seen = HashSet<String>()
        return names
            .map { it.trim().take(MAX_TEAM_NAME_LENGTH) }
            .filter { it.isNotEmpty() && seen.add(it.lowercase()) }
    }
}
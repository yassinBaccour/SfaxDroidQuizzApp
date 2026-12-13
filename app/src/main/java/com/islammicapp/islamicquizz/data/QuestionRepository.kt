package com.islammicapp.islamicquizz.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import kotlin.random.Random

/**
 * Charge la banque de questions depuis les fichiers JSON du dossier assets/questions.
 * Une entrée invalide est ignorée (elle n'interrompt pas la lecture des suivantes).
 */
class QuestionRepository(private val context: Context) {

    private var byCategory: Map<String, List<Question>> = emptyMap()
    private var statements: List<TfStatement> = emptyList()
    private var byId: Map<String, Source> = emptyMap()

    @Volatile
    var isLoaded: Boolean = false
        private set

    private sealed interface Source {
        data class Mcq(val q: Question) : Source
        data class Tf(val s: TfStatement) : Source
    }

    suspend fun load() = withContext(Dispatchers.IO) {
        if (isLoaded) return@withContext
        val cats = HashMap<String, List<Question>>()
        val index = HashMap<String, Source>()
        for (cat in Categories.all) {
            val list = readCategory(cat.id)
            cats[cat.id] = list
            list.forEach { index[it.id] = Source.Mcq(it) }
        }
        val tf = readStatements()
        tf.forEach { index[it.id] = Source.Tf(it) }
        byCategory = cats
        statements = tf
        byId = index
        isLoaded = true
    }

    fun questions(category: String): List<Question> = byCategory[category].orEmpty()
    fun allQuestions(): List<Question> = byCategory.values.flatten()
    fun trueFalse(): List<TfStatement> = statements
    fun count(category: String): Int = byCategory[category]?.size ?: 0
    /** Vrai si cet identifiant correspond encore à une question de la banque. */
    fun contains(id: String): Boolean = id in byId
    val totalCount: Int get() = byCategory.values.sumOf { it.size } + statements.size

    fun itemById(id: String, rng: Random): QuizItem? = when (val s = byId[id]) {
        is Source.Mcq -> s.q.toItem(rng)
        is Source.Tf -> s.s.toItem()
        null -> null
    }

    private fun readText(path: String): String? = try {
        context.assets.open(path).bufferedReader(Charsets.UTF_8).use { it.readText() }
    } catch (_: Exception) {
        null
    }

    private fun readCategory(cat: String): List<Question> {
        val json = readText("questions/$cat.json") ?: return emptyList()
        val arr = try { JSONArray(json) } catch (_: Exception) { return emptyList() }
        val seen = HashSet<String>()
        val out = ArrayList<Question>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val text = o.optString("q").trim()
            val opts = o.optJSONArray("o") ?: continue
            if (text.isEmpty() || opts.length() != 4) continue
            val options = List(4) { opts.optString(it).trim() }
            if (options.any { it.isEmpty() } || options.toSet().size != 4) continue
            val answer = o.optInt("a", -1)
            if (answer !in 0..3) continue
            val id = "$cat:" + Integer.toHexString(text.hashCode())
            if (!seen.add(id)) continue
            out += Question(
                id, cat, text, options, answer,
                o.optInt("d", 2).coerceIn(1, 3),
                o.optString("e").trim().ifEmpty { null },
            )
        }
        return out
    }

    private fun readStatements(): List<TfStatement> {
        val json = readText("questions/truefalse.json") ?: return emptyList()
        val arr = try { JSONArray(json) } catch (_: Exception) { return emptyList() }
        val seen = HashSet<String>()
        val out = ArrayList<TfStatement>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val text = o.optString("q").trim()
            if (text.isEmpty() || !o.has("a")) continue
            val id = "tf:" + Integer.toHexString(text.hashCode())
            if (!seen.add(id)) continue
            out += TfStatement(
                id, text, o.optBoolean("a"),
                o.optInt("d", 2).coerceIn(1, 3),
                o.optString("e").trim().ifEmpty { null },
            )
        }
        return out
    }
}

package com.example.wordwise

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale

class VocabularyRepository(
    private val dao: DictionaryWordDao,
    private val onlineAllowed: () -> Boolean
) {
    val practiceWords = dao.observePracticeWords()

    suspend fun lookup(input: String): DictionaryWord {
        val word = input.trim().lowercase(Locale.ROOT)
        require(word.length in 1..60 && word.matches(Regex("[a-z]+(?:[-'][a-z]+)*"))) {
            "Enter one English word, for example: evaluate."
        }

        dao.findWord(word)?.let { return it }

        return withContext(Dispatchers.IO) {
            check(onlineAllowed()) {
                "This word is not saved. Enable online lookup in Settings to look it up."
            }

            val definition = fetchDefinition(word)
            val entry = DictionaryWord(word = word, definition = definition)
            dao.cacheWord(entry)
            dao.findWord(word) ?: entry
        }
    }

    suspend fun addToPractice(word: String) {
        dao.addToPractice(word)
    }

    private fun fetchDefinition(word: String): String {
        val url = URL("https://api.dictionaryapi.dev/api/v2/entries/en/$word")
        val connection = url.openConnection() as HttpURLConnection

        try {
            connection.connectTimeout = 5_000
            connection.readTimeout = 5_000
            connection.instanceFollowRedirects = false

            when (connection.responseCode) {
                200 -> Unit
                404 -> throw NoSuchElementException("No definition found for this word.")
                else -> throw IOException("Dictionary service unavailable.")
            }

            val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use {
                it.readText()
            }
            val entries = JSONArray(body)

            for (i in 0 until entries.length()) {
                val meanings = entries.optJSONObject(i)?.optJSONArray("meanings") ?: continue
                for (j in 0 until meanings.length()) {
                    val definitions = meanings.optJSONObject(j)
                        ?.optJSONArray("definitions") ?: continue
                    for (k in 0 until definitions.length()) {
                        val text = definitions.optJSONObject(k)
                            ?.optString("definition").orEmpty().trim()
                        if (text.isNotEmpty()) return text
                    }
                }
            }

            throw NoSuchElementException("No definition found for this word.")
        } finally {
            connection.disconnect()
        }
    }
}
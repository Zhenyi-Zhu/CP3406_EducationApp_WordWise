package com.example.wordwise

import android.app.Application
import android.database.sqlite.SQLiteException
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import kotlinx.coroutines.launch
import android.content.Context
import androidx.core.content.edit

class ReviewViewModel(
    application: Application,
    private val savedState: SavedStateHandle
) : AndroidViewModel(application) {

    private val database = Room.databaseBuilder(
        application,
        ReviewDatabase::class.java,
        "wordwise.db"
    )
        .addMigrations(MIGRATION_1_2)
        .build()
    private val reviewDao = database.reviewDao()

    private val preferences = application.getSharedPreferences(
        "wordwise_settings",
        Context.MODE_PRIVATE
    )

    var onlineLookupEnabled by mutableStateOf(
        preferences.getBoolean("online_lookup", false)
    )
        private set

    val vocabulary = VocabularyRepository(database.dictionaryWordDao()) {
        preferences.getBoolean("online_lookup", false)
    }

    fun setOnlineLookup(enabled: Boolean) {
        preferences.edit { putBoolean("online_lookup", enabled) }
        onlineLookupEnabled = enabled
    }

    val reviewCount = reviewDao.observeReviewCount()
    val difficultWords = reviewDao.observeDifficultWords()
    val wordIndex = savedState.getStateFlow("wordIndex", 0)

    var isSaving by mutableStateOf(false)
        private set

    var saveError by mutableStateOf<String?>(null)
        private set

    fun skipWord(currentIndex: Int, wordCount: Int) {
        if (isSaving || currentIndex != wordIndex.value) return
        saveError = null
        advance(currentIndex, wordCount)
    }

    fun rateWord(
        currentIndex: Int,
        word: String,
        rating: RecallRating,
        wordCount: Int
    ) {
        if (isSaving || currentIndex != wordIndex.value) return
        isSaving = true
        saveError = null

        viewModelScope.launch {
            try {
                reviewDao.insert(ReviewRecord(word = word, rating = rating))
                advance(currentIndex, wordCount)
            } catch (_: SQLiteException) {
                saveError = "Could not save your rating. Please try again."
            } finally {
                isSaving = false
            }
        }
    }

    private fun advance(currentIndex: Int, wordCount: Int) {
        savedState["wordIndex"] = (currentIndex + 1) % wordCount
    }

    override fun onCleared() {
        database.close()
    }
}
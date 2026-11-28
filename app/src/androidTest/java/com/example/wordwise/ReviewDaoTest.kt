package com.example.wordwise

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReviewDaoTest {

    @Test
    fun difficultWordsFollowTheLatestRatingForEachWord() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val database = Room.inMemoryDatabaseBuilder(
            context,
            ReviewDatabase::class.java
        ).build()

        try {
            val dao = database.reviewDao()
            val difficultWords = dao.observeDifficultWords()

            assertEquals(emptyList<String>(), difficultWords.first())

            dao.insert(ReviewRecord(word = "adapt", rating = RecallRating.Hard))
            dao.insert(ReviewRecord(word = "adapt", rating = RecallRating.Again))
            dao.insert(ReviewRecord(word = "evaluate", rating = RecallRating.Hard))
            assertEquals(listOf("adapt", "evaluate"), difficultWords.first())

            dao.insert(ReviewRecord(word = "adapt", rating = RecallRating.Good))
            assertEquals(listOf("evaluate"), difficultWords.first())

            dao.insert(ReviewRecord(word = "evaluate", rating = RecallRating.Easy))
            assertEquals(emptyList<String>(), difficultWords.first())

            assertEquals(5, dao.observeReviewCount().first())
        } finally {
            database.close()
        }
    }
}
package com.example.wordwise

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import androidx.room.ColumnInfo
import androidx.room.OnConflictStrategy
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

enum class RecallRating {
    Again, Hard, Good, Easy
}

@Entity(tableName = "review_records")
data class ReviewRecord(
    val word: String,
    val rating: RecallRating,
    val reviewedAt: Long = System.currentTimeMillis(),
    @PrimaryKey(autoGenerate = true) val id: Long = 0
)

@Dao
interface ReviewDao {
    @Insert
    suspend fun insert(record: ReviewRecord)

    @Query("SELECT COUNT(*) FROM review_records")
    fun observeReviewCount(): Flow<Int>

    @Query(
        """
        SELECT word
        FROM review_records
        WHERE id IN (
            SELECT MAX(id)
            FROM review_records
            GROUP BY word
        )
        AND rating IN ('Again', 'Hard')
        ORDER BY word
        """
    )
    fun observeDifficultWords(): Flow<List<String>>
}

@Entity(tableName = "dictionary_words")
data class DictionaryWord(
    @PrimaryKey val word: String,
    val definition: String,
    @ColumnInfo(defaultValue = "0") val inPractice: Boolean = false
)

@Dao
interface DictionaryWordDao {
    @Query("SELECT * FROM dictionary_words WHERE word = :word")
    suspend fun findWord(word: String): DictionaryWord?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun cacheWord(entry: DictionaryWord)

    @Query("UPDATE dictionary_words SET inPractice = 1 WHERE word = :word")
    suspend fun addToPractice(word: String)

    @Query("SELECT * FROM dictionary_words WHERE inPractice = 1 ORDER BY word")
    fun observePracticeWords(): Flow<List<DictionaryWord>>
}

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE dictionary_words (
                word TEXT NOT NULL PRIMARY KEY,
                definition TEXT NOT NULL,
                inPractice INTEGER NOT NULL DEFAULT 0
            )
            """.trimIndent()
        )
    }
}

@Database(
    entities = [ReviewRecord::class, DictionaryWord::class],
    version = 2,
    exportSchema = false
)
abstract class ReviewDatabase : RoomDatabase() {
    abstract fun reviewDao(): ReviewDao
    abstract fun dictionaryWordDao(): DictionaryWordDao
}
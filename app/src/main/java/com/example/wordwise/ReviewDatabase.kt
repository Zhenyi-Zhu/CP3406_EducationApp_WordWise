package com.example.wordwise

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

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
}

@Database(
    entities = [ReviewRecord::class],
    version = 1,
    exportSchema = false
)
abstract class ReviewDatabase : RoomDatabase() {
    abstract fun reviewDao(): ReviewDao
}
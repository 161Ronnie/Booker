package com.booker.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {

    @Query("SELECT * FROM books WHERE userId = :userId ORDER BY addedAt DESC")
    fun observeAll(userId: String): Flow<List<BookEntity>>

    @Query(
        "SELECT * FROM books WHERE userId = :userId AND lastReadAt IS NOT NULL AND status != 'COMPLETED' " +
            "ORDER BY lastReadAt DESC LIMIT :limit",
    )
    fun observeContinueReading(userId: String, limit: Int): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE id = :id")
    fun observeById(id: String): Flow<BookEntity?>

    @Query("SELECT * FROM books WHERE id = :id")
    suspend fun getById(id: String): BookEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(book: BookEntity)

    /** Saving progress also moves a "want to read" book to "reading". */
    @Query(
        "UPDATE books SET position = :position, positionOffset = :offset, progressPercent = :percent, " +
            "lastReadAt = :now, status = CASE WHEN status = 'WANT_TO_READ' THEN 'READING' ELSE status END " +
            "WHERE id = :id",
    )
    suspend fun updateProgress(id: String, position: Int, offset: Float, percent: Float, now: Long)

    @Query("UPDATE books SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: String, status: String)

    @Query("UPDATE books SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun updateFavorite(id: String, isFavorite: Boolean)

    @Query("DELETE FROM books WHERE id = :id")
    suspend fun deleteById(id: String)
}

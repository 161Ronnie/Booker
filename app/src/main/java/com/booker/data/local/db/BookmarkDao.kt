package com.booker.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {

    @Query("SELECT * FROM bookmarks WHERE bookId = :bookId ORDER BY position ASC, positionOffset ASC")
    fun observeForBook(bookId: String): Flow<List<BookmarkEntity>>

    @Query("SELECT COUNT(*) FROM bookmarks WHERE bookId = :bookId AND position = :position")
    suspend fun countAt(bookId: String, position: Int): Int

    @Query("DELETE FROM bookmarks WHERE bookId = :bookId AND position = :position")
    suspend fun deleteAt(bookId: String, position: Int)

    @Insert
    suspend fun insert(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE id = :id")
    suspend fun deleteById(id: String)
}

package com.booker.data.local.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "bookmarks",
    foreignKeys = [
        ForeignKey(
            entity = BookEntity::class,
            parentColumns = ["id"],
            childColumns = ["bookId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("bookId"), Index("userId")],
)
data class BookmarkEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val bookId: String,
    val position: Int,
    val positionOffset: Float,
    val label: String,
    val createdAt: Long,
)

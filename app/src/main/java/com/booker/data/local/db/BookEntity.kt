package com.booker.data.local.db

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "books", indices = [Index("userId")])
data class BookEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val author: String,
    val format: String,
    val filePath: String,
    val coverPath: String?,
    val totalUnits: Int,
    val addedAt: Long,
    val status: String,
    val isFavorite: Boolean,
    val position: Int,
    val positionOffset: Float,
    val progressPercent: Float,
    val lastReadAt: Long?,
)

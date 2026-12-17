package com.booker.data.local.db

import com.booker.domain.model.Book
import com.booker.domain.model.BookFormat
import com.booker.domain.model.Bookmark
import com.booker.domain.model.ReadingStatus

fun BookEntity.toDomain() = Book(
    id = id,
    title = title,
    author = author,
    format = BookFormat.fromName(format),
    filePath = filePath,
    coverPath = coverPath,
    totalUnits = totalUnits,
    addedAtMillis = addedAt,
    status = ReadingStatus.fromName(status),
    isFavorite = isFavorite,
    position = position,
    positionOffset = positionOffset,
    progressPercent = progressPercent,
    lastReadAtMillis = lastReadAt,
)

fun Book.toEntity(userId: String) = BookEntity(
    id = id,
    userId = userId,
    title = title,
    author = author,
    format = format.name,
    filePath = filePath,
    coverPath = coverPath,
    totalUnits = totalUnits,
    addedAt = addedAtMillis,
    status = status.name,
    isFavorite = isFavorite,
    position = position,
    positionOffset = positionOffset,
    progressPercent = progressPercent,
    lastReadAt = lastReadAtMillis,
)

fun BookmarkEntity.toDomain() = Bookmark(
    id = id,
    bookId = bookId,
    position = position,
    positionOffset = positionOffset,
    label = label,
    createdAtMillis = createdAt,
)

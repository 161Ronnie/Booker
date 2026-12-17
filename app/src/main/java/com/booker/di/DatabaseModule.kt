package com.booker.di

import android.content.Context
import androidx.room.Room
import com.booker.data.local.db.BookDao
import com.booker.data.local.db.BookerDatabase
import com.booker.data.local.db.BookmarkDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): BookerDatabase =
        Room.databaseBuilder(context, BookerDatabase::class.java, "booker.db").build()

    @Provides
    fun provideBookDao(database: BookerDatabase): BookDao = database.bookDao()

    @Provides
    fun provideBookmarkDao(database: BookerDatabase): BookmarkDao = database.bookmarkDao()
}

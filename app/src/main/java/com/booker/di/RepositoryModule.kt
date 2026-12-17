package com.booker.di

import com.booker.data.repository.AuthRepositoryImpl
import com.booker.data.repository.BookRepositoryImpl
import com.booker.data.repository.BookmarkRepositoryImpl
import com.booker.data.repository.PreferencesRepositoryImpl
import com.booker.data.repository.UserProfileRepositoryImpl
import com.booker.domain.repository.AuthRepository
import com.booker.domain.repository.BookRepository
import com.booker.domain.repository.BookmarkRepository
import com.booker.domain.repository.PreferencesRepository
import com.booker.domain.repository.UserProfileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: AuthRepositoryImpl): AuthRepository

    @Binds
    @Singleton
    abstract fun bindUserProfileRepository(impl: UserProfileRepositoryImpl): UserProfileRepository

    @Binds
    @Singleton
    abstract fun bindBookRepository(impl: BookRepositoryImpl): BookRepository

    @Binds
    @Singleton
    abstract fun bindBookmarkRepository(impl: BookmarkRepositoryImpl): BookmarkRepository
}

package com.geekdroid.infinitenewsreader.di

import com.geekdroid.infinitenewsreader.data.local.NewsDatabase
import com.geekdroid.infinitenewsreader.data.remote.api.NewsApiService
import com.geekdroid.infinitenewsreader.data.repository.NewsRepositoryImpl
import com.geekdroid.infinitenewsreader.domain.repository.NewsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideNewsRepository(
        apiService: NewsApiService,
        database: NewsDatabase
    ): NewsRepository= NewsRepositoryImpl(apiService, database)
}
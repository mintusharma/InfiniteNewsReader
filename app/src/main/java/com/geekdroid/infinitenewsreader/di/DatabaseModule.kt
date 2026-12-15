package com.geekdroid.infinitenewsreader.di

import android.content.Context
import androidx.room.Room
import com.geekdroid.infinitenewsreader.data.local.NewsDatabase
import com.geekdroid.infinitenewsreader.util.Constants.NEWS_DB_NAME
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
    fun provideNewsDatabase(
        @ApplicationContext context: Context
    ): NewsDatabase=
        Room.databaseBuilder(context, NewsDatabase::class.java,NEWS_DB_NAME)
            .fallbackToDestructiveMigration()
            .build()
}
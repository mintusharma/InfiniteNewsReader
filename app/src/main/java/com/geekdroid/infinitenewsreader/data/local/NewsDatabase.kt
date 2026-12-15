package com.geekdroid.infinitenewsreader.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.geekdroid.infinitenewsreader.data.local.dao.NewsDao
import com.geekdroid.infinitenewsreader.data.local.dao.RemoteKeysDao
import com.geekdroid.infinitenewsreader.data.local.entity.ArticleEntity
import com.geekdroid.infinitenewsreader.data.local.entity.RemoteKeysEntity


@Database(
    entities = [ArticleEntity::class, RemoteKeysEntity::class],
    version = 1,
    exportSchema = false
)
abstract class NewsDatabase: RoomDatabase() {

    abstract fun newsDao(): NewsDao

    abstract fun remoteKeyDao(): RemoteKeysDao

}
package com.geekdroid.infinitenewsreader.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// Stores next/prev page keys for each article in the Paging3 RemoteMediator
@Entity(tableName = "remote_keys")
data class RemoteKeysEntity(
    @PrimaryKey val articleUrl: String,
    val prevKey: Int?,
    val currentPage: Int,
    val nextKey: Int?,
    val createdAt: Long = System.currentTimeMillis()
)
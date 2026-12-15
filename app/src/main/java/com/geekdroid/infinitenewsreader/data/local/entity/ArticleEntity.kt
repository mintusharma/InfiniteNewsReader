package com.geekdroid.infinitenewsreader.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "articles")
data class ArticleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val author: String?,
    val content: String?,
    val description: String?,
    val publishedAt: String,
    val source: String?,
    val title: String,
    val url: String,
    val urlToImage: String?,
    val category: String // Used to separate cached data per category
)
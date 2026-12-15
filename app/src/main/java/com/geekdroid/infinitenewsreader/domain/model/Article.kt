package com.geekdroid.infinitenewsreader.domain.model

data class Article(
    val id: Int = 0,
    val author: String?,
    val content: String?,
    val description: String?,
    val publishedAt: String,
    val source: String?,
    val title: String,
    val url: String,
    val urlToImage: String?,
    val category: String
)
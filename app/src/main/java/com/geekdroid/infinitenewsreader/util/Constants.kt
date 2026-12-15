package com.geekdroid.infinitenewsreader.util


object Constants {
    const val BASE_URL = "https://newsapi.org/v2/"
    const val NEWS_DB_NAME = "news_database"
    const val NETWORK_PAGE_SIZE = 10
    const val STARTING_PAGE_INDEX = 1

    val CATEGORIES = listOf(
        "general", "business", "technology",
        "entertainment", "health", "science", "sports"
    )
}
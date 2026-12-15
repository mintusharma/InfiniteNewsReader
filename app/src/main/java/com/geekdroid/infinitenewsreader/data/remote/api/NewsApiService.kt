package com.geekdroid.infinitenewsreader.data.remote.api

import com.geekdroid.infinitenewsreader.data.remote.dto.NewsResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApiService {

    @GET("top-headlines")
    suspend fun getTopHeadlines(
        @Query("category") category: String,
        @Query("page")     page: Int,
        @Query("pageSize") pageSize: Int,
        @Query("apiKey")   apiKey: String,
        @Query("language") language: String = "en"
    ): NewsResponse
}
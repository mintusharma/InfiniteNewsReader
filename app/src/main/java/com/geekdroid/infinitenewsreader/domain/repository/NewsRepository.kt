package com.geekdroid.infinitenewsreader.domain.repository

import androidx.paging.PagingData
import com.geekdroid.infinitenewsreader.domain.model.Article
import kotlinx.coroutines.flow.Flow

interface NewsRepository {

    fun getNews(category:String): Flow<PagingData<Article>>
}
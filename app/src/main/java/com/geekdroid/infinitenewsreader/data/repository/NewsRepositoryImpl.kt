package com.geekdroid.infinitenewsreader.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.geekdroid.infinitenewsreader.data.local.NewsDatabase
import com.geekdroid.infinitenewsreader.data.mappers.toDomain
import com.geekdroid.infinitenewsreader.data.remote.api.NewsApiService
import com.geekdroid.infinitenewsreader.data.remote.mediator.NewsRemoteMediator
import com.geekdroid.infinitenewsreader.domain.model.Article
import com.geekdroid.infinitenewsreader.domain.repository.NewsRepository
import com.geekdroid.infinitenewsreader.util.Constants.NETWORK_PAGE_SIZE
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

@OptIn(ExperimentalPagingApi::class)
class NewsRepositoryImpl @Inject constructor(
    private val apiService: NewsApiService,
    private val database: NewsDatabase
) : NewsRepository {
    override fun getNews(category: String): Flow<PagingData<Article>> {
        return Pager(
            config = PagingConfig(
                pageSize = NETWORK_PAGE_SIZE,
                prefetchDistance = 3, // prefetch 3 items ahead
                enablePlaceholders = false
                ),
            remoteMediator = NewsRemoteMediator(
                category = category,
                apiService = apiService,
                database = database

            ),
            pagingSourceFactory = {
                database.newsDao().getArticlesByCategory(category) // Room as the single source of truth
            }
        ).flow.map {pagingData->
            pagingData.map {  // Entity → Domain Model
                it.toDomain()
            }
        }
    }
}
package com.geekdroid.infinitenewsreader.data.remote.mediator

import android.os.Build
import android.telephony.mbms.MbmsErrors
import androidx.paging.ExperimentalPagingApi
import androidx.paging.LoadType
import androidx.paging.PagingState
import androidx.paging.RemoteMediator
import androidx.room.Database
import androidx.room.withTransaction
import coil.network.HttpException
import com.geekdroid.infinitenewsreader.BuildConfig
import com.geekdroid.infinitenewsreader.data.local.NewsDatabase
import com.geekdroid.infinitenewsreader.data.local.entity.ArticleEntity
import com.geekdroid.infinitenewsreader.data.local.entity.RemoteKeysEntity
import com.geekdroid.infinitenewsreader.data.mappers.toEntity
import com.geekdroid.infinitenewsreader.data.remote.api.NewsApiService
import com.geekdroid.infinitenewsreader.util.Constants.STARTING_PAGE_INDEX
import com.google.gson.internal.GsonBuildConfig
import okio.IOException

@OptIn(ExperimentalPagingApi::class)
class NewsRemoteMediator(
    private val category: String,
    private val apiService: NewsApiService,
    private val database: NewsDatabase
) : RemoteMediator<Int, ArticleEntity>(){

    private val newsDao= database.newsDao()
    private val remoteKeyDao= database.remoteKeyDao()

    override suspend fun initialize(): InitializeAction {
        //Cache is valid for 30 mins, after that force full refresh
        val lastCreateAt= remoteKeyDao.getLastRemotePage()?: return InitializeAction.LAUNCH_INITIAL_REFRESH
        val cacheTimeout= 30L * 60 * 1000 // 30 min in ms

        return if (System.currentTimeMillis() - lastCreateAt < cacheTimeout){
            InitializeAction.SKIP_INITIAL_REFRESH
        }else{
            InitializeAction.LAUNCH_INITIAL_REFRESH
        }
    }

    override suspend fun load(
        loadType: LoadType,
        state: PagingState<Int, ArticleEntity>
    ): MediatorResult {
        val page = when(loadType){

            LoadType.REFRESH -> {
                val remoteKeys= getRemoteKeyCloseToCurrentPosition(state)
                remoteKeys?.nextKey?.minus(1)?:STARTING_PAGE_INDEX
            }

            LoadType.PREPEND -> {
                val remoteKeys= getRemoteKeyForFirstItem(state)
                val prevKey = remoteKeys?.prevKey?: return MediatorResult.Success(
                    endOfPaginationReached = remoteKeys !=null
                )
                prevKey
            }

            LoadType.APPEND -> {
                val remoteKeys= getRemoteKeyForLastItem(state)
                val nextKey = remoteKeys?.nextKey?: return MediatorResult.Success(
                    endOfPaginationReached = remoteKeys !=null
                )
                nextKey
            }

        }
        return try {
            val response = apiService.getTopHeadlines(
                category = category,
                page = page,
                pageSize = state.config.pageSize,
                apiKey = BuildConfig.NEWS_API_KEY
            )

            val articles = response.articles
            val endOfPagination= articles.isEmpty()|| ( page * state.config.pageSize) >= response.totalResults

            database.withTransaction {
                if(loadType== LoadType.REFRESH){
                    remoteKeyDao.clearAllRemoteKeys()
                    newsDao.clearArticlesByCategory(category)
                }

                val prevKey= if(page==STARTING_PAGE_INDEX) null else page-1
                val nextKey= if(endOfPagination)null else page+1

                val entities= articles.map {
                    it.toEntity(category)
                }
                val keys = articles.map {dto->
                    RemoteKeysEntity(
                        articleUrl = dto.url,
                        prevKey = prevKey,
                        currentPage = page,
                        nextKey = nextKey
                    )
                }

                newsDao.insertArticles(entities)
                remoteKeyDao.insertRemoteKeys(keys)
            }

            MediatorResult.Success(endOfPaginationReached = endOfPagination)
        }catch (e: IOException){
            MediatorResult.Error(e)

        }catch (e: HttpException){
            MediatorResult.Error(e)
        }
    }

    private suspend fun getRemoteKeyCloseToCurrentPosition(
        state: PagingState<Int, ArticleEntity>
    ): RemoteKeysEntity?{
        return state.anchorPosition?.let { position->
            state.closestItemToPosition(position)?.url?.let { url->
                remoteKeyDao.getRemoteKeysByArticleUrl(url)

            }
        }
    }

    private suspend fun getRemoteKeyForFirstItem(
        state: PagingState<Int, ArticleEntity>
    ): RemoteKeysEntity? {
        return state.pages.firstOrNull{
            it.data.isNotEmpty()
        }?.data?.firstOrNull()?.let { remoteKeyDao.getRemoteKeysByArticleUrl(it.url) }
    }

    private suspend fun getRemoteKeyForLastItem(
        state: PagingState<Int, ArticleEntity>
    ): RemoteKeysEntity? {
        return state.pages.lastOrNull{
            it.data.isNotEmpty()
        }?.data?.lastOrNull()?.let { remoteKeyDao.getRemoteKeysByArticleUrl(it.url) }
    }
}


package com.geekdroid.infinitenewsreader.domain.usecase

import androidx.paging.PagingData
import com.geekdroid.infinitenewsreader.domain.model.Article
import com.geekdroid.infinitenewsreader.domain.repository.NewsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetNewsUseCase @Inject constructor(
    private val newsRepository: NewsRepository
) {

    operator fun invoke(category: String): Flow<PagingData<Article>>{
        return newsRepository.getNews(category)
    }
}
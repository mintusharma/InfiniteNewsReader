package com.geekdroid.infinitenewsreader.data.local.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.geekdroid.infinitenewsreader.data.local.entity.ArticleEntity
import com.geekdroid.infinitenewsreader.domain.model.Article

@Dao
interface NewsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticles(article: List<ArticleEntity>)

    //PagingSource is returned directly - Room + Paging3 integration
    @Query("Select * from articles where category = :category order by id asc")
    fun getArticlesByCategory(category: String): PagingSource<Int, ArticleEntity>

    @Query("Delete from articles where category = :category")
    suspend fun clearArticlesByCategory(category: String)

}
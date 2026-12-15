package com.geekdroid.infinitenewsreader.data.mappers

import com.geekdroid.infinitenewsreader.data.local.entity.ArticleEntity
import com.geekdroid.infinitenewsreader.data.remote.dto.ArticleDto
import com.geekdroid.infinitenewsreader.domain.model.Article

//Network DTO -> Room Entity
fun ArticleDto.toEntity(category: String) = ArticleEntity(

    author=author,
    content = content,
    description = description,
    publishedAt = publishedAt,
    source = source?.name,
    title = title ?: "No Title",
    url = url,
    urlToImage = urlToImage,
    category = category

)

//Room Entity -> Domain Model

fun ArticleEntity.toDomain()= Article(
    id=id,
    author=author,
    content = content,
    description = description,
    publishedAt = publishedAt,
    source = source,
    title = title,
    url = url,
    urlToImage = urlToImage,
    category = category
)
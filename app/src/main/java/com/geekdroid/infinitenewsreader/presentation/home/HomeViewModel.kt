package com.geekdroid.infinitenewsreader.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.geekdroid.infinitenewsreader.domain.model.Article
import com.geekdroid.infinitenewsreader.domain.repository.NewsRepository
import com.geekdroid.infinitenewsreader.domain.usecase.GetNewsUseCase
import com.geekdroid.infinitenewsreader.util.Constants.CATEGORIES
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getNewsUseCase: GetNewsUseCase
) : ViewModel() {

    private val _selectCategory= MutableStateFlow(CATEGORIES.first())
    val selectedCategory: StateFlow<String> = _selectCategory.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val newsFlow: Flow<PagingData<Article>> = _selectCategory
        .flatMapLatest { category->
            getNewsUseCase(category)
        }
        .cachedIn(viewModelScope) // ← survives recompositions & config changes

    fun onCategorySelected(category: String) {
        _selectCategory.value = category
    }

}
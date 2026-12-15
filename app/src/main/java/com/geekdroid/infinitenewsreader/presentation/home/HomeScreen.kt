package com.geekdroid.infinitenewsreader.presentation.home

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.geekdroid.infinitenewsreader.domain.model.Article
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.paging.LoadState
import com.geekdroid.infinitenewsreader.presentation.components.CategoryChip
import com.geekdroid.infinitenewsreader.presentation.components.ErrorView
import com.geekdroid.infinitenewsreader.presentation.components.ShimmerNewsCard
import com.geekdroid.infinitenewsreader.presentation.theme.NewsAccent
import com.geekdroid.infinitenewsreader.util.Constants.CATEGORIES

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    onArticleClick: (Article) -> Unit,
    viewModel: HomeViewModel= hiltViewModel()
) {

    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val newsItems: LazyPagingItems<Article> = viewModel.newsFlow.collectAsLazyPagingItems()

    Scaffold(containerColor = Color(0xFF0F0F0F)) {_->

        Column(modifier = Modifier.fillMaxSize()) {

            // ── App Bar ───────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text       = "NewsShorts",
                    fontWeight = FontWeight.Bold,
                    fontSize   = 26.sp,
                    color      = Color.White
                )
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = NewsAccent.copy(alpha = 0.15f)
                ) {
                    Text(
                        text     = "LIVE",
                        color    = NewsAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }


            // ── Category Chips ────────────────────────────────────
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                items(CATEGORIES) { category ->
                    CategoryChip(
                        label      = category,
                        isSelected = category == selectedCategory,
                        onClick    = { viewModel.onCategorySelected(category) }
                    )
                }
            }

            // ── Main Content ──────────────────────────────────────
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    // Initial loading
                    newsItems.loadState.refresh is LoadState.Loading -> {
                        ShimmerNewsCard()
                    }
                    // Initial load error
                    newsItems.loadState.refresh is LoadState.Error -> {
                        val error = newsItems.loadState.refresh as LoadState.Error
                        ErrorView(
                            message = error.error.localizedMessage ?: "Something went wrong",
                            onRetry = { newsItems.retry() }
                        )
                    }
                    // Data available
                    newsItems.itemCount > 0 -> {
                        val pagerState = rememberPagerState(pageCount = { newsItems.itemCount })

                        VerticalPager(
                            state    = pagerState,
                            modifier = Modifier.fillMaxSize()
                        ) { page ->
                            newsItems[page]?.let { article ->
                                NewsCard(
                                    article        = article,
                                    onReadMoreClick = onArticleClick,
                                    modifier        = Modifier.fillMaxSize()
                                )
                            }

                            // Trigger next page load when near end
                            if (page >= newsItems.itemCount - 3) {
                                LaunchedEffect(page) {
                                    // Paging3 handles this automatically via PagingConfig.prefetchDistance
                                    // This is just a visual indicator trigger
                                }
                            }
                        }

                        // Append loading indicator
                        if (newsItems.loadState.append is LoadState.Loading) {
                            LinearProgressIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.BottomCenter),
                                color = NewsAccent
                            )
                        }

                        // Append error
                        if (newsItems.loadState.append is LoadState.Error) {
                            val error = newsItems.loadState.append as LoadState.Error
                            Snackbar(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .align(Alignment.BottomCenter),
                                action = {
                                    TextButton(onClick = { newsItems.retry() }) {
                                        Text("Retry", color = NewsAccent)
                                    }
                                }
                            ) {
                                Text(error.error.localizedMessage ?: "Load error")
                            }
                        }
                    }
                }
            }
        }
    }
}
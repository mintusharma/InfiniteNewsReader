package com.geekdroid.infinitenewsreader

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.geekdroid.infinitenewsreader.presentation.detail.DetailScreen
import com.geekdroid.infinitenewsreader.presentation.home.HomeScreen
import com.geekdroid.infinitenewsreader.presentation.theme.NewsShortsTheme
import com.geekdroid.infinitenewsreader.ui.theme.InfiniteNewsReaderTheme
import dagger.hilt.android.AndroidEntryPoint
import java.net.URLDecoder
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NewsShortsTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "home"
                ) {
                    composable("home") {
                        HomeScreen(
                            onArticleClick = { article ->
                                val encodedUrl   = URLEncoder.encode(article.url, StandardCharsets.UTF_8.toString())
                                val encodedTitle = URLEncoder.encode(article.title, StandardCharsets.UTF_8.toString())
                                navController.navigate("detail/$encodedUrl/$encodedTitle")
                            }
                        )
                    }
                    composable(
                        route = "detail/{url}/{title}",
                        arguments = listOf(
                            navArgument("url")   { type = NavType.StringType },
                            navArgument("title") { type = NavType.StringType }
                        )
                    ) { backStack ->
                        val url   = URLDecoder.decode(backStack.arguments?.getString("url")   ?: "", StandardCharsets.UTF_8.toString())
                        val title = URLDecoder.decode(backStack.arguments?.getString("title") ?: "", StandardCharsets.UTF_8.toString())
                        DetailScreen(url = url, title = title, onBack = { navController.popBackStack() })
                    }
                }
            }
        }
    }
}

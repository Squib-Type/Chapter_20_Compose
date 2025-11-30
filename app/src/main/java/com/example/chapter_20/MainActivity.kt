package com.example.chapter_20

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = "photoGallery"
                    ) {
                        composable("photoGallery") {
                            PhotoGalleryScreen(
                                onPhotoClicked = { photoURL, photoTitle ->
                                    val encodedURL = Uri.encode(photoURL)
                                    val encodedTitle = Uri.encode(photoTitle)
                                    navController.navigate("photoSingle/$encodedURL/$encodedTitle")
                                }
                            )
                        }
                        composable(
                            route = "photoSingle/{photoURL}/{photoTitle}",
                            arguments = listOf(
                                navArgument("photoURL") {
                                    type = NavType.StringType
                                    nullable = true
                                },
                                navArgument("photoTitle") {
                                    type = NavType.StringType
                                    nullable = true
                                }
                            )
                        ) { backStackEntry ->
                            val photoURL = backStackEntry.arguments?.getString("photoURL")?.let {
                                Uri.decode(it)
                            }
                            val photoTitle = backStackEntry.arguments?.getString("photoTitle")?.let {
                                Uri.decode(it)
                            }
                            PhotoSingleScreen(photoURL = photoURL, photoTitle = photoTitle)
                        }
                    }
                }
            }
        }
    }
}
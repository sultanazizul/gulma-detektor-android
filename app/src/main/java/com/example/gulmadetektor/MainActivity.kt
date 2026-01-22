package com.example.gulmadetektor

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.gulmadetektor.ui.navigation.Screen
import com.example.gulmadetektor.ui.screens.*
import com.example.gulmadetektor.ui.theme.GulmaDetektorTheme
import com.example.gulmadetektor.ui.theme.GulmaDetektorTheme
import com.example.gulmadetektor.ui.theme.PrimaryGreen
import com.example.gulmadetektor.data.repository.WeedRepository

class MainActivity : ComponentActivity() {
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        isPermissionGranted.value = isGranted
    }

    private val isPermissionGranted = mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GulmaDetektorTheme {
                if (isPermissionGranted.value) {
                    MainApp()
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Membutuhkan izin kamera")
                    }
                    LaunchedEffect(Unit) {
                        requestPermissionLauncher.launch(Manifest.permission.CAMERA)
                    }
                }
            }
        }
    }
}

@Composable
fun MainApp() {
    val repository = remember { WeedRepository() }
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            // Hide bottom bar on specific screens if needed, mostly shown.
            // But HTML shows bottom bar on "Rekomendasi Penanganan".
            // Let's assume screens: Home, Article, Chatbot, Profile show it.
            // Camera screen has its own bottom bar in HTML or is full screen.
            // Wait, WeedDetectionScreen has its OWN bottom bar implementation in my code!
            // I should remove the scaffold bottom bar for Camera Screen.
            if (currentRoute != Screen.Camera.route) {
                NavigationBar(
                    containerColor = Color.White,
                    modifier = Modifier.height(80.dp)
                ) {
                    val items = listOf(
                        Screen.Home,
                        Screen.Article,
                        Screen.Camera,
                        Screen.Chatbot,
                        Screen.History
                    )
                    
                    items.forEach { screen ->
                        val isSelected = currentRoute == screen.route
                        val isCamera = screen == Screen.Camera
                        
                        NavigationBarItem(
                            selected = isSelected,
                            onClick = {
                                if (isSelected) return@NavigationBarItem
                                
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                if (isCamera) {
                                     // Placeholder for floating button, handled by Scaffold FAB or custom layout?
                                     // In HTML navigation, camera is just an item.
                                     // Let's use standard icon for now, customized.
                                     Icon(Icons.Default.PhotoCamera, contentDescription = "Camera", tint = PrimaryGreen) 
                                } else {
                                     Icon(screen.icon!!, contentDescription = screen.title)
                                }
                            },
                            label = { 
                                Text(
                                    screen.title ?: "", 
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal,
                                    color = if (isSelected) PrimaryGreen else Color.Gray
                                ) 
                            },
                            colors = NavigationBarItemDefaults.colors(
                                indicatorColor = Color.Transparent, // No pill indicator
                                selectedIconColor = PrimaryGreen,
                                unselectedIconColor = Color.Gray,
                                selectedTextColor = PrimaryGreen,
                                unselectedTextColor = Color.Gray
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) { HomeScreen(navController, repository) }
            composable(Screen.Article.route) { EducationScreen(navController, repository) }
            composable(Screen.Camera.route) { 
                // Camera screen handles its own system bars/padding or fits in.
                // My existing WeedDetectionScreen implementation has systemBarsPadding() and a custom bottom bar.
                // I should refactor WeedDetectionScreen to NOT have a bottom bar, OR be full screen.
                // Since I hide the Scaffold bottom bar for Camera route, WeedDetectionScreen takes over.
                WeedDetectionScreen(navController) 
            }
            composable(Screen.Chatbot.route) { ChatbotScreen(navController) }
            composable(Screen.History.route) { HistoryScreen(navController) }
            composable(Screen.DetectionResult.route) { backStackEntry ->
                val label = backStackEntry.arguments?.getString("label") ?: "Unknown"
                val confidence = backStackEntry.arguments?.getString("confidence") ?: "0%"
                val imageUri = backStackEntry.arguments?.getString("imageUri") ?: ""
                DetectionResultScreen(navController, label, confidence, imageUri, repository)
            }
            composable(Screen.WeedDetail.route) { backStackEntry ->
                val weedId = backStackEntry.arguments?.getString("weedId")?.toIntOrNull() ?: 0
                WeedDetailScreen(navController, weedId, repository)
            }
            composable(Screen.AllWeeds.route) {
                AllWeedsScreen(navController, repository)
            }
            composable(Screen.ArticleDetail.route) { backStackEntry ->
                val articleId = backStackEntry.arguments?.getString("articleId")?.toIntOrNull() ?: 0
                ArticleDetailScreen(navController, articleId, repository)
            }
        }
    }
}
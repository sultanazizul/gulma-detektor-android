package com.example.gulmadetektor.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String? = null, val icon: ImageVector? = null) {
    object Home : Screen("home", "Home", Icons.Default.Home)
    object Article : Screen("article", "Artikel", Icons.Default.Article)
    object Camera : Screen("camera", "Kamera", Icons.Default.PhotoCamera)
    object Chatbot : Screen("chatbot", "Chatbot", Icons.Default.SmartToy)
    object History : Screen("history", "Riwayat", Icons.Default.History)
    
    // Non-bottom bar screens
    object Recommendation : Screen("recommendation")
    object DetectionResult : Screen("detection_result/{label}/{confidence}?imageUri={imageUri}", "Hasil Deteksi") {
        fun createRoute(label: String, confidence: String, imageUri: String) = 
            "detection_result/$label/$confidence?imageUri=$imageUri"
    }
    
    object WeedDetail : Screen("weed_detail/{weedId}", "Detail Gulma") {
        fun createRoute(weedId: Int) = "weed_detail/$weedId"
    }
    
    object AllWeeds : Screen("all_weeds", "Semua Gulma")
    
    object ArticleDetail : Screen("article_detail/{articleId}", "Detail Artikel") {
        fun createRoute(articleId: Int) = "article_detail/$articleId"
    }
}

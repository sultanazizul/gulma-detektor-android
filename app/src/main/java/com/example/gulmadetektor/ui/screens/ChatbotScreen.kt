package com.example.gulmadetektor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.gulmadetektor.data.GeminiHelper
import com.example.gulmadetektor.ui.theme.BackgroundLight
import com.example.gulmadetektor.ui.theme.PrimaryGreen
import kotlinx.coroutines.launch

@Composable
fun ChatbotScreen(navController: NavController) {
    // Please replace with the actual API Key provided securely or via BuildConfig
    val apiKey = "AIzaSyDErvyO62OANq60cUFnXe2nyVABx6MjKuA" 
    val geminiHelper = remember { GeminiHelper(apiKey) }
    val messages by geminiHelper.messages.collectAsState()
    val isLoading by geminiHelper.isLoading.collectAsState()
    
    var inputText by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
    ) {
        // App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White.copy(alpha = 0.8f))
                .padding(top = 48.dp, bottom = 16.dp, start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { navController.popBackStack() }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.ArrowBackIosNew, contentDescription = "Back", tint = Color(0xFF0d3d1e))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Asisten WeedGuard",
                    color = Color(0xFF0d3d1e),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier
                        .size(8.dp)
                        .background(PrimaryGreen, CircleShape))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Online", fontSize = 12.sp, color = PrimaryGreen, fontWeight = FontWeight.Medium)
                }
            }
        }

        Divider(color = Color.LightGray.copy(alpha = 0.5f))

        // Chat Area
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            reverseLayout = false
        ) {

            
            items(messages) { message ->
                if (message.isUser) {
                    UserMessage(message.text, message.timestamp)
                } else {
                    BotMessage(message.text, message.timestamp)
                }
            }
            
            if (isLoading) {
                item {
                    Row(modifier = Modifier.padding(start = 42.dp)) {
                        Text("Gemini sedang mengetik...", fontSize = 12.sp, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic, color = Color.Gray)
                    }
                }
            }
        }

        // Input Area
        Column(
            modifier = Modifier
                .background(Color.White)
                .padding(bottom = 100.dp) // Bottom nav space
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                
                TextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp),
                    placeholder = { Text("Tanya tentang gulma...", color = Color.Gray) },
                    shape = RoundedCornerShape(24.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.LightGray.copy(alpha = 0.2f),
                        unfocusedContainerColor = Color.LightGray.copy(alpha = 0.2f),
                        disabledContainerColor = Color.LightGray.copy(alpha = 0.2f),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                IconButton(
                    onClick = {
                        if (inputText.isNotBlank()) {
                            scope.launch {
                                geminiHelper.sendMessage(inputText)
                                inputText = ""
                            }
                        }
                    },
                    modifier = Modifier
                        .background(Color(0xFFf97316), CircleShape) // Accent Orange
                        .size(40.dp)
                ) {
                    Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun BotMessage(text: String, time: String) {
    Row(
        modifier = Modifier.fillMaxWidth(0.85f),
        verticalAlignment = Alignment.Bottom
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(PrimaryGreen, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.SmartToy, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text("Bot WeedGuard", fontSize = 11.sp, color = PrimaryGreen, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 4.dp, bottom = 2.dp))
            Box(
                modifier = Modifier
                    .background(
                        Color(0xFF0d3d1e), // Forest Green
                        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomEnd = 16.dp)
                    )
                    .padding(12.dp)
            ) {
                Text(text, color = Color.White, fontSize = 15.sp)
            }
            Text(time, fontSize = 10.sp, color = Color.Gray, modifier = Modifier.padding(start = 4.dp, top = 2.dp))
        }
    }
}

@Composable
fun UserMessage(text: String, time: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End
    ) {
        Column(
            horizontalAlignment = Alignment.End,
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            Box(
                modifier = Modifier
                    .background(
                        PrimaryGreen,
                        RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp)
                    )
                    .padding(12.dp)
            ) {
                Text(text, color = Color.White, fontSize = 15.sp)
            }
        }
    }
}


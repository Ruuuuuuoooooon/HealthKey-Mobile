package com.example.healthkey.presentation.consumer.nutriguide

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Hub
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val NutriBlue = Color(0xFF1565C0)
private val BotBubbleColor = Color(0xFFF0F4FF)

data class NutriMessage(
    val text: String,
    val isFromBot: Boolean,
    val hasQuickReplies: Boolean = false
)

enum class UserProfile(val label: String) {
    NORMAL("Normal Person"),
    DIABETIC("Diabetic Patient"),
    ATHLETE("Athlete"),
    PREGNANT("Pregnant"),
    ELDERLY("Elderly")
}

class NutriGuideScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        var messageText by remember { mutableStateOf("") }
        var selectedProfile by remember { mutableStateOf(UserProfile.NORMAL) }
        var showProfileMenu by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()

        val chatMessages = remember {
            mutableStateListOf(
                NutriMessage("Hello! I'm NutriGuide. How can I help you today?", true, true),
            )
        }

        fun getRuleBasedResponse(input: String, profile: UserProfile): String {
            val q = input.lowercase()
            val p = profile.label.lowercase()
            return when {
                "breakfast" in q && "diabet" in p -> "Try oats with almonds and cactus pear — low glycemic and filling"
                "breakfast" in q && "athlete" in p -> "Complex carbs: oats with banana and almond butter before training"
                "breakfast" in q -> "A balanced breakfast: oats, eggs or legumes, and seasonal fruit"
                "protein" in q -> "Local protein sources: chickpeas, lentils, almonds — all available from Tunisian farmers"
                "iron" in q || "anemia" in q -> "Iron-rich foods: spinach, dates, lentils. Pair with vitamin C for better absorption"
                "snack" in q && "athlete" in p -> "Dates and almonds — fast energy and healthy fats from Tunisian farms"
                "snack" in q -> "Healthy snacks: handful of almonds, fresh fruit, or a small portion of dates"
                "weight" in q || "obesity" in q -> "High fiber low calorie foods: carrots, cucumbers, lettuce, chickpeas"
                "heart" in q -> "Mediterranean diet: olive oil, vegetables, fish, legumes. Local options: olives from Sfax, tomatoes from Nabeul"
                else -> "For balanced nutrition focus on seasonal local Tunisian produce: tomatoes, peppers, leafy greens, olives and whole grains"
            }
        }

        fun handleSend(text: String) {
            val trimmed = text.trim()
            if (trimmed.isBlank()) return
            chatMessages.add(NutriMessage(trimmed, false))
            messageText = ""
            scope.launch {
                delay(600)
                chatMessages.add(
                    NutriMessage(getRuleBasedResponse(trimmed, selectedProfile), true)
                )
            }
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.2f))
                                    .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Hub, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("NutriGuide AI", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                Text("Powered by HealthKey", fontSize = 11.sp, color = Color.White.copy(alpha = 0.7f))
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = NutriBlue)
                )
            },
            bottomBar = {
                NutriInputBar(
                    value = messageText,
                    onValueChange = { messageText = it },
                    onSend = { handleSend(messageText) }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Color.White)
            ) {
                ExposedDropdownMenuBox(
                    expanded = showProfileMenu,
                    onExpandedChange = { showProfileMenu = !showProfileMenu },
                    modifier = Modifier.padding(16.dp),
                ) {
                    OutlinedTextField(
                        value = selectedProfile.label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Profile") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = showProfileMenu)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        shape = RoundedCornerShape(12.dp),
                    )
                    ExposedDropdownMenu(
                        expanded = showProfileMenu,
                        onDismissRequest = { showProfileMenu = false },
                    ) {
                        UserProfile.entries.forEach { profile ->
                            DropdownMenuItem(
                                text = { Text(profile.label) },
                                onClick = {
                                    selectedProfile = profile
                                    showProfileMenu = false
                                },
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(chatMessages) { message ->
                        NutriBubble(message, onQuickReply = { handleSend(it) })
                    }
                }
            }
        }
    }

    @Composable
    private fun NutriBubble(message: NutriMessage, onQuickReply: (String) -> Unit) {
        val bubbleColor = if (message.isFromBot) BotBubbleColor else NutriBlue
        val textColor = if (message.isFromBot) Color.Black else Color.White
        val shape = if (message.isFromBot) {
            RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 2.dp, bottomEnd = 16.dp)
        } else {
            RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 16.dp, bottomEnd = 2.dp)
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = if (message.isFromBot) Alignment.Start else Alignment.End
        ) {
            Surface(
                color = bubbleColor,
                shape = shape,
                modifier = Modifier.widthIn(max = 300.dp)
            ) {
                Text(
                    text = message.text,
                    color = textColor,
                    fontSize = 15.sp,
                    modifier = Modifier.padding(12.dp)
                )
            }
            
            if (message.isFromBot && message.hasQuickReplies) {
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val replies = listOf(
                        "What to eat for breakfast?",
                        "Best protein sources",
                        "Iron-rich foods",
                        "Snack ideas",
                    )
                    items(replies) { reply ->
                        SuggestionChip(
                            onClick = { onQuickReply(reply) },
                            label = { Text(reply, fontSize = 12.sp) },
                            shape = RoundedCornerShape(16.dp),
                            colors = SuggestionChipDefaults.suggestionChipColors(
                                containerColor = Color.White,
                                labelColor = NutriBlue
                            ),
                            border = SuggestionChipDefaults.suggestionChipBorder(
                                borderColor = NutriBlue,
                                enabled = true
                            )
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun NutriInputBar(value: String, onValueChange: (String) -> Unit, onSend: () -> Unit) {
        Surface(
            color = Color.White,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .navigationBarsPadding()
                    .imePadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    placeholder = { Text("Ask NutriGuide...", fontSize = 14.sp) },
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.LightGray,
                        unfocusedBorderColor = Color(0xFFF0F0F0)
                    )
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                IconButton(
                    onClick = onSend,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(NutriBlue)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Send",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

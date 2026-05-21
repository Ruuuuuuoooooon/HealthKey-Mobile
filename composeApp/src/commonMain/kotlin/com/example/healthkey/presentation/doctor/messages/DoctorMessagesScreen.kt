package com.example.healthkey.presentation.doctor.messages

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.example.healthkey.presentation.doctor.chat.DoctorChatScreen

private val DoctorBlue = Color(0xFF1565C0)

private data class ConversationPreview(
    val name: String,
    val lastMessage: String,
    val time: String,
    val avatarColor: Color,
)

private val conversations = listOf(
    ConversationPreview("Ahmed Ben Salem", "Much better! Less fatigue...",   "9:30 AM",   Color(0xFFBBDEFB)),
    ConversationPreview("Fatma Trabelsi",  "My BP is still high...",         "8:15 AM",   Color(0xFFC8E6C9)),
    ConversationPreview("Mohamed Nouri",   "I feel more tired lately...",    "Yesterday", Color(0xFFFFF9C4)),
    ConversationPreview("Sonia Khelifi",   "Can I change my diet?",          "Yesterday", Color(0xFFF8BBD0)),
    ConversationPreview("Omar Riahi",      "Chest pain yesterday...",        "Mon",       Color(0xFFFFCCBC)),
    ConversationPreview("Mariem Hajji",    "Thank you doctor!",              "Sun",       Color(0xFFD1C4E9)),
)

class DoctorMessagesScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Messages", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = DoctorBlue,
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                )
            },
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.surface),
            ) {
                items(conversations) { conv ->
                    ConversationRow(
                        conversation = conv,
                        onClick = { navigator.push(DoctorChatScreen()) },
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }

    @Composable
    private fun ConversationRow(conversation: ConversationPreview, onClick: () -> Unit) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(conversation.avatarColor),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = conversation.name.initials(),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = conversation.name,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = conversation.lastMessage,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = conversation.time,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private fun String.initials(): String {
    val parts = trim().split(' ').filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> (parts[0].first().toString() + parts[1].first().toString()).uppercase()
    }
}

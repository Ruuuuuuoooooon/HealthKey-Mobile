package com.example.healthkey.presentation.consumer.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.example.healthkey.core.i18n.Greetings
import com.example.healthkey.core.i18n.LocalLanguage
import com.example.healthkey.data.model.FakeData
import com.example.healthkey.data.model.Product
import com.example.healthkey.data.repository.FirebaseAuthRepository
import com.example.healthkey.presentation.athlete.home.AthleteHomeScreen
import com.example.healthkey.presentation.consumer.nutriguide.NutriGuideScreen
import com.example.healthkey.presentation.consumer.products.ConsumerProductsScreen
import com.example.healthkey.presentation.doctor.chat.DoctorChatScreen
import com.example.healthkey.presentation.shared.components.HeaderAvatar
import com.example.healthkey.presentation.shared.profile.ProfileScreen

private val ConsumerGreen = Color(0xFF1B4332)
private val ConsumerGreenLight = Color(0xFFE8F5E9)
private val PatientBlue = Color(0xFF1565C0)
private val OrganicBg = Color(0xFFE8F5E9)
private val OrganicText = Color(0xFF2E7D32)
private val TagBg = Color(0xFFF0F4FF)

private enum class ConsumerProfile(val label: String, val subtitle: String) {
    NORMAL("Normal Person", "Eat well, every day"),
    PATIENT("Patient", "Health-led nutrition"),
    ATHLETE("Athlete", "Fuel for performance"),
}

class ConsumerHomeScreen(private val userName: String = "Sana") : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val currentUser = remember { FirebaseAuthRepository() }.currentUser()
        val initialProfile = when (currentUser?.profileType) {
            "ATHLETE" -> ConsumerProfile.ATHLETE
            "PATIENT" -> ConsumerProfile.PATIENT
            else -> ConsumerProfile.NORMAL
        }
        var selectedProfile by remember { mutableStateOf(initialProfile) }
        val recommended = remember { FakeData.products.take(4) }

        Scaffold(
            containerColor = Color.White,
            bottomBar = {
                ConsumerBottomNavBar(
                    onProductsClick = { navigator.push(ConsumerProductsScreen()) },
                    onNutriGuideClick = { navigator.push(NutriGuideScreen()) },
                )
            },
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Color.White),
            ) {
                item { HeaderSection(userName, selectedProfile) }
                item {
                    ProfileSelector(
                        selected = selectedProfile,
                        onSelect = { type -> selectedProfile = type },
                    )
                }

                if (selectedProfile == ConsumerProfile.ATHLETE) {
                    item {
                        Button(
                            onClick = { navigator.push(AthleteHomeScreen()) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(52.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ConsumerGreen),
                        ) {
                            Text("Switch to Athlete view", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }

                if (selectedProfile == ConsumerProfile.PATIENT && currentUser?.assignedDoctorId?.isNotEmpty() == true) {
                    item {
                        Button(
                            onClick = { navigator.push(DoctorChatScreen()) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(52.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = PatientBlue),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Chat with Dr.", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }

                item {
                    Text(
                        text = "Recommended for you",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
                    )
                }

                items(recommended) { product ->
                    ProductCard(product)
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }

    @Composable
    private fun HeaderSection(name: String, profile: ConsumerProfile) {
        val navigator = LocalNavigator.currentOrThrow
        val user = remember { FirebaseAuthRepository() }.currentUser()
        val firstName = user?.firstName?.takeIf { it.isNotBlank() } ?: name
        val initials = listOfNotNull(user?.firstName?.firstOrNull(), user?.lastName?.firstOrNull())
            .joinToString("") { it.uppercaseChar().toString() }
            .ifEmpty { firstName.firstOrNull()?.uppercaseChar()?.toString() ?: "?" }
        val lang = user?.language?.takeIf { it.isNotBlank() } ?: LocalLanguage.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ConsumerGreen)
                .padding(24.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HeaderAvatar(
                    photoUrl = user?.profilePhotoUrl.orEmpty(),
                    initials = initials,
                )
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(Greetings.hello(lang, firstName), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(profile.subtitle, color = Color.White.copy(alpha = 0.7f), fontSize = 13.sp)
                }
                IconButton(onClick = { navigator.push(ProfileScreen()) }) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = Color.White,
                    )
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun ProfileSelector(selected: ConsumerProfile, onSelect: (ConsumerProfile) -> Unit) {
        Column(modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)) {
            Text(
                text = "I am a…",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.DarkGray,
                modifier = Modifier.padding(start = 16.dp, bottom = 10.dp),
            )
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(ConsumerProfile.entries.toList()) { type ->
                    val isSelected = type == selected
                    Surface(
                        onClick = { onSelect(type) },
                        color = if (isSelected) ConsumerGreen else Color.White,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(width = 1.dp, color = ConsumerGreen),
                    ) {
                        Text(
                            text = type.label,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else ConsumerGreen,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun ProductCard(product: Product) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFEEEEEE)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(product.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text(product.region, fontSize = 12.sp, color = Color.Gray)
                    }
                    Text(
                        text = "${product.price} TND/kg",
                        color = ConsumerGreen,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(Modifier.height(12.dp))

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(color = TagBg, shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = product.nutritionalTag,
                            color = PatientBlue,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    if (product.organic) {
                        Surface(color = OrganicBg, shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = "Organic",
                                color = OrganicText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun ConsumerBottomNavBar(
        onProductsClick: () -> Unit,
        onNutriGuideClick: () -> Unit,
    ) {
        NavigationBar(containerColor = Color.White, tonalElevation = 8.dp) {
            data class NavTab(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val isActive: Boolean, val onClick: () -> Unit)
            val tabs = listOf(
                NavTab("Home",       Icons.Default.Home,        true,  { }),
                NavTab("Products",   Icons.Default.Storefront,  false, onProductsClick),
                NavTab("NutriGuide", Icons.Default.AutoAwesome, false, onNutriGuideClick),
            )
            tabs.forEach { tab ->
                NavigationBarItem(
                    selected = tab.isActive,
                    onClick = tab.onClick,
                    icon = {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (tab.isActive) ConsumerGreen else Color.Gray,
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            color = if (tab.isActive) ConsumerGreen else Color.Gray,
                            fontSize = 12.sp,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = ConsumerGreenLight),
                )
            }
        }
    }
}

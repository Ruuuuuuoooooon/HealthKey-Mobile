package com.example.healthkey.presentation.farmer.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Grass
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Public
import androidx.compose.runtime.*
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
import com.example.healthkey.core.i18n.Greetings
import com.example.healthkey.core.i18n.LocalLanguage
import com.example.healthkey.data.repository.FirebaseAuthRepository
import com.example.healthkey.presentation.farmer.crops.FarmerCropsScreen
import com.example.healthkey.presentation.farmer.earth2.Earth2Screen
import com.example.healthkey.presentation.farmer.market.FarmerMarketScreen
import com.example.healthkey.presentation.shared.components.HeaderAvatar
import com.example.healthkey.presentation.shared.profile.ProfileScreen

private val DarkGreen = Color(0xFF1B4332)
private val SeasonGreen = Color(0xFF4CAF50)
private val SoonAmber = Color(0xFFFFB300)

data class CropData(
    val name: String,
    val weight: String,
    val price: String,
    val progress: Float,
    val isComingSoon: Boolean
)

class FarmerHomeScreen(private val userName: String = "Mohamed Khelifi") : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val crops = listOf(
            CropData("Tomatoes", "450kg", "1.8 TND/kg", 0.72f, false),
            CropData("Clementines", "280kg", "2.4 TND/kg", 0.45f, false),
            CropData("Artichokes", "120kg", "3.2 TND/kg", 0.25f, true)
        )

        Scaffold(
            bottomBar = { FarmerBottomNavBar() }
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Color(0xFFF8F9FA))
            ) {
                item { HeaderSection() }
                
                item {
                    Text(
                        text = "My Crops",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                items(crops) { crop ->
                    CropCard(crop)
                }
                
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }

    @Composable
    private fun HeaderSection() {
        val navigator = LocalNavigator.currentOrThrow
        val user = remember { FirebaseAuthRepository() }.currentUser()
        val firstName = user?.firstName?.takeIf { it.isNotBlank() } ?: "Farmer"
        val initials = listOfNotNull(user?.firstName?.firstOrNull(), user?.lastName?.firstOrNull())
            .joinToString("") { it.uppercaseChar().toString() }
            .ifEmpty { "?" }
        val subtitle = listOf(user?.farmName.orEmpty(), user?.region.orEmpty())
            .filter { it.isNotBlank() }
            .joinToString(" · ")
            .ifEmpty { "Tunisian farms" }
        val lang = user?.language?.takeIf { it.isNotBlank() } ?: LocalLanguage.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(DarkGreen)
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeaderAvatar(
                    photoUrl = user?.profilePhotoUrl.orEmpty(),
                    initials = initials,
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = Greetings.goodMorning(lang, firstName),
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 14.sp
                    )
                }

                IconButton(onClick = { navigator.push(ProfileScreen()) }) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatBox(modifier = Modifier.weight(1f), label = "Crops", value = "3")
                StatBox(modifier = Modifier.weight(1f), label = "Stock", value = "850kg")
                StatBox(modifier = Modifier.weight(1f), label = "Organic", value = "✓")
            }
        }
    }

    @Composable
    private fun StatBox(modifier: Modifier, label: String, value: String) {
        Column(
            modifier = modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White.copy(alpha = 0.1f))
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
            Text(text = value, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }

    @Composable
    private fun CropCard(crop: CropData) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = crop.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    
                    Surface(
                        color = if (crop.isComingSoon) SoonAmber.copy(alpha = 0.1f) else SeasonGreen.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (crop.isComingSoon) "Coming Soon" else "In Season",
                            color = if (crop.isComingSoon) SoonAmber else SeasonGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = crop.weight, fontSize = 14.sp, color = Color.Gray)
                    Text(text = crop.price, fontSize = 14.sp, color = DarkGreen, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = { crop.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = if (crop.isComingSoon) SoonAmber else DarkGreen,
                    trackColor = Color(0xFFEEEEEE)
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${(crop.progress * 100).toInt()}% Ready",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }

    @Composable
    private fun FarmerBottomNavBar() {
        val navigator = LocalNavigator.currentOrThrow
        NavigationBar(
            containerColor = Color.White,
            tonalElevation = 8.dp
        ) {
            val items = listOf(
                Triple("Home", Icons.Default.Home, true),
                Triple("Crops", Icons.Default.Grass, false),
                Triple("Market", Icons.Default.Storefront, false),
                Triple("Earth2", Icons.Default.Public, false)
            )

            items.forEach { (label, icon, isActive) ->
                NavigationBarItem(
                    selected = isActive,
                    onClick = {
                        when (label) {
                            "Crops"  -> navigator.push(FarmerMarketScreen())
                            "Market" -> navigator.push(FarmerCropsScreen())
                            "Earth2" -> navigator.push(Earth2Screen())
                        }
                    },
                    icon = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (isActive) {
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
                                        .clip(CircleShape)
                                        .background(SeasonGreen)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (isActive) DarkGreen else Color.Gray
                            )
                        }
                    },
                    label = {
                        Text(
                            text = label,
                            color = if (isActive) DarkGreen else Color.Gray,
                            fontSize = 12.sp
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = Color.Transparent
                    )
                )
            }
        }
    }
}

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
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.healthkey.core.AppLanguage
import com.example.healthkey.core.LocalAppLanguage
import com.example.healthkey.core.i18n.Greetings
import healthkey.composeapp.generated.resources.Res
import healthkey.composeapp.generated.resources.coming_soon
import healthkey.composeapp.generated.resources.crops
import healthkey.composeapp.generated.resources.home
import healthkey.composeapp.generated.resources.in_season
import healthkey.composeapp.generated.resources.market
import healthkey.composeapp.generated.resources.my_crops
import org.jetbrains.compose.resources.stringResource
import com.example.healthkey.data.repository.FirebaseAuthRepository
import com.example.healthkey.core.search.SearchScreen
import com.example.healthkey.presentation.farmer.crops.FarmerCropsScreen
import com.example.healthkey.presentation.farmer.earth2.Earth2Screen
import com.example.healthkey.presentation.farmer.market.FarmerMarketScreen
import com.example.healthkey.presentation.farmer.orders.FarmerOrdersScreen
import com.example.healthkey.presentation.shared.components.HeaderAvatar
import com.example.healthkey.presentation.shared.profile.ProfileScreen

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
        val lang = LocalAppLanguage.current
        val isRtl = lang == AppLanguage.ARABIC
        val crops = listOf(
            CropData("Tomatoes", "450kg", "1.8 TND/kg", 0.72f, false),
            CropData("Clementines", "280kg", "2.4 TND/kg", 0.45f, false),
            CropData("Artichokes", "120kg", "3.2 TND/kg", 0.25f, true)
        )

        CompositionLocalProvider(LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
            Scaffold(
                bottomBar = { FarmerBottomNavBar(lang) }
            ) { paddingValues ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    item { HeaderSection(lang) }

                    item {
                        Text(
                            text = stringResource(Res.string.my_crops),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(16.dp)
                        )
                    }

                    items(crops) { crop ->
                        CropCard(crop, lang)
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }
            }
        }
    }

    @Composable
    private fun HeaderSection(lang: AppLanguage) {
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
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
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
                        text = Greetings.goodMorning(lang.code, firstName),
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                        fontSize = 14.sp
                    )
                }

                IconButton(onClick = { navigator.push(SearchScreen()) }) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
                IconButton(onClick = { navigator.push(ProfileScreen()) }) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = MaterialTheme.colorScheme.onPrimary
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
                .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.1f))
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.6f), fontSize = 12.sp)
            Text(text = value, color = MaterialTheme.colorScheme.onPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }

    @Composable
    private fun CropCard(crop: CropData, lang: AppLanguage) {
        val inSeason = stringResource(Res.string.in_season)
        val comingSoon = stringResource(Res.string.coming_soon)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Surface(
                        color = if (crop.isComingSoon) SoonAmber.copy(alpha = 0.1f) else SeasonGreen.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = if (crop.isComingSoon) comingSoon else inSeason,
                            color = if (crop.isComingSoon) SoonAmber else SeasonGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(text = crop.weight, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(text = crop.price, fontSize = 14.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(12.dp))

                LinearProgressIndicator(
                    progress = { crop.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = if (crop.isComingSoon) SoonAmber else MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.outlineVariant
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${(crop.progress * 100).toInt()}% Ready",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }

    @Composable
    private fun FarmerBottomNavBar(lang: AppLanguage) {
        val navigator = LocalNavigator.currentOrThrow
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            data class FarmerNavItem(
                val key: String,
                val label: String,
                val icon: androidx.compose.ui.graphics.vector.ImageVector,
                val isActive: Boolean,
            )
            val items = listOf(
                FarmerNavItem("Home", stringResource(Res.string.home), Icons.Default.Home, true),
                FarmerNavItem("Crops", stringResource(Res.string.crops), Icons.Default.Grass, false),
                FarmerNavItem("Market", stringResource(Res.string.market), Icons.Default.Storefront, false),
                FarmerNavItem("Orders", "Orders", Icons.Default.Receipt, false),
                FarmerNavItem("Earth2", "Earth2", Icons.Default.Public, false),
            )

            items.forEach { item ->
                NavigationBarItem(
                    selected = item.isActive,
                    onClick = {
                        when (item.key) {
                            "Crops"  -> navigator.push(FarmerMarketScreen())
                            "Market" -> navigator.push(FarmerCropsScreen())
                            "Orders" -> navigator.push(FarmerOrdersScreen())
                            "Earth2" -> navigator.push(Earth2Screen())
                        }
                    },
                    icon = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            if (item.isActive) {
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
                                        .clip(CircleShape)
                                        .background(SeasonGreen)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                            }
                            Icon(
                                imageVector = item.icon,
                                contentDescription = item.label,
                                tint = if (item.isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    label = {
                        Text(
                            text = item.label,
                            color = if (item.isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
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

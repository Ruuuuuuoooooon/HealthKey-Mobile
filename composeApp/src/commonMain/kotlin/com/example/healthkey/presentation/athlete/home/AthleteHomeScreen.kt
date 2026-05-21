package com.example.healthkey.presentation.athlete.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.AutoAwesome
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
import healthkey.composeapp.generated.resources.find_products
import healthkey.composeapp.generated.resources.home
import healthkey.composeapp.generated.resources.nutrition
import healthkey.composeapp.generated.resources.recovery_foods
import org.jetbrains.compose.resources.stringResource
import com.example.healthkey.data.repository.FirebaseAuthRepository
import com.example.healthkey.presentation.athlete.wellness.WellnessScreen
import com.example.healthkey.presentation.consumer.nutriguide.NutriGuideScreen
import com.example.healthkey.presentation.consumer.products.ConsumerProductsScreen
import com.example.healthkey.presentation.shared.components.HeaderAvatar
import com.example.healthkey.presentation.shared.profile.ProfileScreen

private val AthleteTeal = Color(0xFF00695C)
private val DarkTeal = Color(0xFF004D40)
private val LightTeal = Color(0xFF4DB6AC)
private val RecoveryBlue = Color(0xFF2196F3)
private val TagBlueBg = Color(0xFFE3F2FD)
private val RecoveryGreen = Color(0xFF2E7D32)
private val TagGreenBg = Color(0xFFE8F5E9)

data class RecoveryFood(
    val title: String,
    val description: String,
    val tag: String,
    val tagColor: Color = RecoveryBlue,
    val tagBg: Color = TagBlueBg,
)

class AthleteHomeScreen(private val userName: String = "Khalil Mansouri") : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val lang = LocalAppLanguage.current
        val isRtl = lang == AppLanguage.ARABIC
        val navigator = LocalNavigator.currentOrThrow
        val recoveryFoods = listOf(
            RecoveryFood("Dates + Almonds", "Quick energy · Tozeur + Sfax", "Post-workout"),
            RecoveryFood("Chickpea bowl", "Plant protein · certified organic", "Protein"),
            RecoveryFood(
                title = "Clementines",
                description = "Vitamin C · antioxidants · Nabeul",
                tag = "Recovery",
                tagColor = RecoveryGreen,
                tagBg = TagGreenBg,
            ),
        )

        CompositionLocalProvider(LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { },
                    navigationIcon = {
                        if (navigator.canPop) {
                            IconButton(onClick = { navigator.pop() }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White,
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.secondary),
                )
            },
            bottomBar = { AthleteBottomNavBar(lang) }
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
                        text = stringResource(Res.string.recovery_foods),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                items(recoveryFoods) { food ->
                    RecoveryFoodCard(food)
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
        val firstName = user?.firstName?.takeIf { it.isNotBlank() } ?: "Athlete"
        val initials = listOfNotNull(user?.firstName?.firstOrNull(), user?.lastName?.firstOrNull())
            .joinToString("") { it.uppercaseChar().toString() }
            .ifEmpty { "?" }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.secondary)
                .padding(bottom = 24.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeaderAvatar(
                    photoUrl = user?.profilePhotoUrl.orEmpty(),
                    initials = initials,
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = Greetings.readyToPerform(lang.code, firstName),
                        color = MaterialTheme.colorScheme.onSecondary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Athlete · Endurance",
                        color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.7f),
                        fontSize = 14.sp
                    )
                }

                IconButton(onClick = { navigator.push(ProfileScreen()) }) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = MaterialTheme.colorScheme.onSecondary
                    )
                }
            }

            NutritionGoalCard()
        }
    }

    @Composable
    private fun NutritionGoalCard() {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "Today's nutrition goal",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f),
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "2800 kcal · 140g protein · 320g carbs",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )

                Spacer(modifier = Modifier.height(16.dp))

                LinearProgressIndicator(
                    progress = { 0.58f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.primary, // Using primary for high contrast
                    trackColor = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.15f)
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "58% reached today",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    @Composable
    private fun RecoveryFoodCard(food: RecoveryFood) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = food.title,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = food.description,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                
                Surface(
                    color = food.tagColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = food.tag,
                        color = food.tagColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }

    @Composable
    private fun AthleteBottomNavBar(lang: AppLanguage) {
        val navigator = LocalNavigator.currentOrThrow
        val nutritionLabel = stringResource(Res.string.nutrition)
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            data class AthleteNavItem(
                val key: String,
                val label: String,
                val icon: androidx.compose.ui.graphics.vector.ImageVector,
                val isActive: Boolean,
            )
            val items = listOf(
                AthleteNavItem("Home", stringResource(Res.string.home), Icons.Default.Home, true),
                AthleteNavItem("Nutrition", nutritionLabel, Icons.Default.RestaurantMenu, false),
                AthleteNavItem("Products", stringResource(Res.string.find_products), Icons.Default.ShoppingBag, false),
                AthleteNavItem("AI Guide", "AI Guide", Icons.Default.AutoAwesome, false),
            )

            items.forEach { item ->
                NavigationBarItem(
                    selected = item.isActive,
                    onClick = {
                        when (item.key) {
                            "Nutrition" -> navigator.push(WellnessScreen())
                            "Products"  -> navigator.push(ConsumerProductsScreen())
                            "AI Guide"  -> navigator.push(NutriGuideScreen())
                            else        -> { }
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = if (item.isActive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    label = {
                        Text(
                            text = item.label,
                            color = if (item.isActive) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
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

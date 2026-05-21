package com.example.healthkey.presentation.consumer.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.MonitorHeart
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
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
import healthkey.composeapp.generated.resources.recommended
import org.jetbrains.compose.resources.stringResource
import com.example.healthkey.core.search.SearchScreen
import com.example.healthkey.data.model.DietPlan
import com.example.healthkey.data.model.FakeData
import com.example.healthkey.data.model.Product
import com.example.healthkey.data.repository.FirebaseAuthRepository
import com.example.healthkey.data.repository.FirestoreRepository
import com.example.healthkey.presentation.consumer.appointments.AppointmentRequestScreen
import com.example.healthkey.presentation.consumer.dietplan.DietPlanScreen
import com.example.healthkey.presentation.consumer.health.HealthMetricsScreen
import com.example.healthkey.presentation.consumer.medication.MedicationScreen
import com.example.healthkey.presentation.consumer.nutriguide.NutriGuideScreen
import com.example.healthkey.presentation.consumer.products.ConsumerProductsScreen
import com.example.healthkey.presentation.doctor.chat.DoctorChatScreen
import com.example.healthkey.presentation.shared.components.HeaderAvatar
import com.example.healthkey.presentation.shared.profile.ProfileScreen

private val OrganicGreen = Color(0xFF2E7D32)

class ConsumerHomeScreen(private val userName: String = "Sana") : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val lang = LocalAppLanguage.current
        val isRtl = lang == AppLanguage.ARABIC
        val navigator = LocalNavigator.currentOrThrow
        val firestore = remember { FirestoreRepository() }
        val currentUser = remember { FirebaseAuthRepository() }.currentUser()
        val isPatient = currentUser?.profileType == "PATIENT"
        val recommended = remember { FakeData.products.take(4) }
        var activePlan by remember { mutableStateOf<DietPlan?>(null) }

        LaunchedEffect(currentUser?.uid, isPatient) {
            val uid = currentUser?.uid
            activePlan = if (isPatient && !uid.isNullOrBlank()) {
                firestore.getPatientDietPlan(uid)
            } else null
        }

        CompositionLocalProvider(LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                ConsumerBottomNavBar(
                    lang = lang,
                    onProductsClick = { navigator.push(ConsumerProductsScreen()) },
                    onNutriGuideClick = { navigator.push(NutriGuideScreen()) },
                )
            },
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background),
            ) {
                item { HeaderSection(userName, isPatient = isPatient, lang = lang) }

                if (isPatient && currentUser.assignedDoctorId.isNotEmpty()) {
                    item { Spacer(Modifier.height(12.dp)) }
                    item {
                        Button(
                            onClick = { navigator.push(DoctorChatScreen()) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .height(52.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Chat,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Chat with Dr.", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiary)
                        }
                    }
                    item { Spacer(Modifier.height(8.dp)) }
                }

                if (isPatient) {
                    item {
                        PatientQuickActions(
                            onBook = { navigator.push(AppointmentRequestScreen()) },
                            onMetrics = { navigator.push(HealthMetricsScreen()) },
                            onMeds = { navigator.push(MedicationScreen()) },
                            onDiet = { navigator.push(DietPlanScreen()) },
                        )
                    }
                    activePlan?.let { plan ->
                        item { ActiveDietPlanCard(plan) { navigator.push(DietPlanScreen()) } }
                    }
                }

                item {
                    Text(
                        text = stringResource(Res.string.recommended),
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
    }

    @Composable
    private fun HeaderSection(name: String, isPatient: Boolean, lang: AppLanguage) {
        val navigator = LocalNavigator.currentOrThrow
        val user = remember { FirebaseAuthRepository() }.currentUser()
        val firstName = user?.firstName?.takeIf { it.isNotBlank() } ?: name
        val initials = listOfNotNull(user?.firstName?.firstOrNull(), user?.lastName?.firstOrNull())
            .joinToString("") { it.uppercaseChar().toString() }
            .ifEmpty { firstName.firstOrNull()?.uppercaseChar()?.toString() ?: "?" }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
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
                    Text(Greetings.hello(lang.code, firstName), color = MaterialTheme.colorScheme.onPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (isPatient) "Health-led nutrition" else "Eat well, every day",
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                        fontSize = 13.sp,
                    )
                }
                IconButton(onClick = { navigator.push(SearchScreen()) }) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
                IconButton(onClick = { navigator.push(ProfileScreen()) }) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }
        }
    }

    @Composable
    private fun PatientQuickActions(
        onBook: () -> Unit,
        onMetrics: () -> Unit,
        onMeds: () -> Unit,
        onDiet: () -> Unit,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            QuickActionTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.CalendarMonth,
                label = "Book",
                onClick = onBook,
            )
            QuickActionTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.MonitorHeart,
                label = "Metrics",
                onClick = onMetrics,
            )
            QuickActionTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Medication,
                label = "Meds",
                onClick = onMeds,
            )
            QuickActionTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.RestaurantMenu,
                label = "Diet",
                onClick = onDiet,
            )
        }
    }

    @Composable
    private fun QuickActionTile(
        modifier: Modifier,
        icon: ImageVector,
        label: String,
        onClick: () -> Unit,
    ) {
        Surface(
            onClick = onClick,
            modifier = modifier.height(72.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(icon, contentDescription = label, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                Spacer(Modifier.height(2.dp))
                Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onPrimaryContainer, fontWeight = FontWeight.Bold)
            }
        }
    }

    @Composable
    private fun ActiveDietPlanCard(plan: DietPlan, onView: () -> Unit) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.2f)),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.MedicalServices,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(plan.planName.ifBlank { "Active Diet Plan" }, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                }
                if (plan.meals.any { it.isNotBlank() }) {
                    Text(
                        plan.meals.filter { it.isNotBlank() }.joinToString(" · ").take(80),
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (plan.restrictions.isNotEmpty()) {
                    Text(
                        "Restrictions: ${plan.restrictions.joinToString(", ")}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
                TextButton(onClick = onView, contentPadding = PaddingValues(horizontal = 0.dp)) {
                    Text("View Full Plan", color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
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
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(product.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                        Text(product.region, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        text = "${product.price} TND/kg",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(Modifier.height(12.dp))

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp)) {
                        Text(
                            text = product.nutritionalTag,
                            color = MaterialTheme.colorScheme.tertiary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                    if (product.organic) {
                        Surface(color = OrganicGreen.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp)) {
                            Text(
                                text = "Organic",
                                color = OrganicGreen,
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
        lang: AppLanguage,
        onProductsClick: () -> Unit,
        onNutriGuideClick: () -> Unit,
    ) {
        NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 8.dp) {
            data class NavTab(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector, val isActive: Boolean, val onClick: () -> Unit)
            val tabs = listOf(
                NavTab(stringResource(Res.string.home),          Icons.Default.Home,        true,  { }),
                NavTab(stringResource(Res.string.find_products), Icons.Default.Storefront, false, onProductsClick),
                NavTab("NutriGuide",              Icons.Default.AutoAwesome, false, onNutriGuideClick),
            )
            tabs.forEach { tab ->
                NavigationBarItem(
                    selected = tab.isActive,
                    onClick = tab.onClick,
                    icon = {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (tab.isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    },
                    label = {
                        Text(
                            text = tab.label,
                            color = if (tab.isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = MaterialTheme.colorScheme.primaryContainer),
                )
            }
        }
    }
}

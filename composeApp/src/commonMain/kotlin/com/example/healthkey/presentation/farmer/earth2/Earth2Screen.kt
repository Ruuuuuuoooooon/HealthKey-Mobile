package com.example.healthkey.presentation.farmer.earth2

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
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.runtime.Composable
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
import com.example.healthkey.presentation.farmer.home.FarmerHomeScreen

private val SeasonGreen = Color(0xFF4CAF50)
private val SoonAmber = Color(0xFFFFB300)

data class RecommendedCrop(
    val name: String,
    val description: String,
    val tags: List<String>,
    val tagColor: Color = SeasonGreen
)

class Earth2Screen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val recommendations = listOf(
            RecommendedCrop("Clementines", "Peak harvest: Apr–May", listOf("High demand", "Organic fit")),
            RecommendedCrop("Maltese Lemons", "Ideal soil conditions", listOf("Premium price")),
            RecommendedCrop("Tomatoes", "Watch humidity", listOf("Monitor"), SoonAmber)
        )

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("Earth 2 Advisory", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text("Nabeul · Spring 2026", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
                )
            },
            bottomBar = { FarmerBottomNavBar() }
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 16.dp)
            ) {
                item { Spacer(modifier = Modifier.height(8.dp)) }
                
                item { ClimateSnapshotCard() }

                item {
                    Text(
                        text = "Recommended this season",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                }

                items(recommendations) { crop ->
                    RecommendationCard(crop)
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }

    @Composable
    private fun ClimateSnapshotCard() {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Public, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Climate Snapshot", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                
                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    ClimateItem(Modifier.weight(1f), Icons.Default.Thermostat, "Temp", "21°C")
                    ClimateItem(Modifier.weight(1f), Icons.Default.WaterDrop, "Humidity", "70%")
                }
                
                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    ClimateItem(Modifier.weight(1f), Icons.Default.Warning, "Drought Risk", "Low")
                    ClimateItem(Modifier.weight(1f), Icons.Default.Cloud, "Rainfall", "Good")
                }
            }
        }
    }

    @Composable
    private fun ClimateItem(modifier: Modifier, icon: ImageVector, label: String, value: String) {
        Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }
        }
    }

    @Composable
    private fun RecommendationCard(crop: RecommendedCrop) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(crop.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(crop.description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                
                Spacer(modifier = Modifier.height(12.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    crop.tags.forEach { tag ->
                        Surface(
                            color = crop.tagColor.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = tag,
                                color = crop.tagColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun FarmerBottomNavBar() {
        val navigator = LocalNavigator.currentOrThrow
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            val items = listOf(
                Triple("Home", Icons.Default.Home, false),
                Triple("Crops", Icons.Default.Grass, false),
                Triple("Market", Icons.Default.Storefront, false),
                Triple("Earth2", Icons.Default.Public, true)
            )

            items.forEach { (label, icon, isActive) ->
                NavigationBarItem(
                    selected = isActive,
                    onClick = {
                        when (label) {
                            "Home" -> navigator.pop()
                            else -> { }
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
                                tint = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    label = {
                        Text(
                            text = label,
                            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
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

package com.example.healthkey.presentation.athlete.wellness

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.healthkey.presentation.consumer.nutriguide.NutriGuideScreen

private val AthleteTeal = Color(0xFF00695C)
private val DoneGreen = Color(0xFF4CAF50)
private val NextBlue = Color(0xFF2196F3)
private val LaterGray = Color(0xFF9E9E9E)
private val ProgressTrack = Color(0xFFEEEEEE)
private val DividerColor = Color(0xFFF0F0F0)

private data class Meal(
    val type: String,
    val status: String,
    val statusColor: Color,
    val description: String,
    val kcal: Int,
)

private data class Macro(
    val name: String,
    val current: Int,
    val target: Int,
) {
    val progress: Float get() = current.toFloat() / target.toFloat()
}

class WellnessScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow

        val meals = listOf(
            Meal("Breakfast", "Done",  DoneGreen, "Oats · Almonds · Cactus pear",       420),
            Meal("Lunch",     "Next",  NextBlue,  "Chickpea salad · Olive oil dressing", 680),
            Meal("Dinner",    "Later", LaterGray, "Lentil soup · Whole grain bread",     720),
        )

        val macros = listOf(
            Macro("Carbs",   186, 320),
            Macro("Protein",  82, 140),
            Macro("Fats",     54,  90),
        )

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Wellness Dashboard", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                )
            },
            containerColor = MaterialTheme.colorScheme.background,
        ) { paddingValues ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp),
                contentPadding = PaddingValues(vertical = 16.dp),
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        StatCard(
                            modifier = Modifier.weight(1f),
                            value = "Good",
                            valueColor = DoneGreen,
                            label = "Nutrition score",
                        )
                        StatCard(
                            modifier = Modifier.weight(1f),
                            value = "7d",
                            valueColor = MaterialTheme.colorScheme.onSurface,
                            label = "Streak",
                        )
                    }
                }

                item {
                    Column {
                        Text(
                            text = "Today's meal plan",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(bottom = 12.dp),
                        )
                        meals.forEachIndexed { index, meal ->
                            MealRow(meal)
                            if (index < meals.size - 1) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                )
                            }
                        }
                    }
                }

                item {
                    Column {
                        Text(
                            text = "Macros today",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(bottom = 12.dp),
                        )
                        macros.forEachIndexed { index, macro ->
                            MacroRow(macro)
                            if (index < macros.size - 1) {
                                Spacer(Modifier.height(16.dp))
                            }
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = { navigator.push(NutriGuideScreen()) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = ButtonDefaults.outlinedButtonBorder(enabled = true).copy(width = 1.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.secondary),
                    ) {
                        Text(
                            text = "Ask NutriGuide for alternatives",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun StatCard(modifier: Modifier, value: String, valueColor: Color, label: String) {
        Card(
            modifier = modifier,
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(text = value, color = valueColor, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text(text = label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
            }
        }
    }

    @Composable
    private fun MealRow(meal: Meal) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(text = meal.type, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurface)
                Surface(
                    color = meal.statusColor.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Text(
                        text = meal.status,
                        color = meal.statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = meal.description,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = "${meal.kcal} kcal",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }

    @Composable
    private fun MacroRow(macro: Macro) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(text = macro.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    text = "${macro.current}g / ${macro.target}g",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { macro.progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.secondary,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
            )
        }
    }
}

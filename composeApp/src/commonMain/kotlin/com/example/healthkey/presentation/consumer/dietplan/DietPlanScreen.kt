package com.example.healthkey.presentation.consumer.dietplan

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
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
import com.example.healthkey.data.model.DietPlan
import com.example.healthkey.data.repository.FirebaseAuthRepository
import com.example.healthkey.data.repository.FirestoreRepository

private val Green = Color(0xFF2E7D32)
private val Red = Color(0xFFC62828)
private val DoctorBlue = Color(0xFF1565C0)
private val Bg = Color(0xFFF6F8FB)

private val MealLabels = listOf("Breakfast", "Lunch", "Dinner")

class DietPlanScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val firestore = remember { FirestoreRepository() }
        val auth = remember { FirebaseAuthRepository() }
        val patientId = auth.currentUser()?.uid.orEmpty()

        var plan by remember { mutableStateOf<DietPlan?>(null) }
        var loaded by remember { mutableStateOf(false) }

        LaunchedEffect(patientId) {
            if (patientId.isNotBlank()) plan = firestore.getPatientDietPlan(patientId)
            loaded = true
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("My Diet Plan", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                )
            },
            containerColor = MaterialTheme.colorScheme.surface,
        ) { padding ->
            val p = plan
            when {
                !loaded -> Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center,
                ) { CircularProgressIndicator(color = DoctorBlue) }
                p == null -> Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center,
                ) { Text("No active diet plan yet", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                else -> Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text(p.planName.ifBlank { "Diet Plan" }, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    val sub = listOf(p.doctorName, p.createdAt).filter { it.isNotBlank() }.joinToString(" · ")
                    if (sub.isNotBlank()) Text(sub, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

                    Spacer(Modifier.height(8.dp))
                    p.meals.forEachIndexed { i, meal ->
                        if (meal.isNotBlank()) {
                            MealCard(MealLabels.getOrElse(i) { "Meal ${i + 1}" }, meal)
                        }
                    }

                    if (p.restrictions.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text("Restrictions", fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            p.restrictions.forEach { ChipBox(it, Red) }
                        }
                    }

                    if (p.recommendations.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        Text("Recommendations", fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            p.recommendations.forEach { ChipBox(it, Green) }
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun MealCard(label: String, content: String) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(label, fontWeight = FontWeight.Bold, color = DoctorBlue, fontSize = 13.sp)
            Text(content, fontSize = 14.sp)
        }
    }

    @Composable
    private fun ChipBox(text: String, color: Color) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(color.copy(alpha = 0.12f))
                .padding(horizontal = 12.dp, vertical = 6.dp),
        ) {
            Text(text, color = color, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

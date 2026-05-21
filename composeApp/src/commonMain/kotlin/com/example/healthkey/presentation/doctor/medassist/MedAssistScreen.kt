package com.example.healthkey.presentation.doctor.medassist

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.RestaurantMenu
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
import com.example.healthkey.data.model.FakeData
import com.example.healthkey.data.model.HealthMetric
import com.example.healthkey.data.model.Patient
import com.example.healthkey.data.repository.FirebaseAuthRepository
import com.example.healthkey.data.repository.FirestoreRepository
import kotlinx.coroutines.launch

private val DoctorBlue = Color(0xFF1565C0)
private val ScreenBg = Color(0xFFF8F9FA)
private val ChipBg = Color(0xFFE8F5E9)
private val ChipText = Color(0xFF2E7D32)
private val CardBorder = Color(0xFFE0E0E0)
private val RestrictionRed = Color(0xFFC62828)

private val RestrictionOptions = listOf("Gluten free", "Low sugar", "Low sodium", "Low fat", "No nuts")

private data class Brief(
    val lastVisitSummary: String,
    val progression: String,
    val dietAdjustments: List<String>,
    val compatibleProducts: List<String>,
)

class MedAssistScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow

        val scope = rememberCoroutineScope()
        val firestore = remember { FirestoreRepository() }
        val auth = remember { FirebaseAuthRepository() }
        val doctor = auth.currentUser()

        val patients = FakeData.patients
        var selectedPatient by remember { mutableStateOf(patients.first()) }
        var dropdownExpanded by remember { mutableStateOf(false) }
        var brief by remember { mutableStateOf<Brief?>(null) }
        var metrics by remember { mutableStateOf<List<HealthMetric>>(emptyList()) }
        var showDietDialog by remember { mutableStateOf(false) }
        var dietMessage by remember { mutableStateOf<String?>(null) }

        LaunchedEffect(selectedPatient.id) {
            metrics = firestore.getPatientMetrics(selectedPatient.id)
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("MedAssist AI", fontWeight = FontWeight.Bold) },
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = "Patient",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold,
                )

                ExposedDropdownMenuBox(
                    expanded = dropdownExpanded,
                    onExpandedChange = { dropdownExpanded = !dropdownExpanded },
                ) {
                    OutlinedTextField(
                        value = "${selectedPatient.name} · ${selectedPatient.condition}",
                        onValueChange = { },
                        readOnly = true,
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        shape = RoundedCornerShape(12.dp),
                    )
                    ExposedDropdownMenu(
                        expanded = dropdownExpanded,
                        onDismissRequest = { dropdownExpanded = false },
                    ) {
                        patients.forEach { p ->
                            DropdownMenuItem(
                                text = { Text("${p.name} · ${p.condition}") },
                                onClick = {
                                    selectedPatient = p
                                    dropdownExpanded = false
                                    brief = null
                                },
                            )
                        }
                    }
                }

                Button(
                    onClick = { brief = generateBrief(selectedPatient) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DoctorBlue),
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Generate Brief", fontWeight = FontWeight.Bold)
                }

                brief?.let { BriefCard(it) }

                if (brief != null) {
                    Button(
                        onClick = { showDietDialog = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ChipText),
                    ) {
                        Icon(Icons.Default.RestaurantMenu, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Prescribe Diet Plan", fontWeight = FontWeight.Bold)
                    }
                    if (dietMessage != null) {
                        Text(dietMessage!!, fontSize = 12.sp, color = ChipText)
                    }
                }

                if (metrics.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Recent metrics", fontSize = 13.sp, color = DoctorBlue, fontWeight = FontWeight.Bold)
                            metrics.take(5).forEach { m ->
                                Text(
                                    "${m.date}: ${m.weight}kg · BS ${m.bloodSugar} · BP ${m.bloodPressureSystolic}/${m.bloodPressureDiastolic}",
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showDietDialog) {
            PrescribeDietDialog(
                onDismiss = { showDietDialog = false },
                onSubmit = { planName, breakfast, lunch, dinner, restrictions, recommendations ->
                    scope.launch {
                        val plan = DietPlan(
                            patientId = selectedPatient.id,
                            doctorId = doctor?.uid.orEmpty(),
                            doctorName = doctor?.let { "Dr. ${it.firstName} ${it.lastName}".trim() }.orEmpty(),
                            planName = planName,
                            meals = listOf(breakfast, lunch, dinner),
                            restrictions = restrictions,
                            recommendations = if (recommendations.isBlank()) emptyList() else listOf(recommendations),
                            createdAt = "today",
                            active = true,
                        )
                        runCatching {
                            firestore.prescribeDietPlan(plan)
                            firestore.sendNotificationToUser(
                                selectedPatient.id,
                                "Diet plan prescribed",
                                "Your doctor prescribed: $planName",
                            )
                        }.onSuccess {
                            dietMessage = "Plan saved"
                            showDietDialog = false
                        }.onFailure { dietMessage = it.message ?: "Failed to save" }
                    }
                },
            )
        }
    }

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
    @Composable
    private fun PrescribeDietDialog(
        onDismiss: () -> Unit,
        onSubmit: (String, String, String, String, List<String>, String) -> Unit,
    ) {
        var planName by remember { mutableStateOf("") }
        var breakfast by remember { mutableStateOf("") }
        var lunch by remember { mutableStateOf("") }
        var dinner by remember { mutableStateOf("") }
        var restrictions by remember { mutableStateOf<Set<String>>(emptySet()) }
        var recommendations by remember { mutableStateOf("") }
        val canSubmit = planName.isNotBlank()

        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Prescribe Diet Plan", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = planName,
                        onValueChange = { planName = it },
                        label = { Text("Plan name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = breakfast,
                        onValueChange = { breakfast = it },
                        label = { Text("Breakfast") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = lunch,
                        onValueChange = { lunch = it },
                        label = { Text("Lunch") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = dinner,
                        onValueChange = { dinner = it },
                        label = { Text("Dinner") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Text("Restrictions", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        RestrictionOptions.forEach { option ->
                            val sel = option in restrictions
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (sel) RestrictionRed.copy(alpha = 0.12f) else Color.Transparent)
                                    .border(
                                        1.dp,
                                        if (sel) RestrictionRed else Color(0xFFE0E0E0),
                                        RoundedCornerShape(20.dp),
                                    )
                                    .clickable {
                                        restrictions = if (sel) restrictions - option else restrictions + option
                                    }
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                            ) {
                                Text(option, fontSize = 12.sp, color = if (sel) RestrictionRed else MaterialTheme.colorScheme.onSurface)
                            }
                        }
                    }
                    OutlinedTextField(
                        value = recommendations,
                        onValueChange = { recommendations = it },
                        label = { Text("Recommendations") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { onSubmit(planName, breakfast, lunch, dinner, restrictions.toList(), recommendations) },
                    enabled = canSubmit,
                ) { Text("Prescribe", color = DoctorBlue) }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            },
        )
    }

    @Composable
    private fun BriefCard(brief: Brief) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                BriefSection(title = "Last visit summary", body = brief.lastVisitSummary)
                BriefSection(title = "Progression", body = brief.progression)

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Diet adjustments",
                        fontSize = 13.sp,
                        color = DoctorBlue,
                        fontWeight = FontWeight.Bold,
                    )
                    ChipFlow(items = brief.dietAdjustments)
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Compatible local products",
                        fontSize = 13.sp,
                        color = DoctorBlue,
                        fontWeight = FontWeight.Bold,
                    )
                    brief.compatibleProducts.forEach { product ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "•",
                                fontSize = 14.sp,
                                color = DoctorBlue,
                                modifier = Modifier.width(16.dp),
                            )
                            Text(text = product, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun BriefSection(title: String, body: String) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = title,
                fontSize = 13.sp,
                color = DoctorBlue,
                fontWeight = FontWeight.Bold,
            )
            Text(text = body, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
        }
    }

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    private fun ChipFlow(items: List<String>) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items.forEach { item ->
                Surface(
                    color = ChipBg,
                    shape = RoundedCornerShape(20.dp),
                ) {
                    Text(
                        text = item,
                        color = ChipText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }
        }
    }
}

private fun generateBrief(patient: Patient): Brief {
    val lastVisit = "Visit on ${patient.lastVisit}: ${patient.notes}. ${patient.dietPlan}."
    return when (patient.condition) {
        "Diabetes" -> Brief(
            lastVisitSummary = lastVisit,
            progression = "Monitor HbA1c quarterly. Increase fiber, reduce refined carbs.",
            dietAdjustments = listOf("Chickpeas", "Spinach", "Artichokes"),
            compatibleProducts = listOf(
                "Chickpeas (Nabeul cooperative)",
                "Olive oil — extra virgin, Sfax",
                "Whole-wheat couscous",
                "Fresh dates (limited portion)",
            ),
        )
        "Hypertension" -> Brief(
            lastVisitSummary = lastVisit,
            progression = "Monitor BP weekly. DASH diet.",
            dietAdjustments = listOf("Spinach", "Tomatoes", "Artichokes"),
            compatibleProducts = listOf(
                "Fresh spinach (Bizerte)",
                "Bananas",
                "Unsalted olives",
                "Low-sodium goat cheese",
            ),
        )
        "Anemia" -> Brief(
            lastVisitSummary = lastVisit,
            progression = "Check ferritin monthly.",
            dietAdjustments = listOf("Spinach", "Dates", "Lentils with vitamin C"),
            compatibleProducts = listOf(
                "Lentils (Béja)",
                "Citrus fruits — Cap Bon",
                "Beef liver (organic)",
                "Pomegranate",
            ),
        )
        "Obesity" -> Brief(
            lastVisitSummary = lastVisit,
            progression = "Target 0.5kg/week loss.",
            dietAdjustments = listOf("Artichokes", "Lettuce", "Cucumbers", "Legumes"),
            compatibleProducts = listOf(
                "Grilled fish — Mahdia",
                "Seasonal vegetables",
                "Plain Greek yogurt",
                "Whole-grain bread",
            ),
        )
        "Heart Disease" -> Brief(
            lastVisitSummary = lastVisit,
            progression = "Monitor lipid panel bi-monthly. Mediterranean diet.",
            dietAdjustments = listOf("Olives", "Almonds", "Tomatoes"),
            compatibleProducts = listOf(
                "Sardines — Kelibia",
                "Walnuts",
                "Oats",
                "Olive oil — extra virgin",
            ),
        )
        else -> Brief(
            lastVisitSummary = lastVisit,
            progression = "Annual checkup. Balanced seasonal diet.",
            dietAdjustments = listOf("Local organic produce"),
            compatibleProducts = listOf(
                "Mixed seasonal vegetables",
                "Whole grains",
                "Fresh fruit",
                "Olive oil",
            ),
        )
    }
}

package com.example.healthkey.presentation.consumer.health

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.example.healthkey.data.model.HealthMetric
import com.example.healthkey.data.repository.FirebaseAuthRepository
import com.example.healthkey.data.repository.FirestoreRepository
import kotlinx.coroutines.launch

private val Accent = Color(0xFF00695C)
private val Bg = Color(0xFFF6F8FB)

class HealthMetricsScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()
        val firestore = remember { FirestoreRepository() }
        val auth = remember { FirebaseAuthRepository() }
        val uid = auth.currentUser()?.uid.orEmpty()

        var metrics by remember { mutableStateOf<List<HealthMetric>>(emptyList()) }
        var showLogDialog by remember { mutableStateOf(false) }

        suspend fun refresh() {
            if (uid.isNotBlank()) metrics = firestore.getPatientMetrics(uid)
        }

        LaunchedEffect(uid) { refresh() }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Health Metrics", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                )
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { showLogDialog = true },
                    containerColor = Accent,
                    contentColor = Color.White,
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Log Today")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                if (metrics.size >= 2) {
                    WeightChart(metrics)
                }
                if (metrics.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No entries yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(metrics) { MetricCard(it) }
                    }
                }
            }
        }

        if (showLogDialog) {
            LogMetricDialog(
                onDismiss = { showLogDialog = false },
                onSubmit = { weight, sugar, sys, dia, notes ->
                    scope.launch {
                        firestore.logHealthMetric(
                            HealthMetric(
                                patientId = uid,
                                date = "today",
                                weight = weight,
                                bloodSugar = sugar,
                                bloodPressureSystolic = sys,
                                bloodPressureDiastolic = dia,
                                notes = notes,
                            )
                        )
                        refresh()
                        showLogDialog = false
                    }
                },
            )
        }
    }

    @Composable
    private fun WeightChart(metrics: List<HealthMetric>) {
        val weights = metrics.map { it.weight }.filter { it > 0f }
        if (weights.size < 2) return
        val min = weights.min()
        val max = weights.max()
        val range = (max - min).coerceAtLeast(1f)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(16.dp),
        ) {
            Text("Weight trend", fontWeight = FontWeight.Bold, color = Accent, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            Canvas(modifier = Modifier.fillMaxWidth().height(140.dp)) {
                val w = size.width
                val h = size.height
                val step = if (weights.size > 1) w / (weights.size - 1) else w
                val path = Path()
                weights.forEachIndexed { index, value ->
                    val x = step * index
                    val y = h - ((value - min) / range) * h
                    if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path = path, color = Accent, style = Stroke(width = 4f))
                weights.forEachIndexed { index, value ->
                    val x = step * index
                    val y = h - ((value - min) / range) * h
                    drawCircle(color = Accent, radius = 6f, center = Offset(x, y))
                }
            }
            Text("${min.toInt()} kg – ${max.toInt()} kg", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }

    @Composable
    private fun MetricCard(metric: HealthMetric) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(metric.date.ifBlank { "today" }, fontWeight = FontWeight.Bold)
            Text(
                "Weight ${metric.weight} kg · BS ${metric.bloodSugar} · BP ${metric.bloodPressureSystolic}/${metric.bloodPressureDiastolic}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (metric.notes.isNotBlank()) {
                Text(metric.notes, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun LogMetricDialog(
        onDismiss: () -> Unit,
        onSubmit: (Float, Float, Int, Int, String) -> Unit,
    ) {
        var weight by remember { mutableStateOf("") }
        var sugar by remember { mutableStateOf("") }
        var sys by remember { mutableStateOf("") }
        var dia by remember { mutableStateOf("") }
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Log metrics", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = weight, onValueChange = { weight = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Weight (kg)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                    )
                    OutlinedTextField(
                        value = sugar, onValueChange = { sugar = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Blood sugar (mg/dL)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = sys, onValueChange = { sys = it.filter(Char::isDigit) },
                            label = { Text("BP systolic") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f), singleLine = true,
                        )
                        OutlinedTextField(
                            value = dia, onValueChange = { dia = it.filter(Char::isDigit) },
                            label = { Text("BP diastolic") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f), singleLine = true,
                        )
                    }
                    OutlinedTextField(
                        value = notes, onValueChange = { notes = it },
                        label = { Text("Notes") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSubmit(
                        weight.toFloatOrNull() ?: 0f,
                        sugar.toFloatOrNull() ?: 0f,
                        sys.toIntOrNull() ?: 0,
                        dia.toIntOrNull() ?: 0,
                        notes,
                    )
                }) { Text("Save", color = Accent) }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        )
    }
}

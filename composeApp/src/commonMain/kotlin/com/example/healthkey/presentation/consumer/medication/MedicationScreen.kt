package com.example.healthkey.presentation.consumer.medication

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.example.healthkey.data.model.Medication
import com.example.healthkey.data.repository.FirebaseAuthRepository
import com.example.healthkey.data.repository.FirestoreRepository
import kotlinx.coroutines.launch

private val Accent = Color(0xFF1565C0)
private val Bg = Color(0xFFF6F8FB)

private val Frequencies = listOf("Once daily", "Twice daily", "Three times daily", "As needed")

class MedicationScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()
        val firestore = remember { FirestoreRepository() }
        val auth = remember { FirebaseAuthRepository() }
        val uid = auth.currentUser()?.uid.orEmpty()

        var meds by remember { mutableStateOf<List<Medication>>(emptyList()) }
        var showDialog by remember { mutableStateOf(false) }

        suspend fun refresh() {
            if (uid.isNotBlank()) meds = firestore.getPatientMedications(uid)
        }

        LaunchedEffect(uid) { refresh() }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("My Medications", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showDialog = true },
                    containerColor = Accent,
                    contentColor = Color.White,
                ) { Icon(Icons.Default.Add, contentDescription = "Add medication") }
            },
            containerColor = MaterialTheme.colorScheme.surface,
        ) { padding ->
            if (meds.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Text("No medications yet", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize().padding(padding),
                ) {
                    items(meds) { med ->
                        MedCard(med) { taken ->
                            scope.launch {
                                firestore.setMedicationTaken(med.id, taken)
                                refresh()
                            }
                        }
                    }
                }
            }
        }

        if (showDialog) {
            AddMedicationDialog(
                onDismiss = { showDialog = false },
                onSubmit = { name, dosage, frequency, times ->
                    scope.launch {
                        firestore.addMedication(
                            Medication(
                                patientId = uid,
                                name = name,
                                dosage = dosage,
                                frequency = frequency,
                                times = times,
                                startDate = "today",
                            )
                        )
                        refresh()
                        showDialog = false
                    }
                },
            )
        }
    }

    @Composable
    private fun MedCard(med: Medication, onToggle: (Boolean) -> Unit) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(med.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("${med.dosage} · ${med.frequency}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (med.times.isNotEmpty()) {
                        Text("Times: ${med.times.joinToString(", ")}", fontSize = 11.sp, color = Accent)
                    }
                }
                Switch(
                    checked = med.takenToday,
                    onCheckedChange = onToggle,
                    colors = SwitchDefaults.colors(checkedTrackColor = Accent),
                )
            }
            Text(
                if (med.takenToday) "Taken today" else "Pending",
                fontSize = 11.sp,
                color = if (med.takenToday) Color(0xFF2E7D32) else Color.Gray,
            )
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun AddMedicationDialog(
        onDismiss: () -> Unit,
        onSubmit: (String, String, String, List<String>) -> Unit,
    ) {
        var name by remember { mutableStateOf("") }
        var dosage by remember { mutableStateOf("") }
        var frequency by remember { mutableStateOf(Frequencies.first()) }
        var freqExpanded by remember { mutableStateOf(false) }
        var timesText by remember { mutableStateOf("") }
        val canSubmit = name.isNotBlank()

        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Add medication", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                ) {
                    OutlinedTextField(
                        value = name, onValueChange = { name = it },
                        label = { Text("Name") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                    )
                    OutlinedTextField(
                        value = dosage, onValueChange = { dosage = it },
                        label = { Text("Dosage (e.g. 500mg)") },
                        modifier = Modifier.fillMaxWidth(), singleLine = true,
                    )
                    ExposedDropdownMenuBox(
                        expanded = freqExpanded,
                        onExpandedChange = { freqExpanded = !freqExpanded },
                    ) {
                        OutlinedTextField(
                            value = frequency, onValueChange = {},
                            readOnly = true,
                            label = { Text("Frequency") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = freqExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(),
                        )
                        ExposedDropdownMenu(expanded = freqExpanded, onDismissRequest = { freqExpanded = false }) {
                            Frequencies.forEach { f ->
                                DropdownMenuItem(text = { Text(f) }, onClick = { frequency = f; freqExpanded = false })
                            }
                        }
                    }
                    OutlinedTextField(
                        value = timesText, onValueChange = { timesText = it },
                        label = { Text("Times (comma-separated, e.g. 08:00, 14:00, 20:00)") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val times = timesText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                        onSubmit(name, dosage, frequency, times)
                    },
                    enabled = canSubmit,
                ) { Text("Add", color = Accent) }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        )
    }
}

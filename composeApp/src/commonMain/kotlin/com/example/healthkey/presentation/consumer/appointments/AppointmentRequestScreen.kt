package com.example.healthkey.presentation.consumer.appointments

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.example.healthkey.data.model.Appointment
import com.example.healthkey.data.model.User
import com.example.healthkey.data.repository.FirebaseAuthRepository
import com.example.healthkey.data.repository.FirestoreRepository
import kotlinx.coroutines.launch

private val DoctorBlue = Color(0xFF1565C0)
private val LightBlueBg = Color(0xFFE3F2FD)
private val TimeSlots = listOf("9:00 AM", "10:00 AM", "11:00 AM", "2:00 PM", "3:00 PM", "4:00 PM")

class AppointmentRequestScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()
        val firestore = remember { FirestoreRepository() }
        val auth = remember { FirebaseAuthRepository() }
        val patient = auth.currentUser()

        var doctors by remember { mutableStateOf<List<User>>(emptyList()) }
        var selectedDoctor by remember { mutableStateOf<User?>(null) }
        var date by remember { mutableStateOf("") }
        var time by remember { mutableStateOf(TimeSlots.first()) }
        var note by remember { mutableStateOf("") }
        var submitting by remember { mutableStateOf(false) }
        var message by remember { mutableStateOf<String?>(null) }

        LaunchedEffect(Unit) {
            doctors = firestore.getDoctors()
            selectedDoctor = doctors.firstOrNull()
        }

        val canSubmit = !submitting && selectedDoctor != null && date.isNotBlank() && patient != null

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Book Appointment", fontWeight = FontWeight.Bold) },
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Select doctor", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (doctors.isEmpty()) {
                    Text("Loading doctors…", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    doctors.forEach { doc ->
                        val isSelected = doc.uid == selectedDoctor?.uid
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isSelected) LightBlueBg else Color.Transparent)
                                .border(
                                    1.dp,
                                    if (isSelected) DoctorBlue else Color(0xFFE0E0E0),
                                    RoundedCornerShape(12.dp),
                                )
                                .clickable { selectedDoctor = doc }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Dr. ${doc.firstName} ${doc.lastName}".trim(),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                )
                                val sub = listOf(doc.doctorType, doc.clinicName)
                                    .filter { it.isNotBlank() }
                                    .joinToString(" · ")
                                if (sub.isNotBlank()) {
                                    Text(sub, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedDoctor = doc },
                                colors = RadioButtonDefaults.colors(selectedColor = DoctorBlue),
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it },
                    label = { Text("Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DoctorBlue,
                        focusedLabelColor = DoctorBlue,
                    ),
                )

                TimeDropdown(time, TimeSlots) { time = it }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    modifier = Modifier.fillMaxWidth().height(100.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DoctorBlue,
                        focusedLabelColor = DoctorBlue,
                    ),
                )

                if (message != null) {
                    Text(message!!, color = DoctorBlue, fontSize = 13.sp)
                }

                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = {
                        val doc = selectedDoctor ?: return@Button
                        val p = patient ?: return@Button
                        scope.launch {
                            submitting = true
                            val patientName = listOf(p.firstName, p.lastName)
                                .filter { it.isNotBlank() }.joinToString(" ")
                            val doctorName = "Dr. ${doc.firstName} ${doc.lastName}".trim()
                            runCatching {
                                firestore.requestAppointment(
                                    Appointment(
                                        patientId = p.uid,
                                        patientName = patientName,
                                        doctorId = doc.uid,
                                        doctorName = doctorName,
                                        requestedDate = date,
                                        requestedTime = time,
                                        note = note,
                                    )
                                )
                                firestore.sendNotificationToUser(
                                    doc.uid,
                                    "New appointment request",
                                    "$patientName requested $date at $time",
                                )
                            }.onSuccess {
                                message = "Request sent!"
                                navigator.pop()
                            }.onFailure { message = it.message ?: "Failed to send" }
                            submitting = false
                        }
                    },
                    enabled = canSubmit,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DoctorBlue),
                ) {
                    if (submitting) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                    } else {
                        Text("Request Appointment", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun TimeDropdown(selected: String, options: List<String>, onSelect: (String) -> Unit) {
        var expanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
        ) {
            OutlinedTextField(
                value = selected,
                onValueChange = {},
                readOnly = true,
                label = { Text("Time") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = DoctorBlue,
                    focusedLabelColor = DoctorBlue,
                ),
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = { onSelect(option); expanded = false },
                    )
                }
            }
        }
    }
}

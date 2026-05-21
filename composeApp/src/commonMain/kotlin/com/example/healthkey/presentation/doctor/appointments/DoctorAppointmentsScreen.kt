package com.example.healthkey.presentation.doctor.appointments

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.healthkey.data.model.Appointment
import com.example.healthkey.data.repository.FirebaseAuthRepository
import com.example.healthkey.data.repository.FirestoreRepository
import kotlinx.coroutines.launch

private val DoctorBlue = Color(0xFF1565C0)
private val AcceptGreen = Color(0xFF2E7D32)
private val DeclineRed = Color(0xFFD32F2F)

class DoctorAppointmentsScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()
        val firestore = remember { FirestoreRepository() }
        val auth = remember { FirebaseAuthRepository() }
        val doctorId = auth.currentUser()?.uid.orEmpty()

        var appointments by remember { mutableStateOf<List<Appointment>>(emptyList()) }
        var selectedTab by remember { mutableStateOf(0) }
        val tabs = listOf("Pending", "Confirmed", "All")

        suspend fun refresh() {
            if (doctorId.isNotBlank()) appointments = firestore.getDoctorAppointments(doctorId)
        }

        LaunchedEffect(doctorId) { refresh() }

        val visible = when (selectedTab) {
            0 -> appointments.filter { it.status == "PENDING" }
            1 -> appointments.filter { it.status == "CONFIRMED" }
            else -> appointments
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Appointments", fontWeight = FontWeight.Bold) },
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
                    .padding(padding),
            ) {
                TabRow(selectedTabIndex = selectedTab, containerColor = MaterialTheme.colorScheme.surface) {
                    tabs.forEachIndexed { index, label ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(label, fontWeight = FontWeight.Bold) },
                            selectedContentColor = DoctorBlue,
                            unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (visible.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No appointments", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(visible) { appt ->
                            AppointmentCard(
                                appointment = appt,
                                onAccept = {
                                    scope.launch {
                                        firestore.updateAppointmentStatus(appt.id, "CONFIRMED")
                                        firestore.sendNotificationToUser(
                                            appt.patientId,
                                            "Appointment confirmed",
                                            "${appt.doctorName} confirmed ${appt.requestedDate} at ${appt.requestedTime}",
                                        )
                                        refresh()
                                    }
                                },
                                onDecline = {
                                    scope.launch {
                                        firestore.updateAppointmentStatus(appt.id, "DECLINED")
                                        firestore.sendNotificationToUser(
                                            appt.patientId,
                                            "Appointment declined",
                                            "${appt.doctorName} could not confirm your request",
                                        )
                                        refresh()
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun AppointmentCard(appointment: Appointment, onAccept: () -> Unit, onDecline: () -> Unit) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(appointment.patientName.ifBlank { "Patient" }, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(
                "${appointment.requestedDate} · ${appointment.requestedTime}",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (appointment.note.isNotBlank()) {
                Text(appointment.note, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                "Status: ${appointment.status}",
                fontSize = 12.sp,
                color = when (appointment.status) {
                    "CONFIRMED" -> AcceptGreen
                    "DECLINED" -> DeclineRed
                    else -> DoctorBlue
                },
                fontWeight = FontWeight.Bold,
            )
            if (appointment.status == "PENDING") {
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onAccept,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = AcceptGreen),
                        shape = RoundedCornerShape(8.dp),
                    ) { Text("Accept", color = Color.White) }
                    OutlinedButton(
                        onClick = onDecline,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DeclineRed),
                        shape = RoundedCornerShape(8.dp),
                    ) { Text("Decline") }
                }
            }
        }
    }
}

package com.example.healthkey.presentation.doctor.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.clickable
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.healthkey.core.AppLanguage
import com.example.healthkey.core.LocalAppLanguage
import com.example.healthkey.core.i18n.Greetings
import healthkey.composeapp.generated.resources.Res
import healthkey.composeapp.generated.resources.appointments
import healthkey.composeapp.generated.resources.done
import healthkey.composeapp.generated.resources.due
import healthkey.composeapp.generated.resources.home
import healthkey.composeapp.generated.resources.later
import healthkey.composeapp.generated.resources.messages
import healthkey.composeapp.generated.resources.patients
import healthkey.composeapp.generated.resources.todays_patients
import org.jetbrains.compose.resources.stringResource
import com.example.healthkey.data.repository.FirebaseAuthRepository
import com.example.healthkey.core.search.SearchScreen
import com.example.healthkey.presentation.doctor.appointments.DoctorAppointmentsScreen
import com.example.healthkey.presentation.doctor.chat.DoctorChatScreen
import com.example.healthkey.presentation.doctor.medassist.MedAssistScreen
import com.example.healthkey.presentation.doctor.messages.DoctorMessagesScreen
import com.example.healthkey.presentation.doctor.patients.DoctorPatientsScreen
import com.example.healthkey.presentation.shared.components.HeaderAvatar
import com.example.healthkey.presentation.shared.profile.ProfileScreen

private val StatusDue = Color(0xFF1976D2)
private val StatusDone = Color(0xFF4CAF50)
private val StatusLater = Color(0xFFFFB300)

data class Appointment(
    val initials: String,
    val avatarColor: Color,
    val name: String,
    val condition: String,
    val time: String,
    val status: String,
    val statusColor: Color
)

data class PatientAlert(
    val name: String,
    val condition: String,
    val note: String
)

class DoctorHomeScreen(private val doctorName: String = "Dr. Gharbi") : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val lang = LocalAppLanguage.current
        val isRtl = lang == AppLanguage.ARABIC
        val navigator = LocalNavigator.currentOrThrow

        val dueLabel = stringResource(Res.string.due)
        val doneLabel = stringResource(Res.string.done)
        val laterLabel = stringResource(Res.string.later)
        val todaysAppointments = stringResource(Res.string.todays_patients)

        val appointments = listOf(
            Appointment("AS", Color(0xFFBBDEFB), "Ahmed Ben Salem", "Diabetes", "9:30 AM", dueLabel, StatusDue),
            Appointment("FT", Color(0xFFC8E6C9), "Fatma Trabelsi", "Hypertension", "11:00 AM", doneLabel, StatusDone),
            Appointment("MN", Color(0xFFFFF9C4), "Mohamed Nouri", "Anemia", "2:00 PM", laterLabel, StatusLater)
        )

        val alerts = listOf(
            PatientAlert("Karim Laribi", "Type 2 Diabetes", "Glucose levels high for 3 days"),
            PatientAlert("Sonia Mejri", "Hypertension", "Missed medication alert")
        )

        CompositionLocalProvider(LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
            Scaffold(
                bottomBar = { DoctorBottomNavBar(lang) }
            ) { paddingValues ->
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    item { HeaderSection(lang) }

                    item {
                        SectionTitle(todaysAppointments)
                    }

                    items(appointments) { appointment ->
                        AppointmentRow(appointment, onClick = { navigator.push(DoctorChatScreen()) })
                    }

                    item {
                        SectionTitle("Patient alerts")
                    }

                    items(alerts) { alert ->
                        AlertCard(alert)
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
        val lastName = user?.lastName?.takeIf { it.isNotBlank() } ?: "Doctor"
        val initials = listOfNotNull(user?.firstName?.firstOrNull(), user?.lastName?.firstOrNull())
            .joinToString("") { it.uppercaseChar().toString() }
            .ifEmpty { "?" }
        val subtitle = user?.doctorType?.takeIf { it.isNotBlank() } ?: "General Practitioner"
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.tertiary)
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HeaderAvatar(
                    photoUrl = user?.profilePhotoUrl.orEmpty(),
                    initials = initials,
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = Greetings.goodMorning(lang.code, "Dr. $lastName"),
                        color = MaterialTheme.colorScheme.onTertiary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = subtitle,
                        color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.7f),
                        fontSize = 14.sp
                    )
                }

                IconButton(onClick = { navigator.push(SearchScreen()) }) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = MaterialTheme.colorScheme.onTertiary
                    )
                }
                IconButton(onClick = { navigator.push(ProfileScreen()) }) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = MaterialTheme.colorScheme.onTertiary
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatBox(modifier = Modifier.weight(1f), label = "Patients", value = "24")
                StatBox(modifier = Modifier.weight(1f), label = "Today", value = "3")
                StatBox(modifier = Modifier.weight(1f), label = "Alerts", value = "2")
            }
        }
    }

    @Composable
    private fun StatBox(modifier: Modifier, label: String, value: String) {
        Column(
            modifier = modifier
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.1f))
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, color = MaterialTheme.colorScheme.onTertiary.copy(alpha = 0.6f), fontSize = 12.sp)
            Text(text = value, color = MaterialTheme.colorScheme.onTertiary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }

    @Composable
    private fun SectionTitle(text: String) {
        Text(
            text = text,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(16.dp)
        )
    }

    @Composable
    private fun AppointmentRow(appointment: Appointment, onClick: () -> Unit) {
        Card(
            onClick = onClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(appointment.avatarColor.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = appointment.initials,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = appointment.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${appointment.condition} · ${appointment.time}",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    color = appointment.statusColor.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = appointment.status,
                        color = appointment.statusColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }

    @Composable
    private fun AlertCard(alert: PatientAlert) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp)
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(12.dp)),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
        ) {
            Row(modifier = Modifier.padding(16.dp)) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = alert.name, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = MaterialTheme.colorScheme.onErrorContainer)
                    Text(text = alert.condition, fontSize = 13.sp, color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = alert.note, fontSize = 13.sp, color = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.6f))
                }
            }
        }
    }

    @Composable
    private fun DoctorBottomNavBar(lang: AppLanguage) {
        val navigator = LocalNavigator.currentOrThrow
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp
        ) {
            data class DoctorNavItem(
                val key: String,
                val label: String,
                val icon: androidx.compose.ui.graphics.vector.ImageVector,
                val isActive: Boolean,
            )
            val items = listOf(
                DoctorNavItem("Home", stringResource(Res.string.home), Icons.Default.Home, true),
                DoctorNavItem("Patients", stringResource(Res.string.patients), Icons.Default.People, false),
                DoctorNavItem("Appointments", stringResource(Res.string.appointments), Icons.Default.CalendarMonth, false),
                DoctorNavItem("MedAssist", "MedAssist", Icons.Default.AutoAwesome, false),
                DoctorNavItem("Messages", stringResource(Res.string.messages), Icons.AutoMirrored.Filled.Chat, false),
            )

            items.forEach { item ->
                NavigationBarItem(
                    selected = item.isActive,
                    onClick = {
                        when (item.key) {
                            "Patients"     -> navigator.push(DoctorPatientsScreen())
                            "Appointments" -> navigator.push(DoctorAppointmentsScreen())
                            "MedAssist"    -> navigator.push(MedAssistScreen())
                            "Messages"     -> navigator.push(DoctorMessagesScreen())
                            else           -> { }
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            tint = if (item.isActive) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    label = {
                        Text(
                            text = item.label,
                            color = if (item.isActive) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant,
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

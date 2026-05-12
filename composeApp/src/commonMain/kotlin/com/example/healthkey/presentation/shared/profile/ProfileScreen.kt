package com.example.healthkey.presentation.shared.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import coil3.compose.AsyncImage
import com.example.healthkey.core.imagepicker.rememberImagePicker
import com.example.healthkey.data.model.UserRole
import com.example.healthkey.data.repository.FirebaseAuthRepository
import com.example.healthkey.data.repository.FirestoreRepository
import com.example.healthkey.presentation.auth.login.LoginScreen
import com.example.healthkey.presentation.shared.medical.MedicalFileScreen
import kotlinx.coroutines.launch

private val FarmerGreen = Color(0xFF1B4332)
private val DoctorBlue = Color(0xFF1565C0)
private val ConsumerTeal = Color(0xFF00695C)
private val SignOutRed = Color(0xFFD32F2F)
private val DividerColor = Color(0xFFF0F0F0)
private val MemberSinceDate = "May 10, 2026"

class ProfileScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()
        val auth = remember { FirebaseAuthRepository() }
        val firestore = remember { FirestoreRepository() }
        val user = auth.currentUser()

        val firstName = user?.firstName.orEmpty()
        val lastName = user?.lastName.orEmpty()
        val fullName = listOf(firstName, lastName).filter { it.isNotBlank() }
            .joinToString(" ").ifEmpty { "Guest" }
        val email = user?.email?.takeIf { it.isNotBlank() } ?: "—"
        val phone = user?.phone?.takeIf { it.isNotBlank() } ?: "—"
        val role = user?.role ?: UserRole.CONSUMER
        val initials = listOfNotNull(firstName.firstOrNull(), lastName.firstOrNull())
            .joinToString("") { it.uppercaseChar().toString() }
            .ifEmpty { "?" }
        val accent = when (role) {
            UserRole.FARMER -> FarmerGreen
            UserRole.DOCTOR -> DoctorBlue
            UserRole.CONSUMER -> ConsumerTeal
            UserRole.ATHLETE -> ConsumerTeal
            UserRole.PATIENT -> DoctorBlue
        }

        var photoUrl by remember { mutableStateOf(user?.profilePhotoUrl.orEmpty()) }
        var showPhotoDialog by remember { mutableStateOf(false) }
        var showComingSoon by remember { mutableStateOf(false) }
        var uploading by remember { mutableStateOf(false) }
        val snackbarHostState = remember { SnackbarHostState() }

        val launchGallery = rememberImagePicker { bytes ->
            val uid = user?.uid
            if (uid.isNullOrBlank()) return@rememberImagePicker
            scope.launch {
                uploading = true
                runCatching { firestore.uploadProfilePhoto(uid, bytes) }
                    .onSuccess { url ->
                        photoUrl = url
                        auth.updateCachedProfilePhoto(url)
                        snackbarHostState.showSnackbar("Photo updated!")
                    }
                    .onFailure { snackbarHostState.showSnackbar("Upload failed") }
                uploading = false
            }
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("My Profile", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = Color.White,
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(modifier = Modifier.size(120.dp)) {
                    if (photoUrl.isNotBlank()) {
                        AsyncImage(
                            model = photoUrl,
                            contentDescription = "Profile photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .matchParentSize()
                                .clip(CircleShape)
                                .background(accent),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clip(CircleShape)
                                .background(accent),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = initials,
                                color = Color.White,
                                fontSize = 40.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    if (uploading) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.4f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(accent)
                            .border(2.dp, Color.White, CircleShape)
                            .clickable { showPhotoDialog = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = "Change photo",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                if (showPhotoDialog) {
                    AlertDialog(
                        onDismissRequest = { showPhotoDialog = false },
                        title = { Text("Profile photo", fontWeight = FontWeight.Bold) },
                        text = {
                            Column {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            showPhotoDialog = false
                                            showComingSoon = true
                                        }
                                        .padding(vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Default.PhotoCamera, contentDescription = null, tint = accent)
                                    Spacer(Modifier.width(12.dp))
                                    Text("Take photo", fontSize = 15.sp)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            showPhotoDialog = false
                                            launchGallery()
                                        }
                                        .padding(vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = accent)
                                    Spacer(Modifier.width(12.dp))
                                    Text("Choose from gallery", fontSize = 15.sp)
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showPhotoDialog = false }) {
                                Text("Cancel", color = accent)
                            }
                        },
                    )
                }

                LaunchedEffect(showComingSoon) {
                    if (showComingSoon) {
                        snackbarHostState.showSnackbar("Coming soon")
                        showComingSoon = false
                    }
                }

                Spacer(Modifier.height(32.dp))

                val languageLabel = when (user?.language) {
                    "fr" -> "Français"
                    "ar" -> "العربية"
                    else -> "English"
                }
                val displayDash: (String?) -> String = { it?.takeIf { v -> v.isNotBlank() } ?: "—" }

                SectionHeader("Personal")
                InfoRow("Full Name", fullName)
                HorizontalDivider(color = DividerColor)
                InfoRow("Email", email)
                HorizontalDivider(color = DividerColor)
                InfoRow("Phone", phone)
                HorizontalDivider(color = DividerColor)
                if (role == UserRole.CONSUMER || role == UserRole.ATHLETE || role == UserRole.PATIENT) {
                    InfoRow("Date of birth", displayDash(user?.dateOfBirth))
                    HorizontalDivider(color = DividerColor)
                }
                InfoRow("Language", languageLabel)
                HorizontalDivider(color = DividerColor)
                InfoRow("Role", role.label)
                HorizontalDivider(color = DividerColor)
                InfoRow("Member since", user?.createdAt?.takeIf { it.isNotBlank() } ?: MemberSinceDate)
                HorizontalDivider(color = DividerColor)

                SectionHeader("Medical / Professional")
                when (role) {
                    UserRole.DOCTOR -> {
                        InfoRow("License number", displayDash(user?.licenseNumber))
                        HorizontalDivider(color = DividerColor)
                        InfoRow("Doctor type", displayDash(user?.doctorType))
                        HorizontalDivider(color = DividerColor)
                        InfoRow("Clinic / Hospital", displayDash(user?.clinicName))
                        HorizontalDivider(color = DividerColor)
                        InfoRow(
                            "Available days",
                            user?.availableDays?.takeIf { it.isNotEmpty() }?.joinToString(", ") ?: "—",
                        )
                        HorizontalDivider(color = DividerColor)
                    }
                    UserRole.FARMER -> {
                        InfoRow("Farm name", displayDash(user?.farmName))
                        HorizontalDivider(color = DividerColor)
                        InfoRow("Region", displayDash(user?.region))
                        HorizontalDivider(color = DividerColor)
                        InfoRow("Certification", displayDash(user?.certificationNumber))
                        HorizontalDivider(color = DividerColor)
                    }
                    UserRole.CONSUMER -> {
                        val profileLabel = when (user?.profileType) {
                            "ATHLETE" -> "Athlete"
                            "PATIENT" -> "Patient"
                            else -> "Normal"
                        }
                        InfoRow("Profile", profileLabel)
                        HorizontalDivider(color = DividerColor)
                        if (user?.profileType == "PATIENT") {
                            InfoRow("Health condition", displayDash(user.healthCondition))
                            HorizontalDivider(color = DividerColor)
                        }
                        if (user?.profileType == "ATHLETE") {
                            InfoRow("Sport interest", displayDash(user.sportInterest))
                            HorizontalDivider(color = DividerColor)
                            InfoRow("Performance goal", displayDash(user.performanceGoal))
                            HorizontalDivider(color = DividerColor)
                            InfoRow("Weight goal", user.weightGoal.takeIf { it.isNotBlank() }?.let { "$it kg" } ?: "—")
                            HorizontalDivider(color = DividerColor)
                            InfoRow(
                                "Weekly calorie target",
                                user.weeklyCalorieTarget.takeIf { it > 0 }?.let { "$it kcal" } ?: "—",
                            )
                            HorizontalDivider(color = DividerColor)
                        }
                        if (user?.profileType == "ATHLETE" || user?.profileType == "PATIENT") {
                            InfoRow("Weight", user.weight.takeIf { it.isNotBlank() }?.let { "$it kg" } ?: "—")
                            HorizontalDivider(color = DividerColor)
                            InfoRow("Height", user.height.takeIf { it.isNotBlank() }?.let { "$it cm" } ?: "—")
                            HorizontalDivider(color = DividerColor)
                        }
                    }
                    else -> Unit
                }

                SectionHeader("Notifications")
                InfoRow("Medication reminders", if (user?.notifyMedication == true) "On" else "Off")
                HorizontalDivider(color = DividerColor)
                InfoRow("Appointment reminders", if (user?.notifyAppointments == true) "On" else "Off")
                HorizontalDivider(color = DividerColor)
                InfoRow("Diet & nutrition tips", if (user?.notifyDiet == true) "On" else "Off")
                HorizontalDivider(color = DividerColor)

                SectionHeader("Emergency Contact")
                InfoRow("Contact name", displayDash(user?.emergencyContactName))
                HorizontalDivider(color = DividerColor)
                InfoRow("Contact phone", displayDash(user?.emergencyContactPhone))
                HorizontalDivider(color = DividerColor)

                Spacer(Modifier.height(32.dp))

                if (role == UserRole.CONSUMER) {
                    Button(
                        onClick = { navigator.push(MedicalFileScreen()) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DoctorBlue),
                    ) {
                        Text("Medical File", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Spacer(Modifier.height(12.dp))
                }

                OutlinedButton(
                    onClick = {
                        scope.launch {
                            auth.signOut()
                            navigator.replaceAll(LoginScreen())
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, SignOutRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = SignOutRed),
                ) {
                    Text("Sign Out", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    @Composable
    private fun SectionHeader(title: String) {
        Text(
            text = title,
            color = Color.Gray,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp, bottom = 4.dp),
        )
    }

    @Composable
    private fun InfoRow(label: String, value: String) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(text = label, color = Color.Gray, fontSize = 15.sp)
            Text(
                text = value,
                color = Color.Black,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

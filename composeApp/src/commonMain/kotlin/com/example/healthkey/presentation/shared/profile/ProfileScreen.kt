package com.example.healthkey.presentation.shared.profile

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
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
import com.example.healthkey.core.AppLanguage
import com.example.healthkey.core.LocalAppLanguage
import com.example.healthkey.core.appLanguage
import com.example.healthkey.core.applyAppLanguage
import com.example.healthkey.core.imagepicker.rememberImagePicker
import healthkey.composeapp.generated.resources.Res
import healthkey.composeapp.generated.resources.cancel
import healthkey.composeapp.generated.resources.coming_soon
import healthkey.composeapp.generated.resources.common_back
import healthkey.composeapp.generated.resources.common_off
import healthkey.composeapp.generated.resources.common_on
import healthkey.composeapp.generated.resources.language
import healthkey.composeapp.generated.resources.medical_file
import healthkey.composeapp.generated.resources.profile
import healthkey.composeapp.generated.resources.profile_appointment_reminders
import healthkey.composeapp.generated.resources.profile_available_days
import healthkey.composeapp.generated.resources.profile_certification
import healthkey.composeapp.generated.resources.profile_change_photo
import healthkey.composeapp.generated.resources.profile_choose_gallery
import healthkey.composeapp.generated.resources.profile_clinic
import healthkey.composeapp.generated.resources.profile_contact_name
import healthkey.composeapp.generated.resources.profile_contact_phone
import healthkey.composeapp.generated.resources.profile_dark_mode
import healthkey.composeapp.generated.resources.profile_diet_tips
import healthkey.composeapp.generated.resources.profile_dob
import healthkey.composeapp.generated.resources.profile_doctor_type
import healthkey.composeapp.generated.resources.profile_email
import healthkey.composeapp.generated.resources.profile_farm_name
import healthkey.composeapp.generated.resources.profile_field_profile
import healthkey.composeapp.generated.resources.profile_full_name
import healthkey.composeapp.generated.resources.profile_guest
import healthkey.composeapp.generated.resources.profile_health_condition
import healthkey.composeapp.generated.resources.profile_height
import healthkey.composeapp.generated.resources.profile_license_number
import healthkey.composeapp.generated.resources.profile_medication_reminders
import healthkey.composeapp.generated.resources.profile_member_since
import healthkey.composeapp.generated.resources.profile_performance_goal
import healthkey.composeapp.generated.resources.profile_phone
import healthkey.composeapp.generated.resources.profile_photo_title
import healthkey.composeapp.generated.resources.profile_photo_updated
import healthkey.composeapp.generated.resources.profile_region
import healthkey.composeapp.generated.resources.profile_role
import healthkey.composeapp.generated.resources.profile_section_appearance
import healthkey.composeapp.generated.resources.profile_section_emergency
import healthkey.composeapp.generated.resources.profile_section_medical
import healthkey.composeapp.generated.resources.profile_section_notifications
import healthkey.composeapp.generated.resources.profile_section_personal
import healthkey.composeapp.generated.resources.profile_sport_interest
import healthkey.composeapp.generated.resources.profile_take_photo
import healthkey.composeapp.generated.resources.profile_type_athlete
import healthkey.composeapp.generated.resources.profile_type_normal
import healthkey.composeapp.generated.resources.profile_type_patient
import healthkey.composeapp.generated.resources.profile_upload_failed
import healthkey.composeapp.generated.resources.profile_weekly_calorie
import healthkey.composeapp.generated.resources.profile_weight
import healthkey.composeapp.generated.resources.profile_weight_goal
import healthkey.composeapp.generated.resources.role_athlete
import healthkey.composeapp.generated.resources.role_consumer
import healthkey.composeapp.generated.resources.role_doctor
import healthkey.composeapp.generated.resources.role_farmer
import healthkey.composeapp.generated.resources.role_patient
import healthkey.composeapp.generated.resources.sign_out
import org.jetbrains.compose.resources.stringResource
import com.example.healthkey.data.UserPreferences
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
        val lang = LocalAppLanguage.current
        val navigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()
        val auth = remember { FirebaseAuthRepository() }
        val firestore = remember { FirestoreRepository() }
        val user = auth.currentUser()

        val guestLabel = stringResource(Res.string.profile_guest)
        val firstName = user?.firstName.orEmpty()
        val lastName = user?.lastName.orEmpty()
        val fullName = listOf(firstName, lastName).filter { it.isNotBlank() }
            .joinToString(" ").ifEmpty { guestLabel }
        val email = user?.email?.takeIf { it.isNotBlank() } ?: "—"
        val phone = user?.phone?.takeIf { it.isNotBlank() } ?: "—"
        val role = user?.role ?: UserRole.CONSUMER
        val initials = listOfNotNull(firstName.firstOrNull(), lastName.firstOrNull())
            .joinToString("") { it.uppercaseChar().toString() }
            .ifEmpty { "?" }
        val accent = when (role) {
            UserRole.FARMER -> MaterialTheme.colorScheme.primary
            UserRole.DOCTOR -> MaterialTheme.colorScheme.tertiary
            UserRole.CONSUMER -> MaterialTheme.colorScheme.secondary
            UserRole.ATHLETE -> MaterialTheme.colorScheme.secondary
            UserRole.PATIENT -> MaterialTheme.colorScheme.tertiary
        }

        var photoUrl by remember { mutableStateOf(user?.profilePhotoUrl.orEmpty()) }
        var showPhotoDialog by remember { mutableStateOf(false) }
        var showComingSoon by remember { mutableStateOf(false) }
        var uploading by remember { mutableStateOf(false) }
        val snackbarHostState = remember { SnackbarHostState() }

        val photoUpdatedMsg = stringResource(Res.string.profile_photo_updated)
        val uploadFailedMsg = stringResource(Res.string.profile_upload_failed)
        val comingSoonMsg = stringResource(Res.string.coming_soon)

        LaunchedEffect(user?.uid) {
            val uid = user?.uid
            val initialCode = user?.language?.takeIf { it.isNotBlank() } ?: "en"
            appLanguage = AppLanguage.fromCode(initialCode)
            if (!uid.isNullOrBlank()) {
                val fresh = firestore.getUser(uid)
                val code = fresh?.language?.takeIf { it.isNotBlank() } ?: initialCode
                appLanguage = AppLanguage.fromCode(code)
            }
        }

        val launchGallery = rememberImagePicker { bytes ->
            val uid = user?.uid
            if (uid.isNullOrBlank()) return@rememberImagePicker
            scope.launch {
                uploading = true
                firestore.uploadProfilePhoto(uid, bytes)
                    .onSuccess { url ->
                        photoUrl = url
                        auth.updateCachedProfilePhoto(url)
                        snackbarHostState.showSnackbar(photoUpdatedMsg)
                    }
                    .onFailure { snackbarHostState.showSnackbar(uploadFailedMsg) }
                uploading = false
            }
        }

        val isRtl = lang == AppLanguage.ARABIC
        CompositionLocalProvider(LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(stringResource(Res.string.profile), fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(Res.string.common_back),
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = MaterialTheme.colorScheme.background,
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
                            contentDescription = stringResource(Res.string.profile_photo_title),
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
                                color = MaterialTheme.colorScheme.onSecondary, // Assuming fallback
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
                            .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                            .clickable { showPhotoDialog = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoCamera,
                            contentDescription = stringResource(Res.string.profile_change_photo),
                            tint = Color.White, // Always white on dark/brand button is common
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                if (showPhotoDialog) {
                    AlertDialog(
                        onDismissRequest = { showPhotoDialog = false },
                        title = { Text(stringResource(Res.string.profile_photo_title), fontWeight = FontWeight.Bold) },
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
                                    Text(stringResource(Res.string.profile_take_photo), fontSize = 15.sp)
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
                                    Text(stringResource(Res.string.profile_choose_gallery), fontSize = 15.sp)
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showPhotoDialog = false }) {
                                Text(stringResource(Res.string.cancel), color = accent)
                            }
                        },
                    )
                }

                LaunchedEffect(showComingSoon) {
                    if (showComingSoon) {
                        snackbarHostState.showSnackbar(comingSoonMsg)
                        showComingSoon = false
                    }
                }

                Spacer(Modifier.height(32.dp))

                val displayDash: (String?) -> String = { it?.takeIf { v -> v.isNotBlank() } ?: "—" }

                val roleLabel = when (role) {
                    UserRole.FARMER -> stringResource(Res.string.role_farmer)
                    UserRole.DOCTOR -> stringResource(Res.string.role_doctor)
                    UserRole.CONSUMER -> stringResource(Res.string.role_consumer)
                    UserRole.ATHLETE -> stringResource(Res.string.role_athlete)
                    UserRole.PATIENT -> stringResource(Res.string.role_patient)
                }

                SectionHeader(stringResource(Res.string.profile_section_personal))
                InfoRow(stringResource(Res.string.profile_full_name), fullName)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRow(stringResource(Res.string.profile_email), email)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRow(stringResource(Res.string.profile_phone), phone)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                if (role == UserRole.CONSUMER || role == UserRole.ATHLETE || role == UserRole.PATIENT) {
                    InfoRow(stringResource(Res.string.profile_dob), displayDash(user?.dateOfBirth))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
                InfoRow(stringResource(Res.string.profile_role), roleLabel)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRow(stringResource(Res.string.profile_member_since), user?.createdAt?.takeIf { it.isNotBlank() } ?: MemberSinceDate)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SectionHeader(stringResource(Res.string.profile_section_medical))
                when (role) {
                    UserRole.DOCTOR -> {
                        InfoRow(stringResource(Res.string.profile_license_number), displayDash(user?.licenseNumber))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        InfoRow(stringResource(Res.string.profile_doctor_type), displayDash(user?.doctorType))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        InfoRow(stringResource(Res.string.profile_clinic), displayDash(user?.clinicName))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        InfoRow(
                            stringResource(Res.string.profile_available_days),
                            user?.availableDays?.takeIf { it.isNotEmpty() }?.joinToString(", ") ?: "—",
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    UserRole.FARMER -> {
                        InfoRow(stringResource(Res.string.profile_farm_name), displayDash(user?.farmName))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        InfoRow(stringResource(Res.string.profile_region), displayDash(user?.region))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        InfoRow(stringResource(Res.string.profile_certification), displayDash(user?.certificationNumber))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                    UserRole.CONSUMER -> {
                        val profileLabel = when (user?.profileType) {
                            "ATHLETE" -> stringResource(Res.string.profile_type_athlete)
                            "PATIENT" -> stringResource(Res.string.profile_type_patient)
                            else -> stringResource(Res.string.profile_type_normal)
                        }
                        InfoRow(stringResource(Res.string.profile_field_profile), profileLabel)
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        if (user?.profileType == "PATIENT") {
                            InfoRow(stringResource(Res.string.profile_health_condition), displayDash(user.healthCondition))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                        if (user?.profileType == "ATHLETE") {
                            InfoRow(stringResource(Res.string.profile_sport_interest), displayDash(user.sportInterest))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            InfoRow(stringResource(Res.string.profile_performance_goal), displayDash(user.performanceGoal))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            InfoRow(stringResource(Res.string.profile_weight_goal), user.weightGoal.takeIf { it.isNotBlank() }?.let { "$it kg" } ?: "—")
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            InfoRow(
                                stringResource(Res.string.profile_weekly_calorie),
                                user.weeklyCalorieTarget.takeIf { it > 0 }?.let { "$it kcal" } ?: "—",
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                        if (user?.profileType == "ATHLETE" || user?.profileType == "PATIENT") {
                            InfoRow(stringResource(Res.string.profile_weight), user.weight.takeIf { it.isNotBlank() }?.let { "$it kg" } ?: "—")
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            InfoRow(stringResource(Res.string.profile_height), user.height.takeIf { it.isNotBlank() }?.let { "$it cm" } ?: "—")
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                    else -> Unit
                }

                val onLabel = stringResource(Res.string.common_on)
                val offLabel = stringResource(Res.string.common_off)

                SectionHeader(stringResource(Res.string.profile_section_notifications))
                InfoRow(stringResource(Res.string.profile_medication_reminders), if (user?.notifyMedication == true) onLabel else offLabel)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRow(stringResource(Res.string.profile_appointment_reminders), if (user?.notifyAppointments == true) onLabel else offLabel)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRow(stringResource(Res.string.profile_diet_tips), if (user?.notifyDiet == true) onLabel else offLabel)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SectionHeader(stringResource(Res.string.profile_section_emergency))
                InfoRow(stringResource(Res.string.profile_contact_name), displayDash(user?.emergencyContactName))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                InfoRow(stringResource(Res.string.profile_contact_phone), displayDash(user?.emergencyContactPhone))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SectionHeader(stringResource(Res.string.profile_section_appearance))
                val darkPref by UserPreferences.darkMode.collectAsState()
                val systemDark = isSystemInDarkTheme()
                val effectiveDark = darkPref ?: systemDark
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(stringResource(Res.string.profile_dark_mode), color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 15.sp)
                    Switch(
                        checked = effectiveDark,
                        onCheckedChange = { UserPreferences.setDarkMode(it) },
                        colors = SwitchDefaults.colors(checkedTrackColor = accent),
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                SectionHeader(stringResource(Res.string.language))
                LanguageChipsRow(
                    selected = lang,
                    onSelect = { selectedLang ->
                        val uid = user?.uid
                        if (!uid.isNullOrBlank()) {
                            scope.launch {
                                firestore.updateUserLanguage(uid, selectedLang.code)
                                auth.updateCachedLanguage(selectedLang.code)
                            }
                        }
                        applyAppLanguage(selectedLang)
                    },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Spacer(Modifier.height(32.dp))

                if (role == UserRole.CONSUMER) {
                    Button(
                        onClick = { navigator.push(MedicalFileScreen()) },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                    ) {
                        Text(stringResource(Res.string.medical_file), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onTertiary)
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
                    Text(stringResource(Res.string.sign_out), fontWeight = FontWeight.Bold)
                }
            }
        }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun LanguageChipsRow(selected: AppLanguage, onSelect: (AppLanguage) -> Unit) {
        val chipGreen = Color(0xFF2E7D32)
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            AppLanguage.entries.forEach { lang ->
                val isSelected = lang == selected
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(lang) },
                    label = {
                        Text(
                            lang.displayName,
                            fontSize = 13.sp,
                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                        )
                    },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = chipGreen,
                        containerColor = MaterialTheme.colorScheme.surface,
                    ),
                )
            }
        }
    }

    @Composable
    private fun SectionHeader(title: String) {
        Text(
            text = title,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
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
            Text(text = label, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 15.sp)
            Text(
                text = value,
                color = MaterialTheme.colorScheme.onSurface,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

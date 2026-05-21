package com.example.healthkey.presentation.auth.register

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.example.healthkey.core.AppLanguage
import com.example.healthkey.core.LocalAppLanguage
import com.example.healthkey.data.model.User
import healthkey.composeapp.generated.resources.Res
import healthkey.composeapp.generated.resources.continue_btn
import healthkey.composeapp.generated.resources.create_account
import org.jetbrains.compose.resources.stringResource
import com.example.healthkey.data.model.UserRole
import com.example.healthkey.data.repository.FirebaseAuthRepository
import com.example.healthkey.presentation.athlete.home.AthleteHomeScreen
import com.example.healthkey.presentation.consumer.home.ConsumerHomeScreen
import com.example.healthkey.presentation.doctor.home.DoctorHomeScreen
import com.example.healthkey.presentation.farmer.home.FarmerHomeScreen
import kotlinx.coroutines.launch

private val RegistrationDate = "May 10, 2026"

private val TunisianGovernorates = listOf(
    "Tunis", "Ariana", "Ben Arous", "Manouba", "Nabeul", "Zaghouan",
    "Bizerte", "Béja", "Jendouba", "Kef", "Siliana", "Sousse",
    "Monastir", "Mahdia", "Kairouan", "Kasserine", "Sidi Bouzid", "Sfax",
    "Gabès", "Medenine", "Tataouine", "Gafsa", "Tozeur", "Kebili",
)

private val HealthConditions = listOf(
    "General Health", "Diabetes", "Hypertension", "Anemia", "Obesity", "Heart Disease",
)

private val DoctorTypes = listOf("Nutritionist", "Family Doctor")

private val SportInterests = listOf(
    "Running", "Swimming", "Cycling", "Football",
    "Basketball", "Weightlifting", "CrossFit", "Other",
)

private data class ProfileTypeOption(val value: String, val label: String, val emoji: String, val description: String)

private val ConsumerProfileTypes = listOf(
    ProfileTypeOption("NORMAL",  "Normal Person", "🧑", "Browse health products & get nutrition advice"),
    ProfileTypeOption("PATIENT", "Patient",       "🏥", "Manage your health with a assigned doctor"),
    ProfileTypeOption("ATHLETE", "Athlete",       "🏃", "Track performance & optimize nutrition"),
)

private val ProfileSelectedBorder = Color(0xFF1B4332)
private val ProfileSelectedBg = Color(0xFFF0FFF4)

private data class LanguageOption(val code: String, val label: String, val emoji: String)

private val Languages = listOf(
    LanguageOption("en", "English",  "🇬🇧"),
    LanguageOption("fr", "Français", "🇫🇷"),
    LanguageOption("ar", "العربية",  "🇹🇳"),
)

private val PerformanceGoals = listOf(
    "Run 5km", "Run 10km", "Lose 10kg", "Build muscle", "Improve endurance", "Other",
)

private val WeekDays = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

private const val TOTAL_STEPS = 4

private fun computeWeeklyKcal(weight: String, height: String): Int {
    val w = weight.toDoubleOrNull() ?: return 0
    val h = height.toDoubleOrNull() ?: return 0
    val bmr = 10 * w + 6.25 * h - 5 * 25 + 5
    return (bmr * 1.55 * 7).toInt()
}

private data class RoleOption(val label: String, val emoji: String, val role: UserRole)

private val Roles = listOf(
    RoleOption("Farmer",   "🌾", UserRole.FARMER),
    RoleOption("Doctor",   "🩺", UserRole.DOCTOR),
    RoleOption("Consumer", "🛒", UserRole.CONSUMER),
)

class RegisterScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val lang = LocalAppLanguage.current
        val isRtl = lang == AppLanguage.ARABIC
        val navigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()

        var currentStep by remember { mutableStateOf(1) }
        var selectedRole by remember { mutableStateOf(UserRole.FARMER) }

        var firstName by remember { mutableStateOf("") }
        var lastName by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var email by remember { mutableStateOf("") }
        var confirmEmail by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var confirmPassword by remember { mutableStateOf("") }

        var licenseNumber by remember { mutableStateOf("") }
        var doctorType by remember { mutableStateOf(DoctorTypes.first()) }
        var farmName by remember { mutableStateOf("") }
        var region by remember { mutableStateOf(TunisianGovernorates.first()) }
        var dateOfBirth by remember { mutableStateOf("") }
        var healthCondition by remember { mutableStateOf(HealthConditions.first()) }
        var profileType by remember { mutableStateOf("NORMAL") }
        var sportInterest by remember { mutableStateOf(SportInterests.first()) }

        var language by remember { mutableStateOf("en") }
        var emergencyContactName by remember { mutableStateOf("") }
        var emergencyContactPhone by remember { mutableStateOf("") }
        var notifyMedication by remember { mutableStateOf(false) }
        var notifyAppointments by remember { mutableStateOf(false) }
        var notifyDiet by remember { mutableStateOf(false) }
        var termsAccepted by remember { mutableStateOf(false) }
        var gdprAccepted by remember { mutableStateOf(false) }
        var clinicName by remember { mutableStateOf("") }
        var availableDays by remember { mutableStateOf<Set<String>>(emptySet()) }
        var certificationNumber by remember { mutableStateOf("") }
        var weight by remember { mutableStateOf("") }
        var height by remember { mutableStateOf("") }
        var weightGoal by remember { mutableStateOf("") }
        var performanceGoal by remember { mutableStateOf("") }
        val weeklyKcal = computeWeeklyKcal(weight, height)

        var isLoading by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }

        val emailMismatch = confirmEmail.isNotEmpty() && confirmEmail != email
        val passwordMismatch = confirmPassword.isNotEmpty() && confirmPassword != password

        val passwordRequirements = listOf(
            "At least 8 characters" to (password.length >= 8),
            "One uppercase letter" to password.any { it.isUpperCase() },
            "One number" to password.any { it.isDigit() },
            "One special character (!@#\$%^&*)" to password.any { it in "!@#\$%^&*" },
        )
        val passwordValid = passwordRequirements.all { it.second }

        val canProceed = when (currentStep) {
            1 -> true
            2 -> firstName.isNotBlank() && lastName.isNotBlank() && phone.isNotBlank() &&
                email.isNotBlank() && confirmEmail.isNotBlank() &&
                password.isNotBlank() && confirmPassword.isNotBlank() &&
                !emailMismatch && !passwordMismatch && passwordValid
            3 -> when (selectedRole) {
                UserRole.DOCTOR -> licenseNumber.isNotBlank()
                UserRole.FARMER -> farmName.isNotBlank() && region.isNotBlank()
                UserRole.CONSUMER -> dateOfBirth.isNotBlank() && profileType.isNotBlank() && when (profileType) {
                    "ATHLETE" -> sportInterest.isNotBlank() && performanceGoal.isNotBlank()
                    "PATIENT" -> healthCondition.isNotBlank()
                    else -> true
                }
                else -> true
            }
            4 -> termsAccepted && gdprAccepted
            else -> false
        }

        fun goBack() {
            if (currentStep > 1) {
                currentStep -= 1
                error = null
            } else {
                navigator.pop()
            }
        }

        fun submit() {
            val isAthleteConsumer = selectedRole == UserRole.CONSUMER && profileType == "ATHLETE"
            val isPatientConsumer = selectedRole == UserRole.CONSUMER && profileType == "PATIENT"
            val needsBodyMetrics = isAthleteConsumer || isPatientConsumer
            val user = User(
                firstName = firstName.trim(),
                lastName = lastName.trim(),
                phone = phone.trim(),
                email = email.trim(),
                role = selectedRole,
                doctorType = if (selectedRole == UserRole.DOCTOR) doctorType else "",
                licenseNumber = if (selectedRole == UserRole.DOCTOR) licenseNumber.trim() else "",
                region = if (selectedRole == UserRole.FARMER) region else "",
                farmName = if (selectedRole == UserRole.FARMER) farmName.trim() else "",
                dateOfBirth = if (selectedRole == UserRole.CONSUMER) dateOfBirth.trim() else "",
                healthCondition = if (isPatientConsumer) healthCondition else "",
                profileType = if (selectedRole == UserRole.CONSUMER) profileType else "NORMAL",
                sportInterest = if (isAthleteConsumer) sportInterest else "",
                createdAt = RegistrationDate,
                language = language,
                emergencyContactName = emergencyContactName.trim(),
                emergencyContactPhone = emergencyContactPhone.trim(),
                notifyMedication = notifyMedication,
                notifyAppointments = notifyAppointments,
                notifyDiet = notifyDiet,
                termsAccepted = termsAccepted,
                gdprAccepted = gdprAccepted,
                clinicName = if (selectedRole == UserRole.DOCTOR) clinicName.trim() else "",
                availableDays = if (selectedRole == UserRole.DOCTOR) availableDays.toList() else emptyList(),
                certificationNumber = if (selectedRole == UserRole.FARMER) certificationNumber.trim() else "",
                weightGoal = if (isAthleteConsumer) weightGoal.trim() else "",
                performanceGoal = if (isAthleteConsumer) performanceGoal else "",
                weeklyCalorieTarget = if (isAthleteConsumer) weeklyKcal else 0,
                weight = if (needsBodyMetrics) weight.trim() else "",
                height = if (needsBodyMetrics) height.trim() else "",
            )
            scope.launch {
                isLoading = true
                error = null
                FirebaseAuthRepository().register(user, password)
                    .onSuccess { signedIn ->
                        val dest = when (signedIn.role) {
                            UserRole.FARMER   -> FarmerHomeScreen()
                            UserRole.DOCTOR   -> DoctorHomeScreen()
                            UserRole.CONSUMER -> if (signedIn.profileType == "ATHLETE") AthleteHomeScreen() else ConsumerHomeScreen()
                            else              -> ConsumerHomeScreen()
                        }
                        navigator.replaceAll(dest)
                    }
                    .onFailure { error = it.message ?: "Registration failed" }
                isLoading = false
            }
        }

        CompositionLocalProvider(LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(text = stringResource(Res.string.create_account), fontWeight = FontWeight.Bold)
                    },
                    navigationIcon = {
                        IconButton(onClick = { goBack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                )
            },
            bottomBar = {
                Column(modifier = Modifier.background(MaterialTheme.colorScheme.surface).padding(24.dp)) {
                    if (error != null) {
                        Text(error!!, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                        Spacer(Modifier.height(8.dp))
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        if (currentStep > 1) {
                            OutlinedButton(
                                onClick = {
                                    currentStep -= 1
                                    error = null
                                },
                                enabled = !isLoading,
                                modifier = Modifier.weight(1f).height(56.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                            ) {
                                Text(
                                    text = "Back",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        Button(
                            onClick = {
                                if (currentStep < TOTAL_STEPS) {
                                    currentStep += 1
                                    error = null
                                } else {
                                    submit()
                                }
                            },
                            enabled = !isLoading && canProceed,
                            modifier = Modifier.weight(1f).height(56.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Text(
                                    text = if (currentStep == TOTAL_STEPS) stringResource(Res.string.create_account) else stringResource(Res.string.continue_btn),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
        ) { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 8.dp),
            ) {
                StepIndicator(currentStep = currentStep)
                Spacer(Modifier.height(24.dp))

                when (currentStep) {
                    1 -> StepRole(
                        selected = selectedRole,
                        onSelect = { selectedRole = it; error = null },
                    )
                    2 -> StepPersonal(
                        firstName = firstName, onFirstNameChange = { firstName = it; error = null },
                        lastName = lastName,   onLastNameChange  = { lastName = it; error = null },
                        phone = phone,         onPhoneChange     = { phone = it.filter(Char::isDigit); error = null },
                        email = email,         onEmailChange     = { email = it; error = null },
                        confirmEmail = confirmEmail, onConfirmEmailChange = { confirmEmail = it; error = null },
                        password = password,   onPasswordChange  = { password = it; error = null },
                        confirmPassword = confirmPassword, onConfirmPasswordChange = { confirmPassword = it; error = null },
                        emailMismatch = emailMismatch,
                        passwordMismatch = passwordMismatch,
                        passwordRequirements = passwordRequirements,
                    )
                    3 -> StepRoleSpecific(
                        role = selectedRole,
                        licenseNumber = licenseNumber, onLicenseChange = { licenseNumber = it; error = null },
                        doctorType = doctorType, onDoctorTypeChange = { doctorType = it; error = null },
                        farmName = farmName, onFarmNameChange = { farmName = it; error = null },
                        region = region, onRegionChange = { region = it; error = null },
                        dateOfBirth = dateOfBirth, onDateOfBirthChange = { dateOfBirth = it; error = null },
                        healthCondition = healthCondition, onHealthConditionChange = { healthCondition = it; error = null },
                        profileType = profileType, onProfileTypeChange = { profileType = it; error = null },
                        sportInterest = sportInterest, onSportInterestChange = { sportInterest = it; error = null },
                        performanceGoal = performanceGoal, onPerformanceGoalChange = { performanceGoal = it; error = null },
                    )
                    4 -> StepFinalDetails(
                        role = selectedRole,
                        profileType = profileType,
                        language = language, onLanguageChange = { language = it; error = null },
                        emergencyContactName = emergencyContactName, onEmergencyContactNameChange = { emergencyContactName = it; error = null },
                        emergencyContactPhone = emergencyContactPhone, onEmergencyContactPhoneChange = { emergencyContactPhone = it.filter(Char::isDigit); error = null },
                        notifyMedication = notifyMedication, onNotifyMedicationChange = { notifyMedication = it },
                        notifyAppointments = notifyAppointments, onNotifyAppointmentsChange = { notifyAppointments = it },
                        notifyDiet = notifyDiet, onNotifyDietChange = { notifyDiet = it },
                        termsAccepted = termsAccepted, onTermsAcceptedChange = { termsAccepted = it },
                        gdprAccepted = gdprAccepted, onGdprAcceptedChange = { gdprAccepted = it },
                        clinicName = clinicName, onClinicNameChange = { clinicName = it; error = null },
                        availableDays = availableDays, onAvailableDaysChange = { availableDays = it },
                        certificationNumber = certificationNumber, onCertificationNumberChange = { certificationNumber = it; error = null },
                        weight = weight, onWeightChange = { weight = it.filter { c -> c.isDigit() || c == '.' }; error = null },
                        height = height, onHeightChange = { height = it.filter { c -> c.isDigit() || c == '.' }; error = null },
                        weightGoal = weightGoal, onWeightGoalChange = { weightGoal = it.filter { c -> c.isDigit() || c == '.' }; error = null },
                        performanceGoal = performanceGoal, onPerformanceGoalChange = { performanceGoal = it; error = null },
                        weeklyKcal = weeklyKcal,
                    )
                }

                Spacer(Modifier.height(16.dp))
            }
        }
        }
    }

    @Composable
    private fun StepIndicator(currentStep: Int) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            repeat(TOTAL_STEPS) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(if (index < currentStep) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                )
            }
        }
    }

    @Composable
    private fun StepRole(selected: UserRole, onSelect: (UserRole) -> Unit) {
        Column {
            Text("Choose your role", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Roles.forEach { option ->
                    val isSelected = selected == option.role
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else Color.Transparent)
                            .border(
                                width = 2.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(12.dp),
                            )
                            .clickable { onSelect(option.role) }
                            .padding(16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(option.emoji, fontSize = 32.sp)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                option.label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun StepPersonal(
        firstName: String, onFirstNameChange: (String) -> Unit,
        lastName: String,  onLastNameChange:  (String) -> Unit,
        phone: String,     onPhoneChange:     (String) -> Unit,
        email: String,     onEmailChange:     (String) -> Unit,
        confirmEmail: String, onConfirmEmailChange: (String) -> Unit,
        password: String,  onPasswordChange:  (String) -> Unit,
        confirmPassword: String, onConfirmPasswordChange: (String) -> Unit,
        emailMismatch: Boolean,
        passwordMismatch: Boolean,
        passwordRequirements: List<Pair<String, Boolean>>,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Personal info", fontSize = 16.sp, fontWeight = FontWeight.Bold)

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FormField(
                    value = firstName, onValueChange = onFirstNameChange,
                    label = "First name", modifier = Modifier.weight(1f),
                )
                FormField(
                    value = lastName, onValueChange = onLastNameChange,
                    label = "Last name", modifier = Modifier.weight(1f),
                )
            }

            FormField(
                value = phone, onValueChange = onPhoneChange,
                label = "Phone number",
                keyboard = KeyboardType.Phone,
            )

            FormField(
                value = email, onValueChange = onEmailChange,
                label = "Email",
                keyboard = KeyboardType.Email,
            )
            FormField(
                value = confirmEmail, onValueChange = onConfirmEmailChange,
                label = "Confirm email",
                keyboard = KeyboardType.Email,
                isError = emailMismatch,
            )
            if (emailMismatch) {
                Text(
                    "Emails do not match",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                )
            }

            FormField(
                value = password, onValueChange = onPasswordChange,
                label = "Password",
                visualTransformation = PasswordVisualTransformation(),
            )
            if (password.isNotEmpty()) {
                Column(
                    modifier = Modifier.padding(start = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    passwordRequirements.forEach { (label, met) ->
                        PasswordRequirementRow(text = label, met = met)
                    }
                }
            }
            FormField(
                value = confirmPassword, onValueChange = onConfirmPasswordChange,
                label = "Confirm password",
                visualTransformation = PasswordVisualTransformation(),
                isError = passwordMismatch,
            )
            if (passwordMismatch) {
                Text(
                    "Passwords do not match",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                )
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun StepRoleSpecific(
        role: UserRole,
        licenseNumber: String, onLicenseChange: (String) -> Unit,
        doctorType: String, onDoctorTypeChange: (String) -> Unit,
        farmName: String, onFarmNameChange: (String) -> Unit,
        region: String, onRegionChange: (String) -> Unit,
        dateOfBirth: String, onDateOfBirthChange: (String) -> Unit,
        healthCondition: String, onHealthConditionChange: (String) -> Unit,
        profileType: String, onProfileTypeChange: (String) -> Unit,
        sportInterest: String, onSportInterestChange: (String) -> Unit,
        performanceGoal: String, onPerformanceGoalChange: (String) -> Unit,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Almost done", fontSize = 16.sp, fontWeight = FontWeight.Bold)

            when (role) {
                UserRole.DOCTOR -> {
                    FormField(
                        value = licenseNumber, onValueChange = onLicenseChange,
                        label = "License number",
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("Doctor type", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    DoctorTypes.forEach { type ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .selectable(
                                    selected = doctorType == type,
                                    onClick = { onDoctorTypeChange(type) },
                                )
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(
                                selected = doctorType == type,
                                onClick = { onDoctorTypeChange(type) },
                                colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary),
                            )
                            Text(type, fontSize = 14.sp)
                        }
                    }
                }
                UserRole.FARMER -> {
                    FormField(
                        value = farmName, onValueChange = onFarmNameChange,
                        label = "Farm name",
                    )
                    DropdownField(
                        label = "Region",
                        selected = region,
                        options = TunisianGovernorates,
                        onSelect = onRegionChange,
                    )
                }
                UserRole.CONSUMER -> {
                    Text("Profile type", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ConsumerProfileTypes.forEach { option ->
                            ConsumerProfileCard(
                                option = option,
                                isSelected = profileType == option.value,
                                onSelect = onProfileTypeChange,
                            )
                        }
                    }

                    Spacer(Modifier.height(4.dp))

                    FormField(
                        value = dateOfBirth, onValueChange = onDateOfBirthChange,
                        label = "Date of birth (YYYY-MM-DD)",
                    )

                    when (profileType) {
                        "ATHLETE" -> {
                            DropdownField(
                                label = "Sport interest",
                                selected = sportInterest,
                                options = SportInterests,
                                onSelect = onSportInterestChange,
                            )
                            FormField(
                                value = performanceGoal, onValueChange = onPerformanceGoalChange,
                                label = "Performance goal",
                            )
                        }
                        "PATIENT" -> {
                            DropdownField(
                                label = "Health condition",
                                selected = healthCondition,
                                options = HealthConditions,
                                onSelect = onHealthConditionChange,
                            )
                            Text(
                                "Your doctor will complete your medical file",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                else -> {
                    Text(
                        "No additional information required",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }

    @Composable
    private fun ConsumerProfileCard(
        option: ProfileTypeOption,
        isSelected: Boolean,
        onSelect: (String) -> Unit,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(if (isSelected) ProfileSelectedBg else Color.Transparent)
                .border(
                    width = 2.dp,
                    color = if (isSelected) ProfileSelectedBorder else MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(12.dp),
                )
                .clickable { onSelect(option.value) }
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(option.emoji, fontSize = 32.sp)
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = option.label,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) ProfileSelectedBorder else MaterialTheme.colorScheme.onSurface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = option.description,
                    fontSize = 13.sp,
                    color = if (isSelected) ProfileSelectedBorder.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    @Composable
    private fun PasswordRequirementRow(text: String, met: Boolean) {
        val color = if (met) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (met) "✓" else "•",
                color = color,
                fontSize = 12.sp,
                fontWeight = if (met) FontWeight.Bold else FontWeight.Normal,
            )
            Spacer(Modifier.width(6.dp))
            Text(text, fontSize = 12.sp, color = color)
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun StepFinalDetails(
        role: UserRole,
        profileType: String,
        language: String, onLanguageChange: (String) -> Unit,
        emergencyContactName: String, onEmergencyContactNameChange: (String) -> Unit,
        emergencyContactPhone: String, onEmergencyContactPhoneChange: (String) -> Unit,
        notifyMedication: Boolean, onNotifyMedicationChange: (Boolean) -> Unit,
        notifyAppointments: Boolean, onNotifyAppointmentsChange: (Boolean) -> Unit,
        notifyDiet: Boolean, onNotifyDietChange: (Boolean) -> Unit,
        termsAccepted: Boolean, onTermsAcceptedChange: (Boolean) -> Unit,
        gdprAccepted: Boolean, onGdprAcceptedChange: (Boolean) -> Unit,
        clinicName: String, onClinicNameChange: (String) -> Unit,
        availableDays: Set<String>, onAvailableDaysChange: (Set<String>) -> Unit,
        certificationNumber: String, onCertificationNumberChange: (String) -> Unit,
        weight: String, onWeightChange: (String) -> Unit,
        height: String, onHeightChange: (String) -> Unit,
        weightGoal: String, onWeightGoalChange: (String) -> Unit,
        performanceGoal: String, onPerformanceGoalChange: (String) -> Unit,
        weeklyKcal: Int,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Final details", fontSize = 16.sp, fontWeight = FontWeight.Bold)

            Text("Language", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Languages.forEach { opt ->
                    LanguageCard(
                        option = opt,
                        isSelected = language == opt.code,
                        onSelect = onLanguageChange,
                    )
                }
            }

            Text("Emergency contact", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            FormField(
                value = emergencyContactName, onValueChange = onEmergencyContactNameChange,
                label = "Contact name",
            )
            FormField(
                value = emergencyContactPhone, onValueChange = onEmergencyContactPhoneChange,
                label = "Contact phone",
                keyboard = KeyboardType.Phone,
            )

            Text("Notification preferences", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            ToggleRow("Medication reminders", notifyMedication, onNotifyMedicationChange)
            ToggleRow("Appointment reminders", notifyAppointments, onNotifyAppointmentsChange)
            ToggleRow("Diet & nutrition tips", notifyDiet, onNotifyDietChange)

            when (role) {
                UserRole.DOCTOR -> {
                    Text("Practice", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    FormField(
                        value = clinicName, onValueChange = onClinicNameChange,
                        label = "Clinic / Hospital name",
                    )
                    Text("Available days", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        WeekDays.forEach { day ->
                            WeekDayChip(
                                day = day,
                                isSelected = day in availableDays,
                                onToggle = {
                                    onAvailableDaysChange(
                                        if (day in availableDays) availableDays - day
                                        else availableDays + day,
                                    )
                                },
                            )
                        }
                    }
                }
                UserRole.FARMER -> {
                    FormField(
                        value = certificationNumber, onValueChange = onCertificationNumberChange,
                        label = "Organic certification number (optional)",
                    )
                }
                UserRole.CONSUMER -> when (profileType) {
                    "ATHLETE" -> {
                        FormField(
                            value = weight, onValueChange = onWeightChange,
                            label = "Weight (kg)",
                            keyboard = KeyboardType.Number,
                        )
                        FormField(
                            value = height, onValueChange = onHeightChange,
                            label = "Height (cm)",
                            keyboard = KeyboardType.Number,
                        )
                        FormField(
                            value = weightGoal, onValueChange = onWeightGoalChange,
                            label = "Weight goal (target kg)",
                            keyboard = KeyboardType.Number,
                        )
                        if (weeklyKcal > 0) {
                            Text(
                                text = "Weekly target ≈ $weeklyKcal kcal",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    "PATIENT" -> {
                        FormField(
                            value = weight, onValueChange = onWeightChange,
                            label = "Weight (kg)",
                            keyboard = KeyboardType.Number,
                        )
                        FormField(
                            value = height, onValueChange = onHeightChange,
                            label = "Height (cm)",
                            keyboard = KeyboardType.Number,
                        )
                        Text(
                            text = "Your doctor will complete your medical file after your first consultation",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    else -> Unit
                }
                else -> Unit
            }

            Spacer(Modifier.height(4.dp))
            CheckRow(checked = termsAccepted, onCheckedChange = onTermsAcceptedChange) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("I accept the ", fontSize = 13.sp)
                    Text(
                        text = "Terms & Conditions",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.tertiary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { onTermsAcceptedChange(!termsAccepted) },
                    )
                }
            }
            CheckRow(checked = gdprAccepted, onCheckedChange = onGdprAcceptedChange) {
                Text(
                    text = "I consent to data processing for healthcare purposes",
                    fontSize = 13.sp,
                )
            }
        }
    }

    @Composable
    private fun RowScope.LanguageCard(
        option: LanguageOption,
        isSelected: Boolean,
        onSelect: (String) -> Unit,
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else Color.Transparent)
                .border(
                    width = 2.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(12.dp),
                )
                .clickable { onSelect(option.code) }
                .padding(vertical = 12.dp, horizontal = 4.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(option.emoji, fontSize = 22.sp)
                Spacer(Modifier.height(2.dp))
                Text(
                    option.label,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }

    @Composable
    private fun ToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, fontSize = 14.sp, modifier = Modifier.weight(1f))
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
            )
        }
    }

    @Composable
    private fun CheckRow(
        checked: Boolean,
        onCheckedChange: (Boolean) -> Unit,
        content: @Composable () -> Unit,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
            )
            content()
        }
    }

    @Composable
    private fun RowScope.WeekDayChip(day: String, isSelected: Boolean, onToggle: () -> Unit) {
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(8.dp))
                .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                .border(
                    width = 1.dp,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    shape = RoundedCornerShape(8.dp),
                )
                .clickable { onToggle() }
                .padding(vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = day,
                fontSize = 11.sp,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium,
            )
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun FormField(
        value: String,
        onValueChange: (String) -> Unit,
        label: String,
        modifier: Modifier = Modifier,
        keyboard: KeyboardType = KeyboardType.Text,
        visualTransformation: VisualTransformation = VisualTransformation.None,
        isError: Boolean = false,
    ) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            modifier = modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboard),
            visualTransformation = visualTransformation,
            isError = isError,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                focusedLabelColor = MaterialTheme.colorScheme.primary,
            ),
        )
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun DropdownField(
        label: String,
        selected: String,
        options: List<String>,
        onSelect: (String) -> Unit,
    ) {
        var expanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
        ) {
            OutlinedTextField(
                value = selected,
                onValueChange = {},
                readOnly = true,
                label = { Text(label) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    focusedLabelColor = MaterialTheme.colorScheme.primary,
                ),
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            onSelect(option)
                            expanded = false
                        },
                    )
                }
            }
        }
    }
}

package com.example.healthkey.presentation.auth.login

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.example.healthkey.core.AppLanguage
import com.example.healthkey.core.LocalAppLanguage
import com.example.healthkey.data.model.UserRole
import com.example.healthkey.data.repository.FirebaseAuthRepository
import com.example.healthkey.presentation.athlete.home.AthleteHomeScreen
import com.example.healthkey.presentation.auth.register.RegisterScreen
import com.example.healthkey.presentation.consumer.home.ConsumerHomeScreen
import com.example.healthkey.presentation.doctor.home.DoctorHomeScreen
import com.example.healthkey.presentation.farmer.home.FarmerHomeScreen
import healthkey.composeapp.generated.resources.Res
import healthkey.composeapp.generated.resources.healthkey_logo
import healthkey.composeapp.generated.resources.no_account
import healthkey.composeapp.generated.resources.sign_in
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource

private val DarkGreen = Color(0xFF1B4332)

class LoginScreen : Screen {
    @Composable
    override fun Content() {
        val lang = LocalAppLanguage.current
        val isRtl = lang == AppLanguage.ARABIC
        val navigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()

        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var isLoading by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }

        CompositionLocalProvider(LocalLayoutDirection provides if (isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        Box(
            modifier = Modifier.fillMaxSize().background(DarkGreen),
            contentAlignment = Alignment.Center,
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(0.9f).padding(vertical = 24.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            ) {
                Column(
                    modifier = Modifier.padding(24.dp).fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Logo
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkGreen),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(Res.drawable.healthkey_logo),
                            contentDescription = "HealthKey logo",
                            modifier = Modifier.size(36.dp),
                        )
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("HealthKey", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = DarkGreen)
                    Text("From the field to your wellbeing", fontSize = 14.sp, color = Color.Gray)

                    Spacer(Modifier.height(32.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; error = null },
                        label = { Text("Email Address") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DarkGreen,
                            focusedLabelColor = DarkGreen,
                        ),
                    )

                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; error = null },
                        label = { Text("Password") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DarkGreen,
                            focusedLabelColor = DarkGreen,
                        ),
                    )

                    if (error != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = error!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp,
                        )
                    }

                    Spacer(Modifier.height(32.dp))

                    Button(
                        onClick = {
                            scope.launch {
                                isLoading = true
                                error = null
                                try {
                                    val repo = FirebaseAuthRepository()
                                    repo.signIn(email.trim(), password)
                                        .onSuccess { user ->
                                            if (!repo.isEmailVerified()) {
                                                repo.signOut()
                                                error = "Please verify your email before signing in. Check your inbox."
                                                return@onSuccess
                                            }
                                            val dest = when (user.role) {
                                                UserRole.FARMER -> FarmerHomeScreen()
                                                UserRole.DOCTOR -> DoctorHomeScreen()
                                                UserRole.ATHLETE -> AthleteHomeScreen()
                                                UserRole.CONSUMER -> if (user.profileType == "ATHLETE") AthleteHomeScreen() else ConsumerHomeScreen()
                                                else -> ConsumerHomeScreen()
                                            }
                                            navigator.replaceAll(dest)
                                        }
                                        .onFailure { t ->
                                            error = t.message ?: "Sign in failed"
                                        }
                                } catch (t: Throwable) {
                                    error = "Sign in error: ${t.message ?: t::class.simpleName}"
                                }
                                isLoading = false
                            }
                        },
                        enabled = !isLoading && email.isNotBlank() && password.isNotBlank(),
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DarkGreen),
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp,
                            )
                        } else {
                            Text(
                                text = stringResource(Res.string.sign_in),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    TextButton(onClick = { navigator.push(RegisterScreen()) }) {
                        Text(
                            text = stringResource(Res.string.no_account),
                            color = DarkGreen,
                            fontSize = 14.sp,
                        )
                    }
                }
            }
        }
        }
    }
}

package com.example.healthkey.presentation.auth.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.example.healthkey.data.model.UserRole
import com.example.healthkey.data.repository.FirebaseAuthRepository
import com.example.healthkey.presentation.athlete.home.AthleteHomeScreen
import com.example.healthkey.presentation.auth.register.RegisterScreen
import com.example.healthkey.presentation.consumer.home.ConsumerHomeScreen
import com.example.healthkey.presentation.doctor.home.DoctorHomeScreen
import com.example.healthkey.presentation.farmer.home.FarmerHomeScreen
import kotlinx.coroutines.launch

private val DarkGreen = Color(0xFF1B4332)

class LoginScreen : Screen {
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()

        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        var isLoading by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }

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
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkGreen),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("H", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.height(12.dp))
                    Text("HealthKey", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = DarkGreen)
                    Text("AI · Blockchain · Tunisia", fontSize = 14.sp, color = Color.Gray)

                    Spacer(Modifier.height(32.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; error = null },
                        label = { Text("Email Address") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true,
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
                                    println("HealthKey: signIn() called for ${email.trim()}")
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
                                                else -> ConsumerHomeScreen()
                                            }
                                            navigator.replaceAll(dest)
                                        }
                                        .onFailure { t ->
                                            println("HealthKey: signIn failed: ${t::class.simpleName}: ${t.message}")
                                            error = t.message ?: "Sign in failed"
                                        }
                                } catch (t: Throwable) {
                                    println("HealthKey: signIn crash: ${t::class.simpleName}: ${t.message}")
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
                            Text("Sign in", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    TextButton(onClick = { navigator.push(RegisterScreen()) }) {
                        Text("Don't have an account? Register", color = DarkGreen, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

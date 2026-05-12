package com.example.healthkey.data.model

data class DietPlan(
    val id: String = "",
    val patientId: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val planName: String = "",
    val meals: List<String> = emptyList(),
    val restrictions: List<String> = emptyList(),
    val recommendations: List<String> = emptyList(),
    val createdAt: String = "",
    val active: Boolean = true,
)

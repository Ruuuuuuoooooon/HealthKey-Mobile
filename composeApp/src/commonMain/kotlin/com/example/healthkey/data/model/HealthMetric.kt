package com.example.healthkey.data.model

data class HealthMetric(
    val id: String = "",
    val patientId: String = "",
    val date: String = "",
    val weight: Float = 0f,
    val bloodSugar: Float = 0f,
    val bloodPressureSystolic: Int = 0,
    val bloodPressureDiastolic: Int = 0,
    val notes: String = "",
)

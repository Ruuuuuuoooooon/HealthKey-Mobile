package com.example.healthkey.data.model

data class Medication(
    val id: String = "",
    val patientId: String = "",
    val name: String = "",
    val dosage: String = "",
    val frequency: String = "",
    val times: List<String> = emptyList(),
    val startDate: String = "",
    val active: Boolean = true,
    val takenToday: Boolean = false,
)

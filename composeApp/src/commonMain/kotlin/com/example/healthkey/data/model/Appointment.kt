package com.example.healthkey.data.model

data class Appointment(
    val id: String = "",
    val patientId: String = "",
    val patientName: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val requestedDate: String = "",
    val requestedTime: String = "",
    val status: String = "PENDING",
    val note: String = "",
)

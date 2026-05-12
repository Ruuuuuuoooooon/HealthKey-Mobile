package com.example.healthkey.data.model

data class Order(
    val id: String = "",
    val consumerId: String = "",
    val consumerName: String = "",
    val farmerId: String = "",
    val productId: String = "",
    val productName: String = "",
    val quantityKg: Float = 0f,
    val totalPrice: Float = 0f,
    val status: String = "PENDING",
    val createdAt: String = "",
)

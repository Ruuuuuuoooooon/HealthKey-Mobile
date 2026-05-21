package com.example.healthkey.data.local

import com.example.healthkey.data.model.Farmer
import com.example.healthkey.data.model.Patient
import com.example.healthkey.data.model.Product

actual class OfflineCache actual constructor() {
    actual suspend fun saveFarmers(items: List<Farmer>) {}
    actual suspend fun loadFarmers(): List<Farmer> = emptyList()
    actual suspend fun saveProducts(items: List<Product>) {}
    actual suspend fun loadProducts(): List<Product> = emptyList()
    actual suspend fun savePatients(items: List<Patient>) {}
    actual suspend fun loadPatients(): List<Patient> = emptyList()
}

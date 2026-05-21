package com.example.healthkey.data.local

import com.example.healthkey.data.model.Farmer
import com.example.healthkey.data.model.Patient
import com.example.healthkey.data.model.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

expect class OfflineCache() {
    suspend fun saveFarmers(items: List<Farmer>)
    suspend fun loadFarmers(): List<Farmer>
    suspend fun saveProducts(items: List<Product>)
    suspend fun loadProducts(): List<Product>
    suspend fun savePatients(items: List<Patient>)
    suspend fun loadPatients(): List<Patient>
}

object OfflineState {
    private val _isOffline = MutableStateFlow(false)
    val isOffline: StateFlow<Boolean> = _isOffline
    fun markOffline(value: Boolean) {
        _isOffline.value = value
    }
}

object OfflineCacheHolder {
    val cache: OfflineCache by lazy { OfflineCache() }
}

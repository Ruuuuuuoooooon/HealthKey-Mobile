package com.example.healthkey.data.local

import android.content.Context
import com.example.healthkey.AppContextHolder
import com.example.healthkey.data.model.Farmer
import com.example.healthkey.data.model.NutriProfile
import com.example.healthkey.data.model.Patient
import com.example.healthkey.data.model.Product
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

private const val PREFS = "healthkey_cache"
private const val KEY_FARMERS = "farmers"
private const val KEY_PRODUCTS = "products"
private const val KEY_PATIENTS = "patients"

private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

@Serializable
private data class CachedFarmer(
    val id: String = "",
    val name: String = "",
    val region: String = "",
    val crop: String = "",
    val method: String = "",
    val yieldTons: Float = 0f,
    val chemicalRisk: String = "",
    val certifiedOrganic: Boolean = false,
    val stockKg: Float = 0f,
    val pricePerKg: Float = 0f,
)

@Serializable
private data class CachedProduct(
    val id: String = "",
    val farmerId: String = "",
    val name: String = "",
    val region: String = "",
    val method: String = "",
    val nutritionalTag: String = "",
    val recommendedFor: String = "",
    val chemicalRisk: String = "",
    val stockKg: Float = 0f,
    val price: Float = 0f,
    val organic: Boolean = false,
)

@Serializable
private data class CachedPatient(
    val id: String = "",
    val name: String = "",
    val age: Int = 0,
    val condition: String = "",
    val doctorName: String = "",
    val dietPlan: String = "",
    val allergies: String = "",
    val lastVisit: String = "",
    val notes: String = "",
    val profile: String = NutriProfile.GENERAL.name,
)

private fun Farmer.toCached() = CachedFarmer(id, name, region, crop, method, yieldTons, chemicalRisk, certifiedOrganic, stockKg, pricePerKg)
private fun CachedFarmer.toDomain() = Farmer(id, name, region, crop, method, yieldTons, chemicalRisk, certifiedOrganic, stockKg, pricePerKg)
private fun Product.toCached() = CachedProduct(id, farmerId, name, region, method, nutritionalTag, recommendedFor, chemicalRisk, stockKg, price, organic)
private fun CachedProduct.toDomain() = Product(id, farmerId, name, region, method, nutritionalTag, recommendedFor, chemicalRisk, stockKg, price, organic)
private fun Patient.toCached() = CachedPatient(id, name, age, condition, doctorName, dietPlan, allergies, lastVisit, notes, profile.name)
private fun CachedPatient.toDomain() = Patient(
    id = id, name = name, age = age, condition = condition, doctorName = doctorName,
    dietPlan = dietPlan, allergies = allergies, lastVisit = lastVisit, notes = notes,
    profile = runCatching { NutriProfile.valueOf(profile) }.getOrDefault(NutriProfile.GENERAL),
)

actual class OfflineCache actual constructor() {
    private val prefs by lazy {
        AppContextHolder.context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    }

    actual suspend fun saveFarmers(items: List<Farmer>) = withContext(Dispatchers.IO) {
        val payload = json.encodeToString(
            ListSerializer(CachedFarmer.serializer()),
            items.map { it.toCached() },
        )
        prefs.edit().putString(KEY_FARMERS, payload).apply()
    }

    actual suspend fun loadFarmers(): List<Farmer> = withContext(Dispatchers.IO) {
        val raw = prefs.getString(KEY_FARMERS, null) ?: return@withContext emptyList()
        runCatching {
            json.decodeFromString(ListSerializer(CachedFarmer.serializer()), raw).map { it.toDomain() }
        }.getOrDefault(emptyList())
    }

    actual suspend fun saveProducts(items: List<Product>) = withContext(Dispatchers.IO) {
        val payload = json.encodeToString(
            ListSerializer(CachedProduct.serializer()),
            items.map { it.toCached() },
        )
        prefs.edit().putString(KEY_PRODUCTS, payload).apply()
    }

    actual suspend fun loadProducts(): List<Product> = withContext(Dispatchers.IO) {
        val raw = prefs.getString(KEY_PRODUCTS, null) ?: return@withContext emptyList()
        runCatching {
            json.decodeFromString(ListSerializer(CachedProduct.serializer()), raw).map { it.toDomain() }
        }.getOrDefault(emptyList())
    }

    actual suspend fun savePatients(items: List<Patient>) = withContext(Dispatchers.IO) {
        val payload = json.encodeToString(
            ListSerializer(CachedPatient.serializer()),
            items.map { it.toCached() },
        )
        prefs.edit().putString(KEY_PATIENTS, payload).apply()
    }

    actual suspend fun loadPatients(): List<Patient> = withContext(Dispatchers.IO) {
        val raw = prefs.getString(KEY_PATIENTS, null) ?: return@withContext emptyList()
        runCatching {
            json.decodeFromString(ListSerializer(CachedPatient.serializer()), raw).map { it.toDomain() }
        }.getOrDefault(emptyList())
    }
}

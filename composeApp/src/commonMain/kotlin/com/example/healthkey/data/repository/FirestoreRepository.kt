package com.example.healthkey.data.repository

import com.example.healthkey.core.storage.uploadProfilePhotoToStorage
import com.example.healthkey.data.local.OfflineCacheHolder
import com.example.healthkey.data.local.OfflineState
import com.example.healthkey.data.model.Appointment
import com.example.healthkey.data.model.DietPlan
import com.example.healthkey.data.model.Farmer
import com.example.healthkey.data.model.HealthMetric
import com.example.healthkey.data.model.Medication
import com.example.healthkey.data.model.NutriProfile
import com.example.healthkey.data.model.Order
import com.example.healthkey.data.model.Patient
import com.example.healthkey.data.model.Product
import com.example.healthkey.data.model.User
import com.example.healthkey.data.model.UserRole
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.DocumentSnapshot
import dev.gitlive.firebase.firestore.firestore
import kotlinx.serialization.Serializable

@Serializable
private data class FarmerDto(
    val name: String = "",
    val region: String = "",
    val crop: String = "",
    val method: String = "",
    val yieldTons: Double = 0.0,
    val chemicalRisk: String = "",
    val certifiedOrganic: Boolean = false,
    val stockKg: Double = 0.0,
    val pricePerKg: Double = 0.0,
)

@Serializable
private data class ProductDto(
    val farmerId: String = "",
    val name: String = "",
    val region: String = "",
    val method: String = "",
    val nutritionalTag: String = "",
    val recommendedFor: String = "",
    val chemicalRisk: String = "",
    val stockKg: Double = 0.0,
    val price: Double = 0.0,
    val organic: Boolean = false,
)

@Serializable
private data class PatientDto(
    val name: String = "",
    val age: Long = 0,
    val condition: String = "",
    val doctorName: String = "",
    val dietPlan: String = "",
    val allergies: String = "",
    val lastVisit: String = "",
    val notes: String = "",
    val profile: String = NutriProfile.GENERAL.name,
)

@Serializable
private data class UserDocDto(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val phone: String = "",
    val role: String = "",
    val verified: Boolean = false,
    val doctorType: String = "",
    val licenseNumber: String = "",
    val region: String = "",
    val farmName: String = "",
    val dateOfBirth: String = "",
    val healthCondition: String = "",
    val profileType: String = "NORMAL",
    val sportInterest: String = "",
    val assignedDoctorId: String = "",
    val createdAt: String = "",
    val language: String = "en",
    val emergencyContactName: String = "",
    val emergencyContactPhone: String = "",
    val notifyMedication: Boolean = false,
    val notifyAppointments: Boolean = false,
    val notifyDiet: Boolean = false,
    val termsAccepted: Boolean = false,
    val gdprAccepted: Boolean = false,
    val clinicName: String = "",
    val availableDays: List<String> = emptyList(),
    val certificationNumber: String = "",
    val weightGoal: String = "",
    val performanceGoal: String = "",
    val weeklyCalorieTarget: Long = 0,
    val weight: String = "",
    val height: String = "",
    val profilePhotoUrl: String = "",
    val appointments: List<String> = emptyList(),
    val deviceToken: String = "",
)

@Serializable
private data class AppointmentDto(
    val patientId: String = "",
    val patientName: String = "",
    val doctorId: String = "",
    val doctorName: String = "",
    val requestedDate: String = "",
    val requestedTime: String = "",
    val status: String = "PENDING",
    val note: String = "",
)

@Serializable
private data class DietPlanDto(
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

@Serializable
private data class HealthMetricDto(
    val patientId: String = "",
    val date: String = "",
    val weight: Double = 0.0,
    val bloodSugar: Double = 0.0,
    val bloodPressureSystolic: Long = 0,
    val bloodPressureDiastolic: Long = 0,
    val notes: String = "",
)

@Serializable
private data class OrderDto(
    val consumerId: String = "",
    val consumerName: String = "",
    val farmerId: String = "",
    val productId: String = "",
    val productName: String = "",
    val quantityKg: Double = 0.0,
    val totalPrice: Double = 0.0,
    val status: String = "PENDING",
    val createdAt: String = "",
)

@Serializable
private data class MedicationDto(
    val patientId: String = "",
    val name: String = "",
    val dosage: String = "",
    val frequency: String = "",
    val times: List<String> = emptyList(),
    val startDate: String = "",
    val active: Boolean = true,
    val takenToday: Boolean = false,
)

private fun DocumentSnapshot.toFarmer(): Farmer {
    val dto = data<FarmerDto>()
    return Farmer(
        id = id,
        name = dto.name,
        region = dto.region,
        crop = dto.crop,
        method = dto.method,
        yieldTons = dto.yieldTons.toFloat(),
        chemicalRisk = dto.chemicalRisk,
        certifiedOrganic = dto.certifiedOrganic,
        stockKg = dto.stockKg.toFloat(),
        pricePerKg = dto.pricePerKg.toFloat(),
    )
}

private fun DocumentSnapshot.toProduct(): Product {
    val dto = data<ProductDto>()
    return Product(
        id = id,
        farmerId = dto.farmerId,
        name = dto.name,
        region = dto.region,
        method = dto.method,
        nutritionalTag = dto.nutritionalTag,
        recommendedFor = dto.recommendedFor,
        chemicalRisk = dto.chemicalRisk,
        stockKg = dto.stockKg.toFloat(),
        price = dto.price.toFloat(),
        organic = dto.organic,
    )
}

private fun DocumentSnapshot.toPatient(): Patient {
    val dto = data<PatientDto>()
    return Patient(
        id = id,
        name = dto.name,
        age = dto.age.toInt(),
        condition = dto.condition,
        doctorName = dto.doctorName,
        dietPlan = dto.dietPlan,
        allergies = dto.allergies,
        lastVisit = dto.lastVisit,
        notes = dto.notes,
        profile = runCatching { NutriProfile.valueOf(dto.profile) }.getOrDefault(NutriProfile.GENERAL),
    )
}

private fun DocumentSnapshot.toUser(): User {
    val dto = data<UserDocDto>()
    return User(
        uid = id,
        firstName = dto.firstName,
        lastName = dto.lastName,
        email = dto.email,
        phone = dto.phone,
        role = runCatching { UserRole.valueOf(dto.role) }.getOrDefault(UserRole.CONSUMER),
        verified = dto.verified,
        doctorType = dto.doctorType,
        licenseNumber = dto.licenseNumber,
        region = dto.region,
        farmName = dto.farmName,
        dateOfBirth = dto.dateOfBirth,
        healthCondition = dto.healthCondition,
        profileType = dto.profileType.ifBlank { "NORMAL" },
        sportInterest = dto.sportInterest,
        assignedDoctorId = dto.assignedDoctorId,
        createdAt = dto.createdAt,
        language = dto.language.ifBlank { "en" },
        emergencyContactName = dto.emergencyContactName,
        emergencyContactPhone = dto.emergencyContactPhone,
        notifyMedication = dto.notifyMedication,
        notifyAppointments = dto.notifyAppointments,
        notifyDiet = dto.notifyDiet,
        termsAccepted = dto.termsAccepted,
        gdprAccepted = dto.gdprAccepted,
        clinicName = dto.clinicName,
        availableDays = dto.availableDays,
        certificationNumber = dto.certificationNumber,
        weightGoal = dto.weightGoal,
        performanceGoal = dto.performanceGoal,
        weeklyCalorieTarget = dto.weeklyCalorieTarget.toInt(),
        weight = dto.weight,
        height = dto.height,
        profilePhotoUrl = dto.profilePhotoUrl,
        appointments = dto.appointments,
    )
}

private fun DocumentSnapshot.toAppointment(): Appointment {
    val dto = data<AppointmentDto>()
    return Appointment(
        id = id,
        patientId = dto.patientId,
        patientName = dto.patientName,
        doctorId = dto.doctorId,
        doctorName = dto.doctorName,
        requestedDate = dto.requestedDate,
        requestedTime = dto.requestedTime,
        status = dto.status,
        note = dto.note,
    )
}

private fun DocumentSnapshot.toDietPlan(): DietPlan {
    val dto = data<DietPlanDto>()
    return DietPlan(
        id = id,
        patientId = dto.patientId,
        doctorId = dto.doctorId,
        doctorName = dto.doctorName,
        planName = dto.planName,
        meals = dto.meals,
        restrictions = dto.restrictions,
        recommendations = dto.recommendations,
        createdAt = dto.createdAt,
        active = dto.active,
    )
}

private fun DocumentSnapshot.toHealthMetric(): HealthMetric {
    val dto = data<HealthMetricDto>()
    return HealthMetric(
        id = id,
        patientId = dto.patientId,
        date = dto.date,
        weight = dto.weight.toFloat(),
        bloodSugar = dto.bloodSugar.toFloat(),
        bloodPressureSystolic = dto.bloodPressureSystolic.toInt(),
        bloodPressureDiastolic = dto.bloodPressureDiastolic.toInt(),
        notes = dto.notes,
    )
}

private fun DocumentSnapshot.toOrder(): Order {
    val dto = data<OrderDto>()
    return Order(
        id = id,
        consumerId = dto.consumerId,
        consumerName = dto.consumerName,
        farmerId = dto.farmerId,
        productId = dto.productId,
        productName = dto.productName,
        quantityKg = dto.quantityKg.toFloat(),
        totalPrice = dto.totalPrice.toFloat(),
        status = dto.status,
        createdAt = dto.createdAt,
    )
}

private fun DocumentSnapshot.toMedication(): Medication {
    val dto = data<MedicationDto>()
    return Medication(
        id = id,
        patientId = dto.patientId,
        name = dto.name,
        dosage = dto.dosage,
        frequency = dto.frequency,
        times = dto.times,
        startDate = dto.startDate,
        active = dto.active,
        takenToday = dto.takenToday,
    )
}

class FirestoreRepository {
    private val db = Firebase.firestore
    private val cache get() = OfflineCacheHolder.cache

    suspend fun getFarmers(): List<Farmer> = try {
        val data = db.collection("farmers").get().documents.map { it.toFarmer() }
        if (data.isNotEmpty()) cache.saveFarmers(data)
        OfflineState.markOffline(false)
        data
    } catch (e: Exception) {
        val cached = cache.loadFarmers()
        if (cached.isNotEmpty()) OfflineState.markOffline(true)
        cached
    }

    suspend fun addFarmer(farmer: Farmer): Result<Unit> = runCatching {
        db.collection("farmers").document(farmer.id).set(
            FarmerDto(
                name = farmer.name,
                region = farmer.region,
                crop = farmer.crop,
                method = farmer.method,
                yieldTons = farmer.yieldTons.toDouble(),
                chemicalRisk = farmer.chemicalRisk,
                certifiedOrganic = farmer.certifiedOrganic,
                stockKg = farmer.stockKg.toDouble(),
                pricePerKg = farmer.pricePerKg.toDouble(),
            )
        )
    }

    suspend fun addProduct(product: Product): Result<Unit> = runCatching {
        db.collection("products").document(product.id).set(
            ProductDto(
                farmerId = product.farmerId,
                name = product.name,
                region = product.region,
                method = product.method,
                nutritionalTag = product.nutritionalTag,
                recommendedFor = product.recommendedFor,
                chemicalRisk = product.chemicalRisk,
                stockKg = product.stockKg.toDouble(),
                price = product.price.toDouble(),
                organic = product.organic,
            )
        )
    }

    suspend fun addPatient(patient: Patient): Result<Unit> = runCatching {
        db.collection("patients").document(patient.id).set(
            PatientDto(
                name = patient.name,
                age = patient.age.toLong(),
                condition = patient.condition,
                doctorName = patient.doctorName,
                dietPlan = patient.dietPlan,
                allergies = patient.allergies,
                lastVisit = patient.lastVisit,
                notes = patient.notes,
                profile = patient.profile.name,
            )
        )
    }

    suspend fun getProducts(): List<Product> = try {
        val data = db.collection("products").get().documents.map { it.toProduct() }
        if (data.isNotEmpty()) cache.saveProducts(data)
        OfflineState.markOffline(false)
        data
    } catch (e: Exception) {
        val cached = cache.loadProducts()
        if (cached.isNotEmpty()) OfflineState.markOffline(true)
        cached
    }

    suspend fun getProductsByCondition(condition: String): List<Product> = try {
        db.collection("products")
            .where { "recommendedFor" equalTo condition }
            .get().documents.map { it.toProduct() }
    } catch (e: Exception) {
        emptyList()
    }

    suspend fun getPatients(): List<Patient> = try {
        val data = db.collection("patients").get().documents.map { it.toPatient() }
        if (data.isNotEmpty()) cache.savePatients(data)
        OfflineState.markOffline(false)
        data
    } catch (e: Exception) {
        val cached = cache.loadPatients()
        if (cached.isNotEmpty()) OfflineState.markOffline(true)
        cached
    }

    suspend fun getPatientById(id: String): Patient? = try {
        val doc = db.collection("patients").document(id).get()
        if (doc.exists) doc.toPatient() else null
    } catch (e: Exception) {
        null
    }

    suspend fun getUser(uid: String): User? = try {
        val doc = db.collection("users").document(uid).get()
        if (doc.exists) doc.toUser() else null
    } catch (e: Exception) {
        null
    }

    suspend fun createUser(user: User): Result<Unit> = runCatching {
        db.collection("users").document(user.uid).set(
            UserDocDto(
                firstName = user.firstName,
                lastName = user.lastName,
                email = user.email,
                phone = user.phone,
                role = user.role.name,
                verified = user.verified,
                doctorType = user.doctorType,
                licenseNumber = user.licenseNumber,
                region = user.region,
                farmName = user.farmName,
                dateOfBirth = user.dateOfBirth,
                healthCondition = user.healthCondition,
                profileType = user.profileType,
                sportInterest = user.sportInterest,
                assignedDoctorId = user.assignedDoctorId,
                createdAt = user.createdAt,
                language = user.language,
                emergencyContactName = user.emergencyContactName,
                emergencyContactPhone = user.emergencyContactPhone,
                notifyMedication = user.notifyMedication,
                notifyAppointments = user.notifyAppointments,
                notifyDiet = user.notifyDiet,
                termsAccepted = user.termsAccepted,
                gdprAccepted = user.gdprAccepted,
                clinicName = user.clinicName,
                availableDays = user.availableDays,
                certificationNumber = user.certificationNumber,
                weightGoal = user.weightGoal,
                performanceGoal = user.performanceGoal,
                weeklyCalorieTarget = user.weeklyCalorieTarget.toLong(),
                weight = user.weight,
                height = user.height,
                profilePhotoUrl = user.profilePhotoUrl,
                appointments = user.appointments,
            )
        )
    }

    suspend fun updateProfilePhotoUrl(uid: String, url: String): Result<Unit> = runCatching {
        db.collection("users").document(uid).update("profilePhotoUrl" to url)
    }

    suspend fun updateUserLanguage(uid: String, languageCode: String): Result<Unit> = runCatching {
        db.collection("users").document(uid).update("language" to languageCode)
    }

    suspend fun uploadProfilePhoto(uid: String, imageBytes: ByteArray): Result<String> = runCatching {
        val url = uploadProfilePhotoToStorage(uid, imageBytes)
        updateProfilePhotoUrl(uid, url)
        url
    }

    suspend fun getDoctors(): List<User> = try {
        db.collection("users")
            .where { "role" equalTo UserRole.DOCTOR.name }
            .get().documents.map { it.toUser() }
    } catch (e: Exception) {
        emptyList()
    }

    suspend fun requestAppointment(appointment: Appointment): Result<Unit> = runCatching {
        val ref = if (appointment.id.isBlank()) {
            db.collection("appointments").document
        } else {
            db.collection("appointments").document(appointment.id)
        }
        ref.set(
            AppointmentDto(
                patientId = appointment.patientId,
                patientName = appointment.patientName,
                doctorId = appointment.doctorId,
                doctorName = appointment.doctorName,
                requestedDate = appointment.requestedDate,
                requestedTime = appointment.requestedTime,
                status = appointment.status,
                note = appointment.note,
            )
        )
    }

    suspend fun getDoctorAppointments(doctorId: String): List<Appointment> = try {
        db.collection("appointments")
            .where { "doctorId" equalTo doctorId }
            .get().documents.map { it.toAppointment() }
    } catch (e: Exception) {
        emptyList()
    }

    suspend fun getPatientAppointments(patientId: String): List<Appointment> = try {
        db.collection("appointments")
            .where { "patientId" equalTo patientId }
            .get().documents.map { it.toAppointment() }
    } catch (e: Exception) {
        emptyList()
    }

    suspend fun updateAppointmentStatus(id: String, status: String): Result<Unit> = runCatching {
        db.collection("appointments").document(id).update("status" to status)
    }

    suspend fun prescribeDietPlan(plan: DietPlan): Result<Unit> = runCatching {
        val ref = if (plan.id.isBlank()) {
            db.collection("dietPlans").document
        } else {
            db.collection("dietPlans").document(plan.id)
        }
        ref.set(
            DietPlanDto(
                patientId = plan.patientId,
                doctorId = plan.doctorId,
                doctorName = plan.doctorName,
                planName = plan.planName,
                meals = plan.meals,
                restrictions = plan.restrictions,
                recommendations = plan.recommendations,
                createdAt = plan.createdAt,
                active = plan.active,
            )
        )
    }

    suspend fun getPatientDietPlan(patientId: String): DietPlan? = try {
        db.collection("dietPlans")
            .where { "patientId" equalTo patientId }
            .get().documents
            .map { it.toDietPlan() }
            .firstOrNull { it.active }
    } catch (e: Exception) {
        null
    }

    suspend fun logHealthMetric(metric: HealthMetric): Result<Unit> = runCatching {
        val ref = if (metric.id.isBlank()) {
            db.collection("healthMetrics").document
        } else {
            db.collection("healthMetrics").document(metric.id)
        }
        ref.set(
            HealthMetricDto(
                patientId = metric.patientId,
                date = metric.date,
                weight = metric.weight.toDouble(),
                bloodSugar = metric.bloodSugar.toDouble(),
                bloodPressureSystolic = metric.bloodPressureSystolic.toLong(),
                bloodPressureDiastolic = metric.bloodPressureDiastolic.toLong(),
                notes = metric.notes,
            )
        )
    }

    suspend fun getPatientMetrics(patientId: String): List<HealthMetric> = try {
        db.collection("healthMetrics")
            .where { "patientId" equalTo patientId }
            .get().documents.map { it.toHealthMetric() }
    } catch (e: Exception) {
        emptyList()
    }

    suspend fun placeOrder(order: Order): Result<Unit> = runCatching {
        val ref = if (order.id.isBlank()) {
            db.collection("orders").document
        } else {
            db.collection("orders").document(order.id)
        }
        ref.set(
            OrderDto(
                consumerId = order.consumerId,
                consumerName = order.consumerName,
                farmerId = order.farmerId,
                productId = order.productId,
                productName = order.productName,
                quantityKg = order.quantityKg.toDouble(),
                totalPrice = order.totalPrice.toDouble(),
                status = order.status,
                createdAt = order.createdAt,
            )
        )
    }

    suspend fun getFarmerOrders(farmerId: String): List<Order> = try {
        db.collection("orders")
            .where { "farmerId" equalTo farmerId }
            .get().documents.map { it.toOrder() }
    } catch (e: Exception) {
        emptyList()
    }

    suspend fun getConsumerOrders(consumerId: String): List<Order> = try {
        db.collection("orders")
            .where { "consumerId" equalTo consumerId }
            .get().documents.map { it.toOrder() }
    } catch (e: Exception) {
        emptyList()
    }

    suspend fun updateOrderStatus(id: String, status: String): Result<Unit> = runCatching {
        db.collection("orders").document(id).update("status" to status)
    }

    suspend fun addMedication(medication: Medication): Result<Unit> = runCatching {
        val ref = if (medication.id.isBlank()) {
            db.collection("medications").document
        } else {
            db.collection("medications").document(medication.id)
        }
        ref.set(
            MedicationDto(
                patientId = medication.patientId,
                name = medication.name,
                dosage = medication.dosage,
                frequency = medication.frequency,
                times = medication.times,
                startDate = medication.startDate,
                active = medication.active,
                takenToday = medication.takenToday,
            )
        )
    }

    suspend fun getPatientMedications(patientId: String): List<Medication> = try {
        db.collection("medications")
            .where { "patientId" equalTo patientId }
            .get().documents.map { it.toMedication() }
    } catch (e: Exception) {
        emptyList()
    }

    suspend fun setMedicationTaken(id: String, taken: Boolean): Result<Unit> = runCatching {
        db.collection("medications").document(id).update("takenToday" to taken)
    }

    suspend fun saveDeviceToken(uid: String, token: String) {
        runCatching { db.collection("users").document(uid).update("deviceToken" to token) }
    }

    suspend fun sendNotificationToUser(userId: String, title: String, body: String) {
        runCatching {
            db.collection("pendingNotifications").document.set(
                NotificationRequestDto(userId = userId, title = title, body = body),
            )
        }
    }
}

@Serializable
private data class NotificationRequestDto(
    val userId: String = "",
    val title: String = "",
    val body: String = "",
)

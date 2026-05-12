package com.example.healthkey.data

import com.example.healthkey.data.model.Farmer
import com.example.healthkey.data.model.NutriProfile
import com.example.healthkey.data.model.Patient
import com.example.healthkey.data.model.Product
import com.example.healthkey.data.model.User
import com.example.healthkey.data.model.UserRole
import com.example.healthkey.data.repository.FirebaseAuthRepository
import com.example.healthkey.data.repository.FirestoreRepository

suspend fun seedDatabase() {
    val auth = FirebaseAuthRepository()
    val db = FirestoreRepository()

    seedUsers(auth)
    seedFarmers(db)
    seedProducts(db)
    seedPatients(db)
}

private suspend fun seedUsers(auth: FirebaseAuthRepository) {
    data class UserSeed(val name: String, val email: String, val password: String, val role: UserRole)

    val users = listOf(
        // Doctors
        UserSeed("Dr. Elena Rodriguez", "rodriguez.health@metromedical.org", "HeartRate101", UserRole.DOCTOR),
        UserSeed("Julian Vane",         "j.vane.surgery@cityhealth.com",     "MedSpec26",   UserRole.DOCTOR),
        UserSeed("Sarah Al-Fayed",      "dr.alfayed@pediatric-care.net",     "BlueRx7",     UserRole.DOCTOR),
        // Farmers
        UserSeed("Thomas Miller",  "tmiller@prairie-harvest.com",         "WheatField5",  UserRole.FARMER),
        UserSeed("Clara Bennett",  "clara.bennett.farms@agriconnect.net", "SunnySoil22",  UserRole.FARMER),
        UserSeed("Samuel Oakes",   "soakes@redbarn-organic.com",          "GreenCrop26",  UserRole.FARMER),
        // Consumers
        UserSeed("Leo Garcia",    "leo.garcia88@gmail.com",        "SpaceJump9", UserRole.CONSUMER),
        UserSeed("Naomi Sato",    "nsato.dev@outlook.com",         "TechNova1",  UserRole.CONSUMER),
        UserSeed("Marcus Thorne", "marcus.t.designs@icloud.com",   "UrbanView8", UserRole.CONSUMER),
    )

    for (u in users) {
        val parts = u.name.split(' ').filter { it.isNotBlank() }
        val firstName = if (parts.size > 1) parts.dropLast(1).joinToString(" ") else parts.firstOrNull().orEmpty()
        val lastName = if (parts.size > 1) parts.last() else ""
        auth.register(
            User(firstName = firstName, lastName = lastName, email = u.email, role = u.role),
            u.password,
        )
    }
}

private suspend fun seedFarmers(db: FirestoreRepository) {
    val farmers = listOf(
        Farmer(
            id = "farmer_1", name = "Ahmed Ben Ali", region = "Sfax",
            crop = "Olive Oil", method = "Traditional", yieldTons = 8.5f,
            chemicalRisk = "Low", certifiedOrganic = true, stockKg = 500f, pricePerKg = 8.50f,
        ),
        Farmer(
            id = "farmer_2", name = "Khalil Trabelsi", region = "Nabeul",
            crop = "Tomatoes", method = "Drip Irrigation", yieldTons = 12.0f,
            chemicalRisk = "Low", certifiedOrganic = false, stockKg = 800f, pricePerKg = 1.20f,
        ),
        Farmer(
            id = "farmer_3", name = "Mariem Bouazizi", region = "Kairouan",
            crop = "Dates", method = "Organic", yieldTons = 5.5f,
            chemicalRisk = "None", certifiedOrganic = true, stockKg = 300f, pricePerKg = 4.50f,
        ),
        Farmer(
            id = "farmer_4", name = "Youssef Chaouachi", region = "Bizerte",
            crop = "Wheat", method = "Conventional", yieldTons = 15.0f,
            chemicalRisk = "Medium", certifiedOrganic = false, stockKg = 1200f, pricePerKg = 0.80f,
        ),
        Farmer(
            id = "farmer_5", name = "Fatma Riahi", region = "Tunis",
            crop = "Peppers", method = "Greenhouse", yieldTons = 7.2f,
            chemicalRisk = "Low", certifiedOrganic = false, stockKg = 400f, pricePerKg = 2.30f,
        ),
        Farmer(
            id = "farmer_6", name = "Omar Saidi", region = "Gafsa",
            crop = "Almonds", method = "Mixed", yieldTons = 3.8f,
            chemicalRisk = "None", certifiedOrganic = true, stockKg = 150f, pricePerKg = 12.00f,
        ),
    )
    for (f in farmers) db.addFarmer(f)
}

private suspend fun seedProducts(db: FirestoreRepository) {
    val products = listOf(
        Product(
            id = "product_1", farmerId = "farmer_1",
            name = "Extra Virgin Olive Oil", region = "Sfax", method = "Cold-Press",
            nutritionalTag = "High Omega-3, Antioxidants", recommendedFor = "Heart Disease",
            chemicalRisk = "Low", stockKg = 200f, price = 9.50f, organic = true,
        ),
        Product(
            id = "product_2", farmerId = "farmer_2",
            name = "Fresh Tomatoes", region = "Nabeul", method = "Drip Irrigation",
            nutritionalTag = "Lycopene, Vitamin C", recommendedFor = "General Health",
            chemicalRisk = "Low", stockKg = 600f, price = 1.50f, organic = false,
        ),
        Product(
            id = "product_3", farmerId = "farmer_3",
            name = "Medjool Dates", region = "Kairouan", method = "Organic",
            nutritionalTag = "High Fiber, Iron", recommendedFor = "Anemia",
            chemicalRisk = "None", stockKg = 250f, price = 5.00f, organic = true,
        ),
        Product(
            id = "product_4", farmerId = "farmer_4",
            name = "Durum Wheat Flour", region = "Bizerte", method = "Stone-Ground",
            nutritionalTag = "Complex Carbs", recommendedFor = "Diabetes",
            chemicalRisk = "Medium", stockKg = 900f, price = 1.00f, organic = false,
        ),
        Product(
            id = "product_5", farmerId = "farmer_5",
            name = "Red Peppers", region = "Tunis", method = "Greenhouse",
            nutritionalTag = "Capsaicin, Vitamin C", recommendedFor = "Obesity",
            chemicalRisk = "Low", stockKg = 300f, price = 2.50f, organic = false,
        ),
        Product(
            id = "product_6", farmerId = "farmer_6",
            name = "Raw Almonds", region = "Gafsa", method = "Sun-Dried",
            nutritionalTag = "Protein, Magnesium", recommendedFor = "Hypertension",
            chemicalRisk = "None", stockKg = 100f, price = 13.00f, organic = true,
        ),
    )
    for (p in products) db.addProduct(p)
}

private suspend fun seedPatients(db: FirestoreRepository) {
    val patients = listOf(
        Patient(
            id = "patient_1", name = "Sami Khelifi", age = 52,
            condition = "Diabetes", doctorName = "Dr. Elena Rodriguez",
            dietPlan = "Low-glycemic, high fiber diet",
            allergies = "Penicillin", lastVisit = "2026-04-10",
            notes = "HbA1c at 7.2%, under control", profile = NutriProfile.DIABETIC,
        ),
        Patient(
            id = "patient_2", name = "Leila Mansour", age = 61,
            condition = "Hypertension", doctorName = "Julian Vane",
            dietPlan = "DASH diet, reduced sodium",
            allergies = "Sulfa drugs", lastVisit = "2026-04-15",
            notes = "BP 145/90, adjusting medication", profile = NutriProfile.GENERAL,
        ),
        Patient(
            id = "patient_3", name = "Ines Hamdi", age = 28,
            condition = "Anemia", doctorName = "Sarah Al-Fayed",
            dietPlan = "Iron-rich foods, vitamin C pairing",
            allergies = "None", lastVisit = "2026-04-18",
            notes = "Hemoglobin 9.8 g/dL, iron supplements prescribed", profile = NutriProfile.GENERAL,
        ),
        Patient(
            id = "patient_4", name = "Karim Gharbi", age = 44,
            condition = "Obesity", doctorName = "Julian Vane",
            dietPlan = "Caloric deficit, Mediterranean diet",
            allergies = "Shellfish", lastVisit = "2026-04-12",
            notes = "BMI 34.2, target 29 in 6 months", profile = NutriProfile.GENERAL,
        ),
        Patient(
            id = "patient_5", name = "Mouna Triki", age = 67,
            condition = "Heart Disease", doctorName = "Dr. Elena Rodriguez",
            dietPlan = "Cardiac diet, omega-3 rich",
            allergies = "Aspirin (high dose)", lastVisit = "2026-04-20",
            notes = "Post-stent procedure, vitals stable", profile = NutriProfile.ELDERLY,
        ),
        Patient(
            id = "patient_6", name = "Rami Bouzid", age = 35,
            condition = "General Health", doctorName = "Sarah Al-Fayed",
            dietPlan = "Balanced Mediterranean diet",
            allergies = "None", lastVisit = "2026-04-22",
            notes = "Routine check-up, all vitals normal", profile = NutriProfile.GENERAL,
        ),
    )
    for (p in patients) db.addPatient(p)
}

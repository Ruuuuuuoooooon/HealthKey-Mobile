package com.example.healthkey.data.model

object FakeData {
    val products: List<Product> = listOf(
        Product(
            id = "p1", farmerId = "f1", name = "Olive Oil — Extra Virgin",
            region = "Sfax", method = "Cold-pressed",
            nutritionalTag = "Heart-friendly", recommendedFor = "Heart Disease",
            chemicalRisk = "None", stockKg = 320f, price = 28.0f, organic = true,
        ),
        Product(
            id = "p2", farmerId = "f2", name = "Whole-Wheat Couscous",
            region = "Nabeul", method = "Stone-milled",
            nutritionalTag = "Low GI", recommendedFor = "Diabetes",
            chemicalRisk = "None", stockKg = 180f, price = 6.5f, organic = true,
        ),
        Product(
            id = "p3", farmerId = "f3", name = "Lentils",
            region = "Béja", method = "Sun-dried",
            nutritionalTag = "Iron-rich", recommendedFor = "Anemia",
            chemicalRisk = "Low", stockKg = 450f, price = 4.2f, organic = true,
        ),
        Product(
            id = "p4", farmerId = "f4", name = "Fresh Sardines",
            region = "Kelibia", method = "Day-caught",
            nutritionalTag = "Omega-3", recommendedFor = "Heart Disease",
            chemicalRisk = "None", stockKg = 90f, price = 9.5f, organic = false,
        ),
        Product(
            id = "p5", farmerId = "f5", name = "Bsissa Mix",
            region = "Mahdia", method = "Traditional blend",
            nutritionalTag = "Energy", recommendedFor = "Athletic Performance",
            chemicalRisk = "None", stockKg = 60f, price = 12.0f, organic = true,
        ),
        Product(
            id = "p6", farmerId = "f6", name = "Fresh Spinach",
            region = "Bizerte", method = "Hand-picked",
            nutritionalTag = "Potassium-rich", recommendedFor = "Hypertension",
            chemicalRisk = "Low", stockKg = 110f, price = 3.8f, organic = true,
        ),
        Product(
            id = "p7", farmerId = "f7", name = "Medjool Dates",
            region = "Tozeur", method = "Sun-cured",
            nutritionalTag = "Natural energy", recommendedFor = "Athletic Performance",
            chemicalRisk = "None", stockKg = 75f, price = 18.0f, organic = true,
        ),
        Product(
            id = "p8", farmerId = "f8", name = "Greek Yogurt",
            region = "Cap Bon", method = "Slow-fermented",
            nutritionalTag = "Lean protein", recommendedFor = "Obesity",
            chemicalRisk = "None", stockKg = 220f, price = 5.5f, organic = false,
        ),
    )

    val patients: List<Patient> = listOf(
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
}

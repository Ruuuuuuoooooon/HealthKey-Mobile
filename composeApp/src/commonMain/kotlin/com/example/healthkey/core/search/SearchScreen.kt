package com.example.healthkey.core.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.example.healthkey.data.model.FakeData
import com.example.healthkey.data.model.Farmer
import com.example.healthkey.data.model.Product
import com.example.healthkey.data.model.User
import com.example.healthkey.data.repository.FirestoreRepository

private val Accent = Color(0xFF1B4332)
private val DoctorBlue = Color(0xFF1565C0)
private val Bg = Color(0xFFF6F8FB)

class SearchScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val firestore = remember { FirestoreRepository() }

        var query by remember { mutableStateOf("") }
        var selectedTab by remember { mutableStateOf(0) }
        val tabs = listOf("Doctors", "Farmers", "Products")

        var doctors by remember { mutableStateOf<List<User>>(emptyList()) }
        var farmers by remember { mutableStateOf<List<Farmer>>(emptyList()) }
        var products by remember { mutableStateOf<List<Product>>(emptyList()) }

        LaunchedEffect(Unit) {
            doctors = firestore.getDoctors()
            farmers = firestore.getFarmers()
            products = firestore.getProducts().ifEmpty { FakeData.products }
        }

        val q = query.trim().lowercase()
        val filteredDoctors = if (q.isBlank()) doctors else doctors.filter {
            "${it.firstName} ${it.lastName} ${it.doctorType} ${it.clinicName}".lowercase().contains(q)
        }
        val filteredFarmers = if (q.isBlank()) farmers else farmers.filter {
            "${it.name} ${it.region} ${it.crop}".lowercase().contains(q)
        }
        val filteredProducts = if (q.isBlank()) products else products.filter {
            "${it.name} ${it.region} ${it.nutritionalTag} ${it.recommendedFor}".lowercase().contains(q)
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Search", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                )
            },
            containerColor = Color.White,
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search…") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Accent,
                        focusedLabelColor = Accent,
                    ),
                )

                TabRow(selectedTabIndex = selectedTab, containerColor = Color.White) {
                    tabs.forEachIndexed { i, label ->
                        Tab(
                            selected = selectedTab == i,
                            onClick = { selectedTab = i },
                            text = { Text(label, fontWeight = FontWeight.Bold) },
                            selectedContentColor = Accent,
                            unselectedContentColor = Color.Gray,
                        )
                    }
                }

                when (selectedTab) {
                    0 -> ResultList(filteredDoctors.isEmpty()) {
                        items(filteredDoctors) { DoctorRow(it) }
                    }
                    1 -> ResultList(filteredFarmers.isEmpty()) {
                        items(filteredFarmers) { FarmerRow(it) }
                    }
                    else -> ResultList(filteredProducts.isEmpty()) {
                        items(filteredProducts) { ProductRow(it) }
                    }
                }
            }
        }
    }

    @Composable
    private fun ResultList(isEmpty: Boolean, content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) {
        if (isEmpty) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No results", color = Color.Gray)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                content = content,
            )
        }
    }

    @Composable
    private fun DoctorRow(doc: User) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Bg)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text("Dr. ${doc.firstName} ${doc.lastName}".trim(), fontWeight = FontWeight.Bold)
            val sub = listOf(doc.doctorType, doc.clinicName).filter { it.isNotBlank() }.joinToString(" · ")
            if (sub.isNotBlank()) Text(sub, fontSize = 12.sp, color = Color.Gray)
            if (doc.availableDays.isNotEmpty()) {
                Text("Available: ${doc.availableDays.joinToString(", ")}", fontSize = 11.sp, color = DoctorBlue)
            }
        }
    }

    @Composable
    private fun FarmerRow(farmer: Farmer) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Bg)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(farmer.name, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (farmer.certifiedOrganic) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Accent.copy(alpha = 0.12f))
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) { Text("Organic", fontSize = 10.sp, color = Accent, fontWeight = FontWeight.Bold) }
                }
            }
            Text("${farmer.region} · ${farmer.crop}", fontSize = 12.sp, color = Color.Gray)
        }
    }

    @Composable
    private fun ProductRow(product: Product) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Bg)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Text(product.name, fontWeight = FontWeight.Bold)
            Text("${product.region} · ${product.price} TND/kg", fontSize = 12.sp, color = Color.Gray)
            if (product.nutritionalTag.isNotBlank()) {
                Text(product.nutritionalTag, fontSize = 11.sp, color = Accent)
            }
        }
    }
}

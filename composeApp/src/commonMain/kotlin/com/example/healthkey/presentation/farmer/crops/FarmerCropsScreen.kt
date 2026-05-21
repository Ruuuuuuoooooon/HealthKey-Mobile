package com.example.healthkey.presentation.farmer.crops

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow

private val DarkGreen = Color(0xFF1B4332)
private val OrganicGreen = Color(0xFF4CAF50)

private data class FarmerEntry(
    val name: String,
    val region: String,
    val crop: String,
    val method: String,
    val stockKg: Float,
    val pricePerKg: Float,
    val organic: Boolean,
)

private val seedFarmers = listOf(
    FarmerEntry("Ahmed Ben Ali",     "Sfax",     "Olive Oil",  "Traditional",    500f,  8.50f, true),
    FarmerEntry("Khalil Trabelsi",   "Nabeul",   "Tomatoes",   "Drip Irrigation",800f,  1.20f, false),
    FarmerEntry("Mariem Bouazizi",   "Kairouan", "Dates",      "Organic",        300f,  4.50f, true),
    FarmerEntry("Youssef Chaouachi", "Bizerte",  "Wheat",      "Conventional",  1200f,  0.80f, false),
    FarmerEntry("Fatma Riahi",       "Tunis",    "Peppers",    "Greenhouse",     400f,  2.30f, false),
    FarmerEntry("Omar Saidi",        "Gafsa",    "Almonds",    "Mixed",          150f, 12.00f, true),
    FarmerEntry("Nadia Jebali",      "Monastir", "Artichokes", "Organic",        220f,  3.10f, true),
    FarmerEntry("Bilel Hammami",     "Sousse",   "Lettuce",    "Hydroponic",     180f,  1.60f, false),
)

private val cropMethods = listOf("Organic", "Natural", "Chemical", "Mixed")

class FarmerCropsScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val farmers = remember { mutableStateListOf(*seedFarmers.toTypedArray()) }
        var showDialog by remember { mutableStateOf(false) }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Market Demand", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = DarkGreen,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                    ),
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showDialog = true },
                    containerColor = DarkGreen,
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add crop", tint = Color.White)
                }
            },
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(top = 8.dp, bottom = 8.dp),
            ) {
                items(farmers) { farmer ->
                    FarmerCropCard(farmer)
                }
            }
        }

        if (showDialog) {
            AddCropDialog(
                onDismiss = { showDialog = false },
                onAdd = { entry ->
                    farmers.add(entry)
                    showDialog = false
                },
            )
        }
    }
}

@Composable
private fun AddCropDialog(onDismiss: () -> Unit, onAdd: (FarmerEntry) -> Unit) {
    var cropName by remember { mutableStateOf("") }
    var region by remember { mutableStateOf("") }
    var stock by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var method by remember { mutableStateOf(cropMethods[0]) }
    var methodExpanded by remember { mutableStateOf(false) }
    var organic by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Crop", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = cropName,
                    onValueChange = { cropName = it },
                    label = { Text("Crop name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = region,
                    onValueChange = { region = it },
                    label = { Text("Region") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = stock,
                    onValueChange = { stock = it.filter { c -> c.isDigit() } },
                    label = { Text("Stock (kg)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Price (TND/kg)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                )
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = method,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Method") },
                        trailingIcon = {
                            Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Box(modifier = Modifier.matchParentSize().clickable { methodExpanded = true })
                    DropdownMenu(
                        expanded = methodExpanded,
                        onDismissRequest = { methodExpanded = false },
                    ) {
                        cropMethods.forEach { m ->
                            DropdownMenuItem(
                                text = { Text(m) },
                                onClick = { method = m; methodExpanded = false },
                            )
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { organic = !organic },
                ) {
                    Checkbox(checked = organic, onCheckedChange = { organic = it })
                    Text("Certified Organic", fontSize = 14.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (cropName.isNotBlank() && region.isNotBlank()) {
                        onAdd(
                            FarmerEntry(
                                name = "My Farm",
                                region = region.trim(),
                                crop = cropName.trim(),
                                method = method,
                                stockKg = stock.toFloatOrNull() ?: 0f,
                                pricePerKg = price.toFloatOrNull() ?: 0f,
                                organic = organic,
                            )
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DarkGreen),
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}

@Composable
private fun FarmerCropCard(farmer: FarmerEntry) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = farmer.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                if (farmer.organic) {
                    Surface(
                        color = OrganicGreen.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(8.dp),
                    ) {
                        Text(
                            text = "Organic",
                            color = OrganicGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 4.dp, bottom = 4.dp),
                        )
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                InfoChip(farmer.region)
                InfoChip(farmer.crop)
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                LabelValue("Method", farmer.method)
                LabelValue("Stock", "${farmer.stockKg.toInt()} kg")
                LabelValue("Price", "${farmer.pricePerKg} TND/kg")
            }
        }
    }
}

@Composable
private fun InfoChip(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(6.dp),
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            color = DarkGreen,
            modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 3.dp, bottom = 3.dp),
        )
    }
}

@Composable
private fun LabelValue(label: String, value: String) {
    Column {
        Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurface)
    }
}

package com.example.healthkey.presentation.consumer.products

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.example.healthkey.data.model.FakeData
import com.example.healthkey.data.model.Order
import com.example.healthkey.data.model.Product
import com.example.healthkey.data.repository.FirebaseAuthRepository
import com.example.healthkey.data.repository.FirestoreRepository
import kotlinx.coroutines.launch

private val ConsumerGreen = Color(0xFF1B4332)
private val OrganicBg = Color(0xFFE8F5E9)
private val OrganicText = Color(0xFF2E7D32)
private val ChipBg = Color(0xFFF1F3F5)
private val ScreenBg = Color(0xFFF8F9FA)

private val conditions = listOf(
    "All",
    "Diabetes",
    "Hypertension",
    "Anemia",
    "Obesity",
    "Heart Disease",
    "General Health",
    "Athletic Performance",
)

class ConsumerProductsScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()
        val firestore = remember { FirestoreRepository() }
        val auth = remember { FirebaseAuthRepository() }
        var selectedCondition by remember { mutableStateOf("All") }
        var conditionMenuOpen by remember { mutableStateOf(false) }
        var organicOnly by remember { mutableStateOf(false) }
        var orderingProduct by remember { mutableStateOf<Product?>(null) }
        var orderMessage by remember { mutableStateOf<String?>(null) }

        val filtered = FakeData.products.filter { product ->
            (selectedCondition == "All" || product.recommendedFor == selectedCondition) &&
                (!organicOnly || product.organic)
        }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Find Products", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = ConsumerGreen,
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                )
            },
            containerColor = MaterialTheme.colorScheme.background,
        ) { paddingValues ->
            Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
                FilterRow(
                    condition = selectedCondition,
                    menuOpen = conditionMenuOpen,
                    onMenuOpenChange = { conditionMenuOpen = it },
                    onConditionSelect = {
                        selectedCondition = it
                        conditionMenuOpen = false
                    },
                    organicOnly = organicOnly,
                    onOrganicChange = { organicOnly = it },
                )

                if (filtered.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "No products found",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp,
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 8.dp),
                    ) {
                        items(filtered) { product ->
                            ProductCard(product, onOrder = { orderingProduct = product })
                        }
                    }
                }
            }
        }

        orderingProduct?.let { product ->
            OrderDialog(
                product = product,
                onDismiss = { orderingProduct = null },
                onConfirm = { qty ->
                    val u = auth.currentUser()
                    scope.launch {
                        val order = Order(
                            consumerId = u?.uid.orEmpty(),
                            consumerName = listOf(u?.firstName.orEmpty(), u?.lastName.orEmpty())
                                .filter { it.isNotBlank() }.joinToString(" "),
                            farmerId = product.farmerId,
                            productId = product.id,
                            productName = product.name,
                            quantityKg = qty,
                            totalPrice = qty * product.price,
                            createdAt = "today",
                        )
                        runCatching {
                            firestore.placeOrder(order)
                            firestore.sendNotificationToUser(
                                product.farmerId,
                                "New order",
                                "${order.consumerName} ordered ${qty}kg of ${product.name}",
                            )
                        }.onSuccess { orderMessage = "Order placed" }
                            .onFailure { orderMessage = it.message ?: "Failed" }
                        orderingProduct = null
                    }
                },
            )
        }

        orderMessage?.let { msg ->
            LaunchedEffect(msg) {
                kotlinx.coroutines.delay(2500)
                orderMessage = null
            }
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                Surface(
                    color = ConsumerGreen,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.padding(24.dp),
                ) {
                    Text(msg, color = Color.White, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
                }
            }
        }
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun OrderDialog(product: Product, onDismiss: () -> Unit, onConfirm: (Float) -> Unit) {
        var qty by remember { mutableStateOf(1f) }
        val total = qty * product.price
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Order ${product.name}", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Quantity: ${qty.toInt()} kg", fontWeight = FontWeight.Bold)
                    Slider(
                        value = qty,
                        onValueChange = { qty = it },
                        valueRange = 1f..100f,
                        steps = 98,
                        colors = SliderDefaults.colors(
                            thumbColor = ConsumerGreen,
                            activeTrackColor = ConsumerGreen,
                        ),
                    )
                    Text("Unit price: ${product.price} TND/kg", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "Total: ${(total * 100).toInt() / 100.0} TND",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = ConsumerGreen,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { onConfirm(qty) }) {
                    Text("Confirm", color = ConsumerGreen)
                }
            },
            dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        )
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    private fun FilterRow(
        condition: String,
        menuOpen: Boolean,
        onMenuOpenChange: (Boolean) -> Unit,
        onConditionSelect: (String) -> Unit,
        organicOnly: Boolean,
        onOrganicChange: (Boolean) -> Unit,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ExposedDropdownMenuBox(
                expanded = menuOpen,
                onExpandedChange = { onMenuOpenChange(!menuOpen) },
            ) {
                OutlinedTextField(
                    value = condition,
                    onValueChange = { },
                    readOnly = true,
                    label = { Text("Condition") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuOpen)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    shape = RoundedCornerShape(12.dp),
                )
                ExposedDropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { onMenuOpenChange(false) },
                ) {
                    conditions.forEach { c ->
                        DropdownMenuItem(
                            text = { Text(c) },
                            onClick = { onConditionSelect(c) },
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Organic only",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Switch(
                    checked = organicOnly,
                    onCheckedChange = onOrganicChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = ConsumerGreen,
                    ),
                )
            }
        }
    }

    @OptIn(ExperimentalLayoutApi::class)
    @Composable
    private fun ProductCard(product: Product, onOrder: () -> Unit) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color(0xFFEEEEEE)),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        product.name,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "${product.price} TND/kg",
                        color = ConsumerGreen,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }

                Spacer(Modifier.height(12.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    InfoChip(text = product.region, bg = MaterialTheme.colorScheme.surfaceVariant, fg = MaterialTheme.colorScheme.onSurfaceVariant)
                    InfoChip(text = product.method, bg = MaterialTheme.colorScheme.surfaceVariant, fg = MaterialTheme.colorScheme.onSurfaceVariant)
                    InfoChip(text = product.nutritionalTag, bg = OrganicBg, fg = OrganicText)
                    if (product.organic) {
                        InfoChip(text = "Organic", bg = OrganicBg, fg = OrganicText)
                    }
                }

                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onOrder,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ConsumerGreen),
                ) {
                    Text("Order", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    @Composable
    private fun InfoChip(text: String, bg: Color, fg: Color) {
        Surface(color = bg, shape = RoundedCornerShape(8.dp)) {
            Text(
                text = text,
                color = fg,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

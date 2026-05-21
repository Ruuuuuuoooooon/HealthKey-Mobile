package com.example.healthkey.presentation.farmer.orders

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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cafe.adriel.voyager.core.screen.Screen
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.currentOrThrow
import com.example.healthkey.data.model.Order
import com.example.healthkey.data.repository.FirebaseAuthRepository
import com.example.healthkey.data.repository.FirestoreRepository
import kotlinx.coroutines.launch

private val FarmerGreen = Color(0xFF1B4332)
private val AcceptGreen = Color(0xFF2E7D32)
private val DeclineRed = Color(0xFFD32F2F)
private val Bg = Color(0xFFF6F8FB)

class FarmerOrdersScreen : Screen {
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun Content() {
        val navigator = LocalNavigator.currentOrThrow
        val scope = rememberCoroutineScope()
        val firestore = remember { FirestoreRepository() }
        val auth = remember { FirebaseAuthRepository() }
        val farmerId = auth.currentUser()?.uid.orEmpty()

        var orders by remember { mutableStateOf<List<Order>>(emptyList()) }
        var selectedTab by remember { mutableStateOf(0) }
        val tabs = listOf("Pending", "Confirmed", "All")

        suspend fun refresh() {
            if (farmerId.isNotBlank()) orders = firestore.getFarmerOrders(farmerId)
        }

        LaunchedEffect(farmerId) { refresh() }

        val visible = when (selectedTab) {
            0 -> orders.filter { it.status == "PENDING" }
            1 -> orders.filter { it.status == "CONFIRMED" }
            else -> orders
        }

        val monthRevenue = orders.filter { it.status == "CONFIRMED" }.sumOf { it.totalPrice.toDouble() }

        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Orders", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = { navigator.pop() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                )
            },
            containerColor = MaterialTheme.colorScheme.surface,
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(FarmerGreen)
                        .padding(16.dp),
                ) {
                    Text("This month's revenue", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp)
                    Text("${monthRevenue.toInt()} TND", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold)
                }

                TabRow(selectedTabIndex = selectedTab, containerColor = MaterialTheme.colorScheme.surface) {
                    tabs.forEachIndexed { i, label ->
                        Tab(
                            selected = selectedTab == i,
                            onClick = { selectedTab = i },
                            text = { Text(label, fontWeight = FontWeight.Bold) },
                            selectedContentColor = FarmerGreen,
                            unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (visible.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No orders", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(visible) { order ->
                            OrderCard(
                                order = order,
                                onAccept = {
                                    scope.launch {
                                        firestore.updateOrderStatus(order.id, "CONFIRMED")
                                        firestore.sendNotificationToUser(
                                            order.consumerId,
                                            "Order confirmed",
                                            "${order.productName} confirmed by farmer",
                                        )
                                        refresh()
                                    }
                                },
                                onDecline = {
                                    scope.launch {
                                        firestore.updateOrderStatus(order.id, "DECLINED")
                                        firestore.sendNotificationToUser(
                                            order.consumerId,
                                            "Order declined",
                                            "${order.productName} declined by farmer",
                                        )
                                        refresh()
                                    }
                                },
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun OrderCard(order: Order, onAccept: () -> Unit, onDecline: () -> Unit) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(order.consumerName.ifBlank { "Customer" }, fontWeight = FontWeight.Bold)
            Text(
                "${order.productName} · ${order.quantityKg} kg · ${order.totalPrice} TND",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (order.createdAt.isNotBlank()) {
                Text(order.createdAt, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text(
                "Status: ${order.status}",
                fontSize = 12.sp,
                color = when (order.status) {
                    "CONFIRMED" -> AcceptGreen
                    "DECLINED" -> DeclineRed
                    else -> FarmerGreen
                },
                fontWeight = FontWeight.Bold,
            )
            if (order.status == "PENDING") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                    Button(
                        onClick = onAccept,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = AcceptGreen),
                        shape = RoundedCornerShape(8.dp),
                    ) { Text("Accept", color = Color.White) }
                    OutlinedButton(
                        onClick = onDecline,
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = DeclineRed),
                        shape = RoundedCornerShape(8.dp),
                    ) { Text("Decline") }
                }
            }
        }
    }
}

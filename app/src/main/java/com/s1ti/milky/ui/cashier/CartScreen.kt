package com.s1ti.milky.ui.cashier

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    viewModel: CashierViewModel,
    onBackClick: () -> Unit,
    onPaymentClick: () -> Unit,
    onHistoryClick: () -> Unit
) {
    val cartItems by viewModel.cartItems.collectAsState()
    val subtotal by viewModel.subtotal.collectAsState(0.0)
    val total by viewModel.grandTotal.collectAsState(0.0)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Keranjang", color = Color.White, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2EA35E))
            )
        },
        bottomBar = {
            Column {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF2EA35E))
                        .height(56.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        val formattedTotal = String.format(Locale.getDefault(), "%,.0f", total)
                        Text(
                            text = "Rp $formattedTotal",
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = onPaymentClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E8E4D)),
                        shape = RoundedCornerShape(0.dp),
                        modifier = Modifier.fillMaxHeight().width(120.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Pembayaran", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                
                NavigationBar(containerColor = Color.White, modifier = Modifier.height(60.dp)) {
                    NavigationBarItem(
                        selected = false,
                        onClick = onBackClick,
                        icon = { Icon(Icons.Default.Star, contentDescription = null) }
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onHistoryClick,
                        icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) }
                    )
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
                        items(cartItems) { item ->
                            val itemPrice = String.format(Locale.getDefault(), "%,.0f", item.product.price * item.quantity)
                            CartItemRow(
                                name = item.product.name,
                                qty = "x${item.quantity}",
                                price = "Rp $itemPrice"
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color.LightGray, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(16.dp))

                    val formattedSubtotal = String.format(Locale.getDefault(), "%,.0f", subtotal)
                    CartSummaryRow(
                        label = "Sub-Total",
                        value = "Rp $formattedSubtotal"
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = Color.LightGray, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Total", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        val formattedGrandTotal = String.format(Locale.getDefault(), "%,.0f", total)
                        Text(
                            "Rp $formattedGrandTotal",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CartItemRow(name: String, qty: String, price: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Text(text = name, modifier = Modifier.weight(1f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Text(text = qty, modifier = Modifier.width(40.dp), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Text(text = price, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun CartSummaryRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}

package com.s1ti.milky.ui.cashier

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.s1ti.milky.R
import com.s1ti.milky.data.local.ProductEntity

@Composable
fun CashierScreen(viewModel: CashierViewModel, onCheckoutClick: () -> Unit) {
    val items by viewModel.products.collectAsState()
    val cart by viewModel.cartItems.collectAsState()
    val total by viewModel.grandTotal.collectAsState(0.0)

    Row(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // Left Grid Panel
        LazyVerticalGrid(columns = GridCells.Fixed(3), modifier = Modifier.weight(0.6f)) {
            items(items) { product ->
                Card(modifier = Modifier.padding(8.dp).clickable { viewModel.addToCart(product) }) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(product.name, fontWeight = FontWeight.Bold)
                        Text("Rp ${product.price}")
                    }
                }
            }
        }
        // Right Bill Panel
        Column(modifier = Modifier.weight(0.4f).border(1.dp, Color.Gray).padding(16.dp)) {
            Text("Receipt", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(cart) { Text("${it.product.name} x${it.quantity} = Rp ${it.product.price * it.quantity}") }
            }
            Divider()
            Text("Total: Rp $total", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Button(onClick = onCheckoutClick, modifier = Modifier.fillMaxWidth(), enabled = cart.isNotEmpty()) {
                Text("Pay with QRIS")
            }
        }
    }
}

@Composable
fun QrisDialog(amount: Double, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Scan Static QRIS", fontWeight = FontWeight.Bold) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("Total Charge: Rp $amount", fontSize = 20.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Image(painter = painterResource(id = R.drawable.static_qris), contentDescription = "QRIS Code", modifier = Modifier.size(200.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Check transaction history before confirming.", fontSize = 12.sp, textAlign = TextAlign.Center)
            }
        },
        confirmButton = { Button(onClick = onConfirm) { Text("Paid Successfully") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
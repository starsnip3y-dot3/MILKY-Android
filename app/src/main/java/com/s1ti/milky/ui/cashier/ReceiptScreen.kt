package com.s1ti.milky.ui.cashier

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptScreen(
    viewModel: CashierViewModel,
    onClose: () -> Unit
) {
    // get the data
    val transaction by viewModel.selectedTransaction.collectAsState()
    val products by viewModel.products.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = null)
                    }
                },
                actions = {
                    IconButton(onClick = { /* Share Logic */ }) {
                        Icon(Icons.Default.Share, contentDescription = null)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFEEEEEE))
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(4.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "MILKY",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "MILKY\nDiponegoro, No.11",
                        textAlign = TextAlign.Center,
                        fontSize = 14.sp
                    )
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(thickness = 1.dp, color = Color.LightGray)
                    Spacer(modifier = Modifier.height(16.dp))

                    transaction?.let { tx ->
                        Text("${tx.date}, ${tx.time}", fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(thickness = 1.dp, color = Color.LightGray)
                        Spacer(modifier = Modifier.height(16.dp))

                        ReceiptInfoRow("ID: ", tx.id)
                        ReceiptInfoRow("Pelanggan: ", tx.customerName)
                        ReceiptInfoRow("Kasir: ", "Kasir1")

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(thickness = 1.dp, color = Color.LightGray)
                        Spacer(modifier = Modifier.height(16.dp))

                        // Items
                        if (tx.items.isNotEmpty()) {
                            tx.items.forEach { item ->
                                ReceiptItemRow(
                                    name = item.product.name,
                                    qty = "x ${item.quantity}",
                                    unitPrice = String.format(Locale.getDefault(), "%,.0f", item.product.price),
                                    total = String.format(Locale.getDefault(), "%,.0f", item.product.price * item.quantity)
                                )
                            }
                        } else {
                            // If items are empty (e.g. dummy history), show items from products list
                            if (products.isNotEmpty()) {
                                products.take(3).forEach { product ->
                                    ReceiptItemRow(
                                        name = product.name,
                                        qty = "x 1",
                                        unitPrice = String.format(Locale.getDefault(), "%,.0f", product.price),
                                        total = String.format(Locale.getDefault(), "%,.0f", product.price)
                                    )
                                }
                            } else {
                                // Fallback dummy data
                                ReceiptItemRow("Burunsuuri", "x 1", "18.000", "18.000")
                                ReceiptItemRow("Signature Moozo Latte", "x 1", "23.000", "23.000")
                                ReceiptItemRow("Burger", "x 1", "11.000", "11.000")
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(thickness = 1.dp, color = Color.LightGray)
                        Spacer(modifier = Modifier.height(16.dp))

                        // addition
                        ReceiptSummaryRow("Sub-Total", "Rp ${String.format(Locale.getDefault(), "%,.0f", tx.total * 0.9)}")
                        ReceiptSummaryRow("Pajak", "Rp ${String.format(Locale.getDefault(), "%,.0f", tx.total * 0.1)}")
                        ReceiptSummaryRow("Total", "Rp ${String.format(Locale.getDefault(), "%,.0f", tx.total)}", isBold = true)
                        ReceiptSummaryRow("Bayar", "Rp ${String.format(Locale.getDefault(), "%,.0f", if(tx.cashReceived > 0) tx.cashReceived else tx.total)}")
                        ReceiptSummaryRow("Kembali", "Rp ${String.format(Locale.getDefault(), "%,.0f", if(tx.cashReceived > 0) tx.cashReceived - tx.total else 0.0)}")
                    }

                    Spacer(modifier = Modifier.height(32.dp))
                    Text(
                        "------------------------------------------",
                        color = Color.LightGray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun ReceiptInfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontSize = 14.sp)
        Text(value, fontSize = 14.sp)
    }
}

@Composable
fun ReceiptItemRow(name: String, qty: String, unitPrice: String, total: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text(name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("$qty  $unitPrice", fontSize = 14.sp)
            Text("Rp $total", fontSize = 14.sp)
        }
    }
}

@Composable
fun ReceiptSummaryRow(label: String, value: String, isBold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 14.sp, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal)
        Text(value, fontSize = 14.sp, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal)
    }
}

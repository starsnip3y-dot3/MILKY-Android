package com.s1ti.milky.ui.cashier

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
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
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    totalAmount: Double,
    onBackClick: () -> Unit,
    onPaymentSuccess: (String, Double, String) -> Unit,
    onPrintClick: (TransactionHistory) -> Unit
) {
    var selectedMethod by remember { mutableStateOf("Tunai") }
    var cashReceived by remember { mutableStateOf("") }
    var isSuccess by remember { mutableStateOf(false) }
    var transactionId by remember { mutableStateOf("#131242") } // Dummy ID

    if (isSuccess) {
        SuccessScreen(
            transactionId = transactionId,
            method = selectedMethod,
            total = totalAmount,
            received = if (selectedMethod == "Tunai") cashReceived.toDoubleOrNull() ?: 0.0 else totalAmount,
            onNewOrder = onBackClick,
            onPrint = {
                val tx = TransactionHistory(
                    id = transactionId,
                    date = "21-07-2023", // Dummy
                    time = "11:00", // Dummy
                    total = totalAmount,
                    items = emptyList(), 
                    cashReceived = if (selectedMethod == "Tunai") cashReceived.toDoubleOrNull() ?: 0.0 else totalAmount
                )
                onPrintClick(tx)
            }
        )
    } else {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Pilih Metode Pembayaran", color = Color.White, fontSize = 16.sp) },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color(0xFF2EA35E))
                )
            }
        ) { padding ->
            Column(modifier = Modifier.padding(padding).fillMaxSize()) {
                // Header Total
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Total Bayar:", fontWeight = FontWeight.Bold)
                    Text("Rp ${String.format(Locale.getDefault(), "%,.0f", totalAmount)}", fontWeight = FontWeight.Bold)
                }

                // Tab Selector
                Row(modifier = Modifier.fillMaxWidth().height(50.dp)) {
                    TabItem("Tunai", selectedMethod == "Tunai", Modifier.weight(1f)) { selectedMethod = "Tunai" }
                    TabItem("Non Tunai", selectedMethod == "Non Tunai", Modifier.weight(1f)) { selectedMethod = "Non Tunai" }
                }

                if (selectedMethod == "Tunai") {
                    CashPaymentContent(
                        totalAmount = totalAmount,
                        cashReceived = cashReceived,
                        onCashChange = { cashReceived = it },
                        onFinish = { isSuccess = true }
                    )
                } else {
                    NonCashPaymentContent(onFinish = { isSuccess = true })
                }
            }
        }
    }
}

@Composable
fun TabItem(label: String, isSelected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable { onClick() }
            .background(if (isSelected) Color.White else Color(0xFFF5F5F5)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, color = if (isSelected) Color.Black else Color.Gray, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
            if (isSelected) {
                Spacer(modifier = Modifier.height(4.dp))
                Box(modifier = Modifier.width(40.dp).height(2.dp).background(Color(0xFF2EA35E)))
            }
        }
    }
}

@Composable
fun CashPaymentContent(totalAmount: Double, cashReceived: String, onCashChange: (String) -> Unit, onFinish: () -> Unit) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Jumlah Uang:", fontSize = 14.sp, color = Color.Gray)
        val amount = if (cashReceived.isEmpty()) "0" else String.format(Locale.getDefault(), "%,.0f", cashReceived.toDoubleOrNull() ?: 0.0)
        Text("Rp $amount", fontSize = 32.sp, fontWeight = FontWeight.Bold)

        Spacer(modifier = Modifier.weight(1f))

        // Numeric Keypad
        val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "000", "0", "DEL")
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxWidth().height(300.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp),
            horizontalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            items(keys) { key ->
                Box(
                    modifier = Modifier
                        .height(75.dp)
                        .background(Color.White)
                        .clickable {
                            if (key == "DEL") {
                                if (cashReceived.isNotEmpty()) onCashChange(cashReceived.dropLast(1))
                            } else {
                                onCashChange(cashReceived + key)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (key == "DEL") {
                        Icon(Icons.Default.Delete, contentDescription = null)
                    } else {
                        Text(key, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Button(
            onClick = { onCashChange(totalAmount.toInt().toString()) },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF5F5F5)),
            shape = RoundedCornerShape(4.dp)
        ) {
            Text("Uang Pas (Rp ${String.format(Locale.getDefault(), "%,.0f", totalAmount)})", color = Color.Black)
        }

        Button(
            onClick = onFinish,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2EA35E)),
            shape = RoundedCornerShape(8.dp),
            enabled = (cashReceived.toDoubleOrNull() ?: 0.0) >= totalAmount
        ) {
            Text("Selesaikan Pembayaran", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun NonCashPaymentContent(onFinish: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.static_qris),
            contentDescription = "QRIS",
            modifier = Modifier.size(250.dp)
        )
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onFinish,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2EA35E)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Selesaikan Pembayaran", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SuccessScreen(
    transactionId: String, 
    method: String, 
    total: Double, 
    received: Double, 
    onNewOrder: () -> Unit,
    onPrint: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color.White).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            IconButton(onClick = onNewOrder) { Icon(Icons.Default.Close, contentDescription = null) }
        }

        Box(
            modifier = Modifier.size(80.dp).background(Color.Black, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text("Pembayaran Sukses", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("Transaksi Telah Berhasil Diproses", color = Color.Gray, fontSize = 14.sp)

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Detail Transaksi", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                SuccessRow("ID Transaksi", transactionId)
                SuccessRow("Metode Pembayaran", method)
                Spacer(modifier = Modifier.height(12.dp))
                SuccessRow("Total Bayar", "Rp ${String.format(Locale.getDefault(), "%,.0f", total)}", isBold = true)
                SuccessRow("Uang Diterima", "Rp ${String.format(Locale.getDefault(), "%,.0f", received)}")
                SuccessRow("Kembalian", "Rp ${String.format(Locale.getDefault(), "%,.0f", received - total)}")
                SuccessRow("Nama Customer", "Christival")
                
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    TextButton(onClick = {}) { 
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Share") 
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = onPrint,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2EA35E)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Cetak", color = Color.White, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onNewOrder,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2EA35E)),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("+ Buat Pesanan Baru", color = Color.White, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SuccessRow(label: String, value: String, isBold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Color.Gray, fontSize = 14.sp)
        Text(value, fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal, fontSize = 14.sp)
    }
}

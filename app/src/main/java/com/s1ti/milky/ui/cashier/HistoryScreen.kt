package com.s1ti.milky.ui.cashier

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Refresh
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
fun HistoryScreen(
    viewModel: CashierViewModel,
    onTransactionClick: (TransactionHistory) -> Unit,
    onBackToCashier: () -> Unit
) {
    val historyItems by viewModel.history.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Transaksi", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { viewModel.loadHistory() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2EA35E))
            )
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White, modifier = Modifier.height(60.dp)) {
                NavigationBarItem(
                    selected = false,
                    onClick = onBackToCashier,
                    icon = { Icon(Icons.Default.Star, contentDescription = null) }
                )
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color(0xFFF5F5F5))
        ) {
            items(historyItems) { transaction ->
                TransactionHistoryItem(transaction) {
                    viewModel.selectTransaction(transaction)
                    onTransactionClick(transaction)
                }
            }
        }
    }
}

@Composable
fun TransactionHistoryItem(transaction: TransactionHistory, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(8.dp), // Beri sedikit radius agar lebih rapi seperti gambar
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Menampilkan label "Transaksi X" dan ID-nya
                val labelIndex = transaction.id.replace("#", "").toIntOrNull() ?: 0
                Text(
                    text = "Transaksi $labelIndex", 
                    fontWeight = FontWeight.Bold, 
                    fontSize = 16.sp,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = transaction.id, 
                    fontWeight = FontWeight.Bold, 
                    fontSize = 16.sp,
                    color = Color.Black
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row {
                Text(text = transaction.date, color = Color.Gray, fontSize = 14.sp)
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = transaction.time, color = Color.Gray, fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.height(4.dp))
            val formattedTotal = String.format(Locale.getDefault(), "%,.0f", transaction.total)
            Text(
                text = "Rp $formattedTotal", 
                fontWeight = FontWeight.Bold, 
                fontSize = 14.sp,
                color = Color.Gray
            )
        }
    }
}

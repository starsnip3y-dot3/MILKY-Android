package com.s1ti.milky.ui.cashier

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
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
import coil.compose.AsyncImage
import coil.request.ImageRequest
import androidx.compose.ui.platform.LocalContext
import com.s1ti.milky.R
import com.s1ti.milky.data.local.ProductEntity
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CashierScreen(
    viewModel: CashierViewModel, 
    onCheckoutClick: () -> Unit,
    onHistoryClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    val items by viewModel.products.collectAsState()
    val total by viewModel.grandTotal.collectAsState(0.0)
    val cartCount by viewModel.cartCount.collectAsState(0)
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()

    val categories by viewModel.categories.collectAsState()
    var showCategoryMenu by remember { mutableStateOf(false) }
    var showCartSheet by remember { mutableStateOf(false) }

    // Memastikan menu kategori unik untuk mencegah crash/duplikasi
    val uniqueCategories = remember(categories) { categories.distinct() }

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .background(Color(0xFF2EA35E))
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Kasir", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("MILKY", color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(onClick = onLogoutClick, modifier = Modifier.size(24.dp)) {
                            Icon(
                                Icons.AutoMirrored.Filled.Logout, 
                                contentDescription = "Logout", 
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = searchQuery,
                    onValueChange = { viewModel.searchQuery.value = it },
                    placeholder = { Text("Cari Produk") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(8.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        disabledContainerColor = Color.White,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
            }
        },
        bottomBar = {
            Column {
                if (cartCount > 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .background(Color(0xFF2EA35E), RoundedCornerShape(8.dp))
                            .padding(12.dp)
                            .clickable { showCartSheet = true },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ShoppingCart, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            val formattedTotal = String.format(Locale.getDefault(), "%,.0f", total)
                            Text("$cartCount • Rp $formattedTotal", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Text("Daftar Pesanan", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
                NavigationBar(
                    containerColor = Color.White,
                    modifier = Modifier.height(60.dp)
                ) {
                    NavigationBarItem(
                        selected = true,
                        onClick = { },
                        icon = { Icon(Icons.Default.Star, contentDescription = null) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF2EA35E),
                            unselectedIconColor = Color.Gray,
                            indicatorColor = Color.Transparent
                        )
                    )
                    NavigationBarItem(
                        selected = false,
                        onClick = onHistoryClick,
                        icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF2EA35E),
                            unselectedIconColor = Color.Gray,
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }
    ) { padding ->
        val cartItems by viewModel.cartItems.collectAsState()

        if (showCartSheet) {
            ModalBottomSheet(
                onDismissRequest = { showCartSheet = false },
                containerColor = Color.White
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 32.dp, start = 16.dp, end = 16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Keranjang", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        TextButton(onClick = { viewModel.clearCart(); showCartSheet = false }) {
                            Text("Hapus Semua", color = Color.Red)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    LazyColumn(
                        modifier = Modifier.weight(1f, fill = false),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        items(cartItems) { item ->
                            val itemPrice = String.format(Locale.getDefault(), "%,.0f", item.product.price * item.quantity)
                            CartItemQuickRow(
                                name = item.product.name,
                                qty = item.quantity,
                                price = "Rp $itemPrice",
                                onAdd = { viewModel.addToCart(item.product) },
                                onRemove = { viewModel.removeFromCart(item.product) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(
                        onClick = {
                            showCartSheet = false
                            onCheckoutClick()
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2EA35E)),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        val formattedTotal = String.format(Locale.getDefault(), "%,.0f", total)
                        Text("Lanjut Bayar • Rp $formattedTotal", modifier = Modifier.padding(8.dp))
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(padding).padding(16.dp)) {
            Box {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showCategoryMenu = true },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(selectedCategory, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Icon(Icons.Default.FilterList, contentDescription = null)
                }

                DropdownMenu(
                    expanded = showCategoryMenu,
                    onDismissRequest = { showCategoryMenu = false }
                ) {
                    uniqueCategories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category) },
                            onClick = {
                                viewModel.selectedCategory.value = category
                                showCategoryMenu = false
                            }
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            if (items.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Produk tidak ditemukan", color = Color.Gray)
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(items) { product ->
                        val cartItem = cartItems.find { it.product.id == product.id }
                        ProductCard(
                            product = product,
                            quantity = cartItem?.quantity ?: 0,
                            onAdd = { viewModel.addToCart(product) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProductCard(
    product: ProductEntity,
    quantity: Int,
    onAdd: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onAdd() },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(Color.LightGray),
                contentAlignment = Alignment.Center
            ) {
                if (!product.imageUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(product.imageUrl)
                            .addHeader("ngrok-skip-browser-warning", "69420")
                            .crossfade(true)
                            .build(),
                        contentDescription = product.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                    )
                } else {
                    Icon(Icons.Default.Image, contentDescription = null, tint = Color.Gray)
                }

                if (quantity > 0) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.4f))
                            .padding(8.dp),
                        contentAlignment = Alignment.TopEnd
                    ) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFF2EA35E),
                            modifier = Modifier.size(24.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = quantity.toString(),
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }
            }
            Column(modifier = Modifier.padding(8.dp)) {
                Text(product.name, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1)
                val formattedPrice = String.format(Locale.getDefault(), "%,.0f", product.price)
                Text("Rp $formattedPrice", color = Color.Gray, fontSize = 12.sp)
            }
        }
    }
}

@Composable
fun CartItemQuickRow(
    name: String,
    qty: Int,
    price: String,
    onAdd: () -> Unit,
    onRemove: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(text = price, fontSize = 12.sp, color = Color.Gray)
        }
        
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                onClick = onRemove,
                shape = RoundedCornerShape(4.dp),
                color = Color(0xFFF5F5F5),
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    Icons.Default.Remove,
                    contentDescription = "Kurangi",
                    modifier = Modifier.padding(4.dp),
                    tint = Color(0xFF2EA35E)
                )
            }
            
            Text(
                text = qty.toString(),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.widthIn(min = 24.dp),
                textAlign = TextAlign.Center
            )
            
            Surface(
                onClick = onAdd,
                shape = RoundedCornerShape(4.dp),
                color = Color(0xFF2EA35E),
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Tambah",
                    modifier = Modifier.padding(4.dp),
                    tint = Color.White
                )
            }
        }
    }
}

@Composable
fun QrisDialog(amount: Double, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { Button(onClick = onConfirm) { Text("Paid Successfully") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
        title = { Text("Scan Static QRIS", fontWeight = FontWeight.Bold) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                val formattedAmount = String.format(Locale.getDefault(), "%,.0f", amount)
                Text("Total Charge: Rp $formattedAmount", fontSize = 20.sp, color = Color.Red, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Image(painter = painterResource(id = R.drawable.static_qris), contentDescription = "QRIS Code", modifier = Modifier.size(200.dp))
                Spacer(modifier = Modifier.height(8.dp))
                Text("Check transaction history before confirming.", fontSize = 12.sp, textAlign = TextAlign.Center)
            }
        }
    )
}
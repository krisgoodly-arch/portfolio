package com.stanislav.nordicmart

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Forest = Color(0xFF133C2E)
private val BgLight = Color(0xFFF3F0E8)
private val CardWhite = Color(0xFFFFFFFF)
private val Muted = Color(0xFF64748B)
private val BorderLight = Color(0xFFE2E8F0)

private data class Product(val id: Int, val name: String, val cat: String, val price: Double, val tint: Color, val desc: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Forest, background = BgLight, surface = CardWhite)) {
                NordicMartApp()
            }
        }
    }
}

@Composable
private fun NordicMartApp() {
    var tab by remember { mutableStateOf(0) }
    var cartCount by remember { mutableStateOf(2) }
    var selected by remember { mutableStateOf<Product?>(null) }

    val products = remember {
        listOf(
            Product(1, "Organic Avocado", "Produce", 4.50, Color(0xFFFEF3C7), "Ripe organic avocados delivered fresh in 15 min."),
            Product(2, "Sweet Strawberries", "Produce", 5.90, Color(0xFFFEE2E2), "Hand-picked sweet berries from local greenhouses."),
            Product(3, "Oat Barista Milk", "Coffee", 3.80, Color(0xFFE0F2FE), "Creamy foamable oat milk crafted for espresso."),
            Product(4, "Artisan Croissants", "Bakery", 6.90, Color(0xFFFDE68A), "Flaky sourdough butter croissants baked this morning.")
        )
    }

    Scaffold(
        containerColor = BgLight,
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                listOf(
                    Triple(0, "Shop", Icons.Default.Storefront),
                    Triple(1, "Tracking", Icons.Default.LocalShipping),
                    Triple(2, "Bag ($cartCount)", Icons.Default.ShoppingBag)
                ).forEach { (idx, label, icon) ->
                    NavigationBarItem(
                        selected = tab == idx,
                        onClick = { tab = idx; selected = null },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Forest,
                            selectedTextColor = Forest,
                            indicatorColor = Forest.copy(alpha = 0.12f)
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            when {
                selected != null -> DetailScreen(selected!!, onBack = { selected = null }) { qty ->
                    cartCount += qty
                    selected = null
                }
                tab == 0 -> FeedScreen(products, cartCount, onAdd = { cartCount++ }, onOpen = { selected = it })
                tab == 1 -> TrackingScreen()
                else -> BagScreen(cartCount) { cartCount = 0; tab = 1 }
            }
        }
    }
}

@Composable
private fun FeedScreen(products: List<Product>, cartCount: Int, onAdd: () -> Unit, onOpen: (Product) -> Unit) {
    var cat by remember { mutableStateOf("All") }
    Column(Modifier.fillMaxSize().padding(vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("Deliver to", color = Muted, fontSize = 11.sp)
                Text("24 Oak Ave · 15 min", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFF0F172A))
            }
            Box(Modifier.clip(RoundedCornerShape(99.dp)).background(Color(0xFFDCFCE7)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                Text("Bag ($cartCount)", color = Forest, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp))
                .background(Brush.linearGradient(listOf(Forest, Color(0xFF1E6049))))
                .padding(18.dp)
        ) {
            Text("EXPRESS FRESH DROP", color = Color(0xFFA7F3D0), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text("20% off first order", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(Modifier.height(8.dp))
            Box(Modifier.clip(RoundedCornerShape(99.dp)).background(Color.White).padding(horizontal = 12.dp, vertical = 6.dp)) {
                Text("Use NORDIC20", color = Forest, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("All", "Bakery", "Produce", "Coffee").forEach { c ->
                val active = cat == c
                Box(
                    Modifier.clip(RoundedCornerShape(99.dp))
                        .background(if (active) Forest else Color.White)
                        .border(1.dp, if (active) Forest else BorderLight, RoundedCornerShape(99.dp))
                        .clickable { cat = c }.padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(c, color = if (active) Color.White else Color(0xFF334155), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(products.filter { cat == "All" || it.cat == cat }) { p ->
                Column(
                    Modifier.clip(RoundedCornerShape(16.dp)).background(Color.White)
                        .border(1.dp, BorderLight, RoundedCornerShape(16.dp))
                        .clickable { onOpen(p) }.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(Modifier.fillMaxWidth().height(76.dp).clip(RoundedCornerShape(12.dp)).background(p.tint), contentAlignment = Alignment.Center) {
                        Text(p.cat.uppercase(), color = Forest, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Text(p.name, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("$${"%.2f".format(p.price)}", fontWeight = FontWeight.ExtraBold, color = Forest, fontSize = 14.sp)
                        Box(
                            Modifier.size(26.dp).clip(CircleShape).background(Forest).clickable { onAdd() },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("+", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailScreen(p: Product, onBack: () -> Unit, onAdd: (Int) -> Unit) {
    var qty by remember { mutableStateOf(1) }
    Column(Modifier.fillMaxSize().padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("← Back", modifier = Modifier.clickable { onBack() }, fontWeight = FontWeight.Bold, color = Forest)
        Box(Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(22.dp)).background(p.tint), contentAlignment = Alignment.Center) {
            Text(p.name, color = Forest, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
        }
        Text(p.name, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0F172A))
        Text(p.desc, color = Muted, fontSize = 14.sp)
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color.White).padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Quantity", fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("−", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { if (qty > 1) qty-- })
                Text("$qty", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { qty++ })
            }
        }
        Spacer(Modifier.weight(1f))
        Button(
            onClick = { onAdd(qty) },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Forest)
        ) {
            Text("Add to Cart · $${"%.2f".format(p.price * qty)}", fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun TrackingScreen() {
    Column(Modifier.fillMaxSize().padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Live Order Tracking", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0F172A))
        Box(
            Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(20.dp))
                .background(Color(0xFFE2EDE8)).border(1.dp, BorderLight, RoundedCornerShape(20.dp))
        ) {
            Canvas(Modifier.fillMaxSize()) {
                drawLine(Color.White, Offset(0f, size.height * 0.35f), Offset(size.width, size.height * 0.25f), strokeWidth = 28f)
                drawLine(Color.White, Offset(size.width * 0.42f, 0f), Offset(size.width * 0.52f, size.height), strokeWidth = 28f)
                drawLine(
                    Forest,
                    Offset(size.width * 0.22f, size.height * 0.72f),
                    Offset(size.width * 0.74f, size.height * 0.28f),
                    strokeWidth = 10f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
                )
                drawCircle(Forest, radius = 22f, center = Offset(size.width * 0.22f, size.height * 0.72f))
                drawCircle(Color(0xFF0EA5E9), radius = 22f, center = Offset(size.width * 0.74f, size.height * 0.28f))
            }
        }
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(Color.White)
                .border(1.dp, BorderLight, RoundedCornerShape(18.dp)).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("ESTIMATED ARRIVAL", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Text("12 minutes", color = Forest, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
            LinearProgressIndicator(progress = { 0.68f }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(99.dp)), color = Forest)
            Text("Courier: Daniel K. · On electric bike", fontSize = 13.sp, color = Color(0xFF334155))
        }
    }
}

@Composable
private fun BagScreen(cartCount: Int, onCheckout: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Your Bag", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text("Items in cart: $cartCount", color = Muted)
        Spacer(Modifier.weight(1f))
        Button(
            onClick = onCheckout,
            enabled = cartCount > 0,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Forest)
        ) {
            Text("Place Express Order", fontWeight = FontWeight.ExtraBold)
        }
    }
}

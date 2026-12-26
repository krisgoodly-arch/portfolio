package com.stanislav.finpulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BgDark = Color(0xFF0D1117)
private val SurfaceDark = Color(0xFF161D2A)
private val BorderDark = Color(0xFF263142)
private val Emerald = Color(0xFF10B981)
private val Cyan = Color(0xFF38BDF8)
private val Violet = Color(0xFFA78BFA)
private val Amber = Color(0xFFFBBF24)
private val Muted = Color(0xFF94A3B8)

private data class Tx(val badge: String, val color: Color, val title: String, val sub: String, val amount: String, val positive: Boolean = false)
private data class Category(val name: String, val amount: String, val progress: Float, val color: Color)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(background = BgDark, surface = SurfaceDark, primary = Emerald)) {
                FinPulseApp()
            }
        }
    }
}

@Composable
private fun FinPulseApp() {
    var tab by remember { mutableStateOf(0) }
    Scaffold(
        containerColor = BgDark,
        bottomBar = {
            NavigationBar(containerColor = Color(0xFF0F172A)) {
                listOf(
                    Triple(0, "Home", Icons.Default.Home),
                    Triple(1, "Analytics", Icons.Default.PieChart),
                    Triple(2, "Cards", Icons.Default.CreditCard),
                    Triple(3, "Profile", Icons.Default.Person)
                ).forEach { (idx, label, icon) ->
                    NavigationBarItem(
                        selected = tab == idx,
                        onClick = { tab = idx },
                        icon = { Icon(icon, contentDescription = label) },
                        label = { Text(label, fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Emerald,
                            selectedTextColor = Emerald,
                            unselectedIconColor = Muted,
                            unselectedTextColor = Muted,
                            indicatorColor = Emerald.copy(alpha = 0.14f)
                        )
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 18.dp)) {
            when (tab) {
                0 -> HomeScreen()
                1 -> AnalyticsScreen()
                2 -> CardsScreen()
                else -> ProfileScreen()
            }
        }
    }
}

@Composable
private fun HomeScreen() {
    val transactions = remember {
        listOf(
            Tx("S", Emerald, "Stripe Payout", "Today, 09:12", "+$1,850.00", true),
            Tx("A", Cyan, "Apple Store", "Yesterday", "-$149.00"),
            Tx("U", Violet, "Uber Ride", "May 16", "-$24.80"),
            Tx("S", Amber, "Spotify Duo", "May 15", "-$14.99")
        )
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(14.dp), contentPadding = PaddingValues(vertical = 18.dp)) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Good morning", color = Muted, fontSize = 12.sp)
                    Text("Alex Morgan", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    Modifier.size(38.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Emerald, Cyan))),
                    contentAlignment = Alignment.Center
                ) {
                    Text("AM", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
        item {
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF059669), Color(0xFF0F766E), Color(0xFF0EA5E9))))
                    .padding(20.dp)
            ) {
                Text("TOTAL BALANCE", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text("$24,680.50", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("•••• 4821", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                    Text("+$3,420 this month", color = Color.White.copy(alpha = 0.9f), fontSize = 13.sp)
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf("Send", "Add", "Swap", "More").forEach { label ->
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(16.dp)).background(SurfaceDark)
                            .border(1.dp, BorderDark, RoundedCornerShape(16.dp)).clickable { }.padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(Modifier.size(32.dp).clip(CircleShape).background(Emerald.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                            Text(label.first().toString(), color = Emerald, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(label, color = Color(0xFFCBD5E1), fontSize = 11.sp)
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Recent Activity", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("See all", color = Emerald, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        items(transactions) { tx ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(SurfaceDark)
                    .border(1.dp, BorderDark, RoundedCornerShape(16.dp)).padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(38.dp).clip(RoundedCornerShape(11.dp)).background(tx.color.copy(alpha = 0.18f)), contentAlignment = Alignment.Center) {
                        Text(tx.badge, color = tx.color, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(tx.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(tx.sub, color = Muted, fontSize = 11.sp)
                    }
                }
                Text(tx.amount, color = if (tx.positive) Emerald else Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun AnalyticsScreen() {
    val cats = remember {
        listOf(
            Category("Food & Dining", "$1,140", 0.74f, Emerald),
            Category("Transport & Travel", "$780", 0.52f, Cyan),
            Category("Subscriptions", "$520", 0.36f, Violet),
            Category("Shopping", "$400", 0.28f, Amber)
        )
    }
    Column(Modifier.fillMaxSize().padding(vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Spending", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("May 2026", color = Emerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
        Box(Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(176.dp)) {
                val stroke = Stroke(width = 24.dp.toPx(), cap = StrokeCap.Round)
                drawArc(Color(0xFF1E293B), 0f, 360f, false, style = stroke, topLeft = Offset.Zero, size = Size(size.width, size.height))
                drawArc(Emerald, -90f, 145f, false, style = stroke)
                drawArc(Cyan, 62f, 92f, false, style = stroke)
                drawArc(Violet, 162f, 65f, false, style = stroke)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("$2,840", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                Text("Total spent", color = Muted, fontSize = 11.sp)
            }
        }
        cats.forEach { c ->
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(c.name, color = Color.White, fontSize = 14.sp)
                    Text(c.amount, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                LinearProgressIndicator(
                    progress = { c.progress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(99.dp)),
                    color = c.color,
                    trackColor = Color(0xFF1E293B)
                )
            }
        }
    }
}

@Composable
private fun CardsScreen() {
    var onlineOn by remember { mutableStateOf(true) }
    var nfcOn by remember { mutableStateOf(true) }
    var frozen by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().padding(vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("My Cards", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text(if (frozen) "Frozen" else "Active", color = if (frozen) Color(0xFFF87171) else Emerald, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
        Column(
            Modifier.fillMaxWidth().height(172.dp).clip(RoundedCornerShape(22.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF1E293B), Color(0xFF0F172A))))
                .border(1.dp, BorderDark, RoundedCornerShape(22.dp)).padding(20.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("FINPULSE", color = Color.White, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                Text("VIRTUAL", color = Emerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Text("4532  ••••  ••••  9104", color = Color.White, fontSize = 20.sp, letterSpacing = 2.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("EXP 09/29", color = Muted, fontSize = 12.sp)
                Text("CVV •••", color = Muted, fontSize = 12.sp)
            }
        }
        ToggleRow("Online Payments", "Enabled worldwide", onlineOn) { onlineOn = it }
        ToggleRow("NFC Contactless", "Google Pay ready", nfcOn) { nfcOn = it }
        Spacer(Modifier.weight(1f))
        Button(
            onClick = { frozen = !frozen },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = if (frozen) Color(0xFF334155) else Emerald)
        ) {
            Text(if (frozen) "Unfreeze Card" else "Freeze Card", color = if (frozen) Color.White else Color(0xFF052E16), fontWeight = FontWeight.ExtraBold)
        }
    }
}

@Composable
private fun ToggleRow(title: String, sub: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(SurfaceDark)
            .border(1.dp, BorderDark, RoundedCornerShape(16.dp)).padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(sub, color = Muted, fontSize = 12.sp)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun ProfileScreen() {
    Column(Modifier.fillMaxSize().padding(vertical = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Profile", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("FinPulse Demo • Kotlin + Jetpack Compose + Material 3", color = Muted, fontSize = 13.sp)
    }
}

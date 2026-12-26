package com.stanislav.finpulse

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
internal fun HomeScreen(
    assets: List<WalletAsset>,
    transactions: List<WalletTx>,
    profile: UserProfile,
    settings: AppSettings,
    onOpenCards: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenAnalytics: () -> Unit,
    onSwapCompleted: (fromCode: String, toCode: String, fromAmount: Double, toAmount: Double) -> Unit
) {
    var walletFilter by remember { mutableStateOf("All") }
    var showSwapDialog by remember { mutableStateOf(false) }
    var defaultFrom by remember { mutableStateOf("USDT") }
    var defaultTo by remember { mutableStateOf("USD") }

    val fiatUsd = remember(assets) { assets.filter { it.type == AssetType.FIAT }.sumOf { it.valueInUsd } }
    val cryptoUsd = remember(assets) { assets.filter { it.type == AssetType.CRYPTO }.sumOf { it.valueInUsd } }
    val totalUsd = fiatUsd + cryptoUsd

    val filteredAssets = remember(assets, walletFilter) {
        when (walletFilter) {
            "Fiat" -> assets.filter { it.type == AssetType.FIAT }
            "Crypto" -> assets.filter { it.type == AssetType.CRYPTO }
            else -> assets
        }
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Good morning", color = Muted, fontSize = 12.sp)
                    Text(profile.fullName, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Emerald, Cyan)))
                        .clickable { onOpenProfile() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        profile.fullName.split(" ").take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString(""),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Unified Fiat + Crypto Portfolio Card
        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF059669), Color(0xFF0F766E), Color(0xFF0284C7))))
                    .padding(20.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("UNIFIED WALLET • 2-IN-1", color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
                    Surface(color = Color.Black.copy(alpha = 0.22f), shape = RoundedCornerShape(99.dp)) {
                        Text(
                            settings.defaultFiat,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    if (settings.hideBalances) "••••••" else formatUsd(totalUsd, settings.defaultFiat),
                    color = Color.White,
                    fontSize = 31.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.18f))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("FIAT", color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(
                            if (settings.hideBalances) "••••" else formatUsd(fiatUsd, settings.defaultFiat),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.Black.copy(alpha = 0.18f))
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("CRYPTO", color = Color.White.copy(alpha = 0.72f), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(
                            if (settings.hideBalances) "••••" else formatUsd(cryptoUsd, settings.defaultFiat),
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            defaultFrom = "USDT"
                            defaultTo = settings.defaultFiat
                            showSwapDialog = true
                        },
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color(0xFF064E3B))
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Crypto → Fiat", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    Button(
                        onClick = {
                            defaultFrom = settings.defaultFiat
                            defaultTo = "USDT"
                            showSwapDialog = true
                        },
                        modifier = Modifier.weight(1f).height(40.dp),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black.copy(alpha = 0.28f), contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.CurrencyExchange, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Fiat → Crypto", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }

        // Quick Actions
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickActionTile("Swap", Icons.Default.SwapHoriz, Emerald) {
                    defaultFrom = "USDT"
                    defaultTo = settings.defaultFiat
                    showSwapDialog = true
                }
                QuickActionTile("Top Up", Icons.Default.Add, Cyan) {
                    defaultFrom = "BTC"
                    defaultTo = "USD"
                    showSwapDialog = true
                }
                QuickActionTile("Cards", Icons.Default.CreditCard, Violet, onOpenCards)
                QuickActionTile("Stats", Icons.Default.PieChart, Amber, onOpenAnalytics)
            }
        }

        // Unified Assets Section
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Wallet Assets", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("All", "Fiat", "Crypto").forEach { f ->
                        val selected = walletFilter == f
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(99.dp))
                                .background(if (selected) Emerald.copy(alpha = 0.2f) else SurfaceDark)
                                .border(1.dp, if (selected) Emerald else BorderDark, RoundedCornerShape(99.dp))
                                .clickable { walletFilter = f }
                                .padding(horizontal = 11.dp, vertical = 5.dp)
                        ) {
                            Text(
                                f,
                                color = if (selected) Emerald else Muted,
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        items(filteredAssets, key = { it.code }) { asset ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceDark)
                    .border(1.dp, BorderDark, RoundedCornerShape(16.dp))
                    .clickable {
                        defaultFrom = asset.code
                        defaultTo = if (asset.type == AssetType.CRYPTO) settings.defaultFiat else "USDT"
                        showSwapDialog = true
                    }
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(asset.color.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(asset.symbol, color = asset.color, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(asset.code, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Surface(
                                color = if (asset.type == AssetType.CRYPTO) Violet.copy(alpha = 0.18f) else Emerald.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(6.dp)
                            ) {
                                Text(
                                    if (asset.type == AssetType.CRYPTO) "CRYPTO" else "FIAT",
                                    color = if (asset.type == AssetType.CRYPTO) Violet else Emerald,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text("${asset.name} • ${asset.change24h}", color = Muted, fontSize = 11.sp)
                    }
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        if (settings.hideBalances) "••••" else formatAmount(asset.balance, asset.code),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        if (settings.hideBalances) "•••" else "≈ ${formatUsd(asset.valueInUsd, settings.defaultFiat)}",
                        color = Muted,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Recent Activity
        item {
            Row(Modifier.fillMaxWidth().padding(top = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Recent Activity", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text("Live feed", color = Emerald, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        items(transactions, key = { it.id }) { tx ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceDark)
                    .border(1.dp, BorderDark, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(tx.color.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(tx.badge, color = tx.color, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(tx.title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(tx.sub, color = Muted, fontSize = 11.sp)
                    }
                }
                Text(
                    tx.amount,
                    color = if (tx.positive) Emerald else Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    }

    if (showSwapDialog) {
        FastSwapDialog(
            assets = assets,
            initialFrom = defaultFrom,
            initialTo = defaultTo,
            onDismiss = { showSwapDialog = false },
            onConfirm = { fromCode, toCode, fromAmt, toAmt ->
                onSwapCompleted(fromCode, toCode, fromAmt, toAmt)
                showSwapDialog = false
            }
        )
    }
}

@Composable
private fun RowScope.QuickActionTile(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Column(
        Modifier
            .weight(1f)
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceDark)
            .border(1.dp, BorderDark, RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(color.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(17.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(label, color = Color(0xFFCBD5E1), fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun FastSwapDialog(
    assets: List<WalletAsset>,
    initialFrom: String,
    initialTo: String,
    onDismiss: () -> Unit,
    onConfirm: (fromCode: String, toCode: String, fromAmt: Double, toAmt: Double) -> Unit
) {
    var fromCode by remember { mutableStateOf(initialFrom) }
    var toCode by remember { mutableStateOf(if (initialTo == initialFrom) (assets.firstOrNull { it.code != initialFrom }?.code ?: "USD") else initialTo) }
    var amountInput by remember { mutableStateOf("100") }

    val fromAsset = assets.first { it.code == fromCode }
    val toAsset = assets.first { it.code == toCode }
    val parsedAmount = amountInput.replace(',', '.').toDoubleOrNull() ?: 0.0
    val rate = fromAsset.usdRate / toAsset.usdRate
    val receiveAmount = parsedAmount * rate
    val valid = parsedAmount > 0.0 && parsedAmount <= fromAsset.balance && fromCode != toCode

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        titleContentColor = Color.White,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Default.SwapHoriz, contentDescription = null, tint = Emerald)
                Text("Instant Fiat ↔ Crypto Swap", fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("From (Available: ${formatAmount(fromAsset.balance, fromAsset.code)})", color = Muted, fontSize = 12.sp)
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    assets.forEach { a ->
                        val sel = a.code == fromCode
                        FilterChip(
                            selected = sel,
                            onClick = {
                                if (a.code == toCode) toCode = fromCode
                                fromCode = a.code
                            },
                            label = { Text(a.code, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Emerald.copy(alpha = 0.22f),
                                selectedLabelColor = Emerald
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = amountInput,
                    onValueChange = { amountInput = it },
                    label = { Text("Amount ($fromCode)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Emerald,
                        unfocusedBorderColor = BorderDark,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    )
                )

                // Quick preset buttons
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(0.1, 0.25, 0.5, 1.0).forEach { frac ->
                        val label = if (frac == 1.0) "MAX" else "${(frac * 100).toInt()}%"
                        OutlinedButton(
                            onClick = {
                                val v = fromAsset.balance * frac
                                amountInput = if (fromAsset.code == "BTC" || fromAsset.code == "ETH") {
                                    String.format(Locale.US, "%.4f", v)
                                } else {
                                    String.format(Locale.US, "%.2f", v)
                                }
                            },
                            modifier = Modifier.weight(1f).height(34.dp),
                            contentPadding = PaddingValues(0.dp),
                            shape = RoundedCornerShape(10.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
                        ) {
                            Text(label, fontSize = 11.sp, color = Color(0xFFCBD5E1))
                        }
                    }
                }

                // Flip button
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    IconButton(
                        onClick = {
                            val tmp = fromCode
                            fromCode = toCode
                            toCode = tmp
                        },
                        modifier = Modifier.size(36.dp).clip(CircleShape).background(SurfaceElevated)
                    ) {
                        Icon(Icons.Default.SwapVert, contentDescription = "Reverse", tint = Emerald)
                    }
                }

                Text("To", color = Muted, fontSize = 12.sp)
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    assets.forEach { a ->
                        val sel = a.code == toCode
                        FilterChip(
                            selected = sel,
                            onClick = {
                                if (a.code == fromCode) fromCode = toCode
                                toCode = a.code
                            },
                            label = { Text(a.code, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Cyan.copy(alpha = 0.22f),
                                selectedLabelColor = Cyan
                            )
                        )
                    }
                }

                // Conversion preview box
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceElevated)
                        .border(1.dp, BorderDark, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text("You receive", color = Muted, fontSize = 11.sp)
                    Text(
                        formatAmount(receiveAmount, toCode),
                        color = Emerald,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        String.format(Locale.US, "Rate: 1 %s = %.4f %s • Instant, 0%% fee", fromCode, rate, toCode),
                        color = Muted,
                        fontSize = 11.sp
                    )
                    if (parsedAmount > fromAsset.balance) {
                        Text("Insufficient $fromCode balance", color = Danger, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (valid) onConfirm(fromCode, toCode, parsedAmount, receiveAmount) },
                enabled = valid,
                colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color(0xFF052E16))
            ) {
                Text("Convert Now", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Muted)
            }
        }
    )
}

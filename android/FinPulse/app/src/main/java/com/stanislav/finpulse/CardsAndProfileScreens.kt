package com.stanislav.finpulse

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
@Composable
internal fun CardsScreen(
    cards: List<BankCard>,
    settings: AppSettings,
    onUpdateCard: (BankCard) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var selectedIndex by remember { mutableStateOf(0) }
    var actionCardId by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current

    val selectedCard = cards.getOrElse(selectedIndex) { cards.first() }
    val actionCard = actionCardId?.let { id -> cards.firstOrNull { it.id == id } }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("My Cards (${cards.size})", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Surface(
                    color = if (selectedCard.frozen) Danger.copy(alpha = 0.18f) else Emerald.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(99.dp)
                ) {
                    Text(
                        if (selectedCard.frozen) "Frozen" else "Active",
                        color = if (selectedCard.frozen) Danger else Emerald,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Multiple Cards Carousel with Long-Press Haptic Feedback
        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                itemsIndexed(cards, key = { _, c -> c.id }) { idx, card ->
                    val isSelected = idx == selectedIndex
                    Box(
                        modifier = Modifier
                            .width(304.dp)
                            .height(182.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(Brush.linearGradient(card.gradient))
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = when {
                                    card.frozen -> Danger.copy(alpha = 0.85f)
                                    isSelected -> Emerald
                                    else -> BorderDark
                                },
                                shape = RoundedCornerShape(22.dp)
                            )
                            .combinedClickable(
                                onClick = { selectedIndex = idx },
                                onLongClick = {
                                    selectedIndex = idx
                                    triggerStrongHaptic(context, view, haptic, settings.hapticFeedback)
                                    actionCardId = card.id
                                }
                            )
                            .padding(20.dp)
                    ) {
                        Column(
                            Modifier.fillMaxSize().alpha(if (card.frozen) 0.55f else 1f),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(card.brand, color = Color.White, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp, fontSize = 14.sp)
                                Surface(
                                    color = if (card.frozen) Danger.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.12f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        if (card.frozen) "BLOCKED" else card.tag,
                                        color = if (card.frozen) Danger else Emerald,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(card.name, color = Muted, fontSize = 11.sp)
                                Text(card.maskedNumber, color = Color.White, fontSize = 19.sp, letterSpacing = 1.6.sp, fontWeight = FontWeight.SemiBold)
                            }

                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("EXP ${card.expiry}", color = Color(0xFFCBD5E1), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        if (card.cvvVisible) "CVV ${card.cvv}" else "CVV •••",
                                        color = if (card.cvvVisible) Emerald else Color(0xFFCBD5E1),
                                        fontSize = 12.sp,
                                        fontWeight = if (card.cvvVisible) FontWeight.Bold else FontWeight.Medium
                                    )
                                    Icon(
                                        if (card.cvvVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                        contentDescription = "Toggle CVV",
                                        tint = Muted,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        if (card.frozen) {
                            Surface(
                                color = Color.Black.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.align(Alignment.Center)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = Danger, modifier = Modifier.size(16.dp))
                                    Text("CARD FROZEN", color = Danger, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Indicator Dots & Hint
        item {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    cards.forEachIndexed { idx, card ->
                        Box(
                            Modifier
                                .height(6.dp)
                                .width(if (idx == selectedIndex) 24.dp else 8.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(
                                    when {
                                        card.frozen -> Danger
                                        idx == selectedIndex -> Emerald
                                        else -> BorderDark
                                    }
                                )
                                .clickable { selectedIndex = idx }
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(Icons.Default.TouchApp, contentDescription = null, tint = Emerald, modifier = Modifier.size(14.dp))
                    Text(
                        "Long-press any card (vibration) to block, copy details or reveal CVV",
                        color = Muted,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Selected Card Quick Actions Row
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        triggerStrongHaptic(context, view, haptic, settings.hapticFeedback)
                        val details = "Card: ${selectedCard.name}\nNumber: ${selectedCard.fullNumber}\nEXP: ${selectedCard.expiry}\nCVV: ${selectedCard.cvv}"
                        clipboard.setText(AnnotatedString(details))
                        onShowMessage("${selectedCard.name} details copied")
                    },
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
                ) {
                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Cyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Copy", color = Color.White, fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = {
                        triggerStrongHaptic(context, view, haptic, settings.hapticFeedback)
                        onUpdateCard(selectedCard.copy(cvvVisible = !selectedCard.cvvVisible))
                    },
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderDark)
                ) {
                    Icon(
                        if (selectedCard.cvvVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = null,
                        tint = Emerald,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(if (selectedCard.cvvVisible) "Hide CVV" else "Show CVV", color = Color.White, fontSize = 12.sp)
                }
            }
        }

        item {
            ToggleRow("Online Payments", "Enabled worldwide • ${selectedCard.name}", selectedCard.onlineOn) {
                onUpdateCard(selectedCard.copy(onlineOn = it))
            }
        }
        item {
            ToggleRow("NFC Contactless", "Google Pay ready • ${selectedCard.currency}", selectedCard.nfcOn) {
                onUpdateCard(selectedCard.copy(nfcOn = it))
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = {
                    triggerStrongHaptic(context, view, haptic, settings.hapticFeedback)
                    val newFrozen = !selectedCard.frozen
                    onUpdateCard(selectedCard.copy(frozen = newFrozen))
                    onShowMessage(if (newFrozen) "${selectedCard.name} frozen" else "${selectedCard.name} unfrozen")
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedCard.frozen) Color(0xFF334155) else Emerald
                )
            ) {
                Icon(
                    if (selectedCard.frozen) Icons.Default.LockOpen else Icons.Default.Lock,
                    contentDescription = null,
                    tint = if (selectedCard.frozen) Color.White else Color(0xFF052E16),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    if (selectedCard.frozen) "Unfreeze ${selectedCard.name}" else "Freeze ${selectedCard.name}",
                    color = if (selectedCard.frozen) Color.White else Color(0xFF052E16),
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }

    // Long-press Modal Bottom Sheet
    if (actionCard != null) {
        ModalBottomSheet(
            onDismissRequest = { actionCardId = null },
            containerColor = SurfaceDark,
            dragHandle = { BottomSheetDefaults.DragHandle(color = BorderDark) }
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(actionCard.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("${actionCard.fullNumber} • EXP ${actionCard.expiry}", color = Muted, fontSize = 12.sp)
                    }
                    Surface(
                        color = if (actionCard.frozen) Danger.copy(alpha = 0.2f) else Emerald.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            if (actionCard.frozen) "FROZEN" else "ACTIVE",
                            color = if (actionCard.frozen) Danger else Emerald,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                HorizontalDivider(color = BorderDark, modifier = Modifier.padding(vertical = 4.dp))

                SheetActionItem(
                    icon = if (actionCard.frozen) Icons.Default.LockOpen else Icons.Default.Block,
                    tint = if (actionCard.frozen) Emerald else Danger,
                    title = if (actionCard.frozen) "Unblock Card" else "Block / Freeze Card",
                    subtitle = if (actionCard.frozen) "Restore payments immediately" else "Temporarily disable all transactions"
                ) {
                    val newFrozen = !actionCard.frozen
                    onUpdateCard(actionCard.copy(frozen = newFrozen))
                    onShowMessage(if (newFrozen) "${actionCard.name} blocked" else "${actionCard.name} unblocked")
                    actionCardId = null
                }

                SheetActionItem(
                    icon = Icons.Default.ContentCopy,
                    tint = Cyan,
                    title = "Copy Card Details",
                    subtitle = "Number, expiry date and CVV to clipboard"
                ) {
                    val details = "Card: ${actionCard.name}\nNumber: ${actionCard.fullNumber}\nEXP: ${actionCard.expiry}\nCVV: ${actionCard.cvv}"
                    clipboard.setText(AnnotatedString(details))
                    onShowMessage("Card details copied to clipboard")
                    actionCardId = null
                }

                SheetActionItem(
                    icon = if (actionCard.cvvVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    tint = Violet,
                    title = if (actionCard.cvvVisible) "Hide CVV" else "Show CVV (${actionCard.cvv})",
                    subtitle = if (actionCard.cvvVisible) "Mask security code on the card" else "Display security code on the card face"
                ) {
                    onUpdateCard(actionCard.copy(cvvVisible = !actionCard.cvvVisible))
                    onShowMessage(if (!actionCard.cvvVisible) "CVV revealed: ${actionCard.cvv}" else "CVV hidden")
                    actionCardId = null
                }
            }
        }
    }
}

@Composable
private fun SheetActionItem(
    icon: ImageVector,
    tint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceElevated)
            .border(1.dp, BorderDark, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(11.dp)).background(tint.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, color = Muted, fontSize = 11.sp)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Muted)
    }
}

@Composable
internal fun ToggleRow(title: String, sub: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceDark)
            .border(1.dp, BorderDark, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).padding(end = 10.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(sub, color = Muted, fontSize = 12.sp)
        }
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFF052E16),
                checkedTrackColor = Emerald
            )
        )
    }
}

@Composable
internal fun ProfileScreen(
    profile: UserProfile,
    settings: AppSettings,
    onUpdateSettings: (AppSettings) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var showProfileModal by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 16.dp)
    ) {
        item {
            Text("Profile & Settings", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }

        // Dedicated Profile Button with Icon, Full Name (ФИО) & Verification
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF162436), Color(0xFF102A2E))))
                    .border(1.dp, Emerald.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                    .clickable { showProfileModal = true }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Emerald, Cyan))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AccountCircle, contentDescription = "Profile", tint = Color.White, modifier = Modifier.size(34.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(profile.fullName, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        if (profile.verified) {
                            Icon(Icons.Default.Verified, contentDescription = "Verified", tint = Emerald, modifier = Modifier.size(16.dp))
                        }
                    }
                    Text(profile.email, color = Muted, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    Text("${profile.tier} • ID: ${profile.clientId}", color = Emerald, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
                Icon(Icons.Default.ChevronRight, contentDescription = "Open Profile", tint = Emerald)
            }
        }

        // Currency Preference
        item {
            Text("Default Fiat Currency", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 6.dp))
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("USD", "EUR", "RUB").forEach { code ->
                    val selected = settings.defaultFiat == code
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) Emerald.copy(alpha = 0.2f) else SurfaceDark)
                            .border(1.dp, if (selected) Emerald else BorderDark, RoundedCornerShape(12.dp))
                            .clickable {
                                onUpdateSettings(settings.copy(defaultFiat = code))
                                onShowMessage("Display currency set to $code")
                            }
                            .padding(vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(code, color = if (selected) Emerald else Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }

        // Security Settings
        item {
            Text("Security & Privacy", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 6.dp))
        }
        item {
            ToggleRow("Biometric Login", "Face ID / Fingerprint unlock", settings.biometrics) {
                onUpdateSettings(settings.copy(biometrics = it))
            }
        }
        item {
            ToggleRow("Two-Factor Auth (2FA)", "Protect swaps and withdrawals", settings.twoFactorAuth) {
                onUpdateSettings(settings.copy(twoFactorAuth = it))
            }
        }
        item {
            ToggleRow("Hide Balances", "Mask totals on Home & Analytics", settings.hideBalances) {
                onUpdateSettings(settings.copy(hideBalances = it))
            }
        }
        item {
            ToggleRow("Haptic Feedback", "Vibration on card long-press", settings.hapticFeedback) {
                onUpdateSettings(settings.copy(hapticFeedback = it))
            }
        }

        // Notifications Settings
        item {
            Text("Notifications", color = Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 6.dp))
        }
        item {
            ToggleRow("Push Notifications", "Transactions, cards & security alerts", settings.pushNotifications) {
                onUpdateSettings(settings.copy(pushNotifications = it))
            }
        }
        item {
            ToggleRow("Crypto Price Alerts", "BTC, ETH & USDT volatility notices", settings.cryptoAlerts) {
                onUpdateSettings(settings.copy(cryptoAlerts = it))
            }
        }

        // About Section
        item {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceDark)
                    .border(1.dp, BorderDark, RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("FinPulse Mobile • v1.1.0", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text("Unified Fiat + Crypto Wallet • Kotlin + Jetpack Compose + Material 3", color = Muted, fontSize = 11.sp)
            }
        }
    }

    if (showProfileModal) {
        AlertDialog(
            onDismissRequest = { showProfileModal = false },
            containerColor = SurfaceDark,
            titleContentColor = Color.White,
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Default.AccountCircle, contentDescription = null, tint = Emerald, modifier = Modifier.size(28.dp))
                    Column {
                        Text("Личный профиль", fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text(if (profile.verified) "KYC Verified" else "Pending", color = Emerald, fontSize = 11.sp)
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProfileInfoRow("ФИО", profile.fullName)
                    ProfileInfoRow("Email", profile.email)
                    ProfileInfoRow("Телефон", profile.phone)
                    ProfileInfoRow("Client ID", profile.clientId)
                    ProfileInfoRow("Тариф", profile.tier)
                    ProfileInfoRow("Город", profile.city)
                    ProfileInfoRow("Дата рождения", profile.birthDate)
                }
            },
            confirmButton = {
                Button(
                    onClick = { showProfileModal = false },
                    colors = ButtonDefaults.buttonColors(containerColor = Emerald, contentColor = Color(0xFF052E16))
                ) {
                    Text("Готово", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(SurfaceElevated)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Muted, fontSize = 12.sp)
        Text(value, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }
}

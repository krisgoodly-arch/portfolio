package com.stanislav.finpulse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    background = BgDark,
                    surface = SurfaceDark,
                    primary = Emerald
                )
            ) {
                FinPulseApp()
            }
        }
    }
}

@Composable
private fun FinPulseApp() {
    var tab by remember { mutableStateOf(0) }
    var assets by remember { mutableStateOf(initialAssets()) }
    var cards by remember { mutableStateOf(initialCards()) }
    var transactions by remember { mutableStateOf(initialTransactions()) }
    val profile = remember { initialProfile() }
    var settings by remember { mutableStateOf(AppSettings()) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    fun showMessage(msg: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
        }
    }

    Scaffold(
        containerColor = BgDark,
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState) { data ->
                Snackbar(
                    snackbarData = data,
                    containerColor = SurfaceElevated,
                    contentColor = Color.White,
                    actionColor = Emerald
                )
            }
        },
        bottomBar = {
            NavigationBar(containerColor = NavBg) {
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            when (tab) {
                0 -> HomeScreen(
                    assets = assets,
                    transactions = transactions,
                    profile = profile,
                    settings = settings,
                    onOpenCards = { tab = 2 },
                    onOpenProfile = { tab = 3 },
                    onOpenAnalytics = { tab = 1 },
                    onSwapCompleted = { fromCode, toCode, fromAmt, toAmt ->
                        assets = assets.map { asset ->
                            when (asset.code) {
                                fromCode -> asset.copy(balance = (asset.balance - fromAmt).coerceAtLeast(0.0))
                                toCode -> asset.copy(balance = asset.balance + toAmt)
                                else -> asset
                            }
                        }
                        val tx = WalletTx(
                            id = "swap_${System.currentTimeMillis()}",
                            badge = "⇄",
                            color = Emerald,
                            title = "$fromCode → $toCode Swap",
                            sub = "Just now • Instant wallet swap",
                            amount = "+${formatAmount(toAmt, toCode)}",
                            positive = true
                        )
                        transactions = listOf(tx) + transactions
                        showMessage("Converted ${formatAmount(fromAmt, fromCode)} → ${formatAmount(toAmt, toCode)}")
                    }
                )
                1 -> AnalyticsScreen(settings = settings)
                2 -> CardsScreen(
                    cards = cards,
                    settings = settings,
                    onUpdateCard = { updated ->
                        cards = cards.map { if (it.id == updated.id) updated else it }
                    },
                    onShowMessage = ::showMessage
                )
                else -> ProfileScreen(
                    profile = profile,
                    settings = settings,
                    onUpdateSettings = { settings = it },
                    onShowMessage = ::showMessage
                )
            }
        }
    }
}

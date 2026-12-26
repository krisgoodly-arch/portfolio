package com.stanislav.finpulse

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Fastfood
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import java.util.Locale

internal val BgDark = Color(0xFF0D1117)
internal val SurfaceDark = Color(0xFF161D2A)
internal val SurfaceElevated = Color(0xFF1D2636)
internal val BorderDark = Color(0xFF263142)
internal val Emerald = Color(0xFF10B981)
internal val Cyan = Color(0xFF38BDF8)
internal val Violet = Color(0xFFA78BFA)
internal val Amber = Color(0xFFFBBF24)
internal val Danger = Color(0xFFF87171)
internal val Muted = Color(0xFF94A3B8)
internal val NavBg = Color(0xFF0F172A)

internal enum class AssetType { FIAT, CRYPTO }

internal data class WalletAsset(
    val code: String,
    val name: String,
    val symbol: String,
    val type: AssetType,
    val balance: Double,
    val usdRate: Double,
    val color: Color,
    val change24h: String
) {
    val valueInUsd: Double get() = balance * usdRate
}

internal data class WalletTx(
    val id: String,
    val badge: String,
    val color: Color,
    val title: String,
    val sub: String,
    val amount: String,
    val positive: Boolean = false
)

internal data class BankCard(
    val id: String,
    val brand: String,
    val name: String,
    val tag: String,
    val currency: String,
    val fullNumber: String,
    val maskedNumber: String,
    val expiry: String,
    val cvv: String,
    val gradient: List<Color>,
    val onlineOn: Boolean = true,
    val nfcOn: Boolean = true,
    val frozen: Boolean = false,
    val cvvVisible: Boolean = false
)

internal enum class AnalyticsPeriod(val shortLabel: String, val fullLabel: String) {
    DAY("1D", "Last 24 hours"),
    WEEK("1W", "Last 7 days"),
    MONTH("1M", "May 2026"),
    YEAR("1Y", "Year 2026"),
    ALL("All", "All time")
}

internal data class ExpenseItem(
    val id: String,
    val merchant: String,
    val dateLabel: String,
    val amountUsd: Double,
    val method: String
)

internal data class ExpenseCategory(
    val id: String,
    val name: String,
    val color: Color,
    val icon: ImageVector,
    val items: List<ExpenseItem>
) {
    val totalUsd: Double get() = items.sumOf { it.amountUsd }
}

internal data class UserProfile(
    val fullName: String,
    val email: String,
    val phone: String,
    val clientId: String,
    val tier: String,
    val city: String,
    val birthDate: String,
    val verified: Boolean = true
)

internal data class AppSettings(
    val pushNotifications: Boolean = true,
    val biometrics: Boolean = true,
    val cryptoAlerts: Boolean = true,
    val twoFactorAuth: Boolean = true,
    val hideBalances: Boolean = false,
    val hapticFeedback: Boolean = true,
    val defaultFiat: String = "USD"
)

internal fun initialAssets(): List<WalletAsset> = listOf(
    WalletAsset("USD", "US Dollar", "$", AssetType.FIAT, 24680.50, 1.0, Emerald, "+1.2%"),
    WalletAsset("EUR", "Euro", "€", AssetType.FIAT, 4250.00, 1.09, Cyan, "+0.4%"),
    WalletAsset("RUB", "Russian Ruble", "₽", AssetType.FIAT, 185400.00, 0.0108, Amber, "-0.3%"),
    WalletAsset("USDT", "Tether USD", "₮", AssetType.CRYPTO, 3200.00, 1.0, Color(0xFF26A17B), "+0.0%"),
    WalletAsset("BTC", "Bitcoin", "₿", AssetType.CRYPTO, 0.1450, 96400.0, Color(0xFFF7931A), "+3.8%"),
    WalletAsset("ETH", "Ethereum", "Ξ", AssetType.CRYPTO, 1.4200, 3420.0, Violet, "+2.1%")
)

internal fun initialCards(): List<BankCard> = listOf(
    BankCard(
        id = "c1",
        brand = "FINPULSE",
        name = "FinPulse Virtual",
        tag = "VIRTUAL • USD",
        currency = "USD",
        fullNumber = "4532 8841 2093 9104",
        maskedNumber = "4532  ••••  ••••  9104",
        expiry = "09/29",
        cvv = "482",
        gradient = listOf(Color(0xFF1E293B), Color(0xFF0F172A))
    ),
    BankCard(
        id = "c2",
        brand = "FINPULSE",
        name = "FinPulse Metal",
        tag = "METAL • EUR",
        currency = "EUR",
        fullNumber = "5412 7730 1182 3847",
        maskedNumber = "5412  ••••  ••••  3847",
        expiry = "11/30",
        cvv = "719",
        gradient = listOf(Color(0xFF0F3D3E), Color(0xFF0B1F2E))
    ),
    BankCard(
        id = "c3",
        brand = "FINPULSE",
        name = "FinPulse Crypto",
        tag = "CRYPTO • USDT",
        currency = "USDT",
        fullNumber = "4916 5510 8842 7720",
        maskedNumber = "4916  ••••  ••••  7720",
        expiry = "05/28",
        cvv = "305",
        gradient = listOf(Color(0xFF2B1E4A), Color(0xFF111827))
    )
)

internal fun initialTransactions(): List<WalletTx> = listOf(
    WalletTx("t1", "S", Emerald, "Stripe Payout", "Today, 09:12 • USD", "+$1,850.00", true),
    WalletTx("t2", "₿", Color(0xFFF7931A), "BTC → USD Swap", "Today, 08:40 • Instant", "+$482.00", true),
    WalletTx("t3", "A", Cyan, "Apple Store", "Yesterday • Virtual ••9104", "-$149.00"),
    WalletTx("t4", "U", Violet, "Uber Ride", "May 16 • Metal ••3847", "-$24.80"),
    WalletTx("t5", "S", Amber, "Spotify Duo", "May 15 • Virtual ••9104", "-$14.99")
)

internal fun initialProfile(): UserProfile = UserProfile(
    fullName = "Алексей Морган",
    email = "alex.morgan@finpulse.io",
    phone = "+7 (999) 482-19-04",
    clientId = "FP-8402-9157",
    tier = "FinPulse Metal Pro",
    city = "Москва, Россия",
    birthDate = "14.05.1994",
    verified = true
)

internal fun analyticsDataFor(period: AnalyticsPeriod): List<ExpenseCategory> = when (period) {
    AnalyticsPeriod.DAY -> listOf(
        ExpenseCategory(
            "food", "Food & Dining", Emerald, Icons.Default.Fastfood,
            listOf(
                ExpenseItem("d1", "Surf Coffee", "Today, 09:18", 7.50, "Virtual ••9104"),
                ExpenseItem("d2", "Yandex Lavka", "Today, 13:42", 28.40, "Virtual ••9104"),
                ExpenseItem("d3", "Bistro Verde", "Today, 19:10", 42.00, "Metal ••3847")
            )
        ),
        ExpenseCategory(
            "transport", "Transport & Travel", Cyan, Icons.Default.DirectionsCar,
            listOf(
                ExpenseItem("d4", "Uber Comfort", "Today, 08:50", 14.20, "Virtual ••9104"),
                ExpenseItem("d5", "City Parking", "Today, 14:15", 6.00, "Virtual ••9104")
            )
        ),
        ExpenseCategory(
            "subs", "Subscriptions", Violet, Icons.Default.Subscriptions,
            listOf(
                ExpenseItem("d6", "iCloud+ 2TB", "Today, 00:05", 9.99, "Virtual ••9104")
            )
        ),
        ExpenseCategory(
            "shop", "Shopping", Amber, Icons.Default.ShoppingBag,
            listOf(
                ExpenseItem("d7", "Ozon Express", "Today, 17:30", 34.90, "Crypto ••7720")
            )
        )
    )

    AnalyticsPeriod.WEEK -> listOf(
        ExpenseCategory(
            "food", "Food & Dining", Emerald, Icons.Default.Fastfood,
            listOf(
                ExpenseItem("w1", "Whole Foods Market", "Mon, 18:20", 118.50, "Virtual ••9104"),
                ExpenseItem("w2", "Ramen Bar", "Wed, 20:05", 46.00, "Metal ••3847"),
                ExpenseItem("w3", "Starbucks Reserve", "Thu, 10:12", 19.40, "Virtual ••9104"),
                ExpenseItem("w4", "Sushi Delivery", "Sat, 21:30", 68.10, "Crypto ••7720")
            )
        ),
        ExpenseCategory(
            "transport", "Transport & Travel", Cyan, Icons.Default.DirectionsCar,
            listOf(
                ExpenseItem("w5", "Uber Rides (4 trips)", "Tue–Sat", 74.80, "Virtual ••9104"),
                ExpenseItem("w6", "Shell Fuel", "Fri, 16:40", 62.00, "Metal ••3847")
            )
        ),
        ExpenseCategory(
            "subs", "Subscriptions", Violet, Icons.Default.Subscriptions,
            listOf(
                ExpenseItem("w7", "Spotify Duo", "May 15", 14.99, "Virtual ••9104"),
                ExpenseItem("w8", "ChatGPT Plus", "May 14", 20.00, "Crypto ••7720"),
                ExpenseItem("w9", "Figma Pro", "May 12", 15.00, "Virtual ••9104")
            )
        ),
        ExpenseCategory(
            "shop", "Shopping", Amber, Icons.Default.ShoppingBag,
            listOf(
                ExpenseItem("w10", "Uniqlo Store", "Thu, 19:00", 89.00, "Metal ••3847"),
                ExpenseItem("w11", "Amazon Books", "Tue, 11:25", 42.50, "Virtual ••9104")
            )
        )
    )

    AnalyticsPeriod.MONTH -> listOf(
        ExpenseCategory(
            "food", "Food & Dining", Emerald, Icons.Default.Fastfood,
            listOf(
                ExpenseItem("m1", "Whole Foods Market", "May 20", 340.00, "Virtual ••9104"),
                ExpenseItem("m2", "Restaurants & Bars", "May 17", 412.00, "Metal ••3847"),
                ExpenseItem("m3", "Coffee & Bakeries", "May 14", 168.00, "Virtual ••9104"),
                ExpenseItem("m4", "Food Delivery", "May 08", 220.00, "Crypto ••7720")
            )
        ),
        ExpenseCategory(
            "transport", "Transport & Travel", Cyan, Icons.Default.DirectionsCar,
            listOf(
                ExpenseItem("m5", "Airline Tickets", "May 12", 420.00, "Metal ••3847"),
                ExpenseItem("m6", "Uber & Taxi", "May 16", 195.00, "Virtual ••9104"),
                ExpenseItem("m7", "Fuel & EV Charging", "May 04", 165.00, "Virtual ••9104")
            )
        ),
        ExpenseCategory(
            "subs", "Subscriptions", Violet, Icons.Default.Subscriptions,
            listOf(
                ExpenseItem("m8", "AWS & Cloud Servers", "May 01", 210.00, "Crypto ••7720"),
                ExpenseItem("m9", "AI & Dev Tools Bundle", "May 05", 165.00, "Virtual ••9104"),
                ExpenseItem("m10", "Streaming & Music", "May 15", 85.00, "Virtual ••9104"),
                ExpenseItem("m11", "Fitness Membership", "May 02", 60.00, "Metal ••3847")
            )
        ),
        ExpenseCategory(
            "shop", "Shopping", Amber, Icons.Default.ShoppingBag,
            listOf(
                ExpenseItem("m12", "Apple Store", "May 18", 149.00, "Virtual ••9104"),
                ExpenseItem("m13", "Clothing & Apparel", "May 10", 162.00, "Metal ••3847"),
                ExpenseItem("m14", "Home Accessories", "May 06", 89.00, "Crypto ••7720")
            )
        )
    )

    AnalyticsPeriod.YEAR -> listOf(
        ExpenseCategory(
            "food", "Food & Dining", Emerald, Icons.Default.Fastfood,
            listOf(
                ExpenseItem("y1", "Supermarkets & Groceries", "Jan–May 2026", 3180.00, "Virtual ••9104"),
                ExpenseItem("y2", "Restaurants & Cafes", "Jan–May 2026", 2420.00, "Metal ••3847"),
                ExpenseItem("y3", "Delivery Services", "Jan–May 2026", 1240.00, "Crypto ••7720")
            )
        ),
        ExpenseCategory(
            "transport", "Transport & Travel", Cyan, Icons.Default.DirectionsCar,
            listOf(
                ExpenseItem("y4", "Flights & Hotels", "Jan–May 2026", 4120.00, "Metal ••3847"),
                ExpenseItem("y5", "Taxi & Carsharing", "Jan–May 2026", 1180.00, "Virtual ••9104"),
                ExpenseItem("y6", "Fuel & Maintenance", "Jan–May 2026", 890.00, "Virtual ••9104")
            )
        ),
        ExpenseCategory(
            "subs", "Subscriptions", Violet, Icons.Default.Subscriptions,
            listOf(
                ExpenseItem("y7", "Cloud & SaaS Stack", "Jan–May 2026", 1980.00, "Crypto ••7720"),
                ExpenseItem("y8", "AI Assistants & IDEs", "Jan–May 2026", 840.00, "Virtual ••9104"),
                ExpenseItem("y9", "Media & Gym", "Jan–May 2026", 680.00, "Metal ••3847")
            )
        ),
        ExpenseCategory(
            "shop", "Shopping", Amber, Icons.Default.ShoppingBag,
            listOf(
                ExpenseItem("y10", "Electronics & Gear", "Jan–May 2026", 2450.00, "Virtual ••9104"),
                ExpenseItem("y11", "Clothing & Footwear", "Jan–May 2026", 1290.00, "Metal ••3847"),
                ExpenseItem("y12", "Gifts & Home", "Jan–May 2026", 760.00, "Crypto ••7720")
            )
        )
    )

    AnalyticsPeriod.ALL -> listOf(
        ExpenseCategory(
            "food", "Food & Dining", Emerald, Icons.Default.Fastfood,
            listOf(
                ExpenseItem("a1", "Groceries (2024–2026)", "Total history", 14820.00, "Virtual ••9104"),
                ExpenseItem("a2", "Dining Out & Coffee", "Total history", 11450.00, "Metal ••3847"),
                ExpenseItem("a3", "Delivery Apps", "Total history", 4390.00, "Crypto ••7720")
            )
        ),
        ExpenseCategory(
            "transport", "Transport & Travel", Cyan, Icons.Default.DirectionsCar,
            listOf(
                ExpenseItem("a4", "International Trips", "Total history", 18900.00, "Metal ••3847"),
                ExpenseItem("a5", "City Rides & Taxi", "Total history", 5210.00, "Virtual ••9104"),
                ExpenseItem("a6", "Fuel & Tolls", "Total history", 3640.00, "Virtual ••9104")
            )
        ),
        ExpenseCategory(
            "subs", "Subscriptions", Violet, Icons.Default.Subscriptions,
            listOf(
                ExpenseItem("a7", "Hosting & Cloud Infra", "Total history", 8420.00, "Crypto ••7720"),
                ExpenseItem("a8", "Productivity & AI", "Total history", 3620.00, "Virtual ••9104"),
                ExpenseItem("a9", "Entertainment & Health", "Total history", 2950.00, "Metal ••3847")
            )
        ),
        ExpenseCategory(
            "shop", "Shopping", Amber, Icons.Default.ShoppingBag,
            listOf(
                ExpenseItem("a10", "Tech & Workstations", "Total history", 9650.00, "Virtual ••9104"),
                ExpenseItem("a11", "Wardrobe & Style", "Total history", 5480.00, "Metal ••3847"),
                ExpenseItem("a12", "Home & Lifestyle", "Total history", 3120.00, "Crypto ••7720")
            )
        )
    )
}

internal fun formatAmount(value: Double, code: String): String {
    return when (code) {
        "BTC" -> String.format(Locale.US, "%.4f BTC", value)
        "ETH" -> String.format(Locale.US, "%.4f ETH", value)
        "USD" -> "$" + String.format(Locale.US, "%,.2f", value)
        "EUR" -> "€" + String.format(Locale.US, "%,.2f", value)
        "RUB" -> "₽" + String.format(Locale.US, "%,.0f", value)
        "USDT" -> String.format(Locale.US, "%,.2f USDT", value)
        else -> String.format(Locale.US, "%,.2f %s", value, code)
    }
}

internal fun formatUsd(value: Double, targetCurrency: String = "USD"): String {
    return when (targetCurrency) {
        "EUR" -> "€" + String.format(Locale.US, "%,.2f", value / 1.09)
        "RUB" -> "₽" + String.format(Locale.US, "%,.0f", value / 0.0108)
        else -> "$" + String.format(Locale.US, "%,.2f", value)
    }
}

internal fun triggerStrongHaptic(
    context: Context,
    view: View,
    hapticFeedback: HapticFeedback,
    enabled: Boolean
) {
    if (!enabled) return
    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
    try {
        val vibrator: Vibrator? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator?.hasVibrator() == true) {
            vibrator.vibrate(VibrationEffect.createOneShot(55L, VibrationEffect.DEFAULT_AMPLITUDE))
        }
    } catch (_: Throwable) {
        // Fallback already triggered via Compose & View haptics
    }
}

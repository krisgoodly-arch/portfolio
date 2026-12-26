package com.stanislav.finpulse

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

@Composable
internal fun AnalyticsScreen(settings: AppSettings) {
    var selectedPeriod by remember { mutableStateOf(AnalyticsPeriod.MONTH) }
    var expandedIds by remember { mutableStateOf(setOf("food")) }

    val categories = remember(selectedPeriod) { analyticsDataFor(selectedPeriod) }
    val grandTotal = remember(categories) { categories.sumOf { it.totalUsd }.coerceAtLeast(0.01) }
    val allExpanded = categories.isNotEmpty() && categories.all { it.id in expandedIds }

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
                Text("Spending", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(selectedPeriod.fullLabel, color = Emerald, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Period selector: 1D, 1W, 1M, 1Y, All
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(SurfaceDark)
                    .border(1.dp, BorderDark, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                AnalyticsPeriod.values().forEach { period ->
                    val isSelected = period == selectedPeriod
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) Emerald else Color.Transparent)
                            .clickable { selectedPeriod = period }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = period.shortLabel,
                            color = if (isSelected) Color(0xFF052E16) else Muted,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Dynamic Donut Chart
        item {
            Box(Modifier.fillMaxWidth().height(206.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(182.dp)) {
                    val stroke = Stroke(width = 24.dp.toPx(), cap = StrokeCap.Round)
                    drawArc(
                        color = Color(0xFF1E293B),
                        startAngle = 0f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = stroke,
                        topLeft = Offset.Zero,
                        size = Size(size.width, size.height)
                    )
                    var startAngle = -90f
                    val gapDegrees = 8f
                    categories.forEach { cat ->
                        val ratio = (cat.totalUsd / grandTotal).toFloat()
                        val sweep = (ratio * 360f - gapDegrees).coerceAtLeast(6f)
                        drawArc(
                            color = cat.color,
                            startAngle = startAngle,
                            sweepAngle = sweep,
                            useCenter = false,
                            style = stroke
                        )
                        startAngle += ratio * 360f
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (settings.hideBalances) "••••••" else formatUsd(grandTotal, settings.defaultFiat),
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text("Total spent • ${selectedPeriod.shortLabel}", color = Muted, fontSize = 11.sp)
                }
            }
        }

        // Header for expandable groups
        item {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Expense Groups (${categories.size})", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = if (allExpanded) "Collapse all" else "Expand all",
                    color = Emerald,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.clickable {
                        expandedIds = if (allExpanded) emptySet() else categories.map { it.id }.toSet()
                    }
                )
            }
        }

        // Expandable / Collapsible Category Cards with detailed itemized expenses
        items(categories, key = { "${selectedPeriod.name}_${it.id}" }) { cat ->
            val isExpanded = cat.id in expandedIds
            val share = cat.totalUsd / grandTotal
            val chevronRotation by animateFloatAsState(targetValue = if (isExpanded) 180f else 0f, label = "chevron")

            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(SurfaceDark)
                    .border(1.dp, if (isExpanded) cat.color.copy(alpha = 0.55f) else BorderDark, RoundedCornerShape(18.dp))
                    .clickable {
                        expandedIds = if (isExpanded) expandedIds - cat.id else expandedIds + cat.id
                    }
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Box(
                            Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(cat.color.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(cat.icon, contentDescription = cat.name, tint = cat.color, modifier = Modifier.size(19.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(cat.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${cat.items.size} items • ${String.format(Locale.US, "%.0f%%", share * 100)} of total",
                                color = Muted,
                                fontSize = 11.sp
                            )
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            if (settings.hideBalances) "••••" else formatUsd(cat.totalUsd, settings.defaultFiat),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Icon(
                            Icons.Default.KeyboardArrowDown,
                            contentDescription = if (isExpanded) "Collapse" else "Expand",
                            tint = Muted,
                            modifier = Modifier.size(20.dp).rotate(chevronRotation)
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { share.toFloat().coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(99.dp)),
                    color = cat.color,
                    trackColor = Color(0xFF1E293B)
                )

                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0F1622))
                            .border(1.dp, BorderDark.copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        cat.items.forEachIndexed { index, item ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Box(Modifier.size(7.dp).clip(CircleShape).background(cat.color))
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(item.merchant, color = Color(0xFFE2E8F0), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                        Text("${item.dateLabel} • ${item.method}", color = Muted, fontSize = 11.sp)
                                    }
                                }
                                Text(
                                    if (settings.hideBalances) "•••" else "-" + formatUsd(item.amountUsd, settings.defaultFiat),
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            if (index < cat.items.lastIndex) {
                                HorizontalDivider(color = BorderDark.copy(alpha = 0.55f), thickness = 1.dp)
                            }
                        }
                    }
                }
            }
        }
    }
}

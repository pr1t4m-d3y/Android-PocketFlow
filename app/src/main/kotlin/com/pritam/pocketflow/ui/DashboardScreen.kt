package com.pritam.pocketflow.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pritam.pocketflow.ui.theme.*
import java.math.BigDecimal
import kotlin.math.*

data class ChartSlice(
    val category: String,
    val amount: BigDecimal,
    val color: Color
)

@Composable
fun DashboardScreen(viewModel: HistoryViewModel) {
    val transactions by viewModel.transactions.collectAsState()
    
    // Aggregation logic for chart
    val chartData = remember(transactions) {
        transactions.map { it.transaction }
            .filter { !it.isCredit }
            .groupBy { it.category }
            .map { (cat, txs) ->
                ChartSlice(
                    category = cat,
                    amount = txs.fold(BigDecimal.ZERO) { acc, tx -> acc.add(tx.amount) },
                    color = getCategoryColor(cat)
                )
            }.sortedByDescending { it.amount }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
            .statusBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Text(
                text = "Dashboard",
                style = MaterialTheme.typography.headlineLarge
            )
        }

        if (chartData.isNotEmpty()) {
            DonutChart(data = chartData)
        } else {
            Text("No data to display yet.", color = Color.Gray, modifier = Modifier.padding(top = 100.dp))
        }
    }
}

@Composable
fun DonutChart(data: List<ChartSlice>) {
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    val total = data.fold(BigDecimal.ZERO) { acc, slice -> acc.add(slice.amount) }.toDouble()

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(300.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(data) {
                    detectTapGestures { offset ->
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val angle = atan2(offset.y - center.y, offset.x - center.x) * 180 / PI + 90
                        val normalizedAngle = if (angle < 0) angle + 360 else angle
                        val distance = sqrt((offset.x - center.x).pow(2) + (offset.y - center.y).pow(2))
                        
                        // Deadzone handling (Inner radius of donut)
                        val innerRadiusPx = size.width * 0.325f
                        val outerRadiusPx = size.width * 0.5f
                        
                        if (distance > innerRadiusPx && distance < outerRadiusPx) {
                            var currentStartAngle = 0.0
                            for (slice in data) {
                                val sweepAngle = (slice.amount.toDouble() / total) * 360
                                if (normalizedAngle >= currentStartAngle && normalizedAngle <= (currentStartAngle + sweepAngle)) {
                                    selectedCategory = if (selectedCategory == slice.category) null else slice.category
                                    break
                                }
                                currentStartAngle += sweepAngle
                            }
                        } else {
                            selectedCategory = null
                        }
                    }
                }
        ) {
            var currentStartAngle = -90f
            data.forEach { slice ->
                val sweepAngle = (slice.amount.toDouble() / total).toFloat() * 360f
                val isSelected = selectedCategory == slice.category
                val radiusAdjustment = if (isSelected) 10.dp.toPx() else 0f
                val opacity = if (selectedCategory == null || isSelected) 1f else 0.6f

                drawArc(
                    color = slice.color,
                    startAngle = currentStartAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    style = Stroke(width = if (isSelected) 45.dp.toPx() else 40.dp.toPx()),
                    size = Size(
                        width = size.width - radiusAdjustment,
                        height = size.height - radiusAdjustment
                    ),
                    topLeft = Offset(radiusAdjustment / 2f, radiusAdjustment / 2f),
                    alpha = opacity
                )
                currentStartAngle += sweepAngle
            }
        }

        // Center Deadzone Text
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (selectedCategory != null) selectedCategory!! else "Total Spent",
                style = MaterialTheme.typography.labelMedium,
                color = Color.Gray
            )
            val displayValue = if (selectedCategory != null) {
                data.find { it.category == selectedCategory }?.amount?.toInt() ?: 0
            } else {
                total.toInt()
            }
            Text(
                text = "₹ $displayValue",
                style = MaterialTheme.typography.titleLarge.copy(fontSize = 28.sp)
            )
        }
    }
}

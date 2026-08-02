package com.example.laundrygo.screens.owner

import android.graphics.Paint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.laundrygo.data.model.SalesData

private val BrandBlue = Color(0xFF0795D9)

@Composable
fun SalesGraph(
    daily: List<SalesData>,
    weekly: List<SalesData>,
    monthly: List<SalesData>
) {

    var selectedTab by remember { mutableIntStateOf(0) }

    val tabs = listOf("Daily", "Weekly", "Monthly")

    val days = listOf("Mon","Tue","Wed","Thu","Fri","Sat","Sun")

    val weeks = listOf("W1","W2","W3","W4","W5")

    val months = listOf(
        "Jan","Feb","Mar","Apr","May","Jun",
        "Jul","Aug","Sep","Oct","Nov","Dec"
    )

    val data = when (selectedTab) {

        0 -> days.map { day ->
            daily.find { it.label.equals(day, true) } ?: SalesData(day, 0.0)
        }

        1 -> weeks.map { week ->
            weekly.find { it.label.equals(week, true) } ?: SalesData(week, 0.0)
        }

        2 -> months.map { month ->
            monthly.find { it.label.equals(month, true) } ?: SalesData(month, 0.0)
        }

        else -> daily
    }

    Column {

        /* ================= TAB SELECTOR ================= */

        TabRow(selectedTabIndex = selectedTab) {

            tabs.forEachIndexed { index, title ->

                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = {
                        Text(
                            text = title,
                            fontSize = 14.sp
                        )
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        /* ================= GRAPH ================= */

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .padding(horizontal = 10.dp)
        ) {

            if (data.isEmpty()) return@Canvas

            val maxValue = data.maxOf { it.amount }.coerceAtLeast(1.0)

            val stepX = size.width / (data.size + 1)

            val textPaint = Paint().apply {
                color = android.graphics.Color.DKGRAY
                textAlign = Paint.Align.CENTER
                textSize = 26f
                isAntiAlias = true
            }

            val baseLine = size.height - 30

            data.forEachIndexed { index, item ->

                val x = stepX * (index + 1)

                val barHeight =
                    ((item.amount / maxValue) * (size.height * 0.65)).toFloat()

                /* DRAW BAR */

                drawLine(
                    color = BrandBlue,
                    start = Offset(x, baseLine),
                    end = Offset(x, baseLine - barHeight),
                    strokeWidth = 32f
                )

                /* DRAW PESO VALUE */

                drawContext.canvas.nativeCanvas.drawText(
                    "₱${item.amount.toInt()}",
                    x,
                    baseLine - barHeight - 12,
                    textPaint
                )

                /* DRAW LABEL */

                drawContext.canvas.nativeCanvas.drawText(
                    item.label,
                    x,
                    size.height - 4,
                    textPaint
                )
            }
        }
    }
}
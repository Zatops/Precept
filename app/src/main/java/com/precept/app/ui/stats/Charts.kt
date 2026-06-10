package com.precept.app.ui.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp

@Composable
fun BarChart(
    data: List<StatsViewModel.ChartPoint>,
    modifier: Modifier = Modifier,
    onPointClick: ((StatsViewModel.ChartPoint) -> Unit)? = null
) {
    if (data.isEmpty()) return

    val hasData = data.any { it.count > 0 }
    if (!hasData) {
        Text(
            text = "暂无数据",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = modifier.fillMaxWidth().height(200.dp)
        )
        return
    }

    val maxValue = data.maxOf { it.count }.coerceAtLeast(1)
    val primaryColor = MaterialTheme.colorScheme.primary
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .pointerInput(data.size) {
                detectTapGestures { offset ->
                    val pad = 40f
                    val chartWidth = size.width - pad * 2
                    val spacing = chartWidth / data.size
                    val index = ((offset.x - pad) / spacing).toInt().coerceIn(0, data.size - 1)
                    onPointClick?.invoke(data[index])
                }
            }
    ) {
        val pad = 40f
        val chartWidth = size.width - pad * 2
        val chartHeight = size.height - pad * 2
        val barWidth = (chartWidth / data.size * 0.6f).coerceAtLeast(4f)
        val spacing = chartWidth / data.size

        drawLine(
            color = onSurfaceVariant.copy(alpha = 0.3f),
            start = Offset(pad, size.height - pad),
            end = Offset(size.width - pad, size.height - pad),
            strokeWidth = 1f
        )

        data.forEachIndexed { index, point ->
            val barHeight = (point.count.toFloat() / maxValue) * chartHeight
            val x = pad + index * spacing + (spacing - barWidth) / 2
            val y = size.height - pad - barHeight

            drawRect(
                color = primaryColor,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight.coerceAtLeast(0f))
            )

            drawContext.canvas.nativeCanvas.apply {
                val paint = android.graphics.Paint().apply {
                    color = onSurfaceVariant.hashCode()
                    textSize = 20f
                    textAlign = android.graphics.Paint.Align.CENTER
                    isAntiAlias = true
                }
                drawText(point.label, x + barWidth / 2, size.height - 8f, paint)
            }
        }
    }
}

@Composable
fun LineChart(
    data: List<StatsViewModel.ChartPoint>,
    modifier: Modifier = Modifier,
    onPointClick: ((StatsViewModel.ChartPoint) -> Unit)? = null
) {
    if (data.isEmpty()) return

    val hasData = data.any { it.count > 0 }
    if (!hasData) {
        Text(
            text = "暂无数据",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
            modifier = modifier.fillMaxWidth().height(200.dp)
        )
        return
    }

    val maxValue = data.maxOf { it.count }.coerceAtLeast(1)
    val primaryColor = MaterialTheme.colorScheme.primary
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(200.dp)
            .pointerInput(data.size) {
                detectTapGestures { offset ->
                    val pad = 40f
                    val chartWidth = size.width - pad * 2
                    val stepX = if (data.size > 1) chartWidth / (data.size - 1) else chartWidth
                    val index = ((offset.x - pad) / stepX).toInt().coerceIn(0, data.size - 1)
                    onPointClick?.invoke(data[index])
                }
            }
    ) {
        val pad = 40f
        val chartWidth = size.width - pad * 2
        val chartHeight = size.height - pad * 2
        val stepX = if (data.size > 1) chartWidth / (data.size - 1) else chartWidth

        // 轴线
        drawLine(
            color = onSurfaceVariant.copy(alpha = 0.3f),
            start = Offset(pad, size.height - pad),
            end = Offset(size.width - pad, size.height - pad),
            strokeWidth = 1f
        )

        val points = data.mapIndexed { index, point ->
            val x = pad + index * stepX
            val y = size.height - pad - (point.count.toFloat() / maxValue) * chartHeight
            Offset(x, y)
        }

        // 画线
        if (points.size >= 2) {
            val path = Path()
            path.moveTo(points[0].x, points[0].y)
            for (i in 1 until points.size) {
                path.lineTo(points[i].x, points[i].y)
            }
            drawPath(
                path = path,
                color = primaryColor,
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )
        }

        // 画点
        points.forEach { point ->
            drawCircle(color = primaryColor, radius = 4.dp.toPx(), center = point)
            drawCircle(color = Color.White, radius = 2.dp.toPx(), center = point)
        }

        // X轴标签
        val labelStep = if (data.size > 15) data.size / 8 else 1
        data.forEachIndexed { index, point ->
            if (index % labelStep == 0 || index == data.size - 1) {
                val x = pad + index * stepX
                drawContext.canvas.nativeCanvas.apply {
                    val paint = android.graphics.Paint().apply {
                        color = onSurfaceVariant.hashCode()
                        textSize = 18f
                        textAlign = android.graphics.Paint.Align.CENTER
                        isAntiAlias = true
                    }
                    drawText(point.label, x, size.height - 8f, paint)
                }
            }
        }
    }
}
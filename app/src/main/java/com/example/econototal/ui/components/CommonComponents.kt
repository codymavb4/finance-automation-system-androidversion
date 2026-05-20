package com.example.econototal.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.econototal.theme.GlassBorder
import com.example.econototal.theme.GlassSurface
import com.example.econototal.theme.NeutralGrey

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(GlassSurface)
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp))
            .padding(20.dp),
        content = content
    )
}

@Composable
fun GradientProgress(
    progress: Float, // 0.0 a 1.0
    modifier: Modifier = Modifier,
    gradient: Brush = Brush.horizontalGradient(listOf(Color(0xFF6366F1), Color(0xFF06B6D4))),
    height: Dp = 10.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(Color(0xFF1E293B)) // Slate 800 track
    ) {
        val cappedProgress = progress.coerceIn(0f, 1f)
        if (cappedProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(cappedProgress)
                    .clip(RoundedCornerShape(height / 2))
                    .background(gradient)
            )
        }
    }
}

@Composable
fun CircularHealthIndicator(
    percentage: Float, // 0.0f a 100.0f
    status: String,
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
    strokeWidth: Dp = 12.dp
) {
    val trackColor = Color(0xFF1E293B)
    val indicatorColor = when {
        percentage >= 20f -> Color(0xFF10B981) // Verde
        percentage >= 10f -> Color(0xFFF59E0B) // Amarillo/Naranja
        else -> Color(0xFFF43F5E) // Rojo
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = Stroke(width = strokeWidth.toPx(), cap = StrokeCap.Round)
            // Draw background track
            drawCircle(
                color = trackColor,
                style = stroke
            )
            // Draw progress arc (start from -90 degrees, which is 12 o'clock)
            val sweepAngle = (percentage.coerceIn(0f, 100f) / 100f) * 360f
            drawArc(
                color = indicatorColor,
                startAngle = -90f,
                sweepAngle = sweepAngle,
                useCenter = false,
                style = stroke
            )
        }
        
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = String.format("%.0f%%", percentage),
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = status,
                color = indicatorColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 1.sp
            )
        }
    }
}

data class DonutChartSegment(
    val category: String,
    val value: Double,
    val color: Color
)

@Composable
fun DonutChart(
    segments: List<DonutChartSegment>,
    centerLabel: String,
    centerValue: String,
    modifier: Modifier = Modifier,
    size: Dp = 160.dp,
    strokeWidth: Dp = 18.dp
) {
    val total = segments.sumOf { it.value }
    val trackColor = Color(0xFF1E293B)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val stroke = Stroke(width = strokeWidth.toPx())
            
            if (total == 0.0) {
                drawCircle(
                    color = trackColor,
                    style = stroke
                )
            } else {
                var startAngle = -90f
                for (segment in segments) {
                    val sweepAngle = ((segment.value / total) * 360f).toFloat()
                    drawArc(
                        color = segment.color,
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = false,
                        style = stroke
                    )
                    startAngle += sweepAngle
                }
            }
        }
        
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerLabel,
                color = NeutralGrey,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = centerValue,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

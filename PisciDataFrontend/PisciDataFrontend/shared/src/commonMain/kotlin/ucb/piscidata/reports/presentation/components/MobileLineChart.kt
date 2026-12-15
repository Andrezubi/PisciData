package ucb.piscidata.reports.presentation.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ucb.piscidata.reports.domain.model.ReportFormatters
import ucb.piscidata.ui.theme.PisciColors
import kotlin.math.max
import kotlin.math.min

data class ChartPoint(
    val label: String,
    val value: Double
)

private const val MIN_POINTS_FOR_CURVE = 2
private const val RANGE_PADDING_RATIO = 0.15

@Composable
fun MobileLineChart(
    points: List<ChartPoint>,
    lineColor: Color,
    unitSuffix: String,
    optimalRange: ClosedFloatingPointRange<Double>? = null,
    emptyHint: String = "Registra al menos 2 mediciones para ver la evolución.",
    modifier: Modifier = Modifier
) {
    if (points.size < MIN_POINTS_FOR_CURVE) {
        Box(
            modifier = modifier.fillMaxWidth().height(92.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyHint,
                fontSize = 12.sp,
                color = PisciColors.SlateHint
            )
        }
        return
    }

    val rawMin = points.minOf { it.value }
    val rawMax = points.maxOf { it.value }
    val baseMin = optimalRange?.let { min(rawMin, it.start) } ?: rawMin
    val baseMax = optimalRange?.let { max(rawMax, it.endInclusive) } ?: rawMax
    val span = (baseMax - baseMin).takeIf { it > 0.0 } ?: 1.0
    val minVal = baseMin - span * RANGE_PADDING_RATIO
    val maxVal = baseMax + span * RANGE_PADDING_RATIO
    val totalSpan = maxVal - minVal

    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Máx ${ReportFormatters.oneDecimal(rawMax)}$unitSuffix",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = PisciColors.SlateMuted
            )
            Text(
                text = "Mín ${ReportFormatters.oneDecimal(rawMin)}$unitSuffix",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = PisciColors.SlateMuted
            )
        }

        Canvas(modifier = Modifier.fillMaxWidth().height(136.dp)) {
            val padH = 12.dp.toPx()
            val padV = 10.dp.toPx()
            val chartW = (size.width - padH * 2f).coerceAtLeast(1f)
            val chartH = (size.height - padV * 2f).coerceAtLeast(1f)

            fun yFor(v: Double): Float {
                val ratio = ((v - minVal) / totalSpan).toFloat().coerceIn(0f, 1f)
                return padV + chartH * (1f - ratio)
            }

            optimalRange?.let { range ->
                val bandTop = yFor(range.endInclusive)
                val bandBottom = yFor(range.start)
                drawRect(
                    color = PisciColors.SuccessEmerald.copy(alpha = 0.10f),
                    topLeft = Offset(padH, bandTop),
                    size = Size(chartW, (bandBottom - bandTop).coerceAtLeast(2f))
                )
            }

            val stepX = chartW / (points.size - 1).coerceAtLeast(1)
            val coords = points.mapIndexed { idx, pt -> Offset(padH + idx * stepX, yFor(pt.value)) }

            val areaPath = Path().apply {
                moveTo(coords.first().x, padV + chartH)
                coords.forEach { lineTo(it.x, it.y) }
                lineTo(coords.last().x, padV + chartH)
                close()
            }
            drawPath(
                path = areaPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.24f), lineColor.copy(alpha = 0.01f)),
                    startY = padV,
                    endY = padV + chartH
                )
            )

            val linePath = Path().apply {
                moveTo(coords.first().x, coords.first().y)
                for (i in 1 until coords.size) lineTo(coords[i].x, coords[i].y)
            }
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            )

            coords.forEachIndexed { idx, pt ->
                val isLast = idx == coords.lastIndex
                drawCircle(color = PisciColors.White, radius = if (isLast) 5.5.dp.toPx() else 3.8.dp.toPx(), center = pt)
                drawCircle(color = lineColor, radius = if (isLast) 3.8.dp.toPx() else 2.5.dp.toPx(), center = pt)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(points.first().label, fontSize = 10.sp, color = PisciColors.SlateHint)
            if (points.size >= 3) {
                Text(points[points.size / 2].label, fontSize = 10.sp, color = PisciColors.SlateHint)
            }
            Text(points.last().label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = PisciColors.SlateSecondary)
        }
    }
}


package kz.qarjyflow.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kz.qarjyflow.domain.CategoryShare
import kz.qarjyflow.domain.MonthlyPoint
import kz.qarjyflow.ui.theme.LocalMoneyColors
import kotlin.math.roundToInt

/** Санат диаграммасына арналған түстер палитрасы. */
val ChartPalette: List<Color> = listOf(
    Color(0xFF0F7B6C),
    Color(0xFFE07A5F),
    Color(0xFF3D5A80),
    Color(0xFFF2CC8F),
    Color(0xFF81B29A),
    Color(0xFFC8553D),
    Color(0xFF6D597A),
    Color(0xFF457B9D)
)

/** Санат бойынша шығыстардың дөңгелек (donut) диаграммасы (Canvas). */
@Composable
fun CategoryPieChart(
    shares: List<CategoryShare>,
    modifier: Modifier = Modifier
) {
    if (shares.isEmpty()) return

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Canvas(modifier = Modifier.size(140.dp)) {
            val strokeWidth = 26.dp.toPx()
            val inset = strokeWidth / 2f
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
            var startAngle = -90f

            shares.forEachIndexed { index, share ->
                val sweep = (share.percent / 100f) * 360f
                val color = ChartPalette[index % ChartPalette.size]
                drawArc(
                    color = color,
                    startAngle = startAngle,
                    sweepAngle = sweep.coerceAtLeast(1f),
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Butt)
                )
                startAngle += sweep
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            shares.take(5).forEachIndexed { index, share ->
                val color = ChartPalette[index % ChartPalette.size]
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(color, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${share.category.label()} (${share.percent.roundToInt()}%)",
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/** Соңғы 6 айдың кіріс/шығыс баған графигі (Canvas). */
@Composable
fun MonthlyBarChart(
    points: List<MonthlyPoint>,
    modifier: Modifier = Modifier
) {
    if (points.isEmpty()) return

    val moneyColors = LocalMoneyColors.current
    val maxVal = points.maxOfOrNull { maxOf(it.income, it.expense) }?.coerceAtLeast(1.0) ?: 1.0
    val gridColor = MaterialTheme.colorScheme.outlineVariant

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .padding(top = 8.dp)
        ) {
            val groupCount = points.size
            val groupWidth = size.width / groupCount
            val barWidth = (groupWidth * 0.28f).coerceAtMost(24.dp.toPx())
            val gap = (barWidth * 0.25f).coerceAtLeast(2.dp.toPx())
            val baseY = size.height

            // Төменгі сызық
            drawLine(
                color = gridColor,
                start = Offset(0f, baseY),
                end = Offset(size.width, baseY),
                strokeWidth = 1.dp.toPx()
            )

            points.forEachIndexed { index, point ->
                val centerX = groupWidth * index + groupWidth / 2f
                val incomeHeight = ((point.income / maxVal) * (size.height - 8.dp.toPx())).toFloat()
                val expenseHeight = ((point.expense / maxVal) * (size.height - 8.dp.toPx())).toFloat()

                if (incomeHeight > 0f) {
                    drawRoundRect(
                        color = moneyColors.income,
                        topLeft = Offset(centerX - gap / 2f - barWidth, baseY - incomeHeight),
                        size = Size(barWidth, incomeHeight),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }
                if (expenseHeight > 0f) {
                    drawRoundRect(
                        color = moneyColors.expense,
                        topLeft = Offset(centerX + gap / 2f, baseY - expenseHeight),
                        size = Size(barWidth, expenseHeight),
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            points.forEach { point ->
                Text(
                    text = point.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

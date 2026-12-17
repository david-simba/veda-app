package com.veda.shared

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoZoomState
import com.patrykandpatrick.vico.core.cartesian.Zoom
import com.patrykandpatrick.vico.compose.common.component.rememberLineComponent
import com.patrykandpatrick.vico.compose.common.component.rememberTextComponent
import com.patrykandpatrick.vico.compose.common.fill
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.core.cartesian.data.columnSeries
import com.patrykandpatrick.vico.core.cartesian.layer.ColumnCartesianLayer
import com.patrykandpatrick.vico.core.common.shape.CorneredShape
import kotlin.math.ceil

/**
 * Gráfica de columnas (Vico). La última columna se resalta con otro color.
 * [labelEvery] controla cada cuántas columnas se muestra una etiqueta del eje X.
 */
@Composable
fun FkColumnChart(
    values: List<Int>,
    labels: List<String>,
    modifier: Modifier = Modifier,
    labelEvery: Int = 1,
    columnWidth: Dp = 16.dp,
    highlightLast: Boolean = true,
    height: Dp = 180.dp,
) {
    // Al cambiar el número de columnas (30 → 7 días) se recrea la gráfica entera, con su productor.
    // Vico no permite sustituir el productor de una gráfica viva.
    key(values.size) { FkColumnChartContent(values, labels, modifier, labelEvery, columnWidth, highlightLast, height) }
}

@Composable
private fun FkColumnChartContent(
    values: List<Int>, labels: List<String>, modifier: Modifier, labelEvery: Int,
    columnWidth: Dp, highlightLast: Boolean, height: Dp,
) {
    val producer = remember { CartesianChartModelProducer() }
    LaunchedEffect(values, highlightLast) {
        producer.runTransaction {
            columnSeries {
                series(values.mapIndexed { i, v -> if (highlightLast && i == values.lastIndex) 0 else v })
                series(values.mapIndexed { i, v -> if (highlightLast && i == values.lastIndex) v else 0 })
            }
        }
    }
    val shape = CorneredShape.rounded(topLeftPercent = 40, topRightPercent = 40)
    val soft = rememberLineComponent(fill = fill(Fk.Border2), thickness = columnWidth, shape = shape)
    val strong = rememberLineComponent(fill = fill(Fk.Accent), thickness = columnWidth, shape = shape)
    val grid = rememberLineComponent(fill = fill(Fk.Border), thickness = 1.dp)
    val labelStyle = rememberTextComponent(color = Fk.TextSoft)
    val step = ceil(((values.maxOrNull() ?: 0).coerceAtLeast(3)) / 3.0).coerceAtLeast(1.0)

    CartesianChartHost(
        chart = rememberCartesianChart(
            rememberColumnCartesianLayer(
                columnProvider = ColumnCartesianLayer.ColumnProvider.series(if (highlightLast) soft else strong, strong),
                mergeMode = { ColumnCartesianLayer.MergeMode.Stacked },
            ),
            startAxis = VerticalAxis.rememberStart(
                label = labelStyle, line = null, tick = null, guideline = grid,
                valueFormatter = CartesianValueFormatter { _, v, _ -> v.toInt().toString() },
                itemPlacer = remember(step) { VerticalAxis.ItemPlacer.step({ step }) },
            ),
            bottomAxis = HorizontalAxis.rememberBottom(
                label = labelStyle, line = null, tick = null, guideline = null,
                valueFormatter = CartesianValueFormatter { _, x, _ -> labels.getOrNull(x.toInt()) ?: x.toInt().toString() /* Vico no admite texto vacío */ },
                itemPlacer = remember(labelEvery) { HorizontalAxis.ItemPlacer.aligned({ labelEvery }) },
            ),
        ),
        modelProducer = producer,
        scrollState = rememberVicoScrollState(scrollEnabled = false),
        zoomState = rememberVicoZoomState(zoomEnabled = false, initialZoom = remember { Zoom.Content }),
        modifier = modifier.fillMaxWidth().height(height),
    )
}

package com.example.lab7_autorotatemanager.presentation.analytics.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.lab7_autorotatemanager.domain.model.HistoryRecord
import com.example.lab7_autorotatemanager.presentation.theme.AppTheme
import com.example.lab7_autorotatemanager.presentation.theme.PreviewSurface
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.LimitLine
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.ValueFormatter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Line chart (MPAndroidChart) inside Compose via AndroidView.
 * X: record time, Y: tilt angle 0..180°. Red dots mark alarm triggers, the dashed line is the threshold.
 */
@Composable
fun SensorLineChart(
    points: List<HistoryRecord>,
    threshold: Float,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary.toArgb()
    val textColor = MaterialTheme.colorScheme.onSurface.toArgb()
    val alarmColor = AppTheme.status.critical.toArgb()

    AndroidView(
        modifier = modifier,
        factory = { context -> LineChart(context).also { setupChart(it, textColor) } },
        update = { chart -> renderChart(chart, points, threshold, lineColor, alarmColor) }
    )
}

/** One-time chart styling. */
private fun setupChart(chart: LineChart, textColor: Int) {
    chart.description.isEnabled = false
    chart.legend.isEnabled = false
    chart.setNoDataText("Немає даних — покрутіть пристрій")
    chart.setTouchEnabled(true)
    chart.setScaleEnabled(false)
    chart.setPinchZoom(false)
    chart.axisRight.isEnabled = false

    chart.axisLeft.axisMinimum = 0f
    chart.axisLeft.axisMaximum = 180f
    chart.axisLeft.granularity = 30f
    chart.axisLeft.textColor = textColor

    chart.xAxis.position = XAxis.XAxisPosition.BOTTOM
    chart.xAxis.setDrawGridLines(false)
    chart.xAxis.granularity = 1f
    chart.xAxis.setLabelCount(4, false)
    chart.xAxis.textColor = textColor
}

/** Rebuilds chart data from the current records. */
private fun renderChart(chart: LineChart, points: List<HistoryRecord>, threshold: Float, lineColor: Int, alarmColor: Int) {
    // Threshold as a dashed horizontal line
    chart.axisLeft.removeAllLimitLines()
    chart.axisLeft.addLimitLine(LimitLine(threshold, "Поріг ${threshold.toInt()}°").apply {
        setLineColor(alarmColor)
        setLineWidth(1.5f)
        enableDashedLine(12f, 8f, 0f)
        setTextColor(alarmColor)
        setTextSize(10f)
    })

    if (points.isEmpty()) {
        chart.clear()   // shows setNoDataText
        return
    }

    // Float can't hold epoch ms precisely, so X is seconds since the first point
    val base = points.first().timestamp
    val entries = points.map { Entry((it.timestamp - base) / 1000f, it.tilt) }

    val dataSet = LineDataSet(entries, "Нахил, °").apply {
        setColor(lineColor)
        setLineWidth(2f)
        setDrawValues(false)
        setMode(LineDataSet.Mode.LINEAR)
        setDrawCircles(true)
        setDrawCircleHole(false)
        setCircleRadius(3f)
        setCircleColors(points.map { if (it.actionTriggered) alarmColor else lineColor })
        setDrawFilled(true)
        setFillColor(lineColor)
        setFillAlpha(40)
        setHighlightEnabled(false)
    }

    val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)
    chart.xAxis.setValueFormatter(object : ValueFormatter() {
        override fun getFormattedValue(value: Float): String =
            timeFormat.format(Date(base + (value * 1000f).toLong()))
    })

    chart.setData(LineData(dataSet))
    chart.notifyDataSetChanged()
    chart.invalidate()   // redraw without animation
}

@PreviewLightDark
@Composable
private fun SensorLineChartPreview() = PreviewSurface {
    SensorLineChart(
        points = listOf(
            HistoryRecord(1, 0L, 10f, "PORTRAIT", "STILL", actionTriggered = false, synced = true),
            HistoryRecord(2, 5_000L, 70f, "PORTRAIT", "ANOMALY", actionTriggered = true, synced = false)
        ),
        threshold = 60f,
        modifier = Modifier.fillMaxWidth().height(200.dp)
    )
}

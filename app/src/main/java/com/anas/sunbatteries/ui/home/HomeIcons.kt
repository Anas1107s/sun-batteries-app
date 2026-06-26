package com.anas.sunbatteries.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun HomeBatteryIcon(modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier = modifier.size(28.dp)) {
        val strokeWidth = 2.dp.toPx()
        // Cap
        drawRect(
            color = color,
            topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.35f, 0f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.3f, size.height * 0.08f)
        )
        // Main body
        drawRoundRect(
            color = color,
            topLeft = androidx.compose.ui.geometry.Offset(0f, size.height * 0.1f),
            size = androidx.compose.ui.geometry.Size(size.width, size.height * 0.9f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()),
            style = Stroke(width = strokeWidth)
        )
        // Charge indicator lines
        drawRect(
            color = color,
            topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.22f, size.height * 0.3f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.56f, size.height * 0.08f)
        )
        drawRect(
            color = color,
            topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.22f, size.height * 0.5f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.56f, size.height * 0.08f)
        )
        drawRect(
            color = color,
            topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.22f, size.height * 0.7f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.56f, size.height * 0.08f)
        )
    }
}

@Composable
fun InverterIcon(modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier = modifier.size(28.dp)) {
        val strokeWidth = 2.dp.toPx()
        drawRoundRect(
            color = color,
            size = size,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()),
            style = Stroke(width = strokeWidth)
        )
        // Screen
        drawRect(
            color = color,
            topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.15f, size.height * 0.2f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.45f, size.height * 0.3f),
            style = Stroke(width = 1.dp.toPx())
        )
        // Indicators
        drawCircle(
            color = color,
            radius = size.width * 0.06f,
            center = androidx.compose.ui.geometry.Offset(size.width * 0.78f, size.height * 0.28f),
            style = Stroke(width = 1.dp.toPx())
        )
        drawCircle(
            color = color,
            radius = size.width * 0.06f,
            center = androidx.compose.ui.geometry.Offset(size.width * 0.78f, size.height * 0.48f),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

@Composable
fun LiIonBatteriesIcon(modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier = modifier.size(28.dp)) {
        val strokeWidth = 1.5.dp.toPx()
        val cellWidth = size.width * 0.25f
        val cellHeight = size.height * 0.8f
        for (i in 0..2) {
            val xOffset = i * (cellWidth + size.width * 0.1f)
            // Cap
            drawRect(
                color = color,
                topLeft = androidx.compose.ui.geometry.Offset(xOffset + cellWidth * 0.3f, 0f),
                size = androidx.compose.ui.geometry.Size(cellWidth * 0.4f, size.height * 0.08f)
            )
            // Body
            drawRoundRect(
                color = color,
                topLeft = androidx.compose.ui.geometry.Offset(xOffset, size.height * 0.1f),
                size = androidx.compose.ui.geometry.Size(cellWidth, cellHeight),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()),
                style = Stroke(width = strokeWidth)
            )
        }
    }
}

@Composable
fun WaterFilterIcon(modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier = modifier.size(28.dp)) {
        val strokeWidth = 2.dp.toPx()
        drawRoundRect(
            color = color,
            topLeft = androidx.compose.ui.geometry.Offset(size.width * 0.25f, 0f),
            size = androidx.compose.ui.geometry.Size(size.width * 0.5f, size.height * 0.95f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()),
            style = Stroke(width = strokeWidth)
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width * 0.25f, size.height * 0.3f),
            end = androidx.compose.ui.geometry.Offset(size.width * 0.75f, size.height * 0.3f),
            strokeWidth = 1.5.dp.toPx()
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width * 0.25f, size.height * 0.5f),
            end = androidx.compose.ui.geometry.Offset(size.width * 0.75f, size.height * 0.5f),
            strokeWidth = 1.5.dp.toPx()
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width * 0.25f, size.height * 0.7f),
            end = androidx.compose.ui.geometry.Offset(size.width * 0.75f, size.height * 0.7f),
            strokeWidth = 1.5.dp.toPx()
        )
    }
}

@Composable
fun SolarIcon(modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier = modifier.size(28.dp)) {
        val strokeWidth = 2.dp.toPx()
        drawRoundRect(
            color = color,
            size = size,
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()),
            style = Stroke(width = strokeWidth)
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(0f, size.height * 0.5f),
            end = androidx.compose.ui.geometry.Offset(size.width, size.height * 0.5f),
            strokeWidth = 1.5.dp.toPx()
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width * 0.33f, 0f),
            end = androidx.compose.ui.geometry.Offset(size.width * 0.33f, size.height),
            strokeWidth = 1.5.dp.toPx()
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width * 0.66f, 0f),
            end = androidx.compose.ui.geometry.Offset(size.width * 0.66f, size.height),
            strokeWidth = 1.5.dp.toPx()
        )
    }
}

@Composable
fun OtherIcon(modifier: Modifier = Modifier, color: Color = Color.White) {
    Canvas(modifier = modifier.size(28.dp)) {
        val strokeWidth = 2.dp.toPx()
        drawRect(
            color = color,
            topLeft = androidx.compose.ui.geometry.Offset(0f, size.height * 0.15f),
            size = androidx.compose.ui.geometry.Size(size.width, size.height * 0.7f),
            style = Stroke(width = strokeWidth)
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.15f),
            end = androidx.compose.ui.geometry.Offset(size.width * 0.5f, size.height * 0.5f),
            strokeWidth = 1.5.dp.toPx()
        )
        drawLine(
            color = color,
            start = androidx.compose.ui.geometry.Offset(0f, size.height * 0.5f),
            end = androidx.compose.ui.geometry.Offset(size.width, size.height * 0.5f),
            strokeWidth = 1.5.dp.toPx()
        )
    }
}

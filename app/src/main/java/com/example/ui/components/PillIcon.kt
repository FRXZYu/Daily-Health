package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.PillColor
import com.example.data.model.PillShape

@Composable
fun PillIcon(
    color: PillColor,
    forma: PillShape,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp
) {
    val description = "Pastilla ${forma.etiqueta.lowercase()} color ${color.etiqueta.lowercase()}"
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = description }
    ) {
        val w = this.size.width
        val h = this.size.height
        val strokeWidth = (w * 0.06f).coerceAtLeast(2f)
        val stroke = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        val highlight = Color.White.copy(alpha = 0.45f)

        when (forma) {
            PillShape.REDONDA -> {
                val radius = minOf(w, h) * 0.40f
                val center = Offset(w / 2f, h / 2f)
                drawCircle(color = color.color, radius = radius, center = center)
                // Línea divisoria sutil de tableta
                drawLine(
                    color = color.borde.copy(alpha = 0.55f),
                    start = Offset(center.x - radius * 0.72f, center.y),
                    end = Offset(center.x + radius * 0.72f, center.y),
                    strokeWidth = strokeWidth * 0.75f,
                    cap = StrokeCap.Round
                )
                drawCircle(
                    color = color.borde,
                    radius = radius,
                    center = center,
                    style = stroke
                )
                drawArc(
                    color = highlight,
                    startAngle = 205f,
                    sweepAngle = 70f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius * 0.68f, center.y - radius * 0.68f),
                    size = Size(radius * 1.36f, radius * 1.36f),
                    style = Stroke(width = strokeWidth * 0.9f, cap = StrokeCap.Round)
                )
            }

            PillShape.OVALADA -> {
                rotate(degrees = -22f) {
                    val ovalW = w * 0.80f
                    val ovalH = h * 0.46f
                    val topLeft = Offset((w - ovalW) / 2f, (h - ovalH) / 2f)
                    val rectSize = Size(ovalW, ovalH)
                    drawOval(color = color.color, topLeft = topLeft, size = rectSize)
                    drawLine(
                        color = color.borde.copy(alpha = 0.5f),
                        start = Offset(w / 2f, topLeft.y + strokeWidth),
                        end = Offset(w / 2f, topLeft.y + ovalH - strokeWidth),
                        strokeWidth = strokeWidth * 0.75f,
                        cap = StrokeCap.Round
                    )
                    drawOval(color = color.borde, topLeft = topLeft, size = rectSize, style = stroke)
                    drawLine(
                        color = highlight,
                        start = Offset(topLeft.x + ovalW * 0.22f, topLeft.y + ovalH * 0.28f),
                        end = Offset(topLeft.x + ovalW * 0.45f, topLeft.y + ovalH * 0.22f),
                        strokeWidth = strokeWidth * 1.1f,
                        cap = StrokeCap.Round
                    )
                }
            }

            PillShape.CAPSULA_BICOLOR -> {
                rotate(degrees = -35f) {
                    val capW = w * 0.82f
                    val capH = h * 0.42f
                    val left = (w - capW) / 2f
                    val top = (h - capH) / 2f
                    val corner = CornerRadius(capH / 2f, capH / 2f)
                    val capsulePath = Path().apply {
                        addRoundRect(
                            androidx.compose.ui.geometry.RoundRect(
                                rect = Rect(left, top, left + capW, top + capH),
                                cornerRadius = corner
                            )
                        )
                    }
                    clipPath(capsulePath) {
                        drawRect(
                            color = color.color,
                            topLeft = Offset(left, top),
                            size = Size(capW / 2f + 1f, capH)
                        )
                        drawRect(
                            color = color.secondaryColor,
                            topLeft = Offset(w / 2f, top),
                            size = Size(capW / 2f + 1f, capH)
                        )
                    }
                    drawLine(
                        color = color.borde.copy(alpha = 0.7f),
                        start = Offset(w / 2f, top),
                        end = Offset(w / 2f, top + capH),
                        strokeWidth = strokeWidth * 0.75f
                    )
                    drawRoundRect(
                        color = color.borde,
                        topLeft = Offset(left, top),
                        size = Size(capW, capH),
                        cornerRadius = corner,
                        style = stroke
                    )
                    drawLine(
                        color = highlight,
                        start = Offset(left + capW * 0.18f, top + capH * 0.27f),
                        end = Offset(left + capW * 0.42f, top + capH * 0.27f),
                        strokeWidth = strokeWidth * 1.1f,
                        cap = StrokeCap.Round
                    )
                }
            }

            PillShape.CUADRADA -> {
                val side = minOf(w, h) * 0.68f
                val topLeft = Offset((w - side) / 2f, (h - side) / 2f)
                val corner = CornerRadius(side * 0.24f, side * 0.24f)
                drawRoundRect(
                    color = color.color,
                    topLeft = topLeft,
                    size = Size(side, side),
                    cornerRadius = corner
                )
                drawLine(
                    color = color.borde.copy(alpha = 0.45f),
                    start = Offset(topLeft.x + side * 0.20f, h / 2f),
                    end = Offset(topLeft.x + side * 0.80f, h / 2f),
                    strokeWidth = strokeWidth * 0.75f,
                    cap = StrokeCap.Round
                )
                drawRoundRect(
                    color = color.borde,
                    topLeft = topLeft,
                    size = Size(side, side),
                    cornerRadius = corner,
                    style = stroke
                )
            }

            PillShape.GOTA -> {
                val path = Path().apply {
                    moveTo(w * 0.5f, h * 0.10f)
                    cubicTo(
                        w * 0.76f, h * 0.40f,
                        w * 0.84f, h * 0.62f,
                        w * 0.5f, h * 0.88f
                    )
                    cubicTo(
                        w * 0.16f, h * 0.62f,
                        w * 0.24f, h * 0.40f,
                        w * 0.5f, h * 0.10f
                    )
                    close()
                }
                drawPath(path = path, color = color.color)
                drawPath(path = path, color = color.borde, style = stroke)
                drawLine(
                    color = highlight,
                    start = Offset(w * 0.39f, h * 0.55f),
                    end = Offset(w * 0.36f, h * 0.42f),
                    strokeWidth = strokeWidth * 1.1f,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}

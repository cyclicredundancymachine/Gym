package com.petegym.companion.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

/** Small native line icons; tab text supplies their accessible names. */
@Composable internal fun NavigationSymbol(name: String) {
    val color = LocalContentColor.current
    Canvas(Modifier.size(26.dp)) {
        fun point(x: Float, y: Float) = Offset(size.width * x / 24, size.height * y / 24)
        val stroke = size.width / 11
        fun line(x: Float, y: Float, a: Float, b: Float) = drawLine(color, point(x, y), point(a, b), stroke, StrokeCap.Round)
        when (name) {
            "Workout" -> {
                line(7f, 12f, 17f, 12f)
                line(5f, 6f, 5f, 18f); line(2f, 9f, 2f, 15f)
                line(19f, 6f, 19f, 18f); line(22f, 9f, 22f, 15f)
            }
            "Gym" -> {
                val p = Path().apply {
                    moveTo(size.width * .12f, size.height * .88f)
                    lineTo(size.width * .12f, size.height * .35f)
                    lineTo(size.width * .5f, size.height * .1f)
                    lineTo(size.width * .88f, size.height * .35f)
                    lineTo(size.width * .88f, size.height * .88f); close()
                }
                drawPath(p, color, style = Stroke(stroke))
                line(10f, 21f, 10f, 15f); line(14f, 21f, 14f, 15f)
                line(8f, 9f, 8f, 10f); line(16f, 9f, 16f, 10f)
            }
            else -> {
                val p = Path().apply {
                    val points = listOf(12f to 2f, 15f to 9f, 22f to 12f, 15f to 15f, 12f to 22f, 9f to 15f, 2f to 12f, 9f to 9f)
                    points.forEachIndexed { i, (x, y) -> val v = point(x, y); if (i == 0) moveTo(v.x, v.y) else lineTo(v.x, v.y) }; close()
                }
                drawPath(p, color, style = Stroke(stroke))
            }
        }
    }
}

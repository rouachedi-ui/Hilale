package com.rouachedi.hilal

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

/** نجمة ثمانية (الخاتم السليماني) */
fun starPath(cx: Float, cy: Float, r: Float, inner: Float = 0.55f): Path = Path().apply {
    for (i in 0 until 16) {
        val rad = if (i % 2 == 0) r else r * inner
        val a = Math.toRadians(i * 22.5 - 90.0)
        val x = cx + (rad * cos(a)).toFloat()
        val y = cy + (rad * sin(a)).toFloat()
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

/** شبكة زليج من النجوم المتداخلة كخلفية */
fun Modifier.zellige(color: Color, stepDp: Float = 56f): Modifier = drawBehind {
    val s = stepDp.dp.toPx()
    var row = 0
    var y = 0f
    while (y < size.height + s) {
        var x = if (row % 2 == 0) 0f else s / 2
        while (x < size.width + s) {
            drawPath(starPath(x, y, s * 0.3f), color, style = Stroke(width = 1.5f))
            x += s
        }
        y += s / 2
        row++
    }
}

@Composable
fun StarIcon(size: Dp, color: Color) {
    Canvas(Modifier.size(size)) {
        val r = this.size.minDimension / 2
        drawPath(starPath(r, r, r), color)
    }
}

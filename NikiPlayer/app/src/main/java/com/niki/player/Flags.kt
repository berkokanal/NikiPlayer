package com.niki.player

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private fun DrawScope.poly(pts: List<Pair<Float, Float>>, color: Color, sx: Float, sy: Float) {
    val path = Path()
    pts.forEachIndexed { i, (x, y) ->
        if (i == 0) path.moveTo(x * sx, y * sy) else path.lineTo(x * sx, y * sy)
    }
    path.close()
    drawPath(path, color)
}

private fun DrawScope.star(cx: Float, cy: Float, r: Float, color: Color) {
    val path = Path()
    for (k in 0 until 10) {
        val ang = (-90.0 + 36.0 * k) * PI / 180.0
        val rr = if (k % 2 == 0) r else r * 0.4f
        val x = cx + (rr * cos(ang)).toFloat()
        val y = cy + (rr * sin(ang)).toFloat()
        if (k == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color)
}

@Composable
fun AlbanianFlag(modifier: Modifier = Modifier) {
    Canvas(modifier.aspectRatio(10f / 7f).clip(RoundedCornerShape(4.dp))) {
        val sx = size.width / 100f
        val sy = size.height / 70f
        val black = Color(0xFF111111)
        drawRect(AlbRed)
        val wing = listOf(
            46f to 28f, 30f to 19f, 16f to 17f, 6f to 23f, 13f to 26f, 5f to 32f,
            13f to 34f, 9f to 42f, 19f to 42f, 17f to 50f, 30f to 46f, 46f to 44f
        )
        poly(wing, black, sx, sy)
        poly(wing.map { (100f - it.first) to it.second }, black, sx, sy)
        poly(listOf(44f to 25f, 56f to 25f, 59f to 42f, 55f to 58f, 45f to 58f, 41f to 42f), black, sx, sy)
        poly(listOf(45f to 56f, 55f to 56f, 50f to 66f), black, sx, sy)
        drawCircle(black, 5f * sx, Offset(43f * sx, 21f * sy))
        drawCircle(black, 5f * sx, Offset(57f * sx, 21f * sy))
        poly(listOf(38f to 20f, 32f to 23f, 39f to 25f), black, sx, sy)
        poly(listOf(62f to 20f, 68f to 23f, 61f to 25f), black, sx, sy)
    }
}

@Composable
fun KosovoFlag(modifier: Modifier = Modifier) {
    Canvas(modifier.aspectRatio(10f / 7f).clip(RoundedCornerShape(4.dp))) {
        val sx = size.width / 100f
        val sy = size.height / 70f
        drawRect(KosBlue)
        poly(
            listOf(
                34f to 38f, 38f to 31f, 44f to 27f, 48f to 23f, 54f to 22f, 59f to 25f,
                64f to 27f, 67f to 32f, 64f to 37f, 66f to 42f, 61f to 46f, 58f to 52f,
                52f to 49f, 46f to 53f, 40f to 49f, 35f to 44f
            ), Gold, sx, sy
        )
        for (i in 0 until 6) {
            val d = i - 2.5f
            star((25f + 10f * i) * sx, (9f + d * d * 0.7f) * sy, 3.4f * sx, Color.White)
        }
    }
}

@Composable
fun TvLogo(modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val s = size.width / 120f
        val gold = Gold
        drawLine(gold, Offset(60f * s, 24f * s), Offset(40f * s, 4f * s), 3f * s)
        drawLine(gold, Offset(60f * s, 24f * s), Offset(80f * s, 4f * s), 3f * s)
        drawRoundRect(Color(0xFF1C1C24), Offset(4f * s, 22f * s), Size(112f * s, 72f * s), CornerRadius(12f * s))
        drawRoundRect(gold, Offset(4f * s, 22f * s), Size(112f * s, 72f * s), CornerRadius(12f * s), Stroke(3f * s))
        drawRoundRect(KosBlue, Offset(12f * s, 30f * s), Size(80f * s, 56f * s), CornerRadius(6f * s))
        for (i in 0 until 6) {
            val d = i - 2.5f
            star((24f + 10.4f * i) * s, (38f + d * d * 0.5f) * s, 3.2f * s, Color.White)
        }
        val tri = Path().apply {
            moveTo(44f * s, 48f * s); lineTo(44f * s, 76f * s); lineTo(68f * s, 62f * s); close()
        }
        drawPath(tri, gold)
        drawCircle(Color.White, 4f * s, Offset(104f * s, 46f * s))
        drawCircle(Color.White, 4f * s, Offset(104f * s, 64f * s))
        drawRect(AlbRed, Offset(98f * s, 76f * s), Size(12f * s, 4f * s))
    }
}

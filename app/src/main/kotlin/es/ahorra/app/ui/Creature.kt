package es.ahorra.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.unit.Dp
import es.ahorra.core.Element
import es.ahorra.core.Pets
import es.ahorra.core.Species

/**
 * Criaturas de Ahorra, dibujadas por código. Cada especie combina un cuerpo, un tipo de orejas/cuernos, una cola,
 * un dibujo en la piel y unas alas propias con los adornos de su elemento; las tres fases (cría, joven, adulta)
 * crecen dentro de la MISMA especie: la cría es redonda y de ojos grandes, la joven gana orejas, cola y adorno, y
 * la adulta añade alas, cejas y destellos. No hay dos especies iguales y ninguna copia a un personaje existente.
 */
private class Palette(val base: Color, val light: Color, val dark: Color, val accent: Color)

private fun paletteOf(element: Element): Palette = when (element) {
    Element.FIRE -> Palette(Color(0xFFF2784B), Color(0xFFFFB690), Color(0xFFC24A22), Color(0xFFFFD166))
    Element.WATER -> Palette(Color(0xFF4DA8E8), Color(0xFFA4D8FA), Color(0xFF2A71B8), Color(0xFFC9F2FF))
    Element.PLANT -> Palette(Color(0xFF6CC070), Color(0xFFBDEBA6), Color(0xFF3C8D4A), Color(0xFFF6E27A))
    Element.EARTH -> Palette(Color(0xFFB98A5E), Color(0xFFE5C49C), Color(0xFF84603B), Color(0xFFEBD27A))
    Element.AIR -> Palette(Color(0xFFA8B8F0), Color(0xFFDDE4FF), Color(0xFF6F7FC4), Color(0xFFFFFFFF))
    Element.ELECTRIC -> Palette(Color(0xFFF5C84B), Color(0xFFFFEBA8), Color(0xFFC9962A), Color(0xFFFFF7CF))
    Element.ICE -> Palette(Color(0xFF9BDDF2), Color(0xFFE8F9FF), Color(0xFF5FB0D0), Color(0xFFFFFFFF))
    Element.LIGHT -> Palette(Color(0xFFFFE08A), Color(0xFFFFF7DA), Color(0xFFE0B040), Color(0xFFFFFFFF))
    Element.SHADOW -> Palette(Color(0xFF7A63B8), Color(0xFFB9A9E4), Color(0xFF4A3A82), Color(0xFFE98BFF))
}

private val Ink = Color(0xFF2B1A10)

private fun DrawScope.oval(brush: Brush, cx: Float, cy: Float, rx: Float, ry: Float) =
    drawOval(brush, Offset(cx - rx, cy - ry), Size(rx * 2f, ry * 2f))

private fun DrawScope.oval(color: Color, cx: Float, cy: Float, rx: Float, ry: Float) =
    drawOval(color, Offset(cx - rx, cy - ry), Size(rx * 2f, ry * 2f))

private fun volume(p: Palette, cx: Float, cy: Float, r: Float): Brush =
    Brush.radialGradient(listOf(p.light, p.base, p.dark), Offset(cx - r * 0.30f, cy - r * 0.40f), r * 1.7f)

/** Dibuja la criatura en un cuadrado de [size]; [silhouette] la deja como sombra sin descubrir. */
fun DrawScope.drawCreature(species: Species, stage: Int, silhouette: Boolean = false) {
    val index = Pets.all.indexOfFirst { it.id == species.id }.coerceAtLeast(0)
    val shade = Color(0xFF3A1C0C).copy(alpha = 0.32f)
    val pal = if (silhouette) Palette(shade, shade, shade, shade) else paletteOf(species.element)
    val st = stage.coerceIn(0, 2)
    val body = index % 4
    val ears = (index / 2) % 5
    val tail = (index / 3) % 4
    val pattern = (index / 5) % 3
    val wings = (index / 4) % 3
    val grow = when (st) { 0 -> 0.90f; 1 -> 0.99f; else -> 1.07f }
    val rx = (when (body) { 0 -> 24f; 1 -> 19f; 2 -> 29f; else -> 22f }) * grow
    val ry = (when (body) { 0 -> 21f; 1 -> 26f; 2 -> 18f; else -> 23f }) * grow
    val cy = 90f - ry
    val hr = when (st) { 0 -> 24f; 1 -> 21f; else -> 20f }
    val hy = cy - ry + hr * 0.30f

    scale(scale = size.minDimension / 100f, pivot = Offset.Zero) {
        // Sombra de contacto.
        oval(Color(0xFF3A1C0C).copy(alpha = 0.16f), 50f, 91f, rx * 1.05f, 3.6f)

        // Alas (crías: sin alas; jóvenes: brotes; adultas: completas).
        val ws = when (st) { 0 -> 0f; 1 -> 0.55f; else -> 1f }
        if (ws > 0f) {
            for (side in listOf(-1f, 1f)) {
                val wc = if (silhouette) pal.base else pal.accent.copy(alpha = 0.78f)
                when (wings) {
                    0 -> for (k in 0..2) {
                        rotate(side * (28f + k * 17f), Offset(50f + side * 12f, cy - ry * 0.2f)) {
                            oval(wc, 50f + side * 12f, cy - ry * 0.2f - 14f * ws, 4.6f, 14f * ws)
                        }
                    }
                    1 -> {
                        val bat = Path().apply {
                            moveTo(50f + side * 12f, cy - ry * 0.3f)
                            lineTo(50f + side * 44f * ws, cy - ry * 0.3f - 26f * ws)
                            lineTo(50f + side * 37f * ws, cy - ry * 0.3f - 8f * ws)
                            lineTo(50f + side * 33f * ws, cy - ry * 0.3f - 12f * ws)
                            lineTo(50f + side * 27f * ws, cy + ry * 0.1f)
                            close()
                        }
                        drawPath(bat, if (silhouette) pal.base else pal.dark.copy(alpha = 0.92f))
                    }
                    else -> {
                        oval(wc, 50f + side * 27f * ws, cy - ry * 0.55f - 8f * ws, 10f * ws, 17f * ws)
                        oval(wc, 50f + side * 22f * ws, cy + ry * 0.05f, 7f * ws, 11f * ws)
                    }
                }
            }
        }

        // Cola.
        val tx = 50f + rx * 0.85f
        val ty = cy + ry * 0.35f
        when (tail) {
            0 -> {
                val curl = Path().apply {
                    moveTo(tx - 6f, ty)
                    cubicTo(tx + 16f, ty + 6f, tx + 22f, ty - 14f, tx + 10f, ty - 24f)
                }
                drawPath(curl, pal.base, style = Stroke(width = 7f * grow, cap = StrokeCap.Round))
                if (st >= 1) drawCircle(pal.accent, 4.4f, Offset(tx + 10f, ty - 24f))
            }
            1 -> oval(volume(pal, tx + 8f, ty - 2f, 12f * grow), tx + 8f, ty - 2f, 11f * grow, 11f * grow)
            2 -> drawPath(
                Path().apply { moveTo(tx - 6f, ty - 6f); lineTo(tx + 24f, ty - 16f); lineTo(tx + 2f, ty + 10f); close() },
                pal.dark,
            )
            else -> drawPath(
                Path().apply {
                    moveTo(tx - 6f, ty + 2f)
                    quadraticTo(tx + 24f, ty - 14f, tx + 20f, ty + 14f)
                    quadraticTo(tx + 6f, ty + 14f, tx - 6f, ty + 6f)
                    close()
                },
                pal.base,
            )
        }

        // Cuerpo, vientre y dibujo de la piel.
        oval(volume(pal, 50f, cy, rx), 50f, cy, rx, ry)
        if (!silhouette) oval(pal.light.copy(alpha = 0.85f), 50f, cy + ry * 0.22f, rx * 0.58f, ry * 0.62f)
        if (!silhouette && pattern != 0) {
            val clip = Path().apply { addOval(Rect(50f - rx, cy - ry, 50f + rx, cy + ry)) }
            clipPath(clip) {
                if (pattern == 1) {
                    for (k in 0..2) {
                        val x = 50f - rx * 0.62f + k * rx * 0.62f
                        drawLine(pal.dark.copy(alpha = 0.34f), Offset(x, cy - ry), Offset(x + 5f, cy + ry * 0.15f), strokeWidth = 4.5f, cap = StrokeCap.Round)
                    }
                } else {
                    listOf(-0.55f to -0.25f, 0.5f to -0.35f, 0.7f to 0.15f, -0.7f to 0.2f).forEach { (dx, dy) ->
                        drawCircle(pal.dark.copy(alpha = 0.30f), 3.8f, Offset(50f + rx * dx, cy + ry * dy))
                    }
                }
            }
        }
        // Patas.
        oval(pal.dark, 50f - rx * 0.50f, 89f, 8.4f * grow, 4.6f)
        oval(pal.dark, 50f + rx * 0.50f, 89f, 8.4f * grow, 4.6f)

        // Orejas / cuernos (detrás de la cabeza).
        val es = when (st) { 0 -> 0.65f; 1 -> 0.95f; else -> 1.2f }
        if (ears != 0) {
            for (side in listOf(-1f, 1f)) {
                val ex = 50f + side * hr * 0.72f
                val ey = hy - hr * 0.62f
                when (ears) {
                    1 -> drawPath(
                        Path().apply {
                            moveTo(50f + side * hr * 0.30f, hy - hr * 0.85f)
                            lineTo(50f + side * hr * 0.80f, hy - hr * 1.38f * es)
                            lineTo(50f + side * hr * 1.0f, hy - hr * 0.30f)
                            close()
                        },
                        pal.base,
                    )
                    2 -> {
                        drawCircle(pal.base, hr * 0.31f * es + 1f, Offset(ex, ey))
                        if (!silhouette) drawCircle(pal.light, hr * 0.17f * es + 0.5f, Offset(ex, ey))
                    }
                    3 -> rotate(side * 16f, Offset(ex, ey + 4f)) {
                        oval(pal.base, ex, ey - 8f * es, 5.2f, 15f * es)
                        if (!silhouette) oval(pal.light, ex, ey - 8f * es, 2.4f, 10f * es)
                    }
                    else -> drawPath(
                        Path().apply {
                            moveTo(50f + side * hr * 0.28f, hy - hr * 0.80f)
                            quadraticTo(50f + side * hr * 1.05f, hy - hr * 1.0f * es, 50f + side * hr * 0.78f, hy - hr * 1.62f * es)
                            quadraticTo(50f + side * hr * 0.62f, hy - hr * 1.0f, 50f + side * hr * 0.58f, hy - hr * 0.62f)
                            close()
                        },
                        pal.accent,
                    )
                }
            }
        }

        // Cabeza.
        oval(volume(pal, 50f, hy, hr), 50f, hy, hr, hr * 0.94f)

        // Cara.
        if (!silhouette) {
            val eyeR = hr * (if (st == 0) 0.20f else 0.17f)
            val glowing = species.element == Element.SHADOW || species.element == Element.ELECTRIC
            for (side in listOf(-1f, 1f)) {
                val ex = 50f + side * hr * 0.40f
                val ey = hy + hr * 0.06f
                oval(Color.White, ex, ey, eyeR, eyeR * 1.15f)
                drawCircle(if (glowing) pal.dark else Ink, eyeR * 0.68f, Offset(ex + side * -0.4f, ey + 0.4f))
                drawCircle(Color.White, eyeR * 0.26f, Offset(ex - 1.1f, ey - eyeR * 0.45f))
                drawCircle(Color(0xFFFF8A80).copy(alpha = 0.42f), hr * 0.13f, Offset(50f + side * hr * 0.66f, hy + hr * 0.46f))
                if (st == 2) {
                    drawLine(Ink, Offset(ex - side * eyeR * 1.1f, ey - eyeR * 1.7f), Offset(ex + side * eyeR * 1.1f, ey - eyeR * 1.15f), strokeWidth = 1.9f, cap = StrokeCap.Round)
                }
            }
            drawArc(
                Ink, 25f, 130f, false,
                Offset(50f - hr * 0.14f, hy + hr * 0.26f), Size(hr * 0.28f, hr * 0.18f),
                style = Stroke(width = 1.7f, cap = StrokeCap.Round),
            )
        }

        // Adorno del elemento sobre la cabeza.
        val os = when (st) { 0 -> 0.6f; 1 -> 0.85f; else -> 1.1f }
        val ox = 50f
        val oy = hy - hr * 0.98f
        scale(scale = os, pivot = Offset(ox, oy)) {
            val accent = if (silhouette) pal.base else pal.accent
            when (species.element) {
                Element.FIRE -> {
                    drawPath(
                        Path().apply {
                            moveTo(ox, oy - 17f)
                            cubicTo(ox + 8f, oy - 8f, ox + 9f, oy + 1f, ox, oy + 3f)
                            cubicTo(ox - 9f, oy + 1f, ox - 8f, oy - 8f, ox, oy - 17f)
                        },
                        accent,
                    )
                    if (!silhouette) drawCircle(Color.White.copy(alpha = 0.8f), 2.6f, Offset(ox, oy - 3f))
                }
                Element.WATER -> {
                    drawPath(
                        Path().apply {
                            moveTo(ox, oy - 16f)
                            cubicTo(ox + 9f, oy - 4f, ox + 8f, oy + 3f, ox, oy + 3f)
                            cubicTo(ox - 8f, oy + 3f, ox - 9f, oy - 4f, ox, oy - 16f)
                        },
                        accent,
                    )
                    if (!silhouette) drawCircle(Color.White.copy(alpha = 0.85f), 1.8f, Offset(ox - 2.5f, oy - 3f))
                }
                Element.PLANT -> for (side in listOf(-1f, 1f)) {
                    rotate(side * 38f, Offset(ox, oy + 3f)) {
                        oval(if (silhouette) accent else Color(0xFF8BD17C), ox, oy - 7f, 5.2f, 10f)
                    }
                }
                Element.EARTH -> listOf(-9f to 2f, 0f to -2f, 9f to 2f).forEach { (dx, dy) ->
                    oval(if (silhouette) accent else pal.dark, ox + dx, oy + dy, 5.4f, 4.4f)
                    if (!silhouette) oval(pal.light, ox + dx - 1f, oy + dy - 1.4f, 2.4f, 1.8f)
                }
                Element.AIR -> {
                    drawArc(accent, 200f, 250f, false, Offset(ox - 9f, oy - 14f), Size(18f, 14f), style = Stroke(2.8f, cap = StrokeCap.Round))
                    drawArc(accent, 220f, 200f, false, Offset(ox - 5f, oy - 10f), Size(10f, 7f), style = Stroke(2.4f, cap = StrokeCap.Round))
                }
                Element.ELECTRIC -> drawPath(
                    Path().apply {
                        moveTo(ox + 3f, oy - 17f); lineTo(ox - 6f, oy - 4f); lineTo(ox, oy - 4f)
                        lineTo(ox - 3f, oy + 6f); lineTo(ox + 7f, oy - 8f); lineTo(ox + 1f, oy - 8f); close()
                    },
                    accent,
                )
                Element.ICE -> listOf(-8f, 0f, 8f).forEach { dx ->
                    val h = 11f + (if (dx == 0f) 6f else 0f)
                    drawPath(
                        Path().apply { moveTo(ox + dx - 3.4f, oy + 2f); lineTo(ox + dx, oy - h); lineTo(ox + dx + 3.4f, oy + 2f); close() },
                        accent,
                    )
                }
                Element.LIGHT -> drawOval(accent, Offset(ox - 11f, oy - 13f), Size(22f, 7f), style = Stroke(2.6f))
                Element.SHADOW -> for (dx in listOf(-6f, 6f)) {
                    drawPath(
                        Path().apply {
                            moveTo(ox + dx, oy + 2f)
                            cubicTo(ox + dx + 8f, oy - 4f, ox + dx - 8f, oy - 10f, ox + dx + 2f, oy - 18f)
                        },
                        accent.copy(alpha = 0.8f),
                        style = Stroke(2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }
            }
        }

        // Destellos de la fase adulta.
        if (st == 2 && !silhouette) {
            listOf(Offset(14f, 30f), Offset(88f, 24f), Offset(8f, 62f)).forEachIndexed { k, c ->
                val r = 3.4f - k * 0.5f
                drawLine(pal.accent, Offset(c.x - r * 1.6f, c.y), Offset(c.x + r * 1.6f, c.y), strokeWidth = 1.6f, cap = StrokeCap.Round)
                drawLine(pal.accent, Offset(c.x, c.y - r * 1.6f), Offset(c.x, c.y + r * 1.6f), strokeWidth = 1.6f, cap = StrokeCap.Round)
            }
        }
    }
}

/** Criatura de una especie en una fase, lista para usar en cualquier pantalla. */
@Composable
fun CreatureImage(species: Species, stage: Int, size: Dp, modifier: Modifier = Modifier, silhouette: Boolean = false) {
    Canvas(modifier.size(size)) { drawCreature(species, stage, silhouette) }
}

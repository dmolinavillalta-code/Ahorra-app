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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import es.ahorra.core.Element
import es.ahorra.core.Pets
import es.ahorra.core.Species

/**
 * Criaturas de GOMV, dibujadas por código (ilustraciones PROVISIONALES: las 120 finales aún no existen, ver
 * docs/creatures/ASSETS.md). Cada familia usa el plan corporal de su animal de inspiración (mamífero, ave, reptil,
 * tortuga, caracol, mariposa, escarabajo, anguila, pez, medusa, rana…), la paleta de su afinidad y el adorno de su
 * elemento; las tres etapas (cría, vigía, guardián) crecen dentro de la MISMA familia: la cría es redonda y de ojos
 * grandes, la vigía gana tamaño y rasgos, y la guardián añade presencia, alas o destellos.
 */
private class Palette(val base: Color, val light: Color, val dark: Color, val accent: Color)

/**
 * Colores de cada familia. Las cuatro afinidades del catálogo (Tierra, Brasa, Chispa, Luz) usan las paletas del
 * catálogo y cada familia toma una de cuatro variantes, para que dos familias de la misma afinidad no se confundan.
 */
private fun paletteOf(species: Species): Palette {
    val bases = when (species.element) {
        Element.EARTH -> listOf(0xFFB09A6E, 0xFF7B8F62, 0xFF9A7B5A, 0xFF8C8F7A)
        Element.FIRE -> listOf(0xFFE77B45, 0xFFF2B35E, 0xFFC95D3A, 0xFFE8935A)
        Element.ELECTRIC -> listOf(0xFF5B8FD6, 0xFF7CC9D6, 0xFFE7C95B, 0xFF6B7FD0)
        Element.LIGHT -> listOf(0xFFE8DDAA, 0xFFB7A8D9, 0xFFF0E6C8, 0xFFC9BFE6)
        else -> return legacyPalette(species.element)
    }
    val accent = when (species.element) {
        Element.EARTH -> 0xFF8DBB5E
        Element.FIRE -> 0xFFFFD166
        Element.ELECTRIC -> 0xFFF7DE6E
        else -> 0xFFFFFFFF
    }
    val variant = Pets.all.filter { it.element == species.element }.indexOfFirst { it.id == species.id }.coerceAtLeast(0) % bases.size
    val base = Color(bases[variant])
    return Palette(
        base = base,
        light = lerp(base, Color.White, 0.45f),
        dark = lerp(base, Color(0xFF2B1A10), 0.38f),
        accent = Color(accent),
    )
}

private fun legacyPalette(element: Element): Palette = when (element) {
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


/** Rasgos del plan "mamífero": tipo de cuerpo, orejas, cola, dibujo en la piel y alas. */
private class Mammal(val body: Int, val ears: Int, val tail: Int, val pattern: Int, val wings: Int)

private fun mammalOf(animal: String): Mammal = when (animal) {
    "ratón de bosque", "ratón" -> Mammal(1, 2, 0, 0, 3)
    "conejo", "liebre" -> Mammal(3, 3, 1, 0, 3)
    "topo" -> Mammal(2, 0, 2, 0, 3)
    "erizo" -> Mammal(0, 2, 1, 3, 3)
    "pangolín" -> Mammal(2, 0, 3, 4, 3)
    "jabato" -> Mammal(2, 1, 0, 1, 3)
    "osezno" -> Mammal(2, 2, 1, 0, 3)
    "gatito" -> Mammal(0, 1, 0, 1, 3)
    "lince", "caracal" -> Mammal(3, 1, 1, 2, 3)
    "zorro", "lobezno" -> Mammal(3, 1, 3, 0, 3)
    "cordero", "cabrito" -> Mammal(0, 3, 1, 0, 3)
    "cervatillo" -> Mammal(3, 4, 1, 2, 3)
    "nutria", "carpincho" -> Mammal(2, 2, 3, 0, 3)
    else -> Mammal(0, 4, 2, 0, 1) // cría de dragón
}

private fun DrawScope.drawMammal(species: Species, st: Int, silhouette: Boolean, pal: Palette, look: Mammal) {
    val body = look.body
    val ears = look.ears
    val tail = look.tail
    val pattern = look.pattern
    val wings = look.wings
    val grow = when (st) { 0 -> 0.90f; 1 -> 0.99f; else -> 1.07f }
    val rx = (when (body) { 0 -> 24f; 1 -> 19f; 2 -> 29f; else -> 22f }) * grow
    val ry = (when (body) { 0 -> 21f; 1 -> 26f; 2 -> 18f; else -> 23f }) * grow
    val cy = 90f - ry
    val hr = when (st) { 0 -> 24f; 1 -> 21f; else -> 20f }
    val hy = cy - ry + hr * 0.30f

        // Sombra de contacto.
        oval(Color(0xFF3A1C0C).copy(alpha = 0.16f), 50f, 91f, rx * 1.05f, 3.6f)

        // Alas (crías: sin alas; jóvenes: brotes; adultas: completas).
        val ws = when (st) { 0 -> 0f; 1 -> 0.55f; else -> 1f }
        if (ws > 0f && wings != 3) {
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
        if (!silhouette && pattern == 3) {
            for (k in -3..3) {
                val px = 50f + k * rx * 0.28f
                drawPath(
                    Path().apply { moveTo(px - 3.2f, cy - ry * 0.80f); lineTo(px + 1f, cy - ry - 8f * grow); lineTo(px + 4.2f, cy - ry * 0.78f); close() },
                    pal.dark,
                )
            }
        }
        if (!silhouette && pattern >= 3) {
            val clip = Path().apply { addOval(Rect(50f - rx, cy - ry, 50f + rx, cy + ry)) }
            clipPath(clip) {
                if (pattern == 4) {
                    for (row in 0..2) for (col in -2..2) {
                        val px = 50f + col * rx * 0.36f + (if (row % 2 == 0) 0f else rx * 0.18f)
                        val py = cy - ry * 0.55f + row * ry * 0.5f
                        drawArc(pal.dark.copy(alpha = 0.55f), 190f, 160f, false, Offset(px - 5f, py - 4f), Size(10f, 9f), style = Stroke(1.6f, cap = StrokeCap.Round))
                    }
                }
            }
        }
        if (!silhouette && pattern in 1..2) {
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
        ornament(species.element, 50f, hy - hr * 0.98f, st, pal, silhouette)
}

/** Adorno del elemento (llama, rayo, hojas, destello…) sobre un punto [ox],[oy], con el tamaño de la etapa. */
private fun DrawScope.ornament(element: Element, ox: Float, oy: Float, st: Int, pal: Palette, silhouette: Boolean) {
    val os = when (st) { 0 -> 0.6f; 1 -> 0.85f; else -> 1.1f }
    scale(scale = os, pivot = Offset(ox, oy)) {
            val accent = if (silhouette) pal.base else pal.accent
            when (element) {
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
}

// ---- Planes corporales especiales ------------------------------------------------------------------------------

private enum class Plan { MAMMAL, REPTILE, TURTLE, SNAIL, WINGED, BEETLE, BIRD, EEL, FISH, JELLY, FROG }

private fun planOf(animal: String): Plan = when (animal) {
    "lagartija", "gecko", "salamandra" -> Plan.REPTILE
    "tortuga" -> Plan.TURTLE
    "caracol" -> Plan.SNAIL
    "mariposa", "polilla" -> Plan.WINGED
    "escarabajo" -> Plan.BEETLE
    "polluelo", "búho", "colibrí", "grulla" -> Plan.BIRD
    "anguila" -> Plan.EEL
    "pez" -> Plan.FISH
    "medusa" -> Plan.JELLY
    "rana" -> Plan.FROG
    else -> Plan.MAMMAL
}

private fun DrawScope.eye(cx: Float, cy: Float, r: Float, silhouette: Boolean) {
    if (silhouette) return
    drawCircle(Ink, r, Offset(cx, cy))
    drawCircle(Color.White, r * 0.38f, Offset(cx - r * 0.30f, cy - r * 0.34f))
    drawCircle(Color.White.copy(alpha = 0.8f), r * 0.18f, Offset(cx + r * 0.34f, cy + r * 0.30f))
}

private fun growOf(st: Int) = when (st) { 0 -> 0.88f; 1 -> 1.0f; else -> 1.1f }

private fun DrawScope.drawReptile(species: Species, st: Int, sil: Boolean, pal: Palette, animal: String) {
    val g = growOf(st)
    oval(Color(0xFF3A1C0C).copy(alpha = 0.16f), 54f, 91f, 34f * g, 3.4f)
    // Cola larga y curvada.
    val tail = Path().apply {
        moveTo(66f, 72f)
        cubicTo(86f, 76f, 96f, 64f, 90f, 50f * (2f - g))
        cubicTo(88f, 60f, 82f, 66f, 66f, 66f)
        close()
    }
    drawPath(tail, pal.base)
    // Patas.
    for ((x, y) in listOf(36f to 84f, 46f to 86f, 64f to 84f, 74f to 86f)) {
        oval(pal.dark, x, y, 5.6f * g, 4.2f)
        if (!sil && animal == "gecko") drawCircle(pal.accent, 1.8f, Offset(x - 3.4f, y + 2f))
    }
    // Cuerpo y vientre.
    oval(volume(pal, 56f, 70f, 28f * g), 56f, 70f, 28f * g, 13f * g)
    if (!sil) oval(pal.light.copy(alpha = 0.85f), 56f, 75f, 22f * g, 6.5f * g)
    if (!sil) {
        val clip = Path().apply { addOval(Rect(56f - 28f * g, 70f - 13f * g, 56f + 28f * g, 70f + 13f * g)) }
        clipPath(clip) {
            for (k in 0..3) drawCircle(pal.dark.copy(alpha = 0.30f), 3.2f, Offset(42f + k * 9f, 64f + (k % 2) * 3f))
        }
    }
    // Cabeza.
    val hr = 15f * (if (st == 0) 1.08f else 1f)
    oval(volume(pal, 30f, 64f, hr), 30f, 64f, hr, hr * 0.86f)
    if (animal == "gecko") {
        drawCircle(pal.light, 7.2f, Offset(30f, 54f)); eye(30f, 54f, 4.6f, sil)
    } else {
        eye(25f, 60f, 3.6f, sil); eye(36f, 59f, 3.0f, sil)
    }
    if (!sil) drawArc(Ink, 20f, 110f, false, Offset(16f, 66f), Size(12f, 6f), style = Stroke(1.5f, cap = StrokeCap.Round))
    ornament(species.element, 34f, 53f, st, pal, sil)
    if (animal == "salamandra" && !sil) for (k in 0..2) drawLine(pal.accent, Offset(46f + k * 9f, 58f), Offset(48f + k * 9f, 63f), strokeWidth = 2.4f, cap = StrokeCap.Round)
}

private fun DrawScope.drawTurtle(species: Species, st: Int, sil: Boolean, pal: Palette) {
    val g = growOf(st)
    oval(Color(0xFF3A1C0C).copy(alpha = 0.16f), 52f, 91f, 34f * g, 3.4f)
    for (x in listOf(34f, 50f, 64f, 76f)) oval(pal.dark, x, 86f, 6.6f * g, 5f)
    drawPath(Path().apply { moveTo(80f, 80f); lineTo(94f, 84f); lineTo(80f, 86f); close() }, pal.dark)
    // Cabeza.
    oval(volume(pal, 24f, 72f, 12f * g), 24f, 72f, 12f * g, 10.5f * g)
    eye(20f, 69f, 2.6f * g, sil)
    // Caparazón con placas.
    val shell = if (sil) pal.base else lerp(pal.dark, pal.base, 0.35f)
    oval(Brush.radialGradient(listOf(lerp(shell, Color.White, 0.25f), shell, pal.dark), Offset(46f, 50f), 40f), 54f, 66f, 31f * g, 24f * g)
    if (!sil) {
        val clip = Path().apply { addOval(Rect(54f - 31f * g, 66f - 24f * g, 54f + 31f * g, 66f + 24f * g)) }
        clipPath(clip) {
            for (k in -1..1) drawLine(pal.dark.copy(alpha = 0.7f), Offset(54f + k * 12f, 66f - 24f * g), Offset(54f + k * 15f, 66f + 24f * g), strokeWidth = 1.8f)
            drawLine(pal.dark.copy(alpha = 0.7f), Offset(20f, 62f), Offset(90f, 62f), strokeWidth = 1.8f)
        }
    }
    ornament(species.element, 54f, 66f - 24f * g + 4f, st, pal, sil)
}

private fun DrawScope.drawSnail(species: Species, st: Int, sil: Boolean, pal: Palette) {
    val g = growOf(st)
    oval(Color(0xFF3A1C0C).copy(alpha = 0.16f), 54f, 91f, 36f * g, 3.4f)
    // Cuerpo alargado y cabeza levantada.
    drawPath(
        Path().apply {
            moveTo(10f, 90f)
            cubicTo(14f, 70f, 26f, 62f, 30f, 66f)
            cubicTo(34f, 72f, 36f, 80f, 44f, 82f)
            lineTo(84f, 82f)
            cubicTo(92f, 82f, 92f, 90f, 82f, 90f)
            close()
        },
        pal.base,
    )
    if (!sil) oval(pal.light.copy(alpha = 0.8f), 50f, 87f, 30f, 2.4f)
    // Tentáculos con ojos.
    for (dx in listOf(-2f, 7f)) {
        drawLine(pal.base, Offset(22f + dx, 66f), Offset(17f + dx * 0.4f, 52f), strokeWidth = 3f, cap = StrokeCap.Round)
        drawCircle(pal.base, 3.6f, Offset(17f + dx * 0.4f, 52f)); eye(17f + dx * 0.4f, 52f, 2.2f, sil)
    }
    // Concha en espiral.
    val sc = Offset(62f, 60f)
    val r = 25f * g
    val shell = if (sil) pal.base else pal.accent.let { lerp(it, pal.base, 0.35f) }
    drawCircle(Brush.radialGradient(listOf(lerp(shell, Color.White, 0.3f), shell, pal.dark), sc - Offset(6f, 8f), r * 1.5f), r, sc)
    if (!sil) {
        val spiral = Path().apply {
            moveTo(sc.x + r * 0.8f, sc.y)
            cubicTo(sc.x + r * 0.8f, sc.y - r * 0.9f, sc.x - r * 0.8f, sc.y - r * 0.9f, sc.x - r * 0.7f, sc.y)
            cubicTo(sc.x - r * 0.6f, sc.y + r * 0.7f, sc.x + r * 0.4f, sc.y + r * 0.7f, sc.x + r * 0.4f, sc.y)
            cubicTo(sc.x + r * 0.4f, sc.y - r * 0.4f, sc.x - r * 0.2f, sc.y - r * 0.4f, sc.x - r * 0.2f, sc.y)
        }
        drawPath(spiral, pal.dark.copy(alpha = 0.75f), style = Stroke(2.4f, cap = StrokeCap.Round))
    }
    ornament(species.element, sc.x, sc.y - r + 2f, st, pal, sil)
}

private fun DrawScope.drawWinged(species: Species, st: Int, sil: Boolean, pal: Palette, moth: Boolean) {
    val g = growOf(st)
    val ws = if (st == 0) 0.72f else 1f
    val wing = if (sil) pal.base else pal.light.copy(alpha = 0.92f)
    val rim = if (sil) pal.base else pal.dark.copy(alpha = 0.8f)
    for (side in listOf(-1f, 1f)) {
        val up = Path().apply { addOval(Rect(50f, 52f - 20f * ws * g, 50f + 34f * ws * g, 52f + 4f)) }
        rotate(side * -20f, Offset(50f, 52f)) {
            scale(scaleX = side, scaleY = 1f, pivot = Offset(50f, 52f)) {
                drawPath(up, wing); drawPath(up, rim, style = Stroke(1.6f))
                if (!sil) {
                    drawCircle(pal.accent.copy(alpha = 0.85f), 5.4f * ws * g, Offset(50f + 18f * ws * g, 44f - 4f * ws))
                    drawCircle(pal.base.copy(alpha = 0.8f), 3.2f * ws * g, Offset(50f + 26f * ws * g, 52f - 8f * ws))
                }
            }
        }
        val low = Path().apply { addOval(Rect(50f, 56f, 50f + 24f * ws * g, 56f + 20f * ws * g)) }
        rotate(side * 14f, Offset(50f, 58f)) {
            scale(scaleX = side, scaleY = 1f, pivot = Offset(50f, 58f)) {
                drawPath(low, wing); drawPath(low, rim, style = Stroke(1.4f))
                if (!sil) drawCircle(pal.accent.copy(alpha = 0.8f), 3.6f * ws * g, Offset(50f + 13f * ws * g, 66f))
            }
        }
    }
    // Cuerpo velludo y cabeza.
    oval(volume(pal, 50f, 62f, 11f), 50f, 62f, 9f * g, 17f * g)
    if (!sil) oval(pal.light.copy(alpha = 0.8f), 50f, 66f, 5.4f * g, 11f * g)
    val hy = 42f
    drawCircle(volume(pal, 50f, hy, 11f * g), 11f * g, Offset(50f, hy))
    eye(45f, hy + 1f, 3.2f * g, sil); eye(55f, hy + 1f, 3.2f * g, sil)
    for (side in listOf(-1f, 1f)) {
        val tip = Offset(50f + side * 12f, hy - 20f * g)
        drawLine(pal.dark, Offset(50f + side * 4f, hy - 9f), tip, strokeWidth = 1.8f, cap = StrokeCap.Round)
        if (moth) for (k in 1..3) drawLine(pal.dark, Offset(50f + side * (4f + k * 2.6f), hy - 9f - k * 3f), Offset(50f + side * (9f + k * 2.6f), hy - 8f - k * 3.6f), strokeWidth = 1.2f)
        else drawCircle(pal.accent, 2.4f, tip)
    }
    ornament(species.element, 50f, hy - 14f, st, pal, sil)
}

private fun DrawScope.drawBeetle(species: Species, st: Int, sil: Boolean, pal: Palette) {
    val g = growOf(st)
    oval(Color(0xFF3A1C0C).copy(alpha = 0.16f), 54f, 91f, 34f * g, 3.4f)
    for (k in 0..2) for (dy in listOf(1f)) {
        drawLine(pal.dark, Offset(40f + k * 12f, 82f), Offset(34f + k * 13f, 91f), strokeWidth = 3f, cap = StrokeCap.Round)
    }
    // Élitros.
    val shell = if (sil) pal.base else lerp(pal.dark, pal.base, 0.25f)
    oval(Brush.radialGradient(listOf(lerp(shell, Color.White, 0.35f), shell, pal.dark), Offset(48f, 56f), 40f), 58f, 66f, 29f * g, 22f * g)
    if (!sil) {
        drawLine(pal.dark, Offset(58f, 66f - 22f * g), Offset(58f, 66f + 22f * g), strokeWidth = 1.8f)
        for ((dx, dy) in listOf(-12f to -6f, 12f to -8f, -14f to 8f, 14f to 6f)) drawCircle(pal.accent.copy(alpha = 0.8f), 3.2f, Offset(58f + dx, 66f + dy))
    }
    // Cabeza con cuerno.
    oval(volume(pal, 24f, 70f, 11f * g), 24f, 70f, 11f * g, 10f * g)
    eye(21f, 68f, 2.6f * g, sil)
    drawPath(Path().apply { moveTo(20f, 62f); quadraticTo(10f, 48f, 22f, 42f); quadraticTo(18f, 52f, 27f, 60f); close() }, pal.dark)
    ornament(species.element, 50f, 66f - 22f * g, st, pal, sil)
}

private fun DrawScope.drawBird(species: Species, st: Int, sil: Boolean, pal: Palette, animal: String) {
    val g = growOf(st)
    oval(Color(0xFF3A1C0C).copy(alpha = 0.16f), 50f, 91f, 22f * g, 3.2f)
    val beak = if (sil) pal.base else Color(0xFFF0A93C)
    when (animal) {
        "grulla" -> {
            // Patas largas, cuerpo pequeño, cuello curvo y pico largo.
            for (x in listOf(46f, 56f)) drawLine(pal.dark, Offset(x, 60f), Offset(x + 1f, 90f), strokeWidth = 2.4f, cap = StrokeCap.Round)
            oval(volume(pal, 52f, 52f, 18f * g), 52f, 52f, 19f * g, 12f * g)
            oval(pal.dark.copy(alpha = 0.85f), 60f, 54f, 12f * g, 7f * g)
            val neck = Path().apply { moveTo(40f, 48f); cubicTo(28f, 44f, 36f, 26f, 32f, 20f) }
            drawPath(neck, pal.base, style = Stroke(6f * g, cap = StrokeCap.Round))
            drawCircle(volume(pal, 32f, 20f, 8f), 7.6f * g, Offset(32f, 20f))
            drawPath(Path().apply { moveTo(26f, 19f); lineTo(10f, 23f); lineTo(26f, 24f); close() }, beak)
            eye(33f, 18f, 2.2f, sil)
            ornament(species.element, 34f, 12f, st, pal, sil)
        }
        "colibrí" -> {
            val c = Offset(54f, 56f)
            for (side in listOf(-1f, 1f)) rotate(side * 28f, c) { oval((if (sil) pal.base else pal.accent).copy(alpha = 0.55f), c.x + side * 10f, c.y - 16f * g, 7f * g, 18f * g) }
            drawPath(Path().apply { moveTo(60f, 70f); lineTo(80f, 86f); lineTo(66f, 62f); close() }, pal.dark)
            oval(volume(pal, 54f, 58f, 17f * g), 54f, 58f, 15f * g, 13f * g)
            if (!sil) oval(pal.light.copy(alpha = 0.85f), 50f, 63f, 9f * g, 7f * g)
            drawCircle(volume(pal, 40f, 46f, 11f * g), 10f * g, Offset(40f, 46f))
            drawLine(beak, Offset(31f, 46f), Offset(8f, 52f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            eye(38f, 44f, 2.8f * g, sil)
            ornament(species.element, 42f, 36f, st, pal, sil)
        }
        else -> {
            val owl = animal == "búho"
            val ry = (if (owl) 27f else 22f) * g
            oval(volume(pal, 50f, 66f, 24f * g), 50f, 90f - ry - 2f, 23f * g, ry)
            val by = 90f - ry - 2f
            if (!sil) oval(pal.light.copy(alpha = 0.9f), 50f, by + ry * 0.2f, 14f * g, ry * 0.68f)
            for (side in listOf(-1f, 1f)) rotate(side * -14f, Offset(50f + side * 20f * g, by - ry * 0.4f)) { oval(pal.dark, 50f + side * 22f * g, by, 7f * g, ry * 0.72f) }
            val hy = by - ry * 0.72f
            if (owl) {
                for (side in listOf(-1f, 1f)) drawPath(Path().apply { moveTo(50f + side * 8f, hy - 14f * g); lineTo(50f + side * 17f, hy - 26f * g); lineTo(50f + side * 20f, hy - 6f); close() }, pal.dark)
                for (side in listOf(-1f, 1f)) { if (!sil) drawCircle(pal.light, 10f * g, Offset(50f + side * 10f, hy)); eye(50f + side * 10f, hy, 5.2f * g, sil) }
            } else {
                for (side in listOf(-1f, 1f)) eye(50f + side * 9f, hy, 3.6f * g, sil)
            }
            drawPath(Path().apply { moveTo(46f, hy + 5f); lineTo(54f, hy + 5f); lineTo(50f, hy + 12f); close() }, beak)
            for (x in listOf(42f, 58f)) drawLine(beak, Offset(x, 88f), Offset(x, 92f), strokeWidth = 2.6f, cap = StrokeCap.Round)
            ornament(species.element, 50f, hy - (if (owl) 20f else 10f) * g, st, pal, sil)
        }
    }
}

private fun DrawScope.drawEel(species: Species, st: Int, sil: Boolean, pal: Palette) {
    val g = growOf(st)
    val w = 13f * g
    val path = Path().apply {
        moveTo(92f, 78f)
        cubicTo(78f, 92f, 66f, 70f, 54f, 76f)
        cubicTo(42f, 82f, 40f, 62f, 28f, 62f)
    }
    drawPath(path, pal.dark, style = Stroke(w + 3f, cap = StrokeCap.Round))
    drawPath(path, pal.base, style = Stroke(w, cap = StrokeCap.Round))
    if (!sil) {
        drawPath(path, pal.light.copy(alpha = 0.7f), style = Stroke(w * 0.35f, cap = StrokeCap.Round))
        drawPath(path, pal.accent.copy(alpha = 0.8f), style = Stroke(1.6f, cap = StrokeCap.Round, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(5f, 7f))))
    }
    // Cabeza.
    oval(volume(pal, 26f, 56f, 14f * g), 26f, 57f, 14f * g, 12f * g)
    eye(22f, 54f, 3.6f * g, sil)
    if (!sil) drawArc(Ink, 20f, 110f, false, Offset(14f, 58f), Size(10f, 5f), style = Stroke(1.5f, cap = StrokeCap.Round))
    ornament(species.element, 26f, 46f, st, pal, sil)
}

private fun DrawScope.drawFish(species: Species, st: Int, sil: Boolean, pal: Palette) {
    val g = growOf(st)
    val tail = Path().apply { moveTo(74f, 56f); lineTo(94f, 40f); lineTo(90f, 56f); lineTo(94f, 72f); close() }
    drawPath(tail, pal.accent.copy(alpha = if (sil) 1f else 0.9f))
    drawPath(Path().apply { moveTo(40f, 40f * (2f - g) - 6f + 6f); quadraticTo(52f, 24f, 66f, 42f); close() }, pal.dark)
    oval(volume(pal, 44f, 50f, 30f * g), 48f, 56f, 29f * g, 19f * g)
    if (!sil) {
        oval(pal.light.copy(alpha = 0.8f), 46f, 63f, 22f * g, 8f * g)
        for (k in 0..2) drawArc(pal.dark.copy(alpha = 0.4f), 270f, 180f, false, Offset(52f + k * 7f, 50f), Size(10f, 12f), style = Stroke(1.4f))
        drawArc(pal.dark.copy(alpha = 0.6f), 100f, 140f, false, Offset(26f, 46f), Size(10f, 22f), style = Stroke(1.6f, cap = StrokeCap.Round))
    }
    eye(26f, 52f, 3.6f * g, sil)
    drawPath(Path().apply { moveTo(48f, 64f); lineTo(58f, 78f); lineTo(60f, 62f); close() }, pal.accent.copy(alpha = 0.85f))
    ornament(species.element, 44f, 36f, st, pal, sil)
}

private fun DrawScope.drawJelly(species: Species, st: Int, sil: Boolean, pal: Palette) {
    val g = growOf(st)
    val tentacles = 3 + st
    for (k in 0 until tentacles) {
        val x = 50f + (k - (tentacles - 1) / 2f) * 10f
        val tp = Path().apply {
            moveTo(x, 58f)
            cubicTo(x - 6f, 68f, x + 6f, 76f, x - 2f + (k % 2) * 4f, 82f + 4f * st)
        }
        drawPath(tp, (if (sil) pal.base else pal.accent).copy(alpha = 0.75f), style = Stroke(3.2f, cap = StrokeCap.Round))
    }
    val bell = Path().apply {
        moveTo(50f - 29f * g, 58f)
        cubicTo(50f - 29f * g, 30f, 50f + 29f * g, 30f, 50f + 29f * g, 58f)
        quadraticTo(50f, 64f, 50f - 29f * g, 58f)
    }
    drawPath(bell, Brush.verticalGradient(listOf(pal.light, pal.base, pal.dark.copy(alpha = 0.9f)), 30f, 64f))
    if (!sil) {
        drawOval(Color.White.copy(alpha = 0.5f), Offset(36f, 38f), Size(14f, 7f))
        drawArc(pal.accent.copy(alpha = 0.8f), 200f, 140f, false, Offset(34f, 36f), Size(32f, 26f), style = Stroke(1.6f, cap = StrokeCap.Round))
    }
    eye(42f, 52f, 3.2f * g, sil); eye(58f, 52f, 3.2f * g, sil)
    ornament(species.element, 50f, 30f, st, pal, sil)
}

private fun DrawScope.drawFrog(species: Species, st: Int, sil: Boolean, pal: Palette) {
    val g = growOf(st)
    oval(Color(0xFF3A1C0C).copy(alpha = 0.16f), 50f, 91f, 34f * g, 3.4f)
    for (side in listOf(-1f, 1f)) {
        oval(pal.dark, 50f + side * 27f * g, 80f, 11f * g, 9f * g)
        oval(pal.dark, 50f + side * 18f * g, 90f, 8f * g, 3.6f)
    }
    oval(volume(pal, 50f, 66f, 30f * g), 50f, 68f, 28f * g, 21f * g)
    if (!sil) oval(pal.light.copy(alpha = 0.85f), 50f, 74f, 18f * g, 12f * g)
    if (!sil) for ((dx, dy) in listOf(-14f to -6f, 12f to -10f, 18f to 2f, -20f to 4f)) drawCircle(pal.dark.copy(alpha = 0.3f), 3.6f, Offset(50f + dx, 66f + dy))
    for (side in listOf(-1f, 1f)) {
        drawCircle(volume(pal, 50f + side * 14f, 44f, 11f), 11f * g, Offset(50f + side * 15f * g, 46f))
        if (!sil) drawCircle(Color.White, 7f * g, Offset(50f + side * 15f * g, 45f))
        eye(50f + side * 15f * g, 45.5f, 4.6f * g, sil)
    }
    if (!sil) drawArc(Ink, 15f, 150f, false, Offset(34f, 62f), Size(32f, 12f), style = Stroke(1.8f, cap = StrokeCap.Round))
    ornament(species.element, 50f, 34f, st, pal, sil)
}

/** Destellos de la etapa guardiana. */
private fun DrawScope.sparkles(pal: Palette) {
    listOf(Offset(14f, 30f), Offset(88f, 24f), Offset(8f, 62f)).forEachIndexed { k, c ->
        val r = 3.4f - k * 0.5f
        drawLine(pal.accent, Offset(c.x - r * 1.6f, c.y), Offset(c.x + r * 1.6f, c.y), strokeWidth = 1.6f, cap = StrokeCap.Round)
        drawLine(pal.accent, Offset(c.x, c.y - r * 1.6f), Offset(c.x, c.y + r * 1.6f), strokeWidth = 1.6f, cap = StrokeCap.Round)
    }
}

/** Dibuja la criatura en un cuadrado de [size]; [silhouette] la deja como sombra sin descubrir. */
fun DrawScope.drawCreature(species: Species, stage: Int, silhouette: Boolean = false) {
    val shade = Color(0xFF3A1C0C).copy(alpha = 0.32f)
    val pal = if (silhouette) Palette(shade, shade, shade, shade) else paletteOf(species)
    val st = stage.coerceIn(0, 2)
    val animal = species.forms.first().animal
    scale(scale = size.minDimension / 100f, pivot = Offset.Zero) {
        when (planOf(animal)) {
            Plan.MAMMAL -> drawMammal(species, st, silhouette, pal, mammalOf(animal))
            Plan.REPTILE -> drawReptile(species, st, silhouette, pal, animal)
            Plan.TURTLE -> drawTurtle(species, st, silhouette, pal)
            Plan.SNAIL -> drawSnail(species, st, silhouette, pal)
            Plan.WINGED -> drawWinged(species, st, silhouette, pal, moth = animal == "polilla")
            Plan.BEETLE -> drawBeetle(species, st, silhouette, pal)
            Plan.BIRD -> drawBird(species, st, silhouette, pal, animal)
            Plan.EEL -> drawEel(species, st, silhouette, pal)
            Plan.FISH -> drawFish(species, st, silhouette, pal)
            Plan.JELLY -> drawJelly(species, st, silhouette, pal)
            Plan.FROG -> drawFrog(species, st, silhouette, pal)
        }
        if (st == 2 && !silhouette) sparkles(pal)
    }
}

/** Criatura de una especie en una fase, lista para usar en cualquier pantalla. */
@Composable
fun CreatureImage(species: Species, stage: Int, size: Dp, modifier: Modifier = Modifier, silhouette: Boolean = false) {
    Canvas(modifier.size(size)) { drawCreature(species, stage, silhouette) }
}

package es.ahorra.app.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import es.ahorra.app.ui.theme.LocalBrand
import es.ahorra.app.ui.theme.OnBrand
import es.ahorra.core.Achievement
import es.ahorra.core.ChallengeType
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Familia de iconos propia de Ahorra. Todos se dibujan con trazos redondeados sobre una cuadrícula de 24 unidades,
 * con el mismo grosor y esquinas, para que se lean como un solo sistema (y no como emojis del teléfono).
 */
enum class Glyph {
    Home, Paw, People, Trophy, Sliders, Plus, Back, Check, Close, Backspace, Bolt, Pause, Play, Flame, Star,
    Egg, Lock, Fingerprint, Bell, Database, User, Sparkle, Target, Phone, Plane, Car, Laptop, Gift, Heart,
    Cap, Ring, Bike, Shield, Music, Game, Sun, Note, Calendar, Coin, Sprout, Rocket, Crown, Mountain, Medal,
    Dot, Unknown,
}

private class GlyphOp(val path: Path, val filled: Boolean)

private class GlyphBuilder {
    val ops = mutableListOf<GlyphOp>()
    fun line(block: Path.() -> Unit) { ops += GlyphOp(Path().apply(block), false) }
    fun fill(block: Path.() -> Unit) { ops += GlyphOp(Path().apply(block), true) }
}

private fun Path.oval(l: Float, t: Float, r: Float, b: Float) = addOval(Rect(l, t, r, b))
private fun Path.box(l: Float, t: Float, r: Float, b: Float, radius: Float) =
    addRoundRect(RoundRect(l, t, r, b, CornerRadius(radius, radius)))

private fun build(glyph: Glyph): List<GlyphOp> = GlyphBuilder().apply {
    when (glyph) {
        Glyph.Home -> {
            line { moveTo(3.5f, 11f); lineTo(12f, 3.8f); lineTo(20.5f, 11f) }
            line { moveTo(5.8f, 9.6f); lineTo(5.8f, 19.5f); lineTo(18.2f, 19.5f); lineTo(18.2f, 9.6f) }
            line { moveTo(10f, 19.5f); lineTo(10f, 14.5f); lineTo(14f, 14.5f); lineTo(14f, 19.5f) }
        }
        Glyph.Paw -> {
            fill { oval(3.2f, 9f, 6.4f, 13.2f) }
            fill { oval(7.2f, 4.6f, 10.4f, 9.4f) }
            fill { oval(13.6f, 4.6f, 16.8f, 9.4f) }
            fill { oval(17.6f, 9f, 20.8f, 13.2f) }
            fill {
                moveTo(12f, 12.2f)
                cubicTo(8.5f, 12.2f, 6.4f, 15.8f, 7.5f, 18.3f)
                cubicTo(8.6f, 20.5f, 10.5f, 19.5f, 12f, 19.5f)
                cubicTo(13.5f, 19.5f, 15.4f, 20.5f, 16.5f, 18.3f)
                cubicTo(17.6f, 15.8f, 15.5f, 12.2f, 12f, 12.2f)
                close()
            }
        }
        Glyph.People -> {
            line { oval(5.8f, 5.2f, 12.2f, 11.6f) }
            line { moveTo(3.2f, 19.8f); cubicTo(3.2f, 15.8f, 6f, 14f, 9f, 14f); cubicTo(12f, 14f, 14.8f, 15.8f, 14.8f, 19.8f) }
            line { moveTo(15.4f, 5.6f); cubicTo(18.6f, 5.2f, 19.8f, 9.6f, 16.6f, 10.9f) }
            line { moveTo(16.8f, 14.2f); cubicTo(19.4f, 14.6f, 20.8f, 16.6f, 20.8f, 19.8f) }
        }
        Glyph.Trophy -> {
            line {
                moveTo(7f, 4f); lineTo(17f, 4f); lineTo(17f, 9.5f)
                cubicTo(17f, 12.3f, 14.8f, 14.2f, 12f, 14.2f)
                cubicTo(9.2f, 14.2f, 7f, 12.3f, 7f, 9.5f)
                close()
            }
            line { moveTo(7f, 6f); lineTo(4f, 6f); cubicTo(4f, 9.6f, 5.4f, 10.8f, 7.4f, 11f) }
            line { moveTo(17f, 6f); lineTo(20f, 6f); cubicTo(20f, 9.6f, 18.6f, 10.8f, 16.6f, 11f) }
            line { moveTo(12f, 14.2f); lineTo(12f, 18f) }
            line { moveTo(8.2f, 20f); lineTo(15.8f, 20f) }
        }
        Glyph.Sliders -> {
            line { moveTo(4f, 6.5f); lineTo(6.6f, 6.5f) }
            line { moveTo(11.4f, 6.5f); lineTo(20f, 6.5f) }
            line { oval(6.6f, 4.1f, 11.4f, 8.9f) }
            line { moveTo(4f, 12f); lineTo(12.6f, 12f) }
            line { moveTo(17.4f, 12f); lineTo(20f, 12f) }
            line { oval(12.6f, 9.6f, 17.4f, 14.4f) }
            line { moveTo(4f, 17.5f); lineTo(5.6f, 17.5f) }
            line { moveTo(10.4f, 17.5f); lineTo(20f, 17.5f) }
            line { oval(5.6f, 15.1f, 10.4f, 19.9f) }
        }
        Glyph.Plus -> {
            line { moveTo(12f, 5f); lineTo(12f, 19f) }
            line { moveTo(5f, 12f); lineTo(19f, 12f) }
        }
        Glyph.Back -> line { moveTo(15f, 5f); lineTo(8f, 12f); lineTo(15f, 19f) }
        Glyph.Check -> line { moveTo(5f, 12.5f); lineTo(10f, 17.5f); lineTo(19f, 7f) }
        Glyph.Close -> {
            line { moveTo(6f, 6f); lineTo(18f, 18f) }
            line { moveTo(18f, 6f); lineTo(6f, 18f) }
        }
        Glyph.Backspace -> {
            line { moveTo(9f, 5.5f); lineTo(20f, 5.5f); lineTo(20f, 18.5f); lineTo(9f, 18.5f); lineTo(3.5f, 12f); close() }
            line { moveTo(12.6f, 9.6f); lineTo(16.4f, 14.4f) }
            line { moveTo(16.4f, 9.6f); lineTo(12.6f, 14.4f) }
        }
        Glyph.Bolt -> fill {
            moveTo(13f, 2.8f); lineTo(5.5f, 13.5f); lineTo(11f, 13.5f); lineTo(10f, 21.2f)
            lineTo(18.5f, 10f); lineTo(12.8f, 10f); close()
        }
        Glyph.Pause -> {
            fill { box(6.5f, 5f, 10.5f, 19f, 1.4f) }
            fill { box(13.5f, 5f, 17.5f, 19f, 1.4f) }
        }
        Glyph.Play -> fill { moveTo(8f, 5f); lineTo(19f, 12f); lineTo(8f, 19f); close() }
        Glyph.Flame -> fill {
            moveTo(12f, 2.8f)
            cubicTo(13f, 6f, 18.2f, 8.5f, 18.2f, 14f)
            cubicTo(18.2f, 18f, 15.5f, 21f, 12f, 21f)
            cubicTo(8.5f, 21f, 5.8f, 18f, 5.8f, 14.2f)
            cubicTo(5.8f, 11.8f, 7f, 10.4f, 8.2f, 9.2f)
            cubicTo(8.6f, 11f, 9.6f, 11.8f, 10.6f, 12f)
            cubicTo(10.4f, 8f, 10.8f, 5f, 12f, 2.8f)
            close()
        }
        Glyph.Star -> fill {
            for (i in 0 until 10) {
                val radius = if (i % 2 == 0) 9.6f else 4.2f
                val a = (-90.0 + i * 36.0) * PI / 180.0
                val x = 12f + radius * cos(a).toFloat()
                val y = 12.6f + radius * sin(a).toFloat()
                if (i == 0) moveTo(x, y) else lineTo(x, y)
            }
            close()
        }
        Glyph.Egg -> {
            line {
                moveTo(12f, 3f)
                cubicTo(16.6f, 3f, 19f, 10f, 19f, 13.6f)
                cubicTo(19f, 17.6f, 16f, 21f, 12f, 21f)
                cubicTo(8f, 21f, 5f, 17.6f, 5f, 13.6f)
                cubicTo(5f, 10f, 7.4f, 3f, 12f, 3f)
                close()
            }
            line { moveTo(5.6f, 13.4f); lineTo(9f, 11.2f); lineTo(11.6f, 14f); lineTo(14.6f, 11f); lineTo(18.4f, 13.4f) }
        }
        Glyph.Lock -> {
            line { box(5.5f, 10.5f, 18.5f, 20.5f, 2.6f) }
            line { moveTo(8.5f, 10.5f); lineTo(8.5f, 8f); cubicTo(8.5f, 3.4f, 15.5f, 3.4f, 15.5f, 8f); lineTo(15.5f, 10.5f) }
            fill { oval(10.8f, 13.4f, 13.2f, 15.8f) }
            line { moveTo(12f, 15.8f); lineTo(12f, 17.6f) }
        }
        Glyph.Fingerprint -> {
            line { arcTo(Rect(3.6f, 3.6f, 20.4f, 20.4f), 200f, 140f, true) }
            line { arcTo(Rect(6.4f, 6.4f, 17.6f, 17.6f), 160f, 220f, true) }
            line { arcTo(Rect(9.2f, 9.2f, 14.8f, 14.8f), 150f, 240f, true) }
            line { moveTo(12f, 12f); lineTo(12f, 15.5f); cubicTo(12f, 18f, 10.6f, 19.6f, 9.2f, 20.6f) }
            line { moveTo(17.6f, 12f); cubicTo(17.6f, 15.6f, 16.4f, 18.4f, 14.6f, 20.4f) }
            line { moveTo(6.4f, 12f); cubicTo(6.4f, 14f, 6.8f, 16f, 7.6f, 17.6f) }
        }
        Glyph.Bell -> {
            line {
                moveTo(5f, 17.5f)
                cubicTo(6.8f, 16f, 7f, 14.5f, 7f, 11.5f)
                cubicTo(7f, 8.2f, 9f, 6f, 12f, 6f)
                cubicTo(15f, 6f, 17f, 8.2f, 17f, 11.5f)
                cubicTo(17f, 14.5f, 17.2f, 16f, 19f, 17.5f)
                close()
            }
            line { moveTo(10f, 20f); cubicTo(10.6f, 21.3f, 13.4f, 21.3f, 14f, 20f) }
            line { moveTo(12f, 3.4f); lineTo(12f, 6f) }
        }
        Glyph.Database -> {
            line { oval(5f, 3.5f, 19f, 8.5f) }
            line { moveTo(5f, 6f); lineTo(5f, 18f) }
            line { moveTo(19f, 6f); lineTo(19f, 18f) }
            line { moveTo(5f, 12f); cubicTo(5f, 14.6f, 19f, 14.6f, 19f, 12f) }
            line { moveTo(5f, 18f); cubicTo(5f, 20.6f, 19f, 20.6f, 19f, 18f) }
        }
        Glyph.User -> {
            line { oval(8.2f, 4.2f, 15.8f, 11.8f) }
            line { moveTo(4.5f, 20f); cubicTo(4.5f, 15.6f, 8f, 14f, 12f, 14f); cubicTo(16f, 14f, 19.5f, 15.6f, 19.5f, 20f) }
        }
        Glyph.Sparkle -> {
            fill {
                moveTo(11f, 3f)
                cubicTo(11.8f, 8.2f, 14f, 10.4f, 19f, 11.2f)
                cubicTo(14f, 12f, 11.8f, 14.2f, 11f, 19.4f)
                cubicTo(10.2f, 14.2f, 8f, 12f, 3f, 11.2f)
                cubicTo(8f, 10.4f, 10.2f, 8.2f, 11f, 3f)
                close()
            }
            fill {
                moveTo(18.5f, 14.5f)
                cubicTo(18.8f, 16.6f, 19.6f, 17.4f, 21.5f, 17.7f)
                cubicTo(19.6f, 18f, 18.8f, 18.8f, 18.5f, 21f)
                cubicTo(18.2f, 18.8f, 17.4f, 18f, 15.5f, 17.7f)
                cubicTo(17.4f, 17.4f, 18.2f, 16.6f, 18.5f, 14.5f)
                close()
            }
        }
        Glyph.Target -> {
            line { oval(3.5f, 3.5f, 20.5f, 20.5f) }
            line { oval(7.5f, 7.5f, 16.5f, 16.5f) }
            fill { oval(10.7f, 10.7f, 13.3f, 13.3f) }
        }
        Glyph.Phone -> {
            line { box(6.8f, 2.8f, 17.2f, 21.2f, 2.8f) }
            line { moveTo(10.4f, 18.4f); lineTo(13.6f, 18.4f) }
        }
        Glyph.Plane -> {
            line { moveTo(21f, 3f); lineTo(3f, 10.5f); lineTo(10f, 13.5f); lineTo(13f, 21f); close() }
            line { moveTo(10f, 13.5f); lineTo(21f, 3f) }
        }
        Glyph.Car -> {
            line {
                moveTo(3f, 17f); lineTo(3f, 12.5f); lineTo(5.3f, 8.2f)
                cubicTo(5.7f, 7.4f, 6.3f, 7f, 7.2f, 7f); lineTo(16.8f, 7f)
                cubicTo(17.7f, 7f, 18.3f, 7.4f, 18.7f, 8.2f); lineTo(21f, 12.5f); lineTo(21f, 17f)
                close()
            }
            line { moveTo(3f, 12.5f); lineTo(21f, 12.5f) }
            line { oval(5.6f, 14.8f, 9.6f, 18.8f) }
            line { oval(14.4f, 14.8f, 18.4f, 18.8f) }
        }
        Glyph.Laptop -> {
            line { box(5f, 5f, 19f, 16f, 1.8f) }
            line { moveTo(2.5f, 19.2f); lineTo(21.5f, 19.2f) }
        }
        Glyph.Gift -> {
            line { box(4.5f, 10.5f, 19.5f, 20.5f, 1.6f) }
            line { box(3.5f, 7.5f, 20.5f, 10.5f, 1.2f) }
            line { moveTo(12f, 7.5f); lineTo(12f, 20.5f) }
            line { moveTo(12f, 7.5f); cubicTo(8.6f, 7.5f, 7.4f, 3.4f, 10f, 3.4f); cubicTo(11.8f, 3.4f, 12f, 6f, 12f, 7.5f) }
            line { moveTo(12f, 7.5f); cubicTo(15.4f, 7.5f, 16.6f, 3.4f, 14f, 3.4f); cubicTo(12.2f, 3.4f, 12f, 6f, 12f, 7.5f) }
        }
        Glyph.Heart -> line {
            moveTo(12f, 20f)
            cubicTo(5f, 15f, 3.5f, 11.5f, 3.5f, 8.8f)
            cubicTo(3.5f, 6f, 5.6f, 4.2f, 8f, 4.2f)
            cubicTo(9.8f, 4.2f, 11.2f, 5.2f, 12f, 6.8f)
            cubicTo(12.8f, 5.2f, 14.2f, 4.2f, 16f, 4.2f)
            cubicTo(18.4f, 4.2f, 20.5f, 6f, 20.5f, 8.8f)
            cubicTo(20.5f, 11.5f, 19f, 15f, 12f, 20f)
            close()
        }
        Glyph.Cap -> {
            line { moveTo(2.5f, 9.5f); lineTo(12f, 5f); lineTo(21.5f, 9.5f); lineTo(12f, 14f); close() }
            line { moveTo(6.5f, 11.8f); lineTo(6.5f, 16f); cubicTo(6.5f, 18.4f, 17.5f, 18.4f, 17.5f, 16f); lineTo(17.5f, 11.8f) }
            line { moveTo(21.5f, 9.5f); lineTo(21.5f, 15f) }
        }
        Glyph.Ring -> {
            line { oval(5.5f, 9.5f, 18.5f, 22.5f) }
            line { moveTo(8.5f, 3.5f); lineTo(15.5f, 3.5f); lineTo(17.5f, 6.5f); lineTo(12f, 10f); lineTo(6.5f, 6.5f); close() }
        }
        Glyph.Bike -> {
            line { oval(2.5f, 12f, 10.5f, 20f) }
            line { oval(13.5f, 12f, 21.5f, 20f) }
            line { moveTo(6.5f, 16f); lineTo(10.5f, 8f); lineTo(16f, 8f); lineTo(17.5f, 16f) }
            line { moveTo(10.5f, 8f); lineTo(13.2f, 16f); lineTo(6.5f, 16f) }
            line { moveTo(16f, 8f); lineTo(15f, 5.2f); lineTo(17f, 5.2f) }
            line { moveTo(8.6f, 6f); lineTo(12f, 6f) }
        }
        Glyph.Shield -> {
            line {
                moveTo(12f, 3f); lineTo(19.5f, 5.8f); lineTo(19.5f, 11.5f)
                cubicTo(19.5f, 16f, 16f, 19.5f, 12f, 21f)
                cubicTo(8f, 19.5f, 4.5f, 16f, 4.5f, 11.5f)
                lineTo(4.5f, 5.8f); close()
            }
            line { moveTo(8.8f, 12f); lineTo(11f, 14.2f); lineTo(15.4f, 9.6f) }
        }
        Glyph.Music -> {
            line { moveTo(9.5f, 17f); lineTo(9.5f, 6f); lineTo(19f, 4f); lineTo(19f, 15f) }
            fill { oval(5.5f, 15.2f, 10f, 19.6f) }
            fill { oval(15f, 13.2f, 19.5f, 17.6f) }
        }
        Glyph.Game -> {
            line { box(2.5f, 7f, 21.5f, 17.5f, 5f) }
            line { moveTo(7.6f, 10.2f); lineTo(7.6f, 14.4f) }
            line { moveTo(5.5f, 12.3f); lineTo(9.7f, 12.3f) }
            fill { oval(14.6f, 10.2f, 16.4f, 12f) }
            fill { oval(17.2f, 12.4f, 19f, 14.2f) }
        }
        Glyph.Sun -> {
            line { oval(7.5f, 7.5f, 16.5f, 16.5f) }
            for (i in 0 until 8) {
                val a = i * PI / 4.0
                line {
                    moveTo(12f + 6.6f * cos(a).toFloat(), 12f + 6.6f * sin(a).toFloat())
                    lineTo(12f + 9.2f * cos(a).toFloat(), 12f + 9.2f * sin(a).toFloat())
                }
            }
        }
        Glyph.Note -> line {
            moveTo(4f, 20f); lineTo(4.8f, 15.8f); lineTo(16.5f, 4.1f)
            cubicTo(17.2f, 3.4f, 18.3f, 3.4f, 19f, 4.1f); lineTo(19.9f, 5f)
            cubicTo(20.6f, 5.7f, 20.6f, 6.8f, 19.9f, 7.5f); lineTo(8.2f, 19.2f)
            close()
        }
        Glyph.Calendar -> {
            line { box(4f, 5.5f, 20f, 20f, 2.6f) }
            line { moveTo(4f, 10.5f); lineTo(20f, 10.5f) }
            line { moveTo(8.5f, 3.4f); lineTo(8.5f, 7.4f) }
            line { moveTo(15.5f, 3.4f); lineTo(15.5f, 7.4f) }
        }
        Glyph.Coin -> {
            line { oval(3.5f, 3.5f, 20.5f, 20.5f) }
            line { oval(7.4f, 7.4f, 16.6f, 16.6f) }
        }
        Glyph.Sprout -> {
            line { moveTo(12f, 21f); lineTo(12f, 11f) }
            fill {
                moveTo(12f, 12f)
                cubicTo(12f, 7.5f, 8.5f, 5.5f, 4.5f, 5.8f)
                cubicTo(4.5f, 9.8f, 7.8f, 12.5f, 12f, 12f)
                close()
            }
            fill {
                moveTo(12f, 10f)
                cubicTo(12f, 6f, 15f, 3.8f, 19.5f, 4.2f)
                cubicTo(19.5f, 8.4f, 16.4f, 10.6f, 12f, 10f)
                close()
            }
        }
        Glyph.Rocket -> {
            line {
                moveTo(12f, 2.8f)
                cubicTo(16.4f, 5.4f, 17.5f, 10f, 16.5f, 14.5f)
                lineTo(7.5f, 14.5f)
                cubicTo(6.5f, 10f, 7.6f, 5.4f, 12f, 2.8f)
                close()
            }
            line { oval(10.2f, 7.4f, 13.8f, 11f) }
            line { moveTo(7.5f, 12f); lineTo(4.8f, 16f); lineTo(7.8f, 15.5f) }
            line { moveTo(16.5f, 12f); lineTo(19.2f, 16f); lineTo(16.2f, 15.5f) }
            line { moveTo(10.5f, 17.2f); cubicTo(10.5f, 19.5f, 12f, 20.8f, 12f, 20.8f); cubicTo(12f, 20.8f, 13.5f, 19.5f, 13.5f, 17.2f) }
        }
        Glyph.Crown -> {
            line { moveTo(3.5f, 18.5f); lineTo(3.5f, 8f); lineTo(8.2f, 12.5f); lineTo(12f, 5.5f); lineTo(15.8f, 12.5f); lineTo(20.5f, 8f); lineTo(20.5f, 18.5f); close() }
            line { moveTo(3.5f, 21f); lineTo(20.5f, 21f) }
        }
        Glyph.Mountain -> {
            line { moveTo(2.5f, 19.5f); lineTo(9.5f, 7f); lineTo(14f, 14f); lineTo(16f, 11f); lineTo(21.5f, 19.5f); close() }
            line { moveTo(7.2f, 11f); lineTo(9.5f, 12.6f); lineTo(11.6f, 11f) }
        }
        Glyph.Medal -> {
            line { oval(6.5f, 9f, 17.5f, 20f) }
            line { moveTo(8.5f, 9.8f); lineTo(6.5f, 3.5f); lineTo(10f, 3.5f); lineTo(12f, 7f) }
            line { moveTo(15.5f, 9.8f); lineTo(17.5f, 3.5f); lineTo(14f, 3.5f); lineTo(12f, 7f) }
            fill { oval(10.9f, 13.4f, 13.1f, 15.6f) }
        }
        Glyph.Dot -> fill { oval(8.5f, 8.5f, 15.5f, 15.5f) }
        Glyph.Unknown -> {
            line { oval(3.5f, 3.5f, 20.5f, 20.5f) }
            line { moveTo(9.4f, 9.6f); cubicTo(9.6f, 6.6f, 14.8f, 6.8f, 14.6f, 10f); cubicTo(14.5f, 12f, 12f, 12f, 12f, 14.4f) }
            fill { oval(11f, 16.4f, 13f, 18.4f) }
        }
    }
}.ops

private val glyphCache = HashMap<Glyph, List<GlyphOp>>()

private fun opsOf(glyph: Glyph): List<GlyphOp> = glyphCache.getOrPut(glyph) { build(glyph) }

/**
 * Dibuja un icono. [description] es opcional: si se omite, el icono es decorativo y no lo lee TalkBack
 * (el texto que lo acompaña ya lo describe).
 */
@Composable
fun AppIcon(
    glyph: Glyph,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = Color.Unspecified,
    strokeWidth: Float = 1.9f,
    description: String? = null,
) {
    val color = if (tint == Color.Unspecified) androidx.compose.material3.LocalContentColor.current else tint
    val semanticsModifier = if (description != null) {
        Modifier.semantics { contentDescription = description }
    } else {
        Modifier.clearAndSetSemantics { }
    }
    Canvas(modifier.size(size).then(semanticsModifier)) {
        val unit = this.size.minDimension / 24f
        scale(scaleX = unit, scaleY = unit, pivot = Offset.Zero) {
            opsOf(glyph).forEach { op ->
                if (op.filled) {
                    drawPath(op.path, color, style = Fill)
                    drawPath(op.path, color, style = Stroke(width = 1.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                } else {
                    drawPath(op.path, color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
                }
            }
        }
    }
}

fun goalGlyph(key: String): Glyph = when (key) {
    "phone" -> Glyph.Phone
    "plane" -> Glyph.Plane
    "car" -> Glyph.Car
    "home" -> Glyph.Home
    "laptop" -> Glyph.Laptop
    "gift" -> Glyph.Gift
    "heart" -> Glyph.Heart
    "school" -> Glyph.Cap
    "ring" -> Glyph.Ring
    "bike" -> Glyph.Bike
    "shield" -> Glyph.Shield
    "music" -> Glyph.Music
    "game" -> Glyph.Game
    "sun" -> Glyph.Sun
    else -> Glyph.Target
}

fun Achievement.glyph(): Glyph = when (this) {
    Achievement.FIRST_GOAL -> Glyph.Sprout
    Achievement.FIRST_CONTRIBUTION -> Glyph.Coin
    Achievement.EXTRA_CONTRIBUTION -> Glyph.Bolt
    Achievement.STREAK_3 -> Glyph.Flame
    Achievement.STREAK_6 -> Glyph.Rocket
    Achievement.STREAK_12 -> Glyph.Crown
    Achievement.PERCENT_25 -> Glyph.Sun
    Achievement.HALFWAY -> Glyph.Mountain
    Achievement.PERCENT_75 -> Glyph.Star
    Achievement.GOAL_COMPLETED -> Glyph.Trophy
    Achievement.TEN_CONTRIBUTIONS -> Glyph.Coin
    Achievement.TWO_GOALS -> Glyph.Target
    Achievement.CHALLENGE_DONE -> Glyph.Medal
}

fun ChallengeType.glyph(): Glyph = when (this) {
    ChallengeType.EXTRA -> Glyph.Bolt
    ChallengeType.THREE -> Glyph.Target
    ChallengeType.EARLY -> Glyph.Sun
    ChallengeType.WEEKS -> Glyph.Calendar
}

/** Medallón con degradado de marca y un icono propio dentro: sustituye al antiguo círculo con emoji. */
@Composable
fun GlyphBadge(
    glyph: Glyph,
    size: Dp = 48.dp,
    modifier: Modifier = Modifier,
    selected: Boolean = true,
    tint: Color = OnBrand,
) {
    val brand = LocalBrand.current
    val shape = RoundedCornerShape(size * 0.32f)
    val background = if (selected) {
        Modifier.background(Brush.linearGradient(listOf(brand.gradientStart, brand.gradientEnd)), shape)
    } else {
        Modifier.background(androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHigh, shape)
    }
    Box(
        modifier
            .size(size)
            .clip(shape)
            .then(background),
        contentAlignment = Alignment.Center,
    ) {
        // Brillo superior: da volumen sin recurrir a sombras pesadas.
        Canvas(Modifier.size(size)) {
            drawRect(
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = if (selected) 0.38f else 0.10f), Color.Transparent),
                    0f,
                    this.size.height * 0.65f,
                ),
            )
        }
        AppIcon(
            glyph,
            size = size * 0.52f,
            tint = if (selected) tint else androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

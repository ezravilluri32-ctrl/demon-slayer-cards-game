package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.game.BreathingSuit
import com.example.game.CardType
import com.example.game.CharacterId
import com.example.game.GameCard
import com.example.ui.theme.CrimsonBlade
import com.example.ui.theme.NichirinGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ParchmentText
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// Tabletop Card Stock & Authentic Haori Pattern Palette
private val HaoriEmerald = Color(0xFF0E9462)
private val HaoriEmeraldDark = Color(0xFF14171A)
private val HaoriWaterBlue = Color(0xFF1B76B8)
private val HaoriWaterDeep = Color(0xFF0E4B7E)
private val HaoriFlameRose = Color(0xFFD94A64)
private val HaoriFlameCrimson = Color(0xFFB91C1C)
private val HaoriThunderGold = Color(0xFFF3A71E)
private val HaoriThunderWarm = Color(0xFFD97706)
private val HaoriDemonBlack = Color(0xFF151319)
private val InkBlack = Color(0xFF101014)
private val CardWhite = Color(0xFFFAF8F4)

@Composable
fun HanafudaCrest(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .clip(RoundedCornerShape(7.dp))
            .border(1.dp, NichirinGold.copy(alpha = 0.7f), RoundedCornerShape(7.dp))
    ) {
        drawRect(
            brush = Brush.verticalGradient(listOf(ParchmentText, Color(0xFFE7DFD0)))
        )
        drawCircle(
            color = CrimsonBlade,
            radius = size.minDimension * 0.25f,
            center = Offset(size.width * 0.5f, size.height * 0.34f)
        )
        val mountain = Path().apply {
            moveTo(0f, size.height * 0.72f)
            lineTo(size.width * 0.36f, size.height * 0.58f)
            lineTo(size.width * 0.68f, size.height * 0.70f)
            lineTo(size.width, size.height * 0.60f)
            lineTo(size.width, size.height)
            lineTo(0f, size.height)
            close()
        }
        drawPath(mountain, color = ObsidianBg)
    }
}

@Composable
fun CharacterCrestAvatar(
    characterId: CharacterId,
    size: Dp = 42.dp,
    isActive: Boolean = false,
    modifier: Modifier = Modifier
) {
    val ringColor = if (isActive) NichirinGold else characterId.accentColor.copy(alpha = 0.75f)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(ObsidianBg)
            .border(if (isActive) 2.dp else 1.2.dp, ringColor, CircleShape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCharacterEmblem(characterId)
        }
    }
}

private fun DrawScope.drawCharacterEmblem(characterId: CharacterId) {
    val w = size.width
    val h = size.height
    val cx = w / 2f
    val cy = h / 2f

    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(characterId.secondaryColor, ObsidianBg),
            center = Offset(cx, cy * 0.85f),
            radius = w * 0.75f
        )
    )

    when (characterId) {
        CharacterId.TANJIRO -> {
            val cell = w / 4f
            for (row in 0..3) {
                for (col in 0..3) {
                    if ((row + col) % 2 == 0) {
                        drawRect(
                            color = HaoriEmerald.copy(alpha = 0.7f),
                            topLeft = Offset(col * cell, row * cell),
                            size = Size(cell, cell)
                        )
                    }
                }
            }
            drawCircle(CrimsonBlade, w * 0.22f, Offset(cx, cy))
            drawCircle(NichirinGold.copy(alpha = 0.85f), w * 0.32f, Offset(cx, cy), style = Stroke(w * 0.04f))
        }
        CharacterId.ZENITSU, CharacterId.KAIGAKU -> {
            val bolt = Path().apply {
                moveTo(cx + w * 0.08f, h * 0.16f)
                lineTo(cx - w * 0.14f, cy + h * 0.02f)
                lineTo(cx + w * 0.02f, cy + h * 0.02f)
                lineTo(cx - w * 0.10f, h * 0.84f)
                lineTo(cx + w * 0.18f, cy - h * 0.06f)
                lineTo(cx + w * 0.01f, cy - h * 0.06f)
                close()
            }
            drawPath(bolt, color = characterId.accentColor)
        }
        CharacterId.RENGOKU, CharacterId.AKAZA, CharacterId.DAKI, CharacterId.YORIICHI -> {
            val outerFlame = Path().apply {
                moveTo(cx, h * 0.15f)
                quadraticTo(w * 0.82f, h * 0.48f, cx, h * 0.85f)
                quadraticTo(w * 0.18f, h * 0.48f, cx, h * 0.15f)
                close()
            }
            drawPath(
                outerFlame,
                brush = Brush.verticalGradient(listOf(NichirinGold, characterId.accentColor))
            )
            drawCircle(ObsidianBg.copy(alpha = 0.65f), w * 0.12f, Offset(cx, cy + h * 0.08f))
        }
        CharacterId.INOSUKE, CharacterId.GYUTARO, CharacterId.HANTENGU -> {
            drawLine(
                color = characterId.accentColor,
                start = Offset(w * 0.24f, h * 0.24f),
                end = Offset(w * 0.76f, h * 0.76f),
                strokeWidth = w * 0.09f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = ParchmentText.copy(alpha = 0.9f),
                start = Offset(w * 0.76f, h * 0.24f),
                end = Offset(w * 0.24f, h * 0.76f),
                strokeWidth = w * 0.09f,
                cap = StrokeCap.Round
            )
        }
        CharacterId.KOKUSHIBO, CharacterId.KOKUSHIBO_HUMAN -> {
            drawCircle(characterId.accentColor.copy(alpha = 0.9f), w * 0.28f, Offset(cx, cy))
            drawCircle(characterId.secondaryColor, w * 0.24f, Offset(cx + w * 0.10f, cy - h * 0.05f))
            drawCircle(NichirinGold, w * 0.04f, Offset(cx - w * 0.10f, cy - h * 0.12f))
            drawCircle(NichirinGold, w * 0.045f, Offset(cx - w * 0.04f, cy))
            drawCircle(NichirinGold, w * 0.04f, Offset(cx - w * 0.10f, cy + h * 0.12f))
        }
        CharacterId.MUZAN -> {
            drawCircle(CrimsonBlade, w * 0.30f, Offset(cx, cy))
            drawCircle(ObsidianBg, w * 0.21f, Offset(cx, cy))
            drawCircle(CrimsonBlade.copy(alpha = 0.85f), w * 0.07f, Offset(cx, cy))
        }
        CharacterId.NEZUKO, CharacterId.SHINOBU, CharacterId.TAMAYO, CharacterId.KAGAYA, CharacterId.YUSHIRO -> {
            val diamond = Path().apply {
                moveTo(cx, h * 0.18f)
                lineTo(w * 0.80f, cy)
                lineTo(cx, h * 0.82f)
                lineTo(w * 0.20f, cy)
                close()
            }
            drawPath(diamond, color = characterId.accentColor.copy(alpha = 0.85f))
            drawPath(diamond, color = ParchmentText.copy(alpha = 0.7f), style = Stroke(w * 0.035f))
            drawCircle(ObsidianBg, w * 0.10f, Offset(cx, cy))
        }
        else -> {
            drawCircle(characterId.accentColor.copy(alpha = 0.85f), w * 0.27f, Offset(cx, cy), style = Stroke(w * 0.06f))
            drawLine(
                color = ParchmentText.copy(alpha = 0.85f),
                start = Offset(w * 0.26f, h * 0.74f),
                end = Offset(w * 0.74f, h * 0.26f),
                strokeWidth = w * 0.07f,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Draws the authentic tabletop Demon Slayer card face matching the reference photo:
 * Suit-specific Japanese Haori pattern (Ichimatsu checker, Uroko triangles, Seigaiha waves,
 * Asanoha hemp-leaf / flames, or Demon splatter) + tilted white-ringed UNO-style center oval.
 */
@Composable
fun CardArtworkCanvas(
    card: GameCard,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Suit-specific Japanese Haori pattern backdrop
        when {
            card.type == CardType.BURN -> drawFlameBurnPattern(w, h)
            card.suit == BreathingSuit.BEAST -> drawIchimatsuChecker(w, h)
            card.suit == BreathingSuit.THUNDER -> drawUrokoTriangles(w, h)
            card.suit == BreathingSuit.WATER -> drawSeigaihaWaves(w, h)
            card.suit == BreathingSuit.FLAME -> drawAsanohaLattice(w, h, HaoriFlameRose, Color(0xFFFCE7F3))
            card.suit == BreathingSuit.DEMON -> drawDemonWildBackdrop(w, h, card.type == CardType.MOON4)
        }

        // 2. Classic tilted white-bordered center oval
        val ovalW = w * 0.80f
        val ovalH = h * 0.62f
        val ovalLeft = (w - ovalW) / 2f
        val ovalTop = (h - ovalH) / 2f

        rotate(degrees = -18f, pivot = Offset(w / 2f, h / 2f)) {
            val ovalPath = Path().apply {
                addOval(androidx.compose.ui.geometry.Rect(ovalLeft, ovalTop, ovalLeft + ovalW, ovalTop + ovalH))
            }

            if (card.suit == BreathingSuit.DEMON) {
                // Iconic 4-Haori quadrant Wild oval (matching the +4 card in the game logo!)
                clipPath(ovalPath) {
                    val midX = w / 2f
                    val midY = h / 2f
                    // Top-Left: Emerald Ichimatsu
                    drawRect(HaoriEmerald, Offset(0f, 0f), Size(midX, midY))
                    val c = w / 10f
                    for (r in 0..8) {
                        for (col in 0..6) {
                            if ((r + col) % 2 == 0) {
                                drawRect(HaoriEmeraldDark, Offset(col * c, r * c), Size(c, c))
                            }
                        }
                    }
                    // Top-Right: Nezuko Pink Asanoha
                    drawRect(Color(0xFFE88AA1), Offset(midX, 0f), Size(w - midX, midY))
                    drawAsanohaMiniOverlay(midX, 0f, w - midX, midY, Color(0xFFFDF2F8).copy(alpha = 0.65f))
                    // Bottom-Left: Zenitsu Gold Uroko
                    drawRect(HaoriThunderGold, Offset(0f, midY), Size(midX, h - midY))
                    drawUrokoMiniOverlay(0f, midY, midX, h - midY)
                    // Bottom-Right: Water Seigaiha
                    drawRect(HaoriWaterBlue, Offset(midX, midY), Size(w - midX, h - midY))
                    drawSeigaihaMiniOverlay(midX, midY, w - midX, h - midY)

                    // Subtle dark scrim for center symbol readability
                    drawRect(InkBlack.copy(alpha = 0.25f))
                }
            } else {
                // Clean inner oval tinted by the card's Breathing Style
                val ovalBrush = when {
                    card.type == CardType.BURN -> Brush.radialGradient(
                        listOf(Color(0xFFFEF08A), Color(0xFFF97316), HaoriFlameCrimson),
                        center = Offset(w / 2f, h / 2f),
                        radius = ovalH * 0.62f
                    )
                    card.suit == BreathingSuit.BEAST -> Brush.linearGradient(
                        listOf(Color(0xFF149E6B), Color(0xFF0A6646))
                    )
                    card.suit == BreathingSuit.WATER -> Brush.linearGradient(
                        listOf(Color(0xFF38BDF8), HaoriWaterBlue, HaoriWaterDeep)
                    )
                    card.suit == BreathingSuit.THUNDER -> Brush.linearGradient(
                        listOf(Color(0xFFFDE047), HaoriThunderGold)
                    )
                    else -> Brush.linearGradient(
                        listOf(Color(0xFFF4A8B8), HaoriFlameRose)
                    )
                }
                drawOval(
                    brush = ovalBrush,
                    topLeft = Offset(ovalLeft, ovalTop),
                    size = Size(ovalW, ovalH)
                )
            }

            // Crisp bold white oval outline (authentic physical card look)
            drawOval(
                color = CardWhite,
                topLeft = Offset(ovalLeft, ovalTop),
                size = Size(ovalW, ovalH),
                style = Stroke(width = (w * 0.036f).coerceIn(2.6f, 4.5f))
            )
            // Subtle inner dark ink contour
            drawOval(
                color = InkBlack.copy(alpha = 0.22f),
                topLeft = Offset(ovalLeft + 2.5f, ovalTop + 2.5f),
                size = Size(ovalW - 5f, ovalH - 5f),
                style = Stroke(width = 1.1f)
            )
        }

        // 3. Draw bold action graphic inside the center oval for DEFLECT / BLITZ
        when (card.type) {
            CardType.DEFLECT -> drawReverseArrowsGraphic(w, h)
            CardType.BLITZ -> drawCrossedKatanasGraphic(w, h)
            else -> Unit
        }
    }
}

private fun DrawScope.drawIchimatsuChecker(w: Float, h: Float) {
    drawRect(HaoriEmerald)
    val tile = (w / 6f).coerceAtLeast(12f)
    val cols = (w / tile).toInt() + 1
    val rows = (h / tile).toInt() + 1
    for (r in 0..rows) {
        for (c in 0..cols) {
            if ((r + c) % 2 == 0) {
                drawRect(
                    color = HaoriEmeraldDark,
                    topLeft = Offset(c * tile, r * tile),
                    size = Size(tile, tile)
                )
            }
        }
    }
}

private fun DrawScope.drawUrokoTriangles(w: Float, h: Float) {
    drawRect(
        brush = Brush.verticalGradient(listOf(HaoriThunderGold, HaoriThunderWarm))
    )
    val step = (w / 5f).coerceAtLeast(16f)
    val rows = (h / (step * 0.85f)).toInt() + 2
    val cols = (w / step).toInt() + 2
    for (r in 0..rows) {
        val xShift = if (r % 2 == 0) 0f else step * 0.5f
        for (c in -1..cols) {
            val cx = c * step + xShift
            val cy = r * step * 0.85f
            val tri = Path().apply {
                moveTo(cx, cy - step * 0.28f)
                lineTo(cx + step * 0.28f, cy + step * 0.22f)
                lineTo(cx - step * 0.28f, cy + step * 0.22f)
                close()
            }
            drawPath(tri, color = CardWhite.copy(alpha = 0.86f))
        }
    }
}

private fun DrawScope.drawSeigaihaWaves(w: Float, h: Float) {
    drawRect(
        brush = Brush.verticalGradient(listOf(HaoriWaterBlue, HaoriWaterDeep))
    )
    val radius = (w / 3.4f).coerceAtLeast(22f)
    val rows = (h / (radius * 0.65f)).toInt() + 2
    val cols = (w / radius).toInt() + 2
    for (r in 0..rows) {
        val xOffset = if (r % 2 == 0) 0f else radius * 0.5f
        for (c in -1..cols) {
            val cx = c * radius + xOffset
            val cy = r * radius * 0.65f
            for (ring in 1..3) {
                val rr = radius * (0.22f * ring)
                drawArc(
                    color = CardWhite.copy(alpha = 0.36f),
                    startAngle = 190f,
                    sweepAngle = 160f,
                    useCenter = false,
                    topLeft = Offset(cx - rr, cy - rr),
                    size = Size(rr * 2f, rr * 2f),
                    style = Stroke(width = 1.6f)
                )
            }
        }
    }
}

private fun DrawScope.drawAsanohaLattice(w: Float, h: Float, baseColor: Color, lineColor: Color) {
    drawRect(baseColor)
    val step = (w / 4f).coerceAtLeast(20f)
    val rows = (h / step).toInt() + 2
    val cols = (w / step).toInt() + 2
    val stroke = lineColor.copy(alpha = 0.45f)
    for (r in 0..rows) {
        for (c in 0..cols) {
            val x = c * step
            val y = r * step
            val cx = x + step / 2f
            val cy = y + step / 2f
            // Starburst hex/diamond lines
            drawLine(stroke, Offset(x, y), Offset(x + step, y + step), 1.3f)
            drawLine(stroke, Offset(x + step, y), Offset(x, y + step), 1.3f)
            drawLine(stroke, Offset(cx, y), Offset(cx, y + step), 1.1f)
            drawLine(stroke, Offset(x, cy), Offset(x + step, cy), 1.1f)
            drawLine(stroke, Offset(cx, y), Offset(x + step, cy), 1.0f)
            drawLine(stroke, Offset(x + step, cy), Offset(cx, y + step), 1.0f)
            drawLine(stroke, Offset(cx, y + step), Offset(x, cy), 1.0f)
            drawLine(stroke, Offset(x, cy), Offset(cx, y), 1.0f)
        }
    }
}

private fun DrawScope.drawFlameBurnPattern(w: Float, h: Float) {
    drawRect(
        brush = Brush.verticalGradient(listOf(InkBlack, Color(0xFF450A0A), InkBlack))
    )
    // Dynamic fiery flame ring around the edges (matching Rengoku +2 Draw card!)
    drawCircle(
        brush = Brush.radialGradient(
            listOf(Color(0xFFFEF08A), Color(0xFFF97316), Color(0xFFDC2626), Color.Transparent),
            center = Offset(w * 0.5f, h * 0.5f),
            radius = maxOf(w, h) * 0.62f
        ),
        radius = maxOf(w, h) * 0.62f,
        center = Offset(w * 0.5f, h * 0.5f)
    )
    for (i in 0 until 8) {
        val angle = i * (PI / 4.0)
        val x1 = w * 0.5f + cos(angle).toFloat() * w * 0.32f
        val y1 = h * 0.5f + sin(angle).toFloat() * h * 0.34f
        val x2 = w * 0.5f + cos(angle + 0.25).toFloat() * w * 0.52f
        val y2 = h * 0.5f + sin(angle + 0.25).toFloat() * h * 0.48f
        drawLine(
            color = Color(0xFFFDE047).copy(alpha = 0.65f),
            start = Offset(x1, y1),
            end = Offset(x2, y2),
            strokeWidth = 3.2f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawDemonWildBackdrop(w: Float, h: Float, isMoon4: Boolean) {
    drawRect(HaoriDemonBlack)
    drawAsanohaLattice(
        w = w,
        h = h,
        baseColor = HaoriDemonBlack,
        lineColor = if (isMoon4) Color(0xFF991B1B) else Color(0xFF6B21A8)
    )
    if (isMoon4) {
        // Bold crimson blood-art accents at corners (matching Muzan +4 card!)
        drawCircle(
            color = HaoriFlameCrimson.copy(alpha = 0.62f),
            radius = w * 0.26f,
            center = Offset(w * 0.14f, h * 0.84f)
        )
        drawCircle(
            color = HaoriFlameCrimson.copy(alpha = 0.55f),
            radius = w * 0.22f,
            center = Offset(w * 0.86f, h * 0.16f)
        )
    }
}

private fun DrawScope.drawAsanohaMiniOverlay(x: Float, y: Float, w: Float, h: Float, color: Color) {
    val step = 16f
    var cy = y
    while (cy < y + h) {
        var cx = x
        while (cx < x + w) {
            drawLine(color, Offset(cx, cy), Offset(cx + step, cy + step), 1f)
            drawLine(color, Offset(cx + step, cy), Offset(cx, cy + step), 1f)
            cx += step
        }
        cy += step
    }
}

private fun DrawScope.drawUrokoMiniOverlay(x: Float, y: Float, w: Float, h: Float) {
    val step = 16f
    var cy = y + 8f
    while (cy < y + h) {
        var cx = x + 8f
        while (cx < x + w) {
            val tri = Path().apply {
                moveTo(cx, cy - 4.5f)
                lineTo(cx + 4.5f, cy + 4f)
                lineTo(cx - 4.5f, cy + 4f)
                close()
            }
            drawPath(tri, CardWhite.copy(alpha = 0.85f))
            cx += step
        }
        cy += step
    }
}

private fun DrawScope.drawSeigaihaMiniOverlay(x: Float, y: Float, w: Float, h: Float) {
    val step = 18f
    var cy = y + 10f
    while (cy < y + h) {
        var cx = x + 9f
        while (cx < x + w) {
            drawArc(
                color = CardWhite.copy(alpha = 0.55f),
                startAngle = 190f,
                sweepAngle = 160f,
                useCenter = false,
                topLeft = Offset(cx - 8f, cy - 8f),
                size = Size(16f, 16f),
                style = Stroke(1.3f)
            )
            cx += step
        }
        cy += step * 0.7f
    }
}

private fun DrawScope.drawReverseArrowsGraphic(w: Float, h: Float) {
    val cx = w * 0.5f
    val cy = h * 0.5f
    val arrowLen = w * 0.24f
    val strokeOutline = Stroke(width = (w * 0.085f).coerceIn(5f, 9f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    val strokeFill = Stroke(width = (w * 0.048f).coerceIn(3f, 5.5f), cap = StrokeCap.Round, join = StrokeJoin.Round)

    val topArrow = Path().apply {
        moveTo(cx - arrowLen * 0.7f, cy - arrowLen * 0.12f)
        lineTo(cx + arrowLen * 0.45f, cy - arrowLen * 0.95f)
        moveTo(cx + arrowLen * 0.05f, cy - arrowLen * 0.98f)
        lineTo(cx + arrowLen * 0.52f, cy - arrowLen * 0.98f)
        lineTo(cx + arrowLen * 0.48f, cy - arrowLen * 0.50f)
    }
    val bottomArrow = Path().apply {
        moveTo(cx + arrowLen * 0.7f, cy + arrowLen * 0.12f)
        lineTo(cx - arrowLen * 0.45f, cy + arrowLen * 0.95f)
        moveTo(cx - arrowLen * 0.05f, cy + arrowLen * 0.98f)
        lineTo(cx - arrowLen * 0.52f, cy + arrowLen * 0.98f)
        lineTo(cx - arrowLen * 0.48f, cy + arrowLen * 0.50f)
    }

    drawPath(topArrow, InkBlack, style = strokeOutline)
    drawPath(bottomArrow, InkBlack, style = strokeOutline)
    drawPath(topArrow, CardWhite, style = strokeFill)
    drawPath(bottomArrow, CardWhite, style = strokeFill)
}

private fun DrawScope.drawCrossedKatanasGraphic(w: Float, h: Float) {
    val cx = w * 0.5f
    val cy = h * 0.5f
    val r = w * 0.24f

    // Thick ink outline behind blades
    val outlineW = (w * 0.085f).coerceIn(5f, 9f)
    val bladeW = (w * 0.044f).coerceIn(2.8f, 5f)
    drawLine(InkBlack, Offset(cx - r, cy + r), Offset(cx + r, cy - r), outlineW, StrokeCap.Round)
    drawLine(InkBlack, Offset(cx + r, cy + r), Offset(cx - r, cy - r), outlineW, StrokeCap.Round)

    // Silver-white katana blades
    drawLine(CardWhite, Offset(cx - r, cy + r), Offset(cx + r, cy - r), bladeW, StrokeCap.Round)
    drawLine(CardWhite, Offset(cx + r, cy + r), Offset(cx - r, cy - r), bladeW, StrokeCap.Round)

    // Golden Nichirin Tsuba guards
    val g1 = Offset(cx - r * 0.48f, cy + r * 0.48f)
    val g2 = Offset(cx + r * 0.48f, cy + r * 0.48f)
    drawCircle(InkBlack, w * 0.055f, g1)
    drawCircle(NichirinGold, w * 0.036f, g1)
    drawCircle(InkBlack, w * 0.055f, g2)
    drawCircle(NichirinGold, w * 0.036f, g2)
}

/**
 * Draws the authentic Deck Back directly inspired by the center draw stack in Image 1:
 * Deep obsidian card interior with delicate crimson Asanoha lines + bold crimson Sumi-e brush ring
 * around a dark obsidian center disk.
 */
@Composable
fun CorpsDeckBackArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.5f

        drawAsanohaLattice(
            w = w,
            h = h,
            baseColor = Color(0xFF141114),
            lineColor = Color(0xFFB91C1C).copy(alpha = 0.65f)
        )

        // Subtle dark vignette
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(Color.Transparent, InkBlack.copy(alpha = 0.72f)),
                center = Offset(cx, cy),
                radius = maxOf(w, h) * 0.72f
            )
        )

        // Crimson Sumi-e Enso brush circle (matching the deck stack in Image 1!)
        val ringR = w * 0.34f
        drawCircle(
            color = Color(0xFFDC2626),
            radius = ringR,
            center = Offset(cx, cy),
            style = Stroke(width = (w * 0.095f).coerceIn(6f, 11f))
        )
        drawCircle(
            color = Color(0xFF7F1D1D),
            radius = ringR * 1.07f,
            center = Offset(cx, cy),
            style = Stroke(width = 2.2f)
        )

        // Obsidian inner medallion
        drawCircle(
            color = Color(0xFF100E12),
            radius = ringR * 0.84f,
            center = Offset(cx, cy)
        )
    }
}

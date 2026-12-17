package com.example.tcg

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import com.example.ui.theme.CrimsonBlade
import com.example.ui.theme.NichirinGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.WisteriaAccent
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TcgFrameOverlayCanvas(
    frameType: TcgFrameType,
    modifier: Modifier = Modifier
) {
    val holoProgress = if (frameType == TcgFrameType.LEGENDARY_HOLO) {
        val transition = rememberInfiniteTransition(label = "legendaryHolo")
        val anim by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "holoSweep"
        )
        anim
    } else {
        0f
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        when (frameType) {
            TcgFrameType.CORPS_WISTERIA -> {
                // Black & Gold frame border + Wisteria blossom clusters
                drawRoundRect(
                    brush = Brush.linearGradient(
                        listOf(NichirinGold, Color(0xFFB45309), NichirinGold)
                    ),
                    topLeft = Offset(3f, 3f),
                    size = Size(w - 6f, h - 6f),
                    cornerRadius = CornerRadius(24f, 24f),
                    style = Stroke(width = 3.2f)
                )
                drawWisteriaCluster(Offset(w * 0.88f, h * 0.14f), scale = w * 0.0028f)
                drawWisteriaCluster(Offset(w * 0.11f, h * 0.86f), scale = w * 0.0024f)
            }
            TcgFrameType.DEMON_CRACKED -> {
                // Black & Crimson border + jagged cracked fissures along frame corners
                drawRoundRect(
                    brush = Brush.linearGradient(
                        listOf(CrimsonBlade, Color(0xFF7F1D1D), CrimsonBlade)
                    ),
                    topLeft = Offset(3f, 3f),
                    size = Size(w - 6f, h - 6f),
                    cornerRadius = CornerRadius(24f, 24f),
                    style = Stroke(width = 3.4f)
                )
                drawDemonCrack(Offset(w * 0.03f, h * 0.22f), Offset(w * 0.14f, h * 0.30f), CrimsonBlade)
                drawDemonCrack(Offset(w * 0.97f, h * 0.18f), Offset(w * 0.84f, h * 0.28f), CrimsonBlade)
                drawDemonCrack(Offset(w * 0.04f, h * 0.78f), Offset(w * 0.17f, h * 0.72f), CrimsonBlade)
                drawDemonCrack(Offset(w * 0.96f, h * 0.82f), Offset(w * 0.82f, h * 0.74f), CrimsonBlade)
            }
            TcgFrameType.LEGENDARY_HOLO -> {
                // Prismatic rainbow + gold holographic foil border & sweeping sheen
                val foilBrush = Brush.sweepGradient(
                    colors = listOf(
                        NichirinGold,
                        Color(0xFF38BDF8),
                        Color(0xFFF472B6),
                        Color(0xFF4ADE80),
                        NichirinGold
                    ),
                    center = Offset(w * 0.5f, h * 0.5f)
                )
                drawRoundRect(
                    brush = foilBrush,
                    topLeft = Offset(3f, 3f),
                    size = Size(w - 6f, h - 6f),
                    cornerRadius = CornerRadius(24f, 24f),
                    style = Stroke(width = 4.2f)
                )
                val bandX = -w * 0.4f + holoProgress * (w * 1.8f)
                drawLine(
                    brush = Brush.linearGradient(
                        listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.22f),
                            NichirinGold.copy(alpha = 0.24f),
                            Color.Transparent
                        ),
                        start = Offset(bandX - 60f, 0f),
                        end = Offset(bandX + 60f, h)
                    ),
                    start = Offset(bandX, 0f),
                    end = Offset(bandX - w * 0.28f, h),
                    strokeWidth = w * 0.28f
                )
            }
        }
    }
}

private fun DrawScope.drawWisteriaCluster(anchor: Offset, scale: Float) {
    val petal = WisteriaAccent.copy(alpha = 0.55f)
    val glow = Color(0xFFE9D5FF).copy(alpha = 0.6f)
    val offsets = listOf(
        0f to 0f, -8f to 10f, 8f to 12f, -4f to 22f, 6f to 24f, 0f to 34f
    )
    offsets.forEachIndexed { idx, (dx, dy) ->
        drawCircle(
            color = if (idx % 2 == 0) petal else glow,
            radius = (5.5f - idx * 0.45f) * scale.coerceIn(0.65f, 1.35f),
            center = Offset(anchor.x + dx * scale, anchor.y + dy * scale)
        )
    }
}

private fun DrawScope.drawDemonCrack(start: Offset, end: Offset, color: Color) {
    val mid1 = Offset(
        start.x + (end.x - start.x) * 0.45f,
        start.y + (end.y - start.y) * 0.25f
    )
    val mid2 = Offset(
        start.x + (end.x - start.x) * 0.72f,
        start.y + (end.y - start.y) * 0.78f
    )
    val crack = Path().apply {
        moveTo(start.x, start.y)
        lineTo(mid1.x, mid1.y)
        lineTo(mid2.x, mid2.y)
        lineTo(end.x, end.y)
    }
    drawPath(
        crack,
        color = color.copy(alpha = 0.75f),
        style = Stroke(width = 2.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

@Composable
fun TcgSceneArtCanvas(
    card: TcgCard,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.52f
        val c1 = card.primaryColor
        val c2 = card.secondaryColor

        // 1. Cinematic atmospheric backdrop
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(c1.copy(alpha = 0.34f), c2.copy(alpha = 0.42f), ObsidianBg),
                center = Offset(cx, cy * 0.88f),
                radius = maxOf(w, h) * 0.72f
            )
        )

        // 2. Ukiyo-e dynamic moon / sun / aura backdrop disc
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(c1.copy(alpha = 0.48f), Color.Transparent),
                center = Offset(cx, cy * 0.85f),
                radius = w * 0.42f
            ),
            radius = w * 0.42f,
            center = Offset(cx, cy * 0.85f)
        )

        // 3. Scene-specific dynamic illustration
        when (card.sceneStyle) {
            TcgSceneStyle.FLAMING_BLACK_BLADE -> {
                drawKatanaDiagonal(w, h, Color(0xFF141418), c1)
                drawFlameSwirl(cx, cy, w * 0.36f, c1, NichirinGold)
            }
            TcgSceneStyle.PINK_FLAMES -> {
                drawFlameSwirl(cx, cy, w * 0.38f, c1, Color(0xFFFCE7F3))
                drawSilhouetteBust(cx, cy + h * 0.08f, w * 0.22f, Color(0xFF1F1622), c1)
            }
            TcgSceneStyle.LIGHTNING_DASH -> {
                drawLightningBolt(w, h, c1)
                drawLightningBolt(w * 0.8f, h * 0.9f, ParchmentText.copy(alpha = 0.7f))
            }
            TcgSceneStyle.BOAR_TWIN_BLADES -> {
                drawCrossedBlades(cx, cy, w * 0.32f, Color(0xFFD6D3D1), c1)
                drawSilhouetteBust(cx, cy + h * 0.06f, w * 0.19f, Color(0xFF334155), c1)
            }
            TcgSceneStyle.FALLING_PETALS -> {
                drawKatanaDiagonal(w, h, ParchmentText, c1)
                drawPetalScatter(w, h, c1, Color(0xFFFDF2F8))
            }
            TcgSceneStyle.GUN_SHORT_BLADE -> {
                drawKatanaDiagonal(w, h, Color(0xFF94A3B8), c1)
                drawCircle(c1.copy(alpha = 0.5f), w * 0.14f, Offset(w * 0.32f, h * 0.42f), style = Stroke(3f))
                drawLine(NichirinGold, Offset(w * 0.25f, h * 0.42f), Offset(w * 0.54f, h * 0.42f), 5f, StrokeCap.Round)
            }
            TcgSceneStyle.STILL_WATER -> {
                for (i in 1..4) {
                    drawOval(
                        color = c1.copy(alpha = 0.6f - i * 0.1f),
                        topLeft = Offset(cx - w * 0.10f * i, h * 0.74f - h * 0.03f * i),
                        size = Size(w * 0.20f * i, h * 0.06f * i),
                        style = Stroke(2.2f)
                    )
                }
                drawKatanaDiagonal(w, h, Color(0xFFE0F2FE), c1)
            }
            TcgSceneStyle.FIRE_DRAGON -> {
                drawFlameSwirl(cx, cy, w * 0.42f, c1, NichirinGold)
                drawArc(
                    color = NichirinGold,
                    startAngle = 170f,
                    sweepAngle = 210f,
                    useCenter = false,
                    topLeft = Offset(cx - w * 0.28f, cy - h * 0.24f),
                    size = Size(w * 0.56f, h * 0.44f),
                    style = Stroke(5.5f, cap = StrokeCap.Round)
                )
            }
            TcgSceneStyle.BUTTERFLIES -> {
                drawButterfly(Offset(cx - w * 0.16f, cy - h * 0.10f), w * 0.09f, c1)
                drawButterfly(Offset(cx + w * 0.18f, cy + h * 0.04f), w * 0.08f, Color(0xFFE9D5FF))
                drawButterfly(Offset(cx, cy - h * 0.22f), w * 0.06f, c1)
                drawSilhouetteBust(cx, cy + h * 0.12f, w * 0.18f, Color(0xFF1F1630), c1)
            }
            TcgSceneStyle.TWIN_CLEAVERS_BLAST -> {
                drawCrossedBlades(cx, cy, w * 0.34f, NichirinGold, c2)
                drawRingBurst(cx, cy, w * 0.36f, c1)
            }
            TcgSceneStyle.WHIP_BLADE -> {
                val whip = Path().apply {
                    moveTo(w * 0.15f, h * 0.78f)
                    cubicTo(w * 0.35f, h * 0.18f, w * 0.65f, h * 0.85f, w * 0.86f, h * 0.22f)
                }
                drawPath(whip, c1, style = Stroke(4.5f, cap = StrokeCap.Round))
                drawPetalScatter(w, h, c1, c2)
            }
            TcgSceneStyle.DRIFTING_MIST -> {
                for (row in 0..3) {
                    val y = h * (0.28f + row * 0.16f)
                    drawLine(
                        brush = Brush.horizontalGradient(listOf(Color.Transparent, c1.copy(alpha = 0.42f), Color.Transparent)),
                        start = Offset(0f, y),
                        end = Offset(w, y - 12f),
                        strokeWidth = 14f,
                        cap = StrokeCap.Round
                    )
                }
                drawKatanaDiagonal(w, h, ParchmentText, c1)
            }
            TcgSceneStyle.WHITE_SNAKE -> {
                val snake = Path().apply {
                    moveTo(w * 0.18f, h * 0.75f)
                    cubicTo(w * 0.85f, h * 0.62f, w * 0.15f, h * 0.36f, w * 0.76f, h * 0.22f)
                }
                drawPath(snake, ObsidianBg, style = Stroke(12f, cap = StrokeCap.Round))
                drawPath(snake, ParchmentText, style = Stroke(6.5f, cap = StrokeCap.Round))
                drawCircle(CrimsonBlade, 4f, Offset(w * 0.76f, h * 0.22f))
            }
            TcgSceneStyle.GREEN_WHIRLWINDS -> {
                for (i in 0..2) {
                    rotate(degrees = (i * 35f), pivot = Offset(cx, cy)) {
                        drawArc(
                            color = c1.copy(alpha = 0.72f),
                            startAngle = 20f,
                            sweepAngle = 220f,
                            useCenter = false,
                            topLeft = Offset(cx - w * (0.18f + i * 0.08f), cy - w * (0.18f + i * 0.08f)),
                            size = Size(w * (0.36f + i * 0.16f), w * (0.36f + i * 0.16f)),
                            style = Stroke(4f, cap = StrokeCap.Round)
                        )
                    }
                }
                drawKatanaDiagonal(w, h, ParchmentText, c1)
            }
            TcgSceneStyle.FLAIL_AND_AXE -> {
                drawLine(c1, Offset(w * 0.22f, h * 0.72f), Offset(w * 0.76f, h * 0.26f), 4f)
                drawCircle(c1, w * 0.11f, Offset(w * 0.28f, h * 0.36f))
                drawCircle(ObsidianBg, w * 0.06f, Offset(w * 0.28f, h * 0.36f))
                drawArc(
                    color = ParchmentText,
                    startAngle = -60f,
                    sweepAngle = 120f,
                    useCenter = true,
                    topLeft = Offset(w * 0.60f, h * 0.50f),
                    size = Size(w * 0.24f, w * 0.24f)
                )
            }
            TcgSceneStyle.SUNRISE_LEGENDARY -> {
                // Blazing golden sunrise rays + black-crimson Nichirin blade
                drawCircle(
                    brush = Brush.radialGradient(listOf(Color.White, NichirinGold, c2.copy(alpha = 0.3f), Color.Transparent)),
                    radius = w * 0.34f,
                    center = Offset(cx, cy * 0.84f)
                )
                for (i in 0 until 12) {
                    val ang = i * (2.0 * PI / 12.0)
                    drawLine(
                        color = NichirinGold.copy(alpha = 0.55f),
                        start = Offset(cx + cos(ang).toFloat() * w * 0.14f, cy * 0.84f + sin(ang).toFloat() * w * 0.14f),
                        end = Offset(cx + cos(ang).toFloat() * w * 0.44f, cy * 0.84f + sin(ang).toFloat() * w * 0.44f),
                        strokeWidth = 2.6f,
                        cap = StrokeCap.Round
                    )
                }
                drawKatanaDiagonal(w, h, Color(0xFF141418), NichirinGold)
            }
            TcgSceneStyle.BLOOD_WHIPS_VOID -> {
                for (i in -1..1) {
                    val whip = Path().apply {
                        moveTo(cx, cy + h * 0.16f)
                        quadraticTo(cx + i * w * 0.34f, cy * 0.7f, cx + i * w * 0.28f, h * 0.16f)
                    }
                    drawPath(whip, c1, style = Stroke(4.5f, cap = StrokeCap.Round))
                }
                drawSilhouetteBust(cx, cy + h * 0.08f, w * 0.22f, Color(0xFF0E090D), c1)
            }
            TcgSceneStyle.SIX_EYES_CRESCENT -> {
                for (i in 0..2) {
                    drawArc(
                        color = c1.copy(alpha = 0.85f),
                        startAngle = 195f + i * 25f,
                        sweepAngle = 140f,
                        useCenter = false,
                        topLeft = Offset(cx - w * (0.20f + i * 0.09f), cy - w * (0.20f + i * 0.09f)),
                        size = Size(w * (0.40f + i * 0.18f), w * (0.40f + i * 0.18f)),
                        style = Stroke(4.5f, cap = StrokeCap.Round)
                    )
                }
                // Six golden demon eyes motif
                val eyeYs = listOf(cy - 18f, cy, cy + 18f)
                eyeYs.forEach { ey ->
                    drawCircle(NichirinGold, 3.6f, Offset(cx - 12f, ey))
                    drawCircle(NichirinGold, 3.6f, Offset(cx + 12f, ey))
                }
            }
            TcgSceneStyle.GOLDEN_FANS_ICE -> {
                drawArc(c2, 200f, 140f, true, Offset(cx - w * 0.30f, cy - h * 0.08f), Size(w * 0.32f, w * 0.32f))
                drawArc(c2, 200f, 140f, true, Offset(cx - w * 0.02f, cy - h * 0.12f), Size(w * 0.32f, w * 0.32f))
                drawSnowflake(Offset(cx, cy + h * 0.10f), w * 0.16f, c1)
            }
            TcgSceneStyle.SNOWFLAKE_SIGIL -> {
                drawSnowflake(Offset(cx, cy), w * 0.30f, c2)
                drawRingBurst(cx, cy, w * 0.22f, c1)
            }
            TcgSceneStyle.EMOTION_CLONES -> {
                drawSilhouetteBust(cx - w * 0.20f, cy - h * 0.04f, w * 0.13f, c2.copy(alpha = 0.7f), c1)
                drawSilhouetteBust(cx + w * 0.20f, cy - h * 0.04f, w * 0.13f, c1.copy(alpha = 0.7f), NichirinGold)
                drawSilhouetteBust(cx, cy + h * 0.10f, w * 0.18f, ObsidianBg, c1)
            }
            TcgSceneStyle.LIVING_POTS_FISH -> {
                drawOval(ParchmentText.copy(alpha = 0.9f), Offset(cx - w * 0.16f, cy - h * 0.02f), Size(w * 0.32f, h * 0.26f))
                drawOval(c1, Offset(cx - w * 0.10f, cy - h * 0.06f), Size(w * 0.20f, h * 0.08f))
                drawCircle(c2, w * 0.05f, Offset(cx - w * 0.20f, cy - h * 0.16f))
                drawCircle(c1, w * 0.04f, Offset(cx + w * 0.22f, cy - h * 0.12f))
            }
            TcgSceneStyle.SASHES_SICKLES -> {
                // Two character silhouettes + pink obi sashes & green blood sickles
                val obi = Path().apply {
                    moveTo(w * 0.14f, h * 0.75f)
                    quadraticTo(cx, h * 0.24f, w * 0.86f, h * 0.68f)
                }
                drawPath(obi, c1, style = Stroke(8f, cap = StrokeCap.Round))
                drawArc(c2, 180f, 160f, false, Offset(cx - w * 0.28f, cy - h * 0.12f), Size(w * 0.32f, w * 0.32f), style = Stroke(5f, cap = StrokeCap.Round))
                drawSilhouetteBust(cx - w * 0.14f, cy + h * 0.08f, w * 0.14f, ObsidianBg, c1)
                drawSilhouetteBust(cx + w * 0.14f, cy + h * 0.06f, w * 0.14f, ObsidianBg, c2)
            }
            TcgSceneStyle.BIWA_INFINITY_CASTLE -> {
                // Geometric shifting shoji grids + Biwa lute
                for (i in 0..2) {
                    rotate(degrees = -12f + i * 12f, pivot = Offset(cx, cy)) {
                        drawRect(c1.copy(alpha = 0.26f), Offset(cx - w * 0.26f, cy - h * 0.20f), Size(w * 0.52f, h * 0.36f), style = Stroke(2f))
                    }
                }
                drawOval(c2, Offset(cx - w * 0.12f, cy - h * 0.02f), Size(w * 0.24f, h * 0.22f))
                drawLine(NichirinGold, Offset(cx, cy + h * 0.16f), Offset(cx, cy - h * 0.24f), 4.5f, StrokeCap.Round)
            }
            TcgSceneStyle.BLACK_THUNDER -> {
                drawLightningBolt(w, h, ObsidianBg)
                drawLightningBolt(w, h, c1.copy(alpha = 0.85f))
            }
            TcgSceneStyle.MUGEN_TRAIN -> {
                drawRect(ObsidianBg, Offset(w * 0.14f, cy - h * 0.04f), Size(w * 0.72f, h * 0.24f))
                drawRect(c1.copy(alpha = 0.75f), Offset(w * 0.14f, cy - h * 0.04f), Size(w * 0.72f, h * 0.24f), style = Stroke(2.2f))
                drawCircle(NichirinGold, w * 0.07f, Offset(w * 0.28f, cy + h * 0.06f))
                drawCircle(c1.copy(alpha = 0.45f), w * 0.12f, Offset(w * 0.34f, cy - h * 0.18f))
            }
            TcgSceneStyle.SPIDER_WEB_MOON -> {
                for (i in 0 until 8) {
                    val ang = i * (2.0 * PI / 8.0)
                    drawLine(c1.copy(alpha = 0.45f), Offset(cx, cy), Offset(cx + cos(ang).toFloat() * w * 0.44f, cy + sin(ang).toFloat() * w * 0.44f), 1.4f)
                }
                drawCircle(c1.copy(alpha = 0.38f), w * 0.22f, Offset(cx, cy), style = Stroke(1.3f))
                drawCircle(c1.copy(alpha = 0.32f), w * 0.35f, Offset(cx, cy), style = Stroke(1.3f))
                drawCircle(c2.copy(alpha = 0.85f), w * 0.12f, Offset(cx, cy - h * 0.16f))
            }
            TcgSceneStyle.TSUZUMI_DRUMS -> {
                listOf(Offset(cx, cy - h * 0.14f), Offset(cx - w * 0.18f, cy + h * 0.08f), Offset(cx + w * 0.18f, cy + h * 0.08f)).forEach { p ->
                    drawCircle(c1, w * 0.11f, p)
                    drawCircle(ObsidianBg, w * 0.08f, p, style = Stroke(2f))
                }
            }
            TcgSceneStyle.WISTERIA_FOREST_ARMS -> {
                for (i in -2..2) {
                    drawLine(c1.copy(alpha = 0.7f), Offset(cx + i * 16f, h * 0.86f), Offset(cx + i * 24f, cy - h * 0.14f), 5f, StrokeCap.Round)
                }
                drawWisteriaCluster(Offset(w * 0.24f, h * 0.20f), 1.2f)
                drawWisteriaCluster(Offset(w * 0.76f, h * 0.24f), 1.2f)
            }
            TcgSceneStyle.TEMARI_ARROWS -> {
                drawCircle(c1, w * 0.13f, Offset(cx - w * 0.14f, cy + h * 0.02f))
                drawCircle(NichirinGold, w * 0.13f, Offset(cx - w * 0.14f, cy + h * 0.02f), style = Stroke(2f))
                drawLine(c2, Offset(cx + w * 0.06f, cy + h * 0.16f), Offset(cx + w * 0.26f, cy - h * 0.16f), 5f, StrokeCap.Round)
                drawSilhouetteBust(cx - w * 0.14f, cy + h * 0.14f, w * 0.12f, ObsidianBg, c1)
                drawSilhouetteBust(cx + w * 0.16f, cy + h * 0.12f, w * 0.12f, ObsidianBg, c2)
            }
            TcgSceneStyle.TAMAYO_APOTHECARY -> {
                drawWisteriaCluster(Offset(cx, h * 0.22f), 1.4f)
                drawCircle(c1.copy(alpha = 0.35f), w * 0.26f, Offset(cx, cy), style = Stroke(2.4f))
                drawSilhouetteBust(cx, cy + h * 0.08f, w * 0.20f, ObsidianBg, c1)
            }
            TcgSceneStyle.YUSHIRO_TALISMAN -> {
                drawRect(ParchmentText.copy(alpha = 0.92f), Offset(cx - w * 0.09f, cy - h * 0.18f), Size(w * 0.18f, h * 0.34f))
                drawCircle(c1, w * 0.06f, Offset(cx, cy - h * 0.02f), style = Stroke(2.4f))
            }
            TcgSceneStyle.UBUYASHIKI_LANTERN -> {
                drawWisteriaCluster(Offset(w * 0.22f, h * 0.20f), 1.3f)
                drawWisteriaCluster(Offset(w * 0.78f, h * 0.20f), 1.3f)
                drawOval(NichirinGold.copy(alpha = 0.85f), Offset(cx - w * 0.13f, cy - h * 0.14f), Size(w * 0.26f, h * 0.28f))
            }
            TcgSceneStyle.UROKODAKI_MASK -> {
                drawCircle(c2, w * 0.22f, Offset(cx, cy - h * 0.04f))
                drawLine(NichirinGold, Offset(cx, cy - h * 0.04f), Offset(cx, cy + h * 0.10f), 7f, StrokeCap.Round)
                drawCircle(ObsidianBg, w * 0.04f, Offset(cx - w * 0.08f, cy - h * 0.08f))
                drawCircle(ObsidianBg, w * 0.04f, Offset(cx + w * 0.08f, cy - h * 0.08f))
            }
        }

        // 4. Grounding bottom atmospheric vignette
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color.Transparent, ObsidianBg.copy(alpha = 0.65f)),
                startY = h * 0.68f,
                endY = h
            )
        )
    }
}

private fun DrawScope.drawKatanaDiagonal(w: Float, h: Float, bladeColor: Color, auraColor: Color) {
    drawLine(auraColor.copy(alpha = 0.45f), Offset(w * 0.16f, h * 0.82f), Offset(w * 0.84f, h * 0.18f), 14f, StrokeCap.Round)
    drawLine(bladeColor, Offset(w * 0.18f, h * 0.80f), Offset(w * 0.82f, h * 0.20f), 5.5f, StrokeCap.Round)
    drawCircle(NichirinGold, 5.5f, Offset(w * 0.30f, h * 0.68f))
}

private fun DrawScope.drawCrossedBlades(cx: Float, cy: Float, r: Float, bladeColor: Color, accent: Color) {
    drawLine(accent.copy(alpha = 0.45f), Offset(cx - r, cy + r), Offset(cx + r, cy - r), 11f, StrokeCap.Round)
    drawLine(accent.copy(alpha = 0.45f), Offset(cx + r, cy + r), Offset(cx - r, cy - r), 11f, StrokeCap.Round)
    drawLine(bladeColor, Offset(cx - r, cy + r), Offset(cx + r, cy - r), 4.5f, StrokeCap.Round)
    drawLine(bladeColor, Offset(cx + r, cy + r), Offset(cx - r, cy - r), 4.5f, StrokeCap.Round)
}

private fun DrawScope.drawFlameSwirl(cx: Float, cy: Float, radius: Float, outer: Color, inner: Color) {
    drawArc(
        color = outer.copy(alpha = 0.8f),
        startAngle = 140f,
        sweepAngle = 240f,
        useCenter = false,
        topLeft = Offset(cx - radius, cy - radius),
        size = Size(radius * 2f, radius * 2f),
        style = Stroke(8f, cap = StrokeCap.Round)
    )
    drawArc(
        color = inner.copy(alpha = 0.85f),
        startAngle = 210f,
        sweepAngle = 170f,
        useCenter = false,
        topLeft = Offset(cx - radius * 0.72f, cy - radius * 0.72f),
        size = Size(radius * 1.44f, radius * 1.44f),
        style = Stroke(4.5f, cap = StrokeCap.Round)
    )
}

private fun DrawScope.drawLightningBolt(w: Float, h: Float, color: Color) {
    val bolt = Path().apply {
        moveTo(w * 0.68f, h * 0.14f)
        lineTo(w * 0.34f, h * 0.48f)
        lineTo(w * 0.56f, h * 0.48f)
        lineTo(w * 0.28f, h * 0.86f)
    }
    drawPath(bolt, color, style = Stroke(5.2f, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawSilhouetteBust(cx: Float, cy: Float, r: Float, fill: Color, rim: Color) {
    drawCircle(fill, r * 0.48f, Offset(cx, cy - r * 0.55f))
    drawCircle(rim, r * 0.48f, Offset(cx, cy - r * 0.55f), style = Stroke(2f))
    drawArc(fill, 180f, 180f, true, Offset(cx - r * 0.9f, cy - r * 0.15f), Size(r * 1.8f, r * 1.5f))
    drawArc(rim, 180f, 180f, false, Offset(cx - r * 0.9f, cy - r * 0.15f), Size(r * 1.8f, r * 1.5f), style = Stroke(2f))
}

private fun DrawScope.drawPetalScatter(w: Float, h: Float, c1: Color, c2: Color) {
    val pts = listOf(0.22f to 0.26f, 0.76f to 0.32f, 0.34f to 0.68f, 0.74f to 0.72f, 0.52f to 0.22f)
    pts.forEachIndexed { i, (px, py) ->
        drawOval(
            color = if (i % 2 == 0) c1 else c2,
            topLeft = Offset(w * px, h * py),
            size = Size(w * 0.07f, w * 0.04f)
        )
    }
}

private fun DrawScope.drawButterfly(center: Offset, wingR: Float, color: Color) {
    drawCircle(color.copy(alpha = 0.85f), wingR, Offset(center.x - wingR * 0.65f, center.y))
    drawCircle(color.copy(alpha = 0.85f), wingR, Offset(center.x + wingR * 0.65f, center.y))
}

private fun DrawScope.drawRingBurst(cx: Float, cy: Float, radius: Float, color: Color) {
    drawCircle(color.copy(alpha = 0.55f), radius, Offset(cx, cy), style = Stroke(3f))
    drawCircle(NichirinGold.copy(alpha = 0.55f), radius * 0.68f, Offset(cx, cy), style = Stroke(2f))
}

private fun DrawScope.drawSnowflake(center: Offset, r: Float, color: Color) {
    for (i in 0 until 6) {
        val ang = i * (PI / 3.0)
        drawLine(
            color = color.copy(alpha = 0.8f),
            start = center,
            end = Offset(center.x + cos(ang).toFloat() * r, center.y + sin(ang).toFloat() * r),
            strokeWidth = 2.6f,
            cap = StrokeCap.Round
        )
    }
}

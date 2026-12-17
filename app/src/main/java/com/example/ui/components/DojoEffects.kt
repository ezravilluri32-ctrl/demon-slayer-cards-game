package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.BreathingSuit
import com.example.game.ParticleBurstEvent
import com.example.game.TechniqueCutIn
import com.example.ui.theme.NichirinGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.WisteriaAccent
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class PetalSeed(
    val xFraction: Float,
    val yOffset: Float,
    val speed: Float,
    val size: Float,
    val driftPhase: Float
)

@Composable
fun DojoBackdropCanvas(
    activeSuit: BreathingSuit,
    modifier: Modifier = Modifier
) {
    val ambientGlow by animateColorAsState(
        targetValue = activeSuit.midColor,
        animationSpec = tween(durationMillis = 700),
        label = "ambientSuitGlow"
    )
    val petals = remember {
        val rng = Random(42)
        List(18) {
            PetalSeed(
                xFraction = rng.nextFloat(),
                yOffset = rng.nextFloat(),
                speed = 0.55f + rng.nextFloat() * 0.75f,
                size = 3.5f + rng.nextFloat() * 4.5f,
                driftPhase = rng.nextFloat() * (2f * PI.toFloat())
            )
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "wisteriaDrift")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "petalProgress"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(color = ObsidianBg)

        // Subtle atmospheric top-center radial glow keyed to active Breathing Style
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ambientGlow.copy(alpha = 0.20f), Color.Transparent),
                center = Offset(size.width * 0.5f, size.height * 0.38f),
                radius = maxOf(size.width, size.height) * 0.62f
            ),
            radius = maxOf(size.width, size.height) * 0.62f,
            center = Offset(size.width * 0.5f, size.height * 0.38f)
        )

        // Subtle bottom-left wisteria mist accent
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(WisteriaAccent.copy(alpha = 0.08f), Color.Transparent),
                center = Offset(size.width * 0.15f, size.height * 0.85f),
                radius = size.minDimension * 0.7f
            ),
            radius = size.minDimension * 0.7f,
            center = Offset(size.width * 0.15f, size.height * 0.85f)
        )

        // Gentle drifting Wisteria petals
        petals.forEach { p ->
            val yFrac = (p.yOffset + progress * p.speed) % 1f
            val y = yFrac * (size.height + 40f) - 20f
            val sway = sin(progress * 2f * PI.toFloat() * 2f + p.driftPhase) * 28f
            val x = (p.xFraction * size.width + sway + size.width) % size.width
            rotate(degrees = (progress * 360f + p.driftPhase * 57f) % 360f, pivot = Offset(x, y)) {
                drawOval(
                    color = WisteriaAccent.copy(alpha = 0.18f),
                    topLeft = Offset(x - p.size, y - p.size * 0.55f),
                    size = Size(p.size * 2f, p.size * 1.1f)
                )
            }
        }
    }
}

private data class BurstParticle(
    val angle: Float,
    val speed: Float,
    val spin: Float,
    val radius: Float,
    val color: Color,
    val streakFactor: Float
)

private data class ChainSlashArc(
    val startAngle: Float,
    val sweepAngle: Float,
    val radiusFraction: Float,
    val thickness: Float,
    val color: Color
)

private data class LightningArcSeed(
    val baseAngle: Float,
    val jitterSeed: Float,
    val reachFraction: Float
)

@Composable
fun ParticleBurstOverlay(
    burstEvent: ParticleBurstEvent?,
    modifier: Modifier = Modifier
) {
    var activeParticles by remember { mutableStateOf<List<BurstParticle>>(emptyList()) }
    var activeSlashes by remember { mutableStateOf<List<ChainSlashArc>>(emptyList()) }
    var activeBolts by remember { mutableStateOf<List<LightningArcSeed>>(emptyList()) }
    var activeSuit by remember { mutableStateOf(BreathingSuit.WATER) }
    var isChainBurst by remember { mutableStateOf(false) }
    var burstChainLen by remember { mutableStateOf(1) }
    var elapsed by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(burstEvent?.id) {
        if (burstEvent == null) return@LaunchedEffect
        val rng = Random(burstEvent.id)
        val suit = burstEvent.suit
        val chainBoost = burstEvent.isChainExplosion
        val len = burstEvent.chainLength.coerceAtLeast(1)

        activeSuit = suit
        isChainBurst = chainBoost
        burstChainLen = len

        val secondaryTint = when (suit) {
            BreathingSuit.WATER -> Color(0xFFBAE6FD)
            BreathingSuit.FLAME -> Color(0xFFFDE047)
            BreathingSuit.THUNDER -> Color(0xFFFFFFFF)
            BreathingSuit.BEAST -> Color(0xFF6EE7B7)
            BreathingSuit.DEMON -> Color(0xFFF472B6)
        }

        val maxCount = if (chainBoost) 130 else 60
        activeParticles = List(burstEvent.count.coerceAtMost(maxCount)) { i ->
            val angle = rng.nextFloat() * 2f * PI.toFloat()
            val baseSpeed = if (chainBoost) 260f + len * 45f else 170f
            val speed = baseSpeed + rng.nextFloat() * (if (chainBoost) 780f else 440f)
            val spinSign = if (i % 2 == 0) 1f else -1f
            val spin = when (suit) {
                BreathingSuit.WATER -> spinSign * (1.2f + rng.nextFloat() * 1.4f)
                BreathingSuit.FLAME -> spinSign * (0.4f + rng.nextFloat() * 0.7f)
                BreathingSuit.BEAST -> spinSign * (0.9f + rng.nextFloat() * 1.1f)
                else -> spinSign * (0.3f + rng.nextFloat() * 0.6f)
            }
            BurstParticle(
                angle = angle,
                speed = speed,
                spin = spin,
                radius = (if (chainBoost) 4.5f else 3.8f) + rng.nextFloat() * (if (chainBoost) 8.5f else 6.5f),
                color = when (i % 4) {
                    0 -> NichirinGold
                    1 -> secondaryTint
                    else -> suit.primaryColor
                },
                streakFactor = if (chainBoost) 0.055f + rng.nextFloat() * 0.055f else 0.03f
            )
        }

        activeSlashes = if (chainBoost) {
            List((len + 1).coerceIn(2, 5)) { i ->
                ChainSlashArc(
                    startAngle = rng.nextFloat() * 360f,
                    sweepAngle = (110f + rng.nextFloat() * 95f) * if (i % 2 == 0) 1f else -1f,
                    radiusFraction = 0.20f + i * 0.075f,
                    thickness = 6f + (len * 1.8f).coerceAtMost(10f),
                    color = if (i % 2 == 0) suit.primaryColor else NichirinGold
                )
            }
        } else {
            emptyList()
        }

        activeBolts = if (chainBoost && (suit == BreathingSuit.THUNDER || suit == BreathingSuit.BEAST)) {
            List((4 + len * 2).coerceAtMost(12)) { i ->
                LightningArcSeed(
                    baseAngle = (i * (2f * PI.toFloat() / (4 + len * 2))) + rng.nextFloat() * 0.35f,
                    jitterSeed = rng.nextFloat() * 100f,
                    reachFraction = 0.32f + rng.nextFloat() * 0.26f
                )
            }
        } else {
            emptyList()
        }

        val durationNs = if (chainBoost) 920_000_000f else 660_000_000f
        elapsed = 0f
        val startNs = withFrameNanos { it }
        while (elapsed < 1f) {
            val nowNs = withFrameNanos { it }
            elapsed = ((nowNs - startNs) / durationNs).coerceIn(0f, 1f)
        }
        activeParticles = emptyList()
        activeSlashes = emptyList()
        activeBolts = emptyList()
    }

    if (activeParticles.isNotEmpty() && elapsed < 1f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.45f
            val alpha = (1f - elapsed).coerceIn(0f, 1f)

            // 1. Brief Elemental Flash & Dual Expanding Shockwave Rings on Chains
            if (isChainBurst) {
                val flashAlpha = ((1f - elapsed * 3.4f).coerceIn(0f, 1f)) * 0.30f
                if (flashAlpha > 0.01f) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                NichirinGold.copy(alpha = flashAlpha * 0.9f),
                                activeSuit.primaryColor.copy(alpha = flashAlpha),
                                Color.Transparent
                            ),
                            center = Offset(cx, cy),
                            radius = size.minDimension * 0.72f
                        ),
                        radius = size.minDimension * 0.72f,
                        center = Offset(cx, cy)
                    )
                }

                val outerRadius = (0.08f + elapsed * 0.62f) * size.minDimension
                drawCircle(
                    color = activeSuit.primaryColor.copy(alpha = alpha * 0.78f),
                    radius = outerRadius,
                    center = Offset(cx, cy),
                    style = Stroke(width = (10f * (1f - elapsed * 0.75f)).coerceAtLeast(1.5f))
                )

                val innerProgress = (elapsed - 0.06f).coerceIn(0f, 1f)
                if (innerProgress > 0f) {
                    val innerRadius = (0.05f + innerProgress * 0.48f) * size.minDimension
                    drawCircle(
                        color = NichirinGold.copy(alpha = (1f - innerProgress) * 0.85f),
                        radius = innerRadius,
                        center = Offset(cx, cy),
                        style = Stroke(width = (5f * (1f - innerProgress * 0.65f)).coerceAtLeast(1f))
                    )
                }

                // 2. Sweeping Katana / Breathing Slash Arcs
                val slashFade = (1f - elapsed * 1.45f).coerceIn(0f, 1f)
                if (slashFade > 0.01f) {
                    val slashGrow = (elapsed * 2.6f).coerceIn(0f, 1f)
                    activeSlashes.forEach { arc ->
                        val r = size.minDimension * arc.radiusFraction * (0.75f + elapsed * 0.55f)
                        drawArc(
                            color = arc.color.copy(alpha = slashFade * 0.85f),
                            startAngle = arc.startAngle + elapsed * 65f,
                            sweepAngle = arc.sweepAngle * slashGrow,
                            useCenter = false,
                            topLeft = Offset(cx - r, cy - r),
                            size = Size(r * 2f, r * 2f),
                            style = Stroke(
                                width = arc.thickness * slashFade,
                                cap = StrokeCap.Round
                            )
                        )
                    }
                }

                // 3. Radial Thunder / Beast Fang Jagged Streaks
                if (activeBolts.isNotEmpty() && elapsed < 0.52f) {
                    val boltAlpha = (1f - elapsed / 0.52f).coerceIn(0f, 1f)
                    activeBolts.forEach { bolt ->
                        val path = Path().apply {
                            moveTo(cx, cy)
                            val segments = 5
                            for (seg in 1..segments) {
                                val frac = seg / segments.toFloat()
                                val dist = size.minDimension * bolt.reachFraction * frac * (0.4f + elapsed * 1.35f)
                                val zig = sin(bolt.jitterSeed + seg * 2.7f + elapsed * 24f) * (22f * frac)
                                val perpAngle = bolt.baseAngle + (PI.toFloat() / 2f)
                                val px = cx + cos(bolt.baseAngle) * dist + cos(perpAngle) * zig
                                val py = cy + sin(bolt.baseAngle) * dist + sin(perpAngle) * zig
                                lineTo(px, py)
                            }
                        }
                        drawPath(
                            path = path,
                            color = activeSuit.primaryColor.copy(alpha = boltAlpha * 0.9f),
                            style = Stroke(width = 4.5f * boltAlpha, cap = StrokeCap.Round)
                        )
                        drawPath(
                            path = path,
                            color = Color.White.copy(alpha = boltAlpha * 0.75f),
                            style = Stroke(width = 1.8f * boltAlpha, cap = StrokeCap.Round)
                        )
                    }
                }
            }

            // 4. Elemental Velocity-Trailed Particles
            val gravityY = when (activeSuit) {
                BreathingSuit.FLAME -> -240f
                BreathingSuit.THUNDER -> 40f
                else -> 195f
            }
            activeParticles.forEach { pt ->
                val curAngle = pt.angle + pt.spin * elapsed
                val prevT = (elapsed - pt.streakFactor).coerceAtLeast(0f)
                val prevAngle = pt.angle + pt.spin * prevT

                val dist = pt.speed * (elapsed - 0.18f * elapsed * elapsed)
                val prevDist = pt.speed * (prevT - 0.18f * prevT * prevT)

                val x = cx + cos(curAngle) * dist
                val y = cy + sin(curAngle) * dist + gravityY * elapsed * elapsed
                val px = cx + cos(prevAngle) * prevDist
                val py = cy + sin(prevAngle) * prevDist + gravityY * prevT * prevT

                val pRadius = pt.radius * (1f - elapsed * 0.55f)
                if (isChainBurst) {
                    drawLine(
                        color = pt.color.copy(alpha = alpha * 0.72f),
                        start = Offset(px, py),
                        end = Offset(x, y),
                        strokeWidth = (pRadius * 1.15f).coerceAtLeast(1.5f),
                        cap = StrokeCap.Round
                    )
                }
                drawCircle(
                    color = pt.color.copy(alpha = alpha * 0.90f),
                    radius = pRadius,
                    center = Offset(x, y)
                )
            }
        }
    }
}

@Composable
fun TechniqueCutInOverlay(
    cutIn: TechniqueCutIn?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = cutIn != null,
            enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.92f, animationSpec = tween(180)),
            exit = fadeOut(tween(220)) + scaleOut(targetScale = 1.04f, animationSpec = tween(220))
        ) {
            if (cutIn != null) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(thickness = 1.5.dp, color = cutIn.suit.primaryColor.copy(alpha = 0.85f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        ObsidianBg.copy(alpha = 0.15f),
                                        cutIn.suit.deepColor.copy(alpha = 0.96f),
                                        cutIn.suit.midColor.copy(alpha = 0.92f),
                                        cutIn.suit.deepColor.copy(alpha = 0.96f),
                                        ObsidianBg.copy(alpha = 0.15f)
                                    )
                                )
                            )
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CharacterCrestAvatar(
                            characterId = cutIn.characterId,
                            size = 54.dp,
                            isActive = true
                        )
                        Column(
                            modifier = Modifier.padding(start = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = cutIn.jpText,
                                style = MaterialTheme.typography.labelMedium,
                                color = NichirinGold,
                                letterSpacing = 2.4.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = cutIn.enText,
                                style = MaterialTheme.typography.headlineMedium,
                                color = ParchmentText,
                                fontWeight = FontWeight.Black,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    HorizontalDivider(thickness = 1.5.dp, color = cutIn.suit.primaryColor.copy(alpha = 0.85f))
                }
            }
        }
    }
}

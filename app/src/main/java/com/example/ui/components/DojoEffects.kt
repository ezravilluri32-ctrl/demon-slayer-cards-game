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
    val vx: Float,
    val vy: Float,
    val radius: Float,
    val color: Color
)

@Composable
fun ParticleBurstOverlay(
    burstEvent: ParticleBurstEvent?,
    modifier: Modifier = Modifier
) {
    var activeParticles by remember { mutableStateOf<List<BurstParticle>>(emptyList()) }
    var elapsed by remember { mutableFloatStateOf(1f) }

    LaunchedEffect(burstEvent?.id) {
        if (burstEvent == null) return@LaunchedEffect
        val rng = Random(burstEvent.id)
        val baseColor = burstEvent.suit.primaryColor
        activeParticles = List(burstEvent.count.coerceAtMost(60)) { i ->
            val angle = rng.nextFloat() * 2f * PI.toFloat()
            val speed = 160f + rng.nextFloat() * 440f
            BurstParticle(
                vx = cos(angle) * speed,
                vy = sin(angle) * speed,
                radius = 4f + rng.nextFloat() * 7f,
                color = if (i % 4 == 0) NichirinGold else baseColor
            )
        }
        elapsed = 0f
        val startNs = withFrameNanos { it }
        while (elapsed < 1f) {
            val nowNs = withFrameNanos { it }
            elapsed = ((nowNs - startNs) / 680_000_000f).coerceIn(0f, 1f)
        }
        activeParticles = emptyList()
    }

    if (activeParticles.isNotEmpty() && elapsed < 1f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.46f
            val alpha = (1f - elapsed).coerceIn(0f, 1f)
            activeParticles.forEach { pt ->
                val x = cx + pt.vx * elapsed
                val y = cy + pt.vy * elapsed + 210f * elapsed * elapsed
                drawCircle(
                    color = pt.color.copy(alpha = alpha * 0.85f),
                    radius = pt.radius * (1f - elapsed * 0.55f),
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

package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateRectAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.SportsKabaddi
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.GameViewModel
import com.example.ui.theme.CrimsonBlade
import com.example.ui.theme.LacquerSurface
import com.example.ui.theme.LacquerSurfaceElevated
import com.example.ui.theme.NichirinGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.WaterPrimary

object TourTargetIds {
    const val HEADER_SCORE = "tour_header_score"
    const val CODEX_BUTTON = "tour_codex_button"
    const val TOUR_BUTTON = "tour_replay_button"
    const val UTILITY_CONTROLS = "tour_utility_controls"
    const val SETUP_BUTTON = "tour_setup_button"
    const val OPPONENTS_STRIP = "tour_opponents_strip"
    const val TURN_CHIPS = "tour_turn_chips"
    const val DRAW_PILE = "tour_draw_pile"
    const val ACTIVE_FORM = "tour_active_form"
    const val CONCENTRATION_GAUGE = "tour_concentration_gauge"
    const val TACTICAL_ACTIONS = "tour_tactical_actions"
    const val PLAYER_HAND = "tour_player_hand"
}

class TourTargetRegistry {
    val targets = mutableStateMapOf<String, Rect>()

    fun update(id: String, rect: Rect) {
        val prev = targets[id]
        if (prev == null ||
            kotlin.math.abs(prev.left - rect.left) > 1f ||
            kotlin.math.abs(prev.top - rect.top) > 1f ||
            kotlin.math.abs(prev.width - rect.width) > 1f ||
            kotlin.math.abs(prev.height - rect.height) > 1f
        ) {
            targets[id] = rect
        }
    }
}

fun Modifier.tourTarget(id: String, registry: TourTargetRegistry): Modifier = composed {
    this.onGloballyPositioned { coords ->
        if (coords.isAttached) {
            registry.update(id, coords.boundsInRoot())
        }
    }
}

private data class SpotlightTourStep(
    val targetId: String,
    val badge: String,
    val title: String,
    val description: String,
    val tip: String,
    val icon: ImageVector,
    val accentColor: Color
)

private val spotlightTourSteps = listOf(
    SpotlightTourStep(
        targetId = TourTargetIds.HEADER_SCORE,
        badge = "HEADER • ROUND & SCORE",
        title = "500-Pt Match & Slayer Score",
        description = "Tracks your live Slayer Score, current Round #, and active Rule Preset. Winning a round scores opponents' leftover cards (0–9 face value, 20 Actions, 50 Wilds) toward the 500-pt Match Goal!",
        tip = "Tip: Chains (+35×N) and Hinokami finishers also boost your All-Time Best Score.",
        icon = Icons.Rounded.EmojiEvents,
        accentColor = NichirinGold
    ),
    SpotlightTourStep(
        targetId = TourTargetIds.CODEX_BUTTON,
        badge = "34-CARD CODEX & CLASH",
        title = "Collectible Card Codex",
        description = "Opens the 34-card 3:4 Demon Slayer Trading Card Codex featuring all 16 Heroes (including Legendary Yoriichi), 14 Villains, and 4 Support cards. Tap any card to copy its Master Prompt or battle in 1v1 TCG Clash!",
        tip = "Tip: Filter by Heroes, Villains, Support, or Legendary anytime.",
        icon = Icons.Rounded.CollectionsBookmark,
        accentColor = NichirinGold
    ),
    SpotlightTourStep(
        targetId = TourTargetIds.TOUR_BUTTON,
        badge = "COMPONENT TOUR",
        title = "Replay Guide Anytime",
        description = "Tap this Compass icon whenever you want to replay this interactive walkthrough of every component on screen.",
        tip = "Tip: You can tap Skip at any step to jump straight into combat.",
        icon = Icons.Rounded.Explore,
        accentColor = WaterPrimary
    ),
    SpotlightTourStep(
        targetId = TourTargetIds.UTILITY_CONTROLS,
        badge = "INSPECT • SOUND • RULEBOOK",
        title = "Utility Controls",
        description = "Inspect toggles Art Zoom (tap any card to read its lore & UNO points). Sound toggles blade & taiko audio, and Rules opens the full Nichirin UNO Rulebook.",
        tip = "Tip: On compact phones, these tools live neatly inside the More (⋮) menu.",
        icon = Icons.Rounded.MoreHoriz,
        accentColor = ParchmentText
    ),
    SpotlightTourStep(
        targetId = TourTargetIds.SETUP_BUTTON,
        badge = "MODES & HOUSE RULES",
        title = "Battle Setup & UNO Presets",
        description = "Tap Crossed Swords to switch Solo AI (1v1–4P) or Pass & Play, pick a Preset (Corps Balanced, Classic UNO, Hashira Chaos), or toggle 7-0 Swaps, +4 Challenges, Draw Stacking, & Force Play.",
        tip = "Tip: Enable 7-0 Swaps to trade hands on 7 and rotate all hands on 0!",
        icon = Icons.Rounded.SportsKabaddi,
        accentColor = CrimsonBlade
    ),
    SpotlightTourStep(
        targetId = TourTargetIds.OPPONENTS_STRIP,
        badge = "RIVAL SLAYERS & DEMONS",
        title = "Opponent Status Strip",
        description = "Shows every rival's character emblem, card count, and Total Concentration bar. Watch for rivals who hit 1 card without shouting HINOKAMI—you can catch them for a +2 penalty!",
        tip = "Tip: If a rival forgets HINOKAMI at 1 card, hit the urgent Catch (+2) button fast!",
        icon = Icons.Rounded.Groups,
        accentColor = WaterPrimary
    ),
    SpotlightTourStep(
        targetId = TourTargetIds.TURN_CHIPS,
        badge = "TURN FLOW & DRAW STACK",
        title = "Turn & Penalty Indicators",
        description = "Shows whose turn it is, rotation direction (in 1v1, Deflect Reverse acts as Skip!), and any active +2/+4 Draw Stack on the table.",
        tip = "Tip: When targeted by Moon +4, you can Challenge if you suspect a bluff!",
        icon = Icons.Rounded.LocalFireDepartment,
        accentColor = CrimsonBlade
    ),
    SpotlightTourStep(
        targetId = TourTargetIds.DRAW_PILE,
        badge = "108-CARD CORPS SUPPLY",
        title = "Draw Pile",
        description = "Tap this deck on your turn to draw 1 card—if it matches, you can Play Now or Keep & Pass! When the deck runs empty, discards automatically reshuffle.",
        tip = "Tip: Keep Force Play OFF for tactical choice, or ON for lightning-fast rounds.",
        icon = Icons.Rounded.Layers,
        accentColor = NichirinGold
    ),
    SpotlightTourStep(
        targetId = TourTargetIds.ACTIVE_FORM,
        badge = "CENTER DISCARD PILE",
        title = "Active Breathing Form",
        description = "Displays the current card and active Breathing Style. Match its Style, Number (0–9), or Action, or play a Hashira Wild / Moon +4. Tap it anytime to inspect its lore!",
        tip = "Tip: Playing Moon +4 while holding the active suit is a bluff—rivals can challenge you!",
        icon = Icons.Rounded.Style,
        accentColor = WaterPrimary
    ),
    SpotlightTourStep(
        targetId = TourTargetIds.CONCENTRATION_GAUGE,
        badge = "ULTIMATE ENERGY BAR",
        title = "Total Concentration Gauge",
        description = "Playing cards charges your Gauge (+15% standard, +20% per card in Chains). Reach 100% to unlock Hinokami Kagura! (Hidden in Classic UNO preset for strict purists.)",
        tip = "Tip: Save 100% Gauge to burn 2 cards and force every rival to draw 1.",
        icon = Icons.Rounded.Bolt,
        accentColor = NichirinGold
    ),
    SpotlightTourStep(
        targetId = TourTargetIds.TACTICAL_ACTIONS,
        badge = "COMBAT & UNO CALLOUTS",
        title = "Hinokami, Chain & Catch (+2)",
        description = "• Call Hinokami!: Shout at ≤2 cards so rivals can't penalize you +2!\n• Catch (+2): Appears if a rival drops to 1 card unprotected.\n• Chain Mode: Link ascending same-suit numbers (e.g. 2→3→4).\n• Hinokami Kagura: 100% Ultimate.",
        tip = "Tip: Always shout Call Hinokami! when playing down to your final card.",
        icon = Icons.Rounded.WbSunny,
        accentColor = CrimsonBlade
    ),
    SpotlightTourStep(
        targetId = TourTargetIds.PLAYER_HAND,
        badge = "YOUR HAND",
        title = "Playable & Locked Cards",
        description = "Playable cards lift and glow Gold or Crimson; dimmed cards don't match yet. Tap any glowing card to play—or enable Chain Mode to unleash ascending same-suit runs in one strike!",
        tip = "Tip: Save one Deflect (REV) or Hashira Wild to escape enemy +2/+4 stacks.",
        icon = Icons.Rounded.AutoAwesome,
        accentColor = NichirinGold
    )
)

@Composable
fun SpotlightTourOverlay(
    stepIndex: Int,
    registry: TourTargetRegistry,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onFinish: () -> Unit
) {
    val safeIndex = stepIndex.coerceIn(0, spotlightTourSteps.lastIndex)
    val step = spotlightTourSteps[safeIndex]
    val isLastStep = safeIndex == spotlightTourSteps.lastIndex
    val density = LocalDensity.current
    val padPx = with(density) { 8.dp.toPx() }
    val cornerPx = with(density) { 16.dp.toPx() }

    val pulseTransition = rememberInfiniteTransition(label = "spotlightPulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val rawTarget = registry.targets[step.targetId] ?: Rect.Zero
    val hasValidTarget = rawTarget.width > 4f && rawTarget.height > 4f
    val paddedTarget = if (hasValidTarget) {
        Rect(
            left = rawTarget.left - padPx,
            top = rawTarget.top - padPx,
            right = rawTarget.right + padPx,
            bottom = rawTarget.bottom + padPx
        )
    } else {
        Rect.Zero
    }

    val animatedTarget by animateRectAsState(
        targetValue = paddedTarget,
        animationSpec = spring(stiffness = 380f, dampingRatio = 0.85f),
        label = "spotlightBounds"
    )

    val scrimInteraction = remember { MutableInteractionSource() }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .testTag("guided_tour_dialog")
            .clickable(
                interactionSource = scrimInteraction,
                indication = null,
                onClick = {}
            )
    ) {
        val screenHeightPx = with(density) { maxHeight.toPx() }
        val maxBodyHeight = (maxHeight * 0.30f).coerceAtLeast(120.dp)

        // Dark Scrim with Illuminated Cutout around the real component
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
        ) {
            drawRect(color = ObsidianBg.copy(alpha = 0.80f))

            if (hasValidTarget && animatedTarget.width > 4f && animatedTarget.height > 4f) {
                drawRoundRect(
                    color = Color.Transparent,
                    topLeft = Offset(animatedTarget.left, animatedTarget.top),
                    size = Size(animatedTarget.width, animatedTarget.height),
                    cornerRadius = CornerRadius(cornerPx, cornerPx),
                    blendMode = BlendMode.Clear
                )
                drawRoundRect(
                    color = step.accentColor.copy(alpha = pulseAlpha),
                    topLeft = Offset(animatedTarget.left, animatedTarget.top),
                    size = Size(animatedTarget.width, animatedTarget.height),
                    cornerRadius = CornerRadius(cornerPx, cornerPx),
                    style = Stroke(width = 3.dp.toPx())
                )
            }
        }

        // Smart Callout Placement: opposite half of the screen from the spotlighted component
        val targetCenterY = if (hasValidTarget) animatedTarget.center.y else screenHeightPx * 0.5f
        val placeCalloutAtBottom = targetCenterY < screenHeightPx * 0.48f

        Box(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            contentAlignment = if (placeCalloutAtBottom) Alignment.BottomCenter else Alignment.TopCenter
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                shape = MaterialTheme.shapes.extraLarge,
                color = LacquerSurface.copy(alpha = 0.97f),
                tonalElevation = 12.dp,
                shadowElevation = 18.dp,
                border = BorderStroke(1.3.dp, step.accentColor.copy(alpha = 0.78f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Header: Step Counter + Close
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(step.accentColor.copy(alpha = 0.16f))
                                    .border(1.dp, step.accentColor.copy(alpha = 0.7f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = step.icon,
                                    contentDescription = null,
                                    tint = step.accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "${safeIndex + 1}/${GameViewModel.TOUR_TOTAL_STEPS} • ${step.badge}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = step.accentColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ParchmentText,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        IconButton(
                            onClick = onFinish,
                            modifier = Modifier.testTag("tour_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.action_skip_tour),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    // Progress indicator across all 12 components
                    LinearProgressIndicator(
                        progress = { (safeIndex + 1f) / GameViewModel.TOUR_TOTAL_STEPS },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(CircleShape),
                        color = step.accentColor,
                        trackColor = MaterialTheme.colorScheme.outlineVariant,
                        strokeCap = StrokeCap.Round
                    )

                    // Description + Strategy Tip
                    AnimatedContent(
                        targetState = safeIndex,
                        transitionSpec = { fadeIn(tween(150)) togetherWith fadeOut(tween(120)) },
                        label = "spotlightBody"
                    ) { idx ->
                        val s = spotlightTourSteps[idx]
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = maxBodyHeight)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = s.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = ParchmentText
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = LacquerSurfaceElevated,
                                border = BorderStroke(0.8.dp, s.accentColor.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = s.tip,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NichirinGold,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }

                    // Navigation Controls
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (safeIndex == 0) {
                            TextButton(
                                onClick = onFinish,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("tour_skip_button")
                            ) {
                                Text(
                                    text = stringResource(R.string.action_skip_tour),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = onPrevious,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("tour_back_button"),
                                    shape = MaterialTheme.shapes.medium
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.action_prev_step))
                                }
                                TextButton(
                                    onClick = onFinish,
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("tour_skip_button")
                                ) {
                                    Text(
                                        text = stringResource(R.string.action_skip_tour),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = if (isLastStep) onFinish else onNext,
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("tour_next_button"),
                            shape = MaterialTheme.shapes.medium,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NichirinGold,
                                contentColor = ObsidianBg
                            )
                        ) {
                            Text(
                                text = if (isLastStep) stringResource(R.string.action_start_playing)
                                else stringResource(R.string.action_next_step),
                                fontWeight = FontWeight.ExtraBold
                            )
                            if (!isLastStep) {
                                Spacer(modifier = Modifier.width(5.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

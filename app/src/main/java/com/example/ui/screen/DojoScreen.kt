package com.example.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CollectionsBookmark
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsKabaddi
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.game.GameUiState
import com.example.game.GameViewModel
import com.example.game.PlayerState
import com.example.tcg.TcgCodexScreen
import com.example.ui.components.BattleSetupDialog
import com.example.ui.components.BreathingCardView
import com.example.ui.components.BreathingStylePill
import com.example.ui.components.CardInspectorDialog
import com.example.ui.components.CharacterCrestAvatar
import com.example.ui.components.DojoBackdropCanvas
import com.example.ui.components.DrawPileCardView
import com.example.ui.components.DrawnPlayPromptDialog
import com.example.ui.components.EmptyHandHint
import com.example.ui.components.HanafudaCrest
import com.example.ui.components.ParticleBurstOverlay
import com.example.ui.components.PassDeviceCurtain
import com.example.ui.components.PlusFourChallengeDialog
import com.example.ui.components.RulesScrollDialog
import com.example.ui.components.SevenSwapTargetDialog
import com.example.ui.components.SpotlightTourOverlay
import com.example.ui.components.StoryMomentBannerOverlay
import com.example.ui.components.TechniqueCutInOverlay
import com.example.ui.components.TourTargetIds
import com.example.ui.components.TourTargetRegistry
import com.example.ui.components.VictoryDialog
import com.example.ui.components.WildSuitPickerDialog
import com.example.ui.components.tourTarget
import com.example.ui.theme.CrimsonBlade
import com.example.ui.theme.LacquerSurface
import com.example.ui.theme.LacquerSurfaceElevated
import com.example.ui.theme.NichirinGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.WaterPrimary
import kotlin.math.roundToInt

@Composable
fun DojoScreen(
    viewModel: GameViewModel
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val tourRegistry = remember { TourTargetRegistry() }

    if (state.showCodex) {
        TcgCodexScreen(onBackToDojo = viewModel::closeCodex)
        return
    }

    // Handle system Back gesture cleanly across all in-window overlays
    val hasActiveOverlay = state.showGuidedTour ||
        state.showRulesModal ||
        state.showSetupModal ||
        state.inspectedCard != null ||
        state.pendingWildPlay != null ||
        state.pendingDrawnCardPlay != null ||
        state.pendingSevenSwap ||
        state.pendingPlusFourChallenge != null ||
        state.passDeviceTargetName != null ||
        state.isGameOver
    BackHandler(enabled = hasActiveOverlay) {
        when {
            state.inspectedCard != null -> viewModel.inspectCard(null)
            state.pendingDrawnCardPlay != null -> viewModel.passAfterDrawnCard()
            state.showGuidedTour -> viewModel.completeGuidedTour()
            state.showRulesModal -> viewModel.closeRulesModal()
            state.showSetupModal -> viewModel.closeSetupModal()
        }
    }

    // Multi-axis seismic impact screen-shake & camera punch scaled for Total Concentration chains
    val haptics = LocalHapticFeedback.current
    val shakeX = remember { Animatable(0f) }
    val shakeY = remember { Animatable(0f) }
    val impactScale = remember { Animatable(1f) }
    LaunchedEffect(state.burstEvent?.id) {
        val event = state.burstEvent
        if (event?.shake == true) {
            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
            val isChain = event.isChainExplosion
            val baseAmp = if (isChain) (18f + event.chainLength * 6.5f).coerceAtMost(42f) else 12f
            val xFrames = if (isChain) {
                listOf(-1.0f, 1.0f, -0.88f, 0.84f, -0.72f, 0.65f, -0.45f, 0.35f, -0.2f, 0.1f, 0f)
            } else {
                listOf(-1.0f, 0.9f, -0.65f, 0.45f, -0.2f, 0f)
            }
            val yFrames = if (isChain) {
                listOf(0.55f, -0.7f, 0.65f, -0.55f, 0.45f, -0.35f, 0.25f, -0.18f, 0.1f, -0.05f, 0f)
            } else {
                listOf(0.35f, -0.4f, 0.25f, -0.15f, 0.05f, 0f)
            }
            val frameDuration = if (isChain) 26 else 34
            coroutineScope {
                if (isChain) {
                    launch {
                        impactScale.animateTo(1.024f, animationSpec = tween(70))
                        impactScale.animateTo(1f, animationSpec = tween(220))
                    }
                }
                launch {
                    xFrames.forEach { factor ->
                        shakeX.animateTo(factor * baseAmp, animationSpec = tween(frameDuration))
                    }
                }
                launch {
                    yFrames.forEach { factor ->
                        shakeY.animateTo(factor * baseAmp, animationSpec = tween(frameDuration))
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        // Ambient Neo-Taisho Backdrop with drifting Wisteria petals
        DojoBackdropCanvas(activeSuit = state.activeSuit)

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = shakeX.value
                    translationY = shakeY.value
                    scaleX = impactScale.value
                    scaleY = impactScale.value
                }
        ) {
            val isExpanded = maxWidth >= 820.dp
            val isCompactHeight = maxHeight < 640.dp
            val isCompactWidth = maxWidth < 400.dp

            val pileCardWidth = when {
                isExpanded -> 124.dp
                isCompactHeight -> 94.dp
                maxWidth < 360.dp -> 96.dp
                else -> 112.dp
            }
            val pileCardHeight = (pileCardWidth * 1.42f)

            val handCardWidth = when {
                isExpanded -> 114.dp
                isCompactHeight -> 86.dp
                maxWidth < 360.dp -> 90.dp
                else -> 102.dp
            }
            val handCardHeight = (handCardWidth * 1.42f)

            Column(modifier = Modifier.fillMaxSize()) {
                DojoTopBar(
                    state = state,
                    isCompactWidth = isCompactWidth,
                    tourRegistry = tourRegistry,
                    onToggleInspect = viewModel::toggleInspectMode,
                    onToggleSound = viewModel::toggleSound,
                    onOpenCodex = viewModel::openCodex,
                    onOpenTour = viewModel::openGuidedTour,
                    onOpenRules = viewModel::openRulesModal,
                    onOpenSetup = viewModel::openSetupModal
                )

                if (isExpanded) {
                    // Canonical Two-Pane Tablet / Landscape Layout
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            verticalArrangement = Arrangement.SpaceBetween,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            OpponentsStrip(
                                state = state,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 820.dp)
                                    .tourTarget(TourTargetIds.OPPONENTS_STRIP, tourRegistry)
                            )

                            CenterDojoTable(
                                state = state,
                                cardWidth = pileCardWidth,
                                cardHeight = pileCardHeight,
                                compactMode = isCompactHeight,
                                tourRegistry = tourRegistry,
                                onDrawClick = viewModel::handleHumanDraw,
                                onInspectTopCard = { state.topCard?.let(viewModel::inspectCard) },
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                                    .widthIn(max = 820.dp)
                            )

                            HandCardsRow(
                                state = state,
                                viewModel = viewModel,
                                cardWidth = handCardWidth,
                                cardHeight = handCardHeight,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = 860.dp)
                                    .tourTarget(TourTargetIds.PLAYER_HAND, tourRegistry)
                            )
                        }

                        // Supporting Right Tactical Rail
                        ExpandedTacticalRail(
                            state = state,
                            tourRegistry = tourRegistry,
                            onTriggerSunBreathing = viewModel::triggerSunBreathing,
                            onToggleChainMode = viewModel::toggleChainMode,
                            onExecuteChain = viewModel::executeSelectedChain,
                            onCallHinokami = viewModel::callHinokami,
                            onCatchUnprotected = viewModel::catchUnprotectedPlayer,
                            modifier = Modifier
                                .width(300.dp)
                                .fillMaxHeight()
                        )
                    }
                } else {
                    // Clean Mobile-First Portrait Layout
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        OpponentsStrip(
                            state = state,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 600.dp)
                                .tourTarget(TourTargetIds.OPPONENTS_STRIP, tourRegistry)
                        )

                        CenterDojoTable(
                            state = state,
                            cardWidth = pileCardWidth,
                            cardHeight = pileCardHeight,
                            compactMode = isCompactHeight,
                            tourRegistry = tourRegistry,
                            onDrawClick = viewModel::handleHumanDraw,
                            onInspectTopCard = { state.topCard?.let(viewModel::inspectCard) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .widthIn(max = 600.dp)
                        )

                        PlayerTacticalDock(
                            state = state,
                            viewModel = viewModel,
                            cardWidth = handCardWidth,
                            cardHeight = handCardHeight,
                            compactHeight = isCompactHeight,
                            tourRegistry = tourRegistry,
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 640.dp)
                        )
                    }
                }
            }
        }

        // Particle Burst FX Layer
        ParticleBurstOverlay(burstEvent = state.burstEvent)

        // Cinematic Technique Cut-In Banner
        TechniqueCutInOverlay(cutIn = state.cutIn)

        // Story-on-Play Backstory & Synergy Banner
        StoryMomentBannerOverlay(
            storyMoment = if (!hasActiveOverlay) state.activeStoryMoment else null,
            onDismiss = viewModel::dismissStoryMoment,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp, start = 14.dp, end = 14.dp)
        )

        // Local Pass & Play Privacy Curtain
        state.passDeviceTargetName?.let { nextName ->
            PassDeviceCurtain(
                nextPlayerName = nextName,
                onRevealHand = viewModel::confirmPassDeviceReady
            )
        }

        // Interactive Modals
        if (state.pendingWildPlay != null) {
            WildSuitPickerDialog(onSelectSuit = viewModel::selectWildSuit)
        }
        if (state.passDeviceTargetName == null) {
            state.pendingPlusFourChallenge?.let { challenge ->
                val canStack = state.rulesConfig.stackingEnabled &&
                    (state.viewerPlayer?.hand?.any { viewModel.isCardPlayable(it, state) } == true)
                PlusFourChallengeDialog(
                    challenge = challenge,
                    canStackCounter = canStack,
                    onChallenge = { viewModel.resolvePlusFourChallenge(true) },
                    onAcceptDrawFour = { viewModel.resolvePlusFourChallenge(false) },
                    onStackInstead = viewModel::dismissPlusFourChallengeToStack
                )
            }
        }
        if (state.pendingSevenSwap) {
            SevenSwapTargetDialog(
                players = state.players,
                currentPlayerIndex = state.currentPlayerIndex,
                onSelectTarget = viewModel::resolveSevenSwap
            )
        }
        state.pendingDrawnCardPlay?.let { drawnCard ->
            DrawnPlayPromptDialog(
                card = drawnCard,
                onPlayNow = viewModel::playPendingDrawnCard,
                onKeepAndPass = viewModel::passAfterDrawnCard
            )
        }
        state.inspectedCard?.let { card ->
            CardInspectorDialog(card = card, onDismiss = { viewModel.inspectCard(null) })
        }
        if (state.showGuidedTour) {
            SpotlightTourOverlay(
                stepIndex = state.tourStepIndex,
                registry = tourRegistry,
                onPrevious = viewModel::previousTourStep,
                onNext = viewModel::nextTourStep,
                onFinish = viewModel::completeGuidedTour
            )
        }
        if (state.showRulesModal) {
            RulesScrollDialog(
                onOpenGuidedTour = viewModel::openGuidedTour,
                onDismiss = viewModel::closeRulesModal
            )
        }
        if (state.showSetupModal) {
            BattleSetupDialog(
                currentMode = state.mode,
                rulesConfig = state.rulesConfig,
                onSelectMode = { mode -> viewModel.startNewGame(mode, state.rulesConfig, resetMatch = true) },
                onApplyPreset = viewModel::applyRulePreset,
                onUpdateRules = viewModel::updateRulesConfig,
                onDismiss = viewModel::closeSetupModal
            )
        }
        if (state.isGameOver && state.winnerName != null) {
            VictoryDialog(
                winnerName = state.winnerName!!,
                isLocalWinner = state.isLocalWinner,
                isMatchWon = state.isMatchWon,
                roundNumber = state.roundNumber,
                roundUnoPoints = state.roundUnoPoints,
                matchTargetScore = state.rulesConfig.matchTargetScore,
                players = state.players,
                matchScores = state.matchScores,
                finalScore = state.currentScore,
                bestScore = state.bestScore,
                onNextRound = viewModel::startNextRound,
                onNewMatch = { viewModel.startNewGame(state.mode, state.rulesConfig, resetMatch = true) },
                onChangeMode = {
                    viewModel.startNewGame(state.mode, state.rulesConfig, resetMatch = true)
                    viewModel.openSetupModal()
                }
            )
        }
    }
}

@Composable
private fun DojoTopBar(
    state: GameUiState,
    isCompactWidth: Boolean,
    tourRegistry: TourTargetRegistry,
    onToggleInspect: () -> Unit,
    onToggleSound: () -> Unit,
    onOpenCodex: () -> Unit,
    onOpenTour: () -> Unit,
    onOpenRules: () -> Unit,
    onOpenSetup: () -> Unit
) {
    Surface(
        color = ObsidianBg.copy(alpha = 0.78f),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                modifier = Modifier
                    .weight(1f)
                    .tourTarget(TourTargetIds.HEADER_SCORE, tourRegistry)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.game_logo_badge),
                    contentDescription = stringResource(R.string.app_name),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, NichirinGold.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                )
                Column {
                    Text(
                        text = stringResource(R.string.app_name).uppercase(),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = if (isCompactWidth) 13.sp else 16.sp
                        ),
                        color = NichirinGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = NichirinGold,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "${stringResource(R.string.label_score_pts, state.currentScore)} • Rd ${state.roundNumber} • ${state.rulesConfig.presetName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                IconButton(
                    onClick = onOpenCodex,
                    modifier = Modifier
                        .testTag("open_codex_button")
                        .tourTarget(TourTargetIds.CODEX_BUTTON, tourRegistry),
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = NichirinGold
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CollectionsBookmark,
                        contentDescription = stringResource(R.string.action_codex)
                    )
                }

                IconButton(
                    onClick = onOpenTour,
                    modifier = Modifier
                        .testTag("open_tour_button")
                        .tourTarget(TourTargetIds.TOUR_BUTTON, tourRegistry),
                    colors = IconButtonDefaults.iconButtonColors(
                        contentColor = NichirinGold
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Explore,
                        contentDescription = stringResource(R.string.action_guided_tour)
                    )
                }

                Row(
                    modifier = Modifier.tourTarget(TourTargetIds.UTILITY_CONTROLS, tourRegistry),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isCompactWidth) {
                        IconButton(
                            onClick = onToggleInspect,
                            modifier = Modifier.testTag("toggle_inspect_button"),
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (state.inspectMode) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                contentColor = if (state.inspectMode) NichirinGold else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = stringResource(R.string.action_art_zoom)
                            )
                        }

                        IconButton(
                            onClick = onToggleSound,
                            modifier = Modifier.testTag("toggle_sound_button"),
                            colors = IconButtonDefaults.iconButtonColors(
                                contentColor = if (state.soundEnabled) ParchmentText else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) {
                            Icon(
                                imageVector = if (state.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                contentDescription = if (state.soundEnabled) stringResource(R.string.action_sound_on)
                                else stringResource(R.string.action_sound_off)
                            )
                        }

                        IconButton(
                            onClick = onOpenRules,
                            modifier = Modifier.testTag("open_rules_button"),
                            colors = IconButtonDefaults.iconButtonColors(contentColor = ParchmentText)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = stringResource(R.string.action_rules)
                            )
                        }
                    } else {
                        var menuExpanded by remember { mutableStateOf(false) }
                        Box {
                            IconButton(
                                onClick = { menuExpanded = true },
                                modifier = Modifier.testTag("more_actions_button"),
                                colors = IconButtonDefaults.iconButtonColors(contentColor = ParchmentText)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MoreVert,
                                    contentDescription = "More actions"
                                )
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false },
                                containerColor = LacquerSurfaceElevated
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(if (state.inspectMode) "Inspect Mode: ON" else "Inspect Cards")
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Rounded.Search, contentDescription = null, tint = NichirinGold)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onToggleInspect()
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(if (state.soundEnabled) "Mute Sound" else "Enable Sound")
                                    },
                                    leadingIcon = {
                                        Icon(
                                            if (state.soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                                            contentDescription = null,
                                            tint = ParchmentText
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onToggleSound()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.action_rules)) },
                                    leadingIcon = {
                                        Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = ParchmentText)
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onOpenRules()
                                    }
                                )
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onOpenSetup,
                    modifier = Modifier
                        .testTag("open_setup_button")
                        .tourTarget(TourTargetIds.SETUP_BUTTON, tourRegistry),
                    colors = IconButtonDefaults.iconButtonColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SportsKabaddi,
                        contentDescription = stringResource(R.string.action_new_battle)
                    )
                }
            }
        }
    }
}

@Composable
private fun OpponentsStrip(
    state: GameUiState,
    modifier: Modifier = Modifier
) {
    val opponents = state.players.mapIndexedNotNull { idx, player ->
        if (idx == state.viewerPlayerIndex) null else idx to player
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        opponents.forEach { (idx, rival) ->
            OpponentCardPill(
                player = rival,
                isTurn = idx == state.currentPlayerIndex,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun OpponentCardPill(
    player: PlayerState,
    isTurn: Boolean,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isTurn) NichirinGold else MaterialTheme.colorScheme.outline
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = LacquerSurface.copy(alpha = if (isTurn) 0.96f else 0.78f),
        border = BorderStroke(if (isTurn) 1.4.dp else 1.dp, borderColor),
        tonalElevation = if (isTurn) 6.dp else 1.dp
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CharacterCrestAvatar(
                    characterId = player.characterId,
                    size = 32.dp,
                    isActive = isTurn
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = player.name,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isTurn) NichirinGold else ParchmentText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (player.calledHinokami) "HINOKAMI" else "${player.gauge}% gauge",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (player.calledHinokami) CrimsonBlade else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(LacquerSurfaceElevated)
                        .padding(horizontal = 7.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Style,
                        contentDescription = null,
                        tint = NichirinGold,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "${player.hand.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = ParchmentText
                    )
                }
            }

            // Subtle Concentration Micro-Bar
            val gaugeFraction by animateFloatAsState(
                targetValue = (player.gauge / 100f).coerceIn(0f, 1f),
                label = "rivalGauge"
            )
            LinearProgressIndicator(
                progress = { gaugeFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(CircleShape),
                color = player.characterId.accentColor,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
                strokeCap = StrokeCap.Round
            )
        }
    }
}

@Composable
private fun CenterDojoTable(
    state: GameUiState,
    cardWidth: Dp,
    cardHeight: Dp,
    compactMode: Boolean,
    tourRegistry: TourTargetRegistry,
    onDrawClick: () -> Unit,
    onInspectTopCard: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(vertical = if (compactMode) 4.dp else 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Turn & Status Chips Row
        Row(
            modifier = Modifier.tourTarget(TourTargetIds.TURN_CHIPS, tourRegistry),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val activeName = state.activePlayer?.name ?: ""
            val turnText = if (state.isViewerTurn) {
                stringResource(R.string.label_your_turn, activeName)
            } else {
                stringResource(R.string.label_rival_turn, activeName)
            }
            StatusChip(
                text = turnText,
                containerColor = if (state.isViewerTurn) MaterialTheme.colorScheme.primaryContainer else LacquerSurfaceElevated,
                borderColor = if (state.isViewerTurn) NichirinGold.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline,
                contentColor = if (state.isViewerTurn) NichirinGold else MaterialTheme.colorScheme.onSurfaceVariant
            )

            StatusChip(
                text = if (state.direction == 1) stringResource(R.string.label_clockwise)
                else stringResource(R.string.label_counterclockwise),
                icon = Icons.Rounded.Refresh,
                containerColor = LacquerSurface.copy(alpha = 0.85f),
                borderColor = MaterialTheme.colorScheme.outline,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (state.drawStack > 0) {
                StatusChip(
                    text = stringResource(R.string.label_draw_stack, state.drawStack),
                    icon = Icons.Rounded.LocalFireDepartment,
                    containerColor = CrimsonBlade,
                    borderColor = NichirinGold,
                    contentColor = ParchmentText
                )
            }
        }

        Spacer(modifier = Modifier.height(if (compactMode) 10.dp else 16.dp))

        // Sculpted Center Dojo Mat
        Box(contentAlignment = Alignment.TopCenter) {
            Surface(
                modifier = Modifier.padding(top = 12.dp),
                shape = RoundedCornerShape(26.dp),
                color = LacquerSurface.copy(alpha = 0.80f),
                border = BorderStroke(1.dp, state.activeSuit.primaryColor.copy(alpha = 0.35f)),
                shadowElevation = 12.dp
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = if (compactMode) 22.dp else 32.dp,
                        vertical = if (compactMode) 18.dp else 24.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(if (compactMode) 20.dp else 30.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Draw Pile
                    Column(
                        modifier = Modifier.tourTarget(TourTargetIds.DRAW_PILE, tourRegistry),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DrawPileCardView(
                            deckCount = state.deck.size,
                            canDraw = state.isViewerTurn,
                            drawStack = state.drawStack,
                            cardWidth = cardWidth,
                            cardHeight = cardHeight,
                            onDrawClick = onDrawClick
                        )
                        Text(
                            text = stringResource(R.string.label_corps_supply),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Active Form (Discard Pile)
                    Column(
                        modifier = Modifier.tourTarget(TourTargetIds.ACTIVE_FORM, tourRegistry),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AnimatedContent(
                            targetState = state.topCard,
                            transitionSpec = {
                                (fadeIn(tween(180)) + scaleIn(initialScale = 1.15f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)))
                                    .togetherWith(fadeOut(tween(120)))
                            },
                            label = "discardCardSlam"
                        ) { topCard ->
                            if (topCard != null) {
                                BreathingCardView(
                                    card = topCard,
                                    cardWidth = cardWidth,
                                    cardHeight = cardHeight,
                                    isPlayable = true,
                                    isSelected = false,
                                    onClick = onInspectTopCard,
                                    testTagName = "discard_top_card"
                                )
                            } else {
                                Spacer(modifier = Modifier.size(cardWidth, cardHeight))
                            }
                        }
                        Text(
                            text = stringResource(R.string.label_active_form),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            BreathingStylePill(suit = state.activeSuit)
        }

        Spacer(modifier = Modifier.height(if (compactMode) 8.dp else 14.dp))

        // Clean Live Battle Feed Line
        Text(
            text = state.battleLog,
            style = MaterialTheme.typography.bodySmall,
            color = ParchmentText.copy(alpha = 0.86f),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
    }
}

@Composable
private fun StatusChip(
    text: String,
    containerColor: Color,
    borderColor: Color,
    contentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(containerColor)
            .border(1.dp, borderColor, RoundedCornerShape(999.dp))
            .padding(horizontal = 11.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(13.dp)
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PlayerTacticalDock(
    state: GameUiState,
    viewModel: GameViewModel,
    cardWidth: Dp,
    cardHeight: Dp,
    compactHeight: Boolean,
    tourRegistry: TourTargetRegistry,
    modifier: Modifier = Modifier
) {
    val viewer = state.viewerPlayer ?: return

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = LacquerSurface.copy(alpha = 0.90f),
        border = BorderStroke(
            1.dp,
            if (state.isViewerTurn) NichirinGold.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline
        ),
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = if (compactHeight) 8.dp else 12.dp
            ),
            verticalArrangement = Arrangement.spacedBy(if (compactHeight) 6.dp else 10.dp)
        ) {
            if (state.rulesConfig.slayerArtsEnabled) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .tourTarget(TourTargetIds.CONCENTRATION_GAUGE, tourRegistry),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CharacterCrestAvatar(
                        characterId = viewer.characterId,
                        size = 38.dp,
                        isActive = state.isViewerTurn
                    )

                    ConcentrationGaugeBlock(
                        gauge = viewer.gauge,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .tourTarget(TourTargetIds.CONCENTRATION_GAUGE, tourRegistry),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CharacterCrestAvatar(
                        characterId = viewer.characterId,
                        size = 34.dp,
                        isActive = state.isViewerTurn
                    )
                    Text(
                        text = "${viewer.name} • Classic UNO (${state.matchScores[viewer.id] ?: 0}/500)",
                        style = MaterialTheme.typography.labelLarge,
                        color = ParchmentText
                    )
                }
            }

            TacticalActionsRow(
                state = state,
                viewer = viewer,
                onTriggerSunBreathing = viewModel::triggerSunBreathing,
                onToggleChainMode = viewModel::toggleChainMode,
                onExecuteChain = viewModel::executeSelectedChain,
                onCallHinokami = viewModel::callHinokami,
                onCatchUnprotected = viewModel::catchUnprotectedPlayer,
                modifier = Modifier.tourTarget(TourTargetIds.TACTICAL_ACTIONS, tourRegistry)
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            HandCardsRow(
                state = state,
                viewModel = viewModel,
                cardWidth = cardWidth,
                cardHeight = cardHeight,
                modifier = Modifier.tourTarget(TourTargetIds.PLAYER_HAND, tourRegistry)
            )
        }
    }
}

@Composable
private fun ConcentrationGaugeBlock(
    gauge: Int,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (gauge / 100f).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "gaugeProgress"
    )
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.label_concentration_gauge),
                style = MaterialTheme.typography.labelMedium,
                color = ParchmentText
            )
            Text(
                text = "$gauge%",
                style = MaterialTheme.typography.labelMedium,
                color = if (gauge >= 100) NichirinGold else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(ObsidianBg)
                .border(0.75.dp, MaterialTheme.colorScheme.outline, CircleShape)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animatedProgress)
                    .clip(CircleShape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(WaterPrimary, NichirinGold, CrimsonBlade)
                        )
                    )
            )
        }
    }
}

@Composable
private fun TacticalActionsRow(
    state: GameUiState,
    viewer: PlayerState,
    onTriggerSunBreathing: () -> Unit,
    onToggleChainMode: () -> Unit,
    onExecuteChain: () -> Unit,
    onCallHinokami: () -> Unit,
    onCatchUnprotected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val catchIdx = state.catchablePlayerIndex
    val catchTarget = catchIdx?.let { idx ->
        if (idx != state.viewerPlayerIndex) state.players.getOrNull(idx) else null
    }

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (state.rulesConfig.slayerArtsEnabled) {
            item {
                val ready = state.isViewerTurn && viewer.gauge >= 100
                Button(
                    onClick = onTriggerSunBreathing,
                    enabled = ready,
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("hinokami_kagura_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonBlade,
                        contentColor = ParchmentText,
                        disabledContainerColor = LacquerSurfaceElevated,
                        disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WbSunny,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_hinokami_kagura),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            item {
                FilledTonalButton(
                    onClick = onToggleChainMode,
                    enabled = state.isViewerTurn,
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("chain_mode_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = if (state.chainMode) WaterPrimary else LacquerSurfaceElevated,
                        contentColor = if (state.chainMode) ObsidianBg else ParchmentText
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Link,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (state.chainMode) "Chain: ON" else stringResource(R.string.action_chain_mode),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }

        if (state.rulesConfig.slayerArtsEnabled && state.chainMode && state.selectedCardUids.isNotEmpty()) {
            item {
                Button(
                    onClick = onExecuteChain,
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("execute_chain_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NichirinGold,
                        contentColor = ObsidianBg
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = stringResource(R.string.action_unleash_chain, state.selectedCardUids.size),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        if (viewer.hand.size <= 2 && !viewer.calledHinokami) {
            item {
                Button(
                    onClick = onCallHinokami,
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("call_hinokami_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NichirinGold,
                        contentColor = ObsidianBg
                    )
                ) {
                    Text(
                        text = stringResource(R.string.action_call_hinokami),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        if (catchTarget != null && catchIdx != null) {
            item {
                Button(
                    onClick = { onCatchUnprotected(catchIdx) },
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("catch_uno_button"),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonBlade,
                        contentColor = NichirinGold
                    )
                ) {
                    Text(
                        text = stringResource(R.string.action_catch_uno, catchTarget.name.substringBefore(" ")),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun HandCardsRow(
    state: GameUiState,
    viewModel: GameViewModel,
    cardWidth: Dp,
    cardHeight: Dp,
    modifier: Modifier = Modifier
) {
    val viewer = state.viewerPlayer ?: return
    if (viewer.hand.isEmpty()) {
        EmptyHandHint(modifier = modifier)
        return
    }

    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .testTag("player_hand_list"),
        contentPadding = PaddingValues(top = 18.dp, bottom = 4.dp, start = 4.dp, end = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        items(viewer.hand, key = { it.uid }) { card ->
            val isSelected = state.selectedCardUids.contains(card.uid)
            val isPlayable = when {
                state.inspectMode -> true
                !state.isViewerTurn -> false
                state.chainMode -> viewModel.isCardSelectableInChain(card, state)
                else -> viewModel.isCardPlayable(card, state)
            }
            BreathingCardView(
                card = card,
                cardWidth = cardWidth,
                cardHeight = cardHeight,
                isPlayable = isPlayable,
                isSelected = isSelected,
                isNewlyDrawn = state.recentlyDrawnUids.contains(card.uid),
                onClick = { viewModel.onCardTapped(card) }
            )
        }
    }
}

@Composable
private fun ExpandedTacticalRail(
    state: GameUiState,
    tourRegistry: TourTargetRegistry,
    onTriggerSunBreathing: () -> Unit,
    onToggleChainMode: () -> Unit,
    onExecuteChain: () -> Unit,
    onCallHinokami: () -> Unit,
    onCatchUnprotected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val viewer = state.viewerPlayer ?: return

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        color = LacquerSurface.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CharacterCrestAvatar(
                    characterId = viewer.characterId,
                    size = 44.dp,
                    isActive = state.isViewerTurn
                )
                Column {
                    Text(
                        text = viewer.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = ParchmentText
                    )
                    Text(
                        text = viewer.characterId.shortTitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (state.rulesConfig.slayerArtsEnabled) {
                ConcentrationGaugeBlock(
                    gauge = viewer.gauge,
                    modifier = Modifier.tourTarget(TourTargetIds.CONCENTRATION_GAUGE, tourRegistry)
                )
            } else {
                Text(
                    text = "Classic UNO Mode • 500-Pt Match",
                    style = MaterialTheme.typography.labelMedium,
                    color = NichirinGold,
                    modifier = Modifier.tourTarget(TourTargetIds.CONCENTRATION_GAUGE, tourRegistry)
                )
            }

            TacticalActionsRow(
                state = state,
                viewer = viewer,
                onTriggerSunBreathing = onTriggerSunBreathing,
                onToggleChainMode = onToggleChainMode,
                onExecuteChain = onExecuteChain,
                onCallHinokami = onCallHinokami,
                onCatchUnprotected = onCatchUnprotected,
                modifier = Modifier.tourTarget(TourTargetIds.TACTICAL_ACTIONS, tourRegistry)
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = LacquerSurfaceElevated,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "SLAYER SCORE",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = stringResource(R.string.label_score_pts, state.currentScore),
                            style = MaterialTheme.typography.titleMedium,
                            color = NichirinGold
                        )
                    }
                    Text(
                        text = stringResource(R.string.label_best_score, state.bestScore),
                        style = MaterialTheme.typography.labelMedium,
                        color = ParchmentText
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Text(
                text = "BATTLE CHRONICLE",
                style = MaterialTheme.typography.labelMedium,
                color = NichirinGold
            )

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.battleHistory) { entry ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = LacquerSurfaceElevated
                    ) {
                        Text(
                            text = entry,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

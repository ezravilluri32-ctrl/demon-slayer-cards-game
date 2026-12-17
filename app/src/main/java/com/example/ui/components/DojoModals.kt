package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.BattleMode
import com.example.game.BreathingSuit
import com.example.game.GameCard
import com.example.game.PendingPlusFourChallenge
import com.example.game.PlayerState
import com.example.game.RulePreset
import com.example.game.RulesConfig
import com.example.ui.theme.CrimsonBlade
import com.example.ui.theme.LacquerSurface
import com.example.ui.theme.LacquerSurfaceElevated
import com.example.ui.theme.NichirinGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.WaterPrimary

@Composable
fun DojoModalScrim(
    onDismiss: (() -> Unit)?,
    content: @Composable () -> Unit
) {
    val scrimInteraction = remember { MutableInteractionSource() }
    val cardInteraction = remember { MutableInteractionSource() }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg.copy(alpha = 0.82f))
            .clickable(
                interactionSource = scrimInteraction,
                indication = null,
                onClick = { onDismiss?.invoke() }
            )
            .safeDrawingPadding()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier.clickable(
                interactionSource = cardInteraction,
                indication = null,
                onClick = {}
            )
        ) {
            content()
        }
    }
}

@Composable
fun WildSuitPickerDialog(
    onSelectSuit: (BreathingSuit) -> Unit
) {
    DojoModalScrim(onDismiss = null) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = LacquerSurface,
            tonalElevation = 8.dp,
            border = BorderStroke(1.2.dp, NichirinGold.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.title_choose_breathing),
                    style = MaterialTheme.typography.headlineSmall,
                    color = NichirinGold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.subtitle_choose_breathing),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))

                val rows = BreathingSuit.elementalSuits.chunked(2)
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    rows.forEach { rowSuits ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowSuits.forEach { suit ->
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("wild_suit_${suit.name.lowercase()}")
                                        .clip(MaterialTheme.shapes.medium)
                                        .border(1.2.dp, suit.primaryColor.copy(alpha = 0.7f), MaterialTheme.shapes.medium)
                                        .clickable { onSelectSuit(suit) },
                                    shape = MaterialTheme.shapes.medium,
                                    color = suit.deepColor
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 18.dp, horizontal = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = suitIconVector(suit),
                                            contentDescription = suit.displayName,
                                            tint = suit.primaryColor,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Text(
                                            text = suit.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = ParchmentText
                                        )
                                        Text(
                                            text = suit.jpName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = suit.primaryColor
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PlusFourChallengeDialog(
    challenge: PendingPlusFourChallenge,
    canStackCounter: Boolean,
    onChallenge: () -> Unit,
    onAcceptDrawFour: () -> Unit,
    onStackInstead: () -> Unit
) {
    DojoModalScrim(onDismiss = null) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = LacquerSurface,
            border = BorderStroke(1.4.dp, CrimsonBlade.copy(alpha = 0.8f))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(CrimsonBlade.copy(alpha = 0.2f))
                        .border(1.2.dp, CrimsonBlade, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Gavel,
                        contentDescription = null,
                        tint = NichirinGold,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Text(
                    text = stringResource(R.string.title_plus_four_challenge),
                    style = MaterialTheme.typography.headlineSmall,
                    color = NichirinGold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "${challenge.offenderName} played Moon +4 and shifted the style to ${challenge.chosenSuit.displayName}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ParchmentText,
                    textAlign = TextAlign.Center
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = LacquerSurfaceElevated,
                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Moon +4 is only legal if they held NO ${challenge.previousActiveSuit.displayName} cards:",
                            style = MaterialTheme.typography.labelMedium,
                            color = NichirinGold
                        )
                        Text(
                            text = "• Caught Bluff: ${challenge.offenderName} draws 4 & you play!\n• Clean Hand: You draw 6 (4+2) and lose your turn.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Button(
                    onClick = onChallenge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("challenge_plus_four_button"),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CrimsonBlade,
                        contentColor = ParchmentText
                    )
                ) {
                    Text(
                        text = stringResource(R.string.action_challenge_bluff),
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                if (canStackCounter) {
                    OutlinedButton(
                        onClick = onStackInstead,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("stack_instead_plus_four_button"),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, NichirinGold.copy(alpha = 0.7f))
                    ) {
                        Text("Stack Counter Card Instead", color = NichirinGold)
                    }
                }

                OutlinedButton(
                    onClick = onAcceptDrawFour,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("accept_plus_four_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(stringResource(R.string.action_accept_draw_four))
                }
            }
        }
    }
}

@Composable
fun SevenSwapTargetDialog(
    players: List<PlayerState>,
    currentPlayerIndex: Int,
    onSelectTarget: (Int) -> Unit
) {
    val rivals = players.mapIndexedNotNull { idx, player ->
        if (idx == currentPlayerIndex) null else idx to player
    }
    DojoModalScrim(onDismiss = null) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = LacquerSurface,
            border = BorderStroke(1.3.dp, WaterPrimary.copy(alpha = 0.75f))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.SwapHoriz,
                    contentDescription = null,
                    tint = WaterPrimary,
                    modifier = Modifier.size(34.dp)
                )
                Text(
                    text = stringResource(R.string.title_seven_swap),
                    style = MaterialTheme.typography.headlineSmall,
                    color = NichirinGold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(R.string.subtitle_seven_swap),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rivals.forEach { (idx, rival) ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("seven_swap_target_$idx")
                                .clip(MaterialTheme.shapes.medium)
                                .border(1.dp, rival.characterId.accentColor.copy(alpha = 0.6f), MaterialTheme.shapes.medium)
                                .clickable { onSelectTarget(idx) },
                            shape = MaterialTheme.shapes.medium,
                            color = LacquerSurfaceElevated
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                CharacterCrestAvatar(
                                    characterId = rival.characterId,
                                    size = 38.dp,
                                    isActive = true
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = rival.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ParchmentText
                                    )
                                    Text(
                                        text = "${rival.hand.size} cards in hand",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NichirinGold
                                    )
                                }
                                Text(
                                    text = "Swap",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = WaterPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DrawnPlayPromptDialog(
    card: GameCard,
    onPlayNow: () -> Unit,
    onKeepAndPass: () -> Unit
) {
    DojoModalScrim(onDismiss = onKeepAndPass) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 360.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = LacquerSurface,
            border = BorderStroke(1.3.dp, NichirinGold.copy(alpha = 0.75f))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.title_drawn_playable),
                    style = MaterialTheme.typography.titleLarge,
                    color = NichirinGold,
                    textAlign = TextAlign.Center
                )
                BreathingCardView(
                    card = card,
                    cardWidth = 128.dp,
                    cardHeight = 180.dp,
                    isPlayable = true,
                    isSelected = false,
                    onClick = onPlayNow
                )
                Text(
                    text = "${card.suit.displayName} • ${card.title}",
                    style = MaterialTheme.typography.titleSmall,
                    color = ParchmentText,
                    textAlign = TextAlign.Center
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onKeepAndPass,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("keep_drawn_button"),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text("Keep & Pass")
                    }
                    Button(
                        onClick = onPlayNow,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("play_drawn_button"),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NichirinGold,
                            contentColor = ObsidianBg
                        )
                    ) {
                        Text("Play Now", fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

@Composable
fun CardInspectorDialog(
    card: GameCard,
    onDismiss: () -> Unit
) {
    DojoModalScrim(onDismiss = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = LacquerSurface,
            border = BorderStroke(1.2.dp, card.suit.primaryColor.copy(alpha = 0.65f))
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${card.suit.jpName} • ${card.unoPointValue()} UNO pts",
                        style = MaterialTheme.typography.labelMedium,
                        color = card.suit.primaryColor
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_inspector_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                val artworkRes = card.cardArtworkRes
                if (artworkRes != null) {
                    Surface(
                        modifier = Modifier
                            .width(204.dp)
                            .aspectRatio(2f / 3f),
                        shape = RoundedCornerShape(14.dp),
                        color = ObsidianBg,
                        border = BorderStroke(1.2.dp, NichirinGold.copy(alpha = 0.8f)),
                        shadowElevation = 12.dp
                    ) {
                        Image(
                            painter = painterResource(id = artworkRes),
                            contentDescription = card.title,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    BreathingCardView(
                        card = card,
                        cardWidth = 176.dp,
                        cardHeight = 248.dp,
                        isPlayable = true,
                        isSelected = false,
                        onClick = {}
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                Text(
                    text = card.title,
                    style = MaterialTheme.typography.headlineSmall,
                    color = ParchmentText,
                    textAlign = TextAlign.Center
                )
                if (card.villainPower != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .background(card.suit.deepColor)
                            .border(1.dp, card.suit.primaryColor.copy(alpha = 0.6f), RoundedCornerShape(999.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = card.villainPower,
                            style = MaterialTheme.typography.labelMedium,
                            color = NichirinGold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = LacquerSurfaceElevated
                ) {
                    Text(
                        text = card.lore,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp),
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("inspector_done_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(stringResource(R.string.action_close))
                }
            }
        }
    }
}

@Composable
fun RulesScrollDialog(
    onOpenGuidedTour: () -> Unit,
    onDismiss: () -> Unit
) {
    DojoModalScrim(onDismiss = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp)
                .heightIn(max = 680.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = LacquerSurface,
            border = BorderStroke(1.dp, NichirinGold.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(22.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.title_rules_scroll),
                            style = MaterialTheme.typography.headlineSmall,
                            color = NichirinGold
                        )
                        Text(
                            text = stringResource(R.string.subtitle_rules_scroll),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_rules_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 12.dp),
                    color = MaterialTheme.colorScheme.outline
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RuleSectionCard(
                        title = "1. Setup & Turn Flow (108-Card Deck)",
                        body = "• Each player is dealt 7 cards from the 108-card Corps Deck (Water, Flame, Thunder, Beast 0–9 + Action cards + 8 Wilds).\n" +
                            "• Play starts on a standard numbered card going clockwise.\n" +
                            "• On your turn, match the Active Form's Breathing Style, number/symbol, or play a Wild. If you draw 1 card and it matches, you may Play Now or Keep & Pass.\n" +
                            "• When Corps Supply empties, discards (except top card) automatically reshuffle."
                    )
                    RuleSectionCard(
                        title = "2. Calling \"HINOKAMI!\" (UNO!) & Catching +2",
                        body = "• Shout \"Call Hinokami!\" when dropping to 1 card.\n" +
                            "• If you forget and a rival acts before you call it, you draw 2 penalty cards!\n" +
                            "• Watch rivals closely—if an opponent hits 1 card without calling HINOKAMI, tap \"Catch! (+2)\" to penalize them and earn +45 pts."
                    )
                    RuleSectionCard(
                        title = "3. Action, Wild & +4 Bluff Challenges",
                        body = "• Blitz (BLZ / Skip): Skips the next rival.\n" +
                            "• Deflect (REV / Reverse): Flips turn direction (acts as Skip in 2-Player duels, and reflects +2/+4 when Stacking is ON).\n" +
                            "• Burn (+2): Next rival draws 2 & loses their turn.\n" +
                            "• Hashira Wild (WILD): Play anytime & pick the next Breathing Style (cleanses stacks when Stacking is ON).\n" +
                            "• Moon +4: Pick Breathing Style, next draws 4 & skips (-40% gauge). Legally played only if you have NO active Breathing Style—or bluff and risk a Challenge! Caught bluff = sender draws 4; Clean hand = challenger draws 6!"
                    )
                    RuleSectionCard(
                        title = "4. Official 500-Pt Scoring & Demon Slayer Arts",
                        body = "• First to 0 cards wins the round (if you go out on +2 or +4, the next player still draws before points tally).\n" +
                            "• Round UNO Points: Number cards (0–9) = face value; Deflect / Blitz / Burn = 20 pts; Hashira Wild / Moon +4 = 50 pts from opponents' leftover cards. First to 500 wins the Match!\n" +
                            "• Demon Slayer Combat (toggleable): Chain ascending same-suit numbers (2→3→4) in Chain Mode (+20% Gauge each) and unleash Hinokami Kagura at 100% Gauge!"
                    )
                    RuleSectionCard(
                        title = "5. House Rules & Rule Presets (in Battle Setup)",
                        body = "• Corps Balanced (Default): Stacking +4/+2/Deflect, +4 Challenges, & Slayer Breathing Arts.\n" +
                            "• Classic UNO: Strict official rules (No stacking, No chains/gauge).\n" +
                            "• Hashira Chaos: Stacking ON + 7-0 Rule (7 = Swap Hands, 0 = Rotate All Hands) + Force Play ON."
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenGuidedTour,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("rules_replay_tour_button"),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(stringResource(R.string.action_guided_tour))
                    }
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("rules_return_button"),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(stringResource(R.string.action_enter_corps))
                    }
                }
            }
        }
    }
}

@Composable
private fun RuleSectionCard(title: String, body: String) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = LacquerSurfaceElevated,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = NichirinGold
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun BattleSetupDialog(
    currentMode: BattleMode,
    rulesConfig: RulesConfig,
    onSelectMode: (BattleMode) -> Unit,
    onApplyPreset: (RulePreset) -> Unit,
    onUpdateRules: ((RulesConfig) -> RulesConfig) -> Unit,
    onDismiss: () -> Unit
) {
    DojoModalScrim(onDismiss = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp)
                .heightIn(max = 680.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = LacquerSurface,
            border = BorderStroke(1.dp, CrimsonBlade.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.title_final_selection),
                            style = MaterialTheme.typography.headlineSmall,
                            color = NichirinGold
                        )
                        Text(
                            text = stringResource(R.string.subtitle_final_selection),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.action_close),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(92.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(ObsidianBg)
                        .border(1.dp, NichirinGold.copy(alpha = 0.4f), MaterialTheme.shapes.medium)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.game_logo),
                        contentDescription = stringResource(R.string.app_name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                ModeGroupHeader(icon = Icons.Rounded.Person, title = "Solo vs AI Slayers")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(BattleMode.SOLO_1V1, BattleMode.SOLO_3WAY, BattleMode.SOLO_4WAY).forEach { mode ->
                        ModeTile(
                            mode = mode,
                            isSelected = mode == currentMode,
                            onClick = { onSelectMode(mode) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                ModeGroupHeader(icon = Icons.Rounded.Groups, title = "Pass & Play (Local Friends)")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        BattleMode.PASS_AND_PLAY_2,
                        BattleMode.PASS_AND_PLAY_3,
                        BattleMode.PASS_AND_PLAY_4
                    ).forEach { mode ->
                        ModeTile(
                            mode = mode,
                            isSelected = mode == currentMode,
                            onClick = { onSelectMode(mode) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                ModeGroupHeader(icon = Icons.Rounded.Tune, title = "UNO Rulebook Presets")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RulePreset.entries.forEach { preset ->
                        val selected = rulesConfig.presetName == preset.title
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .testTag("preset_${preset.name.lowercase()}")
                                .clip(MaterialTheme.shapes.medium)
                                .border(
                                    width = if (selected) 1.4.dp else 1.dp,
                                    color = if (selected) NichirinGold else MaterialTheme.colorScheme.outline,
                                    shape = MaterialTheme.shapes.medium
                                )
                                .clickable { onApplyPreset(preset) },
                            shape = MaterialTheme.shapes.medium,
                            color = if (selected) MaterialTheme.colorScheme.primaryContainer else LacquerSurfaceElevated
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = preset.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) NichirinGold else ParchmentText,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = preset.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2
                                )
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = LacquerSurfaceElevated,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        HouseRuleToggleRow(
                            title = "Draw Stacking (+2 / +4 / Deflect)",
                            subtitle = "Chain penalties to pass a growing stack",
                            checked = rulesConfig.stackingEnabled,
                            onCheckedChange = { checked ->
                                onUpdateRules { it.copy(stackingEnabled = checked) }
                            }
                        )
                        HouseRuleToggleRow(
                            title = "7-0 Hand Swap & Rotation",
                            subtitle = "7 swaps hands with a rival; 0 rotates all hands",
                            checked = rulesConfig.sevenZeroEnabled,
                            onCheckedChange = { checked ->
                                onUpdateRules { it.copy(sevenZeroEnabled = checked) }
                            }
                        )
                        HouseRuleToggleRow(
                            title = "Moon +4 Bluff Challenge",
                            subtitle = "Catch rivals bluffing +4 while holding active suit",
                            checked = rulesConfig.challengePlusFourEnabled,
                            onCheckedChange = { checked ->
                                onUpdateRules { it.copy(challengePlusFourEnabled = checked) }
                            }
                        )
                        HouseRuleToggleRow(
                            title = "Force Play Drawn Card",
                            subtitle = "Auto-play a playable drawn card instead of asking",
                            checked = rulesConfig.forcePlayDrawn,
                            onCheckedChange = { checked ->
                                onUpdateRules { it.copy(forcePlayDrawn = checked) }
                            }
                        )
                        HouseRuleToggleRow(
                            title = "Demon Slayer Breathing Arts",
                            subtitle = "Enable 2→3→4 Chains, Gauge & Hinokami Kagura",
                            checked = rulesConfig.slayerArtsEnabled,
                            onCheckedChange = { checked ->
                                onUpdateRules { it.copy(slayerArtsEnabled = checked) }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HouseRuleToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 10.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = ParchmentText
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianBg,
                checkedTrackColor = NichirinGold
            )
        )
    }
}

@Composable
private fun ModeGroupHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = NichirinGold,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = ParchmentText
        )
    }
}

@Composable
private fun ModeTile(
    mode: BattleMode,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .testTag("mode_${mode.name.lowercase()}")
            .clip(MaterialTheme.shapes.medium)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = if (isSelected) NichirinGold else MaterialTheme.colorScheme.outline,
                shape = MaterialTheme.shapes.medium
            )
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else LacquerSurfaceElevated
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = mode.title,
                style = MaterialTheme.typography.titleSmall,
                color = if (isSelected) NichirinGold else ParchmentText,
                textAlign = TextAlign.Center
            )
            Text(
                text = mode.subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun VictoryDialog(
    winnerName: String,
    isLocalWinner: Boolean,
    isMatchWon: Boolean,
    roundNumber: Int,
    roundUnoPoints: Int,
    matchTargetScore: Int,
    players: List<PlayerState>,
    matchScores: Map<String, Int>,
    finalScore: Int,
    bestScore: Int,
    onNextRound: () -> Unit,
    onNewMatch: () -> Unit,
    onChangeMode: () -> Unit
) {
    DojoModalScrim(onDismiss = null) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = LacquerSurface,
            border = BorderStroke(1.5.dp, NichirinGold.copy(alpha = 0.75f))
        ) {
            Column(
                modifier = Modifier
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .border(1.5.dp, NichirinGold, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isLocalWinner) Icons.Rounded.WbSunny else Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = NichirinGold,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Text(
                    text = when {
                        isMatchWon && isLocalWinner -> stringResource(R.string.title_match_victory)
                        isMatchWon -> stringResource(R.string.title_match_defeat, winnerName)
                        isLocalWinner -> stringResource(R.string.title_victory)
                        else -> stringResource(R.string.title_defeat, winnerName)
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = NichirinGold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Round $roundNumber • +$roundUnoPoints UNO pts from rivals' hands",
                    style = MaterialTheme.typography.bodyMedium,
                    color = ParchmentText,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 500-Point Match Standings
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = LacquerSurfaceElevated,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "500-PT MATCH STANDINGS",
                            style = MaterialTheme.typography.labelSmall,
                            color = NichirinGold
                        )
                        players.forEach { p ->
                            val pts = matchScores[p.id] ?: 0
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = p.name,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (p.name == winnerName) NichirinGold else ParchmentText
                                    )
                                    Text(
                                        text = "$pts / $matchTargetScore",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (pts.toFloat() / matchTargetScore).coerceIn(0f, 1f) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(4.dp)
                                        .clip(CircleShape),
                                    color = p.characterId.accentColor,
                                    trackColor = ObsidianBg,
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = LacquerSurfaceElevated
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$finalScore",
                                style = MaterialTheme.typography.titleMedium,
                                color = NichirinGold
                            )
                            Text(
                                text = "Slayer Pts",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$bestScore",
                                style = MaterialTheme.typography.titleMedium,
                                color = ParchmentText
                            )
                            Text(
                                text = "All-Time Best",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (!isMatchWon) {
                    Button(
                        onClick = onNextRound,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("next_round_button"),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NichirinGold,
                            contentColor = ObsidianBg
                        )
                    ) {
                        Text(
                            text = stringResource(R.string.action_next_round),
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onNewMatch,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("rematch_button"),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(stringResource(R.string.action_fight_again))
                    }
                } else {
                    Button(
                        onClick = onNewMatch,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("rematch_button"),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text(stringResource(R.string.action_fight_again))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onChangeMode,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("victory_change_mode_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(stringResource(R.string.action_new_battle))
                }
            }
        }
    }
}

@Composable
fun PassDeviceCurtain(
    nextPlayerName: String,
    onRevealHand: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg.copy(alpha = 0.96f))
            .clickable(enabled = false, onClick = {}),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 380.dp)
                .fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = LacquerSurface,
            border = BorderStroke(1.2.dp, NichirinGold.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(112.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(ObsidianBg)
                        .border(1.dp, NichirinGold.copy(alpha = 0.45f), MaterialTheme.shapes.medium)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.game_logo),
                        contentDescription = stringResource(R.string.app_name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Text(
                    text = stringResource(R.string.label_pass_device, nextPlayerName),
                    style = MaterialTheme.typography.headlineSmall,
                    color = ParchmentText,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Keep cards hidden until $nextPlayerName holds the device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = onRevealHand,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("reveal_hand_button"),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NichirinGold,
                        contentColor = ObsidianBg
                    )
                ) {
                    Text(
                        text = stringResource(R.string.action_ready_turn),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

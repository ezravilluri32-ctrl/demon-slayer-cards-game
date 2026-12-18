package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.FaqItem
import com.example.game.SampleStatRow
import com.example.game.StoryArcSummary
import com.example.game.StoryChainDefinition
import com.example.game.StoryCodex
import com.example.ui.theme.CrimsonBlade
import com.example.ui.theme.LacquerSurface
import com.example.ui.theme.LacquerSurfaceElevated
import com.example.ui.theme.NichirinGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.WaterPrimary

private enum class RuleScrollTab(val label: String) {
    RULES("Rules"),
    QUICK_FAQ("Quick & FAQ"),
    CHAINS("Chains"),
    STORY("Story")
}

@Composable
fun RulesScrollDialog(
    onOpenGuidedTour: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(RuleScrollTab.RULES) }
    var revealSpoilers by remember { mutableStateOf(false) }

    DojoModalScrim(onDismiss = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .heightIn(max = 700.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = LacquerSurface,
            border = BorderStroke(1.dp, NichirinGold.copy(alpha = 0.45f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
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

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RuleScrollTab.entries.forEach { tab ->
                        val selected = tab == selectedTab
                        FilterChip(
                            selected = selected,
                            onClick = { selectedTab = tab },
                            label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                            leadingIcon = {
                                val icon = when (tab) {
                                    RuleScrollTab.RULES -> Icons.Rounded.MenuBook
                                    RuleScrollTab.QUICK_FAQ -> Icons.Rounded.Bolt
                                    RuleScrollTab.CHAINS -> Icons.Rounded.Link
                                    RuleScrollTab.STORY -> Icons.Rounded.AutoStories
                                }
                                Icon(icon, contentDescription = null)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = NichirinGold,
                                selectedLeadingIconColor = NichirinGold,
                                containerColor = LacquerSurfaceElevated,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = MaterialTheme.colorScheme.outline,
                                selectedBorderColor = NichirinGold
                            ),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("rules_tab_${tab.name.lowercase()}")
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.padding(vertical = 10.dp),
                    color = MaterialTheme.colorScheme.outline
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (selectedTab) {
                        RuleScrollTab.RULES -> {
                            StoryCodex.ruleSections.forEach { section ->
                                RuleSectionCard(title = section.title, body = section.body)
                            }
                            SampleStatsCard(rows = StoryCodex.sampleStats)
                        }

                        RuleScrollTab.QUICK_FAQ -> {
                            RuleSectionCard(
                                title = "10-Line Quick Start",
                                body = StoryCodex.quickStartLines.joinToString("\n")
                            )
                            Text(
                                text = "Frequently Asked Questions",
                                style = MaterialTheme.typography.titleSmall,
                                color = NichirinGold,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            StoryCodex.faqItems.forEach { item ->
                                FaqCard(item = item)
                            }
                        }

                        RuleScrollTab.CHAINS -> {
                            RuleSectionCard(
                                title = "Story-on-Play & Synergy Rules",
                                body = "• Every character card played at the Dojo table flashes its Story Moment banner and can unlock bonus combos!\n" +
                                    "• Pair Synergies: Playing linked allies or rivals back-to-back (e.g., Tanjiro after Urokodaki, Nezuko after Tanjiro, Doma after Akaza) grants +15% Gauge & +25 Score (+20% / +35 for Yoriichi).\n" +
                                    "• 3-Card Story Chains: Complete any iconic trio below to unleash a massive Corps climax!"
                            )
                            StoryCodex.storyChains.forEach { chain ->
                                StoryChainCard(chain = chain)
                            }
                        }

                        RuleScrollTab.STORY -> {
                            RuleSectionCard(
                                title = "The 1-Minute Story",
                                body = StoryCodex.oneMinuteStoryLines.joinToString("\n")
                            )

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = MaterialTheme.shapes.medium,
                                color = CrimsonBlade.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, CrimsonBlade.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Full Arc Timeline (Spoiler Guard)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = CrimsonBlade
                                    )
                                    Text(
                                        text = "Contains major plot twists from Mugen Train through the Final Battle.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Button(
                                        onClick = { revealSpoilers = !revealSpoilers },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("toggle_spoilers_button"),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (revealSpoilers) LacquerSurfaceElevated else CrimsonBlade,
                                            contentColor = ParchmentText
                                        )
                                    ) {
                                        Icon(
                                            imageVector = if (revealSpoilers) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                            contentDescription = null
                                        )
                                        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
                                        Text(if (revealSpoilers) "Hide Full Story Arcs" else "Reveal Full Story Arcs")
                                    }
                                }
                            }

                            if (revealSpoilers) {
                                StoryCodex.storyArcs.forEach { arc ->
                                    StoryArcCard(arc = arc)
                                }
                            }
                        }
                    }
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
private fun SampleStatsCard(rows: List<SampleStatRow>) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = LacquerSurfaceElevated,
        border = BorderStroke(1.dp, NichirinGold.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Balanced Sample Card Stats",
                style = MaterialTheme.typography.titleSmall,
                color = NichirinGold
            )
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("Card", style = MaterialTheme.typography.labelSmall, color = NichirinGold, modifier = Modifier.weight(2.2f))
                Text("EN", style = MaterialTheme.typography.labelSmall, color = NichirinGold, textAlign = TextAlign.End, modifier = Modifier.weight(0.7f))
                Text("HP", style = MaterialTheme.typography.labelSmall, color = NichirinGold, textAlign = TextAlign.End, modifier = Modifier.weight(0.9f))
                Text("ATK", style = MaterialTheme.typography.labelSmall, color = NichirinGold, textAlign = TextAlign.End, modifier = Modifier.weight(0.9f))
                Text("DEF", style = MaterialTheme.typography.labelSmall, color = NichirinGold, textAlign = TextAlign.End, modifier = Modifier.weight(0.9f))
                Text("SPD", style = MaterialTheme.typography.labelSmall, color = NichirinGold, textAlign = TextAlign.End, modifier = Modifier.weight(0.9f))
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            rows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(2.2f)) {
                        Text(row.name, style = MaterialTheme.typography.labelMedium, color = ParchmentText)
                        Text(row.side, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text("${row.en}", style = MaterialTheme.typography.bodySmall, color = WaterPrimary, textAlign = TextAlign.End, modifier = Modifier.weight(0.7f))
                    Text("${row.hp}", style = MaterialTheme.typography.bodySmall, color = ParchmentText, textAlign = TextAlign.End, modifier = Modifier.weight(0.9f))
                    Text("${row.atk}", style = MaterialTheme.typography.bodySmall, color = CrimsonBlade, textAlign = TextAlign.End, modifier = Modifier.weight(0.9f))
                    Text("${row.def}", style = MaterialTheme.typography.bodySmall, color = ParchmentText, textAlign = TextAlign.End, modifier = Modifier.weight(0.9f))
                    Text("${row.spd}", style = MaterialTheme.typography.bodySmall, color = NichirinGold, textAlign = TextAlign.End, modifier = Modifier.weight(0.9f))
                }
            }
        }
    }
}

@Composable
private fun FaqCard(item: FaqItem) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = LacquerSurfaceElevated,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Q: ${item.question}",
                style = MaterialTheme.typography.labelLarge,
                color = ParchmentText
            )
            Text(
                text = "A: ${item.answer}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StoryChainCard(chain: StoryChainDefinition) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = LacquerSurfaceElevated,
        border = BorderStroke(1.dp, NichirinGold.copy(alpha = 0.45f))
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = chain.title,
                style = MaterialTheme.typography.titleSmall,
                color = NichirinGold
            )
            Surface(
                shape = MaterialTheme.shapes.small,
                color = ObsidianBg
            ) {
                Text(
                    text = chain.sequenceLabel,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = WaterPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
            Text(
                text = chain.rewardText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StoryArcCard(arc: StoryArcSummary) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = LacquerSurfaceElevated,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = arc.title,
                style = MaterialTheme.typography.titleSmall,
                color = NichirinGold
            )
            arc.bullets.forEach { bullet ->
                Text(
                    text = "• $bullet",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontStyle = FontStyle.Normal
                )
            }
        }
    }
}

@Composable
fun StoryMomentBannerOverlay(
    storyMoment: com.example.game.StoryMomentDisplay?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.animation.AnimatedVisibility(
        visible = storyMoment != null,
        enter = androidx.compose.animation.fadeIn() + androidx.compose.animation.slideInVertically { -it / 2 },
        exit = androidx.compose.animation.fadeOut() + androidx.compose.animation.slideOutVertically { -it / 2 },
        modifier = modifier
    ) {
        storyMoment?.let { active ->
            Surface(
                onClick = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .testTag("story_moment_banner"),
                shape = MaterialTheme.shapes.large,
                color = LacquerSurface.copy(alpha = 0.96f),
                shadowElevation = 12.dp,
                border = BorderStroke(
                    width = 1.2.dp,
                    color = if (active.bonusLabel != null) NichirinGold else active.characterId.accentColor.copy(alpha = 0.7f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CharacterCrestAvatar(
                        characterId = active.characterId,
                        size = 42.dp
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = active.entry.name,
                                style = MaterialTheme.typography.labelLarge,
                                color = NichirinGold
                            )
                            active.bonusLabel?.let { badge ->
                                Surface(
                                    shape = androidx.compose.foundation.shape.RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = WaterPrimary,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = active.entry.storyMoment,
                            style = MaterialTheme.typography.bodySmall,
                            color = ParchmentText,
                            maxLines = 3
                        )
                        Text(
                            text = "\"${active.entry.tagline}\"",
                            style = MaterialTheme.typography.labelSmall,
                            fontStyle = FontStyle.Italic,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.action_close),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

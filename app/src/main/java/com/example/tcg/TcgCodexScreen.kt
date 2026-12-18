package com.example.tcg

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SportsKabaddi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.DojoBackdropCanvas
import com.example.ui.components.DojoModalScrim
import com.example.ui.theme.CrimsonBlade
import com.example.ui.theme.LacquerSurface
import com.example.ui.theme.LacquerSurfaceElevated
import com.example.ui.theme.NichirinGold
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.WaterPrimary
import kotlinx.coroutines.delay

private enum class CodexFilter(val label: String) {
    ALL("All (34)"),
    FEATURED("Infinity Art (34)"),
    HEROES("Heroes (16)"),
    VILLAINS("Villains (14)"),
    SUPPORT("Support (4)"),
    LEGENDARY("Legendary")
}

@Composable
fun TcgCodexScreen(
    onBackToDojo: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf(CodexFilter.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var inspectedCard by remember { mutableStateOf<TcgCard?>(null) }
    var clashMode by remember { mutableStateOf(false) }
    var copiedBannerVisible by remember { mutableStateOf(false) }

    LaunchedEffect(copiedBannerVisible) {
        if (copiedBannerVisible) {
            delay(2000)
            copiedBannerVisible = false
        }
    }

    BackHandler {
        when {
            inspectedCard != null -> inspectedCard = null
            clashMode -> clashMode = false
            else -> onBackToDojo()
        }
    }

    val filteredCards = remember(selectedFilter, searchQuery) {
        TcgRoster.allCards.filter { card ->
            val matchesFilter = when (selectedFilter) {
                CodexFilter.ALL -> true
                CodexFilter.FEATURED -> card.cardArtworkRes != null
                CodexFilter.HEROES -> card.category == TcgCategory.HERO
                CodexFilter.VILLAINS -> card.category == TcgCategory.VILLAIN
                CodexFilter.SUPPORT -> card.category == TcgCategory.SUPPORT
                CodexFilter.LEGENDARY -> card.frameType == TcgFrameType.LEGENDARY_HOLO
            }
            val q = searchQuery.trim().lowercase()
            val matchesSearch = q.isEmpty() ||
                card.name.lowercase().contains(q) ||
                card.rank.lowercase().contains(q) ||
                card.abilityName.lowercase().contains(q) ||
                card.abilityEffect.lowercase().contains(q)
            matchesFilter && matchesSearch
        }.sortedByDescending { it.cardArtworkRes != null }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        DojoBackdropCanvas(activeSuit = com.example.game.BreathingSuit.FLAME)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            // Top Bar
            Surface(
                color = ObsidianBg.copy(alpha = 0.85f),
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = {
                                if (clashMode) clashMode = false else onBackToDojo()
                            },
                            modifier = Modifier.testTag("codex_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.action_back_to_dojo),
                                tint = ParchmentText
                            )
                        }
                        Column {
                            Text(
                                text = if (clashMode) "TCG CLASH ARENA" else stringResource(R.string.title_codex).uppercase(),
                                style = MaterialTheme.typography.titleLarge,
                                color = NichirinGold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (clashMode) "3:4 Collectible Card Duel" else stringResource(R.string.subtitle_codex),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { clashMode = !clashMode },
                        modifier = Modifier
                            .height(40.dp)
                            .testTag("toggle_clash_mode_button"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        border = BorderStroke(1.dp, if (clashMode) WaterPrimary else NichirinGold.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (clashMode) WaterPrimary else NichirinGold
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsKabaddi,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (clashMode) "Gallery" else stringResource(R.string.action_clash_duel),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            if (clashMode) {
                TcgClashArena(
                    onInspectCard = { inspectedCard = it },
                    modifier = Modifier.weight(1f)
                )
            } else {
                // Search & Filter Bar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search Slayer, Demon, Hashira, or Ability...") },
                        leadingIcon = {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = NichirinGold)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NichirinGold,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                            focusedContainerColor = LacquerSurface.copy(alpha = 0.85f),
                            unfocusedContainerColor = LacquerSurface.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("codex_search_input")
                    )

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(CodexFilter.entries) { filter ->
                            val selected = filter == selectedFilter
                            FilterChip(
                                selected = selected,
                                onClick = { selectedFilter = filter },
                                label = { Text(filter.label, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = NichirinGold,
                                    containerColor = LacquerSurface.copy(alpha = 0.8f),
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MaterialTheme.colorScheme.outline,
                                    selectedBorderColor = NichirinGold
                                ),
                                modifier = Modifier.testTag("filter_${filter.name.lowercase()}")
                            )
                        }
                    }
                }

                // Responsive 3:4 Portrait Grid
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 154.dp),
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("codex_card_grid"),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    items(filteredCards, key = { it.id }) { card ->
                        CollectibleTcgCard(
                            card = card,
                            isCompact = true,
                            onClick = { inspectedCard = card }
                        )
                    }
                }
            }
        }

        // Full-Size 3:4 Card Inspector & Master Prompt Copier
        inspectedCard?.let { card ->
            TcgCardDetailModal(
                card = card,
                onCopied = { copiedBannerVisible = true },
                onDismiss = { inspectedCard = null }
            )
        }

        // Clipboard Confirmation Pill
        AnimatedVisibility(
            visible = copiedBannerVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = NichirinGold,
                shadowElevation = 10.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = ObsidianBg, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Master Prompt copied to clipboard",
                        style = MaterialTheme.typography.labelLarge,
                        color = ObsidianBg
                    )
                }
            }
        }
    }
}

@Composable
private fun TcgCardDetailModal(
    card: TcgCard,
    onCopied: () -> Unit,
    onDismiss: () -> Unit
) {
    val clipboard = LocalClipboardManager.current
    val masterPrompt = remember(card.id) { card.buildMasterPrompt() }

    DojoModalScrim(onDismiss = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .heightIn(max = 720.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = LacquerSurface,
            border = BorderStroke(
                1.4.dp,
                if (card.frameType == TcgFrameType.DEMON_CRACKED) CrimsonBlade else NichirinGold
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${card.frameType.label} Frame",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (card.frameType == TcgFrameType.DEMON_CRACKED) CrimsonBlade else NichirinGold
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_close))
                    }
                }

                // Crisp Enlarged 3:4 Card
                CollectibleTcgCard(
                    card = card,
                    isCompact = false,
                    modifier = Modifier.width(236.dp)
                )

                // Scene & Prompt Specs Box
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    color = LacquerSurfaceElevated,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Scene: ${card.scene}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ParchmentText
                        )
                        Text(
                            text = masterPrompt,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 5,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Button(
                    onClick = {
                        clipboard.setText(AnnotatedString(masterPrompt))
                        onCopied()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("copy_master_prompt_button"),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NichirinGold,
                        contentColor = ObsidianBg
                    )
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.action_copy_prompt),
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }
    }
}

@Composable
private fun TcgClashArena(
    onInspectCard: (TcgCard) -> Unit,
    modifier: Modifier = Modifier
) {
    val heroes = remember { TcgRoster.allCards.filter { it.category != TcgCategory.VILLAIN } }
    val villains = remember { TcgRoster.allCards.filter { it.category == TcgCategory.VILLAIN } }

    var heroIdx by remember { mutableStateOf(0) }
    var villainIdx by remember { mutableStateOf(0) }
    var clashSummary by remember { mutableStateOf("Select a Corps Fighter and Demon Opponent, then tap Clash!") }
    var heroWins by remember { mutableStateOf(0) }
    var villainWins by remember { mutableStateOf(0) }

    val hero = heroes[heroIdx]
    val villain = villains[villainIdx]

    fun resolveClash() {
        var effectiveHeroAtk = hero.atk
        var effectiveVillainDef = villain.def
        var effectiveVillainAtk = villain.atk
        var effectiveHeroDef = hero.def
        val notes = mutableListOf<String>()

        when (hero.id) {
            "tanjiro" -> {
                effectiveHeroAtk *= 2
                notes.add("Hinokami Kagura doubled Tanjiro's ATK to $effectiveHeroAtk!")
            }
            "yoriichi" -> {
                effectiveHeroAtk += 999
                notes.add("Sun Breathing instantly overwhelms any Demon!")
            }
            "obanai" -> {
                effectiveVillainDef = 0
                notes.add("Winding Strike ignores Demon DEF!")
            }
            "giyu" -> {
                effectiveVillainAtk = 0
                notes.add("Dead Calm blocked all incoming Demon damage!")
            }
            "inosuke" -> {
                effectiveHeroAtk += 30
                notes.add("Beast Breathing struck twice (+30 ATK)!")
            }
            "zenitsu" -> {
                effectiveHeroAtk += 20
                notes.add("Thunderclap and Flash struck first (+20 ATK)!")
            }
            "shinobu" -> {
                effectiveHeroAtk += 15
                notes.add("Dance of the Butterfly inflicted wisteria poison (+15 ATK)!")
            }
            "kanao" -> {
                effectiveVillainAtk = (effectiveVillainAtk - 25).coerceAtLeast(0)
                notes.add("Equinoctial Vermilion Eye evaded part of the blow (-25 Demon ATK)!")
            }
            "muichiro" -> {
                effectiveVillainAtk = (effectiveVillainAtk - 20).coerceAtLeast(0)
                notes.add("Obscuring Clouds mist hid Muichiro (-20 Demon ATK)!")
            }
            "mitsuri" -> {
                effectiveHeroAtk += 20
                notes.add("Love Breathing whip-blade struck twice (+20 ATK)!")
            }
            "nezuko" -> {
                effectiveHeroAtk += 20
                notes.add("Exploding Blood burned the Demon (+20 ATK)!")
            }
            "tengen" -> {
                effectiveHeroAtk += 20
                notes.add("Constant Resounding Slashes exploded (+20 ATK)!")
            }
            "genya" -> {
                effectiveHeroAtk += 15
                notes.add("Demonic Transformation copied Demon fury (+15 ATK)!")
            }
            "sanemi" -> {
                effectiveHeroAtk += 25
                notes.add("Idaten Morning Gale tore across the arena (+25 ATK)!")
            }
            "gyomei" -> {
                effectiveHeroDef += 25
                notes.add("Volcanic Rock, Rapid Conquest fortified defence (+25 DEF)!")
            }
        }

        if (villain.id == "kaigaku") {
            effectiveHeroDef = (effectiveHeroDef - 25).coerceAtLeast(0)
            notes.add("Black Lightning decayed Hero DEF by 25!")
        } else if (villain.id == "akaza") {
            effectiveVillainAtk += 15
            notes.add("Compass Needle locked on (+15 ATK)!")
        } else if (villain.id == "kokushibo") {
            effectiveVillainAtk += 15
            notes.add("Moon Breathing unleashed crescent slashes (+15 ATK)!")
        } else if (villain.id == "nakime") {
            effectiveVillainDef += 15
            notes.add("Biwa Space Control warped the arena (+15 DEF)!")
        } else if (villain.id == "doma") {
            effectiveHeroAtk = (effectiveHeroAtk - 20).coerceAtLeast(0)
            notes.add("Frozen Lotus chilled Hero breath (-20 Hero ATK)!")
        } else if (villain.id == "muzan") {
            effectiveVillainAtk += 20
            notes.add("Thorned Flesh Whip lashed out (+20 ATK)!")
        }

        val heroScore = effectiveHeroAtk - effectiveVillainDef
        val villainScore = effectiveVillainAtk - effectiveHeroDef

        if (heroScore >= villainScore) {
            heroWins++
            clashSummary = "${hero.name} prevails! ${notes.firstOrNull().orEmpty()}"
        } else {
            villainWins++
            clashSummary = "${villain.name} overwhelms ${hero.name}! ${notes.firstOrNull().orEmpty()}"
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Scoreboard
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            shape = MaterialTheme.shapes.medium,
            color = LacquerSurface.copy(alpha = 0.88f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Corps: $heroWins", style = MaterialTheme.typography.titleSmall, color = NichirinGold)
                Text("1v1 TCG CLASH", style = MaterialTheme.typography.labelLarge, color = ParchmentText)
                Text("Demons: $villainWins", style = MaterialTheme.typography.titleSmall, color = CrimsonBlade)
            }
        }

        // Side-by-Side 3:4 Cards
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CollectibleTcgCard(
                    card = hero,
                    isCompact = true,
                    onClick = { onInspectCard(hero) }
                )
                OutlinedButton(
                    onClick = { heroIdx = (heroIdx + 1) % heroes.size },
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Next Hero", style = MaterialTheme.typography.labelMedium)
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CollectibleTcgCard(
                    card = villain,
                    isCompact = true,
                    onClick = { onInspectCard(villain) }
                )
                OutlinedButton(
                    onClick = { villainIdx = (villainIdx + 1) % villains.size },
                    modifier = Modifier.fillMaxWidth().height(40.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Next Villain", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        // Clash Result Banner
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            shape = MaterialTheme.shapes.medium,
            color = LacquerSurfaceElevated,
            border = BorderStroke(1.dp, NichirinGold.copy(alpha = 0.4f))
        ) {
            Text(
                text = clashSummary,
                style = MaterialTheme.typography.bodyMedium,
                color = ParchmentText,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(14.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    heroIdx = heroes.indices.random()
                    villainIdx = villains.indices.random()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("clash_random_button"),
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.Rounded.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Randomize")
            }

            Button(
                onClick = ::resolveClash,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("clash_fight_button"),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CrimsonBlade,
                    contentColor = ParchmentText
                )
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Clash!", fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}
